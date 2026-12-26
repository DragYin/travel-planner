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

enum class ReminderDelivery { SKIP, RETRY, SHOW }

/** Recheck both the session and the phone's clock immediately before posting a notification. */
fun reminderDelivery(
    ownerAccountId: String?,
    activeAccountId: String?,
    startEpochDay: Long,
    now: Instant,
    zone: TimeZone,
): ReminderDelivery {
    if (ownerAccountId != null && ownerAccountId != activeAccountId) return ReminderDelivery.SKIP
    return when (reminderDelay(startEpochDay, now, zone)) {
        null -> ReminderDelivery.SKIP
        Duration.ZERO -> ReminderDelivery.SHOW
        else -> ReminderDelivery.RETRY
    }
}

data class ReminderPlan(val schedule: List<TripReminder>, val cancel: Set<Long>, val hasUpcomingTrip: Boolean)

private const val ReminderTagPrefix = "reminder:"

data class QueuedReminder(val startEpochDay: Long, val zoneId: String?)

/** WorkManager delays are relative. Recalculate them if the traveler's time zone changes. */
fun reminderTag(tripId: Long, startEpochDay: Long, zone: TimeZone) = "$ReminderTagPrefix$tripId:$startEpochDay:${zone.id}"

fun parseReminderTag(tag: String): Pair<Long, QueuedReminder>? {
    if (!tag.startsWith(ReminderTagPrefix)) return null
    // An offset can contain a colon. Jobs saved without a zone are replaced on the next update.
    val fields = tag.removePrefix(ReminderTagPrefix).split(':', limit = 3)
    val tripId = fields[0].toLongOrNull() ?: return null
    val start = fields.getOrNull(1)?.toLongOrNull() ?: return null
    return tripId to QueuedReminder(start, fields.getOrNull(2))
}

/**
 * Compares the stored trips with the reminders that are [queued] in WorkManager and those already [shown],
 * both keyed by trip ID.
 * Reading the trip list covers every kind of change, including trips edited or deleted by sync.
 */
fun planReminders(
    queued: Map<Long, QueuedReminder>,
    shown: Map<Long, Long>,
    trips: List<TripSummary>,
    now: Instant,
    zone: TimeZone,
): ReminderPlan {
    // After a trip moves, its old reminder may have been shown while the new one waits. The queued day is current.
    val upcoming = trips.mapNotNull { trip ->
        reminderDelay(trip.startEpochDay, now, zone)?.let { TripReminder(trip, it) }
    }
    return ReminderPlan(
        // A reminder that was already shown returns only if the start day changes.
        schedule = upcoming.filter { (trip) ->
            val pending = queued[trip.id]
            if (pending == null) shown[trip.id] != trip.startEpochDay
            else pending.startEpochDay != trip.startEpochDay || pending.zoneId != zone.id
        },
        cancel = (shown.keys + queued.keys) - upcoming.mapTo(mutableSetOf()) { it.trip.id },
        hasUpcomingTrip = upcoming.isNotEmpty(),
    )
}
