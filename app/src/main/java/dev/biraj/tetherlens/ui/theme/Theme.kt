package dev.biraj.tetherlens.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ReflectionPalette(
    val isDark: Boolean,
    val backdropTop: Color,
    val backdropBottom: Color,
    val bezelOuter: Color,
    val bezelRim: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val tabBarSurface: Color,
    val specularTopBorder: Color,
    val specularBottomBorder: Color,
    val hairline: Color,
    val pressedOverlay: Color,
    val sheetHandle: Color,
    val accentText: Color,
    val statusActive: Color,
    val statusActiveBg: Color,
    val statusWarn: Color,
    val statusWarnBg: Color,
    val statusError: Color,
    val statusErrorBg: Color,
    val statusInfo: Color,
    val statusInfoBg: Color
)

private val LightReflectionPalette = ReflectionPalette(
    isDark = false,
    backdropTop = Color(0xFFF3F5F9),
    backdropBottom = Color(0xFFEBEEF5),
    bezelOuter = Color(0xFFE5EAF3),
    bezelRim = Color(0x140B1220),
    glassSurface = Color(0xFFFFFFFF),
    glassSurfaceElevated = Color(0xFFFFFFFF),
    tabBarSurface = Color(0xFCFFFFFF),
    specularTopBorder = Color(0xFFFFFFFF),
    specularBottomBorder = Color(0x120B1220),
    hairline = Color(0x100B1220),
    pressedOverlay = Color(0x0A0B1220),
    sheetHandle = Color(0x280B1220),
    accentText = Color(0xFF1452E6),
    statusActive = Color(0xFF0A8754),
    statusActiveBg = Color(0xFFE7F7EF),
    statusWarn = Color(0xFFB45309),
    statusWarnBg = Color(0xFFFEF4E2),
    statusError = Color(0xFFC81E1E),
    statusErrorBg = Color(0xFFFDECEC),
    statusInfo = Color(0xFF1452E6),
    statusInfoBg = Color(0xFFE8F0FF)
)

private val DarkReflectionPalette = ReflectionPalette(
    isDark = true,
    backdropTop = Color(0xFF090B10),
    backdropBottom = Color(0xFF0C0F16),
    bezelOuter = Color(0xFF10141D),
    bezelRim = Color(0x1AFFFFFF),
    glassSurface = Color(0xFF141923),
    glassSurfaceElevated = Color(0xFF1A202D),
    tabBarSurface = Color(0xF8131822),
    specularTopBorder = Color(0x1CFFFFFF),
    specularBottomBorder = Color(0x0AFFFFFF),
    hairline = Color(0x14FFFFFF),
    pressedOverlay = Color(0x12FFFFFF),
    sheetHandle = Color(0x36FFFFFF),
    accentText = Color(0xFF6EA8FF),
    statusActive = Color(0xFF34D399),
    statusActiveBg = Color(0xFF0E2920),
    statusWarn = Color(0xFFFBBF24),
    statusWarnBg = Color(0xFF2B200E),
    statusError = Color(0xFFF87171),
    statusErrorBg = Color(0xFF2E1519),
    statusInfo = Color(0xFF6EA8FF),
    statusInfoBg = Color(0xFF152440)
)

val LocalReflectionPalette = staticCompositionLocalOf { LightReflectionPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1452E6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE7EEFF),
    onPrimaryContainer = Color(0xFF0D308C),
    secondary = Color(0xFF1452E6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7EEFF),
    onSecondaryContainer = Color(0xFF0D308C),
    background = Color(0xFFF3F5F9),
    onBackground = Color(0xFF0B1220),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1220),
    surfaceVariant = Color(0xFFEAEEF6),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFE),
    surfaceContainer = Color(0xFFF0F3F9),
    surfaceContainerHigh = Color(0xFFE9EEF7),
    surfaceContainerHighest = Color(0xFFE1E7F2),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF182A52),
    onPrimaryContainer = Color(0xFFDCEAFE),
    secondary = Color(0xFF2563EB),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF182A52),
    onSecondaryContainer = Color(0xFFDCEAFE),
    background = Color(0xFF090B10),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF141923),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1D2332),
    onSurfaceVariant = Color(0xFFA3AFC2),
    surfaceContainerLowest = Color(0xFF090B10),
    surfaceContainerLow = Color(0xFF11151F),
    surfaceContainer = Color(0xFF151A25),
    surfaceContainerHigh = Color(0xFF1B212F),
    surfaceContainerHighest = Color(0xFF222A3B),
    outline = Color(0xFF323D52),
    outlineVariant = Color(0xFF212838)
)

@Composable
fun TetherLensTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkReflectionPalette else LightReflectionPalette
    val colors = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalReflectionPalette provides palette) {
        MaterialTheme(
            colorScheme = colors,
            typography = TetherLensTypography,
            content = content
        )
    }
}
