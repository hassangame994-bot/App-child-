package com.example.data

import android.content.Context
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NoorRepository(context: Context) {

    private val dao = NoorDatabase.getInstance(context).noorDao()
    val packManager = OfflinePackManager(context)

    val children: Flow<List<ChildProfileEntity>> = dao.observeChildren()
    val events: Flow<List<ProgressEventEntity>> = dao.observeAllEvents()
    val pendingSyncCount: Flow<Int> = dao.observePendingSyncCount()
    val missions: Flow<List<DailyMissionEntity>> = dao.observeMissions()
    val offlinePacks: Flow<List<OfflinePackEntity>> = dao.observeOfflinePacks()
    val settings: Flow<ParentSettingsEntity?> = dao.observeSettings()
    val memorizedAyat: Flow<List<MemorizedAyahEntity>> = dao.observeAllMemorizedAyat()
    val completedAdhkar: Flow<List<CompletedDhikrEntity>> = dao.observeAllCompletedAdhkar()
    val quizMistakes: Flow<List<QuizMistakeEntity>> = dao.observeRecentQuizMistakes()
    val aiStories: Flow<List<AiStoryEntity>> = dao.observeAiStories()
    val spacedReviews: Flow<List<SpacedReviewItemEntity>> = dao.observeAllSpacedReviews()

    suspend fun ensureSeeded() {
        val existingChildren = dao.getChildrenOnce()
        var defaultChildId = existingChildren.firstOrNull()?.id ?: 0

        if (existingChildren.isEmpty()) {
            val omarId = dao.insertChild(
                ChildProfileEntity(
                    name = "عمر",
                    age = 6,
                    avatarEmoji = "🦁",
                    avatarColorHex = 0xFFFF6B4AL,
                    stars = 42,
                    xp = 135,
                    streakDays = 4,
                    lessonsCompleted = 7,
                    storiesCompleted = 2,
                    gamesPlayed = 5
                )
            ).toInt()
            dao.insertChild(
                ChildProfileEntity(
                    name = "سلمى",
                    age = 5,
                    avatarEmoji = "🐰",
                    avatarColorHex = 0xFF7C5CFCL,
                    stars = 28,
                    xp = 82,
                    streakDays = 3,
                    lessonsCompleted = 5,
                    storiesCompleted = 1,
                    gamesPlayed = 3
                )
            )
            defaultChildId = omarId

            // Seed a few initial progress events so parent analytics chart looks alive immediately
            val now = System.currentTimeMillis()
            val day = 86_400_000L
            val seedEvents = listOf(
                ProgressEventEntity(UUID.randomUUID().toString(), omarId, "letters", 5, 20, true, now - day * 5),
                ProgressEventEntity(UUID.randomUUID().toString(), omarId, "math", 5, 25, true, now - day * 4),
                ProgressEventEntity(UUID.randomUUID().toString(), omarId, "stories", 8, 30, true, now - day * 3),
                ProgressEventEntity(UUID.randomUUID().toString(), omarId, "science", 6, 20, true, now - day * 2),
                ProgressEventEntity(UUID.randomUUID().toString(), omarId, "values", 8, 25, true, now - day * 1),
                ProgressEventEntity(UUID.randomUUID().toString(), omarId, "games", 10, 15, true, now)
            )
            seedEvents.forEach { dao.insertProgressEvent(it) }
        }

        if (dao.getSettingsOnce() == null) {
            dao.saveSettings(
                ParentSettingsEntity(
                    id = 1,
                    languageCode = "ar",
                    soundEnabled = true,
                    activeChildId = defaultChildId
                )
            )
        }

        if (dao.getMissionsOnce().isEmpty()) {
            dao.insertMissions(
                listOf(
                    DailyMissionEntity(
                        missionId = "mission_lessons",
                        titleAr = "أكمل نشاطين تعليميين",
                        titleEn = "Finish 2 learning activities",
                        emoji = "📚",
                        targetCount = 2,
                        currentCount = 0,
                        rewardStars = 10,
                        category = "lesson"
                    ),
                    DailyMissionEntity(
                        missionId = "mission_story",
                        titleAr = "اقرأ قصة تفاعلية",
                        titleEn = "Read 1 interactive story",
                        emoji = "📖",
                        targetCount = 1,
                        currentCount = 0,
                        rewardStars = 12,
                        category = "story"
                    ),
                    DailyMissionEntity(
                        missionId = "mission_game",
                        titleAr = "العب لعبة ذكاء واحدة",
                        titleEn = "Play 1 brain game",
                        emoji = "🎮",
                        targetCount = 1,
                        currentCount = 0,
                        rewardStars = 8,
                        category = "game"
                    )
                )
            )
        }

        if (dao.getOfflinePacksOnce().isEmpty()) {
            dao.insertOfflinePacks(
                listOf(
                    OfflinePackEntity(
                        packId = "pack_letters",
                        titleAr = "حزمة الحروف والكلمات (عربي + إنجليزي)",
                        titleEn = "Letters & Words Pack (AR + EN)",
                        emoji = "🔤",
                        version = 1,
                        latestVersion = 2,
                        isDownloaded = false,
                        estimatedBytes = 68_400L
                    ),
                    OfflinePackEntity(
                        packId = "pack_stories",
                        titleAr = "حزمة القصص المصوّرة التفاعلية",
                        titleEn = "Interactive Storybook Pack",
                        emoji = "📖",
                        version = 1,
                        latestVersion = 1,
                        isDownloaded = false,
                        estimatedBytes = 142_800L
                    ),
                    OfflinePackEntity(
                        packId = "pack_stem",
                        titleAr = "حزمة الرياضيات والعلوم والطبيعة",
                        titleEn = "Math, Science & Nature Pack",
                        emoji = "🚀",
                        version = 1,
                        latestVersion = 2,
                        isDownloaded = false,
                        estimatedBytes = 94_200L
                    )
                )
            )
        }
    }

    suspend fun saveSettings(settings: ParentSettingsEntity) {
        dao.saveSettings(settings)
    }

    suspend fun addChild(name: String, age: Int, emoji: String, colorHex: Long): Int {
        val newId = dao.insertChild(
            ChildProfileEntity(
                name = name.trim(),
                age = age.coerceIn(4, 8),
                avatarEmoji = emoji,
                avatarColorHex = colorHex,
                stars = 5,
                xp = 10,
                streakDays = 1
            )
        ).toInt()
        val settings = dao.getSettingsOnce() ?: ParentSettingsEntity()
        dao.saveSettings(settings.copy(activeChildId = newId))
        return newId
    }

    suspend fun deleteChild(childId: Int) {
        val all = dao.getChildrenOnce()
        if (all.size <= 1) return
        dao.deleteChild(childId)
        val remaining = dao.getChildrenOnce().firstOrNull() ?: return
        val settings = dao.getSettingsOnce() ?: ParentSettingsEntity()
        if (settings.activeChildId == childId) {
            dao.saveSettings(settings.copy(activeChildId = remaining.id))
        }
    }

    suspend fun recordActivity(
        childId: Int,
        subjectId: String,
        starsEarned: Int,
        xpEarned: Int,
        missionCategory: String
    ) {
        val eventId = UUID.randomUUID().toString()
        // Save locally as unsynced first to demonstrate safe offline queueing
        dao.insertProgressEvent(
            ProgressEventEntity(
                eventId = eventId,
                childId = childId,
                subjectId = subjectId,
                starsEarned = starsEarned,
                xpEarned = xpEarned,
                isSynced = false
            )
        )

        val child = dao.getChildById(childId) ?: return
        val updated = child.copy(
            stars = child.stars + starsEarned,
            xp = child.xp + xpEarned,
            lessonsCompleted = if (missionCategory == "lesson") child.lessonsCompleted + 1 else child.lessonsCompleted,
            storiesCompleted = if (missionCategory == "story") child.storiesCompleted + 1 else child.storiesCompleted,
            gamesPlayed = if (missionCategory == "game") child.gamesPlayed + 1 else child.gamesPlayed
        )
        dao.updateChild(updated)

        val missions = dao.getMissionsOnce()
        missions.filter { it.category == missionCategory && !it.isClaimed }.forEach { m ->
            if (m.currentCount < m.targetCount) {
                dao.updateMission(m.copy(currentCount = m.currentCount + 1))
            }
        }
    }

    suspend fun claimMission(mission: DailyMissionEntity, childId: Int) {
        if (mission.isClaimed || mission.currentCount < mission.targetCount) return
        dao.updateMission(mission.copy(isClaimed = true))
        val child = dao.getChildById(childId) ?: return
        dao.updateChild(child.copy(stars = child.stars + mission.rewardStars, xp = child.xp + 25))
    }

    suspend fun syncPendingEvents(): Int {
        return dao.markAllEventsSynced()
    }

    suspend fun downloadOrUpdatePack(pack: OfflinePackEntity) {
        val payload = buildString {
            append("{\"packId\":\"${pack.packId}\",\"version\":${pack.latestVersion},\"encrypted\":true,\"items\":[")
            repeat(60) { idx ->
                if (idx > 0) append(',')
                append("{\"id\":\"${pack.packId}_$idx\",\"title\":\"Noor Lesson $idx\",\"body\":\"Interactive bilingual learning content sealed locally for offline use.\"}")
            }
            append("]}")
        }
        val writtenBytes = packManager.downloadPack(pack.packId, pack.latestVersion, payload)
        dao.updateOfflinePack(
            pack.copy(
                version = pack.latestVersion,
                isDownloaded = true,
                sizeBytes = writtenBytes,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeOfflinePack(pack: OfflinePackEntity) {
        packManager.deletePack(pack.packId)
        dao.updateOfflinePack(
            pack.copy(
                isDownloaded = false,
                sizeBytes = 0L
            )
        )
    }

    suspend fun clearAllOfflinePacks() {
        packManager.deleteAllPacks()
        dao.getOfflinePacksOnce().forEach { pack ->
            dao.updateOfflinePack(pack.copy(isDownloaded = false, sizeBytes = 0L))
        }
    }

    suspend fun toggleAyahMemorized(
        childId: Int,
        ayahKey: String,
        surahNumber: Int,
        ayahNumber: Int,
        currentlyMemorized: Boolean
    ) {
        if (currentlyMemorized) {
            dao.deleteMemorizedAyah(childId, ayahKey)
        } else {
            dao.insertMemorizedAyah(
                MemorizedAyahEntity(
                    childId = childId,
                    ayahKey = ayahKey,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber
                )
            )
        }
    }

    suspend fun toggleDhikrCompleted(
        childId: Int,
        dhikrId: String,
        currentlyDone: Boolean
    ) {
        if (currentlyDone) {
            dao.deleteCompletedDhikr(childId, dhikrId)
        } else {
            dao.insertCompletedDhikr(CompletedDhikrEntity(childId = childId, dhikrId = dhikrId))
        }
    }

    suspend fun recordQuizMistake(childId: Int, category: String, promptSummary: String) {
        dao.insertQuizMistake(
            QuizMistakeEntity(
                childId = childId,
                category = category,
                promptSummary = promptSummary.take(120)
            )
        )
    }

    suspend fun completeDailyStation(childId: Int, stationIndex: Int): Boolean {
        val child = dao.getChildById(childId) ?: return false
        val newMask = child.completedStationsMask or (1 shl stationIndex.coerceIn(0, 4))
        val wasComplete = child.isDayComplete
        val nowComplete = (0..4).all { (newMask and (1 shl it)) != 0 }
        val trophyBonus = if (!wasComplete && nowComplete) 1 else 0
        val starBonus = if (child.completedStationsMask != newMask) (if (trophyBonus > 0) 25 else 8) else 0
        val xpBonus = if (child.completedStationsMask != newMask) (if (trophyBonus > 0) 50 else 18) else 0
        val newHighest = if (nowComplete) maxOf(child.highestDayCompleted, child.currentDay) else child.highestDayCompleted
        dao.updateChild(
            child.copy(
                completedStationsMask = newMask,
                highestDayCompleted = newHighest,
                trophiesEarned = child.trophiesEarned + trophyBonus,
                stars = child.stars + starBonus,
                xp = child.xp + xpBonus,
                lessonsCompleted = if (child.completedStationsMask != newMask) child.lessonsCompleted + 1 else child.lessonsCompleted
            )
        )
        return trophyBonus > 0
    }

    suspend fun registerWordsLearned(childId: Int, dayNumber: Int, words: List<DailyWordItem>) {
        if (words.isEmpty()) return
        val entities = words.map { w ->
            SpacedReviewItemEntity(
                childId = childId,
                itemKey = "word_${w.artCode}_${w.wordEn.lowercase()}",
                itemType = "word",
                wordAr = w.wordAr,
                wordEn = w.wordEn,
                artCode = w.artCode,
                introducedDay = dayNumber,
                reviewStage = 1,
                nextDueDay = (dayNumber + 3).coerceAtMost(Curriculum90Days.TOTAL_DAYS)
            )
        }
        dao.insertSpacedReviewsIgnore(entities)
    }

    suspend fun recordSpacedReviewOutcome(
        childId: Int,
        itemKey: String,
        wordAr: String,
        wordEn: String,
        artCode: String,
        currentDay: Int,
        correct: Boolean
    ) {
        val existing = dao.getSpacedReview(childId, itemKey)
        if (correct) {
            if (existing == null) {
                dao.upsertSpacedReview(
                    SpacedReviewItemEntity(
                        childId = childId,
                        itemKey = itemKey,
                        itemType = "word",
                        wordAr = wordAr,
                        wordEn = wordEn,
                        artCode = artCode,
                        introducedDay = (currentDay - 3).coerceAtLeast(1),
                        reviewStage = 2,
                        nextDueDay = (currentDay + 7).coerceAtMost(Curriculum90Days.TOTAL_DAYS),
                        lastReviewedAt = System.currentTimeMillis()
                    )
                )
            } else {
                val nextStage = (existing.reviewStage + 1).coerceAtMost(4)
                val nextDue = when (existing.reviewStage) {
                    1 -> (currentDay + 7).coerceAtMost(Curriculum90Days.TOTAL_DAYS)
                    2 -> (currentDay + 21).coerceAtMost(Curriculum90Days.TOTAL_DAYS)
                    else -> 999 // Mastered
                }
                dao.upsertSpacedReview(
                    existing.copy(
                        reviewStage = nextStage,
                        nextDueDay = nextDue,
                        lastReviewedAt = System.currentTimeMillis()
                    )
                )
            }
        } else {
            if (existing == null) {
                dao.upsertSpacedReview(
                    SpacedReviewItemEntity(
                        childId = childId,
                        itemKey = itemKey,
                        itemType = "word",
                        wordAr = wordAr,
                        wordEn = wordEn,
                        artCode = artCode,
                        introducedDay = (currentDay - 3).coerceAtLeast(1),
                        reviewStage = 1,
                        nextDueDay = (currentDay + 1).coerceAtMost(Curriculum90Days.TOTAL_DAYS),
                        lapses = 1,
                        lastReviewedAt = System.currentTimeMillis()
                    )
                )
            } else {
                dao.upsertSpacedReview(
                    existing.copy(
                        reviewStage = 1,
                        nextDueDay = (currentDay + 1).coerceAtMost(Curriculum90Days.TOTAL_DAYS),
                        lapses = existing.lapses + 1,
                        lastReviewedAt = System.currentTimeMillis()
                    )
                )
            }
            recordQuizMistake(childId, "spaced_review", "$wordAr ($wordEn)")
        }
    }

    suspend fun advanceToNextDay(childId: Int) {
        val child = dao.getChildById(childId) ?: return
        registerWordsLearned(childId, child.currentDay, DailyWordCatalog90.listForDay(child.currentDay))
        val nextHighest = maxOf(child.highestDayCompleted, child.currentDay)
        val nextDay = (child.currentDay + 1).coerceAtMost(Curriculum90Days.TOTAL_DAYS)
        dao.updateChild(
            child.copy(
                currentDay = nextDay,
                highestDayCompleted = nextHighest,
                completedStationsMask = 0,
                streakDays = child.streakDays + 1
            )
        )
    }

    suspend fun openDayOnMap(childId: Int, targetDay: Int) {
        val child = dao.getChildById(childId) ?: return
        val maxAllowed = (child.highestDayCompleted + 1).coerceIn(1, Curriculum90Days.TOTAL_DAYS)
        if (targetDay in 1..maxAllowed && targetDay != child.currentDay) {
            dao.updateChild(
                child.copy(
                    currentDay = targetDay,
                    completedStationsMask = if (targetDay <= child.highestDayCompleted) 0b11111 else 0
                )
            )
        }
    }

    suspend fun updateChildScreenTime(childId: Int, minutes: Int) {
        val child = dao.getChildById(childId) ?: return
        dao.updateChild(child.copy(screenTimeLimitMin = minutes))
    }

    suspend fun saveAiStory(story: AiStoryEntity) {
        dao.insertAiStory(story)
    }

    suspend fun deleteAiStory(storyId: String) {
        dao.deleteAiStory(storyId)
    }
}
