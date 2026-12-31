package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ExpressiveVoiceRouter
import com.example.core.GeminiTtsEngine
import com.example.core.GeminiTtsState
import com.example.core.KidsAudioEngine
import com.example.core.LetterSequenceUiState
import com.example.core.NasheedAudioPlayer
import com.example.core.VoiceSource
import com.example.core.VoiceTone
import com.example.core.NasheedPlaybackState
import com.example.core.NasheedTrack
import com.example.core.QuranAudioPlayer
import com.example.core.QuranPlaybackState
import com.example.core.StoryVoicePersona
import com.example.core.isFirebaseReady
import com.example.data.*
import com.example.data.local.*
import com.example.model.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CelebrationState(
    val visible: Boolean = false,
    val stars: Int = 0,
    val messageAr: String = "",
    val messageEn: String = ""
)

data class NoorUiState(
    val children: List<ChildProfileEntity> = emptyList(),
    val activeChild: ChildProfileEntity? = null,
    val settings: ParentSettingsEntity = ParentSettingsEntity(),
    val language: AppLanguage = AppLanguage.AR,
    val events: List<ProgressEventEntity> = emptyList(),
    val pendingSyncCount: Int = 0,
    val missions: List<DailyMissionEntity> = emptyList(),
    val offlinePacks: List<OfflinePackEntity> = emptyList(),
    val totalOfflineBytes: Long = 0L,
    val celebration: CelebrationState = CelebrationState(),
    val isSyncing: Boolean = false,
    val syncToastAr: String? = null,
    val syncToastEn: String? = null,
    val busyPackId: String? = null
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoorRepository(application)
    val audioEngine = KidsAudioEngine(application)
    val geminiTts = GeminiTtsEngine(application)
    val voiceRouter = ExpressiveVoiceRouter(application, geminiTts, audioEngine)
    val quranPlayer = QuranAudioPlayer(application)
    val nasheedPlayer = NasheedAudioPlayer(application)
    private val aiQuizRepo = AiQuizRepository()
    private val aiStoryRepo = AiStoryRepository()

    private val _celebration = MutableStateFlow(CelebrationState())
    private var celebrationJob: Job? = null
    private val _isSyncing = MutableStateFlow(false)
    private val _syncToast = MutableStateFlow<Pair<String, String>?>(null)
    private var syncToastJob: Job? = null
    private val _busyPackId = MutableStateFlow<String?>(null)
    private val _diskBytes = MutableStateFlow(0L)

    val quranPlayback: StateFlow<QuranPlaybackState> = quranPlayer.state
    val nasheedPlayback: StateFlow<NasheedPlaybackState> = nasheedPlayer.state
    val letterSequenceState: StateFlow<LetterSequenceUiState> = audioEngine.letterSequenceState
    val geminiTtsState: StateFlow<GeminiTtsState> = geminiTts.state
    val storyVoicePersona: StateFlow<StoryVoicePersona> = geminiTts.selectedPersona
    val activeVoiceSource: StateFlow<VoiceSource> = voiceRouter.activeSource

    val aiStories: StateFlow<List<AiStoryEntity>> = repository.aiStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiStoryGenState = MutableStateFlow<AiStoryGenState>(AiStoryGenState.Idle)
    val aiStoryGenState: StateFlow<AiStoryGenState> = _aiStoryGenState.asStateFlow()

    private val _aiQuizState = MutableStateFlow<AiQuizUiState>(AiQuizUiState.Idle)
    val aiQuizState: StateFlow<AiQuizUiState> = _aiQuizState.asStateFlow()

    private val _aiReviewState = MutableStateFlow<AiReviewUiState>(AiReviewUiState.Idle)
    val aiReviewState: StateFlow<AiReviewUiState> = _aiReviewState.asStateFlow()

    val memorizedAyahKeys: StateFlow<Set<String>> = combine(
        repository.memorizedAyat,
        repository.settings,
        repository.children
    ) { all, settings, children ->
        val activeId = children.find { it.id == settings?.activeChildId }?.id ?: children.firstOrNull()?.id ?: -1
        all.filter { it.childId == activeId }.map { it.ayahKey }.toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val completedDhikrIds: StateFlow<Set<String>> = combine(
        repository.completedAdhkar,
        repository.settings,
        repository.children
    ) { all, settings, children ->
        val activeId = children.find { it.id == settings?.activeChildId }?.id ?: children.firstOrNull()?.id ?: -1
        all.filter { it.childId == activeId }.map { it.dhikrId }.toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val recentMistakesForChild: StateFlow<List<QuizMistakeEntity>> = combine(
        repository.quizMistakes,
        repository.settings,
        repository.children
    ) { all, settings, children ->
        val activeId = children.find { it.id == settings?.activeChildId }?.id ?: children.firstOrNull()?.id ?: -1
        all.filter { it.childId == activeId }.take(16)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dueReviewsForChild: StateFlow<List<SpacedReviewItemEntity>> = combine(
        repository.spacedReviews,
        repository.settings,
        repository.children
    ) { all, settings, children ->
        val activeChild = children.find { it.id == settings?.activeChildId } ?: children.firstOrNull()
        val activeId = activeChild?.id ?: -1
        val currentDay = activeChild?.currentDay ?: 1
        all.filter { it.childId == activeId && it.reviewStage < 4 && it.nextDueDay <= currentDay }
            .sortedWith(compareByDescending<SpacedReviewItemEntity> { it.lapses }.thenBy { it.nextDueDay })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<NoorUiState> = combine(
        repository.children,
        repository.settings,
        repository.events,
        repository.pendingSyncCount,
        repository.missions,
        repository.offlinePacks,
        _celebration,
        _isSyncing,
        _syncToast,
        _busyPackId,
        _diskBytes
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val children = values[0] as List<ChildProfileEntity>
        val settings = (values[1] as? ParentSettingsEntity) ?: ParentSettingsEntity()
        @Suppress("UNCHECKED_CAST")
        val events = values[2] as List<ProgressEventEntity>
        val pendingSync = values[3] as Int
        @Suppress("UNCHECKED_CAST")
        val missions = values[4] as List<DailyMissionEntity>
        @Suppress("UNCHECKED_CAST")
        val packs = values[5] as List<OfflinePackEntity>
        val celebration = values[6] as CelebrationState
        val isSyncing = values[7] as Boolean
        @Suppress("UNCHECKED_CAST")
        val toast = values[8] as Pair<String, String>?
        val busyPack = values[9] as String?
        val diskBytes = values[10] as Long

        val activeChild = children.find { it.id == settings.activeChildId } ?: children.firstOrNull()
        val lang = if (settings.languageCode == "en") AppLanguage.EN else AppLanguage.AR
        audioEngine.soundEnabled = settings.soundEnabled

        NoorUiState(
            children = children,
            activeChild = activeChild,
            settings = settings,
            language = lang,
            events = events,
            pendingSyncCount = pendingSync,
            missions = missions,
            offlinePacks = packs,
            totalOfflineBytes = diskBytes,
            celebration = celebration,
            isSyncing = isSyncing,
            syncToastAr = toast?.first,
            syncToastEn = toast?.second,
            busyPackId = busyPack
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NoorUiState()
    )

    private val _sessionMinutesElapsed = MutableStateFlow(0)
    val sessionMinutesElapsed: StateFlow<Int> = _sessionMinutesElapsed.asStateFlow()

    private val _bedtimeMode = MutableStateFlow(false)
    val bedtimeMode: StateFlow<Boolean> = _bedtimeMode.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _diskBytes.value = repository.packManager.totalBytesUsed()
        }
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                _sessionMinutesElapsed.value += 1
            }
        }
    }

    fun formatBytes(bytes: Long): String = repository.packManager.formatSize(bytes)

    fun toggleLanguage() {
        val current = uiState.value.settings
        val next = if (current.languageCode == "ar") "en" else "ar"
        audioEngine.playPop()
        viewModelScope.launch {
            repository.saveSettings(current.copy(languageCode = next))
        }
    }

    fun toggleSound() {
        val current = uiState.value.settings
        val next = !current.soundEnabled
        audioEngine.soundEnabled = next
        if (!next) audioEngine.stopSpeaking() else audioEngine.playPop()
        viewModelScope.launch {
            repository.saveSettings(current.copy(soundEnabled = next))
        }
    }

    fun toggleBedtimeMode() {
        _bedtimeMode.value = !_bedtimeMode.value
        audioEngine.playPop()
    }

    fun selectChild(childId: Int) {
        val current = uiState.value.settings
        audioEngine.playPop()
        viewModelScope.launch {
            repository.saveSettings(current.copy(activeChildId = childId))
        }
    }

    fun addChild(name: String, age: Int, emoji: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addChild(name, age, emoji, colorHex)
            audioEngine.playSuccess()
        }
    }

    fun deleteChild(childId: Int) {
        viewModelScope.launch {
            repository.deleteChild(childId)
            audioEngine.playPop()
        }
    }

    fun completeActivity(
        subjectId: String,
        stars: Int,
        xp: Int,
        missionCategory: String,
        messageAr: String,
        messageEn: String
    ) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.recordActivity(
                childId = child.id,
                subjectId = subjectId,
                starsEarned = stars,
                xpEarned = xp,
                missionCategory = missionCategory
            )
            audioEngine.playSuccess()
            showCelebration(stars, messageAr, messageEn)
        }
    }

    fun claimMission(mission: DailyMissionEntity) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.claimMission(mission, child.id)
            audioEngine.playSuccess()
            showCelebration(
                mission.rewardStars,
                "رائع! أنجزت مهمة اليوم!",
                "Awesome! Daily mission complete!"
            )
        }
    }

    private fun showCelebration(stars: Int, msgAr: String, msgEn: String) {
        celebrationJob?.cancel()
        celebrationJob = viewModelScope.launch {
            _celebration.value = CelebrationState(true, stars, msgAr, msgEn)
            delay(2000L)
            _celebration.value = CelebrationState(false)
        }
    }

    fun updateParentSettings(transform: (ParentSettingsEntity) -> ParentSettingsEntity) {
        val updated = transform(uiState.value.settings)
        viewModelScope.launch {
            repository.saveSettings(updated)
            audioEngine.playPop()
        }
    }

    fun syncNow() {
        syncToastJob?.cancel()
        syncToastJob = viewModelScope.launch {
            _isSyncing.value = true
            delay(650L)
            val count = repository.syncPendingEvents()
            _isSyncing.value = false
            _syncToast.value = if (count > 0) {
                "تمت مزامنة $count نشاط بأمان بدون تكرار!" to "Synced $count activities safely with zero duplicates!"
            } else {
                "جميع البيانات محدثة ومتزامنة بالفعل" to "All learning progress is already synced"
            }
            audioEngine.playSuccess()
            delay(2500L)
            _syncToast.value = null
        }
    }

    fun downloadOrUpdatePack(pack: OfflinePackEntity) {
        viewModelScope.launch {
            _busyPackId.value = pack.packId
            delay(500L)
            repository.downloadOrUpdatePack(pack)
            _diskBytes.value = repository.packManager.totalBytesUsed()
            _busyPackId.value = null
            audioEngine.playSuccess()
        }
    }

    fun deleteOfflinePack(pack: OfflinePackEntity) {
        viewModelScope.launch {
            repository.removeOfflinePack(pack)
            _diskBytes.value = repository.packManager.totalBytesUsed()
            audioEngine.playPop()
        }
    }

    fun deleteAllOfflinePacks() {
        viewModelScope.launch {
            repository.clearAllOfflinePacks()
            _diskBytes.value = repository.packManager.totalBytesUsed()
            audioEngine.playPop()
        }
    }

    val isSpeaking: StateFlow<Boolean> = audioEngine.isSpeaking
    val spokenRange: StateFlow<IntRange?> = audioEngine.spokenRange

    private val _slowNarration = MutableStateFlow(false)
    val slowNarration: StateFlow<Boolean> = _slowNarration.asStateFlow()

    fun toggleSlowNarration() {
        val next = !_slowNarration.value
        _slowNarration.value = next
        audioEngine.slowNarration = next
        audioEngine.playPop()
    }

    fun playSparkle() = audioEngine.playSparkle()
    fun playPageTurn() = audioEngine.playPageTurn()
    fun playNote(freqHz: Double) = audioEngine.playNote(freqHz)

    fun speak(text: String, isArabic: Boolean = uiState.value.language.isArabic) {
        quranPlayer.stop()
        nasheedPlayer.stop()
        voiceRouter.speak(text, isArabic, tone = VoiceTone.LESSON)
    }

    fun stopSpeaking() {
        voiceRouter.stop()
    }

    fun speakLetterSequence3x(
        letterName: String,
        soundCue: String,
        wordText: String,
        isArabic: Boolean,
        onFinished: (() -> Unit)? = null
    ) {
        if (!uiState.value.settings.soundEnabled) {
            onFinished?.invoke()
            return
        }
        quranPlayer.stop()
        nasheedPlayer.stop()
        geminiTts.stop()
        audioEngine.speakLetterSequence3x(letterName, soundCue, wordText, isArabic, onFinished)
    }

    fun stopLetterSequence() = audioEngine.stopLetterSequence()

    fun speakCelebrationPraise(isArabic: Boolean = uiState.value.language.isArabic) {
        quranPlayer.stop()
        nasheedPlayer.stop()
        voiceRouter.speakCelebrationPraise(isArabic)
    }

    fun playNasheedTrack(track: NasheedTrack, onCompleted: (() -> Unit)? = null) {
        quranPlayer.stop()
        voiceRouter.stop()
        nasheedPlayer.playOrToggle(track, onCompleted)
    }

    fun stopNasheedTrack() = nasheedPlayer.stop()

    fun selectStoryVoice(persona: StoryVoicePersona) {
        geminiTts.selectPersona(persona)
        audioEngine.playPop()
    }

    fun speakStoryExpressive(
        text: String,
        isArabic: Boolean,
        emotionStyle: String = "warm, joyful, expressive children's storyteller",
        onComplete: (() -> Unit)? = null
    ) {
        if (!uiState.value.settings.soundEnabled) {
            onComplete?.invoke()
            return
        }
        quranPlayer.stop()
        audioEngine.stopSpeaking()
        geminiTts.speakExpressive(
            text = text,
            isArabic = isArabic,
            emotionStyle = emotionStyle,
            onComplete = onComplete,
            onFallback = {
                audioEngine.speak(text, isArabic, pitch = 1.06f, onComplete = onComplete)
            }
        )
    }

    fun generateNewAiStory(
        themeKey: String,
        heroNameOverride: String = "",
        companionKey: String = "bunny",
        settingKey: String = "oasis",
        ageGroup: String = "5-7",
        onCreated: (AiStoryEntity) -> Unit
    ) {
        val child = uiState.value.activeChild
        val lang = uiState.value.language
        if (!isFirebaseReady(getApplication())) {
            _aiStoryGenState.value = AiStoryGenState.Error(firebaseNotConfiguredMessage(lang))
            return
        }
        val resolvedHero = heroNameOverride.trim().ifEmpty {
            child?.name ?: if (lang.isArabic) "نور" else "Noor"
        }
        _aiStoryGenState.value = AiStoryGenState.Loading
        viewModelScope.launch {
            try {
                val res = aiStoryRepo.generateStory(
                    heroName = resolvedHero,
                    childAge = child?.age ?: 6,
                    themeKey = themeKey,
                    language = lang,
                    companionKey = companionKey,
                    settingKey = settingKey,
                    ageGroup = ageGroup
                )
                val choiceObj = org.json.JSONObject().apply {
                    put("afterPageIndex", res.choice.afterPageIndex)
                    put("question", res.choice.question)
                    put("goodOption", res.choice.goodOption)
                    put("hastyOption", res.choice.hastyOption)
                    put("goodFeedback", res.choice.goodFeedback)
                    put("hastyHint", res.choice.hastyHint)
                }
                val extraObj = org.json.JSONObject().apply {
                    put("question", res.extraQuiz.question)
                    put("options", org.json.JSONArray(res.extraQuiz.options))
                    put("correctOptionIndex", res.extraQuiz.correctOptionIndex)
                }
                val entity = AiStoryEntity(
                    storyId = "ai_${System.currentTimeMillis()}",
                    title = res.title,
                    subtitle = res.subtitle,
                    category = res.category,
                    themeKey = res.themeKey,
                    languageCode = lang.code,
                    pageTextsJson = org.json.JSONArray(res.pages.map { it.text }).toString(),
                    sceneKeysJson = org.json.JSONArray(res.pages.map { it.sceneKey }).toString(),
                    emotionHintsJson = org.json.JSONArray(res.pages.map { it.emotionHint }).toString(),
                    magicWordsArJson = org.json.JSONArray(res.pages.map { it.magicWordAr }).toString(),
                    magicWordsEnJson = org.json.JSONArray(res.pages.map { it.magicWordEn }).toString(),
                    choiceJson = choiceObj.toString(),
                    quizQuestion = res.quizQuestion,
                    quizOptionsJson = org.json.JSONArray(res.quizOptions).toString(),
                    correctOptionIndex = res.correctOptionIndex,
                    extraQuizJson = extraObj.toString()
                )
                repository.saveAiStory(entity)
                _aiStoryGenState.value = AiStoryGenState.Idle
                audioEngine.playSparkle()
                onCreated(entity)
            } catch (e: TimeoutCancellationException) {
                Log.e("NoorViewModel", "AI story generation timed out", e)
                _aiStoryGenState.value = AiStoryGenState.Error(
                    if (lang.isArabic) "استغرق إنشاء القصة وقتاً طويلاً، حاول مرة أخرى."
                    else "Story creation timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NoorViewModel", "AI story generation failed", e)
                _aiStoryGenState.value = AiStoryGenState.Error(
                    friendlyAiErrorMessage(
                        e = e,
                        lang = lang,
                        fallbackAr = "تعذر إنشاء قصة جديدة الآن.",
                        fallbackEn = "Could not create story right now."
                    )
                )
            }
        }
    }

    fun deleteAiStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteAiStory(storyId)
            audioEngine.playPop()
        }
    }

    fun clearAiStoryGenError() {
        _aiStoryGenState.value = AiStoryGenState.Idle
    }

    fun playQuranAyah(surah: QuranSurah, ayahIndex: Int) {
        audioEngine.stopSpeaking()
        geminiTts.stop()
        quranPlayer.playAyah(surah, ayahIndex)
    }

    fun stopQuran() = quranPlayer.stop()
    fun setQuranRepeat(target: Int) = quranPlayer.setRepeatTarget(target)
    fun setQuranReciter(reciter: com.example.data.QuranReciter) = quranPlayer.setReciter(reciter)
    fun setQuranListenRepeatMode(enabled: Boolean) = quranPlayer.setListenRepeatMode(enabled)
    fun setQuranRepeatFullSurah(enabled: Boolean) = quranPlayer.setRepeatFullSurah(enabled)
    fun skipQuranChildRepeat() = quranPlayer.skipChildRepeatWait()

    fun toggleAyahMemorized(surah: QuranSurah, ayah: QuranAyah, currentlyMemorized: Boolean) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.toggleAyahMemorized(
                childId = child.id,
                ayahKey = ayah.key(surah.number),
                surahNumber = surah.number,
                ayahNumber = ayah.number,
                currentlyMemorized = currentlyMemorized
            )
            audioEngine.playSparkle()
        }
    }

    fun toggleDhikrCompleted(dhikrId: String, currentlyDone: Boolean) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.toggleDhikrCompleted(child.id, dhikrId, currentlyDone)
            audioEngine.playPop()
        }
    }

    fun recordQuizMistake(category: String, summary: String) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.recordQuizMistake(child.id, category, summary)
        }
    }

    fun markDailyWordsIntroduced(dayNumber: Int, words: List<DailyWordItem>) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.registerWordsLearned(child.id, dayNumber, words)
        }
    }

    fun recordSpacedReviewResult(
        itemKey: String,
        wordAr: String,
        wordEn: String,
        artCode: String,
        dayNumber: Int,
        correct: Boolean
    ) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.recordSpacedReviewOutcome(
                childId = child.id,
                itemKey = itemKey,
                wordAr = wordAr,
                wordEn = wordEn,
                artCode = artCode,
                currentDay = dayNumber,
                correct = correct
            )
        }
    }

    fun generateAiQuiz(topicKey: String) {
        val child = uiState.value.activeChild
        val lang = uiState.value.language
        if (!isFirebaseReady(getApplication())) {
            _aiQuizState.value = AiQuizUiState.Error(firebaseNotConfiguredMessage(lang))
            _aiReviewState.value = AiReviewUiState.Idle
            return
        }
        val mistakes = recentMistakesForChild.value.map { it.promptSummary }.take(8)
        _aiQuizState.value = AiQuizUiState.Loading
        _aiReviewState.value = AiReviewUiState.Idle
        viewModelScope.launch {
            try {
                val result = aiQuizRepo.generateAdaptiveQuiz(
                    childName = child?.name ?: if (lang.isArabic) "بطل" else "Explorer",
                    childAge = child?.age ?: 6,
                    language = lang,
                    topicKey = topicKey,
                    recentMistakes = mistakes
                )
                _aiQuizState.value = AiQuizUiState.Ready(result)
                audioEngine.playSparkle()
            } catch (e: TimeoutCancellationException) {
                Log.e("NoorViewModel", "AI quiz generation timed out", e)
                _aiQuizState.value = AiQuizUiState.Error(
                    if (lang.isArabic) "استغرق الأمر وقتاً طويلاً. تأكد من الإنترنت وحاول مجدداً."
                    else "Generation timed out. Please check internet and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NoorViewModel", "AI quiz generation failed", e)
                _aiQuizState.value = AiQuizUiState.Error(
                    friendlyAiErrorMessage(
                        e = e,
                        lang = lang,
                        fallbackAr = "تعذر الاتصال بالمساعد الذكي، حاول مجدداً.",
                        fallbackEn = "Could not reach AI coach. Please try again."
                    )
                )
            }
        }
    }

    fun requestAiReview(score: Int, total: Int, topicLabel: String, missed: List<String>) {
        val child = uiState.value.activeChild
        val lang = uiState.value.language
        if (!isFirebaseReady(getApplication())) {
            _aiReviewState.value = AiReviewUiState.Error(firebaseNotConfiguredMessage(lang))
            return
        }
        _aiReviewState.value = AiReviewUiState.Loading
        viewModelScope.launch {
            try {
                val review = aiQuizRepo.reviewPerformance(
                    childName = child?.name ?: if (lang.isArabic) "بطل" else "Explorer",
                    childAge = child?.age ?: 6,
                    language = lang,
                    score = score,
                    total = total,
                    topicLabel = topicLabel,
                    missedPrompts = missed
                )
                _aiReviewState.value = AiReviewUiState.Ready(review)
            } catch (e: TimeoutCancellationException) {
                Log.e("NoorViewModel", "AI review timed out", e)
                _aiReviewState.value = AiReviewUiState.Error(
                    if (lang.isArabic) "انتهت مهلة المراجعة، أحسنت المحاولة!" else "Review timed out. Great job trying!"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NoorViewModel", "AI review failed", e)
                _aiReviewState.value = AiReviewUiState.Error(
                    friendlyAiErrorMessage(
                        e = e,
                        lang = lang,
                        fallbackAr = "تعذر تحميل التقييم الآن.",
                        fallbackEn = "Could not load coach review."
                    )
                )
            }
        }
    }

    private fun firebaseNotConfiguredMessage(lang: AppLanguage): String = if (lang.isArabic) {
        "الإنترنت متصل لديك، والفيديوهات التعليمية والصور الحقيقية ومراجعة الأخطاء تعمل بالكامل الآن! فقط ميزة التوليد السحابي للذكاء الاصطناعي تحتاج إضافة ملف google-services.json عند بناء APK."
    } else {
        "Your internet is connected and videos, real photos, and mistake reviews work right now! Only cloud AI generation requires bundling app/google-services.json in the APK build."
    }

    private fun friendlyAiErrorMessage(
        e: Exception,
        lang: AppLanguage,
        fallbackAr: String,
        fallbackEn: String
    ): String {
        val rawMsg = e.message.orEmpty().lowercase()
        return when {
            "not initialized" in rawMsg || "firebaseapp" in rawMsg -> firebaseNotConfiguredMessage(lang)
            "app check" in rawMsg || "403" in rawMsg -> if (lang.isArabic) {
                "يلزم تفعيل التحقق من التطبيق (App Check) عبر بيئة AI Studio أو نسخة الإصدار الرسمية للوصول إلى المساعد الذكي."
            } else {
                "App Check verification is required in this build to reach the AI Coach."
            }
            "unknownhost" in rawMsg || "unable to resolve host" in rawMsg || "network" in rawMsg -> if (lang.isArabic) {
                "لا يوجد اتصال بالإنترنت حالياً. جرّب اختبارات الصور والكلمات بالأسفل أو أعد المحاولة."
            } else {
                "No internet connection right now. Try offline quizzes or retry when online."
            }
            else -> e.localizedMessage ?: if (lang.isArabic) fallbackAr else fallbackEn
        }
    }

    fun resetAiStates() {
        _aiQuizState.value = AiQuizUiState.Idle
        _aiReviewState.value = AiReviewUiState.Idle
    }

    fun completeDailyStation(stationIndex: Int) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            val wonDayTrophy = repository.completeDailyStation(child.id, stationIndex)
            if (wonDayTrophy) {
                audioEngine.playSuccess()
                showCelebration(
                    stars = 20,
                    msgAr = "ما شاء الله! ربحت كأس اليوم الذهبي!",
                    msgEn = "MashaAllah! Golden Day Trophy Won!"
                )
            } else {
                audioEngine.playSparkle()
                showCelebration(
                    stars = 8,
                    msgAr = "أحسنت! انفتحت المحطة التالية!",
                    msgEn = "Great job! Next step unlocked!"
                )
            }
        }
    }

    fun advanceToNextDay() {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.advanceToNextDay(child.id)
            _sessionMinutesElapsed.value = 0
            audioEngine.playSuccess()
            showCelebration(
                stars = 10,
                msgAr = "أهلاً بك في يوم جديد من خطة الـ ٩٠ يوماً!",
                msgEn = "Welcome to your next day!"
            )
        }
    }

    fun openDayOnMap(targetDay: Int) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.openDayOnMap(child.id, targetDay)
            audioEngine.playPop()
        }
    }

    fun updateChildScreenTime(childId: Int, minutes: Int) {
        viewModelScope.launch {
            repository.updateChildScreenTime(childId, minutes)
            _sessionMinutesElapsed.value = 0
            audioEngine.playPop()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        geminiTts.release()
        quranPlayer.release()
        nasheedPlayer.release()
    }
}
