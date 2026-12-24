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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.BuildConfig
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
            Text(
                text = "Shizuku & Privacy",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "100% offline diagnostics by default, plus optional non-root Shizuku USB switching.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                    text = "Only needed if your phone's own Settings UI stalls on MTP/Charging (such as some Android 16 / carrier-entitlement builds). Shizuku uses Android Wireless Debugging on-device—no root and no PC required.",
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
                    text = "Share or copy your live USB state, interface status, and verdict—excludes serial numbers, phone numbers, MACs, and personal data.",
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

        // Privacy & Play Store Compliance Pledge
        item {
            SpecularGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = palette.statusActive
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Offline & Privacy Guarantee",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "• Zero INTERNET permission requested in AndroidManifest.\n" +
                        "• Zero analytics, ads, crash beacons, or cloud telemetry.\n" +
                        "• Read-only USB & network interface checks by default; Shizuku runs only when you install & authorize it.\n" +
                        "• Windows companion script: Win_Fix_And_Enable_USB_Tethering.bat (open source).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "TetherLens v${BuildConfig.VERSION_NAME} • Apache-2.0",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
