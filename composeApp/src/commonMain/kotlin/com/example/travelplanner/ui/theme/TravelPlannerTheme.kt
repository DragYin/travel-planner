package com.example.travelplanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LocalDarkTheme = staticCompositionLocalOf { false }

private val dayColors = lightColorScheme(
    primary = Color(0xFFAD3400),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4D7),
    onPrimaryContainer = Color(0xFF561B04),
    background = Color.White,
    onBackground = Color(0xFF222222),
    surface = Color.White,
    onSurface = Color(0xFF222222),
    surfaceVariant = Color(0xFFF6F2F0),
    onSurfaceVariant = Color(0xFF625B58),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF7F5),
    surfaceContainer = Color(0xFFF5F0ED),
    surfaceContainerHigh = Color(0xFFF0E9E5),
    outline = Color(0xFF857A75),
    outlineVariant = Color(0xFFE3DAD5),
)

private val nightColors = darkColorScheme(
    primary = Color(0xFFFFA378),
    onPrimary = Color(0xFF351407),
    primaryContainer = Color(0xFF502A20),
    onPrimaryContainer = Color(0xFFFFDDCD),
    background = Color(0xFF13141A),
    onBackground = Color(0xFFF6F2F3),
    surface = Color(0xFF13141A),
    onSurface = Color(0xFFF6F2F3),
    surfaceVariant = Color(0xFF282832),
    onSurfaceVariant = Color(0xFFC3BCC2),
    surfaceContainerLowest = Color(0xFF101116),
    surfaceContainerLow = Color(0xFF191B23),
    surfaceContainer = Color(0xFF20212A),
    surfaceContainerHigh = Color(0xFF292A35),
    outline = Color(0xFF9B929A),
    outlineVariant = Color(0xFF4B454F),
)

@Composable
internal fun TravelPlannerTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(colorScheme = if (darkTheme) nightColors else dayColors, content = content)
    }
}
