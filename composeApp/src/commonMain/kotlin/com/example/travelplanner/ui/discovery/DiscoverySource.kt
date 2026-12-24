package com.example.travelplanner.ui.discovery

import com.example.travelplanner.data.planning.PlaceFeedback
import com.example.travelplanner.data.planning.TravelPreferences
import com.example.travelplanner.data.planning.TravelStyle
import com.example.travelplanner.data.trip.TripStore
import kotlinx.coroutines.flow.Flow

/**
 * The data that [DiscoveryViewModel] reads and changes.
 *
 * The ViewModel depends on this interface instead of on the database, so a test can pass a fake,
 * and the storage can move to DataStore later without changing the ViewModel.
 */
internal interface DiscoverySource {
    val savedPlaceIds: Flow<Set<String>>
    val travelPreferences: Flow<TravelPreferences>

    suspend fun toggleSavedPlace(placeId: String)
    suspend fun setTravelStyle(style: TravelStyle)

    /** Marks a place as visited or skipped. A null [feedback] removes the mark. */
    suspend fun setPlaceFeedback(placeId: String, feedback: PlaceFeedback?)
    suspend fun resetTravelPreferences()
}

/** Connects the ViewModel to the app's existing storage. */
internal class TripStoreDiscoverySource(private val store: TripStore) : DiscoverySource {
    override val savedPlaceIds = store.savedPlaceIds
    override val travelPreferences = store.travelPreferences

    override suspend fun toggleSavedPlace(placeId: String) = store.toggleSavedPlace(placeId)
    override suspend fun setTravelStyle(style: TravelStyle) = store.setTravelStyle(style)
    override suspend fun setPlaceFeedback(placeId: String, feedback: PlaceFeedback?) =
        store.setPlaceFeedback(placeId, feedback)
    override suspend fun resetTravelPreferences() = store.resetTravelPreferences()
}
