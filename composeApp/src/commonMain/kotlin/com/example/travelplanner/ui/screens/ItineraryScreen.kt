package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.planning.Activity
import com.example.travelplanner.data.planning.DayPart
import com.example.travelplanner.data.planning.activitiesFor
import com.example.travelplanner.data.planning.openOn
import com.example.travelplanner.data.planning.readyMinute
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.day_part_add_afternoon
import com.example.travelplanner.resources.day_part_add_evening
import com.example.travelplanner.resources.day_part_add_morning
import com.example.travelplanner.resources.day_part_afternoon
import com.example.travelplanner.resources.day_part_evening
import com.example.travelplanner.resources.day_part_morning
import com.example.travelplanner.resources.day_part_until
import com.example.travelplanner.resources.icon_clock
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.trip_add_itinerary
import com.example.travelplanner.resources.trip_day_number
import com.example.travelplanner.resources.trip_discard
import com.example.travelplanner.resources.trip_discard_message
import com.example.travelplanner.resources.trip_discard_title
import com.example.travelplanner.resources.trip_edit_activity_name
import com.example.travelplanner.resources.trip_edit_itinerary
import com.example.travelplanner.resources.trip_keep_editing
import com.example.travelplanner.resources.trip_save_changes
import com.example.travelplanner.resources.trip_save_trip
import com.example.travelplanner.resources.trip_saving
import com.example.travelplanner.resources.trip_time_value
import com.example.travelplanner.ui.layout.OrbitDialog
import com.example.travelplanner.ui.theme.OrbitControls
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// listSaver treats an empty list as missing state and restores the deleted activities.
internal val tripActivitiesSaver = Saver<List<TripActivity>, ArrayList<String>>(
    save = { list ->
        list.flatMapTo(ArrayList(list.size * 4)) { activity ->
            listOf(activity.id, activity.epochDay.toString(), activity.minuteOfDay.toString(), activity.title)
        }
    },
    restore = { fields ->
        fields.chunked(4).map { (id, epochDay, minuteOfDay, title) ->
            TripActivity(id, epochDay.toLong(), minuteOfDay.toInt(), title)
        }
    },
)

@OptIn(ExperimentalUuidApi::class)
@Composable
fun ItineraryScreen(
    place: TripDestination,
    startEpochDay: Long,
    endEpochDay: Long,
    initialActivities: List<TripActivity>,
    isExistingTrip: Boolean,
    isSaving: Boolean,
    requestBack: Boolean,
    onBackHandled: () -> Unit,
    onBack: () -> Unit,
    onVisit: (Long) -> Unit,
    onSave: (List<TripActivity>) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dayCount = (endEpochDay - startEpochDay + 1).coerceAtLeast(1L).toInt()
    var selectedDay by rememberSaveable(place.id, startEpochDay, endEpochDay) { mutableLongStateOf(startEpochDay) }
    var activities by rememberSaveable(place.id, startEpochDay, endEpochDay, stateSaver = tripActivitiesSaver) {
        mutableStateOf(initialActivities)
    }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var addingTo by rememberSaveable { mutableStateOf(DayPart.MORNING) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val selectedDayActivities = activities.filter { it.epochDay == selectedDay }.sortedBy { it.minuteOfDay }
    val placeActivities = activitiesFor(place)
    val activitiesByName = placeActivities.associateBy { stringResource(it.name) }
    val tabScroll = rememberLazyListState()
    val activityScroll = rememberLazyListState()
    val dates = tripDateRange(startEpochDay, endEpochDay)

    fun leaveEditor() {
        if (isSaving || isEditing || confirmDiscard) return
        if (activities == initialActivities) onBack() else confirmDiscard = true
    }

    LaunchedEffect(requestBack) {
        if (requestBack) {
            onBackHandled()
            leaveEditor()
        }
    }

    val tripHeading: @Composable ColumnScope.() -> Unit = {
        Text(
            place.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 5.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            dates,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 2.dp, bottom = 10.dp),
            textAlign = TextAlign.Center,
        )
    }
    val dayTabs: @Composable () -> Unit = {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val tabWidth = ((maxWidth - 16.dp) / 3).coerceAtLeast(86.dp)
            LazyRow(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                state = tabScroll,
            ) {
                items(dayCount) { index ->
                    val epochDay = startEpochDay + index
                    ItineraryDayTab(
                        dayNumber = index + 1,
                        date = LocalDate.fromEpochDays(epochDay),
                        isSelected = epochDay == selectedDay,
                        enabled = !isSaving,
                        onClick = {
                            if (selectedDay != epochDay) {
                                selectedDay = epochDay
                                activityScroll.requestScrollToItem(0)
                            }
                        },
                        modifier = Modifier.widthIn(min = tabWidth),
                    )
                }
            }
        }
    }

    val agenda: @Composable ColumnScope.(Boolean) -> Unit = { scrollHeader ->
        if (!scrollHeader) dayTabs()
        val agendaColor = colors.surfaceContainerLow
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .background(agendaColor, RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp)),
            contentPadding = PaddingValues(top = 20.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            state = activityScroll,
        ) {
            if (scrollHeader) {
                item {
                    Column(Modifier.fillMaxWidth()) {
                        tripHeading()
                        dayTabs()
                    }
                }
            }
            DayPart.entries.forEach { part ->
                val partActivities = selectedDayActivities.filter { DayPart.of(it.minuteOfDay) == part }
                // On the arrival day, a part that is over before the traveler is ready is not offered.
                val canAdd = selectedDayActivities.readyMinute() < part.end
                if (!canAdd && partActivities.isEmpty()) return@forEach
                item(key = part.name) { DayPartHeading(part) }
                items(partActivities, key = { it.id }) { activity ->
                    ItineraryActivityRow(activity, activitiesByName[activity.title], enabled = !isSaving) {
                        editingId = activity.id
                        isEditing = true
                    }
                }
                if (canAdd) {
                    item(key = "add-${part.name}") {
                        AddItineraryActivityButton(part, enabled = !isSaving) {
                            editingId = null
                            addingTo = part
                            isEditing = true
                        }
                    }
                }
            }
            if (!isSaving && place.isCatalogPlace) {
                item { VisitConditionsLink(selectedDay) { onVisit(selectedDay) } }
            }
        }
        TripPrimaryButton(
            label = stringResource(
                when {
                    isSaving -> Res.string.trip_saving
                    isExistingTrip -> Res.string.trip_save_changes
                    else -> Res.string.trip_save_trip
                },
            ),
            enabled = !isSaving && !isEditing,
            onClick = { onSave(activities) },
            modifier = Modifier.padding(top = 12.dp, bottom = 14.dp),
            planningStep = true,
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val scrollHeader = maxHeight < 420.dp
        val showContextPane = maxWidth >= 760.dp && !scrollHeader
        Column(
            Modifier.widthIn(max = if (showContextPane) 1120.dp else 520.dp).fillMaxSize()
                .padding(horizontal = if (showContextPane) 32.dp else 17.dp),
        ) {
            TripTopBar(
                stringResource(if (isExistingTrip) Res.string.trip_edit_itinerary else Res.string.trip_add_itinerary),
                ::leaveEditor,
                backEnabled = !isSaving,
            )
            if (showContextPane) {
                Row(
                    Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    Column(Modifier.weight(0.72f).verticalScroll(rememberScrollState())) {
                        TripPlaceBanner(place, place.name, place.location, Modifier.fillMaxWidth().heightIn(min = 184.dp))
                        Text(
                            dates,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                        )
                    }
                    Column(Modifier.weight(1f).fillMaxHeight()) { agenda(false) }
                }
            } else {
                if (!scrollHeader) tripHeading()
                agenda(scrollHeader)
            }
        }
    }

    if (confirmDiscard && !isSaving) {
        TripDiscardDialog(
            title = stringResource(Res.string.trip_discard_title),
            message = stringResource(Res.string.trip_discard_message),
            keepLabel = stringResource(Res.string.trip_keep_editing),
            discardLabel = stringResource(Res.string.trip_discard),
            onKeep = { confirmDiscard = false },
            onDiscard = {
                confirmDiscard = false
                onBack()
            },
        )
    }

    if (isEditing) {
        val editing = activities.firstOrNull { it.id == editingId }
        ActivityEditor(
            existing = editing,
            dayPart = editing?.let { DayPart.of(it.minuteOfDay) } ?: addingTo,
            suggestions = placeActivities.openOn(selectedDay),
            otherActivities = selectedDayActivities.filter { it.id != editing?.id },
            onDismiss = { isEditing = false },
            onRemove = {
                if (editing != null) activities = activities.filterNot { it.id == editing.id }
                isEditing = false
            },
            onConfirm = { name, time ->
                activities = if (editing == null) {
                    activities + TripActivity(Uuid.random().toString(), selectedDay, time, name)
                } else {
                    activities.map { activity ->
                        if (activity.id == editing.id) editing.copy(title = name, minuteOfDay = time) else activity
                    }
                }
                isEditing = false
            },
        )
    }
}

@Composable
internal fun TripDiscardDialog(
    title: String,
    message: String,
    keepLabel: String,
    discardLabel: String,
    onKeep: () -> Unit,
    onDiscard: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    OrbitDialog(onKeep) {
        Surface(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 400.dp).fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = colors.surfaceContainer,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text(
                    title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    message,
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                TripPrimaryButton(keepLabel, enabled = true, onClick = onKeep, compact = true)
                TextButton(
                    onClick = onDiscard,
                    modifier = Modifier.fillMaxWidth().heightIn(min = OrbitControls.touchSize),
                    shape = OrbitControls.compactShape,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                ) {
                    Text(discardLabel, style = compactTripActionTextStyle())
                }
            }
        }
    }
}

@Composable
private fun AddItineraryActivityButton(part: DayPart, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val plusColor = if (enabled) tripAccent() else colors.onSurfaceVariant
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        OrbitOutlinedButton(
            label = stringResource(
                when (part) {
                    DayPart.MORNING -> Res.string.day_part_add_morning
                    DayPart.AFTERNOON -> Res.string.day_part_add_afternoon
                    DayPart.EVENING -> Res.string.day_part_add_evening
                },
            ),
            onClick = onClick,
            enabled = enabled,
            leading = {
                Box(
                    Modifier.size(24.dp).background(colors.surfaceContainerHigh, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(12.dp)) {
                        val inset = 1.6.dp.toPx()
                        drawLine(
                            plusColor,
                            Offset(inset, center.y),
                            Offset(size.width - inset, center.y),
                            strokeWidth = inset,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            plusColor,
                            Offset(center.x, inset),
                            Offset(center.x, size.height - inset),
                            strokeWidth = inset,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun DayPartHeading(part: DayPart) {
    Text(
        stringResource(
            when (part) {
                DayPart.MORNING -> Res.string.day_part_morning
                DayPart.AFTERNOON -> Res.string.day_part_afternoon
                DayPart.EVENING -> Res.string.day_part_evening
            },
        ),
        modifier = Modifier.padding(horizontal = 12.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun ItineraryDayTab(
    dayNumber: Int,
    date: LocalDate,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val dayLabel = stringResource(Res.string.trip_day_number, dayNumber)
    val underline = tripAccent()
    Column(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .selectable(selected = isSelected, enabled = enabled, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = dayLabel },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            dayLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 9.dp),
        )
        Text(
            tripDateLabel(date, short = true),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 7.dp),
        )
        Box(Modifier.width(76.dp).height(3.dp).clip(RoundedCornerShape(3.dp))
            .background(if (isSelected) underline else Color.Transparent))
    }
}

@Composable
private fun ItineraryActivityRow(activity: TripActivity, details: Activity?, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.trip_edit_activity_name, activity.title)
    val time = stringResource(
        Res.string.trip_time_value,
        (activity.minuteOfDay / 60).toString().padStart(2, '0'),
        (activity.minuteOfDay % 60).toString().padStart(2, '0'),
    )
    val pillShape = RoundedCornerShape(25.dp)
    Row(
        Modifier.fillMaxWidth().clip(pillShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.widthIn(min = 96.dp).heightIn(min = 50.dp)
                .border(1.dp, colors.outlineVariant, pillShape).padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painterResource(Res.drawable.icon_clock),
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
            )
            Text(time, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Row(
            Modifier.weight(1f).heightIn(min = 50.dp)
                .border(1.dp, colors.outlineVariant, pillShape)
                .padding(start = 16.dp, top = 8.dp, end = 7.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    activity.title,
                    color = colors.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                val end = activity.minuteOfDay + (details?.minutes ?: 0)
                if (details != null && end < 24 * 60) {
                    // The price stays on one line when the row is narrow.
                    val price = activityPrice(details).replace(' ', '\u00A0')
                    Text(
                        stringResource(Res.string.day_part_until, clockTime(end)) + " · " + price,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Box(
                Modifier.size(32.dp).background(colors.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(Res.drawable.icon_schedule),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
                )
            }
        }
    }
}
