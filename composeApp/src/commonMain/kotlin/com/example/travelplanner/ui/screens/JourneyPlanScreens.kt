package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.planning.JourneyStop
import com.example.travelplanner.data.planning.journeyTemplates
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.guide_forward
import com.example.travelplanner.resources.icon_heart
import com.example.travelplanner.resources.icon_home
import com.example.travelplanner.resources.icon_profile
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.journey_choose_template
import com.example.travelplanner.resources.journey_edit
import com.example.travelplanner.resources.journey_email
import com.example.travelplanner.resources.journey_plan_from_scratch
import com.example.travelplanner.resources.journey_plan_title
import com.example.travelplanner.resources.journey_sample_caption
import com.example.travelplanner.resources.journey_sample_schedule
import com.example.travelplanner.resources.journey_schedule
import com.example.travelplanner.resources.journey_template_title
import com.example.travelplanner.resources.journey_use_template
import com.example.travelplanner.resources.journey_weather
import com.example.travelplanner.resources.manage_change_dates
import com.example.travelplanner.resources.manage_delete
import com.example.travelplanner.resources.manage_delete_message
import com.example.travelplanner.resources.manage_delete_title
import com.example.travelplanner.resources.manage_delete_trip
import com.example.travelplanner.resources.places_nav_home
import com.example.travelplanner.resources.places_nav_saved
import com.example.travelplanner.resources.places_nav_trips
import com.example.travelplanner.resources.profile_title
import com.example.travelplanner.resources.trip_cancel
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun JourneyPlanScreen(
    place: TripDestination,
    trip: TripPlan? = null,
    onBack: () -> Unit,
    onChooseTemplate: () -> Unit,
    onPlan: () -> Unit,
    onEdit: () -> Unit = {},
    onEmail: () -> Unit = {},
    onWeather: (Long?) -> Unit,
    navigation: @Composable () -> Unit,
    companions: @Composable () -> Unit = {},
    onChangeDates: () -> Unit = {},
    onDelete: () -> Unit = {},
    isSaving: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val sampleStops = journeyTemplates(place.id).firstOrNull()?.stops.orEmpty()
    val summary = trip?.summary
    val sampleDayCount = (sampleStops.maxOfOrNull { it.dayIndex } ?: 0) + 1
    val dayCount = summary?.let { (it.endEpochDay - it.startEpochDay + 1).coerceIn(1, Int.MAX_VALUE.toLong()).toInt() }
        ?: sampleDayCount
    val localTime = if (summary != null) rememberJourneyLocalTime(place.timeZone) else null
    val today by remember(localTime) { derivedStateOf { localTime?.value?.date } }
    val defaultDay = if (summary != null) {
        val todayEpochDay = today?.toEpochDays() ?: summary.startEpochDay
        (todayEpochDay - summary.startEpochDay).coerceIn(0, dayCount.toLong() - 1).toInt()
    } else {
        0
    }
    var selectedDay by rememberSaveable(place.id, summary?.id, summary?.startEpochDay, summary?.endEpochDay) {
        mutableStateOf<Int?>(null)
    }
    val activeDay = selectedDay?.coerceIn(0, dayCount - 1) ?: defaultDay
    val selectedEpochDay = summary?.startEpochDay?.plus(activeDay.toLong())
    val stops = if (trip != null) {
        trip.activities.filter { it.epochDay == selectedEpochDay }
            .sortedBy { it.minuteOfDay }
            .map { JourneyTimelineStop(it.id, it.minuteOfDay, it.title) }
    } else {
        localizedStops(sampleStops.filter { it.dayIndex == activeDay })
    }
    val location = summary?.let { tripDateRange(it.startEpochDay, it.endEpochDay) } ?: place.location

    var confirmDelete by rememberSaveable(summary?.id) { mutableStateOf(false) }
    JourneyFeatureScreen(
        title = stringResource(Res.string.journey_plan_title, place.name),
        onBack = onBack,
        navigation = navigation,
        primary = {
            when {
                trip != null -> JourneyPlanActions(
                    stringResource(Res.string.journey_edit), onEdit,
                    stringResource(Res.string.manage_change_dates), onChangeDates,
                    enabled = !isSaving,
                )
                sampleStops.isNotEmpty() -> JourneyPlanActions(
                    stringResource(Res.string.journey_choose_template), onChooseTemplate,
                    stringResource(Res.string.journey_plan_from_scratch), onPlan,
                )
                else -> TripPrimaryButton(
                    stringResource(Res.string.journey_plan_from_scratch), enabled = true, onClick = onPlan, compact = true,
                )
            }
        },
    ) {
        Box(Modifier.fillMaxWidth()) {
            TripPlaceBanner(place, place.name, location, Modifier.fillMaxWidth().heightIn(min = 158.dp))
            Box(Modifier.align(Alignment.TopEnd).padding(14.dp)) { companions() }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            JourneySectionTitle(stringResource(if (trip == null) Res.string.journey_sample_schedule else Res.string.journey_schedule))
            if (trip == null) {
                Text(
                    stringResource(Res.string.journey_sample_caption),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            JourneyDayTabs(dayCount, activeDay, summary?.startEpochDay, { selectedDay = it })
            if (place.isCatalogPlace) {
                JourneyOutlinedAction(
                    stringResource(Res.string.journey_weather),
                    onClick = { onWeather(selectedEpochDay) },
                    icon = Res.drawable.icon_weather,
                    showForward = true,
                    enabled = !isSaving,
                )
            }
            JourneyTimeline(stops, date = selectedEpochDay?.let { LocalDate.fromEpochDays(it) }, localTime = localTime)
        }
        if (trip != null) {
            JourneyOutlinedAction(
                stringResource(Res.string.journey_email), onClick = onEmail, showForward = true, enabled = !isSaving,
            )
            OutlinedButton(
                onClick = { confirmDelete = true },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
            ) {
                Text(stringResource(Res.string.manage_delete_trip), style = compactTripActionTextStyle())
            }
        }
    }
    if (trip != null && confirmDelete) {
        TripDiscardDialog(
            title = stringResource(Res.string.manage_delete_title, place.name),
            message = stringResource(Res.string.manage_delete_message, location),
            keepLabel = stringResource(Res.string.trip_cancel),
            discardLabel = stringResource(Res.string.manage_delete),
            onKeep = { confirmDelete = false },
            onDiscard = {
                confirmDelete = false
                onDelete()
            },
        )
    }
}

@Composable
private fun JourneyPlanActions(
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    enabled: Boolean = true,
) {
    val labelStyle = compactTripActionTextStyle()
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val gap = 8.dp
    val labelWidth = maxOf(
        textMeasurer.measure(primaryLabel, style = labelStyle).size.width,
        textMeasurer.measure(secondaryLabel, style = labelStyle).size.width,
    )
    val buttonWidth = maxOf(48.dp, with(density) { labelWidth.toDp() } + CompactTripActionHorizontalPadding * 2)

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fitsInline = maxWidth >= buttonWidth * 2 + gap
        if (fitsInline) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                TripPrimaryButton(
                    primaryLabel, enabled = enabled, onClick = onPrimary,
                    modifier = Modifier.weight(1f), compact = true,
                )
                JourneyOutlinedAction(secondaryLabel, onClick = onSecondary, enabled = enabled, modifier = Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TripPrimaryButton(primaryLabel, enabled = enabled, onClick = onPrimary, compact = true)
                JourneyOutlinedAction(secondaryLabel, onClick = onSecondary, enabled = enabled)
            }
        }
    }
}

@Composable
private fun JourneyOutlinedAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    showForward: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = if (showForward) 48.dp else 42.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surfaceContainerLow,
            contentColor = colors.onSurface,
        ),
        border = BorderStroke(1.dp, colors.outline),
        contentPadding = PaddingValues(horizontal = CompactTripActionHorizontalPadding, vertical = 7.dp),
    ) {
        if (icon != null) {
            Image(
                painterResource(icon), contentDescription = null, modifier = Modifier.size(17.dp),
                colorFilter = ColorFilter.tint(colors.primary),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            modifier = if (showForward) Modifier.weight(1f) else Modifier,
            style = compactTripActionTextStyle(),
            textAlign = if (showForward) TextAlign.Start else TextAlign.Center,
        )
        if (showForward) {
            Spacer(Modifier.width(8.dp))
            Image(
                painterResource(Res.drawable.guide_forward), contentDescription = null,
                modifier = Modifier.size(14.dp).rotate(-90f),
                colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
            )
        }
    }
}

@Composable
internal fun JourneyTemplateScreen(
    place: Place,
    onBack: () -> Unit,
    navigation: @Composable () -> Unit,
    onChoose: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val templates = journeyTemplates(place.id)
    var selectedTemplateId by rememberSaveable(place.id) { mutableStateOf(templates.firstOrNull()?.id) }
    var selectedDay by rememberSaveable(place.id) { mutableIntStateOf(0) }
    val template = templates.firstOrNull { it.id == selectedTemplateId } ?: templates.firstOrNull()

    JourneyFeatureScreen(
        title = stringResource(Res.string.journey_template_title),
        onBack = onBack,
        navigation = navigation,
        compactHeader = true,
        primary = {
            if (template != null) {
                TripPrimaryButton(
                    stringResource(Res.string.journey_use_template),
                    enabled = true,
                    onClick = { onChoose(template.id) },
                )
            }
        },
    ) {
        if (template != null) {
            val days = (template.stops.maxOfOrNull { it.dayIndex } ?: 0) + 1
            val activeDay = selectedDay.coerceIn(0, days - 1)
            JourneyThemes(templates, template.id) { id ->
                if (id != template.id) {
                    selectedTemplateId = id
                    selectedDay = 0
                }
            }
            JourneyDayTabs(days, activeDay, startEpochDay = null, onSelect = { selectedDay = it })
            JourneyTimeline(localizedStops(template.stops.filter { it.dayIndex == activeDay }))
            Text(
                stringResource(Res.string.journey_sample_caption),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun JourneyFeatureScreen(
    title: String,
    onBack: () -> Unit,
    navigation: @Composable () -> Unit,
    compactHeader: Boolean = false,
    primary: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            OrbitFeatureScreen(title, onBack, compactHeader = compactHeader, content = content)
        }
        Box(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
                primary()
            }
        }
        navigation()
    }
}

@Composable
internal fun JourneyNavigationBar(
    onHome: () -> Unit,
    onTrips: () -> Unit,
    onSavedPlaces: () -> Unit,
    onProfile: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.surface), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalDivider(color = colors.outlineVariant)
        Row(Modifier.widthIn(max = 520.dp).fillMaxWidth().height(60.dp).padding(horizontal = 10.dp).selectableGroup()) {
            HomeTab(stringResource(Res.string.places_nav_home), Res.drawable.icon_home, false, onHome, Modifier.weight(1f))
            HomeTab(stringResource(Res.string.places_nav_trips), Res.drawable.icon_schedule, true, onTrips, Modifier.weight(1f))
            HomeTab(stringResource(Res.string.places_nav_saved), Res.drawable.icon_heart, false, onSavedPlaces, Modifier.weight(1f))
            HomeTab(stringResource(Res.string.profile_title), Res.drawable.icon_profile, false, onProfile, Modifier.weight(1f))
        }
    }
}

@Composable
private fun JourneySectionTitle(title: String) {
    Text(
        title,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}


@Composable
private fun localizedStops(stops: List<JourneyStop>): List<JourneyTimelineStop> =
    stops.sortedBy { it.minuteOfDay }.map {
        JourneyTimelineStop(it.id, it.minuteOfDay, stringResource(it.title), stringResource(it.detail))
    }
