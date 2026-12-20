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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.montserrat_semibold
import com.example.travelplanner.resources.munnar_cover
import com.example.travelplanner.resources.personal_trip_create
import com.example.travelplanner.resources.trip_empty_list
import com.example.travelplanner.resources.trip_empty_list_hint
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
fun TripsScreen(
    trips: List<TripSummary>,
    onBack: () -> Unit,
    onExplore: () -> Unit,
    onTripSelected: (Long) -> Unit,
    onCreate: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val headings = FontFamily(
        Font(Res.font.montserrat_bold, FontWeight.Bold),
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
    )
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        val wide = trips.isNotEmpty() && maxWidth >= OrbitCollectionWideMinWidth
        val contentWidth = if (wide) OrbitCollectionWideMaxWidth else 520.dp
        val title = stringResource(Res.string.trip_list_title)
        val action = stringResource(Res.string.personal_trip_create)
        val titleStyle = MaterialTheme.typography.titleLarge
        val actionStyle = compactTripActionTextStyle()
        val measurer = rememberTextMeasurer()
        val labelsWidth = with(LocalDensity.current) {
            (measurer.measure(title, titleStyle).size.width + measurer.measure(action, actionStyle).size.width).toDp()
        }
        val rowWidth = minOf(maxWidth, contentWidth) - TripsInset * 2
        val inlineAction = rowWidth >= labelsWidth + 48.dp + 20.dp + 18.dp + CompactTripActionHorizontalPadding * 2
        val spacing = if (maxHeight < 480.dp) 6.dp else 14.dp
        TripsArcs(Modifier.matchParentSize())
        Column(Modifier.widthIn(max = contentWidth).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = TripsInset, vertical = spacing),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OrbitBackButton(onBack)
                Text(
                    title,
                    modifier = Modifier.weight(1f).semantics { heading() },
                    color = colors.onSurface,
                    style = titleStyle,
                )
                if (inlineAction) NewTripAction(action, onCreate)
            }
            if (!inlineAction) {
                NewTripAction(
                    action, onCreate,
                    Modifier.fillMaxWidth().padding(start = TripsInset, end = TripsInset, bottom = spacing),
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (wide) 2 else 1),
                modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds(),
                contentPadding = PaddingValues(start = TripsInset, end = TripsInset, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (trips.isEmpty()) {
                    item(key = "trips_empty") { EmptyTrips(headings, onExplore) }
                } else {
                    items(trips, key = { it.id }) { trip ->
                        SavedTripCard(
                            destination = remember(trip.placeId) { TripDestination.resolve(trip.placeId) },
                            date = tripDateRange(trip.startEpochDay, trip.endEpochDay),
                            headings = headings,
                            onClick = { onTripSelected(trip.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewTripAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val ink = Color(0xFF2A1005)
    Row(
        modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 5.dp)
            .background(Brush.horizontalGradient(listOf(Color(0xFFFC4B08), Color(0xFFFFA360))), CircleShape)
            .padding(horizontal = CompactTripActionHorizontalPadding, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(12.dp)) {
            drawLine(ink, Offset(0f, center.y), Offset(size.width, center.y), 1.7.dp.toPx(), StrokeCap.Round)
            drawLine(ink, Offset(center.x, 0f), Offset(center.x, size.height), 1.7.dp.toPx(), StrokeCap.Round)
        }
        Text(label, style = compactTripActionTextStyle(), color = ink, textAlign = TextAlign.Center)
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
private fun EmptyTrips(headings: FontFamily, onExplore: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(Res.drawable.munnar_cover),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.62f).clip(TripImageShape),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.height(26.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(Res.string.trip_empty_list),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                fontFamily = headings,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(Res.string.trip_empty_list_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier.heightIn(min = 48.dp).clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .clickable(role = Role.Button, onClick = onExplore)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(Res.string.trip_explore_places),
                style = compactTripActionTextStyle(),
                color = tripAccent(),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SavedTripCard(destination: TripDestination?, date: String, headings: FontFamily, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val place = destination?.place
    if (destination != null && place == null) {
        PersonalTripBanner(
            name = destination.name,
            subtitle = date,
            modifier = Modifier.fillMaxWidth().heightIn(min = 156.dp).clip(shape)
                .border(1.dp, colors.outlineVariant, shape).clickable(role = Role.Button, onClick = onClick),
            showArrow = true,
        )
        return
    }
    Column(
        Modifier.fillMaxWidth().clip(shape).background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, shape).clickable(role = Role.Button, onClick = onClick),
    ) {
        if (place != null) {
            Image(
                painterResource(place.coverImage),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 8.dp, end = 8.dp)
                    .aspectRatio(1.83f).clip(TripImageShape),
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
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = headings,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painterResource(Res.drawable.icon_schedule),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
                    )
                    Text(date, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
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
