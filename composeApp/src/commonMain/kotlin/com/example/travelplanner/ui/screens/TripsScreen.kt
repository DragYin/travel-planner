package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.PlaceCatalog
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.montserrat_semibold
import com.example.travelplanner.resources.munnar_cover
import com.example.travelplanner.resources.trip_back
import com.example.travelplanner.resources.trip_empty_list
import com.example.travelplanner.resources.trip_explore_places
import com.example.travelplanner.resources.trip_list_title
import com.example.travelplanner.resources.trip_unknown_place
import com.example.travelplanner.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val TripsInset = 24.dp
private val TripImageShape = RoundedCornerShape(20.dp)

@Composable
fun TripsScreen(trips: List<TripSummary>, onBack: () -> Unit, onExplore: () -> Unit, onTripSelected: (Long) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val headings = FontFamily(
        Font(Res.font.montserrat_bold, FontWeight.Bold),
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
    )
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        val wide = trips.isNotEmpty() && maxWidth >= OrbitCollectionWideMinWidth
        TripsArcs(Modifier.matchParentSize())
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 2 else 1),
            modifier = Modifier.widthIn(max = if (wide) OrbitCollectionWideMaxWidth else 520.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = TripsInset, top = 24.dp, end = TripsInset, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "trips_header", span = { GridItemSpan(maxLineSpan) }) {
                TripsHeader(onBack)
            }
            if (trips.isEmpty()) {
                item(key = "trips_empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyTrips(headings, onExplore)
                }
            } else {
                items(trips, key = { it.id }) { trip ->
                    SavedTripCard(
                        place = PlaceCatalog.places.firstOrNull { it.id == trip.placeId },
                        date = tripDateRange(trip.startEpochDay, trip.endEpochDay),
                        headings = headings,
                        onClick = { onTripSelected(trip.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TripsArcs(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    Canvas(modifier) {
        val center = Offset(size.width - 14.dp.toPx(), -92.dp.toPx())
        drawCircle(colors.primaryContainer.copy(alpha = if (dark) 0.22f else 0.42f), 222.dp.toPx(), center)
        drawCircle(
            colors.primary.copy(alpha = if (dark) 0.10f else 0.08f),
            250.dp.toPx(), center, style = Stroke(2.dp.toPx()),
        )
    }
}

@Composable
private fun TripsHeader(onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(colors.surface)
                .border(1.dp, colors.outlineVariant, CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.icon_back),
                contentDescription = stringResource(Res.string.trip_back),
                modifier = Modifier.size(15.dp),
                colorFilter = ColorFilter.tint(colors.onSurface),
            )
        }
        Text(
            stringResource(Res.string.trip_list_title),
            modifier = Modifier.semantics { heading() },
            color = colors.onSurface,
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@Composable
private fun EmptyTrips(headings: FontFamily, onExplore: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Image(
            painterResource(Res.drawable.munnar_cover),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(TripImageShape),
            contentScale = ContentScale.Crop,
        )
        Text(
            stringResource(Res.string.trip_empty_list),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            fontFamily = headings,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        TripPrimaryButton(stringResource(Res.string.trip_explore_places), enabled = true, onClick = onExplore)
    }
}

@Composable
private fun SavedTripCard(place: Place?, date: String, headings: FontFamily, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(colors.surfaceContainerLowest)
            .border(1.dp, colors.outlineVariant, shape).clickable(role = Role.Button, onClick = onClick),
    ) {
        if (place != null) {
            Image(
                painterResource(place.coverImage),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().padding(start = 6.dp, top = 6.dp, end = 6.dp)
                    .aspectRatio(16f / 9f).clip(TripImageShape),
                contentScale = ContentScale.Crop,
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    place?.name ?: stringResource(Res.string.trip_unknown_place),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = headings,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Text(date, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            Box(
                Modifier.size(36.dp).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(Res.drawable.icon_back),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp).rotate(180f),
                    colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
                )
            }
        }
    }
}
