package demo.page.calendar

import kotlin.js.Date

/**
 * The event set the official FullCalendar homepage/demos use, ported from fullcalendar.io.
 *
 * The generator keeps the upstream shape: one filled "current week" plus three repeating week
 * templates that roll across the previous six and next ten weeks. Times are plain local strings
 * interpreted in the calendar's `UTC` time zone, exactly as the official demo does, so the month
 * grid reads the same on any machine.
 */
internal data class DemoEvent(
    val id: String,
    val title: String,
    val start: String,
    val end: String,
    val allDay: Boolean,
    val tone: Int,
)

private class DemoEventDef(
    val title: String,
    val tone: Int,
    val startSlot: String,
    val endSlot: String,
) {
    val startWeekday: Int get() = startSlot.substringBefore(' ').toInt()
}

private fun def(title: String, tone: Int, startSlot: String, endSlot: String): DemoEventDef =
    DemoEventDef(title, tone, startSlot, endSlot)

private val BASE_WEEK: List<DemoEventDef> = listOf(
    def("On-call handoff", 3, "0 10:00", "0 10:30"),
    def("Standup", 2, "1 09:00", "1 09:30"),
    def("Design review", 1, "1 11:00", "1 12:00"),
    def("1:1 Priya", 3, "1 14:00", "1 14:30"),
    def("Standup", 2, "2 09:00", "2 09:30"),
    def("Sprint planning", 1, "2 10:00", "2 11:30"),
    def("Customer call", 3, "2 15:00", "2 16:00"),
    def("Standup", 2, "3 09:00", "3 09:30"),
    def("Architecture", 1, "3 13:00", "3 14:30"),
    def("Release freeze", 1, "3", "6"),
    def("Standup", 2, "4 09:00", "4 09:30"),
    def("Board deck", 1, "4 09:30", "4 11:00"),
    def("Interview · platform", 3, "4 13:00", "4 14:00"),
    def("1:1 Dev", 2, "4 13:30", "4 14:30"),
    def("Retro", 1, "4 16:00", "4 17:00"),
    def("Standup", 2, "5 09:00", "5 09:30"),
    def("Release window", 1, "5 10:00", "5 12:00"),
    def("Demo", 3, "5 15:00", "5 15:45"),
)

private val CLASH_EVENTS: List<DemoEventDef> = listOf(
    def("Hiring debrief", 2, "4 13:15", "4 14:00"),
    def("Offer call", 3, "4 13:30", "4 14:15"),
)

private val REPEATING_WEEK: List<DemoEventDef> = listOf(
    def("Standup", 2, "1 09:00", "1 09:30"),
    def("Standup", 2, "2 09:00", "2 09:30"),
    def("Sprint planning", 1, "2 10:00", "2 11:30"),
    def("Standup", 2, "3 09:00", "3 09:30"),
    def("1:1 Priya", 3, "3 14:00", "3 14:30"),
    def("Standup", 2, "4 09:00", "4 09:30"),
    def("Standup", 2, "5 09:00", "5 09:30"),
    def("Retro", 1, "5 16:00", "5 17:00"),
)

private val WEEK_PATTERNS: List<List<DemoEventDef>> = listOf(
    REPEATING_WEEK,
    REPEATING_WEEK.filter { it.title != "1:1 Priya" } +
        listOf(def("Quarter close", 1, "2 13:00", "2 15:00"), def("Offsite", 3, "4", "6")),
    REPEATING_WEEK + def("Roadmap", 1, "2", "3"),
)

private val QUIET_SKIP_WEEKDAYS: List<Set<Int>> = listOf(setOf(3), setOf(1, 3), setOf(1, 4))

/** Builds the official demo event list around [today]. */
internal fun officialDemoEvents(
    today: Date = Date(),
    clash: Boolean = true,
    quiet: Boolean = true,
): List<DemoEvent> {
    val base = if (clash) BASE_WEEK + CLASH_EVENTS else BASE_WEEK
    val weeks = WEEK_PATTERNS.mapIndexed { index, pattern ->
        if (quiet) pattern.filter { it.startWeekday !in QUIET_SKIP_WEEKDAYS[index] } else pattern
    }
    val result = mutableListOf<DemoEvent>()
    for (weekOffset in -6..10) {
        val week = if (weekOffset == 0) {
            base
        } else {
            weeks[floorMod(weekOffset - 1, weeks.size)]
        }
        week.forEachIndexed { index, event ->
            val sunday = sundayOf(today, weekOffset)
            val start = dateTimeOf(sunday, event.startSlot)
            val end = dateTimeOf(sunday, event.endSlot)
            result += DemoEvent(
                id = "ev-$weekOffset-$index",
                title = event.title,
                start = start,
                end = end,
                allDay = !event.startSlot.contains(' '),
                tone = event.tone,
            )
        }
    }
    return result
}

private fun sundayOf(date: Date, weekOffset: Int): Date =
    localDate(date.getFullYear(), date.getMonth(), date.getDate() + weekOffset * 7 - date.getDay())

private fun dateTimeOf(sunday: Date, slot: String): String {
    val parts = slot.split(' ')
    val day = localDate(sunday.getFullYear(), sunday.getMonth(), sunday.getDate() + parts[0].toInt())
    val datePart = isoDate(day)
    return if (parts.size > 1) "${datePart}T${parts[1]}:00" else datePart
}

internal fun isoDate(date: Date): String {
    val month = (date.getMonth() + 1).toString().padStart(2, '0')
    val day = date.getDate().toString().padStart(2, '0')
    return "${date.getFullYear()}-$month-$day"
}

private fun localDate(year: Int, monthIndex: Int, dayOfMonth: Int): Date =
    newLocalDate(year, monthIndex, dayOfMonth)

private val newLocalDate: (Int, Int, Int) -> Date = js("(year, month, day) => new Date(year, month, day)")

private fun floorMod(value: Int, mod: Int): Int = ((value % mod) + mod) % mod
