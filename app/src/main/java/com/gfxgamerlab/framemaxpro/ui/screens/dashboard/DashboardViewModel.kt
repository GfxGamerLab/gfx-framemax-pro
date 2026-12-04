package com.gfxgamerlab.framemaxpro.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gfxgamerlab.framemaxpro.metrics.MetricsEngine
import com.gfxgamerlab.framemaxpro.overlay.OverlayService
import com.gfxgamerlab.framemaxpro.overlay.OverlayServiceController
import com.gfxgamerlab.framemaxpro.repository.SettingsRepository
import com.gfxgamerlab.framemaxpro.shizuku.ShizukuManager
import com.gfxgamerlab.framemaxpro.update.AppUpdateInfo
import com.gfxgamerlab.framemaxpro.update.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val overlayServiceController: OverlayServiceController,
    private val shizukuManager: ShizukuManager,
    private val metricsEngine: MetricsEngine,
    private val settingsRepository: SettingsRepository,
    private val updateRepository: UpdateRepository
) : ViewModel() {

    private val hasOverlayPermission = MutableStateFlow(overlayServiceController.hasOverlayPermission())
    private val _whatsNewInfo = MutableStateFlow<WhatsNewInfo?>(null)
    private val _availableUpdateInfo = MutableStateFlow<AppUpdateInfo?>(null)

    init {
        checkWhatsNew()
        checkNewUpdateSilently()
        metricsEngine.setScreenOverrideModules(setOf("fps"), requesterKey = "dashboard_screen")
    }

    override fun onCleared() {
        super.onCleared()
        metricsEngine.setScreenOverrideModules(emptySet(), requesterKey = "dashboard_screen")
    }

    private fun checkWhatsNew() {
        if (WhatsNewRegistry.DEBUG_FORCE_SHOW_WHATS_NEW) {
            val currentCode = com.gfxgamerlab.framemaxpro.BuildConfig.VERSION_CODE.toLong()
            _whatsNewInfo.value = WhatsNewRegistry.getWhatsNewForVersion(currentCode)
            return
        }

        val lastSeenCode = settingsRepository.getLastSeenVersionCode()
        val currentCode = com.gfxgamerlab.framemaxpro.BuildConfig.VERSION_CODE.toLong()
        val isOnboardingDone = settingsRepository.isOnboardingCompleted.value

        if (lastSeenCode == 0L) {
            if (isOnboardingDone) {
                // Existing user updating to this build for the first time: show What's New once
                _whatsNewInfo.value = WhatsNewRegistry.getWhatsNewForVersion(currentCode)
            } else {
                // Fresh install: record baseline so new users see onboarding instead
                settingsRepository.updateLastSeenVersionCode(currentCode)
            }
        } else if (currentCode > lastSeenCode) {
            _whatsNewInfo.value = WhatsNewRegistry.getWhatsNewForVersion(currentCode)
        }
    }

    private fun checkNewUpdateSilently() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (!settingsRepository.autoUpdateCheckEnabled.value) return@launch
                val now = System.currentTimeMillis()
                val lastCheck = settingsRepository.lastUpdateCheckTime.value
                if (now - lastCheck < 6L * 60L * 60L * 1000L) return@launch

                settingsRepository.setLastUpdateCheckTime(now)
                val result = updateRepository.checkForUpdates()
                result.onSuccess { info ->
                    if (info.isUpdateAvailable) {
                        val dismissed = settingsRepository.dismissedUpdateVersion.value
                        if (!isSameVersion(info.versionName, dismissed)) {
                            _availableUpdateInfo.value = info
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun isSameVersion(remote: String, dismissed: String): Boolean {
        val cleanRemote = remote.trim().removePrefix("v").removePrefix("V")
        val cleanDismissed = dismissed.trim().removePrefix("v").removePrefix("V")
        if (cleanDismissed.isBlank()) return false
        return UpdateRepository.compareVersions(cleanRemote, cleanDismissed) == 0
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        OverlayService.isRunning,
        hasOverlayPermission,
        shizukuManager.isShizukuAvailable,
        shizukuManager.hasPermission,
        metricsEngine.fpsHistory
    ) { isRunning, hasOverlay, isShizukuAvail, hasShizukuPerm, history ->
        val stats = DashboardUtils.computeFpsStats(history)
        DashboardUiState(
            isOverlayRunning = isRunning,
            hasOverlayPermission = hasOverlay,
            isShizukuAvailable = isShizukuAvail,
            hasShizukuPermission = hasShizukuPerm,
            fpsHistory = history,
            fpsStats = stats
        )
    }.combine(_whatsNewInfo) { state, whatsNew ->
        state.copy(whatsNewInfo = whatsNew)
    }.combine(_availableUpdateInfo) { state, availableUpdate ->
        state.copy(availableUpdateInfo = availableUpdate)
    }
    .flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(
            isOverlayRunning = OverlayService.isRunning.value,
            hasOverlayPermission = overlayServiceController.hasOverlayPermission(),
            isShizukuAvailable = shizukuManager.isShizukuAvailable.value,
            hasShizukuPermission = shizukuManager.hasPermission.value,
            whatsNewInfo = _whatsNewInfo.value,
            availableUpdateInfo = _availableUpdateInfo.value
        )
    )

    fun onEvent(event: DashboardUiEvent) {
        when (event) {
            DashboardUiEvent.StartOverlay -> overlayServiceController.startOverlayService()
            DashboardUiEvent.StopOverlay -> overlayServiceController.stopOverlayService()
            DashboardUiEvent.RefreshPermissions -> refreshPermissions()
            DashboardUiEvent.DismissWhatsNew -> dismissWhatsNew()
            is DashboardUiEvent.DismissNewUpdate -> {
                val info = _availableUpdateInfo.value
                if (event.skipVersion && info != null) {
                    settingsRepository.setDismissedUpdateVersion(info.versionName)
                }
                _availableUpdateInfo.value = null
            }
        }
    }

    private fun dismissWhatsNew() {
        _whatsNewInfo.value = null
        val currentCode = com.gfxgamerlab.framemaxpro.BuildConfig.VERSION_CODE.toLong()
        settingsRepository.updateLastSeenVersionCode(currentCode)
    }

    fun refreshPermissions() {
        hasOverlayPermission.value = overlayServiceController.hasOverlayPermission()
        shizukuManager.refreshState()
    }
}
