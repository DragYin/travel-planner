package com.example.travelplanner.ui.screens

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

internal data class JourneyTimelineStop(
    val id: String,
    val minuteOfDay: Int,
    val title: String,
    val detail: String? = null,
)

internal enum class JourneyMarker { Upcoming, Current, Passed }

internal data class JourneyTimelineProgress(
    val railPosition: Float = 0f,
    private val activeMinute: Int? = null,
    private val allStopsPassed: Boolean = false,
) {
    fun markerFor(stop: JourneyTimelineStop): JourneyMarker = when {
        allStopsPassed -> JourneyMarker.Passed
        activeMinute == null || stop.minuteOfDay > activeMinute -> JourneyMarker.Upcoming
        stop.minuteOfDay == activeMinute -> JourneyMarker.Current
        else -> JourneyMarker.Passed
    }
}

internal fun journeyTimelineProgress(
    orderedStops: List<JourneyTimelineStop>,
    date: LocalDate?,
    localTime: LocalDateTime?,
): JourneyTimelineProgress {
    if (date == null || localTime == null || localTime.date < date || orderedStops.isEmpty()) {
        return JourneyTimelineProgress()
    }
    if (localTime.date > date) {
        return JourneyTimelineProgress(orderedStops.lastIndex.toFloat(), allStopsPassed = true)
    }

    val minute = localTime.hour * 60 + localTime.minute
    val reachedIndex = orderedStops.indexOfLast { it.minuteOfDay <= minute }
    if (reachedIndex < 0) return JourneyTimelineProgress()

    val reachedMinute = orderedStops[reachedIndex].minuteOfDay
    val nextMinute = orderedStops.getOrNull(reachedIndex + 1)?.minuteOfDay
    if (nextMinute == null) {
        return JourneyTimelineProgress(reachedIndex.toFloat(), reachedMinute, allStopsPassed = minute > reachedMinute)
    }

    // Use the last stop at a shared start time so the next segment always spans a positive interval.
    val elapsedSeconds = (minute - reachedMinute) * 60 + localTime.second
    val segmentSeconds = (nextMinute - reachedMinute) * 60
    return JourneyTimelineProgress(reachedIndex + elapsedSeconds.toFloat() / segmentSeconds, reachedMinute)
}
