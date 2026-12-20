package com.example.travelplanner.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.example.travelplanner.resources.Res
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
