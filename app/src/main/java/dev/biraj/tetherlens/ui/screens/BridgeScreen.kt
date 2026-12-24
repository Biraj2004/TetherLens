package dev.biraj.tetherlens.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.components.SpecularStatusPill
import dev.biraj.tetherlens.ui.theme.JetBrainsMono
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@OptIn(ExperimentalLayoutApi::class)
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
    val palette = LocalReflectionPalette.current
    val shizuku = uiState.shizuku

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
                    text = "Optional Bridge & Export",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Standard diagnostics work without privileges. Shizuku is optional for stalled ROMs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Optional Shizuku Mode
        item {
            SpecularGlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Optional Shizuku Bridge",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    val (pillText, pillColor, pillBg) = when {
                        shizuku.hasPermission && shizuku.isBinderAlive -> Triple(
                            "Ready",
                            palette.statusActive,
                            palette.statusActiveBg
                        )
                        shizuku.isBinderAlive -> Triple(
                            "Needs Auth",
                            palette.statusWarn,
                            palette.statusWarnBg
                        )
                        shizuku.isInstalled -> Triple(
                            "Service Stopped",
                            palette.statusWarn,
                            palette.statusWarnBg
                        )
                        else -> Triple(
                            "Optional",
                            palette.statusInfo,
                            palette.statusInfoBg
                        )
                    }
                    SpecularStatusPill(pillText, pillColor, pillBg)
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Only needed when your phone's Settings UI ignores the USB tethering toggle (such as some Android 16 carrier-entitlement builds). Shizuku uses Wireless Debugging on-device with zero root.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.preferredShizukuMode == "rndis",
                        onClick = { onSelectPreferredMode("rndis") },
                        label = { Text("RNDIS (Universal)") }
                    )
                    FilterChip(
                        selected = uiState.preferredShizukuMode == "ncm",
                        onClick = { onSelectPreferredMode("ncm") },
                        label = { Text("CDC-NCM (Modern)") }
                    )
                }

                Spacer(Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!shizuku.isInstalled || !shizuku.isBinderAlive) {
                        Button(
                            onClick = { SettingsNavigator.openShizukuOrStore(context) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(if (shizuku.isInstalled) "Start Shizuku" else "Get Shizuku (Optional)")
                        }
                    } else if (!shizuku.hasPermission) {
                        Button(
                            onClick = onRequestShizukuPermission,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Authorize Shizuku")
                        }
                    } else {
                        Button(
                            onClick = { onTriggerShizukuSwitch(uiState.preferredShizukuMode) },
                            enabled = !shizuku.isExecuting,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                if (shizuku.isExecuting) {
                                    "Switching..."
                                } else {
                                    "Switch USB to ${uiState.preferredShizukuMode.uppercase()}"
                                }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { SettingsNavigator.openDeveloperOptions(context) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Developer Options")
                    }
                }

                shizuku.lastActionMessage?.let { msg ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Export Zero-PII Report
        item {
            SpecularGlassCard {
                Text(
                    text = "Export Diagnostic Snapshot",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Copy or share your live USB state, interface status, and verdict. Serial numbers, MAC addresses, and personal identifiers are excluded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val report = onBuildReport()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("TetherLens Report", report))
                            onShowMessage("Zero-PII diagnostic report copied.")
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Report")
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
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}
