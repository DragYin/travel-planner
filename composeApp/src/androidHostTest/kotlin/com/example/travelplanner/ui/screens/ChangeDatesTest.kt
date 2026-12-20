package com.example.travelplanner.ui.screens

import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.data.trip.TripSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChangeDatesTest {
    private val first = TripActivity("a", 100, 450, "Town")
    private val last = TripActivity("b", 102, 1020, "Đồi chè")
    private val trip = TripPlan(TripSummary(4, "munnar", 100, 103), listOf(first, last))

    @Test
    fun movingEarlierOrLaterPreservesOffsetsTimesTitlesAndIds() {
        assertEquals(
            listOf(first.copy(epochDay = 98), last.copy(epochDay = 100)),
            trip.shiftedActivities(98, 101),
        )
        assertEquals(
            listOf(first.copy(epochDay = 140), last.copy(epochDay = 142)),
            trip.shiftedActivities(140, 150),
        )
    }

    @Test
    fun onlyUnusedTrailingDaysCanBeRemoved() {
        assertEquals(trip.activities, trip.shiftedActivities(100, 102))
        assertNull(trip.shiftedActivities(100, 101))
        assertNull(trip.shiftedActivities(101, 102))
        assertNull(trip.shiftedActivities(102, 102))
    }

    @Test
    fun emptyPlansCanBecomeDayTripsButNeverEndBeforeTheyStart() {
        val empty = trip.copy(activities = emptyList())
        assertEquals(emptyList<TripActivity>(), empty.shiftedActivities(55, 55))
        assertNull(empty.shiftedActivities(56, 55))
        assertEquals(listOf(first), trip.copy(activities = listOf(first)).shiftedActivities(100, 100))
    }
}
