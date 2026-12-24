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
    val specularTopBorder: Color,
    val specularBottomBorder: Color,
    val hairline: Color,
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
    backdropTop = Color(0xFFF6F8FC),
    backdropBottom = Color(0xFFECF1F9),
    bezelOuter = Color(0xFFE7EEF9),
    bezelRim = Color(0xFFD2DDF0),
    glassSurface = Color(0xF5FFFFFF),
    glassSurfaceElevated = Color(0xFFFFFFFF),
    specularTopBorder = Color(0xFFFFFFFF),
    specularBottomBorder = Color(0xFFC5D4EC),
    hairline = Color(0x140F172A),
    statusActive = Color(0xFF0A8754),
    statusActiveBg = Color(0xFFE6F6EE),
    statusWarn = Color(0xFFB45309),
    statusWarnBg = Color(0xFFFEF4E2),
    statusError = Color(0xFFB91C1C),
    statusErrorBg = Color(0xFFFDECEC),
    statusInfo = Color(0xFF1652E6),
    statusInfoBg = Color(0xFFE8F0FF)
)

private val DarkReflectionPalette = ReflectionPalette(
    isDark = true,
    backdropTop = Color(0xFF0B111E),
    backdropBottom = Color(0xFF101829),
    bezelOuter = Color(0xFF111A2B),
    bezelRim = Color(0xFF23304A),
    glassSurface = Color(0xFF162033),
    glassSurfaceElevated = Color(0xFF1B273E),
    specularTopBorder = Color(0x33FFFFFF),
    specularBottomBorder = Color(0xFF273652),
    hairline = Color(0x1AFFFFFF),
    statusActive = Color(0xFF34D399),
    statusActiveBg = Color(0xFF102C24),
    statusWarn = Color(0xFFFBBF24),
    statusWarnBg = Color(0xFF2E2210),
    statusError = Color(0xFFF87171),
    statusErrorBg = Color(0xFF30161B),
    statusInfo = Color(0xFF7AA7FF),
    statusInfoBg = Color(0xFF162544)
)

val LocalReflectionPalette = staticCompositionLocalOf { LightReflectionPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1652E6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3ECFF),
    onPrimaryContainer = Color(0xFF0A2875),
    secondary = Color(0xFF1652E6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3ECFF),
    onSecondaryContainer = Color(0xFF0A2875),
    background = Color(0xFFF3F6FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE8EEF8),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAFF),
    surfaceContainer = Color(0xFFF0F5FD),
    surfaceContainerHigh = Color(0xFFE9EFFA),
    surfaceContainerHighest = Color(0xFFE2E9F6),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7AA7FF),
    onPrimary = Color(0xFF071B4D),
    primaryContainer = Color(0xFF1A3473),
    onPrimaryContainer = Color(0xFFDBE7FF),
    secondary = Color(0xFF7AA7FF),
    onSecondary = Color(0xFF071B4D),
    secondaryContainer = Color(0xFF1A3473),
    onSecondaryContainer = Color(0xFFDBE7FF),
    background = Color(0xFF0B111E),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF162033),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E2B44),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF0D1422),
    surfaceContainerLow = Color(0xFF141D2F),
    surfaceContainer = Color(0xFF192439),
    surfaceContainerHigh = Color(0xFF1E2B44),
    surfaceContainerHighest = Color(0xFF253451),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF23304A)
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
