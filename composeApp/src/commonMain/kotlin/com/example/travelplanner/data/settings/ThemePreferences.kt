package com.example.travelplanner.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.travelplanner.data.trip.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Keeps the light or dark theme choice in Preferences DataStore.
 *
 * All profiles share one file, because DataStore allows only one open instance per file.
 * Each profile has its own key, so a signed-in traveler and the guest can choose different themes.
 *
 * @param accountId the signed-in account, or null for the guest profile.
 * @param earlierChoice the theme name that older versions saved in Room. It applies until the user chooses again.
 */
class ThemePreferences(
    private val dataStore: DataStore<Preferences>,
    accountId: String?,
    earlierChoice: Flow<String?>,
) {
    private val key = stringPreferencesKey(if (accountId == null) "theme_mode" else "theme_mode_$accountId")

    val themeMode: Flow<ThemeMode> = dataStore.data
        // An unreadable file must not stop the app. It falls back to the earlier choice or the system theme.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .combine(earlierChoice) { preferences, earlier -> themeModeNamed(preferences[key] ?: earlier) }
        .distinctUntilChanged()

    /** Throws [IOException] when the choice cannot be saved, so the screen can tell the user. */
    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[key] = mode.name }
    }
}

private fun themeModeNamed(name: String?): ThemeMode =
    ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.SYSTEM
