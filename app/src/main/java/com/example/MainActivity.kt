package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.model.AppTab
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.NoorViewModel
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.ChildSwitcherSheet
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.TopKidHeader
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NoorKidsTheme {
                NoorKidsApp()
            }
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
    val lang = uiState.language

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var activeSubject by remember { mutableStateOf<SubjectId?>(null) }
    var showParentGate by remember { mutableStateOf(false) }
    var showParentDashboard by remember { mutableStateOf(false) }
    var showChildSwitcher by remember { mutableStateOf(false) }
    var openQuizHubFromHome by remember { mutableStateOf(false) }

    val layoutDirection = if (lang.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        PlayfulBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp
                val showChrome = !showParentDashboard && activeSubject == null

                Scaffold(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (showChrome && !useNavRail) {
                            NavigationBar(
                                containerColor = NoorWarmSurface.copy(alpha = 0.96f),
                                tonalElevation = 6.dp
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            viewModel.audioEngine.playPop()
                                            if (tab != AppTab.ISLAMIC) viewModel.stopQuran()
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = lang.pick(tab.labelAr, tab.labelEn)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = lang.pick(tab.labelAr, tab.labelEn),
                                                style = MaterialTheme.typography.labelLarge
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
                                containerColor = NoorWarmSurface.copy(alpha = 0.94f)
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            viewModel.audioEngine.playPop()
                                            if (tab != AppTab.ISLAMIC) viewModel.stopQuran()
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = lang.pick(tab.labelAr, tab.labelEn)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = lang.pick(tab.labelAr, tab.labelEn),
                                                style = MaterialTheme.typography.labelLarge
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
                                        onDownloadPack = viewModel::downloadOrUpdatePack,
                                        onDeletePack = viewModel::deleteOfflinePack,
                                        onDeleteAllPacks = viewModel::deleteAllOfflinePacks,
                                        onSyncNow = viewModel::syncNow,
                                        onBack = { showParentDashboard = false }
                                    )
                                }

                                activeSubject != null -> {
                                    SubjectLessonsScreen(
                                        subject = activeSubject!!,
                                        language = lang,
                                        onSpeak = viewModel::speak,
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
                                            activeSubject = null
                                        }
                                    )
                                }

                                else -> {
                                    TopKidHeader(
                                        activeChild = uiState.activeChild,
                                        language = lang,
                                        soundEnabled = uiState.settings.soundEnabled,
                                        onChildClick = { showChildSwitcher = true },
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onToggleSound = viewModel::toggleSound,
                                        onParentGateClick = { showParentGate = true }
                                    )

                                    when (currentTab) {
                                        AppTab.HOME -> HomeScreen(
                                            uiState = uiState,
                                            onSubjectClick = { subject ->
                                                viewModel.audioEngine.playPop()
                                                activeSubject = subject
                                            },
                                            onQuranShortcut = {
                                                viewModel.audioEngine.playPop()
                                                currentTab = AppTab.ISLAMIC
                                            },
                                            onQuizShortcut = {
                                                viewModel.audioEngine.playPop()
                                                openQuizHubFromHome = true
                                                currentTab = AppTab.GAMES
                                            },
                                            onStoriesShortcut = {
                                                viewModel.playPageTurn()
                                                currentTab = AppTab.STORIES
                                            },
                                            onGamesShortcut = {
                                                viewModel.audioEngine.playPop()
                                                currentTab = AppTab.GAMES
                                            },
                                            onMascotTap = {
                                                viewModel.playSparkle()
                                                viewModel.speak(
                                                    lang.pick(
                                                        "أهلاً يا بطل! بسم الله هيا نكتشف ونتعلم معاً اليوم",
                                                        "Hi superstar! Let's explore and learn together!"
                                                    ),
                                                    lang.isArabic
                                                )
                                            },
                                            onClaimMission = viewModel::claimMission
                                        )
                                        AppTab.ISLAMIC -> IslamicHubScreen(
                                            language = lang,
                                            playback = quranPlayback,
                                            memorizedAyahKeys = memorizedAyahKeys,
                                            completedDhikrIds = completedDhikrIds,
                                            onPlayAyah = viewModel::playQuranAyah,
                                            onStopQuran = viewModel::stopQuran,
                                            onSetRepeat = viewModel::setQuranRepeat,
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
                                        AppTab.STORIES -> StoriesScreen(
                                            language = lang,
                                            isSpeaking = isSpeaking,
                                            spokenRange = spokenRange,
                                            slowNarration = slowNarration,
                                            onToggleSlowNarration = viewModel::toggleSlowNarration,
                                            onSpeak = viewModel::speak,
                                            onStopSpeaking = viewModel::stopSpeaking,
                                            onPlaySparkle = viewModel::playSparkle,
                                            onPlayPageTurn = viewModel::playPageTurn,
                                            onStoryFinished = {
                                                viewModel.completeActivity(
                                                    subjectId = "stories",
                                                    stars = 10,
                                                    xp = 30,
                                                    missionCategory = "story",
                                                    messageAr = "أحسنت يا قارئ القصص!",
                                                    messageEn = "Awesome story reader!"
                                                )
                                            }
                                        )
                                        AppTab.GAMES -> GamesScreen(
                                            language = lang,
                                            aiQuizState = aiQuizState,
                                            aiReviewState = aiReviewState,
                                            onGenerateAiQuiz = viewModel::generateAiQuiz,
                                            onRequestAiReview = viewModel::requestAiReview,
                                            onResetAiStates = viewModel::resetAiStates,
                                            onRecordMistake = viewModel::recordQuizMistake,
                                            onSpeak = viewModel::speak,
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
                                            },
                                            initialOpenQuizHub = openQuizHubFromHome,
                                            onQuizHubOpened = { openQuizHubFromHome = false }
                                        )
                                        AppTab.REWARDS -> RewardsScreen(
                                            uiState = uiState,
                                            onStickerTap = { stickerName ->
                                                viewModel.playSparkle()
                                                viewModel.speak(stickerName, lang.isArabic)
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

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.ISLAMIC -> if (selected) Icons.Rounded.Mosque else Icons.Outlined.Mosque
    AppTab.STORIES -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    AppTab.GAMES -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
    AppTab.REWARDS -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
}
