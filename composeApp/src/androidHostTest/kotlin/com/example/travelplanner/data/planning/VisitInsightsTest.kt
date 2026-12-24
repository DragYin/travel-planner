package com.example.travelplanner.data.planning

import com.example.travelplanner.data.weather.forecastLocation
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.planning_data_republic_day
import com.example.travelplanner.resources.planning_data_tet_2027
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitInsightsTest {
    private val vietnamPlaces = listOf("da-lat", "hoi-an", "phu-quoc")

    @Test
    fun tetHolidayIsBusyAtAllThreeVietnamDestinations() {
        for (place in vietnamPlaces) {
            for (day in 4..10) {
                val details = checkNotNull(visitInsights(place, LocalDate(2027, 2, day)))
                assertEquals(CrowdLevel.BUSY, details.crowd)
                assertTrue(CrowdFactor.HOLIDAY in details.crowdFactors)
                assertTrue(details.isRecommendedSeason)
                assertTrue(details.notices.any { it.title == Res.string.planning_data_tet_2027 && it.isConfirmed })
            }
            for (day in listOf(3, 11)) {
                val details = checkNotNull(visitInsights(place, LocalDate(2027, 2, day)))
                assertFalse(CrowdFactor.HOLIDAY in details.crowdFactors)
            }
        }
    }

    @Test
    fun indiaHolidaysStayWithLegacyDestinations() {
        val republicDay = LocalDate(2027, 1, 26)
        for (place in listOf("rohtang-tunnel", "munnar")) {
            val details = checkNotNull(visitInsights(place, republicDay))
            assertTrue(details.notices.any { it.title == Res.string.planning_data_republic_day })
        }
        for (place in vietnamPlaces) {
            val details = checkNotNull(visitInsights(place, republicDay))
            assertFalse(CrowdFactor.HOLIDAY in details.crowdFactors)
        }
    }

    @Test
    fun forecastUsesDestinationSpecificCoordinatesAndTimeZone() {
        val vietnamForecasts = vietnamPlaces.map { checkNotNull(forecastLocation(it)) }
        assertEquals(3, vietnamForecasts.distinctBy { it.latitude to it.longitude }.size)
        for (location in vietnamForecasts) {
            assertEquals("Asia/Ho_Chi_Minh", location.timeZone.id)
            assertTrue(location.latitude in 8.0..24.0 && location.longitude in 102.0..110.0)
        }
        assertEquals("Asia/Kolkata", forecastLocation("munnar")?.timeZone?.id)
        assertEquals(3060, forecastLocation("rohtang-tunnel")?.elevation)
        assertNull(forecastLocation("custom-destination"))
    }
}
