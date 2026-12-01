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
internal val forecastTimeZone = TimeZone.of("Asia/Kolkata")
