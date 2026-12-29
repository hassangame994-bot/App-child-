package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.GeminiTtsState
import com.example.core.StoryVoicePersona
import com.example.data.AiStoryGenState
import com.example.data.CurriculumContent
import com.example.data.local.AiStoryEntity
import com.example.model.AppLanguage
import com.example.model.StoryBook
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import org.json.JSONArray
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class TapBurst(
    val x: Float,
    val y: Float,
    val createdAt: Long
)

private data class TheaterStory(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val accent: Color,
    val pages: List<TheaterPage>,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val isAiGenerated: Boolean = false
)

private data class TheaterPage(
    val text: String,
    val sceneKey: String?,
    val emotionHint: String
)

private fun StoryBook.toTheaterStory(lang: AppLanguage): TheaterStory = TheaterStory(
    id = id,
    title = lang.pick(titleAr, titleEn),
    subtitle = lang.pick(subtitleAr, subtitleEn),
    category = lang.pick(categoryAr, categoryEn),
    accent = accent,
    pages = pages.map {
        TheaterPage(
            text = lang.pick(it.textAr, it.textEn),
            sceneKey = null,
            emotionHint = "warm, joyful, expressive children's storyteller"
        )
    },
    quizQuestion = lang.pick(quizQuestionAr, quizQuestionEn),
    quizOptions = if (lang.isArabic) quizOptionsAr else quizOptionsEn,
    correctOptionIndex = correctOptionIndex
)

private fun AiStoryEntity.toTheaterStory(): TheaterStory {
    val texts = parseStringArray(pageTextsJson)
    val scenes = parseStringArray(sceneKeysJson)
    val emotions = parseStringArray(emotionHintsJson)
    val opts = parseStringArray(quizOptionsJson)
    return TheaterStory(
        id = storyId,
        title = title,
        subtitle = subtitle,
        category = category,
        accent = Color(0xFF7C3AED),
        pages = texts.mapIndexed { idx, txt ->
            TheaterPage(
                text = txt,
                sceneKey = scenes.getOrNull(idx),
                emotionHint = emotions.getOrNull(idx) ?: "warm joyful storyteller"
            )
        },
        quizQuestion = quizQuestion,
        quizOptions = opts,
        correctOptionIndex = correctOptionIndex.coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
        isAiGenerated = true
    )
}

private fun parseStringArray(json: String): List<String> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { arr.optString(it) }
} catch (_: Throwable) {
    emptyList()
}

@Composable
fun StoriesScreen(
    language: AppLanguage,
    isSpeaking: Boolean,
    spokenRange: IntRange?,
    slowNarration: Boolean,
    geminiTtsState: GeminiTtsState,
    storyVoicePersona: StoryVoicePersona,
    aiStories: List<AiStoryEntity>,
    aiStoryGenState: AiStoryGenState,
    childName: String,
    onSelectVoice: (StoryVoicePersona) -> Unit,
    onSpeakStoryExpressive: (text: String, isArabic: Boolean, emotionHint: String, onComplete: (() -> Unit)?) -> Unit,
    onGenerateAiStory: (themeKey: String, onCreated: (AiStoryEntity) -> Unit) -> Unit,
    onDeleteAiStory: (String) -> Unit,
    onClearAiStoryError: () -> Unit,
    onToggleSlowNarration: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onPlayPageTurn: () -> Unit,
    onStoryFinished: (storyId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStory by remember { mutableStateOf<TheaterStory?>(null) }
    var selectedThemeKey by remember { mutableStateOf("mom") }

    if (activeStory != null) {
        AnimatedStoryTheater(
            story = activeStory!!,
            language = language,
            isDeviceSpeaking = isSpeaking,
            geminiTtsState = geminiTtsState,
            selectedPersona = storyVoicePersona,
            onSelectVoice = onSelectVoice,
            onSpeakExpressive = onSpeakStoryExpressive,
            onSpeakDeviceFallback = onSpeak,
            onStopAllAudio = onStopSpeaking,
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

    val themeChips = listOf(
        Triple("mom", language.pick("برّ ماما وبابا", "Mom & Dad"), Icons.Rounded.Favorite),
        Triple("honesty", language.pick("الصدق والأمانة", "Honesty"), Icons.Rounded.Verified),
        Triple("animals", language.pick("الرفق بالحيوان", "Kind to Animals"), Icons.Rounded.Pets),
        Triple("curious", language.pick("تفكير وأسئلة ذكية", "Curious Mind"), Icons.Rounded.Psychology),
        Triple("bedtime", language.pick("قبل النوم", "Bedtime"), Icons.Rounded.Bedtime),
        Triple("adventure", language.pick("مغامرات", "Adventure"), Icons.Rounded.Explore)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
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
                        text = language.pick("مسرح القصص المصوّرة", "Animated Story Theater"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick(
                            "بصوت Gemini الواقعي الدافئ • لوحات متغيرة • قصص بالذكاء الاصطناعي",
                            "Expressive Gemini voice • Rich changing art • Infinite AI stories"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorTealDark
                    )
                }
            }
        }

        // AI STORY CREATOR STUDIO CARD
        item {
            BouncyCard(
                containerColor = Color(0xFFF3E8FF),
                lipColor = Color(0xFF7C3AED).copy(alpha = 0.55f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7C3AED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NoorGold, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = language.pick("اصنع قصة جديدة لـ $childName!", "Create a New Story for $childName!"),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF4C1D95),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.pick("تتغير كل مرة بمشاهد ورسومات جديدة", "Fresh custom story with changing scenes every time"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        themeChips.forEach { (key, label, icon) ->
                            val picked = selectedThemeKey == key
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    selectedThemeKey = key
                                    onClearAiStoryError()
                                },
                                leadingIcon = {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                label = { Text(label, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    when (aiStoryGenState) {
                        is AiStoryGenState.Loading -> {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp, color = Color(0xFF7C3AED))
                                    Text(
                                        text = language.pick("جاري تأليف قصة جديدة مشوّقة بالذكاء الاصطناعي...", "Writing a brand-new heartwarming story..."),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF4C1D95),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        is AiStoryGenState.Error -> {
                            Surface(
                                color = Color(0xFFFFE4E6),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiStoryGenState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF9F1239),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        else -> {}
                    }

                    ChunkyButton(
                        text = if (aiStoryGenState is AiStoryGenState.Loading) {
                            language.pick("جاري التأليف...", "Creating...")
                        } else {
                            language.pick("ألّف قصة جديدة الآن!", "Generate Brand-New Story!")
                        },
                        enabled = aiStoryGenState !is AiStoryGenState.Loading,
                        onClick = {
                            onPlaySparkle()
                            onGenerateAiStory(selectedThemeKey) { createdEntity ->
                                activeStory = createdEntity.toTheaterStory()
                            }
                        },
                        containerColor = Color(0xFF7C3AED),
                        lipColor = Color(0xFF5B21B6),
                        leadingIcon = {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NoorGold)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("generate_ai_story_button")
                    )
                }
            }
        }

        // Saved AI-Generated Stories Shelf
        if (aiStories.isNotEmpty()) {
            item {
                Text(
                    text = language.pick("قصصك المبتكرة بالذكاء الاصطناعي (${aiStories.size})", "Your AI-Created Stories (${aiStories.size})"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF4C1D95),
                    fontWeight = FontWeight.ExtraBold
                )
            }
            items(aiStories, key = { it.storyId }) { entity ->
                val theater = remember(entity.storyId) { entity.toTheaterStory() }
                val coverRes = storybookDrawableForKey(theater.pages.firstOrNull()?.sceneKey ?: "home")
                BouncyCard(
                    containerColor = NoorWarmSurface,
                    lipColor = Color(0xFF7C3AED).copy(alpha = 0.45f),
                    cornerRadius = 24.dp,
                    lipHeight = 5.dp,
                    onClick = {
                        onPlayPageTurn()
                        activeStory = theater
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) painterResource(coverRes) else null
                        AsyncImage(
                            model = coverRes,
                            contentDescription = theater.title,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = theater.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = NoorInk,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                text = theater.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted,
                                maxLines = 2
                            )
                        }
                        IconButton(onClick = { onDeleteAiStory(entity.storyId) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = language.pick("حذف", "Delete"), tint = NoorRose)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = language.pick("مكتبة القصص المصوّرة (${CurriculumContent.stories.size})", "Illustrated Story Library (${CurriculumContent.stories.size})"),
                style = MaterialTheme.typography.titleLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(CurriculumContent.stories, key = { it.id }) { story ->
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = story.accent.copy(alpha = 0.45f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                onClick = {
                    onPlayPageTurn()
                    activeStory = story.toTheaterStory(language)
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
                        val previewPainter = if (LocalInspectionMode.current) painterResource(story.coverRes) else null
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
                                .height(68.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent))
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
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Surface(color = Color.Black.copy(alpha = 0.56f), shape = CircleShape) {
                                Text(
                                    text = language.pick("${story.durationMin} د", "${story.durationMin} min"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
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
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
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
                }
            }
        }
    }
}

@Composable
private fun AnimatedStoryTheater(
    story: TheaterStory,
    language: AppLanguage,
    isDeviceSpeaking: Boolean,
    geminiTtsState: GeminiTtsState,
    selectedPersona: StoryVoicePersona,
    onSelectVoice: (StoryVoicePersona) -> Unit,
    onSpeakExpressive: (String, Boolean, String, (() -> Unit)?) -> Unit,
    onSpeakDeviceFallback: (String, Boolean) -> Unit,
    onStopAllAudio: () -> Unit,
    onPlaySparkle: () -> Unit,
    onPlayPageTurn: () -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val totalSteps = story.pages.size + 1
    var currentPage by remember { mutableIntStateOf(0) }
    var autoAdvance by remember { mutableStateOf(true) }
    var quizSolved by remember { mutableStateOf(false) }
    val isQuizPage = currentPage >= story.pages.size
    val isAnySpeaking = geminiTtsState is GeminiTtsState.Playing || isDeviceSpeaking

    val tapBursts = remember { mutableStateListOf<TapBurst>() }

    // Trigger expressive Gemini TTS voice automatically when entering each page!
    LaunchedEffect(currentPage, story.id, language, selectedPersona) {
        if (!isQuizPage && autoAdvance) {
            val page = story.pages[currentPage]
            onSpeakExpressive(page.text, language.isArabic, page.emotionHint) {
                if (autoAdvance && currentPage < story.pages.size) {
                    onPlayPageTurn()
                    currentPage++
                }
            }
        }
    }

    LaunchedEffect(tapBursts.size) {
        if (tapBursts.isNotEmpty()) {
            delay(900L)
            val now = System.currentTimeMillis()
            tapBursts.removeAll { now - it.createdAt > 850L }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Theater Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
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
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NoorWarmSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                    }
                }
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            Surface(
                onClick = {
                    autoAdvance = !autoAdvance
                    if (!autoAdvance) onStopAllAudio()
                },
                color = if (autoAdvance) story.accent else NoorSoftLemon,
                shape = CircleShape,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        if (autoAdvance) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (autoAdvance) Color.White else NoorGoldDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = language.pick(if (autoAdvance) "تلقائي" else "متوقف", if (autoAdvance) "Auto" else "Paused"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (autoAdvance) Color.White else NoorGoldDark
                    )
                }
            }
        }

        // Voice Persona Selector (4 Expressive Free Gemini TTS Voices!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = NoorSoftMint, shape = CircleShape) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = NoorTealDark, modifier = Modifier.size(15.dp))
                    Text(
                        text = language.pick("صوت Gemini:", "Voice:"),
                        style = MaterialTheme.typography.labelMedium,
                        color = NoorTealDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            StoryVoicePersona.entries.forEach { persona ->
                val picked = persona == selectedPersona
                FilterChip(
                    selected = picked,
                    onClick = { onSelectVoice(persona) },
                    label = { Text(language.pick(persona.labelAr, persona.labelEn)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        // Progress dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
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

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // FULL-BLEED PAINTERLY ANIMATED STORY STAGE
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
                            MultiSceneStoryStage(
                                storyId = story.id,
                                pageIndex = currentPage,
                                explicitSceneKey = page.sceneKey,
                                isNarrating = isAnySpeaking,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Touch-reactive sparkle burst overlay
                            if (tapBursts.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val now = System.currentTimeMillis()
                                    tapBursts.forEach { burst ->
                                        val progress = ((now - burst.createdAt) / 850f).coerceIn(0f, 1f)
                                        repeat(8) { k ->
                                            val ang = k * (2 * PI / 8)
                                            val dist = 16f + progress * 90f
                                            val pt = Offset(
                                                burst.x + (cos(ang) * dist).toFloat(),
                                                burst.y + (sin(ang) * dist).toFloat()
                                            )
                                            drawSparkleStar(pt, 14f * (1f - progress * 0.65f), NoorGold.copy(alpha = 1f - progress))
                                        }
                                    }
                                }
                            }

                            Surface(
                                color = Color.Black.copy(alpha = 0.50f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = language.pick(
                                        "لوحة \u200E${currentPage + 1}/${story.pages.size}\u200E • المس للنجوم",
                                        "Scene \u200E${currentPage + 1}/${story.pages.size}\u200E • Tap for magic"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            if (geminiTtsState is GeminiTtsState.Synthesizing || isAnySpeaking) {
                                Surface(
                                    color = story.accent.copy(alpha = 0.92f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                ) {
                                    if (geminiTtsState is GeminiTtsState.Synthesizing) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color.White)
                                            Text(
                                                text = language.pick("تحضير الصوت...", "Voicing..."),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    } else {
                                        VoiceWaveBars(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Narration Text Card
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
                            Text(
                                text = page.text,
                                style = MaterialTheme.typography.headlineSmall,
                                color = NoorInk,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 36.sp
                            )

                            AnimatedVisibility(visible = geminiTtsState is GeminiTtsState.Error) {
                                val errText = (geminiTtsState as? GeminiTtsState.Error)?.message.orEmpty()
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(color = Color(0xFFFFE4E6), shape = RoundedCornerShape(14.dp)) {
                                        Text(
                                            text = errText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF9F1239),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                    TextButton(
                                        onClick = { onSpeakDeviceFallback(page.text, language.isArabic) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(language.pick("تشغيل بصوت الجهاز (أوفلاين)", "Play Offline Device Voice"))
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ChunkyButton(
                                    text = if (isAnySpeaking) {
                                        language.pick("إيقاف الصوت", "Stop")
                                    } else {
                                        language.pick("اقرأ بصوت Gemini", "Read Aloud")
                                    },
                                    onClick = {
                                        if (isAnySpeaking) {
                                            autoAdvance = false
                                            onStopAllAudio()
                                        } else {
                                            onSpeakExpressive(page.text, language.isArabic, page.emotionHint, null)
                                        }
                                    },
                                    containerColor = story.accent,
                                    lipColor = story.accent.copy(alpha = 0.72f),
                                    leadingIcon = {
                                        Icon(
                                            if (isAnySpeaking) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Page navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentPage > 0) {
                            ChunkyButton(
                                text = language.pick("السابق", "Prev"),
                                onClick = {
                                    onStopAllAudio()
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
                                onStopAllAudio()
                                onPlayPageTurn()
                                currentPage++
                            },
                            containerColor = story.accent,
                            lipColor = story.accent.copy(alpha = 0.75f),
                            leadingIcon = {
                                Icon(
                                    if (currentPage == story.pages.lastIndex) Icons.Rounded.Quiz else Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("story_next_button")
                        )
                    }
                }
            } else {
                // Interactive Story Quiz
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
                                color = NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = story.quizQuestion,
                                style = MaterialTheme.typography.titleLarge,
                                color = NoorInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    story.quizOptions.forEachIndexed { idx, opt ->
                        val isCorrect = idx == story.correctOptionIndex
                        BouncyCard(
                            containerColor = if (quizSolved && isCorrect) NoorMeadow else NoorWarmSurface,
                            lipColor = if (quizSolved && isCorrect) NoorMeadowDark else NoorOutline,
                            cornerRadius = 22.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (isCorrect) {
                                    quizSolved = true
                                    onPlaySparkle()
                                    onSpeakExpressive(
                                        language.pick("ما شاء الله يا بطل القصة! إجابة رائعة!", "MashaAllah, awesome reading!"),
                                        language.isArabic,
                                        "excited joyful proud",
                                        null
                                    )
                                } else {
                                    onSpeakDeviceFallback(
                                        language.pick("حاول مرة أخرى يا بطل!", "Try again!"),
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
                                    color = if (quizSolved && isCorrect) Color.White else NoorInk,
                                    fontWeight = FontWeight.Bold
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
                            leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold) },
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
