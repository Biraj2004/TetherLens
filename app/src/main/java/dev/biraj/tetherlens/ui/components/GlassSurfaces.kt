package dev.biraj.tetherlens.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@Composable
fun LightReflectionBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalReflectionPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.backdropTop, palette.backdropBottom)
                )
            )
            .drawBehind {
                // Top-left daylight specular bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.ambientGlowBlue, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.08f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.14f, size.height * 0.08f)
                )
                // Bottom-right soft mint refraction counter-glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.ambientGlowMint, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.62f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.88f, size.height * 0.62f)
                )
            },
        content = content
    )
}

@Composable
fun SpecularGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    elevated: Boolean = false,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalReflectionPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val fill = if (elevated) palette.glassSurfaceElevated else palette.glassSurface

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            palette.specularTopBorder,
            palette.specularBottomBorder
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 600f)
    )

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            palette.specularSheenStart,
            fill,
            fill
        ),
        start = Offset(0f, 0f),
        end = Offset(450f, 450f)
    )

    Column(
        modifier = modifier
            .then(
                if (!palette.isDark) {
                    Modifier.shadow(
                        elevation = if (elevated) 10.dp else 4.dp,
                        shape = shape,
                        ambientColor = Color(0x181642A8),
                        spotColor = Color(0x181642A8)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(sheenBrush)
            .border(BorderStroke(1.dp, borderBrush), shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun SpecularStatusPill(
    text: String,
    accentColor: Color,
    backgroundColor: Color,
    showDot: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.24f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
    }
}
