package dev.biraj.tetherlens.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.ContextCompat
import dev.biraj.tetherlens.model.TetheringInterfaceInfo
import dev.biraj.tetherlens.model.UpstreamSnapshot
import dev.biraj.tetherlens.model.UsbStateSnapshot
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.NetworkInterface

class DeviceProbe(private val context: Context) {

    companion object {
        private const val ACTION_USB_STATE = "android.hardware.usb.action.USB_STATE"
    }

    fun readUsbState(): UsbStateSnapshot {
        val sticky = ContextCompat.registerReceiver(
            context,
            null,
            IntentFilter(ACTION_USB_STATE),
            ContextCompat.RECEIVER_EXPORTED
        )
        return parseUsbIntent(sticky)
    }

    fun parseUsbIntent(intent: Intent?): UsbStateSnapshot {
        if (intent == null) return UsbStateSnapshot()
        val connected = intent.getBooleanExtra("connected", false)
        val configured = intent.getBooleanExtra("configured", false)
        val hostConnected = intent.getBooleanExtra("host_connected", false)
        val unlocked = intent.getBooleanExtra("unlocked", false)
        val mtp = intent.getBooleanExtra("mtp", false)
        val ptp = intent.getBooleanExtra("ptp", false)
        val rndis = intent.getBooleanExtra("rndis", false)
        val ncm = intent.getBooleanExtra("ncm", false)
        val adb = intent.getBooleanExtra("adb", false)

        val keys = intent.extras?.keySet()?.sorted()?.joinToString(", ") { k ->
            val v = @Suppress("DEPRECATION") intent.extras?.get(k)
            "$k=$v"
        } ?: "none"

        return UsbStateSnapshot(
            connected = connected,
            configured = configured,
            hostConnected = hostConnected,
            dataUnlocked = unlocked,
            mtp = mtp,
            ptp = ptp,
            rndis = rndis,
            ncm = ncm,
            adb = adb,
            rawExtrasSummary = keys
        )
    }

    fun observeUsbState(onChanged: (UsbStateSnapshot) -> Unit): () -> Unit {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                onChanged(parseUsbIntent(intent))
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(ACTION_USB_STATE),
            ContextCompat.RECEIVER_EXPORTED
        )
        return {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun readTetheringInterfaces(): List<TetheringInterfaceInfo> {
        val result = mutableListOf<TetheringInterfaceInfo>()
        runCatching {
            val all = NetworkInterface.getNetworkInterfaces() ?: return@runCatching
            for (iface in all) {
                val name = iface.name ?: continue
                if (!name.startsWith("rndis") && !name.startsWith("usb") && !name.startsWith("ncm")) {
                    continue
                }
                var v4: String? = null
                var v6: String? = null
                for (addr in iface.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        v4 = addr.hostAddress
                    } else if (addr is Inet6Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                        v6 = addr.hostAddress?.substringBefore('%')
                    }
                }
                result += TetheringInterfaceInfo(
                    name = name,
                    isUp = runCatching { iface.isUp }.getOrDefault(false),
                    mtu = runCatching { iface.mtu }.getOrDefault(0),
                    ipv4Address = v4,
                    ipv6Address = v6
                )
            }
        }
        return result.sortedBy { it.name }
    }

    fun readUpstreamSnapshot(): UpstreamSnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return UpstreamSnapshot()

        var hasCell = false
        var hasWifi = false
        var hasVpn = false
        var validated = false
        var privateDns: String? = null

        runCatching {
            @Suppress("DEPRECATION")
            val networks = cm.allNetworks
            for (net in networks) {
                val caps = cm.getNetworkCapabilities(net) ?: continue
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) hasCell = true
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) hasWifi = true
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) hasVpn = true
                if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) validated = true
            }
            val active = cm.activeNetwork
            if (active != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                privateDns = cm.getLinkProperties(active)?.privateDnsServerName
            }
        }

        return UpstreamSnapshot(
            hasCellular = hasCell,
            hasWifi = hasWifi,
            isVpnActive = hasVpn,
            isValidated = validated,
            privateDnsHost = privateDns
        )
    }
}
