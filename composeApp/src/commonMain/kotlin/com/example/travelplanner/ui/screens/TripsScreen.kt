package com.example.travelplanner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.PlaceCatalog
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.trip_empty_list
import com.example.travelplanner.resources.trip_explore_places
import com.example.travelplanner.resources.trip_list_title
import com.example.travelplanner.resources.trip_unknown_place
import org.jetbrains.compose.resources.stringResource

@Composable
fun TripsScreen(trips: List<TripSummary>, onBack: () -> Unit, onExplore: () -> Unit, onTripSelected: (Long) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 20.dp)) {
            TripTopBar(stringResource(Res.string.trip_list_title), onBack)
            if (trips.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.padding(horizontal = 30.dp),
                    ) {
                        Text(
                            stringResource(Res.string.trip_empty_list),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        TripPrimaryButton(stringResource(Res.string.trip_explore_places), enabled = true, onClick = onExplore)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(trips, key = { it.id }) { trip ->
                        val place = PlaceCatalog.places.firstOrNull { it.id == trip.placeId }
                        TripPlaceBanner(
                            place,
                            place?.name ?: stringResource(Res.string.trip_unknown_place),
                            tripDateRange(trip.startEpochDay, trip.endEpochDay),
                            Modifier.fillMaxWidth().heightIn(min = 104.dp).clip(RoundedCornerShape(20.dp))
                                .clickable(role = Role.Button) { onTripSelected(trip.id) },
                        )
                    }
                }
            }
        }
    }
}
