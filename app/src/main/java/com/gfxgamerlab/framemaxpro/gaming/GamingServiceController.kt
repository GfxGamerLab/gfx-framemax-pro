package com.gfxgamerlab.framemaxpro.gaming

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.gfxgamerlab.framemaxpro.shizuku.ShizukuManager
import com.gfxgamerlab.framemaxpro.utils.FrameXLog
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GamingServiceController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val shizukuManager: ShizukuManager
) {
    companion object {
        private const val TAG = "GamingServiceController"
    }

    fun startGamingService() {
        context.startForegroundService(Intent(context, GamingModeService::class.java))
    }

    fun stopGamingService() {
        context.startService(
            Intent(context, GamingModeService::class.java).apply {
                action = GamingModeService.ACTION_STOP
            }
        )
    }

    suspend fun launchApp(packageName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val pm = context.packageManager

            // 1. Attempt standard launch intent
            val launchIntent = pm.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                context.startActivity(launchIntent)
                FrameXLog.i("Successfully launched $packageName via standard launch intent", tag = TAG)
                return@withContext true
            }

            // 2. Fallback: query main launcher activities
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
            val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_DEFAULT_ONLY)
            if (resolveInfos.isNotEmpty()) {
                val activityInfo = resolveInfos[0].activityInfo
                val componentIntent = Intent().apply {
                    setClassName(activityInfo.packageName, activityInfo.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
                context.startActivity(componentIntent)
                FrameXLog.i("Successfully launched $packageName via resolved component ${activityInfo.name}", tag = TAG)
                return@withContext true
            }

            // 3. Fallback: Shizuku / shell monkey start
            if (shizukuManager.isShizukuAvailable.value && shizukuManager.hasPermission.value) {
                shizukuManager.executeCommand("monkey -p $packageName -c android.intent.category.LAUNCHER 1")
                FrameXLog.i("Successfully launched $packageName via monkey/Shizuku fallback", tag = TAG)
                return@withContext true
            }

            FrameXLog.w("Failed to launch $packageName through all fallback methods", tag = TAG)
            false
        } catch (e: Exception) {
            FrameXLog.e("Error launching $packageName: ${e.message}", e, tag = TAG)
            false
        }
    }
}
