package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.weather.ForecastDay
import com.example.travelplanner.data.weather.ForecastReport
import com.example.travelplanner.data.weather.ForecastSource
import com.example.travelplanner.data.weather.forecastDayCount
import com.example.travelplanner.data.weather.forecastTimeZone
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.journey_guide_open_failed
import com.example.travelplanner.resources.weather_as_of
import com.example.travelplanner.resources.weather_attribution
import com.example.travelplanner.resources.weather_celsius
import com.example.travelplanner.resources.weather_clear
import com.example.travelplanner.resources.weather_cloudy
import com.example.travelplanner.resources.weather_conditions_unavailable
import com.example.travelplanner.resources.weather_daily_forecast
import com.example.travelplanner.resources.weather_daily_precipitation
import com.example.travelplanner.resources.weather_date_unavailable
import com.example.travelplanner.resources.weather_drizzle
import com.example.travelplanner.resources.weather_forecast_days
import com.example.travelplanner.resources.weather_loading
import com.example.travelplanner.resources.weather_mist
import com.example.travelplanner.resources.weather_model_current
import com.example.travelplanner.resources.weather_no_forecast
import com.example.travelplanner.resources.weather_partly_cloudy
import com.example.travelplanner.resources.weather_rain
import com.example.travelplanner.resources.weather_refresh
import com.example.travelplanner.resources.weather_retry
import com.example.travelplanner.resources.weather_saved_forecast
import com.example.travelplanner.resources.weather_snow
import com.example.travelplanner.resources.weather_south_portal
import com.example.travelplanner.resources.weather_temp_range
import com.example.travelplanner.resources.weather_thunderstorm
import com.example.travelplanner.resources.weather_title
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationWeatherScreen(
    place: Place,
    forecastSource: ForecastSource,
    initialEpochDay: Long? = null,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val localTime = rememberJourneyLocalTime(forecastTimeZone)
    val today by remember(localTime) { derivedStateOf { localTime.value.date } }
    var chosenDay by rememberSaveable(place.id, initialEpochDay) { mutableStateOf(initialEpochDay) }
    val selectedDay = chosenDay ?: today.toEpochDays()
    var refresh by remember(place.id) { mutableIntStateOf(0) }
    var report by remember(place.id, forecastSource, today) { mutableStateOf<ForecastReport?>(null) }
    var loading by remember(place.id, forecastSource, today) { mutableStateOf(true) }
    LaunchedEffect(place.id, forecastSource, today, refresh) {
        loading = true
        report = forecastSource.forecast(place.id, refresh = refresh > 0)
        loading = false
    }

    val selectedDate = LocalDate.fromEpochDays(selectedDay)
    val inHorizon = selectedDay in today.toEpochDays() until today.toEpochDays() + forecastDayCount
    val latest = report?.takeIf { inHorizon }
    val day = latest?.days?.firstOrNull { it.date == selectedDate }
    val saved = latest?.savedAfterFailedRefresh == true
    val current = latest?.current?.takeIf {
        day != null && !saved && it.modelTime.date == today && selectedDate == today
    }
    val dates = remember(today, initialEpochDay, selectedDate) {
        val availableDates = List(forecastDayCount) { LocalDate.fromEpochDays(today.toEpochDays() + it) }
        val planned = initialEpochDay?.let(LocalDate::fromEpochDays)
        (availableDates + listOfNotNull(planned, selectedDate)).distinct().sorted()
    }

    OrbitFeatureScreen(title = stringResource(Res.string.weather_title), onBack = onBack, compactHeader = true) {
        val currentTemperature = current?.temperature
        WeatherHero(
            place = place,
            primaryText = when {
                currentTemperature != null -> stringResource(Res.string.weather_celsius, currentTemperature)
                day != null -> temperatureLabel(day)
                else -> null
            },
            condition = current?.conditionCode ?: day?.conditionCode,
            date = selectedDate,
            now = currentTemperature != null,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(Res.string.weather_forecast_days),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Box {
                HorizontalDivider(Modifier.align(Alignment.BottomCenter), color = colors.outlineVariant)
                LazyRow(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    state = rememberLazyListState(initialFirstVisibleItemIndex = dates.indexOf(selectedDate).coerceAtLeast(0)),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(dates, key = { it.toEpochDays() }) { date ->
                        OrbitDateTab(
                            label = tripDateLabel(date, short = true),
                            selected = date == selectedDate,
                            onSelect = { chosenDay = date.toEpochDays() },
                            modifier = Modifier.widthIn(min = 64.dp),
                        )
                    }
                }
            }
        }
        when {
            !inHorizon -> ForecastMessage(stringResource(Res.string.weather_date_unavailable))
            loading && day == null -> {
                Text(
                    stringResource(Res.string.weather_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            day == null -> ForecastMessage(stringResource(Res.string.weather_no_forecast))
            else -> ForecastDetails(day, saved)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (latest != null && day != null) {
                val localUpdate = latest.fetchedAt.toLocalDateTime(forecastTimeZone)
                val time = localUpdate.time.toString().take(5)
                Text(
                    stringResource(Res.string.weather_as_of, tripDateLabel(localUpdate.date), time),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (inHorizon) {
                DetailUtilityAction(
                    label = stringResource(if (day == null) Res.string.weather_retry else Res.string.weather_refresh),
                    glyph = DetailUtilityGlyph.Refresh,
                    onClick = { refresh++ },
                    enabled = !loading,
                    loading = loading && day != null,
                )
            }
            HorizontalDivider(color = colors.outlineVariant)
            SourceAttribution(stringResource(Res.string.weather_attribution), "https://open-meteo.com/en/docs")
        }
    }
}

@Composable
internal fun SourceAttribution(label: String, url: String) {
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    val uriHandler = LocalUriHandler.current
    var openFailed by remember(url) { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button) {
                openFailed = try {
                    uriHandler.openUri(url)
                    false
                } catch (_: RuntimeException) {
                    // Android may have no browser or block an external activity by policy.
                    true
                }
            }
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.bodySmall,
            color = ink,
            textDecoration = TextDecoration.Underline,
        )
        DetailUtilityIcon(DetailUtilityGlyph.ExternalLink, ink)
    }
    if (openFailed) {
        Text(
            stringResource(Res.string.journey_guide_open_failed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun WeatherHero(place: Place, primaryText: String?, condition: Int?, date: LocalDate, now: Boolean) {
    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF232738))) {
        Image(
            painter = painterResource(place.coverImage),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color(0xBB282C40), Color(0xE9171C2B))),
            ),
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = tripDateLabel(date),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFDDCD),
            )
            Text(
                text = place.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            if (place.id == "rohtang-tunnel") {
                Text(
                    text = stringResource(Res.string.weather_south_portal),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF4E7E1),
                )
            }
            if (primaryText != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = primaryText,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 30.sp, lineHeight = 36.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(conditionLabel(condition)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF4E7E1),
                        )
                        if (now) {
                            Text(
                                text = stringResource(Res.string.weather_model_current),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF4E7E1),
                            )
                        }
                    }
                    if (condition != null && condition in 1..3) {
                        Image(
                            painter = painterResource(Res.drawable.icon_weather),
                            contentDescription = null,
                            modifier = Modifier.size(38.dp),
                            colorFilter = ColorFilter.tint(Color(0xFFFFDDCD)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastDetails(day: ForecastDay, saved: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.surfaceContainerLow, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(Res.string.weather_daily_forecast),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        val summary = temperatureLabel(day)
        Text(
            text = summary?.let { "${stringResource(conditionLabel(day.conditionCode))} · $it" }
                ?: stringResource(conditionLabel(day.conditionCode)),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
        )
        val chance = day.precipitationChance
        if (chance != null) {
            Text(
                stringResource(Res.string.weather_daily_precipitation, "$chance%"),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        if (saved) {
            Text(
                stringResource(Res.string.weather_saved_forecast),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ForecastMessage(message: String) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = message,
        modifier = Modifier.fillMaxWidth().background(colors.surfaceContainerLow, RoundedCornerShape(20.dp))
            .padding(16.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
    )
}

@Composable
private fun temperatureLabel(day: ForecastDay): String? = when {
    day.low != null && day.high != null -> stringResource(Res.string.weather_temp_range, day.low, day.high)
    day.high != null -> stringResource(Res.string.weather_celsius, day.high)
    day.low != null -> stringResource(Res.string.weather_celsius, day.low)
    else -> null
}

private fun conditionLabel(code: Int?): StringResource = when (code ?: -1) {
    0 -> Res.string.weather_clear
    1, 2 -> Res.string.weather_partly_cloudy
    3 -> Res.string.weather_cloudy
    45, 48 -> Res.string.weather_mist
    in 51..57 -> Res.string.weather_drizzle
    in 61..67, in 80..82 -> Res.string.weather_rain
    in 71..77, in 85..86 -> Res.string.weather_snow
    in 95..99 -> Res.string.weather_thunderstorm
    else -> Res.string.weather_conditions_unavailable
}
