package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplanner.data.planning.TravelPreferences
import com.example.travelplanner.data.planning.TravelStyle
import com.example.travelplanner.data.trip.ThemeMode
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.core_appearance
import com.example.travelplanner.resources.core_back
import com.example.travelplanner.resources.core_settings
import com.example.travelplanner.resources.core_theme_dark
import com.example.travelplanner.resources.core_theme_light
import com.example.travelplanner.resources.core_theme_system
import com.example.travelplanner.resources.core_theme_system_description
import com.example.travelplanner.resources.home_decor_inner
import com.example.travelplanner.resources.home_decor_outer
import com.example.travelplanner.resources.icon_back
import com.example.travelplanner.resources.icon_location
import com.example.travelplanner.resources.icon_weather
import com.example.travelplanner.resources.inter_medium
import com.example.travelplanner.resources.inter_semibold
import com.example.travelplanner.resources.language_english
import com.example.travelplanner.resources.language_system
import com.example.travelplanner.resources.language_title
import com.example.travelplanner.resources.language_vietnamese
import com.example.travelplanner.resources.recommend_explore
import com.example.travelplanner.resources.recommend_explore_description
import com.example.travelplanner.resources.recommend_local_learning
import com.example.travelplanner.resources.recommend_relax
import com.example.travelplanner.resources.recommend_relax_description
import com.example.travelplanner.resources.recommend_reset_preferences
import com.example.travelplanner.resources.recommend_travel_style
import com.example.travelplanner.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SettingsContentWidth = 520.dp
private val SettingsInset = 24.dp
private val SelectionGradient = Brush.horizontalGradient(listOf(Color(0xFFFC4B08), Color(0xFFFFA360)))
private val AppearanceShape = RoundedCornerShape(22.dp)
private val PreviewShape = RoundedCornerShape(14.dp)
private val TileSpacing = 14.dp

@Composable
internal fun SettingsScreen(
    themeMode: ThemeMode,
    enabled: Boolean,
    onBack: () -> Unit,
    onSelect: (ThemeMode) -> Unit,
    travelPreferences: TravelPreferences,
    onSelectTravelStyle: (TravelStyle) -> Unit,
    onResetTravelPreferences: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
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
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        }
        Column(
            Modifier.widthIn(max = SettingsContentWidth).fillMaxWidth()
                .padding(start = SettingsInset, top = 18.dp, end = SettingsInset, bottom = 24.dp),
        ) {
            SettingsHeading(Res.string.language_title)
            LanguageOptions(optionFont)
            SettingsHeading(Res.string.core_appearance, Modifier.padding(top = 24.dp))
            BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
                val minimumTileWidth = 132.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
                val showTilesSideBySide = maxWidth >= minimumTileWidth * 2 + TileSpacing
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    val tiles: @Composable (Modifier) -> Unit = { tileModifier ->
                        for (mode in listOf(ThemeMode.LIGHT, ThemeMode.DARK)) {
                            key(mode) {
                                AppearanceTile(mode, mode == themeMode, enabled, optionFont, tileModifier) {
                                    onSelect(mode)
                                }
                            }
                        }
                    }
                    if (showTilesSideBySide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(TileSpacing)) {
                            tiles(Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(TileSpacing)) {
                            tiles(Modifier.fillMaxWidth())
                        }
                    }
                    key(ThemeMode.SYSTEM) {
                        SystemAppearanceRow(themeMode == ThemeMode.SYSTEM, enabled, optionFont) {
                            onSelect(ThemeMode.SYSTEM)
                        }
                    }
                }
            }
            Text(
                stringResource(Res.string.recommend_travel_style),
                modifier = Modifier.padding(top = 28.dp, bottom = 8.dp).semantics { heading() },
                color = colors.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
            )
            Text(
                stringResource(Res.string.recommend_local_learning),
                modifier = Modifier.padding(bottom = 14.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            TravelStyleOptions(travelPreferences.style, enabled, onSelectTravelStyle)
            if (travelPreferences.style != null || travelPreferences.feedback.isNotEmpty()) {
                TextButton(
                    onClick = onResetTravelPreferences,
                    enabled = enabled,
                    modifier = Modifier.padding(top = 4.dp).heightIn(min = 48.dp),
                ) {
                    Text(stringResource(Res.string.recommend_reset_preferences))
                }
            }
        }
    }
}

@Composable
private fun SettingsHeading(title: StringResource, modifier: Modifier = Modifier) {
    Text(
        stringResource(title),
        modifier = modifier.padding(bottom = 14.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    )
}

@Composable
private fun LanguageOptions(font: FontFamily) {
    val selection = LocalLanguageSelection.current
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val option: @Composable (AppLanguage, Modifier) -> Unit = { language, modifier ->
            val selected = selection.current == language
            val label = when (language) {
                AppLanguage.SYSTEM -> Res.string.language_system
                AppLanguage.ENGLISH -> Res.string.language_english
                AppLanguage.VIETNAMESE -> Res.string.language_vietnamese
            }
            Box(
                modifier.heightIn(min = 48.dp).clip(PreviewShape)
                    .then(if (selected) Modifier.background(SelectionGradient) else Modifier.background(colors.surfaceContainerHigh))
                    .selectable(selected, role = Role.RadioButton) { selection.select(language) }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(label),
                    color = if (selected) Color(0xFF351407) else colors.onSurface,
                    fontFamily = font,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (maxWidth >= 300.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                option(AppLanguage.SYSTEM, Modifier.weight(1.4f))
                option(AppLanguage.ENGLISH, Modifier.weight(1f))
                option(AppLanguage.VIETNAMESE, Modifier.weight(1.1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (language in AppLanguage.entries) option(language, Modifier.fillMaxWidth())
            }
        }
    }
}

internal val TravelStyle.label: StringResource
    get() = when (this) {
        TravelStyle.EXPLORE -> Res.string.recommend_explore
        TravelStyle.RELAX -> Res.string.recommend_relax
    }

@Composable
internal fun TravelStyleOptions(
    selectedStyle: TravelStyle?,
    enabled: Boolean,
    onSelect: (TravelStyle) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (style in TravelStyle.entries) {
            val selected = style == selectedStyle
            val explore = style == TravelStyle.EXPLORE
            Row(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(AppearanceShape)
                    .background(appearanceSurface(selected))
                    .border(1.dp, if (selected) colors.primary else colors.outlineVariant, AppearanceShape)
                    .selectable(selected, enabled = enabled, role = Role.RadioButton) { onSelect(style) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(36.dp).background(colors.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(if (explore) Res.drawable.icon_location else Res.drawable.icon_weather),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        stringResource(style.label), color = colors.onSurface,
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        stringResource(
                            if (explore) Res.string.recommend_explore_description
                            else Res.string.recommend_relax_description,
                        ),
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                    )
                }
                SelectionMark(selected, showUnselected = true)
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
private fun AppearanceTile(
    mode: ThemeMode,
    selected: Boolean,
    enabled: Boolean,
    optionFont: FontFamily,
    modifier: Modifier,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val darkPreview = mode == ThemeMode.DARK
    val label = if (darkPreview) Res.string.core_theme_dark else Res.string.core_theme_light
    Column(
        modifier.clip(AppearanceShape)
            .background(appearanceSurface(selected))
            .border(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, AppearanceShape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
            .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeAppearancePreview(darkPreview)
        Row(
            Modifier.fillMaxWidth().heightIn(min = 28.dp).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(label),
                modifier = Modifier.weight(1f),
                color = if (selected) colors.primary else colors.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = optionFont,
                fontWeight = FontWeight.SemiBold,
            )
            SelectionMark(selected)
        }
    }
}

@Composable
private fun SystemAppearanceRow(selected: Boolean, enabled: Boolean, optionFont: FontFamily, onSelect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp).clip(AppearanceShape)
            .background(appearanceSurface(selected))
            .border(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, AppearanceShape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).background(
                if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                CircleShape,
            ),
            contentAlignment = Alignment.Center,
        ) {
            DeviceGlyph(if (selected) colors.primary else colors.onSurfaceVariant)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                stringResource(Res.string.core_theme_system),
                color = if (selected) colors.primary else colors.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = optionFont,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(Res.string.core_theme_system_description),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = optionFont,
                fontWeight = FontWeight.Medium,
            )
        }
        SelectionMark(selected, showUnselected = true)
    }
}

@Composable
private fun appearanceSurface(selected: Boolean): Color {
    val colors = MaterialTheme.colorScheme
    return if (selected) lerp(colors.surfaceContainerLow, colors.primaryContainer, 0.16f) else colors.surfaceContainerLow
}

@Composable
private fun SelectionMark(selected: Boolean, showUnselected: Boolean = false) {
    Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
        if (selected) {
            Canvas(Modifier.fillMaxSize().background(SelectionGradient, CircleShape)) {
                val check = Path().apply {
                    moveTo(size.width * 0.31f, size.height * 0.50f)
                    lineTo(size.width * 0.44f, size.height * 0.63f)
                    lineTo(size.width * 0.69f, size.height * 0.37f)
                }
                drawPath(check, Color(0xFF351407), style = Stroke(1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        } else if (showUnselected) {
            Box(Modifier.size(18.dp).border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape))
        }
    }
}

private data class PreviewColors(
    val canvas: Color,
    val outline: Color,
    val title: Color,
    val search: Color,
    val accent: Color,
    val peach: Color,
    val mountainCard: Color,
    val mountains: Color,
    val gardenCard: Color,
)

private val LightPreview = PreviewColors(
    canvas = Color.White, outline = Color(0xFFE3DAD5), title = Color(0xFF222222), search = Color(0xFFF4F1F0),
    accent = Color(0xFFAD3400), peach = Color(0xFFFFE4D7), mountainCard = Color(0xFFA1BEC2),
    mountains = Color(0xFFD3E0E0), gardenCard = Color(0xFFAFBE99),
)

private val DarkPreview = PreviewColors(
    canvas = Color(0xFF13141A), outline = Color(0xFF4B454F), title = Color(0xFFF6F2F3), search = Color(0xFF20212A),
    accent = Color(0xFFFFA378), peach = Color(0xFF502A20), mountainCard = Color(0xFF425664),
    mountains = Color(0xFF758D99), gardenCard = Color(0xFF556856),
)

@Composable
private fun HomeAppearancePreview(dark: Boolean) {
    val colors = if (dark) DarkPreview else LightPreview
    Canvas(
        Modifier.widthIn(max = 220.dp).fillMaxWidth().height(112.dp).clip(PreviewShape)
            .background(colors.canvas).border(1.dp, colors.outline, PreviewShape),
    ) {
        scale(size.width / 144f, size.height / 112f, pivot = Offset.Zero) {
            drawRoundRect(colors.title, Offset(11f, 15f), Size(44f, 7f), CornerRadius(3.5f))
            drawCircle(colors.peach, 7f, Offset(123f, 18.5f))
            drawRoundRect(colors.search, Offset(11f, 34f), Size(121f, 12f), CornerRadius(6f))
            drawRoundRect(colors.accent, Offset(11f, 54f), Size(40f, 8f), CornerRadius(4f))
            drawRoundRect(colors.peach, Offset(57f, 54f), Size(38f, 8f), CornerRadius(4f))
            drawRoundRect(colors.mountainCard, Offset(11f, 70f), Size(70f, 31f), CornerRadius(6f))
            val mountains = Path().apply {
                moveTo(14f, 96f)
                lineTo(33f, 80f)
                lineTo(43f, 88f)
                lineTo(58f, 75f)
                lineTo(78f, 96f)
                close()
            }
            drawPath(mountains, colors.mountains)
            drawRoundRect(colors.gardenCard, Offset(86f, 70f), Size(45f, 31f), CornerRadius(6f))
        }
    }
}

@Composable
private fun DeviceGlyph(color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val stroke = Stroke(1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(color, Offset(6.5.dp.toPx(), 3.dp.toPx()), Size(11.dp.toPx(), 18.dp.toPx()),
            CornerRadius(2.5.dp.toPx()), style = stroke)
        drawLine(
            color,
            start = Offset(10.5.dp.toPx(), 18.dp.toPx()),
            end = Offset(13.5.dp.toPx(), 18.dp.toPx()),
            strokeWidth = stroke.width,
            cap = stroke.cap,
        )
    }
}
