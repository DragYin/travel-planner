package com.example.travelplanner.data.trip

import com.example.travelplanner.data.PlaceCatalog
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class TripDestinationTest {
    @Test
    fun existingPlaceIdsKeepTheirPhotosAndTimeZones() {
        val legacyIds = setOf("munnar", "rohtang-tunnel")
        val visibleIds = setOf("da-lat", "hoi-an", "phu-quoc")
        assertEquals(visibleIds, PlaceCatalog.places.map { it.id }.toSet())
        for (id in legacyIds + visibleIds) {
            val place = requireNotNull(PlaceCatalog.get(id))
            val destination = requireNotNull(TripDestination.resolve(place.id))
            assertEquals(TripDestination.from(place), destination)
            assertSame(place, destination.place)
            val expectedZone = if (id in legacyIds) "Asia/Kolkata" else "Asia/Ho_Chi_Minh"
            assertEquals(TimeZone.of(expectedZone), destination.timeZone)
        }
    }

    @Test
    fun localTitlesKeepUnicodeAndDelimiters() {
        val title = "Huế: Đồi Vọng Cảnh / 100% 🌅: %3A"
        val zone = TimeZone.of("Asia/Ho_Chi_Minh")
        val custom = TripDestination.custom("  $title  ", zone)
        assertEquals("local:Asia/Ho_Chi_Minh:$title", custom.id)
        val restored = requireNotNull(TripDestination.resolve(custom.id))
        assertEquals(custom, restored)
        assertEquals(title, restored.name)
        assertEquals(zone, restored.timeZone)
        assertNull(restored.place)
    }

    @Test
    fun fixedOffsetsCannotBeConfusedWithPartOfTheTitle() {
        val custom = TripDestination.custom("11:30", TimeZone.of("+05:30"))
        assertEquals("local:+05%3A30:11:30", custom.id)
        assertEquals(custom, TripDestination.resolve(custom.id))
    }

    @Test
    fun unknownAndMalformedIdsDoNotProducePlaceholderPlaces() {
        listOf(
            "missing", "", "local:", "local:UTC", "local::Paris", "local:UTC:",
            "local:UTC:  ", "local:UTC:Hello\nWorld", "local:Unknown/City:Paris",
            "local:UTC:" + "a".repeat(TripDestination.MaxNameLength + 1),
        ).forEach { assertNull(it, TripDestination.resolve(it)) }
    }
}
