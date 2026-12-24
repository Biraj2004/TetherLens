package dev.biraj.tetherlens.shizuku

import androidx.annotation.Keep

/**
 * Runs inside Shizuku's privileged shell process (UID 2000) ONLY when the user explicitly installs
 * and authorizes Shizuku. Strictly limited to querying/switching standard Android USB functions.
 */
@Keep
class UsbBridgeService : IUsbBridgeService.Stub() {

    override fun getUsbFunctions(): String {
        return runCatching {
            val proc = ProcessBuilder("svc", "usb", "getFunctions")
                .redirectErrorStream(true)
                .start()
            val out = proc.inputStream.bufferedReader().use { it.readText().trim() }
            proc.waitFor()
            out.ifEmpty { "charging" }
        }.getOrElse { "error: ${it.message}" }
    }

    override fun setUsbFunction(functionName: String): Int {
        // Strict allow-list: only standard non-destructive USB gadget modes
        if (functionName !in setOf("rndis", "ncm", "mtp", "")) {
            return -1
        }
        return runCatching {
            val cmd = if (functionName.isEmpty()) {
                listOf("svc", "usb", "setFunctions")
            } else {
                listOf("svc", "usb", "setFunctions", functionName)
            }
            val proc = ProcessBuilder(cmd)
                .redirectErrorStream(true)
                .start()
            proc.waitFor()
        }.getOrElse { -2 }
    }

    override fun destroy() {
        System.exit(0)
    }
}
