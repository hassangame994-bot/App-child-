package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.core.ExpressiveVoiceRouter
import com.example.core.GeminiTtsEngine
import com.example.core.KidsAudioEngine
import com.example.core.VoiceSource
import com.example.data.AiQuizUiState
import com.example.data.AiReviewUiState
import com.example.data.RealWordMediaCatalog
import com.example.data.VideoStoriesCatalog
import com.example.model.AppLanguage
import com.example.ui.components.ConceptArtLibrary
import com.example.ui.components.RealWordPhoto
import com.example.ui.components.VideoStoryTheaterBox
import com.example.ui.screens.SmartQuizHubScreen
import com.example.ui.theme.NoorKidsTheme
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorLiveAuditRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun coilOkHttpClientAddsDescriptiveUserAgentHeader() {
        var capturedUserAgent: String? = null
        var capturedAccept: String? = null

        val baseClient = NoorImageConfig.buildCoilOkHttpClient()
        val testClient = baseClient.newBuilder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedUserAgent = req.header("User-Agent")
                capturedAccept = req.header("Accept")
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("".toResponseBody("image/jpeg".toMediaType()))
                    .build()
            }
            .build()

        val req = Request.Builder()
            .url("https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e1/FullMoon2010.jpg/330px-FullMoon2010.jpg")
            .build()

        testClient.newCall(req).execute().use { resp ->
            assertEquals(200, resp.code)
        }

        assertNotNull("Coil User-Agent header must be set", capturedUserAgent)
        assertTrue(
            "User-Agent must identify NoorKids (not bare okhttp) to avoid Wikimedia HTTP 403",
            capturedUserAgent!!.contains("NoorKids/1.0")
        )
        assertTrue(capturedAccept!!.contains("image/"))
    }

    @Test
    fun bundledWordDrawablesResolveInAndroidResources() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundledKeys = listOf(
            "book", "knowledge", "water", "zamzam", "kaaba", "earth", "graduation",
            "masjid", "mihrab", "moon", "house", "ark", "garden", "desert", "light",
            "seed", "space", "star", "ocean"
        )
        bundledKeys.forEach { key ->
            val resId = RealWordMediaCatalog.bundledDrawableRes(key)
            assertNotNull("Missing bundled drawable for '$key'", resId)
            val drawable = context.getDrawable(resId!!)
            assertNotNull("Drawable failed to inflate for '$key'", drawable)
        }
    }

    @Test
    fun conceptArtCoversPreviouslyMismatchedWords() {
        val fixedWords = listOf(
            "shirt", "pen", "tasbih", "honesty", "trustworthiness", "patience",
            "teamwork", "cleanliness", "hospitality", "smile", "compass", "gravity",
            "spectrum", "team", "creativity", "leadership", "ant", "hoopoe"
        )
        fixedWords.forEach { key ->
            assertNotNull(
                "Concept cartoon illustration missing for '$key'",
                ConceptArtLibrary.specOrNull(key)
            )
            assertTrue(
                "hasVisualMatch must return true for '$key'",
                RealWordMediaCatalog.hasVisualMatch(key)
            )
        }
    }

    @Test
    fun expressiveVoiceRouterSelectsWarmGeminiAndFallsBackSafely() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val local = KidsAudioEngine(context)
        val gemini = GeminiTtsEngine(context)
        val router = ExpressiveVoiceRouter(context, gemini, local)

        try {
            assertEquals(
                VoiceSource.GEMINI_WARM,
                router.chooseRoute(soundEnabled = true, preferWarmVoice = true, firebaseAvailable = true)
            )
            assertEquals(
                VoiceSource.DEVICE_FALLBACK,
                router.chooseRoute(soundEnabled = true, preferWarmVoice = true, firebaseAvailable = false)
            )
            assertEquals(
                VoiceSource.DEVICE_FALLBACK,
                router.chooseRoute(soundEnabled = true, preferWarmVoice = false, firebaseAvailable = true)
            )
            assertEquals(
                VoiceSource.IDLE,
                router.chooseRoute(soundEnabled = false, preferWarmVoice = true, firebaseAvailable = true)
            )

            // Verify natural Arabic phonetic normalization for bare diacritics
            assertEquals("بَا", local.normalizeSpeechText("بَ", isArabic = true))
            assertEquals("تَا", local.normalizeSpeechText("تَ", isArabic = true))
            assertEquals("أَسَدٌ", local.normalizeSpeechText("أَسَدٌ", isArabic = true))

            // Verify varied joyful Islamic praise phrases
            val p0 = ExpressiveVoiceRouter.pickPraisePhrase(isArabic = true, index = 0)
            val p1 = ExpressiveVoiceRouter.pickPraisePhrase(isArabic = true, index = 1)
            assertTrue(p0 != p1)
            assertTrue(p0.contains("اللّه") || p0.contains("شاء"))
        } finally {
            router.stop()
            gemini.release()
            local.release()
        }
    }

    @Test
    fun realWordPhotoRendersBundledConceptAndRemoteModesWithoutCrashing() {
        composeRule.setContent {
            NoorKidsTheme {
                Column {
                    RealWordPhoto(keyOrCode = "book", contentDescription = "Book", modifier = Modifier.size(96.dp))
                    RealWordPhoto(keyOrCode = "water", contentDescription = "Water", modifier = Modifier.size(96.dp))
                    RealWordPhoto(keyOrCode = "kaaba", contentDescription = "Kaaba", modifier = Modifier.size(96.dp))
                    RealWordPhoto(keyOrCode = "shirt", contentDescription = "Shirt", modifier = Modifier.size(96.dp))
                    RealWordPhoto(keyOrCode = "smile", contentDescription = "Smile", modifier = Modifier.size(96.dp))
                    RealWordPhoto(keyOrCode = "lion", contentDescription = "Lion", useAlternate = true, modifier = Modifier.size(96.dp))
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun smartQuizHubModesAndOfflineFallbackNavigateCleanly() {
        var aiTriggered = false
        composeRule.setContent {
            NoorKidsTheme {
                SmartQuizHubScreen(
                    language = AppLanguage.AR,
                    aiQuizState = AiQuizUiState.Error("اختبار بدون إنترنت"),
                    aiReviewState = AiReviewUiState.Idle,
                    onGenerateAiQuiz = { aiTriggered = true },
                    onRequestAiReview = { _, _, _, _ -> },
                    onResetAiStates = {},
                    onSpeak = { _, _ -> },
                    onRecordMistake = { _, _ -> },
                    onQuizReward = { _, _, _, _ -> },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("quiz_mode_ai").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        // AI quiz mode opens cleanly without crash (aiTriggered stays false until retry tapped)
        assertTrue(!aiTriggered)
    }

    @Test
    fun videoStoryTheaterBoxDisplaysVerifiedDirectStoryControls() {
        val story = VideoStoriesCatalog.allStories.first()
        composeRule.setContent {
            NoorKidsTheme {
                VideoStoryTheaterBox(
                    story = story,
                    language = AppLanguage.AR,
                    onVideoInteracted = {},
                    onSpeak = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("video_play_button").assertIsDisplayed()
        composeRule.onNodeWithTag("video_open_youtube_button").assertIsDisplayed()
        composeRule.onNodeWithTag("video_listen_summary_button").assertIsDisplayed()
    }
}
