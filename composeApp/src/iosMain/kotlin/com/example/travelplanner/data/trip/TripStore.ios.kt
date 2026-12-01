package com.example.travelplanner.data.trip

import androidx.room.Room
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
private val iosTripStore by lazy {
    val supportDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )?.path ?: error("Travel Planner's storage directory is unavailable.")

    openTripStore(Room.databaseBuilder<TripDatabase>(name = "$supportDirectory/$TripDatabaseName"))
}

internal fun getTripStore(): TripStore = iosTripStore
