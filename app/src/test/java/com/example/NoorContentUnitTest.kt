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
}
