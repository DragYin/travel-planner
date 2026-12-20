package com.example.travelplanner.data.trip

import com.example.travelplanner.data.Place
import com.example.travelplanner.data.PlaceCatalog
import kotlinx.datetime.TimeZone

data class TripDestination(
    val id: String,
    val name: String,
    val location: String,
    val timeZone: TimeZone,
    val place: Place?,
) {
    val isCatalogPlace: Boolean get() = place != null

    companion object {
        private const val Prefix = "local:"
        internal const val MaxNameLength = 80

        fun from(place: Place) = TripDestination(place.id, place.name, place.location, place.timeZone, place)

        fun custom(name: String, timeZone: TimeZone): TripDestination {
            val title = name.trim()
            require(title.length in 1..MaxNameLength && title.none { it.isISOControl() })
            // A fixed offset can contain colons. Only the zone needs escaping, the title is the entire suffix.
            val zone = timeZone.id.replace(":", "%3A")
            return TripDestination("$Prefix$zone:$title", title, timeZone.id.replace('_', ' '), timeZone, null)
        }

        fun resolve(id: String): TripDestination? {
            if (!id.startsWith(Prefix)) return PlaceCatalog.places.firstOrNull { it.id == id }?.let(::from)
            val split = id.indexOf(':', Prefix.length)
            if (split <= Prefix.length || split == id.lastIndex) return null
            val zone = id.substring(Prefix.length, split).replace("%3A", ":")
            return try {
                custom(id.substring(split + 1), TimeZone.of(zone)).takeIf { it.id == id }
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
