package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.journey_free_day
import com.example.travelplanner.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.stringResource

internal data class JourneyTimelineStop(
    val id: String,
    val minuteOfDay: Int,
    val title: String,
    val detail: String? = null,
)

@Composable
internal fun JourneyTimeline(stops: List<JourneyTimelineStop>) {
    val colors = MaterialTheme.colorScheme
    val panelColor = colors.surfaceContainerLow
    Column(
        Modifier.fillMaxWidth().background(panelColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        if (stops.isEmpty()) {
            Text(
                stringResource(Res.string.journey_free_day),
                modifier = Modifier.padding(8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        } else {
            stops.forEachIndexed { index, stop ->
                JourneyTimelineRow(
                    stop = stop,
                    panelColor = panelColor,
                    first = index == 0,
                    last = index == stops.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun JourneyTimelineRow(stop: JourneyTimelineStop, panelColor: Color, first: Boolean, last: Boolean) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val markerColor = if (dark) colors.primary else Color(0xFFF94D13)
    val railColor = colors.outline.copy(alpha = if (dark) 0.65f else 0.55f)
    val titleStyle = MaterialTheme.typography.bodyMedium
    val timeStyle = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
    val titleInset = 12.dp
    val markerCenter = titleInset + with(LocalDensity.current) { titleStyle.lineHeight.toDp() / 2 }
    val timeInset = markerCenter - with(LocalDensity.current) { timeStyle.lineHeight.toDp() / 2 }
    val hour = (stop.minuteOfDay / 60).toString().padStart(2, '0')
    val minute = (stop.minuteOfDay % 60).toString().padStart(2, '0')

    Row(
        Modifier.fillMaxWidth().heightIn(min = if (stop.detail == null) 58.dp else 76.dp).height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            "$hour:$minute",
            modifier = Modifier.widthIn(min = 40.dp).padding(top = timeInset),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.End,
            style = timeStyle,
            maxLines = 1,
        )
        Box(Modifier.width(22.dp).fillMaxHeight()) {
            Canvas(Modifier.matchParentSize()) {
                val center = Offset(size.width / 2f, markerCenter.toPx())
                val lineWidth = 1.35.dp.toPx()
                if (!first) drawLine(railColor, Offset(center.x, 0f), center, strokeWidth = lineWidth)
                if (!last) {
                    drawLine(railColor, center, Offset(center.x, size.height), strokeWidth = lineWidth)
                    if (first) {
                        val leadEnd = (center.y + 29.dp.toPx()).coerceAtMost(size.height)
                        drawLine(markerColor, center, Offset(center.x, leadEnd), strokeWidth = 2.dp.toPx())
                    }
                }
                if (first) {
                    drawCircle(markerColor, radius = 9.dp.toPx(), center = center)
                    drawCircle(panelColor, radius = 3.8.dp.toPx(), center = center)
                    drawCircle(markerColor, radius = 1.5.dp.toPx(), center = center)
                } else {
                    drawCircle(panelColor, radius = 7.5.dp.toPx(), center = center)
                    drawCircle(railColor, radius = 7.5.dp.toPx(), center = center, style = Stroke(lineWidth))
                }
            }
        }
        Column(
            Modifier.weight(1f).padding(top = titleInset, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(stop.title, style = titleStyle, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
            stop.detail?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        JourneyStopBadge(stop.id, Modifier.padding(top = markerCenter - 16.dp))
    }
}

private enum class JourneyStopKind(val lightInk: Color, val darkInk: Color) {
    Water(Color(0xFF296C91), Color(0xFFA0D4EF)),
    Nature(Color(0xFF39724E), Color(0xFFA1D4AA)),
    Viewpoint(Color(0xFF7552A4), Color(0xFFD2BAF6)),
    Landmark(Color(0xFF9D5C28), Color(0xFFFFC491)),
    Schedule(Color(0xFF625B58), Color(0xFFC3BCC2)),
}

private fun journeyStopKind(id: String): JourneyStopKind = when (id.removePrefix("suggestion-")) {
    "mattupetty-dam", "attukal", "kundala" -> JourneyStopKind.Water
    "eravikulam", "rose-garden", "sissu" -> JourneyStopKind.Nature
    "top-station", "pothanmedu", "solang" -> JourneyStopKind.Viewpoint
    "munnar-town", "tea-museum", "manali-town", "hadimba", "vashisht", "atal-tunnel",
    "club-house", "naggar" -> JourneyStopKind.Landmark
    else -> JourneyStopKind.Schedule
}

@Composable
private fun JourneyStopBadge(id: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val kind = journeyStopKind(id)
    val ink = if (dark) kind.darkInk else kind.lightInk
    val badgeColor = if (dark) colors.surfaceContainerHigh else colors.surface
    Box(modifier.size(32.dp).background(badgeColor, CircleShape), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            val outline = Stroke(1.45.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val path = Path()
            when (kind) {
                JourneyStopKind.Water -> {
                    for (wave in listOf(0.42f, 0.65f)) {
                        path.moveTo(w * 0.13f, h * wave)
                        path.cubicTo(w * 0.25f, h * (wave - 0.18f), w * 0.38f, h * (wave - 0.18f), w * 0.50f, h * wave)
                        path.cubicTo(w * 0.62f, h * (wave + 0.18f), w * 0.75f, h * (wave + 0.18f), w * 0.87f, h * wave)
                    }
                }
                JourneyStopKind.Nature -> {
                    path.moveTo(w * 0.50f, h * 0.12f)
                    path.lineTo(w * 0.19f, h * 0.72f)
                    path.lineTo(w * 0.81f, h * 0.72f)
                    path.close()
                    path.moveTo(w * 0.50f, h * 0.72f)
                    path.lineTo(w * 0.50f, h * 0.90f)
                }
                JourneyStopKind.Viewpoint -> {
                    path.moveTo(w * 0.10f, h * 0.78f)
                    path.lineTo(w * 0.39f, h * 0.32f)
                    path.lineTo(w * 0.56f, h * 0.60f)
                    path.lineTo(w * 0.69f, h * 0.43f)
                    path.lineTo(w * 0.90f, h * 0.78f)
                    path.close()
                    drawCircle(ink, radius = w * 0.07f, center = Offset(w * 0.73f, h * 0.22f))
                }
                JourneyStopKind.Landmark -> {
                    path.moveTo(w * 0.14f, h * 0.38f)
                    path.lineTo(w * 0.50f, h * 0.15f)
                    path.lineTo(w * 0.86f, h * 0.38f)
                    path.close()
                    path.moveTo(w * 0.24f, h * 0.40f)
                    path.lineTo(w * 0.24f, h * 0.80f)
                    path.moveTo(w * 0.50f, h * 0.40f)
                    path.lineTo(w * 0.50f, h * 0.80f)
                    path.moveTo(w * 0.76f, h * 0.40f)
                    path.lineTo(w * 0.76f, h * 0.80f)
                    path.moveTo(w * 0.14f, h * 0.80f)
                    path.lineTo(w * 0.86f, h * 0.80f)
                }
                JourneyStopKind.Schedule -> {
                    drawRoundRect(
                        ink,
                        topLeft = Offset(w * 0.16f, h * 0.24f),
                        size = Size(w * 0.68f, h * 0.60f),
                        cornerRadius = CornerRadius(w * 0.07f),
                        style = outline,
                    )
                    path.moveTo(w * 0.16f, h * 0.45f)
                    path.lineTo(w * 0.84f, h * 0.45f)
                    path.moveTo(w * 0.34f, h * 0.15f)
                    path.lineTo(w * 0.34f, h * 0.30f)
                    path.moveTo(w * 0.66f, h * 0.15f)
                    path.lineTo(w * 0.66f, h * 0.30f)
                }
            }
            drawPath(path, ink, style = outline)
        }
    }
}
