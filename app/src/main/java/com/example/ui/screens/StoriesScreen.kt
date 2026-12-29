package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CurriculumContent
import com.example.model.AppLanguage
import com.example.model.StoryBook
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class TapBurst(
    val x: Float,
    val y: Float,
    val createdAt: Long
)

@Composable
fun StoriesScreen(
    language: AppLanguage,
    isSpeaking: Boolean,
    spokenRange: IntRange?,
    slowNarration: Boolean,
    onToggleSlowNarration: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onPlayPageTurn: () -> Unit,
    onStoryFinished: (storyId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStory by remember { mutableStateOf<StoryBook?>(null) }

    if (activeStory != null) {
        AnimatedStoryTheater(
            story = activeStory!!,
            language = language,
            isSpeaking = isSpeaking,
            spokenRange = spokenRange,
            slowNarration = slowNarration,
            onToggleSlowNarration = onToggleSlowNarration,
            onSpeak = onSpeak,
            onPlaySparkle = onPlaySparkle,
            onPlayPageTurn = onPlayPageTurn,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.AutoStories,
                    containerColor = NoorLavender,
                    size = 48.dp,
                    iconSize = 26.dp
                )
                Column {
                    Text(
                        text = language.pick("مسرح القصص المتحركة", "Animated Story Theater"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = NoorInk
                    )
                    Text(
                        text = language.pick(
                            "مشاهد تتحرك وتتفاعل مع لمسك أثناء السرد الصوتي",
                            "Living animated scenes with interactive touch & synced narration"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                }
            }
        }

        items(CurriculumContent.stories, key = { it.id }) { story ->
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = story.accent.copy(alpha = 0.45f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                onClick = {
                    onPlayPageTurn()
                    activeStory = story
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_card_${story.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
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
                        // Ambient animated shimmer overlay on cover
                        StorySceneOverlay(
                            storyId = story.id,
                            pageIndex = 0,
                            tapBursts = emptyList(),
                            subtleMode = true,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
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
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Movie,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = language.pick(story.categoryAr, story.categoryEn),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(color = Color.Black.copy(alpha = 0.58f), shape = CircleShape) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = language.pick("${story.durationMin} د", "${story.durationMin} min"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Glowing cinema play button
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(14.dp)
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(NoorGold)
                                .border(3.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = language.pick("شاهد القصة", "Watch story"),
                                tint = Color(0xFF7C2D12),
                                modifier = Modifier.size(34.dp)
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
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "+10",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NoorGoldDark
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
private fun AnimatedStoryTheater(
    story: StoryBook,
    language: AppLanguage,
    isSpeaking: Boolean,
    spokenRange: IntRange?,
    slowNarration: Boolean,
    onToggleSlowNarration: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onPlaySparkle: () -> Unit,
    onPlayPageTurn: () -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val totalSteps = story.pages.size + 1
    var currentPage by remember { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(true) } // Starts alive automatically like a cartoon!
    var quizSolved by remember { mutableStateOf(false) }
    val isQuizPage = currentPage >= story.pages.size

    // Touch-reactive sparkle bursts
    val tapBursts = remember { mutableStateListOf<TapBurst>() }

    // Smooth fallback word highlighter when TTS doesn't expose per-word callbacks
    var fallbackWordIdx by remember(currentPage, isSpeaking) { mutableIntStateOf(-1) }
    LaunchedEffect(currentPage, isSpeaking, slowNarration) {
        if (!isQuizPage && isSpeaking && (spokenRange == null || spokenRange.first == 0 && spokenRange.last == 0)) {
            val text = language.pick(story.pages[currentPage].textAr, story.pages[currentPage].textEn)
            val words = text.split(" ")
            val perWordMs = if (slowNarration) 440L else 310L
            for (i in words.indices) {
                fallbackWordIdx = i
                delay(perWordMs)
            }
        } else if (!isSpeaking) {
            fallbackWordIdx = -1
        }
    }

    // Auto-play cinematic story progression with voice narration
    LaunchedEffect(autoPlay, currentPage, language) {
        if (!isQuizPage && autoPlay) {
            val page = story.pages[currentPage]
            val narration = language.pick(page.textAr, page.textEn)
            onSpeak(narration, language.isArabic)
            val durationMs = (narration.length * if (slowNarration) 95L else 72L).coerceIn(4800L, 9500L)
            delay(durationMs)
            if (autoPlay && currentPage < story.pages.size) {
                onPlayPageTurn()
                currentPage++
            }
        }
    }

    // Clean expired tap bursts
    LaunchedEffect(tapBursts.size) {
        if (tapBursts.isNotEmpty()) {
            delay(950L)
            val now = System.currentTimeMillis()
            tapBursts.removeAll { now - it.createdAt > 900L }
        }
    }

    // Ken Burns cinematic camera choreography varying per scene
    val cameraTransition = rememberInfiniteTransition(label = "ken_burns")
    val camPhase by cameraTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cam_phase"
    )
    val camScale = when (currentPage % 4) {
        0 -> 1.05f + camPhase * 0.14f
        1 -> 1.18f - camPhase * 0.12f
        2 -> 1.08f + camPhase * 0.12f
        else -> 1.15f - camPhase * 0.08f
    }
    val camTransX = when (currentPage % 4) {
        0 -> -22f + camPhase * 44f
        1 -> 26f - camPhase * 52f
        2 -> -18f + camPhase * 36f
        else -> 14f - camPhase * 28f
    }
    val camTransY = when (currentPage % 4) {
        0 -> -10f + camPhase * 20f
        1 -> 14f - camPhase * 28f
        else -> -8f + camPhase * 16f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Theater Top Controls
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
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                    }
                }
                Text(
                    text = language.pick(story.titleAr, story.titleEn),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                // Voice Speed Toggle
                Surface(
                    onClick = onToggleSlowNarration,
                    color = if (slowNarration) NoorSoftSky else NoorWarmSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, NoorOutline, CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = NoorOcean, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (slowNarration) language.pick("هادئ", "Slow") else language.pick("عادي", "1x"),
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorOceanDark
                        )
                    }
                }

                // Movie Auto-Play / Pause toggle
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
                            imageVector = if (autoPlay) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (autoPlay) Color.White else NoorGoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = language.pick(if (autoPlay) "إيقاف" else "تشغيل", if (autoPlay) "Pause" else "Play"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (autoPlay) Color.White else NoorGoldDark
                        )
                    }
                }
            }
        }

        // Scene timeline dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalSteps) { idx ->
                val active = idx == currentPage
                val passed = idx < currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(9.dp)
                        .width(if (active) 30.dp else 10.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active -> story.accent
                                passed -> story.accent.copy(alpha = 0.48f)
                                else -> NoorOutline
                            }
                        )
                )
            }
        }

        AnimatedContent(targetState = isQuizPage, label = "theater_stage") { showQuiz ->
            if (!showQuiz) {
                val page = story.pages[currentPage.coerceIn(0, story.pages.lastIndex)]
                val sentence = language.pick(page.textAr, page.textEn)

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // CINEMATIC ANIMATED STAGE
                    BouncyCard(
                        containerColor = NoorInk,
                        lipColor = story.accent,
                        cornerRadius = 30.dp,
                        lipHeight = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(30.dp))
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        tapBursts.add(TapBurst(offset.x, offset.y, System.currentTimeMillis()))
                                        onPlaySparkle()
                                    }
                                }
                        ) {
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(story.coverRes)
                            } else {
                                null
                            }
                            // Moving Ken Burns camera layer
                            AsyncImage(
                                model = story.coverRes,
                                contentDescription = stringResource(R.string.content_desc_story_cover),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = camScale
                                        scaleY = camScale
                                        translationX = camTransX
                                        translationY = camTransY
                                    }
                            )

                            // Live animated scene particles, sunbeams, rain, rocket, petals & touch bursts
                            StorySceneOverlay(
                                storyId = story.id,
                                pageIndex = currentPage,
                                tapBursts = tapBursts.toList(),
                                subtleMode = false,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Top subtle "LIVE SCENE" + Touch hint badge
                            Surface(
                                color = Color.Black.copy(alpha = 0.45f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TouchApp,
                                        contentDescription = null,
                                        tint = NoorGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = language.pick("المس المشهد للنجوم", "Tap scene for magic"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }

                            // Audio waveform indicator while narrator reads
                            if (isSpeaking) {
                                Surface(
                                    color = story.accent.copy(alpha = 0.92f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                ) {
                                    VoiceWaveBars(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                                }
                            }
                        }
                    }

                    // KARAOKE SYNCHRONIZED SUBTITLE CARD
                    BouncyCard(
                        containerColor = NoorWarmSurface,
                        lipColor = story.accent.copy(alpha = 0.35f),
                        cornerRadius = 24.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KaraokeText(
                                text = sentence,
                                highlightRange = spokenRange,
                                fallbackWordIndex = fallbackWordIdx,
                                highlightColor = story.accent,
                                isSpeaking = isSpeaking
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChunkyButton(
                                    text = language.pick("إعادة السرد", "Replay Voice"),
                                    onClick = { onSpeak(sentence, language.isArabic) },
                                    containerColor = story.accent,
                                    lipColor = story.accent.copy(alpha = 0.72f),
                                    leadingIcon = {
                                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                )
                            }
                        }
                    }

                    // Scene Navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentPage > 0) {
                            ChunkyButton(
                                text = language.pick("السابق", "Prev"),
                                onClick = {
                                    autoPlay = false
                                    onPlayPageTurn()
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
                                language.pick("تحدي القصة", "Story Quiz")
                            } else {
                                language.pick("المشهد التالي", "Next Scene")
                            },
                            onClick = {
                                autoPlay = false
                                onPlayPageTurn()
                                currentPage++
                            },
                            containerColor = story.accent,
                            lipColor = story.accent.copy(alpha = 0.75f),
                            leadingIcon = {
                                Icon(
                                    if (currentPage == story.pages.lastIndex) Icons.Rounded.Quiz else Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("story_next_button")
                        )
                    }
                }
            } else {
                // Interactive Story Quiz Stage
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NoorMascot(size = 76.dp)
                            Text(
                                text = language.pick("تحدي القصة الممتع", "Story Quiz Challenge"),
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
                                        language.pick("أحسنت يا بطل القصة!", "Amazing job, superstar reader!"),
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
                                Icon(
                                    imageVector = if (quizSolved && isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (quizSolved && isCorrect) Color.White else NoorOutline
                                )
                            }
                        }
                    }

                    if (quizSolved) {
                        ChunkyButton(
                            text = language.pick("استلم 10 نجوم", "Claim 10 Stars"),
                            onClick = onFinish,
                            containerColor = NoorMeadow,
                            lipColor = NoorMeadowDark,
                            leadingIcon = {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold)
                            },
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

@Composable
private fun VoiceWaveBars(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "wave")
    val p1 by inf.animateFloat(0.3f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val p2 by inf.animateFloat(1f, 0.25f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "b2")
    val p3 by inf.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b3")
    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(p1, p2, p3, p1 * 0.8f).forEach { h ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(h)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun KaraokeText(
    text: String,
    highlightRange: IntRange?,
    fallbackWordIndex: Int,
    highlightColor: Color,
    isSpeaking: Boolean
) {
    val annotated = remember(text, highlightRange, fallbackWordIndex, isSpeaking, highlightColor) {
        buildAnnotatedString {
            append(text)
            if (isSpeaking) {
                if (highlightRange != null && highlightRange.first >= 0 && highlightRange.last < text.length && highlightRange.last >= highlightRange.first) {
                    addStyle(
                        SpanStyle(
                            color = highlightColor,
                            background = highlightColor.copy(alpha = 0.16f),
                            fontWeight = FontWeight.ExtraBold
                        ),
                        start = highlightRange.first,
                        end = (highlightRange.last + 1).coerceAtMost(text.length)
                    )
                } else if (fallbackWordIndex >= 0) {
                    val words = text.split(" ")
                    var cursor = 0
                    words.forEachIndexed { idx, word ->
                        if (idx == fallbackWordIndex) {
                            addStyle(
                                SpanStyle(
                                    color = highlightColor,
                                    background = highlightColor.copy(alpha = 0.16f),
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                start = cursor,
                                end = (cursor + word.length).coerceAtMost(text.length)
                            )
                        }
                        cursor += word.length + 1
                    }
                }
            }
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.headlineMedium,
        color = NoorInk,
        textAlign = TextAlign.Center,
        lineHeight = 36.sp
    )
}

/**
 * Rich live animated Canvas scene effects layered directly on top of each storybook movie frame.
 */
@Composable
private fun StorySceneOverlay(
    storyId: String,
    pageIndex: Int,
    tapBursts: List<TapBurst>,
    subtleMode: Boolean,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "scene_fx")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "scene_time"
    )
    val sway by inf.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scene_sway"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val alphaFactor = if (subtleMode) 0.55f else 1f

        when (storyId) {
            "story_seed" -> {
                // Rotating warm golden sunbeams from top-left
                val sunCenter = Offset(w * 0.20f, h * 0.12f)
                repeat(5) { idx ->
                    rotate(degrees = idx * 24f + sway * 8f, pivot = sunCenter) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0x36FDE047).copy(alpha = 0.22f * alphaFactor), Color.Transparent)
                            ),
                            topLeft = Offset(sunCenter.x - 18f, sunCenter.y),
                            size = Size(36f, h * 0.95f)
                        )
                    }
                }
                // Falling shimmering raindrops (extra lush on rain page)
                val dropCount = if (pageIndex == 1 && !subtleMode) 22 else 8
                repeat(dropCount) { idx ->
                    val fx = ((idx * 73) % 100) / 100f
                    val fy = ((t * (1.2f + (idx % 3) * 0.2f) + idx * 0.17f) % 1f)
                    val x = fx * w
                    val y = fy * h
                    drawLine(
                        color = Color(0x99BAE6FD).copy(alpha = 0.65f * alphaFactor),
                        start = Offset(x, y),
                        end = Offset(x - 6f, y + 18f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
                // Two fluttering vector butterflies gliding gracefully
                repeat(2) { bIdx ->
                    val bx = ((t + bIdx * 0.45f) % 1f) * w * 1.1f - w * 0.05f
                    val by = h * (if (bIdx == 0) 0.34f else 0.56f) + sin((t * 4 * PI + bIdx * 2).toDouble()).toFloat() * 26f
                    val wingFlap = 0.55f + 0.45f * kotlin.math.abs(sin((t * 14 * PI + bIdx).toDouble()).toFloat())
                    val wingColor = if (bIdx == 0) Color(0xFFFDA4AF) else Color(0xFF93C5FD)
                    drawOval(
                        color = wingColor.copy(alpha = 0.88f * alphaFactor),
                        topLeft = Offset(bx - 16f * wingFlap, by - 12f),
                        size = Size(16f * wingFlap, 18f)
                    )
                    drawOval(
                        color = wingColor.copy(alpha = 0.88f * alphaFactor),
                        topLeft = Offset(bx, by - 12f),
                        size = Size(16f * wingFlap, 18f)
                    )
                    drawCircle(Color(0xFFFEF08A).copy(alpha = 0.8f * alphaFactor), 3f, Offset(bx - 18f, by + 10f))
                }
            }

            "story_space" -> {
                // Twinkling parallax starfield
                repeat(18) { idx ->
                    val sx = ((idx * 59 + 11) % 96) / 100f * w
                    val sy = ((idx * 37 + 7) % 88) / 100f * h
                    val pulse = 0.35f + 0.65f * kotlin.math.abs(sin((t * 2 * PI + idx * 0.8).toDouble()).toFloat())
                    drawSparkleStar(
                        center = Offset(sx, sy),
                        radius = (5f + (idx % 3) * 4f) * pulse,
                        color = Color(0xFFFEF08A).copy(alpha = 0.85f * pulse * alphaFactor)
                    )
                }
                // Animated gliding mini rocket & glowing flame trail
                if (!subtleMode) {
                    val rx = w * (0.12f + t * 0.78f)
                    val ry = h * (0.68f - t * 0.42f) + sin((t * 6 * PI).toDouble()).toFloat() * 10f
                    // Glowing exhaust dust trail
                    repeat(5) { d ->
                        val dx = rx - (d + 1) * 14f
                        val dy = ry + (d + 1) * 7f
                        drawCircle(
                            color = NoorGold.copy(alpha = (0.65f - d * 0.12f).coerceAtLeast(0.05f)),
                            radius = (9f - d * 1.4f).coerceAtLeast(2f),
                            center = Offset(dx, dy)
                        )
                    }
                    rotate(degrees = 62f, pivot = Offset(rx, ry)) {
                        drawOval(NoorCoral, Offset(rx - 12f, ry - 22f), Size(24f, 44f))
                        drawCircle(Color.White, 6f, Offset(rx, ry - 6f))
                        drawCircle(NoorOcean, 3.5f, Offset(rx, ry - 6f))
                    }
                }
            }

            else -> {
                // story_rabbit: drifting pink apple blossoms + warm sunlit orbs
                repeat(14) { idx ->
                    val px = (((idx * 67) % 100) / 100f * w + sway * 24f + t * 65f) % w
                    val py = ((t * (0.55f + (idx % 3) * 0.15f) + idx * 0.19f) % 1.05f) * h
                    rotate(degrees = t * 180f + idx * 35f, pivot = Offset(px, py)) {
                        drawOval(
                            color = Color(0xFFFBCFE8).copy(alpha = 0.85f * alphaFactor),
                            topLeft = Offset(px - 8f, py - 4f),
                            size = Size(16f, 9f)
                        )
                    }
                }
                // Warm floating golden light motes
                repeat(7) { idx ->
                    val mx = ((idx * 43 + 15) % 90) / 100f * w
                    val my = h * 0.78f - ((t + idx * 0.14f) % 1f) * h * 0.6f
                    drawCircle(
                        color = Color(0x55FEF08A).copy(alpha = 0.45f * alphaFactor),
                        radius = 10f + (idx % 3) * 5f,
                        center = Offset(mx, my)
                    )
                }
            }
        }

        // Interactive touch sparkle bursts!
        val now = System.currentTimeMillis()
        tapBursts.forEach { burst ->
            val age = ((now - burst.createdAt) / 850f).coerceIn(0f, 1f)
            val burstAlpha = (1f - age).coerceIn(0f, 1f)
            repeat(6) { k ->
                val angle = k * (PI / 3.0)
                val dist = age * 95f
                val px = burst.x + (cos(angle) * dist).toFloat()
                val py = burst.y + (sin(angle) * dist).toFloat()
                drawSparkleStar(
                    center = Offset(px, py),
                    radius = (14f * (1f - age * 0.4f)).coerceAtLeast(4f),
                    color = if (k % 2 == 0) NoorGold.copy(alpha = burstAlpha) else Color.White.copy(alpha = burstAlpha)
                )
            }
        }
    }
}
