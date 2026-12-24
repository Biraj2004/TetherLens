package dev.biraj.tetherlens.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.model.FaultOwner
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.components.SpecularStatusPill
import dev.biraj.tetherlens.ui.theme.JetBrainsMono
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnoseScreen(
    uiState: TetherLensUiState,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onToggleTetherAttempted: () -> Unit,
    onOpenGuides: () -> Unit,
    onOpenBridge: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalReflectionPalette.current
    val diag = uiState.diagnostic
    val verdict = diag.verdict

    val (accent, accentBg) = when (verdict.faultOwner) {
        FaultOwner.NONE -> palette.statusActive to palette.statusActiveBg
        FaultOwner.PHONE_OS -> palette.statusWarn to palette.statusWarnBg
        FaultOwner.CABLE_OR_PORT -> palette.statusError to palette.statusErrorBg
        FaultOwner.UPSTREAM_OR_VPN -> palette.statusWarn to palette.statusWarnBg
        FaultOwner.WAITING -> palette.statusInfo to palette.statusInfoBg
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TetherLens",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${Build.MANUFACTURER} ${Build.MODEL} • Android ${Build.VERSION.RELEASE}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh USB diagnostics",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Primary Verdict Card
        item {
            SpecularGlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpecularStatusPill(
                        text = verdict.faultOwner.label,
                        accentColor = accent,
                        backgroundColor = accentBg
                    )
                    Text(
                        text = diag.usb.activeGadgetLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = verdict.headline,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = verdict.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))

                FilterChip(
                    selected = diag.userMarkedTetherAttempt,
                    onClick = onToggleTetherAttempted,
                    leadingIcon = if (diag.userMarkedTetherAttempt) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        null
                    },
                    label = {
                        Text(
                            text = "I tapped USB tethering, nothing happened",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (!SettingsNavigator.openUsbPreferences(context)) {
                                onShowMessage("Could not open USB Preferences directly.")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Usb,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("USB Preferences")
                    }

                    OutlinedButton(
                        onClick = onOpenGuides,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Step-by-Step Fix")
                    }

                    if (verdict.canOfferShizukuFix) {
                        OutlinedButton(
                            onClick = onOpenBridge,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (uiState.shizuku.hasPermission) "Force RNDIS (Shizuku)" else "Optional Shizuku"
                            )
                        }
                    }
                }
            }
        }

        // Live Hardware & Network Telemetry
        item {
            SpecularGlassCard {
                Text(
                    text = "Live Telemetry",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))

                TelemetryRow(
                    label = "USB Link",
                    value = when {
                        !diag.usb.connected -> "Disconnected"
                        diag.usb.configured -> "Connected & Configured"
                        else -> "Connected (Not Configured)"
                    },
                    valueColor = if (diag.usb.configured) palette.statusActive else palette.statusWarn
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                TelemetryRow(
                    label = "USB Gadget Modes",
                    value = "rndis=${diag.usb.rndis}  ncm=${diag.usb.ncm}  mtp=${diag.usb.mtp}",
                    monospace = true
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                val ifaceText = if (diag.interfaces.isEmpty()) {
                    "No rndis0 / usb0 interface present"
                } else {
                    diag.interfaces.joinToString("\n") {
                        "${it.name} (${if (it.isUp) "UP" else "DOWN"}, MTU ${it.mtu}) • ${it.ipv4Address ?: "no IPv4"}"
                    }
                }
                TelemetryRow(
                    label = "Kernel Net Interfaces",
                    value = ifaceText,
                    monospace = diag.interfaces.isNotEmpty(),
                    valueColor = if (diag.interfaces.any { it.isUp }) palette.statusActive else MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                val upstreamText = buildList {
                    if (diag.upstream.hasCellular) add("Cellular")
                    if (diag.upstream.hasWifi) add("Wi-Fi")
                    if (diag.upstream.isVpnActive) add("VPN Active")
                    if (diag.upstream.isValidated) add("Internet OK")
                }.joinToString(" • ").ifEmpty { "No upstream network" }
                TelemetryRow(
                    label = "Phone Upstream",
                    value = upstreamText
                )
            }
        }

        // Quick Settings Shortcuts Grid
        item {
            SpecularGlassCard {
                Text(
                    text = "Quick System Shortcuts",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jump straight to the exact settings pages without hunting through OEM menus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickShortcutTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.SettingsEthernet,
                        title = "Tethering",
                        subtitle = "USB & Hotspot",
                        onClick = {
                            if (!SettingsNavigator.openTetheringSettings(context)) {
                                onShowMessage("Could not open Tethering settings.")
                            }
                        }
                    )
                    QuickShortcutTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Tune,
                        title = "USB Mode",
                        subtitle = "USB Preferences",
                        onClick = {
                            if (!SettingsNavigator.openUsbPreferences(context)) {
                                onShowMessage("Could not open USB Preferences.")
                            }
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickShortcutTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.SimCard,
                        title = "Mobile Data",
                        subtitle = "SIM & Carrier",
                        onClick = {
                            if (!SettingsNavigator.openMobileDataSettings(context)) {
                                onShowMessage("Could not open Mobile Data settings.")
                            }
                        }
                    )
                    QuickShortcutTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.VpnKey,
                        title = "VPN",
                        subtitle = "Check Active Tunnel",
                        onClick = {
                            if (!SettingsNavigator.openVpnSettings(context)) {
                                onShowMessage("Could not open VPN settings.")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryRow(
    label: String,
    value: String,
    monospace: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = if (monospace) {
                MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            },
            color = valueColor
        )
    }
}

@Composable
private fun QuickShortcutTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalReflectionPalette.current
    Surface(
        modifier = modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (palette.isDark) Color(0xFF1A253B) else Color(0xFFF3F6FD),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
