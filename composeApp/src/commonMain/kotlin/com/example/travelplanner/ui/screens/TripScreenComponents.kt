package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.Place
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.guide_plane
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.trip_back
import com.example.travelplanner.resources.trip_date_full
import com.example.travelplanner.resources.trip_date_range
import com.example.travelplanner.resources.trip_date_short
import com.example.travelplanner.resources.trip_month_names
import com.example.travelplanner.resources.trip_short_month_names
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun tripAccent(): Color = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
    Color(0xFFFFAE7F)
} else {
    Color(0xFFBC4015)
}

@Composable
internal fun tripOnAccent(): Color = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
    Color(0xFF381606)
} else {
    Color.White
}

@Composable
internal fun TripTopBar(title: String, onBack: () -> Unit, backEnabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().heightIn(min = 58.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 54.dp, vertical = 8.dp)
                .semantics { heading() },
        )
        OrbitBackButton(onBack, Modifier.align(Alignment.CenterStart), enabled = backEnabled)
    }
}

@Composable
internal fun OrbitBackButton(onBack: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val backLabel = stringResource(Res.string.trip_back)
    Box(
        modifier.size(48.dp).clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onBack)
            .semantics { contentDescription = backLabel },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(38.dp).background(colors.surface, CircleShape)
                .border(1.dp, colors.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.icon_back),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                colorFilter = ColorFilter.tint(colors.onSurface),
            )
        }
    }
}

@Composable
internal fun TripPlaceBanner(
    destination: TripDestination,
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    if (destination.place != null) {
        TripPlaceBanner(destination.place, name, subtitle, modifier, compact)
    } else {
        PersonalTripBanner(name, subtitle, modifier, compact)
    }
}

@Composable
internal fun PersonalTripBanner(
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showArrow: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val accent = tripAccent()
    val inset = if (compact) 12.dp else 16.dp
    Box(
        modifier.clip(RoundedCornerShape(if (compact) 10.dp else 20.dp)).background(
            Brush.horizontalGradient(listOf(colors.surfaceContainerLow, colors.primaryContainer)),
        ),
        contentAlignment = Alignment.BottomStart,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val focus = Offset(size.width * 0.83f, -6.dp.toPx())
            val radius = size.width * 0.28f
            drawCircle(accent.copy(alpha = 0.08f), radius, focus)
            drawCircle(accent.copy(alpha = 0.22f), radius + 14.dp.toPx(), focus, style = Stroke(1.dp.toPx()))
            if (!compact) {
                val origin = Offset(inset.toPx() + 6.dp.toPx(), 34.dp.toPx())
                val route = Path().apply {
                    moveTo(origin.x, origin.y)
                    cubicTo(size.width * 0.26f, -12.dp.toPx(), size.width * 0.34f, 73.dp.toPx(),
                        size.width * 0.5f - 20.dp.toPx(), 34.dp.toPx())
                }
                drawPath(
                    route, accent.copy(alpha = 0.65f),
                    style = Stroke(
                        width = 1.4.dp.toPx(), cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 5.dp.toPx())),
                    ),
                )
                drawCircle(accent, 5.dp.toPx(), origin)
                drawCircle(colors.surface, 2.dp.toPx(), origin)
            }
        }
        Image(
            painterResource(Res.drawable.guide_plane),
            contentDescription = null,
            modifier = if (compact) {
                Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(30.dp)
            } else {
                Modifier.align(Alignment.TopCenter).padding(top = 15.dp).size(34.dp)
            },
            colorFilter = ColorFilter.tint(accent),
        )
        Column(
            Modifier.fillMaxWidth().padding(
                start = inset, end = if (compact || showArrow) 62.dp else inset,
                top = if (compact) 12.dp else 62.dp, bottom = inset,
            ),
        ) {
            Text(name, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
            Text(
                subtitle,
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        if (showArrow) {
            Box(
                Modifier.align(Alignment.BottomEnd).padding(inset).size(36.dp).background(colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(Res.drawable.icon_back),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp).rotate(180f),
                    colorFilter = ColorFilter.tint(accent),
                )
            }
        }
    }
}

@Composable
internal fun TripPlaceBanner(
    place: Place?,
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    val imageBackground = place != null
    Box(
        modifier.clip(RoundedCornerShape(if (compact) 5.dp else 20.dp)).background(colorScheme.surfaceVariant),
        contentAlignment = Alignment.BottomStart,
    ) {
        if (place != null) {
            Image(
                painterResource(place.cardImage),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(listOf(Color(0x30801208), Color(0xD4160D10))),
                ),
            )
        }
        val supportingText: @Composable () -> Unit = {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (imageBackground) Color(0xFFFFE1D2) else colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(
            Modifier.fillMaxWidth().padding(
                horizontal = if (compact) 12.dp else 16.dp,
                vertical = if (compact) 10.dp else 12.dp,
            ),
        ) {
            if (compact) supportingText()
            Text(
                name,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                fontWeight = if (compact) FontWeight.SemiBold else FontWeight.Bold,
                color = if (imageBackground) Color.White else colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!compact) supportingText()
        }
    }
}

@Composable
internal fun TripPrimaryButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    planningStep: Boolean = false,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val gradient = if (enabled) listOf(Color(0xFFFC4B08), Color(0xFFFFA360))
        else listOf(colors.surfaceVariant, colors.surfaceVariant)
    val ink = if (enabled) Color(0xFF2A1005) else colors.onSurfaceVariant
    val shape = RoundedCornerShape(if (compact || planningStep) 10.dp else 16.dp)
    val minimumHeight = when {
        compact -> 48.dp
        planningStep -> 54.dp
        else -> 52.dp
    }
    val brush = Brush.horizontalGradient(gradient)
    val control = modifier.fillMaxWidth().heightIn(min = minimumHeight).clip(shape)
    val surface = if (compact) {
        control.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 3.dp).clip(shape).background(brush)
    } else {
        control.background(brush).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    }
    Box(
        surface.padding(
            horizontal = if (compact) CompactTripActionHorizontalPadding else 14.dp,
            vertical = if (compact) 7.dp else 12.dp,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = if (compact) compactTripActionTextStyle() else MaterialTheme.typography.titleSmall,
            fontWeight = if (compact) FontWeight.SemiBold else FontWeight.Bold,
            color = ink,
            textAlign = TextAlign.Center,
        )
    }
}

internal val CompactTripActionHorizontalPadding = 12.dp

@Composable
internal fun compactTripActionTextStyle() = MaterialTheme.typography.labelLarge.copy(
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.SemiBold,
)

@Composable
internal fun tripDateLabel(date: LocalDate, short: Boolean = false): String {
    val months = stringArrayResource(if (short) Res.array.trip_short_month_names else Res.array.trip_month_names)
    val month = months[date.month.ordinal]
    return if (short) {
        stringResource(Res.string.trip_date_short, month, date.day)
    } else {
        stringResource(Res.string.trip_date_full, month, date.day, date.year)
    }
}

@Composable
internal fun tripDateRange(startEpochDay: Long, endEpochDay: Long): String {
    val start = LocalDate.fromEpochDays(startEpochDay)
    if (startEpochDay == endEpochDay) return tripDateLabel(start)
    val end = LocalDate.fromEpochDays(endEpochDay)
    return stringResource(Res.string.trip_date_range, tripDateLabel(start), tripDateLabel(end))
}
