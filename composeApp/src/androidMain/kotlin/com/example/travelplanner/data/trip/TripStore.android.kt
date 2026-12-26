package com.example.travelplanner.data.trip

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.travelplanner.data.account.AccountIdentity

// One instance for the whole app. A damaged file starts empty again instead of crashing.
private val Context.appearance: DataStore<Preferences> by preferencesDataStore(
    name = "appearance",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal fun tripDatabaseName(account: AccountIdentity?): String {
    if (account == null) return TripDatabaseName
    require(account.accountId.matches(Regex("[0-9a-f]{32}")))
    return "travel-planner-${account.accountId}.db"
}

private class TripStoreHolder(val store: TripStore) : ViewModel() {
    override fun onCleared() = store.close()
}

/** Keeps one database open per profile until the activity finishes, so view models can use it across rotation. */
@Composable
fun retainTripStore(account: AccountIdentity?): TripStore {
    val context = LocalContext.current.applicationContext
    return viewModel(key = "store:${account?.accountId}") { TripStoreHolder(openTripStore(context, account)) }.store
}

/** Reads one trip while the app may be closed. Returns null if the trip was deleted. */
suspend fun readTrip(context: Context, account: AccountIdentity?, tripId: Long): TripSummary? {
    val store = openTripStore(context, account)
    return try {
        store.loadTrip(tripId)?.summary
    } finally {
        store.close()
    }
}

private fun openTripStore(context: Context, account: AccountIdentity?): TripStore {
    val app = context.applicationContext
    val path = app.getDatabasePath(tripDatabaseName(account)).absolutePath
    return openTripStore(Room.databaseBuilder<TripDatabase>(app, path), app.appearance, account?.accountId)
}
