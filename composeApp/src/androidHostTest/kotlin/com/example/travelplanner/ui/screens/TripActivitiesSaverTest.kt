package com.example.travelplanner.ui.screens

import androidx.compose.runtime.saveable.SaverScope
import com.example.travelplanner.data.trip.TripActivity
import org.junit.Assert.assertEquals
import org.junit.Test

class TripActivitiesSaverTest {
    private val scope = object : SaverScope {
        override fun canBeSaved(value: Any) = true
    }

    @Test
    fun deletingLastActivityRestoresAnExplicitlyEmptyDraft() {
        val saved = with(tripActivitiesSaver) { checkNotNull(scope.save(emptyList())) }
        assertEquals(emptyList<TripActivity>(), tripActivitiesSaver.restore(saved))
    }

    @Test
    fun previousFourFieldFormatStillRoundTrips() {
        val fields = arrayListOf("a", "20789", "540", "Đồi chè", "b", "20790", "630", "Lake")
        val activities = listOf(
            TripActivity("a", 20789L, 540, "Đồi chè"),
            TripActivity("b", 20790L, 630, "Lake"),
        )
        assertEquals(activities, tripActivitiesSaver.restore(fields))
        assertEquals(fields, with(tripActivitiesSaver) { scope.save(activities) })
    }
}
