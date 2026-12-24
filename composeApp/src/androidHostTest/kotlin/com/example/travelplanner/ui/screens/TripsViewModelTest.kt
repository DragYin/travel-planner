package com.example.travelplanner.ui.screens

import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.data.trip.TripRepository
import com.example.travelplanner.data.trip.TripSummary
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TripsViewModelTest {
    private val repository = FakeTrips()
    private val lunch = TripActivity("lunch", 20_810, 12 * 60, "Bánh mì")

    @Before
    fun useTestDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun restoreDispatcher() = Dispatchers.resetMain()

    @Test
    fun listFollowsCreateChangeDatesAndDelete() = runTest {
        val model = TripsViewModel(repository)
        observe(model)
        assertEquals(LoadState.Loaded(emptyList<TripSummary>()), model.trips.value)

        model.save("new", TripDraft(null, "da-lat", 20_810, 20_812, listOf(lunch)))
        assertEquals(TripEvent.Saved("new", 1, isNew = true, email = null), model.events.first())
        assertEquals(listOf(TripSummary(1, "da-lat", 20_810, 20_812)), model.loadedTrips())

        val moved = lunch.copy(epochDay = 20_820)
        model.save("dates", TripDraft(1, "da-lat", 20_820, 20_821, listOf(moved)))
        assertEquals(TripEvent.Saved("dates", 1, isNew = false, email = null), model.events.first())
        assertEquals(listOf(TripSummary(1, "da-lat", 20_820, 20_821)), model.loadedTrips())
        assertEquals(listOf(moved), repository.plans.value.getValue(1).activities)

        model.delete("details", 1)
        assertEquals(TripEvent.Deleted("details"), model.events.first())
        assertTrue(model.loadedTrips().isEmpty())
    }

    @Test
    fun secondTapWhileSavingDoesNotCreateAnotherTrip() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.beforeWrite = { gate.await() }
        val model = TripsViewModel(repository)
        val draft = TripDraft(null, "hoi-an", 20_810, 20_810, emptyList())

        model.save("new", draft)
        model.save("new", draft)
        runCurrent()
        assertTrue(model.saving.value)

        gate.complete(Unit)
        model.events.first()
        runCurrent()
        assertFalse(model.saving.value)
        assertEquals(1, repository.plans.value.size)
    }

    @Test
    fun failedChangesAreReportedAndCanBeRetried() = runTest {
        val model = TripsViewModel(repository)
        repository.beforeWrite = { error("disk full") }
        model.save("edit", TripDraft(null, "phu-quoc", 20_810, 20_811, emptyList()))
        assertEquals(TripEvent.SaveFailed("edit"), model.events.first())
        model.delete("details", 7)
        assertEquals(TripEvent.DeleteFailed("details"), model.events.first())
        assertFalse(model.saving.value)

        repository.beforeWrite = {}
        model.save("edit", TripDraft(null, "phu-quoc", 20_810, 20_811, emptyList()))
        assertEquals(TripEvent.Saved("edit", 1, isNew = true, email = null), model.events.first())
    }

    @Test
    fun retryReadsTheListAgainAfterAFailure() = runTest {
        repository.readFailure = IllegalStateException("closed")
        val model = TripsViewModel(repository)
        observe(model)
        assertEquals(LoadState.Failed, model.trips.value)

        repository.readFailure = null
        model.retry()
        runCurrent()
        assertEquals(LoadState.Loaded(emptyList<TripSummary>()), model.trips.value)
    }

    @Test
    fun openTripFollowsItsOwnItinerary() = runTest {
        val model = TripsViewModel(repository)
        backgroundScope.launch { model.trip(1).collect {} }
        runCurrent()
        assertEquals(LoadState.Loaded(null), model.trip(1).value)

        model.save("new", TripDraft(null, "hoi-an", 20_810, 20_811, listOf(lunch)))
        model.events.first()
        runCurrent()
        val plan = TripPlan(TripSummary(1, "hoi-an", 20_810, 20_811), listOf(lunch))
        assertEquals(LoadState.Loaded(plan), model.trip(1).value)
    }

    private fun TestScope.observe(model: TripsViewModel) {
        backgroundScope.launch { model.trips.collect {} }
        runCurrent()
    }

    private suspend fun TripsViewModel.loadedTrips(): List<TripSummary> {
        val expected = repository.plans.value.values.map { it.summary }
        return (trips.first { it == LoadState.Loaded(expected) } as LoadState.Loaded).data
    }
}

private class FakeTrips : TripRepository {
    val plans = MutableStateFlow(emptyMap<Long, TripPlan>())
    var beforeWrite: suspend () -> Unit = {}
    var readFailure: Exception? = null

    override val trips: Flow<List<TripSummary>> = flow {
        readFailure?.let { throw it }
        emitAll(plans.map { stored -> stored.values.map { it.summary } })
    }

    override fun observeTrip(id: Long): Flow<TripPlan?> = plans.map { it[id] }

    override suspend fun saveTrip(
        id: Long?,
        placeId: String,
        startEpochDay: Long,
        endEpochDay: Long,
        activities: List<TripActivity>,
    ): Long {
        beforeWrite()
        val tripId = id ?: (plans.value.size + 1L)
        plans.update { it + (tripId to TripPlan(TripSummary(tripId, placeId, startEpochDay, endEpochDay), activities)) }
        return tripId
    }

    override suspend fun deleteTrip(id: Long) {
        beforeWrite()
        plans.update { it - id }
    }
}
