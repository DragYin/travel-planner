package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.PlaceCatalog
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.trip.placeMentionedIn
import com.example.travelplanner.data.trip.placeNamed
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.destination_change
import com.example.travelplanner.resources.destination_choose_suggested
import com.example.travelplanner.resources.destination_hint
import com.example.travelplanner.resources.destination_name
import com.example.travelplanner.resources.destination_new_trip
import com.example.travelplanner.resources.destination_no_suggestions
import com.example.travelplanner.resources.destination_no_zone
import com.example.travelplanner.resources.destination_search_zone
import com.example.travelplanner.resources.destination_suggested
import com.example.travelplanner.resources.destination_suggested_hint
import com.example.travelplanner.resources.destination_time_hint
import com.example.travelplanner.resources.destination_zone
import com.example.travelplanner.resources.journey_use_template
import com.example.travelplanner.resources.trip_cancel
import com.example.travelplanner.ui.layout.OrbitDialog
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CustomDestinationScreen(onBack: () -> Unit, onNext: (TripDestination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    var name by rememberSaveable { mutableStateOf("") }
    var zoneId by rememberSaveable { mutableStateOf(TimeZone.currentSystemDefault().id) }
    // A catalog place brings its own suggestions, weather and time zone.
    val suggestedPlace = remember(name) { placeNamed(name) }
    var pickingZone by rememberSaveable { mutableStateOf(false) }
    val next: @Composable () -> Unit = {
        TripPrimaryButton(
            label = stringResource(Res.string.journey_use_template),
            enabled = name.isNotBlank(),
            onClick = {
                focus.clearFocus()
                onNext(
                    suggestedPlace?.let(TripDestination::from)
                        ?: TripDestination.custom(name, TimeZone.of(zoneId)),
                )
            },
            compact = true,
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize().imePadding()) {
        val pinAction = maxHeight >= 260.dp
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.weight(1f)) {
                OrbitFeatureScreen(stringResource(Res.string.destination_new_trip), onBack, compactHeader = true) {
                    SuggestedPlaces(selectedId = suggestedPlace?.id) { placeName ->
                        focus.clearFocus()
                        name = placeName
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { value ->
                            if (value.length <= TripDestination.MaxNameLength && value.none { it.isISOControl() }) {
                                name = value
                            }
                        },
                        label = { Text(stringResource(Res.string.destination_name)) },
                        placeholder = { Text(stringResource(Res.string.destination_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.surfaceContainerLow,
                            unfocusedContainerColor = colors.surfaceContainerLow,
                            focusedBorderColor = tripAccent(),
                            unfocusedBorderColor = colors.outlineVariant,
                        ),
                    )
                    if (suggestedPlace == null) {
                        if (name.isNotBlank()) {
                            val mentioned = placeMentionedIn(name)
                            Text(
                                if (mentioned == null) {
                                    stringResource(Res.string.destination_no_suggestions)
                                } else {
                                    stringResource(Res.string.destination_choose_suggested, mentioned.name)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().clickable(role = Role.Button) {
                                    focus.clearFocus()
                                    pickingZone = true
                                }.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        stringResource(Res.string.destination_zone),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                    Text(zoneId.replace('_', ' '), style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    stringResource(Res.string.destination_change),
                                    style = compactTripActionTextStyle(),
                                    color = tripAccent(),
                                )
                            }
                        }
                        Text(
                            stringResource(Res.string.destination_time_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    if (!pinAction) next()
                }
            }
            if (pinAction) {
                Box(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                    next()
                }
            }
        }
    }
    if (pickingZone) {
        ZonePicker(zoneId, onDismiss = { pickingZone = false }) {
            zoneId = it
            pickingZone = false
        }
    }
}

/** One button per catalog place, so the app knows the destination instead of guessing it from typed text. */
@Composable
private fun SuggestedPlaces(selectedId: String?, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(Res.string.destination_suggested), style = MaterialTheme.typography.titleSmall)
        Row(
            Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlaceCatalog.places.forEach { place ->
                OrbitChoice(
                    label = place.name,
                    selected = place.id == selectedId,
                    role = Role.RadioButton,
                    onSelect = { onSelect(place.name) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(
            stringResource(Res.string.destination_suggested_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ZonePicker(current: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val zones = remember(current) { listOf(current) + (TimeZone.availableZoneIds - current).sorted() }
    val matches = remember(zones, query) {
        val needle = query.trim().replace(' ', '_')
        zones.filter { it.contains(needle, ignoreCase = true) }
    }
    OrbitDialog(onDismiss) {
        val focus = LocalFocusManager.current
        Surface(
            modifier = Modifier.imePadding().padding(16.dp).widthIn(max = 460.dp).fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(Modifier.heightIn(max = 520.dp).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(stringResource(Res.string.destination_search_zone)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    TextButton(onClick = onDismiss) { Text(stringResource(Res.string.trip_cancel)) }
                }
                LazyColumn(Modifier.weight(1f, fill = false).fillMaxWidth().selectableGroup()) {
                    if (matches.isEmpty()) {
                        item {
                            Text(
                                stringResource(Res.string.destination_no_zone),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                        }
                    }
                    items(matches, key = { it }) { id ->
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(id == current, role = Role.RadioButton, onClick = { onSelect(id) })
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = id == current, onClick = null)
                            Text(id.replace('_', ' '), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
