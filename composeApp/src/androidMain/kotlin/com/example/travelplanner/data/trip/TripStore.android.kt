package com.example.travelplanner.data.trip

import android.content.Context
import androidx.room.Room
import com.example.travelplanner.data.account.AccountIdentity

internal fun tripDatabaseName(account: AccountIdentity?): String {
    if (account == null) return TripDatabaseName
    require(account.accountId.matches(Regex("[0-9a-f]{32}")))
    return "travel-planner-${account.accountId}.db"
}

fun openTripStore(context: Context, account: AccountIdentity?): TripStore {
    val app = context.applicationContext
    val path = app.getDatabasePath(tripDatabaseName(account)).absolutePath
    return openTripStore(Room.databaseBuilder<TripDatabase>(app, path))
}
