package dev.biraj.tetherlens.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.ui.components.CalmSegmentedBar
import dev.biraj.tetherlens.ui.components.CenteredScreenHeader
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.components.SpecularStatusPill
import dev.biraj.tetherlens.ui.components.TetherShapes
import dev.biraj.tetherlens.ui.components.VaultSectionHeader
import dev.biraj.tetherlens.ui.components.tactilePressScale
import dev.biraj.tetherlens.ui.theme.JetBrainsMono
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@Composable
fun BridgeScreen(
    uiState: TetherLensUiState,
    contentPadding: PaddingValues,
    onRequestShizukuPermission: () -> Unit,
    onTriggerShizukuSwitch: (String) -> Unit,
    onSelectPreferredMode: (String) -> Unit,
    onBuildReport: () -> String,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val palette = LocalReflectionPalette.current
    val shizuku = uiState.shizuku

    val (pillText, pillColor, pillBg) = when {
        shizuku.hasPermission && shizuku.isBinderAlive -> Triple(
            "Bridge Ready",
            palette.statusActive,
            palette.statusActiveBg
        )
        shizuku.isBinderAlive -> Triple(
            "Needs Auth",
            palette.statusWarn,
            palette.statusWarnBg
        )
        shizuku.isInstalled -> Triple(
            "Stopped",
            palette.statusWarn,
            palette.statusWarnBg
        )
        else -> Triple(
            "Optional",
            palette.statusInfo,
            palette.statusInfoBg
        )
    }

    val modes = listOf("rndis" to "RNDIS (Universal)", "ncm" to "CDC-NCM (Modern)")
    val selectedModeIndex = modes.indexOfFirst { it.first == uiState.preferredShizukuMode }.coerceAtLeast(0)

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
        item(key = "bridge_header") {
            CenteredScreenHeader(
                title = "Recovery & Report",
                subtitle = "Optional non-root USB switch plus safe diagnostic export"
            )
        }

        item(key = "shizuku_section") {
            VaultSectionHeader("Optional Shizuku Fallback")
        }

        item(key = "shizuku_card") {
            SpecularGlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = palette.accentText
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "USB Mode Bridge",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    SpecularStatusPill(
                        text = pillText,
                        accentColor = pillColor,
                        backgroundColor = pillBg,
                        pulseDot = shizuku.hasPermission && shizuku.isBinderAlive
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Only needed if your phone ignores the Settings USB tethering tap (for example Android 16 carrier-entitlement stalls). Shizuku uses Wireless Debugging locally with zero root.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.statusActiveBg,
                    border = BorderStroke(1.dp, palette.statusActive.copy(alpha = 0.24f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = palette.statusActive,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Zero-brick safety: requests temporary runtime USB modes only (rndis / ncm / mtp). Resets cleanly when unplugged or rebooted.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                CalmSegmentedBar(
                    options = modes.map { it.second },
                    selectedIndex = selectedModeIndex,
                    onSelect = { idx -> onSelectPreferredMode(modes[idx].first) }
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val primaryModifier = Modifier
                        .weight(1f)
                        .tactilePressScale()
                    val btnColors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                    if (!shizuku.isInstalled || !shizuku.isBinderAlive) {
                        Button(
                            onClick = { SettingsNavigator.openShizukuOrStore(context) },
                            colors = btnColors,
                            shape = TetherShapes.ButtonShape,
                            modifier = primaryModifier
                        ) {
                            Text(
                                text = if (shizuku.isInstalled) "Start Shizuku" else "Get Shizuku",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else if (!shizuku.hasPermission) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRequestShizukuPermission()
                            },
                            colors = btnColors,
                            shape = TetherShapes.ButtonShape,
                            modifier = primaryModifier
                        ) {
                            Text(
                                text = "Authorize",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTriggerShizukuSwitch(uiState.preferredShizukuMode)
                            },
                            enabled = !shizuku.isExecuting,
                            colors = btnColors,
                            shape = TetherShapes.ButtonShape,
                            modifier = primaryModifier
                        ) {
                            Text(
                                text = if (shizuku.isExecuting) {
                                    "Switching..."
                                } else {
                                    "Enable ${uiState.preferredShizukuMode.uppercase()}"
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { SettingsNavigator.openDeveloperOptions(context) },
                        shape = TetherShapes.ButtonShape,
                        border = BorderStroke(1.dp, palette.bezelRim),
                        modifier = Modifier
                            .weight(1f)
                            .tactilePressScale()
                    ) {
                        Text(
                            text = "Dev Options",
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                AnimatedVisibility(
                    visible = shizuku.lastActionMessage != null,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(tween(180)),
                    exit = shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
                    ) + fadeOut(tween(120))
                ) {
                    shizuku.lastActionMessage?.let { msg ->
                        Column {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                color = palette.accentText
                            )
                        }
                    }
                }
            }
        }

        item(key = "export_section") {
            VaultSectionHeader("Zero-PII Snapshot Export")
        }

        item(key = "export_card") {
            SpecularGlassCard {
                Text(
                    text = "Share Diagnostic Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Copies your USB state, kernel interfaces, and verdict without serial numbers, IMEI, MAC addresses, or phone numbers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val report = onBuildReport()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("TetherLens Report", report))
                            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
                                onShowMessage("Zero-PII diagnostic report copied.")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = TetherShapes.ButtonShape,
                        modifier = Modifier
                            .weight(1f)
                            .tactilePressScale()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy", maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = {
                            val report = onBuildReport()
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "TetherLens USB Diagnostic Report")
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(share, "Share diagnostic report"))
                        },
                        shape = TetherShapes.ButtonShape,
                        border = BorderStroke(1.dp, palette.bezelRim),
                        modifier = Modifier
                            .weight(1f)
                            .tactilePressScale()
                    ) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Share",
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
