package io.github.shijianjs.ktjs.fullcalendar.core

import js.objects.unsafeJso

/**
 * Upstream `LocaleInput`: a locale definition — every [CalendarOptions] field it may override plus
 * the required [code].
 */
external interface LocaleInput : CalendarOptions {
    /** Locale code, such as `"zh-cn"` or `"en-gb"`. */
    var code: String
}

/** Builds a [LocaleInput] object from a locale code and overrides. */
fun localeInput(code: String, build: LocaleInput.() -> Unit = {}): LocaleInput =
    unsafeJso<LocaleInput> {
        this.code = code
        build()
    }
