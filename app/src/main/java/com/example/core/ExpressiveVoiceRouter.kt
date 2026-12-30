package com.example.core

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VoiceSource {
    IDLE,
    GEMINI_WARM,
    DEVICE_FALLBACK
}

enum class VoiceTone(
    val persona: StoryVoicePersona,
    val emotionPrompt: String
) {
    LESSON(
        persona = StoryVoicePersona.KORE,
        emotionPrompt = "cheerful, crystal-clear, caring elementary teacher smiling while teaching kids"
    ),
    STORY(
        persona = StoryVoicePersona.AOEDE,
        emotionPrompt = "warm, loving, expressive mother telling an enchanting children's story"
    ),
    PRAISE(
        persona = StoryVoicePersona.PUCK,
        emotionPrompt = "excited, proud, joyful, celebratory friend cheering a child warmly"
    ),
    CALM(
        persona = StoryVoicePersona.ZEPHYR,
        emotionPrompt = "gentle, peaceful, soothing, affectionate calm voice"
    )
}

/**
 * Unified expressive voice router across the whole app:
 * - Primary: Emotional `GeminiTtsEngine` (`gemini-3.1-flash-tts-preview`) with disk caching for instant replay.
 * - Automatic Fallback: Upgraded local `KidsAudioEngine` (natural Arabic voice selection + improved phonics)
 *   whenever offline, missing `google-services.json`, rate-limited, or timing out — zero jarring errors for kids!
 */
class ExpressiveVoiceRouter(
    private val context: Context,
    private val geminiTts: GeminiTtsEngine,
    private val localAudio: KidsAudioEngine
) {
    private val _activeSource = MutableStateFlow(VoiceSource.IDLE)
    val activeSource: StateFlow<VoiceSource> = _activeSource.asStateFlow()

    private var praiseIdx = 0

    var warmVoiceEnabled: Boolean = true

    fun chooseRoute(
        soundEnabled: Boolean,
        preferWarmVoice: Boolean,
        firebaseAvailable: Boolean
    ): VoiceSource = when {
        !soundEnabled -> VoiceSource.IDLE
        preferWarmVoice && firebaseAvailable -> VoiceSource.GEMINI_WARM
        else -> VoiceSource.DEVICE_FALLBACK
    }

    fun speak(
        text: String,
        isArabic: Boolean,
        tone: VoiceTone = VoiceTone.LESSON,
        onComplete: (() -> Unit)? = null
    ) {
        if (!localAudio.soundEnabled || text.isBlank()) {
            _activeSource.value = VoiceSource.IDLE
            onComplete?.invoke()
            return
        }

        val route = chooseRoute(
            soundEnabled = localAudio.soundEnabled,
            preferWarmVoice = warmVoiceEnabled,
            firebaseAvailable = isFirebaseReady(context)
        )

        if (route == VoiceSource.GEMINI_WARM) {
            localAudio.stopSpeaking()
            _activeSource.value = VoiceSource.GEMINI_WARM
            geminiTts.speakExpressive(
                text = text,
                isArabic = isArabic,
                emotionStyle = tone.emotionPrompt,
                persona = tone.persona,
                onComplete = {
                    _activeSource.value = VoiceSource.IDLE
                    onComplete?.invoke()
                },
                onFallback = {
                    _activeSource.value = VoiceSource.DEVICE_FALLBACK
                    val fallbackPitch = when (tone) {
                        VoiceTone.PRAISE -> 1.12f
                        VoiceTone.CALM -> 1.00f
                        else -> 1.06f
                    }
                    localAudio.speak(
                        text = text,
                        isArabic = isArabic,
                        pitch = fallbackPitch,
                        onComplete = {
                            _activeSource.value = VoiceSource.IDLE
                            onComplete?.invoke()
                        }
                    )
                }
            )
        } else {
            geminiTts.stop()
            _activeSource.value = VoiceSource.DEVICE_FALLBACK
            val pitch = when (tone) {
                VoiceTone.PRAISE -> 1.12f
                VoiceTone.CALM -> 1.00f
                else -> 1.06f
            }
            localAudio.speak(
                text = text,
                isArabic = isArabic,
                pitch = pitch,
                onComplete = {
                    _activeSource.value = VoiceSource.IDLE
                    onComplete?.invoke()
                }
            )
        }
    }

    fun speakCelebrationPraise(isArabic: Boolean, onComplete: (() -> Unit)? = null) {
        val phrase = pickPraisePhrase(isArabic, praiseIdx++)
        speak(phrase, isArabic, tone = VoiceTone.PRAISE, onComplete = onComplete)
    }

    fun stop() {
        geminiTts.stop()
        localAudio.stopSpeaking()
        _activeSource.value = VoiceSource.IDLE
    }

    companion object {
        val PRAISE_AR: List<String> = listOf(
            "ما شاءَ اللّهُ! إجابَةٌ رائعَةٌ يا بَطَل!",
            "بارَكَ اللّهُ فيكَ! أَبدَعْتَ اليَوم!",
            "تَبارَكَ اللّهُ! عَبْقَريٌّ صَغيرٌ ومُمَيَّز!",
            "الحَمدُ لِلّهِ! أَنهَيتَ التَّحدِّي بِنجاحٍ باهِر!"
        )
        val PRAISE_EN: List<String> = listOf(
            "MashaAllah! Brilliant answer, superstar!",
            "BarakAllahu feek! You did wonderfully today!",
            "TabarakAllah! Such smart and thoughtful work!",
            "Alhamdulillah! You mastered the challenge!"
        )

        fun pickPraisePhrase(isArabic: Boolean, index: Int): String {
            val list = if (isArabic) PRAISE_AR else PRAISE_EN
            return list[Math.floorMod(index, list.size)]
        }
    }
}
