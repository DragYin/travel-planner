package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.planning.Activity
import com.example.travelplanner.data.planning.BusyTime
import com.example.travelplanner.data.planning.DayPart
import com.example.travelplanner.data.planning.isArrival
import com.example.travelplanner.data.planning.matchesSearch
import com.example.travelplanner.data.planning.openTimeIn
import com.example.travelplanner.data.planning.readyMinute
import com.example.travelplanner.data.planning.startingIn
import com.example.travelplanner.data.planning.suggestedStartIn
import com.example.travelplanner.data.planning.timeWarning
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.trip_activity_name
import com.example.travelplanner.resources.trip_add_activity
import com.example.travelplanner.resources.trip_cancel
import com.example.travelplanner.resources.trip_edit_activity
import com.example.travelplanner.resources.trip_hour
import com.example.travelplanner.resources.trip_invalid_hour
import com.example.travelplanner.resources.trip_invalid_minute
import com.example.travelplanner.resources.trip_minute
import com.example.travelplanner.resources.trip_remove_activity
import com.example.travelplanner.resources.trip_save_activity
import com.example.travelplanner.ui.layout.OrbitDialog
import com.example.travelplanner.ui.theme.OrbitControls
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ActivityEditor(
    existing: TripActivity?,
    dayPart: DayPart,
    suggestions: List<Activity>,
    otherActivities: List<TripActivity>,
    onDismiss: () -> Unit,
    onRemove: () -> Unit,
    onConfirm: (String, Int) -> Unit,
) {
    val suggestionNames = suggestions.associateWith { stringResource(it.name) }
    // A trip only stores names and times, so the name tells how long a picked activity takes.
    val busy = otherActivities.filterNot { it.isArrival() }.map { other ->
        BusyTime(other.minuteOfDay, suggestions.firstOrNull { suggestionNames[it] == other.title }?.minutes ?: 0)
    }
    val notBefore = otherActivities.readyMinute()
    val initialTime = existing?.minuteOfDay ?: openTimeIn(dayPart, busy, notBefore)
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var hour by rememberSaveable(existing?.id) { mutableStateOf((initialTime / 60).toString().padStart(2, '0')) }
    var minute by rememberSaveable(existing?.id) { mutableStateOf((initialTime % 60).toString().padStart(2, '0')) }
    val validHour = hour.toIntOrNull()?.takeIf { it in 0..23 }
    val validMinute = minute.toIntOrNull()?.takeIf { it in 0..59 }
    val picked = suggestions.firstOrNull { suggestionNames[it] == name.trim() }
    val matches = if (picked != null || name == existing?.title) {
        emptyList()
    } else if (name.isBlank()) {
        suggestions.startingIn(dayPart, notBefore)
    } else {
        // Typing looks through the whole day, in case the user has a different time in mind.
        suggestions.filter { matchesSearch(suggestionNames.getValue(it), name) }
    }
    val hourError = hour.isNotEmpty() && validHour == null
    val minuteError = minute.isNotEmpty() && validMinute == null
    val colors = MaterialTheme.colorScheme
    val fieldShape = OrbitControls.shape
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        errorContainerColor = colors.surface,
    )

    OrbitDialog(onDismiss) {
        Surface(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp).widthIn(max = 400.dp).fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = colors.surfaceContainer,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    stringResource(if (existing == null) Res.string.trip_add_activity else Res.string.trip_edit_activity),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(Res.string.trip_activity_name)) },
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (matches.isNotEmpty()) {
                    ActivitySuggestionList(matches, suggestionNames) { activity ->
                        val start = suggestedStartIn(dayPart, activity, busy, notBefore)
                        name = suggestionNames.getValue(activity)
                        hour = (start / 60).toString().padStart(2, '0')
                        minute = (start % 60).toString().padStart(2, '0')
                    }
                }
                if (picked != null) {
                    val time = if (validHour != null && validMinute != null) validHour * 60 + validMinute else null
                    PickedActivityInfo(picked, time?.let { timeWarning(picked, it, busy, notBefore) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { hour = cleanTimeInput(it) },
                        label = { Text(stringResource(Res.string.trip_hour)) },
                        supportingText = if (hourError) ({ Text(stringResource(Res.string.trip_invalid_hour)) }) else null,
                        isError = hourError,
                        shape = fieldShape,
                        colors = fieldColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { minute = cleanTimeInput(it) },
                        label = { Text(stringResource(Res.string.trip_minute)) },
                        supportingText = if (minuteError) ({ Text(stringResource(Res.string.trip_invalid_minute)) }) else null,
                        isError = minuteError,
                        shape = fieldShape,
                        colors = fieldColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (existing != null) {
                    TextButton(
                        onClick = onRemove,
                        modifier = Modifier.heightIn(min = OrbitControls.touchSize),
                        shape = OrbitControls.compactShape,
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                    ) {
                        Text(stringResource(Res.string.trip_remove_activity), style = compactTripActionTextStyle())
                    }
                }
                val save: @Composable (Modifier) -> Unit = { modifier ->
                    TripPrimaryButton(
                        label = stringResource(Res.string.trip_save_activity),
                        enabled = name.isNotBlank() && validHour != null && validMinute != null,
                        onClick = {
                            if (validHour != null && validMinute != null) {
                                onConfirm(name.trim(), validHour * 60 + validMinute)
                            }
                        },
                        modifier = modifier,
                        compact = true,
                    )
                }
                val cancel = stringResource(Res.string.trip_cancel)
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 224.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            save(Modifier)
                            OrbitOutlinedButton(cancel, onDismiss, Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OrbitOutlinedButton(cancel, onDismiss)
                            save(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

internal fun cleanTimeInput(value: String): String = value.filter { it in '0'..'9' }.take(2)
