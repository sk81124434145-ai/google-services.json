package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.ObsidianBlack

private class VideoPlayerHolder {
    var mediaPlayer: MediaPlayer? = null
    var surface: Surface? = null
    var prepared: Boolean = false
    var resumed: Boolean = true
    var videoWidth: Int = 0
    var videoHeight: Int = 0

    fun release() {
        prepared = false
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            surface?.release()
        } catch (_: Exception) {
        }
        surface = null
    }
}

private fun applyCenterCropTransform(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int
) {
    val viewWidth = textureView.width.toFloat()
    val viewHeight = textureView.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
    val viewRatio = viewWidth / viewHeight

    val scaleX: Float
    val scaleY: Float
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    }

    val pivotX = viewWidth / 2f
    val pivotY = viewHeight / 2f
    val matrix = Matrix().apply {
        setScale(scaleX, scaleY, pivotX, pivotY)
    }
    textureView.setTransform(matrix)
}

@Composable
fun LoopingVideoBackdrop(
    @RawRes rawResId: Int,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember { VideoPlayerHolder() }
    var playbackFailed by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, holder) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    holder.resumed = true
                    try {
                        val mp = holder.mediaPlayer
                        if (mp != null && holder.prepared && !mp.isPlaying) {
                            mp.start()
                        }
                    } catch (_: Exception) {
                    }
                }

                Lifecycle.Event.ON_PAUSE -> {
                    holder.resumed = false
                    try {
                        val mp = holder.mediaPlayer
                        if (mp != null && holder.prepared && mp.isPlaying) {
                            mp.pause()
                        }
                    } catch (_: Exception) {
                    }
                }

                Lifecycle.Event.ON_DESTROY -> {
                    holder.release()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder.release()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        if (playbackFailed) {
            Image(
                painter = painterResource(id = R.drawable.img_hud_backdrop_1797042885318),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.22f)
            )
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = true
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                holder.release()
                                val surface = Surface(surfaceTexture)
                                holder.surface = surface
                                try {
                                    val mp = MediaPlayer()
                                    holder.mediaPlayer = mp
                                    ctx.resources.openRawResourceFd(rawResId).use { afd ->
                                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                    }
                                    mp.setSurface(surface)
                                    mp.isLooping = true
                                    mp.setVolume(0f, 0f)
                                    mp.setOnVideoSizeChangedListener { _, vw, vh ->
                                        holder.videoWidth = vw
                                        holder.videoHeight = vh
                                        post { applyCenterCropTransform(this@apply, vw, vh) }
                                    }
                                    mp.setOnPreparedListener { player ->
                                        holder.prepared = true
                                        holder.videoWidth = player.videoWidth
                                        holder.videoHeight = player.videoHeight
                                        post {
                                            applyCenterCropTransform(
                                                this@apply,
                                                player.videoWidth,
                                                player.videoHeight
                                            )
                                        }
                                        if (holder.resumed) {
                                            try {
                                                player.start()
                                            } catch (_: Exception) {
                                            }
                                        }
                                    }
                                    mp.setOnErrorListener { _, what, extra ->
                                        Log.w("VideoBackdrop", "MediaPlayer error what=$what extra=$extra")
                                        holder.release()
                                        playbackFailed = true
                                        true
                                    }
                                    mp.prepareAsync()
                                } catch (e: Exception) {
                                    Log.w("VideoBackdrop", "Failed to initialize background video", e)
                                    holder.release()
                                    playbackFailed = true
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                applyCenterCropTransform(this@apply, holder.videoWidth, holder.videoHeight)
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                holder.release()
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                }
            )
        }
    }
}
