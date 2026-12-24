package dev.biraj.tetherlens.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import dev.biraj.tetherlens.BuildConfig
import dev.biraj.tetherlens.model.ShizukuStatus
import dev.biraj.tetherlens.shizuku.IUsbBridgeService
import dev.biraj.tetherlens.shizuku.UsbBridgeService
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku

class ShizukuBridge(private val context: Context) {

    companion object {
        private const val SHIZUKU_PKG = "moe.shizuku.privileged.api"
        private const val REQ_CODE = 2048
    }

    private val _status = MutableStateFlow(ShizukuStatus())
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    private val binderListener = Shizuku.OnBinderReceivedListener { refreshStatus() }
    private val binderDeadListener = Shizuku.OnBinderDeadListener { refreshStatus() }
    private val permListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQ_CODE) {
            _status.update {
                it.copy(
                    hasPermission = grantResult == PackageManager.PERMISSION_GRANTED,
                    lastActionMessage = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        "Shizuku permission granted."
                    } else {
                        "Shizuku permission denied."
                    }
                )
            }
            refreshStatus()
        }
    }

    fun register() {
        Shizuku.addBinderReceivedListenerSticky(binderListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permListener)
        refreshStatus()
    }

    fun unregister() {
        Shizuku.removeBinderReceivedListener(binderListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permListener)
    }

    fun refreshStatus() {
        val installed = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(SHIZUKU_PKG, 0)
            true
        }.getOrDefault(false)

        val binderAlive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val hasPerm = if (binderAlive) {
            runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)
        } else {
            false
        }
        val uid = if (binderAlive) runCatching { Shizuku.getUid() }.getOrDefault(-1) else -1

        _status.update {
            it.copy(
                isInstalled = installed,
                isBinderAlive = binderAlive,
                hasPermission = hasPerm,
                uid = uid
            )
        }
    }

    fun requestPermission() {
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            _status.update { it.copy(lastActionMessage = "Start the Shizuku service first.") }
            return
        }
        if (Shizuku.isPreV11()) {
            _status.update { it.copy(lastActionMessage = "Please update Shizuku to v11+.") }
            return
        }
        Shizuku.requestPermission(REQ_CODE)
    }

    suspend fun switchUsbFunction(functionName: String): Boolean = withContext(Dispatchers.IO) {
        refreshStatus()
        val current = _status.value
        if (!current.isBinderAlive || !current.hasPermission) {
            _status.update { it.copy(lastActionMessage = "Shizuku binder is inactive or permission missing.") }
            return@withContext false
        }

        _status.update { it.copy(isExecuting = true, lastActionMessage = "Binding Shizuku bridge for $functionName...") }

        val args = Shizuku.UserServiceArgs(
            ComponentName(context.packageName, UsbBridgeService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("usb_bridge")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

        val deferred = CompletableDeferred<IUsbBridgeService?>()
        val conn = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                deferred.complete(if (binder != null && binder.pingBinder()) IUsbBridgeService.Stub.asInterface(binder) else null)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                if (!deferred.isCompleted) deferred.complete(null)
            }
        }

        try {
            Shizuku.bindUserService(args, conn)
            val svc = withTimeoutOrNull(5000L) { deferred.await() }
            if (svc == null) {
                _status.update {
                    it.copy(
                        isExecuting = false,
                        lastActionMessage = "Timed out binding Shizuku user service."
                    )
                }
                return@withContext false
            }

            val code = svc.setUsbFunction(functionName)
            val active = runCatching { svc.usbFunctions }.getOrDefault("")
            runCatching { Shizuku.unbindUserService(args, conn, true) }

            val ok = code == 0
            _status.update {
                it.copy(
                    isExecuting = false,
                    lastActionMessage = if (ok) {
                        "Requested '$functionName' (current: $active). Windows/Mac should detect the adapter in ~3s."
                    } else {
                        "svc usb returned exit code $code (current: $active)."
                    }
                )
            }
            ok
        } catch (t: Throwable) {
            runCatching { Shizuku.unbindUserService(args, conn, true) }
            _status.update {
                it.copy(
                    isExecuting = false,
                    lastActionMessage = "Shizuku bridge error: ${t.message}"
                )
            }
            false
        }
    }
}
