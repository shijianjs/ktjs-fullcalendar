package io.github.shijianjs.ktjs.fullcalendar

import io.github.shijianjs.ktjs.fullcalendar.core.BusinessHoursInput
import io.github.shijianjs.ktjs.fullcalendar.core.DateInput
import io.github.shijianjs.ktjs.fullcalendar.core.DurationInput
import io.github.shijianjs.ktjs.fullcalendar.core.FormatterInput
import io.github.shijianjs.ktjs.fullcalendar.core.RRuleInput
import io.github.shijianjs.ktjs.fullcalendar.core.calendarOptions
import io.github.shijianjs.ktjs.fullcalendar.core.dateFormatterOptions
import io.github.shijianjs.ktjs.fullcalendar.core.dateSpanInput
import io.github.shijianjs.ktjs.fullcalendar.core.eventInput
import io.github.shijianjs.ktjs.fullcalendar.core.formatRangeOptions
import io.github.shijianjs.ktjs.fullcalendar.core.toolbar
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlin.js.unsafeCast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import web.dom.document
import io.github.shijianjs.ktjs.fullcalendar.webcomponent.createFullCalendarElement
import io.github.shijianjs.ktjs.fullcalendar.webcomponent.loadClassicThemeStyles
import io.github.shijianjs.ktjs.fullcalendar.webcomponent.webComponentClassicThemePlugin
import io.github.shijianjs.ktjs.fullcalendar.webcomponent.webComponentDayGridPlugin
import io.github.shijianjs.ktjs.fullcalendar.webcomponent.loadSkeletonStyles
import io.github.shijianjs.ktjs.fullcalendar.webcomponent.registerFullCalendarElement
import web.animations.requestAnimationFrame
import web.html.HTMLElement

/** Covers the v7 options, recurring and rrule events, locales-all, interaction types and Draggable. */
class AdvancedWrapperTest {
    private fun mount(): HTMLElement {
        val element = document.createElement("div") as HTMLElement
        document.body.appendChild(element)
        return element
    }

    @Test
    fun newOptionsAndFormattersAreAccepted() {
        val calendar = createCalendar(
            mount(),
            calendarOptions {
                plugins = arrayOf(dayGridPlugin, timeGridPlugin, listPlugin)
                initialView = "dayGridMonth"
                initialDate = DateInput("2026-11-16")
                timeZone = "UTC"
                businessHours = BusinessHoursInput(true)
                hiddenDays = arrayOf(0.0)
                navLinks = true
                eventTimeFormat = FormatterInput("HH:mm")
                slotHeaderFormat = FormatterInput(
                    dateFormatterOptions {
                        hour = "2-digit".asJsAny()
                        minute = "2-digit".asJsAny()
                    },
                )
                headerToolbar = toolbar {
                    start = "title"
                    end = "prev,next today"
                }
            },
        )
        assertEquals("UTC", calendar.getOption("timeZone"))
        assertEquals(true, calendar.getOption("navLinks"))
        assertEquals(1, (calendar.getOption("hiddenDays") as Array<*>).size)
        val formatted = calendar.formatRange(
            DateInput("2026-11-16"),
            DateInput("2026-11-18"),
            formatRangeOptions {
                month = "long".asJsAny()
                day = "numeric".asJsAny()
            },
        )
        assertTrue(formatted.contains("16"), "formatRange: $formatted")
        calendar.destroy()
    }

    @Test
    fun localesAllProvidesLocaleDefinitions() {
        assertTrue(allLocales.isNotEmpty(), "locales-all exports the bundled locale definitions")
        assertTrue(allLocales.any { it.code == "zh-cn" }, "zh-cn is part of locales-all")
        val calendar = createCalendar(
            mount(),
            calendarOptions {
                plugins = arrayOf(dayGridPlugin)
                initialView = "dayGridMonth"
                initialDate = DateInput("2026-11-16")
                locales = allLocales
                locale = "zh-cn"
                timeZone = "UTC"
            },
        )
        assertTrue(calendar.getAvailableLocaleCodes().contains("zh-cn"))
        calendar.destroy()
    }

    @Test
    fun simpleRecurringEventsExpandIntoInstances() {
        val calendar = createCalendar(
            mount(),
            calendarOptions {
                plugins = arrayOf(dayGridPlugin)
                initialView = "dayGridMonth"
                initialDate = DateInput("2026-11-16")
                timeZone = "UTC"
            },
        )
        calendar.addEvent(
            eventInput {
                title = "Standup"
                daysOfWeek = arrayOf(1.0, 3.0)
                startTime = DurationInput("10:00")
                endTime = DurationInput("10:30")
                startRecur = DateInput("2026-11-01")
            },
            null,
        )
        val events = calendar.getEvents()
        assertTrue(events.size > 1, "the recurring event expands to several instances (${events.size})")
        assertTrue(events.all { it.title == "Standup" })
        calendar.destroy()
    }

    @Test
    fun rrulePluginExpandsRecurringEvent() {
        val calendar = createCalendar(
            mount(),
            calendarOptions {
                plugins = arrayOf(dayGridPlugin, rrulePlugin)
                initialView = "dayGridMonth"
                initialDate = DateInput("2026-11-16")
                timeZone = "UTC"
            },
        )
        calendar.addEvent(
            eventInput {
                title = "Weekly sync"
                rrule = RRuleInput("DTSTART:20261102T090000Z\nRRULE:FREQ=WEEKLY;COUNT=3")
                duration = DurationInput("01:00")
            },
            null,
        )
        val events = calendar.getEvents()
        assertEquals(3, events.size)
        assertTrue(events.all { it.title == "Weekly sync" })
        calendar.destroy()
    }

    @Test
    fun selectionTypesViewHelpersAndPlainObjectWork() {
        var selected: String? = null
        var unselected = false
        val calendar = createCalendar(
            mount(),
            calendarOptions {
                plugins = arrayOf(dayGridPlugin, interactionPlugin)
                initialView = "dayGridMonth"
                initialDate = DateInput("2026-11-16")
                selectable = true
                select = { info -> selected = info.startStr }
                unselect = { _ -> unselected = true }
            },
        )
        calendar.select(
            dateSpanInput {
                start = DateInput("2026-11-16")
                end = DateInput("2026-11-18")
                allDay = true
            },
        )
        assertEquals("2026-11-16", selected)
        calendar.unselect()
        assertTrue(unselected)

        val view = calendar.view
        assertNotNull(view.calendar)
        assertNotNull(view.currentStart)
        assertNotNull(view.currentEnd)
        assertTrue(view.activeStart != null && view.activeEnd != null)

        val event = calendar.addEvent(
            eventInput {
                id = "plain"
                title = "Plain"
                start = DateInput("2026-11-17")
            },
            null,
        )!!
        val plain = event.toPlainObject(null)
        assertEquals("plain", plain.id)
        assertEquals("Plain", plain.title)

        var triggered: Any? = null
        val handler: (JsAny) -> Unit = { triggered = it }
        calendar.on("eventClick", handler)
        calendar.trigger("eventClick", "dummy".asJsAny())
        assertEquals("dummy", triggered)
        calendar.off("eventClick", handler)
        calendar.destroy()
    }

    @Test
    fun webComponentRegistersAndRendersThroughShadowDom(): JsAny =
        registerFullCalendarElement().then {
            loadSkeletonStyles().then {
                loadClassicThemeStyles().then {
                val element = createFullCalendarElement()
                    document.body.appendChild(element)
                    element.options = calendarOptions {
                        plugins = arrayOf(webComponentDayGridPlugin, webComponentClassicThemePlugin)
                        initialView = "dayGridMonth"
                        initialDate = DateInput("2026-11-16")
                    }
                    val api = element.getApi()
                    assertNotNull(api)
                    assertEquals("dayGridMonth", api.view.type)
                    nextFrame().then {
                        assertNotNull(element.shadowRoot)
                        assertTrue(
                            element.shadowRoot!!.querySelectorAll("*").length > 0,
                            "the shadow root renders the calendar",
                        )
                        element.options = null
                        element.remove()
                        Unit
                    }
                }
            }.unsafeCast<JsAny>()
        }

    @Test
    fun draggableWrapExternalElement() {
        val element = document.createElement("div") as HTMLElement
        document.body.appendChild(element)
        val instance = draggable(
            element,
            externalDraggableSettings {
                eventData = eventInput {
                    title = "Drag me"
                    duration = DurationInput("01:00")
                }
            },
        )
        assertNotNull(instance.dragging)
        instance.destroy()
        element.remove()
    }
}

private fun Any.asJsAny(): JsAny = unsafeCast<JsAny>()

private fun nextFrame(): Promise<Unit> = Promise { resolve, _ -> requestAnimationFrame { resolve(Unit) } }
