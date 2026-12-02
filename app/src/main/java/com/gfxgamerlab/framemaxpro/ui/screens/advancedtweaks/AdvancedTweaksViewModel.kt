package com.gfxgamerlab.framemaxpro.ui.screens.advancedtweaks

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gfxgamerlab.framemaxpro.repository.SettingsRepository
import com.gfxgamerlab.framemaxpro.shizuku.ShizukuManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@HiltViewModel
class AdvancedTweaksViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val shizukuManager: ShizukuManager
) : ViewModel() {

    private val _vmtouchEnabled = MutableStateFlow(true)
    private val _touchBoostEnabled = MutableStateFlow(true)
    private val _networkQosEnabled = MutableStateFlow(true)

    val uiState: StateFlow<AdvancedTweaksUiState> = combine(
        combine(_vmtouchEnabled, _touchBoostEnabled, _networkQosEnabled, settingsRepository.forcedFpsTarget) { v, t, n, fps -> Quad(v, t, n, fps) },
        combine(settingsRepository.disableThermalThrottling, settingsRepository.ramCachePreTrimEnabled, settingsRepository.disablePhantomProcKiller) { th, rm, ph -> Triple(th, rm, ph) },
        combine(settingsRepository.cpuPriorityLock, settingsRepository.fixedPerformanceMode, settingsRepository.networkFirewall) { cpu, fix, net -> Triple(cpu, fix, net) },
        combine(settingsRepository.refreshRateLock, shizukuManager.isShizukuAvailable, shizukuManager.hasPermission) { ref, sha, shp -> Triple(ref, sha, shp) }
    ) { (vmtouch, touchBoost, netQos, fps), (thermal, ram, phantom), (cpuLock, fixedPerf, firewall), (refreshLock, shizukuAvail, shizukuPerm) ->
        val supportedAbis = Build.SUPPORTED_ABIS
        val isArm = supportedAbis.any { it.contains("arm", ignoreCase = true) }
        AdvancedTweaksUiState(
            forcedFpsTarget = fps,
            vmtouchEnabled = vmtouch,
            touchBoostEnabled = touchBoost,
            networkQosEnabled = netQos,
            disableThermalThrottling = thermal,
            ramCachePreTrimEnabled = ram,
            disablePhantomProcKiller = phantom,
            cpuPriorityLock = cpuLock,
            fixedPerformanceMode = fixedPerf,
            networkFirewall = firewall,
            refreshRateLock = refreshLock,
            isArchitectureSupported = isArm,
            architectureName = supportedAbis.firstOrNull() ?: "unknown",
            apiLevel = Build.VERSION.SDK_INT,
            isShizukuReady = shizukuAvail && shizukuPerm
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdvancedTweaksUiState()
    )

    fun onEvent(event: AdvancedTweaksUiEvent) {
        when (event) {
            is AdvancedTweaksUiEvent.SelectForcedFps -> settingsRepository.setForcedFpsTarget(event.fps)
            is AdvancedTweaksUiEvent.ToggleVmtouch -> _vmtouchEnabled.value = event.enabled
            is AdvancedTweaksUiEvent.ToggleTouchBoost -> _touchBoostEnabled.value = event.enabled
            is AdvancedTweaksUiEvent.ToggleNetworkQos -> _networkQosEnabled.value = event.enabled
            is AdvancedTweaksUiEvent.ToggleDisableThermalThrottling -> settingsRepository.setDisableThermalThrottling(event.enabled)
            is AdvancedTweaksUiEvent.ToggleRamCachePreTrim -> settingsRepository.setRamCachePreTrimEnabled(event.enabled)
            is AdvancedTweaksUiEvent.ToggleDisablePhantomProcKiller -> settingsRepository.setDisablePhantomProcKiller(event.enabled)
            is AdvancedTweaksUiEvent.ToggleCpuPriorityLock -> settingsRepository.setCpuPriorityLock(event.enabled)
            is AdvancedTweaksUiEvent.ToggleFixedPerformanceMode -> settingsRepository.setFixedPerformanceMode(event.enabled)
            is AdvancedTweaksUiEvent.ToggleNetworkFirewall -> settingsRepository.setNetworkFirewall(event.enabled)
            is AdvancedTweaksUiEvent.ToggleRefreshRateLock -> settingsRepository.setRefreshRateLock(event.enabled)
            is AdvancedTweaksUiEvent.RefreshStatus -> {
                // Live flows handle status automatically
            }
        }
    }
}
