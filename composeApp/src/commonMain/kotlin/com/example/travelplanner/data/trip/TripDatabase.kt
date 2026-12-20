package com.example.travelplanner.data.trip

import androidx.room.ConstructedBy
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.travelplanner.data.planning.TravelPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow

internal const val TripDatabaseName = "travel-planner.db"

@Entity(tableName = "trips")
internal data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val placeId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
)

@Entity(
    tableName = "trip_activities",
    primaryKeys = ["tripId", "id"],
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tripId", "epochDay", "minuteOfDay", "id"])],
)
internal data class TripActivityEntity(
    val tripId: Long,
    val id: String,
    val epochDay: Long,
    val minuteOfDay: Int,
    val title: String,
)

@Entity(tableName = "app_preferences")
internal data class AppPreference(@PrimaryKey val key: String, val value: String)

internal data class TripWithActivities(
    @Embedded val trip: TripEntity,
    @Relation(parentColumn = "id", entityColumn = "tripId")
    val activities: List<TripActivityEntity>,
)

@Dao
internal abstract class TripDao {
    @Query("SELECT * FROM trips ORDER BY startEpochDay, id")
    abstract fun observeTrips(): Flow<List<TripEntity>>

    @Query("SELECT value FROM app_preferences WHERE `key` = :key")
    abstract fun observePreference(key: String): Flow<String?>

    @Upsert
    abstract suspend fun savePreference(preference: AppPreference)

    @Query("SELECT value FROM app_preferences WHERE `key` = :key")
    protected abstract suspend fun loadPreference(key: String): String?

    @Transaction
    open suspend fun togglePreferenceId(key: String, id: String) {
        val selected = decodePreferenceIds(loadPreference(key))
        val updated = if (id in selected) selected - id else selected + id
        savePreference(AppPreference(key, updated.sorted().joinToString(",")))
    }

    @Transaction
    open suspend fun updateTravelPreferences(update: (TravelPreferences) -> TravelPreferences) {
        val preferences = decodeTravelPreferences(loadPreference(TravelPreferencesKey))
        savePreference(update(preferences).toAppPreference())
    }

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :id")
    abstract suspend fun loadTrip(id: Long): TripWithActivities?

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :id")
    abstract fun observeTrip(id: Long): Flow<TripWithActivities?>

    @Query("DELETE FROM trips WHERE id = :id")
    abstract suspend fun deleteTrip(id: Long): Int

    @Insert
    protected abstract suspend fun insertTrip(trip: TripEntity): Long

    @Update
    protected abstract suspend fun updateTrip(trip: TripEntity): Int

    @Query("DELETE FROM trip_activities WHERE tripId = :tripId")
    protected abstract suspend fun deleteActivities(tripId: Long)

    @Insert
    protected abstract suspend fun insertActivities(activities: List<TripActivityEntity>)

    @Transaction
    open suspend fun saveTrip(trip: TripEntity, activities: List<TripActivity>): Long {
        val tripId = if (trip.id == 0L) {
            insertTrip(trip)
        } else {
            check(updateTrip(trip) == 1) { "The trip is no longer available." }
            deleteActivities(trip.id)
            trip.id
        }

        if (activities.isNotEmpty()) {
            insertActivities(activities.map { activity ->
                TripActivityEntity(tripId, activity.id, activity.epochDay, activity.minuteOfDay, activity.title)
            })
        }
        return tripId
    }
}

@Database(
    entities = [TripEntity::class, TripActivityEntity::class, AppPreference::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(TripDatabaseConstructor::class)
internal abstract class TripDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
}

@Suppress("KotlinNoActualForExpect")
internal expect object TripDatabaseConstructor : RoomDatabaseConstructor<TripDatabase> {
    override fun initialize(): TripDatabase
}

internal fun openTripStore(builder: RoomDatabase.Builder<TripDatabase>): TripStore {
    val database = builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
    return TripStore(database.tripDao())
}
