package com.example.travelplanner.data

import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.munnar_card
import com.example.travelplanner.resources.munnar_cover
import com.example.travelplanner.resources.rohtang_card
import com.example.travelplanner.resources.rohtang_cover
import org.jetbrains.compose.resources.DrawableResource

data class Place(
    val id: String,
    val name: String,
    val region: String,
    val location: String,
    val cardImage: DrawableResource,
    val coverImage: DrawableResource,
    val price: String,
    val duration: String,
    val temperature: String,
    val rating: String,
    val overview: String,
    val details: String,
)

object PlaceCatalog {
    val places = listOf(
        Place(
            id = "rohtang-tunnel",
            name = "Rohtang Tunnel",
            region = "Leh–Manali",
            location = "Himachal, India",
            cardImage = Res.drawable.rohtang_card,
            coverImage = Res.drawable.rohtang_cover,
            price = "299/-",
            duration = "8 hours",
            temperature = "16 °C",
            rating = "4.8",
            overview = "Atal Tunnel is a highway tunnel built under the Rohtang Pass in the eastern Pir Panjal range of the Himalayas. It connects Manali with the Lahaul Valley.",
            details = "Road trip · Northern India\n\nThe tunnel is approximately 9 km long. Check road conditions and local travel notices before setting out.",
        ),
        Place(
            id = "munnar",
            name = "Munnar",
            region = "Idukki",
            location = "Kerala, India",
            cardImage = Res.drawable.munnar_card,
            coverImage = Res.drawable.munnar_cover,
            price = "299/-",
            duration = "8 hours",
            temperature = "16 °C",
            rating = "4.5",
            overview = "Munnar is a hill station in the Western Ghats in Kerala, India. Its hills are covered with tea gardens, with winding roads and viewpoints across the valley.",
            details = "Hill station · Southern India\n\nExplore tea estates and hillside viewpoints, then leave time for the drives between stops.",
        ),
    )
}
