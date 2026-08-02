package com.example.ui.components

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.FilterPreset
import com.example.util.GpuVideoFilterRenderer

@Composable
fun GpuVideoPreviewComponent(
    videoUri: Uri?,
    currentFilter: FilterPreset,
    brightness: Float,
    contrast: Float,
    saturation: Float,
    temperature: Float,
    vignette: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mediaPlayer: MediaPlayer? = remember { null }
    var gpuRenderer: GpuVideoFilterRenderer? = remember { null }

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            val renderer = GpuVideoFilterRenderer(surfaceTexture, width, height).apply {
                                this.currentFilterPreset = currentFilter
                                this.brightness = brightness
                                this.contrast = contrast
                                this.saturation = saturation
                                this.temperature = temperature
                                this.vignette = vignette
                            }
                            gpuRenderer = renderer

                            renderer.onSurfacePreparedListener = { gpuSurface ->
                                try {
                                    mediaPlayer?.release()
                                    val mp = MediaPlayer()
                                    mediaPlayer = mp
                                    if (videoUri != null) {
                                        mp.setDataSource(context, videoUri)
                                    } else {
                                        // Sample fallback video URL / Big Buck Bunny stream or raw video resource
                                        mp.setDataSource("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
                                    }
                                    mp.setSurface(gpuSurface)
                                    mp.isLooping = true
                                    mp.prepareAsync()
                                    mp.setOnPreparedListener { player ->
                                        if (isPlaying) {
                                            player.start()
                                        }
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            renderer.start()
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surface: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {}

                        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                            mediaPlayer?.stop()
                            mediaPlayer?.release()
                            mediaPlayer = null
                            gpuRenderer?.release()
                            gpuRenderer = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
                    }
                }
            },
            update = {
                gpuRenderer?.apply {
                    this.currentFilterPreset = currentFilter
                    this.brightness = brightness
                    this.contrast = contrast
                    this.saturation = saturation
                    this.temperature = temperature
                    this.vignette = vignette
                }

                mediaPlayer?.let { mp ->
                    if (isPlaying && !mp.isPlaying) {
                        try { mp.start() } catch (e: Exception) { e.printStackTrace() }
                    } else if (!isPlaying && mp.isPlaying) {
                        try { mp.pause() } catch (e: Exception) { e.printStackTrace() }
                    }
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                gpuRenderer?.release()
                gpuRenderer = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
