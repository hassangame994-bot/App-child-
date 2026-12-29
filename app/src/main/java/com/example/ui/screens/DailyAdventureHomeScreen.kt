package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.unit.sp
import com.example.data.DailyDayPlan
import com.example.data.IslamicContent
import com.example.data.MujtahidContent
import com.example.data.local.ChildProfileEntity
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DailyAdventureHomeScreen(
    child: ChildProfileEntity?,
    language: AppLanguage,
    sessionMinutesElapsed: Int,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onCompleteStation: (stationIndex: Int) -> Unit,
    onAdvanceToNextDay: () -> Unit,
    onOpenParentGate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDay = child?.currentDay ?: 1
    val plan = remember(activeDay) { MujtahidContent.planForDay(activeDay) }
    var activeStation by remember(activeDay) { mutableStateOf<Int?>(null) }

    val screenTimeLimit = child?.screenTimeLimitMin ?: 0
    val isTimeUp = screenTimeLimit > 0 && sessionMinutesElapsed >= screenTimeLimit

    if (activeStation != null) {
        DailyStationRunner(
            stationIndex = activeStation!!,
            plan = plan,
            language = language,
            onSpeak = onSpeak,
            onStopSpeaking = onStopSpeaking,
            onPlaySparkle = onPlaySparkle,
            onStationCompleted = { idx ->
                onStopSpeaking()
                onCompleteStation(idx)
                activeStation = null
            },
            onExit = {
                onStopSpeaking()
                activeStation = null
            },
            modifier = modifier
        )
        return
    }

    val completedCount = child?.completedStationCount ?: 0
    val isDayDone = child?.isDayComplete == true

    val stationMeta = listOf(
        Triple(
            language.pick("الأصول الثلاثة", "Three Foundations"),
            language.pick("استمع وأجب على سؤال واحد", "Listen & answer 1 question"),
            Icons.Rounded.Mosque
        ),
        Triple(
            language.pick("كلمات وصور جديدة", "New Words & Pictures"),
            language.pick("المس البطاقات الثلاث لسماعها", "Tap all 3 cards to hear them"),
            Icons.Rounded.ImageSearch
        ),
        Triple(
            language.pick("موقف صح أو خطأ", "Good Choice Situation"),
            language.pick("فكّر واختر الإجابة الصحيحة", "Think & pick Yes or No"),
            Icons.Rounded.Favorite
        ),
        if (plan.useColoringStation) {
            Triple(
                language.pick("ركن التلوين الجميل", "Creative Coloring"),
                language.pick("لوّن الرسمة بأصابعك", "Paint the picture with your finger"),
                Icons.Rounded.Palette
            )
        } else {
            Triple(
                language.pick("نشيد بلا موسيقى", "Voice-Only Nasheed"),
                language.pick("استمع للنشيد بصوت فقط", "Listen to the pure voice chant"),
                Icons.Rounded.RecordVoiceOver
            )
        }
    )

    val stationColors = listOf(NoorTeal, NoorCoral, NoorOcean, NoorLavender)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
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

            // Friendly Day Hero Banner
            item {
                val childName = child?.name ?: language.pick("بطل", "Hero")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(plan.accent, plan.accent.copy(alpha = 0.80f))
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
                            NoorMascot(size = 74.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = Color.White.copy(alpha = 0.24f), shape = CircleShape) {
                                        Text(
                                            text = language.pick("اليوم $activeDay", "Day $activeDay"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(color = NoorGold.copy(alpha = 0.92f), shape = CircleShape) {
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
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(plan.themeAr, plan.themeEn),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.95f)
                                )
                            }
                        }

                        // Simple 4-step visual progress bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(4) { stepIdx ->
                                val done = child?.isStationDone(stepIdx) == true
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .clip(CircleShape)
                                        .background(if (done) NoorGold else Color.White.copy(alpha = 0.30f))
                                )
                            }
                            Text(
                                text = "\u200E$completedCount/4\u200E",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Golden Day Trophy Celebration Card + Tomorrow Preview when all 4 stations are complete!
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
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .background(NoorGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.EmojiEvents,
                                    contentDescription = language.pick("كأس اليوم الذهبي", "Golden Day Trophy"),
                                    tint = Color(0xFF7C2D12),
                                    modifier = Modifier.size(50.dp)
                                )
                            }
                            Text(
                                text = language.pick(
                                    "ما شاء الله! أنهيت رحلة اليوم $activeDay!",
                                    "MashaAllah! Day $activeDay Complete!"
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF7C2D12),
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.85f),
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
                                            text = language.pick("مفاجأة اليوم القادم:", "Coming Up Tomorrow:"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NoorTealDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = language.pick(plan.tomorrowPreviewAr, plan.tomorrowPreviewEn),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = NoorInk
                                        )
                                    }
                                }
                            }
                            ChunkyButton(
                                text = language.pick(
                                    "ابدأ اليوم ${activeDay + 1} الآن!",
                                    "Start Day ${activeDay + 1}!"
                                ),
                                onClick = {
                                    onPlaySparkle()
                                    onAdvanceToNextDay()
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
                        language.pick("أكمل المحطات بالترتيب لتربح الكأس!", "Finish each step in order to win the trophy!")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInkMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // 4 Giant Sequential Gated Station Cards
            items(4) { idx ->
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
                    showConnector = idx < 3,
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
                        color = NoorWarmSurface.copy(alpha = 0.90f),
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
                                    "غداً: ${plan.tomorrowPreviewAr}",
                                    "Next: ${plan.tomorrowPreviewEn}"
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
        targetValue = 1.035f,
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
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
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
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.pick("المحطة $stepNumber", "Step $stepNumber"),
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

@Composable
private fun DailyStationRunner(
    stationIndex: Int,
    plan: DailyDayPlan,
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
        // Minimal distraction-free top bar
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
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                }
            }
            Surface(color = NoorSoftLemon, shape = CircleShape) {
                Text(
                    text = language.pick("المحطة ${stationIndex + 1} من 4", "Step ${stationIndex + 1} of 4"),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.size(48.dp))
        }

        when (stationIndex) {
            0 -> FoundationStationBody(plan, language, onSpeak, onPlaySparkle) {
                onStationCompleted(0)
            }
            1 -> WordsStationBody(plan, language, onSpeak, onPlaySparkle) {
                onStationCompleted(1)
            }
            2 -> SituationStationBody(plan, language, onSpeak, onPlaySparkle) {
                onStationCompleted(2)
            }
            else -> CreativeFinaleStationBody(plan, language, onSpeak, onStopSpeaking, onPlaySparkle) {
                onStationCompleted(3)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FoundationStationBody(
    plan: DailyDayPlan,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val lesson = MujtahidContent.threeFoundations[plan.foundationIndex.coerceIn(0, MujtahidContent.threeFoundations.lastIndex)]
    var heard by remember { mutableStateOf(false) }
    var solved by remember { mutableStateOf(false) }

    BouncyCard(
        containerColor = lesson.accent.copy(alpha = 0.14f),
        lipColor = lesson.accent.copy(alpha = 0.45f),
        cornerRadius = 28.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VectorPictogram(code = lesson.artCode, size = 90.dp)
            Text(
                text = language.pick(lesson.questionAr, lesson.questionEn),
                style = MaterialTheme.typography.headlineLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = language.pick(lesson.answerAr, lesson.answerEn),
                style = MaterialTheme.typography.headlineMedium,
                color = lesson.accent,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = language.pick(lesson.storyAr, lesson.storyEn),
                style = MaterialTheme.typography.bodyLarge,
                color = NoorInk,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
            ChunkyButton(
                text = if (heard) language.pick("استمع مرة أخرى", "Listen Again") else language.pick("استمع أولاً", "Listen First"),
                onClick = {
                    heard = true
                    onPlaySparkle()
                    onSpeak(
                        language.pick("${lesson.questionAr} ... ${lesson.answerAr}. ${lesson.storyAr}", "${lesson.questionEn} ${lesson.answerEn}. ${lesson.storyEn}"),
                        language.isArabic
                    )
                },
                containerColor = lesson.accent,
                lipColor = lesson.accent.copy(alpha = 0.72f),
                leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            )
        }
    }

    Text(
        text = language.pick("اختر الإجابة الصحيحة لفتح التالي:", "Pick the right answer to unlock Next:"),
        style = MaterialTheme.typography.titleMedium,
        color = NoorInk,
        fontWeight = FontWeight.Bold
    )

    val options = if (language.isArabic) lesson.quizOptionsAr else lesson.quizOptionsEn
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
                    onSpeak(language.pick("ما شاء الله! أحسنت يا بطل!", "MashaAllah! Awesome job!"), language.isArabic)
                } else {
                    onSpeak(language.pick("جرّب إجابة أخرى يا بطل", "Try another one!"), language.isArabic)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = opt,
                style = MaterialTheme.typography.titleLarge,
                color = if (isCorrectPicked) Color.White else NoorInk,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            )
        }
    }

    val unlocked = heard && solved
    GatedNextButton(
        unlocked = unlocked,
        readyLabel = language.pick("التالي — أحسنت!", "Next — Great Job!"),
        lockedLabel = when {
            !heard -> language.pick("اضغط (استمع أولاً)", "Tap Listen First")
            else -> language.pick("اختر الإجابة الصحيحة", "Pick the Right Answer")
        },
        onClick = {
            if (unlocked) onNext()
            else onSpeak(
                language.pick("استمع للدرس وأجب على السؤال أولاً يا بطل!", "Listen and answer first!"),
                language.isArabic
            )
        }
    )
}

@Composable
private fun WordsStationBody(
    plan: DailyDayPlan,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val words = plan.wordItems
    var tappedIndices by remember(plan.dayNumber) { mutableStateOf(setOf<Int>()) }
    val allHeard = tappedIndices.size >= words.size

    Text(
        text = language.pick("المس كل بطاقة لتسمع كلمتها!", "Tap every card to hear its word!"),
        style = MaterialTheme.typography.headlineSmall,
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
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }

    words.forEachIndexed { idx, item ->
        val heard = idx in tappedIndices
        BouncyCard(
            containerColor = if (heard) NoorSoftMint else NoorWarmSurface,
            lipColor = if (heard) NoorMeadow.copy(alpha = 0.6f) else NoorCoral.copy(alpha = 0.45f),
            cornerRadius = 28.dp,
            lipHeight = 5.dp,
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
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                VectorPictogram(code = item.artCode, size = 76.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.pick(item.wordAr, item.wordEn),
                        style = MaterialTheme.typography.headlineLarge,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick("اضغط للاستماع", "Tap to listen"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (heard) NoorMeadowDark else NoorInkMuted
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
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }

    GatedNextButton(
        unlocked = allHeard,
        readyLabel = language.pick("التالي — أحسنت!", "Next — All Words Done!"),
        lockedLabel = language.pick("اسمع باقي الكلمات أولاً", "Tap Remaining Words First"),
        onClick = {
            if (allHeard) onNext()
            else onSpeak(
                language.pick("المس كل الكلمات الثلاث أولاً يا بطل!", "Tap all 3 word cards first!"),
                language.isArabic
            )
        }
    )
}

@Composable
private fun SituationStationBody(
    plan: DailyDayPlan,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onNext: () -> Unit
) {
    val item = IslamicContent.yesNoSituations[plan.situationIndex.coerceIn(0, IslamicContent.yesNoSituations.lastIndex)]
    var answeredRight by remember { mutableStateOf(false) }
    var feedbackAr by remember { mutableStateOf("") }
    var feedbackEn by remember { mutableStateOf("") }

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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            VectorPictogram(code = item.artCode, size = 94.dp)
            Text(
                text = language.pick(item.situationAr, item.situationEn),
                style = MaterialTheme.typography.headlineSmall,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )
            ChunkyButton(
                text = language.pick("اسمع الموقف", "Hear It"),
                onClick = {
                    onSpeak(language.pick(item.situationAr, item.situationEn), language.isArabic)
                },
                containerColor = NoorOcean,
                lipColor = NoorOceanDark,
                leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White) }
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChunkyButton(
            text = language.pick("نعم", "Yes"),
            onClick = {
                if (item.correctAnswerIsYes) {
                    answeredRight = true
                    feedbackAr = item.feedbackAr
                    feedbackEn = item.feedbackEn
                    onPlaySparkle()
                    onSpeak(language.pick(item.feedbackAr, item.feedbackEn), language.isArabic)
                } else {
                    feedbackAr = "فكّر مرة أخرى يا بطل!"
                    feedbackEn = "Think carefully and try again!"
                    onSpeak(language.pick(feedbackAr, feedbackEn), language.isArabic)
                }
            },
            containerColor = NoorMeadow,
            lipColor = NoorMeadowDark,
            leadingIcon = { Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = Color.White) },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 66.dp)
                .testTag("station_yes_button")
        )
        ChunkyButton(
            text = language.pick("لا", "No"),
            onClick = {
                if (!item.correctAnswerIsYes) {
                    answeredRight = true
                    feedbackAr = item.feedbackAr
                    feedbackEn = item.feedbackEn
                    onPlaySparkle()
                    onSpeak(language.pick(item.feedbackAr, item.feedbackEn), language.isArabic)
                } else {
                    feedbackAr = "فكّر مرة أخرى يا بطل!"
                    feedbackEn = "Think carefully and try again!"
                    onSpeak(language.pick(feedbackAr, feedbackEn), language.isArabic)
                }
            },
            containerColor = NoorCoral,
            lipColor = NoorCoralDark,
            leadingIcon = { Icon(Icons.Rounded.ThumbDown, contentDescription = null, tint = Color.White) },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 66.dp)
                .testTag("station_no_button")
        )
    }

    if (feedbackAr.isNotBlank()) {
        Surface(
            color = if (answeredRight) NoorSoftMint else NoorSoftPeach,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = language.pick(feedbackAr, feedbackEn),
                style = MaterialTheme.typography.titleMedium,
                color = if (answeredRight) NoorMeadowDark else NoorCoralDark,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    GatedNextButton(
        unlocked = answeredRight,
        readyLabel = language.pick("التالي — أحسنت!", "Next — Smart Choice!"),
        lockedLabel = language.pick("اختر نعم أو لا أولاً", "Choose Yes or No First"),
        onClick = {
            if (answeredRight) onNext()
            else onSpeak(
                language.pick("اختر الإجابة الصحيحة أولاً يا بطل!", "Pick the right answer first!"),
                language.isArabic
            )
        }
    )
}

@Composable
private fun CreativeFinaleStationBody(
    plan: DailyDayPlan,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onFinishDay: () -> Unit
) {
    if (plan.useColoringStation) {
        var strokes by remember { mutableIntStateOf(0) }
        val ready = strokes >= 3

        Text(
            text = language.pick("لوّن الرسمة بإصبعك لتستلم الكأس!", "Color the picture to claim your trophy!"),
            style = MaterialTheme.typography.headlineSmall,
            color = NoorInk,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Surface(color = NoorSoftLavender, shape = CircleShape) {
            Text(
                text = language.pick(
                    "لمسات التلوين: \u200E${strokes.coerceAtMost(3)}/3\u200E",
                    "Paint strokes: \u200E${strokes.coerceAtMost(3)}/3\u200E"
                ),
                style = MaterialTheme.typography.titleMedium,
                color = NoorLavenderDark,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        ColoringStudioView(
            language = language,
            initialTemplateIndex = plan.coloringIndex,
            showTemplatePicker = false,
            embeddedMode = true,
            onPaintProgress = { count -> strokes = count }
        )

        GatedNextButton(
            unlocked = ready,
            readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
            lockedLabel = language.pick("لوّن الرسمة أولاً (3 لمسات)", "Paint at least 3 strokes"),
            onClick = {
                if (ready) {
                    onPlaySparkle()
                    onFinishDay()
                } else {
                    onSpeak(language.pick("لوّن الرسمة بأصابعك أولاً يا فنان!", "Color the picture first!"), language.isArabic)
                }
            }
        )
    } else {
        var nasheedDone by remember { mutableStateOf(false) }
        val nasheed = MujtahidContent.voiceNasheeds[plan.nasheedIndex.coerceIn(0, MujtahidContent.voiceNasheeds.lastIndex)]

        Text(
            text = language.pick("استمع للنشيد لتستلم كأس اليوم!", "Listen to the voice chant for your trophy!"),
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

        GatedNextButton(
            unlocked = nasheedDone,
            readyLabel = language.pick("أنهيت اليوم — استلم الكأس الذهبي!", "Finish Day — Claim Trophy!"),
            lockedLabel = language.pick("شغّل النشيد واستمع للنهاية", "Play & Finish the Chant First"),
            onClick = {
                if (nasheedDone) {
                    onPlaySparkle()
                    onFinishDay()
                } else {
                    onSpeak(language.pick("اضغط شغّل النشيد واستمع له أولاً!", "Play the voice chant first!"), language.isArabic)
                }
            }
        )
    }
}

@Composable
private fun GatedNextButton(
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
