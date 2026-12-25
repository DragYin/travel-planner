package com.example.travelplanner.data.planning

import com.example.travelplanner.data.PlaceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RecommendPlacesTest {
    private val places = PlaceCatalog.places

    private fun recommend(
        style: TravelStyle? = null,
        feedback: Map<String, PlaceFeedback> = emptyMap(),
        savedIds: Set<String> = emptySet(),
    ) = recommendPlaces(places, TravelPreferences(style, feedback), savedIds)

    private fun List<PlaceRecommendation>.ids() = map { it.place.id }

    @Test
    fun switchingTravelStyleReordersTheSuggestions() {
        assertEquals(listOf("da-lat", "hoi-an", "phu-quoc"), recommend(TravelStyle.EXPLORE).ids())
        assertEquals(listOf("phu-quoc", "hoi-an", "da-lat"), recommend(TravelStyle.RELAX).ids())
    }

    @Test
    fun skippedPlacesAreNotSuggested() {
        val result = recommend(TravelStyle.RELAX, mapOf("phu-quoc" to PlaceFeedback.SKIPPED))
        assertFalse("phu-quoc" in result.ids())
        assertEquals(2, result.size)
    }

    @Test
    fun aSavedPlaceComesFirstAndLiftsSimilarPlaces() {
        val result = recommend(savedIds = setOf("phu-quoc"))
        // Hoi An shares two interests with Phu Quoc and Da Lat shares one.
        assertEquals(listOf("phu-quoc", "hoi-an", "da-lat"), result.ids())
        assertEquals(RecommendationReason.BOOKMARK, result[0].reason)
        assertEquals(RecommendationReason.SIMILAR_TO_SAVED, result[1].reason)
    }

    @Test
    fun aVisitedPlaceMovesDownAndLiftsSimilarPlaces() {
        val result = recommend(feedback = mapOf("hoi-an" to PlaceFeedback.VISITED))
        assertEquals(listOf("phu-quoc", "da-lat", "hoi-an"), result.ids())
        assertEquals(RecommendationReason.SIMILAR_TO_VISITED, result[0].reason)
    }

    @Test
    fun withoutAnyChoicesPlacesKeepTheirCatalogOrder() {
        val result = recommend()
        assertEquals(places.map { it.id }, result.ids())
        assertEquals(setOf(RecommendationReason.DISCOVER), result.map { it.reason }.toSet())
    }
}
