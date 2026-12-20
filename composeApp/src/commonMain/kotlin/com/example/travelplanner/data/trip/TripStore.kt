package com.example.travelplanner.data.trip

import com.example.travelplanner.data.planning.PlaceFeedback
import com.example.travelplanner.data.planning.TravelPreferences
import com.example.travelplanner.data.planning.TravelStyle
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

data class LocalTravelerProfile(val name: String, val role: String) {
    companion object {
        internal const val MaxNameLength = 50
        internal const val MaxRoleLength = 80
    }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class TripStore internal constructor(private val dao: TripDao) {
    val trips: Flow<List<TripSummary>> = dao.observeTrips().map { rows -> rows.map { it.toSummary() } }

    val themeMode: Flow<ThemeMode> = dao.observePreference(ThemeModeKey).map { name ->
        ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.SYSTEM
    }
    val demoProfileActive: Flow<Boolean> = dao.observePreference(DemoProfileKey).map { it == "true" }
    val travelerProfile: Flow<LocalTravelerProfile?> = dao.observePreference(TravelerProfileKey).map { value ->
        val fields = value?.split('\n')
        if (fields?.size == 2 && fields.all { it.isNotBlank() }) {
            LocalTravelerProfile(fields[0], fields[1])
        } else {
            null
        }
    }
    val selectedCompanions: Flow<Set<String>> = dao.observePreference(SelectedCompanionsKey).map(::decodePreferenceIds)
    val savedPlaceIds: Flow<Set<String>> = dao.observePreference(SavedPlaceIdsKey).map(::decodePreferenceIds)
    val travelPreferences: Flow<TravelPreferences> =
        dao.observePreference(TravelPreferencesKey).map(::decodeTravelPreferences)

    suspend fun setThemeMode(mode: ThemeMode) {
        dao.savePreference(AppPreference(ThemeModeKey, mode.name))
    }

    suspend fun setDemoProfileActive(active: Boolean) {
        dao.savePreference(AppPreference(DemoProfileKey, active.toString()))
    }

    suspend fun saveTravelerProfile(profile: LocalTravelerProfile) {
        val name = profile.name.trim()
        val role = profile.role.trim()
        require(name.length in 1..LocalTravelerProfile.MaxNameLength && name.none { it.isISOControl() })
        require(role.length in 1..LocalTravelerProfile.MaxRoleLength && role.none { it.isISOControl() })
        dao.savePreference(AppPreference(TravelerProfileKey, "$name\n$role"))
    }

    suspend fun toggleCompanion(id: String) {
        require(id.isNotBlank() && ',' !in id) { "Invalid companion ID." }
        dao.togglePreferenceId(SelectedCompanionsKey, id)
    }

    suspend fun toggleSavedPlace(id: String) {
        require(id.isNotBlank() && ',' !in id) { "Invalid place ID." }
        dao.togglePreferenceId(SavedPlaceIdsKey, id)
    }

    suspend fun setTravelStyle(style: TravelStyle) {
        dao.updateTravelPreferences { it.copy(style = style) }
    }

    suspend fun setPlaceFeedback(placeId: String, feedback: PlaceFeedback?) {
        require(placeId.isNotBlank() && placeId.all { it.isLetterOrDigit() || it == '-' || it == '_' }) {
            "Invalid place ID."
        }
        dao.updateTravelPreferences { preferences ->
            val updated = if (feedback == null) preferences.feedback - placeId
            else preferences.feedback + (placeId to feedback)
            preferences.copy(feedback = updated)
        }
    }

    suspend fun resetTravelPreferences() {
        dao.savePreference(TravelPreferences().toAppPreference())
    }

    suspend fun loadTrip(id: Long): TripPlan? = dao.loadTrip(id)?.toPlan()

    fun observeTrip(id: Long): Flow<TripPlan?> = dao.observeTrip(id).map { it?.toPlan() }

    suspend fun deleteTrip(id: Long) {
        require(id > 0)
        check(dao.deleteTrip(id) == 1) { "The trip is no longer available." }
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
private const val TravelerProfileKey = "traveler_profile"
private const val SelectedCompanionsKey = "selected_companions"
private const val SavedPlaceIdsKey = "saved_place_ids"
internal const val TravelPreferencesKey = "travel_preferences"

internal fun decodePreferenceIds(value: String?): Set<String> =
    value.orEmpty().split(',').filter { it.isNotBlank() }.toSet()

internal fun decodeTravelPreferences(value: String?): TravelPreferences {
    val lines = value.orEmpty().lineSequence()
    val styleName = lines.firstOrNull()
    val style = TravelStyle.entries.firstOrNull { it.name == styleName }
    val feedback = lines.drop(1).mapNotNull { line ->
        val id = line.substringBefore(':', "")
        val feedbackName = line.substringAfter(':', "")
        val state = PlaceFeedback.entries.firstOrNull { it.name == feedbackName }
        if (id.isBlank() || state == null) null else id to state
    }.toMap()
    return TravelPreferences(style, feedback)
}

internal fun TravelPreferences.toAppPreference(): AppPreference =
    AppPreference(TravelPreferencesKey, buildString {
        appendLine(style?.name.orEmpty())
        feedback.entries.sortedBy { it.key }.forEach { (placeId, state) ->
            append(placeId)
            append(':')
            appendLine(state.name)
        }
    })

private fun TripEntity.toSummary(): TripSummary = TripSummary(id, placeId, startEpochDay, endEpochDay)

private fun TripWithActivities.toPlan(): TripPlan = TripPlan(
    summary = trip.toSummary(),
    activities = activities.sortedWith(compareBy({ it.epochDay }, { it.minuteOfDay }, { it.id }))
        .map { TripActivity(it.id, it.epochDay, it.minuteOfDay, it.title) },
)
