package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest

enum class StoryVoicePersona(
    val voiceId: String,
    val labelAr: String,
    val labelEn: String
) {
    AOEDE("Aoede", "حكايات دافئة", "Warm Mom"),
    ZEPHYR("Zephyr", "هادئ للنوم", "Bedtime"),
    PUCK("Puck", "مرح وحيوي", "Playful"),
    KORE("Kore", "واضح ومعلّم", "Narrator")
}

sealed interface GeminiTtsState {
    data object Idle : GeminiTtsState
    data object Synthesizing : GeminiTtsState
    data object Playing : GeminiTtsState
    data class Error(val message: String) : GeminiTtsState
}

/**
 * Expressive, realistic, emotional storytelling TTS powered by FREE
 * `gemini-3.1-flash-tts-preview` via Firebase AI Logic (no API key / no billing required).
 * Caches generated audio locally in app cache for instant, zero-quota replay.
 */
class GeminiTtsEngine(context: Context) {

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, "noor_gemini_tts").apply { mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var activeJob: Job? = null

    private val _state = MutableStateFlow<GeminiTtsState>(GeminiTtsState.Idle)
    val state: StateFlow<GeminiTtsState> = _state.asStateFlow()

    private val _selectedPersona = MutableStateFlow(StoryVoicePersona.AOEDE)
    val selectedPersona: StateFlow<StoryVoicePersona> = _selectedPersona.asStateFlow()

    private val _isUsingCachedAudio = MutableStateFlow(false)
    val isUsingCachedAudio: StateFlow<Boolean> = _isUsingCachedAudio.asStateFlow()

    fun selectPersona(persona: StoryVoicePersona) {
        _selectedPersona.value = persona
    }

    fun speakExpressive(
        text: String,
        isArabic: Boolean,
        emotionStyle: String = "warm, joyful, expressive children's storyteller",
        persona: StoryVoicePersona = _selectedPersona.value,
        onComplete: (() -> Unit)? = null,
        onFallback: ((String) -> Unit)? = null
    ) {
        stop()
        if (text.isBlank()) {
            onComplete?.invoke()
            return
        }

        activeJob = scope.launch {
            try {
                val langCode = if (isArabic) "ar-EG" else "en-US"
                val cacheKey = sha256("${persona.voiceId}|$langCode|$emotionStyle|$text")
                val cachedFile = findCachedAudio(cacheKey)

                val fileToPlay = if (cachedFile != null && cachedFile.length() > 100L) {
                    _isUsingCachedAudio.value = true
                    cachedFile
                } else {
                    if (!isFirebaseReady(appContext)) {
                        val msg = if (isArabic) {
                            "صوت الذكاء الاصطناعي غير مفعّل في هذه النسخة (ينقصها ملف google-services.json). يمكنك استخدام صوت الجهاز الآن."
                        } else {
                            "Cloud AI voice is not configured in this APK build (missing google-services.json). You can use the device voice instead."
                        }
                        if (onFallback != null) {
                            _state.value = GeminiTtsState.Idle
                            onFallback(msg)
                        } else {
                            _state.value = GeminiTtsState.Error(msg)
                        }
                        return@launch
                    }
                    _isUsingCachedAudio.value = false
                    _state.value = GeminiTtsState.Synthesizing
                    val synthesized = withContext(Dispatchers.IO) {
                        synthesizeAndCache(text, isArabic, langCode, emotionStyle, persona, cacheKey)
                    }
                    synthesized
                }

                playAudioFile(fileToPlay, onComplete, onFallback)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini TTS timed out", e)
                val msg = if (isArabic) "انتهت مهلة توليد الصوت. تأكد من الإنترنت أو جرّب صوت الجهاز."
                else "Voice generation timed out. Check internet or try device voice."
                if (onFallback != null) {
                    _state.value = GeminiTtsState.Idle
                    onFallback(msg)
                } else {
                    _state.value = GeminiTtsState.Error(msg)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Gemini TTS quota exceeded", e)
                val msg = if (isArabic) "تم الوصول لحد الاستخدام المجاني للصوت الآن، حاول بعد لحظات."
                else "Free voice quota reached right now. Please try again shortly."
                if (onFallback != null) {
                    _state.value = GeminiTtsState.Idle
                    onFallback(msg)
                } else {
                    _state.value = GeminiTtsState.Error(msg)
                }
            } catch (e: RequestTimeoutException) {
                Log.e(TAG, "Gemini TTS request timeout", e)
                val msg = if (isArabic) "الاتصال بطيء جداً الآن، حاول مرة أخرى."
                else "Network was too slow. Please try again."
                if (onFallback != null) {
                    _state.value = GeminiTtsState.Idle
                    onFallback(msg)
                } else {
                    _state.value = GeminiTtsState.Error(msg)
                }
            } catch (e: ServerException) {
                Log.e(TAG, "Gemini TTS server error", e)
                val detail = e.localizedMessage?.take(100).orEmpty()
                val msg = if (isArabic) "تعذر تشغيل صوت Gemini حالياً: $detail"
                else "Gemini TTS error: $detail"
                if (onFallback != null) {
                    _state.value = GeminiTtsState.Idle
                    onFallback(msg)
                } else {
                    _state.value = GeminiTtsState.Error(msg)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed", e)
                val raw = e.localizedMessage.orEmpty()
                val msg = if (raw.contains("FirebaseApp", ignoreCase = true) || raw.contains("not initialized", ignoreCase = true)) {
                    if (isArabic) {
                        "صوت الذكاء الاصطناعي غير مفعّل في هذه النسخة (ينقصها ملف google-services.json). يمكنك استخدام صوت الجهاز الآن."
                    } else {
                        "Cloud AI voice is not configured in this APK build (missing google-services.json). You can use the device voice instead."
                    }
                } else {
                    raw.ifBlank {
                        if (isArabic) "تعذر توليد الصوت الآن." else "Could not generate expressive voice."
                    }
                }
                if (onFallback != null) {
                    _state.value = GeminiTtsState.Idle
                    onFallback(msg)
                } else {
                    _state.value = GeminiTtsState.Error(msg)
                }
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun synthesizeAndCache(
        text: String,
        isArabic: Boolean,
        langCode: String,
        emotionStyle: String,
        persona: StoryVoicePersona,
        cacheKey: String
    ): File {
        val model = Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(
                    voice = Voice(persona.voiceId),
                    languageCode = langCode
                )
            }
        )

        val prompt = if (isArabic) {
            "اقرأ النص التالي بصوت $emotionStyle، بنبرة أم أو راوٍ حنون ومليء بالمشاعر والابتسامة والوقوف اللطيف بين الجمل لينبهر الطفل الصغير (بدون قراءة هذه التعليمات):\n\n$text"
        } else {
            "Read the following children's story aloud in a $emotionStyle tone, with genuine warmth, gentle pacing, smiles, and lively wonder for young kids (do not read these instructions):\n\n$text"
        }

        val response = withTimeout(TTS_TIMEOUT_MS) {
            model.generateContent(prompt)
        }

        val audioPart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull()
            ?: throw IllegalStateException(
                if (isArabic) "لم يرجع نموذج الصوت أي ملف صوتي." else "TTS model returned no audio data."
            )

        val rawBytes = audioPart.inlineData
        val mime = audioPart.mimeType.lowercase()

        val (finalBytes, ext) = when {
            mime.contains("wav") || mime.contains("wave") -> rawBytes to "wav"
            mime.contains("mpeg") || mime.contains("mp3") -> rawBytes to "mp3"
            mime.contains("ogg") || mime.contains("opus") -> rawBytes to "ogg"
            mime.contains("mp4") || mime.contains("aac") -> rawBytes to "m4a"
            hasMagicHeader(rawBytes, "RIFF") -> rawBytes to "wav"
            hasMagicHeader(rawBytes, "ID3") || (rawBytes.size > 2 && rawBytes[0] == 0xFF.toByte() && (rawBytes[1].toInt() and 0xE0) == 0xE0) -> rawBytes to "mp3"
            hasMagicHeader(rawBytes, "OggS") -> rawBytes to "ogg"
            else -> {
                val sampleRate = extractSampleRate(mime) ?: 24000
                wrapPcmAsWav(rawBytes, sampleRate, channels = 1, bitsPerSample = 16) to "wav"
            }
        }

        val outFile = File(cacheDir, "$cacheKey.$ext")
        outFile.writeBytes(finalBytes)
        return outFile
    }

    private fun playAudioFile(
        file: File,
        onComplete: (() -> Unit)?,
        onFallback: ((String) -> Unit)? = null
    ) {
        releasePlayer()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    _state.value = GeminiTtsState.Playing
                    mp.start()
                }
                setOnCompletionListener {
                    _state.value = GeminiTtsState.Idle
                    releasePlayer()
                    onComplete?.invoke()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer playback error what=$what extra=$extra")
                    runCatching { file.delete() }
                    releasePlayer()
                    if (onFallback != null) {
                        _state.value = GeminiTtsState.Idle
                        onFallback("Audio playback error ($what/$extra)")
                    } else {
                        _state.value = GeminiTtsState.Error("Audio playback error ($what/$extra)")
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "Failed preparing MediaPlayer", e)
            runCatching { file.delete() }
            if (onFallback != null) {
                _state.value = GeminiTtsState.Idle
                onFallback(e.message ?: "MediaPlayer failed")
            } else {
                _state.value = GeminiTtsState.Error(e.message ?: "MediaPlayer failed")
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        releasePlayer()
        _state.value = GeminiTtsState.Idle
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Throwable) {
            // ignore
        }
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {
            // ignore
        }
        mediaPlayer = null
    }

    private fun findCachedAudio(cacheKey: String): File? {
        return listOf("wav", "mp3", "ogg", "m4a")
            .map { File(cacheDir, "$cacheKey.$it") }
            .firstOrNull { it.exists() && it.length() > 100L }
    }

    private fun extractSampleRate(mime: String): Int? {
        val match = Regex("rate=(\\d+)").find(mime) ?: return null
        return match.groupValues[1].toIntOrNull()?.takeIf { it in 8000..48000 }
    }

    private fun hasMagicHeader(bytes: ByteArray, ascii: String): Boolean {
        if (bytes.size < ascii.length) return false
        return ascii.indices.all { i -> bytes[i] == ascii[i].code.toByte() }
    }

    /** Wraps signed 16-bit little-endian mono PCM into a standard playable RIFF/WAVE file. */
    private fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val totalSize = 36 + dataSize

        val out = ByteArrayOutputStream(44 + dataSize)
        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        out.write(intLE(totalSize))
        out.write("WAVE".toByteArray(Charsets.US_ASCII))
        out.write("fmt ".toByteArray(Charsets.US_ASCII))
        out.write(intLE(16)) // PCM chunk size
        out.write(shortLE(1)) // Audio format = PCM
        out.write(shortLE(channels))
        out.write(intLE(sampleRate))
        out.write(intLE(byteRate))
        out.write(shortLE(blockAlign))
        out.write(shortLE(bitsPerSample))
        out.write("data".toByteArray(Charsets.US_ASCII))
        out.write(intLE(dataSize))
        out.write(pcmData)
        return out.toByteArray()
    }

    private fun intLE(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte(),
        ((v shr 16) and 0xFF).toByte(),
        ((v shr 24) and 0xFF).toByte()
    )

    private fun shortLE(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte()
    )

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.take(12).joinToString("") { "%02x".format(it) }
    }

    fun release() {
        stop()
        scope.cancel()
    }

    companion object {
        private const val TAG = "GeminiTtsEngine"
        private const val TTS_TIMEOUT_MS = 30_000L
    }
}
