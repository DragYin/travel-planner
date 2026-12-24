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

// How strongly each signal moves a place up or down the list.
private const val StyleWeight = 2
private const val SavedAffinityWeight = 2
private const val VisitedAffinityWeight = 3
private const val BookmarkBonus = 5
private const val VisitedPenalty = 4

/**
 * Orders [places] from the best match to the weakest one.
 *
 * Every place gets a score:
 * - it goes up when the place fits the chosen travel style, when it is saved, and when it shares
 *   interests with places the user saved or visited;
 * - it goes down when the user has already been there, or when it resembles a skipped place.
 *
 * Skipped places are left out. Places with the same score keep the order they have in [places].
 */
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
        val score = styleFit * StyleWeight +
            savedAffinity * SavedAffinityWeight +
            visitedAffinity * VisitedAffinityWeight -
            skippedAffinity +
            (if (bookmarked) BookmarkBonus else 0) -
            (if (visited) VisitedPenalty else 0)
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

private enum class Interest {
    MOUNTAIN_SCENERY,
    SCENIC_DRIVE,
    OUTDOORS,
    QUIET_RETREAT,
    TEA_CULTURE,
    BEACH,
    HERITAGE,
    LOCAL_FOOD,
}

/** How well a place suits each travel style, from 0 to 5, and what people go there for. */
private data class RecommendationProfile(val explore: Int, val relax: Int, val interests: Set<Interest>)

// The scores are the team's own estimates, not measured data. The keys must match the ids in PlaceCatalog.
private val recommendationProfiles = mapOf(
    "da-lat" to RecommendationProfile(
        explore = 5,
        relax = 2,
        interests = setOf(
            Interest.MOUNTAIN_SCENERY, Interest.SCENIC_DRIVE, Interest.OUTDOORS, Interest.QUIET_RETREAT,
        ),
    ),
    "hoi-an" to RecommendationProfile(
        explore = 4,
        relax = 3,
        interests = setOf(Interest.HERITAGE, Interest.LOCAL_FOOD, Interest.BEACH),
    ),
    "phu-quoc" to RecommendationProfile(
        explore = 2,
        relax = 5,
        interests = setOf(Interest.BEACH, Interest.OUTDOORS, Interest.LOCAL_FOOD),
    ),
    // No longer suggested, but older bookmarks and marks can still point to them.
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

/** Counts the interests this place shares with each of [placeIds]. */
private fun RecommendationProfile?.affinityTo(placeIds: Set<String>): Int {
    if (this == null) return 0
    return placeIds.sumOf { id ->
        recommendationProfiles[id]?.interests?.intersect(interests)?.size ?: 0
    }
}
