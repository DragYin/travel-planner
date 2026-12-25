package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.planning.TripArrival
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.arrival_continue
import com.example.travelplanner.resources.arrival_hint
import com.example.travelplanner.resources.arrival_question
import com.example.travelplanner.resources.arrival_rest
import com.example.travelplanner.resources.arrival_rest_none
import com.example.travelplanner.resources.arrival_rest_one
import com.example.travelplanner.resources.arrival_rest_two
import com.example.travelplanner.resources.arrival_skip
import com.example.travelplanner.resources.trip_hour
import com.example.travelplanner.resources.trip_invalid_hour
import com.example.travelplanner.resources.trip_invalid_minute
import com.example.travelplanner.resources.trip_minute
import com.example.travelplanner.ui.layout.OrbitDialog
import com.example.travelplanner.ui.theme.OrbitControls
import org.jetbrains.compose.resources.stringResource

private val restChoices = listOf(
    0 to Res.string.arrival_rest_none,
    60 to Res.string.arrival_rest_one,
    120 to Res.string.arrival_rest_two,
)

/** Asks for the arrival time before the itinerary is made. Skipping gives a null arrival. */
@Composable
internal fun ArrivalDialog(placeName: String, date: String, onDismiss: () -> Unit, onDone: (TripArrival?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var hour by rememberSaveable { mutableStateOf("") }
    var minute by rememberSaveable { mutableStateOf("00") }
    var rest by rememberSaveable { mutableIntStateOf(60) }
    val validHour = hour.toIntOrNull()?.takeIf { it in 0..23 }
    val validMinute = minute.toIntOrNull()?.takeIf { it in 0..59 }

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
                    stringResource(Res.string.arrival_question, placeName),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(date, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeField(
                        hour, { hour = it }, stringResource(Res.string.trip_hour),
                        stringResource(Res.string.trip_invalid_hour).takeIf { hour.isNotEmpty() && validHour == null },
                        ImeAction.Next, Modifier.weight(1f),
                    )
                    TimeField(
                        minute, { minute = it }, stringResource(Res.string.trip_minute),
                        stringResource(Res.string.trip_invalid_minute).takeIf { minute.isNotEmpty() && validMinute == null },
                        ImeAction.Done, Modifier.weight(1f),
                    )
                }
                Text(stringResource(Res.string.arrival_rest), style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    restChoices.forEach { (minutes, label) ->
                        OrbitChoice(
                            label = stringResource(label),
                            selected = rest == minutes,
                            role = Role.RadioButton,
                            onSelect = { rest = minutes },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Text(
                    stringResource(Res.string.arrival_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OrbitOutlinedButton(stringResource(Res.string.arrival_skip), { onDone(null) })
                    TripPrimaryButton(
                        label = stringResource(Res.string.arrival_continue),
                        enabled = validHour != null && validMinute != null,
                        onClick = {
                            if (validHour != null && validMinute != null) {
                                onDone(TripArrival(validHour * 60 + validMinute, rest))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        compact = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    imeAction: ImeAction,
    modifier: Modifier,
) {
    val container = MaterialTheme.colorScheme.surface
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(cleanTimeInput(it)) },
        label = { Text(label) },
        supportingText = if (error != null) ({ Text(error) }) else null,
        isError = error != null,
        shape = OrbitControls.shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            errorContainerColor = container,
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        modifier = modifier,
    )
}
