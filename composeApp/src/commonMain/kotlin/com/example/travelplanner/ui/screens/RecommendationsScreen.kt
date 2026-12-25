package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.planning.PlaceRecommendation
import com.example.travelplanner.data.planning.TravelStyle
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.recommend_best_match
import com.example.travelplanner.resources.recommend_empty
import com.example.travelplanner.resources.recommend_for_you
import com.example.travelplanner.resources.recommend_order_active
import com.example.travelplanner.resources.recommend_order_unset
import com.example.travelplanner.resources.recommend_preferences
import com.example.travelplanner.resources.recommend_style_choose
import com.example.travelplanner.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// The only accent on this screen: the selected tab, the "Best match" label and the preferences link.
private val Accent = Color(0xFFC2410C)
private val ScreenInset = 20.dp
private val CardShape = RoundedCornerShape(10.dp)

/** Shows the travel style choice and the suggested places, best match first. */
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
    ForYouLayout(stringResource(Res.string.recommend_for_you), onBack) {
        if (selectedStyle == null) {
            Text(
                stringResource(Res.string.recommend_style_choose),
                color = colors.onSurfaceVariant,
                style = typography.bodyMedium,
            )
        }
        // Always visible, so the user can switch style and see the list change right away.
        TravelStyleTabs(selectedStyle, enabled, onSelectTravelStyle)
        if (recommendations.isEmpty()) {
            Text(
                stringResource(Res.string.recommend_empty),
                color = colors.onSurfaceVariant,
                style = typography.bodyMedium,
            )
        } else {
            // Says what the order means, so it is not mistaken for a star rating.
            Text(
                stringResource(
                    if (selectedStyle == null) Res.string.recommend_order_unset else Res.string.recommend_order_active,
                ),
                color = colors.onSurfaceVariant,
                style = typography.bodySmall,
            )
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for ((index, recommendation) in recommendations.withIndex()) {
                    val place = recommendation.place
                    key(place.id) {
                        if (index == 0 && selectedStyle != null) {
                            BestMatchCard(place) { onPlaceSelected(place.id) }
                        } else {
                            PlaceCard(place) { onPlaceSelected(place.id) }
                        }
                    }
                }
            }
        }
        TextButton(
            onClick = onSettings,
            modifier = Modifier.heightIn(min = 48.dp),
            contentPadding = PaddingValues(0.dp),
            // The accent is too dark to read as text on the dark background.
            colors = ButtonDefaults.textButtonColors(
                contentColor = if (LocalDarkTheme.current) colors.primary else Accent,
            ),
        ) {
            Text(stringResource(Res.string.recommend_preferences))
        }
    }
}

/** Same layout as OrbitFeatureScreen, without the circles in the corner and with narrower margins. */
@Composable
private fun ForYouLayout(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxSize()) {
            OrbitBackButton(onBack, Modifier.padding(start = ScreenInset, top = 24.dp))
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = ScreenInset, top = 18.dp, end = ScreenInset, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    title,
                    modifier = Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = MaterialTheme.typography.headlineSmall,
                )
                content()
            }
        }
    }
}

/** Both styles in one bar. Settings shows them with descriptions. */
@Composable
private fun TravelStyleTabs(selectedStyle: TravelStyle?, enabled: Boolean, onSelect: (TravelStyle) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    Row(
        // The bar is 44 dp high and grows only when the user has very large text.
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 44.dp).clip(shape)
            .background(colors.surfaceContainer).selectableGroup(),
    ) {
        for (style in TravelStyle.entries) {
            val selected = style == selectedStyle
            Box(
                Modifier.weight(1f).fillMaxHeight().clip(shape)
                    .background(if (selected) Accent else Color.Transparent)
                    .selectable(selected, enabled = enabled, role = Role.RadioButton) { onSelect(style) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(style.label),
                    color = if (selected) Color.White else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun BestMatchCard(place: Place, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        Modifier.fillMaxWidth().clip(CardShape).background(colors.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box {
            Image(
                painterResource(place.cardImage), contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(180.dp),
                contentScale = ContentScale.Crop,
            )
            Text(
                stringResource(Res.string.recommend_best_match),
                color = Color.White,
                style = typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(12.dp).background(Accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(place.name, color = colors.onSurface, style = typography.titleLarge, fontWeight = FontWeight.Bold)
            DiscoveryPlaceLocation(place.location)
            PlaceSummary(place)
        }
    }
}

@Composable
private fun PlaceCard(place: Place, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(CardShape).background(colors.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(place.cardImage), contentDescription = null,
            modifier = Modifier.size(88.dp).clip(RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(place.name, color = colors.onSurface, style = MaterialTheme.typography.titleMedium)
            DiscoveryPlaceLocation(place.location)
            PlaceSummary(place)
        }
        Image(
            painterResource(Res.drawable.icon_back), contentDescription = null,
            modifier = Modifier.size(14.dp).rotate(180f),
            colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
        )
    }
}

/** The start of the overview from the place catalog, cut to one line. */
@Composable
private fun PlaceSummary(place: Place) {
    Text(
        stringResource(place.overview),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
