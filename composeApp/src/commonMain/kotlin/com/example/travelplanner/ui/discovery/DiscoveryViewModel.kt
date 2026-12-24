package com.example.travelplanner.ui.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.planning.PlaceFeedback
import com.example.travelplanner.data.planning.PlaceRecommendation
import com.example.travelplanner.data.planning.TravelPreferences
import com.example.travelplanner.data.planning.TravelStyle
import com.example.travelplanner.data.planning.recommendPlaces
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the recommendation, saved places and travel style screens need to draw themselves. */
internal data class DiscoveryUiState(
    /** Null until the saved places have been read from storage. */
    val savedIds: Set<String>? = null,
    /** Null until the travel style and the visited or skipped marks have been read from storage. */
    val preferences: TravelPreferences? = null,
    /** Suggested places, best match first. */
    val recommendations: List<PlaceRecommendation> = emptyList(),
    /** True while a style or a visited or skipped mark is being saved. The buttons are disabled meanwhile. */
    val savingPreference: Boolean = false,
    /** Places whose bookmark is being saved. */
    val savingPlaceIds: Set<String> = emptySet(),
)

/**
 * Holds the state for recommendations, saved places, visited or skipped marks and the travel style.
 *
 * Data goes one way: a screen calls a function here, the function saves the change, the storage emits
 * the new value, [uiState] is recalculated, and Compose redraws the screens that read it.
 */
internal class DiscoveryViewModel(
    private val source: DiscoverySource,
    private val places: List<Place>,
) : ViewModel() {
    private val savingPreference = MutableStateFlow(false)
    private val savingPlaceIds = MutableStateFlow(emptySet<String>())

    // A Channel delivers each failure once, so an old error message is not shown again after a rotation.
    private val saveFailureChannel = Channel<Unit>(Channel.BUFFERED)

    /** Emits once each time a change could not be saved. */
    val saveFailures: Flow<Unit> = saveFailureChannel.receiveAsFlow()

    // combine runs again whenever any of the four inputs changes, which is why choosing
    // Explore or Relax reorders the suggestions without a refresh.
    val uiState: StateFlow<DiscoveryUiState> = combine(
        source.savedPlaceIds,
        source.travelPreferences,
        savingPreference,
        savingPlaceIds,
    ) { savedIds, preferences, isSavingPreference, busyPlaceIds ->
        DiscoveryUiState(
            savedIds = savedIds,
            preferences = preferences,
            recommendations = recommendPlaces(places, preferences, savedIds),
            savingPreference = isSavingPreference,
            savingPlaceIds = busyPlaceIds,
        )
    }.stateIn(
        scope = viewModelScope,
        // Stop reading storage five seconds after the last screen stops listening.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoveryUiState(),
    )

    fun selectTravelStyle(style: TravelStyle) = savePreference { source.setTravelStyle(style) }

    /** Marks a place as visited or skipped. A null [feedback] removes the mark. */
    fun setPlaceFeedback(placeId: String, feedback: PlaceFeedback?) =
        savePreference { source.setPlaceFeedback(placeId, feedback) }

    fun resetTravelPreferences() = savePreference { source.resetTravelPreferences() }

    /** Saves the place, or removes it from the saved places if it is already there. */
    fun toggleSavedPlace(placeId: String) {
        // Ignore a second tap while the first one is still being saved.
        if (placeId in savingPlaceIds.value) return
        savingPlaceIds.update { it + placeId }
        viewModelScope.launch {
            try {
                saveOrReport { source.toggleSavedPlace(placeId) }
            } finally {
                savingPlaceIds.update { it - placeId }
            }
        }
    }

    private fun savePreference(save: suspend () -> Unit) {
        if (savingPreference.value) return
        savingPreference.value = true
        viewModelScope.launch {
            try {
                saveOrReport(save)
            } finally {
                savingPreference.value = false
            }
        }
    }

    private suspend fun saveOrReport(save: suspend () -> Unit) {
        try {
            save()
        } catch (cancelled: CancellationException) {
            // Cancellation means the ViewModel is closing. It is not a failed save.
            throw cancelled
        } catch (_: Exception) {
            saveFailureChannel.send(Unit)
        }
    }
}
