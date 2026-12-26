package com.example.travelplanner.data.planning

import com.example.travelplanner.data.trip.TripActivity

private const val ArrivalId = "arrival"
private const val ReadyId = "ready"
private const val MinutesInDay = 24 * 60
private const val TimeForChosenStop = 60

/** When the traveler reaches the destination on day 1, and how long they rest before going out. */
internal data class TripArrival(val minuteOfDay: Int, val restMinutes: Int) {
    val readyMinute: Int get() = (minuteOfDay + restMinutes).coerceAtMost(MinutesInDay - 1)

    /**
     * The arrival is saved as normal activities on day 1, so the database stays the same
     * and the user can change the times later in the itinerary.
     */
    fun toActivities(startEpochDay: Long, arrivalTitle: String, readyTitle: String): List<TripActivity> = buildList {
        add(TripActivity(ArrivalId, startEpochDay, minuteOfDay, arrivalTitle))
        if (readyMinute > minuteOfDay) add(TripActivity(ReadyId, startEpochDay, readyMinute, readyTitle))
    }
}

/**
 * Day 1 cannot start before the traveler is ready. Template stops that are too early are left out.
 * Stops the user chose one by one ([chosenIds]) are kept and moved to after the rest.
 */
internal fun List<JourneyStop>.afterArrival(arrival: TripArrival?, chosenIds: List<String>): List<JourneyStop> {
    if (arrival == null) return this
    val ready = arrival.readyMinute
    var moved = 0
    return mapNotNull { stop ->
        when {
            stop.dayIndex > 0 || stop.minuteOfDay >= ready -> stop
            stop.id in chosenIds ->
                stop.copy(minuteOfDay = (ready + TimeForChosenStop * moved++).coerceAtMost(MinutesInDay - 1))
            else -> null
        }
    }.sortedWith(compareBy({ it.dayIndex }, { it.minuteOfDay }))
}

internal fun TripActivity.isArrival(): Boolean = id == ArrivalId || id == ReadyId

/** The earliest time an activity can start on a day with these activities. 0 when nobody arrives that day. */
internal fun List<TripActivity>.readyMinute(): Int = filter { it.isArrival() }.maxOfOrNull { it.minuteOfDay } ?: 0
