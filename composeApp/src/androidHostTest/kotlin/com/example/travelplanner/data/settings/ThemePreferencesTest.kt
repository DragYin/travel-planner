package com.example.travelplanner.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.travelplanner.data.trip.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ThemePreferencesTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** Opens the same file each time, like starting the app again. */
    private fun withDataStore(block: suspend (DataStore<Preferences>) -> Unit) = runBlocking {
        val job = Job()
        val file = folder.root.resolve("appearance.preferences_pb")
        block(PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file })
        job.cancelAndJoin()
    }

    private fun preferences(
        dataStore: DataStore<Preferences>,
        accountId: String? = null,
        earlierChoice: String? = null,
    ) = ThemePreferences(dataStore, accountId, flowOf(earlierChoice))

    @Test
    fun followsTheSystemUntilTheUserChooses() = withDataStore {
        assertEquals(ThemeMode.SYSTEM, preferences(it).themeMode.first())
    }

    @Test
    fun keepsTheChoiceAfterARestart() {
        withDataStore { preferences(it).setThemeMode(ThemeMode.DARK) }
        withDataStore { assertEquals(ThemeMode.DARK, preferences(it).themeMode.first()) }
    }

    @Test
    fun keepsTheChoiceFromAnOlderVersionUntilTheUserChoosesAgain() = withDataStore {
        val preferences = preferences(it, earlierChoice = "DARK")
        assertEquals(ThemeMode.DARK, preferences.themeMode.first())
        preferences.setThemeMode(ThemeMode.SYSTEM)
        assertEquals(ThemeMode.SYSTEM, preferences.themeMode.first())
    }

    @Test
    fun eachProfileHasItsOwnTheme() = withDataStore {
        preferences(it, accountId = "a").setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, preferences(it, accountId = "a").themeMode.first())
        assertEquals(ThemeMode.SYSTEM, preferences(it).themeMode.first())
    }

    @Test
    fun anUnreadableFileFallsBackInsteadOfFailing() = runBlocking {
        val unreadable = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IOException("The disk cannot be read.") }
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) = error("Not used.")
        }
        assertEquals(ThemeMode.LIGHT, preferences(unreadable, earlierChoice = "LIGHT").themeMode.first())
    }
}
