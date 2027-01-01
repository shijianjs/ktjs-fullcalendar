package demo.page.calendar

import demo.dataCalendarAttr
import io.github.shijianjs.ktjs.demo.marker.dataActionAttr
import io.github.shijianjs.ktjs.demo.marker.dataStatusAttr
import io.github.shijianjs.ktjs.demo.marker.dataViewAttr
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Grid
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.fullcalendar.allLocales
import io.github.shijianjs.ktjs.fullcalendar.core.Calendar
import io.github.shijianjs.ktjs.fullcalendar.core.CalendarOptions
import io.github.shijianjs.ktjs.fullcalendar.core.ClassNameInput
import io.github.shijianjs.ktjs.fullcalendar.core.DateInput
import io.github.shijianjs.ktjs.fullcalendar.core.EventChangeInfo
import io.github.shijianjs.ktjs.fullcalendar.core.EventInput
import io.github.shijianjs.ktjs.fullcalendar.core.EventSourceInput
import io.github.shijianjs.ktjs.fullcalendar.core.ViewApi
import io.github.shijianjs.ktjs.fullcalendar.core.buttonInput
import io.github.shijianjs.ktjs.fullcalendar.core.buttonsMap
import io.github.shijianjs.ktjs.fullcalendar.core.calendarOptions
import io.github.shijianjs.ktjs.fullcalendar.core.eventInput
import io.github.shijianjs.ktjs.fullcalendar.core.toolbar
import io.github.shijianjs.ktjs.fullcalendar.createCalendar
import io.github.shijianjs.ktjs.fullcalendar.dayGridPlugin
import io.github.shijianjs.ktjs.fullcalendar.interactionPlugin
import io.github.shijianjs.ktjs.fullcalendar.listPlugin
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.vaadin.themablemixin.removeTheme
import kotlin.js.Date
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.dom.Node
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The calendar page: the official FullCalendar demo recreated on the wrapper.
 *
 * The event data (current week plus rolling week templates), the month/week/list views, the theme
 * picker and the palette picker all follow fullcalendar.io itself. The toolbar is FullCalendar's
 * own `headerToolbar` plus one custom `buttons` entry for "Add Event"; the theme and palette rows
 * choose which bundled `theme.css` / palette sheet the calendar root carries.
 *
 * FullCalendar ships its styles as files and the calendar lives in this page's shadow tree, so the
 * page re-hosts every sheet through [DemoPage.addLinkedSheet] — document styles do not cross the
 * shadow boundary. The palette files are scoped to `fc-palette-*` classes by the demo build.
 */
internal class CalendarPage : DemoPage() {

    private var calendar: Calendar? = null
    private var demoEvents: MutableList<DemoEvent> = officialDemoEvents().toMutableList()
    private var theme: CalendarTheme = calendarThemes.first { it.id == "monarch" }
    private var palette: String = "purple"
    private var userEventCounter = 0

    private val host: HTMLElement = HtmlTagName.div { dataCalendarAttr.value = true }

    /** View type and title: one line under the controls, marked for the e2e suite. */
    private val status = Readout.NAME { show() }

    private val themeLabel: HTMLElement = calendarTexts.bind(HtmlTagName.span()) { textContent = it.themeLabel }
    private val paletteLabel: HTMLElement = calendarTexts.bind(HtmlTagName.span()) { textContent = it.paletteLabel }

    private val themeButtons: Map<String, ButtonElement> = calendarThemes.associate { item ->
        item.id to VaadinTagName.button {
            dataActionAttr.value = "theme:${item.id}"
            textContent = item.id.replaceFirstChar { it.uppercase() }
        }
    }
    private val paletteButtons: MutableMap<String, ButtonElement> = mutableMapOf()

    private val themeGrid: Grid = Grid.NAME {
        show(150)
        add(themeLabel, *themeButtons.values.toTypedArray())
    }
    private val paletteGrid: Grid = Grid.NAME { show(150) }

    init {
        addLinkedSheet("skeleton.css")
        addLinkedSheet("calendar-demo.css")
        calendarThemes.forEach { item ->
            addLinkedSheet("themes/${item.id}/theme.css")
            if (item.id == "classic") {
                addLinkedSheet("themes/classic/palette.css")
            } else {
                item.palettes.forEach { name -> addLinkedSheet("themes/${item.id}/palettes/$name.css") }
            }
        }

        val section = SectionBlock.NAME { show() }
        calendarTexts.bind(section.heading) { textContent = it.calendarHeading }
        calendarTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(
            themeGrid,
            paletteGrid,
            status.root,
            ExampleBox.NAME { add(host) },
        )
        body.append(section.root)
        status.root.dataStatusAttr.value = true

        themeButtons.forEach { (id, button) ->
            button.clickEvent.addHandler { selectTheme(id) }
        }
        rebuildPaletteButtons()
        updateActiveButtons()

        createOnceMounted()

        calendarTexts {
            setTitle(it.title)
            setSummary(it.summary)
            if (calendar != null) rebuildCalendar()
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
        createCalendarHere(null, null)
    }

    private fun createCalendarHere(viewType: String?, date: DateInput?) {
        val created = createCalendar(host, buildOptions(viewType, date))
        calendar = created
        created.render()
        refresh(created)
    }

    private fun buildOptions(viewType: String?, date: DateInput?): CalendarOptions =
        calendarOptions {
            plugins = arrayOf(
                dayGridPlugin,
                listPlugin,
                interactionPlugin,
                theme.plugin,
            )
            initialView = viewType ?: "dayGridMonth"
            if (date != null) initialDate = date
            timeZone = "UTC"
            now = DateInput("${isoDate(Date())}T11:20:00").asJsAny()
            locales = allLocales
            locale = calendarTexts.current.locale
            weekNumbers = true
            navLinks = true
            navLinkDayClick = "dayGridDay".asJsAny()
            navLinkWeekClick = "dayGridWeek".asJsAny()
            nowIndicator = true.asJsAny()
            nowIndicatorSnap = false.asJsAny()
            editable = true
            selectable = true
            eventStartEditable = true
            eventResizableFromStart = true
            eventInteractive = true
            eventMaxStack = 2.0
            selectMirror = false
            dayMaxEvents = true.asJsAny()
            aspectRatio = 1.15
            `class` = ClassNameInput(
                "fc-root cal-root cal-${theme.id} ${theme.paletteClass(palette)}",
            )
            toolbarClass = ClassNameInput("calbar")
            toolbarTitleClass = ClassNameInput("caltitle")
            buttonClass = ClassNameInput("calbtn")
            viewClass = ClassNameInput("calview")
            headerToolbar = toolbar {
                start = "addEvent today prev,next title"
                end = "dayGridMonth,dayGridWeek,listWeek"
            }
            buttons = buttonsMap(
                "addEvent" to buttonInput {
                    text = calendarTexts.current.addEventLabel
                    click = { _ -> addNewEvent() }
                },
            )
            events = EventSourceInput(demoEvents.map { it.toInput() }.toTypedArray())
            eventChange = { info -> onEventChange(info) }
            datesSet = { info -> updateStatus(info.view) }
        }

    private fun rebuildCalendar() {
        val old = calendar ?: return
        val view = old.view.type
        val date = DateInput(old.getDate())
        old.destroy()
        calendar = null
        createCalendarHere(view, date)
    }

    private fun selectTheme(id: String) {
        if (id == theme.id) return
        val next = calendarThemes.first { it.id == id }
        theme = next
        if (palette !in next.palettes) palette = next.defaultPalette
        rebuildPaletteButtons()
        updateActiveButtons()
        rebuildCalendar()
    }

    private fun selectPalette(id: String) {
        if (id == palette) return
        palette = id
        updateActiveButtons()
        rebuildCalendar()
    }

    private fun rebuildPaletteButtons() {
        val buttons = theme.palettes.map { id ->
            id to VaadinTagName.button {
                dataActionAttr.value = "palette:$id"
                textContent = id.replaceFirstChar { it.uppercase() }
            }
        }
        paletteButtons.clear()
        paletteButtons.putAll(buttons)
        buttons.forEach { (id, button) ->
            button.clickEvent.addHandler { selectPalette(id) }
        }
        val children = mutableListOf<Node>(paletteLabel)
        children += buttons.map { it.second }
        paletteGrid.replaceChildren(*children.toTypedArray())
    }

    private fun updateActiveButtons() {
        themeButtons.forEach { (id, button) ->
            if (id == theme.id) button.addTheme(ButtonVariants.primary) else button.removeTheme(ButtonVariants.primary)
        }
        paletteButtons.forEach { (id, button) ->
            if (id == palette) button.addTheme(ButtonVariants.primary) else button.removeTheme(ButtonVariants.primary)
        }
    }

    private fun addNewEvent() {
        val current = calendar ?: return
        val day = isoDate(current.getDate())
        val event = DemoEvent(
            id = "user-${++userEventCounter}",
            title = calendarTexts.current.newEventTitle,
            start = "${day}T09:00:00",
            end = "${day}T10:00:00",
            allDay = false,
            tone = 1,
        )
        demoEvents += event
        current.addEvent(event.toInput(), null)
    }

    private fun onEventChange(info: EventChangeInfo) {
        val changed = info.event
        val index = demoEvents.indexOfFirst { it.id == changed.id }
        if (index >= 0) {
            demoEvents[index] = demoEvents[index].copy(
                start = changed.startStr,
                end = changed.endStr,
                allDay = changed.allDay,
            )
        }
    }

    private fun DemoEvent.toInput(): EventInput = eventInput {
        id = this@toInput.id
        title = this@toInput.title
        start = DateInput(this@toInput.start)
        end = DateInput(this@toInput.end)
        allDay = this@toInput.allDay
        color = "var(--palette-tone-$tone)"
        contrastColor = "var(--palette-tone-$tone-fg)"
    }

    /** Re-reads the view the calendar is showing: its type and its own title. */
    fun refresh(calendar: Calendar) {
        updateStatus(calendar.view)
    }

    private fun updateStatus(view: ViewApi) {
        status.set("${calendarTexts.current.view}: ${view.type} — ${view.title}")
        status.root.dataViewAttr.value = view.type
    }

    companion object : CalendarPageDefaultReference() {
        private val calendarEnglish: CalendarTexts = CalendarTexts(
            i18nLang = Langs.EN,
            locale = "en",
            title = "Calendar",
            summary = "The official FullCalendar month demo, rebuilt on the wrapper: the full week of " +
                "official demo events, month/week/list views, a theme and palette picker, and an " +
                "Add Event button wired through `buttons`.",
            calendarHeading = "Official demo recreation",
            hint = "Data and options mirror fullcalendar.io: the month grid around today, `navLinks`, " +
                "`weekNumbers`, `eventMaxStack`, and the bundled Forma, Monarch, Breezy, Pulse and " +
                "Classic theme plugins.",
            view = "Current view",
            themeLabel = "Theme",
            paletteLabel = "Palette",
            addEventLabel = "Add Event",
            newEventTitle = "New event",
        )
        private val calendarChinese: CalendarTexts = CalendarTexts(
            i18nLang = Langs.ZH_HANS,
            locale = "zh-cn",
            title = "日历",
            summary = "用封装复刻 FullCalendar 官方月视图 demo：官方 demo 的整周事件数据、月/周/列表视图、" +
                "主题与配色切换，以及通过 `buttons` 接入的添加事件按钮。",
            calendarHeading = "官方 demo 复刻",
            hint = "数据与选项对应 fullcalendar.io：围绕今天的月网格、`navLinks`、`weekNumbers`、" +
                "`eventMaxStack`，以及内置的 Forma、Monarch、Breezy、Pulse、Classic 主题插件。",
            view = "当前视图",
            themeLabel = "主题",
            paletteLabel = "配色",
            addEventLabel = "添加事件",
            newEventTitle = "新事件",
        )
        private val calendarTexts: Translations<CalendarTexts> = Translations(calendarEnglish, calendarChinese)
    }
}

private fun Any.asJsAny(): JsAny = this.unsafeCast<JsAny>()
