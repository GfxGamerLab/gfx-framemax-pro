package com.gfxgamerlab.framemaxpro

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.net.toUri
import com.gfxgamerlab.framemaxpro.repository.SettingsRepository
import com.gfxgamerlab.framemaxpro.ui.featurediscovery.FeatureDiscoveryHost
import com.gfxgamerlab.framemaxpro.ui.navigation.FrameMaxProNavGraph
import com.gfxgamerlab.framemaxpro.ui.theme.FrameMaxProTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        playWelcomeSound()
        setContent {
            val colorIndex by settingsRepository.overlayColorIndex.collectAsState()

            FrameMaxProTheme(colorIndex = colorIndex) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    FeatureDiscoveryHost {
                        FrameMaxProNavGraph()
                    }
                }
            }
        }
    }

    private fun playWelcomeSound() {
        try {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(attributes)
                isLooping = false
                setDataSource(applicationContext, "android.resource://$packageName/${R.raw.welcome}".toUri())
                setOnPreparedListener { mp ->
                    mp.start()
                }
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (mediaPlayer == mp) {
                        mediaPlayer = null
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    if (mediaPlayer == mp) {
                        mediaPlayer = null
                    }
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            android.util.Log.e("AudioDebug", "Error playing welcome sound: ${e.message}", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
