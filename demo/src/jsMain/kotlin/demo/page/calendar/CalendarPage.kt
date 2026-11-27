package demo.page.calendar

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Grid
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataActionAttr
import io.github.shijianjs.ktjs.demo.marker.dataStatusAttr
import io.github.shijianjs.ktjs.demo.marker.dataViewAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.fullcalendar.classicThemePlugin
import io.github.shijianjs.ktjs.fullcalendar.core.Calendar
import io.github.shijianjs.ktjs.fullcalendar.core.DateInput
import io.github.shijianjs.ktjs.fullcalendar.core.calendarOptions
import io.github.shijianjs.ktjs.fullcalendar.core.eventInput
import io.github.shijianjs.ktjs.fullcalendar.createCalendar
import io.github.shijianjs.ktjs.fullcalendar.dayGridPlugin
import io.github.shijianjs.ktjs.fullcalendar.interactionPlugin
import io.github.shijianjs.ktjs.fullcalendar.listPlugin
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HtmlTagName
import demo.dataCalendarAttr

/**
 * The calendar page: a toolbar, the live calendar, and a readout of the view it is showing.
 *
 * FullCalendar ships three stylesheets — the skeleton (layout), and the classic theme with its
 * palette. `index.html` links them (that is how the files ship), but the calendar lives in this page's
 * shadow tree and document styles do not cross that boundary, so the page re-hosts all three through
 * [io.github.shijianjs.ktjs.demo.page.DemoPage.addLinkedSheet]. Missing them renders a calendar with no
 * grid at all.
 */
internal class CalendarPage : DemoPage() {

    /** The strings the readout and the sample events use; kept in step with the switch. */
    private var calendar: Calendar? = null

    private val host: HTMLElement = HtmlTagName.div { dataCalendarAttr.value = true }

    /** View type and title: one line under the toolbar, marked for the e2e suite. */
    private val status = Readout.NAME { show() }

    /** One button per action, each tagged so the end-to-end suite can address it by name. */
    private val buttons: List<ButtonElement> = ACTIONS.map { action ->
        VaadinTagName.button { dataActionAttr.value = action.id }
    }

    init {
        addLinkedSheet("skeleton.css")
        addLinkedSheet("themes/classic/palette.css")
        addLinkedSheet("themes/classic/theme.css")

        val section = SectionBlock.NAME { show() }
        calendarTexts.bind(section.heading) { textContent = it.calendarHeading }
        calendarTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(
            Grid.NAME { show(150); add(*buttons.toTypedArray()) },
            status.root,
            ExampleBox.NAME { add(host) },
        )

        body.append(section.root)
        status.root.dataStatusAttr.value = true

        buttons.forEachIndexed { index, button ->
            val action = ACTIONS[index]
            button.clickEvent.addHandler {
                val target = calendar ?: return@addHandler
                action.run(this, target)
            }
        }

        createOnceMounted()

        calendarTexts {
            setTitle(it.title)
            setSummary(it.summary)
            buttons.forEachIndexed { index, button ->
                button.textContent = it.labels.getOrElse(index) { "" }
            }
            // The engine owns the event titles and the locale, so they are rewritten through its API
            // rather than by rebuilding the calendar.
            calendar?.let { created ->
                EVENT_IDS.forEachIndexed { index, id ->
                    created.getEventById(id)?.setProp("title", it.events[index].unsafeCast<JsAny>())
                }
                created.setOption("locale", it.locale.unsafeCast<JsAny>())
                refresh(created)
            }
        }
    }

    /**
     * Creates the calendar as soon as the host is in the document *and* laid out.
     *
     * FullCalendar measures the host for its month grid; a calendar built while the page is still
     * being attached lays out at zero height and stays that way.
     */
    private fun createOnceMounted() {
        if (calendar != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        val created: Calendar = createCalendar(
            host,
            calendarOptions {
                plugins = arrayOf(dayGridPlugin, interactionPlugin, listPlugin, classicThemePlugin)
                initialView = "dayGridMonth"
                initialDate = DateInput("2026-11-16")
                locale = calendarTexts.current.locale
                headerToolbar = null
                height = 560.0.jsAny()
                dayMaxEvents = true.jsAny()
            },
        )
        calendar = created

        EVENT_IDS.forEachIndexed { index, id ->
            created.addEvent(
                eventInput {
                    this.id = id
                    title = calendarTexts.current.events[index]
                    start = DateInput(EVENT_DAYS[index])
                },
                null,
            )
        }
        created.render()
        refresh(created)
    }

    /** Re-reads the view the calendar is showing: its type and its own title. */
    fun refresh(calendar: Calendar) {
        status.set("${calendarTexts.current.view}: ${calendar.view.type} — ${calendar.view.title}")
        status.root.dataViewAttr.value = calendar.view.type
    }

    /** Switches view and re-reads the status; the calendar keeps its own date. */
    fun showView(calendar: Calendar, view: String) {
        calendar.changeView(view, null)
        refresh(calendar)
    }

    companion object : CalendarPageDefaultReference() {
        private val calendarEnglish: CalendarTexts = CalendarTexts(
            i18nLang = Langs.EN,
            locale = "en",
            title = "Calendar",
            summary = "The real FullCalendar engine behind the wrapper: a month grid with three events, a " +
                "week list, and navigation through `prev`, `next`, `today` and `changeView`.",
            calendarHeading = "Live calendar",
            hint = "Every control below is the wrapper's API: `createCalendar`, `addEvent`, `prev`, `next`, " +
                "`today`, `changeView` and `setOption`.",
            labels = listOf("Previous", "Next", "Today", "Month", "List week"),
            view = "Current view",
            events = listOf("Wrapper release", "Docs review", "Nightly retro"),
        )
        private val calendarChinese: CalendarTexts = CalendarTexts(
            i18nLang = Langs.ZH_HANS,
            locale = "zh-cn",
            title = "日历",
            summary = "封装背后的真实 FullCalendar 引擎：带三个事件的月网格、周列表，以及通过 `prev`、`next`、" +
                "`today`、`changeView` 完成的导航。",
            calendarHeading = "实时日历",
            hint = "下面每个控件都来自 wrapper 的 API：`createCalendar`、`addEvent`、`prev`、`next`、`today`、" +
                "`changeView`、`setOption`。",
            labels = listOf("上一页", "下一页", "今天", "月视图", "列表周"),
            view = "当前视图",
            events = listOf("封装发版", "文档评审", "夜间回顾"),
        )
        private val calendarTexts: Translations<CalendarTexts> = Translations(calendarEnglish, calendarChinese)
        private val ACTIONS: List<Action> = listOf(
            Action("prev") { page, calendar -> calendar.prev(); page.refresh(calendar) },
            Action("next") { page, calendar -> calendar.next(); page.refresh(calendar) },
            Action("today") { page, calendar -> calendar.today(); page.refresh(calendar) },
            Action("month") { page, calendar -> page.showView(calendar, "dayGridMonth") },
            Action("week") { page, calendar -> page.showView(calendar, "listWeek") },
        )
        /** The sample events' ids; the title is looked up by position so a language switch can rewrite it. */
        private val EVENT_IDS: List<String> = listOf("release", "review", "retro")
        /** The days the sample events sit on, one per id. */
        private val EVENT_DAYS: List<String> = listOf("2026-11-16", "2026-11-18", "2026-11-20")
    }
}

/** Any Kotlin value as the `JsAny` the upstream API expects. */
private fun Any.jsAny(): JsAny = this.unsafeCast<JsAny>()
