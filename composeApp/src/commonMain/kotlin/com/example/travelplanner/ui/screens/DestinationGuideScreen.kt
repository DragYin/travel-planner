package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.planning.visitInsights
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.guide_arrival
import com.example.travelplanner.resources.guide_munnar_arrival
import com.example.travelplanner.resources.guide_munnar_packing
import com.example.travelplanner.resources.guide_munnar_stops
import com.example.travelplanner.resources.guide_packing
import com.example.travelplanner.resources.guide_plan_trip
import com.example.travelplanner.resources.guide_rohtang_arrival
import com.example.travelplanner.resources.guide_rohtang_packing
import com.example.travelplanner.resources.guide_rohtang_stops
import com.example.travelplanner.resources.guide_stops
import com.example.travelplanner.resources.guide_tips
import com.example.travelplanner.resources.guide_title
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_weather
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationGuideScreen(place: Place, onBack: () -> Unit, onVisit: () -> Unit, onPlan: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tips = when (place.id) {
        "rohtang-tunnel" -> RohtangGuideTips
        "munnar" -> MunnarGuideTips
        else -> emptyList()
    }

    OrbitFeatureScreen(title = stringResource(Res.string.guide_title), onBack = onBack) {
        TripPlaceBanner(
            place = place,
            name = place.name,
            subtitle = place.location,
            modifier = Modifier.fillMaxWidth().heightIn(min = 176.dp),
        )
        visitInsights(place.id, todayAtDestination())?.let {
            VisitBestSeason(it, showDateMatch = false)
            VisitConditionsLink(epochDay = null, onClick = onVisit)
        }
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(colors.surfaceContainerLow, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(Res.string.guide_tips),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            if (tips.isEmpty()) {
                Text(
                    text = stringResource(place.details),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            tips.forEachIndexed { index, tip ->
                if (index > 0) HorizontalDivider(color = colors.outlineVariant)
                GuideTipRow(tip)
            }
        }
        TripPrimaryButton(label = stringResource(Res.string.guide_plan_trip), enabled = true, onClick = onPlan)
    }
}

@Composable
private fun GuideTipRow(tip: GuideTip) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.size(42.dp).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(tip.icon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(tip.title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(tip.body),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

private data class GuideTip(val icon: DrawableResource, val title: StringResource, val body: StringResource)

private val RohtangGuideTips = listOf(
    GuideTip(Res.drawable.icon_location, Res.string.guide_arrival, Res.string.guide_rohtang_arrival),
    GuideTip(Res.drawable.icon_weather, Res.string.guide_packing, Res.string.guide_rohtang_packing),
    GuideTip(Res.drawable.icon_schedule, Res.string.guide_stops, Res.string.guide_rohtang_stops),
)

private val MunnarGuideTips = listOf(
    GuideTip(Res.drawable.icon_location, Res.string.guide_arrival, Res.string.guide_munnar_arrival),
    GuideTip(Res.drawable.icon_weather, Res.string.guide_packing, Res.string.guide_munnar_packing),
    GuideTip(Res.drawable.icon_schedule, Res.string.guide_stops, Res.string.guide_munnar_stops),
)
