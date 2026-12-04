package com.gfxgamerlab.framemaxpro.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.DashboardHeader
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.HeroStatusCard
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.LiveFpsSparklineCard
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.NewUpdateDialog
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.QuickAccessGrid
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.ToolsSection
import com.gfxgamerlab.framemaxpro.ui.screens.dashboard.components.WhatsNewDialog

/**
 * Pure, stateless screen for Dashboard telemetry and navigation.
 * Accepts immutable [DashboardUiState] and dispatches [DashboardUiEvent] actions.
 * Employs LazyColumn with explicit stable keys for 120Hz smooth scrolling.
 */
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onEvent: (DashboardUiEvent) -> Unit,
    onNavigateToAppearance: () -> Unit,
    onNavigateToOverlayCustomization: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToPerformance: () -> Unit,
    onNavigateToThermalDiagnostics: () -> Unit,
    onNavigateToSessionLogs: () -> Unit,
    onNavigateToAdvancedTweaks: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Documented reason: Triggers entrance fade and slide animation after first composition pass.
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        contentVisible = true
    }

    val isWhatsNewVisible = uiState.whatsNewInfo != null
    val isUpdateDialogVisible = uiState.whatsNewInfo == null && uiState.availableUpdateInfo != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (isWhatsNewVisible || isUpdateDialogVisible) Modifier.blur(10.dp) else Modifier)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header
        DashboardHeader(
            onNavigateToAbout = onNavigateToAbout
        )

        AnimatedVisibility(
            visible = contentVisible,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 8 },
            label = "dashboardContentAnim",
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // 1. Hero Status Card
                item(key = "hero_status_card") {
                    HeroStatusCard(
                        uiState = uiState,
                        onStartOverlay = { onEvent(DashboardUiEvent.StartOverlay) },
                        onStopOverlay = { onEvent(DashboardUiEvent.StopOverlay) },
                        onNavigateToPermissions = onNavigateToPermissions
                    )
                }

                // 2. Live Metrics Section (Only FPS card with oscilloscope curve)
                item(key = "live_metrics_card") {
                    LiveFpsSparklineCard(
                        fpsHistory = uiState.fpsHistory,
                        stats = uiState.fpsStats
                    )
                }

                // 3. Quick Access 2x2 Grid (Metrics, Theme, Performance, Shizuku)
                item(key = "quick_access_grid") {
                    QuickAccessGrid(
                        isShizukuReady = uiState.isShizukuReady,
                        onNavigateToOverlayCustomization = onNavigateToOverlayCustomization,
                        onNavigateToAppearance = onNavigateToAppearance,
                        onNavigateToPerformance = onNavigateToPerformance,
                        onNavigateToPermissions = onNavigateToPermissions,
                        onNavigateToAdvancedTweaks = onNavigateToAdvancedTweaks
                    )
                }

                // 4. Tools Section (Thermal diagnostics, Session logs)
                item(key = "tools_section") {
                    ToolsSection(
                        onNavigateToThermalDiagnostics = onNavigateToThermalDiagnostics,
                        onNavigateToSessionLogs = onNavigateToSessionLogs
                    )
                }
            }
        }

        // Post-Update What's New Dialog
        uiState.whatsNewInfo?.let { info ->
            WhatsNewDialog(
                info = info,
                onDismiss = { onEvent(DashboardUiEvent.DismissWhatsNew) },
                onActionClick = { actionId ->
                    if (actionId == "execution_center") {
                        onEvent(DashboardUiEvent.DismissWhatsNew)
                        onNavigateToAbout()
                    }
                }
            )
        }

        // New Update Available Dialog (shown only when What's New is not visible)
        if (uiState.whatsNewInfo == null) {
            uiState.availableUpdateInfo?.let { updateInfo ->
                NewUpdateDialog(
                    updateInfo = updateInfo,
                    onViewUpdate = {
                        onOpenUrl(updateInfo.downloadUrl)
                        onEvent(DashboardUiEvent.DismissNewUpdate(skipVersion = false))
                    },
                    onLater = {
                        onEvent(DashboardUiEvent.DismissNewUpdate(skipVersion = false))
                    },
                    onSkipVersion = {
                        onEvent(DashboardUiEvent.DismissNewUpdate(skipVersion = true))
                    },
                    onDismiss = {
                        onEvent(DashboardUiEvent.DismissNewUpdate(skipVersion = false))
                    }
                )
            }
        }
    }
}
