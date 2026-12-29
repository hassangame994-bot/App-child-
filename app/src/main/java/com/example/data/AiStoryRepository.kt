package com.example.data

import android.util.Log
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class GeneratedStoryPage(
    val text: String,
    val sceneKey: String, // home, lantern, masjid, moon, ark, sky, ocean, olive, oasis
    val emotionHint: String,
    val magicWordAr: String,
    val magicWordEn: String
)

data class GeneratedStoryChoice(
    val afterPageIndex: Int,
    val question: String,
    val goodOption: String,
    val hastyOption: String,
    val goodFeedback: String,
    val hastyHint: String
)

data class GeneratedExtraQuiz(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int
)

data class GeneratedStoryResult(
    val title: String,
    val subtitle: String,
    val category: String,
    val themeKey: String,
    val pages: List<GeneratedStoryPage>,
    val choice: GeneratedStoryChoice,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val extraQuiz: GeneratedExtraQuiz
)

sealed interface AiStoryGenState {
    data object Idle : AiStoryGenState
    data object Loading : AiStoryGenState
    data class Error(val message: String) : AiStoryGenState
}

/**
 * Creative Interactive Story Studio powered by Firebase AI Logic
 * (`gemini-4-hydrogen` LOW + `gemini-3.5-flash-lite` MINIMAL failover).
 * Creates rich 6-scene interactive picture-book adventures with dialogic choices,
 * tappable magic vocabulary words, 9 cohesive watercolor worlds, and double mastery quizzes.
 */
class AiStoryRepository {

    private val allowedSceneKeys = listOf("home", "lantern", "masjid", "moon", "ark", "sky", "ocean", "olive", "oasis")

    private val storySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Creative, memorable title (3-6 words)"),
            "subtitle" to Schema.string(description = "Warm summary of the adventure and lesson (6-10 words)"),
            "category" to Schema.string(description = "Short category label like مغامرة وقيم or تفكير وإبداع"),
            "pages" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "text" to Schema.string(description = "Rich expressive 2-4 sentences with vivid dialogue, emotion, and child-friendly wonder suitable for voice storytelling"),
                        "sceneKey" to Schema.enumeration(
                            values = allowedSceneKeys,
                            description = "Best matching cohesive watercolor storybook scene"
                        ),
                        "emotionHint" to Schema.string(description = "Vocal mood hint e.g. warm joyful, curious whisper, amazed, soothing bedtime"),
                        "magicWordAr" to Schema.string(description = "One key Arabic vocabulary word or Islamic phrase from this page (1-2 words)"),
                        "magicWordEn" to Schema.string(description = "Short English translation of magicWordAr (1-2 words)")
                    )
                ),
                description = "Exactly 6 rich sequential story scenes forming a real beginning, challenge, discovery, and heartwarming ending"
            ),
            "choice" to Schema.obj(
                properties = mapOf(
                    "question" to Schema.string(description = "Interactive moral/logic decision facing the hero midway through the story"),
                    "goodOption" to Schema.string(description = "Wise, kind, honest, or brave choice"),
                    "hastyOption" to Schema.string(description = "Hasty or unhelpful choice for gentle contrast"),
                    "goodFeedback" to Schema.string(description = "Warm encouraging praise explaining why this choice shines"),
                    "hastyHint" to Schema.string(description = "Gentle logical question encouraging the child to rethink and try again")
                )
            ),
            "quizQuestion" to Schema.string(description = "First comprehension quiz question checking real understanding of the plot"),
            "quizOptions" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 short distinct answer options"
            ),
            "correctOptionIndex" to Schema.integer(description = "0-based index of correct answer (0, 1, or 2)"),
            "extraQuizQuestion" to Schema.string(description = "Second quiz question checking the moral lesson or vocabulary word"),
            "extraQuizOptions" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 short distinct answer options"
            ),
            "extraCorrectIndex" to Schema.integer(description = "0-based index of correct answer (0, 1, or 2)")
        )
    )

    private val systemInstruction = content {
        text(
            "You are Noor, an award-winning creative children's author crafting original, imaginative, deeply engaging 6-scene interactive picture books. " +
                "NEVER write flat, boring, or repetitive summaries! Every story must have a vivid plot arc: lively opening, a friendly companion, an intriguing puzzle or moral dilemma, clever logical thinking by the hero, natural heartfelt dialogue, and a satisfying heartwarming ending. " +
                "Weave positive Islamic manners naturally where fitting (بسم الله، الحمد لله، ما شاء الله، سبحان الله، أستغفر الله، جزاك الله خيراً، السلام عليكم، loving & obeying Mom & Dad immediately). " +
                "CRITICAL: NEVER fabricate, invent, or alter Quran verses or Hadith quotes. " +
                "Vary the sceneKey richly across the 6 pages using ONLY: [home, lantern, masjid, moon, ark, sky, ocean, olive, oasis]."
        )
    }

    private fun buildModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storySchema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = systemInstruction
        )

    private val primaryModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is ResponseStoppedException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "quota", "rate limit", "resource_exhausted", "high demand").any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary story model timed out, failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary story model hit transient error, failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateStory(
        heroName: String,
        childAge: Int,
        themeKey: String,
        language: AppLanguage,
        companionKey: String = "bunny",
        settingKey: String = "oasis",
        ageGroup: String = "5-7"
    ): GeneratedStoryResult {
        val langDesc = if (language.isArabic) {
            "warm, vivid, clear Arabic with helpful diacritics (tashkeel) on Islamic phrases and key learning words"
        } else {
            "warm, vivid, child-friendly English"
        }

        val companionDesc = when (companionKey) {
            "kitten" -> "a curious fluffy white kitten"
            "bluebird" -> "a cheerful singing bluebird"
            "lamb" -> "a gentle fluffy white lamb"
            "fawn" -> "a thoughtful spotted little fawn"
            "whale" -> "a friendly gentle blue whale"
            else -> "a clever smiling cream bunny"
        }

        val settingDesc = when (settingKey) {
            "ark" -> "a grand carved wooden ship beneath a golden rainbow"
            "sky" -> "a lantern-lit rooftop terrace beneath shooting stars"
            "ocean" -> "a sunlit turquoise underwater coral reef sanctuary"
            "olive" -> "a blooming olive and pomegranate orchard beside a brook"
            "lantern" -> "a twilight jacaranda garden glowing with fireflies"
            "masjid" -> "a sunny turquoise-domed masjid courtyard"
            else -> "a warm golden Arabian oasis courtyard with date palms"
        }

        val themePrompt = when (themeKey) {
            "mom" -> "Listening lovingly to Mom right away, turning a chore into a fun mystery, saying Bismillah & Alhamdulillah"
            "honesty" -> "Finding a mysterious lost treasure, using logic to trace its owner, bravely choosing honesty"
            "animals" -> "Rescuing and comforting a thirsty/scared creature using calm patience and mercy"
            "curious" -> "Asking bold smart 'why?' science & nature questions that spark awe at Allah's creation"
            "bedtime" -> "A magical soothing evening adventure ending peacefully with gratitude and safety"
            else -> "A surprising imaginative quest full of teamwork, kindness, clever problem-solving, and joy"
        }

        val ageGuidance = when (ageGroup) {
            "2-4" -> "Short rhythmic sentences, sensory sounds, lots of warmth and simple repetition for toddlers aged 2-4."
            "8-10" -> "Richer mystery, clever logical clues, expressive dialogue, and deeper moral reflection for kids aged 8-10."
            else -> "Balanced lively dialogue, playful curiosity, and clear cause-and-effect for kids aged 5-7."
        }

        val prompt = """
            Craft a completely original, wildly creative 6-scene interactive children's story in $langDesc!
            Hero name: "$heroName" (profile age $childAge).
            Age style: $ageGuidance
            Friendly companion: $companionDesc.
            Main setting: $settingDesc (sceneKey "$settingKey" should appear in the adventure, plus vary other sceneKeys across the 6 scenes!).
            Core theme & lesson: $themePrompt.
            Creativity seed: ${System.currentTimeMillis() % 1_000_000}.
            Requirements:
            - Exactly 6 scenes with natural dialogue and rich emotion for read-aloud TTS.
            - Include a real magicWordAr + magicWordEn on every page.
            - Include 1 meaningful mid-story decision choice (wise vs hasty with gentle hint).
            - Include 2 distinct comprehension & lesson quiz questions (each with 3 options).
            - Never invent or alter Quran verses or Hadith texts.
        """.trimIndent()

        val rawJson = runWithFallback { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buf.append(delta)
            }
            buf.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException(
                if (language.isArabic) "لم تصل القصة الجديدة، حاول مجدداً." else "Empty story response. Please try again."
            )
        }

        val trimmed = rawJson.trim()
        val s = trimmed.indexOf('{')
        val e = trimmed.lastIndexOf('}')
        val obj = JSONObject(if (s >= 0 && e > s) trimmed.substring(s, e + 1) else trimmed)
        val pagesArr = obj.getJSONArray("pages")
        val pages = (0 until pagesArr.length()).map { i ->
            val p = pagesArr.getJSONObject(i)
            val key = p.optString("sceneKey", defaultSceneForIndex(i, settingKey))
            GeneratedStoryPage(
                text = p.getString("text"),
                sceneKey = if (key in allowedSceneKeys) key else defaultSceneForIndex(i, settingKey),
                emotionHint = p.optString("emotionHint", "warm joyful storyteller"),
                magicWordAr = p.optString("magicWordAr", "بسم الله"),
                magicWordEn = p.optString("magicWordEn", "Bismillah")
            )
        }

        val choiceObj = obj.optJSONObject("choice")
        val choice = GeneratedStoryChoice(
            afterPageIndex = (pages.size / 2 - 1).coerceAtLeast(1),
            question = choiceObj?.optString("question")?.takeIf { it.isNotBlank() }
                ?: if (language.isArabic) "لو كنت مكان البطل، ماذا تختار؟" else "What would you choose as the hero?",
            goodOption = choiceObj?.optString("goodOption")?.takeIf { it.isNotBlank() }
                ?: if (language.isArabic) "أختار التصرف الصادق واللطيف" else "Choose honesty and kindness",
            hastyOption = choiceObj?.optString("hastyOption")?.takeIf { it.isNotBlank() }
                ?: if (language.isArabic) "أتصرف بتسرع دون تفكير" else "Act hastily without thinking",
            goodFeedback = choiceObj?.optString("goodFeedback")?.takeIf { it.isNotBlank() }
                ?: if (language.isArabic) "أحسنت يا بطل! اختيار حكيم!" else "Awesome wise choice!",
            hastyHint = choiceObj?.optString("hastyHint")?.takeIf { it.isNotBlank() }
                ?: if (language.isArabic) "فكّر بهدوء وجرّب الاختيار الألطف!" else "Pause and try the kinder choice!"
        )

        val optsArr = obj.getJSONArray("quizOptions")
        val opts = (0 until optsArr.length()).map { optsArr.getString(it) }

        val extraOptsArr = obj.optJSONArray("extraQuizOptions")
        val extraOpts = if (extraOptsArr != null && extraOptsArr.length() >= 2) {
            (0 until extraOptsArr.length()).map { extraOptsArr.getString(it) }
        } else {
            if (language.isArabic) listOf("الصدق والرفق", "العناد", "عدم التفكير") else listOf("Honesty & kindness", "Stubbornness", "Not thinking")
        }

        return GeneratedStoryResult(
            title = obj.getString("title"),
            subtitle = obj.getString("subtitle"),
            category = obj.getString("category"),
            themeKey = themeKey,
            pages = pages,
            choice = choice,
            quizQuestion = obj.getString("quizQuestion"),
            quizOptions = opts,
            correctOptionIndex = obj.optInt("correctOptionIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
            extraQuiz = GeneratedExtraQuiz(
                question = obj.optString(
                    "extraQuizQuestion",
                    if (language.isArabic) "ما القيمة الجميلة التي تعلّمناها؟" else "What lovely value did we learn?"
                ),
                options = extraOpts,
                correctOptionIndex = obj.optInt("extraCorrectIndex", 0).coerceIn(0, (extraOpts.size - 1).coerceAtLeast(0))
            )
        )
    }

    private fun defaultSceneForIndex(idx: Int, preferred: String): String {
        val pool = listOf(preferred, "home", "olive", "oasis", "lantern", "masjid", "sky", "ocean", "ark", "moon")
            .distinct()
        return pool[idx % pool.size]
    }

    companion object {
        private const val TAG = "AiStoryRepository"
        private const val PRIMARY_TIMEOUT_MS = 28_000L
        private const val FALLBACK_TIMEOUT_MS = 38_000L
    }
}
