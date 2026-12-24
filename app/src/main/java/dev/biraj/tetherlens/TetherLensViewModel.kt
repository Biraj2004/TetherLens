package dev.biraj.tetherlens

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.biraj.tetherlens.core.DeviceProbe
import dev.biraj.tetherlens.core.ShizukuBridge
import dev.biraj.tetherlens.core.UsbTetherAnalyzer
import dev.biraj.tetherlens.model.DiagnosticSnapshot
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideTrack
import dev.biraj.tetherlens.model.OemBrand
import dev.biraj.tetherlens.model.ShizukuStatus
import dev.biraj.tetherlens.model.UsbStateSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TetherLensUiState(
    val diagnostic: DiagnosticSnapshot = DiagnosticSnapshot(
        verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(),
            interfaces = emptyList(),
            upstream = dev.biraj.tetherlens.model.UpstreamSnapshot(),
            userMarkedTetherAttempt = false
        )
    ),
    val shizuku: ShizukuStatus = ShizukuStatus(),
    val selectedBrand: OemBrand = GuideContent.detectDefaultBrand(Build.MANUFACTURER),
    val selectedTrack: GuideTrack = GuideTrack.PHONE,
    val completedStepIds: Set<String> = emptySet(),
    val preferredShizukuMode: String = "rndis",
    val statusToast: String? = null
)

class TetherLensViewModel(application: Application) : AndroidViewModel(application) {

    private val probe = DeviceProbe(application)
    private val shizukuBridge = ShizukuBridge(application)

    private val _uiState = MutableStateFlow(TetherLensUiState())
    val uiState: StateFlow<TetherLensUiState> = _uiState.asStateFlow()

    private var unregisterUsb: (() -> Unit)? = null
    private var lastUsb: UsbStateSnapshot = probe.readUsbState()
    private var attemptedTether: Boolean = false

    init {
        shizukuBridge.register()
        viewModelScope.launch {
            shizukuBridge.status.collect { st ->
                _uiState.update { it.copy(shizuku = st) }
            }
        }
        unregisterUsb = probe.observeUsbState { usb ->
            lastUsb = usb
            refreshAll()
        }
        refreshAll()
        viewModelScope.launch {
            while (true) {
                delay(2500L)
                refreshAll(silent = true)
            }
        }
    }

    fun refreshAll(silent: Boolean = false) {
        val usb = if (!silent) probe.readUsbState().also { lastUsb = it } else lastUsb
        val ifaces = probe.readTetheringInterfaces()
        val upstream = probe.readUpstreamSnapshot()
        val verdict = UsbTetherAnalyzer.analyze(usb, ifaces, upstream, attemptedTether)

        _uiState.update { state ->
            state.copy(
                diagnostic = DiagnosticSnapshot(
                    usb = usb,
                    interfaces = ifaces,
                    upstream = upstream,
                    verdict = verdict,
                    userMarkedTetherAttempt = attemptedTether,
                    lastRefreshedEpochMs = System.currentTimeMillis()
                )
            )
        }
        if (!silent) {
            shizukuBridge.refreshStatus()
        }
    }

    fun toggleUserMarkedTetherAttempt() {
        attemptedTether = !attemptedTether
        refreshAll()
    }

    fun selectBrand(brand: OemBrand) {
        _uiState.update { it.copy(selectedBrand = brand) }
    }

    fun selectTrack(track: GuideTrack) {
        _uiState.update { it.copy(selectedTrack = track) }
    }

    fun toggleStepChecked(stepId: String) {
        _uiState.update { state ->
            val next = if (stepId in state.completedStepIds) {
                state.completedStepIds - stepId
            } else {
                state.completedStepIds + stepId
            }
            state.copy(completedStepIds = next)
        }
    }

    fun setPreferredShizukuMode(mode: String) {
        _uiState.update { it.copy(preferredShizukuMode = mode) }
    }

    fun requestShizukuPermission() {
        shizukuBridge.requestPermission()
    }

    fun triggerShizukuSwitch(mode: String = _uiState.value.preferredShizukuMode) {
        viewModelScope.launch {
            shizukuBridge.switchUsbFunction(mode)
            delay(1800L)
            refreshAll()
        }
    }

    fun buildShareReport(): String = UsbTetherAnalyzer.formatDiagnosticReport(
        snapshot = _uiState.value.diagnostic,
        manufacturer = Build.MANUFACTURER,
        model = Build.MODEL,
        androidRelease = Build.VERSION.RELEASE,
        appVersion = BuildConfig.VERSION_NAME
    )

    override fun onCleared() {
        super.onCleared()
        unregisterUsb?.invoke()
        shizukuBridge.unregister()
    }
}
