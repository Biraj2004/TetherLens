package dev.biraj.tetherlens.model

import androidx.compose.runtime.Immutable

@Immutable
data class UsbStateSnapshot(
    val connected: Boolean = false,
    val configured: Boolean = false,
    val hostConnected: Boolean = false,
    val dataUnlocked: Boolean = false,
    val mtp: Boolean = false,
    val ptp: Boolean = false,
    val rndis: Boolean = false,
    val ncm: Boolean = false,
    val adb: Boolean = false,
    val rawExtrasSummary: String = "No USB broadcast received yet"
) {
    val activeGadgetLabel: String
        get() = buildList {
            if (rndis) add("RNDIS")
            if (ncm) add("CDC-NCM")
            if (mtp) add("MTP")
            if (ptp) add("PTP")
            if (adb) add("ADB")
            if (isEmpty() && connected) add("Charging only")
        }.joinToString(" + ").ifEmpty { "Disconnected" }
}

@Immutable
data class TetheringInterfaceInfo(
    val name: String,
    val isUp: Boolean,
    val mtu: Int,
    val ipv4Address: String?,
    val ipv6Address: String?
)

@Immutable
data class UpstreamSnapshot(
    val hasCellular: Boolean = false,
    val hasWifi: Boolean = false,
    val isVpnActive: Boolean = false,
    val isValidated: Boolean = false,
    val privateDnsHost: String? = null
)

enum class VerdictCode {
    TETHER_ACTIVE,
    GADGET_STUCK_MTP,
    GADGET_STUCK_CHARGING,
    NO_UPSTREAM,
    VPN_CONFLICT,
    USB_NOT_CONFIGURED,
    NO_USB
}

enum class FaultOwner(val label: String) {
    NONE("Link Healthy"),
    PHONE_OS("Phone OS / Carrier"),
    CABLE_OR_PORT("Cable / USB Port"),
    UPSTREAM_OR_VPN("Data / VPN Routing"),
    WAITING("Waiting for Cable")
}

@Immutable
data class RootCauseVerdict(
    val code: VerdictCode,
    val faultOwner: FaultOwner,
    val headline: String,
    val summary: String,
    val primaryActionHint: String,
    val canOfferShizukuFix: Boolean
)

@Immutable
data class ShizukuStatus(
    val isInstalled: Boolean = false,
    val isBinderAlive: Boolean = false,
    val hasPermission: Boolean = false,
    val uid: Int = -1,
    val lastActionMessage: String? = null,
    val isExecuting: Boolean = false
)

@Immutable
data class DiagnosticSnapshot(
    val usb: UsbStateSnapshot = UsbStateSnapshot(),
    val interfaces: List<TetheringInterfaceInfo> = emptyList(),
    val upstream: UpstreamSnapshot = UpstreamSnapshot(),
    val verdict: RootCauseVerdict,
    val userMarkedTetherAttempt: Boolean = false,
    val lastRefreshedEpochMs: Long = 0L
)

enum class OemBrand(val displayName: String) {
    VIVO("Vivo / iQOO"),
    OPPO_REALME_ONEPLUS("OPPO / Realme / OnePlus"),
    SAMSUNG("Samsung One UI"),
    XIAOMI("Xiaomi / Redmi / POCO"),
    PIXEL_STOCK("Pixel / Stock Android")
}

enum class GuideTrack(val label: String) {
    PHONE("Phone Steps"),
    LAPTOP("Laptop / PC Steps")
}

@Immutable
data class GuideStep(
    val id: String,
    val title: String,
    val detail: String,
    val shortcutAction: GuideShortcut? = null
)

enum class GuideShortcut(val buttonLabel: String) {
    OPEN_USB_PREFS("Open USB Preferences"),
    OPEN_TETHER_SETTINGS("Open Tethering Settings"),
    OPEN_MOBILE_DATA("Open SIM & Mobile Data"),
    OPEN_VPN_SETTINGS("Open VPN Settings"),
    OPEN_DEV_OPTIONS("Open Developer Options")
}
