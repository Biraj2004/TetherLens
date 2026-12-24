package dev.biraj.tetherlens.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.model.GuideStep
import dev.biraj.tetherlens.model.GuideTrack
import dev.biraj.tetherlens.model.OemBrand
import dev.biraj.tetherlens.ui.components.CenteredScreenHeader
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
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
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val steps = if (uiState.selectedTrack == GuideTrack.PHONE) {
        GuideContent.phoneStepsFor(uiState.selectedBrand)
    } else {
        GuideContent.laptopSteps
    }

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
        item {
            CenteredScreenHeader(
                title = "Fix Guides",
                subtitle = "Clear sequential steps paired with what happens on the wire"
            )
        }

        // Clean Segmented Platform Selector (Zero Horizontal Scroll)
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                GuideTrack.entries.forEachIndexed { index, track ->
                    SegmentedButton(
                        selected = uiState.selectedTrack == track,
                        onClick = { onSelectTrack(track) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = GuideTrack.entries.size
                        ),
                        label = {
                            Text(
                                text = track.label,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }

        // Wrapped OEM Brand Selector Pills (No Horizontal Scrollbar, No Breaking Pills)
        if (uiState.selectedTrack == GuideTrack.PHONE) {
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OemBrand.entries.forEach { brand ->
                        FilterChip(
                            selected = uiState.selectedBrand == brand,
                            onClick = { onSelectBrand(brand) },
                            label = {
                                Text(
                                    text = brand.displayName,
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

        item {
            VaultSectionHeader(
                if (uiState.selectedTrack == GuideTrack.PHONE) {
                    "${uiState.selectedBrand.displayName} Playbook"
                } else {
                    "Windows 10/11 & macOS Playbook"
                }
            )
        }

        // Clean Editorial Numbered Steps (Read-first, zero selection clutter)
        itemsIndexed(steps, key = { _, step -> step.id }) { idx, step ->
            GuideStepCard(
                stepNumber = idx + 1,
                step = step,
                onLaunchShortcut = { shortcut ->
                    if (!SettingsNavigator.openShortcut(context, shortcut)) {
                        onShowMessage("Could not open ${shortcut.buttonLabel} on this ROM.")
                    }
                }
            )
        }
    }
}

@Composable
private fun GuideStepCard(
    stepNumber: Int,
    step: GuideStep,
    onLaunchShortcut: (GuideShortcut) -> Unit
) {
    val palette = LocalReflectionPalette.current
    val badgeBg = MaterialTheme.colorScheme.primaryContainer
    val badgeText = MaterialTheme.colorScheme.onPrimaryContainer

    SpecularGlassCard(elevated = stepNumber == 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
                    .border(BorderStroke(1.dp, palette.bezelRim), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                    color = badgeText,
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
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.bezelRim),
                        modifier = Modifier.tactilePressScale()
                    ) {
                        Text(
                            text = shortcut.buttonLabel,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
