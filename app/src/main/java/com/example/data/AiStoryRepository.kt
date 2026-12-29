package com.example.data

import android.util.Log
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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
    val sceneKey: String, // home, lantern, masjid, moon, rabbit, seed, space
    val emotionHint: String
)

data class GeneratedStoryResult(
    val title: String,
    val subtitle: String,
    val category: String,
    val themeKey: String,
    val pages: List<GeneratedStoryPage>,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int
)

sealed interface AiStoryGenState {
    data object Idle : AiStoryGenState
    data object Loading : AiStoryGenState
    data class Error(val message: String) : AiStoryGenState
}

/**
 * Generates unlimited, constantly changing, emotionally rich bilingual children's stories
 * through Firebase AI Logic (`gemini-4-hydrogen` LOW + `gemini-3.5-flash-lite` MINIMAL failover).
 */
class AiStoryRepository {

    private val storySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Warm catchy story title (3-6 words)"),
            "subtitle" to Schema.string(description = "Short moral or curiosity teaser (5-8 words)"),
            "category" to Schema.string(description = "Short badge label like قيم وأخلاق or مغامرة"),
            "pages" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "text" to Schema.string(description = "Expressive, warm 2-3 short sentences ideal for read-aloud storytelling"),
                        "sceneKey" to Schema.enumeration(
                            values = listOf("home", "lantern", "masjid", "moon", "rabbit", "seed", "space"),
                            description = "Best matching painterly storybook illustration for this scene"
                        ),
                        "emotionHint" to Schema.string(description = "Short vocal mood hint like joyful, curious, gentle, amazed")
                    )
                ),
                description = "Exactly 4 distinct sequential story pages with different sceneKeys"
            ),
            "quizQuestion" to Schema.string(description = "Simple gentle comprehension question about the story"),
            "quizOptions" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 short distinct answer options"
            ),
            "correctOptionIndex" to Schema.integer(description = "0-based index of the correct answer (0, 1, or 2)")
        )
    )

    private val systemInstruction = content {
        text(
            "You are Noor, a beloved, gifted children's storybook author writing for kids aged 3 to 8. " +
                "Every story MUST be lively, heartwarming, imaginative, visually vivid, and full of gentle emotion so the child never gets bored! " +
                "Include natural positive Islamic manners where fitting (saying «بسم الله» before starting/eating, «الحمد لله» when thankful, «ما شاء الله» when amazed, listening lovingly to Mom & Dad, asking smart curious questions, being honest and kind to animals). " +
                "NEVER invent or alter Hadith quotes or Quran verses. " +
                "Assign a DIFFERENT sceneKey from [home, lantern, masjid, moon, rabbit, seed, space] to each of the 4 pages so the picture changes dynamically on every single page!"
        )
    }

    private fun buildModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = systemInstruction
        )

    private val primaryModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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
        language: AppLanguage
    ): GeneratedStoryResult {
        val langName = if (language.isArabic) "Arabic (warm, simple, clear Modern Standard Arabic with light diacritics on key words)" else "English"
        val themePrompt = when (themeKey) {
            "mom" -> "Listening happily to Mom right away, saying Bismillah & Alhamdulillah, warm cozy family moments"
            "honesty" -> "Finding something lost, thinking logically, choosing honesty and returning it bravely"
            "animals" -> "Showing mercy and kindness to a thirsty bird, kitten, or forest animals and praising Allah's creation"
            "curious" -> "A curious child asking smart logical 'why?' questions about stars, seeds, rain, or nature"
            "bedtime" -> "A calm, magical, soothing bedtime story about gratitude, crescent moon, and sleeping peacefully"
            else -> "A joyful surprise adventure with animals, friendship, sharing, and good manners"
        }

        val prompt = """
            Create a brand-new, completely original 4-page children's story in $langName.
            Hero name: "$heroName" (age $childAge).
            Theme: $themePrompt.
            Variety seed: ${System.currentTimeMillis() % 999999}.
            Make dialogue warm and expressive so it sounds wonderful when read aloud!
            Each page MUST pick a DIFFERENT sceneKey from: home, lantern, masjid, moon, rabbit, seed, space.
            End with a fun 3-option comprehension quiz question (correctOptionIndex 0, 1, or 2).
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

        val obj = JSONObject(rawJson)
        val pagesArr = obj.getJSONArray("pages")
        val pages = (0 until pagesArr.length()).map { i ->
            val p = pagesArr.getJSONObject(i)
            GeneratedStoryPage(
                text = p.getString("text"),
                sceneKey = p.optString("sceneKey", defaultSceneForIndex(i)),
                emotionHint = p.optString("emotionHint", "warm joyful storyteller")
            )
        }
        val optsArr = obj.getJSONArray("quizOptions")
        val opts = (0 until optsArr.length()).map { optsArr.getString(it) }

        return GeneratedStoryResult(
            title = obj.getString("title"),
            subtitle = obj.getString("subtitle"),
            category = obj.getString("category"),
            themeKey = themeKey,
            pages = pages,
            quizQuestion = obj.getString("quizQuestion"),
            quizOptions = opts,
            correctOptionIndex = obj.optInt("correctOptionIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
        )
    }

    private fun defaultSceneForIndex(idx: Int): String = when (idx % 4) {
        0 -> "home"
        1 -> "lantern"
        2 -> "masjid"
        else -> "moon"
    }

    companion object {
        private const val TAG = "AiStoryRepository"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
    }
}
