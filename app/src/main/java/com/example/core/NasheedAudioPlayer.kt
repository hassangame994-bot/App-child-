package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class NasheedTrack(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val streamUrl: String,
    val youtubeFallbackId: String? = null
)

data class NasheedPlaybackState(
    val activeTrackId: String? = null,
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    val errorAr: String? = null,
    val errorEn: String? = null
)

/**
 * Downloads, caches, and plays authentic zero-music ("بدون موسيقى" / vocals-only)
 * Arabic alphabet & letter MP4/AAC recordings from Archive.org locally via MediaPlayer.
 */
class NasheedAudioPlayer(context: Context) {

    private val cacheDir = File(context.applicationContext.cacheDir, "nasheeds_no_music").apply { mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(18, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private var mediaPlayer: MediaPlayer? = null
    private var activeJob: Job? = null

    private val _state = MutableStateFlow(NasheedPlaybackState())
    val state: StateFlow<NasheedPlaybackState> = _state.asStateFlow()

    fun playOrToggle(track: NasheedTrack, onCompleted: (() -> Unit)? = null) {
        if (_state.value.activeTrackId == track.id && mediaPlayer != null && !_state.value.isLoading && _state.value.errorAr == null) {
            togglePlayPause()
            return
        }

        activeJob?.cancel()
        releasePlayerOnly()

        _state.value = NasheedPlaybackState(
            activeTrackId = track.id,
            isLoading = true,
            isPlaying = false
        )

        activeJob = scope.launch {
            try {
                val cached = withContext(Dispatchers.IO) {
                    downloadIfNeeded(track)
                }
                playLocalTrack(track, cached, onCompleted)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed streaming no-music track ${track.id}: ${e.message}")
                _state.value = NasheedPlaybackState(
                    activeTrackId = track.id,
                    isLoading = false,
                    isPlaying = false,
                    errorAr = "تعذر تحميل النشيد الصوتي الآن. يمكنك استخدام النطق أو الفيديو البديل.",
                    errorEn = "Could not load voice track right now. Use speech or video below."
                )
                releasePlayerOnly()
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } catch (e: IllegalStateException) {
            Log.w(TAG, "MediaPlayer toggle failed", e)
        }
    }

    private fun downloadIfNeeded(track: NasheedTrack): File {
        val safeName = track.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outFile = File(cacheDir, "$safeName.mp4")
        if (outFile.exists() && outFile.length() > MIN_FILE_BYTES) {
            return outFile
        }
        val request = Request.Builder()
            .url(track.streamUrl)
            .header("User-Agent", "Mozilla/5.0 (Android; Mobile) NoorKids/1.0")
            .build()

        httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            val bytes = resp.body?.bytes() ?: throw IllegalStateException("Empty body")
            if (bytes.size <= MIN_FILE_BYTES) {
                throw IllegalStateException("Payload too small (${bytes.size})")
            }
            val tmp = File(cacheDir, "$safeName.tmp")
            tmp.writeBytes(bytes)
            if (outFile.exists()) outFile.delete()
            if (!tmp.renameTo(outFile)) {
                outFile.writeBytes(bytes)
                tmp.delete()
            }
            return outFile
        }
    }

    private fun playLocalTrack(track: NasheedTrack, file: File, onCompleted: (() -> Unit)?) {
        releasePlayerOnly()
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setDataSource(file.absolutePath)
            setOnPreparedListener { mp ->
                mp.start()
                _state.value = NasheedPlaybackState(
                    activeTrackId = track.id,
                    isLoading = false,
                    isPlaying = true
                )
            }
            setOnCompletionListener {
                _state.value = NasheedPlaybackState(
                    activeTrackId = null,
                    isLoading = false,
                    isPlaying = false
                )
                releasePlayerOnly()
                onCompleted?.invoke()
            }
            setOnErrorListener { _, what, extra ->
                Log.w(TAG, "Nasheed playback error what=$what extra=$extra")
                runCatching { file.delete() }
                _state.value = NasheedPlaybackState(
                    activeTrackId = track.id,
                    isLoading = false,
                    isPlaying = false,
                    errorAr = "حدث خطأ أثناء التشغيل، اضغط لإعادة المحاولة.",
                    errorEn = "Playback error. Tap to retry."
                )
                releasePlayerOnly()
                true
            }
            prepareAsync()
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        releasePlayerOnly()
        _state.value = NasheedPlaybackState()
    }

    private fun releasePlayerOnly() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        activeJob?.cancel()
        activeJob = null
        releasePlayerOnly()
        scope.cancel()
    }

    companion object {
        private const val TAG = "NasheedAudioPlayer"
        private const val MIN_FILE_BYTES = 10_000
    }
}
