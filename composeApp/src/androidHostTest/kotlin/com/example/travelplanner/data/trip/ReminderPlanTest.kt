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
        val plan = plan(queued = mapOf(1L to departure, 2L to departure), trips = trips)
        assertEquals(listOf(2L, 3L), plan.schedule.map { it.trip.id })
        assertTrue(plan.cancel.isEmpty())
        assertTrue(plan.hasUpcomingTrip)
    }

    @Test
    fun deletedTripsAndTripsMovedIntoThePastAreCancelled() {
        val plan = plan(
            queued = mapOf(1L to departure),
            shown = mapOf(2L to departure),
            trips = listOf(trip(2, departure - 30)),
        )
        assertTrue(plan.schedule.isEmpty())
        assertEquals(setOf(1L, 2L), plan.cancel)
        assertFalse(plan.hasUpcomingTrip)
    }

    @Test
    fun reminderThatNeverReachedTheQueueIsScheduledOnTheNextUpdate() {
        // The app closed after the trip was saved. Nothing is queued and nothing was shown.
        val plan = plan(trips = listOf(trip(1, departure)))
        assertEquals(listOf(1L), plan.schedule.map { it.trip.id })
    }

    @Test
    fun reminderAlreadyShownReturnsOnlyWhenTheTripMoves() {
        val shown = mapOf(1L to departure)
        assertTrue(plan(shown = shown, trips = listOf(trip(1, departure))).schedule.isEmpty())

        val moved = listOf(trip(1, departure + 7))
        assertEquals(listOf(1L), plan(shown = shown, trips = moved).schedule.map { it.trip.id })
        // The new reminder waits in the queue while the old day is still recorded as shown.
        assertTrue(plan(queued = mapOf(1L to departure + 7), shown = shown, trips = moved).schedule.isEmpty())
    }

    @Test
    fun tagsCarryTheTripAndIgnoreOtherWork() {
        assertEquals(12L to departure, parseReminderTag(reminderTag(12, departure)))
        val others = listOf("com.example.TripReminderWorker", "trip-reminder:guest", "reminder:1", "reminder:1:x")
        for (tag in others) assertNull(tag, parseReminderTag(tag))
    }

    private fun trip(id: Long, start: Long) = TripSummary(id, "da-lat", start, start + 2)

    private fun plan(
        queued: Map<Long, Long> = emptyMap(),
        shown: Map<Long, Long> = emptyMap(),
        trips: List<TripSummary>,
    ) = planReminders(queued, shown, trips, Instant.parse("2027-01-05T10:00:00+07:00"), vietnam)
}
