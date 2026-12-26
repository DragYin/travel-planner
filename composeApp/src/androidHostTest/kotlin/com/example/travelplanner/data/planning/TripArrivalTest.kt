package com.example.travelplanner.data.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TripArrivalTest {
    private val noonWithRest = TripArrival(minuteOfDay = 12 * 60, restMinutes = 60)
    private val museum = activityCatalog.single { it.id == "da-lat-museum" }

    @Test
    fun arrivalAndRestBecomeTheFirstActivitiesOfDayOne() {
        val activities = noonWithRest.toActivities(100, "Arrive", "Ready")
        assertEquals(listOf(12 * 60, 13 * 60), activities.map { it.minuteOfDay })
        assertTrue(activities.all { it.epochDay == 100L && it.isArrival() })
        assertEquals(13 * 60, activities.readyMinute())
        assertEquals(1, TripArrival(12 * 60, 0).toActivities(100, "Arrive", "Ready").size)
    }

    @Test
    fun templateLeavesOutStopsBeforeTheTravelerIsReady() {
        val stops = selectedJourneyStops(DaLatId, journeyTemplates(DaLatId).first().id, emptyList(), 3)
        val kept = stops.afterArrival(noonWithRest, emptyList())
        assertTrue(kept.size < stops.size)
        assertTrue(kept.filter { it.dayIndex == 0 }.all { it.minuteOfDay >= 13 * 60 })
        assertEquals(stops.filter { it.dayIndex > 0 }, kept.filter { it.dayIndex > 0 })
        assertEquals(stops, stops.afterArrival(null, emptyList()))
    }

    @Test
    fun stopsChosenByTheUserAreMovedInsteadOfRemoved() {
        val early = journeyStops(DaLatId).filter { it.dayIndex == 0 && it.minuteOfDay < 13 * 60 }
        val moved = early.afterArrival(noonWithRest, early.map { it.id })
        assertEquals(early.map { it.id }.toSet(), moved.map { it.id }.toSet())
        assertTrue(moved.all { it.minuteOfDay >= 13 * 60 })
    }

    @Test
    fun suggestedTimeStartsAfterTheArrival() {
        assertEquals(14 * 60, suggestedStart(museum, emptyList(), notBefore = 14 * 60))
        assertEquals(ActivityTimeWarning.BEFORE_ARRIVAL, timeWarning(museum, 9 * 60, emptyList(), notBefore = 14 * 60))
        assertNull(timeWarning(museum, 14 * 60, emptyList(), notBefore = 14 * 60))
    }

    @Test
    fun lateArrivalStaysOnTheSameDay() {
        val late = TripArrival(23 * 60 + 30, 120)
        assertEquals(23 * 60 + 59, late.readyMinute)
        // The museum is closed by then, so the time is only a starting point and shows a warning.
        val start = suggestedStart(museum, emptyList(), late.readyMinute)
        assertEquals(ActivityTimeWarning.OUTSIDE_HOURS, timeWarning(museum, start, emptyList(), late.readyMinute))
    }
}
