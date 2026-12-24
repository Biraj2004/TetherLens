package dev.biraj.tetherlens.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.R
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
            ),
        content = content
    )
}

/**
 * Double-bezel (hardware tray) specular glass surface:
 * outer machined rim + 3.dp recess + inner reflective card with top-edge light highlight.
 */
@Composable
fun SpecularGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    elevated: Boolean = false,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalReflectionPalette.current
    val outerShape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - 3.dp).coerceAtLeast(10.dp))
    val innerColor = if (elevated) palette.glassSurfaceElevated else palette.glassSurface

    val innerRim = Brush.linearGradient(
        colors = listOf(palette.specularTopBorder, palette.specularBottomBorder),
        start = Offset(0f, 0f),
        end = Offset(500f, 500f)
    )

    Box(
        modifier = modifier
            .then(
                if (!palette.isDark) {
                    Modifier.shadow(
                        elevation = if (elevated) 8.dp else 3.dp,
                        shape = outerShape,
                        ambientColor = Color(0x140F172A),
                        spotColor = Color(0x140F172A)
                    )
                } else {
                    Modifier
                }
            )
            .clip(outerShape)
            .background(palette.bezelOuter)
            .border(BorderStroke(1.dp, palette.bezelRim), outerShape)
            .padding(3.dp)
    ) {
        Column(
            modifier = Modifier
                .clip(innerShape)
                .background(innerColor)
                .border(BorderStroke(1.dp, innerRim), innerShape)
                .padding(contentPadding)
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                content()
            }
        }
    }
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
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.26f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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

@Composable
fun TetherLensEmblem(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalReflectionPalette.current
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.28f),
        color = if (palette.isDark) Color(0xFF1A253B) else Color(0xFFEFF4FF),
        border = BorderStroke(1.dp, palette.bezelRim)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "TetherLens Icon",
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
        )
    }
}
