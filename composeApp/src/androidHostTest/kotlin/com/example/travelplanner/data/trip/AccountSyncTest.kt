package com.example.travelplanner.data.trip

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountSyncTest {
    private val morning = TripActivity("am", 20_000, 540, "Đồi chè 🌱")
    private val sunset = TripActivity("pm", 20_001, 1_080, "Sunset")
    private val hills = SyncTrip("a".repeat(32), "munnar", 20_000, 20_001, listOf(morning, sunset))
    private val city = hills.copy(id = "b".repeat(32), placeId = "local:Asia/Ho_Chi_Minh:Huế")
    private val first = SyncData(mapOf(hills.id to hills), setOf("munnar"))
    private val second = SyncData(mapOf(city.id to city), setOf("rohtang-tunnel"))
    private val both = SyncData(first.trips + second.trips, first.savedPlaces + second.savedPlaces)

    // Recreate the engine on every call. Only committed rows and the opaque checkpoint survive.
    private class Phone(var rows: SyncData = SyncData()) {
        var checkpoint: String? = null

        suspend fun sync(send: suspend (String) -> SyncReply) = AccountSync(
            read = { checkpoint },
            write = { checkpoint = it },
            reconcile = { merge ->
                val (updated, state) = merge(rows, checkpoint)
                rows = updated
                checkpoint = state
            },
            send = send,
        ).sync()
    }

    private class Cloud {
        var revision = 0L
        var rows = SyncData()
        private val receipts = mutableMapOf<Pair<String, String>, SyncReply>()

        fun send(body: String): SyncReply {
            if (body == "{}") return snapshot(revision, rows.trips.values.toList(), rows.savedPlaces.toList())
            val message = Json.parseToJsonElement(body).jsonObject
            val key = message.getValue("deviceId").jsonPrimitive.content to
                message.getValue("mutationId").jsonPrimitive.content
            receipts[key]?.let { return it }
            if (message.getValue("revision").jsonPrimitive.long != revision) return SyncReply(409)
            val trips = Json.decodeFromJsonElement<List<SyncTrip>>(message.getValue("trips"))
            rows = SyncData(trips.associateBy { it.id }, Json.decodeFromJsonElement(message.getValue("savedPlaces")))
            revision++
            return SyncReply(200, """{"revision":$revision}""").also { receipts[key] = it }
        }
    }

    @Test
    fun firstSyncUnitesExistingTripsAndBookmarksAndRestoresAnEmptyPhone() = runBlocking {
        val cloud = Cloud()
        val a = Phone(first)
        val b = Phone(second)
        assertEquals(SyncStatus.Current, a.sync(cloud::send))
        assertEquals(SyncStatus.Current, b.sync(cloud::send))
        assertEquals(both, b.rows)
        val fresh = Phone()
        assertEquals(SyncStatus.Current, fresh.sync(cloud::send))
        assertEquals(both, fresh.rows)
        assertEquals(2L, cloud.revision)
    }

    @Test
    fun upgradedPhonePreservesLegacyDataWhenAddingVietnamTripsAndBookmarks() = runBlocking {
        val cloud = Cloud()
        val upgrade = Phone(both)
        assertEquals(SyncStatus.Current, upgrade.sync(cloud::send))
        assertEquals(1L, cloud.revision)

        // A saved checkpoint from the old catalog and an offline edit on the upgraded phone.
        val vietnam = hills.copy(id = "c".repeat(32), placeId = "da-lat")
        val mixed = SyncData(both.trips + (vietnam.id to vietnam), both.savedPlaces + "da-lat")
        upgrade.rows = mixed
        assertEquals(SyncStatus.Current, upgrade.sync(cloud::send))
        assertEquals(mixed, cloud.rows)

        val secondPhone = Phone()
        assertEquals(SyncStatus.Current, secondPhone.sync(cloud::send))
        assertEquals(mixed, secondPhone.rows)
        assertEquals(2L, cloud.revision)
    }

    @Test
    fun rejectedVietnamWriteAgainstOlderServerRetainsLegacyAndOfflineEdits() = runBlocking {
        val cloud = Cloud()
        val phone = Phone(first)
        assertEquals(SyncStatus.Current, phone.sync(cloud::send))
        val vietnam = hills.copy(id = "c".repeat(32), placeId = "phu-quoc")
        val mixed = SyncData(first.trips + (vietnam.id to vietnam), first.savedPlaces + "phu-quoc")
        phone.rows = mixed

        val legacyServerResult = phone.sync { request ->
            if (request == "{}") cloud.send(request) else SyncReply(400)
        }
        assertEquals(SyncStatus.Retry, legacyServerResult)
        assertEquals(mixed, phone.rows)
        assertEquals(first, cloud.rows)
        assertEquals(1L, cloud.revision)

        assertEquals(SyncStatus.Current, phone.sync(cloud::send))
        assertEquals(mixed, cloud.rows)
        assertEquals(2L, cloud.revision)
    }

    @Test
    fun eachPhoneCanRemoveDifferentTripsAndSavedPlacesWithoutResurrection() = runBlocking {
        val cloud = Cloud()
        val a = Phone(both)
        val b = Phone()
        a.sync(cloud::send)
        b.sync(cloud::send)
        a.rows = first
        b.rows = second
        a.sync(cloud::send)
        b.sync(cloud::send)
        a.sync(cloud::send)
        assertEquals(SyncData(), cloud.rows)
        assertEquals(cloud.rows, a.rows)
        assertEquals(cloud.rows, b.rows)
    }

    @Test
    fun conflictingEditsKeepTwoCompletePlansAndConvergeWithoutExtraCopies() = runBlocking {
        val cloud = Cloud()
        val a = Phone(first)
        val b = Phone()
        a.sync(cloud::send)
        b.sync(cloud::send)
        val early = hills.copy(activities = listOf(morning))
        val late = hills.copy(activities = listOf(sunset))
        a.rows = first.copy(trips = mapOf(hills.id to early))
        b.rows = first.copy(trips = mapOf(hills.id to late))
        a.sync(cloud::send)
        assertEquals(SyncStatus.Conflict, b.sync(cloud::send))
        assertEquals(early, cloud.rows.trips[hills.id])
        assertEquals(2, cloud.rows.trips.size)
        assertEquals(late, cloud.rows.trips.values.single { it.id != hills.id }.copy(id = hills.id))
        assertEquals(SyncStatus.Current, a.sync(cloud::send))
        assertEquals(SyncStatus.Current, b.sync(cloud::send))
        assertEquals(a.rows, b.rows)
        assertEquals(3L, cloud.revision)
    }

    @Test
    fun editingOnEitherDeviceWinsOverConcurrentDeletion() {
        val modified = hills.copy(activities = listOf(sunset))
        val edited = SyncData(mapOf(hills.id to modified))
        val expected = MergeResult(edited, preservedConflict = true)
        assertEquals(expected, mergeChanges(first, edited, SyncData()))
        assertEquals(expected, mergeChanges(first, SyncData(), edited))
        assertFalse(mergeChanges(first, edited, edited).preservedConflict)
    }

    @Test
    fun staleWriteRefetchesAndRebasesWithoutDroppingTheOtherDevicesWork() = runBlocking {
        val cloud = Cloud()
        val a = Phone(first)
        var raced = false
        val result = a.sync { request ->
            if (request != "{}" && !raced) {
                raced = true
                Phone(second).sync(cloud::send)
            }
            cloud.send(request)
        }
        assertEquals(SyncStatus.Current, result)
        assertEquals(both, cloud.rows)
        assertEquals(both, a.rows)
        assertEquals(2L, cloud.revision)
    }

    @Test
    fun lostReceiptReplaysIdenticalMutationBeforeMergingLaterDeletionAndOfflineAddition() = runBlocking {
        val cloud = Cloud()
        val a = Phone(first)
        var lost = ""
        val result = a.sync { request ->
            val reply = cloud.send(request)
            if (request == "{}") reply else {
                lost = request
                SyncReply(0)
            }
        }
        assertEquals(SyncStatus.Offline, result)
        assertEquals(first, cloud.rows)
        val b = Phone()
        b.sync(cloud::send)
        b.rows = SyncData()
        b.sync(cloud::send)
        a.rows = both
        val requests = mutableListOf<String>()
        assertEquals(SyncStatus.Current, a.sync {
            requests.add(it)
            cloud.send(it)
        })
        assertEquals(lost, requests.first())
        assertEquals(second, cloud.rows)
        assertEquals(second, a.rows)
        assertEquals(3L, cloud.revision)
    }

    @Test
    fun editsWhileUploadingStayLocalUntilNextPassAndSurviveRevokedCredentials() = runBlocking {
        val cloud = Cloud()
        val a = Phone(first)
        a.sync { request ->
            if (request != "{}") a.rows = both
            cloud.send(request)
        }
        assertEquals(first, cloud.rows)
        assertEquals(SyncStatus.Expired, a.sync { SyncReply(401) })
        assertEquals(both, a.rows)
        assertEquals(SyncStatus.Current, a.sync(cloud::send))
        assertEquals(both, cloud.rows)
    }

    @Test
    fun malformedSnapshotsNeverReachLocalRowsOrCheckpoint() {
        val phone = Phone(second)
        val bad = listOf(
            snapshot(-1, listOf(hills)),
            snapshot(1, listOf(hills, hills)),
            snapshot(1, listOf(hills.copy(id = "bad"))),
            snapshot(1, listOf(hills.copy(placeId = "local:Not/AZone:Huế"))),
            snapshot(1, listOf(hills.copy(endEpochDay = hills.startEpochDay - 1))),
            snapshot(1, listOf(hills.copy(activities = listOf(morning, morning)))),
            snapshot(1, listOf(hills.copy(activities = listOf(morning.copy(minuteOfDay = 1_440))))),
            snapshot(1, listOf(hills.copy(activities = listOf(morning.copy(epochDay = 1))))),
            snapshot(1, emptyList(), listOf("invalid")),
        )
        for (reply in bad) {
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { phone.sync { reply } }
            }
            assertEquals(second, phone.rows)
            assertNull(phone.checkpoint)
        }
    }

    @Test
    fun importedActivitiesUseDayTimeAndIdOrder() = runBlocking {
        val phone = Phone()
        val tie = morning.copy(id = "second")
        val incoming = hills.copy(activities = listOf(sunset, tie, morning))
        val result = phone.sync {
            assertEquals("{}", it)
            snapshot(1, listOf(incoming))
        }
        assertEquals(SyncStatus.Current, result)
        assertEquals(listOf(morning, tie, sunset), phone.rows.trips.getValue(hills.id).activities)
    }

    @Test
    fun oversizedUploadCanBeCorrectedWithoutLosingLocalRows() = runBlocking {
        val large = hills.copy(activities = listOf(morning.copy(title = "x".repeat(2 * 1024 * 1024))))
        val phone = Phone(SyncData(mapOf(large.id to large)))
        val cloud = Cloud()
        assertEquals(SyncStatus.TooLarge, phone.sync(cloud::send))
        assertEquals(large, phone.rows.trips[large.id])
        assertEquals(0L, cloud.revision)
        phone.rows = first
        assertEquals(SyncStatus.Current, phone.sync(cloud::send))
        assertEquals(first, cloud.rows)
    }

    @Test
    fun serverRollbackCannotErasePreviouslySyncedRows() {
        val phone = Phone(first)
        val cloud = Cloud()
        runBlocking { phone.sync(cloud::send) }
        val checkpoint = phone.checkpoint
        assertThrows(IllegalStateException::class.java) {
            runBlocking { phone.sync { snapshot(0L, emptyList()) } }
        }
        assertEquals(first, phone.rows)
        assertEquals(checkpoint, phone.checkpoint)
    }

    companion object {
        private fun snapshot(revision: Long, trips: List<SyncTrip>, saved: List<String> = emptyList()): SyncReply {
            val plans = Json.encodeToString(trips)
            val ids = Json.encodeToString(saved)
            return SyncReply(200, """{"revision":$revision,"trips":$plans,"savedPlaces":$ids}""")
        }
    }
}
