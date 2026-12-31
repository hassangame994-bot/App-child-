package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SequentialAlphabetSyllabus
import com.example.data.SequentialLetterLesson
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.components.BouncyCard
import com.example.ui.components.ChunkyButton
import com.example.ui.components.RealWordPhoto
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ArabicLetterLevel(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val orderRange: IntRange,
    val accent: Color
) {
    LEVEL_1("alvl1", "المستوى ١: أ–ذ", "Level 1: أ–ذ", 1..9, NoorCoral),
    LEVEL_2("alvl2", "المستوى ٢: ر–ع", "Level 2: ر–ع", 10..18, NoorTeal),
    LEVEL_3("alvl3", "المستوى ٣: غ–ي", "Level 3: غ–ي", 19..28, NoorLavender)
}

enum class ArabicLetterQuizMode(
    val id: String,
    val labelAr: String,
    val labelEn: String
) {
    HEAR_AND_PICK("hear", "اسمع الحرف", "Hear Letter"),
    FIRST_LETTER_OF_PHOTO("photo", "أول حرف للصورة", "First Letter"),
    MATCH_LETTER("match", "ابحث عن المطابق", "Match Letter")
}

/**
 * Interactive 28-letter Arabic Alphabet Explorer across 3 progressive levels,
 * featuring Harakat buttons, single-subject real photos, 3x chant audio, and
 * 3 gentle recognition/discrimination games.
 */
@Composable
fun ArabicLettersEnhancedView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakLetterSequence3x: (String, String, String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeLevel by remember { mutableStateOf(ArabicLetterLevel.LEVEL_1) }
    var isQuizMode by remember { mutableStateOf(false) }

    val levelLetters = remember(activeLevel) {
        SequentialAlphabetSyllabus.all28ArabicLetters.filter { it.orderIndex in activeLevel.orderRange }
    }
    var selectedLesson by remember(activeLevel) { mutableStateOf(levelLetters.first()) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3 progressive Arabic letter levels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArabicLetterLevel.entries.forEach { level ->
                val selected = activeLevel == level
                Surface(
                    onClick = { activeLevel = level },
                    color = if (selected) level.accent else NoorWarmSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, if (selected) level.accent else NoorOutline, CircleShape)
                        .testTag("arabic_level_${level.id}")
                ) {
                    Text(
                        text = language.pick(level.titleAr, level.titleEn),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else NoorInk,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Learn vs Games switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = { isQuizMode = false },
                color = if (!isQuizMode) activeLevel.accent.copy(alpha = 0.16f) else NoorWarmSurface,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .border(1.5.dp, if (!isQuizMode) activeLevel.accent else NoorOutline, CircleShape)
                    .testTag("arabic_letters_mode_learn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Abc, contentDescription = null, tint = if (!isQuizMode) activeLevel.accent else NoorInkMuted, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = language.pick("الحروف والكلمات", "Letters & Words"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!isQuizMode) activeLevel.accent else NoorInkMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Surface(
                onClick = { isQuizMode = true },
                color = if (isQuizMode) NoorGold.copy(alpha = 0.25f) else NoorWarmSurface,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .border(1.5.dp, if (isQuizMode) NoorGoldDark else NoorOutline, CircleShape)
                    .testTag("arabic_letters_mode_quiz")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Extension, contentDescription = null, tint = if (isQuizMode) NoorGoldDark else NoorInkMuted, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = language.pick("ألعاب الحروف", "Letter Games"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isQuizMode) NoorGoldDark else NoorInkMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!isQuizMode) {
            // Sequential letter strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                levelLetters.forEach { lesson ->
                    val isSelected = selectedLesson.letter == lesson.letter
                    Surface(
                        onClick = {
                            selectedLesson = lesson
                            onSpeakLetterSequence3x(
                                lesson.letterNameAr,
                                lesson.fathaSound,
                                lesson.exampleWordAr,
                                true
                            )
                        },
                        color = if (isSelected) activeLevel.accent else NoorWarmSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .size(56.dp)
                            .border(
                                width = if (isSelected) 0.dp else 1.dp,
                                color = NoorOutline,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .testTag("arabic_letter_chip_${lesson.orderIndex}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lesson.letter,
                                fontSize = 26.sp,
                                color = if (isSelected) Color.White else NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Big Hero Letter + Harakat + Single-Subject Photo Card
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = activeLevel.accent.copy(alpha = 0.5f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arabic_letter_hero_card")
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
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            onClick = {
                                onSpeak(selectedLesson.letterNameAr, true)
                            },
                            color = activeLevel.accent,
                            shape = RoundedCornerShape(26.dp),
                            modifier = Modifier.size(96.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = selectedLesson.letter,
                                    fontSize = 52.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(color = activeLevel.accent.copy(alpha = 0.14f), shape = CircleShape) {
                                Text(
                                    text = language.pick(
                                        "حرف رقم ${selectedLesson.orderIndex} من ٢٨",
                                        "Letter ${selectedLesson.orderIndex} of 28"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = activeLevel.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = selectedLesson.letterNameAr,
                                style = MaterialTheme.typography.displaySmall,
                                color = NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${selectedLesson.letter} — ${selectedLesson.exampleWordAr} (${selectedLesson.exampleWordEn})",
                                style = MaterialTheme.typography.titleMedium,
                                color = activeLevel.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Single-subject real photo linked directly to the letter word
                    RealWordPhoto(
                        keyOrCode = selectedLesson.photoKey,
                        contentDescription = selectedLesson.exampleWordAr,
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    // Harakat interactive sound buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple(selectedLesson.fathaSound, "فَتْحَة", Color(0xFFFFF4E5)),
                            Triple(selectedLesson.kasraSound, "كَسْرَة", NoorSoftSky),
                            Triple(selectedLesson.dammaSound, "ضَمَّة", NoorSoftMint)
                        ).forEach { (sound, label, bg) ->
                            Surface(
                                onClick = { onSpeak(sound, true) },
                                color = bg,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .border(1.dp, activeLevel.accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(6.dp)
                                ) {
                                    Text(
                                        text = sound,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NoorInk
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NoorInkMuted
                                    )
                                }
                            }
                        }
                    }

                    // Audio buttons: Hear once + Repeat 3x
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChunkyButton(
                            text = language.pick("انطق الحرف", "Hear Letter"),
                            onClick = {
                                onSpeak("${selectedLesson.letterNameAr} ، ${selectedLesson.exampleWordAr}", true)
                            },
                            containerColor = activeLevel.accent,
                            lipColor = activeLevel.accent.copy(alpha = 0.7f),
                            leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hear_arabic_letter_button")
                        )
                        ChunkyButton(
                            text = language.pick("كرّر ٣ مرات", "Repeat 3×"),
                            onClick = {
                                scope.launch {
                                    repeat(3) { step ->
                                        onSpeak(
                                            "${selectedLesson.letterNameAr} ، ${selectedLesson.exampleWordAr}",
                                            true
                                        )
                                        if (step < 2) delay(1500L)
                                    }
                                }
                            },
                            containerColor = NoorSoftMint,
                            lipColor = NoorTeal.copy(alpha = 0.35f),
                            contentColor = NoorInk,
                            leadingIcon = { Icon(Icons.Rounded.Repeat, contentDescription = null, tint = NoorTealDark) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("repeat_arabic_letter_3x_button")
                        )
                    }
                }
            }
        } else {
            ArabicLetterQuizSection(
                level = activeLevel,
                levelLetters = levelLetters,
                language = language,
                onSpeak = onSpeak,
                onEarnReward = onEarnReward
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ArabicLetterQuizSection(
    level: ArabicLetterLevel,
    levelLetters: List<SequentialLetterLesson>,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    var quizMode by remember { mutableStateOf(ArabicLetterQuizMode.FIRST_LETTER_OF_PHOTO) }
    var questionIndex by remember(level, quizMode) { mutableIntStateOf(0) }
    var gentleWrongLetter by remember(level, quizMode, questionIndex) { mutableStateOf<String?>(null) }

    val target = remember(levelLetters, questionIndex) {
        levelLetters[Math.floorMod(questionIndex, levelLetters.size)]
    }
    val options = remember(levelLetters, target.letter, questionIndex) {
        val others = levelLetters.filter { it.letter != target.letter }
        val picks = buildList<SequentialLetterLesson> {
            for (i in 0 until 3) {
                val c = others[Math.floorMod(questionIndex + i * 2 + 1, others.size)]
                if (this.none { existing -> existing.letter == c.letter }) add(c)
            }
            for (fallback in others) {
                if (size >= 3) break
                if (this.none { existing -> existing.letter == fallback.letter }) add(fallback)
            }
        }.take(3)
        (picks + target).sortedBy { Math.floorMod(it.orderIndex * 29 + questionIndex * 13, 89) }
    }

    LaunchedEffect(target.letter, quizMode) {
        val prompt = when (quizMode) {
            ArabicLetterQuizMode.HEAR_AND_PICK ->
                "أين حرف ${target.letterNameAr}؟"
            ArabicLetterQuizMode.FIRST_LETTER_OF_PHOTO ->
                "ما الحرف الأول لكلمة ${target.exampleWordAr}؟"
            ArabicLetterQuizMode.MATCH_LETTER ->
                "ابحث عن الحرف المطابق لحرف ${target.letterNameAr}!"
        }
        onSpeak(prompt, true)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArabicLetterQuizMode.entries.forEach { mode ->
                FilterChip(
                    selected = quizMode == mode,
                    onClick = { quizMode = mode },
                    label = { Text(language.pick(mode.labelAr, mode.labelEn), fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("arabic_quiz_mode_${mode.id}")
                )
            }
        }

        AnimatedContent(targetState = target, label = "arabicQuizCard") { t ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BouncyCard(
                    containerColor = NoorWarmSurface,
                    lipColor = level.accent.copy(alpha = 0.45f),
                    cornerRadius = 26.dp,
                    lipHeight = 5.dp,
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
                            text = when (quizMode) {
                                ArabicLetterQuizMode.HEAR_AND_PICK ->
                                    language.pick("استمع واختر الحرف الصحيح:", "Listen and pick the letter:")
                                ArabicLetterQuizMode.FIRST_LETTER_OF_PHOTO ->
                                    language.pick("ما هو أول حرف لهذه الصورة؟", "What letter starts this word?")
                                ArabicLetterQuizMode.MATCH_LETTER ->
                                    language.pick("أين الحرف المطابق؟", "Find the matching letter:")
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = NoorInk,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        when (quizMode) {
                            ArabicLetterQuizMode.HEAR_AND_PICK -> {
                                ChunkyButton(
                                    text = language.pick("اسمع الحرف مجدداً", "Hear Letter Again"),
                                    onClick = { onSpeak(t.letterNameAr, true) },
                                    containerColor = level.accent,
                                    lipColor = level.accent.copy(alpha = 0.7f),
                                    leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) }
                                )
                            }
                            ArabicLetterQuizMode.FIRST_LETTER_OF_PHOTO -> {
                                RealWordPhoto(
                                    keyOrCode = t.photoKey,
                                    contentDescription = t.exampleWordAr,
                                    cornerRadius = 20.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(165.dp)
                                )
                                Text(
                                    text = t.exampleWordAr,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = level.accent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            ArabicLetterQuizMode.MATCH_LETTER -> {
                                Surface(
                                    color = level.accent,
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.size(86.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = t.letter,
                                            fontSize = 46.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2x2 Answer options
                options.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { option ->
                            val isWrong = gentleWrongLetter == option.letter
                            BouncyCard(
                                containerColor = if (isWrong) Color(0xFFFFF4E5) else NoorWarmSurface,
                                lipColor = if (isWrong) NoorGoldDark else level.accent.copy(alpha = 0.4f),
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                onClick = {
                                    if (option.letter == t.letter) {
                                        gentleWrongLetter = null
                                        onSpeak("أحسنت يا بطل! ${t.letterNameAr} ، ${t.exampleWordAr}!", true)
                                        onEarnReward(
                                            SubjectId.LETTERS.id,
                                            5,
                                            20,
                                            "ممتاز! حرف ${t.letterNameAr} — ${t.exampleWordAr}!",
                                            "Great job! Letter ${t.letterNameEn}!"
                                        )
                                        questionIndex++
                                    } else {
                                        gentleWrongLetter = option.letter
                                        onSpeak("محاولة جميلة! هذا حرف ${option.letterNameAr}، حاول مجدداً.", true)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(86.dp)
                                    .testTag("arabic_quiz_opt_${option.orderIndex}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = option.letter,
                                        fontSize = 36.sp,
                                        color = if (isWrong) NoorGoldDark else level.accent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = option.letterNameAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NoorInkMuted
                                    )
                                }
                            }
                        }
                    }
                }

                if (gentleWrongLetter != null) {
                    Surface(
                        color = Color(0xFFFFF8E1),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NoorGold, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = NoorGoldDark)
                            Text(
                                text = language.pick(
                                    "قريب جداً يا بطل! استمع جيداً وحاول مرة أخرى.",
                                    "Very close! Listen closely and try again."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                }
            }
        }
    }
}
