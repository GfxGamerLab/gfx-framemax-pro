package com.gfxgamerlab.framemaxpro.ui.screens.performance

import com.gfxgamerlab.framemaxpro.device.DeviceDiagnosticManager
import com.gfxgamerlab.framemaxpro.gaming.GamingModeEngine
import com.gfxgamerlab.framemaxpro.shizuku.ShizukuManager
import com.gfxgamerlab.framemaxpro.utils.FrameXLog
import com.gfxgamerlab.framemaxpro.utils.ShellSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Pure calculation, diagnostic logic, and system probes for Performance Screen.
 * Adheres to AGENTS.md Section 2.1 modular screen architecture.
 * Upgraded with robust whitelist enforcement, non-blocking timeouts, and ANR defense.
 */
object PerformanceUtils {
    const val BYTES_TO_MB = 1024L * 1024L

    private val HARD_PROTECTED_PACKAGES = setOf(
        "com.gfxgamerlab.framemaxpro",
        "moe.shizuku.privileged.api",
        "com.android.systemui",
        "android"
    )

    suspend fun manualBoostRam(
        whitelist: Set<String>,
        deviceDiagnosticManager: DeviceDiagnosticManager,
        shizukuManager: ShizukuManager,
        gamingModeEngine: GamingModeEngine
    ): Pair<Long, Int> {
        val availBefore = deviceDiagnosticManager.getAvailableMemoryBytes()
        var stoppedCount = 0

        if (shizukuManager.isShizukuAvailable.value && shizukuManager.hasPermission.value) {
            withTimeoutOrNull(2500L) {
                try {
                    shizukuManager.executeCommand("pm trim-caches 4G")
                    val targets = withContext(Dispatchers.IO) {
                        gamingModeEngine.getInstalledUserApps()
                            .filter { it.packageName !in whitelist && it.packageName !in HARD_PROTECTED_PACKAGES }
                    }
                    val validPackages = targets.mapNotNull { ShellSanitizer.sanitizePackageName(it.packageName) }
                    if (validPackages.isNotEmpty()) {
                        val chunks = validPackages.chunked(20)
                        for (chunk in chunks) {
                            val chainedPayload = chunk.joinToString("; ") { "am trim-memory $it RUNNING_CRITICAL; am force-stop $it" }
                            try {
                                withTimeoutOrNull(400L) {
                                    shizukuManager.executeCommand(chainedPayload)
                                }
                                stoppedCount += chunk.size
                            } catch (e: Exception) {
                                FrameXLog.w("Failed to batch optimize chunk: $chainedPayload", e)
                            }
                        }
                    }
                    shizukuManager.executeCommand("am kill-all")
                } catch (e: Exception) {
                    FrameXLog.w("Error during manual RAM boost via Shizuku", e)
                }
            }
        }
        System.gc()

        val availAfter = deviceDiagnosticManager.getAvailableMemoryBytes()
        val freed = ((availAfter - availBefore) / BYTES_TO_MB).coerceAtLeast(0L)
        return Pair(freed, stoppedCount)
    }

    const val SOCKET_TIMEOUT_MS = 1000
    const val RETRY_DELAY_MS = 150L

    suspend fun measureNetworkLatency(shizukuManager: ShizukuManager): Int? {
        if (shizukuManager.isShizukuAvailable.value && shizukuManager.hasPermission.value) {
            try {
                val output = shizukuManager.executeCommand("ping -c 1 8.8.8.8")
                if (output.contains("time=")) {
                    val pingMs = output.split("time=").getOrNull(1)
                        ?.split(" ")?.getOrNull(0)
                        ?.toFloatOrNull()
                        ?.toInt()
                    if (pingMs != null && pingMs > 0) return pingMs
                }
            } catch (e: Exception) {
                FrameXLog.w("Shizuku ping check failed, falling back to socket probe", e)
            }
        }
        var minPing: Int? = null
        for (i in 1..3) {
            try {
                val start = System.currentTimeMillis()
                val socket = java.net.Socket()
                socket.connect(java.net.InetSocketAddress("8.8.8.8", 53), SOCKET_TIMEOUT_MS)
                val latency = (System.currentTimeMillis() - start).toInt()
                socket.close()
                minPing = minOf(minPing ?: latency, latency)
            } catch (e: Exception) {
                FrameXLog.w("Socket ping probe iteration $i failed", e)
            }
            kotlinx.coroutines.delay(RETRY_DELAY_MS)
        }
        return minPing
    }
}
