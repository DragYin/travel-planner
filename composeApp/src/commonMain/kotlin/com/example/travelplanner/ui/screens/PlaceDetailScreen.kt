package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.planning.PlaceFeedback
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.detail_back_background
import com.example.travelplanner.resources.detail_bookmark_background
import com.example.travelplanner.resources.detail_location
import com.example.travelplanner.resources.guide_title
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_bookmark
import com.example.travelplanner.resources.icon_clock
import com.example.travelplanner.resources.icon_rating
import com.example.travelplanner.resources.icon_schedule
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.inter_semibold
import com.example.travelplanner.resources.places_back
import com.example.travelplanner.resources.places_details
import com.example.travelplanner.resources.places_duration
import com.example.travelplanner.resources.places_duration_hours
import com.example.travelplanner.resources.places_overview
import com.example.travelplanner.resources.places_plan
import com.example.travelplanner.resources.places_price
import com.example.travelplanner.resources.places_rating
import com.example.travelplanner.resources.places_remove_saved
import com.example.travelplanner.resources.places_save
import com.example.travelplanner.resources.places_view_other
import com.example.travelplanner.resources.recommend_mark_visited
import com.example.travelplanner.resources.recommend_restore
import com.example.travelplanner.resources.recommend_skip
import com.example.travelplanner.resources.recommend_undo_visited
import com.example.travelplanner.resources.weather_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val DetailInk = Color(0xFF1B1B1B)
private val DetailMuted = Color(0xFF626262)

@Composable
fun PlaceDetailScreen(
    place: Place,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    onEnterPlan: () -> Unit,
    onGuide: () -> Unit,
    onWeather: () -> Unit,
    onViewOther: () -> Unit,
    feedback: PlaceFeedback?,
    onPlaceFeedback: (PlaceFeedback?) -> Unit,
    bookmarkEnabled: Boolean = true,
    feedbackEnabled: Boolean = true,
) {
    var showDetails by rememberSaveable(place.id) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        Modifier.fillMaxSize().background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val largeText = LocalDensity.current.fontScale > 1.2f
        val compact = maxWidth < 360.dp || largeText
        val heroHeight = (maxHeight * 0.55f).coerceIn(if (largeText) 268.dp else 230.dp, 434.dp)
        val paneThreshold = if (largeText) 900.dp else 760.dp
        if (maxWidth >= paneThreshold && maxHeight >= 440.dp) {
            val wideHeroHeight = (maxHeight - 48.dp).coerceAtMost(460.dp)
            Row(
                Modifier.widthIn(max = 1080.dp).fillMaxSize().verticalScroll(scrollState)
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                DestinationHero(
                    place, isSaved, bookmarkEnabled, compact, onBack, onToggleSaved,
                    Modifier.weight(1.08f).height(wideHeroHeight),
                )
                Column(Modifier.weight(1f)) {
                    DestinationDetails(place, showDetails, { showDetails = it }, onGuide, onWeather)
                    PlaceFeedbackActions(feedback, feedbackEnabled, onPlaceFeedback)
                    DestinationActions(
                        compact, onEnterPlan, onViewOther, Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }
        } else {
            val isLandscape = maxWidth > maxHeight
            Column(Modifier.widthIn(max = 620.dp).fillMaxSize()) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState)
                        .padding(start = 22.dp, end = 22.dp, top = if (isLandscape) 12.dp else 25.dp),
                ) {
                    DestinationHero(
                        place, isSaved, bookmarkEnabled, compact, onBack, onToggleSaved,
                        Modifier.fillMaxWidth().height(heroHeight),
                    )
                    Spacer(Modifier.height(17.dp))
                    DestinationDetails(place, showDetails, { showDetails = it }, onGuide, onWeather)
                    PlaceFeedbackActions(feedback, feedbackEnabled, onPlaceFeedback)
                }
                DestinationActions(
                    compact, onEnterPlan, onViewOther,
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 15.dp),
                )
            }
        }
    }
}

@Composable
private fun DestinationDetails(
    place: Place,
    showDetails: Boolean,
    onShowDetails: (Boolean) -> Unit,
    onGuide: () -> Unit,
    onWeather: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val tabFont = FontFamily(Font(Res.font.inter_semibold, FontWeight.SemiBold))
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DetailTab(stringResource(Res.string.places_overview), !showDetails, tabFont) { onShowDetails(false) }
        DetailTab(stringResource(Res.string.places_details), showDetails, tabFont) { onShowDetails(true) }
    }
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DestinationFact(
            Res.drawable.icon_clock,
            stringResource(Res.string.places_duration),
            pluralStringResource(Res.plurals.places_duration_hours, place.durationHours, place.durationHours),
        )
        val weatherLabel = stringResource(Res.string.weather_title)
        DestinationFact(Res.drawable.icon_weather, weatherLabel, weatherLabel, onClick = onWeather)
        DestinationFact(Res.drawable.icon_rating, stringResource(Res.string.places_rating), place.rating)
    }
    Text(
        text = stringResource(if (showDetails) place.details else place.overview),
        color = if (dark) colors.onSurfaceVariant else DetailMuted,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 18.dp),
    )
    DetailResourceLink(
        stringResource(Res.string.guide_title), Res.drawable.icon_schedule, onGuide,
        Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
    )
}

@Composable
private fun PlaceFeedbackActions(
    feedback: PlaceFeedback?,
    enabled: Boolean,
    onFeedback: (PlaceFeedback?) -> Unit,
) {
    val visited = feedback == PlaceFeedback.VISITED
    val skipped = feedback == PlaceFeedback.SKIPPED
    FlowRow(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        DetailUtilityAction(
            label = stringResource(if (visited) Res.string.recommend_undo_visited else Res.string.recommend_mark_visited),
            glyph = DetailUtilityGlyph.Check,
            onClick = { onFeedback(if (visited) null else PlaceFeedback.VISITED) },
            enabled = enabled,
            active = visited,
        )
        DetailUtilityAction(
            label = stringResource(if (skipped) Res.string.recommend_restore else Res.string.recommend_skip),
            glyph = DetailUtilityGlyph.Skip,
            onClick = { onFeedback(if (skipped) null else PlaceFeedback.SKIPPED) },
            enabled = enabled,
            active = skipped,
        )
    }
}

@Composable
private fun DestinationActions(compact: Boolean, onEnterPlan: () -> Unit, onViewOther: () -> Unit, modifier: Modifier) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DetailAction(
            stringResource(Res.string.places_plan), primary = true, onClick = onEnterPlan, modifier = Modifier.weight(1f),
        )
        DetailAction(
            stringResource(Res.string.places_view_other), primary = false, onClick = onViewOther, modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DetailResourceLink(
    label: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.heightIn(min = 48.dp).clip(shape).background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(icon), contentDescription = null,
            modifier = Modifier.size(17.dp), colorFilter = ColorFilter.tint(colors.primary),
        )
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = colors.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Image(
            painterResource(Res.drawable.icon_back), contentDescription = null,
            modifier = Modifier.size(13.dp).rotate(180f), colorFilter = ColorFilter.tint(colors.onSurfaceVariant),
        )
    }
}

@Composable
private fun DestinationHero(
    place: Place,
    isSaved: Boolean,
    bookmarkEnabled: Boolean,
    compact: Boolean,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(35.dp)
    val isRohtang = place.id == "rohtang-tunnel"
    val color1 = if (isRohtang) Color(0xFF314258) else Color(0xFF4C5D27)
    val color2 = if (isRohtang) Color(0xFF182D49) else Color(0xFF2C3D11)
    Box(modifier.shadow(5.dp, shape).clip(shape)) {
        Image(
            painter = painterResource(place.coverImage),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                if (isRohtang) {
                    scaleX = 1.97f
                    scaleY = 2f
                    transformOrigin = TransformOrigin(0.245f, 0.10f)
                }
            },
        )
        HeroAction(
            label = stringResource(Res.string.places_back),
            icon = Res.drawable.icon_back,
            background = Res.drawable.detail_back_background,
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        )
        HeroAction(
            label = stringResource(if (isSaved) Res.string.places_remove_saved else Res.string.places_save),
            icon = Res.drawable.icon_bookmark,
            background = Res.drawable.detail_bookmark_background,
            onClick = onToggleSaved,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            tint = if (isSaved) ColorFilter.tint(Color(0xFFFFA360)) else null,
            enabled = bookmarkEnabled,
        )
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = if (compact) 12.dp else 22.dp, vertical = if (compact) 16.dp else 26.dp)
                .background(Brush.linearGradient(listOf(color1, color2)), RoundedCornerShape(16.dp))
                .padding(horizontal = if (compact) 13.dp else 17.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = place.name,
                    color = Color.White,
                    fontSize = if (compact) 20.sp else 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = if (compact) 25.sp else 28.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Image(painterResource(Res.drawable.detail_location), null, Modifier.size(19.dp, 22.dp))
                    Text(
                        place.location,
                        color = Color(0xFFF1F1F1),
                        fontSize = if (compact) 14.sp else 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(Res.string.places_price), color = Color(0xFFDDDDDD), fontSize = 14.sp)
                Text(place.price, color = Color(0xFFEEEEEE), fontSize = if (compact) 18.sp else 20.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HeroAction(
    label: String,
    icon: DrawableResource,
    background: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier,
    tint: ColorFilter? = null,
    enabled: Boolean = true,
) {
    Box(
        modifier.size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(background), null, Modifier.size(44.dp))
        Image(painterResource(icon), null, Modifier.size(if (icon == Res.drawable.icon_back) 13.dp else 24.dp), colorFilter = tint)
    }
}

@Composable
private fun DetailTab(label: String, active: Boolean, font: FontFamily, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val color = when {
        dark && active -> colors.onSurface
        dark -> colors.onSurfaceVariant
        active -> DetailInk
        else -> DetailMuted
    }
    Box(
        Modifier.heightIn(min = 48.dp).selectable(active, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = color,
            fontFamily = font,
            fontSize = if (active) 18.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun DestinationFact(icon: DrawableResource, label: String, value: String, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val action = if (onClick == null) Modifier else Modifier.clip(RoundedCornerShape(10.dp))
        .clickable(role = Role.Button, onClick = onClick).padding(end = 4.dp)
    Row(
        Modifier.heightIn(min = 48.dp).then(action).semantics(mergeDescendants = true) {
            if (label != value) contentDescription = label
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(32.dp).background(
                if (onClick != null) colors.primaryContainer
                else if (dark) colors.surfaceContainerHigh else Color(0xFFEDEDED),
                RoundedCornerShape(7.dp),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(icon), contentDescription = null,
                modifier = Modifier.size(17.dp),
                colorFilter = when {
                    onClick != null -> ColorFilter.tint(colors.onPrimaryContainer)
                    dark -> ColorFilter.tint(colors.onSurfaceVariant)
                    else -> null
                },
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            value,
            color = if (onClick != null) colors.primary else if (dark) colors.onSurfaceVariant else DetailMuted,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (onClick != null) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun DetailAction(label: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = if (primary) RoundedCornerShape(20.dp) else CircleShape
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    val fill = when {
        dark && primary -> colors.primary
        dark -> colors.surfaceContainer
        primary -> DetailInk
        else -> Color.White
    }
    val ink = when {
        dark && primary -> colors.onPrimary
        dark -> colors.onSurface
        primary -> Color.White
        else -> DetailInk
    }
    val outline = when {
        dark && primary -> colors.primary
        dark -> colors.outline
        else -> DetailInk
    }
    Box(
        modifier.heightIn(min = 54.dp).shadow(if (primary) 7.dp else 0.dp, shape).clip(shape)
            .background(fill)
            .border(1.dp, outline, shape).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}
