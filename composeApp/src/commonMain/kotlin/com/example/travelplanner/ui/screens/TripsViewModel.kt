package com.example.travelplanner.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.data.trip.TripRepository
import com.example.travelplanner.data.trip.TripSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data object Failed : LoadState<Nothing>
    data class Loaded<T>(val data: T) : LoadState<T>
}

internal data class TripDraft(
    /** Null for a new trip. */
    val id: Long?,
    val placeId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val activities: List<TripActivity>,
)

/** The outcome of a request. [origin] is the screen that made it, so a late result cannot move another screen. */
internal sealed interface TripEvent {
    val origin: Any

    data class Saved(
        override val origin: Any,
        val tripId: Long,
        val isNew: Boolean,
        val email: ItineraryEmailDraft?,
    ) : TripEvent

    data class Deleted(override val origin: Any) : TripEvent
    data class SaveFailed(override val origin: Any) : TripEvent
    data class DeleteFailed(override val origin: Any) : TripEvent
}

/** Holds the trip list and runs trip changes, so both survive rotation. */
@OptIn(ExperimentalCoroutinesApi::class)
internal class TripsViewModel(private val repository: TripRepository) : ViewModel() {
    private val attempt = MutableStateFlow(0)
    private val openTrips = mutableMapOf<Long, StateFlow<LoadState<TripPlan?>>>()
    private val savingState = MutableStateFlow(false)
    private val eventQueue = Channel<TripEvent>(Channel.BUFFERED)

    /** True while a trip is being written. Navigation stays blocked until it clears. */
    val saving: StateFlow<Boolean> = savingState.asStateFlow()

    /** Results are queued until a screen collects them, including across an activity restart. */
    val events: Flow<TripEvent> = eventQueue.receiveAsFlow()

    val trips: StateFlow<LoadState<List<TripSummary>>> = load { repository.trips }

    fun trip(id: Long): StateFlow<LoadState<TripPlan?>> =
        openTrips.getOrPut(id) { load { repository.observeTrip(id) } }

    /** Reads the trips again after a failure. */
    fun retry() = attempt.update { it + 1 }

    fun save(origin: Any, draft: TripDraft, email: ItineraryEmailDraft? = null) =
        change(TripEvent.SaveFailed(origin)) {
            val id = with(draft) { repository.saveTrip(id, placeId, startEpochDay, endEpochDay, activities) }
            TripEvent.Saved(origin, id, isNew = draft.id == null, email)
        }

    fun delete(origin: Any, tripId: Long) = change(TripEvent.DeleteFailed(origin)) {
        repository.deleteTrip(tripId)
        TripEvent.Deleted(origin)
    }

    private fun change(failure: TripEvent, write: suspend () -> TripEvent) {
        // A second tap must not create the same trip twice.
        if (!savingState.compareAndSet(expect = false, update = true)) return
        viewModelScope.launch {
            val event = try {
                write()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                failure
            } finally {
                // Clear this before the event, because handling it navigates.
                savingState.value = false
            }
            eventQueue.send(event)
        }
    }

    private fun <T> load(source: () -> Flow<T>): StateFlow<LoadState<T>> = attempt
        .flatMapLatest {
            source().map<T, LoadState<T>> { LoadState.Loaded(it) }.catch { emit(LoadState.Failed) }
        }
        // Keep reading through a rotation. After that, forget the value so an editor never opens on stale data.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000, replayExpirationMillis = 0), LoadState.Loading)
}
