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
    val ambientGlowBlue: Color,
    val ambientGlowMint: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val specularTopBorder: Color,
    val specularBottomBorder: Color,
    val specularSheenStart: Color,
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
    backdropTop = Color(0xFFF6F9FF),
    backdropBottom = Color(0xFFEDF2FA),
    ambientGlowBlue = Color(0x40A7C4FF),
    ambientGlowMint = Color(0x369DE6D6),
    glassSurface = Color(0xD6FFFFFF),
    glassSurfaceElevated = Color(0xEBFFFFFF),
    specularTopBorder = Color(0xFAFFFFFF),
    specularBottomBorder = Color(0x88BFD0EC),
    specularSheenStart = Color(0x80FFFFFF),
    statusActive = Color(0xFF0A8754),
    statusActiveBg = Color(0xFFE5F7EF),
    statusWarn = Color(0xFFB45309),
    statusWarnBg = Color(0xFFFEF3DF),
    statusError = Color(0xFFB91C1C),
    statusErrorBg = Color(0xFFFDECEC),
    statusInfo = Color(0xFF1652E6),
    statusInfoBg = Color(0xFFE8F0FF)
)

private val DarkReflectionPalette = ReflectionPalette(
    isDark = true,
    backdropTop = Color(0xFF0B111E),
    backdropBottom = Color(0xFF11192B),
    ambientGlowBlue = Color(0x332D63D8),
    ambientGlowMint = Color(0x2813796B),
    glassSurface = Color(0xC4182236),
    glassSurfaceElevated = Color(0xDB1F2B42),
    specularTopBorder = Color(0x40FFFFFF),
    specularBottomBorder = Color(0x245C78A8),
    specularSheenStart = Color(0x1EFFFFFF),
    statusActive = Color(0xFF34D399),
    statusActiveBg = Color(0xFF0F2D25),
    statusWarn = Color(0xFFFBBF24),
    statusWarnBg = Color(0xFF2E2210),
    statusError = Color(0xFFF87171),
    statusErrorBg = Color(0xFF31161A),
    statusInfo = Color(0xFF7AA7FF),
    statusInfoBg = Color(0xFF162544)
)

val LocalReflectionPalette = staticCompositionLocalOf { LightReflectionPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1652E6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2ECFF),
    onPrimaryContainer = Color(0xFF0A2875),
    secondary = Color(0xFF0D8572),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9F4EE),
    onSecondaryContainer = Color(0xFF05382F),
    background = Color(0xFFF4F7FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6EDF8),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7AA7FF),
    onPrimary = Color(0xFF071B4D),
    primaryContainer = Color(0xFF1A3473),
    onPrimaryContainer = Color(0xFFDBE7FF),
    secondary = Color(0xFF4CD6BE),
    onSecondary = Color(0xFF042D26),
    secondaryContainer = Color(0xFF0E3D35),
    onSecondaryContainer = Color(0xFFCFF7EF),
    background = Color(0xFF0B111E),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF151E31),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E2A42),
    onSurfaceVariant = Color(0xFF94A3B8),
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
