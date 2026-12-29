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
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class TapBurst(val x: Float, val y: Float, val createdAt: Long)

private data class TheaterPage(
    val text: String,
    val sceneKey: String,
    val emotionHint: String,
    val magicWordAr: String,
    val magicWordEn: String,
    val parentPrompt: String
)

private data class TheaterChoice(
    val afterPageIndex: Int,
    val question: String,
    val goodOption: String,
    val hastyOption: String,
    val goodFeedback: String,
    val hastyHint: String
)

private data class TheaterQuiz(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int
)

private data class TheaterStory(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val accent: Color,
    val pages: List<TheaterPage>,
    val choice: TheaterChoice?,
    val quizzes: List<TheaterQuiz>,
    val isAiGenerated: Boolean = false
)

private fun StoryBook.toTheaterStory(lang: AppLanguage): TheaterStory {
    val qList = mutableListOf(
        TheaterQuiz(
            question = lang.pick(quizQuestionAr, quizQuestionEn),
            options = if (lang.isArabic) quizOptionsAr else quizOptionsEn,
            correctOptionIndex = correctOptionIndex
        )
    )
    extraQuiz?.let { eq ->
        qList.add(
            TheaterQuiz(
                question = lang.pick(eq.questionAr, eq.questionEn),
                options = if (lang.isArabic) eq.optionsAr else eq.optionsEn,
                correctOptionIndex = eq.correctOptionIndex
            )
        )
    }
    return TheaterStory(
        id = id,
        title = lang.pick(titleAr, titleEn),
        subtitle = lang.pick(subtitleAr, subtitleEn),
        category = lang.pick(categoryAr, categoryEn),
        accent = accent,
        pages = pages.map {
            TheaterPage(
                text = lang.pick(it.textAr, it.textEn),
                sceneKey = it.sceneKey,
                emotionHint = it.emotionHint,
                magicWordAr = it.magicWordAr,
                magicWordEn = it.magicWordEn,
                parentPrompt = lang.pick(it.parentPromptAr, it.parentPromptEn)
            )
        },
        choice = choice?.let {
            TheaterChoice(
                afterPageIndex = it.afterPageIndex,
                question = lang.pick(it.questionAr, it.questionEn),
                goodOption = lang.pick(it.goodOptionAr, it.goodOptionEn),
                hastyOption = lang.pick(it.hastyOptionAr, it.hastyOptionEn),
                goodFeedback = lang.pick(it.goodFeedbackAr, it.goodFeedbackEn),
                hastyHint = lang.pick(it.hastyHintAr, it.hastyHintEn)
            )
        },
        quizzes = qList
    )
}

private fun AiStoryEntity.toTheaterStory(): TheaterStory {
    val texts = parseStringArray(pageTextsJson)
    val scenes = parseStringArray(sceneKeysJson)
    val emotions = parseStringArray(emotionHintsJson)
    val magicAr = parseStringArray(magicWordsArJson)
    val magicEn = parseStringArray(magicWordsEnJson)
    val opts = parseStringArray(quizOptionsJson)

    val parsedChoice = if (choiceJson.isNotBlank()) {
        try {
            val c = JSONObject(choiceJson)
            TheaterChoice(
                afterPageIndex = c.optInt("afterPageIndex", 2).coerceIn(0, (texts.size - 1).coerceAtLeast(0)),
                question = c.optString("question"),
                goodOption = c.optString("goodOption"),
                hastyOption = c.optString("hastyOption"),
                goodFeedback = c.optString("goodFeedback"),
                hastyHint = c.optString("hastyHint")
            ).takeIf { it.question.isNotBlank() }
        } catch (_: Throwable) {
            null
        }
    } else null

    val quizzes = mutableListOf(
        TheaterQuiz(
            question = quizQuestion,
            options = opts,
            correctOptionIndex = correctOptionIndex.coerceIn(0, (opts.size - 1).coerceAtLeast(0))
        )
    )
    if (extraQuizJson.isNotBlank()) {
        try {
            val e = JSONObject(extraQuizJson)
            val eOpts = parseStringArray(e.optString("options", "[]"))
            val qText = e.optString("question")
            if (qText.isNotBlank() && eOpts.size >= 2) {
                quizzes.add(
                    TheaterQuiz(
                        question = qText,
                        options = eOpts,
                        correctOptionIndex = e.optInt("correctOptionIndex", 0).coerceIn(0, eOpts.lastIndex)
                    )
                )
            }
        } catch (_: Throwable) {
            // ignore optional extra quiz parse errors
        }
    }

    return TheaterStory(
        id = storyId,
        title = title,
        subtitle = subtitle,
        category = category,
        accent = Color(0xFF7C3AED),
        pages = texts.mapIndexed { idx, txt ->
            TheaterPage(
                text = txt,
                sceneKey = scenes.getOrNull(idx) ?: "oasis",
                emotionHint = emotions.getOrNull(idx) ?: "warm joyful storyteller",
                magicWordAr = magicAr.getOrNull(idx).orEmpty(),
                magicWordEn = magicEn.getOrNull(idx).orEmpty(),
                parentPrompt = ""
            )
        },
        choice = parsedChoice,
        quizzes = quizzes,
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
    onGenerateAiStory: (
        themeKey: String,
        heroNameOverride: String,
        companionKey: String,
        settingKey: String,
        ageGroup: String,
        onCreated: (AiStoryEntity) -> Unit
    ) -> Unit,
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
    var selectedCompanionKey by remember { mutableStateOf("bunny") }
    var selectedSettingKey by remember { mutableStateOf("oasis") }
    var selectedAgeGroup by remember { mutableStateOf("5-7") }
    var customHeroName by remember(childName) { mutableStateOf(childName) }
    var studioExpanded by remember { mutableStateOf(false) }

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
        Triple("animals", language.pick("الرفق بالحيوان", "Mercy"), Icons.Rounded.Pets),
        Triple("curious", language.pick("تفكير وأسئلة ذكية", "Curiosity"), Icons.Rounded.Psychology),
        Triple("bedtime", language.pick("قبل النوم", "Bedtime"), Icons.Rounded.Bedtime),
        Triple("adventure", language.pick("مغامرة مشوّقة", "Adventure"), Icons.Rounded.Explore)
    )

    val companionChips = listOf(
        "bunny" to language.pick("أرنب لطيف", "Bunny"),
        "kitten" to language.pick("قطة بيضاء", "Kitten"),
        "bluebird" to language.pick("عصفور أزرق", "Bluebird"),
        "lamb" to language.pick("حمل وديع", "Lamb"),
        "fawn" to language.pick("غزال صغير", "Fawn"),
        "whale" to language.pick("حوت أزرق", "Whale")
    )

    val settingChips = listOf(
        "oasis" to language.pick("الواحة", "Oasis"),
        "olive" to language.pick("بستان الزيتون", "Orchard"),
        "ark" to language.pick("السفينة", "Ark"),
        "sky" to language.pick("تحت النجوم", "Starry Sky"),
        "ocean" to language.pick("أعماق البحر", "Ocean"),
        "lantern" to language.pick("حديقة الفانوس", "Lantern Park"),
        "masjid" to language.pick("المسجد", "Masjid")
    )

    val ageChips = listOf(
        "2-4" to language.pick("٢–٤ سنوات", "2–4 yrs"),
        "5-7" to language.pick("٥–٧ سنوات", "5–7 yrs"),
        "8-10" to language.pick("٨–١٠ سنوات", "8–10 yrs")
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
                        text = language.pick("مسرح القصص التفاعلية", "Interactive Story Theater"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick(
                            "٩ لوحات فنية متناسقة • ٦ مشاهد + قرارات بطولية • صوت Gemini",
                            "9 cohesive painted worlds • 6 scenes + choices • Gemini voice"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorTealDark
                    )
                }
            }
        }

        // Creative AI Story Director Studio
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
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7C3AED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NoorGold, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = language.pick("استوديو تأليف القصص بالذكاء الاصطناعي", "AI Creative Story Studio"),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF4C1D95),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.pick(
                                    "قصة جديدة من ٦ مشاهد + قرار للبطل + كلمتين + اختبار مزدوج",
                                    "Fresh 6-scene tale with hero choice, vocabulary & double quiz"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NoorInkMuted
                            )
                        }
                        IconButton(
                            onClick = { studioExpanded = !studioExpanded },
                            modifier = Modifier.testTag("toggle_story_studio_options")
                        ) {
                            Icon(
                                if (studioExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.Tune,
                                contentDescription = language.pick("خيارات القصة", "Customize story"),
                                tint = Color(0xFF5B21B6)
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
                            FilterChip(
                                selected = selectedThemeKey == key,
                                onClick = {
                                    selectedThemeKey = key
                                    onClearAiStoryError()
                                },
                                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                label = { Text(label, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    AnimatedVisibility(visible = studioExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = customHeroName,
                                onValueChange = { customHeroName = it },
                                label = { Text(language.pick("اسم البطل في القصة", "Hero Name")) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = language.pick("الرفيق الصديق:", "Companion Friend:"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF4C1D95),
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                companionChips.forEach { (k, label) ->
                                    FilterChip(
                                        selected = selectedCompanionKey == k,
                                        onClick = { selectedCompanionKey = k },
                                        label = { Text(label) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }

                            Text(
                                text = language.pick("مكان المغامرة:", "Story World:"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF4C1D95),
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                settingChips.forEach { (k, label) ->
                                    FilterChip(
                                        selected = selectedSettingKey == k,
                                        onClick = { selectedSettingKey = k },
                                        label = { Text(label) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }

                            Text(
                                text = language.pick("العمر المناسب:", "Age Style:"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF4C1D95),
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ageChips.forEach { (k, label) ->
                                    FilterChip(
                                        selected = selectedAgeGroup == k,
                                        onClick = { selectedAgeGroup = k },
                                        label = { Text(label) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }
                        }
                    }

                    when (aiStoryGenState) {
                        is AiStoryGenState.Loading -> {
                            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp, color = Color(0xFF7C3AED))
                                    Text(
                                        text = language.pick("جاري تأليف مغامرة مبدعة من ٦ مشاهد...", "Writing a rich 6-scene interactive adventure..."),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF4C1D95),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        is AiStoryGenState.Error -> {
                            Surface(color = Color(0xFFFFE4E6), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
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
                            language.pick("اصنع قصتي الإبداعية الآن!", "Create My Interactive Story!")
                        },
                        enabled = aiStoryGenState !is AiStoryGenState.Loading,
                        onClick = {
                            onPlaySparkle()
                            onGenerateAiStory(
                                selectedThemeKey,
                                customHeroName,
                                selectedCompanionKey,
                                selectedSettingKey,
                                selectedAgeGroup
                            ) { createdEntity ->
                                activeStory = createdEntity.toTheaterStory()
                            }
                        },
                        containerColor = Color(0xFF7C3AED),
                        lipColor = Color(0xFF5B21B6),
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NoorGold) },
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
                val coverRes = storybookDrawableForKey(theater.pages.firstOrNull()?.sceneKey ?: "oasis")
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
                                .size(width = 88.dp, height = 70.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(theater.title, style = MaterialTheme.typography.titleMedium, color = NoorInk, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text(theater.subtitle, style = MaterialTheme.typography.bodySmall, color = NoorInkMuted, maxLines = 2)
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
                text = language.pick("مكتبة القصص التفاعلية (${CurriculumContent.stories.size})", "Interactive Story Library (${CurriculumContent.stories.size})"),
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
                            .aspectRatio(4f / 3f)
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
                                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.34f), Color.Transparent)))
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
                                    text = language.pick("${story.pages.size} مشاهد • ${story.durationMin} د", "${story.pages.size} scenes • ${story.durationMin}m"),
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
                                .size(56.dp)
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

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(language.pick(story.titleAr, story.titleEn), style = MaterialTheme.typography.titleLarge, color = NoorInk, fontWeight = FontWeight.ExtraBold)
                        Text(language.pick(story.subtitleAr, story.subtitleEn), style = MaterialTheme.typography.bodyMedium, color = NoorInkMuted)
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
    var listenedPages by remember(story.id) { mutableStateOf(setOf<Int>()) }
    var learnedWords by remember(story.id) { mutableStateOf(setOf<Int>()) }
    var choiceSolved by remember(story.id) { mutableStateOf(false) }
    var choiceFeedback by remember(story.id) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var currentQuizIdx by remember(story.id) { mutableIntStateOf(0) }
    var solvedQuizCount by remember(story.id) { mutableIntStateOf(0) }

    val isQuizPage = currentPage >= story.pages.size
    val isAnySpeaking = geminiTtsState is GeminiTtsState.Playing || isDeviceSpeaking
    val tapBursts = remember { mutableStateListOf<TapBurst>() }

    // Automatically start expressive Gemini TTS once per page so kids listen warmly!
    LaunchedEffect(currentPage, story.id, language, selectedPersona) {
        if (!isQuizPage && currentPage !in listenedPages) {
            val page = story.pages[currentPage]
            listenedPages = listenedPages + currentPage
            onSpeakExpressive(page.text, language.isArabic, page.emotionHint, null)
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
        // Clean Theater Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
            Column(modifier = Modifier.weight(1f)) {
                Text(story.title, style = MaterialTheme.typography.titleLarge, color = NoorInk, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text(
                    text = language.pick(
                        "كلمات تعلّمتها: \u200E${learnedWords.size}/${story.pages.size}\u200E",
                        "Magic words learned: \u200E${learnedWords.size}/${story.pages.size}\u200E"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = story.accent
                )
            }
        }

        // Expressive Voice Persona Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StoryVoicePersona.entries.forEach { persona ->
                FilterChip(
                    selected = persona == selectedPersona,
                    onClick = { onSelectVoice(persona) },
                    label = { Text(language.pick(persona.labelAr, persona.labelEn)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        // Progress dots
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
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
                val hasDecisionHere = story.choice != null && story.choice.afterPageIndex == currentPage
                val wordLearnedHere = currentPage in learnedWords || (page.magicWordAr.isBlank() && page.magicWordEn.isBlank())
                val canAdvance = wordLearnedHere && (!hasDecisionHere || choiceSolved)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // FULL-BLEED COHESIVE WATERCOLOR STAGE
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

                            if (tapBursts.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val now = System.currentTimeMillis()
                                    tapBursts.forEach { burst ->
                                        val progress = ((now - burst.createdAt) / 850f).coerceIn(0f, 1f)
                                        repeat(8) { k ->
                                            val ang = k * (2 * PI / 8)
                                            val dist = 16f + progress * 90f
                                            val pt = Offset(burst.x + (cos(ang) * dist).toFloat(), burst.y + (sin(ang) * dist).toFloat())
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
                                        "لوحة \u200E${currentPage + 1}/${story.pages.size}\u200E",
                                        "Scene \u200E${currentPage + 1}/${story.pages.size}\u200E"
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
                                            Text(language.pick("تحضير الصوت...", "Voicing..."), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }
                                    } else {
                                        VoiceWaveBars(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Narration + Interactive Magic Word Card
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
                                style = MaterialTheme.typography.titleLarge,
                                color = NoorInk,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 32.sp
                            )

                            // Tappable Magic Vocabulary Chip (ACTIVE mastery gate!)
                            if (page.magicWordAr.isNotBlank() || page.magicWordEn.isNotBlank()) {
                                val wordPicked = currentPage in learnedWords
                                Surface(
                                    onClick = {
                                        learnedWords = learnedWords + currentPage
                                        onPlaySparkle()
                                        onSpeakDeviceFallback(
                                            language.pick(page.magicWordAr, page.magicWordEn),
                                            language.isArabic
                                        )
                                    },
                                    color = if (wordPicked) NoorSoftMint else NoorSoftLemon,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .border(
                                            2.dp,
                                            if (wordPicked) NoorMeadow else NoorGoldDark.copy(alpha = 0.6f),
                                            RoundedCornerShape(18.dp)
                                        )
                                        .testTag("story_magic_word_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                if (wordPicked) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = if (wordPicked) NoorMeadowDark else NoorGoldDark
                                            )
                                            Column {
                                                Text(
                                                    text = language.pick("كلمة القصة — المس لتسمعها وتجمعها:", "Magic Word — Tap to hear & collect:"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NoorInkMuted
                                                )
                                                Text(
                                                    text = "${page.magicWordAr}  •  ${page.magicWordEn}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = NoorInk,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = story.accent)
                                    }
                                }
                            }

                            AnimatedVisibility(visible = geminiTtsState is GeminiTtsState.Error) {
                                val errText = (geminiTtsState as? GeminiTtsState.Error)?.message.orEmpty()
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(color = Color(0xFFFFE4E6), shape = RoundedCornerShape(14.dp)) {
                                        Text(errText, style = MaterialTheme.typography.labelMedium, color = Color(0xFF9F1239), textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp))
                                    }
                                    TextButton(
                                        onClick = { onSpeakDeviceFallback(page.text, language.isArabic) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(language.pick("تشغيل بصوت الجهاز (أوفلاين)", "Play Offline Voice"))
                                    }
                                }
                            }

                            ChunkyButton(
                                text = if (isAnySpeaking) language.pick("إيقاف الصوت", "Stop") else language.pick("أعد القراءة بصوت Gemini", "Read Aloud"),
                                onClick = {
                                    if (isAnySpeaking) {
                                        onStopAllAudio()
                                    } else {
                                        onSpeakExpressive(page.text, language.isArabic, page.emotionHint, null)
                                    }
                                },
                                containerColor = story.accent,
                                lipColor = story.accent.copy(alpha = 0.72f),
                                leadingIcon = {
                                    Icon(if (isAnySpeaking) Icons.Rounded.Stop else Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White)
                                }
                            )
                        }
                    }

                    // Dialogic Parent/Child Tip
                    if (page.parentPrompt.isNotBlank()) {
                        Surface(
                            color = NoorSoftSky,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, tint = NoorOceanDark)
                                Text(
                                    text = language.pick("فكّر وناقش: ${page.parentPrompt}", "Think & talk: ${page.parentPrompt}"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NoorOceanDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Mid-Story Hero Choice Dilemma (MUST answer right to continue!)
                    if (hasDecisionHere && story.choice != null) {
                        val decision = story.choice
                        BouncyCard(
                            containerColor = Color(0xFFFFF7ED),
                            lipColor = NoorCoral.copy(alpha = 0.55f),
                            cornerRadius = 24.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Psychology, contentDescription = null, tint = NoorCoralDark)
                                    Text(
                                        text = language.pick("قرار البطل!", "Hero Decision!"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NoorCoralDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(decision.question, style = MaterialTheme.typography.titleMedium, color = NoorInk, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                ChunkyButton(
                                    text = decision.goodOption,
                                    onClick = {
                                        choiceSolved = true
                                        choiceFeedback = true to decision.goodFeedback
                                        onPlaySparkle()
                                        onSpeakDeviceFallback(decision.goodFeedback, language.isArabic)
                                    },
                                    containerColor = if (choiceSolved) NoorMeadow else NoorTeal,
                                    lipColor = if (choiceSolved) NoorMeadowDark else NoorTealDark,
                                    modifier = Modifier.fillMaxWidth().testTag("story_choice_good")
                                )
                                if (!choiceSolved) {
                                    ChunkyButton(
                                        text = decision.hastyOption,
                                        onClick = {
                                            choiceFeedback = false to decision.hastyHint
                                            onSpeakDeviceFallback(decision.hastyHint, language.isArabic)
                                        },
                                        containerColor = NoorWarmSurface,
                                        lipColor = NoorOutline,
                                        contentColor = NoorInk,
                                        modifier = Modifier.fillMaxWidth().testTag("story_choice_hasty")
                                    )
                                }
                                choiceFeedback?.let { (good, msg) ->
                                    Surface(
                                        color = if (good) NoorSoftMint else NoorSoftPeach,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            msg,
                                            color = if (good) NoorMeadowDark else NoorCoralDark,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Page Navigation — GATED behind active participation!
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            text = when {
                                !wordLearnedHere -> language.pick("المس كلمة القصة أولاً", "Tap Magic Word First")
                                hasDecisionHere && !choiceSolved -> language.pick("أجب على قرار البطل", "Make Hero Choice")
                                currentPage == story.pages.lastIndex -> language.pick("الاختبار النهائي", "Final Quiz")
                                else -> language.pick("المشهد التالي", "Next Scene")
                            },
                            onClick = {
                                if (canAdvance) {
                                    onStopAllAudio()
                                    onPlayPageTurn()
                                    currentPage++
                                } else {
                                    onSpeakDeviceFallback(
                                        if (!wordLearnedHere) language.pick("المس كلمة القصة لتتعلمها وتفتح المشهد التالي!", "Tap the Magic Word first!")
                                        else language.pick("فكّر واختر قرار البطل أولاً!", "Choose the hero decision first!"),
                                        language.isArabic
                                    )
                                }
                            },
                            containerColor = if (canAdvance) story.accent else Color(0xFFCFC6BC),
                            lipColor = if (canAdvance) story.accent.copy(alpha = 0.75f) else Color(0xFFA89F95),
                            leadingIcon = {
                                Icon(
                                    when {
                                        !canAdvance -> Icons.Rounded.Lock
                                        currentPage == story.pages.lastIndex -> Icons.Rounded.Quiz
                                        else -> Icons.AutoMirrored.Rounded.ArrowForward
                                    },
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("story_next_button")
                        )
                    }
                }
            } else {
                // Multi-Question Story Mastery Quiz
                val activeQuiz = story.quizzes[currentQuizIdx.coerceIn(0, story.quizzes.lastIndex)]
                val allQuizzesDone = solvedQuizCount >= story.quizzes.size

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
                            Surface(color = NoorGold, shape = CircleShape) {
                                Text(
                                    text = language.pick(
                                        "سؤال \u200E${(currentQuizIdx + 1).coerceAtMost(story.quizzes.size)}/${story.quizzes.size}\u200E",
                                        "Question \u200E${(currentQuizIdx + 1).coerceAtMost(story.quizzes.size)}/${story.quizzes.size}\u200E"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF7C2D12),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(activeQuiz.question, style = MaterialTheme.typography.titleLarge, color = NoorInk, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        }
                    }

                    activeQuiz.options.forEachIndexed { idx, opt ->
                        val isCorrect = idx == activeQuiz.correctOptionIndex
                        val markedDone = allQuizzesDone && isCorrect
                        BouncyCard(
                            containerColor = if (markedDone) NoorMeadow else NoorWarmSurface,
                            lipColor = if (markedDone) NoorMeadowDark else NoorOutline,
                            cornerRadius = 22.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (isCorrect) {
                                    onPlaySparkle()
                                    if (currentQuizIdx < story.quizzes.lastIndex) {
                                        solvedQuizCount = currentQuizIdx + 1
                                        currentQuizIdx++
                                        onSpeakDeviceFallback(language.pick("رائع! الآن السؤال الثاني!", "Great! Now question two!"), language.isArabic)
                                    } else {
                                        solvedQuizCount = story.quizzes.size
                                        onSpeakExpressive(
                                            language.pick("ما شاء الله يا بطل القصة! أتقنت القصة كلها!", "MashaAllah! You mastered the whole story!"),
                                            language.isArabic,
                                            "excited joyful proud",
                                            null
                                        )
                                    }
                                } else {
                                    onSpeakDeviceFallback(language.pick("فكّر جيداً وحاول مرة أخرى!", "Think carefully and try again!"), language.isArabic)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("story_quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(opt, style = MaterialTheme.typography.titleMedium, color = if (markedDone) Color.White else NoorInk, fontWeight = FontWeight.Bold)
                                Icon(
                                    imageVector = if (markedDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (markedDone) Color.White else NoorOutline
                                )
                            }
                        }
                    }

                    if (allQuizzesDone) {
                        ChunkyButton(
                            text = language.pick("أنهيت القصة بتميز — استلم 15 نجمة!", "Claim 15 Stars!"),
                            onClick = onFinish,
                            containerColor = NoorMeadow,
                            lipColor = NoorMeadowDark,
                            leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold) },
                            modifier = Modifier.fillMaxWidth().testTag("story_claim_button")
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
