package com.example.travelplanner.data.trip

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

data class TripSummary(
    val id: Long,
    val placeId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
)

data class TripActivity(
    val id: String,
    val epochDay: Long,
    val minuteOfDay: Int,
    val title: String,
)

data class TripPlan(val summary: TripSummary, val activities: List<TripActivity>)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class TripStore internal constructor(private val dao: TripDao) {
    val trips: Flow<List<TripSummary>> = dao.observeTrips().map { rows -> rows.map { it.toSummary() } }

    val themeMode: Flow<ThemeMode> = dao.observePreference(ThemeModeKey).map { name ->
        ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.SYSTEM
    }
    val demoProfileActive: Flow<Boolean> = dao.observePreference(DemoProfileKey).map { it == "true" }
    val selectedCompanions: Flow<Set<String>> = dao.observePreference(SelectedCompanionsKey).map(::decodePreferenceIds)
    val savedPlaceIds: Flow<Set<String>> = dao.observePreference(SavedPlaceIdsKey).map(::decodePreferenceIds)

    suspend fun setThemeMode(mode: ThemeMode) {
        dao.savePreference(AppPreference(ThemeModeKey, mode.name))
    }

    suspend fun setDemoProfileActive(active: Boolean) {
        dao.savePreference(AppPreference(DemoProfileKey, active.toString()))
    }

    suspend fun toggleCompanion(id: String) {
        require(id.isNotBlank() && ',' !in id) { "Invalid companion ID." }
        dao.togglePreferenceId(SelectedCompanionsKey, id)
    }

    suspend fun toggleSavedPlace(id: String) {
        require(id.isNotBlank() && ',' !in id) { "Invalid place ID." }
        dao.togglePreferenceId(SavedPlaceIdsKey, id)
    }

    suspend fun loadTrip(id: Long): TripPlan? {
        val trip = dao.loadTrip(id) ?: return null
        return TripPlan(
            summary = trip.trip.toSummary(),
            activities = trip.activities
                .sortedWith(compareBy({ it.epochDay }, { it.minuteOfDay }, { it.id }))
                .map { TripActivity(it.id, it.epochDay, it.minuteOfDay, it.title) },
        )
    }

    suspend fun saveTrip(
        id: Long?,
        placeId: String,
        startEpochDay: Long,
        endEpochDay: Long,
        activities: List<TripActivity>,
    ): Long {
        require(id == null || id > 0) { "Invalid trip ID." }
        require(placeId.isNotBlank()) { "Choose a destination for this trip." }
        val start = LocalDate.fromEpochDays(startEpochDay)
        val end = LocalDate.fromEpochDays(endEpochDay)
        require(start <= end) { "The end date must be on or after the start date." }

        val activityIds = mutableSetOf<String>()
        val normalizedActivities = activities.map { activity ->
            require(activity.id.isNotBlank() && activityIds.add(activity.id)) { "Activity IDs must be unique." }
            require(activity.epochDay in startEpochDay..endEpochDay) { "Activity dates must be within the trip." }
            require(activity.minuteOfDay in 0 until 24 * 60) { "Choose a valid time for each activity." }
            val title = activity.title.trim()
            require(title.isNotEmpty()) { "Enter a name for each activity." }
            activity.copy(title = title)
        }

        return dao.saveTrip(
            trip = TripEntity(id ?: 0L, placeId, startEpochDay, endEpochDay),
            activities = normalizedActivities,
        )
    }
}

private const val ThemeModeKey = "theme_mode"
private const val DemoProfileKey = "demo_profile_active"
private const val SelectedCompanionsKey = "selected_companions"
private const val SavedPlaceIdsKey = "saved_place_ids"

internal fun decodePreferenceIds(value: String?): Set<String> =
    value.orEmpty().split(',').filter { it.isNotBlank() }.toSet()

private fun TripEntity.toSummary(): TripSummary = TripSummary(id, placeId, startEpochDay, endEpochDay)
