package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CurriculumContent
import com.example.model.AppLanguage
import com.example.model.StoryBook
import com.example.model.pick
import com.example.ui.components.BouncyCard
import com.example.ui.components.ChunkyButton
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun StoriesScreen(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onStoryFinished: (storyId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStory by remember { mutableStateOf<StoryBook?>(null) }

    if (activeStory != null) {
        InteractiveStoryReader(
            story = activeStory!!,
            language = language,
            onSpeak = onSpeak,
            onFinish = {
                onStopSpeaking()
                onStoryFinished(activeStory!!.id)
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
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = language.pick("مكتبة القصص التفاعلية 📖", "Interactive Story Library 📖"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = NoorInk
                )
                Text(
                    text = language.pick(
                        "قصص مصوّرة بصوت معبّر وتشغيل تلقائي وأسئلة ممتعة",
                        "Illustrated tales with read-aloud audio, auto-play & mini quizzes"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted
                )
            }
        }

        items(CurriculumContent.stories, key = { it.id }) { story ->
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = story.accent.copy(alpha = 0.45f),
                cornerRadius = 26.dp,
                lipHeight = 6.dp,
                onClick = { activeStory = story },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_card_${story.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(story.coverRes)
                        } else {
                            null
                        }
                        AsyncImage(
                            model = story.coverRes,
                            contentDescription = stringResource(R.string.content_desc_story_cover),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = story.accent, shape = CircleShape) {
                                Text(
                                    text = language.pick(story.categoryAr, story.categoryEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Surface(color = Color.Black.copy(alpha = 0.55f), shape = CircleShape) {
                                Text(
                                    text = language.pick("${story.durationMin} د", "${story.durationMin} min"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Play circle button badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(NoorGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = language.pick("اقرأ القصة", "Read story"),
                                tint = Color(0xFF7C2D12),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = language.pick(story.titleAr, story.titleEn),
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
                        Surface(
                            color = NoorSoftLemon,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "+10 ⭐",
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorGoldDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveStoryReader(
    story: StoryBook,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val totalSteps = story.pages.size + 1 // +1 for final quiz page
    var currentPage by remember { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(false) }
    var quizSolved by remember { mutableStateOf(false) }

    val isQuizPage = currentPage >= story.pages.size

    // Auto-play story-video slideshow mode
    LaunchedEffect(autoPlay, currentPage) {
        if (autoPlay && !isQuizPage) {
            val page = story.pages[currentPage]
            onSpeak(language.pick(page.textAr, page.textEn), language.isArabic)
            delay(5000L)
            if (autoPlay && currentPage < story.pages.size) {
                currentPage++
            }
        }
    }

    val bounce by rememberInfiniteTransition(label = "story_bob").animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "bob"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top reader bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("story_reader_back")) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(NoorWarmSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = language.pick("رجوع", "Back"),
                            tint = NoorInk
                        )
                    }
                }
                Text(
                    text = language.pick(story.titleAr, story.titleEn),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
            }

            // Auto-play story toggle button
            Surface(
                onClick = { autoPlay = !autoPlay },
                color = if (autoPlay) story.accent else NoorSoftLemon,
                shape = CircleShape,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (autoPlay) Icons.Rounded.Pause else Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = if (autoPlay) Color.White else NoorGoldDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = language.pick(if (autoPlay) "إيقاف" else "تشغيل", if (autoPlay) "Pause" else "Auto"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (autoPlay) Color.White else NoorGoldDark
                    )
                }
            }
        }

        // Progress dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalSteps) { idx ->
                val active = idx == currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(9.dp)
                        .width(if (active) 28.dp else 9.dp)
                        .clip(CircleShape)
                        .background(if (active) story.accent else NoorOutline)
                )
            }
        }

        AnimatedContent(targetState = isQuizPage, label = "story_page") { showQuiz ->
            if (!showQuiz) {
                val page = story.pages[currentPage.coerceIn(0, story.pages.lastIndex)]
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BouncyCard(
                        containerColor = page.tintColor,
                        lipColor = story.accent.copy(alpha = 0.4f),
                        cornerRadius = 28.dp,
                        lipHeight = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                            ) {
                                val previewPainter = if (LocalInspectionMode.current) {
                                    painterResource(story.coverRes)
                                } else {
                                    null
                                }
                                AsyncImage(
                                    model = story.coverRes,
                                    contentDescription = stringResource(R.string.content_desc_story_cover),
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .offset { IntOffset(0, (bounce - 12f).dp.roundToPx()) }
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(NoorWarmSurface.copy(alpha = 0.94f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = page.emojiOverlay, fontSize = 36.sp)
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = language.pick(page.textAr, page.textEn),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = NoorInk,
                                    textAlign = TextAlign.Center
                                )
                                ChunkyButton(
                                    text = language.pick("🔊 اقرأ لي الصفحة", "🔊 Read Aloud"),
                                    onClick = {
                                        onSpeak(
                                            language.pick(page.textAr, page.textEn),
                                            language.isArabic
                                        )
                                    },
                                    containerColor = story.accent,
                                    lipColor = story.accent.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentPage > 0) {
                            ChunkyButton(
                                text = language.pick("السابق", "Prev"),
                                onClick = {
                                    autoPlay = false
                                    currentPage--
                                },
                                containerColor = NoorWarmSurface,
                                lipColor = NoorOutline,
                                contentColor = NoorInk,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        ChunkyButton(
                            text = if (currentPage == story.pages.lastIndex) {
                                language.pick("سؤال القصة ⭐", "Story Quiz ⭐")
                            } else {
                                language.pick("التالي ▶", "Next ▶")
                            },
                            onClick = {
                                autoPlay = false
                                currentPage++
                            },
                            containerColor = story.accent,
                            lipColor = story.accent.copy(alpha = 0.75f),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("story_next_button")
                        )
                    }
                }
            } else {
                // Comprehension Quiz Page
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BouncyCard(
                        containerColor = NoorSoftLemon,
                        lipColor = NoorGoldDark.copy(alpha = 0.45f),
                        cornerRadius = 28.dp,
                        lipHeight = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "🎯", fontSize = 48.sp)
                            Text(
                                text = language.pick("سؤال القصة الممتع!", "Story Quiz Time!"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NoorInk
                            )
                            Text(
                                text = language.pick(story.quizQuestionAr, story.quizQuestionEn),
                                style = MaterialTheme.typography.titleLarge,
                                color = NoorInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    val options = if (language.isArabic) story.quizOptionsAr else story.quizOptionsEn
                    options.forEachIndexed { idx, opt ->
                        val isCorrect = idx == story.correctOptionIndex
                        BouncyCard(
                            containerColor = if (quizSolved && isCorrect) NoorMeadow else NoorWarmSurface,
                            lipColor = if (quizSolved && isCorrect) NoorMeadowDark else NoorOutline,
                            cornerRadius = 22.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (isCorrect) {
                                    quizSolved = true
                                    onSpeak(
                                        language.pick("أحسنت يا بطل القصة!", "Amazing job, reader!"),
                                        language.isArabic
                                    )
                                } else {
                                    onSpeak(
                                        language.pick("حاول مرة أخرى!", "Try again!"),
                                        language.isArabic
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (quizSolved && isCorrect) Color.White else NoorInk
                                )
                                if (quizSolved && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }

                    if (quizSolved) {
                        ChunkyButton(
                            text = language.pick("استلم +10 نجوم 🌟", "Claim +10 Stars 🌟"),
                            onClick = onFinish,
                            containerColor = NoorMeadow,
                            lipColor = NoorMeadowDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_claim_button")
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
