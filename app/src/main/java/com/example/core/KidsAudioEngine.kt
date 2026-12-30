package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class LetterSequenceStep {
    IDLE,
    LETTER_NAME,
    SOUND_ONE,
    SOUND_TWO,
    WORD
}

data class LetterSequenceUiState(
    val isRunning: Boolean = false,
    val cycle: Int = 0,          // 1..3
    val totalCycles: Int = 3,
    val step: LetterSequenceStep = LetterSequenceStep.IDLE
)

/**
 * Studio-grade kids audio engine:
 * 1) Automatically selects the highest-quality natural/neural Arabic & English TTS voice.
 * 2) Tracks live spoken word range and real UtteranceProgressListener completion callbacks.
 * 3) Supports structured 3x letter mastery drill: Name -> Sound (2x) -> Word, repeated 3 times.
 * 4) Provides varied Islamic congratulatory audio phrases and soft marimba chimes (zero music beds).
 */
class KidsAudioEngine(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var bestArabicVoice: Voice? = null
    private var bestEnglishVoice: Voice? = null
    private val utteranceCallbacks = ConcurrentHashMap<String, () -> Unit>()
    private var letterSequenceJob: Job? = null
    private var praiseIndex = 0

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _spokenRange = MutableStateFlow<IntRange?>(null)
    val spokenRange: StateFlow<IntRange?> = _spokenRange.asStateFlow()

    private val _letterSequenceState = MutableStateFlow(LetterSequenceUiState())
    val letterSequenceState: StateFlow<LetterSequenceUiState> = _letterSequenceState.asStateFlow()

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
                            utteranceId?.let { id ->
                                utteranceCallbacks.remove(id)?.let { cb ->
                                    mainHandler.post { cb() }
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _spokenRange.value = null
                            utteranceId?.let { id ->
                                utteranceCallbacks.remove(id)?.let { cb ->
                                    mainHandler.post { cb() }
                                }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                            _spokenRange.value = null
                            utteranceId?.let { id ->
                                utteranceCallbacks.remove(id)?.let { cb ->
                                    mainHandler.post { cb() }
                                }
                            }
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
                var score = voice.quality * 25
                if (name.contains("neural") || name.contains("natural") || name.contains("wavenet") || name.contains("studio")) score += 800
                if (name.contains("enhanced") || name.contains("premium") || name.contains("hq")) score += 320
                if (name.contains("arz") || name.contains("ard") || name.contains("arc") || name.contains("are") || name.contains("sfg") || name.contains("female") || name.contains("woman")) score += 260
                if (!voice.isNetworkConnectionRequired) score += 90
                if (name.contains("espeak") || name.contains("pico") || name.contains("svox") || name.contains("compact") || name.contains("legacy")) score -= 600
                if (langPrefix == "ar") {
                    when {
                        voice.locale.country.equals("EG", true) -> score += 160
                        voice.locale.country.equals("SA", true) -> score += 120
                        voice.locale.country.equals("XA", true) -> score += 110
                        voice.locale.country.equals("AE", true) -> score += 90
                    }
                }
                if (langPrefix == "en" && voice.locale.country.equals("US", true)) {
                    score += 60
                }
                if (voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true) {
                    score -= 1200
                }
                score
            }
    }

    /**
     * Makes short Arabic phonics cues sound warm and natural instead of robotic "فتحة" readings.
     */
    internal fun normalizeSpeechText(text: String, isArabic: Boolean): String {
        if (!isArabic) return text
        return when (text.trim()) {
            "أَ" -> "أَـه"
            "بَ" -> "بَا"
            "تَ" -> "تَا"
            "ثَ" -> "ثَا"
            "جَ" -> "جَا"
            "حَ" -> "حَا"
            "خَ" -> "خَا"
            "دَ" -> "دَا"
            "رَ" -> "رَا"
            "سَ" -> "سَا"
            "شَ" -> "شَا"
            "عَ" -> "عَا"
            "فَ" -> "فَا"
            "قَ" -> "قَا"
            "لَ" -> "لَا"
            "مَ" -> "مَا"
            "نَ" -> "نَا"
            "وَ" -> "وَا"
            else -> text
        }
    }

    fun speak(
        text: String,
        isArabic: Boolean,
        pitch: Float = 1.07f,
        speechRate: Float? = null,
        onComplete: (() -> Unit)? = null
    ) {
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
            val effectiveRate = speechRate ?: if (slowNarration) 0.78f else 0.94f
            engine.setSpeechRate(effectiveRate)
            engine.setPitch(pitch.coerceIn(0.95f, 1.18f))
            val spokenText = normalizeSpeechText(text, isArabic)
            val utteranceId = UUID.randomUUID().toString()
            if (onComplete != null) {
                utteranceCallbacks[utteranceId] = onComplete
            }
            val res = engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (res == TextToSpeech.ERROR) {
                utteranceCallbacks.remove(utteranceId)?.invoke()
            }
        } catch (_: Throwable) {
            _isSpeaking.value = false
            _spokenRange.value = null
            onComplete?.invoke()
        }
    }

    private suspend fun speakAndWait(
        text: String,
        isArabic: Boolean,
        pitch: Float = 1.08f,
        rate: Float = 0.84f,
        maxWaitMs: Long = 3400L
    ) {
        val done = CompletableDeferred<Unit>()
        mainHandler.post {
            speak(text, isArabic, pitch = pitch, speechRate = rate) {
                if (!done.isCompleted) done.complete(Unit)
            }
        }
        withTimeoutOrNull(maxWaitMs) {
            done.await()
        }
    }

    /**
     * Automatically speaks:
     *   1) Letter Name (e.g. "ألف" / "Letter A")
     *   2) Letter Sound TWICE (e.g. "أَ" ... "أَ")
     *   3) Target Word (e.g. "أسد" / "Apple")
     * Repeating that full rhythmic routine 3 times with gentle chime cues.
     */
    fun speakLetterSequence3x(
        letterName: String,
        soundCue: String,
        wordText: String,
        isArabic: Boolean,
        onFinished: (() -> Unit)? = null
    ) {
        stopLetterSequence()
        if (!soundEnabled) {
            onFinished?.invoke()
            return
        }

        letterSequenceJob = scope.launch {
            try {
                for (cycle in 1..3) {
                    if (!isActive) break
                    playSparkle()
                    _letterSequenceState.value = LetterSequenceUiState(true, cycle, 3, LetterSequenceStep.LETTER_NAME)
                    speakAndWait(letterName, isArabic, pitch = 1.12f, rate = 0.82f)
                    if (!isActive) break
                    delay(240L)

                    _letterSequenceState.value = LetterSequenceUiState(true, cycle, 3, LetterSequenceStep.SOUND_ONE)
                    speakAndWait(soundCue, isArabic, pitch = 1.16f, rate = 0.80f, maxWaitMs = 2400L)
                    if (!isActive) break
                    delay(220L)

                    _letterSequenceState.value = LetterSequenceUiState(true, cycle, 3, LetterSequenceStep.SOUND_TWO)
                    speakAndWait(soundCue, isArabic, pitch = 1.16f, rate = 0.80f, maxWaitMs = 2400L)
                    if (!isActive) break
                    delay(240L)

                    _letterSequenceState.value = LetterSequenceUiState(true, cycle, 3, LetterSequenceStep.WORD)
                    speakAndWait(wordText, isArabic, pitch = 1.09f, rate = 0.84f)
                    if (!isActive) break
                    if (cycle < 3) delay(520L)
                }
            } finally {
                _letterSequenceState.value = LetterSequenceUiState()
                mainHandler.post { onFinished?.invoke() }
            }
        }
    }

    fun stopLetterSequence() {
        letterSequenceJob?.cancel()
        letterSequenceJob = null
        _letterSequenceState.value = LetterSequenceUiState()
    }

    fun speakCelebrationPraise(isArabic: Boolean) {
        val phrasesAr = listOf(
            "ما شاء الله! خلصت الأسئلة يا بطل!",
            "بارك الله فيك! أبدعت يا شاطر!",
            "تبارك الله! إجابات رائعة جداً!",
            "الحمد لله! أنهيت التحدي بنجاح!"
        )
        val phrasesEn = listOf(
            "MashaAllah! You finished all the questions, champion!",
            "BarakAllahu feek! Brilliant work today!",
            "TabarakAllah! Awesome answers, superstar!",
            "Alhamdulillah! You mastered the challenge!"
        )
        val idx = praiseIndex++ % phrasesAr.size
        speak(if (isArabic) phrasesAr[idx] else phrasesEn[idx], isArabic, pitch = 1.10f)
    }

    fun stopSpeaking() {
        stopLetterSequence()
        utteranceCallbacks.clear()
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
                delay(sleepMs)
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
