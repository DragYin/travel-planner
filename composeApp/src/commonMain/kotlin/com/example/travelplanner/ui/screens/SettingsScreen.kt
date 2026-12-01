package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.trip.ThemeMode
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_appearance
import com.example.travelplanner.resources.core_back
import com.example.travelplanner.resources.core_settings
import com.example.travelplanner.resources.core_theme_dark
import com.example.travelplanner.resources.core_theme_light
import com.example.travelplanner.resources.core_theme_system
import com.example.travelplanner.resources.home_decor_inner
import com.example.travelplanner.resources.home_decor_outer
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.inter_medium
import com.example.travelplanner.resources.inter_semibold
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.montserrat_semibold
import com.example.travelplanner.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SettingsContentWidth = 520.dp
private val SettingsInset = 24.dp
private val SelectionGradient = Brush.horizontalGradient(listOf(Color(0xFFFC4B08), Color(0xFFFFA360)))

@Composable
internal fun SettingsScreen(
    themeMode: ThemeMode,
    enabled: Boolean,
    onBack: () -> Unit,
    onSelect: (ThemeMode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val headings = FontFamily(
        Font(Res.font.montserrat_bold, FontWeight.Bold),
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
    )
    val optionFont = FontFamily(
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
    )
    Column(
        Modifier.fillMaxSize().background(colors.background).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.fillMaxWidth().clipToBounds().background(
                Brush.verticalGradient(listOf(colors.surfaceContainerLow, colors.background)),
            ),
            contentAlignment = Alignment.TopCenter,
        ) {
            SettingsArcs(Modifier.matchParentSize(), dark)
            Column(
                Modifier.widthIn(max = SettingsContentWidth).fillMaxWidth()
                    .padding(horizontal = SettingsInset, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(colors.surface)
                        .border(1.dp, colors.outlineVariant, CircleShape)
                        .clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(Res.drawable.icon_back),
                        contentDescription = stringResource(Res.string.core_back),
                        modifier = Modifier.size(15.dp),
                        colorFilter = ColorFilter.tint(colors.onSurface),
                    )
                }
                Text(
                    stringResource(Res.string.core_settings),
                    modifier = Modifier.semantics { heading() },
                    color = colors.onSurface,
                    fontFamily = headings,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 37.sp,
                )
            }
        }
        Column(
            Modifier.widthIn(max = SettingsContentWidth).fillMaxWidth()
                .padding(start = SettingsInset, top = 18.dp, end = SettingsInset, bottom = 24.dp),
        ) {
            Text(
                stringResource(Res.string.core_appearance),
                modifier = Modifier.padding(bottom = 12.dp).semantics { heading() },
                color = colors.onSurfaceVariant,
                fontFamily = headings,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    if (index > 0) {
                        HorizontalDivider(
                            Modifier.padding(start = 62.dp),
                            color = if (dark) colors.surfaceContainerHigh else Color(0xFFF3F3F3),
                        )
                    }
                    AppearanceOption(mode, selected = mode == themeMode, enabled = enabled, optionFont = optionFont) {
                        onSelect(mode)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsArcs(modifier: Modifier, dark: Boolean) {
    val tint = if (dark) ColorFilter.tint(MaterialTheme.colorScheme.primary) else null
    Box(modifier) {
        Image(
            painterResource(Res.drawable.home_decor_outer),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 220.dp, y = (-282).dp)
                .wrapContentSize(Alignment.TopEnd, unbounded = true).size(422.dp),
            colorFilter = tint,
        )
        Image(
            painterResource(Res.drawable.home_decor_inner),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 174.dp, y = (-236).dp)
                .wrapContentSize(Alignment.TopEnd, unbounded = true).size(330.dp),
            colorFilter = tint,
        )
    }
}

@Composable
private fun AppearanceOption(
    mode: ThemeMode,
    selected: Boolean,
    enabled: Boolean,
    optionFont: FontFamily,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val label = when (mode) {
        ThemeMode.SYSTEM -> Res.string.core_theme_system
        ThemeMode.LIGHT -> Res.string.core_theme_light
        ThemeMode.DARK -> Res.string.core_theme_dark
    }
    val iconColor = if (selected) colors.primary else colors.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
            .padding(top = 10.dp, bottom = 10.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).background(
                if (selected) colors.primaryContainer else colors.surfaceContainerLow,
                CircleShape,
            ),
            contentAlignment = Alignment.Center,
        ) {
            AppearanceIcon(mode, iconColor)
        }
        Text(
            stringResource(label),
            modifier = Modifier.weight(1f),
            color = if (selected) colors.primary else colors.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = optionFont,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
        Box(Modifier.size(26.dp)) {
            if (selected) {
                Canvas(Modifier.fillMaxSize().background(SelectionGradient, CircleShape)) {
                    val check = Path().apply {
                        moveTo(size.width * 0.31f, size.height * 0.50f)
                        lineTo(size.width * 0.44f, size.height * 0.63f)
                        lineTo(size.width * 0.69f, size.height * 0.37f)
                    }
                    drawPath(check, Color(0xFF351407), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

@Composable
private fun AppearanceIcon(mode: ThemeMode, color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val stroke = Stroke(1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (mode) {
            ThemeMode.SYSTEM -> {
                drawRoundRect(color, Offset(3.dp.toPx(), 4.dp.toPx()), Size(18.dp.toPx(), 13.dp.toPx()),
                    CornerRadius(2.dp.toPx()), style = stroke)
                drawLine(color, Offset(center.x, 17.dp.toPx()), Offset(center.x, 20.dp.toPx()), stroke.width, stroke.cap)
                drawLine(color, Offset(8.dp.toPx(), 20.dp.toPx()), Offset(16.dp.toPx(), 20.dp.toPx()), stroke.width, stroke.cap)
            }
            ThemeMode.LIGHT -> {
                drawCircle(color, 4.3.dp.toPx(), style = stroke)
                repeat(8) { ray ->
                    rotate(ray * 45f) {
                        drawLine(color, Offset(center.x, 2.5.dp.toPx()), Offset(center.x, 4.8.dp.toPx()), stroke.width, stroke.cap)
                    }
                }
            }
            ThemeMode.DARK -> {
                val unit = 1.dp.toPx()
                val crescent = Path().apply {
                    moveTo(19.5f * unit, 15.3f * unit)
                    cubicTo(17.9f * unit, 19.2f * unit, 13.2f * unit, 21.1f * unit, 9.2f * unit, 19f * unit)
                    cubicTo(5.1f * unit, 17f * unit, 3.4f * unit, 12.3f * unit, 5.4f * unit, 8.3f * unit)
                    cubicTo(6.4f * unit, 6.3f * unit, 8.3f * unit, 5f * unit, 10.2f * unit, 4.4f * unit)
                    cubicTo(8.8f * unit, 7.8f * unit, 9.3f * unit, 11.3f * unit, 11.8f * unit, 13.8f * unit)
                    cubicTo(13.9f * unit, 15.8f * unit, 16.8f * unit, 16.3f * unit, 19.5f * unit, 15.3f * unit)
                    close()
                }
                drawPath(crescent, color, style = stroke)
            }
        }
    }
}
