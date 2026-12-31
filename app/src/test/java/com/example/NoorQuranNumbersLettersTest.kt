package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.core.QuranPlaybackState
import com.example.data.*
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.ui.components.QuickLearningCardsRow
import com.example.ui.screens.ArabicLettersEnhancedView
import com.example.ui.screens.IslamicHubScreen
import com.example.ui.screens.NumbersCountingPlayground
import com.example.ui.theme.NoorKidsTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorQuranNumbersLettersTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun quran_has_fatihah_and_last_12_surahs_with_verified_husary_default() {
        val expectedCounts = mapOf(
            1 to 7,
            114 to 6,
            113 to 5,
            112 to 4,
            111 to 5,
            110 to 3,
            109 to 6,
            108 to 3,
            107 to 7,
            106 to 4,
            105 to 5,
            104 to 9,
            103 to 3
        )

        assertEquals("Should contain Al-Fatihah + last 12 surahs = 13 total", 13, IslamicContent.surahs.size)
        assertEquals(expectedCounts.keys, IslamicContent.surahs.map { it.number }.toSet())

        val seenGlobals = mutableSetOf<Int>()
        for (surah in IslamicContent.surahs) {
            assertEquals("Surah ${surah.number} ayah count mismatch", expectedCounts[surah.number], surah.ayat.size)
            for (ayah in surah.ayat) {
                val global = ayah.globalAyahNumber(surah.number)
                assertNotNull("Global ayah missing for ${surah.number}:${ayah.number}", global)
                assertTrue("Duplicate global ayah $global", seenGlobals.add(global!!))

                val husaryMirrors = ayah.audioMirrorUrls(surah.number, QuranReciter.HUSARY)
                assertTrue(husaryMirrors[0].contains("Husary_Muallim_128kbps"))
                assertTrue(husaryMirrors[1].contains("Husary_128kbps"))
                assertTrue(husaryMirrors[2].contains("ar.husary/"))
                assertFalse(husaryMirrors.any { it.contains("Muzawwad") || it.contains("husarymuallim") })

                val minshawiMirrors = ayah.audioMirrorUrls(surah.number, QuranReciter.MINSHAWI)
                assertTrue(minshawiMirrors[0].contains("Minshawy_Teacher_128kbps"))
                assertTrue(minshawiMirrors[2].contains("ar.minshawi/"))
            }
        }
        assertEquals("Default reciter must be Sheikh Al-Husary", QuranReciter.HUSARY, QuranPlaybackState().reciter)
    }

    @Test
    fun numbers_catalog_covers_1_to_20_across_3_progressive_levels() {
        assertEquals(20, NumbersCountingCatalog.allNumbers.size)
        assertEquals((1..20).toList(), NumbersCountingCatalog.allNumbers.map { it.value })
        assertEquals(5, NumbersCountingCatalog.numbersForLevel(NumberLevel.LEVEL_1).size)
        assertEquals(5, NumbersCountingCatalog.numbersForLevel(NumberLevel.LEVEL_2).size)
        assertEquals(10, NumbersCountingCatalog.numbersForLevel(NumberLevel.LEVEL_3).size)

        for (item in NumbersCountingCatalog.allNumbers) {
            assertTrue(item.nameAr.isNotBlank())
            assertTrue(item.nameEn.isNotBlank())
            assertEquals(item.value, item.tensCount * 10 + item.onesCount)
        }

        for (level in NumberLevel.entries) {
            for (mode in NumberQuizMode.entries) {
                for (seed in 0..4) {
                    val q = NumbersCountingCatalog.generateQuestion(level, mode, seed)
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.map { it.value }.toSet().size)
                    assertTrue(q.options.any { it.value == q.target.value })
                }
            }
        }
    }

    @Test
    fun arabic_28_letters_syllabus_has_harakat_and_verified_photos() {
        val letters = SequentialAlphabetSyllabus.all28ArabicLetters
        assertEquals(28, letters.size)
        assertEquals((1..28).toList(), letters.map { it.orderIndex })
        for (lesson in letters) {
            assertTrue(lesson.fathaSound.isNotBlank())
            assertTrue(lesson.kasraSound.isNotBlank())
            assertTrue(lesson.dammaSound.isNotBlank())
            assertTrue(
                "Missing photo pair for ${lesson.letter} (${lesson.photoKey})",
                RealWordMediaCatalog.photoPairs.containsKey(lesson.photoKey)
            )
        }
    }

    @Test
    fun quran_hub_compose_switches_reciter_and_opens_listen_repeat_controls() {
        var selectedReciter = QuranReciter.HUSARY
        var listenRepeatEnabled = false
        var loopSurahEnabled = false

        composeTestRule.setContent {
            NoorKidsTheme {
                IslamicHubScreen(
                    language = AppLanguage.AR,
                    playback = QuranPlaybackState(
                        reciter = selectedReciter,
                        listenRepeatMode = listenRepeatEnabled,
                        repeatFullSurah = loopSurahEnabled
                    ),
                    memorizedAyahKeys = emptySet(),
                    completedDhikrIds = emptySet(),
                    onPlayAyah = { _, _ -> },
                    onStopQuran = {},
                    onSetRepeat = {},
                    onSetReciter = { selectedReciter = it },
                    onSetListenRepeatMode = { listenRepeatEnabled = it },
                    onSetRepeatFullSurah = { loopSurahEnabled = it },
                    onToggleMemorized = { _, _, _ -> },
                    onToggleDhikr = { _, _ -> },
                    onSpeak = { _, _ -> },
                    onStopSpeaking = {},
                    onReward = { _, _, _, _, _ -> }
                )
            }
        }

        // Toggle reciter from default Al-Husary to Al-Minshawi
        composeTestRule.onNodeWithTag("quran_reciter_minshawi").performClick()
        assertEquals(QuranReciter.MINSHAWI, selectedReciter)

        // Verify Surah Al-Fatihah opens & exposes listen-repeat + loop surah toggles
        composeTestRule.onNodeWithTag("surah_card_1").performClick()
        composeTestRule.onNodeWithTag("quran_listen_repeat_toggle").performScrollTo().performClick()
        assertTrue(listenRepeatEnabled)
        composeTestRule.onNodeWithTag("quran_loop_surah_toggle").performScrollTo().performClick()
        assertTrue(loopSurahEnabled)
    }

    @Test
    fun numbers_playground_counts_tapped_objects_and_supports_quiz_mode() {
        var rewarded = false

        composeTestRule.setContent {
            NoorKidsTheme {
                NumbersCountingPlayground(
                    language = AppLanguage.AR,
                    onSpeak = { _, _ -> },
                    onEarnReward = { _, _, _, _, _ -> rewarded = true }
                )
            }
        }

        // Tap the single apple on number 1 to complete counting
        composeTestRule.onNodeWithTag("count_object_0").performScrollTo().performClick()
        assertTrue("Counting all objects should trigger positive reward", rewarded)

        // Switch to Level 3 (11-20) and verify number 15 chip exists
        composeTestRule.onNodeWithTag("numbers_level_lvl3").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("number_chip_15").performScrollTo().assertExists()

        // Switch to Quiz mode and verify options exist
        composeTestRule.onNodeWithTag("numbers_mode_quiz").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("number_quiz_mode_count").assertExists()
        composeTestRule.onNodeWithTag("number_quiz_mode_audio").assertExists()
        composeTestRule.onNodeWithTag("number_quiz_mode_match").assertExists()
    }

    @Test
    fun arabic_letters_playground_renders_3_levels_and_quiz_modes() {
        composeTestRule.setContent {
            NoorKidsTheme {
                ArabicLettersEnhancedView(
                    language = AppLanguage.AR,
                    onSpeak = { _, _ -> },
                    onSpeakLetterSequence3x = { _, _, _, _ -> },
                    onEarnReward = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithTag("arabic_letter_hero_card").assertExists()
        composeTestRule.onNodeWithTag("arabic_level_alvl3").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("arabic_letter_chip_28").performScrollTo().assertExists()

        composeTestRule.onNodeWithTag("arabic_letters_mode_quiz").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("arabic_quiz_mode_hear").assertExists()
        composeTestRule.onNodeWithTag("arabic_quiz_mode_photo").assertExists()
        composeTestRule.onNodeWithTag("arabic_quiz_mode_match").assertExists()
    }

    @Test
    fun quick_learning_cards_row_triggers_all_three_destinations() {
        var openedQuran = false
        var openedSubject: SubjectId? = null

        composeTestRule.setContent {
            NoorKidsTheme {
                QuickLearningCardsRow(
                    language = AppLanguage.AR,
                    onOpenQuran = { openedQuran = true },
                    onOpenSubject = { openedSubject = it },
                    tagPrefix = "test"
                )
            }
        }

        composeTestRule.onNodeWithTag("test_card_quran").performClick()
        assertTrue(openedQuran)

        composeTestRule.onNodeWithTag("test_card_numbers").performClick()
        assertEquals(SubjectId.MATH, openedSubject)

        composeTestRule.onNodeWithTag("test_card_letters").performClick()
        assertEquals(SubjectId.LETTERS, openedSubject)
    }
}
