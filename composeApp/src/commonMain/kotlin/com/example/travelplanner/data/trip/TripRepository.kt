package com.example.travelplanner.data.trip

import kotlinx.coroutines.flow.Flow

/** The trip operations used by the journey screens. Tests replace the Room store with a fake. */
interface TripRepository {
    val trips: Flow<List<TripSummary>>

    fun observeTrip(id: Long): Flow<TripPlan?>

    /** Creates a trip when [id] is null and returns the ID of the stored trip. */
    suspend fun saveTrip(
        id: Long?,
        placeId: String,
        startEpochDay: Long,
        endEpochDay: Long,
        activities: List<TripActivity>,
    ): Long

    suspend fun deleteTrip(id: Long)
}
