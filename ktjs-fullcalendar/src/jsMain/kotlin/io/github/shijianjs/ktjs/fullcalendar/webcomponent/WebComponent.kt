package io.github.shijianjs.ktjs.fullcalendar.webcomponent

import io.github.shijianjs.ktjs.fullcalendar.core.Calendar
import io.github.shijianjs.ktjs.fullcalendar.core.CalendarOptions
import kotlin.js.JsAny
import kotlin.js.Promise
import web.html.HTMLElement

/*
 * `@fullcalendar/web-component` exposes the same FullCalendar as a custom element:
 * `<full-calendar>` renders the calendar inside an open Shadow DOM, takes its options through the
 * `options` property (or the JSON `options` attribute) and returns the vanilla [Calendar] from
 * `getApi()`. Styles are injected into the shadow root by side-effect style modules, so callers load
 * the skeleton and the chosen theme's styles before creating the element.
 */

/**
 * Upstream `class FullCalendarElement`: the `<full-calendar>` custom element.
 *
 * Register the tag with [registerFullCalendarElement] before creating one.
 */
external open class FullCalendarElement : HTMLElement {
    /** The options object; assigning replaces the options and re-renders, `null` destroys the calendar. */
    var options: CalendarOptions?

    /** The underlying [Calendar] API, or `null` before options are set. */
    fun getApi(): Calendar?
}

/**
 * Registers `<full-calendar>` (upstream `import '@fullcalendar/web-component/global'`).
 *
 * The module is side-effect-only, so Kotlin/JS loads it with a dynamic `import()`; await the
 * returned promise before creating elements.
 */
fun registerFullCalendarElement(): Promise<JsAny> = js("import('@fullcalendar/web-component/global')")

/**
 * Creates a `<full-calendar>` element (the tag must already be registered).
 *
 * Append it to the DOM first, then assign [FullCalendarElement.options]: connecting the element
 * later would run upstream's `connectedCallback`, which resets options that were set while detached.
 */
fun createFullCalendarElement(): FullCalendarElement =
    newFullCalendarElement(WebComponentModule.fullCalendarElementConstructor)

/** Loads the shadow-DOM skeleton styles (upstream `@fullcalendar/web-component/skeleton.styles`). */
fun loadSkeletonStyles(): Promise<JsAny> = js("import('@fullcalendar/web-component/skeleton.styles')")

/** Loads the classic theme styles (upstream `@fullcalendar/web-component/themes/classic/theme.styles`). */
fun loadClassicThemeStyles(): Promise<JsAny> =
    js("import('@fullcalendar/web-component/themes/classic/theme.styles')")

/** Loads the monarch theme styles (upstream `@fullcalendar/web-component/themes/monarch/theme.styles`). */
fun loadMonarchThemeStyles(): Promise<JsAny> =
    js("import('@fullcalendar/web-component/themes/monarch/theme.styles')")

/** Loads the breezy theme styles (upstream `@fullcalendar/web-component/themes/breezy/theme.styles`). */
fun loadBreezyThemeStyles(): Promise<JsAny> =
    js("import('@fullcalendar/web-component/themes/breezy/theme.styles')")

/** Loads the forma theme styles (upstream `@fullcalendar/web-component/themes/forma/theme.styles`). */
fun loadFormaThemeStyles(): Promise<JsAny> =
    js("import('@fullcalendar/web-component/themes/forma/theme.styles')")

/** Loads the pulse theme styles (upstream `@fullcalendar/web-component/themes/pulse/theme.styles`). */
fun loadPulseThemeStyles(): Promise<JsAny> =
    js("import('@fullcalendar/web-component/themes/pulse/theme.styles')")

internal val newFullCalendarElement: (JsAny) -> FullCalendarElement =
    js("(constructor) => new constructor()")
