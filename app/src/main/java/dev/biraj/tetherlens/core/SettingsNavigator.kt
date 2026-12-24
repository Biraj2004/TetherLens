package dev.biraj.tetherlens.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import dev.biraj.tetherlens.model.GuideShortcut

object SettingsNavigator {

    fun openShortcut(context: Context, shortcut: GuideShortcut): Boolean = when (shortcut) {
        GuideShortcut.OPEN_TETHER_SETTINGS -> openTetheringSettings(context)
        GuideShortcut.OPEN_USB_PREFS -> openUsbPreferences(context)
        GuideShortcut.OPEN_MOBILE_DATA -> openMobileDataSettings(context)
        GuideShortcut.OPEN_VPN_SETTINGS -> openVpnSettings(context)
        GuideShortcut.OPEN_DEV_OPTIONS -> openDeveloperOptions(context)
    }

    fun openTetheringSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent("android.settings.TETHER_SETTINGS"),
            Intent().setComponent(ComponentName("com.android.settings", "com.android.settings.TetherSettings")),
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        )
        return launchFirstResolving(context, candidates)
    }

    fun openUsbPreferences(context: Context): Boolean {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName("com.android.settings", "com.android.settings.Settings\$UsbDetailsActivity")
            ),
            Intent().setComponent(
                ComponentName("com.android.settings", "com.android.settings.Settings\$ConnectedDeviceDashboardActivity")
            ),
            Intent(Settings.ACTION_SETTINGS)
        )
        return launchFirstResolving(context, candidates)
    }

    fun openMobileDataSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS),
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        )
        return launchFirstResolving(context, candidates)
    }

    fun openVpnSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_VPN_SETTINGS),
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        )
        return launchFirstResolving(context, candidates)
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
                if (intent.resolveActivity(context.packageManager) != null) {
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
