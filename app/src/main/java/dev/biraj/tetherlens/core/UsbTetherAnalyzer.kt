package dev.biraj.tetherlens.core

import dev.biraj.tetherlens.model.DiagnosticSnapshot
import dev.biraj.tetherlens.model.FaultOwner
import dev.biraj.tetherlens.model.RootCauseVerdict
import dev.biraj.tetherlens.model.TetheringInterfaceInfo
import dev.biraj.tetherlens.model.UpstreamSnapshot
import dev.biraj.tetherlens.model.UsbStateSnapshot
import dev.biraj.tetherlens.model.VerdictCode

object UsbTetherAnalyzer {

    fun analyze(
        usb: UsbStateSnapshot,
        interfaces: List<TetheringInterfaceInfo>,
        upstream: UpstreamSnapshot,
        userMarkedTetherAttempt: Boolean
    ): RootCauseVerdict {
        val tetherIface = interfaces.firstOrNull { it.isUp && (it.ipv4Address != null || it.ipv6Address != null) }
            ?: interfaces.firstOrNull { it.isUp }

        // 1. Phone is disconnected from USB
        if (!usb.connected && tetherIface == null) {
            return RootCauseVerdict(
                code = VerdictCode.NO_USB,
                faultOwner = FaultOwner.WAITING,
                headline = "No USB data link detected",
                summary = "Connect your phone to your laptop with a data-capable USB cable. If a cable is already plugged in, it may be charge-only or loose.",
                primaryActionHint = "Plug in a data-capable USB cable",
                canOfferShizukuFix = false
            )
        }

        // 2. USB electrically detected, but not configured by host
        if (usb.connected && !usb.configured && !usb.rndis && !usb.ncm) {
            return RootCauseVerdict(
                code = VerdictCode.USB_NOT_CONFIGURED,
                faultOwner = FaultOwner.CABLE_OR_PORT,
                headline = "USB connected, waiting for host configuration",
                summary = "Power/connection was detected, but the USB handshake with the laptop has not completed. Try another USB port, flip the USB-C plug, or unlock your phone.",
                primaryActionHint = "Check cable & laptop USB port",
                canOfferShizukuFix = false
            )
        }

        // 3. Tethering gadget (RNDIS or CDC-NCM) IS active!
        if (usb.rndis || usb.ncm || tetherIface != null) {
            val modeName = when {
                usb.ncm || tetherIface?.name?.startsWith("usb") == true -> "CDC-NCM"
                else -> "RNDIS"
            }

            // Check if VPN or missing upstream data blocks internet sharing
            if (!upstream.hasCellular && !upstream.hasWifi) {
                return RootCauseVerdict(
                    code = VerdictCode.NO_UPSTREAM,
                    faultOwner = FaultOwner.UPSTREAM_OR_VPN,
                    headline = "$modeName link active, but phone has no internet",
                    summary = "Your phone switched to $modeName successfully and the laptop can see it, but neither Cellular Data nor Wi-Fi upstream is active on the phone.",
                    primaryActionHint = "Turn Mobile Data ON",
                    canOfferShizukuFix = false
                )
            }

            if (upstream.isVpnActive) {
                return RootCauseVerdict(
                    code = VerdictCode.VPN_CONFLICT,
                    faultOwner = FaultOwner.UPSTREAM_OR_VPN,
                    headline = "$modeName active with phone VPN running",
                    summary = "USB tethering ($modeName${tetherIface?.ipv4Address?.let { " • $it" } ?: ""}) is active. If the laptop has no internet, pause your phone or PC VPN (some VPN kill-switches block tethered subnets).",
                    primaryActionHint = "Check VPN if pages fail to load",
                    canOfferShizukuFix = false
                )
            }

            val ipLabel = tetherIface?.ipv4Address ?: "DHCP pending"
            return RootCauseVerdict(
                code = VerdictCode.TETHER_ACTIVE,
                faultOwner = FaultOwner.NONE,
                headline = "USB Tethering is active ($modeName)",
                summary = "Your phone is broadcasting $modeName (${tetherIface?.name ?: "usb"} • $ipLabel). If your laptop still shows no adapter, follow the Laptop Steps tab (Windows 10 CDC-NCM or RNDIS driver).",
                primaryActionHint = "Verify adapter on laptop",
                canOfferShizukuFix = false
            )
        }

        // 4. Phone is connected + configured, but stuck in MTP / PTP instead of RNDIS/NCM
        if (usb.mtp || usb.ptp) {
            val extra = if (userMarkedTetherAttempt) {
                "You tapped USB tethering, yet Android stayed in ${usb.activeGadgetLabel}. This happens when an OEM USB controller or carrier entitlement check ignores the toggle—not a laptop driver bug."
            } else {
                "Your phone is currently advertising ${usb.activeGadgetLabel} to the laptop, not a USB network adapter. Switch to USB tethering in Phone settings first."
            }
            return RootCauseVerdict(
                code = VerdictCode.GADGET_STUCK_MTP,
                faultOwner = FaultOwner.PHONE_OS,
                headline = "Phone is in ${usb.activeGadgetLabel} mode (not tethering)",
                summary = extra,
                primaryActionHint = "Switch USB mode or use Phone Steps",
                canOfferShizukuFix = true
            )
        }

        // 5. Phone is connected + configured, stuck in Charging-only mode
        val summaryText = if (userMarkedTetherAttempt) {
            "Your laptop is communicating cleanly with the phone, but your phone kept USB in Charging-only mode instead of activating RNDIS/NCM. Check SIM Mobile Data, carrier entitlement, or optional Shizuku fix."
        } else {
            "USB is connected in Charging-only mode. Open Tethering Settings or USB Preferences (keep 'USB controlled by' on 'Connected device') and select USB tethering."
        }
        return RootCauseVerdict(
            code = VerdictCode.GADGET_STUCK_CHARGING,
            faultOwner = FaultOwner.PHONE_OS,
            headline = "Phone stayed in Charging-only mode",
            summary = summaryText,
            primaryActionHint = "Enable USB tethering in Settings",
            canOfferShizukuFix = true
        )
    }

    fun formatDiagnosticReport(
        snapshot: DiagnosticSnapshot,
        manufacturer: String,
        model: String,
        androidRelease: String,
        appVersion: String
    ): String = buildString {
        appendLine("TetherLens Diagnostic Report (Offline, Zero-PII)")
        appendLine("==============================================")
        appendLine("App Version   : $appVersion")
        appendLine("Device        : $manufacturer $model (Android $androidRelease)")
        appendLine("Verdict       : ${snapshot.verdict.code} [${snapshot.verdict.faultOwner.label}]")
        appendLine("Headline      : ${snapshot.verdict.headline}")
        appendLine()
        appendLine("USB Gadget State:")
        appendLine("  Connected   : ${snapshot.usb.connected}")
        appendLine("  Configured  : ${snapshot.usb.configured}")
        appendLine("  Active Mode : ${snapshot.usb.activeGadgetLabel}")
        appendLine("  RNDIS / NCM : rndis=${snapshot.usb.rndis}, ncm=${snapshot.usb.ncm}, mtp=${snapshot.usb.mtp}, adb=${snapshot.usb.adb}")
        appendLine()
        appendLine("USB Network Interfaces:")
        if (snapshot.interfaces.isEmpty()) {
            appendLine("  (none detected: no rndis0 / usb0 interface up)")
        } else {
            snapshot.interfaces.forEach { iface ->
                appendLine("  ${iface.name}: up=${iface.isUp}, mtu=${iface.mtu}, ipv4=${iface.ipv4Address ?: "-"}, ipv6=${iface.ipv6Address ?: "-"}")
            }
        }
        appendLine()
        appendLine("Upstream Status:")
        appendLine("  Cellular=${snapshot.upstream.hasCellular}, WiFi=${snapshot.upstream.hasWifi}, VPN=${snapshot.upstream.isVpnActive}, Validated=${snapshot.upstream.isValidated}")
        snapshot.upstream.privateDnsHost?.let { appendLine("  Private DNS : $it") }
    }
}
