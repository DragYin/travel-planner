package com.example.travelplanner.data.planning

import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.journey_attukal
import com.example.travelplanner.resources.journey_attukal_detail
import com.example.travelplanner.resources.journey_club_house
import com.example.travelplanner.resources.journey_club_house_detail
import com.example.travelplanner.resources.journey_forest
import com.example.travelplanner.resources.journey_hadimba
import com.example.travelplanner.resources.journey_hadimba_detail
import com.example.travelplanner.resources.journey_hills
import com.example.travelplanner.resources.journey_kundala
import com.example.travelplanner.resources.journey_kundala_detail
import com.example.travelplanner.resources.journey_manali
import com.example.travelplanner.resources.journey_manali_detail
import com.example.travelplanner.resources.journey_mattupetty
import com.example.travelplanner.resources.journey_mattupetty_detail
import com.example.travelplanner.resources.journey_munnar
import com.example.travelplanner.resources.journey_munnar_detail
import com.example.travelplanner.resources.journey_naggar
import com.example.travelplanner.resources.journey_naggar_detail
import com.example.travelplanner.resources.journey_park
import com.example.travelplanner.resources.journey_park_detail
import com.example.travelplanner.resources.journey_pothanmedu
import com.example.travelplanner.resources.journey_pothanmedu_detail
import com.example.travelplanner.resources.journey_rose_garden
import com.example.travelplanner.resources.journey_rose_garden_detail
import com.example.travelplanner.resources.journey_sissu
import com.example.travelplanner.resources.journey_sissu_detail
import com.example.travelplanner.resources.journey_snow
import com.example.travelplanner.resources.journey_solang
import com.example.travelplanner.resources.journey_solang_detail
import com.example.travelplanner.resources.journey_station
import com.example.travelplanner.resources.journey_station_detail
import com.example.travelplanner.resources.journey_tea_museum
import com.example.travelplanner.resources.journey_tea_museum_detail
import com.example.travelplanner.resources.journey_tunnel
import com.example.travelplanner.resources.journey_tunnel_detail
import com.example.travelplanner.resources.journey_vashisht
import com.example.travelplanner.resources.journey_vashisht_detail
import org.jetbrains.compose.resources.StringResource

internal data class JourneyStop(
    val id: String,
    val title: StringResource,
    val detail: StringResource,
    val dayIndex: Int,
    val minuteOfDay: Int,
)

internal data class JourneyTemplate(
    val id: String,
    val label: StringResource,
    val stops: List<JourneyStop>,
)

internal fun journeyTemplates(placeId: String): List<JourneyTemplate> = when (placeId) {
    DaLatId -> daLatTemplates
    HoiAnId -> hoiAnTemplates
    PhuQuocId -> phuQuocTemplates
    // Keep these until the catalog no longer lists the two places in India.
    "munnar" -> munnarTemplates
    "rohtang-tunnel" -> manaliTemplates
    else -> emptyList()
}

internal fun journeyStops(placeId: String): List<JourneyStop> = journeyTemplates(placeId)
    .flatMap { it.stops }
    .distinctBy { it.id }

internal fun selectedJourneyStops(
    placeId: String,
    templateId: String?,
    extraStopIds: List<String>,
    dayCount: Long,
): List<JourneyStop> {
    if (dayCount < 1) return emptyList()
    val templates = journeyTemplates(placeId)
    val planned = templates.firstOrNull { it.id == templateId }?.stops.orEmpty()
        .filter { it.dayIndex < dayCount }
    val plannedIds = planned.mapTo(mutableSetOf()) { it.id }
    val requested = extraStopIds.toHashSet()
    val finalDay = (dayCount - 1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val extras = journeyStops(placeId).filter { it.id in requested && it.id !in plannedIds }
        .map { it.copy(dayIndex = it.dayIndex.coerceAtMost(finalDay)) }
    return (planned + extras).sortedWith(compareBy({ it.dayIndex }, { it.minuteOfDay }, { it.id }))
}

internal fun stop(
    id: String,
    title: StringResource,
    detail: StringResource,
    day: Int,
    hour: Int,
    minute: Int = 0,
) = JourneyStop(id, title, detail, day, hour * 60 + minute)

private val munnarTown = stop("munnar-town", Res.string.journey_munnar, Res.string.journey_munnar_detail, 0, 9)
private val mattupetty = stop("mattupetty-dam", Res.string.journey_mattupetty, Res.string.journey_mattupetty_detail, 0, 11, 30)
private val topStation = stop("top-station", Res.string.journey_station, Res.string.journey_station_detail, 0, 15)
private val pothanmedu = stop("pothanmedu", Res.string.journey_pothanmedu, Res.string.journey_pothanmedu_detail, 1, 9)
private val teaMuseum = stop("tea-museum", Res.string.journey_tea_museum, Res.string.journey_tea_museum_detail, 1, 11)
private val roseGarden = stop("rose-garden", Res.string.journey_rose_garden, Res.string.journey_rose_garden_detail, 2, 10)
private val eravikulam = stop("eravikulam", Res.string.journey_park, Res.string.journey_park_detail, 0, 9)
private val attukal = stop("attukal", Res.string.journey_attukal, Res.string.journey_attukal_detail, 1, 10)
private val kundala = stop("kundala", Res.string.journey_kundala, Res.string.journey_kundala_detail, 2, 10)

private val munnarTemplates = listOf(
    JourneyTemplate("hill", Res.string.journey_hills, listOf(munnarTown, mattupetty, topStation, pothanmedu, teaMuseum, roseGarden)),
    JourneyTemplate(
        "forest", Res.string.journey_forest,
        listOf(eravikulam, teaMuseum.copy(dayIndex = 0, minuteOfDay = 14 * 60), attukal, kundala, topStation.copy(dayIndex = 2)),
    ),
)

private val manaliTown = stop("manali-town", Res.string.journey_manali, Res.string.journey_manali_detail, 0, 9)
private val hadimba = stop("hadimba", Res.string.journey_hadimba, Res.string.journey_hadimba_detail, 0, 11)
private val vashisht = stop("vashisht", Res.string.journey_vashisht, Res.string.journey_vashisht_detail, 0, 14)
private val solang = stop("solang", Res.string.journey_solang, Res.string.journey_solang_detail, 1, 9)
private val atal = stop("atal-tunnel", Res.string.journey_tunnel, Res.string.journey_tunnel_detail, 1, 11)
private val sissu = stop("sissu", Res.string.journey_sissu, Res.string.journey_sissu_detail, 1, 13)
private val clubHouse = stop("club-house", Res.string.journey_club_house, Res.string.journey_club_house_detail, 2, 9)
private val naggar = stop("naggar", Res.string.journey_naggar, Res.string.journey_naggar_detail, 2, 12)

private val manaliTemplates = listOf(
    JourneyTemplate("hill", Res.string.journey_hills, listOf(manaliTown, hadimba, vashisht, solang, atal, sissu, naggar)),
    JourneyTemplate(
        "snow", Res.string.journey_snow,
        listOf(
            solang.copy(dayIndex = 0), atal.copy(dayIndex = 0), sissu.copy(dayIndex = 0),
            manaliTown.copy(dayIndex = 1), vashisht.copy(dayIndex = 1), hadimba.copy(dayIndex = 2),
        ),
    ),
    JourneyTemplate(
        "forest", Res.string.journey_forest,
        listOf(hadimba, clubHouse.copy(dayIndex = 0, minuteOfDay = 13 * 60), solang, naggar),
    ),
)
