package com.example.travelplanner.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.data.trip.TripPlan
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.manage_change_dates
import com.example.travelplanner.resources.manage_dates_too_short
import com.example.travelplanner.resources.manage_shift_hint
import com.example.travelplanner.resources.trip_save_changes
import com.example.travelplanner.resources.trip_saving
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ChangeDatesScreen(
    place: TripDestination,
    trip: TripPlan,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (Long, Long, List<TripActivity>) -> Unit,
) {
    val original = trip.summary
    TripDatesLayout(
        place = place,
        title = stringResource(Res.string.manage_change_dates),
        bannerSubtitle = tripDateRange(original.startEpochDay, original.endEpochDay),
        isSaving = isSaving,
        onBack = onBack,
        initialDates = original,
        details = {
            if (trip.activities.isNotEmpty()) {
                Text(
                    stringResource(Res.string.manage_shift_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        primary = { start, end ->
            val shifted = remember(trip, start, end) {
                if (start != null && end != null) trip.shiftedActivities(start, end) else null
            }
            if (start != null && end != null && shifted == null) {
                val requiredDays = trip.activities.maxOf { it.epochDay } - original.startEpochDay + 1
                val message = stringResource(Res.string.manage_dates_too_short, requiredDays.toString())
                Text(
                    message,
                    modifier = Modifier.semantics { error(message) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            val changed = start != original.startEpochDay || end != original.endEpochDay
            TripPrimaryButton(
                label = stringResource(if (isSaving) Res.string.trip_saving else Res.string.trip_save_changes),
                enabled = changed && shifted != null && !isSaving,
                onClick = {
                    if (start != null && end != null && shifted != null) onSave(start, end, shifted)
                },
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
                planningStep = true,
            )
        },
    )
}

internal fun TripPlan.shiftedActivities(start: Long, end: Long): List<TripActivity>? {
    if (end < start) return null
    val offset = start - summary.startEpochDay
    return activities.map { activity ->
        val day = activity.epochDay + offset
        if (day !in start..end) return null
        activity.copy(epochDay = day)
    }
}
