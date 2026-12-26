package com.example.travelplanner.data.planning

private const val Noon = 12 * 60
private const val Dusk = 18 * 60
private const val Midnight = 24 * 60

/**
 * The user picks a part of the day before adding an activity, so the app knows when they want to go.
 * [firstStart] is the first suggested time and [end] is where the next part begins.
 */
internal enum class DayPart(val firstStart: Int, val end: Int) {
    MORNING(8 * 60, Noon),
    AFTERNOON(13 * 60, Dusk),
    EVENING(18 * 60 + 30, Midnight),
    ;

    companion object {
        fun of(minuteOfDay: Int): DayPart = entries.first { minuteOfDay < it.end }
    }
}

/** The activities that can start in [part], after the traveler is ready. */
internal fun List<Activity>.startingIn(part: DayPart, ready: Int): List<Activity> = filter {
    val start = suggestedStart(it, emptyList(), maxOf(part.firstStart, ready))
    start >= ready && DayPart.of(start) == part && timeWarning(it, start, emptyList()) == null
}

/** A free time in [part], or any other free time when the activity does not fit there. */
internal fun suggestedStartIn(part: DayPart, activity: Activity, busy: List<BusyTime>, ready: Int): Int {
    val start = suggestedStart(activity, busy, maxOf(part.firstStart, ready))
    return if (timeWarning(activity, start, busy, ready) == null) start else suggestedStart(activity, busy, ready)
}

/** The time shown before anything is picked: after the last activity in [part]. */
internal fun openTimeIn(part: DayPart, busy: List<BusyTime>, ready: Int): Int {
    val start = maxOf(part.firstStart, ready)
    val lastEnd = busy.filter { DayPart.of(it.start) == part }.maxOfOrNull { it.start + it.minutes } ?: start
    return maxOf(start, lastEnd).takeIf { it < part.end } ?: part.firstStart
}
