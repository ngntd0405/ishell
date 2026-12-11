package com.ngntd.dynamicisland

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class IslandMediaMonitor(context: Context) : IslandMonitor {
    private val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val component = ComponentName(context, IslandNotificationListener::class.java)
    private val activeControllers = mutableListOf<MediaController>()
    private val callbackMap = HashMap<MediaController, MediaController.Callback>()

    private val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { updateControllers(it) }

    private var lastRawArt: Bitmap? = null
    private var cachedScaledArt: Bitmap? = null
    private var artworkJob: Job? = null
    private val latestArtworkRequest = LatestArtworkRequest()
    private val artworkTargetPixelSize =
        MediaArtworkSizing.targetPixelSize(context.resources.displayMetrics.density)
    private val artworkScope = CoroutineScope(Dispatchers.Default + SupervisorJob())


    override fun start() {
        startListening()
    }

    fun startListening() {
        try {
            updateControllers(manager.getActiveSessions(component))
            manager.addOnActiveSessionsChangedListener(sessionListener, component)
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun updateControllers(controllers: List<MediaController>?) {
        activeControllers.forEach { controller -> callbackMap[controller]?.let { controller.unregisterCallback(it) } }
        callbackMap.clear(); activeControllers.clear()
        controllers?.forEach { controller ->
            val cb = object : MediaController.Callback() {
                override fun onMetadataChanged(m: MediaMetadata?) = evaluate()
                override fun onPlaybackStateChanged(s: PlaybackState?) = evaluate()
            }
            controller.registerCallback(cb); callbackMap[controller] = cb; activeControllers.add(controller)
        }
        evaluate()
    }

    private fun evaluate() {
        var best = activeControllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
        if (best == null) best = activeControllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PAUSED || it.playbackState?.state == PlaybackState.STATE_BUFFERING
        }

        if (best != null) {
            IslandController.currentMediaController = best
            val meta = best.metadata
            val pb = best.playbackState

            // 1. LẤY TOÀN BỘ THÔNG TIN LÊN ĐẦU TIÊN (Để không bị lỗi Unresolved)
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: ""
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""
            val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            val isPlaying = pb?.state == PlaybackState.STATE_PLAYING
            val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
            val position = pb?.position ?: 0L

            // 2. XỬ LÝ ẢNH (Bất đồng bộ)
            if (rawArt != lastRawArt) {
                artworkJob?.cancel()
                artworkJob = null
                latestArtworkRequest.invalidate()
                lastRawArt = rawArt
                cachedScaledArt = null

                IslandController.onEvent(
                    IslandEvent.OnMediaUpdate(title, artist, isPlaying, null, duration, position)
                )
                if (rawArt == null) return
                val requestGeneration = latestArtworkRequest.begin()

                // Đẩy việc nén ảnh sang luồng IO
                artworkJob = artworkScope.launch {
                    val scaled = IslandArtworkCache.scaledBitmapFor(rawArt, artworkTargetPixelSize)

                    withContext(Dispatchers.Main) {
                        if (
                            !latestArtworkRequest.isCurrent(requestGeneration) ||
                            rawArt != lastRawArt
                        ) {
                            return@withContext
                        }
                        cachedScaledArt = scaled
                        artworkJob = null
                        // Nén xong mới bắn Event cập nhật UI
                        evaluate()
                    }
                }
                return // Dừng ở đây, chờ luồng IO làm xong sẽ tự bắn event
            }

            // 3. NẾU ẢNH KHÔNG ĐỔI (Chỉ đổi Play/Pause hoặc thời gian)
            if (title.isNotBlank()) {
                IslandController.onEvent(IslandEvent.OnMediaUpdate(title, artist, isPlaying, cachedScaledArt, duration, position))
                return
            }
        }

        // Nếu không có bài nhạc nào đang chạy
        artworkJob?.cancel()
        artworkJob = null
        latestArtworkRequest.invalidate()
        lastRawArt = null
        cachedScaledArt = null
        IslandController.currentMediaController = null
        IslandController.onEvent(IslandEvent.OnMediaUpdate("", "", false, null, 0L, 0L))
    }


    override fun stop() {
        release()
    }

    fun release() {
        artworkJob?.cancel()
        artworkJob = null
        latestArtworkRequest.invalidate()
        artworkScope.cancel()
        try {
            manager.removeOnActiveSessionsChangedListener(sessionListener)
            activeControllers.forEach { c ->
                callbackMap[c]?.let { c.unregisterCallback(it) }
            }
        } catch (_: Exception) {}

        // 🔥 FIX CRITICAL 3: Hủy bỏ CoroutineScope để tránh Memory Leak
    }

}
