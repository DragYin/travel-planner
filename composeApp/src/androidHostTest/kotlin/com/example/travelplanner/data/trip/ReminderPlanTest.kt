package com.example.travelplanner.data.trip

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPlanTest {
    private val vietnam = TimeZone.of("Asia/Ho_Chi_Minh")
    private val departure = LocalDate(2027, 1, 10).toEpochDays()

    @Test
    fun remindsAtNineOnTheDayBeforeDeparture() {
        assertEquals(24.hours, reminderDelay(departure, Instant.parse("2027-01-08T09:00:00+07:00"), vietnam))
        assertEquals(1.hours, reminderDelay(departure, Instant.parse("2027-01-09T08:00:00+07:00"), vietnam))
    }

    @Test
    fun remindsRightAwayWhenTheTripIsSavedLateAndNeverAfterItStarts() {
        assertEquals(Duration.ZERO, reminderDelay(departure, Instant.parse("2027-01-09T23:59:00+07:00"), vietnam))
        assertNull(reminderDelay(departure, Instant.parse("2027-01-10T00:00:00+07:00"), vietnam))
        assertNull(reminderDelay(departure, Instant.parse("2027-02-01T09:00:00+07:00"), vietnam))
    }

    @Test
    fun newAndMovedTripsAreScheduledAndUnchangedTripsAreLeftAlone() {
        val trips = listOf(trip(1, departure), trip(2, departure + 5), trip(3, departure + 9))
        val plan = plan(mapOf(1L to departure, 2L to departure), trips)
        assertEquals(listOf(2L, 3L), plan.schedule.map { it.trip.id })
        assertTrue(plan.cancel.isEmpty())
        assertTrue(plan.hasUpcomingTrip)
    }

    @Test
    fun deletedTripsAndTripsMovedIntoThePastAreCancelled() {
        val plan = plan(mapOf(1L to departure, 2L to departure), listOf(trip(2, departure - 30)))
        assertTrue(plan.schedule.isEmpty())
        assertEquals(setOf(1L, 2L), plan.cancel)
        assertFalse(plan.hasUpcomingTrip)
    }

    private fun trip(id: Long, start: Long) = TripSummary(id, "da-lat", start, start + 2)

    private fun plan(handled: Map<Long, Long>, trips: List<TripSummary>) =
        planReminders(handled, trips, Instant.parse("2027-01-05T10:00:00+07:00"), vietnam)
}
