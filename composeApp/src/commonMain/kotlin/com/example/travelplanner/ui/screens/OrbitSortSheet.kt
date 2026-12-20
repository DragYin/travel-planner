package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.places_close_sort
import com.example.travelplanner.resources.places_sort
import com.example.travelplanner.ui.layout.LocalOrbitWindowHinge
import com.example.travelplanner.ui.layout.OrbitDialog
import com.example.travelplanner.ui.theme.LocalDarkTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OrbitSortSheet(
    order: DiscoveryOrder,
    onSelect: (DiscoveryOrder) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (LocalOrbitWindowHinge.current != null) {
        OrbitDialog(onDismiss, alignment = Alignment.BottomCenter) {
            SortOptions(order, enabled = true, showDragHandle = false, onDismiss = onDismiss) { option ->
                onSelect(option)
                onDismiss()
            }
        }
        return
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }

    fun closeSheet() {
        if (closing) return
        closing = true
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (sheetState.isVisible) closing = false else onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = !closing,
        sheetMaxWidth = 504.dp,
        containerColor = Color.Transparent,
        contentColor = colors.onSurface,
        scrimColor = Color.Black.copy(alpha = 0.48f),
        dragHandle = null,
    ) {
        SortOptions(order, enabled = !closing, showDragHandle = true, onDismiss = ::closeSheet) { option ->
            onSelect(option)
            closeSheet()
        }
    }
}

@Composable
private fun SortOptions(
    order: DiscoveryOrder,
    enabled: Boolean,
    showDragHandle: Boolean,
    onDismiss: () -> Unit,
    onSelect: (DiscoveryOrder) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val shape = RoundedCornerShape(28.dp)
    val panelTop = if (dark) lerp(colors.surfaceContainerLow, colors.surfaceContainerHigh, 0.8f) else colors.surface
    val panelEdge = if (dark) lerp(colors.outlineVariant, colors.onSurface, 0.16f) else colors.outlineVariant
    Column(
        Modifier.widthIn(max = 504.dp).fillMaxWidth().padding(start = 12.dp, top = 16.dp, end = 12.dp, bottom = 14.dp)
            .dropShadow(shape, Shadow(13.dp, offset = DpOffset(0.dp, 4.dp), alpha = if (dark) 0.46f else 0.25f))
            .background(Brush.verticalGradient(listOf(panelTop, colors.surfaceContainerLow)), shape)
            .border(1.dp, Brush.verticalGradient(listOf(panelEdge, colors.outlineVariant.copy(alpha = 0.6f))), shape)
            .clip(shape),
    ) {
        if (showDragHandle) {
            Box(
                Modifier.fillMaxWidth().clearAndSetSemantics { hideFromAccessibility() }
                    .clickable(enabled = enabled, onClick = onDismiss)
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(32.dp, 4.dp).background(colors.outline, CircleShape))
            }
        }
        SortOptionsContent(order, enabled, onDismiss, onSelect)
    }
}

@Composable
private fun SortOptionsContent(
    order: DiscoveryOrder,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onSelect: (DiscoveryOrder) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val closeLabel = stringResource(Res.string.places_close_sort)
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(Res.string.places_sort),
                modifier = Modifier.weight(1f).semantics { heading() },
                color = colors.onSurface,
                style = MaterialTheme.typography.titleLarge,
            )
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onDismiss)
                    .semantics { contentDescription = closeLabel },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(38.dp).background(colors.surface, CircleShape)
                        .border(1.dp, colors.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(14.dp)) {
                        val from = size.width * 0.21f
                        val to = size.width * 0.79f
                        drawLine(colors.onSurface, Offset(from, from), Offset(to, to), 1.8.dp.toPx(), StrokeCap.Round)
                        drawLine(colors.onSurface, Offset(from, to), Offset(to, from), 1.8.dp.toPx(), StrokeCap.Round)
                    }
                }
            }
        }
        Column(Modifier.selectableGroup()) {
            DiscoveryOrder.entries.forEachIndexed { index, option ->
                val selected = order == option
                if (index > 0) {
                    val besideSelection = selected || DiscoveryOrder.entries[index - 1] == order
                    HorizontalDivider(
                        Modifier.padding(horizontal = 12.dp),
                        color = if (besideSelection) Color.Transparent else colors.outlineVariant,
                    )
                }
                SortChoice(
                    label = stringResource(option.label),
                    selected = selected,
                    enabled = enabled,
                    onClick = { onSelect(option) },
                )
            }
        }
    }
}

@Composable
private fun SortChoice(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val shape = RoundedCornerShape(14.dp)
    val raised = if (selected) {
        val top = if (dark) lerp(colors.surfaceContainerHigh, colors.onSurface, 0.08f)
            else lerp(colors.surface, colors.primaryContainer, 0.10f)
        val bottom = if (dark) colors.surfaceContainerHigh else lerp(colors.surface, colors.primaryContainer, 0.37f)
        val rim = if (dark) lerp(colors.surfaceContainerHigh, colors.onSurface, 0.23f) else colors.outlineVariant
        val edge = Brush.verticalGradient(listOf(rim, rim.copy(alpha = 0.55f)))
        Modifier
            .dropShadow(shape, Shadow(6.dp, offset = DpOffset(0.dp, 3.dp), alpha = if (dark) 0.40f else 0.18f))
            .background(Brush.verticalGradient(listOf(top, bottom)), shape)
            .border(1.dp, edge, shape)
    } else {
        Modifier
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).then(raised).clip(shape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = colors.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
        Canvas(Modifier.size(20.dp)) {
            if (selected) {
                drawCircle(colors.primary)
                val check = Path().apply {
                    moveTo(size.width * 0.26f, size.height * 0.51f)
                    lineTo(size.width * 0.43f, size.height * 0.67f)
                    lineTo(size.width * 0.74f, size.height * 0.33f)
                }
                drawPath(
                    check,
                    colors.onPrimary,
                    style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            } else {
                val width = 1.5.dp.toPx()
                drawCircle(colors.outline, radius = size.minDimension / 2 - width / 2, style = Stroke(width))
            }
        }
    }
}
