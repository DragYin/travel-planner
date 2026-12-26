package com.example.travelplanner.data.trip

import com.example.travelplanner.data.PlaceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SuggestedDestinationsTest {
    @Test
    fun `every suggested place is found by its own name`() {
        PlaceCatalog.places.forEach { assertEquals(it, placeNamed(it.name)) }
    }

    @Test
    fun `typing without accents or capitals finds the place`() {
        assertEquals("da-lat", placeNamed(" dalat ")?.id)
        assertEquals("hoi-an", placeNamed("hoi an")?.id)
        assertEquals("phu-quoc", placeNamed("PHÚ QUỐC")?.id)
    }

    @Test
    fun `a longer title keeps its name but still points to the place`() {
        assertNull(placeNamed("Đà Lạt 2026"))
        assertEquals("da-lat", placeMentionedIn("Đà Lạt 2026")?.id)
    }

    @Test
    fun `other cities are not matched`() {
        listOf("", "Paris", "Đi chơi với lớp").forEach {
            assertNull(placeNamed(it))
            assertNull(placeMentionedIn(it))
        }
    }
}
