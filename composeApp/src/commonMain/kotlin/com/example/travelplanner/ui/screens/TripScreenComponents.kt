package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.travelplanner.ui.theme.OrbitControls
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun tripAccent(): Color = MaterialTheme.colorScheme.primary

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
        modifier.size(OrbitControls.touchSize).clip(CircleShape)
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
    val shape = if (compact || planningStep) OrbitControls.compactShape else OrbitControls.shape
    Box(
        modifier.fillMaxWidth().heightIn(min = if (planningStep) 54.dp else OrbitControls.touchSize)
            .clip(shape)
            .then(if (enabled) Modifier.background(OrbitControls.gradient) else Modifier.background(colors.surfaceContainerHigh))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(
                horizontal = if (compact) CompactTripActionHorizontalPadding else 14.dp,
                vertical = if (compact) 7.dp else 12.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = if (compact) compactTripActionTextStyle() else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) OrbitControls.onGradient else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun OrbitOutlinedButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = OrbitControls.touchSize),
        shape = OrbitControls.compactShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surfaceContainerLow,
            contentColor = colors.onSurface,
        ),
        border = BorderStroke(1.dp, if (enabled) colors.outline else colors.outlineVariant),
        contentPadding = PaddingValues(horizontal = CompactTripActionHorizontalPadding, vertical = 7.dp),
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
            style = compactTripActionTextStyle(),
            textAlign = if (trailing != null) TextAlign.Start else TextAlign.Center,
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
internal fun OrbitChoice(
    label: String,
    selected: Boolean,
    role: Role,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = OrbitControls.touchSize)
            .shadow(if (selected) 3.dp else 0.dp, OrbitControls.shape)
            .clip(OrbitControls.shape)
            .then(if (selected) Modifier.background(OrbitControls.gradient) else Modifier.background(colors.surfaceContainerHigh))
            .selectable(selected, role = role, onClick = onSelect)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) OrbitControls.onGradient else colors.onSurface,
            style = compactTripActionTextStyle(),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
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
