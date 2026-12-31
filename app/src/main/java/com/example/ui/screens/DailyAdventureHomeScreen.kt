package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.LetterSequenceUiState
import com.example.data.Curriculum90Days
import com.example.data.DailyFinaleKind
import com.example.data.DailyWordItem
import com.example.data.QuranSurah
import com.example.data.local.ChildProfileEntity
import com.example.data.local.QuizMistakeEntity
import com.example.data.local.SpacedReviewItemEntity
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DailyAdventureHomeScreen(
    child: ChildProfileEntity?,
    language: AppLanguage,
    sessionMinutesElapsed: Int,
    recentMistakes: List<QuizMistakeEntity> = emptyList(),
    dueReviews: List<SpacedReviewItemEntity> = emptyList(),
    letterSequenceState: LetterSequenceUiState = LetterSequenceUiState(),
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onStopLetterSequence: () -> Unit = {},
    onSpeakPraise: () -> Unit = {},
    onRecordMistake: (String, String) -> Unit = { _, _ -> },
    onMarkWordsIntroduced: (Int, List<DailyWordItem>) -> Unit = { _, _ -> },
    onRecordSpacedReview: (String, String, String, String, Int, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onPlayQuranAyah: (QuranSurah, Int) -> Unit = { _, _ -> },
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onCompleteStation: (stationIndex: Int) -> Unit,
    onAdvanceToNextDay: () -> Unit,
    onOpenDayOnMap: (Int) -> Unit,
    onOpenParentGate: () -> Unit,
    onOpenQuran: () -> Unit = {},
    onOpenSubject: (com.example.model.SubjectId) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeDay = (child?.currentDay ?: 1).coerceIn(1, Curriculum90Days.TOTAL_DAYS)
    val childAge = child?.age ?: 6
    val highestDayCompleted = (child?.highestDayCompleted ?: 0).coerceIn(0, Curriculum90Days.TOTAL_DAYS)
    val plan = remember(activeDay, childAge) { Curriculum90Days.planForDay(activeDay, childAge) }
    var activeStation by remember(activeDay, childAge) { mutableStateOf<Int?>(null) }
    var showJourneyMap by remember { mutableStateOf(false) }
    var showNextDayReviewDialog by remember(activeDay) { mutableStateOf(false) }

    val screenTimeLimit = child?.screenTimeLimitMin ?: 0
    val isTimeUp = screenTimeLimit > 0 && sessionMinutesElapsed >= screenTimeLimit

    if (activeStation != null) {
        DailyStationRunner(
            stationIndex = activeStation!!,
            plan = plan,
            language = language,
            dueReviews = dueReviews,
            letterSequenceState = letterSequenceState,
            onSpeak = onSpeak,
            onSpeakLetterSequence3x = onSpeakLetterSequence3x,
            onStopLetterSequence = onStopLetterSequence,
            onSpeakPraise = onSpeakPraise,
            onRecordMistake = onRecordMistake,
            onMarkWordsIntroduced = onMarkWordsIntroduced,
            onRecordSpacedReview = onRecordSpacedReview,
            onPlayQuranAyah = onPlayQuranAyah,
            onStopSpeaking = onStopSpeaking,
            onPlaySparkle = onPlaySparkle,
            onStationCompleted = { idx ->
                onStopSpeaking()
                onStopLetterSequence()
                onCompleteStation(idx)
                activeStation = null
            },
            onExit = {
                onStopSpeaking()
                onStopLetterSequence()
                activeStation = null
            },
            modifier = modifier
        )
        return
    }

    if (showJourneyMap) {
        JourneyMap90Dialog(
            activeDay = activeDay,
            childAge = childAge,
            highestDayCompleted = highestDayCompleted,
            language = language,
            onSelectDay = { day ->
                onPlaySparkle()
                showJourneyMap = false
                onOpenDayOnMap(day)
            },
            onDismiss = { showJourneyMap = false }
        )
    }

    if (showNextDayReviewDialog) {
        NextDayReviewGateDialog(
            activeDay = activeDay,
            childAge = childAge,
            recentMistakes = recentMistakes,
            dueReviews = dueReviews,
            language = language,
            onSpeak = onSpeak,
            onSpeakPraise = onSpeakPraise,
            onPlaySparkle = onPlaySparkle,
            onRecordSpacedReview = onRecordSpacedReview,
            onPassed = {
                showNextDayReviewDialog = false
                onAdvanceToNextDay()
            },
            onDismiss = { showNextDayReviewDialog = false }
        )
    }

    val completedCount = child?.completedStationCount ?: 0
    val isDayDone = child?.isDayComplete == true
    val isDay90Graduated = isDayDone && activeDay >= Curriculum90Days.TOTAL_DAYS

    val dueCountLabel = dueReviews.size.coerceAtLeast(plan.reviewPreviewWords.size)
    val stationMeta = listOf(
        if (plan.isVideoDay) {
            Triple(
                language.pick("شاهد وتأمل: قصة فيديو اليوم", "Watch & Contemplate: Video Story"),
                language.pick(plan.miniLesson.titleAr, plan.miniLesson.titleEn),
                Icons.Rounded.SmartDisplay
            )
        } else {
            Triple(
                language.pick(plan.miniLesson.badgeAr, plan.miniLesson.badgeEn),
                language.pick(plan.miniLesson.titleAr, plan.miniLesson.titleEn),
                Icons.Rounded.AutoStories
            )
        },
        Triple(
            language.pick("كلمات اليوم + مراجعة ٣/٧/٢١", "Today's Words + Spaced Review"),
            if (dueCountLabel > 0) {
                language.pick(
                    "كلمتان جديدتان + \u200E$dueCountLabel\u200E بطاقة مراجعة ذكية",
                    "2 brand-new words + $dueCountLabel smart review(s)"
                )
            } else {
                language.pick("كلمتان جديدتان بالصور الحقيقية والنطق ٣×", "2 new real-photo words + 3x phonics")
            },
            Icons.Rounded.ImageSearch
        ),
        Triple(
            language.pick("الموقف الحياتي الفريد (${plan.dayNumber}/90)", "Unique Life Dilemma (${plan.dayNumber}/90)"),
            language.pick("فكّر واختر التصرف الحكيم المناسب لعمرك", "Think and pick the wise choice for your age"),
            Icons.Rounded.Handshake
        ),
        Triple(
            language.pick(plan.logicChallenge.badgeAr, plan.logicChallenge.badgeEn),
            language.pick("تحدّي ذكاء فريد لعمرك ($childAge سنوات)", "Unique age-$childAge logic & math puzzle"),
            Icons.Rounded.Psychology
        ),
        Triple(
            language.pick(plan.finaleKind.titleAr, plan.finaleKind.titleEn),
            language.pick(plan.finaleKind.subtitleAr, plan.finaleKind.subtitleEn),
            when (plan.finaleKind) {
                DailyFinaleKind.COLORING -> Icons.Rounded.Palette
                DailyFinaleKind.NASHEED -> Icons.Rounded.RecordVoiceOver
                DailyFinaleKind.LETTER_SNAKE -> Icons.Rounded.AltRoute
                DailyFinaleKind.TINY_CODER -> Icons.Rounded.Code
                DailyFinaleKind.PHOTO_MEMORY -> Icons.Rounded.GridView
            }
        )
    )

    val stationColors = listOf(NoorLavender, NoorCoral, NoorTeal, NoorOcean, NoorMeadow)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calm Screen-Time Reminder if Parent limit reached
            if (isTimeUp) {
                item {
                    BouncyCard(
                        containerColor = NoorSoftPeach,
                        lipColor = NoorCoral.copy(alpha = 0.5f),
                        cornerRadius = 24.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(NoorCoral.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Bedtime,
                                    contentDescription = null,
                                    tint = NoorCoralDark,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = language.pick("وقت الاستراحة يا بطل!", "Time for a Little Break!"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NoorCoralDark,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(
                                        "وصلت لوقت الشاشة اليومي ($screenTimeLimit دقيقة).",
                                        "You reached today's $screenTimeLimit-min screen time."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NoorInk
                                )
                            }
                            TextButton(
                                onClick = onOpenParentGate,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(language.pick("الأهل", "Parent"), color = NoorCoralDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 90-Day Hero Banner with Month Badge, Daily Goal, & Interactive Journey Map Button
            item {
                val childName = child?.name ?: language.pick("بطل", "Hero")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(plan.month.accent, plan.month.accent.copy(alpha = 0.78f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NoorMascot(size = 70.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = Color.White.copy(alpha = 0.24f), shape = CircleShape) {
                                        Text(
                                            text = language.pick(
                                                "اليوم $activeDay / ${Curriculum90Days.TOTAL_DAYS}",
                                                "Day $activeDay / ${Curriculum90Days.TOTAL_DAYS}"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(color = NoorGold.copy(alpha = 0.94f), shape = CircleShape) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.EmojiEvents,
                                                contentDescription = language.pick("كؤوس", "Trophies"),
                                                tint = Color(0xFF7C2D12),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "${child?.trophiesEarned ?: 0}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color(0xFF7C2D12),
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = language.pick("أهلاً يا $childName!", "Hi $childName!"),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(
                                        "${plan.ageTier.titleAr} • عمر $childAge سنوات",
                                        "${plan.ageTier.titleEn} • Age $childAge"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NoorGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(plan.month.titleAr, plan.month.titleEn),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Today's Specific Learning Goal Pill
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = NoorGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = language.pick(plan.goalAr, plan.goalEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // 5-Step Progress Bar + 90-Day Map Trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(5) { stepIdx ->
                                val done = child?.isStationDone(stepIdx) == true
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(11.dp)
                                        .clip(CircleShape)
                                        .background(if (done) NoorGold else Color.White.copy(alpha = 0.30f))
                                )
                            }
                            Text(
                                text = "\u200E$completedCount/5\u200E",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Surface(
                            onClick = {
                                onPlaySparkle()
                                showJourneyMap = true
                            },
                            color = Color.White.copy(alpha = 0.94f),
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_90_day_map_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Map,
                                    contentDescription = language.pick("خريطة الرحلة", "Journey Map"),
                                    tint = plan.month.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = language.pick(
                                        "خريطة الـ ٩٠ يوماً (أنهيت $highestDayCompleted)",
                                        "90-Day Journey Map ($highestDayCompleted done)"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = plan.month.accent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Prominent Quick-Access Cards: Quran (Al-Husary), Numbers (1-20), Arabic Letters (28)
            item {
                QuickLearningCardsRow(
                    language = language,
                    onOpenQuran = onOpenQuran,
                    onOpenSubject = onOpenSubject,
                    tagPrefix = "home_quick"
                )
            }

            // Golden Day Trophy Celebration Card (or Day-90 Graduation Trophy!)
            if (isDayDone) {
                item {
                    BouncyCard(
                        containerColor = NoorSoftLemon,
                        lipColor = NoorGoldDark.copy(alpha = 0.55f),
                        cornerRadius = 30.dp,
                        lipHeight = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("day_complete_trophy_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .clip(CircleShape)
                                    .background(NoorGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDay90Graduated) Icons.Rounded.WorkspacePremium else Icons.Rounded.EmojiEvents,
                                    contentDescription = language.pick("كأس اليوم الذهبي", "Golden Day Trophy"),
                                    tint = Color(0xFF7C2D12),
                                    modifier = Modifier.size(52.dp)
                                )
                            }
                            Text(
                                text = if (isDay90Graduated) {
                                    language.pick(
                                        "مبروك التخرج يا بطل! أنهيت الـ ٩٠ يوماً!",
                                        "Graduation Champion! All 90 Days Complete!"
                                    )
                                } else {
                                    language.pick(
                                        "ما شاء الله! أنهيت رحلة اليوم $activeDay!",
                                        "MashaAllah! Day $activeDay Complete!"
                                    )
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF7C2D12),
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = NoorTeal,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isDay90Graduated) {
                                                language.pick("وسام البطولة الكبرى:", "Master Achievement:")
                                            } else {
                                                language.pick("مفاجأة اليوم القادم:", "Coming Up Tomorrow:")
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NoorTealDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = language.pick(plan.tomorrowAr, plan.tomorrowEn),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = NoorInk
                                        )
                                    }
                                }
                            }
                            if (!isDay90Graduated) {
                                ChunkyButton(
                                    text = language.pick(
                                        "مراجعة سريعة وبدء اليوم ${activeDay + 1}!",
                                        "Quick Review & Start Day ${activeDay + 1}!"
                                    ),
                                    onClick = {
                                        onPlaySparkle()
                                        showNextDayReviewDialog = true
                                    },
                                    containerColor = NoorMeadow,
                                    lipColor = NoorMeadowDark,
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 60.dp)
                                        .testTag("start_next_day_button")
                                )
                            } else {
                                ChunkyButton(
                                    text = language.pick("استعراض خريطة الـ ٩٠ يوماً", "View 90-Day Map"),
                                    onClick = { showJourneyMap = true },
                                    containerColor = NoorTeal,
                                    lipColor = NoorTealDark,
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Map, contentDescription = null, tint = Color.White)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Friendly single-instruction heading
            item {
                Text(
                    text = if (isDayDone) {
                        language.pick("يمكنك إعادة أي محطة متى أحببت:", "Replay any station anytime:")
                    } else {
                        language.pick("أكمل المحطات الخمس بالترتيب لتربح الكأس!", "Master all 5 steps in order to win today's trophy!")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInkMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // 5 Giant Sequential Mastery-Gated Station Cards
            items(5) { idx ->
                val isDone = child?.isStationDone(idx) == true
                val isUnlocked = idx == 0 || (child?.isStationDone(idx - 1) == true)
                val isCurrent = isUnlocked && !isDone
                val (title, subtitle, icon) = stationMeta[idx]
                val accent = stationColors[idx]

                StationPathNode(
                    stepNumber = idx + 1,
                    title = title,
                    subtitle = subtitle,
                    icon = icon,
                    accent = accent,
                    isDone = isDone,
                    isUnlocked = isUnlocked,
                    isCurrent = isCurrent,
                    showConnector = idx < 4,
                    onClick = {
                        if (isUnlocked) {
                            onPlaySparkle()
                            activeStation = idx
                        } else {
                            onSpeak(
                                language.pick(
                                    "أكمل المحطة السابقة أولاً يا بطل!",
                                    "Finish the previous step first, superstar!"
                                ),
                                language.isArabic
                            )
                        }
                    },
                    language = language
                )
            }

            // Gentle Tomorrow Teaser at bottom when day is still in progress
            if (!isDayDone) {
                item {
                    Surface(
                        color = NoorWarmSurface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NoorOutline, RoundedCornerShape(22.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(26.dp))
                            Text(
                                text = language.pick(
                                    "غداً: ${plan.tomorrowAr}",
                                    "Next: ${plan.tomorrowEn}"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted
                            )
                        }
                    }
                }
            }
        }

        if (isDayDone) {
            ConfettiLayer(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun StationPathNode(
    stepNumber: Int,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isDone: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    showConnector: Boolean,
    onClick: () -> Unit,
    language: AppLanguage
) {
    val pulseScale by rememberInfiniteTransition(label = "station_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )

    val cardBg by animateColorAsState(
        when {
            isDone -> NoorSoftMint
            isCurrent -> NoorWarmSurface
            else -> Color(0xFFEDE7E1)
        },
        label = "station_bg"
    )

    val lipCol = when {
        isDone -> NoorMeadow.copy(alpha = 0.55f)
        isCurrent -> accent.copy(alpha = 0.72f)
        else -> Color(0xFFC9BFB5)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BouncyCard(
            containerColor = cardBg,
            lipColor = lipCol,
            cornerRadius = 28.dp,
            lipHeight = if (isCurrent) 6.dp else 4.dp,
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (isCurrent) {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                }
                .then(
                    if (isCurrent) Modifier.border(3.dp, accent, RoundedCornerShape(28.dp))
                    else Modifier
                )
                .testTag("daily_station_$stepNumber")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDone -> NoorMeadow
                                isUnlocked -> accent
                                else -> Color(0xFFB5A99C)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isDone -> Icons.Rounded.Check
                            isUnlocked -> icon
                            else -> Icons.Rounded.Lock
                        },
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.pick("المحطة $stepNumber من 5", "Step $stepNumber of 5"),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            isDone -> NoorMeadowDark
                            isUnlocked -> accent
                            else -> NoorInkMuted
                        },
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isUnlocked) NoorInk else NoorInkMuted,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isUnlocked) subtitle else language.pick("أكمل المحطة السابقة أولاً", "Finish previous step first"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                }

                if (isCurrent) {
                    Surface(color = accent, shape = CircleShape) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = language.pick("ابدأ", "Go"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else if (isDone) {
                    Icon(
                        Icons.Rounded.Verified,
                        contentDescription = language.pick("مكتمل", "Completed"),
                        tint = NoorMeadowDark,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        if (showConnector) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(if (isDone) NoorMeadow else NoorOutline)
            )
        }
    }
}

private data class ReviewPromptItem(
    val word: DailyWordItem,
    val decoy: DailyWordItem,
    val fromMistakeHintAr: String? = null,
    val srsItemKey: String? = null
)

@Composable
private fun NextDayReviewGateDialog(
    activeDay: Int,
    childAge: Int,
    recentMistakes: List<QuizMistakeEntity>,
    dueReviews: List<SpacedReviewItemEntity>,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onPlaySparkle: () -> Unit,
    onRecordSpacedReview: (String, String, String, String, Int, Boolean) -> Unit,
    onPassed: () -> Unit,
    onDismiss: () -> Unit
) {
    val reviewItems = remember(activeDay, childAge, recentMistakes, dueReviews) {
        val todayPlan = Curriculum90Days.planForDay(activeDay, childAge)
        val prevPlan = Curriculum90Days.planForDay((activeDay - 1).coerceAtLeast(1), childAge)
        val srsPreview = todayPlan.reviewPreviewWords.map { it.second }
        val allRecentWords = (todayPlan.newWords + srsPreview + prevPlan.newWords).distinctBy { it.wordAr }

        val fromDue = dueReviews.take(2).map { entity ->
            val w = DailyWordItem(entity.artCode, entity.wordAr, entity.wordEn, entity.wordAr, entity.wordEn)
            val decoy = allRecentWords.firstOrNull { it.wordAr != w.wordAr } ?: todayPlan.newWords.first()
            val hint = if (entity.lapses > 0) "نُراجع كلمة أخطأت فيها سابقاً!" else "مراجعة مجدولة (+٣/٧/٢١ يوماً)"
            ReviewPromptItem(w, decoy, hint, srsItemKey = entity.itemKey)
        }

        val mistakeWords = recentMistakes.mapNotNull { m ->
            allRecentWords.find { w ->
                m.promptSummary.contains(w.wordAr) || m.promptSummary.contains(w.wordEn, ignoreCase = true)
            }?.let { it to m.promptSummary }
        }

        val combined = buildList {
            fromDue.forEach { add(it) }
            mistakeWords.forEach { (word, topic) ->
                if (size < 3 && none { it.word.wordAr == word.wordAr }) {
                    val decoy = allRecentWords.firstOrNull { it.wordAr != word.wordAr } ?: todayPlan.newWords.first()
                    add(ReviewPromptItem(word, decoy, topic))
                }
            }
            allRecentWords.forEach { word ->
                if (size < 3 && none { it.word.wordAr == word.wordAr }) {
                    val decoy = allRecentWords.firstOrNull { it.wordAr != word.wordAr } ?: word
                    add(ReviewPromptItem(word, decoy, null))
                }
            }
        }
        combined.take(3)
    }

    var currentIdx by remember { mutableIntStateOf(0) }
    var wrongHint by remember(currentIdx) { mutableStateOf("") }
    val item = reviewItems[currentIdx.coerceIn(0, reviewItems.lastIndex)]
    val options = remember(currentIdx, item, language) {
        val targetFirst = ((activeDay + currentIdx) % 2 == 0)
        val targetPair = item.word to true
        val decoyPair = item.decoy to false
        if (item.word.wordAr == item.decoy.wordAr) {
            listOf(targetPair)
        } else if (targetFirst) {
            listOf(targetPair, decoyPair)
        } else {
            listOf(decoyPair, targetPair)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = NoorCreamBg,
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 560.dp)
                .testTag("next_day_review_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(color = NoorSoftLavender, shape = CircleShape) {
                        Text(
                            text = language.pick(
                                "مراجعة سريعة (\u200E${currentIdx + 1}/${reviewItems.size}\u200E)",
                                "Quick Review (\u200E${currentIdx + 1}/${reviewItems.size}\u200E)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = NoorLavenderDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = language.pick("إغلاق", "Close"), tint = NoorInkMuted)
                    }
                }

                if (item.fromMistakeHintAr != null) {
                    Surface(color = NoorSoftPeach, shape = CircleShape) {
                        Text(
                            text = language.pick("نُراجع نقطة مجدولة أو أخطأنا فيها سابقاً!", "Reviewing a scheduled or tricky item!"),
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorCoralDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = language.pick(
                        "قبل بدء اليوم ${activeDay + 1}: ما هذه الصورة الجديدة؟",
                        "Before Day ${activeDay + 1}: What is this alternate photo?"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                RealWordPhoto(
                    keyOrCode = item.word.wordAr,
                    contentDescription = language.pick(item.word.wordAr, item.word.wordEn),
                    fallbackCode = item.word.artCode,
                    useAlternate = true,
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEachIndexed { idx, (optWord, isCorrect) ->
                        ChunkyButton(
                            text = language.pick(optWord.wordAr, optWord.wordEn),
                            onClick = {
                                if (isCorrect) {
                                    wrongHint = ""
                                    item.srsItemKey?.let { key ->
                                        onRecordSpacedReview(key, item.word.wordAr, item.word.wordEn, item.word.artCode, activeDay, true)
                                    }
                                    onPlaySparkle()
                                    if (currentIdx < reviewItems.lastIndex) {
                                        currentIdx++
                                        onSpeak(language.pick("أحسنت يا بطل!", "Great job!"), language.isArabic)
                                    } else {
                                        onSpeakPraise()
                                        onPassed()
                                    }
                                } else {
                                    item.srsItemKey?.let { key ->
                                        onRecordSpacedReview(key, item.word.wordAr, item.word.wordEn, item.word.artCode, activeDay, false)
                                    }
                                    wrongHint = language.pick("ركّز في الصورة الجديدة وحاول ثانية!", "Look closely and try again!")
                                    onSpeak(wrongHint, language.isArabic)
                                }
                            },
                            containerColor = if (idx == 0) NoorTeal else NoorCoral,
                            lipColor = if (idx == 0) NoorTealDark else NoorCoralDark,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("review_gate_option_$idx")
                        )
                    }
                }

                if (wrongHint.isNotBlank()) {
                    Text(
                        text = wrongHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = NoorCoralDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

