package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoundationLesson
import com.example.data.MujtahidContent
import com.example.data.ProphetStory
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*

@Composable
fun ThreeFoundationsScreen(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onReward: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onStopSpeaking()
        onBack()
    }

    var activeLesson by remember { mutableStateOf<FoundationLesson?>(null) }

    if (activeLesson != null) {
        FoundationLessonDetail(
            lesson = activeLesson!!,
            language = language,
            onSpeak = onSpeak,
            onSolved = {
                onReward()
                activeLesson = null
            },
            onBack = {
                onStopSpeaking()
                activeLesson = null
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(NoorWarmSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                    }
                }
                Column {
                    Text(
                        text = language.pick("الأصول الثلاثة للأطفال", "Three Foundations"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick("ربّي الله • ديني الإسلام • نبيّي محمد ﷺ", "Allah • Islam • Prophet Muhammad ﷺ"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorTealDark
                    )
                }
            }
        }

        items(MujtahidContent.threeFoundations, key = { it.id }) { lesson ->
            BouncyCard(
                containerColor = lesson.accent,
                lipColor = lesson.accent.copy(alpha = 0.72f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                onClick = { activeLesson = lesson },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        VectorPictogram(code = lesson.artCode, size = 40.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.pick(lesson.questionAr, lesson.questionEn),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(lesson.answerAr, lesson.answerEn),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
private fun FoundationLessonDetail(
    lesson: FoundationLesson,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSolved: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var heard by remember { mutableStateOf(false) }
    var solved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
            }
            Text(
                text = language.pick(lesson.questionAr, lesson.questionEn),
                style = MaterialTheme.typography.headlineMedium,
                color = lesson.accent,
                fontWeight = FontWeight.ExtraBold
            )
        }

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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VectorPictogram(code = lesson.artCode, size = 96.dp)
                Text(
                    text = language.pick(lesson.answerAr, lesson.answerEn),
                    style = MaterialTheme.typography.headlineLarge,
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
                    text = language.pick("استمع الآن", "Listen"),
                    onClick = {
                        heard = true
                        onSpeak(language.pick("${lesson.questionAr} ... ${lesson.answerAr}. ${lesson.storyAr}", "${lesson.questionEn} ${lesson.answerEn}. ${lesson.storyEn}"), language.isArabic)
                    },
                    containerColor = lesson.accent,
                    lipColor = lesson.accent.copy(alpha = 0.72f),
                    leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White) }
                )
            }
        }

        Text(
            text = language.pick("اختر الإجابة الصحيحة:", "Pick the right answer:"),
            style = MaterialTheme.typography.titleLarge,
            color = NoorInk
        )

        val options = if (language.isArabic) lesson.quizOptionsAr else lesson.quizOptionsEn
        options.forEachIndexed { idx, opt ->
            BouncyCard(
                containerColor = if (solved && idx == lesson.correctIndex) NoorMeadow else NoorWarmSurface,
                lipColor = if (solved && idx == lesson.correctIndex) NoorMeadowDark else NoorOutline,
                cornerRadius = 20.dp,
                lipHeight = 4.dp,
                onClick = {
                    if (idx == lesson.correctIndex) {
                        solved = true
                        onSpeak(language.pick("ما شاء الله! أحسنت يا بطل!", "MashaAllah! Great job!"), language.isArabic)
                    } else {
                        onSpeak(language.pick("حاول مرة أخرى يا بطل", "Try again!"), language.isArabic)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = opt,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (solved && idx == lesson.correctIndex) Color.White else NoorInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(18.dp)
                )
            }
        }

        // Gated Next button!
        ChunkyButton(
            text = if (solved && heard) language.pick("التالي — أحسنت!", "Next — Great Job!") else language.pick("استمع وأجب أولاً", "Listen & Answer First"),
            onClick = { if (solved && heard) onSolved() },
            containerColor = if (solved && heard) NoorMeadow else Color(0xFFD6CCC2),
            lipColor = if (solved && heard) NoorMeadowDark else Color(0xFFB5A99C),
            leadingIcon = {
                Icon(
                    if (solved && heard) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color.White
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ProphetStoriesScreen(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onReward: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onStopSpeaking()
        onBack()
    }

    var activeStory by remember { mutableStateOf<ProphetStory?>(null) }

    if (activeStory != null) {
        ProphetStoryReader(
            story = activeStory!!,
            language = language,
            onSpeak = onSpeak,
            onFinished = {
                onStopSpeaking()
                onReward()
                activeStory = null
            },
            onBack = {
                onStopSpeaking()
                activeStory = null
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(NoorWarmSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                    }
                }
                Column {
                    Text(
                        text = language.pick("قصص الأنبياء للأطفال", "Stories of the Prophets"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick("حكايات مصوّرة بصوت دافئ وتحدٍ بسيط", "Illustrated narrated tales with gentle quizzes"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                }
            }
        }

        items(MujtahidContent.prophetStories, key = { it.id }) { story ->
            val coverKey = when (story.id) {
                "p_nuh" -> "ark"
                "p_ibrahim" -> "sky"
                "p_yunus" -> "ocean"
                "p_adam" -> "olive"
                else -> "oasis"
            }
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = story.accent.copy(alpha = 0.45f),
                cornerRadius = 26.dp,
                lipHeight = 5.dp,
                onClick = { activeStory = story },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 86.dp, height = 70.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        MultiSceneStoryStage(
                            storyId = story.id,
                            pageIndex = 0,
                            explicitSceneKey = coverKey,
                            isNarrating = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.pick(story.nameAr, story.nameEn),
                            style = MaterialTheme.typography.titleLarge,
                            color = NoorInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(story.subtitleAr, story.subtitleEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted
                        )
                    }
                    Icon(Icons.Rounded.PlayCircleFilled, contentDescription = null, tint = story.accent, modifier = Modifier.size(38.dp))
                }
            }
        }
    }
}

@Composable
private fun ProphetStoryReader(
    story: ProphetStory,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var pageIdx by remember { mutableIntStateOf(0) }
    var listenedCurrent by remember(pageIdx) { mutableStateOf(false) }
    var solvedQuiz by remember { mutableStateOf(false) }
    val isQuiz = pageIdx >= story.pages.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
            }
            Text(
                text = language.pick(story.nameAr, story.nameEn),
                style = MaterialTheme.typography.titleLarge,
                color = story.accent,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (!isQuiz) {
            val page = story.pages[pageIdx]
            val sceneKey = when (story.id) {
                "p_nuh" -> listOf("oasis", "ark", "ocean")[pageIdx % 3]
                "p_ibrahim" -> listOf("sky", "moon", "oasis")[pageIdx % 3]
                "p_yunus" -> listOf("ocean", "moon", "olive")[pageIdx % 3]
                "p_adam" -> listOf("olive", "oasis", "masjid")[pageIdx % 3]
                else -> listOf("oasis", "masjid", "home")[pageIdx % 3]
            }
            BouncyCard(
                containerColor = NoorInk,
                lipColor = story.accent,
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    MultiSceneStoryStage(
                        storyId = story.id,
                        pageIndex = pageIdx,
                        explicitSceneKey = sceneKey,
                        isNarrating = listenedCurrent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = story.accent.copy(alpha = 0.4f),
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = language.pick(page.textAr, page.textEn),
                        style = MaterialTheme.typography.headlineSmall,
                        color = NoorInk,
                        textAlign = TextAlign.Center,
                        lineHeight = 34.sp
                    )
                    ChunkyButton(
                        text = if (listenedCurrent) language.pick("اسمع مرة أخرى", "Listen Again") else language.pick("اسمع الحكاية أولاً", "Listen First"),
                        onClick = {
                            listenedCurrent = true
                            onSpeak(language.pick(page.textAr, page.textEn), language.isArabic)
                        },
                        containerColor = story.accent,
                        lipColor = story.accent.copy(alpha = 0.72f),
                        leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White) }
                    )
                }
            }

            ChunkyButton(
                text = if (listenedCurrent) language.pick("المشهد التالي", "Next Scene") else language.pick("اضغط اسمع أولاً", "Tap Listen First"),
                onClick = {
                    if (listenedCurrent) pageIdx++
                    else onSpeak(language.pick("اسمع الصفحة أولاً يا بطل!", "Listen to this page first!"), language.isArabic)
                },
                containerColor = if (listenedCurrent) NoorMeadow else Color(0xFFD6CCC2),
                lipColor = if (listenedCurrent) NoorMeadowDark else Color(0xFFB5A99C),
                leadingIcon = { Icon(if (listenedCurrent) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Lock, contentDescription = null, tint = Color.White) },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            BouncyCard(containerColor = NoorSoftLemon, lipColor = NoorGoldDark.copy(alpha = 0.4f), cornerRadius = 26.dp, lipHeight = 5.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NoorMascot(size = 76.dp)
                    Text(
                        text = language.pick(story.quizQuestionAr, story.quizQuestionEn),
                        style = MaterialTheme.typography.headlineSmall,
                        color = NoorInk,
                        textAlign = TextAlign.Center
                    )
                }
            }
            val opts = if (language.isArabic) story.quizOptionsAr else story.quizOptionsEn
            opts.forEachIndexed { idx, opt ->
                BouncyCard(
                    containerColor = if (solvedQuiz && idx == story.correctIndex) NoorMeadow else NoorWarmSurface,
                    lipColor = if (solvedQuiz && idx == story.correctIndex) NoorMeadowDark else NoorOutline,
                    cornerRadius = 20.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        if (idx == story.correctIndex) {
                            solvedQuiz = true
                            onSpeak(language.pick("ما شاء الله يا بطل!", "MashaAllah!"), language.isArabic)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (solvedQuiz && idx == story.correctIndex) Color.White else NoorInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(18.dp)
                    )
                }
            }
            if (solvedQuiz) {
                ChunkyButton(
                    text = language.pick("خلصت القصة — استلم النجوم!", "Claim Stars!"),
                    onClick = onFinished,
                    containerColor = NoorMeadow,
                    lipColor = NoorMeadowDark,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
