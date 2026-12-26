package com.example.travelplanner.data.planning

import kotlinx.datetime.LocalDate

/** A part of the day that is already planned. [minutes] is 0 when the length is not known. */
internal data class BusyTime(val start: Int, val minutes: Int)

internal enum class ActivityTimeWarning { BEFORE_ARRIVAL, FIXED_START, OUTSIDE_HOURS, TIME_TAKEN }

private const val FirstSuggestedStart = 8 * 60
private const val LastSuggestedStart = 23 * 60
private const val SuggestedStartStep = 30

/** Leaves out the activities that do not run on [epochDay]. */
internal fun List<Activity>.openOn(epochDay: Long): List<Activity> {
    val day = LocalDate.fromEpochDays(epochDay).dayOfWeek
    return filter { day !in it.closedOn }
}

/** The fixed start, or else the first free time within the opening hours and not before [notBefore]. */
internal fun suggestedStart(activity: Activity, busy: List<BusyTime>, notBefore: Int = 0): Int {
    activity.fixedStart?.let { return it }
    val starts = (FirstSuggestedStart..LastSuggestedStart step SuggestedStartStep)
        .filter { it >= notBefore && fitsHours(activity, it) }
    return starts.firstOrNull { !overlaps(it, activity.minutes, busy) }
        ?: starts.firstOrNull()
        ?: maxOf(FirstSuggestedStart, notBefore)
}

internal fun timeWarning(
    activity: Activity,
    start: Int,
    busy: List<BusyTime>,
    notBefore: Int = 0,
): ActivityTimeWarning? = when {
    start < notBefore -> ActivityTimeWarning.BEFORE_ARRIVAL
    activity.fixedStart != null && start != activity.fixedStart -> ActivityTimeWarning.FIXED_START
    activity.fixedStart == null && !fitsHours(activity, start) -> ActivityTimeWarning.OUTSIDE_HOURS
    overlaps(start, activity.minutes, busy) -> ActivityTimeWarning.TIME_TAKEN
    else -> null
}

private fun fitsHours(activity: Activity, start: Int) =
    activity.openHours.any { start >= it.first && start + activity.minutes <= it.last }

private fun overlaps(start: Int, minutes: Int, busy: List<BusyTime>) = busy.any {
    // An activity of unknown length still takes up the minute it starts.
    start < it.start + it.minutes.coerceAtLeast(1) && it.start < start + minutes
}

/** True when every typed word is in [name], so "cho dem" finds "Chợ đêm Đà Lạt". */
internal fun matchesSearch(name: String, query: String): Boolean {
    val text = foldForSearch(name)
    return foldForSearch(query).split(' ').all { it in text }
}

private val accentGroups = mapOf(
    'a' to "àáảãạăằắẳẵặâầấẩẫậ",
    'd' to "đ",
    'e' to "èéẻẽẹêềếểễệ",
    'i' to "ìíỉĩị",
    'o' to "òóỏõọôồốổỗộơờớởỡợ",
    'u' to "ùúủũụưừứửữự",
    'y' to "ỳýỷỹỵ",
)
private val plainLetters = accentGroups.flatMap { (plain, accented) -> accented.map { it to plain } }.toMap()

/** Lower case without Vietnamese accents. Also drops accents that a keyboard sends as separate characters. */
internal fun foldForSearch(text: String): String = text.lowercase()
    .filter { it.category != CharCategory.NON_SPACING_MARK }
    .map { plainLetters[it] ?: it }
    .joinToString("")
    .trim()
