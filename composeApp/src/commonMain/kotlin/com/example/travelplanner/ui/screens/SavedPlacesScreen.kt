package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_saved_places
import com.example.travelplanner.resources.core_saved_places_empty
import com.example.travelplanner.resources.core_saved_places_empty_title
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.montserrat_semibold
import com.example.travelplanner.resources.munnar_cover
import com.example.travelplanner.resources.trip_explore_places
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SavedPlacePhotoShape = RoundedCornerShape(20.dp)

@Composable
internal fun SavedPlacesScreen(places: List<Place>, onBack: () -> Unit, onPlaceSelected: (String) -> Unit) {
    val headings = FontFamily(Font(Res.font.montserrat_semibold, FontWeight.SemiBold))
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = places.isNotEmpty() && maxWidth >= OrbitCollectionWideMinWidth
        val columns = if (wide) 2 else 1

        OrbitFeatureScreen(
            title = stringResource(Res.string.core_saved_places),
            onBack = onBack,
            contentMaxWidth = if (wide) OrbitCollectionWideMaxWidth else 520.dp,
        ) {
            if (places.isEmpty()) {
                Image(
                    painter = painterResource(Res.drawable.munnar_cover),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(SavedPlacePhotoShape),
                    contentScale = ContentScale.Crop,
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.core_saved_places_empty_title),
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = headings,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(Res.string.core_saved_places_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                TripPrimaryButton(stringResource(Res.string.trip_explore_places), enabled = true, onClick = onBack)
            } else {
                places.chunked(columns).forEach { placesInRow ->
                    key(placesInRow.first().id) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            placesInRow.forEach { place ->
                                key(place.id) {
                                    SavedPlaceCard(place, headings, Modifier.weight(1f)) { onPlaceSelected(place.id) }
                                }
                            }
                            if (placesInRow.size < columns) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPlaceCard(place: Place, headings: FontFamily, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier.clip(cardShape).background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, cardShape).clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(
            painter = painterResource(place.coverImage),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, top = 6.dp, end = 6.dp)
                .aspectRatio(16f / 9f).clip(SavedPlacePhotoShape),
            contentScale = ContentScale.Crop,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = headings,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(Res.drawable.icon_location),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
                    )
                    Text(
                        text = place.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Box(
                modifier = Modifier.size(36.dp).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.icon_back),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp).rotate(180f),
                    colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
                )
            }
        }
    }
}
