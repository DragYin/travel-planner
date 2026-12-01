package com.example.travelplanner.ui.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import kotlin.math.roundToInt

data class OrbitWindowHinge(val bounds: IntRect, val vertical: Boolean)

internal val LocalOrbitWindowHinge = compositionLocalOf<OrbitWindowHinge?> { null }

@Composable
internal fun OrbitWindowPane(
    hinge: OrbitWindowHinge?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var origin by remember { mutableStateOf(IntOffset.Zero) }
    CompositionLocalProvider(LocalOrbitWindowHinge provides hinge) {
        Box(modifier) {
            Layout(
                content = { Box(Modifier.fillMaxSize(), content = content) },
                modifier = Modifier.fillMaxSize().onGloballyPositioned { coordinates ->
                    val position = coordinates.positionInWindow()
                    origin = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                },
            ) { children, constraints ->
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val pane = usableWindowPane(width, height, origin, hinge)
                val child = children.single().measure(Constraints.fixed(pane.width, pane.height))
                layout(width, height) { child.place(pane.left, pane.top) }
            }
        }
    }
}

internal fun usableWindowPane(width: Int, height: Int, origin: IntOffset, hinge: OrbitWindowHinge?): IntRect {
    val full = IntRect(0, 0, width, height)
    if (hinge == null) return full
    val bounds = hinge.bounds
    val left = (bounds.left - origin.x).coerceIn(0, width)
    val right = (bounds.right - origin.x).coerceIn(0, width)
    val top = (bounds.top - origin.y).coerceIn(0, height)
    val bottom = (bounds.bottom - origin.y).coerceIn(0, height)

    if (hinge.vertical && top < bottom && left < width && right > 0) {
        return if (left >= width - right) IntRect(0, 0, left, height) else IntRect(right, 0, width, height)
    }
    if (!hinge.vertical && left < right && top < height && bottom > 0) {
        return if (top >= height - bottom) IntRect(0, 0, width, top) else IntRect(0, bottom, width, height)
    }
    return full
}
