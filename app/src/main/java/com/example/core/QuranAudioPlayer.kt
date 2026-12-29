package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.QuranAyah
import com.example.data.QuranSurah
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

data class QuranPlaybackState(
    val activeAyahKey: String? = null,
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    val repeatTarget: Int = 3, // 1, 3, 5, or 0 for continuous loop
    val repeatCountDone: Int = 0,
    val errorAr: String? = null,
    val errorEn: String? = null
)

/**
 * Streams & locally caches Sheikh Muhammad Siddiq Al-Minshawi (Al-Mu'allim / Teacher Edition)
 * verse-by-verse recitations via OkHttp with multi-CDN fallback, then plays the cached MP3
 * reliably from disk via MediaPlayer (avoiding Android Stagefright HTTPS/HTTP2 failures and
 * making 3x/5x Hifz repeats instantaneous and offline-ready).
 */
class QuranAudioPlayer(context: Context) {

    private val cacheDir = File(context.applicationContext.cacheDir, "quran_minshawi").apply { mkdirs() }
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
    private var currentSurah: QuranSurah? = null
    private var currentAyahIndex: Int = -1
    private var onAyahCompleted: ((QuranSurah, QuranAyah) -> Unit)? = null

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    fun setRepeatTarget(target: Int) {
        _state.value = _state.value.copy(repeatTarget = target, repeatCountDone = 0)
    }

    fun setOnAyahCompletedListener(listener: (QuranSurah, QuranAyah) -> Unit) {
        onAyahCompleted = listener
    }

    fun playAyah(surah: QuranSurah, ayahIndex: Int) {
        val safeIndex = ayahIndex.coerceIn(0, surah.ayat.lastIndex)
        val ayah = surah.ayat[safeIndex]
        val ayahKey = ayah.key(surah.number)

        // Toggle pause/resume if tapping currently active ayah
        if (_state.value.activeAyahKey == ayahKey && mediaPlayer != null && !_state.value.isLoading && _state.value.errorAr == null) {
            togglePlayPause()
            return
        }

        currentSurah = surah
        currentAyahIndex = safeIndex
        startPlayback(surah, ayah, resetRepeats = true)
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
        activeJob?.cancel()
        releasePlayerOnly()

        val ayahKey = ayah.key(surah.number)
        val prevDone = if (resetRepeats) 0 else _state.value.repeatCountDone
        val repeatTarget = _state.value.repeatTarget

        _state.value = _state.value.copy(
            activeAyahKey = ayahKey,
            isLoading = true,
            isPlaying = false,
            repeatCountDone = prevDone,
            errorAr = null,
            errorEn = null
        )

        activeJob = scope.launch {
            try {
                val audioFile = withContext(Dispatchers.IO) {
                    ensureCachedAudio(surah.number, ayah)
                }
                playLocalFile(surah, ayah, audioFile, repeatTarget)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load Al-Minshawi recitation for $ayahKey", e)
                _state.value = _state.value.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorAr = "تعذر تحميل تلاوة الشيخ المنشاوي للآية. تأكد من اتصال الإنترنت وحاول مجدداً.",
                    errorEn = "Could not download Sheikh Al-Minshawi recitation. Check internet and tap to retry."
                )
                releasePlayerOnly()
            }
        }
    }

    private fun ensureCachedAudio(surahNumber: Int, ayah: QuranAyah): File {
        val ayahKey = ayah.key(surahNumber)
        val finalFile = File(cacheDir, "$ayahKey.mp3")
        if (finalFile.exists() && finalFile.length() > MIN_AUDIO_BYTES) {
            return finalFile
        }

        val urls = ayah.audioMirrorUrls(surahNumber)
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
                    val tempFile = File(cacheDir, "$ayahKey.tmp")
                    tempFile.writeBytes(bytes)
                    if (finalFile.exists()) finalFile.delete()
                    if (!tempFile.renameTo(finalFile)) {
                        finalFile.writeBytes(bytes)
                        tempFile.delete()
                    }
                    return finalFile
                }
            } catch (e: Exception) {
                Log.w(TAG, "Quran mirror failed ($url): ${e.message}")
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("All Quran audio mirrors failed for $ayahKey")
    }

    private fun playLocalFile(
        surah: QuranSurah,
        ayah: QuranAyah,
        audioFile: File,
        repeatTarget: Int
    ) {
        releasePlayerOnly()
        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setDataSource(audioFile.absolutePath)
            setOnPreparedListener { prepared ->
                prepared.start()
                _state.value = _state.value.copy(
                    isLoading = false,
                    isPlaying = true,
                    errorAr = null,
                    errorEn = null
                )
            }
            setOnCompletionListener {
                handleCompletion(surah, ayah, repeatTarget)
            }
            setOnErrorListener { _, what, extra ->
                Log.e(TAG, "Local Quran MediaPlayer error what=$what extra=$extra file=${audioFile.name}")
                // Delete potentially corrupted cached file so next tap re-fetches cleanly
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

    private fun handleCompletion(surah: QuranSurah, ayah: QuranAyah, repeatTarget: Int) {
        val nextDone = _state.value.repeatCountDone + 1
        onAyahCompleted?.invoke(surah, ayah)

        // repeatTarget == 0 means infinite loop on same ayah
        if (repeatTarget == 0 || nextDone < repeatTarget) {
            _state.value = _state.value.copy(repeatCountDone = nextDone)
            startPlayback(surah, ayah, resetRepeats = false)
        } else {
            // Advance automatically to next ayah in the surah
            val nextIdx = currentAyahIndex + 1
            if (nextIdx <= surah.ayat.lastIndex) {
                currentAyahIndex = nextIdx
                startPlayback(surah, surah.ayat[nextIdx], resetRepeats = true)
            } else {
                releasePlayerOnly()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isLoading = false,
                    repeatCountDone = 0
                )
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        releasePlayerOnly()
        _state.value = QuranPlaybackState(repeatTarget = _state.value.repeatTarget)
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
        onAyahCompleted = null
        scope.cancel()
    }

    companion object {
        private const val TAG = "QuranAudioPlayer"
        private const val MIN_AUDIO_BYTES = 2048
    }
}
