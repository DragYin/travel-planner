package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.planning.JourneyStop
import com.example.travelplanner.data.planning.TripArrival
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.journey_email_after_save
import com.example.travelplanner.resources.journey_email_itinerary
import com.example.travelplanner.resources.journey_find_stops
import com.example.travelplanner.resources.journey_no_matching_stops
import com.example.travelplanner.resources.journey_search_stops
import com.example.travelplanner.resources.manage_one_day
import com.example.travelplanner.resources.trip_choose_end
import com.example.travelplanner.resources.trip_choose_start
import com.example.travelplanner.resources.trip_date_full
import com.example.travelplanner.resources.trip_month_names
import com.example.travelplanner.resources.trip_month_year
import com.example.travelplanner.resources.trip_new_plan
import com.example.travelplanner.resources.trip_next_month
import com.example.travelplanner.resources.trip_next_step
import com.example.travelplanner.resources.trip_previous_month
import com.example.travelplanner.resources.trip_save_trip
import com.example.travelplanner.resources.trip_saving
import com.example.travelplanner.resources.trip_select_dates
import com.example.travelplanner.resources.trip_selected_template
import com.example.travelplanner.resources.trip_travel_dates
import com.example.travelplanner.resources.trip_weekday_names
import com.example.travelplanner.ui.theme.OrbitControls
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NewTripScreen(
    place: TripDestination,
    templateName: String?,
    isSaving: Boolean,
    onBack: () -> Unit,
    onVisit: (Long) -> Unit,
    suggestedStops: List<JourneyStop>,
    onNext: (
        start: Long,
        end: Long,
        extraStopIds: List<String>,
        arrival: TripArrival?,
        email: ((List<TripActivity>) -> ItineraryEmailDraft)?,
    ) -> Unit,
) {
    var journeyQuery by rememberSaveable(place.id) { mutableStateOf("") }
    var searchedQuery by rememberSaveable(place.id) { mutableStateOf<String?>(null) }
    var selectedStopIds by rememberSaveable(place.id) { mutableStateOf(arrayListOf<String>()) }
    var sendEmail by rememberSaveable(place.id) { mutableStateOf(false) }
    var askArrival by rememberSaveable(place.id) { mutableStateOf(false) }

    TripDatesLayout(
        place = place,
        title = stringResource(if (templateName == null) Res.string.trip_new_plan else Res.string.trip_travel_dates),
        bannerSubtitle = templateName?.let { stringResource(Res.string.trip_selected_template, it) } ?: place.location,
        isSaving = isSaving,
        onBack = onBack,
        details = { start ->
            if (start != null && place.isCatalogPlace) VisitConditionsLink(start) { if (!isSaving) onVisit(start) }
            JourneyOptions(
                enabled = !isSaving,
                suggestedStops = suggestedStops,
                query = journeyQuery,
                onQueryChange = { updated ->
                    journeyQuery = updated
                    searchedQuery = null
                },
                searchedQuery = searchedQuery,
                onSearch = { searchedQuery = journeyQuery.trim() },
                selectedStopIds = selectedStopIds,
                onStopToggle = { id ->
                    selectedStopIds = if (id in selectedStopIds) {
                        ArrayList(selectedStopIds.filterNot { it == id })
                    } else {
                        ArrayList(selectedStopIds + id)
                    }
                },
                sendEmail = sendEmail,
                onSendEmailChange = { sendEmail = it },
            )
        },
        primary = { start, end ->
            val buildEmail = if (sendEmail && start != null && end != null) {
                itineraryEmail(place.name, start, end)
            } else null
            TripPrimaryButton(
                stringResource(
                    when {
                        isSaving -> Res.string.trip_saving
                        templateName != null -> Res.string.trip_save_trip
                        else -> Res.string.trip_next_step
                    },
                ),
                enabled = !isSaving && start != null && end != null,
                onClick = { askArrival = true },
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
                planningStep = true,
            )
            if (askArrival && start != null && end != null) {
                ArrivalDialog(
                    placeName = place.name,
                    date = tripDateRange(start, start),
                    onDismiss = { askArrival = false },
                ) { arrival ->
                    askArrival = false
                    onNext(start, end, selectedStopIds.toList(), arrival, buildEmail)
                }
            }
        },
    )
}

/**
 * A trip cannot be planned on a day that has passed. The days of a saved trip ([current]) stay available,
 * so a trip that has already started can still be made longer or shorter.
 */
internal fun canTravelOn(epochDay: Long, today: Long, current: TripSummary?): Boolean =
    epochDay >= today || (current != null && epochDay in current.startEpochDay..current.endEpochDay)

@Composable
internal fun TripDatesLayout(
    place: TripDestination,
    title: String,
    bannerSubtitle: String,
    isSaving: Boolean,
    onBack: () -> Unit,
    initialDates: TripSummary? = null,
    details: @Composable (Long?) -> Unit,
    primary: @Composable (Long?, Long?) -> Unit,
) {
    var shownMonthEpochDay by rememberSaveable(place.id, initialDates?.id) {
        val date = initialDates?.let { LocalDate.fromEpochDays(it.startEpochDay) }
            ?: Clock.System.now().toLocalDateTime(place.timeZone).date
        mutableLongStateOf(LocalDate(date.year, date.month, 1).toEpochDays())
    }
    var selectedStart by rememberSaveable(place.id, initialDates?.id) { mutableStateOf(initialDates?.startEpochDay) }
    var selectedEnd by rememberSaveable(place.id, initialDates?.id) { mutableStateOf(initialDates?.endEpochDay) }
    val monthStart = LocalDate.fromEpochDays(shownMonthEpochDay)
    val today = Clock.System.now().toLocalDateTime(place.timeZone).date.toEpochDays()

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
    val calendar: @Composable () -> Unit = {
        TripCalendar(
            monthStart = monthStart,
            selectedStart = start,
            selectedEnd = end,
            onPreviousMonth = { shownMonthEpochDay = monthStart.plus(-1, DateTimeUnit.MONTH).toEpochDays() },
            onNextMonth = { shownMonthEpochDay = monthStart.plus(1, DateTimeUnit.MONTH).toEpochDays() },
            onSelectDate = ::selectDate,
            enabled = !isSaving,
            canGoBack = shownMonthEpochDay > minOf(today, initialDates?.startEpochDay ?: today),
            isSelectable = { canTravelOn(it, today, initialDates) },
        )
    }
    val nextStep: @Composable () -> Unit = {
        if (start != null && end == null) {
            val hint = stringResource(Res.string.trip_choose_end)
            val oneDay = stringResource(Res.string.manage_one_day)
            BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp)) {
                if (maxWidth < 236.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(hint, style = MaterialTheme.typography.titleSmall)
                        OrbitOutlinedButton(oneDay, { selectedEnd = start }, Modifier.fillMaxWidth(), enabled = !isSaving)
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(hint, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        OrbitOutlinedButton(oneDay, { selectedEnd = start }, enabled = !isSaving)
                    }
                }
            }
        } else {
            primary(start, end)
        }
    }
    val dateContext: @Composable () -> Unit = {
        TripDateSummary(
            if (start == null) stringResource(Res.string.trip_choose_start) else tripDateRange(start, end ?: start),
        )
        details(start)
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val showContextPane = maxWidth >= 760.dp && maxHeight >= 420.dp
        Column(
            Modifier.widthIn(max = if (showContextPane) 1120.dp else 520.dp).fillMaxSize()
                .imePadding().padding(horizontal = if (showContextPane) 32.dp else 17.dp),
        ) {
            TripTopBar(title, onBack, backEnabled = !isSaving)
            if (showContextPane) {
                Row(
                    Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    Column(Modifier.weight(0.72f).verticalScroll(rememberScrollState())) {
                        TripPlaceBanner(place, place.name, bannerSubtitle, Modifier.fillMaxWidth().heightIn(min = 184.dp))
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
                        .padding(top = 14.dp, bottom = 12.dp),
                ) {
                    TripPlaceBanner(
                        place, place.name, bannerSubtitle,
                        Modifier.fillMaxWidth().heightIn(min = 92.dp),
                        compact = true,
                    )
                    Spacer(Modifier.height(18.dp))
                    calendar()
                    dateContext()
                }
                nextStep()
            }
        }
    }
}

@Composable
private fun JourneyOptions(
    enabled: Boolean,
    suggestedStops: List<JourneyStop>,
    query: String,
    onQueryChange: (String) -> Unit,
    searchedQuery: String?,
    onSearch: () -> Unit,
    selectedStopIds: List<String>,
    onStopToggle: (String) -> Unit,
    sendEmail: Boolean,
    onSendEmailChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val searchLabel = stringResource(Res.string.journey_search_stops)
    val submitSearch = {
        if (enabled) {
            focusManager.clearFocus()
            onSearch()
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (suggestedStops.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    enabled = enabled,
                    label = { Text(stringResource(Res.string.journey_find_stops)) },
                    singleLine = true,
                    shape = CircleShape,
                    leadingIcon = {
                        Image(
                            painterResource(Res.drawable.icon_location),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                            colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = colors.outlineVariant),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                    modifier = Modifier.weight(1f),
                )
                JourneySearchButton(searchLabel, enabled, submitSearch)
            }
            val rows = suggestedStops.map { stop ->
                SearchableJourneyStop(stop.id, stringResource(stop.title), stringResource(stop.detail))
            }
            val matches = if (searchedQuery == null) {
                emptyList()
            } else {
                rows.filter { it.matches(searchedQuery) }
            }
            if (searchedQuery != null && matches.isEmpty()) {
                Text(
                    text = stringResource(Res.string.journey_no_matching_stops),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            rows.filter { it in matches || it.id in selectedStopIds }.forEach { stop ->
                JourneyStopRow(stop, stop.id in selectedStopIds, enabled) { onStopToggle(stop.id) }
            }
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .clip(RoundedCornerShape(16.dp))
                .toggleable(value = sendEmail, enabled = enabled, role = Role.Switch, onValueChange = onSendEmailChange)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.journey_email_itinerary), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(Res.string.journey_email_after_save),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(
                checked = sendEmail,
                enabled = enabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.primary,
                    checkedTrackColor = colors.primaryContainer,
                    uncheckedTrackColor = colors.surfaceContainerHigh,
                    uncheckedBorderColor = colors.outlineVariant,
                ),
            )
        }
    }
}

private data class SearchableJourneyStop(val id: String, val title: String, val detail: String) {
    fun matches(query: String): Boolean = title.contains(query, ignoreCase = true) ||
        detail.contains(query, ignoreCase = true) || id.replace('-', ' ').contains(query, ignoreCase = true)
}

@Composable
private fun JourneySearchButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val iconColor = if (enabled) OrbitControls.onGradient else colors.onSurfaceVariant
    Box(
        Modifier.size(OrbitControls.touchSize).clip(CircleShape)
            .then(if (enabled) Modifier.background(OrbitControls.gradient) else Modifier.background(colors.surfaceContainerHigh))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(20.dp)) {
            val plane = Path().apply {
                moveTo(size.width * 0.92f, size.height * 0.08f)
                lineTo(size.width * 0.65f, size.height * 0.92f)
                lineTo(size.width * 0.46f, size.height * 0.55f)
                lineTo(size.width * 0.08f, size.height * 0.34f)
                close()
                moveTo(size.width * 0.46f, size.height * 0.55f)
                lineTo(size.width * 0.92f, size.height * 0.08f)
            }
            drawPath(
                plane, iconColor,
                style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Composable
private fun JourneyStopRow(stop: SearchableJourneyStop, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape)
            .background(if (selected) colors.primaryContainer else colors.surfaceContainerLow)
            .toggleable(value = selected, enabled = enabled, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(start = 12.dp, top = 8.dp, end = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stop.title,
                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                stop.detail,
                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Checkbox(checked = selected, onCheckedChange = null, enabled = enabled)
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
    enabled: Boolean = true,
    canGoBack: Boolean = true,
    isSelectable: (Long) -> Boolean = { true },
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
                TripMonthControl(stringResource(Res.string.trip_previous_month), false, enabled && canGoBack, onPreviousMonth)
                Text(
                    stringResource(Res.string.trip_month_year, months[monthStart.month.ordinal], monthStart.year),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = if (fitsInline) Modifier.widthIn(min = 96.dp, max = 120.dp) else Modifier.weight(1f),
                )
                TripMonthControl(stringResource(Res.string.trip_next_month), true, enabled, onNextMonth)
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
                        enabled = enabled && isSelectable(epochDay),
                        isPast = !isSelectable(epochDay),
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
    enabled: Boolean,
    isPast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = OrbitControls.touchSize).clip(OrbitControls.compactShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = isEndpoint || isInRange
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp).clip(CircleShape).then(
                when {
                    isEndpoint -> Modifier.background(OrbitControls.gradient)
                    isInRange -> Modifier.background(colorScheme.primaryContainer)
                    else -> Modifier
                },
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    isEndpoint -> OrbitControls.onGradient
                    isInRange -> colorScheme.onPrimaryContainer
                    isPast -> colorScheme.onSurface.copy(alpha = 0.38f)
                    else -> colorScheme.onSurface
                },
                fontWeight = if (isEndpoint) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun TripMonthControl(label: String, forward: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(Res.drawable.icon_back),
            contentDescription = null,
            modifier = Modifier.size(12.dp).graphicsLayer { scaleX = if (forward) -1f else 1f },
            colorFilter = ColorFilter.tint(colors.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.38f)),
        )
    }
}
