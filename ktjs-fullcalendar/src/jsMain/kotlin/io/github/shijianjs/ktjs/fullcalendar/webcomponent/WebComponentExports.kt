package io.github.shijianjs.ktjs.fullcalendar.webcomponent

import kotlin.js.JsAny
import kotlin.js.JsModule
import kotlin.js.JsName

/** `@fullcalendar/web-component`: the `FullCalendarElement` class value. */
@JsModule("@fullcalendar/web-component")
external object WebComponentModule {
    /** The `FullCalendarElement` class value. */
    @JsName("FullCalendarElement")
    val fullCalendarElementConstructor: JsAny

    /** The default export, which is the same class. */
    @JsName("default")
    val defaultConstructor: JsAny
}
