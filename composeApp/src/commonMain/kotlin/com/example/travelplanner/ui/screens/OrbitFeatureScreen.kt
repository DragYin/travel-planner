package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.travelplanner.ui.theme.LocalDarkTheme

internal val OrbitCollectionWideMinWidth = 640.dp
internal val OrbitCollectionWideMaxWidth = 1000.dp

@Composable
internal fun OrbitFeatureScreen(
    title: String,
    onBack: () -> Unit,
    contentMaxWidth: Dp = 520.dp,
    compactHeader: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.fillMaxWidth().height(218.dp).clipToBounds()) {
            val center = Offset(size.width - 14.dp.toPx(), -92.dp.toPx())
            drawCircle(colors.primaryContainer.copy(alpha = if (dark) 0.22f else 0.42f), 222.dp.toPx(), center)
            drawCircle(
                colors.primary.copy(alpha = if (dark) 0.10f else 0.08f),
                250.dp.toPx(), center, style = Stroke(2.dp.toPx()),
            )
        }
        Column(Modifier.widthIn(max = contentMaxWidth).fillMaxSize()) {
            Box(
                Modifier.zIndex(1f).fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = if (compactHeader) 14.dp else 24.dp),
            ) {
                if (compactHeader) {
                    TripTopBar(title = title, onBack = onBack)
                } else {
                    OrbitBackButton(onBack = onBack)
                }
            }
            val spacing = if (compactHeader) 16.dp else 18.dp
            Column(
                Modifier.weight(1f).fillMaxWidth().clipToBounds().verticalScroll(rememberScrollState()).padding(
                    start = 24.dp, end = 24.dp, top = spacing, bottom = if (compactHeader) 14.dp else 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                if (!compactHeader) {
                    Text(
                        title,
                        modifier = Modifier.semantics { heading() },
                        color = colors.onSurface,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                content()
            }
        }
    }
}
