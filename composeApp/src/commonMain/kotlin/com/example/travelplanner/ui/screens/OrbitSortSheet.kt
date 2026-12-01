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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.places_close_sort
import com.example.travelplanner.resources.places_sort
import com.example.travelplanner.ui.layout.LocalOrbitWindowHinge
import com.example.travelplanner.ui.layout.OrbitDialog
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
    val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    if (LocalOrbitWindowHinge.current != null) {
        OrbitDialog(onDismiss, alignment = Alignment.BottomCenter) {
            Surface(Modifier.widthIn(max = 480.dp).fillMaxWidth(), shape = shape, color = colors.surfaceContainerLow) {
                SortOptions(order, enabled = true, onDismiss) { option ->
                    onSelect(option)
                    onDismiss()
                }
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
        sheetMaxWidth = 480.dp,
        shape = shape,
        containerColor = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        scrimColor = Color.Black.copy(alpha = 0.48f),
        dragHandle = {
            Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(32.dp, 4.dp).background(colors.outlineVariant, CircleShape))
            }
        },
    ) {
        SortOptions(order, enabled = !closing, onDismiss = ::closeSheet) { option ->
            onSelect(option)
            closeSheet()
        }
    }
}

@Composable
private fun SortOptions(
    order: DiscoveryOrder,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onSelect: (DiscoveryOrder) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val closeLabel = stringResource(Res.string.places_close_sort)
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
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
                Modifier.size(48.dp).clip(CircleShape).background(colors.surface)
                    .border(1.dp, colors.outlineVariant, CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onDismiss)
                    .semantics { contentDescription = closeLabel },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(16.dp)) {
                    val from = size.width * 0.21f
                    val to = size.width * 0.79f
                    drawLine(colors.onSurface, Offset(from, from), Offset(to, to), 1.8.dp.toPx(), StrokeCap.Round)
                    drawLine(colors.onSurface, Offset(from, to), Offset(to, from), 1.8.dp.toPx(), StrokeCap.Round)
                }
            }
        }
        Column(Modifier.selectableGroup()) {
            DiscoveryOrder.entries.forEachIndexed { index, option ->
                if (index > 0) {
                    HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colors.outlineVariant)
                }
                SortChoice(
                    label = stringResource(option.label),
                    selected = order == option,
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
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape)
            .background(if (selected) colors.primaryContainer.copy(alpha = 0.55f) else Color.Transparent)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = colors.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
        Canvas(Modifier.size(22.dp)) {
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
