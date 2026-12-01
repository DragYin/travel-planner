package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.planning.CrowdFactor
import com.example.travelplanner.data.planning.CrowdLevel
import com.example.travelplanner.data.planning.VisitInsights
import com.example.travelplanner.data.planning.VisitNoticeKind
import com.example.travelplanner.data.planning.VisitSource
import com.example.travelplanner.data.planning.visitInsights
import com.example.travelplanner.data.weather.forecastTimeZone
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.visit_best_season
import com.example.travelplanner.resources.visit_change_date
import com.example.travelplanner.resources.visit_closure
import com.example.travelplanner.resources.visit_crowd_busy
import com.example.travelplanner.resources.visit_crowd_estimate
import com.example.travelplanner.resources.visit_crowd_moderate
import com.example.travelplanner.resources.visit_crowd_quiet
import com.example.travelplanner.resources.visit_estimate_limited
import com.example.travelplanner.resources.visit_factor_festival
import com.example.travelplanner.resources.visit_factor_holiday
import com.example.travelplanner.resources.visit_factor_peak
import com.example.travelplanner.resources.visit_factor_weekend
import com.example.travelplanner.resources.visit_festival
import com.example.travelplanner.resources.visit_forecast
import com.example.travelplanner.resources.visit_holiday
import com.example.travelplanner.resources.visit_in_season
import com.example.travelplanner.resources.visit_no_details
import com.example.travelplanner.resources.visit_no_notices
import com.example.travelplanner.resources.visit_notices
import com.example.travelplanner.resources.visit_schedule_unconfirmed
import com.example.travelplanner.resources.visit_sources
import com.example.travelplanner.resources.visit_title
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VisitConditionsScreen(
    place: Place,
    initialEpochDay: Long?,
    onBack: () -> Unit,
    onWeather: (Long) -> Unit,
) {
    var epochDay by rememberSaveable(place.id, initialEpochDay) {
        mutableLongStateOf(initialEpochDay ?: todayAtDestination().toEpochDays())
    }
    var showCalendar by rememberSaveable(place.id, initialEpochDay) { mutableStateOf(false) }
    var monthStartEpochDay by rememberSaveable(place.id, initialEpochDay) {
        mutableLongStateOf(LocalDate.fromEpochDays(epochDay).startOfMonth().toEpochDays())
    }
    val date = LocalDate.fromEpochDays(epochDay)
    val insights = visitInsights(place.id, date)

    OrbitFeatureScreen(stringResource(Res.string.visit_title), onBack, compactHeader = true) {
        TripPlaceBanner(place, place.name, place.location, Modifier.fillMaxWidth().heightIn(min = 128.dp))
        VisitActionRow(
            icon = Res.drawable.icon_schedule,
            title = stringResource(Res.string.visit_change_date),
            detail = tripDateLabel(date),
            onClick = {
                monthStartEpochDay = date.startOfMonth().toEpochDays()
                showCalendar = !showCalendar
            },
        )
        if (showCalendar) {
            val monthStart = LocalDate.fromEpochDays(monthStartEpochDay)
            TripCalendar(
                monthStart = monthStart,
                selectedStart = epochDay,
                selectedEnd = null,
                onPreviousMonth = { monthStartEpochDay = monthStart.plus(-1, DateTimeUnit.MONTH).toEpochDays() },
                onNextMonth = { monthStartEpochDay = monthStart.plus(1, DateTimeUnit.MONTH).toEpochDays() },
                onSelectDate = {
                    epochDay = it
                    showCalendar = false
                },
            )
        } else {
            if (insights != null) {
                VisitCrowdCard(insights)
            }
            VisitActionRow(
                icon = Res.drawable.icon_weather,
                title = stringResource(Res.string.visit_forecast),
                detail = tripDateLabel(date),
                onClick = { onWeather(epochDay) },
            )
            if (insights == null) {
                VisitBody(stringResource(Res.string.visit_no_details))
            } else {
                VisitNotices(insights)
                VisitBestSeason(insights)
                if (insights.sources.isNotEmpty()) {
                    Column {
                        VisitSectionTitle(stringResource(Res.string.visit_sources))
                        insights.sources.distinct().forEach { VisitSourceLink(it) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun VisitConditionsLink(epochDay: Long?, onClick: () -> Unit) {
    VisitActionRow(
        icon = Res.drawable.icon_schedule,
        title = stringResource(Res.string.visit_title),
        detail = epochDay?.let { tripDateLabel(LocalDate.fromEpochDays(it)) },
        onClick = onClick,
    )
}

@Composable
internal fun VisitBestSeason(insights: VisitInsights, showDateMatch: Boolean = true) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        VisitSectionTitle(stringResource(Res.string.visit_best_season))
        VisitBody(stringResource(insights.bestSeason))
        if (showDateMatch && insights.isRecommendedSeason) {
            Text(
                stringResource(Res.string.visit_in_season),
                color = tripAccent(),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun VisitCrowdCard(insights: VisitInsights) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().background(colors.surfaceContainerLow, shape)
            .border(1.dp, colors.outlineVariant, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        VisitSectionTitle(stringResource(Res.string.visit_crowd_estimate))
        Text(
            stringResource(
                when (insights.crowd) {
                    CrowdLevel.QUIET -> Res.string.visit_crowd_quiet
                    CrowdLevel.MODERATE -> Res.string.visit_crowd_moderate
                    CrowdLevel.BUSY -> Res.string.visit_crowd_busy
                },
            ),
            color = tripAccent(),
            style = MaterialTheme.typography.titleLarge,
        )
        val factors = insights.crowdFactors.sortedBy { it.ordinal }.map { factor ->
            stringResource(
                when (factor) {
                    CrowdFactor.WEEKEND -> Res.string.visit_factor_weekend
                    CrowdFactor.PEAK_SEASON -> Res.string.visit_factor_peak
                    CrowdFactor.HOLIDAY -> Res.string.visit_factor_holiday
                    CrowdFactor.FESTIVAL -> Res.string.visit_factor_festival
                },
            )
        }
        if (factors.isNotEmpty()) VisitBody(factors.joinToString(" · "))
        VisitBody(stringResource(Res.string.visit_estimate_limited))
    }
}

@Composable
private fun VisitNotices(insights: VisitInsights) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VisitSectionTitle(stringResource(Res.string.visit_notices))
        if (insights.notices.isEmpty()) VisitBody(stringResource(Res.string.visit_no_notices))
        insights.notices.forEachIndexed { index, notice ->
            if (index > 0) HorizontalDivider(color = colors.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(
                        when (notice.kind) {
                            VisitNoticeKind.HOLIDAY -> Res.string.visit_holiday
                            VisitNoticeKind.FESTIVAL -> Res.string.visit_festival
                            VisitNoticeKind.CLOSURE -> Res.string.visit_closure
                        },
                    ),
                    color = tripAccent(),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(stringResource(notice.title), style = MaterialTheme.typography.titleSmall)
                VisitBody(stringResource(notice.detail))
                if (!notice.isConfirmed) VisitBody(stringResource(Res.string.visit_schedule_unconfirmed))
                VisitSourceLink(notice.source)
            }
        }
    }
}

@Composable
private fun VisitSourceLink(source: VisitSource) {
    val uriHandler = LocalUriHandler.current
    Text(
        stringResource(source.label),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button) { uriHandler.openUri(source.url) }.padding(vertical = 13.dp),
        color = tripAccent(),
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
private fun VisitActionRow(icon: DrawableResource, title: String, detail: String?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape)
            .background(colors.surfaceContainerLow).border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(icon), null, Modifier.size(19.dp), colorFilter = ColorFilter.tint(tripAccent()))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (detail != null) {
                Text(detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        Image(
            painterResource(Res.drawable.icon_back),
            null,
            Modifier.size(13.dp).graphicsLayer { scaleX = -1f },
            colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
        )
    }
}

@Composable
private fun VisitSectionTitle(label: String) {
    Text(label, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun VisitBody(label: String) {
    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
}

internal fun todayAtDestination(): LocalDate = Clock.System.now().toLocalDateTime(forecastTimeZone).date

private fun LocalDate.startOfMonth(): LocalDate = LocalDate(year, month, 1)
