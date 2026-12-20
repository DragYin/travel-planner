package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.notice_dismiss
import com.example.travelplanner.ui.theme.LocalDarkTheme
import com.example.travelplanner.ui.theme.OrbitControls
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OrbitSnackbar(data: SnackbarData) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val panel = RoundedCornerShape(20.dp)
    val viewTrip = data.visuals.actionLabel
    Row(
        Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
            .dropShadow(panel, Shadow(12.dp, offset = DpOffset(0.dp, 4.dp), alpha = if (dark) 0.4f else 0.14f))
            .background(if (dark) colors.surfaceContainer else colors.surface, panel)
            .border(1.dp, colors.outlineVariant, panel)
            .padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (viewTrip != null) {
            Box(
                Modifier.size(30.dp).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                DetailUtilityIcon(DetailUtilityGlyph.Check, colors.primary)
            }
        }
        Text(
            data.visuals.message,
            modifier = Modifier.weight(1f).padding(vertical = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (viewTrip != null) FontWeight.SemiBold else FontWeight.Medium,
            color = colors.onSurface,
        )
        if (viewTrip != null) {
            OrbitInlineAction(viewTrip, onClick = data::performAction)
        }
        if (data.visuals.withDismissAction) {
            OrbitCloseButton(stringResource(Res.string.notice_dismiss), onDismiss = data::dismiss)
        }
    }
}

@Composable
internal fun OrbitInlineAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = OrbitControls.compactShape
    Box(
        Modifier.sizeIn(minWidth = OrbitControls.touchSize, minHeight = OrbitControls.touchSize)
            .clip(shape).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            modifier = (if (enabled) Modifier.background(OrbitControls.gradient, shape)
                else Modifier.background(colors.surfaceContainerHigh, shape))
                .padding(horizontal = 16.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) OrbitControls.onGradient else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun OrbitCloseButton(label: String, enabled: Boolean = true, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(OrbitControls.touchSize).clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onDismiss)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            Modifier.size(36.dp).background(colors.surface, CircleShape)
                .border(1.dp, colors.outlineVariant, CircleShape).padding(12.dp),
        ) {
            drawLine(colors.onSurface, Offset.Zero, Offset(size.width, size.height), 1.8.dp.toPx(), StrokeCap.Round)
            drawLine(colors.onSurface, Offset(0f, size.height), Offset(size.width, 0f), 1.8.dp.toPx(), StrokeCap.Round)
        }
    }
}
