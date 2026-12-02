package com.gfxgamerlab.framemaxpro

import android.app.Application
import com.gfxgamerlab.framemaxpro.gaming.GamingModeEngine
import com.gfxgamerlab.framemaxpro.shizuku.ShizukuManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class GfxFrameMaxProApplication : Application() {

    @Inject
    lateinit var shizukuManager: ShizukuManager

    @Inject
    lateinit var gamingModeEngine: GamingModeEngine

    override fun onCreate() {
        super.onCreate()
        com.gfxgamerlab.framemaxpro.utils.CrashHandler.init(this)
        shizukuManager.init()
        // Recover gaming mode state if the process was killed while mode was active.
        gamingModeEngine.recoverPersistedState()
    }
}

typealias FrameXApplication = GfxFrameMaxProApplication
