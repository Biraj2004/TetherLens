package dev.biraj.tetherlens.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.TetherLensUiState
import dev.biraj.tetherlens.model.FaultOwner
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.ui.components.CenteredScreenHeader
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.components.SpecularStatusPill
import dev.biraj.tetherlens.ui.components.TetherShapes
import dev.biraj.tetherlens.ui.components.VaultListRow
import dev.biraj.tetherlens.ui.components.VaultSectionHeader
import dev.biraj.tetherlens.ui.components.tactilePressScale
import dev.biraj.tetherlens.ui.theme.JetBrainsMono
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette

@Composable
fun DiagnoseScreen(
    uiState: TetherLensUiState,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onToggleTetherAttempted: () -> Unit,
    onOpenGuides: () -> Unit,
    onOpenBridge: () -> Unit,
    onLaunchShortcut: (GuideShortcut) -> Unit
) {
    val palette = LocalReflectionPalette.current
    val haptic = LocalHapticFeedback.current
    val diag = uiState.diagnostic
    val verdict = diag.verdict
    var refreshSpinCount by remember { mutableIntStateOf(0) }
    val refreshRotation by animateFloatAsState(
        targetValue = refreshSpinCount * 360f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "refreshSpin"
    )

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
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            CenteredScreenHeader(
                title = "TetherLens",
                subtitle = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}",
                showEmblem = true,
                trailingAction = {
                    IconButton(
                        onClick = {
                            refreshSpinCount += 1
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRefresh()
                        },
                        modifier = Modifier.tactilePressScale(pressedScale = 0.90f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh USB diagnostics",
                            tint = palette.accentText,
                            modifier = Modifier.graphicsLayer { rotationZ = refreshRotation }
                        )
                    }
                }
            )
        }

        // Primary Verdict Hardware Card
        item(key = "verdict_card") {
            SpecularGlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpecularStatusPill(
                        text = verdict.faultOwner.label,
                        accentColor = accent,
                        backgroundColor = accentBg,
                        pulseDot = verdict.faultOwner == FaultOwner.NONE,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (palette.isDark) Color(0xFF1D2332) else Color(0xFFF0F3F9),
                        border = BorderStroke(1.dp, palette.hairline)
                    ) {
                        Text(
                            text = diag.usb.activeGadgetLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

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

                val toggleShape = RoundedCornerShape(TetherShapes.ButtonRadius)
                Surface(
                    shape = toggleShape,
                    color = if (palette.isDark) Color(0xFF0F131C) else Color(0xFFF3F6FB),
                    border = BorderStroke(1.dp, palette.hairline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(toggleShape)
                            .clickable(role = Role.Switch) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleTetherAttempted()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Did you already tap USB tethering?",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Separates carrier stalls from idle charging",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = diag.userMarkedTetherAttempt,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onLaunchShortcut(GuideShortcut.OPEN_USB_PREFS) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = TetherShapes.ButtonShape,
                        modifier = Modifier
                            .weight(1f)
                            .tactilePressScale()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Usb,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "USB Settings",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenGuides,
                        shape = TetherShapes.ButtonShape,
                        border = BorderStroke(1.dp, palette.bezelRim),
                        modifier = Modifier
                            .weight(1f)
                            .tactilePressScale()
                    ) {
                        Text(
                            text = "Fix Guides",
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                AnimatedVisibility(
                    visible = verdict.canOfferShizukuFix,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(animationSpec = tween(180)),
                    exit = shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
                    ) + fadeOut(animationSpec = tween(120))
                ) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenBridge,
                            shape = TetherShapes.ButtonShape,
                            border = BorderStroke(1.dp, palette.statusInfo.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactilePressScale()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = palette.accentText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (uiState.shizuku.hasPermission) {
                                    "Trigger RNDIS via Shizuku"
                                } else {
                                    "Open Optional Recovery Bridge"
                                },
                                color = palette.accentText,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item(key = "signals_header") {
            VaultSectionHeader("Live Connection Signals")
        }

        item(key = "signals_card") {
            SpecularGlassCard(contentPadding = 12.dp) {
                val physicalSummary = when {
                    !diag.usb.connected -> "No USB cable detected"
                    diag.usb.configured -> "Connected and recognized by laptop"
                    else -> "Power only (no USB data handshake)"
                }
                val physicalColor = when {
                    diag.usb.configured -> palette.statusActive
                    diag.usb.connected -> palette.statusWarn
                    else -> palette.statusInfo
                }
                SignalRow(
                    icon = Icons.Rounded.Cable,
                    iconTint = physicalColor,
                    title = "USB Cable & Port",
                    humanValue = physicalSummary,
                    techDetail = "USB_STATE: connected=${diag.usb.connected} · configured=${diag.usb.configured}"
                )

                HorizontalDivider(
                    modifier = Modifier.padding(start = 52.dp, top = 4.dp, bottom = 4.dp),
                    color = palette.hairline
                )

                val modeHuman = when {
                    diag.usb.rndis -> "Sharing network adapter (RNDIS)"
                    diag.usb.ncm -> "Sharing network adapter (CDC-NCM)"
                    diag.usb.mtp -> "Locked in File Transfer (MTP)"
                    diag.usb.connected -> "Charging only (network gadget off)"
                    else -> "Waiting for USB cable"
                }
                val modeTint = when {
                    diag.usb.rndis || diag.usb.ncm -> palette.statusActive
                    diag.usb.connected -> palette.statusWarn
                    else -> palette.statusInfo
                }
                SignalRow(
                    icon = Icons.Rounded.Usb,
                    iconTint = modeTint,
                    title = "Phone USB Chip Role",
                    humanValue = modeHuman,
                    techDetail = "gadget: rndis=${diag.usb.rndis} · ncm=${diag.usb.ncm} · mtp=${diag.usb.mtp}"
                )

                HorizontalDivider(
                    modifier = Modifier.padding(start = 52.dp, top = 4.dp, bottom = 4.dp),
                    color = palette.hairline
                )

                val ifaceHuman = if (diag.interfaces.isEmpty()) {
                    "No tethering network interface yet"
                } else {
                    diag.interfaces.joinToString(", ") {
                        "${it.name} (${it.ipv4Address ?: "awaiting DHCP"})"
                    }
                }
                SignalRow(
                    icon = Icons.Rounded.Lan,
                    iconTint = if (diag.interfaces.any { it.isUp }) palette.statusActive else MaterialTheme.colorScheme.onSurfaceVariant,
                    title = "Local Network Interface",
                    humanValue = ifaceHuman,
                    techDetail = if (diag.interfaces.isEmpty()) "kernel: awaiting rndis0 / usb0" else "kernel: interface UP (MTU ${diag.interfaces.first().mtu})"
                )

                HorizontalDivider(
                    modifier = Modifier.padding(start = 52.dp, top = 4.dp, bottom = 4.dp),
                    color = palette.hairline
                )

                val upstreamHuman = buildList {
                    if (diag.upstream.hasCellular) add("Mobile Data ON")
                    if (diag.upstream.hasWifi) add("Wi-Fi ON")
                    if (diag.upstream.isVpnActive) add("VPN active (check kill-switch)")
                }.joinToString(" · ").ifEmpty { "No active internet connection" }
                SignalRow(
                    icon = Icons.Rounded.Public,
                    iconTint = when {
                        diag.upstream.isVpnActive -> palette.statusWarn
                        diag.upstream.hasCellular || diag.upstream.hasWifi -> palette.statusActive
                        else -> palette.statusError
                    },
                    title = "Internet & VPN Upstream",
                    humanValue = upstreamHuman,
                    techDetail = "validated=${diag.upstream.isValidated} · vpn=${diag.upstream.isVpnActive}"
                )
            }
        }

        item(key = "shortcuts_header") {
            VaultSectionHeader("Quick Android Settings")
        }

        item(key = "shortcuts_card") {
            SpecularGlassCard(contentPadding = 12.dp) {
                VaultListRow(
                    icon = Icons.Rounded.SettingsEthernet,
                    iconTint = palette.statusInfo,
                    title = "Hotspot & Tethering",
                    subtitle = "Open Android USB tethering switch directly",
                    onClick = { onLaunchShortcut(GuideShortcut.OPEN_TETHER_SETTINGS) }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.Tune,
                    iconTint = palette.statusInfo,
                    title = "USB Preferences",
                    subtitle = "Open or get guided steps for 'Use USB for'",
                    onClick = { onLaunchShortcut(GuideShortcut.OPEN_USB_PREFS) }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.SimCard,
                    iconTint = palette.statusInfo,
                    title = "SIM & Mobile Data",
                    subtitle = "Open OEM mobile network & SIM settings",
                    onClick = { onLaunchShortcut(GuideShortcut.OPEN_MOBILE_DATA) }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.VpnKey,
                    iconTint = palette.statusInfo,
                    title = "VPN Settings",
                    subtitle = "Check if Always-On VPN is blocking tethered packets",
                    onClick = { onLaunchShortcut(GuideShortcut.OPEN_VPN_SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun SignalRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    humanValue: String,
    techDetail: String
) {
    val palette = LocalReflectionPalette.current
    val animatedTint by animateColorAsState(
        targetValue = iconTint,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
        label = "signalTint"
    )
    val iconBg = if (palette.isDark) animatedTint.copy(alpha = 0.14f) else animatedTint.copy(alpha = 0.10f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = animatedTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = humanValue,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = techDetail,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
