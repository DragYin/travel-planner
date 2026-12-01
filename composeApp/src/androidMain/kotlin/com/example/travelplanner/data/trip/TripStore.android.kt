package com.example.travelplanner.data.trip

import android.content.Context
import androidx.room.Room

private val storeLock = Any()

@Volatile
private var appTripStore: TripStore? = null

fun getTripStore(context: Context): TripStore = appTripStore ?: synchronized(storeLock) {
    appTripStore ?: run {
        val applicationContext = context.applicationContext
        val path = applicationContext.getDatabasePath(TripDatabaseName).absolutePath
        openTripStore(Room.databaseBuilder<TripDatabase>(applicationContext, path)).also { appTripStore = it }
    }
}
