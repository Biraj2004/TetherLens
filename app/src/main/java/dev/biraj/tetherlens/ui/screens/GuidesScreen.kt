package dev.biraj.tetherlens.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.model.GuideStep
import dev.biraj.tetherlens.model.GuideTrack
import dev.biraj.tetherlens.model.OemBrand
import dev.biraj.tetherlens.ui.components.CalmSegmentedBar
import dev.biraj.tetherlens.ui.components.CenteredScreenHeader
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.components.TetherShapes
import dev.biraj.tetherlens.ui.components.VaultSectionHeader
import dev.biraj.tetherlens.ui.components.tactilePressScale
import dev.biraj.tetherlens.ui.theme.JetBrainsMono
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuidesScreen(
    uiState: TetherLensUiState,
    contentPadding: PaddingValues,
    onSelectTrack: (GuideTrack) -> Unit,
    onSelectBrand: (OemBrand) -> Unit,
    onLaunchShortcut: (GuideShortcut) -> Unit
) {
    val palette = LocalReflectionPalette.current
    val haptic = LocalHapticFeedback.current
    val tracks = GuideTrack.entries

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "guides_header") {
            CenteredScreenHeader(
                title = "Fix Guides",
                subtitle = "Clear sequential steps paired with what happens on the wire"
            )
        }

        // Sleek gliding iOS-inspired segmented bar
        item(key = "guides_track_bar") {
            CalmSegmentedBar(
                options = tracks.map { it.label },
                selectedIndex = tracks.indexOf(uiState.selectedTrack).coerceAtLeast(0),
                onSelect = { idx -> onSelectTrack(tracks[idx]) }
            )
        }

        // Compact wrapped OEM pills with spring expand & tactile press
        item(key = "guides_brand_chips") {
            AnimatedVisibility(
                visible = uiState.selectedTrack == GuideTrack.PHONE,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(tween(160)),
                exit = shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
                ) + fadeOut(tween(110))
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OemBrand.entries.forEach { brand ->
                        val selected = uiState.selectedBrand == brand
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectBrand(brand)
                                }
                            },
                            modifier = Modifier.tactilePressScale(pressedScale = 0.96f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = palette.glassSurface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = palette.bezelRim,
                                selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            ),
                            label = {
                                Text(
                                    text = brand.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }

        item(key = "guides_section_header") {
            VaultSectionHeader(
                if (uiState.selectedTrack == GuideTrack.PHONE) {
                    "${uiState.selectedBrand.displayName} Playbook"
                } else {
                    "Windows 10/11 & macOS Playbook"
                }
            )
        }

        // Single calm grouped playbook card with natural spring settle on track/brand switches
        item(key = "guides_playbook_card") {
            AnimatedContent(
                targetState = uiState.selectedTrack to uiState.selectedBrand,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(170)) + scaleIn(
                        initialScale = 0.982f,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
                    )) togetherWith fadeOut(animationSpec = tween(100))
                },
                label = "guidePlaybookTransition"
            ) { (track, brand) ->
                val activeSteps = if (track == GuideTrack.PHONE) {
                    GuideContent.phoneStepsFor(brand)
                } else {
                    GuideContent.laptopSteps
                }
                SpecularGlassCard(contentPadding = 14.dp) {
                    activeSteps.forEachIndexed { idx, step ->
                        GuideStepRow(
                            stepNumber = idx + 1,
                            step = step,
                            onLaunchShortcut = onLaunchShortcut
                        )
                        if (idx < activeSteps.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 46.dp, top = 12.dp, bottom = 12.dp),
                                color = palette.hairline
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepRow(
    stepNumber: Int,
    step: GuideStep,
    onLaunchShortcut: (GuideShortcut) -> Unit
) {
    val palette = LocalReflectionPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = step.detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            step.shortcutAction?.let { shortcut ->
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onLaunchShortcut(shortcut) },
                    shape = TetherShapes.ButtonShape,
                    border = BorderStroke(1.dp, palette.bezelRim),
                    modifier = Modifier.tactilePressScale()
                ) {
                    Text(
                        text = shortcut.buttonLabel,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
