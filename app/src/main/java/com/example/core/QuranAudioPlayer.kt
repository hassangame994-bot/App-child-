package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.QuranAyah
import com.example.data.QuranReciter
import com.example.data.QuranSurah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class QuranPlaybackState(
    val activeAyahKey: String? = null,
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    val reciter: QuranReciter = QuranReciter.HUSARY,
    val repeatTarget: Int = 3, // 1, 3, 5, or 0 for continuous loop on current ayah
    val repeatCountDone: Int = 0,
    val listenRepeatMode: Boolean = false, // Pause after each ayah so child can repeat aloud
    val isWaitingForChildRepeat: Boolean = false,
    val childRepeatSecondsLeft: Int = 0,
    val repeatFullSurah: Boolean = false, // Loop back to ayah 1 after finishing the surah
    val errorAr: String? = null,
    val errorEn: String? = null
)

/**
 * Streams & locally caches Sheikh Mahmoud Khalil Al-Husary (default Teacher Edition) and
 * Sheikh Muhammad Siddiq Al-Minshawi verse-by-verse recitations via OkHttp with multi-CDN
 * fallback into per-reciter cache folders, then plays the cached MP3 reliably from disk.
 * Includes a Listen-and-Repeat child pause countdown and full-surah looping.
 */
class QuranAudioPlayer(context: Context) {

    private val rootCacheDir = context.applicationContext.cacheDir
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private var mediaPlayer: MediaPlayer? = null
    private var activeJob: Job? = null
    private var pauseCountdownJob: Job? = null
    private var currentSurah: QuranSurah? = null
    private var currentAyahIndex: Int = -1
    private var onAyahCompleted: ((QuranSurah, QuranAyah) -> Unit)? = null

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    private fun reciterCacheDir(reciter: QuranReciter): File =
        File(rootCacheDir, "quran_${reciter.id}").apply { mkdirs() }

    fun setReciter(reciter: QuranReciter) {
        if (_state.value.reciter == reciter) return
        val wasSurah = currentSurah
        val wasIdx = currentAyahIndex
        val shouldRestart = _state.value.activeAyahKey != null && (_state.value.isPlaying || _state.value.isLoading)
        cancelPauseCountdown()
        activeJob?.cancel()
        releasePlayerOnly()
        _state.value = _state.value.copy(
            reciter = reciter,
            isLoading = false,
            isPlaying = false,
            isWaitingForChildRepeat = false,
            childRepeatSecondsLeft = 0,
            errorAr = null,
            errorEn = null
        )
        if (shouldRestart && wasSurah != null && wasIdx in wasSurah.ayat.indices) {
            startPlayback(wasSurah, wasSurah.ayat[wasIdx], resetRepeats = true)
        }
    }

    fun setRepeatTarget(target: Int) {
        _state.value = _state.value.copy(repeatTarget = target, repeatCountDone = 0)
    }

    fun setListenRepeatMode(enabled: Boolean) {
        if (!enabled) {
            cancelPauseCountdown()
            _state.value = _state.value.copy(
                listenRepeatMode = false,
                isWaitingForChildRepeat = false,
                childRepeatSecondsLeft = 0
            )
        } else {
            _state.value = _state.value.copy(listenRepeatMode = true)
        }
    }

    fun setRepeatFullSurah(enabled: Boolean) {
        _state.value = _state.value.copy(repeatFullSurah = enabled)
    }

    fun setOnAyahCompletedListener(listener: (QuranSurah, QuranAyah) -> Unit) {
        onAyahCompleted = listener
    }

    fun playAyah(surah: QuranSurah, ayahIndex: Int) {
        val safeIndex = ayahIndex.coerceIn(0, surah.ayat.lastIndex)
        val ayah = surah.ayat[safeIndex]
        val ayahKey = ayah.key(surah.number)

        // Toggle pause/resume if tapping currently active ayah while loaded cleanly
        if (_state.value.activeAyahKey == ayahKey &&
            mediaPlayer != null &&
            !_state.value.isLoading &&
            !_state.value.isWaitingForChildRepeat &&
            _state.value.errorAr == null
        ) {
            togglePlayPause()
            return
        }

        cancelPauseCountdown()
        currentSurah = surah
        currentAyahIndex = safeIndex
        startPlayback(surah, ayah, resetRepeats = true)
    }

    fun skipChildRepeatWait() {
        val surah = currentSurah ?: return
        if (!_state.value.isWaitingForChildRepeat) return
        cancelPauseCountdown()
        _state.value = _state.value.copy(isWaitingForChildRepeat = false, childRepeatSecondsLeft = 0)
        proceedAfterAyah(surah, surah.ayat.getOrNull(currentAyahIndex) ?: return)
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                player.start()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } catch (e: IllegalStateException) {
            Log.e(TAG, "MediaPlayer state error on togglePlayPause", e)
        }
    }

    private fun startPlayback(surah: QuranSurah, ayah: QuranAyah, resetRepeats: Boolean) {
        cancelPauseCountdown()
        activeJob?.cancel()
        releasePlayerOnly()

        val ayahKey = ayah.key(surah.number)
        val currentState = _state.value
        val prevDone = if (resetRepeats) 0 else currentState.repeatCountDone
        val reciter = currentState.reciter

        _state.value = currentState.copy(
            activeAyahKey = ayahKey,
            isLoading = true,
            isPlaying = false,
            isWaitingForChildRepeat = false,
            childRepeatSecondsLeft = 0,
            repeatCountDone = prevDone,
            errorAr = null,
            errorEn = null
        )

        activeJob = scope.launch {
            try {
                val audioFile = withContext(Dispatchers.IO) {
                    ensureCachedAudio(surah.number, ayah, reciter)
                }
                playLocalFile(surah, ayah, audioFile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load ${reciter.id} recitation for $ayahKey", e)
                _state.value = _state.value.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorAr = "تعذر تحميل تلاوة ${reciter.shortNameAr} للآية. تأكد من الإنترنت واضغط لإعادة المحاولة.",
                    errorEn = "Could not download ${reciter.shortNameEn} recitation. Check internet and tap to retry."
                )
                releasePlayerOnly()
            }
        }
    }

    private fun ensureCachedAudio(surahNumber: Int, ayah: QuranAyah, reciter: QuranReciter): File {
        val dir = reciterCacheDir(reciter)
        val ayahKey = ayah.key(surahNumber)
        val finalFile = File(dir, "$ayahKey.mp3")
        if (finalFile.exists() && finalFile.length() > MIN_AUDIO_BYTES) {
            return finalFile
        }

        val urls = ayah.audioMirrorUrls(surahNumber, reciter)
        var lastError: Exception? = null

        for (url in urls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Android; Mobile) NoorKids/1.0")
                    .header("Accept", "audio/mpeg, audio/*;q=0.9, */*;q=0.5")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code} for $url")
                    }
                    val bytes = response.body?.bytes()
                        ?: throw IllegalStateException("Empty body for $url")
                    if (bytes.size <= MIN_AUDIO_BYTES) {
                        throw IllegalStateException("Audio payload too small (${bytes.size} bytes) for $url")
                    }
                    val tempFile = File(dir, "$ayahKey.tmp")
                    tempFile.writeBytes(bytes)
                    if (finalFile.exists()) finalFile.delete()
                    if (!tempFile.renameTo(finalFile)) {
                        finalFile.writeBytes(bytes)
                        tempFile.delete()
                    }
                    return finalFile
                }
            } catch (e: Exception) {
                Log.w(TAG, "Quran mirror failed (${reciter.id} $url): ${e.message}")
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("All Quran audio mirrors failed for ${reciter.id}/$ayahKey")
    }

    private fun playLocalFile(
        surah: QuranSurah,
        ayah: QuranAyah,
        audioFile: File
    ) {
        releasePlayerOnly()
        var durationSeconds = 4
        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setDataSource(audioFile.absolutePath)
            setOnPreparedListener { prepared ->
                durationSeconds = ((prepared.duration / 1000) + 1).coerceIn(3, 9)
                prepared.start()
                _state.value = _state.value.copy(
                    isLoading = false,
                    isPlaying = true,
                    errorAr = null,
                    errorEn = null
                )
            }
            setOnCompletionListener {
                handleCompletion(surah, ayah, durationSeconds)
            }
            setOnErrorListener { _, what, extra ->
                Log.e(TAG, "Local Quran MediaPlayer error what=$what extra=$extra file=${audioFile.name}")
                runCatching { audioFile.delete() }
                _state.value = _state.value.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorAr = "تعذر تشغيل ملف الآية، اضغط لإعادة التحميل.",
                    errorEn = "Playback error for this verse. Tap to reload."
                )
                releasePlayerOnly()
                true
            }
            prepareAsync()
        }
        mediaPlayer = mp
    }

    private fun handleCompletion(surah: QuranSurah, ayah: QuranAyah, lastDurationSeconds: Int) {
        onAyahCompleted?.invoke(surah, ayah)

        if (_state.value.listenRepeatMode) {
            releasePlayerOnly()
            startChildRepeatPause(surah, ayah, lastDurationSeconds)
        } else {
            proceedAfterAyah(surah, ayah)
        }
    }

    private fun startChildRepeatPause(surah: QuranSurah, ayah: QuranAyah, pauseSeconds: Int) {
        cancelPauseCountdown()
        pauseCountdownJob = scope.launch {
            for (sec in pauseSeconds downTo 1) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isLoading = false,
                    isWaitingForChildRepeat = true,
                    childRepeatSecondsLeft = sec
                )
                delay(1000L)
            }
            _state.value = _state.value.copy(
                isWaitingForChildRepeat = false,
                childRepeatSecondsLeft = 0
            )
            proceedAfterAyah(surah, ayah)
        }
    }

    private fun proceedAfterAyah(surah: QuranSurah, ayah: QuranAyah) {
        val currentState = _state.value
        val repeatTarget = currentState.repeatTarget
        val nextDone = currentState.repeatCountDone + 1

        // repeatTarget == 0 means infinite loop on the same ayah
        if (repeatTarget == 0 || nextDone < repeatTarget) {
            _state.value = currentState.copy(repeatCountDone = nextDone)
            startPlayback(surah, ayah, resetRepeats = false)
            return
        }

        val nextIdx = currentAyahIndex + 1
        if (nextIdx <= surah.ayat.lastIndex) {
            currentAyahIndex = nextIdx
            startPlayback(surah, surah.ayat[nextIdx], resetRepeats = true)
        } else if (currentState.repeatFullSurah) {
            currentAyahIndex = 0
            startPlayback(surah, surah.ayat[0], resetRepeats = true)
        } else {
            releasePlayerOnly()
            _state.value = currentState.copy(
                isPlaying = false,
                isLoading = false,
                isWaitingForChildRepeat = false,
                childRepeatSecondsLeft = 0,
                repeatCountDone = 0
            )
        }
    }

    fun stop() {
        cancelPauseCountdown()
        activeJob?.cancel()
        activeJob = null
        releasePlayerOnly()
        val prev = _state.value
        _state.value = QuranPlaybackState(
            reciter = prev.reciter,
            repeatTarget = prev.repeatTarget,
            listenRepeatMode = prev.listenRepeatMode,
            repeatFullSurah = prev.repeatFullSurah
        )
    }

    private fun cancelPauseCountdown() {
        pauseCountdownJob?.cancel()
        pauseCountdownJob = null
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
        cancelPauseCountdown()
        activeJob?.cancel()
        activeJob = null
        releasePlayerOnly()
        onAyahCompleted = null
        scope.cancel()
    }

    companion object {
        private const val TAG = "QuranAudioPlayer"
        private const val MIN_AUDIO_BYTES = 2048
    }
}
