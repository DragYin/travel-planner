package com.example.travelplanner.data

import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.da_lat
import com.example.travelplanner.resources.hoi_an
import com.example.travelplanner.resources.phu_quoc
import com.example.travelplanner.resources.places_da_lat_details
import com.example.travelplanner.resources.places_da_lat_overview
import com.example.travelplanner.resources.places_hoi_an_details
import com.example.travelplanner.resources.places_hoi_an_overview
import com.example.travelplanner.resources.places_phu_quoc_details
import com.example.travelplanner.resources.places_phu_quoc_overview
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

data class PlacePhotoCredit(val author: String, val license: String)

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
    val photoCredit: PlacePhotoCredit? = null,
)

object PlaceCatalog {
    private val indiaTimeZone = TimeZone.of("Asia/Kolkata")

    private val previousPlaces = listOf(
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

    private val vietnamTimeZone = TimeZone.of("Asia/Ho_Chi_Minh")

    val places = listOf(
        Place(
            id = "da-lat",
            name = "Đà Lạt",
            region = "",
            location = "Lâm Đồng, Việt Nam",
            timeZone = vietnamTimeZone,
            cardImage = Res.drawable.da_lat,
            coverImage = Res.drawable.da_lat,
            price = "500.000 ₫",
            durationHours = 8,
            rating = "4.8",
            overview = Res.string.places_da_lat_overview,
            details = Res.string.places_da_lat_details,
            photoCredit = PlacePhotoCredit("P. Hughes", "CC BY 4.0"),
        ),
        Place(
            id = "hoi-an",
            name = "Hội An",
            region = "",
            location = "Đà Nẵng, Việt Nam",
            timeZone = vietnamTimeZone,
            cardImage = Res.drawable.hoi_an,
            coverImage = Res.drawable.hoi_an,
            price = "450.000 ₫",
            durationHours = 6,
            rating = "4.9",
            overview = Res.string.places_hoi_an_overview,
            details = Res.string.places_hoi_an_details,
            photoCredit = PlacePhotoCredit("AJ Oswald", "CC BY-SA 2.0"),
        ),
        Place(
            id = "phu-quoc",
            name = "Phú Quốc",
            region = "",
            location = "An Giang, Việt Nam",
            timeZone = vietnamTimeZone,
            cardImage = Res.drawable.phu_quoc,
            coverImage = Res.drawable.phu_quoc,
            price = "650.000 ₫",
            durationHours = 8,
            rating = "4.7",
            overview = Res.string.places_phu_quoc_overview,
            details = Res.string.places_phu_quoc_details,
            photoCredit = PlacePhotoCredit("ntt", "CC BY-SA 3.0"),
        ),
    )

    // Older trips and bookmarks keep their original IDs, photos and time zones.
    private val placesById = (places + previousPlaces).associateBy(Place::id)

    fun get(id: String): Place? = placesById[id]
}
