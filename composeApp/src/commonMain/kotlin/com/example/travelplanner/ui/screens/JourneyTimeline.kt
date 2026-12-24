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
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.journey_free_day
import com.example.travelplanner.resources.journey_timeline_current
import com.example.travelplanner.resources.journey_timeline_passed
import com.example.travelplanner.resources.journey_timeline_upcoming
import com.example.travelplanner.ui.theme.LocalDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@Composable
internal fun rememberJourneyLocalTime(timeZone: TimeZone): State<LocalDateTime> = key(timeZone) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val initialTime = remember { Clock.System.now().toLocalDateTime(timeZone) }
    produceState(initialTime, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                val now = Clock.System.now()
                value = now.toLocalDateTime(timeZone)
                delay(1_000L - now.toEpochMilliseconds().mod(1_000L))
            }
        }
    }
}

@Composable
internal fun JourneyTimeline(
    stops: List<JourneyTimelineStop>,
    date: LocalDate? = null,
    localTime: State<LocalDateTime>? = null,
) {
    val colors = MaterialTheme.colorScheme
    val panelColor = colors.surfaceContainerLow
    val panel = Modifier.fillMaxWidth().background(panelColor, RoundedCornerShape(20.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp)
    if (stops.isEmpty()) {
        Text(
            stringResource(Res.string.journey_free_day),
            modifier = panel.padding(8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        return
    }

    val orderedStops = remember(stops) { stops.sortedBy(JourneyTimelineStop::minuteOfDay) }
    val progress = remember(orderedStops, date, localTime) {
        derivedStateOf(structuralEqualityPolicy()) {
            journeyTimelineProgress(orderedStops, date, localTime?.value)
        }
    }
    val markers by remember(orderedStops, progress) {
        derivedStateOf(structuralEqualityPolicy()) {
            orderedStops.map(progress.value::markerFor)
        }
    }
    val dark = LocalDarkTheme.current
    val markerColor = if (dark) colors.primary else Color(0xFFF94D13)
    val railColor = colors.outline.copy(alpha = if (dark) 0.65f else 0.55f)
    var railOrigin by remember { mutableStateOf(Offset.Zero) }
    val markerCenters = remember(orderedStops) { mutableStateMapOf<Int, Offset>() }
    Column(
        panel.onGloballyPositioned { railOrigin = it.positionInRoot() }.drawBehind {
            val railPosition = progress.value.railPosition
            for (index in 0 until orderedStops.lastIndex) {
                val from = markerCenters[index]?.minus(railOrigin) ?: continue
                val to = markerCenters[index + 1]?.minus(railOrigin) ?: continue
                drawLine(railColor, from, to, strokeWidth = 1.35.dp.toPx())
                val fraction = (railPosition - index).coerceIn(0f, 1f)
                if (fraction > 0f) {
                    drawLine(markerColor, from, lerp(from, to, fraction), strokeWidth = 2.dp.toPx())
                }
            }
        },
    ) {
        orderedStops.forEachIndexed { index, stop ->
            key(stop.id) {
                JourneyTimelineRow(
                    stop = stop,
                    panelColor = panelColor,
                    marker = markers[index],
                    markerColor = markerColor,
                    railColor = railColor,
                    showStatus = date != null && localTime != null,
                    onMarkerPositioned = { markerCenters[index] = it },
                )
            }
        }
    }
}

@Composable
private fun JourneyTimelineRow(
    stop: JourneyTimelineStop,
    panelColor: Color,
    marker: JourneyMarker,
    markerColor: Color,
    railColor: Color,
    showStatus: Boolean,
    onMarkerPositioned: (Offset) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val titleStyle = MaterialTheme.typography.bodyMedium
    val timeStyle = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
    val titleInset = 12.dp
    val density = LocalDensity.current
    val markerCenter = titleInset + with(density) { titleStyle.lineHeight.toDp() / 2 }
    val timeInset = markerCenter - with(density) { timeStyle.lineHeight.toDp() / 2 }
    val markerCenterPx = with(density) { markerCenter.toPx() }
    val hour = (stop.minuteOfDay / 60).toString().padStart(2, '0')
    val minute = (stop.minuteOfDay % 60).toString().padStart(2, '0')
    val status = if (showStatus) {
        stringResource(
            when (marker) {
                JourneyMarker.Upcoming -> Res.string.journey_timeline_upcoming
                JourneyMarker.Current -> Res.string.journey_timeline_current
                JourneyMarker.Passed -> Res.string.journey_timeline_passed
            },
        )
    } else {
        null
    }
    val statusSemantics = if (status == null) Modifier else Modifier.semantics(mergeDescendants = true) {
        stateDescription = status
    }

    Row(
        Modifier.fillMaxWidth().heightIn(min = if (stop.detail == null) 58.dp else 76.dp)
            .height(IntrinsicSize.Min).then(statusSemantics),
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
            Canvas(
                Modifier.matchParentSize().onGloballyPositioned {
                    onMarkerPositioned(it.positionInRoot() + Offset(it.size.width / 2f, markerCenterPx))
                },
            ) {
                val center = Offset(size.width / 2f, markerCenterPx)
                when (marker) {
                    JourneyMarker.Current -> {
                        drawCircle(markerColor, radius = 9.dp.toPx(), center = center)
                        drawCircle(panelColor, radius = 3.8.dp.toPx(), center = center)
                        drawCircle(markerColor, radius = 1.5.dp.toPx(), center = center)
                    }
                    JourneyMarker.Passed -> {
                        drawCircle(panelColor, radius = 7.5.dp.toPx(), center = center)
                        drawCircle(markerColor, radius = 7.5.dp.toPx(), center = center, style = Stroke(1.5.dp.toPx()))
                        drawCircle(markerColor, radius = 2.5.dp.toPx(), center = center)
                    }
                    JourneyMarker.Upcoming -> {
                        drawCircle(panelColor, radius = 7.5.dp.toPx(), center = center)
                        drawCircle(railColor, radius = 7.5.dp.toPx(), center = center, style = Stroke(1.35.dp.toPx()))
                    }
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
    "xuan-huong", "tuyen-lam", "datanla", "an-bang", "cam-thanh", "cham-islands", "sao-beach", "tranh-stream",
    "mattupetty-dam", "attukal", "kundala" -> JourneyStopKind.Water
    "cau-dat", "love-valley", "tra-que", "pepper-garden", "national-park",
    "eravikulam", "rose-garden", "sissu" -> JourneyStopKind.Nature
    "langbiang", "hon-thom", "ganh-dau",
    "top-station", "pothanmedu", "solang" -> JourneyStopKind.Viewpoint
    "lam-vien", "da-lat-station", "da-lat-market", "linh-phuoc", "crazy-house", "truc-lam",
    "ancient-town", "japanese-bridge", "phuc-kien", "lantern-market", "my-son", "thanh-ha", "tan-ky",
    "prison", "dinh-cau", "phu-quoc-market", "ham-ninh", "ho-quoc",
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
