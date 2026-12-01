package com.example.travelplanner.data.planning

import com.example.travelplanner.data.Place

enum class TravelStyle { EXPLORE, RELAX }

enum class PlaceFeedback { VISITED, SKIPPED }

data class TravelPreferences(
    val style: TravelStyle? = null,
    val feedback: Map<String, PlaceFeedback> = emptyMap(),
)

data class PlaceRecommendation(val place: Place, val reason: RecommendationReason)

enum class RecommendationReason {
    EXPLORE,
    RELAX,
    BOOKMARK,
    SIMILAR_TO_SAVED,
    SIMILAR_TO_VISITED,
    DISCOVER,
}

fun recommendPlaces(
    places: List<Place>,
    preferences: TravelPreferences,
    savedIds: Set<String>,
): List<PlaceRecommendation> {
    val skippedIds = preferences.feedback.filterValues { it == PlaceFeedback.SKIPPED }.keys
    val visitedIds = preferences.feedback.filterValues { it == PlaceFeedback.VISITED }.keys
    val positiveBookmarks = savedIds - skippedIds

    return places.filterNot { it.id in skippedIds }.map { place ->
        val profile = recommendationProfiles[place.id]
        val savedAffinity = profile.affinityTo(positiveBookmarks - place.id)
        val visitedAffinity = profile.affinityTo(visitedIds - place.id)
        val skippedAffinity = profile.affinityTo(skippedIds)
        val bookmarked = place.id in positiveBookmarks
        val visited = place.id in visitedIds
        val styleFit = when (preferences.style) {
            TravelStyle.EXPLORE -> profile?.explore ?: 0
            TravelStyle.RELAX -> profile?.relax ?: 0
            null -> 0
        }
        val score = styleFit + savedAffinity * 2 + visitedAffinity * 3 - skippedAffinity +
            (if (bookmarked) 5 else 0) - (if (visited) 4 else 0)
        val reason = when {
            bookmarked -> RecommendationReason.BOOKMARK
            visitedAffinity > 0 -> RecommendationReason.SIMILAR_TO_VISITED
            savedAffinity > 0 -> RecommendationReason.SIMILAR_TO_SAVED
            styleFit > 0 && preferences.style == TravelStyle.EXPLORE -> RecommendationReason.EXPLORE
            styleFit > 0 && preferences.style == TravelStyle.RELAX -> RecommendationReason.RELAX
            else -> RecommendationReason.DISCOVER
        }
        PlaceRecommendation(place, reason) to score
    }.sortedByDescending { it.second }.map { it.first }
}

private enum class Interest { MOUNTAIN_SCENERY, SCENIC_DRIVE, OUTDOORS, QUIET_RETREAT, TEA_CULTURE }

private data class RecommendationProfile(val explore: Int, val relax: Int, val interests: Set<Interest>)

private val recommendationProfiles = mapOf(
    "rohtang-tunnel" to RecommendationProfile(
        explore = 5,
        relax = 0,
        interests = setOf(Interest.MOUNTAIN_SCENERY, Interest.SCENIC_DRIVE, Interest.OUTDOORS),
    ),
    "munnar" to RecommendationProfile(
        explore = 2,
        relax = 5,
        interests = setOf(Interest.MOUNTAIN_SCENERY, Interest.QUIET_RETREAT, Interest.TEA_CULTURE),
    ),
)

private fun RecommendationProfile?.affinityTo(placeIds: Set<String>): Int {
    if (this == null) return 0
    return placeIds.sumOf { id ->
        recommendationProfiles[id]?.interests?.intersect(interests)?.size ?: 0
    }
}
