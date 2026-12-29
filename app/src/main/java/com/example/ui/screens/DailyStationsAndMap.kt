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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
internal fun JourneyMap90Dialog(
    activeDay: Int,
    highestDayCompleted: Int,
    language: AppLanguage,
    onSelectDay: (Int) -> Unit,
    onDismiss: () -> Unit
) {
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
                                "أكملت $highestDayCompleted من ٩٠ يوماً",
                                "Completed $highestDayCompleted of 90 days"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted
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
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onStationCompleted: (Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExit() }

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
            IconButton(onClick = onExit, modifier = Modifier.testTag("station_back_button")) {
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
            1 -> WordsAndMatchStationBody(plan, language, onSpeak, onPlaySparkle) { onStationCompleted(1) }
            2 -> StoryDecisionStationBody(plan, language, onSpeak, onPlaySparkle) { onStationCompleted(2) }
            3 -> EthicsAndLogicStationBody(plan, language, onSpeak, onPlaySparkle) { onStationCompleted(3) }
            else -> CreativeFinaleStationBody(plan, language, onSpeak, onStopSpeaking, onPlaySparkle) { onStationCompleted(4) }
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

@Composable
private fun WordsAndMatchStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val words = plan.words
    var tappedIndices by remember(plan.dayNumber) { mutableStateOf(setOf<Int>()) }
    val allHeard = tappedIndices.size >= words.size
    val targetIdx = plan.matchTargetIndex.coerceIn(0, words.lastIndex)
    val targetWord = words[targetIdx]
    var matchedRight by remember(plan.dayNumber) { mutableStateOf(false) }

    Text(
        text = language.pick("١) المس كل بطاقة لتسمع الكلمة", "1) Tap every card to hear its word"),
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
        BouncyCard(
            containerColor = if (heard) NoorSoftMint else NoorWarmSurface,
            lipColor = if (heard) NoorMeadow.copy(alpha = 0.6f) else NoorCoral.copy(alpha = 0.45f),
            cornerRadius = 26.dp,
            lipHeight = 4.dp,
            onClick = {
                tappedIndices = tappedIndices + idx
                onPlaySparkle()
                onSpeak(language.pick(item.speakAr, item.speakEn), language.isArabic)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_word_card_$idx")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VectorPictogram(code = item.artCode, size = 68.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.pick(item.wordAr, item.wordEn),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick(item.wordEn, item.wordAr),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (heard) NoorMeadow else NoorCoral),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (heard) Icons.Rounded.Check else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }

    // Active Match Quiz appears & unlocks once all 3 words are heard!
    if (allHeard) {
        BouncyCard(
            containerColor = NoorSoftLemon,
            lipColor = NoorGoldDark.copy(alpha = 0.55f),
            cornerRadius = 26.dp,
            lipHeight = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = language.pick(
                        "٢) تحدّي التثبيت: أين كلمة «${targetWord.wordAr}»؟",
                        "2) Mastery Check: Which card means \"${targetWord.wordEn}\"?"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                ChunkyButton(
                    text = language.pick("اسمع الكلمة المطلوبة", "Hear Target Word"),
                    onClick = { onSpeak(language.pick(targetWord.wordAr, targetWord.wordEn), language.isArabic) },
                    containerColor = NoorGoldDark,
                    lipColor = Color(0xFF78350F),
                    leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    words.forEachIndexed { idx, w ->
                        val pickedRight = matchedRight && idx == targetIdx
                        BouncyCard(
                            containerColor = if (pickedRight) NoorMeadow else Color.White,
                            lipColor = if (pickedRight) NoorMeadowDark else NoorOutline,
                            cornerRadius = 20.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (idx == targetIdx) {
                                    matchedRight = true
                                    onPlaySparkle()
                                    onSpeak(language.pick("رائع! طابقت الكلمة بشكل صحيح!", "Awesome! Exact match!"), language.isArabic)
                                } else {
                                    onSpeak(language.pick("جرّب مرة أخرى يا ذكي!", "Almost! Try again!"), language.isArabic)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("word_match_option_$idx")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                VectorPictogram(code = w.artCode, size = 48.dp)
                                Text(
                                    text = language.pick(w.wordEn, w.wordAr),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (pickedRight) Color.White else NoorInk,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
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
            else -> language.pick("حل تحدّي المطابقة أولاً", "Solve Match Check First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("اسمع الكلمات ثم طابق الكلمة المطلوبة!", "Hear all words then match the target!"), language.isArabic)
        }
    )
}

@Composable
private fun StoryDecisionStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val story = remember(plan.storyId) {
        CurriculumContent.stories.find { it.id == plan.storyId } ?: CurriculumContent.stories.first()
    }
    var pageIdx by remember(story.id) { mutableIntStateOf(0) }
    var heardPage by remember(story.id) { mutableStateOf(false) }
    var choiceSolved by remember(story.id) { mutableStateOf(story.choice == null) }
    var choiceFeedback by remember(story.id) { mutableStateOf("") }
    var quizSolved by remember(story.id) { mutableStateOf(false) }

    val highlightPages = remember(story.id) {
        val lastIdx = story.pages.lastIndex.coerceAtLeast(0)
        listOf(0, (lastIdx / 2), lastIdx).distinct()
    }
    val actualPageIdx = highlightPages[pageIdx.coerceIn(0, highlightPages.lastIndex)]
    val page = story.pages[actualPageIdx]

    BouncyCard(
        containerColor = NoorWarmSurface,
        lipColor = story.accent.copy(alpha = 0.50f),
        cornerRadius = 28.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            ) {
                MultiSceneStoryStage(
                    storyId = story.id,
                    pageIndex = actualPageIdx,
                    explicitSceneKey = page.sceneKey,
                    isNarrating = heardPage,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                        .padding(14.dp)
                ) {
                    Text(
                        text = language.pick(story.titleAr, story.titleEn),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    highlightPages.indices.forEach { i ->
                        Surface(
                            onClick = { pageIdx = i },
                            color = if (i == pageIdx) story.accent else NoorSoftSky,
                            shape = CircleShape,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = language.pick("مشهد ${i + 1}", "Scene ${i + 1}"),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (i == pageIdx) Color.White else NoorOceanDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Text(
                    text = language.pick(page.textAr, page.textEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoorInk,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )
                val magic = language.pick(page.magicWordAr, page.magicWordEn)
                if (magic.isNotBlank()) {
                    Surface(
                        onClick = {
                            heardPage = true
                            onPlaySparkle()
                            onSpeak(magic, language.isArabic)
                        },
                        color = NoorSoftLemon,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.5.dp, NoorGoldDark.copy(alpha = 0.4f), CircleShape)
                            .minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(18.dp))
                            Text(
                                text = language.pick("كلمة سحرية: $magic", "Magic word: $magic"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF7C2D12),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                ChunkyButton(
                    text = language.pick("استمع للقصة بصوت دافئ", "Listen to This Scene"),
                    onClick = {
                        heardPage = true
                        onPlaySparkle()
                        onSpeak(language.pick(page.textAr, page.textEn), language.isArabic)
                    },
                    containerColor = story.accent,
                    lipColor = story.accent.copy(alpha = 0.72f),
                    leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("station_story_listen_button")
                )
            }
        }
    }

    // Hero Decision Dilemma
    story.choice?.let { choice ->
        BouncyCard(
            containerColor = NoorSoftLavender,
            lipColor = NoorLavenderDark.copy(alpha = 0.45f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = language.pick("قرار البطل: ${choice.questionAr}", "Hero Decision: ${choice.questionEn}"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorLavenderDark,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChunkyButton(
                        text = language.pick(choice.goodOptionAr, choice.goodOptionEn),
                        onClick = {
                            choiceSolved = true
                            choiceFeedback = language.pick(choice.goodFeedbackAr, choice.goodFeedbackEn)
                            onPlaySparkle()
                            onSpeak(choiceFeedback, language.isArabic)
                        },
                        containerColor = if (choiceSolved) NoorMeadow else NoorTeal,
                        lipColor = if (choiceSolved) NoorMeadowDark else NoorTealDark,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("story_choice_good")
                    )
                    ChunkyButton(
                        text = language.pick(choice.hastyOptionAr, choice.hastyOptionEn),
                        onClick = {
                            choiceFeedback = language.pick(choice.hastyHintAr, choice.hastyHintEn)
                            onSpeak(choiceFeedback, language.isArabic)
                        },
                        containerColor = NoorCoral,
                        lipColor = NoorCoralDark,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("story_choice_hasty")
                    )
                }
                if (choiceFeedback.isNotBlank()) {
                    Text(
                        text = choiceFeedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (choiceSolved) NoorMeadowDark else NoorCoralDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    // Story Comprehension Quiz
    Text(
        text = language.pick(story.quizQuestionAr, story.quizQuestionEn),
        style = MaterialTheme.typography.titleMedium,
        color = NoorInk,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    val qOpts = if (language.isArabic) story.quizOptionsAr else story.quizOptionsEn
    qOpts.forEachIndexed { idx, opt ->
        val isCorrect = quizSolved && idx == story.correctOptionIndex
        BouncyCard(
            containerColor = if (isCorrect) NoorMeadow else NoorWarmSurface,
            lipColor = if (isCorrect) NoorMeadowDark else NoorOutline,
            cornerRadius = 20.dp,
            lipHeight = 4.dp,
            onClick = {
                if (idx == story.correctOptionIndex) {
                    quizSolved = true
                    onPlaySparkle()
                    onSpeak(language.pick("ممتاز! فهمت القصة جيداً!", "Excellent story comprehension!"), language.isArabic)
                } else {
                    onSpeak(language.pick("جرّب إجابة أخرى يا بطل!", "Try another choice!"), language.isArabic)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("station_story_quiz_$idx")
        ) {
            Text(
                text = opt,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCorrect) Color.White else NoorInk,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            )
        }
    }

    val unlocked = heardPage && choiceSolved && quizSolved
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — قصة رائعة!", "Next — Story Mastered!"),
        lockedLabel = when {
            !heardPage -> language.pick("استمع للقصة أو اضغط الكلمة السحرية", "Listen or Tap Magic Word")
            !choiceSolved -> language.pick("اختر قرار البطل الصحيح", "Solve Hero Decision First")
            else -> language.pick("أجب على سؤال القصة", "Answer Story Quiz First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("أكمل الاستماع وقرار البطل وسؤال القصة!", "Finish listening, decision, and quiz!"), language.isArabic)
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
    val pattern = CurriculumContent.patternRounds[plan.patternIndex.coerceIn(0, CurriculumContent.patternRounds.lastIndex)]

    var ethicsSolved by remember(plan.dayNumber) { mutableStateOf(false) }
    var ethicsFeedback by remember(plan.dayNumber) { mutableStateOf("") }
    var patternSolved by remember(plan.dayNumber) { mutableStateOf(false) }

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

    // Part 2: Logic Pattern Puzzle
    BouncyCard(
        containerColor = NoorSoftPeach,
        lipColor = NoorCoral.copy(alpha = 0.45f),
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
                text = language.pick("٢) لغز التفكير المنطقي: ما التالي؟", "2) Logic Pattern: What Comes Next?"),
                style = MaterialTheme.typography.labelLarge,
                color = NoorCoralDark,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pattern.sequence.forEach { sym ->
                    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                        Text(
                            text = sym,
                            fontSize = 30.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                Surface(color = if (patternSolved) NoorMeadow else NoorSoftLemon, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = if (patternSolved) pattern.answer else "?",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (patternSolved) Color.White else Color(0xFF7C2D12),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            Text(
                text = language.pick(pattern.tipAr, pattern.tipEn),
                style = MaterialTheme.typography.bodySmall,
                color = NoorInkMuted,
                textAlign = TextAlign.Center
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pattern.options.forEachIndexed { idx, opt ->
                    val isCorrect = patternSolved && opt == pattern.answer
                    BouncyCard(
                        containerColor = if (isCorrect) NoorMeadow else Color.White,
                        lipColor = if (isCorrect) NoorMeadowDark else NoorOutline,
                        cornerRadius = 20.dp,
                        lipHeight = 4.dp,
                        onClick = {
                            if (opt == pattern.answer) {
                                patternSolved = true
                                onPlaySparkle()
                                onSpeak(language.pick("عبقري! أكملت النمط بنجاح!", "Genius! Pattern solved!"), language.isArabic)
                            } else {
                                onSpeak(language.pick("انظر للترتيب وجرّب مرة أخرى!", "Check the pattern order and try again!"), language.isArabic)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("station_pattern_option_$idx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = opt, fontSize = 30.sp)
                        }
                    }
                }
            }
        }
    }

    val unlocked = ethicsSolved && patternSolved
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — فكر رائع!", "Next — Sharp Mind!"),
        lockedLabel = when {
            !ethicsSolved -> language.pick("أجب على موقف الأخلاق أولاً", "Answer Ethics Check First")
            else -> language.pick("حل لغز النمط أولاً", "Solve Logic Pattern First")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(language.pick("أجب على الموقف ولغز النمط أولاً!", "Solve both ethics and pattern!"), language.isArabic)
        }
    )
}

@Composable
private fun CreativeFinaleStationBody(
    plan: DayPlan90,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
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
                    onFinishDay()
                } else {
                    onSpeak(language.pick("استخدم لونين على الأقل وارسم ٥ لمسات جميلة!", "Use 2 colors and 5 strokes first!"), language.isArabic)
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
