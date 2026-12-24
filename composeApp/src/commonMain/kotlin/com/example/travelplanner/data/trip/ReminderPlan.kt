package com.example.travelplanner.data.trip

import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

private val ReminderTime = LocalTime(9, 0)

/**
 * Time left until 09:00 on the day before departure, on the phone's clock.
 * Returns zero if that moment has passed but the trip has not started, and null from the first day of the trip.
 */
fun reminderDelay(startEpochDay: Long, now: Instant, zone: TimeZone): Duration? {
    val start = LocalDate.fromEpochDays(startEpochDay)
    if (now.toLocalDateTime(zone).date >= start) return null
    val remindAt = start.minus(1, DateTimeUnit.DAY).atTime(ReminderTime).toInstant(zone)
    return (remindAt - now).coerceAtLeast(Duration.ZERO)
}

data class TripReminder(val trip: TripSummary, val delay: Duration)

data class ReminderPlan(val schedule: List<TripReminder>, val cancel: Set<Long>, val hasUpcomingTrip: Boolean)

/**
 * Compares the stored trips with the reminders already handled, given as trip ID to start day.
 * Reading the trip list covers every kind of change, including trips edited or deleted by sync.
 */
fun planReminders(handled: Map<Long, Long>, trips: List<TripSummary>, now: Instant, zone: TimeZone): ReminderPlan {
    val upcoming = trips.mapNotNull { trip ->
        reminderDelay(trip.startEpochDay, now, zone)?.let { TripReminder(trip, it) }
    }
    return ReminderPlan(
        // A reminder that was already shown keeps its entry, so it returns only if the start day changes.
        schedule = upcoming.filter { handled[it.trip.id] != it.trip.startEpochDay },
        cancel = handled.keys - upcoming.mapTo(mutableSetOf()) { it.trip.id },
        hasUpcomingTrip = upcoming.isNotEmpty(),
    )
}
