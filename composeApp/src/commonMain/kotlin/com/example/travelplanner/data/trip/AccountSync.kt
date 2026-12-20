package com.example.travelplanner.data.trip

import com.example.travelplanner.data.PlaceCatalog
import kotlin.uuid.Uuid
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal fun newSyncId() = Uuid.random().toHexString()

@Serializable
internal data class SyncTrip(
    val id: String,
    val placeId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val activities: List<TripActivity>,
)

internal data class SyncData(
    val trips: Map<String, SyncTrip> = emptyMap(),
    val savedPlaces: Set<String> = emptySet(),
)

internal data class MergeResult(val data: SyncData, val preservedConflict: Boolean)

// No wall clocks. An absent item means deletion only when it was in the common base.
internal fun mergeChanges(base: SyncData, local: SyncData, remote: SyncData): MergeResult {
    val trips = mutableMapOf<String, SyncTrip>()
    var conflict = false
    for (id in local.trips.keys + remote.trips.keys) {
        val ours = local.trips[id]
        val theirs = remote.trips[id]
        val before = base.trips[id]
        val chosen = when {
            ours == theirs || theirs == before -> ours
            ours == before -> theirs
            else -> {
                conflict = true
                // A concurrent edit survives a deletion. If both edited, preserve both complete plans.
                if (ours != null && theirs != null) {
                    val copy = newSyncId()
                    trips[copy] = ours.copy(id = copy)
                }
                theirs ?: ours
            }
        }
        if (chosen != null) trips[id] = chosen
    }
    val saved = (remote.savedPlaces - (base.savedPlaces - local.savedPlaces)) +
        (local.savedPlaces - base.savedPlaces)
    return MergeResult(SyncData(trips, saved), conflict)
}

private val idPattern = Regex("[0-9a-f]{32}")
private val activityOrder = compareBy<TripActivity>({ it.epochDay }, { it.minuteOfDay }, { it.id })

@Serializable
private data class Snapshot(val revision: Long, val trips: List<SyncTrip>, val savedPlaces: List<String>) {
    fun checkedData(): SyncData {
        require(revision >= 0 && trips.distinctBy { it.id }.size == trips.size)
        require(savedPlaces.distinct().size == savedPlaces.size)
        require(savedPlaces.all { id -> PlaceCatalog.places.any { it.id == id } })
        val normalized = trips.associate { trip ->
            require(idPattern.matches(trip.id) && TripDestination.resolve(trip.placeId) != null)
            require(trip.startEpochDay in -719162L..2932896L && trip.endEpochDay in trip.startEpochDay..2932896L)
            val ids = mutableSetOf<String>()
            for (stop in trip.activities) {
                require(stop.id.isNotBlank() && ids.add(stop.id) && stop.title.isNotBlank())
                require(stop.epochDay in trip.startEpochDay..trip.endEpochDay && stop.minuteOfDay in 0..1439)
            }
            trip.id to trip.copy(activities = trip.activities.sortedWith(activityOrder))
        }
        return SyncData(normalized, savedPlaces.toSet())
    }
}

@Serializable
private data class Push(
    val revision: Long,
    val deviceId: String,
    val mutationId: String,
    val trips: List<SyncTrip>,
    val savedPlaces: List<String>,
)

@Serializable
private data class Checkpoint(val deviceId: String, val base: Snapshot, val pending: Push? = null)

@Serializable
private data class Receipt(val revision: Long)

data class SyncReply(val status: Int, val body: String = "")

internal enum class SyncStatus { Working, Current, Offline, Retry, Expired, TooLarge, Conflict }

// The Room transaction records the merged rows and the exact intended upload together.
// If the response is lost, retry that mutation before comparing any more snapshots.
internal class AccountSync(
    private val read: suspend () -> String?,
    private val write: suspend (String) -> Unit,
    private val reconcile: suspend ((SyncData, String?) -> Pair<SyncData, String>) -> Unit,
    private val send: suspend (String) -> SyncReply,
) {
    private fun failure(status: Int) = when (status) {
        0 -> SyncStatus.Offline
        401 -> SyncStatus.Expired
        413 -> SyncStatus.TooLarge
        else -> SyncStatus.Retry
    }

    // A stale revision (null) requires a fresh pull. Other failures wait for the next sync.
    private suspend fun upload(state: Checkpoint): SyncStatus? {
        val push = checkNotNull(state.pending)
        val encoded = Json.encodeToString(push)
        val response = if (encoded.encodeToByteArray().size > 2 * 1024 * 1024) SyncReply(413) else send(encoded)
        currentCoroutineContext().ensureActive()
        return when (response.status) {
            200 -> {
                val revision = Json.decodeFromString<Receipt>(response.body).revision
                check(revision == push.revision + 1)
                val accepted = Snapshot(revision, push.trips, push.savedPlaces)
                write(Json.encodeToString(Checkpoint(state.deviceId, accepted)))
                SyncStatus.Current
            }
            400, 409, 413 -> {
                // Definitive rejection. Keep the local rows and rebase from the previous snapshot.
                write(Json.encodeToString(state.copy(pending = null)))
                if (response.status == 409) null else failure(response.status)
            }
            else -> failure(response.status)
        }
    }

    suspend fun sync(): SyncStatus {
        val previous = read()?.let { Json.decodeFromString<Checkpoint>(it) }
        if (previous?.pending != null) {
            val result = upload(previous)
            if (result != null && result != SyncStatus.Current) return result
        }
        var conflict = false
        repeat(3) {
            val reply = send("{}")
            currentCoroutineContext().ensureActive()
            if (reply.status != 200) return failure(reply.status)
            val snapshot = Json.decodeFromString<Snapshot>(reply.body)
            val cloud = snapshot.checkedData()
            var next: Checkpoint? = null
            reconcile { local, raw ->
                val last = raw?.let { Json.decodeFromString<Checkpoint>(it) }
                check(last?.pending == null)
                check(snapshot.revision >= (last?.base?.revision ?: 0L))
                val common = last?.base?.checkedData() ?: SyncData()
                if (last?.base?.revision == snapshot.revision) check(common == cloud)
                val merged = mergeChanges(common, local, cloud)
                conflict = conflict || merged.preservedConflict
                val deviceId = last?.deviceId ?: newSyncId()
                val data = merged.data
                val pending = if (data == cloud) null else Push(
                    snapshot.revision, deviceId, newSyncId(), data.trips.values.toList(), data.savedPlaces.sorted(),
                )
                val state = Checkpoint(deviceId, snapshot, pending)
                next = state
                data to Json.encodeToString(state)
            }
            val state = checkNotNull(next)
            val result = if (state.pending == null) SyncStatus.Current else upload(state)
            if (result == SyncStatus.Current) return if (conflict) SyncStatus.Conflict else result
            if (result != null) return result
        }
        return SyncStatus.Retry
    }
}
