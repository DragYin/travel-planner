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

private const val ReminderTagPrefix = "reminder:"

/** WorkManager does not return the input of queued work, so a tag carries the trip and its start day. */
fun reminderTag(tripId: Long, startEpochDay: Long) = "$ReminderTagPrefix$tripId:$startEpochDay"

/** Trip ID to start day, or null for any other tag. */
fun parseReminderTag(tag: String): Pair<Long, Long>? {
    if (!tag.startsWith(ReminderTagPrefix)) return null
    val fields = tag.removePrefix(ReminderTagPrefix).split(':').map { it.toLongOrNull() ?: return null }
    return if (fields.size == 2) fields[0] to fields[1] else null
}

/**
 * Compares the stored trips with the reminders that are [queued] in WorkManager and those already [shown],
 * both given as trip ID to start day.
 * Reading the trip list covers every kind of change, including trips edited or deleted by sync.
 */
fun planReminders(
    queued: Map<Long, Long>,
    shown: Map<Long, Long>,
    trips: List<TripSummary>,
    now: Instant,
    zone: TimeZone,
): ReminderPlan {
    // After a trip moves, its old reminder may have been shown while the new one waits. The queued day is current.
    val handled = shown + queued
    val upcoming = trips.mapNotNull { trip ->
        reminderDelay(trip.startEpochDay, now, zone)?.let { TripReminder(trip, it) }
    }
    return ReminderPlan(
        // A reminder that was already shown returns only if the start day changes.
        schedule = upcoming.filter { handled[it.trip.id] != it.trip.startEpochDay },
        cancel = handled.keys - upcoming.mapTo(mutableSetOf()) { it.trip.id },
        hasUpcomingTrip = upcoming.isNotEmpty(),
    )
}
