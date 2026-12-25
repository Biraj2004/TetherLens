package dev.biraj.tetherlens.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.R
import dev.biraj.tetherlens.ui.navigation.TOP_LEVEL_ROUTES
import dev.biraj.tetherlens.ui.navigation.TopLevelRoute
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette
import kotlinx.coroutines.launch

/**
 * Locked shape grammar across TetherLens:
 * - Hero double-bezel outer/inner: 22.dp / 19.dp
 * - Standard cards: 18.dp
 * - Action buttons & segmented tray: 13.dp
 * - Icon containers & rows: 10.dp / 12.dp
 * - Pills & handles: 999.dp
 */
object TetherShapes {
    val CardRadius = 18.dp
    val HeroBezelRadius = 22.dp
    val ButtonRadius = 13.dp
    val SheetRadius = 24.dp
    val ButtonShape = RoundedCornerShape(ButtonRadius)
    val SheetShape = RoundedCornerShape(topStart = SheetRadius, topEnd = SheetRadius)
}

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
 * Apple Fluid-style interruptible spring press compression for buttons, chips, and badges.
 * Uses passive pointer tracking so child click handlers run unmodified.
 */
fun Modifier.tactilePressScale(pressedScale: Float = 0.97f): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = if (isPressed) 0.88f else 0.68f,
            stiffness = if (isPressed) Spring.StiffnessHigh else Spring.StiffnessMedium
        ),
        label = "tactileSpringScale"
    )
    this
        .pointerInput(pressedScale) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                waitForUpOrCancellation()
                isPressed = false
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

@Composable
fun CenteredScreenHeader(
    title: String,
    subtitle: String,
    showEmblem: Boolean = false,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = if (trailingAction != null) 48.dp else 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showEmblem) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    TetherLensEmblem(size = 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (trailingAction != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailingAction()
            }
        }
    }
}

@Composable
fun VaultSectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 4.dp, top = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Crisp card surface with fluid spring-damped size transitions:
 * Elevated Hero cards get a refined Double-Bezel machined tray;
 * grouped list cards use a clean single hairline enclosure.
 */
@Composable
fun SpecularGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    elevated: Boolean = false,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalReflectionPalette.current
    val sizeSpring = spring<androidx.compose.ui.unit.IntSize>(
        dampingRatio = 0.86f,
        stiffness = Spring.StiffnessMediumLow
    )

    if (elevated) {
        val resolvedOuter = cornerRadius ?: TetherShapes.HeroBezelRadius
        val outerShape = RoundedCornerShape(resolvedOuter)
        val innerShape = RoundedCornerShape((resolvedOuter - 3.dp).coerceAtLeast(12.dp))

        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (!palette.isDark) {
                        Modifier.shadow(
                            elevation = 8.dp,
                            shape = outerShape,
                            ambientColor = Color(0x140B1220),
                            spotColor = Color(0x140B1220)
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
                    .fillMaxWidth()
                    .clip(innerShape)
                    .background(palette.glassSurfaceElevated)
                    .border(BorderStroke(1.dp, palette.specularTopBorder), innerShape)
                    .animateContentSize(animationSpec = sizeSpring)
                    .padding(contentPadding)
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    content()
                }
            }
        }
    } else {
        val shape = RoundedCornerShape(cornerRadius ?: TetherShapes.CardRadius)
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = palette.glassSurface,
            border = BorderStroke(1.dp, palette.bezelRim),
            shadowElevation = if (palette.isDark) 0.dp else 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = sizeSpring)
                    .padding(contentPadding)
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    content()
                }
            }
        }
    }
}

/**
 * iOS UISegmentedControl-inspired pill selector with a spring-gliding thumb and tactile press.
 */
@Composable
fun CalmSegmentedBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val palette = LocalReflectionPalette.current
    val haptic = LocalHapticFeedback.current
    val trayBg = if (palette.isDark) Color(0xFF0F131C) else Color(0xFFE7ECF4)
    val thumbBg = if (palette.isDark) Color(0xFF1E2535) else Color(0xFFFFFFFF)
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val gap = 4.dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TetherShapes.ButtonRadius),
        color = trayBg,
        border = BorderStroke(1.dp, palette.hairline)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp)
        ) {
            val totalWidth = maxWidth
            val count = options.size
            val segmentWidth = ((totalWidth - gap * (count - 1)) / count).coerceAtLeast(0.dp)
            val thumbOffset by animateDpAsState(
                targetValue = (segmentWidth + gap) * safeIndex,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = 460f
                ),
                label = "segmentedThumbOffset"
            )

            Surface(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(segmentWidth)
                    .height(38.dp),
                shape = RoundedCornerShape(10.dp),
                color = thumbBg,
                border = BorderStroke(1.dp, palette.bezelRim),
                shadowElevation = if (!palette.isDark) 1.5.dp else 0.dp
            ) {}

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                options.forEachIndexed { index, label ->
                    val isSelected = index == safeIndex
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 160),
                        label = "segmentLabelColor"
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .tactilePressScale(pressedScale = 0.96f)
                            .semantics {
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab
                            ) {
                                if (index != safeIndex) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                }
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = labelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact iOS-inspired bottom tab bar with crisp 1dp hairline, spring icon accent, and zero M3 bloat.
 */
@Composable
fun TetherLensAnchoredTabBar(
    currentRoute: Any,
    onSelectRoute: (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalReflectionPalette.current
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.tabBarSurface
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = palette.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(62.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TOP_LEVEL_ROUTES.forEach { route ->
                    val isSelected = route == currentRoute
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val tintColor by animateColorAsState(
                        targetValue = if (isSelected) palette.accentText else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(durationMillis = 150),
                        label = "tabTint"
                    )
                    val indicatorBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (palette.isDark) 0.78f else 0.9f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(durationMillis = 160),
                        label = "tabIndicator"
                    )
                    val scale by animateFloatAsState(
                        targetValue = when {
                            isPressed -> 0.92f
                            isSelected -> 1.04f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tabScale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .semantics { selected = isSelected }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab
                            ) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectRoute(route)
                                }
                            }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(indicatorBg)
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = route.icon,
                                contentDescription = route.label,
                                tint = tintColor,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = route.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = tintColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VaultListRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconContainerColor: Color? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalReflectionPalette.current
    val resolvedIconBg = iconContainerColor
        ?: if (palette.isDark) iconTint.copy(alpha = 0.14f) else iconTint.copy(alpha = 0.10f)

    val rowModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val pressedBg by animateColorAsState(
            targetValue = if (isPressed) palette.pressedOverlay else Color.Transparent,
            animationSpec = tween(durationMillis = if (isPressed) 80 else 180),
            label = "rowPressBg"
        )
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(pressedBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 10.dp)
    } else {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .padding(horizontal = 6.dp, vertical = 10.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(resolvedIconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        } else if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SpecularStatusPill(
    text: String,
    accentColor: Color,
    backgroundColor: Color,
    showDot: Boolean = true,
    pulseDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
        label = "pillAccent"
    )
    val animatedBg by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
        label = "pillBg"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = animatedBg,
        border = BorderStroke(1.dp, animatedAccent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showDot) {
                val dotScale = if (pulseDot) {
                    val infiniteTransition = rememberInfiniteTransition(label = "liveDotPulse")
                    val pulse by infiniteTransition.animateFloat(
                        initialValue = 0.85f,
                        targetValue = 1.18f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1200),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dotScale"
                    )
                    pulse
                } else {
                    1f
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .clip(CircleShape)
                        .background(animatedAccent)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = animatedAccent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TetherLensEmblem(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalReflectionPalette.current
    val haptic = LocalHapticFeedback.current
    val emblemModifier = if (onClick != null) {
        modifier
            .size(size)
            .tactilePressScale(pressedScale = 0.92f)
            .clip(RoundedCornerShape(size * 0.28f))
            .clickable(role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    } else {
        modifier.size(size)
    }

    Surface(
        modifier = emblemModifier,
        shape = RoundedCornerShape(size * 0.28f),
        color = Color(0xFFF3F7FF),
        border = BorderStroke(1.dp, palette.bezelRim),
        shadowElevation = if (palette.isDark) 0.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.38f
                    scaleY = 1.38f
                }
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_background),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "TetherLens Icon",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun SheetDragHandle() {
    val palette = LocalReflectionPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(palette.sheetHandle)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsbPreferencesHelperSheet(
    detectedBrandName: String,
    onDismiss: () -> Unit,
    onOpenTethering: () -> Unit,
    onOpenConnectedDevices: () -> Unit
) {
    val palette = LocalReflectionPalette.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TetherShapes.SheetShape,
        dragHandle = { SheetDragHandle() },
        containerColor = palette.glassSurfaceElevated,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = palette.accentText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "How to open USB Preferences",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$detectedBrandName · Zero ADB / Zero Root",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Android blocks regular apps from launching the system 'Use USB for' popup directly (MANAGE_USB boundary) when USB Debugging is off.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                listOf(
                    "Keep your USB data cable plugged into your computer and unlock your phone screen.",
                    "Swipe down the top Notification Shade and tap \"Charging this device via USB\" (or \"Tap for other USB options\").",
                    "Keep \"USB controlled by\" set to \"Connected device\" (not \"This device\"), then choose \"USB tethering\"."
                ).forEachIndexed { idx, step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentText
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = palette.hairline)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenConnectedDevices()
                    },
                    shape = TetherShapes.ButtonShape,
                    border = BorderStroke(1.dp, palette.bezelRim),
                    modifier = Modifier
                        .weight(1f)
                        .tactilePressScale(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Connected Devices",
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenTethering()
                    },
                    shape = TetherShapes.ButtonShape,
                    border = BorderStroke(1.dp, palette.bezelRim),
                    modifier = Modifier
                        .weight(1f)
                        .tactilePressScale(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Tethering Settings",
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        sheetState.hide()
                    }.invokeOnCompletion {
                        if (!sheetState.isVisible) onDismiss()
                    }
                },
                shape = TetherShapes.ButtonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .tactilePressScale(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text("Got It", maxLines = 1, softWrap = false)
            }
        }
    }
}
