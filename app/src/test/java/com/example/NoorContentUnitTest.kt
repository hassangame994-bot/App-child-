package com.example

import com.example.data.CurriculumContent
import com.example.data.IslamicContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoorContentUnitTest {

    @Test
    fun quranAudioUrlsFollowMinshawiTeacherFormat() {
        val urlRegex = Regex("^https://everyayah\\.com/data/Minshawy_Teacher_128kbps/\\d{6}\\.mp3$")
        IslamicContent.surahs.forEach { surah ->
            assertTrue("Surah ${surah.number} must have ayat", surah.ayat.isNotEmpty())
            surah.ayat.forEach { ayah ->
                val url = ayah.audioUrl(surah.number)
                assertTrue("Invalid Minshawi URL: $url", urlRegex.matches(url))
            }
        }
    }

    @Test
    fun sahihHadithsAreCompleteAndAttributed() {
        assertTrue("Expected at least 6 short Sahih Hadiths", IslamicContent.sahihHadiths.size >= 6)
        IslamicContent.sahihHadiths.forEach { h ->
            assertTrue(h.verbatimArabic.isNotBlank())
            assertTrue(h.sourceAr.isNotBlank())
            assertTrue(h.explanationAr.isNotBlank())
            assertTrue(h.correctIndex in h.optionsAr.indices)
            assertTrue(h.correctIndex in h.optionsEn.indices)
        }
    }

    @Test
    fun spellingLettersMatchTargetWords() {
        IslamicContent.spellingWords.forEach { item ->
            assertEquals(item.wordAr, item.lettersAr.joinToString(""))
            assertEquals(item.wordEn, item.lettersEn.joinToString(""))
        }
    }

    @Test
    fun storiesHaveMultipleAnimatedScenes() {
        assertTrue("Expected at least 6 stories", CurriculumContent.stories.size >= 6)
        CurriculumContent.stories.forEach { story ->
            assertTrue("Story ${story.id} should have >= 4 scenes", story.pages.size >= 4)
            assertTrue(story.correctOptionIndex in story.quizOptionsAr.indices)
        }
    }

    @Test
    fun mujtahidContentAndDailyPlansAreComplete() {
        assertEquals(3, com.example.data.MujtahidContent.threeFoundations.size)
        assertTrue(com.example.data.MujtahidContent.prophetStories.size >= 5)
        assertTrue(com.example.data.MujtahidContent.voiceNasheeds.size >= 5)
        assertTrue(com.example.data.MujtahidContent.coloringTemplates.size >= 6)
        assertTrue(com.example.data.MujtahidContent.tinyCoderLevels.size >= 4)
        (1..8).forEach { day ->
            val plan = com.example.data.MujtahidContent.planForDay(day)
            assertEquals(day, plan.dayNumber)
            assertEquals(3, plan.wordItems.size)
            assertTrue(plan.foundationIndex in com.example.data.MujtahidContent.threeFoundations.indices)
            assertTrue(plan.situationIndex in IslamicContent.yesNoSituations.indices)
            assertTrue(plan.nasheedIndex in com.example.data.MujtahidContent.voiceNasheeds.indices)
            assertTrue(plan.coloringIndex in com.example.data.MujtahidContent.coloringTemplates.indices)
        }
    }

    @Test
    fun curriculum90DaysIsCompleteAndNonEmpty() {
        assertEquals(90, com.example.data.Curriculum90Days.TOTAL_DAYS)
        val allDays = com.example.data.Curriculum90Days.allDays
        assertEquals(90, allDays.size)
        val storyIds = CurriculumContent.stories.map { it.id }.toSet()

        allDays.forEach { plan ->
            assertEquals(3, plan.words.size)
            assertTrue("matchTargetIndex out of bounds on day ${plan.dayNumber}", plan.matchTargetIndex in plan.words.indices)
            assertTrue("Unknown storyId ${plan.storyId} on day ${plan.dayNumber}", plan.storyId in storyIds)
            assertTrue("Invalid mini-lesson quiz index on day ${plan.dayNumber}", plan.miniLesson.correctIndex in plan.miniLesson.optionsAr.indices)
            assertTrue("Invalid situation index on day ${plan.dayNumber}", plan.situationIndex in IslamicContent.yesNoSituations.indices)
            assertTrue("Invalid pattern index on day ${plan.dayNumber}", plan.patternIndex in CurriculumContent.patternRounds.indices)
            assertTrue("Invalid coloring index on day ${plan.dayNumber}", plan.coloringIndex in com.example.data.MujtahidContent.coloringTemplates.indices)
            assertTrue("Invalid nasheed index on day ${plan.dayNumber}", plan.nasheedIndex in com.example.data.MujtahidContent.voiceNasheeds.indices)
        }

        // Verify all 3 thematic months are covered across the 90 days
        assertEquals(30, allDays.count { it.month == com.example.data.CurriculumMonth.MONTH_1 })
        assertEquals(30, allDays.count { it.month == com.example.data.CurriculumMonth.MONTH_2 })
        assertEquals(30, allDays.count { it.month == com.example.data.CurriculumMonth.MONTH_3 })
    }

    @Test
    fun interactiveStoriesHaveSixScenesChoicesAndDoubleQuizzes() {
        assertTrue("Expected at least 8 rich stories", CurriculumContent.stories.size >= 8)
        CurriculumContent.stories.forEach { story ->
            assertEquals("Story ${story.id} must have 6 scenes", 6, story.pages.size)
            assertTrue("Story ${story.id} missing Hero Decision choice", story.choice != null)
            assertTrue("Story ${story.id} missing second quiz question", story.extraQuiz != null)
            val extra = story.extraQuiz!!
            assertTrue(extra.correctOptionIndex in extra.optionsAr.indices)
            assertTrue(extra.correctOptionIndex in extra.optionsEn.indices)
            story.pages.forEach { page ->
                assertTrue("Page in ${story.id} missing sceneKey", page.sceneKey.isNotBlank())
                assertTrue("Page in ${story.id} missing magicWordAr", page.magicWordAr.isNotBlank())
            }
        }
    }
}
