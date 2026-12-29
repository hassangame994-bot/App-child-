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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.LetterSequenceUiState
import com.example.data.*
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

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
                .fillMaxHeight(0.86f)
                .widthIn(max = 640.dp)
                .testTag("journey_map_90_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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

                // Selected Month Subtitle Banner
                Surface(
                    color = selectedMonth.accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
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
                    }
                }

                val monthDays = remember(selectedMonth) { selectedMonth.range.toList() }
                val unlockedMax = (highestDayCompleted + 1).coerceAtMost(Curriculum90Days.TOTAL_DAYS)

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

                        val bg = when {
                            isDone -> NoorSoftLemon
                            isCurrent -> selectedMonth.accent
                            isUnlocked -> NoorWarmSurface
                            else -> Color(0xFFE7E0D9)
                        }
                        val borderCol = when {
                            isCurrent -> NoorGold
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
                                    modifier = Modifier.size(18.dp)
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
internal fun DailyStationRunner(
    stationIndex: Int,
    plan: DayPlan90,
    language: AppLanguage,
    letterSequenceState: LetterSequenceUiState = LetterSequenceUiState(),
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onStopLetterSequence: () -> Unit = {},
    onSpeakPraise: () -> Unit = {},
    onRecordMistake: (String, String) -> Unit = { _, _ -> },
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
            0 -> MiniLessonStationBody(plan, language, onSpeak, onPlaySparkle) { onStationCompleted(0) }
            1 -> WordsAndMatchStationBody(
                plan = plan,
                language = language,
                letterSequenceState = letterSequenceState,
                onSpeak = onSpeak,
                onSpeakLetterSequence3x = onSpeakLetterSequence3x,
                onStopLetterSequence = onStopLetterSequence,
                onSpeakPraise = onSpeakPraise,
                onRecordMistake = onRecordMistake,
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(1) }
            2 -> StoryDecisionStationBody(
                plan = plan,
                language = language,
                onSpeak = onSpeak,
                onSpeakPraise = onSpeakPraise,
                onRecordMistake = onRecordMistake,
                onPlaySparkle = onPlaySparkle
            ) { onStationCompleted(2) }
            3 -> EthicsAndLogicStationBody(plan, language, onSpeak, onPlaySparkle) { onStationCompleted(3) }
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

@Composable
private fun MiniLessonStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val lesson = plan.miniLesson
    var heard by remember(plan.dayNumber) { mutableStateOf(false) }
    var solved by remember(plan.dayNumber) { mutableStateOf(false) }

    BouncyCard(
        containerColor = NoorWarmSurface,
        lipColor = lesson.accent.copy(alpha = 0.50f),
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
                    storyId = "lesson_${plan.dayNumber}",
                    pageIndex = plan.dayNumber % 6,
                    explicitSceneKey = lesson.sceneKey,
                    isNarrating = heard,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = lesson.accent,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = language.pick(lesson.badgeAr, lesson.badgeEn),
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
                    text = language.pick(lesson.titleAr, lesson.titleEn),
                    style = MaterialTheme.typography.headlineSmall,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = language.pick(lesson.bodyAr, lesson.bodyEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoorInk,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )
                val citation = language.pick(lesson.citationAr, lesson.citationEn)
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
                ChunkyButton(
                    text = if (heard) language.pick("استمع مرة أخرى", "Listen Again") else language.pick("استمع للدرس أولاً", "Listen First"),
                    onClick = {
                        heard = true
                        onPlaySparkle()
                        onSpeak(
                            language.pick(
                                "${lesson.titleAr}. ${lesson.bodyAr}",
                                "${lesson.titleEn}. ${lesson.bodyEn}"
                            ),
                            language.isArabic
                        )
                    },
                    containerColor = lesson.accent,
                    lipColor = lesson.accent.copy(alpha = 0.72f),
                    leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("station_lesson_listen_button")
                )
            }
        }
    }

    Text(
        text = language.pick(lesson.questionAr, lesson.questionEn),
        style = MaterialTheme.typography.titleMedium,
        color = NoorInk,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )

    val options = if (language.isArabic) lesson.optionsAr else lesson.optionsEn
    options.forEachIndexed { idx, opt ->
        val isCorrectPicked = solved && idx == lesson.correctIndex
        BouncyCard(
            containerColor = if (isCorrectPicked) NoorMeadow else NoorWarmSurface,
            lipColor = if (isCorrectPicked) NoorMeadowDark else NoorOutline,
            cornerRadius = 22.dp,
            lipHeight = 4.dp,
            onClick = {
                if (idx == lesson.correctIndex) {
                    solved = true
                    onPlaySparkle()
                    onSpeak(language.pick("ما شاء الله! إجابة ممتازة يا بطل!", "MashaAllah! Awesome answer!"), language.isArabic)
                } else {
                    onSpeak(language.pick("فكّر مرة أخرى يا بطل وجرّب!", "Think carefully and try again!"), language.isArabic)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("station_lesson_option_$idx")
        ) {
            Text(
                text = opt,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCorrectPicked) Color.White else NoorInk,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }

    val unlocked = heard && solved
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — أحسنت!", "Next — Great Job!"),
        lockedLabel = when {
            !heard -> language.pick("استمع للدرس أولاً", "Tap Listen First")
            else -> language.pick("أجب على سؤال الفهم أولاً", "Answer the Question First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("استمع للدرس وأجب على السؤال أولاً!", "Listen and answer first!"), language.isArabic)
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

@Composable
private fun WordsAndMatchStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    letterSequenceState: LetterSequenceUiState,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit,
    onStopLetterSequence: () -> Unit,
    onSpeakPraise: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val words = plan.words
    var tappedIndices by remember(plan.dayNumber) { mutableStateOf(setOf<Int>()) }
    val allHeard = tappedIndices.size >= words.size
    val targetIdx = plan.matchTargetIndex.coerceIn(0, words.lastIndex)
    val targetWord = words[targetIdx]
    val decoyWord = words[(targetIdx + 1) % words.size]

    // 4-step progressive mastery quiz:
    // Step 0: Stage-1 primary real photo -> pick Word
    // Step 1: Word + Photo -> pick Starting Letter
    // Step 2: Letter + Word -> pick matching Real Photo among 3 photos
    // Step 3: Visibly different Alternate Real Photo -> binary identity check ("Target or Decoy?")
    var activeWordIdx by remember(plan.dayNumber) { mutableStateOf<Int?>(null) }
    var quizStep by remember(plan.dayNumber) { mutableIntStateOf(0) }
    var matchedRight by remember(plan.dayNumber) { mutableStateOf(false) }
    var wrongHint by remember(plan.dayNumber, quizStep) { mutableStateOf("") }

    Text(
        text = language.pick("١) المس كل بطاقة حقيقية لتسمع الحرف والكلمة ٣ مرات", "1) Tap every real photo card to hear the 3x drill"),
        style = MaterialTheme.typography.titleLarge,
        color = NoorInk,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Surface(color = NoorSoftSky, shape = CircleShape) {
        Text(
            text = language.pick(
                "سمعت \u200E${tappedIndices.size}/${words.size}\u200E كلمات",
                "Heard \u200E${tappedIndices.size}/${words.size}\u200E words"
            ),
            style = MaterialTheme.typography.titleMedium,
            color = NoorOceanDark,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }

    words.forEachIndexed { idx, item ->
        val heard = idx in tappedIndices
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
                tappedIndices = tappedIndices + idx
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
                // TOP: Real photograph
                RealWordPhoto(
                    keyOrCode = item.wordAr,
                    contentDescription = displayedWord,
                    fallbackCode = item.artCode,
                    cornerRadius = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(162.dp)
                )

                // MIDDLE: Large Starting Letter + Live 3x Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(color = NoorSoftPeach, shape = CircleShape) {
                        Text(
                            text = starter,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NoorCoralDark,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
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
                                text = if (activeDrill) {
                                    language.pick("نطق ٣×...", "3x Drill...")
                                } else {
                                    language.pick("نطق ٣× للحرف والكلمة", "3x Letter + Word")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // BOTTOM: Highlighted word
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
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = language.pick(item.wordEn, item.wordAr),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted
                )
            }
        }
    }

    // 4-Step Progressive Mastery Quiz once all words are heard!
    if (allHeard) {
        val targetStarter = remember(targetWord, language) {
            extractStarterChar(language.pick(targetWord.wordAr, targetWord.wordEn), language.isArabic)
        }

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
                            words.forEachIndexed { idx, w ->
                                BouncyCard(
                                    containerColor = Color.White,
                                    lipColor = NoorOutline,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    onClick = {
                                        if (idx == targetIdx) {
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
                        val letterPool = remember(targetWord, words, language) {
                            val fallbacks = if (language.isArabic) listOf("أ", "ب", "ت", "ج", "س", "ف", "م", "ن")
                            else listOf("A", "B", "C", "F", "L", "M", "R", "S")
                            val fromWords = words.map { extractStarterChar(language.pick(it.wordAr, it.wordEn), language.isArabic) }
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
                            words.forEachIndexed { idx, w ->
                                BouncyCard(
                                    containerColor = Color.White,
                                    lipColor = NoorOutline,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    onClick = {
                                        if (idx == targetIdx) {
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

    val unlocked = allHeard && matchedRight
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — أتقنت الكلمات!", "Next — Words Mastered!"),
        lockedLabel = when {
            !allHeard -> language.pick("اسمع الكلمات الثلاث أولاً", "Tap All 3 Words First")
            else -> language.pick("أكمل مراحل التثبيت الأربع (${quizStep}/4)", "Finish 4-Step Quiz (${quizStep}/4)")
        },
        onClick = {
            if (unlocked) {
                onStopLetterSequence()
                onNext()
            } else {
                onSpeak(language.pick("اسمع الكلمات وأكمل خطوات الاختبار الأربع!", "Hear all words and finish the 4 quiz steps!"), language.isArabic)
            }
        }
    )
}

@Composable
private fun StoryDecisionStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val story = remember(plan.storyId) {
        VideoStoriesCatalog.findById(plan.storyId) ?: VideoStoriesCatalog.allStories.first()
    }
    val targetWord = remember(plan) {
        plan.words[plan.matchTargetIndex.coerceIn(0, plan.words.lastIndex)]
    }
    val wordVideo = remember(targetWord) { RealWordMediaCatalog.educationalVideoFor(targetWord.wordAr) }
    val questions = remember(story.id, plan.childAge) { story.quizzesForAge(plan.childAge) }
    var interacted by remember(story.id, plan.dayNumber) { mutableStateOf(false) }
    var solvedIndices by remember(story.id, plan.dayNumber) { mutableStateOf(setOf<Int>()) }
    val allSolved = solvedIndices.size >= questions.size

    Surface(color = plan.ageTier.accent.copy(alpha = 0.14f), shape = CircleShape) {
        Text(
            text = language.pick(
                "فيديو القصة وكلمة اليوم • ${plan.ageTier.titleAr}",
                "Story & Word Video • ${plan.ageTier.titleEn}"
            ),
            style = MaterialTheme.typography.labelLarge,
            color = plan.ageTier.accent,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }

    VideoStoryTheaterBox(
        story = story,
        language = language,
        onVideoInteracted = { interacted = true },
        onSpeak = onSpeak
    )

    // Embedded Educational YouTube Video specifically about Today's Word!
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
        onVideoInteracted = { interacted = true },
        onSpeak = onSpeak,
        modifier = Modifier.fillMaxWidth()
    )

    Text(
        text = language.pick(
            "اختبار الفهم لعمر ${plan.childAge} سنوات (\u200E${solvedIndices.size}/${questions.size}\u200E)",
            "Age ${plan.childAge} Mastery Quiz (\u200E${solvedIndices.size}/${questions.size}\u200E)"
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
                                    onSpeak(language.pick("ممتاز! فهمت القصة جيداً!", "Excellent story comprehension!"), language.isArabic)
                                }
                            } else {
                                onRecordMistake("story_quiz", story.titleAr)
                                onSpeak(language.pick("فكّر في القصة وجرّب مرة أخرى!", "Try another choice!"), language.isArabic)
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
                            .testTag("station_story_quiz_${qIdx}_$idx")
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
        readyLabel = language.pick("التالي — أتقنت القصة!", "Next — Story Mastered!"),
        lockedLabel = when {
            !interacted -> language.pick("شاهد الفيديو أو اسمع الملخص أولاً", "Watch or Listen First")
            else -> language.pick("أجب على جميع أسئلة القصة", "Answer All Story Questions")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("شاهد القصة وأجب على الأسئلة أولاً!", "Watch and answer the quiz first!"), language.isArabic)
        }
    )
}

@Composable
private fun EthicsAndLogicStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val situation = IslamicContent.yesNoSituations[plan.situationIndex.coerceIn(0, IslamicContent.yesNoSituations.lastIndex)]
    val challenge = plan.logicChallenge

    var ethicsSolved by remember(plan.dayNumber, plan.childAge) { mutableStateOf(false) }
    var ethicsFeedback by remember(plan.dayNumber, plan.childAge) { mutableStateOf("") }
    var logicSolved by remember(plan.dayNumber, plan.childAge) { mutableStateOf(false) }

    // Part 1: Ethics Situation
    BouncyCard(
        containerColor = NoorSoftSky,
        lipColor = NoorOcean.copy(alpha = 0.45f),
        cornerRadius = 26.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = language.pick("١) موقف الأخلاق", "1) Ethics Check"),
                style = MaterialTheme.typography.labelLarge,
                color = NoorOceanDark,
                fontWeight = FontWeight.ExtraBold
            )
            VectorPictogram(code = situation.artCode, size = 76.dp)
            Text(
                text = language.pick(situation.situationAr, situation.situationEn),
                style = MaterialTheme.typography.titleLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChunkyButton(
                    text = language.pick("نعم", "Yes"),
                    onClick = {
                        if (situation.correctAnswerIsYes) {
                            ethicsSolved = true
                            ethicsFeedback = language.pick(situation.feedbackAr, situation.feedbackEn)
                            onPlaySparkle()
                            onSpeak(ethicsFeedback, language.isArabic)
                        } else {
                            ethicsFeedback = language.pick("فكّر مرة أخرى يا بطل!", "Think carefully and try again!")
                            onSpeak(ethicsFeedback, language.isArabic)
                        }
                    },
                    containerColor = NoorMeadow,
                    lipColor = NoorMeadowDark,
                    leadingIcon = { Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = Color.White) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("station_yes_button")
                )
                ChunkyButton(
                    text = language.pick("لا", "No"),
                    onClick = {
                        if (!situation.correctAnswerIsYes) {
                            ethicsSolved = true
                            ethicsFeedback = language.pick(situation.feedbackAr, situation.feedbackEn)
                            onPlaySparkle()
                            onSpeak(ethicsFeedback, language.isArabic)
                        } else {
                            ethicsFeedback = language.pick("فكّر مرة أخرى يا بطل!", "Think carefully and try again!")
                            onSpeak(ethicsFeedback, language.isArabic)
                        }
                    },
                    containerColor = NoorCoral,
                    lipColor = NoorCoralDark,
                    leadingIcon = { Icon(Icons.Rounded.ThumbDown, contentDescription = null, tint = Color.White) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("station_no_button")
                )
            }
            if (ethicsFeedback.isNotBlank()) {
                Text(
                    text = ethicsFeedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (ethicsSolved) NoorMeadowDark else NoorCoralDark,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // Part 2: Age-Tailored Math & Logic Challenge!
    BouncyCard(
        containerColor = plan.ageTier.accent.copy(alpha = 0.12f),
        lipColor = plan.ageTier.accent.copy(alpha = 0.45f),
        cornerRadius = 26.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = language.pick("٢) ${challenge.badgeAr}", "2) ${challenge.badgeEn}"),
                style = MaterialTheme.typography.labelLarge,
                color = plan.ageTier.accent,
                fontWeight = FontWeight.ExtraBold
            )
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
                style = MaterialTheme.typography.bodySmall,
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
                                onSpeak(language.pick("عبقري! إجابة صحيحة لعمرك!", "Genius! Spot on!"), language.isArabic)
                            } else {
                                onSpeak(language.pick("ركّز وحاول مرة أخرى يا بطل!", "Think calmly and try again!"), language.isArabic)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("station_logic_option_$idx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCorrect) Color.White else NoorInk
                            )
                        }
                    }
                }
            }
        }
    }

    val unlocked = ethicsSolved && logicSolved
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — فكر رائع!", "Next — Sharp Mind!"),
        lockedLabel = when {
            !ethicsSolved -> language.pick("أجب على موقف الأخلاق أولاً", "Answer Ethics Check First")
            else -> language.pick("حل تحدّي الذكاء أولاً", "Solve Logic Challenge First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("أجب على الموقف وتحدّي الذكاء أولاً!", "Solve both ethics and logic!"), language.isArabic)
        }
    )
}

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
    if (plan.useColoringStation) {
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
                    text = language.pick(
                        "لمسات: \u200E${strokes.coerceAtMost(5)}/5\u200E",
                        "Strokes: \u200E${strokes.coerceAtMost(5)}/5\u200E"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (strokes >= 5) NoorMeadowDark else NoorLavenderDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            Surface(color = if (uniqueColors >= 2) NoorSoftMint else NoorSoftPeach, shape = CircleShape) {
                Text(
                    text = language.pick(
                        "ألوان: \u200E${uniqueColors.coerceAtMost(2)}/2\u200E",
                        "Colors: \u200E${uniqueColors.coerceAtMost(2)}/2\u200E"
                    ),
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
    } else if (plan.dayNumber % 3 == 0) {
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
    } else {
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
        containerColor = if (unlocked) NoorMeadow else Color(0xFFD6CCC2),
        lipColor = if (unlocked) NoorMeadowDark else Color(0xFFB5A99C),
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
