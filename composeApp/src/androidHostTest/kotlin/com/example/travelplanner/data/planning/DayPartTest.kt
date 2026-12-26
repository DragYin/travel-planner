package com.example.travelplanner.data.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DayPartTest {
    private val daLat = activityCatalog.filter { it.placeId == DaLatId }
    private val museum = daLat.single { it.id == "da-lat-museum" }
    private val train = daLat.single { it.id == "da-lat-train" }

    @Test
    fun everyMinuteBelongsToOnePart() {
        assertEquals(DayPart.MORNING, DayPart.of(0))
        assertEquals(DayPart.MORNING, DayPart.of(11 * 60 + 59))
        assertEquals(DayPart.AFTERNOON, DayPart.of(12 * 60))
        assertEquals(DayPart.EVENING, DayPart.of(18 * 60))
        assertEquals(DayPart.EVENING, DayPart.of(23 * 60 + 59))
    }

    @Test
    fun onlyActivitiesThatCanStartInThePartAreSuggested() {
        assertTrue(train in daLat.startingIn(DayPart.MORNING, ready = 0))
        assertFalse(train in daLat.startingIn(DayPart.AFTERNOON, ready = 0))
        assertFalse(museum in daLat.startingIn(DayPart.EVENING, ready = 0))
        // Someone who is ready at 11:00 has missed the morning train.
        assertFalse(train in daLat.startingIn(DayPart.MORNING, ready = 11 * 60))
    }

    @Test
    fun everyPlaceHasSomethingToDoInEveryPart() {
        activityCatalog.groupBy { it.placeId }.forEach { (place, activities) ->
            DayPart.entries.forEach { assertTrue("$place $it", activities.startingIn(it, ready = 0).isNotEmpty()) }
        }
    }

    @Test
    fun pickedActivityGetsATimeInTheChosenPart() {
        assertEquals(8 * 60, suggestedStartIn(DayPart.MORNING, museum, emptyList(), ready = 0))
        assertEquals(13 * 60 + 30, suggestedStartIn(DayPart.AFTERNOON, museum, emptyList(), ready = 0))
        assertEquals(15 * 60, suggestedStartIn(DayPart.AFTERNOON, museum, emptyList(), ready = 15 * 60))
        // The museum is closed in the evening, so it falls back to its first open time.
        assertEquals(8 * 60, suggestedStartIn(DayPart.EVENING, museum, emptyList(), ready = 0))
    }

    @Test
    fun openTimeFollowsTheLastActivityOfThePart() {
        assertEquals(13 * 60, openTimeIn(DayPart.AFTERNOON, emptyList(), ready = 0))
        assertEquals(14 * 60 + 30, openTimeIn(DayPart.AFTERNOON, listOf(BusyTime(13 * 60, 90)), ready = 0))
        assertEquals(13 * 60, openTimeIn(DayPart.AFTERNOON, listOf(BusyTime(9 * 60, 60)), ready = 0))
    }
}
