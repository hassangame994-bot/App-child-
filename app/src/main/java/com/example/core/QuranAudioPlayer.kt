package com.example.core

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.QuranAyah
import com.example.data.QuranSurah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
 * Streams authentic Sheikh Muhammad Siddiq Al-Minshawi (Al-Mu'allim / Teacher Edition)
 * verse-by-verse recitations with configurable repetition loops for children's Hifz.
 */
class QuranAudioPlayer {

    private var mediaPlayer: MediaPlayer? = null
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

        // Toggle pause/resume if tapping currently playing ayah
        if (_state.value.activeAyahKey == ayahKey && mediaPlayer != null && !_state.value.isLoading && _state.value.errorAr == null) {
            togglePlayPause()
            return
        }

        currentSurah = surah
        currentAyahIndex = safeIndex
        startStream(surah, ayah, resetRepeats = true)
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

    private fun startStream(surah: QuranSurah, ayah: QuranAyah, resetRepeats: Boolean) {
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

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(ayah.audioUrl(surah.number))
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
                    Log.e(TAG, "Quran audio error what=$what extra=$extra url=${ayah.audioUrl(surah.number)}")
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isPlaying = false,
                        errorAr = "تأكد من الاتصال بالإنترنت لتشغيل تلاوة الشيخ المنشاوي",
                        errorEn = "Connect to the internet to stream Sheikh Al-Minshawi recitation"
                    )
                    releasePlayerOnly()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start Quran audio stream", e)
            _state.value = _state.value.copy(
                isLoading = false,
                isPlaying = false,
                errorAr = "تعذر تحميل الآية، حاول مجدداً",
                errorEn = "Couldn't load this verse. Please try again."
            )
            releasePlayerOnly()
        }
    }

    private fun handleCompletion(surah: QuranSurah, ayah: QuranAyah, repeatTarget: Int) {
        val nextDone = _state.value.repeatCountDone + 1
        onAyahCompleted?.invoke(surah, ayah)

        // repeatTarget == 0 means infinite loop on same ayah
        if (repeatTarget == 0 || nextDone < repeatTarget) {
            _state.value = _state.value.copy(repeatCountDone = nextDone)
            startStream(surah, ayah, resetRepeats = false)
        } else {
            // Advance automatically to next ayah in the surah
            val nextIdx = currentAyahIndex + 1
            if (nextIdx <= surah.ayat.lastIndex) {
                currentAyahIndex = nextIdx
                startStream(surah, surah.ayat[nextIdx], resetRepeats = true)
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
        releasePlayerOnly()
        onAyahCompleted = null
    }

    companion object {
        private const val TAG = "QuranAudioPlayer"
    }
}
