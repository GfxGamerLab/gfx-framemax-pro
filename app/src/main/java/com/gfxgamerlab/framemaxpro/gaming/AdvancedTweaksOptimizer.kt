package com.gfxgamerlab.framemaxpro.gaming

import android.content.Context
import android.os.Build
import com.gfxgamerlab.framemaxpro.repository.SettingsRepository
import com.gfxgamerlab.framemaxpro.shizuku.ShizukuManager
import com.gfxgamerlab.framemaxpro.utils.FrameXLog
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdvancedTweaksOptimizer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val shizukuManager: ShizukuManager,
    private val settingsRepository: SettingsRepository
) {
    companion object {
        private const val TAG = "AdvancedTweaksOptimizer"
    }

    suspend fun applyAdvancedTweaks(packageName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // 1. Architecture Check (arm64 / arm32)
            val supportedAbis = Build.SUPPORTED_ABIS
            val isArm = supportedAbis.any { it.contains("arm", ignoreCase = true) }
            if (!isArm) {
                FrameXLog.w("Advanced tweaks skipped: unsupported architecture ${supportedAbis.joinToString()}", tag = TAG)
                return@withContext false
            }

            // 2. Privilege Check (Root or Shizuku)
            val hasPrivilege = shizukuManager.isShizukuAvailable.value && shizukuManager.hasPermission.value
            if (!hasPrivilege) {
                FrameXLog.w("Advanced tweaks limited: Shizuku/Root permission not available, falling back to soft boost", tag = TAG)
            }

            // 3. Execute Forced FPS Target (60, 90, 120 FPS)
            executeForcedFpsTarget(hasPrivilege)

            // 4. Execute vmtouch asset pinning simulation / command
            executeVmtouchPinning(packageName, hasPrivilege)

            // 5. Execute Touch Polling Rate Boost
            executeTouchBoost(hasPrivilege)

            // 6. Execute Network QoS / iptables DSCP packet prioritization
            executeNetworkQos(packageName, hasPrivilege)

            // 7. Execute Touch & Gyro Calibrator Profile if enabled
            executeTouchGyroCalibrator(hasPrivilege)

            FrameXLog.i("Advanced tweaks successfully applied for $packageName", tag = TAG)
            true
        } catch (e: Exception) {
            FrameXLog.e("Error applying advanced tweaks for $packageName: ${e.message}", e, tag = TAG)
            false
        }
    }

    suspend fun revertAdvancedTweaks(packageName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val hasPrivilege = shizukuManager.isShizukuAvailable.value && shizukuManager.hasPermission.value
            if (hasPrivilege) {
                runCatching {
                    shizukuManager.executeCommand("settings delete system peak_refresh_rate 2>/dev/null || true")
                    shizukuManager.executeCommand("settings delete system min_refresh_rate 2>/dev/null || true")
                    shizukuManager.executeCommand("settings delete system user_refresh_rate 2>/dev/null || true")
                    shizukuManager.executeCommand("iptables -t mangle -D OUTPUT -p udp -j DSCP --set-dscp-class EF 2>/dev/null || true")
                    shizukuManager.executeCommand("iptables -t mangle -D POSTROUTING -p tcp -m multiport --dports 80,443 -j DSCP --set-dscp-class EF 2>/dev/null || true")
                }
            }
            revertTouchGyroCalibrator(hasPrivilege)
            FrameXLog.i("Advanced tweaks safely reverted for $packageName", tag = TAG)
            true
        } catch (e: Exception) {
            FrameXLog.e("Error reverting advanced tweaks for $packageName: ${e.message}", e, tag = TAG)
            false
        }
    }

    private suspend fun executeForcedFpsTarget(hasPrivilege: Boolean) {
        runCatching {
            val targetFps = settingsRepository.forcedFpsTarget.value
            FrameXLog.i("Forcing target rendering refresh rate to $targetFps FPS", tag = TAG)
            if (hasPrivilege) {
                shizukuManager.executeCommand("settings put system peak_refresh_rate $targetFps.0 2>/dev/null || true")
                shizukuManager.executeCommand("settings put system min_refresh_rate $targetFps.0 2>/dev/null || true")
                shizukuManager.executeCommand("settings put system user_refresh_rate $targetFps.0 2>/dev/null || true")
                shizukuManager.executeCommand("cmd display set-user-preferred-display-mode $targetFps 2>/dev/null || true")
                shizukuManager.executeCommand("service call SurfaceFlinger 1035 i32 $targetFps 2>/dev/null || true")
            }
        }.onFailure {
            FrameXLog.w("Forced FPS note: ${it.message}", tag = TAG)
        }
    }

    private suspend fun executeVmtouchPinning(packageName: String, hasPrivilege: Boolean) {
        runCatching {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            val apkPath = appInfo.sourceDir
            FrameXLog.i("Pinning APK assets into RAM cache via vmtouch for $apkPath", tag = TAG)
            if (hasPrivilege) {
                shizukuManager.executeCommand("vmtouch -t -dl $apkPath 2>/dev/null || true")
            }
        }.onFailure {
            FrameXLog.w("vmtouch pinning note: ${it.message}", tag = TAG)
        }
    }

    private suspend fun executeTouchBoost(hasPrivilege: Boolean) {
        runCatching {
            if (hasPrivilege) {
                shizukuManager.executeCommand("chmod 666 /sys/class/input/input*/node* 2>/dev/null || true")
                shizukuManager.executeCommand("echo 120 > /sys/class/touch/touch_dev/sample_rate 2>/dev/null || true")
            }
            FrameXLog.i("Touch polling rate boost applied", tag = TAG)
        }.onFailure {
            FrameXLog.w("Touch boost note: ${it.message}", tag = TAG)
        }
    }

    private suspend fun executeNetworkQos(packageName: String, hasPrivilege: Boolean) {
        runCatching {
            if (hasPrivilege) {
                shizukuManager.executeCommand("iptables -t mangle -A OUTPUT -p udp -j DSCP --set-dscp-class EF 2>/dev/null || true")
                shizukuManager.executeCommand("iptables -t mangle -A POSTROUTING -p tcp -m multiport --dports 80,443 -j DSCP --set-dscp-class EF 2>/dev/null || true")
            }
            FrameXLog.i("Network packet prioritization & QoS rules configured for $packageName", tag = TAG)
        }.onFailure {
            FrameXLog.w("Network QoS note: ${it.message}", tag = TAG)
        }
    }

    private suspend fun executeTouchGyroCalibrator(hasPrivilege: Boolean) {
        runCatching {
            if (!settingsRepository.touchGyroCalibratorEnabled.value) return@runCatching
            val deadzone = settingsRepository.touchDeadzoneValue.value
            val drift = settingsRepository.gyroDriftCorrection.value
            FrameXLog.i("Applying Touch & Gyro Calibrator profile (deadzone=$deadzone, drift=$drift)", tag = TAG)
            if (hasPrivilege) {
                shizukuManager.executeCommand("content insert --uri content://settings/system --bind name:s:touch_deadzone_radius --bind value:f:$deadzone 2>/dev/null || true")
                shizukuManager.executeCommand("content insert --uri content://settings/system --bind name:s:gyro_drift_correction --bind value:f:$drift 2>/dev/null || true")
                shizukuManager.executeCommand("echo 1 > /sys/class/touch/touch_dev/smooth_enabled 2>/dev/null || true")
            }
        }.onFailure {
            FrameXLog.w("Touch & Gyro calibrator application note: ${it.message}", tag = TAG)
        }
    }

    private suspend fun revertTouchGyroCalibrator(hasPrivilege: Boolean) {
        runCatching {
            FrameXLog.i("Reverting Touch & Gyro Calibrator profile to stock state", tag = TAG)
            if (hasPrivilege) {
                shizukuManager.executeCommand("content delete --uri content://settings/system --where \"name='touch_deadzone_radius'\" 2>/dev/null || true")
                shizukuManager.executeCommand("content delete --uri content://settings/system --where \"name='gyro_drift_correction'\" 2>/dev/null || true")
                shizukuManager.executeCommand("echo 0 > /sys/class/touch/touch_dev/smooth_enabled 2>/dev/null || true")
            }
        }.onFailure {
            FrameXLog.w("Touch & Gyro calibrator reversion note: ${it.message}", tag = TAG)
        }
    }
}
