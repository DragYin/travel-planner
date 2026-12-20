package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.travelplanner.ui.theme.OrbitControls

internal enum class DetailUtilityGlyph { Check, Skip, Refresh, ExternalLink }

@Composable
internal fun DetailUtilityAction(
    label: String,
    glyph: DetailUtilityGlyph,
    onClick: () -> Unit,
    enabled: Boolean = true,
    active: Boolean? = null,
    loading: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val shape = OrbitControls.compactShape
    val ink = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)
    val iconInk = when {
        active == true -> colors.primary
        enabled -> colors.onSurfaceVariant
        else -> ink
    }
    val state = if (active == null) Modifier else Modifier.semantics { selected = active }
    Row(
        Modifier.sizeIn(minWidth = OrbitControls.touchSize, minHeight = OrbitControls.touchSize)
            .then(state)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 3.dp)
            .clip(shape)
            .background(if (active == true) colors.surfaceContainerHigh else colors.surfaceContainerLow)
            .border(1.dp, if (active == true) colors.primary else colors.outlineVariant, shape)
            .padding(horizontal = CompactTripActionHorizontalPadding, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 1.5.dp)
        } else {
            DetailUtilityIcon(glyph, iconInk)
        }
        Text(label, style = compactTripActionTextStyle(), color = ink)
    }
}

@Composable
internal fun DetailUtilityIcon(glyph: DetailUtilityGlyph, color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val unit = size.minDimension / 16
        val line = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path()
        fun move(x: Float, y: Float) = path.moveTo(x * unit, y * unit)
        fun lineTo(x: Float, y: Float) = path.lineTo(x * unit, y * unit)
        when (glyph) {
            DetailUtilityGlyph.Check -> {
                move(3f, 8f)
                lineTo(6.5f, 11.5f)
                lineTo(13f, 4.5f)
            }
            DetailUtilityGlyph.Skip -> {
                move(3.5f, 3.5f)
                lineTo(10f, 8f)
                lineTo(3.5f, 12.5f)
                path.close()
                move(12.5f, 4f)
                lineTo(12.5f, 12f)
            }
            DetailUtilityGlyph.Refresh -> {
                drawArc(
                    color, startAngle = 24f, sweepAngle = 301f, useCenter = false,
                    topLeft = Offset(2.5f * unit, 2.5f * unit), size = Size(11f * unit, 11f * unit),
                    style = line,
                )
                move(13f, 2.5f)
                lineTo(13f, 5.5f)
                lineTo(10f, 5.5f)
            }
            DetailUtilityGlyph.ExternalLink -> {
                move(7f, 3.5f)
                lineTo(3.5f, 3.5f)
                lineTo(3.5f, 12.5f)
                lineTo(12.5f, 12.5f)
                lineTo(12.5f, 9f)
                move(8f, 8f)
                lineTo(13f, 3f)
                move(9.5f, 3f)
                lineTo(13f, 3f)
                lineTo(13f, 6.5f)
            }
        }
        drawPath(path, color, style = line)
    }
}
