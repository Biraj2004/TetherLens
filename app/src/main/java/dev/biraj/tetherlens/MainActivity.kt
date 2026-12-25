package dev.biraj.tetherlens

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import dev.biraj.tetherlens.core.SettingsNavigator
import dev.biraj.tetherlens.core.ShortcutLaunchOutcome
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.GuideShortcut
import dev.biraj.tetherlens.ui.components.LightReflectionBackdrop
import dev.biraj.tetherlens.ui.components.TetherLensAnchoredTabBar
import dev.biraj.tetherlens.ui.components.UsbPreferencesHelperSheet
import dev.biraj.tetherlens.ui.navigation.BridgeRoute
import dev.biraj.tetherlens.ui.navigation.DiagnoseRoute
import dev.biraj.tetherlens.ui.navigation.GuidesRoute
import dev.biraj.tetherlens.ui.navigation.InfoRoute
import dev.biraj.tetherlens.ui.navigation.TopLevelBackStack
import dev.biraj.tetherlens.ui.screens.BridgeScreen
import dev.biraj.tetherlens.ui.screens.DiagnoseScreen
import dev.biraj.tetherlens.ui.screens.GuidesScreen
import dev.biraj.tetherlens.ui.screens.InfoScreen
import dev.biraj.tetherlens.ui.theme.LocalReflectionPalette
import dev.biraj.tetherlens.ui.theme.TetherLensTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: TetherLensViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            TetherLensTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val topLevelBackStack = remember { TopLevelBackStack<Any>(DiagnoseRoute) }
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val palette = LocalReflectionPalette.current
                val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                var showUsbHelperSheet by remember { mutableStateOf(false) }

                // Refresh live wire diagnostics immediately when returning from Android Settings
                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshAll()
                }

                val showToast: (String) -> Unit = { msg ->
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                val launchShortcut: (GuideShortcut) -> Unit = { shortcut ->
                    when (SettingsNavigator.launchShortcut(this@MainActivity, shortcut)) {
                        ShortcutLaunchOutcome.OPENED_DIRECT -> Unit
                        ShortcutLaunchOutcome.REQUIRES_USB_NOTIFICATION_GUIDE -> showUsbHelperSheet = true
                        ShortcutLaunchOutcome.FAILED -> showToast("Could not open ${shortcut.buttonLabel} on this ROM.")
                    }
                }

                LightReflectionBackdrop {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Surface(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.glassSurfaceElevated,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(1.dp, palette.bezelRim),
                                    shadowElevation = 6.dp
                                ) {
                                    Text(
                                        text = data.visuals.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        },
                        bottomBar = {
                            TetherLensAnchoredTabBar(
                                currentRoute = topLevelBackStack.topLevelKey,
                                onSelectRoute = { route -> topLevelBackStack.addTopLevel(route) }
                            )
                        }
                    ) { innerPadding ->
                        // Instant 0ms transitions between top-level peer tabs
                        NavDisplay(
                            backStack = topLevelBackStack.backStack,
                            transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                            popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                            predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                            onBack = {
                                if (topLevelBackStack.backStack.size > 1) {
                                    topLevelBackStack.removeLast()
                                } else {
                                    finish()
                                }
                            },
                            entryProvider = entryProvider {
                                entry<DiagnoseRoute> {
                                    DiagnoseScreen(
                                        uiState = uiState,
                                        contentPadding = innerPadding,
                                        onRefresh = { viewModel.refreshAll() },
                                        onToggleTetherAttempted = { viewModel.toggleUserMarkedTetherAttempt() },
                                        onOpenGuides = { topLevelBackStack.addTopLevel(GuidesRoute) },
                                        onOpenBridge = { topLevelBackStack.addTopLevel(BridgeRoute) },
                                        onLaunchShortcut = launchShortcut
                                    )
                                }
                                entry<GuidesRoute> {
                                    GuidesScreen(
                                        uiState = uiState,
                                        contentPadding = innerPadding,
                                        onSelectTrack = viewModel::selectTrack,
                                        onSelectBrand = viewModel::selectBrand,
                                        onLaunchShortcut = launchShortcut
                                    )
                                }
                                entry<BridgeRoute> {
                                    BridgeScreen(
                                        uiState = uiState,
                                        contentPadding = innerPadding,
                                        onRequestShizukuPermission = viewModel::requestShizukuPermission,
                                        onTriggerShizukuSwitch = viewModel::triggerShizukuSwitch,
                                        onSelectPreferredMode = viewModel::setPreferredShizukuMode,
                                        onBuildReport = viewModel::buildShareReport,
                                        onShowMessage = showToast
                                    )
                                }
                                entry<InfoRoute> {
                                    InfoScreen(
                                        contentPadding = innerPadding,
                                        onShowMessage = showToast
                                    )
                                }
                            }
                        )
                    }

                    // Soft status-bar fade scrim so scrolling cards never clash with clock/battery icons
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(statusBarTopPadding + 14.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.backdropTop.copy(alpha = 0.96f),
                                        palette.backdropTop.copy(alpha = 0.80f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    if (showUsbHelperSheet) {
                        UsbPreferencesHelperSheet(
                            detectedBrandName = GuideContent.detectDefaultBrand(Build.MANUFACTURER).displayName,
                            onDismiss = { showUsbHelperSheet = false },
                            onOpenTethering = {
                                if (!SettingsNavigator.openTetheringSettings(this@MainActivity)) {
                                    showToast("Could not open Tethering settings.")
                                }
                            },
                            onOpenConnectedDevices = {
                                if (!SettingsNavigator.openConnectedDevicesFallback(this@MainActivity)) {
                                    showToast("Could not open Connected Devices.")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
