package com.gfxgamerlab.framemaxpro.update

import android.content.Context
import com.gfxgamerlab.framemaxpro.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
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
        var connection: HttpURLConnection? = null
        try {
            val url = URL(AppLinks.RELEASES_LATEST_API)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "GFX-FrameMax-Pro-Updater")
                connectTimeout = 10_000
                readTimeout = 10_000
                doInput = true
            }

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext Result.failure(Exception("GitHub API returned HTTP $responseCode"))
            }

            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseBody)

            val tagName = json.optString("tag_name", "")
            val name = json.optString("name", "")
            val body = json.optString("body", "").takeIf { it.isNotBlank() } ?: name.takeIf { it.isNotBlank() } ?: "No release notes provided."
            val htmlUrl = json.optString("html_url", AppLinks.RELEASES_PAGE_URL)

            val assets = json.optJSONArray("assets")
            val assetSize = assets?.optJSONObject(0)?.optLong("size", 0L) ?: 0L

            val rawVersion = tagName.ifBlank { name }
            val cleanedVersion = rawVersion.trim().removePrefix("v").removePrefix("V")

            val currentVersion = BuildConfig.VERSION_NAME
            val isAvailable = compareVersions(cleanedVersion, currentVersion) > 0

            val updateInfo = AppUpdateInfo(
                versionName = rawVersion.ifBlank { "Latest" },
                releaseNotes = body,
                downloadUrl = htmlUrl.ifBlank { AppLinks.RELEASES_PAGE_URL },
                assetSize = assetSize,
                isUpdateAvailable = isAvailable,
                sha256 = null
            )

            Result.success(updateInfo)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        fun compareVersions(a: String, b: String): Int {
            val cleanA = a.trim().removePrefix("v").removePrefix("V")
            val cleanB = b.trim().removePrefix("v").removePrefix("V")

            val partsA = cleanA.split("-", limit = 2)
            val partsB = cleanB.split("-", limit = 2)

            val coreA = partsA[0]
            val suffixA = if (partsA.size > 1) partsA[1] else ""

            val coreB = partsB[0]
            val suffixB = if (partsB.size > 1) partsB[1] else ""

            val segsA = coreA.split(Regex("\\D+")).filter { it.isNotEmpty() }.map { it.toLongOrNull() ?: 0L }
            val segsB = coreB.split(Regex("\\D+")).filter { it.isNotEmpty() }.map { it.toLongOrNull() ?: 0L }

            val maxLen = maxOf(segsA.size, segsB.size)
            for (i in 0 until maxLen) {
                val numA = segsA.getOrNull(i) ?: 0L
                val numB = segsB.getOrNull(i) ?: 0L
                if (numA != numB) {
                    return numA.compareTo(numB)
                }
            }

            if (suffixA.isEmpty() && suffixB.isNotEmpty()) return 1
            if (suffixA.isNotEmpty() && suffixB.isEmpty()) return -1
            if (suffixA.isEmpty() && suffixB.isEmpty()) return 0

            return suffixA.compareTo(suffixB)
        }
    }
}
