package dev.biraj.tetherlens.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.model.OemBrand

enum class ShortcutLaunchOutcome {
    OPENED_DIRECT,
    REQUIRES_USB_NOTIFICATION_GUIDE,
    FAILED
}

internal data class SettingsTarget(
    val action: String? = null,
    val pkg: String? = null,
    val cls: String? = null
) {
    fun toIntent(): Intent = Intent().apply {
        if (action != null) setAction(action)
        if (pkg != null && cls != null) component = ComponentName(pkg, cls)
    }

    val descriptor: String
        get() = when {
            pkg != null && cls != null -> "$pkg/$cls"
            action != null -> action
            else -> ""
        }
}

object SettingsNavigator {

    fun launchShortcut(context: Context, shortcut: GuideShortcut): ShortcutLaunchOutcome = when (shortcut) {
        GuideShortcut.OPEN_TETHER_SETTINGS ->
            if (openTetheringSettings(context)) ShortcutLaunchOutcome.OPENED_DIRECT else ShortcutLaunchOutcome.FAILED
        GuideShortcut.OPEN_USB_PREFS ->
            openUsbPreferencesWithOutcome(context)
        GuideShortcut.OPEN_MOBILE_DATA ->
            if (openMobileDataSettings(context)) ShortcutLaunchOutcome.OPENED_DIRECT else ShortcutLaunchOutcome.FAILED
        GuideShortcut.OPEN_VPN_SETTINGS ->
            if (openVpnSettings(context)) ShortcutLaunchOutcome.OPENED_DIRECT else ShortcutLaunchOutcome.FAILED
        GuideShortcut.OPEN_DEV_OPTIONS ->
            if (openDeveloperOptions(context)) ShortcutLaunchOutcome.OPENED_DIRECT else ShortcutLaunchOutcome.FAILED
    }

    fun openShortcut(context: Context, shortcut: GuideShortcut): Boolean =
        launchShortcut(context, shortcut) == ShortcutLaunchOutcome.OPENED_DIRECT

    internal fun buildTetheringTargets(brand: OemBrand): List<SettingsTarget> = buildList {
        when (brand) {
            OemBrand.VIVO -> {
                add(SettingsTarget(action = "android.settings.VIVO_TETHER_SETTINGS"))
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$VivoTetherSettingsActivity"))
            }
            OemBrand.OPPO_REALME_ONEPLUS -> {
                add(SettingsTarget(action = "android.settings.TETHER_SETTINGS"))
                add(SettingsTarget(pkg = "com.oplus.wirelesssettings", cls = "com.oplus.wirelesssettings.WirelessSettingsActivity"))
            }
            else -> Unit
        }
        add(SettingsTarget(action = "android.settings.TETHER_SETTINGS"))
        add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.TetherSettings"))
        add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
    }

    /**
     * Direct "Use USB for" dialog components (guarded by MANAGE_USB on most Android 9-16 builds).
     */
    internal fun buildUsbPreferencesTargets(): List<SettingsTarget> = listOf(
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$UsbDetailsActivity"),
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.connecteddevice.usb.UsbModeChooserActivity"),
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.deviceinfo.UsbModeChooserActivity")
    )

    internal fun buildConnectedDevicesFallbackTargets(): List<SettingsTarget> = listOf(
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$ConnectedDeviceDashboardActivity"),
        SettingsTarget(action = "android.settings.STORAGE_USB_SETTINGS"),
        SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS),
        SettingsTarget(action = Settings.ACTION_SETTINGS)
    )

    /**
     * Ordered per-OEM mobile network & SIM settings cascade so OEM skins open native UI instead of generic AOSP sub-screens.
     */
    internal fun buildMobileDataTargets(brand: OemBrand): List<SettingsTarget> = buildList {
        when (brand) {
            OemBrand.VIVO -> {
                // Opens OriginOS / Funtouch OS native Network & Internet / Mobile network hub first
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$NetworkDashboardActivity"))
                add(SettingsTarget(action = "android.settings.SIM_SETTINGS"))
                add(SettingsTarget(action = "android.settings.MANAGE_ALL_SIM_PROFILES_SETTINGS"))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
            }
            OemBrand.SAMSUNG -> {
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.simcardmanager.SimCardManagerSettings"))
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$ConnectionsSettingsActivity"))
                add(SettingsTarget(action = "android.settings.SIM_SETTINGS"))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
            }
            OemBrand.OPPO_REALME_ONEPLUS -> {
                add(SettingsTarget(pkg = "com.oplus.wirelesssettings", cls = "com.oplus.wirelesssettings.SimAndMobileNetworkActivity"))
                add(SettingsTarget(pkg = "com.oplus.wirelesssettings", cls = "com.oplus.wirelesssettings.OppoWirelessSettingsActivity"))
                add(SettingsTarget(pkg = "com.oplus.wirelesssettings", cls = "com.oplus.wirelesssettings.WirelessSettingsActivity"))
                add(SettingsTarget(pkg = "com.coloros.wirelesssettings", cls = "com.coloros.wirelesssettings.SimAndMobileNetworkActivity"))
                add(SettingsTarget(action = "android.settings.SIM_SETTINGS"))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
            }
            OemBrand.XIAOMI -> {
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.DualCardSettings"))
                add(SettingsTarget(pkg = "com.android.phone", cls = "com.android.phone.MobileNetworkSettings"))
                add(SettingsTarget(pkg = "com.android.phone", cls = "com.android.phone.settings.MobileNetworkSettings"))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_SETTINGS"))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
            }
            OemBrand.PIXEL_STOCK -> {
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$NetworkDashboardActivity"))
                add(SettingsTarget(action = "android.settings.MANAGE_ALL_SIM_PROFILES_SETTINGS"))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = "android.settings.SIM_SETTINGS"))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
            }
        }
    }

    internal fun buildVpnTargets(): List<SettingsTarget> = listOf(
        SettingsTarget(action = Settings.ACTION_VPN_SETTINGS),
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$VpnSettingsActivity"),
        SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS)
    )

    fun openTetheringSettings(context: Context): Boolean {
        val brand = GuideContent.detectDefaultBrand(Build.MANUFACTURER)
        return launchFirstResolving(context, buildTetheringTargets(brand).map { it.toIntent() })
    }

    fun openUsbPreferencesWithOutcome(context: Context): ShortcutLaunchOutcome {
        if (launchFirstResolving(context, buildUsbPreferencesTargets().map { it.toIntent() })) {
            return ShortcutLaunchOutcome.OPENED_DIRECT
        }
        return ShortcutLaunchOutcome.REQUIRES_USB_NOTIFICATION_GUIDE
    }

    fun openUsbPreferences(context: Context): Boolean {
        return launchFirstResolving(context, buildUsbPreferencesTargets().map { it.toIntent() })
    }

    fun openConnectedDevicesFallback(context: Context): Boolean {
        return launchFirstResolving(context, buildConnectedDevicesFallbackTargets().map { it.toIntent() })
    }

    fun openMobileDataSettings(context: Context): Boolean {
        val brand = GuideContent.detectDefaultBrand(Build.MANUFACTURER)
        return launchFirstResolving(context, buildMobileDataTargets(brand).map { it.toIntent() })
    }

    fun openVpnSettings(context: Context): Boolean {
        return launchFirstResolving(context, buildVpnTargets().map { it.toIntent() })
    }

    fun openDeveloperOptions(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
            Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
        )
        return launchFirstResolving(context, candidates)
    }

    fun openShizukuOrStore(context: Context): Boolean {
        val pm = context.packageManager
        val launch = pm.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return runCatching { context.startActivity(launch); true }.getOrDefault(false)
        }
        return openExternalUrl(context, "https://shizuku.rikka.app/")
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    private fun launchFirstResolving(context: Context, intents: List<Intent>): Boolean {
        for (raw in intents) {
            val intent = Intent(raw).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val launched = runCatching {
                val resolved = intent.resolveActivityInfo(context.packageManager, 0)
                val hasPerm = resolved?.permission == null ||
                    context.checkSelfPermission(resolved.permission) == PackageManager.PERMISSION_GRANTED
                if (resolved != null && resolved.exported && hasPerm) {
                    context.startActivity(intent)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
            if (launched) return true
        }
        return false
    }
}
