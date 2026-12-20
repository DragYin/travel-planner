package com.example.travelplanner.ui.screens

import com.example.travelplanner.ui.screens.JourneyMarker.Current
import com.example.travelplanner.ui.screens.JourneyMarker.Passed
import com.example.travelplanner.ui.screens.JourneyMarker.Upcoming
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class JourneyTimelineProgressTest {
    private val date = LocalDate(2026, 12, 1)
    private val route = listOf(
        JourneyTimelineStop("town", 9 * 60, "Town"),
        JourneyTimelineStop("lake", 11 * 60 + 30, "Lake"),
        JourneyTimelineStop("station", 15 * 60, "Station"),
    )

    @Test
    fun previewsAndFutureTripsStayUnlit() {
        val unlit = listOf(Upcoming, Upcoming, Upcoming)
        assertProgress("2026-12-01T12:00", 0f, unlit, tripDate = null)
        assertProgress(null, 0f, unlit)
        assertProgress("2026-11-30T23:59:59", 0f, unlit)
        assertProgress("2026-12-01T08:59:59", 0f, unlit)
    }

    @Test
    fun railFollowsElapsedTimeBetweenUnevenlySpacedStops() {
        val first = listOf(Current, Upcoming, Upcoming)
        val second = listOf(Passed, Current, Upcoming)
        assertProgress("2026-12-01T09:00", 0f, first)
        assertProgress("2026-12-01T10:15", 0.5f, first)
        assertProgress("2026-12-01T11:29:59", 8999f / 9000f, first)
        assertProgress("2026-12-01T11:30", 1f, second)
        assertProgress("2026-12-01T13:15", 1.5f, second)
    }

    @Test
    fun lastStopStaysCurrentForItsScheduledMinute() {
        assertProgress("2026-12-01T15:00", 2f, listOf(Passed, Passed, Current))
        assertProgress("2026-12-01T15:00:59", 2f, listOf(Passed, Passed, Current))
        assertProgress("2026-12-01T15:01", 2f, listOf(Passed, Passed, Passed))
        assertProgress("2026-12-02T00:00", 2f, listOf(Passed, Passed, Passed))
    }

    @Test
    fun stopsAtTheSameMinuteLightTogether() {
        val simultaneous = listOf(route[0], route[1].copy(minuteOfDay = 9 * 60), route[2])
        assertProgress("2026-12-01T09:00", 1f, listOf(Current, Current, Upcoming), simultaneous)
        assertProgress("2026-12-01T12:00", 1.5f, listOf(Current, Current, Upcoming), simultaneous)
    }

    @Test
    fun daysWithoutSegmentsKeepTheRailAtZero() {
        assertProgress("2026-12-01T09:00", 0f, emptyList(), emptyList())
        assertProgress("2026-12-01T09:00", 0f, listOf(Current), route.take(1))
    }

    private fun assertProgress(
        time: String?,
        position: Float,
        markers: List<JourneyMarker>,
        stops: List<JourneyTimelineStop> = route,
        tripDate: LocalDate? = date,
    ) {
        val progress = journeyTimelineProgress(stops, tripDate, time?.let { LocalDateTime.parse(it) })
        assertEquals(time, position, progress.railPosition, 0.00001f)
        assertEquals(time, markers, stops.map(progress::markerFor))
    }
}
