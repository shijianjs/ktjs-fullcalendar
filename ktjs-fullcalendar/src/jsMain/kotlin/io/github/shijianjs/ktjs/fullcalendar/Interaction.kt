package io.github.shijianjs.ktjs.fullcalendar

import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.html.HTMLElement

/** Upstream `ExternalDraggableSettings`: options for [draggable]. */
external interface ExternalDraggableSettings {
    /** Event data (or a generator returning it) carried by the dragged element. */
    var eventData: JsAny?

    /** Selector of the draggable child items; the whole element when omitted. */
    var itemSelector: String?

    /** Minimum mouse movement before a drag starts. */
    var minDistance: Double?

    /** Long-press delay for touch dragging. */
    var longPressDelay: Double?

    /** Element the drag mirror is appended to. */
    var appendTo: HTMLElement?
}

/** Upstream `ExternalDraggable` (exported as `Draggable`): makes an element draggable into a calendar. */
external interface Draggable {
    /** The underlying element-dragging instance. */
    val dragging: JsAny

    /** The settings the draggable was created with. */
    val settings: ExternalDraggableSettings?

    /** Destroys the draggable and removes its listeners. */
    fun destroy()

    /** Handles a pointer-down on the element. */
    fun handlePointerDown(ev: JsAny)

    /** Handles the start of a drag. */
    fun handleDragStart(ev: JsAny)
}

/** Upstream `ThirdPartyDraggableSettings`: options for [thirdPartyDraggable]. */
external interface ThirdPartyDraggableSettings {
    /** Event data (or a generator returning it) carried by the dragged element. */
    var eventData: JsAny?

    /** Selector of the draggable items. */
    var itemSelector: String?

    /** Selector of the mirror element. */
    var mirrorSelector: String?
}

/** Upstream `ThirdPartyDraggable`: bridges a third-party drag library to a calendar. */
external interface ThirdPartyDraggable {
    /** The underlying element-dragging instance. */
    val dragging: JsAny

    /** Destroys the bridge and removes its listeners. */
    fun destroy()
}

/** Builds an [ExternalDraggableSettings] object. */
fun externalDraggableSettings(build: ExternalDraggableSettings.() -> Unit): ExternalDraggableSettings =
    unsafeJso(build)

/** Builds a [ThirdPartyDraggableSettings] object. */
fun thirdPartyDraggableSettings(build: ThirdPartyDraggableSettings.() -> Unit): ThirdPartyDraggableSettings =
    unsafeJso(build)

/** Creates a `Draggable` on [element] (upstream `new Draggable(element, settings?)`). */
fun draggable(element: HTMLElement, settings: ExternalDraggableSettings? = null): Draggable =
    (if (settings == null) {
        newDraggable(InteractionModule.draggableConstructor, element)
    } else {
        newDraggableWithSettings(InteractionModule.draggableConstructor, element, settings)
    }).unsafeCast<Draggable>()

/** Creates a `ThirdPartyDraggable` (upstream `new ThirdPartyDraggable(containerOrSettings?, settings?)`). */
fun thirdPartyDraggable(
    settings: ThirdPartyDraggableSettings? = null,
    container: JsAny? = null,
): ThirdPartyDraggable {
    val constructor = InteractionModule.thirdPartyDraggableConstructor
    val result: JsAny = when {
        container != null && settings != null -> newThirdPartyDraggable(constructor, container, settings)
        container != null -> newThirdPartyDraggableOne(constructor, container)
        settings != null -> newThirdPartyDraggableOne(constructor, settings)
        else -> newThirdPartyDraggableEmpty(constructor)
    }
    return result.unsafeCast<ThirdPartyDraggable>()
}

private val newDraggable: (JsAny, HTMLElement) -> JsAny =
    js("(constructor, element) => new constructor(element)")

private val newDraggableWithSettings: (JsAny, HTMLElement, ExternalDraggableSettings) -> JsAny =
    js("(constructor, element, settings) => new constructor(element, settings)")

private val newThirdPartyDraggableEmpty: (JsAny) -> JsAny =
    js("(constructor) => new constructor()")

private val newThirdPartyDraggableOne: (JsAny, JsAny) -> JsAny =
    js("(constructor, first) => new constructor(first)")

private val newThirdPartyDraggable: (JsAny, JsAny, JsAny) -> JsAny =
    js("(constructor, first, second) => new constructor(first, second)")
