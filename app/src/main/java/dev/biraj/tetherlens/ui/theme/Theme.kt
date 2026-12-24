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
    backdropTop = Color(0xFFF6F7FB),
    backdropBottom = Color(0xFFEEF1F7),
    bezelOuter = Color(0xFFEAEFF7),
    bezelRim = Color(0x180F172A),
    glassSurface = Color(0xFFFFFFFF),
    glassSurfaceElevated = Color(0xFFFFFFFF),
    specularTopBorder = Color(0xFFFFFFFF),
    specularBottomBorder = Color(0x140F172A),
    hairline = Color(0x100F172A),
    statusActive = Color(0xFF0A8754),
    statusActiveBg = Color(0xFFE7F7EF),
    statusWarn = Color(0xFFB45309),
    statusWarnBg = Color(0xFFFEF4E2),
    statusError = Color(0xFFC81E1E),
    statusErrorBg = Color(0xFFFDECEC),
    statusInfo = Color(0xFF1850DB),
    statusInfoBg = Color(0xFFE8F0FF)
)

private val DarkReflectionPalette = ReflectionPalette(
    isDark = true,
    backdropTop = Color(0xFF0A0C12),
    backdropBottom = Color(0xFF0D1017),
    bezelOuter = Color(0xFF11151F),
    bezelRim = Color(0x1AFFFFFF),
    glassSurface = Color(0xFF151923),
    glassSurfaceElevated = Color(0xFF1A202D),
    specularTopBorder = Color(0x1EFFFFFF),
    specularBottomBorder = Color(0x0AFFFFFF),
    hairline = Color(0x12FFFFFF),
    statusActive = Color(0xFF34D399),
    statusActiveBg = Color(0xFF0E2920),
    statusWarn = Color(0xFFFBBF24),
    statusWarnBg = Color(0xFF2B200E),
    statusError = Color(0xFFF87171),
    statusErrorBg = Color(0xFF2E1519),
    statusInfo = Color(0xFF60A5FA),
    statusInfoBg = Color(0xFF16233D)
)

val LocalReflectionPalette = staticCompositionLocalOf { LightReflectionPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1850DB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6EEFF),
    onPrimaryContainer = Color(0xFF0D308C),
    secondary = Color(0xFF1850DB),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6EEFF),
    onSecondaryContainer = Color(0xFF0D308C),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFECEFF6),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFE),
    surfaceContainer = Color(0xFFF1F4FA),
    surfaceContainerHigh = Color(0xFFEAEEF6),
    surfaceContainerHighest = Color(0xFFE2E8F2),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF192B52),
    onPrimaryContainer = Color(0xFFDCEAFE),
    secondary = Color(0xFF2563EB),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF192B52),
    onSecondaryContainer = Color(0xFFDCEAFE),
    background = Color(0xFF0A0C12),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF151923),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E2433),
    onSurfaceVariant = Color(0xFFA6B1C2),
    surfaceContainerLowest = Color(0xFF0A0C12),
    surfaceContainerLow = Color(0xFF121620),
    surfaceContainer = Color(0xFF161B26),
    surfaceContainerHigh = Color(0xFF1C2230),
    surfaceContainerHighest = Color(0xFF232B3D),
    outline = Color(0xFF333D52),
    outlineVariant = Color(0xFF22293A)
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
