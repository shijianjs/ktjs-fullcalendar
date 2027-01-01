package io.github.shijianjs.ktjs.fullcalendar.webcomponent

import kotlin.js.JsAny
import kotlin.js.JsModule
import kotlin.js.JsName

/*
 * `@fullcalendar/web-component` bundles its own copy of the FullCalendar core and plugins (see its
 * `chunks/`); a `FullCalendarElement` only accepts plugin values from that copy. The values below
 * are the web-component subpath re-exports, paired with the `<full-calendar>` element.
 */

/** `@fullcalendar/web-component/daygrid`. */
@JsModule("@fullcalendar/web-component/daygrid")
external object WebComponentDayGridModule {
    /** The day grid plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/timegrid`. */
@JsModule("@fullcalendar/web-component/timegrid")
external object WebComponentTimeGridModule {
    /** The time grid plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/list`. */
@JsModule("@fullcalendar/web-component/list")
external object WebComponentListModule {
    /** The list plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/multimonth`. */
@JsModule("@fullcalendar/web-component/multimonth")
external object WebComponentMultiMonthModule {
    /** The multi-month plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/interaction`. */
@JsModule("@fullcalendar/web-component/interaction")
external object WebComponentInteractionModule {
    /** The interaction plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/themes/classic`. */
@JsModule("@fullcalendar/web-component/themes/classic")
external object WebComponentClassicThemeModule {
    /** The classic theme plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/themes/monarch`. */
@JsModule("@fullcalendar/web-component/themes/monarch")
external object WebComponentMonarchThemeModule {
    /** The monarch theme plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/themes/breezy`. */
@JsModule("@fullcalendar/web-component/themes/breezy")
external object WebComponentBreezyThemeModule {
    /** The breezy theme plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/themes/forma`. */
@JsModule("@fullcalendar/web-component/themes/forma")
external object WebComponentFormaThemeModule {
    /** The forma theme plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/themes/pulse`. */
@JsModule("@fullcalendar/web-component/themes/pulse")
external object WebComponentPulseThemeModule {
    /** The pulse theme plugin value of the web-component bundle. */
    @JsName("default")
    val plugin: JsAny
}

/** `@fullcalendar/web-component/all`: the element with all five view plugins forced on. */
@JsModule("@fullcalendar/web-component/all")
external object WebComponentAllModule {
    /** The `FullCalendarElement` class with all plugins forced. */
    @JsName("default")
    val fullCalendarElementConstructor: JsAny

    /** The forced plugin array. */
    @JsName("plugins")
    val plugins: Array<JsAny>
}

/** The web-component day grid plugin. */
val webComponentDayGridPlugin: JsAny get() = WebComponentDayGridModule.plugin

/** The web-component time grid plugin. */
val webComponentTimeGridPlugin: JsAny get() = WebComponentTimeGridModule.plugin

/** The web-component list plugin. */
val webComponentListPlugin: JsAny get() = WebComponentListModule.plugin

/** The web-component multi-month plugin. */
val webComponentMultiMonthPlugin: JsAny get() = WebComponentMultiMonthModule.plugin

/** The web-component interaction plugin. */
val webComponentInteractionPlugin: JsAny get() = WebComponentInteractionModule.plugin

/** The web-component classic theme plugin. */
val webComponentClassicThemePlugin: JsAny get() = WebComponentClassicThemeModule.plugin

/** The web-component monarch theme plugin. */
val webComponentMonarchThemePlugin: JsAny get() = WebComponentMonarchThemeModule.plugin

/** The web-component breezy theme plugin. */
val webComponentBreezyThemePlugin: JsAny get() = WebComponentBreezyThemeModule.plugin

/** The web-component forma theme plugin. */
val webComponentFormaThemePlugin: JsAny get() = WebComponentFormaThemeModule.plugin

/** The web-component pulse theme plugin. */
val webComponentPulseThemePlugin: JsAny get() = WebComponentPulseThemeModule.plugin

/** Creates an `<full-calendar>` element that already has every view plugin forced on. */
fun createWebComponentAllElement(): FullCalendarElement =
    newFullCalendarElement(WebComponentAllModule.fullCalendarElementConstructor)
