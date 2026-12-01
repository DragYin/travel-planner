package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.planning.PlaceRecommendation
import com.example.travelplanner.data.planning.RecommendationReason
import com.example.travelplanner.data.planning.TravelStyle
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.recommend_empty
import com.example.travelplanner.resources.recommend_for_you
import com.example.travelplanner.resources.recommend_preferences
import com.example.travelplanner.resources.recommend_reason_bookmark
import com.example.travelplanner.resources.recommend_reason_discover
import com.example.travelplanner.resources.recommend_reason_explore
import com.example.travelplanner.resources.recommend_reason_relax
import com.example.travelplanner.resources.recommend_reason_similar_saved
import com.example.travelplanner.resources.recommend_reason_similar_visited
import com.example.travelplanner.resources.recommend_style_active
import com.example.travelplanner.resources.recommend_style_choose
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RecommendationsScreen(
    recommendations: List<PlaceRecommendation>,
    selectedStyle: TravelStyle?,
    enabled: Boolean,
    onSelectTravelStyle: (TravelStyle) -> Unit,
    onPlaceSelected: (String) -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    OrbitFeatureScreen(stringResource(Res.string.recommend_for_you), onBack) {
        if (selectedStyle == null) {
            Text(
                stringResource(Res.string.recommend_style_choose),
                color = colors.onSurfaceVariant,
                style = typography.bodyMedium,
            )
            TravelStyleOptions(selectedStyle, enabled, onSelectTravelStyle)
        } else {
            Box(Modifier.background(colors.primaryContainer, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(
                    stringResource(Res.string.recommend_style_active, stringResource(selectedStyle.label)),
                    color = colors.onPrimaryContainer,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (recommendations.isEmpty()) {
            Text(
                stringResource(Res.string.recommend_empty),
                color = colors.onSurfaceVariant,
                style = typography.bodyMedium,
            )
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (recommendation in recommendations) {
                    key(recommendation.place.id) {
                        RecommendationCard(recommendation) { onPlaceSelected(recommendation.place.id) }
                    }
                }
            }
        }
        TextButton(onClick = onSettings, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(Res.string.recommend_preferences))
        }
    }
}

@Composable
private fun RecommendationCard(recommendation: PlaceRecommendation, onClick: () -> Unit) {
    val place = recommendation.place
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(place.cardImage), contentDescription = null,
            modifier = Modifier.size(74.dp, 86.dp).clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(place.name, color = colors.onSurface, style = typography.titleMedium)
            DiscoveryPlaceLocation(place.location)
            Text(
                stringResource(recommendation.reason.label),
                color = colors.primary,
                style = typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        DiscoveryOpenIndicator()
    }
}

private val RecommendationReason.label: StringResource
    get() = when (this) {
        RecommendationReason.EXPLORE -> Res.string.recommend_reason_explore
        RecommendationReason.RELAX -> Res.string.recommend_reason_relax
        RecommendationReason.BOOKMARK -> Res.string.recommend_reason_bookmark
        RecommendationReason.SIMILAR_TO_SAVED -> Res.string.recommend_reason_similar_saved
        RecommendationReason.SIMILAR_TO_VISITED -> Res.string.recommend_reason_similar_visited
        RecommendationReason.DISCOVER -> Res.string.recommend_reason_discover
    }
