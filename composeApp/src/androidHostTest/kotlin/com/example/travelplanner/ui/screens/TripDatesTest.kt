package com.example.travelplanner.ui.screens

import com.example.travelplanner.data.trip.TripSummary
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripDatesTest {
    private val today = 100L

    @Test
    fun newTripStartsTodayOrLater() {
        assertFalse(canTravelOn(99, today, current = null))
        assertTrue(canTravelOn(100, today, current = null))
        assertTrue(canTravelOn(101, today, current = null))
    }

    @Test
    fun startedTripKeepsItsOwnDays() {
        val started = TripSummary(1, "da-lat", 97, 102)
        assertTrue(canTravelOn(97, today, started))
        assertFalse(canTravelOn(96, today, started))
    }
}
