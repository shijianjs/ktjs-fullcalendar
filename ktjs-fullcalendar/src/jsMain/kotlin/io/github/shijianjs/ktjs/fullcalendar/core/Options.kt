package io.github.shijianjs.ktjs.fullcalendar.core

import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.unsafeCast

/**
 * Upstream `ClassNameGenerator`: a space-separated class string, or a function that receives the
 * rendering info and returns one.
 */
external interface ClassNameInput

/** Wraps a class string as a [ClassNameInput]. */
fun ClassNameInput(value: String): ClassNameInput = value.unsafeCast<ClassNameInput>()

/** Wraps a class generator function as a [ClassNameInput]. */
fun ClassNameInput(generator: (JsAny) -> String): ClassNameInput = generator.unsafeCast<ClassNameInput>()

/** The toolbar layout, upstream `ToolbarInput`. */
external interface ToolbarInput {
    /** Items on the left edge (v7 alias of [start]). */
    var left: String?

    /** Items in the middle (v7 alias of [center]). */
    var center: String?

    /** Items on the right edge (v7 alias of [end]). */
    var right: String?

    /** Items on the start edge. */
    var start: String?

    /** Items on the end edge. */
    var end: String?
}

/** Upstream `ButtonInput`: one custom toolbar button. */
external interface ButtonInput {
    /** Button label. */
    var text: String?

    /** Button tooltip. */
    var hint: String?

    /** Whether the button is styled as primary. */
    var isPrimary: Boolean?

    /** Click handler. */
    var click: ((JsAny) -> Unit)?

    /** Class names for the button. */
    var className: ClassNameInput?

    /** `"auto"`, `"icon"`, `"text"`, `"icon-text"` or `"text-icon"`. */
    var display: String?

    /** Content for the button's icon slot. */
    var iconContent: JsAny?
}

/** Upstream `CalendarOptions`: the options object accepted by `new Calendar(el, options)`. */
external interface CalendarOptions {
    /** The view plugins the calendar may use, for example `arrayOf(dayGridPlugin)`. */
    var plugins: Array<JsAny>?

    /** The view shown on start, for example `"dayGridMonth"`. */
    var initialView: String?

    /** The date shown on start, `Date` or an ISO string. */
    var initialDate: DateInput?

    /** The "now" date used for now-indicators: a date input or a function returning one. */
    var now: JsAny?

    /** Locale code such as `"zh-cn"`; the code must be registered or loaded. */
    var locale: String?

    /** Locale definitions to register (for example `allLocales`). */
    var locales: Array<LocaleInput>?

    /** Time zone: `"local"`, `"UTC"`, or an IANA name such as `"America/Chicago"`. */
    var timeZone: String?

    /** Name of the query parameter used for the time zone when fetching events. */
    var timeZoneParam: String?

    /** Calendar height: a number of pixels, `"auto"` or `"100%"`. */
    var height: JsAny?

    /** Height of the calendar content; the toolbar sits outside it. */
    var contentHeight: JsAny?

    /** Width-to-height ratio of the calendar body. */
    var aspectRatio: Double?

    /** Direction of the layout (`"ltr"` or `"rtl"`). */
    var direction: String?

    /** Color scheme (`"light"`, `"dark"`, or `"auto"`). */
    var colorScheme: String?

    /** First day of the week, `0` is Sunday. */
    var firstDay: Double?

    /** Whether week numbers are shown. */
    var weekNumbers: Boolean?

    /** How week numbers are computed (`"local"`, `"ISO"`, or a function). */
    var weekNumberCalculation: JsAny?

    /** Whether weekend days are shown. */
    var weekends: Boolean?

    /** Days of the week to hide (0 = Sunday). */
    var hiddenDays: Array<Double>?

    /** Whether dates in the header are links that navigate on click. */
    var navLinks: Boolean?

    /** View to switch to when a day header is clicked, or a click handler. */
    var navLinkDayClick: JsAny?

    /** View to switch to when a week number is clicked, or a click handler. */
    var navLinkWeekClick: JsAny?

    /** Whether events can be dragged and resized. */
    var editable: Boolean?

    /** Whether date ranges can be selected. */
    var selectable: Boolean?

    /** Whether a selection mirror is drawn while selecting. */
    var selectMirror: Boolean?

    /** Whether clicking outside clears the current selection. */
    var unselectAuto: Boolean?

    /** CSS class names for the calendar root (v7 `className`). */
    var className: ClassNameInput?

    /** CSS class names for the calendar root (v7 `class`). */
    var `class`: ClassNameInput?

    /** How many events a day cell shows before collapsing into "+N more". */
    var dayMaxEvents: JsAny?

    /** How many event rows a day cell shows before collapsing. */
    var dayMaxEventRows: JsAny?

    /** Format of the "+N more" popover (v7 `popoverFormat`). */
    var popoverFormat: FormatterInput?

    /** How many stacked events are allowed before "+N more" (v7 `eventMaxStack`). */
    var eventMaxStack: Double?

    /** Business hours constraint: `true`, one event definition, or several. */
    var businessHours: BusinessHoursInput?

    /** Show/hide the all-day row in time-grid views. */
    var allDaySlot: Boolean?

    /** Text of the all-day row header. */
    var allDayText: String?

    /** Label of the timed section in list views. */
    var timedText: String?

    /** Show or hide the current-time indicator. */
    var nowIndicator: JsAny?

    /** Whether the now-indicator snaps to the current slot (`"auto"` in v7). */
    var nowIndicatorSnap: JsAny?

    /** Scroll the time grid to this time on init (or on every navigation with `scrollTimeReset`). */
    var scrollTime: DurationInput?

    /** Whether the scroll position resets to `scrollTime` on every navigation. */
    var scrollTimeReset: Boolean?

    /** First visible time slot. */
    var slotMinTime: DurationInput?

    /** Last visible time slot. */
    var slotMaxTime: DurationInput?

    /** Duration of one time slot. */
    var slotDuration: DurationInput?

    /** Snap granularity while dragging/selecting. */
    var snapDuration: DurationInput?

    /** Whether events can overlap within a time slot. */
    var slotEventOverlap: Boolean?

    /** Minimum width of one time slot. */
    var slotMinWidth: Double?

    /** Event min height in pixels. */
    var eventMinHeight: Double?

    /** Event min width in pixels. */
    var eventMinWidth: Double?

    /** Event short height in pixels. */
    var eventShortHeight: Double?

    /** Max width of a single month column in multi-month views. */
    var multiMonthMaxColumns: Double?

    /** Min width of a single month column in multi-month views. */
    var singleMonthMinWidth: Double?

    /** Whether trailing/leading filler days are shown. */
    var showNonCurrentDates: Boolean?

    /** Whether the six-week month grid is always rendered. */
    var fixedWeekCount: Boolean?

    /** Number of visible days for a custom view. */
    var dayCount: Double?

    /** Default display mode for events (`"auto"`, `"block"`, `"background"`, `"list-item"`). */
    var eventDisplay: String?

    /** Default event color. */
    var eventColor: String?

    /** Default contrast color. */
    var eventContrastColor: String?

    /** Whether events are draggable by default. */
    var eventStartEditable: Boolean?

    /** Whether event durations are editable by default. */
    var eventDurationEditable: Boolean?

    /** Whether events may overlap by default. */
    var eventOverlap: JsAny?

    /** Whether events respond to pointer events. */
    var eventInteractive: Boolean?

    /** Constraint on where events may be dropped. */
    var eventConstraint: ConstraintInput?

    /** Allow predicate for events. */
    var eventAllow: AllowFunc?

    /** Constraint on date selections. */
    var selectConstraint: ConstraintInput?

    /** Whether selections may overlap events. */
    var selectOverlap: JsAny?

    /** Allow predicate for selections. */
    var selectAllow: AllowFunc?

    /** Whether the calendar accepts drops from outside. */
    var droppable: Boolean?

    /** Selector or predicate for accepted external draggables. */
    var dropAccept: JsAny?

    /** Duration of the drag revert animation in ms. */
    var dragRevertDuration: Double?

    /** Whether the page auto-scrolls while dragging. */
    var dragScroll: Boolean?

    /** Delay before a long-press starts a drag or selection. */
    var longPressDelay: Double?

    /** Delay before a long-press starts an event drag. */
    var eventLongPressDelay: Double?

    /** Delay before a long-press starts a selection. */
    var selectLongPressDelay: Double?

    /** Minimum distance before a mouse drag starts. */
    var eventDragMinDistance: Double?

    /** Minimum distance before a selection starts. */
    var selectMinDistance: Double?

    /** Whether resizing can start from the event's start edge. */
    var eventResizableFromStart: Boolean?

    /** Button text overrides, keyed by button name. */
    var buttonText: JsAny?

    /** Custom toolbar buttons, keyed by button name. */
    var buttons: JsAny?

    /** Button display mode (`"auto"`, `"icon"`, `"text"`, `"icon-text"`). */
    var buttonDisplay: String?

    /** CSS class names for all buttons. */
    var buttonClass: ClassNameInput?

    /** CSS class names for button groups. */
    var buttonGroupClass: ClassNameInput?

    /** The toolbar at the top of the calendar. */
    var headerToolbar: ToolbarInput?

    /** The toolbar at the bottom of the calendar. */
    var footerToolbar: ToolbarInput?

    /** Whether the calendar shows a border. */
    var borderless: Boolean?

    /** Event sources, as an array of inputs or a function returning one. */
    var events: EventSourceInput?

    /** Multiple event sources. */
    var eventSources: Array<EventSourceInput>?

    /** Events loaded only on init (`events` changes afterwards are ignored). */
    var initialEvents: EventSourceInput?

    /** View-specific overrides and custom views, keyed by view id. */
    var views: JsAny?

    /** Date format for event times. */
    var eventTimeFormat: FormatterInput?

    /** Format of time-grid column headers. */
    var slotHeaderFormat: FormatterInput?

    /** Format of time-grid slot labels (renamed to `slotHeaderFormat` in v7). */
    var slotLabelFormat: FormatterInput?

    /** Format of day headers in day-grid views. */
    var dayHeaderFormat: FormatterInput?

    /** Format of the view title. */
    var titleFormat: FormatterInput?

    /** Format of day numbers in day cells. */
    var dayCellFormat: FormatterInput?

    /** Format of the month start in multi-month views. */
    var monthStartFormat: FormatterInput?

    /** Format of week numbers. */
    var weekNumberFormat: FormatterInput?

    /** Format of day headers in list views. */
    var listDayFormat: FormatterInput?

    /** Alternate format of day headers in list views. */
    var listDayAltFormat: FormatterInput?

    /** Text shown when a list view has no events. */
    var noEventsText: String?

    /** Class names for events (v7 `eventClass`). */
    var eventClass: ClassNameInput?

    /** Class names for an event's inner element. */
    var eventInnerClass: ClassNameInput?

    /** Class names for an event's time text. */
    var eventTimeClass: ClassNameInput?

    /** Class names for an event's title text. */
    var eventTitleClass: ClassNameInput?

    /** Class names for an event's "before" slot. */
    var eventBeforeClass: ClassNameInput?

    /** Class names for an event's "after" slot. */
    var eventAfterClass: ClassNameInput?

    /** Class names for day headers. */
    var dayHeaderClass: ClassNameInput?

    /** Class names for day-header inner elements. */
    var dayHeaderInnerClass: ClassNameInput?

    /** Class names for day cells. */
    var dayCellClass: ClassNameInput?

    /** Class names for day-cell inner elements. */
    var dayCellInnerClass: ClassNameInput?

    /** Class names for the top content of day cells. */
    var dayCellTopClass: ClassNameInput?

    /** Class names for the bottom content of day cells. */
    var dayCellBottomClass: ClassNameInput?

    /** Class names for the all-day header. */
    var allDayHeaderClass: ClassNameInput?

    /** Class names for the all-day header inner element. */
    var allDayHeaderInnerClass: ClassNameInput?

    /** Class names for time-grid slot headers. */
    var slotHeaderClass: ClassNameInput?

    /** Class names for time-grid slot-header inner elements. */
    var slotHeaderInnerClass: ClassNameInput?

    /** Class names for time-grid slot lanes. */
    var slotLaneClass: ClassNameInput?

    /** Class names for time-grid slot-lane inner elements. */
    var slotLaneInnerClass: ClassNameInput?

    /** Class names for the "+N more" link. */
    var moreLinkClass: ClassNameInput?

    /** Class names for the "+N more" link inner element. */
    var moreLinkInnerClass: ClassNameInput?

    /** Class names for the now-indicator line. */
    var nowIndicatorLineClass: ClassNameInput?

    /** Class names for the now-indicator header. */
    var nowIndicatorHeaderClass: ClassNameInput?

    /** Class names for week-number headers. */
    var weekNumberHeaderClass: ClassNameInput?

    /** Class names for inline week numbers. */
    var inlineWeekNumberClass: ClassNameInput?

    /** Class names for day lanes. */
    var dayLaneClass: ClassNameInput?

    /** Class names for day-lane inner elements. */
    var dayLaneInnerClass: ClassNameInput?

    /** Class names for the toolbar. */
    var toolbarClass: ClassNameInput?

    /** Class names for the header toolbar. */
    var headerToolbarClass: ClassNameInput?

    /** Class names for the footer toolbar. */
    var footerToolbarClass: ClassNameInput?

    /** Class names for the toolbar title. */
    var toolbarTitleClass: ClassNameInput?

    /** Class names for the view root. */
    var viewClass: ClassNameInput?

    /** Class names for the popover. */
    var popoverClass: ClassNameInput?

    /** Class names for the popover close button. */
    var popoverCloseClass: ClassNameInput?

    /** Class names for tables. */
    var tableClass: ClassNameInput?

    /** Class names for table headers. */
    var tableHeaderClass: ClassNameInput?

    /** Class names for table bodies. */
    var tableBodyClass: ClassNameInput?

    /** Class names for list-day blocks. */
    var listDayClass: ClassNameInput?

    /** Class names for list-day headers. */
    var listDayHeaderClass: ClassNameInput?

    /** Class names for list-day event bodies. */
    var listDayBodyClass: ClassNameInput?

    /** Class names for the "no events" element. */
    var noEventsClass: ClassNameInput?

    /** Class names for the "no events" inner element. */
    var noEventsInnerClass: ClassNameInput?

    /** Class names for a single month in multi-month views. */
    var singleMonthClass: ClassNameInput?

    /** Class names for a single-month header. */
    var singleMonthHeaderClass: ClassNameInput?

    /** Class names for a single-month header inner element. */
    var singleMonthHeaderInnerClass: ClassNameInput?

    /** Called when the calendar's date range changes. */
    var datesSet: ((DatesSetInfo) -> Unit)?

    /** Called when events are loaded or changed. */
    var eventsSet: ((Array<EventApi>) -> Unit)?

    /** Called when the calendar starts or finishes fetching events. */
    var loading: ((isLoading: Boolean) -> Unit)?

    /** Called when an event is clicked. */
    var eventClick: ((EventClickInfo) -> Unit)?

    /** Called when the pointer enters an event. */
    var eventMouseEnter: ((EventHoveringInfo) -> Unit)?

    /** Called when the pointer leaves an event. */
    var eventMouseLeave: ((EventHoveringInfo) -> Unit)?

    /** Called when a day cell is clicked. */
    var dateClick: ((DateClickInfo) -> Unit)?

    /** Called when a date range is selected. */
    var select: ((DateSelectInfo) -> Unit)?

    /** Called when the selection is cleared. */
    var unselect: ((DateUnselectInfo) -> Unit)?

    /** Called after an event element is mounted. */
    var eventDidMount: ((JsAny) -> Unit)?

    /** Called before an event element is unmounted. */
    var eventWillUnmount: ((JsAny) -> Unit)?

    /** Called after an event is added. */
    var eventAdd: ((EventAddInfo) -> Unit)?

    /** Called after an event is removed. */
    var eventRemove: ((EventRemoveInfo) -> Unit)?

    /** Called after an event changes. */
    var eventChange: ((EventChangeInfo) -> Unit)?

    /** Called when dragging an event starts. */
    var eventDragStart: ((EventDragInfo) -> Unit)?

    /** Called when dragging an event stops. */
    var eventDragStop: ((EventDragInfo) -> Unit)?

    /** Called when an event is dropped at a new date/time. */
    var eventDrop: ((EventDropInfo) -> Unit)?

    /** Called when resizing an event starts. */
    var eventResizeStart: ((EventResizeStartStopData) -> Unit)?

    /** Called when resizing an event stops. */
    var eventResizeStop: ((EventResizeStartStopData) -> Unit)?

    /** Called when an event is resized. */
    var eventResize: ((EventResizeDoneInfo) -> Unit)?

    /** Called when an external element is dropped onto the calendar. */
    var drop: ((DropInfo) -> Unit)?

    /** Called when an external element becomes an event. */
    var eventReceive: ((EventReceiveLeaveData) -> Unit)?

    /** Called when an event is dropped onto another calendar. */
    var eventLeave: ((EventReceiveLeaveData) -> Unit)?

    /** A custom function returning the content of an event block. */
    var eventContent: ((JsAny) -> Unit)?
}

/** Builds a [CalendarOptions] object. */
fun calendarOptions(build: CalendarOptions.() -> Unit): CalendarOptions = unsafeJso(build)

/** Builds a [ToolbarInput] object. */
fun toolbar(build: ToolbarInput.() -> Unit): ToolbarInput = unsafeJso(build)

/** Builds a [ButtonInput] object. */
fun buttonInput(build: ButtonInput.() -> Unit): ButtonInput = unsafeJso(build)

/** Builds the `buttons` record: custom toolbar buttons keyed by name. */
fun buttonsMap(vararg entries: Pair<String, ButtonInput>): JsAny {
    val names = entries.map { it.first }.toTypedArray()
    val values = entries.map { it.second.unsafeCast<JsAny>() }.toTypedArray()
    return newButtonsRecord(names, values)
}

private val newButtonsRecord: (Array<String>, Array<JsAny>) -> JsAny =
    js("(names, values) => Object.fromEntries(names.map((name, i) => [name, values[i]]))")
