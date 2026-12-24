package com.example.travelplanner.data.weather

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone

interface ForecastSource {
    suspend fun forecast(placeId: String, refresh: Boolean = false): ForecastReport?
}

data class ForecastReport(
    val fetchedAt: Instant,
    val current: CurrentWeather?,
    val days: List<ForecastDay>,
    val savedAfterFailedRefresh: Boolean = false,
)

data class CurrentWeather(
    val modelTime: LocalDateTime,
    val temperature: Int?,
    val conditionCode: Int?,
)

data class ForecastDay(
    val date: LocalDate,
    val low: Int?,
    val high: Int?,
    val precipitationChance: Int?,
    val conditionCode: Int?,
)

internal const val forecastDayCount = 16
internal data class ForecastLocation(
    val latitude: Double,
    val longitude: Double,
    val timeZone: TimeZone,
    val elevation: Int? = null,
)

private val vietnamTimeZone = TimeZone.of("Asia/Ho_Chi_Minh")
private val indiaTimeZone = TimeZone.of("Asia/Kolkata")

private val forecastLocations = mapOf(
    // GeoNames 1584071, 1580541 and 1569973. Phú Quốc uses the Dương Đông weather grid.
    "da-lat" to ForecastLocation(11.94646, 108.44193, vietnamTimeZone),
    "hoi-an" to ForecastLocation(15.87944, 108.33500, vietnamTimeZone),
    "phu-quoc" to ForecastLocation(10.21716, 103.95929, vietnamTimeZone),
    // South Portal survey (doi:10.1080/19475705.2022.2068456) and PMO altitude (PIB 1660559).
    "rohtang-tunnel" to ForecastLocation(32.36459, 77.13328, indiaTimeZone, elevation = 3060),
    // Kerala Tourism's Munnar e-brochure town coordinate.
    "munnar" to ForecastLocation(10.091234, 77.060051, indiaTimeZone),
)

internal fun forecastLocation(placeId: String): ForecastLocation? = forecastLocations[placeId]
