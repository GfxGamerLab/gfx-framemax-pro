package com.gfxgamerlab.framemaxpro.ui.screens.advancedtweaks

import android.os.Build

data class AdvancedTweaksUiState(
    val forcedFpsTarget: Int = 120,
    val vmtouchEnabled: Boolean = false,
    val touchBoostEnabled: Boolean = false,
    val networkQosEnabled: Boolean = false,
    val disableThermalThrottling: Boolean = false,
    val ramCachePreTrimEnabled: Boolean = false,
    val disablePhantomProcKiller: Boolean = false,
    val cpuPriorityLock: Boolean = false,
    val fixedPerformanceMode: Boolean = false,
    val networkFirewall: Boolean = false,
    val refreshRateLock: Boolean = false,
    val isArchitectureSupported: Boolean = true,
    val architectureName: String = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
    val apiLevel: Int = Build.VERSION.SDK_INT,
    val isShizukuReady: Boolean = false
)

sealed class AdvancedTweaksUiEvent {
    data class SelectForcedFps(val fps: Int) : AdvancedTweaksUiEvent()
    data class ToggleVmtouch(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleTouchBoost(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleNetworkQos(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleDisableThermalThrottling(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleRamCachePreTrim(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleDisablePhantomProcKiller(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleCpuPriorityLock(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleFixedPerformanceMode(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleNetworkFirewall(val enabled: Boolean) : AdvancedTweaksUiEvent()
    data class ToggleRefreshRateLock(val enabled: Boolean) : AdvancedTweaksUiEvent()
    object RefreshStatus : AdvancedTweaksUiEvent()
}
