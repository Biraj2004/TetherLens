package dev.biraj.tetherlens.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.model.OemBrand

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

    fun openShortcut(context: Context, shortcut: GuideShortcut): Boolean = when (shortcut) {
        GuideShortcut.OPEN_TETHER_SETTINGS -> openTetheringSettings(context)
        GuideShortcut.OPEN_USB_PREFS -> openUsbPreferences(context)
        GuideShortcut.OPEN_MOBILE_DATA -> openMobileDataSettings(context)
        GuideShortcut.OPEN_VPN_SETTINGS -> openVpnSettings(context)
        GuideShortcut.OPEN_DEV_OPTIONS -> openDeveloperOptions(context)
    }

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

    internal fun buildUsbPreferencesTargets(): List<SettingsTarget> = listOf(
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$UsbDetailsActivity"),
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$ConnectedDeviceDashboardActivity"),
        SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$UsbSettingsActivity"),
        SettingsTarget(action = Settings.ACTION_SETTINGS)
    )

    internal fun buildMobileDataTargets(brand: OemBrand): List<SettingsTarget> = buildList {
        when (brand) {
            OemBrand.VIVO -> {
                // Opens OriginOS / Funtouch OS native SIM cards & mobile network screen instead of legacy AOSP dialog
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$MobileNetworkListActivity"))
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.android.settings.Settings\$NetworkDashboardActivity"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
            }
            OemBrand.SAMSUNG -> {
                add(SettingsTarget(pkg = "com.android.settings", cls = "com.samsung.android.settings.Settings\$ConnectionsSettingsActivity"))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
            }
            OemBrand.OPPO_REALME_ONEPLUS -> {
                add(SettingsTarget(pkg = "com.oplus.wirelesssettings", cls = "com.oplus.wirelesssettings.WirelessSettingsActivity"))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
            }
            OemBrand.XIAOMI -> {
                add(SettingsTarget(pkg = "com.android.phone", cls = "com.android.phone.settings.MobileNetworkSettings"))
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
            }
            OemBrand.PIXEL_STOCK -> {
                add(SettingsTarget(action = "android.settings.MOBILE_NETWORK_LIST"))
                add(SettingsTarget(action = Settings.ACTION_WIRELESS_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                add(SettingsTarget(action = Settings.ACTION_DATA_ROAMING_SETTINGS))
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

    fun openUsbPreferences(context: Context): Boolean {
        return launchFirstResolving(context, buildUsbPreferencesTargets().map { it.toIntent() })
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
                if (resolved != null && resolved.exported) {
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
