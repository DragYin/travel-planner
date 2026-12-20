package com.example.travelplanner.data

import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.munnar_card
import com.example.travelplanner.resources.munnar_cover
import com.example.travelplanner.resources.places_munnar_details
import com.example.travelplanner.resources.places_munnar_overview
import com.example.travelplanner.resources.places_rohtang_details
import com.example.travelplanner.resources.places_rohtang_overview
import com.example.travelplanner.resources.rohtang_card
import com.example.travelplanner.resources.rohtang_cover
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class Place(
    val id: String,
    val name: String,
    val region: String,
    val location: String,
    val timeZone: TimeZone,
    val cardImage: DrawableResource,
    val coverImage: DrawableResource,
    val price: String,
    val durationHours: Int,
    val rating: String,
    val overview: StringResource,
    val details: StringResource,
)

object PlaceCatalog {
    private val indiaTimeZone = TimeZone.of("Asia/Kolkata")

    val places = listOf(
        Place(
            id = "rohtang-tunnel",
            name = "Rohtang Tunnel",
            region = "Leh–Manali",
            location = "Himachal, India",
            timeZone = indiaTimeZone,
            cardImage = Res.drawable.rohtang_card,
            coverImage = Res.drawable.rohtang_cover,
            price = "299/-",
            durationHours = 8,
            rating = "4.8",
            overview = Res.string.places_rohtang_overview,
            details = Res.string.places_rohtang_details,
        ),
        Place(
            id = "munnar",
            name = "Munnar",
            region = "Idukki",
            location = "Kerala, India",
            timeZone = indiaTimeZone,
            cardImage = Res.drawable.munnar_card,
            coverImage = Res.drawable.munnar_cover,
            price = "299/-",
            durationHours = 8,
            rating = "4.5",
            overview = Res.string.places_munnar_overview,
            details = Res.string.places_munnar_details,
        ),
    )
}
