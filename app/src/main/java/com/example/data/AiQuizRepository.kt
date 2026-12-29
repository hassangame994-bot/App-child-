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

data class AiGeneratedQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val praiseIfCorrect: String,
    val hintIfWrong: String
)

data class AiAdaptiveQuizResult(
    val coachGreeting: String,
    val topicLabel: String,
    val questions: List<AiGeneratedQuestion>
)

data class AiCoachReview(
    val headline: String,
    val encouragement: String,
    val nextTip: String
)

sealed interface AiQuizUiState {
    data object Idle : AiQuizUiState
    data object Loading : AiQuizUiState
    data class Ready(val quiz: AiAdaptiveQuizResult) : AiQuizUiState
    data class Error(val message: String) : AiQuizUiState
}

sealed interface AiReviewUiState {
    data object Idle : AiReviewUiState
    data object Loading : AiReviewUiState
    data class Ready(val review: AiCoachReview) : AiReviewUiState
    data class Error(val message: String) : AiReviewUiState
}

/**
 * Powers Noor Kids' adaptive quiz generator and gentle Islamic moral coach
 * through Firebase AI Logic (no client API keys required).
 */
class AiQuizRepository {

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "coachGreeting" to Schema.string(description = "Warm 1-sentence greeting tailored to child age"),
            "topicLabel" to Schema.string(description = "Short topic badge label"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Short child-friendly quiz question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 3 short answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the correct choice (0, 1, or 2)"),
                        "praiseIfCorrect" to Schema.string(description = "Warm praise when child gets it right"),
                        "hintIfWrong" to Schema.string(description = "Gentle kind tip if child chooses wrong")
                    )
                ),
                description = "Exactly 3 fresh adaptive quiz questions"
            )
        )
    )

    private val reviewSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short celebratory headline"),
            "encouragement" to Schema.string(description = "Warm encouraging 1-2 sentence message"),
            "nextTip" to Schema.string(description = "One gentle logical learning tip for next time")
        )
    )

    private val systemPrompt = content {
        text(
            "You are Noor, a warm, gentle, trustworthy children's educator for kids aged 4 to 8. " +
                "Always stay completely child-safe, positive, encouraging, and age-appropriate. " +
                "When writing Arabic, use simple clear Modern Standard Arabic with natural positive phrases " +
                "like «بسم الله», «ما شاء الله», «الحمد لله», «جزاك الله خيراً» when appropriate. " +
                "When asked about Hadiths or Adhkar, NEVER invent or alter a Prophet's Hadith quote — " +
                "only ask about authentic well-known meanings, manners, daily phrases, values, words, or logic. " +
                "Keep sentences very short so a 5-to-8 year old can read or listen easily."
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryQuizModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, quizSchema)
    }
    private val fallbackQuizModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, quizSchema)
    }

    private val primaryReviewModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, reviewSchema)
    }
    private val fallbackReviewModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, reviewSchema)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is ResponseStoppedException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateAdaptiveQuiz(
        childName: String,
        childAge: Int,
        language: AppLanguage,
        topicKey: String,
        recentMistakes: List<String>
    ): AiAdaptiveQuizResult {
        val langLabel = if (language.isArabic) "Arabic" else "English"
        val weakAreasText = if (recentMistakes.isEmpty()) {
            "None recorded yet — start with fun encouraging basics."
        } else {
            recentMistakes.take(5).joinToString("; ")
        }
        val topicDesc = when (topicKey) {
            "values" -> "Islamic manners, listening to Mom & Dad, honesty, kindness, saying Bismillah/Alhamdulillah/Jazak Allahu Khayran"
            "adhkar" -> "Daily Adhkar occasions and simple authentic Islamic etiquette"
            "words" -> "Arabic & English animal/nature vocabulary and first-letter recognition"
            "logic" -> "Fun logical thinking, cause-and-effect, and curious everyday science questions"
            else -> "A lively mix of Islamic manners, daily phrases, vocabulary, and logical thinking"
        }

        val prompt = """
            Generate exactly 3 brand-new interactive multiple-choice quiz questions in $langLabel for a $childAge-year-old child named "$childName".
            Topic focus: $topicDesc.
            Recent mistakes to gently reinforce (without scolding): $weakAreasText.
            Variety seed: ${System.currentTimeMillis() % 100000}.
            Each question must have exactly 3 distinct short options and a valid correctIndex (0, 1, or 2).
            Randomize which index holds the correct answer across the 3 questions.
        """.trimIndent()

        val rawJson = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException(
                if (language.isArabic) "لم يصل رد من الذكاء الاصطناعي، حاول مجدداً." else "Empty response from AI coach. Please try again."
            )
        }

        val obj = parseJsonObject(rawJson)
        val greeting = obj.optString(
            "coachGreeting",
            if (language.isArabic) "أهلاً بك يا $childName!" else "Welcome, $childName!"
        )
        val topicLabel = obj.optString(
            "topicLabel",
            if (language.isArabic) "اختبار ذكي" else "Smart Quiz"
        )
        val arr = obj.getJSONArray("questions")
        val questions = (0 until arr.length()).mapNotNull { i ->
            val q = arr.getJSONObject(i)
            val optsArr = q.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { j -> optsArr.getString(j) }.filter { it.isNotBlank() }
            if (opts.isEmpty()) return@mapNotNull null
            val safeIdx = q.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex)
            AiGeneratedQuestion(
                prompt = q.getString("prompt"),
                options = opts,
                correctIndex = safeIdx,
                praiseIfCorrect = q.optString(
                    "praiseIfCorrect",
                    if (language.isArabic) "ما شاء الله! إجابة رائعة!" else "Awesome job!"
                ),
                hintIfWrong = q.optString(
                    "hintIfWrong",
                    if (language.isArabic) "فكّر بلطف وجرّب مجدداً!" else "Think calmly and try again!"
                )
            )
        }
        if (questions.isEmpty()) {
            throw IllegalStateException(
                if (language.isArabic) "لم يتم إنشاء أسئلة صالحة، حاول مجدداً." else "No valid quiz questions generated. Please retry."
            )
        }
        return AiAdaptiveQuizResult(
            coachGreeting = greeting,
            topicLabel = topicLabel,
            questions = questions
        )
    }

    suspend fun reviewPerformance(
        childName: String,
        childAge: Int,
        language: AppLanguage,
        score: Int,
        total: Int,
        topicLabel: String,
        missedPrompts: List<String>
    ): AiCoachReview {
        val langLabel = if (language.isArabic) "Arabic" else "English"
        val missedDesc = if (missedPrompts.isEmpty()) "Perfect score, no mistakes!" else missedPrompts.joinToString("; ")
        val prompt = """
            Give a short, super warm encouraging review in $langLabel for a $childAge-year-old child named "$childName".
            They scored $score out of $total on "$topicLabel".
            Questions they missed: $missedDesc.
            Keep headline <= 5 words, encouragement 1-2 short sentences, and nextTip 1 simple actionable sentence.
        """.trimIndent()

        val rawJson = runWithFallback(primaryReviewModel, fallbackReviewModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Empty review response")
        }

        val obj = parseJsonObject(rawJson)
        return AiCoachReview(
            headline = obj.optString("headline", if (language.isArabic) "أحسنت يا بطل!" else "Great Effort!"),
            encouragement = obj.optString("encouragement", ""),
            nextTip = obj.optString("nextTip", "")
        )
    }

    private fun parseJsonObject(raw: String): JSONObject {
        val trimmed = raw.trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        val candidate = if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
        return JSONObject(candidate)
    }

    companion object {
        private const val TAG = "AiQuizRepository"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
        private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand",
            "resource exhausted", "resource_exhausted",
            "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }
}
