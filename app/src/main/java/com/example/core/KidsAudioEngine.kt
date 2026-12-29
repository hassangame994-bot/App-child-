package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Studio-grade kids audio engine:
 * 1) Automatically selects the highest-quality natural/neural/female Arabic & English TTS voice.
 * 2) Tracks live spoken word range for synchronized karaoke story highlighting.
 * 3) Synthesizes warm marimba/harp musical chimes via AudioTrack PCM (zero harsh system beeps).
 */
class KidsAudioEngine(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var bestArabicVoice: Voice? = null
    private var bestEnglishVoice: Voice? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _spokenRange = MutableStateFlow<IntRange?>(null)
    val spokenRange: StateFlow<IntRange?> = _spokenRange.asStateFlow()

    var soundEnabled: Boolean = true
    var slowNarration: Boolean = false

    private val sampleRate = 22050

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    pickBestVoices()
                    tts?.setSpeechRate(0.86f)
                    tts?.setPitch(1.06f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                            _spokenRange.value = 0..0
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                            _spokenRange.value = null
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _spokenRange.value = null
                        }

                        override fun onRangeStart(
                            utteranceId: String?,
                            start: Int,
                            end: Int,
                            frame: Int
                        ) {
                            if (start >= 0 && end > start) {
                                _spokenRange.value = start until end
                            }
                        }
                    })
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    private fun pickBestVoices() {
        val engine = tts ?: return
        try {
            val allVoices = engine.voices ?: return
            bestArabicVoice = selectTopVoice(allVoices, "ar")
            bestEnglishVoice = selectTopVoice(allVoices, "en")
        } catch (_: Throwable) {
            // graceful fallback to default locale voices
        }
    }

    private fun selectTopVoice(voices: Set<Voice>, langPrefix: String): Voice? {
        return voices
            .filter { it.locale.language.equals(langPrefix, ignoreCase = true) }
            .maxByOrNull { voice ->
                val name = voice.name.lowercase(Locale.ROOT)
                var score = voice.quality * 10
                if (name.contains("neural") || name.contains("natural") || name.contains("wavenet")) score += 600
                if (name.contains("sfg") || name.contains("ard") || name.contains("arc") || name.contains("female") || name.contains("woman")) score += 250
                if (name.contains("local")) score += 40 // reliable offline
                if (name.contains("legacy")) score -= 200
                if (langPrefix == "ar" && (voice.locale.country.equals("EG", true) || voice.locale.country.equals("SA", true) || voice.locale.country.equals("XA", true))) {
                    score += 80
                }
                if (langPrefix == "en" && voice.locale.country.equals("US", true)) {
                    score += 40
                }
                if (voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true) {
                    score -= 1000
                }
                score
            }
    }

    fun speak(text: String, isArabic: Boolean, onComplete: (() -> Unit)? = null) {
        if (!soundEnabled) {
            onComplete?.invoke()
            return
        }
        val engine = tts
        if (!ttsReady || engine == null) {
            onComplete?.invoke()
            return
        }
        try {
            val targetVoice = if (isArabic) bestArabicVoice else bestEnglishVoice
            if (targetVoice != null) {
                engine.voice = targetVoice
            } else {
                engine.language = if (isArabic) Locale.forLanguageTag("ar") else Locale.US
            }
            engine.setSpeechRate(if (slowNarration) 0.72f else 0.88f)
            engine.setPitch(1.07f)
            val utteranceId = UUID.randomUUID().toString()
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (onComplete != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // listener clears speaking state
            }
        } catch (_: Throwable) {
            _isSpeaking.value = false
            _spokenRange.value = null
            onComplete?.invoke()
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // ignore
        }
        _isSpeaking.value = false
        _spokenRange.value = null
    }

    // ---- Synthesized warm musical marimba/harp chimes ----

    fun playPop() {
        if (!soundEnabled) return
        playToneSequence(listOf(ToneNote(520.0, 65, 0.24)))
    }

    fun playSparkle() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                ToneNote(987.77, 70, 0.16),
                ToneNote(1318.51, 110, 0.18)
            )
        )
    }

    fun playPageTurn() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                ToneNote(523.25, 70, 0.14),
                ToneNote(659.25, 85, 0.15)
            )
        )
    }

    fun playNote(frequencyHz: Double) {
        if (!soundEnabled) return
        playToneSequence(listOf(ToneNote(frequencyHz, 260, 0.28)))
    }

    fun playSuccess() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                ToneNote(523.25, 95, 0.22), // C5
                ToneNote(659.25, 95, 0.22), // E5
                ToneNote(783.99, 105, 0.24), // G5
                ToneNote(1046.50, 260, 0.26) // C6
            )
        )
    }

    fun playOops() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                ToneNote(330.0, 110, 0.18),
                ToneNote(261.63, 180, 0.16)
            )
        )
    }

    private data class ToneNote(val freqHz: Double, val durationMs: Int, val volume: Double)

    private fun playToneSequence(notes: List<ToneNote>) {
        scope.launch {
            try {
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                val pcm = ShortArray(totalSamples)
                var offset = 0

                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        // Soft marimba attack + smooth exponential decay + subtle 2nd harmonic warmth
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-t * 9.5)
                        val wave = sin(2.0 * PI * note.freqHz * t) * 0.78 +
                            sin(4.0 * PI * note.freqHz * t) * 0.18 +
                            sin(6.0 * PI * note.freqHz * t) * 0.04
                        val sample = (wave * attack * decay * note.volume * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        if (offset + i < pcm.size) {
                            pcm[offset + i] = sample.toShort()
                        }
                    }
                    offset += count
                }

                val bufferBytes = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (totalSamples * 1000L / sampleRate) + 120L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/silent environments
            }
        }
    }

    fun release() {
        stopSpeaking()
        scope.cancel()
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
            // ignore
        }
    }
}
