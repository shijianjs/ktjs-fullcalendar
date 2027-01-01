package demo.e2e

import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.junit.UsePlaywright
import com.microsoft.playwright.options.WaitUntilState
import java.time.Year
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junitpioneer.jupiter.RetryingTest

/**
 * Smoke checks for the demo page: the shell comes from the kit, the recreated official demo paints
 * its month grid, the toolbar and the theme/palette pickers drive the engine, and the language
 * switch relabels the page without losing the events.
 *
 * The shell lives in a shadow root; Playwright's CSS pierces shadow boundaries, `document.querySelector`
 * does not — so the waits use locators instead of `waitForFunction`.
 */
@UsePlaywright(DemoOptions::class)
class DemoPageTest {
    @RetryingTest(maxAttempts = 2)
    fun `page renders the shell, the logo and an overview`(page: Page) {
        openPage(page)

        assertTrue(page.title().contains("ktjs-fullcalendar"), "title: ${page.title()}")
        assertTrue(page.locator("img.layout__logo").isVisible(), "the shell shows the project logo")
        assertEquals("Overview", page.locator("fullcalendar-overview-page h1").textContent())
        assertTrue(
            page.locator("vaadin-side-nav-item[data-route='calendar']").isVisible(),
            "the sidebar lists the calendar route",
        )
    }

    @RetryingTest(maxAttempts = 2)
    fun `the calendar renders a month grid with the official demo events`(page: Page) {
        openPage(page)
        goToCalendar(page)
        waitForCalendar(page)

        val text = page.locator("[data-calendar]").innerText()
        assertTrue(text.contains("Standup"), "the official demo data is rendered: $text")
        assertTrue(text.contains("Sprint planning"), "the second week template is rendered: $text")
        assertTrue(text.contains("January"), "the month title is rendered: $text")
        assertEquals("dayGridMonth", page.locator("[data-status]").getAttribute("data-view"), "starts in the month view")

        val rootClass = calendarRootClass(page)
        assertTrue(rootClass.contains("cal-root"), "the calendar root carries the demo class: $rootClass")
        assertTrue(rootClass.contains("cal-monarch"), "the monarch theme plugin is active: $rootClass")
        assertTrue(rootClass.contains("fc-palette-monarch-purple"), "the purple palette is scoped on the root: $rootClass")

        // The theme is a plugin: without it the shipped theme.css matches no element, the grid has no
        // borders, and nothing reports it. A border somewhere in the grid is the evidence that the
        // plugin and the re-hosted sheets both took effect.
        val themed = page.locator("[data-calendar]").evaluate(
            "(n) => [...n.querySelectorAll('*')].some((el) => getComputedStyle(el).borderTopWidth !== '0px')",
        )
        assertTrue(themed == true, "the monarch theme paints the grid")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the view tabs drive the calendar api`(page: Page) {
        openPage(page)
        goToCalendar(page)
        waitForCalendar(page)

        val tabs = page.locator("[data-calendar] [role='tab']")
        tabs.nth(1).click()
        page.locator("[data-status][data-view='dayGridWeek']").waitFor(Locator.WaitForOptions().setTimeout(10_000.0))
        assertTrue(
            (page.locator("[data-calendar]").innerText() ?: "").contains("Standup"),
            "the events survive the week view switch",
        )

        page.locator("[data-calendar] [role='tab']").nth(2).click()
        page.locator("[data-status][data-view='listWeek']").waitFor(Locator.WaitForOptions().setTimeout(10_000.0))

        page.locator("[data-calendar] [role='tab']").nth(0).click()
        page.locator("[data-status][data-view='dayGridMonth']").waitFor(Locator.WaitForOptions().setTimeout(10_000.0))
    }

    @RetryingTest(maxAttempts = 2)
    fun `prev next and today move the engine's date`(page: Page) {
        openPage(page)
        goToCalendar(page)
        waitForCalendar(page)

        val before = page.locator("[data-status]").textContent() ?: ""
        page.locator("[data-calendar] button[aria-label^='Previous']").click()
        page.waitForCondition { (page.locator("[data-status]").textContent() ?: "") != before }
        val after = page.locator("[data-status]").textContent() ?: ""
        assertTrue(after != before, "prev moved the calendar: $before -> $after")

        page.locator("[data-calendar] button:has-text('Today')").click()
        page.waitForCondition { (page.locator("[data-status]").textContent() ?: "") == before }
        assertEquals(before, page.locator("[data-status]").textContent(), "today returned to the initial date")
    }

    @RetryingTest(maxAttempts = 2)
    fun `theme palette and add event controls work`(page: Page) {
        openPage(page)
        goToCalendar(page)
        waitForCalendar(page)

        page.locator("[data-action='theme:forma']").click()
        page.waitForCondition { calendarRootClass(page).contains("cal-forma") }
        val themed = calendarRootClass(page)
        assertTrue(themed.contains("fc-palette-forma-purple"), "an existing palette is kept: $themed")
        assertTrue(
            (page.locator("[data-calendar]").innerText() ?: "").contains("Standup"),
            "theme switch keeps the events",
        )

        page.locator("[data-action='palette:green']").click()
        page.waitForCondition { calendarRootClass(page).contains("fc-palette-forma-green") }

        // List view shows every event without collapsing; add one and it appears there.
        page.locator("[data-calendar] [role='tab']").nth(2).click()
        page.locator("[data-status][data-view='listWeek']").waitFor(Locator.WaitForOptions().setTimeout(10_000.0))
        page.locator("[data-calendar] button:has-text('Add Event')").click()
        page.waitForCondition {
            (page.locator("[data-calendar]").innerText() ?: "").contains("New event")
        }
    }

    @RetryingTest(maxAttempts = 2)
    fun `the language switch relabels the page and keeps the calendar`(page: Page) {
        openPage(page)
        goToCalendar(page)
        waitForCalendar(page)

        page.locator("[data-menu='lang']").first().click()
        page.locator("[data-action='lang:zh-Hans']").click()

        assertEquals("zh-Hans", page.locator("html").getAttribute("lang"))
        assertEquals("日历", page.locator("vaadin-side-nav-item[data-route='calendar']").textContent())
        page.waitForCondition {
            (page.locator("[data-status]").textContent() ?: "").contains("当前视图")
        }
        val text = page.locator("[data-calendar]").innerText() ?: ""
        assertTrue(text.contains("添加事件"), "the custom button is relabelled: $text")
        assertTrue(text.contains("Standup"), "the official event data survives the rebuild: $text")
        assertTrue(text.contains("${Year.now().value}年"), "the zh-cn locale formats the title: $text")
    }

    @RetryingTest(maxAttempts = 2)
    fun `page logs no console errors or failed requests`(page: Page) {
        val consoleErrors = mutableListOf<String>()
        val failedRequests = mutableListOf<String>()
        page.onConsoleMessage { message -> if (message.type() == "error") consoleErrors += message.text() }
        page.onRequestFailed { request -> failedRequests += "${request.url()} ${request.failure()}" }

        openPage(page)
        goToCalendar(page)
        waitForCalendar(page)
        page.locator("[data-calendar] [role='tab']").nth(1).click()
        page.locator("[data-status][data-view='dayGridWeek']").waitFor(Locator.WaitForOptions().setTimeout(10_000.0))

        assertTrue(consoleErrors.isEmpty(), "console errors: $consoleErrors")
        assertTrue(failedRequests.isEmpty(), "failed requests: $failedRequests")
    }

    private fun calendarRootClass(page: Page): String =
        (page.locator("[data-calendar]").evaluate("(el) => el.className") as String)

    private fun goToCalendar(page: Page) {
        page.locator("vaadin-side-nav-item[data-route='calendar']").click()
        page.waitForSelector("[data-calendar]", Page.WaitForSelectorOptions().setTimeout(20_000.0))
    }

    private fun openPage(page: Page) {
        page.navigate("/", Page.NavigateOptions().setWaitUntil(WaitUntilState.NETWORKIDLE))
    }

    /** FullCalendar paints through a delayed runner; wait until it has written its tree into the host. */
    private fun waitForCalendar(page: Page) {
        page.locator("[data-calendar] *").first().waitFor(Locator.WaitForOptions().setTimeout(20_000.0))
        page.locator("[data-status][data-view='dayGridMonth']").waitFor(Locator.WaitForOptions().setTimeout(20_000.0))
    }
}
