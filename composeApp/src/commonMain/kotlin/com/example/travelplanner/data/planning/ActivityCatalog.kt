package com.example.travelplanner.data.planning

import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.activity_da_lat_cafe
import com.example.travelplanner.resources.activity_da_lat_cafe_detail
import com.example.travelplanner.resources.activity_da_lat_datanla
import com.example.travelplanner.resources.activity_da_lat_datanla_detail
import com.example.travelplanner.resources.activity_da_lat_flower_garden
import com.example.travelplanner.resources.activity_da_lat_flower_garden_detail
import com.example.travelplanner.resources.activity_da_lat_langbiang
import com.example.travelplanner.resources.activity_da_lat_langbiang_detail
import com.example.travelplanner.resources.activity_da_lat_museum
import com.example.travelplanner.resources.activity_da_lat_museum_detail
import com.example.travelplanner.resources.activity_da_lat_night_market
import com.example.travelplanner.resources.activity_da_lat_night_market_detail
import com.example.travelplanner.resources.activity_da_lat_train
import com.example.travelplanner.resources.activity_da_lat_train_detail
import com.example.travelplanner.resources.activity_da_lat_xuan_huong
import com.example.travelplanner.resources.activity_da_lat_xuan_huong_detail
import com.example.travelplanner.resources.activity_hoi_an_an_bang
import com.example.travelplanner.resources.activity_hoi_an_an_bang_detail
import com.example.travelplanner.resources.activity_hoi_an_cafe
import com.example.travelplanner.resources.activity_hoi_an_cafe_detail
import com.example.travelplanner.resources.activity_hoi_an_coconut_forest
import com.example.travelplanner.resources.activity_hoi_an_coconut_forest_detail
import com.example.travelplanner.resources.activity_hoi_an_lantern_boat
import com.example.travelplanner.resources.activity_hoi_an_lantern_boat_detail
import com.example.travelplanner.resources.activity_hoi_an_memories
import com.example.travelplanner.resources.activity_hoi_an_memories_detail
import com.example.travelplanner.resources.activity_hoi_an_night_market
import com.example.travelplanner.resources.activity_hoi_an_night_market_detail
import com.example.travelplanner.resources.activity_hoi_an_old_town
import com.example.travelplanner.resources.activity_hoi_an_old_town_detail
import com.example.travelplanner.resources.activity_hoi_an_tra_que
import com.example.travelplanner.resources.activity_hoi_an_tra_que_detail
import com.example.travelplanner.resources.activity_phu_quoc_cafe
import com.example.travelplanner.resources.activity_phu_quoc_cafe_detail
import com.example.travelplanner.resources.activity_phu_quoc_dinh_cau
import com.example.travelplanner.resources.activity_phu_quoc_dinh_cau_detail
import com.example.travelplanner.resources.activity_phu_quoc_grand_world
import com.example.travelplanner.resources.activity_phu_quoc_grand_world_detail
import com.example.travelplanner.resources.activity_phu_quoc_prison
import com.example.travelplanner.resources.activity_phu_quoc_prison_detail
import com.example.travelplanner.resources.activity_phu_quoc_safari
import com.example.travelplanner.resources.activity_phu_quoc_safari_detail
import com.example.travelplanner.resources.activity_phu_quoc_sao_beach
import com.example.travelplanner.resources.activity_phu_quoc_sao_beach_detail
import com.example.travelplanner.resources.activity_phu_quoc_tinh_hoa
import com.example.travelplanner.resources.activity_phu_quoc_tinh_hoa_detail
import com.example.travelplanner.resources.activity_phu_quoc_vui_fest
import com.example.travelplanner.resources.activity_phu_quoc_vui_fest_detail
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.StringResource

/**
 * An activity the user can pick for a day of a trip.
 *
 * [priceVnd] is a reference price for one adult, and 0 means free. Times are minutes after midnight.
 * [openHours] holds the opening hours, or the hours that suit the activity when it never closes.
 * A show or a train has a [fixedStart] instead, and does not run on the days in [closedOn].
 */
internal data class Activity(
    val id: String,
    val placeId: String,
    val name: StringResource,
    val detail: StringResource,
    val minutes: Int,
    val priceVnd: Int,
    val openHours: List<IntRange> = emptyList(),
    val fixedStart: Int? = null,
    val closedOn: Set<DayOfWeek> = emptySet(),
)

private fun at(hour: Int, minute: Int) = hour * 60 + minute

// Prices and hours were checked in December 2026. The sources are in the team's activity sheet.
internal val activityCatalog = listOf(
    Activity(
        "da-lat-xuan-huong", DaLatId, Res.string.activity_da_lat_xuan_huong, Res.string.activity_da_lat_xuan_huong_detail,
        minutes = 75, priceVnd = 0,
        openHours = listOf(at(7, 0)..at(22, 0)),
    ),
    Activity(
        "da-lat-museum", DaLatId, Res.string.activity_da_lat_museum, Res.string.activity_da_lat_museum_detail,
        minutes = 90, priceVnd = 22_000,
        openHours = listOf(at(7, 30)..at(11, 30), at(13, 30)..at(17, 0)),
    ),
    Activity(
        "da-lat-flower-garden", DaLatId, Res.string.activity_da_lat_flower_garden, Res.string.activity_da_lat_flower_garden_detail,
        minutes = 90, priceVnd = 100_000,
        openHours = listOf(at(6, 30)..at(18, 0)),
    ),
    Activity(
        "da-lat-datanla", DaLatId, Res.string.activity_da_lat_datanla, Res.string.activity_da_lat_datanla_detail,
        minutes = 120, priceVnd = 50_000,
        openHours = listOf(at(7, 0)..at(17, 0)),
    ),
    Activity(
        "da-lat-langbiang", DaLatId, Res.string.activity_da_lat_langbiang, Res.string.activity_da_lat_langbiang_detail,
        minutes = 180, priceVnd = 50_000,
        openHours = listOf(at(7, 0)..at(17, 0)),
    ),
    Activity(
        "da-lat-train", DaLatId, Res.string.activity_da_lat_train, Res.string.activity_da_lat_train_detail,
        minutes = 120, priceVnd = 105_000,
        fixedStart = at(9, 25),
    ),
    Activity(
        "da-lat-cafe", DaLatId, Res.string.activity_da_lat_cafe, Res.string.activity_da_lat_cafe_detail,
        minutes = 60, priceVnd = 45_000,
        openHours = listOf(at(7, 30)..at(22, 0)),
    ),
    Activity(
        "da-lat-night-market", DaLatId, Res.string.activity_da_lat_night_market, Res.string.activity_da_lat_night_market_detail,
        minutes = 90, priceVnd = 0,
        openHours = listOf(at(17, 30)..at(23, 0)),
    ),
    Activity(
        "hoi-an-old-town", HoiAnId, Res.string.activity_hoi_an_old_town, Res.string.activity_hoi_an_old_town_detail,
        minutes = 150, priceVnd = 120_000,
        openHours = listOf(at(9, 0)..at(21, 0)),
    ),
    Activity(
        "hoi-an-coconut-forest", HoiAnId, Res.string.activity_hoi_an_coconut_forest, Res.string.activity_hoi_an_coconut_forest_detail,
        minutes = 60, priceVnd = 150_000,
        openHours = listOf(at(7, 30)..at(18, 0)),
    ),
    Activity(
        "hoi-an-tra-que", HoiAnId, Res.string.activity_hoi_an_tra_que, Res.string.activity_hoi_an_tra_que_detail,
        minutes = 90, priceVnd = 35_000,
        openHours = listOf(at(8, 0)..at(18, 0)),
    ),
    Activity(
        "hoi-an-an-bang", HoiAnId, Res.string.activity_hoi_an_an_bang, Res.string.activity_hoi_an_an_bang_detail,
        minutes = 120, priceVnd = 0,
        openHours = listOf(at(7, 0)..at(10, 0), at(15, 0)..at(18, 0)),
    ),
    Activity(
        "hoi-an-cafe", HoiAnId, Res.string.activity_hoi_an_cafe, Res.string.activity_hoi_an_cafe_detail,
        minutes = 60, priceVnd = 45_000,
        openHours = listOf(at(7, 0)..at(21, 0)),
    ),
    Activity(
        "hoi-an-lantern-boat", HoiAnId, Res.string.activity_hoi_an_lantern_boat, Res.string.activity_hoi_an_lantern_boat_detail,
        minutes = 20, priceVnd = 75_000,
        openHours = listOf(at(18, 0)..at(21, 30)),
    ),
    Activity(
        "hoi-an-night-market", HoiAnId, Res.string.activity_hoi_an_night_market, Res.string.activity_hoi_an_night_market_detail,
        minutes = 90, priceVnd = 0,
        openHours = listOf(at(17, 0)..at(22, 0)),
    ),
    Activity(
        "hoi-an-memories", HoiAnId, Res.string.activity_hoi_an_memories, Res.string.activity_hoi_an_memories_detail,
        minutes = 60, priceVnd = 600_000,
        fixedStart = at(20, 0),
        closedOn = setOf(DayOfWeek.TUESDAY),
    ),
    Activity(
        "phu-quoc-prison", PhuQuocId, Res.string.activity_phu_quoc_prison, Res.string.activity_phu_quoc_prison_detail,
        minutes = 120, priceVnd = 0,
        openHours = listOf(at(7, 30)..at(11, 0), at(13, 30)..at(17, 0)),
    ),
    Activity(
        "phu-quoc-sao-beach", PhuQuocId, Res.string.activity_phu_quoc_sao_beach, Res.string.activity_phu_quoc_sao_beach_detail,
        minutes = 180, priceVnd = 0,
        openHours = listOf(at(7, 0)..at(18, 0)),
    ),
    Activity(
        "phu-quoc-safari", PhuQuocId, Res.string.activity_phu_quoc_safari, Res.string.activity_phu_quoc_safari_detail,
        minutes = 180, priceVnd = 850_000,
        openHours = listOf(at(9, 0)..at(16, 0)),
    ),
    Activity(
        "phu-quoc-dinh-cau", PhuQuocId, Res.string.activity_phu_quoc_dinh_cau, Res.string.activity_phu_quoc_dinh_cau_detail,
        minutes = 40, priceVnd = 0,
        openHours = listOf(at(7, 0)..at(18, 30)),
    ),
    Activity(
        "phu-quoc-cafe", PhuQuocId, Res.string.activity_phu_quoc_cafe, Res.string.activity_phu_quoc_cafe_detail,
        minutes = 60, priceVnd = 195_000,
        openHours = listOf(at(7, 30)..at(23, 0)),
    ),
    Activity(
        "phu-quoc-grand-world", PhuQuocId, Res.string.activity_phu_quoc_grand_world, Res.string.activity_phu_quoc_grand_world_detail,
        minutes = 60, priceVnd = 0,
        openHours = listOf(at(13, 0)..at(22, 0)),
    ),
    Activity(
        "phu-quoc-tinh-hoa", PhuQuocId, Res.string.activity_phu_quoc_tinh_hoa, Res.string.activity_phu_quoc_tinh_hoa_detail,
        minutes = 45, priceVnd = 450_000,
        fixedStart = at(20, 15),
    ),
    Activity(
        "phu-quoc-vui-fest", PhuQuocId, Res.string.activity_phu_quoc_vui_fest, Res.string.activity_phu_quoc_vui_fest_detail,
        minutes = 90, priceVnd = 0,
        openHours = listOf(at(16, 0)..at(23, 59)),
    ),
)

/** Also finds the place when the user typed the destination, with or without Vietnamese accents. */
internal fun activitiesFor(destination: TripDestination): List<Activity> {
    val typedName = foldForSearch(destination.name).replace(" ", "")
    val placeId = destination.place?.id ?: when {
        "dalat" in typedName -> DaLatId
        "hoian" in typedName -> HoiAnId
        "phuquoc" in typedName -> PhuQuocId
        else -> return emptyList()
    }
    return activityCatalog.filter { it.placeId == placeId }
}
