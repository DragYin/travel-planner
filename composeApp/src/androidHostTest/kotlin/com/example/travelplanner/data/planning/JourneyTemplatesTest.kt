package com.example.travelplanner.data.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyTemplatesTest {
    @Test
    fun everyVietnamDestinationHasCompleteThreeDayRoutes() {
        for (placeId in listOf(DaLatId, HoiAnId, PhuQuocId)) {
            val templates = journeyTemplates(placeId)
            assertTrue(placeId, templates.size >= 2)
            assertEquals(placeId, templates.size, templates.distinctBy { it.id }.size)
            for (template in templates) {
                val route = "$placeId/${template.id}"
                assertEquals(route, listOf(0, 1, 2), template.stops.map { it.dayIndex }.distinct().sorted())
                assertEquals(route, template.stops.size, template.stops.distinctBy { it.id }.size)
                assertEquals(route, template.stops.size, template.stops.distinctBy { it.dayIndex to it.minuteOfDay }.size)
                assertTrue(route, template.stops.all { it.minuteOfDay in 0 until 24 * 60 })
            }
        }
    }

    @Test
    fun destinationsDoNotShareStops() {
        val ids = listOf(DaLatId, HoiAnId, PhuQuocId).flatMap { place -> journeyStops(place).map { it.id } }
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun stopsBelongToTheSelectedDestination() {
        val sea = selectedJourneyStops(PhuQuocId, "sea", emptyList(), 1)
        assertEquals(listOf("sao-beach", "prison", "dinh-cau"), sea.map { it.id })
        assertTrue(selectedJourneyStops(DaLatId, "sea", listOf("sao-beach"), 3).isEmpty())
        assertTrue(selectedJourneyStops("unknown", "hill", listOf("langbiang"), 3).isEmpty())
    }

    @Test
    fun aSharedStopFollowsTheRouteScheduleAndDaysOutsideTheTripAreOmitted() {
        val stops = selectedJourneyStops(PhuQuocId, "forest", listOf("pepper-garden"), 2)
        assertEquals(listOf("national-park", "tranh-stream", "ganh-dau", "pepper-garden"), stops.map { it.id })
        assertEquals(listOf(0, 0, 1, 1), stops.map { it.dayIndex })
        assertEquals(14 * 60, stops.last().minuteOfDay)
    }

    @Test
    fun requestedExtrasFitTheLastDayWithoutRepeatsOrForeignStops() {
        val extras = listOf("an-bang", "an-bang", "ancient-town", "langbiang")
        val stops = selectedJourneyStops(HoiAnId, "heritage", extras, 1)
        assertEquals(
            listOf("an-bang", "ancient-town", "japanese-bridge", "phuc-kien", "lantern-market"),
            stops.map { it.id },
        )
        assertTrue(stops.all { it.dayIndex == 0 })
    }

    @Test
    fun blankPlansOnlyIncludeRequestedStops() {
        val extra = selectedJourneyStops(DaLatId, null, listOf("cau-dat"), 1).single()
        assertEquals("cau-dat", extra.id)
        assertEquals(0, extra.dayIndex)
        assertTrue(selectedJourneyStops(DaLatId, null, emptyList(), 1).isEmpty())
    }

    @Test
    fun emptyDateRangeExcludesTemplateAndExtraStops() {
        assertTrue(selectedJourneyStops(DaLatId, "hill", listOf("cau-dat"), 0).isEmpty())
    }
}
