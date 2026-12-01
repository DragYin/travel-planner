package com.example.travelplanner.ui.screens

import androidx.compose.runtime.Composable
import com.example.travelplanner.data.trip.TripActivity
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.journey_email_subject
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

internal data class ItineraryEmailDraft(val subject: String, val body: String)

@Composable
internal fun itineraryEmail(
    destination: String,
    startEpochDay: Long,
    endEpochDay: Long,
): (List<TripActivity>) -> ItineraryEmailDraft {
    val subject = stringResource(Res.string.journey_email_subject, destination)
    val range = tripDateRange(startEpochDay, endEpochDay)
    return { activities ->
        val body = buildString {
            appendLine(destination)
            appendLine(range)
            for ((day, stops) in activities.groupBy { it.epochDay }.entries.sortedBy { it.key }) {
                appendLine()
                appendLine(LocalDate.fromEpochDays(day))
                for (stop in stops.sortedBy { it.minuteOfDay }) {
                    val hours = (stop.minuteOfDay / 60).toString().padStart(2, '0')
                    val minutes = (stop.minuteOfDay % 60).toString().padStart(2, '0')
                    appendLine("$hours:$minutes  ${stop.title}")
                }
            }
        }
        ItineraryEmailDraft(subject, body.trimEnd())
    }
}
