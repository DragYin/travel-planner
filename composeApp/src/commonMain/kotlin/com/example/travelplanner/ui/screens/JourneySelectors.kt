package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.planning.JourneyTemplate
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.trip_day_number
import com.example.travelplanner.ui.theme.OrbitControls
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun JourneyThemes(
    templates: List<JourneyTemplate>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        templates.forEach { template ->
            val selected = template.id == selectedId
            val ink = if (selected) OrbitControls.onGradient else colors.onSurfaceVariant
            Box(
                modifier = Modifier.widthIn(min = OrbitControls.touchSize).heightIn(min = OrbitControls.touchSize)
                    .clip(OrbitControls.compactShape)
                    .selectable(selected, role = Role.RadioButton, onClick = { onSelect(template.id) }),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.clip(OrbitControls.compactShape)
                        .then(
                            if (selected) Modifier.background(OrbitControls.gradient)
                            else Modifier.border(1.dp, colors.outline, OrbitControls.compactShape),
                        )
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JourneyThemeGlyph(template.id, ink)
                    Text(
                        stringResource(template.label),
                        style = compactTripActionTextStyle(),
                        color = ink,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
internal fun JourneyDayTabs(
    dayCount: Int,
    selectedDay: Int,
    startEpochDay: Long?,
    onSelect: (Int) -> Unit,
) {
    if (dayCount < 1) return
    val colors = MaterialTheme.colorScheme
    val gap = 8.dp
    val visibleCount = dayCount.coerceAtMost(3)
    val firstVisibleDay = (selectedDay.coerceIn(0, dayCount - 1) - visibleCount + 1).coerceAtLeast(0)
    val dayListState = rememberLazyListState(initialFirstVisibleItemIndex = firstVisibleDay)
    LaunchedEffect(selectedDay) {
        val visibleDays = dayListState.layoutInfo.visibleItemsInfo
        if (visibleDays.isNotEmpty() && visibleDays.none { it.index == selectedDay }) {
            dayListState.scrollToItem(firstVisibleDay)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val minimumTabWidth = ((maxWidth - gap * (visibleCount - 1)) / visibleCount).coerceAtLeast(48.dp)
        HorizontalDivider(
            modifier = Modifier.align(Alignment.BottomCenter),
            color = colors.outlineVariant,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            state = dayListState,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            items(dayCount) { day ->
                val selected = day == selectedDay
                OrbitDateTab(
                    label = stringResource(Res.string.trip_day_number, day + 1),
                    detail = startEpochDay?.let { tripDateLabel(LocalDate.fromEpochDays(it + day), short = true) },
                    selected = selected,
                    onSelect = { onSelect(day) },
                    modifier = Modifier.widthIn(min = minimumTabWidth),
                )
            }
        }
    }
}

@Composable
internal fun OrbitDateTab(
    label: String,
    detail: String? = null,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val accent = tripAccent()
    Box(
        modifier.heightIn(min = OrbitControls.touchSize)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .selectable(selected, role = Role.Tab, onClick = onSelect),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
        if (selected) {
            Box(
                Modifier.align(Alignment.BottomCenter).width(26.dp).height(3.dp)
                    .clip(CircleShape).background(accent),
            )
        }
    }
}

@Composable
private fun JourneyThemeGlyph(id: String, color: Color) {
    Canvas(Modifier.size(15.dp)) {
        scale(size.width / 20f, size.height / 20f, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (id) {
                "hill" -> {
                    val ridge = Path().apply {
                        moveTo(1.5f, 15.5f)
                        lineTo(7.1f, 5f)
                        lineTo(11.4f, 12.2f)
                        moveTo(10.6f, 10.8f)
                        lineTo(14.2f, 6.8f)
                        lineTo(18.4f, 15.5f)
                        moveTo(1.5f, 15.5f)
                        lineTo(18.4f, 15.5f)
                    }
                    drawPath(ridge, color, style = stroke)
                }
                "forest" -> {
                    val pine = Path().apply {
                        moveTo(10f, 2.5f)
                        lineTo(5.7f, 8.3f)
                        lineTo(7.2f, 8.3f)
                        lineTo(3.8f, 13.8f)
                        lineTo(16.2f, 13.8f)
                        lineTo(12.8f, 8.3f)
                        lineTo(14.3f, 8.3f)
                        close()
                        moveTo(10f, 13.8f)
                        lineTo(10f, 17.4f)
                    }
                    drawPath(pine, color, style = stroke)
                }
                "heritage" -> {
                    val roof = Path().apply {
                        moveTo(2f, 8.6f)
                        quadraticTo(6.5f, 7.6f, 10f, 3f)
                        quadraticTo(13.5f, 7.6f, 18f, 8.6f)
                        close()
                        for (column in listOf(5f, 10f, 15f)) {
                            moveTo(column, 8.6f)
                            lineTo(column, 16.5f)
                        }
                        moveTo(3f, 16.5f)
                        lineTo(17f, 16.5f)
                    }
                    drawPath(roof, color, style = stroke)
                }
                "sea" -> {
                    val waves = Path().apply {
                        for (y in listOf(6f, 10.5f, 15f)) {
                            moveTo(2f, y)
                            cubicTo(4.7f, y - 3f, 7.3f, y - 3f, 10f, y)
                            cubicTo(12.7f, y + 3f, 15.3f, y + 3f, 18f, y)
                        }
                    }
                    drawPath(waves, color, style = stroke)
                }
                "snow" -> {
                    val spoke = Path().apply {
                        moveTo(10f, 2.5f)
                        lineTo(10f, 17.5f)
                        moveTo(7.6f, 4.3f)
                        lineTo(10f, 6.6f)
                        lineTo(12.4f, 4.3f)
                        moveTo(7.6f, 15.7f)
                        lineTo(10f, 13.4f)
                        lineTo(12.4f, 15.7f)
                    }
                    repeat(3) { axis ->
                        rotate(axis * 60f, pivot = Offset(10f, 10f)) {
                            drawPath(spoke, color, style = stroke)
                        }
                    }
                }
            }
        }
    }
}
