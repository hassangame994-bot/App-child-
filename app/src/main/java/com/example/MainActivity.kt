package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.model.AppTab
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.NoorViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NoorKidsApp()
        }
    }
}

@Composable
private fun NoorKidsApp(
    viewModel: NoorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val spokenRange by viewModel.spokenRange.collectAsStateWithLifecycle()
    val slowNarration by viewModel.slowNarration.collectAsStateWithLifecycle()
    val quranPlayback by viewModel.quranPlayback.collectAsStateWithLifecycle()
    val memorizedAyahKeys by viewModel.memorizedAyahKeys.collectAsStateWithLifecycle()
    val completedDhikrIds by viewModel.completedDhikrIds.collectAsStateWithLifecycle()
    val aiQuizState by viewModel.aiQuizState.collectAsStateWithLifecycle()
    val aiReviewState by viewModel.aiReviewState.collectAsStateWithLifecycle()
    val geminiTtsState by viewModel.geminiTtsState.collectAsStateWithLifecycle()
    val storyVoicePersona by viewModel.storyVoicePersona.collectAsStateWithLifecycle()
    val aiStories by viewModel.aiStories.collectAsStateWithLifecycle()
    val aiStoryGenState by viewModel.aiStoryGenState.collectAsStateWithLifecycle()
    val sessionMinutesElapsed by viewModel.sessionMinutesElapsed.collectAsStateWithLifecycle()
    val nasheedPlayback by viewModel.nasheedPlayback.collectAsStateWithLifecycle()
    val letterSequenceState by viewModel.letterSequenceState.collectAsStateWithLifecycle()
    val recentMistakes by viewModel.recentMistakesForChild.collectAsStateWithLifecycle()
    val dueReviews by viewModel.dueReviewsForChild.collectAsStateWithLifecycle()
    val bedtimeMode by viewModel.bedtimeMode.collectAsStateWithLifecycle()
    val lang = uiState.language

    var currentTab by remember { mutableStateOf(AppTab.TODAY) }
    var activeWorldDestination by remember { mutableStateOf<WorldDestination?>(null) }
    var activeSubject by remember { mutableStateOf<SubjectId?>(null) }
    var showParentGate by remember { mutableStateOf(false) }
    var showParentDashboard by remember { mutableStateOf(false) }
    var showChildSwitcher by remember { mutableStateOf(false) }

    val closeSubScreens: () -> Unit = {
        viewModel.stopSpeaking()
        viewModel.stopLetterSequence()
        viewModel.stopNasheedTrack()
        viewModel.stopQuran()
        viewModel.resetAiStates()
        activeWorldDestination = null
        activeSubject = null
    }

    val layoutDirection = if (lang.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    NoorKidsTheme(bedtimeMode = bedtimeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            PlayfulBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp
                val showChrome = !showParentDashboard && activeSubject == null && activeWorldDestination == null

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (showChrome && !useNavRail) {
                            NavigationBar(
                                containerColor = NoorWarmSurface.copy(alpha = 0.97f),
                                tonalElevation = 8.dp
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            viewModel.audioEngine.playPop()
                                            viewModel.stopSpeaking()
                                            viewModel.stopLetterSequence()
                                            viewModel.stopNasheedTrack()
                                            viewModel.stopQuran()
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = lang.pick(tab.labelAr, tab.labelEn),
                                                modifier = Modifier.size(30.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = lang.pick(tab.labelAr, tab.labelEn),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NoorCoral,
                                            selectedTextColor = NoorCoralDark,
                                            indicatorColor = NoorSoftPeach,
                                            unselectedIconColor = NoorInkMuted,
                                            unselectedTextColor = NoorInkMuted
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showChrome && useNavRail) {
                            NavigationRail(
                                containerColor = NoorWarmSurface.copy(alpha = 0.95f)
                            ) {
                                Spacer(modifier = Modifier.height(20.dp))
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            viewModel.audioEngine.playPop()
                                            viewModel.stopSpeaking()
                                            viewModel.stopLetterSequence()
                                            viewModel.stopNasheedTrack()
                                            viewModel.stopQuran()
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = lang.pick(tab.labelAr, tab.labelEn),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = lang.pick(tab.labelAr, tab.labelEn),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = NoorCoral,
                                            selectedTextColor = NoorCoralDark,
                                            indicatorColor = NoorSoftPeach
                                        )
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            when {
                                showParentDashboard -> {
                                    ParentDashboardScreen(
                                        uiState = uiState,
                                        formatBytes = viewModel::formatBytes,
                                        onSelectChild = viewModel::selectChild,
                                        onAddChild = viewModel::addChild,
                                        onDeleteChild = viewModel::deleteChild,
                                        onUpdateSettings = viewModel::updateParentSettings,
                                        onUpdateScreenTime = viewModel::updateChildScreenTime,
                                        onDownloadPack = viewModel::downloadOrUpdatePack,
                                        onDeletePack = viewModel::deleteOfflinePack,
                                        onDeleteAllPacks = viewModel::deleteAllOfflinePacks,
                                        onSyncNow = viewModel::syncNow,
                                        onBack = { showParentDashboard = false },
                                        recentMistakes = recentMistakes,
                                        dueReviews = dueReviews
                                    )
                                }

                                activeSubject != null -> {
                                    SubjectLessonsScreen(
                                        subject = activeSubject!!,
                                        language = lang,
                                        letterSequenceState = letterSequenceState,
                                        nasheedPlayback = nasheedPlayback,
                                        onSpeak = viewModel::speak,
                                        onSpeakLetterSequence3x = viewModel::speakLetterSequence3x,
                                        onStopLetterSequence = viewModel::stopLetterSequence,
                                        onPlayNasheedTrack = viewModel::playNasheedTrack,
                                        onStopNasheedTrack = viewModel::stopNasheedTrack,
                                        onEarnReward = { subjectId, stars, xp, msgAr, msgEn ->
                                            viewModel.completeActivity(
                                                subjectId = subjectId,
                                                stars = stars,
                                                xp = xp,
                                                missionCategory = "lesson",
                                                messageAr = msgAr,
                                                messageEn = msgEn
                                            )
                                        },
                                        onBack = {
                                            viewModel.stopSpeaking()
                                            viewModel.stopLetterSequence()
                                            viewModel.stopNasheedTrack()
                                            activeSubject = null
                                        }
                                    )
                                }

                                activeWorldDestination != null -> {
                                    when (activeWorldDestination!!) {
                                        WorldDestination.FOUNDATIONS -> ThreeFoundationsScreen(
                                            language = lang,
                                            onSpeak = viewModel::speak,
                                            onStopSpeaking = viewModel::stopSpeaking,
                                            onReward = {
                                                viewModel.completeActivity(
                                                    subjectId = "values",
                                                    stars = 10,
                                                    xp = 25,
                                                    missionCategory = "lesson",
                                                    messageAr = "ما شاء الله! أتقنت الأصول الثلاثة!",
                                                    messageEn = "MashaAllah! Great job!"
                                                )
                                            },
                                            onBack = closeSubScreens
                                        )
                                        WorldDestination.PROPHETS -> ProphetStoriesScreen(
                                            language = lang,
                                            childAge = uiState.activeChild?.age ?: 6,
                                            onSpeak = viewModel::speak,
                                            onStopSpeaking = viewModel::stopSpeaking,
                                            onReward = {
                                                viewModel.completeActivity(
                                                    subjectId = "stories",
                                                    stars = 12,
                                                    xp = 30,
                                                    missionCategory = "story",
                                                    messageAr = "بارك الله فيك! قصة نبي جميلة!",
                                                    messageEn = "Awesome Prophet story!"
                                                )
                                            },
                                            onBack = closeSubScreens
                                        )
                                        WorldDestination.QURAN -> SimpleBackWrapper(
                                            title = lang.pick("القرآن والأذان والأذكار والأحاديث", "Quran, Adhan & Hadith"),
                                            onBack = closeSubScreens
                                        ) {
                                            IslamicHubScreen(
                                                language = lang,
                                                playback = quranPlayback,
                                                memorizedAyahKeys = memorizedAyahKeys,
                                                completedDhikrIds = completedDhikrIds,
                                                onPlayAyah = viewModel::playQuranAyah,
                                                onStopQuran = viewModel::stopQuran,
                                                onSetRepeat = viewModel::setQuranRepeat,
                                                onSetReciter = viewModel::setQuranReciter,
                                                onSetListenRepeatMode = viewModel::setQuranListenRepeatMode,
                                                onSetRepeatFullSurah = viewModel::setQuranRepeatFullSurah,
                                                onSkipChildRepeat = viewModel::skipQuranChildRepeat,
                                                onToggleMemorized = viewModel::toggleAyahMemorized,
                                                onToggleDhikr = viewModel::toggleDhikrCompleted,
                                                onSpeak = viewModel::speak,
                                                onStopSpeaking = viewModel::stopSpeaking,
                                                onReward = { subjectId, stars, xp, msgAr, msgEn ->
                                                    viewModel.completeActivity(
                                                        subjectId = subjectId,
                                                        stars = stars,
                                                        xp = xp,
                                                        missionCategory = "lesson",
                                                        messageAr = msgAr,
                                                        messageEn = msgEn
                                                    )
                                                }
                                            )
                                        }
                                        WorldDestination.COLORING -> ColoringStudioView(
                                            language = lang,
                                            onFinishPainting = {
                                                viewModel.completeActivity(
                                                    subjectId = "games",
                                                    stars = 8,
                                                    xp = 20,
                                                    missionCategory = "game",
                                                    messageAr = "فنان مبدع! لوحة رائعة!",
                                                    messageEn = "Creative artist! Lovely painting!"
                                                )
                                                closeSubScreens()
                                            },
                                            onBack = closeSubScreens
                                        )
                                        WorldDestination.NASHEEDS -> VoiceNasheedsScreen(
                                            language = lang,
                                            onSpeak = viewModel::speak,
                                            onStopSpeaking = viewModel::stopSpeaking,
                                            onReward = {
                                                viewModel.completeActivity(
                                                    subjectId = "values",
                                                    stars = 8,
                                                    xp = 15,
                                                    missionCategory = "lesson",
                                                    messageAr = "صوت جميل بدون موسيقى!",
                                                    messageEn = "Lovely voice-only chant!"
                                                )
                                            },
                                            onBack = closeSubScreens
                                        )
                                        WorldDestination.STORIES -> SimpleBackWrapper(
                                            title = lang.pick("مكتبة فيديوهات القصص", "Video Story Library"),
                                            onBack = closeSubScreens
                                        ) {
                                            StoriesScreen(
                                                language = lang,
                                                isSpeaking = isSpeaking,
                                                spokenRange = spokenRange,
                                                slowNarration = slowNarration,
                                                geminiTtsState = geminiTtsState,
                                                storyVoicePersona = storyVoicePersona,
                                                aiStories = aiStories,
                                                aiStoryGenState = aiStoryGenState,
                                                childName = uiState.activeChild?.name ?: lang.pick("بطل", "Hero"),
                                                childAge = uiState.activeChild?.age ?: 6,
                                                onSelectVoice = viewModel::selectStoryVoice,
                                                onSpeakStoryExpressive = viewModel::speakStoryExpressive,
                                                onGenerateAiStory = viewModel::generateNewAiStory,
                                                onDeleteAiStory = viewModel::deleteAiStory,
                                                onClearAiStoryError = viewModel::clearAiStoryGenError,
                                                onToggleSlowNarration = viewModel::toggleSlowNarration,
                                                onSpeak = viewModel::speak,
                                                onStopSpeaking = viewModel::stopSpeaking,
                                                onPlaySparkle = viewModel::playSparkle,
                                                onPlayPageTurn = viewModel::playPageTurn,
                                                onStoryFinished = {
                                                    viewModel.completeActivity(
                                                        subjectId = "stories",
                                                        stars = 15,
                                                        xp = 40,
                                                        missionCategory = "story",
                                                        messageAr = "أحسنت يا بطل القصة!",
                                                        messageEn = "Awesome story hero!"
                                                    )
                                                }
                                            )
                                        }
                                        WorldDestination.AI_QUIZ -> SmartQuizHubScreen(
                                            language = lang,
                                            aiQuizState = aiQuizState,
                                            aiReviewState = aiReviewState,
                                            recentMistakes = recentMistakes,
                                            onGenerateAiQuiz = viewModel::generateAiQuiz,
                                            onRequestAiReview = viewModel::requestAiReview,
                                            onResetAiStates = viewModel::resetAiStates,
                                            onSpeak = viewModel::speak,
                                            onSpeakPraise = { viewModel.speakCelebrationPraise(lang.isArabic) },
                                            onRecordMistake = viewModel::recordQuizMistake,
                                            onQuizReward = { stars, xp, msgAr, msgEn ->
                                                viewModel.completeActivity(
                                                    subjectId = "games",
                                                    stars = stars,
                                                    xp = xp,
                                                    missionCategory = "game",
                                                    messageAr = msgAr,
                                                    messageEn = msgEn
                                                )
                                            },
                                            onBack = closeSubScreens
                                        )
                                        WorldDestination.CODING -> TinyCoderGameView(
                                            language = lang,
                                            onSpeak = viewModel::speak,
                                            onWon = {
                                                viewModel.completeActivity(
                                                    subjectId = "science",
                                                    stars = 15,
                                                    xp = 35,
                                                    missionCategory = "game",
                                                    messageAr = "عبقري البرمجة الصغير!",
                                                    messageEn = "Tiny Coder Genius!"
                                                )
                                            },
                                            onBack = closeSubScreens
                                        )
                                        WorldDestination.GAMES -> SimpleBackWrapper(
                                            title = lang.pick("ألعاب الذكاء", "Brain Games"),
                                            onBack = closeSubScreens
                                        ) {
                                            GamesScreen(
                                                language = lang,
                                                aiQuizState = aiQuizState,
                                                aiReviewState = aiReviewState,
                                                recentMistakes = recentMistakes,
                                                onGenerateAiQuiz = viewModel::generateAiQuiz,
                                                onRequestAiReview = viewModel::requestAiReview,
                                                onResetAiStates = viewModel::resetAiStates,
                                                onRecordMistake = viewModel::recordQuizMistake,
                                                onSpeak = viewModel::speak,
                                                onSpeakPraise = { viewModel.speakCelebrationPraise(lang.isArabic) },
                                                onPlayNote = viewModel::playNote,
                                                onGameWon = { _, stars, msgAr, msgEn ->
                                                    viewModel.completeActivity(
                                                        subjectId = "games",
                                                        stars = stars,
                                                        xp = 25,
                                                        missionCategory = "game",
                                                        messageAr = msgAr,
                                                        messageEn = msgEn
                                                    )
                                                }
                                            )
                                        }
                                        WorldDestination.REWARDS -> SimpleBackWrapper(
                                            title = lang.pick("كؤوسي وميدالياتي", "My Trophies & Badges"),
                                            onBack = closeSubScreens
                                        ) {
                                            RewardsScreen(
                                                uiState = uiState,
                                                onStickerTap = { stickerName ->
                                                    viewModel.playSparkle()
                                                    viewModel.speak(stickerName, lang.isArabic)
                                                }
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    TopKidHeader(
                                        activeChild = uiState.activeChild,
                                        language = lang,
                                        soundEnabled = uiState.settings.soundEnabled,
                                        onChildClick = { showChildSwitcher = true },
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onToggleSound = viewModel::toggleSound,
                                        onParentGateClick = { showParentGate = true },
                                        bedtimeMode = bedtimeMode,
                                        onToggleBedtime = viewModel::toggleBedtimeMode
                                    )

                                    when (currentTab) {
                                        AppTab.TODAY -> DailyAdventureHomeScreen(
                                            child = uiState.activeChild,
                                            language = lang,
                                            sessionMinutesElapsed = sessionMinutesElapsed,
                                            recentMistakes = recentMistakes,
                                            dueReviews = dueReviews,
                                            letterSequenceState = letterSequenceState,
                                            onSpeak = viewModel::speak,
                                            onSpeakLetterSequence3x = viewModel::speakLetterSequence3x,
                                            onStopLetterSequence = viewModel::stopLetterSequence,
                                            onSpeakPraise = { viewModel.speakCelebrationPraise(lang.isArabic) },
                                            onRecordMistake = viewModel::recordQuizMistake,
                                            onMarkWordsIntroduced = viewModel::markDailyWordsIntroduced,
                                            onRecordSpacedReview = viewModel::recordSpacedReviewResult,
                                            onPlayQuranAyah = viewModel::playQuranAyah,
                                            onStopSpeaking = viewModel::stopSpeaking,
                                            onPlaySparkle = viewModel::playSparkle,
                                            onCompleteStation = viewModel::completeDailyStation,
                                            onAdvanceToNextDay = viewModel::advanceToNextDay,
                                            onOpenDayOnMap = viewModel::openDayOnMap,
                                            onOpenParentGate = { showParentGate = true },
                                            onOpenQuran = {
                                                viewModel.audioEngine.playPop()
                                                activeWorldDestination = WorldDestination.QURAN
                                            },
                                            onOpenSubject = { subject ->
                                                viewModel.audioEngine.playPop()
                                                activeSubject = subject
                                            }
                                        )
                                        AppTab.WORLD -> ExploreWorldScreen(
                                            language = lang,
                                            trophiesCount = uiState.activeChild?.trophiesEarned ?: 0,
                                            onOpenDestination = { dest ->
                                                viewModel.audioEngine.playPop()
                                                activeWorldDestination = dest
                                            },
                                            onOpenSubject = { subject ->
                                                viewModel.audioEngine.playPop()
                                                activeSubject = subject
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Celebration overlay above everything
                CelebrationOverlay(
                    state = uiState.celebration,
                    language = lang
                )

                if (showParentGate) {
                    ParentalGateDialog(
                        language = lang,
                        onDismiss = { showParentGate = false },
                        onUnlocked = {
                            showParentGate = false
                            showParentDashboard = true
                        }
                    )
                }

                if (showChildSwitcher) {
                    ChildSwitcherSheet(
                        children = uiState.children,
                        activeChildId = uiState.activeChild?.id,
                        language = lang,
                        onSelect = viewModel::selectChild,
                        onOpenParentDashboard = { showParentGate = true },
                        onDismiss = { showChildSwitcher = false }
                    )
                }
            }
        }
    }
}
}

@Composable
private fun SimpleBackWrapper(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    BackHandler { onBack() }
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("world_sub_back_button")) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NoorWarmSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            content()
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.TODAY -> if (selected) Icons.Rounded.WbSunny else Icons.Outlined.WbSunny
    AppTab.WORLD -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
}
