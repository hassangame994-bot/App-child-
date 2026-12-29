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
                val mirrors = ayah.audioMirrorUrls(surah.number)
                assertEquals("Expected 3 Al-Minshawi mirrors for ${surah.number}:${ayah.number}", 3, mirrors.size)
                assertTrue(ayah.globalAyahNumber(surah.number) in 1..6236)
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
    fun curriculum90DaysIsCompleteAndAgeDifferentiated() {
        assertEquals(90, com.example.data.Curriculum90Days.TOTAL_DAYS)
        val validStoryIds = com.example.data.VideoStoriesCatalog.allStories.map { it.id }.toSet()

        listOf(4, 6, 8, 9).forEach { age ->
            val allDays = com.example.data.Curriculum90Days.allDaysForAge(age)
            assertEquals(90, allDays.size)
            assertEquals(30, allDays.count { it.month == com.example.data.CurriculumMonth.MONTH_1 })
            assertEquals(30, allDays.count { it.month == com.example.data.CurriculumMonth.MONTH_2 })
            assertEquals(30, allDays.count { it.month == com.example.data.CurriculumMonth.MONTH_3 })

            allDays.forEach { plan ->
                assertEquals(3, plan.words.size)
                assertTrue(plan.matchTargetIndex in plan.words.indices)
                assertTrue("Unknown video storyId ${plan.storyId}", plan.storyId in validStoryIds)
                assertTrue(plan.miniLesson.correctIndex in plan.miniLesson.optionsAr.indices)
                assertTrue(plan.situationIndex in IslamicContent.yesNoSituations.indices)
                assertTrue(plan.logicChallenge.correctIndex in plan.logicChallenge.options.indices)
                assertTrue(plan.coloringIndex in com.example.data.MujtahidContent.coloringTemplates.indices)
                assertTrue(plan.nasheedIndex in com.example.data.MujtahidContent.voiceNasheeds.indices)
            }
        }

        // Verify a 4-year-old and a 9-year-old get genuinely different tiers and difficulty!
        val day4yo = com.example.data.Curriculum90Days.planForDay(6, childAge = 4)
        val day9yo = com.example.data.Curriculum90Days.planForDay(6, childAge = 9)
        assertEquals(com.example.data.AgeTier.TINY, day4yo.ageTier)
        assertEquals(com.example.data.AgeTier.CHAMPION, day9yo.ageTier)
        assertEquals(2, day4yo.logicChallenge.options.size)
        assertEquals(4, day9yo.logicChallenge.options.size)
        assertTrue(day4yo.miniLesson.optionsAr.size == 2)
    }

    @Test
    fun videoStoriesAndAll22ProphetsHaveValidLinksAndQuizzes() {
        val moral = com.example.data.VideoStoriesCatalog.moralAndKidsStories20
        val prophets = com.example.data.ProphetVideoStories.allProphets22
        assertEquals("Expected exact 20 curated kids stories", 20, moral.size)
        assertEquals("Expected all 22 major Prophets", 22, prophets.size)
        assertEquals("Expected 42 total stories", 42, com.example.data.VideoStoriesCatalog.allStories.size)

        val ytRegex = Regex("^[A-Za-z0-9_-]{11}$")
        com.example.data.VideoStoriesCatalog.allStories.forEach { story ->
            assertTrue("Missing verified YouTube ID in ${story.id}", story.youtubeVideoId != null && story.hasDirectVideoId)
            assertTrue("Invalid YouTube ID ${story.youtubeVideoId} in ${story.id}", ytRegex.matches(story.youtubeVideoId!!))
            assertTrue(story.thumbnailUrl!!.contains(story.youtubeVideoId!!))
            assertTrue("Missing search query for ${story.id}", story.youtubeSearchQuery.isNotBlank())
            assertTrue("Summary too short for ${story.id}", story.summaryAr.length >= 40)
            assertEquals("Story ${story.id} must have 3 tiered quizzes", 3, story.quizzes.size)
            story.quizzes.forEach { q ->
                assertTrue(q.correctIndex in q.optionsAr.indices)
                assertTrue(q.correctIndex in q.optionsEn.indices)
            }
            // Age-scaled quizzes: 4yo gets 1 gentle 2-option quiz, 9yo gets all 3!
            assertEquals(1, story.quizzesForAge(4).size)
            assertEquals(2, story.quizzesForAge(4).first().optionsAr.size)
            assertEquals(2, story.quizzesForAge(6).size)
            assertEquals(3, story.quizzesForAge(9).size)
        }
    }

    @Test
    fun realWordPhotosAudioAndSnakeCatalogAreValid() {
        val catalog = com.example.data.RealWordMediaCatalog
        assertTrue("Expected at least 45 real photo pairs", catalog.photoPairs.size >= 45)
        catalog.photoPairs.forEach { (key, pair) ->
            assertTrue("Primary URL for $key must be https", pair.primaryUrl.startsWith("https://"))
            assertTrue("Alternate URL for $key must be https", pair.alternateUrl.startsWith("https://"))
            assertTrue("Alternate photo for $key must differ from primary", pair.primaryUrl != pair.alternateUrl)
        }

        val ytRegex = Regex("^[A-Za-z0-9_-]{11}$")
        assertTrue(catalog.zeroMusicAlphabetTracks.isNotEmpty())
        catalog.zeroMusicAlphabetTracks.forEach { track ->
            assertTrue("Track ${track.id} must point to archive.org", track.streamUrl.startsWith("https://archive.org/download/"))
            assertTrue("Invalid YouTube fallback ID for ${track.id}", ytRegex.matches(track.youtubeFallbackId ?: ""))
        }

        val sampleKeys = listOf("lion", "apple", "elephant", "camel", "bee", "sun", "fish")
        sampleKeys.forEach { k ->
            val vid = catalog.educationalVideoFor(k)
            assertTrue("Invalid word video ID for $k", ytRegex.matches(vid.youtubeVideoId))
        }

        val snakeTiles = com.example.ui.components.LetterSnakeCatalog.buildTiles(
            targetChar = "أ",
            isArabic = true,
            occupied = setOf(com.example.ui.components.GridPos(3, 3)),
            gridSize = 8
        )
        assertEquals("Snake board should spawn 3 tiles (1 target + 2 decoys)", 3, snakeTiles.size)
        assertEquals(1, snakeTiles.count { it.isTarget })
        assertTrue(snakeTiles.none { it.pos == com.example.ui.components.GridPos(3, 3) })
        assertEquals(3, snakeTiles.map { it.pos }.toSet().size)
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
