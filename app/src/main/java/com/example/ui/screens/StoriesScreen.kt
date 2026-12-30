package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.GeminiTtsState
import com.example.core.StoryVoicePersona
import com.example.data.*
import com.example.data.local.AiStoryEntity
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * Curated Video Stories Hub:
 * Displays 20 diverse moral, animal, parent, and science kids' video stories
 * plus all 22 Prophet story videos (42 stories total!), each with an embedded
 * YouTube player or safe launcher, full narrated story summary, and age-tiered
 * comprehension quizzes tailored to the active child's exact age.
 */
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
    childAge: Int = 6,
    onSelectVoice: (StoryVoicePersona) -> Unit,
    onSpeakStoryExpressive: (String, Boolean, String, (() -> Unit)?) -> Unit,
    onGenerateAiStory: (String, String, String, String, String, (AiStoryEntity) -> Unit) -> Unit,
    onDeleteAiStory: (String) -> Unit,
    onClearAiStoryError: () -> Unit,
    onToggleSlowNarration: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onPlayPageTurn: () -> Unit,
    onStoryFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = remember(childAge) { AgeTier.forAge(childAge) }
    var activeStory by remember { mutableStateOf<VideoStoryItem?>(null) }
    var selectedCategory by remember { mutableStateOf(VideoStoryCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var completedIds by remember { mutableStateOf(setOf<String>()) }

    if (activeStory != null) {
        VideoStoryDetailScreen(
            story = activeStory!!,
            childAge = childAge,
            language = language,
            onSpeak = onSpeak,
            onStopSpeaking = onStopSpeaking,
            onPlaySparkle = onPlaySparkle,
            onCompleted = {
                completedIds = completedIds + activeStory!!.id
                onStoryFinished()
                activeStory = null
            },
            onBack = {
                onStopSpeaking()
                activeStory = null
            },
            modifier = modifier
        )
        return
    }

    val filteredStories = remember(selectedCategory, searchQuery) {
        VideoStoriesCatalog.allStories.filter { item ->
            val matchesCat = selectedCategory == VideoStoryCategory.ALL || item.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.titleAr.contains(q, ignoreCase = true) ||
                item.titleEn.contains(q, ignoreCase = true) ||
                item.summaryAr.contains(q, ignoreCase = true) ||
                item.lessonAr.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    val isBedtime = LocalBedtimeMode.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Header Banner showing total 53 videos & child's Age Tier quiz level
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(NoorCoral, NoorGoldDark)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.SmartDisplay,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = language.pick("مكتبة فيديوهات القصص (${VideoStoriesCatalog.allStories.size})", "Video Story Library (${VideoStoriesCatalog.allStories.size})"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.pick(
                                    "٢٠ قصة قيم وتربية + ٢٢ قصة من قصص الأنبياء باختبارات لكل عمر",
                                    "20 moral tales + 22 Prophet videos with age-matched quizzes"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.94f)
                            )
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.20f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = NoorGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = language.pick(
                                    "اختبارات القصة مناسبة لـ $childName (${childAge} سنوات • ${tier.titleAr})",
                                    "Quizzes tailored for $childName ($childAge yrs • ${tier.titleEn})"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (isBedtime) {
            item {
                Surface(
                    color = Color(0xFF1F2937),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NoorGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .testTag("stories_bedtime_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = NoorGold, modifier = Modifier.size(26.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = language.pick("وضع السكينة قبل النوم مفعّل", "Bedtime Calm Mode Active"),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFFFF8DC),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.pick(
                                    "إضاءة هادئة ونطق دافئ بطيء بدون موسيقى",
                                    "Soft warm colors & gentle narration with zero music"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }

        // Clean Search Field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        language.pick("ابحث عن قصة أو نبي...", "Search a story or prophet..."),
                        color = NoorInkMuted
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NoorCoral) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = language.pick("مسح", "Clear"), tint = NoorInkMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NoorWarmSurface,
                    unfocusedContainerColor = NoorWarmSurface,
                    focusedBorderColor = NoorCoral,
                    unfocusedBorderColor = NoorOutline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_stories_search")
            )
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VideoStoryCategory.entries.forEach { cat ->
                    val selected = selectedCategory == cat
                    val count = if (cat == VideoStoryCategory.ALL) VideoStoriesCatalog.allStories.size
                    else VideoStoriesCatalog.allStories.count { it.category == cat }

                    Surface(
                        onClick = {
                            onPlaySparkle()
                            selectedCategory = cat
                        },
                        color = if (selected) cat.accent else NoorWarmSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(
                                width = if (selected) 0.dp else 1.dp,
                                color = if (selected) Color.Transparent else NoorOutline,
                                shape = CircleShape
                            )
                            .testTag("video_category_${cat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${language.pick(cat.labelAr, cat.labelEn)} ($count)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else NoorInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Video Story Cards
        items(filteredStories, key = { it.id }) { story ->
            val isDone = story.id in completedIds
            VideoStoryCard(
                story = story,
                isDone = isDone,
                language = language,
                onClick = {
                    onPlayPageTurn()
                    activeStory = story
                }
            )
        }

        if (filteredStories.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = language.pick("لا توجد قصة مطابقة للبحث حالياً", "No matching stories found"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInkMuted
                    )
                }
            }
        }
    }
}

@Composable
internal fun VideoStoryCard(
    story: VideoStoryItem,
    isDone: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    BouncyCard(
        containerColor = if (isDone) NoorSoftMint else NoorWarmSurface,
        lipColor = if (isDone) NoorMeadow.copy(alpha = 0.55f) else story.accent.copy(alpha = 0.42f),
        cornerRadius = 24.dp,
        lipHeight = 4.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_story_card_${story.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 110.dp, height = 78.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0F172A))
            ) {
                MultiSceneStoryStage(
                    storyId = story.id,
                    pageIndex = 0,
                    explicitSceneKey = story.sceneKey,
                    isNarrating = false,
                    modifier = Modifier.fillMaxSize()
                )
                if (story.thumbnailUrl != null) {
                    AsyncImage(
                        model = story.thumbnailUrl,
                        contentDescription = language.pick(story.titleAr, story.titleEn),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircleFilled,
                        contentDescription = null,
                        tint = if (isDone) NoorMeadow else Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                if (story.hasDirectVideoId) {
                    Surface(
                        color = Color(0xFFDC2626),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                    ) {
                        Text(
                            text = language.pick("مباشر", "HD"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = language.pick(story.titleAr, story.titleEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = story.channelName,
                    style = MaterialTheme.typography.labelMedium,
                    color = story.accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = language.pick(story.lessonAr, story.lessonEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = NoorInkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun VideoStoryDetailScreen(
    story: VideoStoryItem,
    childAge: Int,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onPlaySparkle: () -> Unit,
    onCompleted: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val questions = remember(story.id, childAge) { story.quizzesForAge(childAge) }
    var interactedWithVideo by remember(story.id) { mutableStateOf(false) }
    var solvedIndices by remember(story.id) { mutableStateOf(setOf<Int>()) }
    val allSolved = solvedIndices.size >= questions.size
    val canClaim = interactedWithVideo && allSolved

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Clean Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    onStopSpeaking()
                    onBack()
                },
                modifier = Modifier.testTag("video_story_back_button")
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.pick(story.titleAr, story.titleEn),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = language.pick(
                        "اختبار ${questions.size} سؤال مناسب لعمر $childAge سنوات",
                        "${questions.size}-question quiz for age $childAge"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = story.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Video Player + Direct YouTube Fallback + Full Summary
        VideoStoryTheaterBox(
            story = story,
            language = language,
            onVideoInteracted = { interactedWithVideo = true },
            onSpeak = onSpeak
        )

        // Age-Tiered Comprehension Quiz Section
        Surface(
            color = NoorSoftLemon,
            shape = CircleShape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(20.dp))
                Text(
                    text = language.pick(
                        "اختبار الفهم بعد القصة (\u200E${solvedIndices.size}/${questions.size}\u200E)",
                        "Story Mastery Quiz (\u200E${solvedIndices.size}/${questions.size}\u200E)"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        questions.forEachIndexed { qIdx, q ->
            val qSolved = qIdx in solvedIndices
            BouncyCard(
                containerColor = if (qSolved) NoorSoftMint else NoorWarmSurface,
                lipColor = if (qSolved) NoorMeadow.copy(alpha = 0.55f) else NoorOutline,
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${qIdx + 1}) ${language.pick(q.questionAr, q.questionEn)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    val opts = if (language.isArabic) q.optionsAr else q.optionsEn
                    opts.forEachIndexed { optIdx, label ->
                        val pickedRight = qSolved && optIdx == q.correctIndex
                        Surface(
                            onClick = {
                                if (!interactedWithVideo) interactedWithVideo = true
                                if (optIdx == q.correctIndex) {
                                    solvedIndices = solvedIndices + qIdx
                                    onPlaySparkle()
                                    onSpeak(language.pick("ما شاء الله! إجابة صحيحة يا بطل!", "MashaAllah! Correct answer!"), language.isArabic)
                                } else {
                                    onSpeak(language.pick("فكّر في أحداث القصة وجرّب مرة أخرى!", "Recall the story and try again!"), language.isArabic)
                                }
                            },
                            color = if (pickedRight) NoorMeadow else Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .border(
                                    width = if (pickedRight) 0.dp else 1.dp,
                                    color = if (pickedRight) Color.Transparent else NoorOutline,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .testTag("video_quiz_${qIdx}_opt_$optIdx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (pickedRight) Color.White else NoorInk,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (allSolved) {
            BouncyCard(
                containerColor = NoorSoftLemon,
                lipColor = NoorGoldDark.copy(alpha = 0.55f),
                cornerRadius = 24.dp,
                lipHeight = 5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_wisdom_card")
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
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(NoorGold.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = language.pick("بطاقة حكمة القصة", "Story Wisdom Card"),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF7C2D12),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(story.lessonAr, story.lessonEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInk,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        GatedNextButton(
            unlocked = canClaim,
            readyLabel = language.pick("أنهيت القصة — استلم ١٥ نجمة!", "Story Mastered — Claim 15 Stars!"),
            lockedLabel = when {
                !interactedWithVideo -> language.pick("شاهد الفيديو أو اسمع الملخص أولاً", "Watch or Listen to Summary First")
                else -> language.pick("أجب على جميع أسئلة الفهم", "Solve All Quiz Questions")
            },
            onClick = {
                if (canClaim) {
                    onPlaySparkle()
                    onCompleted()
                } else {
                    onSpeak(language.pick("شاهد القصة وأجب على الأسئلة لتستلم النجوم!", "Watch and solve the quiz first!"), language.isArabic)
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
