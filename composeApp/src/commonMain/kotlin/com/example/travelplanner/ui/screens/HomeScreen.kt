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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.companion_rohan
import com.example.travelplanner.resources.home_avatar
import com.example.travelplanner.resources.home_decor_inner
import com.example.travelplanner.resources.home_decor_outer
import com.example.travelplanner.resources.icon_filter
import com.example.travelplanner.resources.icon_heart
import com.example.travelplanner.resources.icon_home
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_small_star
import com.example.travelplanner.resources.inter_semibold
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.montserrat_semibold
import com.example.travelplanner.resources.places_carousel
import com.example.travelplanner.resources.places_clear_search
import com.example.travelplanner.resources.places_empty_catalog
import com.example.travelplanner.resources.places_explore
import com.example.travelplanner.resources.places_filter
import com.example.travelplanner.resources.places_greeting
import com.example.travelplanner.resources.places_greeting_guest
import com.example.travelplanner.resources.places_name_order
import com.example.travelplanner.resources.places_nav_home
import com.example.travelplanner.resources.places_nav_saved
import com.example.travelplanner.resources.icon_profile
import com.example.travelplanner.resources.places_nav_trips
import com.example.travelplanner.resources.profile_title
import com.example.travelplanner.resources.places_no_results
import com.example.travelplanner.resources.places_popular
import com.example.travelplanner.resources.places_saved_first
import com.example.travelplanner.resources.places_search_description
import com.example.travelplanner.resources.places_search_hint
import com.example.travelplanner.resources.places_top_rated
import com.example.travelplanner.resources.places_view_all
import com.example.travelplanner.resources.recommend_for_you
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val Ink = Color(0xFF2C2C2C)
private val Muted = Color(0xFF606060)
private val Accent = Color(0xFFFC4B08)
private val Peach = Color(0xFFFFA360)
private val HomeContentWidth = 960.dp

internal enum class DiscoveryOrder(val label: StringResource) {
    TopRated(Res.string.places_top_rated),
    Name(Res.string.places_name_order),
    SavedFirst(Res.string.places_saved_first),
}

@Composable
fun HomeScreen(
    places: List<Place>,
    travelerName: String?,
    savedIds: Set<String>,
    onPlaceSelected: (String) -> Unit,
    onRecommendations: () -> Unit,
    onSavedPlaces: () -> Unit,
    onTrips: () -> Unit,
    onProfile: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var order by rememberSaveable { mutableStateOf(DiscoveryOrder.TopRated) }
    var showAll by rememberSaveable { mutableStateOf(false) }
    var showSort by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val ink = if (dark) colors.onBackground else Ink
    val muted = if (dark) colors.onSurfaceVariant else Muted
    val searchTerm = query.trim()
    val headings = FontFamily(
        Font(Res.font.montserrat_bold, FontWeight.Bold),
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
    )
    val orderedPlaces = when (order) {
        DiscoveryOrder.TopRated -> places.sortedByDescending { it.rating.toDoubleOrNull() }
        DiscoveryOrder.Name -> places.sortedBy { it.name.lowercase() }
        DiscoveryOrder.SavedFirst -> places.sortedByDescending { it.id in savedIds }
    }
    val visiblePlaces = orderedPlaces.filter { place ->
        place.name.contains(searchTerm, ignoreCase = true) ||
            place.region.contains(searchTerm, ignoreCase = true) ||
            place.location.contains(searchTerm, ignoreCase = true)
    }

    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds().background(colors.background)) {
        val wide = maxWidth >= 600.dp
        val contentWidth = maxWidth.coerceAtMost(HomeContentWidth)
        val carouselInset = if (wide) 24.dp else 28.dp
        val carouselGap = if (wide) 20.dp else 32.dp
        val cardWidth = if (wide) {
            (contentWidth - carouselInset * 2 - carouselGap) / 2
        } else {
            (maxWidth * 0.60f).coerceIn(172.dp, 256.dp)
        }
        val cardHeight = (maxHeight - 405.dp).coerceIn(230.dp, 340.dp)
        HomeDecoration(Modifier.align(Alignment.Center).widthIn(max = HomeContentWidth).fillMaxSize())
        Column(Modifier.align(Alignment.Center).widthIn(max = HomeContentWidth).fillMaxSize()) {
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
                            text = if (travelerName.isNullOrBlank()) {
                                stringResource(Res.string.places_greeting_guest)
                            } else {
                                stringResource(Res.string.places_greeting, travelerName)
                            },
                            color = ink, fontSize = 26.sp, lineHeight = 32.sp,
                            fontFamily = headings, fontWeight = FontWeight.Bold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            stringResource(Res.string.places_explore),
                            color = muted,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Image(
                        painter = painterResource(
                            if (travelerName.isNullOrBlank()) Res.drawable.home_avatar else Res.drawable.companion_rohan,
                        ),
                        contentDescription = stringResource(Res.string.profile_title),
                        modifier = Modifier.size(50.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onProfile),
                        contentScale = ContentScale.Crop,
                    )
                }

                SearchPlaces(
                    query = query,
                    onQueryChange = { query = it },
                    onSort = { showSort = true },
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
                )
                FlowRow(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
                        Text(
                            stringResource(Res.string.places_popular),
                            modifier = Modifier.semantics { heading() },
                            color = ink,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = headings,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    TextButton(
                        onClick = onRecommendations,
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        Image(
                            painterResource(Res.drawable.icon_small_star), contentDescription = null,
                            modifier = Modifier.size(13.dp), colorFilter = ColorFilter.tint(colors.primary),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            stringResource(Res.string.recommend_for_you),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    TextButton(
                        onClick = { showAll = !showAll },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        Text(
                            stringResource(if (showAll) Res.string.places_carousel else Res.string.places_view_all),
                            color = muted,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                        .padding(horizontal = if (wide) 24.dp else 13.dp).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DiscoveryOrder.entries.forEach { option ->
                        OrderChip(
                            text = stringResource(option.label),
                            selected = order == option,
                            onSelect = { order = option },
                            modifier = Modifier.fillMaxHeight().weight(
                                when (option) {
                                    DiscoveryOrder.TopRated -> 1.2f
                                    DiscoveryOrder.Name -> 0.7f
                                    DiscoveryOrder.SavedFirst -> 1.4f
                                },
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(32.dp))

                when {
                    visiblePlaces.isEmpty() -> {
                        EmptyDiscoveryResults(
                            isSearching = searchTerm.isNotEmpty(),
                            onClearSearch = { query = "" },
                        )
                    }
                    showAll -> {
                        val columns = if (wide) 2 else 1
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            visiblePlaces.chunked(columns).forEach { placesInRow ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                                ) {
                                    placesInRow.forEach { place ->
                                        PlacePreview(
                                            place = place,
                                            onClick = { onPlaceSelected(place.id) },
                                            modifier = Modifier.weight(1f).height(cardHeight.coerceAtMost(235.dp)),
                                        )
                                    }
                                    if (placesInRow.size < columns) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    else -> {
                        key(order, searchTerm) {
                            LazyRow(
                                contentPadding = PaddingValues(start = carouselInset, top = 4.dp, end = carouselInset, bottom = 15.dp),
                                horizontalArrangement = Arrangement.spacedBy(carouselGap),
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
                }
                Spacer(Modifier.height(16.dp))
            }

            HomeNavigation(
                onHome = {
                    query = ""
                    order = DiscoveryOrder.TopRated
                    showAll = false
                },
                onTrips = onTrips,
                onSavedPlaces = onSavedPlaces,
                onProfile = onProfile,
            )
        }
    }

    if (showSort) {
        OrbitSortSheet(
            order = order,
            onSelect = { order = it },
            onDismiss = { showSort = false },
        )
    }
}

@Composable
private fun HomeDecoration(modifier: Modifier) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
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
            val faintPeach = Peach.copy(alpha = if (dark) 0.12f else 0.22f)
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
    onSort: () -> Unit,
    modifier: Modifier,
) {
    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val ink = if (dark) colors.onSurface else Ink
    val muted = if (dark) colors.onSurfaceVariant else Muted
    val border = if (dark) colors.outlineVariant else Color(0xFFCEC9C7)
    val searchDescription = stringResource(Res.string.places_search_description)
    val sortDescription = stringResource(Res.string.places_filter)
    val searchStyle = MaterialTheme.typography.bodyLarge
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier.fillMaxWidth().heightIn(min = 61.dp)
            .background(if (dark) colors.surfaceContainer else Color.Transparent, shape)
            .border(1.dp, border, shape)
            .padding(start = 25.dp, end = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = searchStyle.copy(color = ink, fontWeight = FontWeight.Medium),
            cursorBrush = SolidColor(if (dark) colors.primary else Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.weight(1f).padding(vertical = 16.dp).semantics { contentDescription = searchDescription },
            decorationBox = { field ->
                Box(Modifier.fillMaxWidth()) {
                    if (query.isEmpty()) {
                        Text(stringResource(Res.string.places_search_hint), color = muted, style = searchStyle)
                    }
                    field()
                }
            },
        )
        Box(Modifier.width(1.dp).height(32.dp).background(border))
        Box(
            Modifier.size(59.dp, 48.dp).clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) {
                    focusManager.clearFocus()
                    onSort()
                }
                .semantics { contentDescription = sortDescription },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.icon_filter), null, Modifier.size(30.dp),
                colorFilter = if (dark) ColorFilter.tint(muted) else null,
            )
        }
    }
}

@Composable
private fun EmptyDiscoveryResults(isSearching: Boolean, onClearSearch: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(56.dp).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(24.dp)) {
                val lens = Offset(size.width * 0.42f, size.height * 0.42f)
                drawCircle(colors.onPrimaryContainer, size.minDimension * 0.26f, lens, style = Stroke(1.8.dp.toPx()))
                drawLine(
                    colors.onPrimaryContainer,
                    Offset(size.width * 0.61f, size.height * 0.61f),
                    Offset(size.width * 0.83f, size.height * 0.83f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Text(
            stringResource(if (isSearching) Res.string.places_no_results else Res.string.places_empty_catalog),
            modifier = Modifier.semantics { heading() },
            color = colors.onSurface,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(Res.font.montserrat_semibold, FontWeight.SemiBold)),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        if (isSearching) {
            val focusManager = LocalFocusManager.current
            val shape = RoundedCornerShape(14.dp)
            Box(
                Modifier.heightIn(min = 48.dp).clip(shape)
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant, shape)
                    .clickable(role = Role.Button) {
                        focusManager.clearFocus()
                        onClearSearch()
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(Res.string.places_clear_search),
                    color = colors.primary,
                    fontFamily = FontFamily(Font(Res.font.inter_semibold, FontWeight.SemiBold)),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun OrderChip(text: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(17.dp)
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val gradient = when {
        dark && selected -> listOf(Color(0xFFFF7741), Color(0xFFFFAA71))
        dark -> listOf(colors.surfaceContainerHigh, colors.surfaceContainer)
        selected -> listOf(Accent, Peach)
        else -> listOf(Color(0xFFF3EAE6), Color(0xFFFFF2ED))
    }
    val textColor = when {
        selected -> Color(0xFF351407)
        dark -> colors.onSurfaceVariant
        else -> Muted
    }
    Box(
        modifier.heightIn(min = 48.dp).shadow(if (selected) 4.dp else 0.dp, shape)
            .clip(shape).background(Brush.verticalGradient(gradient)).selectable(selected, role = Role.Tab, onClick = onSelect)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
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
        HomeTab(stringResource(Res.string.places_nav_home), Res.drawable.icon_home, true, onHome, Modifier.weight(1f))
        HomeTab(stringResource(Res.string.places_nav_trips), Res.drawable.icon_schedule, false, onTrips, Modifier.weight(1f))
        HomeTab(stringResource(Res.string.places_nav_saved), Res.drawable.icon_heart, false, onSavedPlaces, Modifier.weight(1f))
        HomeTab(stringResource(Res.string.profile_title), Res.drawable.icon_profile, false, onProfile, Modifier.weight(1f))
    }
}

@Composable
internal fun HomeTab(
    label: String,
    icon: DrawableResource,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val tint = when {
        dark && active -> colors.primary
        dark -> colors.onSurfaceVariant
        active -> Ink
        else -> Color(0xFF858585)
    }
    Column(
        modifier.fillMaxHeight().selectable(active, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(icon), null, Modifier.size(24.dp), colorFilter = ColorFilter.tint(tint))
        Spacer(Modifier.height(7.dp))
        Box(Modifier.size(8.dp).background(if (active) Color(0xFFFF4A4A) else Color.Transparent, CircleShape))
    }
}

@Composable
internal fun SettingsGlyph(color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val stroke = 1.8.dp.toPx()
        val gearRadius = size.minDimension * 0.33f
        drawCircle(color, gearRadius, style = Stroke(stroke))
        drawCircle(color, size.minDimension * 0.13f, style = Stroke(stroke))
        repeat(8) { tooth ->
            rotate(tooth * 45f) {
                drawLine(
                    color,
                    Offset(center.x, center.y - gearRadius),
                    Offset(center.x, center.y - size.minDimension * 0.45f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
