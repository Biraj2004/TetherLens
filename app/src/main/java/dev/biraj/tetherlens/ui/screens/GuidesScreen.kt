package dev.biraj.tetherlens.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.model.GuideStep
import dev.biraj.tetherlens.model.GuideTrack
import dev.biraj.tetherlens.model.OemBrand
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@Composable
fun GuidesScreen(
    uiState: TetherLensUiState,
    contentPadding: PaddingValues,
    onSelectTrack: (GuideTrack) -> Unit,
    onSelectBrand: (OemBrand) -> Unit,
    onToggleStep: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val steps = if (uiState.selectedTrack == GuideTrack.PHONE) {
        GuideContent.phoneStepsFor(uiState.selectedBrand)
    } else {
        GuideContent.laptopSteps
    }
    val completedInTrack = steps.count { it.id in uiState.completedStepIds }
    val progress = if (steps.isEmpty()) 0f else completedInTrack.toFloat() / steps.size.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sequential Fix Guides",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Follow each step in order and tap any card to mark complete.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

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
                        label = { Text(track.label) }
                    )
                }
            }
        }

        if (uiState.selectedTrack == GuideTrack.PHONE) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OemBrand.entries.forEach { brand ->
                        FilterChip(
                            selected = uiState.selectedBrand == brand,
                            onClick = { onSelectBrand(brand) },
                            label = { Text(brand.displayName) }
                        )
                    }
                }
            }
        }

        item {
            SpecularGlassCard(contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.selectedTrack == GuideTrack.PHONE) {
                            "${uiState.selectedBrand.displayName} Checklist"
                        } else {
                            "Windows 10/11 & macOS Checklist"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$completedInTrack / ${steps.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }

        itemsIndexed(steps, key = { _, step -> step.id }) { idx, step ->
            GuideStepCard(
                stepNumber = idx + 1,
                step = step,
                checked = step.id in uiState.completedStepIds,
                onToggle = { onToggleStep(step.id) },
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
    checked: Boolean,
    onToggle: () -> Unit,
    onLaunchShortcut: (GuideShortcut) -> Unit
) {
    val palette = LocalReflectionPalette.current
    SpecularGlassCard(
        modifier = Modifier.clickable(onClick = onToggle),
        elevated = !checked
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (checked) palette.statusActive else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = stepNumber.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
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
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(shortcut.buttonLabel)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
