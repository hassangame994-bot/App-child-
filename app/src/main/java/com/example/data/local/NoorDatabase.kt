package com.example.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val avatarEmoji: String,
    val avatarColorHex: Long,
    val stars: Int = 0,
    val xp: Int = 0,
    val streakDays: Int = 1,
    val lessonsCompleted: Int = 0,
    val storiesCompleted: Int = 0,
    val gamesPlayed: Int = 0,
    val currentDay: Int = 1,
    val highestDayCompleted: Int = 0,
    val completedStationsMask: Int = 0, // bits 0..4 for the 5 active gated daily stations
    val trophiesEarned: Int = 0,
    val screenTimeLimitMin: Int = 20,
    val createdAt: Long = System.currentTimeMillis()
) {
    val level: Int get() = (xp / 100) + 1
    val xpInCurrentLevel: Int get() = xp % 100
    fun isStationDone(index: Int): Boolean = (completedStationsMask and (1 shl index)) != 0
    val completedStationCount: Int get() = (0..4).count { isStationDone(it) }
    val isDayComplete: Boolean get() = completedStationCount >= 5
}

/**
 * Every learning action records an idempotent UUID event so offline
 * activity syncs reliably without duplication or data loss.
 */
@Entity(tableName = "progress_events")
data class ProgressEventEntity(
    @PrimaryKey val eventId: String,
    val childId: Int,
    val subjectId: String, // letters, math, values, science, nature, stories, games
    val starsEarned: Int,
    val xpEarned: Int,
    val isSynced: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_missions")
data class DailyMissionEntity(
    @PrimaryKey val missionId: String,
    val titleAr: String,
    val titleEn: String,
    val emoji: String,
    val targetCount: Int,
    val currentCount: Int,
    val rewardStars: Int,
    val isClaimed: Boolean = false,
    val category: String // lesson, story, game
)

@Entity(tableName = "offline_packs")
data class OfflinePackEntity(
    @PrimaryKey val packId: String,
    val titleAr: String,
    val titleEn: String,
    val emoji: String,
    val version: Int,
    val latestVersion: Int,
    val isDownloaded: Boolean = false,
    val sizeBytes: Long = 0L,
    val estimatedBytes: Long = 0L,
    val lastUpdated: Long = 0L
)

@Entity(tableName = "parent_settings")
data class ParentSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val languageCode: String = "ar",
    val soundEnabled: Boolean = true,
    val activeChildId: Int = 0,
    // Parent-only contact channels (never collected from children!)
    val parentEmail: String = "",
    val parentWhatsapp: String = "",
    val notificationsConsent: Boolean = true,
    val pushEnabled: Boolean = true,
    val emailEnabled: Boolean = false,
    val whatsappEnabled: Boolean = false,
    val alertProgress: Boolean = true,
    val alertAchievements: Boolean = true,
    val alertMissions: Boolean = true,
    val alertSubscription: Boolean = true,
    val quietHoursEnabled: Boolean = true
)

@Entity(
    tableName = "memorized_ayat",
    primaryKeys = ["childId", "ayahKey"]
)
data class MemorizedAyahEntity(
    val childId: Int,
    val ayahKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val memorizedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "completed_adhkar",
    primaryKeys = ["childId", "dhikrId"]
)
data class CompletedDhikrEntity(
    val childId: Int,
    val dhikrId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_mistakes")
data class QuizMistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val childId: Int,
    val category: String, // words, spelling, situations, hadith, ai
    val promptSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_stories")
data class AiStoryEntity(
    @PrimaryKey val storyId: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val themeKey: String,
    val languageCode: String,
    val pageTextsJson: String,
    val sceneKeysJson: String,
    val emotionHintsJson: String,
    val magicWordsArJson: String = "[]",
    val magicWordsEnJson: String = "[]",
    val choiceJson: String = "",
    val quizQuestion: String,
    val quizOptionsJson: String,
    val correctOptionIndex: Int,
    val extraQuizJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Planned Spaced Repetition System (+3 -> +7 -> +21 -> Mastered) per child profile.
 * Ensures old words only reappear on their scheduled review milestones or after lapses.
 */
@Entity(
    tableName = "spaced_review_items",
    primaryKeys = ["childId", "itemKey"]
)
data class SpacedReviewItemEntity(
    val childId: Int,
    val itemKey: String,
    val itemType: String, // "word", "concept"
    val wordAr: String,
    val wordEn: String,
    val artCode: String,
    val introducedDay: Int,
    val reviewStage: Int = 1, // 1: +3d, 2: +7d, 3: +21d, 4: Mastered (999)
    val nextDueDay: Int,
    val lapses: Int = 0,
    val lastReviewedAt: Long = System.currentTimeMillis()
)

@Dao
interface NoorDao {
    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    fun observeChildren(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles")
    suspend fun getChildrenOnce(): List<ChildProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChild(child: ChildProfileEntity): Long

    @Update
    suspend fun updateChild(child: ChildProfileEntity)

    @Query("DELETE FROM child_profiles WHERE id = :childId")
    suspend fun deleteChild(childId: Int)

    @Query("SELECT * FROM child_profiles WHERE id = :childId LIMIT 1")
    suspend fun getChildById(childId: Int): ChildProfileEntity?

    @Query("SELECT * FROM progress_events ORDER BY timestamp DESC")
    fun observeAllEvents(): Flow<List<ProgressEventEntity>>

    @Query("SELECT * FROM progress_events WHERE childId = :childId ORDER BY timestamp DESC")
    fun observeEventsForChild(childId: Int): Flow<List<ProgressEventEntity>>

    @Query("SELECT COUNT(*) FROM progress_events WHERE isSynced = 0")
    fun observePendingSyncCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProgressEvent(event: ProgressEventEntity)

    @Query("UPDATE progress_events SET isSynced = 1 WHERE isSynced = 0")
    suspend fun markAllEventsSynced(): Int

    @Query("SELECT * FROM daily_missions ORDER BY missionId ASC")
    fun observeMissions(): Flow<List<DailyMissionEntity>>

    @Query("SELECT * FROM daily_missions")
    suspend fun getMissionsOnce(): List<DailyMissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<DailyMissionEntity>)

    @Update
    suspend fun updateMission(mission: DailyMissionEntity)

    @Query("SELECT * FROM offline_packs ORDER BY packId ASC")
    fun observeOfflinePacks(): Flow<List<OfflinePackEntity>>

    @Query("SELECT * FROM offline_packs")
    suspend fun getOfflinePacksOnce(): List<OfflinePackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOfflinePacks(packs: List<OfflinePackEntity>)

    @Update
    suspend fun updateOfflinePack(pack: OfflinePackEntity)

    @Query("SELECT * FROM parent_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<ParentSettingsEntity?>

    @Query("SELECT * FROM parent_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): ParentSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: ParentSettingsEntity)

    @Query("SELECT * FROM memorized_ayat")
    fun observeAllMemorizedAyat(): Flow<List<MemorizedAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemorizedAyah(item: MemorizedAyahEntity)

    @Query("DELETE FROM memorized_ayat WHERE childId = :childId AND ayahKey = :ayahKey")
    suspend fun deleteMemorizedAyah(childId: Int, ayahKey: String)

    @Query("SELECT * FROM completed_adhkar")
    fun observeAllCompletedAdhkar(): Flow<List<CompletedDhikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedDhikr(item: CompletedDhikrEntity)

    @Query("DELETE FROM completed_adhkar WHERE childId = :childId AND dhikrId = :dhikrId")
    suspend fun deleteCompletedDhikr(childId: Int, dhikrId: String)

    @Query("SELECT * FROM quiz_mistakes ORDER BY timestamp DESC LIMIT 40")
    fun observeRecentQuizMistakes(): Flow<List<QuizMistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizMistake(mistake: QuizMistakeEntity)

    @Query("SELECT * FROM ai_stories ORDER BY createdAt DESC")
    fun observeAiStories(): Flow<List<AiStoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiStory(story: AiStoryEntity)

    @Query("DELETE FROM ai_stories WHERE storyId = :storyId")
    suspend fun deleteAiStory(storyId: String)

    @Query("SELECT * FROM spaced_review_items ORDER BY lapses DESC, nextDueDay ASC")
    fun observeAllSpacedReviews(): Flow<List<SpacedReviewItemEntity>>

    @Query("SELECT * FROM spaced_review_items WHERE childId = :childId AND reviewStage < 4 AND nextDueDay <= :dayNumber ORDER BY lapses DESC, nextDueDay ASC")
    suspend fun getDueSpacedReviewsOnce(childId: Int, dayNumber: Int): List<SpacedReviewItemEntity>

    @Query("SELECT * FROM spaced_review_items WHERE childId = :childId AND itemKey = :itemKey LIMIT 1")
    suspend fun getSpacedReview(childId: Int, itemKey: String): SpacedReviewItemEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSpacedReviewsIgnore(items: List<SpacedReviewItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpacedReview(item: SpacedReviewItemEntity)
}

@Database(
    entities = [
        ChildProfileEntity::class,
        ProgressEventEntity::class,
        DailyMissionEntity::class,
        OfflinePackEntity::class,
        ParentSettingsEntity::class,
        MemorizedAyahEntity::class,
        CompletedDhikrEntity::class,
        QuizMistakeEntity::class,
        AiStoryEntity::class,
        SpacedReviewItemEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun noorDao(): NoorDao

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_kids_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
