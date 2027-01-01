package io.github.shijianjs.ktjs.fullcalendar.core

import js.objects.unsafeJso
import kotlin.js.Date
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.html.HTMLElement

/** A date the calendar accepts, upstream `DateInput = Date | string | number | number[]`. */
external interface DateInput

/** A duration the calendar accepts, upstream `DurationInput = string | number | DurationObjectInput`. */
external interface DurationInput

/** Upstream `DateRangeInput`: an open range, either edge optional. */
external interface DateRangeInput {
    /** Start of the range. */
    var start: DateInput?

    /** End of the range. */
    var end: DateInput?
}

/** Upstream `DateSpanInput`: a closed range plus optional all-day flag. */
external interface DateSpanInput {
    /** Start of the span. */
    var start: DateInput

    /** End of the span. */
    var end: DateInput

    /** Whether the span covers whole days. */
    var allDay: Boolean?
}

/** Wraps a JavaScript [Date] as a [DateInput]. */
fun DateInput(date: Date): DateInput = date.unsafeCast<DateInput>()

/** Wraps an ISO string such as `"2026-11-16"` as a [DateInput]. */
fun DateInput(iso: String): DateInput = iso.unsafeCast<DateInput>()

/** Wraps a millisecond timestamp as a [DateInput]. */
fun DateInput(millis: Double): DateInput = millis.unsafeCast<DateInput>()

/** Wraps a duration string such as `"2 days"` as a [DurationInput]. */
fun DurationInput(value: String): DurationInput = value.unsafeCast<DurationInput>()

/** Wraps a duration in milliseconds as a [DurationInput]. */
fun DurationInput(millis: Double): DurationInput = millis.unsafeCast<DurationInput>()

/** Builds a [DateRangeInput] object. */
fun dateRangeInput(build: DateRangeInput.() -> Unit): DateRangeInput = unsafeJso(build)

/** Builds a [DateSpanInput] object. */
fun dateSpanInput(build: DateSpanInput.() -> Unit): DateSpanInput = unsafeJso(build)

/** Upstream `RRuleInput = string | RRuleInputObject`: an iCalendar RRULE string or options object. */
external interface RRuleInput

/** Wraps an RFC 5545 RRULE string such as `"FREQ=WEEKLY;BYDAY=MO"` as an [RRuleInput]. */
fun RRuleInput(rule: String): RRuleInput = rule.unsafeCast<RRuleInput>()

/** Upstream `RRuleInputObject`: the rrule.js options object (the `rrule` plugin's event field). */
external interface RRuleOptions {
    /** Frequency; `rrule.js` accepts a string such as `"WEEKLY"` or its numeric constant. */
    var freq: JsAny?

    /** Week start; a string such as `"MO"` or its numeric constant. */
    var wkst: JsAny?

    /** Repetition interval. */
    var interval: Double?

    /** Total number of occurrences. */
    var count: Double?

    /** End date, as a date value or string. */
    var until: JsAny?

    /** Start date, as a date value or string. */
    var dtstart: JsAny?

    /** By-weekday; a string (`"MO"`), an array of strings, or rrule constants. */
    var byweekday: JsAny?

    /** By-set-pos. */
    var bysetpos: Array<Double>?

    /** By-month (1-12). */
    var bymonth: Array<Double>?

    /** By-month-day. */
    var bymonthday: Array<Double>?

    /** By-year-day. */
    var byyearday: Array<Double>?

    /** By-week-number. */
    var byweekno: Array<Double>?

    /** By-hour. */
    var byhour: Array<Double>?

    /** By-minute. */
    var byminute: Array<Double>?

    /** By-second. */
    var bysecond: Array<Double>?
}

/** Wraps an [RRuleOptions] object as an [RRuleInput]. */
fun RRuleInput(options: RRuleOptions): RRuleInput = options.unsafeCast<RRuleInput>()

/** Builds an [RRuleOptions] object. */
fun rruleOptions(build: RRuleOptions.() -> Unit): RRuleOptions = unsafeJso(build)

/** Upstream `BusinessHoursInput = boolean | EventInput | EventInput[]`. */
external interface BusinessHoursInput

/** Wraps `true` / `false` as a [BusinessHoursInput]. */
fun BusinessHoursInput(enabled: Boolean): BusinessHoursInput = enabled.unsafeCast<BusinessHoursInput>()

/** Wraps one business-hours definition as a [BusinessHoursInput]. */
fun BusinessHoursInput(event: EventInput): BusinessHoursInput = event.unsafeCast<BusinessHoursInput>()

/** Wraps several business-hours definitions as a [BusinessHoursInput]. */
fun BusinessHoursInput(events: Array<EventInput>): BusinessHoursInput = events.unsafeCast<BusinessHoursInput>()

/** Upstream `ConstraintInput = 'businessHours' | string | EventInput | EventInput[]`. */
external interface ConstraintInput

/** Wraps a group id or `"businessHours"` as a [ConstraintInput]. */
fun ConstraintInput(groupId: String): ConstraintInput = groupId.unsafeCast<ConstraintInput>()

/** Wraps an event definition as a [ConstraintInput]. */
fun ConstraintInput(event: EventInput): ConstraintInput = event.unsafeCast<ConstraintInput>()

/** Wraps several event definitions as a [ConstraintInput]. */
fun ConstraintInput(events: Array<EventInput>): ConstraintInput = events.unsafeCast<ConstraintInput>()

/** Upstream `AllowFunc`: decides whether a span may be selected or dropped. */
typealias AllowFunc = (span: DateSpanApi, movingEvent: EventApi?) -> Boolean

/** Upstream `OverlapFunc`: whether `stillEvent` may overlap `movingEvent`. */
typealias OverlapFunc = (stillEvent: EventApi, movingEvent: EventApi?) -> Boolean

/** Upstream `RangeApi`: a formatted date range. */
external interface RangeApi {
    /** Start of the range. */
    val start: Date

    /** End of the range. */
    val end: Date

    /** Start as an ISO string. */
    val startStr: String

    /** End as an ISO string. */
    val endStr: String
}

/** Upstream `DateSpanApi`: a date range with its all-day flag. */
external interface DateSpanApi : RangeApi {
    /** Whether the span covers whole days. */
    val allDay: Boolean
}

/** Upstream `DatePointApi`: one clicked date. */
external interface DatePointApi {
    /** The clicked date. */
    val date: Date

    /** The clicked date as an ISO string. */
    val dateStr: String

    /** Whether the click covered the whole day. */
    val allDay: Boolean
}

/** Upstream `EventInput`: an event as data, including the simple recurring and rrule fields. */
external interface EventInput {
    /** Unique id of the event. */
    var id: String?

    /** Group id; events of one group move together. */
    var groupId: String?

    /** Title rendered in the calendar. */
    var title: String?

    /** Start date, `Date` or an ISO string. */
    var start: DateInput?

    /** End date, `Date` or an ISO string. */
    var end: DateInput?

    /** Whether the event lasts the whole day. */
    var allDay: Boolean?

    /** Background colour. */
    var color: String?

    /** Text colour. */
    var textColor: String?

    /** Contrast colour for dark backgrounds (upstream v7 `contrastColor`). */
    var contrastColor: String?

    /** CSS class names added to the rendered event; upstream v7 uses a single string. */
    var classNames: Array<String>?

    /** CSS class names added to the rendered event (v7 `class`). */
    var `class`: String?

    /** CSS class names added to the rendered event (v7 `className`). */
    var className: String?

    /** Whether the event can be dragged. */
    var startEditable: Boolean?

    /** Whether the event duration can be changed. */
    var durationEditable: Boolean?

    /** Whether the event is editable (v7 shorthand for both editable flags). */
    var editable: Boolean?

    /** Whether the event takes pointer events. */
    var interactive: Boolean?

    /** URL opened when the event is clicked. */
    var url: String?

    /** Arbitrary user data carried by the event. */
    var extendedProps: JsAny?

    /** Whether the rendered event block may overlap others. */
    var display: String?

    /** Constraint on where the event may be placed. */
    var constraint: ConstraintInput?

    /** Whether the event may overlap others. */
    var overlap: Boolean?

    /** Allow predicate for dropping or resizing this event. */
    var allow: AllowFunc?

    /** Simple recurring: days of week (0 = Sunday). */
    var daysOfWeek: Array<Double>?

    /** Simple recurring: start time of each occurrence. */
    var startTime: DurationInput?

    /** Simple recurring: end time of each occurrence. */
    var endTime: DurationInput?

    /** Simple recurring: first day the recurrence may start. */
    var startRecur: DateInput?

    /** Simple recurring: last day the recurrence may start. */
    var endRecur: DateInput?

    /** Event duration (the rrule plugin uses it to size recurring instances). */
    var duration: DurationInput?

    /** RRULE definition (requires the rrule plugin). */
    var rrule: RRuleInput?

    /** Excluded RRULE definitions (rrule plugin). */
    var exrule: JsAny?

    /** Excluded dates (rrule plugin). */
    var exdate: JsAny?
}

/** Upstream `EventApi`: a calendar API handle of one event. */
external interface EventApi {
    /** Id of the event. */
    val id: String

    /** Title of the event. */
    val title: String

    /** Start date, `null` for a recurring definition. */
    val start: Date?

    /** End date. */
    val end: Date?

    /** Start as an ISO string. */
    val startStr: String

    /** End as an ISO string. */
    val endStr: String

    /** Whether the event lasts the whole day. */
    val allDay: Boolean

    /** Group id of the event. */
    val groupId: String

    /** URL of the event. */
    val url: String

    /** The event's source, or `null`. */
    val source: EventSourceApi?

    /** Display mode of the event (`"auto"`, `"block"`, `"background"`, …). */
    val display: String

    /** Whether the event can be dragged. */
    val startEditable: Boolean

    /** Whether the event duration can be changed. */
    val durationEditable: Boolean

    /** Event constraint, as resolved by upstream. */
    val constraint: JsAny?

    /** Whether the event may overlap others. */
    val overlap: Boolean

    /** Event allow predicate, as resolved by upstream. */
    val allow: JsAny?

    /** Background colour of the event. */
    val color: String?

    /** Contrast text colour of the event. */
    val contrastColor: String?

    /** Text colour of the event (upstream v6 name kept by the implementation). */
    val textColor: String?

    /** Class names of the event. */
    val className: String

    /** Arbitrary user data carried by the event. */
    val extendedProps: JsAny

    /** Moves the start of the event by [delta]. */
    fun moveStart(delta: DurationInput)

    /** Moves the end of the event by [delta]. */
    fun moveEnd(delta: DurationInput)

    /** Moves both ends of the event by [delta]. */
    fun moveDates(delta: DurationInput)

    /** Sets the event start. */
    fun setStart(start: DateInput, options: JsAny?)

    /** Sets the event end. */
    fun setEnd(end: DateInput?, options: JsAny?)

    /** Sets both ends of the event. */
    fun setDates(start: DateInput, end: DateInput?, options: JsAny?)

    /** Sets the all-day flag. */
    fun setAllDay(allDay: Boolean, options: JsAny?)

    /** Sets one property of the event. */
    fun setProp(name: String, value: JsAny)

    /** Sets one entry of `extendedProps`. */
    fun setExtendedProp(name: String, value: JsAny)

    /** Formats the event's date range with [formatInput]. */
    fun formatRange(formatInput: FormatterInput): String

    /** Removes the event from the calendar. */
    fun remove()

    /** Plain-object view of the event. */
    fun toPlainObject(settings: PlainObjectSettings?): EventPlainObject

    /** JSON view of the event. */
    fun toJSON(): EventPlainObject
}

/** Upstream `toPlainObject` settings. */
external interface PlainObjectSettings {
    /** Merges `extendedProps` into the top-level object. */
    var collapseExtendedProps: Boolean?
}

/** The plain-object shape returned by `EventApi.toPlainObject` / `toJSON` (upstream `Dictionary`). */
external interface EventPlainObject {
    /** The event id, when set. */
    val id: String?

    /** Title of the event. */
    val title: String?

    /** Start value. */
    val start: DateInput?

    /** End value. */
    val end: DateInput?

    /** All-day flag. */
    val allDay: Boolean?

    /** Group id. */
    val groupId: String?

    /** URL. */
    val url: String?

    /** Background colour. */
    val color: String?

    /** Text colour. */
    val textColor: String?

    /** Class names. */
    val className: String?

    /** Extra user props (unless collapsed). */
    val extendedProps: JsAny?

    /** Recurring rule, when present. */
    val rrule: RRuleInput?

    /** Any additional upstream property. */
    val extra: JsAny?
}

/** Upstream `EventHoveringInfo`: argument of `eventMouseEnter` / `eventMouseLeave`. */
external interface EventHoveringInfo {
    /** The hovered event. */
    val event: EventApi

    /** The rendered element of the event. */
    val el: HTMLElement

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the hover happened in. */
    val view: ViewApi
}

/** Upstream `EventSourceApi`: an event source handle. */
external interface EventSourceApi {
    /** Id of the source. */
    val id: String

    /** URL of a JSON feed source. */
    val url: String

    /** Feed format (for example `"ics"`). */
    val format: String

    /** Refetches the events of this source. */
    fun refetch()

    /** Removes this source from the calendar. */
    fun remove()
}

/** Upstream `EventSourceFuncInfo`: what an events function receives. */
external interface EventSourceFuncInfo {
    /** Start of the requested range. */
    val start: Date

    /** End of the requested range. */
    val end: Date

    /** Start as an ISO string. */
    val startStr: String

    /** End as an ISO string. */
    val endStr: String

    /** The calendar's time zone. */
    val timeZone: String
}

/** Upstream `EventSourceFunc`: returns events (directly or as a promise). */
typealias EventSourceFunc = (info: EventSourceFuncInfo) -> JsAny

/** Upstream `EventSourceInputObject`: an object form of an event source. */
external interface EventSourceInputObject {
    /** Source id. */
    var id: String?

    /** URL of a JSON feed. */
    var url: String?

    /** Feed format (for example `"ics"`). */
    var format: String?

    /** Events array or fetch function. */
    var events: JsAny?

    /** Whether events from this source default to all-day. */
    var defaultAllDay: Boolean?

    /** Transforms each raw event before parsing. */
    var eventDataTransform: (EventInput) -> EventInput

    /** Success callback for feed sources. */
    var success: JsAny?

    /** Failure callback for feed sources. */
    var failure: JsAny?

    /** Extra props copied to every event of the source. */
    var extendedProps: JsAny?
}

/** Upstream `EventSourceInput = EventSourceInputObject | EventInput[] | EventSourceFunc | string`. */
external interface EventSourceInput

/** Wraps a JSON feed URL as an [EventSourceInput]. */
fun EventSourceInput(url: String): EventSourceInput = url.unsafeCast<EventSourceInput>()

/** Wraps an event array as an [EventSourceInput]. */
fun EventSourceInput(events: Array<EventInput>): EventSourceInput = events.unsafeCast<EventSourceInput>()

/** Wraps a fetch function as an [EventSourceInput]. */
fun EventSourceInput(func: EventSourceFunc): EventSourceInput = func.unsafeCast<EventSourceInput>()

/** Wraps an event source object as an [EventSourceInput]. */
fun EventSourceInput(source: EventSourceInputObject): EventSourceInput = source.unsafeCast<EventSourceInput>()

/** Builds an [EventSourceInputObject]. */
fun eventSourceInput(build: EventSourceInputObject.() -> Unit): EventSourceInputObject = unsafeJso(build)

/** Upstream `ViewApi`: the current view handle, including its date range helpers. */
external interface ViewApi {
    /** The calendar API that owns the view. */
    val calendar: Calendar

    /** View type such as `"dayGridMonth"`. */
    val type: String

    /** Title the view renders in the toolbar. */
    val title: String

    /** First visible day. */
    val activeStart: Date

    /** Last visible day, exclusive. */
    val activeEnd: Date

    /** Start of the current period (for example the month's first day). */
    val currentStart: Date

    /** End of the current period, exclusive. */
    val currentEnd: Date

    /** Reads one view-specific option. */
    fun getOption(name: String): JsAny?
}

/** Argument of `eventClick`, upstream `EventClickInfo`. */
external interface EventClickInfo {
    /** The clicked event. */
    val event: EventApi

    /** The rendered element of the event. */
    val el: HTMLElement

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the click happened in. */
    val view: ViewApi
}

/** Argument of `dateClick`, upstream `DateClickInfo`. */
external interface DateClickInfo : DatePointApi {
    /** The day cell element. */
    val dayEl: HTMLElement

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the click happened in. */
    val view: ViewApi
}

/** Argument of `select`, upstream `DateSelectInfo`. */
external interface DateSelectInfo : DateSpanApi {
    /** The originating DOM event, when the selection came from the UI. */
    val jsEvent: JsAny?

    /** The view the selection happened in. */
    val view: ViewApi
}

/** Argument of `unselect`, upstream `DateUnselectInfo`. */
external interface DateUnselectInfo {
    /** The originating DOM event, when the selection was cleared by the UI. */
    val jsEvent: JsAny?

    /** The view the selection was in. */
    val view: ViewApi
}

/** Upstream `DatesSetInfo`: argument of `datesSet`, with the view's new range and time zone. */
external interface DatesSetInfo : RangeApi {
    /** The calendar's time zone. */
    val timeZone: String

    /** The view whose range changed. */
    val view: ViewApi
}

/** Upstream `EventAddInfo`: argument of `eventAdd`. */
external interface EventAddInfo {
    /** The added event. */
    val event: EventApi

    /** Other instances of the same recurring event. */
    val relatedEvents: Array<EventApi>

    /** Reverts the addition. */
    val revert: () -> Unit
}

/** Upstream `EventChangeInfo`: argument of `eventChange`. */
external interface EventChangeInfo {
    /** The event before the change. */
    val oldEvent: EventApi

    /** The event after the change. */
    val event: EventApi

    /** Other instances of the same recurring event. */
    val relatedEvents: Array<EventApi>

    /** Reverts the change. */
    val revert: () -> Unit
}

/** Upstream `EventRemoveInfo`: argument of `eventRemove`. */
external interface EventRemoveInfo {
    /** The removed event. */
    val event: EventApi

    /** Other instances of the same recurring event. */
    val relatedEvents: Array<EventApi>

    /** Reverts the removal. */
    val revert: () -> Unit
}

/** Upstream `EventDragInfo`: argument of `eventDragStart` / `eventDragStop`. */
external interface EventDragInfo {
    /** The dragged event's element. */
    val el: HTMLElement

    /** The dragged event. */
    val event: EventApi

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the drag happened in. */
    val view: ViewApi
}

/** Upstream `EventDropInfo`: argument of `eventDrop`. */
external interface EventDropInfo : EventChangeInfo {
    /** The dragged event's element. */
    val el: HTMLElement

    /** How far the event moved. */
    val delta: JsAny

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the drop happened in. */
    val view: ViewApi
}

/** Upstream `EventResizeStartStopData`: argument of `eventResizeStart` / `eventResizeStop`. */
external interface EventResizeStartStopData {
    /** The resized event's element. */
    val el: HTMLElement

    /** The resized event. */
    val event: EventApi

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the resize happened in. */
    val view: ViewApi
}

/** Upstream `EventResizeDoneInfo`: argument of `eventResize`. */
external interface EventResizeDoneInfo : EventChangeInfo {
    /** The resized event's element. */
    val el: HTMLElement

    /** How much the start moved. */
    val startDelta: JsAny

    /** How much the end moved. */
    val endDelta: JsAny

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the resize happened in. */
    val view: ViewApi
}

/** Upstream `DropInfo`: argument of `drop`. */
external interface DropInfo : DatePointApi {
    /** The dropped element. */
    val draggedEl: HTMLElement

    /** The originating DOM event. */
    val jsEvent: JsAny

    /** The view the drop happened in. */
    val view: ViewApi
}

/** Upstream `EventReceiveInfo` / `EventLeaveInfo`. */
external interface EventReceiveLeaveData {
    /** The dropped element. */
    val draggedEl: HTMLElement

    /** The event received or left. */
    val event: EventApi

    /** Other instances of the same recurring event. */
    val relatedEvents: Array<EventApi>

    /** Reverts the receive / leave. */
    val revert: () -> Unit

    /** The view the event was dropped onto. */
    val view: ViewApi
}

/** Builds an [EventInput] object. */
fun eventInput(build: EventInput.() -> Unit): EventInput = unsafeJso(build)
