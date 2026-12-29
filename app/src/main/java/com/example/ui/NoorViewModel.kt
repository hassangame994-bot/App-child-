package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.KidsAudioEngine
import com.example.data.NoorRepository
import com.example.data.local.*
import com.example.model.AppLanguage
import kotlinx.coroutines.Job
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

    private val _celebration = MutableStateFlow(CelebrationState())
    private var celebrationJob: Job? = null
    private val _isSyncing = MutableStateFlow(false)
    private val _syncToast = MutableStateFlow<Pair<String, String>?>(null)
    private var syncToastJob: Job? = null
    private val _busyPackId = MutableStateFlow<String?>(null)
    private val _diskBytes = MutableStateFlow(0L)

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

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _diskBytes.value = repository.packManager.totalBytesUsed()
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
        audioEngine.speak(text, isArabic)
    }

    fun stopSpeaking() {
        audioEngine.stopSpeaking()
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
