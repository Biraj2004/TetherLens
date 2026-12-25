package dev.biraj.tetherlens.ui.screens

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.biraj.tetherlens.BuildConfig
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.ui.components.SheetDragHandle
import dev.biraj.tetherlens.ui.components.SpecularGlassCard
import dev.biraj.tetherlens.ui.components.SpecularStatusPill
import dev.biraj.tetherlens.ui.components.TetherLensEmblem
import dev.biraj.tetherlens.ui.components.TetherShapes
import dev.biraj.tetherlens.ui.components.VaultListRow
import dev.biraj.tetherlens.ui.components.VaultSectionHeader
import dev.biraj.tetherlens.ui.components.tactilePressScale
import dev.biraj.tetherlens.ui.theme.JetBrainsMono
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette
import kotlinx.coroutines.launch

private enum class LegalDocument(
    val title: String,
    val webUrl: String,
    val body: String
) {
    PRIVACY(
        title = "Privacy Policy",
        webUrl = "https://biraj2004.github.io/TetherLens/privacy.html",
        body = "TetherLens is strictly offline and does not declare android.permission.INTERNET.\n\n" +
            "1. Zero Data Collection: No analytics, ads, crash reporting beacons, or remote telemetry.\n" +
            "2. Local Diagnostics Only: Reads sticky USB_STATE flags, local NetworkInterface addresses (rndis0/usb0), and ACCESS_NETWORK_STATE while the app is open.\n" +
            "3. Zero Cloud Backup: android:allowBackup is false.\n" +
            "4. Optional Shizuku: Only executes standard allow-listed USB gadget switches (rndis, ncm, mtp) when explicitly installed and authorized by you.\n" +
            "5. Play Store Data Safety: Data collected: None. Data shared: None."
    ),
    TERMS(
        title = "Terms of Use",
        webUrl = "https://biraj2004.github.io/TetherLens/terms.html",
        body = "TetherLens is free, open-source software licensed under the Apache License 2.0.\n\n" +
            "1. Intended Use: Designed to help you diagnose and troubleshoot USB tethering between your own Android device and computer.\n" +
            "2. Carrier & OEM Policies: TetherLens uses standard Android diagnostic APIs and does not bypass paid carrier plans or tamper with firmware.\n" +
            "3. Optional Shizuku Mode: Any USB gadget mode switch performed via Shizuku is temporary and reverts cleanly on cable disconnect or reboot.\n" +
            "4. Warranty Disclaimer: Provided 'AS IS' without warranty of any kind, per Apache-2.0."
    ),
    LICENSE(
        title = "Legal & Open Source License",
        webUrl = "https://biraj2004.github.io/TetherLens/legal.html",
        body = "Copyright 2026 Biraj Sarkar (Biraj2004).\n\n" +
            "Licensed under the Apache License, Version 2.0. You may obtain a copy of the License at:\n" +
            "https://www.apache.org/licenses/LICENSE-2.0\n\n" +
            "TetherLens is an independent open-source project and is not affiliated with Google LLC, vivo Mobile Communication Co., Ltd., Samsung, OPPO, or Microsoft Corporation."
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    contentPadding: PaddingValues,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalReflectionPalette.current
    val scope = rememberCoroutineScope()
    var activeLegalDoc by remember { mutableStateOf<LegalDocument?>(null) }

    val openLink: (String) -> Unit = { url ->
        if (!SettingsNavigator.openExternalUrl(context, url)) {
            onShowMessage("No browser found to open link.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Centered App Identity Header
        item(key = "info_identity") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TetherLensEmblem(
                    size = 64.dp,
                    onClick = { onShowMessage("TetherLens v${BuildConfig.VERSION_NAME} · 100% Offline & Auditable") }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "TetherLens",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE}) · Offline Edition",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                SpecularStatusPill(
                    text = "Zero INTERNET Permission · Apache-2.0",
                    accentColor = palette.statusActive,
                    backgroundColor = palette.statusActiveBg
                )
            }
        }

        // Developer & Project Redirects
        item(key = "dev_header") {
            Spacer(Modifier.height(2.dp))
            VaultSectionHeader("Developer & Project Links")
        }

        item(key = "dev_links_card") {
            SpecularGlassCard(elevated = true, contentPadding = 12.dp) {
                VaultListRow(
                    icon = Icons.Rounded.Person,
                    iconTint = palette.statusInfo,
                    title = "Biraj Sarkar (@Biraj2004)",
                    subtitle = "Open GitHub developer profile",
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    onClick = { openLink("https://github.com/Biraj2004") }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.Code,
                    iconTint = palette.statusInfo,
                    title = "TetherLens Repository",
                    subtitle = "github.com/Biraj2004/TetherLens",
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    onClick = { openLink("https://github.com/Biraj2004/TetherLens") }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.Language,
                    iconTint = palette.statusInfo,
                    title = "Website & Guides",
                    subtitle = "biraj2004.github.io/TetherLens",
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    onClick = { openLink("https://biraj2004.github.io/TetherLens/") }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.Description,
                    iconTint = palette.statusInfo,
                    title = "GitHub Releases & Companion",
                    subtitle = "Release APK & Win_Fix_And_Enable_USB_Tethering.bat",
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    onClick = { openLink("https://github.com/Biraj2004/TetherLens/releases") }
                )
            }
        }

        // Privacy, Terms & Legal
        item(key = "legal_header") {
            Spacer(Modifier.height(2.dp))
            VaultSectionHeader("Privacy, Terms & Legal")
        }

        item(key = "legal_card") {
            SpecularGlassCard(contentPadding = 12.dp) {
                VaultListRow(
                    icon = Icons.Rounded.VerifiedUser,
                    iconTint = palette.statusInfo,
                    title = "Privacy Policy",
                    subtitle = "Zero telemetry, zero ads, offline by manifest",
                    onClick = { activeLegalDoc = LegalDocument.PRIVACY }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.Gavel,
                    iconTint = palette.statusInfo,
                    title = "Terms of Use",
                    subtitle = "Usage guidelines and warranty disclaimer",
                    onClick = { activeLegalDoc = LegalDocument.TERMS }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = palette.hairline)
                VaultListRow(
                    icon = Icons.Rounded.Lock,
                    iconTint = palette.statusInfo,
                    title = "Apache License 2.0 & Trademarks",
                    subtitle = "Open-source notice and non-affiliation",
                    onClick = { activeLegalDoc = LegalDocument.LICENSE }
                )
            }
        }

        // Upstream & Design Engineering Credits
        item(key = "credits_header") {
            Spacer(Modifier.height(2.dp))
            VaultSectionHeader("Upstream & Open-Source Credits")
        }

        item(key = "credits_card") {
            SpecularGlassCard(contentPadding = 14.dp) {
                Text(
                    text = "Built on open standards and inspired by clean, telemetry-disciplined engineering:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                CreditRow(
                    name = "Android Open Source Project (AOSP)",
                    detail = "Jetpack Compose, Material 3, and Navigation 3",
                    onClick = { openLink("https://developer.android.com/jetpack/compose") }
                )
                HorizontalDivider(color = palette.hairline)
                CreditRow(
                    name = "Shizuku by RikkaW (RikkaApps)",
                    detail = "Optional non-root UID 2000 Binder bridge (Apache-2.0)",
                    onClick = { openLink("https://github.com/RikkaApps/Shizuku") }
                )
                HorizontalDivider(color = palette.hairline)
                CreditRow(
                    name = "HypoMux & BitChord",
                    detail = "Light & Reflections specular craft and Windows companion context",
                    onClick = { openLink("https://github.com/Biraj2004/HypoMux") }
                )
                HorizontalDivider(color = palette.hairline)
                CreditRow(
                    name = "Apple Fluid Interfaces & Motion Principles",
                    detail = "Reference for interruptible spring physics and natural tactile feedback",
                    onClick = { openLink("https://developer.apple.com/design/human-interface-guidelines/motion") }
                )
                HorizontalDivider(color = palette.hairline)
                CreditRow(
                    name = "unslop (Damir Sokolovsky)",
                    detail = "Visual refinement & anti-template discipline (CC-BY-4.0)",
                    onClick = { openLink("https://heydamir.design/unslop") }
                )
                HorizontalDivider(color = palette.hairline)
                CreditRow(
                    name = "Inter & Inter Display + JetBrains Mono",
                    detail = "Rasmus Andersson & JetBrains open typography (SIL OFL 1.1)",
                    onClick = { openLink("https://rsms.me/inter/") }
                )
            }
        }

        // Build Environment Readout
        item(key = "device_context_card") {
            SpecularGlassCard(contentPadding = 14.dp) {
                Text(
                    text = "Device Context",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nDetected Playbook: ${dev.biraj.tetherlens.model.GuideContent.detectDefaultBrand(Build.MANUFACTURER).displayName}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    activeLegalDoc?.let { doc ->
        key(doc) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { activeLegalDoc = null },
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
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = doc.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = palette.hairline)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openLink(doc.webUrl) },
                            shape = TetherShapes.ButtonShape,
                            border = BorderStroke(1.dp, palette.bezelRim),
                            modifier = Modifier
                                .weight(1f)
                                .tactilePressScale(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Open Web Page", color = MaterialTheme.colorScheme.onSurface, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    sheetState.hide()
                                }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        activeLegalDoc = null
                                    }
                                }
                            },
                            shape = TetherShapes.ButtonShape,
                            modifier = Modifier
                                .weight(1f)
                                .tactilePressScale(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Close", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditRow(
    name: String,
    detail: String,
    onClick: () -> Unit
) {
    val palette = LocalReflectionPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressedBg by animateColorAsState(
        targetValue = if (isPressed) palette.pressedOverlay else Color.Transparent,
        animationSpec = tween(durationMillis = if (isPressed) 80 else 180),
        label = "creditRowBg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(pressedBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}
