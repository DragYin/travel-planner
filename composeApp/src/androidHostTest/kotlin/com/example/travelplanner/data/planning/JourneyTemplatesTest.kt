package com.example.travelplanner.data.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyTemplatesTest {
    @Test
    fun stopsBelongToTheSelectedDestination() {
        val snow = selectedJourneyStops("rohtang-tunnel", "snow", emptyList(), 1)
        assertEquals(listOf("solang", "atal-tunnel", "sissu"), snow.map { it.id })
        assertTrue(selectedJourneyStops("munnar", "snow", listOf("sissu"), 3).isEmpty())
        assertTrue(selectedJourneyStops("unknown", "hill", listOf("top-station"), 3).isEmpty())
    }

    @Test
    fun forestKeepsItsOwnScheduleAndOmitsDaysOutsideTheTrip() {
        val stops = selectedJourneyStops("munnar", "forest", listOf("tea-museum"), 2)
        assertEquals(listOf("eravikulam", "tea-museum", "attukal"), stops.map { it.id })
        assertEquals(listOf(0, 0, 1), stops.map { it.dayIndex })
        assertEquals(14 * 60, stops[1].minuteOfDay)
    }

    @Test
    fun requestedExtrasFitTheLastDayWithoutRepeatsOrForeignStops() {
        val extras = listOf("tea-museum", "tea-museum", "top-station", "sissu")
        val stops = selectedJourneyStops("munnar", "hill", extras, 1)
        assertEquals(listOf("munnar-town", "tea-museum", "mattupetty-dam", "top-station"), stops.map { it.id })
        assertTrue(stops.all { it.dayIndex == 0 })
    }

    @Test
    fun blankPlansOnlyIncludeRequestedStops() {
        val extra = selectedJourneyStops("munnar", null, listOf("kundala"), 1).single()
        assertEquals("kundala", extra.id)
        assertEquals(0, extra.dayIndex)
        assertTrue(selectedJourneyStops("munnar", null, emptyList(), 1).isEmpty())
    }

    @Test
    fun emptyDateRangeExcludesTemplateAndExtraStops() {
        assertTrue(selectedJourneyStops("munnar", "hill", listOf("kundala"), 0).isEmpty())
    }
}
