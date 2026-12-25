package dev.biraj.tetherlens.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.biraj.tetherlens.R

// iOS SF Pro-inspired pairing: Inter Display for >= 20sp headlines, Inter for body/UI, JetBrains Mono for wire telemetry.
val InterDisplay = FontFamily(
    Font(R.font.inter_display_semibold, FontWeight.SemiBold),
    Font(R.font.inter_display_bold, FontWeight.Bold)
)

val InterText = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium)
)

private const val IOS_OPTICAL_FEATURES = "cv02, cv03, cv04, cv11, tnum"

val TetherLensTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.55).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    headlineSmall = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.35).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    titleLarge = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.25).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    titleMedium = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.15).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    bodyLarge = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.10).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    bodyMedium = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.5.sp,
        letterSpacing = (-0.05).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    labelLarge = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.05).sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    labelMedium = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    ),
    labelSmall = TextStyle(
        fontFamily = InterText,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.35.sp,
        fontFeatureSettings = IOS_OPTICAL_FEATURES
    )
)
