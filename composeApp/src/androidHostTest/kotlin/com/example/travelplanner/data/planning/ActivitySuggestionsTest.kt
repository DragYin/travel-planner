package com.example.travelplanner.data.planning

import com.example.travelplanner.data.trip.TripDestination
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivitySuggestionsTest {
    private val zone = TimeZone.of("Asia/Ho_Chi_Minh")

    private fun activity(id: String) = activityCatalog.single { it.id == id }

    private fun typed(name: String) = activitiesFor(TripDestination.custom(name, zone))

    @Test
    fun showIsNotSuggestedOnTuesday() {
        val hoiAn = typed("Hội An")
        val tuesday = LocalDate(2026, 12, 29).toEpochDays()
        assertFalse(hoiAn.openOn(tuesday).any { it.id == "hoi-an-memories" })
        assertEquals(7, hoiAn.openOn(tuesday).size)
        assertEquals(8, hoiAn.openOn(tuesday + 1).size)
    }

    @Test
    fun typedDestinationFindsItsActivitiesWithOrWithoutAccents() {
        listOf("Đà Lạt", "da lat", "Dalat 2026").forEach { name ->
            assertEquals(name, setOf(DaLatId), typed(name).map { it.placeId }.toSet())
        }
        assertTrue(typed("Vietnam").isEmpty())
    }

    @Test
    fun searchIgnoresAccentsAndWordOrder() {
        assertTrue(matchesSearch("Chợ đêm Đà Lạt", "cho dem"))
        assertTrue(matchesSearch("Chợ đêm Đà Lạt", "lạt chợ "))
        assertTrue(matchesSearch("Chợ đêm Đà Lạt", ""))
        assertFalse(matchesSearch("Chợ đêm Đà Lạt", "bao tang"))
    }

    @Test
    fun showKeepsItsStartTimeAndWarnsWhenTheTimeIsTaken() {
        val show = activity("hoi-an-memories")
        val dinner = listOf(BusyTime(start = 19 * 60 + 30, minutes = 60))
        assertEquals(20 * 60, suggestedStart(show, dinner))
        assertEquals(ActivityTimeWarning.TIME_TAKEN, timeWarning(show, 20 * 60, dinner))
        assertEquals(ActivityTimeWarning.FIXED_START, timeWarning(show, 19 * 60, emptyList()))
        assertNull(timeWarning(show, 20 * 60, emptyList()))
    }

    @Test
    fun flexibleActivityMovesToTheNextFreeOpenTime() {
        val museum = activity("da-lat-museum")
        assertEquals(8 * 60, suggestedStart(museum, emptyList()))
        // The museum closes for lunch, so a busy morning moves the visit to 13:30.
        assertEquals(13 * 60 + 30, suggestedStart(museum, listOf(BusyTime(8 * 60, 180))))
        assertEquals(ActivityTimeWarning.OUTSIDE_HOURS, timeWarning(museum, 11 * 60, emptyList()))
    }

    @Test
    fun everyActivityHasASuggestedTimeWithoutWarnings() {
        activityCatalog.forEach { activity ->
            assertNull(activity.id, timeWarning(activity, suggestedStart(activity, emptyList()), emptyList()))
        }
    }
}
