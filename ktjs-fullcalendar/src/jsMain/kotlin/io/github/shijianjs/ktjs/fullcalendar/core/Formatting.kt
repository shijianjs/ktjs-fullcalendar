package io.github.shijianjs.ktjs.fullcalendar.core

import js.objects.unsafeJso
import kotlin.js.Date
import kotlin.js.JsAny
import kotlin.js.unsafeCast

/**
 * Upstream `NativeDateFormatterOptions` from `@full-ui/headless-calendar`: the `Intl.DateTimeFormat`
 * options plus FullCalendar's extensions.
 *
 * `Intl` accepts both `"numeric"` / `"2-digit"` / `"long"` / `"short"` / `"narrow"` and numbers for
 * the component fields; they are typed as `JsAny?` so both forms stay assignable without giving up
 * the named properties.
 */
external interface NativeDateFormatterOptions {
    /** Year component style. */
    var year: JsAny?

    /** Month component style. */
    var month: JsAny?

    /** Day-of-month component style. */
    var day: JsAny?

    /** Weekday component style. */
    var weekday: JsAny?

    /** Hour component style. */
    var hour: JsAny?

    /** Minute component style. */
    var minute: JsAny?

    /** Second component style. */
    var second: JsAny?

    /** Era component style. */
    var era: JsAny?

    /** 12-hour clock toggle. */
    var hour12: Boolean?

    /** Hour cycle (`"h11"`, `"h12"`, `"h23"`, `"h24"`). */
    var hourCycle: String?

    /** Time zone name style. */
    var timeZoneName: JsAny?

    /** IANA time zone, such as `"UTC"`. */
    var timeZone: String?

    /** Locale passed to `Intl.DateTimeFormat` by FullCalendar's extended options. */
    var locale: String?

    /** Week-number style (`"long"`, `"short"`, `"narrow"`, `"numeric"`). */
    var week: String?

    /** Meridiem style (`"lowercase"`, `"short"`, `"narrow"`, `true`/`false`). */
    var meridiem: JsAny?

    /** Omits `:00` minutes. */
    var omitZeroMinute: Boolean?

    /** Omits commas between parts. */
    var omitCommas: Boolean?

    /** Forces commas between parts. */
    var forceCommas: Boolean?

    /** Omits trailing zero components. */
    var omitTrailing: Boolean?

    /** Weekday justification (`"start"` or `"end"`). */
    var weekdayJustify: String?
}

/** Upstream `FormatRangeOptions`: formatter options plus whether the end is exclusive. */
external interface FormatRangeOptions : NativeDateFormatterOptions {
    /** Treats the end date as exclusive, so the previous unit is shown. */
    var isEndExclusive: Boolean?
}

/** Upstream `ZonedInstant`: one date resolved in the calendar's time zone. */
external interface ZonedInstant {
    /** The date marker. */
    val marker: Date

    /** Epoch milliseconds. */
    val instantMs: Double
}

/** Upstream `ExpandedZonedInstant`: the calendar fields of a date in its time zone. */
external interface ExpandedZonedInstant : ZonedInstant {
    /** UTC offset in minutes. */
    val timeZoneOffset: Double

    /** The calendar fields as an array. */
    val array: Array<Double>

    /** Calendar year. */
    val year: Double

    /** Month number (0-11). */
    val month: Double

    /** Day of month. */
    val day: Double

    /** Hour of day. */
    val hour: Double

    /** Minute of hour. */
    val minute: Double

    /** Second of minute. */
    val second: Double

    /** Millisecond of second. */
    val millisecond: Double
}

/** Upstream `VerboseFormattingData`: what a formatter function receives. */
external interface VerboseFormattingData {
    /** The formatted date. */
    val date: ExpandedZonedInstant

    /** Start of the range being formatted. */
    val start: ExpandedZonedInstant

    /** End of the range, or `null` when formatting a single date. */
    val end: ExpandedZonedInstant?

    /** The calendar's time zone. */
    val timeZone: String

    /** The locale codes in effect. */
    val localeCodes: Array<String>
}

/**
 * Upstream `FormatterInput = NativeDateFormatterOptions | string | FuncDateFormatterFunc`.
 *
 * Build one with the overloads of [FormatterInput]: an options object, a format string
 * (`"HH:mm"`-style tokens), or a formatting function.
 */
external interface FormatterInput

/** Wraps an options object as a [FormatterInput]. */
fun FormatterInput(options: NativeDateFormatterOptions): FormatterInput = options.unsafeCast<FormatterInput>()

/** Wraps a format string (`"HH:mm"`-style tokens) as a [FormatterInput]. */
fun FormatterInput(pattern: String): FormatterInput = pattern.unsafeCast<FormatterInput>()

/** Wraps a formatting function as a [FormatterInput]. */
fun FormatterInput(format: (VerboseFormattingData) -> String): FormatterInput =
    format.unsafeCast<FormatterInput>()

/** Builds a [NativeDateFormatterOptions] object. */
fun dateFormatterOptions(build: NativeDateFormatterOptions.() -> Unit): NativeDateFormatterOptions =
    unsafeJso(build)

/** Builds a [FormatRangeOptions] object. */
fun formatRangeOptions(build: FormatRangeOptions.() -> Unit): FormatRangeOptions = unsafeJso(build)
