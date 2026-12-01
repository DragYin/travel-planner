package com.example.travelplanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.inter_medium
import com.example.travelplanner.resources.inter_regular
import com.example.travelplanner.resources.inter_semibold
import com.example.travelplanner.resources.montserrat_bold
import com.example.travelplanner.resources.montserrat_semibold
import org.jetbrains.compose.resources.Font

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
    val inter = FontFamily(
        Font(Res.font.inter_regular),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
    )
    val montserrat = FontFamily(
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
        Font(Res.font.montserrat_bold, FontWeight.Bold),
    )
    val typography = remember(inter, montserrat) {
        val defaults = Typography()
        Typography(
            displayLarge = defaults.displayLarge.copy(fontFamily = montserrat, fontWeight = FontWeight.Bold),
            displayMedium = defaults.displayMedium.copy(fontFamily = montserrat, fontWeight = FontWeight.Bold),
            displaySmall = defaults.displaySmall.copy(fontFamily = montserrat, fontWeight = FontWeight.Bold),
            headlineLarge = defaults.headlineLarge.copy(fontFamily = montserrat, fontWeight = FontWeight.Bold),
            headlineMedium = defaults.headlineMedium.copy(fontFamily = montserrat, fontWeight = FontWeight.Bold),
            headlineSmall = defaults.headlineSmall.copy(
                fontFamily = montserrat, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 33.sp,
            ),
            titleLarge = defaults.titleLarge.copy(
                fontFamily = montserrat, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp,
            ),
            titleMedium = defaults.titleMedium.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
            titleSmall = defaults.titleSmall.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
            bodyLarge = defaults.bodyLarge.copy(fontFamily = inter, letterSpacing = 0.sp),
            bodyMedium = defaults.bodyMedium.copy(fontFamily = inter, letterSpacing = 0.sp),
            bodySmall = defaults.bodySmall.copy(fontFamily = inter, letterSpacing = 0.sp),
            labelLarge = defaults.labelLarge.copy(fontFamily = inter, letterSpacing = 0.sp),
            labelMedium = defaults.labelMedium.copy(fontFamily = inter, letterSpacing = 0.1.sp),
            labelSmall = defaults.labelSmall.copy(fontFamily = inter, letterSpacing = 0.1.sp),
        )
    }
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) nightColors else dayColors,
            typography = typography,
            content = content,
        )
    }
}
