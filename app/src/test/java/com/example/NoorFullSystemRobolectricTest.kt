package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.core.GeminiTtsState
import com.example.core.StoryVoicePersona
import com.example.data.AiStoryGenState
import com.example.data.DailyWordCatalog90
import com.example.data.InteractiveScenes48
import com.example.data.LifeSituations90
import com.example.data.ParentInsightsHelper
import com.example.data.Curriculum90Days
import com.example.data.ProphetVideoStories
import com.example.data.RealWordMediaCatalog
import com.example.data.SequentialAlphabetSyllabus
import com.example.data.VideoStoriesCatalog
import com.example.data.local.ChildProfileEntity
import com.example.data.local.QuizMistakeEntity
import com.example.data.local.SpacedReviewItemEntity
import com.example.model.AppLanguage
import com.example.ui.NoorUiState
import com.example.ui.components.TopKidHeader
import com.example.ui.components.splitStorySentences
import com.example.ui.components.storybookDrawableForKey
import com.example.ui.components.storybookDrawableForPage
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.theme.NoorKidsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Full-system Robolectric audit verifying:
 * - All 22 bundled img_* drawables decode to valid bitmaps
 * - All 180 words have strictly unique artCodes and valid offline/online artwork
 * - All 42 video stories (20 moral + 22 prophets), 48 interactive scenes & 90 life situations
 * - StorySceneArt uses 16+ distinct paintings (eliminating heavy repetition)
 * - Read-Along sentence splitting & tap-to-hear story playback
 * - Bedtime Calm Mode theme toggle & Stories banner
 * - Garden of Good Deeds growth stage & interactive RewardsScreen
 * - ParentDashboard insights (weak areas, SRS due reviews, daily offline family activity) in RTL & LTR
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorFullSystemRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun allBundledStoryAndWordDrawablesDecodeIntoValidBitmaps() {
        val drawableNames = listOf(
            "img_kids_hero_1798530607387",
            "img_story_bedtime_moon_1798534667656",
            "img_story_desert_oasis_1798535143993",
            "img_story_home_bismillah_1798534666162",
            "img_story_kind_bird_masjid_1798534666973",
            "img_story_lantern_honesty_1798534666887",
            "img_story_noah_ark_1798535141809",
            "img_story_olive_garden_1798535143138",
            "img_story_rabbit_1798530606560",
            "img_story_seed_1798530606404",
            "img_story_space_1798530606475",
            "img_story_starry_sky_1798535142159",
            "img_story_whale_ocean_1798535143952",
            "img_word_clear_water_1798620981159",
            "img_word_earth_nature_1798620981922",
            "img_word_graduation_trophy_1798620981763",
            "img_word_kaaba_makkah_1798620981327",
            "img_word_quran_book_1798620981484",
            "img_story_ant_hoopoe_1798621922605",
            "img_story_zamzam_oasis_1798621924037",
            "img_story_kind_family_1798621924695",
            "img_story_pomegranate_orchard_1798621925848",
            "img_story_science_discovery_1798621924780"
        )
        drawableNames.forEach { name ->
            val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
            assertTrue("Missing drawable resource: $name", resId != 0)
            val bmp = BitmapFactory.decodeResource(context.resources, resId)
            assertNotNull("Drawable failed to decode: $name", bmp)
            assertTrue("Drawable $name has invalid dimensions", bmp.width > 0 && bmp.height > 0)
        }
    }

    @Test
    fun storySceneArtUsesRichVarietyAcrossAllStoriesAndWordCatalogIsUnique() {
        val sceneKeys = listOf(
            "home", "family", "lantern", "masjid", "moon", "ark", "sky", "space",
            "ocean", "water", "zamzam", "ant", "orchard", "science", "kaaba",
            "quran", "earth", "trophy", "seed", "olive", "oasis"
        )
        val resolvedDrawables = sceneKeys.map { storybookDrawableForKey(it) }.toSet()
        assertTrue(
            "Expected at least 18 distinct storybook scene paintings, got ${resolvedDrawables.size}",
            resolvedDrawables.size >= 18
        )

        // Ensure every single one of the 180 words has unique artCode & valid visual match
        val all180 = DailyWordCatalog90.all180NewWords
        assertEquals(180, all180.size)
        assertEquals(180, all180.map { it.artCode }.toSet().size)
        all180.forEach { w ->
            assertTrue("Missing visual for ${w.artCode}", RealWordMediaCatalog.hasVisualMatch(w.artCode))
        }
    }

    @Test
    fun all42Stories48ScenesAnd90SituationsPassCompleteAudit() {
        val stories = VideoStoriesCatalog.allStories
        assertEquals(42, stories.size)
        assertEquals(42, stories.map { it.id }.toSet().size)
        assertEquals(42, stories.map { it.titleAr }.toSet().size)
        assertEquals(20, VideoStoriesCatalog.moralAndKidsStories20.size)
        assertEquals(22, ProphetVideoStories.allProphets22.size)

        stories.forEach { story ->
            assertTrue("Empty AR summary for ${story.id}", story.summaryAr.isNotBlank())
            assertTrue("Empty EN summary for ${story.id}", story.summaryEn.isNotBlank())
            assertTrue("Empty AR lesson for ${story.id}", story.lessonAr.isNotBlank())
            assertTrue("Empty EN lesson for ${story.id}", story.lessonEn.isNotBlank())
            assertTrue("Invalid drawable for ${story.id}", storybookDrawableForKey(story.sceneKey) != 0)
            val linesAr = splitStorySentences(story.summaryAr)
            val linesEn = splitStorySentences(story.summaryEn)
            assertTrue("Read-along AR lines empty for ${story.id}", linesAr.isNotEmpty())
            assertTrue("Read-along EN lines empty for ${story.id}", linesEn.isNotEmpty())
            listOf(4, 7, 10).forEach { age ->
                val qs = story.quizzesForAge(age)
                assertTrue("Quiz list empty for ${story.id} age $age", qs.isNotEmpty())
                qs.forEach { q ->
                    assertTrue(q.correctIndex in q.optionsAr.indices)
                    assertTrue(q.correctIndex in q.optionsEn.indices)
                }
            }
        }

        val pageDrawables = (0 until 6).map { storybookDrawableForPage("story_prophet_ibrahim", it) }.toSet()
        assertTrue("Expected varied page art for Prophet Ibrahim story", pageDrawables.size >= 5)

        // Interactive scenes (48) & Life situations (90)
        assertEquals(48, InteractiveScenes48.all48Scenes.size)
        assertEquals(48, InteractiveScenes48.all48Scenes.map { it.id }.toSet().size)
        InteractiveScenes48.all48Scenes.forEach { scene ->
            assertTrue("Missing quizzes for scene ${scene.id}", scene.quizzes.isNotEmpty())
            scene.quizzes.forEach { q ->
                assertTrue(q.correctIndex in q.optionsAr.indices)
                assertTrue(q.correctIndex in q.optionsEn.indices)
            }
            assertTrue(scene.titleAr.isNotBlank() && scene.titleEn.isNotBlank())
        }

        assertEquals(90, LifeSituations90.all90Situations.size)
        assertEquals(90, LifeSituations90.all90Situations.map { it.dayNumber }.toSet().size)
        LifeSituations90.all90Situations.forEach { sit ->
            val (optsAr, correctAr) = sit.builtChoices(childAge = 8, isArabic = true)
            val (optsEn, correctEn) = sit.builtChoices(childAge = 8, isArabic = false)
            assertTrue(correctAr in optsAr.indices)
            assertTrue(correctEn in optsEn.indices)
        }
    }

    @Test
    fun parentInsightsHelperAggregatesWeakAreasDueReviewsAndOfflineActivities() {
        val child = ChildProfileEntity(
            id = 7,
            name = "عمر",
            age = 6,
            avatarEmoji = "lion",
            avatarColorHex = 0xFFFF6B4AL,
            currentDay = 12,
            lessonsCompleted = 8,
            storiesCompleted = 5,
            gamesPlayed = 4
        )
        val mistakes = listOf(
            QuizMistakeEntity(childId = 7, category = "spelling", promptSummary = "صوت حرف الثاء"),
            QuizMistakeEntity(childId = 7, category = "spelling", promptSummary = "كلمة تبدأ بالثاء"),
            QuizMistakeEntity(childId = 7, category = "words", promptSummary = "كلمة أسد")
        )
        val reviews = listOf(
            SpacedReviewItemEntity(childId = 7, itemKey = "word_lion", itemType = "word", wordAr = "أَسَدٌ", wordEn = "Lion", artCode = "lion", introducedDay = 1, reviewStage = 1, nextDueDay = 4),
            SpacedReviewItemEntity(childId = 7, itemKey = "word_duck", itemType = "word", wordAr = "بَطَّةٌ", wordEn = "Duck", artCode = "duck", introducedDay = 1, reviewStage = 2, nextDueDay = 22)
        )

        val snap = ParentInsightsHelper.buildSnapshot(child, mistakes, reviews)
        assertEquals(1, snap.dueReviewCount)
        assertEquals("الإملاء والحروف", snap.weakAreas.first().labelAr)
        assertEquals(2, snap.weakAreas.first().mistakeCount)
        assertTrue(snap.masteredPercent in 20..100)
        assertTrue(snap.offlineActivity.instructionAr.isNotBlank())
        assertTrue(snap.offlineActivity.instructionEn.isNotBlank())

        // Verify all 90 days generate meaningful offline family activities
        (1..90).forEach { day ->
            val act = ParentInsightsHelper.offlineActivityForDay(day)
            assertEquals(day, act.dayNumber)
            assertTrue(act.titleAr.isNotBlank() && act.titleEn.isNotBlank())
        }
    }

    @Test
    fun rewardsScreenRendersGardenOfGoodDeedsAndStickerTapFires() {
        var tappedMessage = ""
        val sampleChild = ChildProfileEntity(
            id = 1,
            name = "مريم",
            age = 6,
            avatarEmoji = "star",
            avatarColorHex = 0xFF7C5CFCL,
            stars = 45,
            lessonsCompleted = 6,
            storiesCompleted = 3,
            gamesPlayed = 4,
            streakDays = 3
        )
        val state = NoorUiState(activeChild = sampleChild, children = listOf(sampleChild), language = AppLanguage.AR)

        composeRule.setContent {
            NoorKidsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    RewardsScreen(
                        uiState = state,
                        onStickerTap = { tappedMessage = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("good_deeds_garden_card").assertIsDisplayed().performClick()
        assertTrue("Expected garden tap to trigger warm Arabic feedback", tappedMessage.contains("ما شاء الله"))
    }

    @Test
    fun storiesScreenSupportsBedtimeBannerReadAlongAndWisdomCard() {
        val spokenLines = mutableListOf<String>()
        val firstStory = VideoStoriesCatalog.allStories.first()

        composeRule.setContent {
            NoorKidsTheme(bedtimeMode = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    StoriesScreen(
                        language = AppLanguage.AR,
                        isSpeaking = false,
                        spokenRange = null,
                        slowNarration = false,
                        geminiTtsState = GeminiTtsState.Idle,
                        storyVoicePersona = StoryVoicePersona.AOEDE,
                        aiStories = emptyList(),
                        aiStoryGenState = AiStoryGenState.Idle,
                        childName = "يوسف",
                        childAge = 4,
                        onSelectVoice = {},
                        onSpeakStoryExpressive = { _, _, _, _ -> },
                        onGenerateAiStory = { _, _, _, _, _, _ -> },
                        onDeleteAiStory = {},
                        onClearAiStoryError = {},
                        onToggleSlowNarration = {},
                        onSpeak = { text, _ -> spokenLines.add(text) },
                        onStopSpeaking = {},
                        onPlaySparkle = {},
                        onPlayPageTurn = {},
                        onStoryFinished = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("stories_bedtime_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("video_story_card_${firstStory.id}").performScrollTo().performClick()

        // Tap first Read-Along line inside story theater
        composeRule.onNodeWithTag("story_read_along_line_0").performScrollTo().performClick()
        assertTrue("Expected Read-Along line tap to speak sentence", spokenLines.isNotEmpty())

        // Solve the single age-4 comprehension quiz -> Story Wisdom Card unlocks!
        val quiz = firstStory.quizzesForAge(4).first()
        composeRule.onNodeWithTag("video_quiz_0_opt_${quiz.correctIndex}").performScrollTo().performClick()
        composeRule.onNodeWithTag("story_wisdom_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun parentDashboardDisplaysInsightsAndOfflineActivityAcrossTabsInLtrAndBedtimeHeaderToggles() {
        var bedtimeToggled = false
        val child = ChildProfileEntity(
            id = 2,
            name = "Adam",
            age = 7,
            avatarEmoji = "rocket",
            avatarColorHex = 0xFF2E86DEL,
            currentDay = 5,
            lessonsCompleted = 4,
            storiesCompleted = 2,
            gamesPlayed = 3
        )
        val uiState = NoorUiState(children = listOf(child), activeChild = child, language = AppLanguage.EN)

        composeRule.setContent {
            NoorKidsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    androidx.compose.foundation.layout.Column {
                        TopKidHeader(
                            activeChild = child,
                            language = AppLanguage.EN,
                            soundEnabled = true,
                            onChildClick = {},
                            onToggleLanguage = {},
                            onToggleSound = {},
                            onParentGateClick = {},
                            bedtimeMode = false,
                            onToggleBedtime = { bedtimeToggled = true }
                        )
                        ParentDashboardScreen(
                            uiState = uiState,
                            formatBytes = { "$it B" },
                            onSelectChild = {},
                            onAddChild = { _, _, _, _ -> },
                            onDeleteChild = {},
                            onUpdateSettings = { it },
                            onUpdateScreenTime = { _, _ -> },
                            onDownloadPack = {},
                            onDeletePack = {},
                            onDeleteAllPacks = {},
                            onSyncNow = {},
                            onBack = {},
                            recentMistakes = listOf(
                                QuizMistakeEntity(childId = 2, category = "spelling", promptSummary = "Sound of B")
                            ),
                            dueReviews = emptyList()
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("toggle_bedtime_button").performClick()
        assertTrue("Bedtime toggle callback should fire", bedtimeToggled)
        composeRule.onNodeWithTag("parent_insights_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("parent_offline_activity_card").performScrollTo().assertIsDisplayed()

        // Navigate across all 4 parent tabs safely
        listOf("children", "offline", "alerts", "progress").forEach { tab ->
            composeRule.onNodeWithTag("parent_tab_$tab").performClick()
        }
    }

    @Test
    fun sequentialArabicAlphabetCoversAll28LettersInExactOrderWithZeroMusicVideosAndCleanPhotos() {
        val expectedOrder = listOf(
            "أ", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
            "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "هـ", "و", "ي"
        )
        val letters = SequentialAlphabetSyllabus.all28ArabicLetters
        assertEquals("Must contain all 28 Arabic letters", 28, letters.size)
        assertEquals("Must match exact Hijaiyah order", expectedOrder, letters.map { it.letter })

        // Verify Days 1..14 deliver strictly 2 letters per day in order without skipping or shuffling
        for (day in 1..14) {
            val plan = SequentialAlphabetSyllabus.planForDay(day)
            assertEquals(expectedOrder[(day - 1) * 2], plan.firstLetter.letter)
            assertEquals(expectedOrder[(day - 1) * 2 + 1], plan.secondLetter.letter)
        }

        // Verify every letter has a verified single-subject photo key & unique zero-music YouTube ID
        val letterVideoIds = mutableSetOf<String>()
        val idRegex = Regex("^[A-Za-z0-9_-]{11}$")
        letters.forEach { item ->
            assertTrue("Missing photoPair for ${item.letter}: ${item.photoKey}", item.photoKey in RealWordMediaCatalog.photoPairs)
            assertTrue("Invalid video ID for ${item.letter}: ${item.youtubeVideoId}", idRegex.matches(item.youtubeVideoId))
            assertTrue("Letter ${item.letter} must be explicitly labeled zero-music", item.channelName.contains("بدون"))
            assertTrue("Duplicate video ID for ${item.letter}: ${item.youtubeVideoId}", letterVideoIds.add(item.youtubeVideoId))
        }
    }

    @Test
    fun all42StoryVideosAndTopicVideosAreZeroMusicUniqueAndBadAnimalPhotosAreRemoved() {
        val allStories = VideoStoriesCatalog.moralAndKidsStories20 + ProphetVideoStories.allProphets22
        assertEquals(42, allStories.size)
        val seenIds = mutableSetOf<String>()
        allStories.forEach { story ->
            val vid = story.youtubeVideoId.orEmpty()
            assertTrue("Story ${story.id} must be labeled zero-music (بدون): ${story.channelName}", story.channelName.contains("بدون"))
            assertTrue("Story ${story.id} duplicate video ID: $vid", seenIds.add(vid))
            assertTrue("Story ${story.id} invalid video ID: $vid", Regex("^[A-Za-z0-9_-]{11}$").matches(vid))
        }

        // Verify old confusing/broken iNaturalist photo IDs (lion on excavator, lion+gazelle, dead cat, rock apple, KFC rooster) are gone
        val forbiddenSubstrings = listOf(
            "378931921", // lion on CAT excavator
            "62738921",  // lion far behind gazelle
            "28155883",  // creepy cat in bark
            "79420032",  // dead cat with balloon
            "700021422", // rock instead of apple
            "339115169", // rooster in front of KFC
            "12008956",  // pelican instead of rose
            "282911149", // pink iguana instead of rose
            "6000054",   // footprints instead of penguin
            "248411212"  // fallen tree instead of whale
        )
        RealWordMediaCatalog.photoPairs.forEach { (key, pair) ->
            forbiddenSubstrings.forEach { bad ->
                assertTrue("Key $key primary URL still contains bad photo $bad", !pair.primaryUrl.contains(bad))
                assertTrue("Key $key alternate URL still contains bad photo $bad", !pair.alternateUrl.contains(bad))
            }
        }
    }

    @Test
    fun lifeSituationDay1UsesRichArtworkReadAloudAndUnlocksTransferCard() {
        val spoken = mutableListOf<String>()
        var completedStation = -1
        val day1Plan = Curriculum90Days.planForDay(1, childAge = 5)
        val (_, wiseIdx) = day1Plan.lifeSituation.builtChoices(5, isArabic = true)
        val wrongIdx = if (wiseIdx == 0) 1 else 0

        assertNotNull("Day 1 situation 'house' must resolve to bundled storybook art", RealWordMediaCatalog.bundledDrawableRes(day1Plan.lifeSituation.artCode))
        assertEquals("house", day1Plan.lifeSituation.artCode)

        composeRule.setContent {
            NoorKidsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    com.example.ui.screens.DailyStationRunner(
                        stationIndex = 2, // Station 3: Life Situation
                        plan = day1Plan,
                        language = AppLanguage.AR,
                        onSpeak = { txt, _ -> spoken.add(txt) },
                        onStopSpeaking = {},
                        onPlaySparkle = {},
                        onStationCompleted = { completedStation = it },
                        onExit = {}
                    )
                }
            }
        }

        // Verify rich artwork and read-aloud button appear (replacing old generic orange sparkle!)
        composeRule.onNodeWithTag("situation_artwork_image").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("situation_read_aloud_button").performScrollTo().performClick()
        assertTrue("Read-aloud button should speak situation", spoken.any { it.contains("ماما") })

        // Pick hasty/wrong option -> gentle hint speaks, transfer card stays hidden
        composeRule.onNodeWithTag("station_situation_choice_$wrongIdx").performScrollTo().performClick()
        assertTrue("Expected encouraging hint spoken", spoken.last().contains("محاولة"))

        // Pick wise option -> reason + home transfer card appear & Next button unlocks
        composeRule.onNodeWithTag("station_situation_choice_$wiseIdx").performScrollTo().performClick()
        composeRule.onNodeWithTag("situation_transfer_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("station_gated_next_button").performScrollTo().performClick()
        assertEquals(2, completedStation)
    }

    @Test
    fun station2DisplaysSequentialArabicLettersWithZeroMusicVideoTabs() {
        val day1Plan = Curriculum90Days.planForDay(1, childAge = 5)
        var drilledLetters = mutableListOf<String>()

        composeRule.setContent {
            NoorKidsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    com.example.ui.screens.DailyStationRunner(
                        stationIndex = 1, // Station 2: Sequential Letters + Words
                        plan = day1Plan,
                        language = AppLanguage.AR,
                        onSpeak = { _, _ -> },
                        onSpeakLetterSequence3x = { letter, _, _, _ -> drilledLetters.add(letter) },
                        onStopSpeaking = {},
                        onPlaySparkle = {},
                        onStationCompleted = {},
                        onExit = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("sequential_letters_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sequential_letter_tile_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("sequential_letter_tile_1").performScrollTo().performClick()
        assertEquals(listOf("أ", "ب"), drilledLetters)
        composeRule.onNodeWithTag("seq_letter_video_tab_1").performScrollTo().performClick()
        composeRule.onAllNodesWithTag("video_no_music_badge")[0].performScrollTo().assertIsDisplayed()
    }
}
