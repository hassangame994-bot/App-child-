package com.example.core

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Bilingual speech & gentle audio feedback engine for young learners.
 * Uses Android's built-in TextToSpeech (AR / EN) and ToneGenerator chimes
 * with graceful fallback if a device lacks a TTS voice pack.
 */
class KidsAudioEngine(context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 45)
    } catch (_: Throwable) {
        null
    }

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    var soundEnabled: Boolean = true

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.setSpeechRate(0.9f)
                    tts?.setPitch(1.08f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }
                    })
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun speak(text: String, isArabic: Boolean) {
        if (!soundEnabled) return
        if (!ttsReady) return
        try {
            val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.US
            tts?.language = locale
            val utteranceId = UUID.randomUUID().toString()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } catch (_: Throwable) {
            _isSpeaking.value = false
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // ignore
        }
        _isSpeaking.value = false
    }

    fun playPop() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
        } catch (_: Throwable) {
            // ignore
        }
    }

    fun playSuccess() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 160)
        } catch (_: Throwable) {
            // ignore
        }
    }

    fun playOops() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 150)
        } catch (_: Throwable) {
            // ignore
        }
    }

    fun release() {
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
            // ignore
        }
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
            // ignore
        }
    }
}
