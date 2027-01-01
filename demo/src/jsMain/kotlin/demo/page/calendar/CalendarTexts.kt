package demo.page.calendar

import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class CalendarTexts(
    override val i18nLang: Lang,
    /** The engine's own locale for this language: the date and the weekday names come from it, not from the strings above. */
    val locale: String,
    val title: String,
    val summary: String,
    val calendarHeading: String,
    val hint: String,
    /** The readout's prefix: `Current view`. */
    val view: String,
    val themeLabel: String,
    val paletteLabel: String,
    val addEventLabel: String,
    val newEventTitle: String,
) : Localized
