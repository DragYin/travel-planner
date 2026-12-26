package com.example.travelplanner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.planning.Activity
import com.example.travelplanner.data.planning.ActivityTimeWarning
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.activity_free
import com.example.travelplanner.resources.activity_minutes
import com.example.travelplanner.resources.activity_price
import com.example.travelplanner.resources.activity_price_note
import com.example.travelplanner.resources.activity_suggested
import com.example.travelplanner.resources.activity_warning_arrival
import com.example.travelplanner.resources.activity_warning_fixed
import com.example.travelplanner.resources.activity_warning_hours
import com.example.travelplanner.resources.activity_warning_taken
import com.example.travelplanner.resources.trip_time_value
import com.example.travelplanner.ui.theme.OrbitControls
import org.jetbrains.compose.resources.stringResource

/** The suggestions under the name field. Has its own scroll so the time fields stay close. */
@Composable
internal fun ActivitySuggestionList(
    activities: List<Activity>,
    names: Map<Activity, String>,
    onPick: (Activity) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(Res.string.activity_suggested),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
        )
        Surface(shape = OrbitControls.shape, color = colors.surface) {
            Column(Modifier.fillMaxWidth().heightIn(max = 208.dp).verticalScroll(rememberScrollState())) {
                activities.forEachIndexed { index, activity ->
                    if (index > 0) HorizontalDivider(color = colors.outlineVariant)
                    Column(
                        Modifier.fillMaxWidth()
                            .clickable(role = Role.Button) { onPick(activity) }
                            .heightIn(min = OrbitControls.touchSize)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            names.getValue(activity),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            activitySummary(activity),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** Details of the chosen activity. The warning does not stop the user from saving. */
@Composable
internal fun PickedActivityInfo(activity: Activity, warning: ActivityTimeWarning?) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(activitySummary(activity), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Text(
            stringResource(activity.detail),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        if (activity.priceVnd > 0) {
            Text(
                stringResource(Res.string.activity_price_note),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        if (warning != null) {
            Text(
                when (warning) {
                    ActivityTimeWarning.BEFORE_ARRIVAL -> stringResource(Res.string.activity_warning_arrival)
                    ActivityTimeWarning.FIXED_START ->
                        stringResource(Res.string.activity_warning_fixed, clockTime(activity.fixedStart ?: 0))
                    ActivityTimeWarning.OUTSIDE_HOURS -> stringResource(Res.string.activity_warning_hours)
                    ActivityTimeWarning.TIME_TAKEN -> stringResource(Res.string.activity_warning_taken)
                },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.error,
            )
        }
    }
}

@Composable
private fun activitySummary(activity: Activity): String = listOfNotNull(
    activity.fixedStart?.let { clockTime(it) },
    stringResource(Res.string.activity_minutes, activity.minutes),
    activityPrice(activity),
).joinToString(" · ")

@Composable
internal fun activityPrice(activity: Activity): String = if (activity.priceVnd == 0) {
    stringResource(Res.string.activity_free)
} else {
    stringResource(Res.string.activity_price, groupThousands(activity.priceVnd))
}

@Composable
internal fun clockTime(minuteOfDay: Int): String = stringResource(
    Res.string.trip_time_value,
    (minuteOfDay / 60).toString().padStart(2, '0'),
    (minuteOfDay % 60).toString().padStart(2, '0'),
)

private fun groupThousands(value: Int): String =
    value.toString().reversed().chunked(3).joinToString(".").reversed()
