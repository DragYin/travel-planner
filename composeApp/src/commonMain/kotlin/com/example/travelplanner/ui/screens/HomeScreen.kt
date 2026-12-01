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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.home_avatar
import com.example.travelplanner.resources.home_decor_inner
import com.example.travelplanner.resources.home_decor_outer
import com.example.travelplanner.resources.icon_filter
import com.example.travelplanner.resources.icon_heart
import com.example.travelplanner.resources.icon_home
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.icon_profile
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_small_star
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.montserrat_semibold
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val Ink = Color(0xFF2C2C2C)
private val Muted = Color(0xFF606060)
private val Accent = Color(0xFFFC4B08)
private val Peach = Color(0xFFFFA360)

private enum class DiscoveryOrder(val label: String) {
    MostViewed("Most Viewed"), Nearby("Nearby"), Latest("Latest"),
}

@Composable
fun HomeScreen(
    places: List<Place>,
    onPlaceSelected: (String) -> Unit,
    onSavedPlaces: () -> Unit,
    onTrips: () -> Unit,
    onProfile: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var order by rememberSaveable { mutableStateOf(DiscoveryOrder.MostViewed) }
    var showAll by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val searchTerm = query.trim()
    val headings = FontFamily(
        Font(Res.font.montserrat_bold, FontWeight.Bold),
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
    )
    // The offline catalog is ordered by popularity, with Munnar near the sample origin of Kochi.
    val orderedPlaces = when (order) {
        DiscoveryOrder.MostViewed -> places
        DiscoveryOrder.Nearby -> places.sortedByDescending { it.location.contains("Kerala", ignoreCase = true) }
        DiscoveryOrder.Latest -> places.asReversed()
    }
    val visiblePlaces = orderedPlaces.filter { place ->
        place.name.contains(searchTerm, ignoreCase = true) ||
            place.region.contains(searchTerm, ignoreCase = true) ||
            place.location.contains(searchTerm, ignoreCase = true)
    }

    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds().background(Color.White)) {
        val cardWidth = (maxWidth * 0.60f).coerceIn(172.dp, 256.dp)
        val cardHeight = (maxHeight - 405.dp).coerceIn(230.dp, 340.dp)
        HomeDecoration(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 24.dp, top = 25.dp, end = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(Modifier.weight(1f).padding(top = 7.dp)) {
                        Text(
                            "Hi, Jojo 👋", color = Ink, fontSize = 30.sp, lineHeight = 37.sp,
                            fontFamily = headings, fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Explore the world", color = Muted, fontSize = 20.sp, lineHeight = 27.sp,
                            fontFamily = headings, fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Image(
                        painter = painterResource(Res.drawable.home_avatar),
                        contentDescription = "Profile",
                        modifier = Modifier.size(50.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onProfile),
                        contentScale = ContentScale.Crop,
                    )
                }

                SearchPlaces(
                    query = query,
                    onQueryChange = { query = it },
                    onFilter = { showFilters = true },
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
                )
                Row(
                    Modifier.fillMaxWidth().padding(start = 24.dp, top = 21.dp, end = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Popular Places", Modifier.weight(1f), color = Ink, fontSize = 16.sp,
                        fontFamily = headings, fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { showAll = !showAll }) {
                        Text(if (showAll) "Carousel" else "View all", color = Muted, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 13.dp).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DiscoveryOrder.entries.forEach { option ->
                        OrderChip(
                            text = option.label,
                            selected = order == option,
                            onSelect = { order = option },
                            modifier = Modifier.weight(if (option == DiscoveryOrder.MostViewed) 1.32f else 1f),
                        )
                    }
                }
                if (order == DiscoveryOrder.Nearby) {
                    Text(
                        text = "Near Kochi · Sample location",
                        color = Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 24.dp, top = 12.dp),
                    )
                }
                Spacer(Modifier.height(if (order == DiscoveryOrder.Nearby) 17.dp else 37.dp))

                when {
                    visiblePlaces.isEmpty() -> {
                        Text(
                            text = "No places match your search.",
                            color = Muted,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                        )
                    }
                    showAll -> {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            visiblePlaces.forEach { place ->
                                PlacePreview(
                                    place = place,
                                    onClick = { onPlaceSelected(place.id) },
                                    modifier = Modifier.fillMaxWidth().height(cardHeight.coerceAtMost(235.dp)),
                                )
                            }
                        }
                    }
                    else -> {
                        LazyRow(
                            contentPadding = PaddingValues(start = 28.dp, top = 4.dp, end = 28.dp, bottom = 15.dp),
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                        ) {
                            items(visiblePlaces, key = { it.id }) { place ->
                                PlacePreview(
                                    place = place,
                                    onClick = { onPlaceSelected(place.id) },
                                    modifier = Modifier.width(cardWidth).height(cardHeight),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            HomeNavigation(
                onHome = {
                    query = ""
                    order = DiscoveryOrder.MostViewed
                    showAll = false
                },
                onTrips = onTrips,
                onSavedPlaces = onSavedPlaces,
                onProfile = onProfile,
            )
        }
    }

    if (showFilters) {
        AlertDialog(
            onDismissRequest = { showFilters = false },
            title = { Text("Sort places") },
            text = {
                Column(Modifier.selectableGroup()) {
                    DiscoveryOrder.entries.forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                                selected = order == option,
                                role = Role.RadioButton,
                                onClick = {
                                    order = option
                                    showFilters = false
                                },
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            RadioButton(selected = order == option, onClick = null)
                            Text(option.label)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFilters = false }) { Text("Done") } },
        )
    }
}

@Composable
private fun HomeDecoration(modifier: Modifier) {
    Box(modifier) {
        Image(
            painterResource(Res.drawable.home_decor_outer), null,
            Modifier.align(Alignment.TopStart).offset(x = 142.dp, y = (-364).dp)
                .wrapContentSize(Alignment.TopStart, unbounded = true).size(635.dp),
        )
        Image(
            painterResource(Res.drawable.home_decor_inner), null,
            Modifier.align(Alignment.TopStart).offset(x = 57.dp, y = (-248).dp)
                .wrapContentSize(Alignment.TopStart, unbounded = true).size(496.dp),
        )
        Canvas(Modifier.fillMaxSize()) {
            val boxSize = 372.dp.toPx()
            val origin = Offset(-265.dp.toPx(), size.height - 139.dp.toPx())
            val faintPeach = Peach.copy(alpha = 0.22f)
            drawRect(faintPeach, origin, Size(boxSize, boxSize), style = Stroke(2.dp.toPx()))
            rotate(27f, pivot = origin + Offset(boxSize / 2, boxSize / 2)) {
                drawRect(faintPeach, origin, Size(boxSize, boxSize), style = Stroke(2.dp.toPx()))
            }
        }
    }
}

@Composable
private fun SearchPlaces(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilter: () -> Unit,
    modifier: Modifier,
) {
    val focusManager = LocalFocusManager.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 61.dp)
            .border(1.dp, Color(0xFFCEC9C7), RoundedCornerShape(20.dp))
            .padding(start = 25.dp, end = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium),
            cursorBrush = SolidColor(Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.weight(1f).padding(vertical = 16.dp).semantics { contentDescription = "Search places" },
            decorationBox = { field ->
                Box(Modifier.fillMaxWidth()) {
                    if (query.isEmpty()) Text("Search Places", color = Muted, fontSize = 16.sp)
                    field()
                }
            },
        )
        Box(Modifier.width(1.dp).height(32.dp).background(Color(0xFFCEC9C7)))
        Box(
            Modifier.size(59.dp, 48.dp).clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onFilter)
                .semantics { contentDescription = "Filter places" },
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(Res.drawable.icon_filter), null, Modifier.size(30.dp))
        }
    }
}

@Composable
private fun OrderChip(text: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(17.dp)
    val background = if (selected) {
        Brush.verticalGradient(listOf(Accent, Peach))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF3EAE6), Color(0xFFFFF2ED)))
    }
    Box(
        modifier.heightIn(min = 48.dp).shadow(if (selected) 4.dp else 0.dp, shape)
            .clip(shape).background(background).selectable(selected, role = Role.Tab, onClick = onSelect)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Muted,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlacePreview(place: Place, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(30.dp)
    val infoColor = if (place.location.contains("Kerala", ignoreCase = true)) Color(0xE03D481B) else Color(0xE037455F)
    Box(modifier.shadow(8.dp, shape).clip(shape).clickable(role = Role.Button, onClick = onClick)) {
        Image(
            painter = painterResource(place.cardImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 22.dp, end = 22.dp, bottom = 12.dp)
                .background(infoColor, RoundedCornerShape(15.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Color.White)) { append(place.name) }
                    if (place.region.isNotBlank()) {
                        withStyle(SpanStyle(color = Color(0xFFD8D8D8), fontSize = 11.sp)) { append(", ${place.region}") }
                    }
                },
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Image(painterResource(Res.drawable.icon_location), null, Modifier.size(13.dp))
                Text(place.location, Modifier.weight(1f), color = Color(0xFFE0E0E0), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Image(painterResource(Res.drawable.icon_small_star), null, Modifier.size(12.dp))
                Text(place.rating, color = Color(0xFFE0E0E0), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun HomeNavigation(
    onHome: () -> Unit,
    onTrips: () -> Unit,
    onSavedPlaces: () -> Unit,
    onProfile: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 10.dp).selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeTab("Home", Res.drawable.icon_home, true, onHome, Modifier.weight(1f))
        HomeTab("Trips", Res.drawable.icon_schedule, false, onTrips, Modifier.weight(1f))
        HomeTab("Saved places", Res.drawable.icon_heart, false, onSavedPlaces, Modifier.weight(1f))
        HomeTab("Profile", Res.drawable.icon_profile, false, onProfile, Modifier.weight(1f))
    }
}

@Composable
private fun HomeTab(
    label: String,
    icon: DrawableResource,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.fillMaxHeight().selectable(active, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(icon), null, Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(if (active) Ink else Color(0xFF858585)),
        )
        Spacer(Modifier.height(7.dp))
        Box(Modifier.size(8.dp).background(if (active) Color(0xFFFF4A4A) else Color.Transparent, CircleShape))
    }
}
