package com.example.travelplanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.trip_activity_column
import com.example.travelplanner.resources.trip_activity_name
import com.example.travelplanner.resources.trip_add_activity
import com.example.travelplanner.resources.trip_add_itinerary
import com.example.travelplanner.resources.trip_cancel
import com.example.travelplanner.resources.trip_day_number
import com.example.travelplanner.resources.trip_edit_activity
import com.example.travelplanner.resources.trip_edit_activity_name
import com.example.travelplanner.resources.trip_edit_itinerary
import com.example.travelplanner.resources.trip_empty_day
import com.example.travelplanner.resources.trip_hour
import com.example.travelplanner.resources.trip_invalid_hour
import com.example.travelplanner.resources.trip_invalid_minute
import com.example.travelplanner.resources.trip_minute
import com.example.travelplanner.resources.trip_remove_activity
import com.example.travelplanner.resources.trip_save_activity
import com.example.travelplanner.resources.trip_save_changes
import com.example.travelplanner.resources.trip_save_trip
import com.example.travelplanner.resources.trip_saving
import com.example.travelplanner.resources.trip_time_column
import com.example.travelplanner.resources.trip_time_value
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val tripActivitiesSaver = listSaver<List<TripActivity>, String>(
    save = { list ->
        list.flatMap { activity ->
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
    place: Place,
    startEpochDay: Long,
    endEpochDay: Long,
    initialActivities: List<TripActivity>,
    isExistingTrip: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (List<TripActivity>) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val accent = tripAccent()
    val dayCount = (endEpochDay - startEpochDay + 1).coerceAtLeast(1L).toInt()
    var selectedDay by rememberSaveable(place.id, startEpochDay, endEpochDay) { mutableLongStateOf(startEpochDay) }
    var activities by rememberSaveable(place.id, startEpochDay, endEpochDay, stateSaver = tripActivitiesSaver) {
        mutableStateOf(initialActivities)
    }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDayActivities = activities.filter { it.epochDay == selectedDay }.sortedBy { it.minuteOfDay }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 20.dp)) {
            TripTopBar(
                stringResource(if (isExistingTrip) Res.string.trip_edit_itinerary else Res.string.trip_add_itinerary),
                onBack,
                backEnabled = !isSaving,
            )
            Text(
                place.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 5.dp),
                textAlign = TextAlign.Center,
            )
            Text(
                tripDateRange(startEpochDay, endEpochDay),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 2.dp, bottom = 10.dp),
                textAlign = TextAlign.Center,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(dayCount) { index ->
                    val epochDay = startEpochDay + index
                    ItineraryDayTab(
                        dayNumber = index + 1,
                        date = LocalDate.fromEpochDays(epochDay),
                        isSelected = epochDay == selectedDay,
                        enabled = !isSaving,
                        onClick = { selectedDay = epochDay },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.56f)).padding(horizontal = 12.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedDayActivities.isEmpty()) {
                    item {
                        Text(
                            stringResource(Res.string.trip_empty_day),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                stringResource(Res.string.trip_time_column),
                                modifier = Modifier.width(72.dp),
                                textAlign = TextAlign.Center,
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Text(
                                stringResource(Res.string.trip_activity_column),
                                modifier = Modifier.padding(start = 12.dp),
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    items(selectedDayActivities, key = { it.id }) { activity ->
                        ItineraryActivityRow(activity, enabled = !isSaving) {
                            editingId = activity.id
                            isEditing = true
                        }
                    }
                }
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp).clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.15f))
                            .clickable(enabled = !isSaving, role = Role.Button) {
                                editingId = null
                                isEditing = true
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(Res.string.trip_add_activity),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                        )
                    }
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
            )
        }
    }

    if (isEditing) {
        val editing = activities.firstOrNull { it.id == editingId }
        ActivityEditor(
            existing = editing,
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
private fun ItineraryDayTab(dayNumber: Int, date: LocalDate, isSelected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dayLabel = stringResource(Res.string.trip_day_number, dayNumber)
    val underline = if (colors.surface.luminance() < 0.5f) Color(0xFF9DCCFF) else Color(0xFF305D8C)
    Column(
        Modifier.widthIn(min = 86.dp).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(if (isSelected) colors.surfaceVariant else colors.surface)
            .selectable(selected = isSelected, enabled = enabled, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = dayLabel },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            dayLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) underline else colors.onSurface,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 9.dp),
        )
        Text(
            tripDateLabel(date, short = true),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 7.dp),
        )
        Box(Modifier.width(52.dp).height(3.dp).clip(RoundedCornerShape(3.dp))
            .background(if (isSelected) underline else Color.Transparent))
    }
}

@Composable
private fun ItineraryActivityRow(activity: TripActivity, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.trip_edit_activity_name, activity.title)
    val time = stringResource(
        Res.string.trip_time_value,
        (activity.minuteOfDay / 60).toString().padStart(2, '0'),
        (activity.minuteOfDay % 60).toString().padStart(2, '0'),
    )
    val pillShape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(pillShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.width(72.dp).heightIn(min = 49.dp).background(colors.surface, pillShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(time, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier.weight(1f).heightIn(min = 49.dp).background(colors.surface, pillShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(activity.title, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ActivityEditor(
    existing: TripActivity?,
    onDismiss: () -> Unit,
    onRemove: () -> Unit,
    onConfirm: (String, Int) -> Unit,
) {
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var hour by rememberSaveable(existing?.id) { mutableStateOf(((existing?.minuteOfDay ?: 540) / 60).toString().padStart(2, '0')) }
    var minute by rememberSaveable(existing?.id) { mutableStateOf(((existing?.minuteOfDay ?: 540) % 60).toString().padStart(2, '0')) }
    val validHour = hour.toIntOrNull()?.takeIf { it in 0..23 }
    val validMinute = minute.toIntOrNull()?.takeIf { it in 0..59 }
    val hourError = hour.isNotEmpty() && validHour == null
    val minuteError = minute.isNotEmpty() && validMinute == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) Res.string.trip_add_activity else Res.string.trip_edit_activity)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(Res.string.trip_activity_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { hour = cleanTimeInput(it) },
                        label = { Text(stringResource(Res.string.trip_hour)) },
                        supportingText = if (hourError) ({ Text(stringResource(Res.string.trip_invalid_hour)) }) else null,
                        isError = hourError,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { minute = cleanTimeInput(it) },
                        label = { Text(stringResource(Res.string.trip_minute)) },
                        supportingText = if (minuteError) ({ Text(stringResource(Res.string.trip_invalid_minute)) }) else null,
                        isError = minuteError,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (existing != null) {
                    TextButton(onClick = onRemove) {
                        Text(stringResource(Res.string.trip_remove_activity), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && validHour != null && validMinute != null,
                onClick = {
                    if (validHour != null && validMinute != null) onConfirm(name.trim(), validHour * 60 + validMinute)
                },
            ) {
                Text(stringResource(Res.string.trip_save_activity))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.trip_cancel)) } },
    )
}

private fun cleanTimeInput(value: String): String = value.filter { it in '0'..'9' }.take(2)
