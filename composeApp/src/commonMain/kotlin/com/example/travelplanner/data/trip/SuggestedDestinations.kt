package com.example.travelplanner.data.trip

import com.example.travelplanner.data.Place
import com.example.travelplanner.data.PlaceCatalog

/** How people type these names without Vietnamese accents. Keys are [PlaceCatalog] ids. */
private val plainSpellings = mapOf(
    "da-lat" to listOf("Da Lat", "Dalat"),
    "hoi-an" to listOf("Hoi An", "Hoian"),
    "phu-quoc" to listOf("Phu Quoc", "Phuquoc"),
)

private fun Place.spellings() = listOf(name) + plainSpellings[id].orEmpty()

/**
 * The catalog place whose name is exactly what the user typed.
 * A longer title such as "Đà Lạt 2026" stays a custom trip, so the user's own title is kept.
 */
internal fun placeNamed(typed: String): Place? = PlaceCatalog.places.firstOrNull { place ->
    place.spellings().any { it.equals(typed.trim(), ignoreCase = true) }
}

/** The catalog place mentioned anywhere in the title. Used to point the user to its button. */
internal fun placeMentionedIn(typed: String): Place? = PlaceCatalog.places.firstOrNull { place ->
    place.spellings().any { typed.contains(it, ignoreCase = true) }
}
