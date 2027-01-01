package demo.page.calendar

import io.github.shijianjs.ktjs.fullcalendar.breezyThemePlugin
import io.github.shijianjs.ktjs.fullcalendar.classicThemePlugin
import io.github.shijianjs.ktjs.fullcalendar.formaThemePlugin
import io.github.shijianjs.ktjs.fullcalendar.monarchThemePlugin
import io.github.shijianjs.ktjs.fullcalendar.pulseThemePlugin
import kotlin.js.JsAny

/**
 * One of the five themes FullCalendar ships, with the palettes its stylesheet folder carries.
 *
 * The palette names double as the CSS scope class the demo's `calendarStyles` task writes into
 * each palette sheet (`fc-palette-<theme>-<palette>`), so the choice can live on the calendar root.
 */
internal class CalendarTheme(
    val id: String,
    val palettes: List<String>,
    val defaultPalette: String,
    val plugin: JsAny,
)

internal val calendarThemes: List<CalendarTheme> = listOf(
    CalendarTheme("forma", listOf("blue", "green", "purple", "red"), "blue", formaThemePlugin),
    CalendarTheme("monarch", listOf("blue", "green", "purple", "red", "yellow"), "purple", monarchThemePlugin),
    CalendarTheme("breezy", listOf("amber", "emerald", "indigo", "rose"), "indigo", breezyThemePlugin),
    CalendarTheme("pulse", listOf("blue", "green", "purple", "red"), "blue", pulseThemePlugin),
    CalendarTheme("classic", listOf("classic"), "classic", classicThemePlugin),
)

/** The palette scope class for the calendar root: `fc-palette-classic` or `fc-palette-<theme>-<palette>`. */
internal fun CalendarTheme.paletteClass(palette: String): String =
    if (id == "classic") "fc-palette-classic" else "fc-palette-$id-$palette"
