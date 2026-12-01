package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.trip_choose_end
import com.example.travelplanner.resources.trip_choose_start
import com.example.travelplanner.resources.trip_date_full
import com.example.travelplanner.resources.trip_date_range
import com.example.travelplanner.resources.trip_month_names
import com.example.travelplanner.resources.trip_month_year
import com.example.travelplanner.resources.trip_new_plan
import com.example.travelplanner.resources.trip_next_month
import com.example.travelplanner.resources.trip_next_step
import com.example.travelplanner.resources.trip_previous_month
import com.example.travelplanner.resources.trip_select_dates
import com.example.travelplanner.resources.trip_weekday_names
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun NewTripScreen(place: Place, onBack: () -> Unit, onVisit: (Long) -> Unit, onNext: (Long, Long) -> Unit) {
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    var shownMonthEpochDay by rememberSaveable(place.id) {
        mutableLongStateOf(LocalDate(today.year, today.month, 1).toEpochDays())
    }
    var selectedStart by rememberSaveable(place.id) { mutableStateOf<Long?>(null) }
    var selectedEnd by rememberSaveable(place.id) { mutableStateOf<Long?>(null) }
    val monthStart = LocalDate.fromEpochDays(shownMonthEpochDay)

    fun selectDate(epochDay: Long) {
        val start = selectedStart
        if (start == null || selectedEnd != null) {
            selectedStart = epochDay
            selectedEnd = null
        } else {
            selectedStart = minOf(start, epochDay)
            selectedEnd = maxOf(start, epochDay)
        }
    }

    val compactScroll = rememberScrollState()
    val calendarScroll = rememberScrollState()
    val start = selectedStart
    val end = selectedEnd
    val summary = when {
        start == null -> stringResource(Res.string.trip_choose_start)
        end == null -> stringResource(
            Res.string.trip_date_range,
            tripDateLabel(LocalDate.fromEpochDays(start)),
            stringResource(Res.string.trip_choose_end),
        )
        else -> tripDateRange(start, end)
    }
    val calendar: @Composable () -> Unit = {
        TripCalendar(
            monthStart = monthStart,
            selectedStart = start,
            selectedEnd = end,
            onPreviousMonth = { shownMonthEpochDay = monthStart.plus(-1, DateTimeUnit.MONTH).toEpochDays() },
            onNextMonth = { shownMonthEpochDay = monthStart.plus(1, DateTimeUnit.MONTH).toEpochDays() },
            onSelectDate = ::selectDate,
        )
    }
    val nextStep: @Composable () -> Unit = {
        TripPrimaryButton(
            stringResource(Res.string.trip_next_step),
            enabled = start != null && end != null,
            onClick = { if (start != null && end != null) onNext(start, end) },
            modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
        )
    }
    val dateContext: @Composable () -> Unit = {
        TripDateSummary(summary)
        if (start != null) VisitConditionsLink(start) { onVisit(start) }
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val showContextPane = maxWidth >= 760.dp && maxHeight >= 420.dp
        Column(
            Modifier.widthIn(max = if (showContextPane) 1120.dp else 520.dp).fillMaxSize()
                .padding(horizontal = if (showContextPane) 32.dp else 20.dp),
        ) {
            TripTopBar(stringResource(Res.string.trip_new_plan), onBack)
            if (showContextPane) {
                Row(
                    Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    Column(Modifier.weight(0.72f).verticalScroll(rememberScrollState())) {
                        TripPlaceBanner(place, place.name, place.location, Modifier.fillMaxWidth().heightIn(min = 184.dp))
                        dateContext()
                    }
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Column(
                            Modifier.weight(1f).fillMaxWidth().verticalScroll(calendarScroll).padding(bottom = 12.dp),
                        ) {
                            calendar()
                        }
                        nextStep()
                    }
                }
            } else {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(compactScroll)
                        .padding(top = 10.dp, bottom = 12.dp),
                ) {
                    TripPlaceBanner(place, place.name, place.location, Modifier.fillMaxWidth().heightIn(min = 78.dp))
                    Spacer(Modifier.height(24.dp))
                    calendar()
                    dateContext()
                }
                nextStep()
            }
        }
    }
}

@Composable
private fun TripDateSummary(summary: String) {
    Text(
        summary,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
    )
}

@Composable
internal fun TripCalendar(
    monthStart: LocalDate,
    selectedStart: Long?,
    selectedEnd: Long?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (Long) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val months = stringArrayResource(Res.array.trip_month_names)
    val weekdays = stringArrayResource(Res.array.trip_weekday_names)
    val startOfMonth = monthStart.toEpochDays()
    val daysInMonth = (monthStart.plus(1, DateTimeUnit.MONTH).toEpochDays() - startOfMonth).toInt()
    val leadingSpaces = monthStart.dayOfWeek.ordinal
    val weeks = (leadingSpaces + daysInMonth + 6) / 7
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fitsInline = maxWidth >= 336.dp && LocalDensity.current.fontScale <= 1.15f
        Column {
            if (!fitsInline) {
                CalendarTitle(Modifier.padding(bottom = 4.dp))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (fitsInline) {
                    CalendarTitle(Modifier.weight(1f))
                }
                TripMonthControl(stringResource(Res.string.trip_previous_month), false, onPreviousMonth)
                Text(
                    stringResource(Res.string.trip_month_year, months[monthStart.month.ordinal], monthStart.year),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = if (fitsInline) Modifier.widthIn(min = 96.dp, max = 120.dp) else Modifier.weight(1f),
                )
                TripMonthControl(stringResource(Res.string.trip_next_month), true, onNextMonth)
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        weekdays.forEach { label ->
            Text(
                label,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
    repeat(weeks) { week ->
        Row(Modifier.fillMaxWidth()) {
            repeat(7) { column ->
                val day = week * 7 + column - leadingSpaces + 1
                if (day in 1..daysInMonth) {
                    val epochDay = startOfMonth + day - 1
                    val isEndpoint = epochDay == selectedStart || epochDay == selectedEnd
                    val isInRange = selectedStart != null && selectedEnd != null && epochDay in selectedStart..selectedEnd
                    TripCalendarDay(
                        day = day,
                        label = stringResource(Res.string.trip_date_full, months[monthStart.month.ordinal], day, monthStart.year),
                        isEndpoint = isEndpoint,
                        isInRange = isInRange,
                        onClick = { onSelectDate(epochDay) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f).height(48.dp))
                }
            }
        }
    }
}

@Composable
private fun CalendarTitle(modifier: Modifier) {
    Text(
        stringResource(Res.string.trip_select_dates),
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier,
    )
}

@Composable
private fun TripCalendarDay(
    day: Int,
    label: String,
    isEndpoint: Boolean,
    isInRange: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val accent = tripAccent()
    Box(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = isEndpoint || isInRange
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(
                when {
                    isEndpoint -> accent
                    isInRange -> accent.copy(alpha = 0.18f)
                    else -> colorScheme.surface
                },
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isEndpoint) tripOnAccent() else colorScheme.onSurface,
                fontWeight = if (isEndpoint) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun TripMonthControl(label: String, forward: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(34.dp).background(colors.surfaceContainerLow, CircleShape)
                .border(1.dp, colors.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.icon_back),
                contentDescription = null,
                modifier = Modifier.size(12.dp).graphicsLayer { scaleX = if (forward) -1f else 1f },
                colorFilter = ColorFilter.tint(colors.onSurface),
            )
        }
    }
}
