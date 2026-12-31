package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LetterSequenceStep
import com.example.core.LetterSequenceUiState
import com.example.core.NasheedPlaybackState
import com.example.core.NasheedTrack
import com.example.data.CurriculumContent
import com.example.data.RealWordMediaCatalog
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun SubjectLessonsScreen(
    subject: SubjectId,
    language: AppLanguage,
    letterSequenceState: LetterSequenceUiState = LetterSequenceUiState(),
    nasheedPlayback: NasheedPlaybackState = NasheedPlaybackState(),
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onStopLetterSequence: () -> Unit = {},
    onPlayNasheedTrack: (NasheedTrack) -> Unit = {},
    onStopNasheedTrack: () -> Unit = {},
    onEarnReward: (subjectId: String, stars: Int, xp: Int, msgAr: String, msgEn: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopLetterSequence()
        onStopNasheedTrack()
        onBack()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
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
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(subject.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = subjectIcon(subject),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.pick(subject.titleAr, subject.titleEn),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
                Text(
                    text = language.pick(subject.subtitleAr, subject.subtitleEn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (subject) {
            SubjectId.LETTERS -> LettersPlayground(
                language = language,
                letterSequenceState = letterSequenceState,
                nasheedPlayback = nasheedPlayback,
                onSpeak = onSpeak,
                onSpeakLetterSequence3x = onSpeakLetterSequence3x,
                onStopLetterSequence = onStopLetterSequence,
                onPlayNasheedTrack = onPlayNasheedTrack,
                onStopNasheedTrack = onStopNasheedTrack,
                onEarnReward = onEarnReward
            )
            SubjectId.MATH -> NumbersAndArithmeticHub(language, onSpeak, onEarnReward)
            SubjectId.VALUES -> ValuesPlayground(language, onSpeak, onEarnReward)
            SubjectId.SCIENCE -> DiscoveryPlayground(
                subject = SubjectId.SCIENCE,
                cards = CurriculumContent.scienceCards,
                language = language,
                onSpeak = onSpeak,
                onEarnReward = onEarnReward
            )
            SubjectId.NATURE -> DiscoveryPlayground(
                subject = SubjectId.NATURE,
                cards = CurriculumContent.natureCards,
                language = language,
                onSpeak = onSpeak,
                onEarnReward = onEarnReward
            )
        }
    }
}

@Composable
private fun LettersPlayground(
    language: AppLanguage,
    letterSequenceState: LetterSequenceUiState,
    nasheedPlayback: NasheedPlaybackState,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit,
    onStopLetterSequence: () -> Unit,
    onPlayNasheedTrack: (NasheedTrack) -> Unit,
    onStopNasheedTrack: () -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    var showArabicScript by remember(language) { mutableStateOf(language.isArabic) }
    var tracingMode by remember { mutableStateOf(false) }
    var useEnhancedArabicLevels by remember(language) { mutableStateOf(language.isArabic) }
    var showYoutubeAlphabetPlayer by remember { mutableStateOf(false) }
    val letters = if (showArabicScript) CurriculumContent.arabicLetters else CurriculumContent.englishLetters
    var selected by remember(showArabicScript) { mutableStateOf(letters.first()) }
    val learnedIds = remember { mutableStateListOf<String>() }

    fun triggerSelected3x(card: LetterCard) {
        val letterName = if (card.isArabicScript) card.nameAr else card.nameEn
        val soundCue = if (card.isArabicScript) {
            RealWordMediaCatalog.soundCueAr(card.symbol)
        } else {
            RealWordMediaCatalog.soundCueEn(card.symbol)
        }
        val wordText = if (card.isArabicScript) card.wordAr else card.wordEn
        onSpeakLetterSequence3x(letterName, soundCue, wordText, card.isArabicScript)
    }

    LaunchedEffect(selected.id, tracingMode, useEnhancedArabicLevels, showArabicScript) {
        if (!tracingMode && !(showArabicScript && useEnhancedArabicLevels)) {
            triggerSelected3x(selected)
        } else {
            onStopLetterSequence()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopLetterSequence()
            onStopNasheedTrack()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Script switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyButton(
                text = "حروف عربية",
                onClick = { showArabicScript = true },
                containerColor = if (showArabicScript) NoorCoral else NoorWarmSurface,
                lipColor = if (showArabicScript) NoorCoralDark else NoorOutline,
                contentColor = if (showArabicScript) Color.White else NoorInk,
                modifier = Modifier
                    .weight(1f)
                    .testTag("script_arabic_button")
            )
            ChunkyButton(
                text = "ABC English",
                onClick = { showArabicScript = false },
                containerColor = if (!showArabicScript) NoorOcean else NoorWarmSurface,
                lipColor = if (!showArabicScript) NoorOceanDark else NoorOutline,
                contentColor = if (!showArabicScript) Color.White else NoorInk,
                modifier = Modifier
                    .weight(1f)
                    .testTag("script_english_button")
            )
        }

        // Levels & Games / Listen / Finger Tracing toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val accent = if (showArabicScript) NoorCoral else NoorOcean
            if (showArabicScript) {
                Surface(
                    onClick = {
                        tracingMode = false
                        useEnhancedArabicLevels = true
                    },
                    color = if (!tracingMode && useEnhancedArabicLevels) accent.copy(alpha = 0.16f) else NoorWarmSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .border(1.dp, if (!tracingMode && useEnhancedArabicLevels) accent else NoorOutline, CircleShape)
                        .testTag("arabic_levels_tab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = if (!tracingMode && useEnhancedArabicLevels) accent else NoorInkMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = language.pick("مستويات وألعاب", "Levels"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (!tracingMode && useEnhancedArabicLevels) accent else NoorInkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
            Surface(
                onClick = {
                    tracingMode = false
                    useEnhancedArabicLevels = false
                },
                color = if (!tracingMode && !(showArabicScript && useEnhancedArabicLevels)) accent.copy(alpha = 0.16f) else NoorWarmSurface,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .border(1.dp, if (!tracingMode && !(showArabicScript && useEnhancedArabicLevels)) accent else NoorOutline, CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = if (!tracingMode && !(showArabicScript && useEnhancedArabicLevels)) accent else NoorInkMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = language.pick("فيديو وصوت", "Listen"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (!tracingMode && !(showArabicScript && useEnhancedArabicLevels)) accent else NoorInkMuted,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { tracingMode = true },
                color = if (tracingMode) accent.copy(alpha = 0.16f) else NoorWarmSurface,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .border(1.dp, if (tracingMode) accent else NoorOutline, CircleShape)
                    .testTag("letter_tracing_tab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Draw, contentDescription = null, tint = if (tracingMode) accent else NoorInkMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = language.pick("تتبّع", "Trace"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (tracingMode) accent else NoorInkMuted,
                        maxLines = 1
                    )
                }
            }
        }

        val activeAccent = if (showArabicScript) NoorCoral else NoorOcean
        val activeAccentDark = if (showArabicScript) NoorCoralDark else NoorOceanDark

        if (showArabicScript && !tracingMode && useEnhancedArabicLevels) {
            ArabicLettersEnhancedView(
                language = language,
                onSpeak = onSpeak,
                onSpeakLetterSequence3x = onSpeakLetterSequence3x,
                onEarnReward = onEarnReward
            )
            return@Column
        }

        if (tracingMode) {
            LetterTracingPad(
                letter = selected,
                accent = activeAccent,
                language = language,
                onCompleted = {
                    if (!learnedIds.contains("trace_${selected.id}")) {
                        learnedIds.add("trace_${selected.id}")
                        onEarnReward(
                            SubjectId.LETTERS.id,
                            5,
                            20,
                            "خط رائع! كتبت حرف ${selected.symbol}",
                            "Awesome writing! You traced ${selected.symbol}"
                        )
                    }
                }
            )
        } else {
            BouncyCard(
                containerColor = if (showArabicScript) NoorSoftPeach else NoorSoftSky,
                lipColor = activeAccent.copy(alpha = 0.45f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                onClick = { triggerSelected3x(selected) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_hero_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1) TOP: Real photograph for the target word (NEVER a flat emoji!)
                    RealWordPhoto(
                        keyOrCode = selected.wordEn.lowercase(),
                        contentDescription = if (selected.isArabicScript) selected.wordAr else selected.wordEn,
                        cornerRadius = 22.dp,
                        fallbackCode = selected.emoji,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    )

                    // 2) MIDDLE: Prominent Letter + Live 3x Drill Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(NoorWarmSurface)
                                .border(2.dp, activeAccent.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selected.symbol,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = activeAccent
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (selected.isArabicScript) selected.nameAr else selected.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = activeAccentDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            // Live 3x phonetic cue pill
                            val seq = letterSequenceState
                            val cueText = when {
                                seq.isRunning -> {
                                    val stepLabel = when (seq.step) {
                                        LetterSequenceStep.LETTER_NAME -> language.pick("اسم الحرف", "Name")
                                        LetterSequenceStep.SOUND_ONE -> language.pick("الصوت ١", "Sound 1")
                                        LetterSequenceStep.SOUND_TWO -> language.pick("الصوت ٢", "Sound 2")
                                        LetterSequenceStep.WORD -> language.pick("الكلمة", "Word")
                                        LetterSequenceStep.IDLE -> ""
                                    }
                                    language.pick(
                                        "نطق \u200E${seq.cycle}/${seq.totalCycles}\u200E • $stepLabel",
                                        "Drill \u200E${seq.cycle}/${seq.totalCycles}\u200E • $stepLabel"
                                    )
                                }
                                else -> language.pick("اضغط للإعادة ٣ مرات", "Tap to hear 3×")
                            }
                            Surface(
                                color = if (seq.isRunning) activeAccent else NoorWarmSurface,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = cueText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (seq.isRunning) Color.White else NoorInkMuted,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (letterSequenceState.isRunning) onStopLetterSequence()
                                    else triggerSelected3x(selected)
                                }
                            ) {
                                IconBadge(
                                    icon = if (letterSequenceState.isRunning) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    containerColor = activeAccent,
                                    size = 42.dp,
                                    iconSize = 22.dp
                                )
                            }
                            Surface(
                                onClick = {
                                    if (!learnedIds.contains(selected.id)) {
                                        learnedIds.add(selected.id)
                                        onEarnReward(
                                            SubjectId.LETTERS.id,
                                            3,
                                            15,
                                            "رائع! تعلمت حرف ${selected.symbol}",
                                            "You learned letter ${selected.symbol}!"
                                        )
                                    } else {
                                        onSpeak(
                                            if (selected.isArabicScript) selected.wordAr else selected.wordEn,
                                            selected.isArabicScript
                                        )
                                    }
                                },
                                shape = CircleShape,
                                color = if (learnedIds.contains(selected.id)) NoorMeadow else NoorGold,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("letter_learned_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = if (learnedIds.contains(selected.id)) Icons.Rounded.Check else Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (learnedIds.contains(selected.id)) Color.White else Color(0xFF7C2D12),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    if (!learnedIds.contains(selected.id)) {
                                        Text(
                                            text = "+3",
                                            color = Color(0xFF7C2D12),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3) BOTTOM: Word with Highlighted Starting Letter
                    val displayWord = if (selected.isArabicScript) selected.wordAr else selected.wordEn
                    val secondaryWord = if (selected.isArabicScript) selected.wordEn else selected.wordAr
                    Surface(
                        color = NoorWarmSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    if (displayWord.isNotEmpty()) {
                                        withStyle(SpanStyle(color = activeAccent, fontWeight = FontWeight.Black, fontSize = 32.sp)) {
                                            append(displayWord.first().toString())
                                        }
                                        withStyle(SpanStyle(color = NoorInk, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)) {
                                            append(displayWord.drop(1))
                                        }
                                    }
                                },
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = secondaryWord,
                                style = MaterialTheme.typography.bodySmall,
                                color = NoorInkMuted
                            )
                        }
                    }
                }
            }

            // Compact Zero-Music Alphabet Audio + Vocals-Only Video Bar
            val primaryTrack = RealWordMediaCatalog.zeroMusicAlphabetTracks.first()
            val isTrackActive = nasheedPlayback.activeTrackId == primaryTrack.id
            val ytVideo = if (showArabicScript) {
                RealWordMediaCatalog.noMusicYoutubeAlphabetVideos.first()
            } else {
                RealWordMediaCatalog.noMusicYoutubeAlphabetVideos.last()
            }
            Surface(
                color = NoorSoftMint,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NoorMeadow.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { onPlayNasheedTrack(primaryTrack) },
                            color = if (isTrackActive && nasheedPlayback.isPlaying) NoorMeadowDark else NoorTeal,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("no_music_alphabet_audio_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isTrackActive && nasheedPlayback.isLoading) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(
                                        imageVector = if (isTrackActive && nasheedPlayback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isTrackActive && nasheedPlayback.isPlaying) {
                                        language.pick("إيقاف أنشودة الحروف", "Pause Chant")
                                    } else {
                                        language.pick("أنشودة الحروف (بدون موسيقى)", "No-Music Alphabet MP4")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            onClick = { showYoutubeAlphabetPlayer = !showYoutubeAlphabetPlayer },
                            color = if (showYoutubeAlphabetPlayer) Color(0xFF991B1B) else Color(0xFFDC2626),
                            shape = CircleShape,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("no_music_alphabet_video_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.SmartDisplay, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (showYoutubeAlphabetPlayer) language.pick("إخفاء", "Hide") else language.pick("فيديو", "Video"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (!nasheedPlayback.errorAr.isNullOrBlank()) {
                        Text(
                            text = language.pick(nasheedPlayback.errorAr!!, nasheedPlayback.errorEn.orEmpty()),
                            style = MaterialTheme.typography.labelSmall,
                            color = NoorCoralDark
                        )
                    }

                    if (showYoutubeAlphabetPlayer) {
                        YouTubeVideoEmbedBox(
                            videoId = ytVideo.youtubeVideoId,
                            title = language.pick(ytVideo.titleAr, ytVideo.titleEn),
                            subtitle = ytVideo.channelName,
                            watchUrl = "https://www.youtube.com/watch?v=${ytVideo.youtubeVideoId}",
                            thumbnailUrl = "https://img.youtube.com/vi/${ytVideo.youtubeVideoId}/hqdefault.jpg",
                            accent = activeAccent,
                            language = language,
                            storyId = "alpha_nomusic",
                            onVideoInteracted = {},
                            onSpeak = onSpeak
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 68.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(letters, key = { it.id }) { card ->
                val isSelected = selected.id == card.id
                val isLearned = learnedIds.contains(card.id) || learnedIds.contains("trace_${card.id}")
                BouncyCard(
                    containerColor = when {
                        isSelected -> activeAccent
                        isLearned -> NoorSoftMint
                        else -> NoorWarmSurface
                    },
                    lipColor = when {
                        isSelected -> activeAccentDark
                        isLearned -> NoorTeal.copy(alpha = 0.4f)
                        else -> NoorOutline
                    },
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        selected = card
                        triggerSelected3x(card)
                    },
                    modifier = Modifier.height(68.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = card.symbol,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else NoorInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumbersAndArithmeticHub(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    var showCounting by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyButton(
                text = language.pick("الأرقام والعدّ ١–٢٠", "Numbers 1–20"),
                onClick = { showCounting = true },
                containerColor = if (showCounting) NoorOcean else NoorWarmSurface,
                lipColor = if (showCounting) NoorOceanDark else NoorOutline,
                contentColor = if (showCounting) Color.White else NoorInk,
                modifier = Modifier
                    .weight(1f)
                    .testTag("math_tab_counting")
            )
            ChunkyButton(
                text = language.pick("العمليات الحسابية", "Math Puzzles"),
                onClick = { showCounting = false },
                containerColor = if (!showCounting) NoorMeadow else NoorWarmSurface,
                lipColor = if (!showCounting) NoorTealDark else NoorOutline,
                contentColor = if (!showCounting) Color.White else NoorInk,
                modifier = Modifier
                    .weight(1f)
                    .testTag("math_tab_arithmetic")
            )
        }

        if (showCounting) {
            NumbersCountingPlayground(
                language = language,
                onSpeak = onSpeak,
                onEarnReward = onEarnReward
            )
        } else {
            MathPlayground(language, onSpeak, onEarnReward)
        }
    }
}

@Composable
private fun MathPlayground(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    val questions = CurriculumContent.mathQuestions
    var index by remember { mutableIntStateOf(0) }
    var wrongChoice by remember { mutableStateOf<Int?>(null) }
    val current = questions[index % questions.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { ((index % questions.size) + 1) / questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = NoorOcean,
            trackColor = NoorSoftSky
        )

        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = NoorOcean.copy(alpha = 0.35f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = language.pick(current.promptAr, current.promptEn),
                        style = MaterialTheme.typography.titleLarge,
                        color = NoorInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(
                        onClick = { onSpeak(language.pick(current.promptAr, current.promptEn), language.isArabic) }
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = NoorOcean)
                    }
                }

                // Crisp vector counting groups
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VectorGroupBox(current.leftEmoji, current.leftCount, NoorSoftSky)
                    Text(
                        text = current.operator,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NoorOcean,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    VectorGroupBox(current.leftEmoji, current.rightCount, NoorSoftPeach)
                }

                Surface(color = NoorSoftLemon, shape = RoundedCornerShape(18.dp)) {
                    Text(
                        text = "\u200E${current.leftCount}  ${current.operator}  ${current.rightCount}  =  ?\u200E",
                        style = MaterialTheme.typography.headlineLarge,
                        color = NoorInk,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            current.options.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { option ->
                        val isWrong = wrongChoice == option
                        BouncyCard(
                            containerColor = if (isWrong) Color(0xFFFFE4E6) else NoorWarmSurface,
                            lipColor = if (isWrong) NoorRose else NoorOcean.copy(alpha = 0.4f),
                            cornerRadius = 22.dp,
                            lipHeight = 5.dp,
                            onClick = {
                                if (option == current.answer) {
                                    wrongChoice = null
                                    onEarnReward(
                                        SubjectId.MATH.id,
                                        5,
                                        20,
                                        "إجابة ذكية! الناتج ${current.answer}",
                                        "Brilliant! The answer is ${current.answer}"
                                    )
                                    index++
                                } else {
                                    wrongChoice = option
                                    onSpeak(language.pick("حاول مرة أخرى يا بطل", "Try again, superstar!"), language.isArabic)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .testTag("math_option_$option")
                        ) {
                            Text(
                                text = option.toString(),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isWrong) NoorRose else NoorOceanDark,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }

        if (wrongChoice != null) {
            Text(
                text = language.pick("قريب جداً! عُدّ الأشكال مرة أخرى", "So close! Count the shapes again"),
                style = MaterialTheme.typography.titleMedium,
                color = NoorRose
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun VectorGroupBox(code: String, count: Int, bg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            List(count) { code }.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { item ->
                        VectorPictogram(code = item, size = 28.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ValuesPlayground(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    val scenarios = CurriculumContent.valueScenarios
    var index by remember { mutableIntStateOf(0) }
    var answeredGood by remember { mutableStateOf(false) }
    var feedbackTryAgain by remember { mutableStateOf(false) }
    val item = scenarios[index % scenarios.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AnimatedContent(targetState = item, label = "value_card") { scenario ->
            BouncyCard(
                containerColor = NoorSoftMint,
                lipColor = NoorMeadow.copy(alpha = 0.45f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VectorPictogram(code = scenario.emoji, size = 64.dp)
                    Text(
                        text = language.pick(scenario.titleAr, scenario.titleEn),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorMeadowDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick(scenario.situationAr, scenario.situationEn),
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInk,
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { onSpeak(language.pick(scenario.situationAr, scenario.situationEn), language.isArabic) }) {
                        IconBadge(Icons.Rounded.VolumeUp, NoorMeadow, size = 40.dp, iconSize = 20.dp)
                    }
                }
            }
        }

        val choices = if (item.goodChoiceFirst) {
            listOf(true to language.pick(item.goodChoiceAr, item.goodChoiceEn), false to language.pick(item.otherChoiceAr, item.otherChoiceEn))
        } else {
            listOf(false to language.pick(item.otherChoiceAr, item.otherChoiceEn), true to language.pick(item.goodChoiceAr, item.goodChoiceEn))
        }

        choices.forEach { (isGood, text) ->
            BouncyCard(
                containerColor = if (answeredGood && isGood) NoorMeadow else NoorWarmSurface,
                lipColor = if (answeredGood && isGood) NoorMeadowDark else NoorOutline,
                cornerRadius = 22.dp,
                lipHeight = 4.dp,
                onClick = {
                    if (isGood) {
                        if (!answeredGood) {
                            answeredGood = true
                            feedbackTryAgain = false
                            onEarnReward(SubjectId.VALUES.id, 6, 22, item.praiseAr, item.praiseEn)
                        }
                    } else {
                        feedbackTryAgain = true
                        onSpeak(language.pick("فكّر مرة أخرى، ما هو التصرف اللطيف؟", "Think again, which choice is kinder?"), language.isArabic)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("value_choice_${if (isGood) "good" else "other"}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (answeredGood && isGood) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (answeredGood && isGood) Color.White else NoorMeadow
                    )
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (answeredGood && isGood) Color.White else NoorInk,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (feedbackTryAgain) {
            Text(
                text = language.pick("دعنا نجرب التصرف الألطف والأجمل", "Let's pick the kinder choice"),
                style = MaterialTheme.typography.titleMedium,
                color = NoorCoral,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        if (answeredGood) {
            ChunkyButton(
                text = language.pick("الموقف التالي", "Next Story Card"),
                onClick = {
                    answeredGood = false
                    feedbackTryAgain = false
                    index++
                },
                containerColor = NoorMeadow,
                lipColor = NoorMeadowDark,
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DiscoveryPlayground(
    subject: SubjectId,
    cards: List<DiscoveryCard>,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    val card = cards[index % cards.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BouncyCard(
            containerColor = subject.softBg,
            lipColor = subject.accent.copy(alpha = 0.45f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VectorPictogram(code = card.emoji, size = 68.dp)
                Text(
                    text = language.pick(card.titleAr, card.titleEn),
                    style = MaterialTheme.typography.headlineMedium,
                    color = subject.accentDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = language.pick(card.factAr, card.factEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoorInk,
                    textAlign = TextAlign.Center
                )
                ChunkyButton(
                    text = language.pick("استمع للمعلومة", "Read Fact Aloud"),
                    onClick = { onSpeak(language.pick(card.factAr, card.factEn), language.isArabic) },
                    containerColor = subject.accent,
                    lipColor = subject.accentDark,
                    leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                )
            }
        }

        Text(
            text = language.pick("سؤال سريع: ${card.questionAr}", "Quick Quiz: ${card.questionEn}"),
            style = MaterialTheme.typography.titleLarge,
            color = NoorInk
        )

        val options = if (language.isArabic) card.optionsAr else card.optionsEn
        options.forEachIndexed { idx, label ->
            val isCorrect = idx == card.correctIndex
            BouncyCard(
                containerColor = if (solved && isCorrect) NoorMeadow else NoorWarmSurface,
                lipColor = if (solved && isCorrect) NoorMeadowDark else NoorOutline,
                cornerRadius = 20.dp,
                lipHeight = 4.dp,
                onClick = {
                    if (isCorrect) {
                        if (!solved) {
                            solved = true
                            onEarnReward(subject.id, 5, 20, "اكتشاف رائع!", "Great discovery!")
                        }
                    } else {
                        onSpeak(language.pick("جرّب إجابة أخرى!", "Try another answer!"), language.isArabic)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (solved && isCorrect) 2.dp else 0.dp,
                        color = if (solved && isCorrect) NoorMeadowDark else Color.Transparent,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (solved && isCorrect) Color.White else NoorInk
                    )
                    Icon(
                        imageVector = if (solved && isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (solved && isCorrect) Color.White else NoorOutline
                    )
                }
            }
        }

        if (solved) {
            ChunkyButton(
                text = language.pick("المعلومة التالية", "Next Discovery"),
                onClick = {
                    solved = false
                    index++
                },
                containerColor = subject.accent,
                lipColor = subject.accentDark,
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
