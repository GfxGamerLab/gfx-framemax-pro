package com.gfxgamerlab.framemaxpro.update

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class AppUpdateInfo(
    val versionName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val assetSize: Long,
    val isUpdateAvailable: Boolean,
    val sha256: String? = null
)

sealed class DownloadState {
    object Idle : DownloadState()
    data class Downloading(val progress: Float, val bytesDownloaded: Long, val totalBytes: Long) : DownloadState()
    data class VerifyingSha(val apkFile: File) : DownloadState()
    data class Completed(val apkFile: File) : DownloadState()
    data class Failed(val error: String) : DownloadState()
}

@Singleton
class UpdateRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    fun resetDownloadState() {
        _downloadState.value = DownloadState.Idle
    }

    fun requestDownloadOrResume(info: AppUpdateInfo) {}

    fun getCachedApkIfValid(targetVersionName: String, expectedSha256: String?): File? = null

    fun cleanupStaleUpdateApks() {}

    suspend fun checkForUpdates(): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        Result.failure(Exception("Updates are disabled in GFX FrameMax Pro"))
    }
}
