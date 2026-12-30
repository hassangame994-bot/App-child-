package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.LetterSequenceUiState
import com.example.data.*
import com.example.data.local.SpacedReviewItemEntity
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
internal fun JourneyMap90Dialog(
    activeDay: Int,
    childAge: Int,
    highestDayCompleted: Int,
    language: AppLanguage,
    onSelectDay: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val tier = remember(childAge) { AgeTier.forAge(childAge) }
    var selectedMonth by remember { mutableStateOf(Curriculum90Days.monthForDay(activeDay)) }
    val pulse by rememberInfiniteTransition(label = "map_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = NoorCreamBg,
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .widthIn(max = 640.dp)
                .testTag("journey_map_90_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.pick("خريطة رحلة الـ ٩٠ يوماً", "90-Day Learning Map"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NoorInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(
                                "${tier.titleAr} • عمر $childAge سنوات • أنهيت $highestDayCompleted/90",
                                "${tier.titleEn} • Age $childAge • $highestDayCompleted/90 done"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = tier.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_journey_map_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NoorWarmSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = language.pick("إغلاق", "Close"), tint = NoorInk)
                        }
                    }
                }

                // 3 Month Selector Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurriculumMonth.entries.forEach { month ->
                        val selected = selectedMonth == month
                        Surface(
                            onClick = { selectedMonth = month },
                            color = if (selected) month.accent else NoorWarmSurface,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .border(
                                    width = if (selected) 0.dp else 1.dp,
                                    color = if (selected) Color.Transparent else NoorOutline,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .testTag("map_month_${month.number}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = language.pick("الشهر ${month.number}", "Month ${month.number}"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else NoorInk,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "\u200E${month.range.first}–${month.range.last}\u200E",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White.copy(alpha = 0.9f) else NoorInkMuted
                                )
                            }
                        }
                    }
                }

                // Selected Month Subtitle Banner + Zero-Repeat Type Legend
                Surface(
                    color = selectedMonth.accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = language.pick(selectedMonth.titleAr, selectedMonth.titleEn),
                            style = MaterialTheme.typography.titleMedium,
                            color = selectedMonth.accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(selectedMonth.subtitleAr, selectedMonth.subtitleEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = NoorInk
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MapLegendChip(
                                icon = Icons.Rounded.SmartDisplay,
                                label = language.pick("فيديو (٤٢)", "Video (42)"),
                                tint = NoorCoralDark
                            )
                            MapLegendChip(
                                icon = Icons.Rounded.AutoStories,
                                label = language.pick("مشهد (٤٨)", "Scene (48)"),
                                tint = NoorTealDark
                            )
                            MapLegendChip(
                                icon = Icons.Rounded.WorkspacePremium,
                                label = language.pick("مراجعة/وسام", "Milestone"),
                                tint = NoorGoldDark
                            )
                        }
                    }
                }

                val monthDays = remember(selectedMonth) { selectedMonth.range.toList() }
                val unlockedMax = (highestDayCompleted + 1).coerceAtMost(Curriculum90Days.TOTAL_DAYS)
                val milestoneDays = remember { setOf(3, 7, 21, 30, 60, 88, 89, 90) }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(monthDays) { day ->
                        val isDone = day <= highestDayCompleted
                        val isCurrent = day == activeDay
                        val isUnlocked = day <= unlockedMax
                        val isVideo = remember(day) { Curriculum90Days.isVideoDay(day) }
                        val isMilestone = day in milestoneDays

                        val bg = when {
                            isDone -> NoorSoftLemon
                            isCurrent -> selectedMonth.accent
                            isUnlocked -> NoorWarmSurface
                            else -> Color(0xFFE7E0D9)
                        }
                        val borderCol = when {
                            isCurrent -> NoorGold
                            isMilestone && isUnlocked -> NoorGoldDark
                            isDone -> NoorGoldDark.copy(alpha = 0.55f)
                            isUnlocked -> selectedMonth.accent.copy(alpha = 0.45f)
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    if (isCurrent) {
                                        scaleX = pulse
                                        scaleY = pulse
                                    }
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg)
                                .border(if (isCurrent) 3.dp else 1.5.dp, borderCol, RoundedCornerShape(18.dp))
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = isUnlocked) { onSelectDay(day) }
                                .testTag("map_day_$day"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    isMilestone -> Icons.Rounded.WorkspacePremium
                                    isVideo -> Icons.Rounded.SmartDisplay
                                    else -> Icons.Rounded.AutoStories
                                },
                                contentDescription = null,
                                tint = when {
                                    isCurrent -> Color.White.copy(alpha = 0.8f)
                                    isMilestone -> NoorGoldDark
                                    isVideo -> NoorCoral.copy(alpha = 0.72f)
                                    else -> NoorTeal.copy(alpha = 0.72f)
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(12.dp)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = when {
                                        isDone -> Icons.Rounded.Star
                                        isCurrent -> Icons.Rounded.PlayArrow
                                        isUnlocked -> Icons.Rounded.RadioButtonUnchecked
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = language.pick("اليوم $day", "Day $day"),
                                    tint = when {
                                        isDone -> NoorGoldDark
                                        isCurrent -> Color.White
                                        isUnlocked -> selectedMonth.accent
                                        else -> Color(0xFF9C8F82)
                                    },
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "$day",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = when {
                                        isCurrent -> Color.White
                                        isDone -> Color(0xFF7C2D12)
                                        isUnlocked -> NoorInk
                                        else -> Color(0xFF8C7E71)
                                    },
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = NoorInk, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun DailyStationRunner(
    stationIndex: Int,
    plan: DayPlan90,
    language: AppLanguage,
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
    onStationCompleted: (Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopLetterSequence()
        onExit()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    onStopLetterSequence()
                    onExit()
                },
                modifier = Modifier.testTag("station_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NoorWarmSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = language.pick("رجوع", "Back"), tint = NoorInk)
                }
            }
            Surface(color = NoorSoftLemon, shape = CircleShape) {
                Text(
                    text = language.pick(
                        "اليوم ${plan.dayNumber} • المحطة ${stationIndex + 1} من 5",
                        "Day ${plan.dayNumber} • Step ${stationIndex + 1} of 5"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.size(48.dp))
        }

        when (stationIndex) {
            // Step 1: Watch Video Story (42) OR Unique Interactive Scene (48) + Age Quiz
            0 -> WatchAndContemplateStationBody(
                plan = plan,
                language = language,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onRecordMistake = onRecordMistake,
                onPlayQuranAyah = onPlayQuranAyah,
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(0) }

            // Step 2: Today's 2 New Words + Scheduled +3 / +7 / +21 Spaced Review + Word Video + 4-Step Quiz
            1 -> WordsAndSrsStationBody(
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
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(1) }

            // Step 3: Unique Real-Life Dilemma (90 Situations) + Milestone Transfer Check
            2 -> LifeSituationStationBody(
                plan = plan,
                language = language,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onRecordMistake = onRecordMistake,
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(2) }

            // Step 4: Age-Scaled Non-Repeating Logic & Math Challenge
            3 -> LogicAndMathStationBody(
                plan = plan,
                language = language,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onRecordMistake = onRecordMistake,
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(3) }

            // Step 5: Planned 5-Day Finale Rotation (Coloring, Nasheed, Snake, Coder, Photo Memory)
            else -> CreativeFinaleStationBody(
                plan = plan,
                language = language,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onStopSpeaking = onStopSpeaking,
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(4) }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * Station 1 (index 0): Watch Today's Unique Video Story (42 days) OR Interactive Scene (48 days) + Age Quiz.
 */
@Composable
private fun WatchAndContemplateStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onPlayQuranAyah: (QuranSurah, Int) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val video = plan.primaryVideoStory
    val scene = plan.interactiveScene
    val questions = remember(plan.dayNumber, plan.childAge) {
        when {
            video != null -> video.quizzesForAge(plan.childAge)
            scene != null -> scene.quizzesForAge(plan.childAge)
            else -> emptyList()
        }
    }
    var interacted by remember(plan.dayNumber) { mutableStateOf(false) }
    var solvedIndices by remember(plan.dayNumber) { mutableStateOf(setOf<Int>()) }
    val allSolved = solvedIndices.size >= questions.size

    Surface(color = plan.ageTier.accent.copy(alpha = 0.14f), shape = CircleShape) {
        Text(
            text = if (video != null) {
                language.pick(
                    "قصة فيديو فريدة • ${plan.ageTier.titleAr}",
                    "Unique Video Story • ${plan.ageTier.titleEn}"
                )
            } else {
                language.pick(
                    "${scene?.badgeAr ?: ""} • ${plan.ageTier.titleAr}",
                    "${scene?.badgeEn ?: ""} • ${plan.ageTier.titleEn}"
                )
            },
            style = MaterialTheme.typography.labelLarge,
            color = plan.ageTier.accent,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }

    if (video != null) {
        VideoStoryTheaterBox(
            story = video,
            language = language,
            onVideoInteracted = { interacted = true },
            onSpeak = onSpeak
        )
    } else if (scene != null) {
        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = scene.accent.copy(alpha = 0.50f),
            cornerRadius = 28.dp,
            lipHeight = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                ) {
                    MultiSceneStoryStage(
                        storyId = scene.id,
                        pageIndex = plan.dayNumber % 6,
                        explicitSceneKey = scene.sceneKey,
                        isNarrating = interacted,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = scene.accent,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = language.pick("مشهد فريد ${plan.dayNumber}/90", "Unique Scene ${plan.dayNumber}/90"),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = language.pick(scene.titleAr, scene.titleEn),
                        style = MaterialTheme.typography.headlineSmall,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = language.pick(scene.bodyAr, scene.bodyEn),
                        style = MaterialTheme.typography.bodyLarge,
                        color = NoorInk,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp
                    )
                    val citation = language.pick(scene.citationAr, scene.citationEn)
                    if (citation.isNotBlank()) {
                        Surface(color = NoorSoftMint, shape = CircleShape) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = NoorMeadowDark, modifier = Modifier.size(16.dp))
                                Text(
                                    text = citation,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NoorMeadowDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    val matchingSurah = remember(scene.surahNumber) {
                        scene.surahNumber?.let { num -> IslamicContent.surahs.find { it.number == num } }
                    }
                    if (matchingSurah != null && scene.ayahNumber != null) {
                        ChunkyButton(
                            text = language.pick("استمع للآية بصوت الشيخ المنشاوي المعلم", "Listen to Sheikh Al-Minshawi"),
                            onClick = {
                                interacted = true
                                onPlaySparkle()
                                val ayahIdx = (scene.ayahNumber - 1).coerceIn(0, matchingSurah.ayat.lastIndex)
                                onPlayQuranAyah(matchingSurah, ayahIdx)
                            },
                            containerColor = NoorTeal,
                            lipColor = NoorTealDark,
                            leadingIcon = { Icon(Icons.Rounded.Mosque, contentDescription = null, tint = Color.White) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("station_minshawi_ayah_button")
                        )
                    }

                    ChunkyButton(
                        text = if (interacted) language.pick("استمع للشرح مرة أخرى", "Listen Again") else language.pick("استمع للتأمل والدرس أولاً", "Listen to Story First"),
                        onClick = {
                            interacted = true
                            onPlaySparkle()
                            onSpeak(
                                language.pick("${scene.titleAr}. ${scene.bodyAr}", "${scene.titleEn}. ${scene.bodyEn}"),
                                language.isArabic
                            )
                        },
                        containerColor = scene.accent,
                        lipColor = scene.accent.copy(alpha = 0.72f),
                        leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("station_lesson_listen_button")
                    )
                }
            }
        }
    }

    Text(
        text = language.pick(
            "أسئلة الفهم لعمر ${plan.childAge} سنوات (\u200E${solvedIndices.size}/${questions.size}\u200E)",
            "Age ${plan.childAge} Comprehension (\u200E${solvedIndices.size}/${questions.size}\u200E)"
        ),
        style = MaterialTheme.typography.titleMedium,
        color = NoorInk,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )

    questions.forEachIndexed { qIdx, q ->
        val qSolved = qIdx in solvedIndices
        BouncyCard(
            containerColor = if (qSolved) NoorSoftMint else NoorWarmSurface,
            lipColor = if (qSolved) NoorMeadow.copy(alpha = 0.55f) else NoorOutline,
            cornerRadius = 22.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${qIdx + 1}) ${language.pick(q.questionAr, q.questionEn)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold
                )
                val opts = if (language.isArabic) q.optionsAr else q.optionsEn
                opts.forEachIndexed { idx, opt ->
                    val isCorrect = qSolved && idx == q.correctIndex
                    Surface(
                        onClick = {
                            if (!interacted) interacted = true
                            if (idx == q.correctIndex) {
                                val nextSolved = solvedIndices + qIdx
                                solvedIndices = nextSolved
                                onPlaySparkle()
                                if (nextSolved.size >= questions.size) {
                                    onSpeakPraise()
                                } else {
                                    onSpeak(language.pick("ممتاز! إجابة رائعة!", "Excellent comprehension!"), language.isArabic)
                                }
                            } else {
                                val topicTitle = video?.titleAr ?: scene?.titleAr ?: "Day ${plan.dayNumber}"
                                onRecordMistake("watch_quiz", topicTitle)
                                onSpeak(language.pick("فكّر في الدرس وجرّب مرة أخرى!", "Think about the story and try again!"), language.isArabic)
                            }
                        },
                        color = if (isCorrect) NoorMeadow else Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .border(
                                width = if (isCorrect) 0.dp else 1.dp,
                                color = if (isCorrect) Color.Transparent else NoorOutline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("station_watch_quiz_${qIdx}_$idx")
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCorrect) Color.White else NoorInk,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }

    val unlocked = interacted && allSolved
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — إلى كلمات اليوم!", "Next — Today's Words!"),
        lockedLabel = when {
            !interacted -> language.pick("شاهد الفيديو أو استمع للتأمل أولاً", "Watch or Listen First")
            else -> language.pick("أجب على جميع أسئلة الفهم أولاً", "Answer All Questions First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("شاهد أو استمع ثم أجب على الأسئلة أولاً!", "Watch or listen and solve the quiz first!"), language.isArabic)
        }
    )
}

private fun extractStarterChar(word: String, isArabic: Boolean): String {
    val clean = word.trim()
    return if (isArabic) {
        val noPrefix = if (clean.startsWith("ال") && clean.length > 2) clean.drop(2) else clean
        noPrefix.firstOrNull { it in '\u0621'..'\u064A' }?.toString() ?: clean.take(1)
    } else {
        clean.firstOrNull { it.isLetter() }?.uppercaseChar()?.toString() ?: clean.take(1)
    }
}

private data class ScheduledReviewCard(
    val itemKey: String,
    val word: DailyWordItem,
    val decoy: DailyWordItem,
    val badgeAr: String,
    val badgeEn: String
)

/**
 * Station 2 (index 1):
 * - Today's 2 brand-new unique words (3x letter/word drill + real photos)
 * - Word Educational YouTube Clip
 * - Scheduled +3 / +7 / +21 Spaced Repetition cards (using alternate real photos)
 * - 4-step progressive mastery quiz
 */
@Composable
private fun WordsAndSrsStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    dueReviews: List<SpacedReviewItemEntity>,
    letterSequenceState: LetterSequenceUiState,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit,
    onStopLetterSequence: () -> Unit,
    onSpeakPraise: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onMarkWordsIntroduced: (Int, List<DailyWordItem>) -> Unit,
    onRecordSpacedReview: (String, String, String, String, Int, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val newWords = plan.newWords
    LaunchedEffect(plan.dayNumber) {
        onMarkWordsIntroduced(plan.dayNumber, newWords)
    }

    var tappedNewIndices by remember(plan.dayNumber) { mutableStateOf(setOf<Int>()) }
    val allNewHeard = tappedNewIndices.size >= newWords.size

    // Build due Spaced Review cards (+3d, +7d, +21d, or prior lapses)
    val srsCards = remember(plan.dayNumber, dueReviews, plan.reviewPreviewWords) {
        val pool = DailyWordCatalog90.all180NewWords
        val fromRoom = dueReviews
            .filter { entity -> newWords.none { it.wordAr == entity.wordAr } }
            .take(2)
            .map { entity ->
                val word = DailyWordItem(
                    artCode = entity.artCode,
                    wordAr = entity.wordAr,
                    wordEn = entity.wordEn,
                    speakAr = entity.wordAr,
                    speakEn = entity.wordEn
                )
                val decoy = pool.firstOrNull { it.wordAr != entity.wordAr && newWords.none { nw -> nw.wordAr == it.wordAr } }
                    ?: newWords.first()
                val (bAr, bEn) = when {
                    entity.lapses > 0 -> "مراجعة ذكية لخطأ سابق" to "Smart Mistake Review"
                    entity.reviewStage == 1 -> "مراجعة مجدولة (+٣ أيام)" to "Scheduled Review (+3d)"
                    entity.reviewStage == 2 -> "مراجعة مجدولة (+٧ أيام)" to "Scheduled Review (+7d)"
                    else -> "مراجعة مجدولة (+٢١ يوماً)" to "Scheduled Review (+21d)"
                }
                ScheduledReviewCard(entity.itemKey, word, decoy, bAr, bEn)
            }

        if (fromRoom.isNotEmpty()) {
            fromRoom
        } else {
            plan.reviewPreviewWords.take(2).map { (intervalDays, w) ->
                val decoy = pool.firstOrNull { it.wordAr != w.wordAr && newWords.none { nw -> nw.wordAr == it.wordAr } }
                    ?: newWords.first()
                ScheduledReviewCard(
                    itemKey = "word_${w.artCode}_${w.wordEn.lowercase()}",
                    word = w,
                    decoy = decoy,
                    badgeAr = "مراجعة مجدولة (+${intervalDays} يوماً)",
                    badgeEn = "Scheduled Review (+${intervalDays}d)"
                )
            }
        }
    }

    var solvedReviewKeys by remember(plan.dayNumber) { mutableStateOf(setOf<String>()) }
    val allReviewsSolved = solvedReviewKeys.size >= srsCards.size

    val quizWords = remember(plan.dayNumber) {
        if (plan.words.size >= 3) plan.words.take(3)
        else (newWords + DailyWordCatalog90.listForDay((plan.dayNumber % 10) + 15)).distinctBy { it.wordAr }.take(3)
    }
    val targetIdx = plan.matchTargetIndex.coerceIn(0, newWords.lastIndex)
    val targetWord = newWords[targetIdx]
    val decoyWord = quizWords.firstOrNull { it.wordAr != targetWord.wordAr } ?: targetWord
    val wordVideo = remember(targetWord) { RealWordMediaCatalog.educationalVideoFor(targetWord.artCode) }

    var activeWordIdx by remember(plan.dayNumber) { mutableStateOf<Int?>(null) }
    var quizStep by remember(plan.dayNumber) { mutableIntStateOf(0) }
    var matchedRight by remember(plan.dayNumber) { mutableStateOf(false) }
    var wrongHint by remember(plan.dayNumber, quizStep) { mutableStateOf("") }

    val seqPlan = remember(plan.dayNumber) { SequentialAlphabetSyllabus.planForDay(plan.dayNumber) }
    var selectedSeqVideoIdx by remember(plan.dayNumber) { mutableIntStateOf(0) }
    val activeSeqLetter = seqPlan.letters[selectedSeqVideoIdx.coerceIn(0, 1)]

    // Prominent Sequential 28-Letter Arabic Alphabet Module (2 letters/day in exact order!)
    BouncyCard(
        containerColor = NoorSoftPeach.copy(alpha = 0.65f),
        lipColor = NoorCoral.copy(alpha = 0.50f),
        cornerRadius = 26.dp,
        lipHeight = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sequential_letters_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(color = NoorCoralDark, shape = CircleShape) {
                Text(
                    text = language.pick(seqPlan.stageBadgeAr, seqPlan.stageBadgeEn),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
            Text(
                text = language.pick(
                    "تسلسل الحروف العربية الكامل (٢٨ حرفاً) — ${seqPlan.stageProgressLabelAr}",
                    "Complete 28-Letter Order — ${seqPlan.stageProgressLabelEn}"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = NoorInkMuted,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                seqPlan.letters.forEachIndexed { lIdx, letterLesson ->
                    val isVideoSelected = selectedSeqVideoIdx == lIdx
                    BouncyCard(
                        containerColor = if (isVideoSelected) Color.White else NoorWarmSurface,
                        lipColor = if (isVideoSelected) NoorTeal else NoorOutline,
                        cornerRadius = 20.dp,
                        lipHeight = 4.dp,
                        onClick = {
                            selectedSeqVideoIdx = lIdx
                            onPlaySparkle()
                            onSpeakLetterSequence3x(
                                letterLesson.letter,
                                letterLesson.fathaSound,
                                letterLesson.exampleWordAr,
                                true
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sequential_letter_tile_$lIdx")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = NoorSoftSky, shape = CircleShape) {
                                    Text(
                                        text = "${letterLesson.orderIndex}/28",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NoorOceanDark,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Icon(
                                    imageVector = if (isVideoSelected) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeUp,
                                    contentDescription = letterLesson.letterNameAr,
                                    tint = NoorTealDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            RealWordPhoto(
                                keyOrCode = letterLesson.photoKey,
                                contentDescription = language.pick(letterLesson.exampleWordAr, letterLesson.exampleWordEn),
                                fallbackCode = letterLesson.photoKey,
                                cornerRadius = 14.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                            )
                            Text(
                                text = letterLesson.letter,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = NoorCoralDark
                            )
                            Text(
                                text = language.pick(
                                    "${letterLesson.exampleWordAr} (${letterLesson.fathaSound})",
                                    "${letterLesson.letterNameEn} • ${letterLesson.exampleWordEn}"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = NoorInk,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Switchable Zero-Music Video for Today's Sequential Letter Pair!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                seqPlan.letters.forEachIndexed { lIdx, letterLesson ->
                    val active = selectedSeqVideoIdx == lIdx
                    Surface(
                        onClick = { selectedSeqVideoIdx = lIdx },
                        color = if (active) NoorTeal else Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                width = if (active) 0.dp else 1.dp,
                                color = if (active) Color.Transparent else NoorOutline,
                                shape = CircleShape
                            )
                            .testTag("seq_letter_video_tab_$lIdx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicOff,
                                contentDescription = null,
                                tint = if (active) Color.White else NoorTealDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = language.pick(
                                    "فيديو حرف ${letterLesson.letter}",
                                    "Video: ${letterLesson.letterNameEn}"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else NoorInk,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            YouTubeVideoEmbedBox(
                videoId = activeSeqLetter.youtubeVideoId,
                title = language.pick(activeSeqLetter.videoTitleAr, activeSeqLetter.videoTitleEn),
                subtitle = activeSeqLetter.channelName,
                watchUrl = "https://www.youtube.com/watch?v=${activeSeqLetter.youtubeVideoId}",
                thumbnailUrl = "https://img.youtube.com/vi/${activeSeqLetter.youtubeVideoId}/hqdefault.jpg",
                accent = NoorTeal,
                language = language,
                sceneKey = activeSeqLetter.photoKey,
                storyId = "seq_letter_${activeSeqLetter.orderIndex}",
                onVideoInteracted = {},
                onSpeak = onSpeak,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Text(
        text = language.pick("١) كلمتا اليوم الجديدتان (المس كل بطاقة للنطق ٣ مرات)", "1) Today's 2 New Words (Tap each card for 3x drill)"),
        style = MaterialTheme.typography.titleLarge,
        color = NoorInk,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Surface(color = NoorSoftSky, shape = CircleShape) {
        Text(
            text = language.pick(
                "سمعت \u200E${tappedNewIndices.size}/${newWords.size}\u200E كلمات جديدة",
                "Heard \u200E${tappedNewIndices.size}/${newWords.size}\u200E new words"
            ),
            style = MaterialTheme.typography.titleMedium,
            color = NoorOceanDark,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }

    newWords.forEachIndexed { idx, item ->
        val heard = idx in tappedNewIndices
        val displayedWord = language.pick(item.wordAr, item.wordEn)
        val starter = remember(displayedWord, language) { extractStarterChar(displayedWord, language.isArabic) }
        val cue = remember(starter, language) {
            if (language.isArabic) RealWordMediaCatalog.soundCueAr(starter) else RealWordMediaCatalog.soundCueEn(starter)
        }
        val activeDrill = letterSequenceState.isRunning && activeWordIdx == idx

        BouncyCard(
            containerColor = if (heard) NoorSoftMint else NoorWarmSurface,
            lipColor = if (heard) NoorMeadow.copy(alpha = 0.6f) else NoorCoral.copy(alpha = 0.45f),
            cornerRadius = 26.dp,
            lipHeight = 5.dp,
            onClick = {
                activeWordIdx = idx
                tappedNewIndices = tappedNewIndices + idx
                onPlaySparkle()
                onSpeakLetterSequence3x(starter, cue, displayedWord, language.isArabic)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_word_card_$idx")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = NoorTeal, shape = CircleShape) {
                        Text(
                            text = language.pick("جديد اليوم", "New Today"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = if (activeDrill) NoorCoral else if (heard) NoorMeadow else NoorOcean,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (activeDrill) Icons.Rounded.GraphicEq else if (heard) Icons.Rounded.CheckCircle else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (activeDrill) language.pick("نطق ٣×...", "3x Drill...")
                                else language.pick("نطق ٣× للحرف والكلمة", "3x Letter + Word"),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                RealWordPhoto(
                    keyOrCode = item.wordAr,
                    contentDescription = displayedWord,
                    fallbackCode = item.artCode,
                    cornerRadius = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(162.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(color = NoorSoftPeach, shape = CircleShape) {
                        Text(
                            text = starter,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NoorCoralDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    val styledWord = buildAnnotatedString {
                        val pos = displayedWord.indexOf(starter.firstOrNull() ?: ' ')
                        if (pos >= 0) {
                            append(displayedWord.substring(0, pos))
                            withStyle(SpanStyle(color = NoorCoralDark, fontWeight = FontWeight.Black)) {
                                append(displayedWord.substring(pos, pos + 1))
                            }
                            append(displayedWord.substring(pos + 1))
                        } else {
                            append(displayedWord)
                        }
                    }
                    Text(
                        text = styledWord,
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = language.pick(item.wordEn, item.wordAr),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted
                )
            }
        }
    }

    // Educational YouTube Clip specifically about Today's Target Word
    Text(
        text = language.pick(
            "فيديو تعليمي عن كلمة اليوم: ${targetWord.wordAr}",
            "Educational Clip for Today's Word: ${targetWord.wordEn}"
        ),
        style = MaterialTheme.typography.titleMedium,
        color = NoorTealDark,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    YouTubeVideoEmbedBox(
        videoId = wordVideo.youtubeVideoId,
        title = language.pick(wordVideo.titleAr, wordVideo.titleEn),
        subtitle = wordVideo.channelName,
        watchUrl = "https://www.youtube.com/watch?v=${wordVideo.youtubeVideoId}",
        thumbnailUrl = "https://img.youtube.com/vi/${wordVideo.youtubeVideoId}/hqdefault.jpg",
        accent = NoorTeal,
        language = language,
        sceneKey = targetWord.artCode,
        storyId = "word_${wordVideo.youtubeVideoId}",
        onVideoInteracted = {},
        onSpeak = onSpeak,
        modifier = Modifier.fillMaxWidth()
    )

    // Scheduled Spaced Repetition Section (+3 / +7 / +21 days)
    if (srsCards.isNotEmpty()) {
        Text(
            text = language.pick(
                "٢) مراجعة ذكية مجدولة لكلمات سابقة (${solvedReviewKeys.size}/${srsCards.size})",
                "2) Scheduled Spaced Review (${solvedReviewKeys.size}/${srsCards.size})"
            ),
            style = MaterialTheme.typography.titleMedium,
            color = NoorLavenderDark,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        srsCards.forEachIndexed { rIdx, card ->
            val isReviewDone = card.itemKey in solvedReviewKeys
            var reviewFeedback by remember(card.itemKey, plan.dayNumber) { mutableStateOf("") }
            val opts = remember(card.itemKey, plan.dayNumber, language) {
                val rightFirst = (plan.dayNumber + rIdx) % 2 == 0
                if (rightFirst) listOf(card.word to true, card.decoy to false)
                else listOf(card.decoy to false, card.word to true)
            }

            BouncyCard(
                containerColor = if (isReviewDone) NoorSoftMint else NoorSoftLavender.copy(alpha = 0.65f),
                lipColor = if (isReviewDone) NoorMeadow.copy(alpha = 0.55f) else NoorLavender.copy(alpha = 0.55f),
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("srs_review_card_$rIdx")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(color = NoorLavenderDark, shape = CircleShape) {
                        Text(
                            text = language.pick(card.badgeAr, card.badgeEn),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = language.pick("ما هذه الصورة الجديدة من مراجعتك؟", "What is this alternate photo from your review?"),
                        style = MaterialTheme.typography.titleSmall,
                        color = NoorInk,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    RealWordPhoto(
                        keyOrCode = card.word.wordAr,
                        contentDescription = language.pick(card.word.wordAr, card.word.wordEn),
                        fallbackCode = card.word.artCode,
                        useAlternate = true,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        opts.forEachIndexed { optIdx, (optWord, isRight) ->
                            val markedRight = isReviewDone && isRight
                            ChunkyButton(
                                text = language.pick(optWord.wordAr, optWord.wordEn),
                                onClick = {
                                    if (isRight) {
                                        solvedReviewKeys = solvedReviewKeys + card.itemKey
                                        reviewFeedback = language.pick("ذاكرة ذهبية! تمت الجدولة للمرحلة التالية!", "Golden memory! Advanced to next interval!")
                                        onPlaySparkle()
                                        onRecordSpacedReview(
                                            card.itemKey, card.word.wordAr, card.word.wordEn, card.word.artCode,
                                            plan.dayNumber, true
                                        )
                                        onSpeak(language.pick("أحسنت! لم تنسَ الكلمة أبداً!", "Great recall!"), language.isArabic)
                                    } else {
                                        reviewFeedback = language.pick("لا بأس! سنراجعها غداً لتثبت تماماً!", "No worries! We'll review it again tomorrow!")
                                        onRecordSpacedReview(
                                            card.itemKey, card.word.wordAr, card.word.wordEn, card.word.artCode,
                                            plan.dayNumber, false
                                        )
                                        onSpeak(reviewFeedback, language.isArabic)
                                    }
                                },
                                containerColor = if (markedRight) NoorMeadow else if (optIdx == 0) NoorTeal else NoorCoral,
                                lipColor = if (markedRight) NoorMeadowDark else if (optIdx == 0) NoorTealDark else NoorCoralDark,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("srs_review_opt_${rIdx}_$optIdx")
                            )
                        }
                    }
                    if (reviewFeedback.isNotBlank()) {
                        Text(
                            text = reviewFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isReviewDone) NoorMeadowDark else NoorCoralDark,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // 4-Step Progressive Mastery Quiz once new words heard & scheduled reviews solved
    if (allNewHeard && allReviewsSolved) {
        val targetStarter = remember(targetWord, language) {
            extractStarterChar(language.pick(targetWord.wordAr, targetWord.wordEn), language.isArabic)
        }
        val quizTargetIdx = quizWords.indexOfFirst { it.wordAr == targetWord.wordAr }.coerceAtLeast(0)

        BouncyCard(
            containerColor = NoorSoftLemon,
            lipColor = NoorGoldDark.copy(alpha = 0.55f),
            cornerRadius = 26.dp,
            lipHeight = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_progressive_quiz_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(color = NoorGoldDark, shape = CircleShape) {
                        Text(
                            text = language.pick("اختبار التثبيت • ${quizStep + 1} من 4", "Mastery Quiz • ${quizStep + 1} of 4"),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(4) { stepDot ->
                            val dotDone = matchedRight || stepDot < quizStep
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            dotDone -> NoorMeadow
                                            stepDot == quizStep -> NoorCoral
                                            else -> NoorOutline
                                        }
                                    )
                            )
                        }
                    }
                }

                when (quizStep) {
                    0 -> {
                        Text(
                            text = language.pick(
                                "المرحلة ١: ما الكلمة المناسبة لهذه الصورة؟",
                                "Step 1: Which word matches this photo?"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF7C2D12),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        RealWordPhoto(
                            keyOrCode = targetWord.wordAr,
                            contentDescription = language.pick(targetWord.wordAr, targetWord.wordEn),
                            fallbackCode = targetWord.artCode,
                            useAlternate = false,
                            cornerRadius = 22.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(176.dp)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            quizWords.forEachIndexed { idx, w ->
                                BouncyCard(
                                    containerColor = Color.White,
                                    lipColor = NoorOutline,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    onClick = {
                                        if (idx == quizTargetIdx) {
                                            wrongHint = ""
                                            quizStep = 1
                                            onPlaySparkle()
                                            onSpeak(language.pick("رائع! الآن لنختر الحرف الأول!", "Awesome! Now pick its starting letter!"), language.isArabic)
                                        } else {
                                            onRecordMistake("daily_words", "${targetWord.wordAr} (${targetWord.wordEn})")
                                            wrongHint = language.pick("انظر للصورة جيداً وحاول مرة أخرى!", "Look closely at the photo and try again!")
                                            onSpeak(wrongHint, language.isArabic)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .testTag("word_quiz_step0_$idx")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = language.pick(w.wordAr, w.wordEn),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = NoorInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = language.pick(
                                "المرحلة ٢: بأي حرف تبدأ كلمة «${targetWord.wordAr}»؟",
                                "Step 2: Which letter starts \"${targetWord.wordEn}\"?"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF7C2D12),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RealWordPhoto(
                                keyOrCode = targetWord.wordAr,
                                contentDescription = language.pick(targetWord.wordAr, targetWord.wordEn),
                                fallbackCode = targetWord.artCode,
                                cornerRadius = 18.dp,
                                modifier = Modifier.size(84.dp)
                            )
                            Text(
                                text = language.pick(targetWord.wordAr, targetWord.wordEn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        val letterPool = remember(targetWord, quizWords, language) {
                            val fallbacks = if (language.isArabic) listOf("أ", "ب", "ت", "ج", "س", "ف", "م", "ن")
                            else listOf("A", "B", "C", "F", "L", "M", "R", "S")
                            val fromWords = quizWords.map { extractStarterChar(language.pick(it.wordAr, it.wordEn), language.isArabic) }
                            val combined = (listOf(targetStarter) + fromWords + fallbacks).distinct().take(3)
                            val rot = plan.dayNumber % combined.size
                            combined.indices.map { i -> combined[(i + rot) % combined.size] }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            letterPool.forEachIndexed { idx, letterOpt ->
                                BouncyCard(
                                    containerColor = Color.White,
                                    lipColor = NoorCoral.copy(alpha = 0.5f),
                                    cornerRadius = 20.dp,
                                    lipHeight = 4.dp,
                                    onClick = {
                                        if (letterOpt == targetStarter) {
                                            wrongHint = ""
                                            quizStep = 2
                                            onPlaySparkle()
                                            onSpeak(language.pick("ممتاز! الآن اختر الصورة الصحيحة!", "Spot on! Now pick the real photo!"), language.isArabic)
                                        } else {
                                            onRecordMistake("daily_words", "${targetWord.wordAr} (${targetWord.wordEn})")
                                            wrongHint = language.pick("استمع لبداية الكلمة مرة أخرى!", "Listen to the start of the word again!")
                                            onSpeak(wrongHint, language.isArabic)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 64.dp)
                                        .testTag("word_quiz_step1_$idx")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letterOpt,
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = NoorCoralDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        Text(
                            text = language.pick(
                                "المرحلة ٣: أين صورة «$targetStarter • ${targetWord.wordAr}»؟",
                                "Step 3: Pick the real photo for \"$targetStarter • ${targetWord.wordEn}\""
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF7C2D12),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            quizWords.forEachIndexed { idx, w ->
                                BouncyCard(
                                    containerColor = Color.White,
                                    lipColor = NoorOutline,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    onClick = {
                                        if (idx == quizTargetIdx) {
                                            wrongHint = ""
                                            quizStep = 3
                                            onPlaySparkle()
                                            onSpeak(language.pick("مبدع! والآن تحدي الصورة الجديدة!", "Brilliant! Final new-angle challenge!"), language.isArabic)
                                        } else {
                                            onRecordMistake("daily_words", "${targetWord.wordAr} (${targetWord.wordEn})")
                                            wrongHint = language.pick("ليست هذه الصورة، جرّب صورة أخرى!", "Not this photo, try another one!")
                                            onSpeak(wrongHint, language.isArabic)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.95f)
                                        .testTag("word_quiz_step2_$idx")
                                ) {
                                    RealWordPhoto(
                                        keyOrCode = w.wordAr,
                                        contentDescription = language.pick(w.wordAr, w.wordEn),
                                        fallbackCode = w.artCode,
                                        useAlternate = false,
                                        cornerRadius = 16.dp,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp)
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(color = NoorSoftLavender, shape = CircleShape) {
                            Text(
                                text = language.pick("صورة جديدة بوضعية/مكان مختلف!", "New angle / setting photo!"),
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorLavenderDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = language.pick(
                                "المرحلة ٤: هل هذه صورة «${targetWord.wordAr}» أم «${decoyWord.wordAr}»؟",
                                "Step 4: Is this photo \"${targetWord.wordEn}\" or \"${decoyWord.wordEn}\"?"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF7C2D12),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        RealWordPhoto(
                            keyOrCode = targetWord.wordAr,
                            contentDescription = language.pick(targetWord.wordAr, targetWord.wordEn),
                            fallbackCode = targetWord.artCode,
                            useAlternate = true,
                            cornerRadius = 22.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(182.dp)
                        )
                        val binaryOptions = remember(plan.dayNumber, targetWord, decoyWord, language) {
                            val rightLabel = language.pick("نعم، ${targetWord.wordAr}", "Yes, ${targetWord.wordEn}") to true
                            val wrongLabel = language.pick("لا، ${decoyWord.wordAr}", "No, ${decoyWord.wordEn}") to false
                            if (plan.dayNumber % 2 == 0) listOf(rightLabel, wrongLabel) else listOf(wrongLabel, rightLabel)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            binaryOptions.forEachIndexed { idx, (label, isCorrect) ->
                                val showSuccess = matchedRight && isCorrect
                                ChunkyButton(
                                    text = label,
                                    onClick = {
                                        if (isCorrect) {
                                            wrongHint = ""
                                            matchedRight = true
                                            onStopLetterSequence()
                                            onPlaySparkle()
                                            onSpeakPraise()
                                        } else {
                                            onRecordMistake("daily_words", "${targetWord.wordAr} (${targetWord.wordEn})")
                                            wrongHint = language.pick("دقّق النظر في الصورة الجديدة وحاول ثانية!", "Look closely at the new photo and try again!")
                                            onSpeak(wrongHint, language.isArabic)
                                        }
                                    },
                                    containerColor = if (showSuccess) NoorMeadow else if (idx == 0) NoorTeal else NoorCoral,
                                    lipColor = if (showSuccess) NoorMeadowDark else if (idx == 0) NoorTealDark else NoorCoralDark,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .testTag("word_quiz_step3_$idx")
                                )
                            }
                        }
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

    val unlocked = allNewHeard && allReviewsSolved && matchedRight
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — أتقنت الكلمات والمراجعة!", "Next — Words Mastered!"),
        lockedLabel = when {
            !allNewHeard -> language.pick("اسمع كلمتي اليوم الجديدتين أولاً", "Tap Both New Words First")
            !allReviewsSolved -> language.pick("أكمل بطاقات المراجعة المجدولة", "Complete Scheduled Reviews First")
            else -> language.pick("أكمل مراحل التثبيت الأربع (${quizStep}/4)", "Finish 4-Step Quiz (${quizStep}/4)")
        },
        onClick = {
            if (unlocked) {
                onStopLetterSequence()
                onNext()
            } else {
                onSpeak(language.pick("اسمع الكلمات وأكمل المراجعة واختبار التثبيت!", "Hear new words, solve scheduled review, and complete quiz!"), language.isArabic)
            }
        }
    )
}

/**
 * Station 3 (index 2): 1 of 90 Completely Unique Real-Life Moral Dilemmas
 * + Behavioral Transfer Check on +7 / +21 Milestone Days.
 */
@Composable
private fun LifeSituationStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val sit = plan.lifeSituation
    val transfer = plan.transferSituation
    val (choices, correctIndex) = remember(sit.id, plan.childAge, language) {
        sit.builtChoices(plan.childAge, language.isArabic)
    }

    var solved by remember(plan.dayNumber, plan.childAge) { mutableStateOf(false) }
    var wrongChoiceIndex by remember(plan.dayNumber, plan.childAge) { mutableStateOf<Int?>(null) }
    var feedbackText by remember(plan.dayNumber, plan.childAge) { mutableStateOf("") }
    var transferDone by remember(plan.dayNumber) { mutableStateOf(transfer == null) }

    val situationText = language.pick(sit.situationAr, sit.situationEn)
    val reasonText = language.pick(sit.reasonAr, sit.reasonEn)
    val transferText = language.pick(sit.transferAr, sit.transferEn)

    BouncyCard(
        containerColor = NoorSoftSky,
        lipColor = NoorOcean.copy(alpha = 0.45f),
        cornerRadius = 28.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = NoorOcean, shape = CircleShape) {
                    Text(
                        text = language.pick("موقف حياتي فريد • ${plan.dayNumber}/90", "Unique Dilemma • ${plan.dayNumber}/90"),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Read-aloud speaker button for young pre-readers
                Surface(
                    onClick = {
                        onPlaySparkle()
                        onSpeak(situationText, language.isArabic)
                    },
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(1.5.dp, NoorOcean.copy(alpha = 0.35f), CircleShape)
                        .testTag("situation_read_aloud_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = language.pick("استمع للموقف", "Listen to situation"),
                            tint = NoorOceanDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = language.pick("استمع", "Listen"),
                            style = MaterialTheme.typography.labelLarge,
                            color = NoorOceanDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Rich storybook / real single-subject artwork instead of tiny generic sparkle icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(2.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(22.dp))
            ) {
                RealWordPhoto(
                    keyOrCode = sit.artCode,
                    contentDescription = situationText,
                    fallbackCode = "house",
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("situation_artwork_image")
                )
            }

            Text(
                text = situationText,
                style = MaterialTheme.typography.titleLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 31.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            choices.forEachIndexed { idx, optText ->
                val isCorrectChoice = solved && idx == correctIndex
                val isTriedWrong = !solved && wrongChoiceIndex == idx
                val badgeBg = when {
                    isCorrectChoice -> Color.White.copy(alpha = 0.28f)
                    isTriedWrong -> NoorCoral.copy(alpha = 0.16f)
                    idx == 0 -> NoorSoftMint
                    idx == 1 -> NoorSoftPeach
                    else -> NoorSoftLavender
                }
                val badgeTint = when {
                    isCorrectChoice -> Color.White
                    isTriedWrong -> NoorCoralDark
                    idx == 0 -> NoorMeadowDark
                    idx == 1 -> NoorCoralDark
                    else -> NoorLavenderDark
                }
                val choiceIcon = when {
                    isCorrectChoice -> Icons.Rounded.CheckCircle
                    isTriedWrong -> Icons.Rounded.Lightbulb
                    idx == 0 -> Icons.Rounded.Favorite
                    idx == 1 -> Icons.Rounded.EmojiObjects
                    else -> Icons.Rounded.Explore
                }

                BouncyCard(
                    containerColor = when {
                        isCorrectChoice -> NoorMeadow
                        isTriedWrong -> NoorSoftLemon
                        else -> Color.White
                    },
                    lipColor = when {
                        isCorrectChoice -> NoorMeadowDark
                        isTriedWrong -> NoorGoldDark.copy(alpha = 0.55f)
                        else -> NoorOcean.copy(alpha = 0.24f)
                    },
                    cornerRadius = 20.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        if (idx == correctIndex) {
                            solved = true
                            wrongChoiceIndex = null
                            feedbackText = reasonText
                            onPlaySparkle()
                            if (transferDone) onSpeakPraise()
                            else onSpeak(reasonText, language.isArabic)
                        } else {
                            wrongChoiceIndex = idx
                            onRecordMistake("life_situation", sit.situationAr)
                            feedbackText = language.pick(
                                "محاولة طيبة! فكّر ما التصرف الذي يسعد ماما ويرضي الله؟",
                                "Good try! Think which choice brings smiles and pleases Allah?"
                            )
                            onSpeak(feedbackText, language.isArabic)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("station_situation_choice_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = choiceIcon,
                                contentDescription = null,
                                tint = badgeTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrectChoice) Color.White else NoorInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onSpeak(optText, language.isArabic) },
                            modifier = Modifier.testTag("situation_choice_speak_$idx")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = language.pick("اقرأ الخيار", "Read option"),
                                tint = if (isCorrectChoice) Color.White else NoorOceanDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            if (feedbackText.isNotBlank()) {
                Surface(
                    color = if (solved) NoorSoftMint else NoorSoftLemon,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            if (solved) NoorMeadow.copy(alpha = 0.5f) else NoorGoldDark.copy(alpha = 0.4f),
                            RoundedCornerShape(18.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (solved) Icons.Rounded.Verified else Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = if (solved) NoorMeadowDark else Color(0xFFB45309),
                            modifier = Modifier.size(26.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (solved) {
                                    language.pick("لماذا هذا التصرف حكيم؟", "Why is this choice wise?")
                                } else {
                                    language.pick("تلميح لطيف", "Gentle Hint")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (solved) NoorMeadowDark else Color(0xFF92400E),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = feedbackText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (solved) NoorInk else Color(0xFF78350F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Show real-life transfer reflection immediately after solving so every day builds habit transfer!
            if (solved) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, NoorLavender.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .testTag("situation_transfer_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = NoorLavenderDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = language.pick("جرّبه في بيتك اليوم", "Try it at home today"),
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorLavenderDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = transferText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = { onSpeak(transferText, language.isArabic) }) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = language.pick("استمع للسؤال التطبيقي", "Listen to home reflection"),
                                tint = NoorLavenderDark
                            )
                        }
                    }
                }
            }
        }
    }

    // +7 / +21 Day Behavioral Transfer Check!
    if (transfer != null) {
        BouncyCard(
            containerColor = NoorSoftLemon,
            lipColor = NoorGoldDark.copy(alpha = 0.5f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = NoorGoldDark, shape = CircleShape) {
                    Text(
                        text = language.pick(
                            "متابعة خلق من اليوم ${transfer.dayNumber}",
                            "Habit Check from Day ${transfer.dayNumber}"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = language.pick(transfer.transferAr, transfer.transferEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChunkyButton(
                        text = language.pick("نعم، طبّقته اليوم!", "Yes, I practiced it!"),
                        onClick = {
                            transferDone = true
                            onPlaySparkle()
                            onSpeakPraise()
                        },
                        containerColor = if (transferDone) NoorMeadow else NoorTeal,
                        lipColor = if (transferDone) NoorMeadowDark else NoorTealDark,
                        modifier = Modifier.weight(1f)
                    )
                    ChunkyButton(
                        text = language.pick("سأطبّقه الآن بإذن الله", "Will do it next!"),
                        onClick = {
                            transferDone = true
                            onPlaySparkle()
                            onSpeak(language.pick("نية طيبة يا بطل!", "Wonderful intention, Champion!"), language.isArabic)
                        },
                        containerColor = NoorCoral,
                        lipColor = NoorCoralDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    val unlocked = solved && transferDone
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — خلق نبيل!", "Next — Noble Character!"),
        lockedLabel = if (!solved) {
            language.pick("اختر التصرف الحكيم أولاً", "Choose the Wise Action First")
        } else {
            language.pick("أكمل متابعة الخُلق أولاً", "Complete Habit Check First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("اختر التصرف الصحيح في الموقف أولاً!", "Pick the wise action first!"), language.isArabic)
        }
    )
}

/**
 * Station 4 (index 3): Age-Scaled Non-Repeating Logic & Math Challenge (90 unique puzzles per AgeTier).
 */
@Composable
private fun LogicAndMathStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val challenge = plan.logicChallenge
    var logicSolved by remember(plan.dayNumber, plan.childAge) { mutableStateOf(false) }

    BouncyCard(
        containerColor = plan.ageTier.accent.copy(alpha = 0.12f),
        lipColor = plan.ageTier.accent.copy(alpha = 0.45f),
        cornerRadius = 28.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = plan.ageTier.accent, shape = CircleShape) {
                Text(
                    text = language.pick(
                        "${challenge.badgeAr} • عمر ${plan.childAge}",
                        "${challenge.badgeEn} • Age ${plan.childAge}"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
            Text(
                text = language.pick(challenge.promptAr, challenge.promptEn),
                style = MaterialTheme.typography.headlineSmall,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )
            Text(
                text = language.pick(challenge.tipAr, challenge.tipEn),
                style = MaterialTheme.typography.bodyMedium,
                color = NoorInkMuted,
                textAlign = TextAlign.Center
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                challenge.options.forEachIndexed { idx, opt ->
                    val isCorrect = logicSolved && idx == challenge.correctIndex
                    BouncyCard(
                        containerColor = if (isCorrect) NoorMeadow else Color.White,
                        lipColor = if (isCorrect) NoorMeadowDark else NoorOutline,
                        cornerRadius = 20.dp,
                        lipHeight = 4.dp,
                        onClick = {
                            if (idx == challenge.correctIndex) {
                                logicSolved = true
                                onPlaySparkle()
                                onSpeakPraise()
                            } else {
                                onRecordMistake("logic_math", challenge.promptAr)
                                onSpeak(language.pick("ركّز وحاول مرة أخرى يا عبقري!", "Think calmly and try again!"), language.isArabic)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("station_logic_option_$idx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCorrect) Color.White else NoorInk
                            )
                        }
                    }
                }
            }
        }
    }

    GatedNextButton(
        unlocked = logicSolved,
        readyLabel = language.pick("التالي — إلى اللعب والإبداع!", "Next — Creative Finale!"),
        lockedLabel = language.pick("حل تحدّي الذكاء أولاً", "Solve Logic Challenge First"),
        onClick = {
            if (logicSolved) onNext()
            else onSpeak(language.pick("حل لغز الذكاء أولاً يا بطل!", "Solve the logic puzzle first!"), language.isArabic)
        }
    )
}

/**
 * Station 5 (index 4): Planned 5-Day Finale Rotation:
 * Coloring -> Voice Nasheed -> Letter Snake -> Tiny Coder -> Real-Photo Memory Match.
 */
@Composable
private fun CreativeFinaleStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onFinishDay: () -> Unit
) {
    when (plan.finaleKind) {
        DailyFinaleKind.COLORING -> {
            var strokes by remember(plan.dayNumber) { mutableIntStateOf(0) }
            var uniqueColors by remember(plan.dayNumber) { mutableIntStateOf(0) }
            val ready = strokes >= 5 && uniqueColors >= 2

            Text(
                text = language.pick("لوّن بـ ٥ لمسات ولونين على الأقل!", "Paint 5+ strokes using 2+ colors!"),
                style = MaterialTheme.typography.headlineSmall,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = if (strokes >= 5) NoorSoftMint else NoorSoftLavender, shape = CircleShape) {
                    Text(
                        text = language.pick("لمسات: \u200E${strokes.coerceAtMost(5)}/5\u200E", "Strokes: \u200E${strokes.coerceAtMost(5)}/5\u200E"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (strokes >= 5) NoorMeadowDark else NoorLavenderDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Surface(color = if (uniqueColors >= 2) NoorSoftMint else NoorSoftPeach, shape = CircleShape) {
                    Text(
                        text = language.pick("ألوان: \u200E${uniqueColors.coerceAtMost(2)}/2\u200E", "Colors: \u200E${uniqueColors.coerceAtMost(2)}/2\u200E"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (uniqueColors >= 2) NoorMeadowDark else NoorCoralDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            ColoringStudioView(
                language = language,
                initialTemplateIndex = plan.coloringIndex,
                showTemplatePicker = false,
                embeddedMode = true,
                onColorStatsChanged = { s, c ->
                    strokes = s
                    uniqueColors = c
                }
            )

            GatedNextButton(
                unlocked = ready,
                readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
                lockedLabel = when {
                    uniqueColors < 2 -> language.pick("اختر لونين مختلفين (2/2)", "Use at Least 2 Colors")
                    else -> language.pick("أضف المزيد من اللمسات (5/5)", "Paint at Least 5 Strokes")
                },
                onClick = {
                    if (ready) {
                        onPlaySparkle()
                        onSpeakPraise()
                        onFinishDay()
                    } else {
                        onSpeak(language.pick("استخدم لونين على الأقل وارسم ٥ لمسات جميلة!", "Use 2 colors and 5 strokes first!"), language.isArabic)
                    }
                }
            )
        }

        DailyFinaleKind.NASHEED -> {
            var nasheedDone by remember(plan.dayNumber) { mutableStateOf(false) }
            var phraseVerified by remember(plan.dayNumber) { mutableStateOf(false) }
            val nasheed = MujtahidContent.voiceNasheeds[plan.nasheedIndex.coerceIn(0, MujtahidContent.voiceNasheeds.lastIndex)]
            val decoyNasheed = MujtahidContent.voiceNasheeds[(plan.nasheedIndex + 1) % MujtahidContent.voiceNasheeds.size]

            Text(
                text = language.pick("استمع للنشيد الصوتي ثم اختر رسالته!", "Listen to the voice chant & pick its phrase!"),
                style = MaterialTheme.typography.headlineSmall,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            VoiceNasheedPlayer(
                nasheed = nasheed,
                language = language,
                embeddedMode = true,
                onSpeak = onSpeak,
                onStopSpeaking = onStopSpeaking,
                onCompleted = {
                    nasheedDone = true
                    onPlaySparkle()
                }
            )

            if (nasheedDone) {
                Text(
                    text = language.pick("أي عبارة سمعتها في النشيد؟", "Which line did you hear in the chant?"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                val realLine = language.pick(nasheed.linesAr.first(), nasheed.linesEn.first())
                val decoyLine = language.pick(decoyNasheed.linesAr.first(), decoyNasheed.linesEn.first())
                val options = remember(plan.dayNumber, language) {
                    if (plan.dayNumber % 2 == 0) listOf(realLine to true, decoyLine to false)
                    else listOf(decoyLine to false, realLine to true)
                }
                options.forEachIndexed { idx, (label, isRight) ->
                    val markedRight = phraseVerified && isRight
                    BouncyCard(
                        containerColor = if (markedRight) NoorMeadow else NoorWarmSurface,
                        lipColor = if (markedRight) NoorMeadowDark else NoorOutline,
                        cornerRadius = 20.dp,
                        lipHeight = 4.dp,
                        onClick = {
                            if (isRight) {
                                phraseVerified = true
                                onPlaySparkle()
                                onSpeak(language.pick("أحسنت! تركيزك رائع!", "Great listening!"), language.isArabic)
                            } else {
                                onSpeak(language.pick("جرّب العبارة الأخرى يا بطل!", "Try the other line!"), language.isArabic)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nasheed_check_option_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (markedRight) Color.White else NoorInk,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            }

            val ready = nasheedDone && phraseVerified
            GatedNextButton(
                unlocked = ready,
                readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
                lockedLabel = if (!nasheedDone) {
                    language.pick("شغّل النشيد واستمع للنهاية", "Play & Finish the Chant First")
                } else {
                    language.pick("اختر عبارة النشيد الصحيحة", "Pick the Right Chant Line")
                },
                onClick = {
                    if (ready) {
                        onPlaySparkle()
                        onSpeakPraise()
                        onFinishDay()
                    } else {
                        onSpeak(language.pick("استمع للنشيد ثم اختر عبارته الصحيحة!", "Finish listening and verify the line!"), language.isArabic)
                    }
                }
            )
        }

        DailyFinaleKind.LETTER_SNAKE -> {
            var snakeDone by remember(plan.dayNumber) { mutableStateOf(false) }

            LetterSnakeGameView(
                language = language,
                embeddedMode = true,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onWon = { snakeDone = true },
                onBack = {}
            )

            GatedNextButton(
                unlocked = snakeDone,
                readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
                lockedLabel = language.pick("أكمل كلمة لعبة الثعبان أولاً", "Complete the Snake Word First"),
                onClick = {
                    if (snakeDone) {
                        onPlaySparkle()
                        onSpeakPraise()
                        onFinishDay()
                    } else {
                        onSpeak(language.pick("وجّه الثعبان لأكل حروف الكلمة بالترتيب!", "Guide the snake to eat letters in order!"), language.isArabic)
                    }
                }
            )
        }

        DailyFinaleKind.TINY_CODER -> {
            var coderDone by remember(plan.dayNumber) { mutableStateOf(false) }
            val lvlIdx = (plan.dayNumber - 1) % MujtahidContent.tinyCoderLevels.size

            Text(
                text = language.pick("تحدّي برمجة الصغار: أوصل نور للنجمة!", "Tiny Coder: Guide Noor to the Star!"),
                style = MaterialTheme.typography.headlineSmall,
                color = NoorOceanDark,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            TinyCoderGameView(
                language = language,
                embeddedMode = true,
                initialLevelIndex = lvlIdx,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onWon = { coderDone = true },
                onBack = {}
            )

            GatedNextButton(
                unlocked = coderDone,
                readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
                lockedLabel = language.pick("أوصل نور للنجمة أولاً", "Reach the Star First"),
                onClick = {
                    if (coderDone) {
                        onPlaySparkle()
                        onSpeakPraise()
                        onFinishDay()
                    } else {
                        onSpeak(language.pick("رتّب الأسهم واضغط تحرّك لتصل للنجمة!", "Add arrows and tap Run to reach the star!"), language.isArabic)
                    }
                }
            )
        }

        DailyFinaleKind.PHOTO_MEMORY -> {
            var memoryDone by remember(plan.dayNumber) { mutableStateOf(false) }

            DailyRealPhotoMemoryGame(
                plan = plan,
                language = language,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onPlaySparkle = onPlaySparkle,
                onWon = { memoryDone = true }
            )

            GatedNextButton(
                unlocked = memoryDone,
                readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
                lockedLabel = language.pick("طابق جميع الصور المتشابهة أولاً", "Match All 3 Photo Pairs First"),
                onClick = {
                    if (memoryDone) {
                        onPlaySparkle()
                        onSpeakPraise()
                        onFinishDay()
                    } else {
                        onSpeak(language.pick("اقلب البطاقات وطابق الصور الحقيقية!", "Flip cards and match all real photo pairs!"), language.isArabic)
                    }
                }
            )
        }
    }
}

private data class PhotoMemoryTile(
    val id: Int,
    val word: DailyWordItem,
    val useAlternate: Boolean
)

@Composable
private fun DailyRealPhotoMemoryGame(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onPlaySparkle: () -> Unit,
    onWon: () -> Unit
) {
    val pairWords = remember(plan.dayNumber) {
        val prevWord = DailyWordCatalog90.listForDay((plan.dayNumber - 1).coerceAtLeast(1)).first()
        (plan.newWords + prevWord).distinctBy { it.wordAr }.take(3)
    }
    val deck = remember(plan.dayNumber) {
        buildList {
            pairWords.forEachIndexed { idx, w ->
                add(PhotoMemoryTile(idx * 2, w, useAlternate = false))
                add(PhotoMemoryTile(idx * 2 + 1, w, useAlternate = true))
            }
        }.shuffled()
    }

    var flipped by remember(plan.dayNumber) { mutableStateOf(listOf<Int>()) }
    var matchedWords by remember(plan.dayNumber) { mutableStateOf(setOf<String>()) }
    var lockTap by remember(plan.dayNumber) { mutableStateOf(false) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            lockTap = true
            val firstTile = deck[flipped[0]]
            val secondTile = deck[flipped[1]]
            if (firstTile.word.wordAr == secondTile.word.wordAr) {
                delay(280L)
                val nextMatched = matchedWords + firstTile.word.wordAr
                matchedWords = nextMatched
                flipped = emptyList()
                lockTap = false
                onPlaySparkle()
                if (nextMatched.size >= pairWords.size) {
                    onSpeakPraise()
                    onWon()
                } else {
                    onSpeak(language.pick("رائع! ${firstTile.word.wordAr}", "Matched! ${firstTile.word.wordEn}"), language.isArabic)
                }
            } else {
                delay(750L)
                flipped = emptyList()
                lockTap = false
            }
        }
    }

    Text(
        text = language.pick(
            "تحدّي الذاكرة: طابق الصور الحقيقية (\u200E${matchedWords.size}/${pairWords.size}\u200E)",
            "Photo Memory: Match Real Photo Pairs (\u200E${matchedWords.size}/${pairWords.size}\u200E)"
        ),
        style = MaterialTheme.typography.headlineSmall,
        color = NoorInk,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Text(
        text = language.pick("كل زوج يجمع صورتين حقيقيتين مختلفتين لنفس الكلمة!", "Each pair matches 2 different real photos of the same word!"),
        style = MaterialTheme.typography.bodyMedium,
        color = NoorInkMuted,
        textAlign = TextAlign.Center
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (col in 0 until 3) {
                    val idx = row * 3 + col
                    val tile = deck.getOrNull(idx)
                    if (tile != null) {
                        val isRevealed = idx in flipped || tile.word.wordAr in matchedWords
                        val isMatched = tile.word.wordAr in matchedWords
                        BouncyCard(
                            containerColor = when {
                                isMatched -> NoorSoftMint
                                isRevealed -> NoorWarmSurface
                                else -> NoorSoftLavender
                            },
                            lipColor = when {
                                isMatched -> NoorMeadow.copy(alpha = 0.6f)
                                isRevealed -> NoorTeal
                                else -> NoorLavenderDark.copy(alpha = 0.4f)
                            },
                            cornerRadius = 20.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (!lockTap && !isRevealed && flipped.size < 2) {
                                    onPlaySparkle()
                                    flipped = flipped + idx
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.9f)
                                .testTag("photo_memory_tile_$idx")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isRevealed) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        RealWordPhoto(
                                            keyOrCode = tile.word.wordAr,
                                            contentDescription = language.pick(tile.word.wordAr, tile.word.wordEn),
                                            fallbackCode = tile.word.artCode,
                                            useAlternate = tile.useAlternate,
                                            cornerRadius = 14.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                        )
                                        Text(
                                            text = language.pick(tile.word.wordAr, tile.word.wordEn),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NoorInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                } else {
                                    Icon(
                                        Icons.Rounded.HelpOutline,
                                        contentDescription = language.pick("بطاقة مخفية", "Hidden card"),
                                        tint = NoorLavenderDark,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GatedNextButton(
    unlocked: Boolean,
    readyLabel: String,
    lockedLabel: String,
    onClick: () -> Unit
) {
    ChunkyButton(
        text = if (unlocked) readyLabel else lockedLabel,
        onClick = onClick,
        containerColor = if (unlocked) NoorMeadow else Color(0xFF94A3B8),
        lipColor = if (unlocked) NoorMeadowDark else Color(0xFF64748B),
        leadingIcon = {
            Icon(
                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color.White
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .testTag("station_gated_next_button")
    )
}
