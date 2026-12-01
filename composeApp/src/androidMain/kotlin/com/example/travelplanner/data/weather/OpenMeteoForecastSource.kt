package com.example.travelplanner.data.weather

import android.content.Context
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class OpenMeteoForecastSource(context: Context) : ForecastSource {
    private val cache = context.applicationContext.getSharedPreferences("orbit_weather", Context.MODE_PRIVATE)
    private val requests = Mutex()

    override suspend fun forecast(placeId: String, refresh: Boolean): ForecastReport? {
        val location = forecastLocations[placeId] ?: return null
        return withContext(Dispatchers.IO) {
            requests.withLock {
                val now = Clock.System.now()
                val savedTime = Instant.fromEpochMilliseconds(cache.getLong("$placeId.time", 0L))
                val age = now - savedTime
                val today = now.toLocalDateTime(forecastTimeZone).date
                val saved = cache.getString(placeId, null)?.let { parseForecast(it, savedTime) }
                    ?.takeIf { age >= 0.hours && age < 48.hours && it.days.any { day -> day.date >= today } }

                if (!refresh && saved != null && age < 1.hours && saved.days.firstOrNull()?.date == today) {
                    return@withLock saved
                }

                val response = requestForecast(location)
                ensureActive()
                val fetchedAt = Clock.System.now()
                val forecast = response?.let { parseForecast(it, fetchedAt) }?.takeIf { report ->
                    report.days.firstOrNull()?.date == fetchedAt.toLocalDateTime(forecastTimeZone).date
                }
                if (forecast == null) {
                    return@withLock saved?.copy(savedAfterFailedRefresh = true)
                }

                cache.edit().putString(placeId, response).putLong("$placeId.time", fetchedAt.toEpochMilliseconds())
                    .apply()
                forecast
            }
        }
    }
}

private data class ForecastLocation(val latitude: Double, val longitude: Double, val elevation: Int? = null)

private val forecastLocations = mapOf(
    // South Portal survey (doi:10.1080/19475705.2022.2068456) and PMO altitude (PIB 1660559).
    "rohtang-tunnel" to ForecastLocation(32.36459, 77.13328, elevation = 3060),
    // Kerala Tourism's Munnar e-brochure town coordinate.
    "munnar" to ForecastLocation(10.091234, 77.060051),
)

private fun requestForecast(location: ForecastLocation): String? {
    val address = buildString {
        append("https://api.open-meteo.com/v1/forecast")
        append("?latitude=${location.latitude}&longitude=${location.longitude}")
        location.elevation?.let { append("&elevation=$it&cell_selection=nearest") }
        append("&timezone=Asia%2FKolkata&forecast_days=$forecastDayCount")
        append("&temperature_unit=celsius")
        append("&current=temperature_2m,weather_code")
        append("&daily=temperature_2m_min,temperature_2m_max,precipitation_probability_max,weather_code")
    }
    return try {
        val connection = URI.create(address).toURL().openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 6_000
            connection.readTimeout = 6_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                null
            } else {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val output = StringBuilder()
                    val buffer = CharArray(2_048)
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        if (output.length + count > 32_768) throw IOException("Forecast exceeds expected size")
                        output.append(buffer, 0, count)
                    }
                    output.toString()
                }
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: IOException) {
        null
    }
}

private fun parseForecast(body: String, fetchedAt: Instant): ForecastReport? {
    return try {
        val response = JSONObject(body)
        if (response.getString("timezone") != forecastTimeZone.id) return null
        val daily = response.getJSONObject("daily")
        val dates = daily.getJSONArray("time")
        val lows = daily.getJSONArray("temperature_2m_min")
        val highs = daily.getJSONArray("temperature_2m_max")
        val rain = daily.getJSONArray("precipitation_probability_max")
        val conditions = daily.getJSONArray("weather_code")
        if (dates.length() !in 1..forecastDayCount ||
            listOf(lows, highs, rain, conditions).any { it.length() != dates.length() }
        ) return null

        val days = List(dates.length()) { day ->
            ForecastDay(
                date = LocalDate.parse(dates.getString(day)),
                low = lows.roundedValue(day),
                high = highs.roundedValue(day),
                precipitationChance = rain.roundedValue(day)?.takeIf { it in 0..100 },
                conditionCode = conditions.optInt(day, -1).takeIf { it >= 0 },
            )
        }
        if (days.zipWithNext().any { (first, second) -> second.date.toEpochDays() - first.date.toEpochDays() != 1L }) {
            return null
        }
        val current = response.optJSONObject("current")?.let { reading ->
            CurrentWeather(
                modelTime = LocalDateTime.parse(reading.getString("time")),
                temperature = reading.optDouble("temperature_2m").takeIf { it.isFinite() }?.roundToInt(),
                conditionCode = reading.optInt("weather_code", -1).takeIf { it >= 0 },
            )
        }
        ForecastReport(fetchedAt, current, days)
    } catch (_: JSONException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}

private fun JSONArray.roundedValue(index: Int): Int? = optDouble(index).takeIf { it.isFinite() }?.roundToInt()
