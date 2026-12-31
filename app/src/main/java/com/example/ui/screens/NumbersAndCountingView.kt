package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.components.BouncyCard
import com.example.ui.components.ChunkyButton
import com.example.ui.components.VectorPictogram
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Interactive Numbers & Counting Playground (1–20 across 3 progressive levels).
 * Includes:
 * - Learn mode: big clear numeral, tap-to-count-aloud objects, tens+ones visual grouping for 11–20,
 *   hear name & 3× repeat chant.
 * - Play & Quiz mode: 3 interactive recognition games (Count objects, Find by audio, Match quantity)
 *   with celebratory encouragement and gentle amber hints.
 */
@Composable
fun NumbersCountingPlayground(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeLevel by remember { mutableStateOf(NumberLevel.LEVEL_1) }
    var isQuizMode by remember { mutableStateOf(false) }
    val levelNumbers = remember(activeLevel) { NumbersCountingCatalog.numbersForLevel(activeLevel) }
    var selectedNumber by remember(activeLevel) { mutableStateOf(levelNumbers.first()) }
    var tappedCount by remember(selectedNumber.value) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Level tabs (1-5, 6-10, 11-20)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumberLevel.entries.forEach { level ->
                val selected = activeLevel == level
                Surface(
                    onClick = { activeLevel = level },
                    color = if (selected) level.accent else NoorWarmSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(
                            width = 1.dp,
                            color = if (selected) level.accent else NoorOutline,
                            shape = CircleShape
                        )
                        .testTag("numbers_level_${level.id}")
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

        // Learn vs Interactive Quiz Switcher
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
                    .testTag("numbers_mode_learn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = if (!isQuizMode) activeLevel.accent else NoorInkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = language.pick("تعلّم وعدّ", "Learn & Count"),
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
                    .testTag("numbers_mode_quiz")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = if (isQuizMode) NoorGoldDark else NoorInkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = language.pick("ألعاب الأرقام", "Number Games"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isQuizMode) NoorGoldDark else NoorInkMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!isQuizMode) {
            // Horizontal Number Picker Strip for the selected level
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                levelNumbers.forEach { item ->
                    val isSelected = selectedNumber.value == item.value
                    Surface(
                        onClick = {
                            selectedNumber = item
                            onSpeak(language.pick(item.nameAr, item.nameEn), language.isArabic)
                        },
                        color = if (isSelected) item.accent else NoorWarmSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .size(54.dp)
                            .border(
                                width = if (isSelected) 0.dp else 1.dp,
                                color = NoorOutline,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .testTag("number_chip_${item.value}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "\u200E${item.value}\u200E",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isSelected) Color.White else NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Big Hero Numeral & Visual Quantity Card
            BouncyCard(
                containerColor = selectedNumber.softBg,
                lipColor = selectedNumber.accent.copy(alpha = 0.5f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("number_hero_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(selectedNumber.accent)
                                .clickable {
                                    onSpeak(
                                        language.pick(selectedNumber.nameAr, selectedNumber.nameEn),
                                        language.isArabic
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "\u200E${selectedNumber.value}\u200E",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Column {
                            Text(
                                text = language.pick(selectedNumber.nameAr, selectedNumber.nameEn),
                                style = MaterialTheme.typography.displaySmall,
                                color = NoorInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.pick(
                                    "${selectedNumber.arabicNumeral} • ${selectedNumber.value} ${selectedNumber.itemPluralAr}",
                                    "${selectedNumber.value} ${selectedNumber.itemPluralEn}"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = selectedNumber.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Audio buttons: Hear once + Repeat 3x
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChunkyButton(
                            text = language.pick("اسمع الرقم", "Hear Number"),
                            onClick = {
                                onSpeak(
                                    language.pick(selectedNumber.nameAr, selectedNumber.nameEn),
                                    language.isArabic
                                )
                            },
                            containerColor = selectedNumber.accent,
                            lipColor = selectedNumber.accent.copy(alpha = 0.7f),
                            leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hear_number_button")
                        )
                        ChunkyButton(
                            text = language.pick("كرّر ٣ مرات", "Repeat 3×"),
                            onClick = {
                                scope.launch {
                                    repeat(3) { step ->
                                        onSpeak(
                                            language.pick(selectedNumber.nameAr, selectedNumber.nameEn),
                                            language.isArabic
                                        )
                                        if (step < 2) delay(1100L)
                                    }
                                }
                            },
                            containerColor = NoorWarmSurface,
                            lipColor = selectedNumber.accent.copy(alpha = 0.35f),
                            contentColor = NoorInk,
                            leadingIcon = { Icon(Icons.Rounded.Repeat, contentDescription = null, tint = selectedNumber.accent) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("repeat_number_3x_button")
                        )
                    }

                    HorizontalDivider(color = selectedNumber.accent.copy(alpha = 0.18f))

                    // Tap-to-count-aloud instruction + progress pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = language.pick("اضغط على كل شكل لتعدّه معي:", "Tap each object to count aloud:"),
                            style = MaterialTheme.typography.titleSmall,
                            color = NoorInk,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (tappedCount >= selectedNumber.value) NoorMeadow else Color.White,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "\u200E$tappedCount / ${selectedNumber.value}\u200E",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (tappedCount >= selectedNumber.value) Color.White else selectedNumber.accent,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                    .testTag("counting_progress_badge")
                            )
                        }
                    }

                    // Visual Quantity Grid with Tens + Ones grouping for 11..20
                    CountingVisualObjectsGrid(
                        item = selectedNumber,
                        highlightedCount = tappedCount,
                        interactive = true,
                        onObjectTap = { tapIndex ->
                            val nextCount = (tapIndex + 1).coerceAtLeast(tappedCount + 1).coerceAtMost(selectedNumber.value)
                            tappedCount = nextCount
                            val spoken = NumbersCountingCatalog.itemFor(nextCount)
                            onSpeak(language.pick(spoken.nameAr, spoken.nameEn), language.isArabic)
                            if (nextCount == selectedNumber.value) {
                                onEarnReward(
                                    SubjectId.MATH.id,
                                    3,
                                    10,
                                    "رائع! عددت حتى ${selectedNumber.nameAr}!",
                                    "Awesome! You counted all the way to ${selectedNumber.value}!"
                                )
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { tappedCount = 0 },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(language.pick("أعد العدّ", "Reset Count"))
                        }
                        val nextIdx = levelNumbers.indexOfFirst { it.value == selectedNumber.value } + 1
                        if (nextIdx in levelNumbers.indices) {
                            TextButton(
                                onClick = {
                                    selectedNumber = levelNumbers[nextIdx]
                                    onSpeak(
                                        language.pick(selectedNumber.nameAr, selectedNumber.nameEn),
                                        language.isArabic
                                    )
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(language.pick("الرقم التالي", "Next Number"), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        } else {
            NumbersInteractiveQuizSection(
                level = activeLevel,
                language = language,
                onSpeak = onSpeak,
                onEarnReward = onEarnReward
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CountingVisualObjectsGrid(
    item: NumberLessonItem,
    highlightedCount: Int = 0,
    interactive: Boolean = false,
    compact: Boolean = false,
    onObjectTap: (Int) -> Unit = {}
) {
    val iconSize = when {
        compact && item.value > 10 -> 20.dp
        compact -> 24.dp
        item.value > 10 -> 30.dp
        else -> 40.dp
    }
    val cellSize = when {
        compact && item.value > 10 -> 24.dp
        compact -> 30.dp
        interactive -> 48.dp
        else -> 36.dp
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (item.value > 10) {
            // Visual group of 10 + remaining ones helps kids grasp teen numbers effortlessly
            Surface(
                color = Color.White.copy(alpha = 0.72f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, item.accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (item.tensCount == 2) "10 + 10 = 20" else "10",
                        style = MaterialTheme.typography.labelMedium,
                        color = item.accent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    (0 until 10).toList().chunked(5).forEach { rowIndices ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowIndices.forEach { idx ->
                                CountingItemTile(
                                    code = item.pictogramCode,
                                    index = idx,
                                    isCounted = idx < highlightedCount,
                                    accent = item.accent,
                                    iconSize = iconSize,
                                    cellSize = cellSize,
                                    interactive = interactive,
                                    onClick = { onObjectTap(idx) }
                                )
                            }
                        }
                    }
                }
            }

            if (item.onesCount > 0) {
                val remainderIndices = (10 until item.value).toList()
                Surface(
                    color = Color.White.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NoorGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "+ ${item.onesCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorGoldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        remainderIndices.chunked(5).forEach { rowIndices ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowIndices.forEach { idx ->
                                    CountingItemTile(
                                        code = item.pictogramCode,
                                        index = idx,
                                        isCounted = idx < highlightedCount,
                                        accent = NoorGoldDark,
                                        iconSize = iconSize,
                                        cellSize = cellSize,
                                        interactive = interactive,
                                        onClick = { onObjectTap(idx) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (item.tensCount == 2) {
                Surface(
                    color = Color.White.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NoorGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "+ 10",
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorGoldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        (10 until 20).toList().chunked(5).forEach { rowIndices ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowIndices.forEach { idx ->
                                    CountingItemTile(
                                        code = item.pictogramCode,
                                        index = idx,
                                        isCounted = idx < highlightedCount,
                                        accent = NoorGoldDark,
                                        iconSize = iconSize,
                                        cellSize = cellSize,
                                        interactive = interactive,
                                        onClick = { onObjectTap(idx) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val indices = (0 until item.value).toList()
            indices.chunked(5).forEach { rowIndices ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowIndices.forEach { idx ->
                        CountingItemTile(
                            code = item.pictogramCode,
                            index = idx,
                            isCounted = idx < highlightedCount,
                            accent = item.accent,
                            iconSize = iconSize,
                            cellSize = cellSize,
                            interactive = interactive,
                            onClick = { onObjectTap(idx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountingItemTile(
    code: String,
    index: Int,
    isCounted: Boolean,
    accent: Color,
    iconSize: androidx.compose.ui.unit.Dp,
    cellSize: androidx.compose.ui.unit.Dp,
    interactive: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isCounted) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "countTileScale"
    )
    Box(
        modifier = Modifier
            .size(cellSize)
            .scale(scale)
            .clip(CircleShape)
            .background(if (isCounted) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.85f))
            .then(
                if (isCounted) Modifier.border(2.dp, accent, CircleShape) else Modifier
            )
            .then(
                if (interactive) Modifier
                    .clickable(onClick = onClick)
                    .testTag("count_object_$index")
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        VectorPictogram(code = code, size = iconSize)
        if (isCounted) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    fontSize = 9.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun NumbersInteractiveQuizSection(
    level: NumberLevel,
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onEarnReward: (String, Int, Int, String, String) -> Unit
) {
    var quizMode by remember { mutableStateOf(NumberQuizMode.COUNT_OBJECTS) }
    var questionIndex by remember(level, quizMode) { mutableIntStateOf(0) }
    var gentleWrongValue by remember(level, quizMode, questionIndex) { mutableStateOf<Int?>(null) }

    val question = remember(level, quizMode, questionIndex) {
        NumbersCountingCatalog.generateQuestion(level, quizMode, questionIndex)
    }

    LaunchedEffect(question.target.value, quizMode) {
        val prompt = when (quizMode) {
            NumberQuizMode.COUNT_OBJECTS ->
                language.pick(
                    "كم عدد ${question.target.itemPluralAr}؟",
                    "How many ${question.target.itemPluralEn} do you see?"
                )
            NumberQuizMode.FIND_BY_AUDIO ->
                language.pick(
                    "أين الرقم ${question.target.nameAr}؟",
                    "Where is the number ${question.target.nameEn}?"
                )
            NumberQuizMode.MATCH_QUANTITY ->
                language.pick(
                    "اختر المجموعة التي بها ${question.target.nameAr}!",
                    "Pick the group with ${question.target.nameEn}!"
                )
        }
        onSpeak(prompt, language.isArabic)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 3 Quiz mode chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumberQuizMode.entries.forEach { mode ->
                val selected = quizMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { quizMode = mode },
                    label = { Text(language.pick(mode.labelAr, mode.labelEn), fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("number_quiz_mode_${mode.id}")
                )
            }
        }

        AnimatedContent(targetState = question, label = "numberQuizContent") { q ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BouncyCard(
                    containerColor = NoorWarmSurface,
                    lipColor = level.accent.copy(alpha = 0.42f),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (q.mode) {
                                    NumberQuizMode.COUNT_OBJECTS -> language.pick(
                                        "كم عدد ${q.target.itemPluralAr} في الصورة؟",
                                        "How many ${q.target.itemPluralEn} are here?"
                                    )
                                    NumberQuizMode.FIND_BY_AUDIO -> language.pick(
                                        "استمع ثم اختر الرقم الصحيح!",
                                        "Listen and pick the matching number!"
                                    )
                                    NumberQuizMode.MATCH_QUANTITY -> language.pick(
                                        "اختر الصورة التي تطابق الرقم:",
                                        "Pick the picture matching this number:"
                                    )
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = NoorInk,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(
                                onClick = {
                                    onSpeak(
                                        language.pick(q.target.nameAr, q.target.nameEn),
                                        language.isArabic
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Hear prompt", tint = level.accent)
                            }
                        }

                        when (q.mode) {
                            NumberQuizMode.COUNT_OBJECTS -> {
                                CountingVisualObjectsGrid(item = q.target, interactive = false)
                            }
                            NumberQuizMode.FIND_BY_AUDIO -> {
                                ChunkyButton(
                                    text = language.pick("اسمع اسم الرقم مجدداً", "Hear Number Again"),
                                    onClick = {
                                        onSpeak(language.pick(q.target.nameAr, q.target.nameEn), language.isArabic)
                                    },
                                    containerColor = level.accent,
                                    lipColor = level.accent.copy(alpha = 0.7f),
                                    leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White) }
                                )
                            }
                            NumberQuizMode.MATCH_QUANTITY -> {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(level.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "\u200E${q.target.value}\u200E",
                                        fontSize = 40.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // 2x2 Options Grid
                q.options.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { option ->
                            val isWrong = gentleWrongValue == option.value
                            BouncyCard(
                                containerColor = if (isWrong) Color(0xFFFFF4E5) else NoorWarmSurface,
                                lipColor = if (isWrong) NoorGoldDark else level.accent.copy(alpha = 0.4f),
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                onClick = {
                                    if (option.value == q.target.value) {
                                        gentleWrongValue = null
                                        onSpeak(
                                            language.pick(
                                                "أحسنت يا بطل! الإجابة ${q.target.nameAr}!",
                                                "Yay! Great job, it is ${q.target.nameEn}!"
                                            ),
                                            language.isArabic
                                        )
                                        onEarnReward(
                                            SubjectId.MATH.id,
                                            5,
                                            20,
                                            "ممتاز يا بطل! الرقم ${q.target.nameAr} صحيح!",
                                            "Awesome! ${q.target.value} (${q.target.nameEn}) is correct!"
                                        )
                                        questionIndex++
                                    } else {
                                        gentleWrongValue = option.value
                                        onSpeak(
                                            language.pick("محاولة حلوة! لنعُدّ معاً مرة ثانية.", "Nice try! Let's count gently together."),
                                            language.isArabic
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = if (q.mode == NumberQuizMode.MATCH_QUANTITY) 118.dp else 82.dp)
                                    .testTag("number_quiz_opt_${option.value}")
                            ) {
                                if (q.mode == NumberQuizMode.MATCH_QUANTITY) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CountingVisualObjectsGrid(item = option, interactive = false, compact = true)
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "\u200E${option.value}\u200E",
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isWrong) NoorGoldDark else level.accent
                                        )
                                        Text(
                                            text = language.pick(option.nameAr, option.nameEn),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NoorInkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (gentleWrongValue != null) {
                    Surface(
                        color = Color(0xFFFFF8E1),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NoorGold, RoundedCornerShape(16.dp))
                            .testTag("number_quiz_gentle_hint")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = NoorGoldDark)
                            Text(
                                text = language.pick(
                                    "محاولة جميلة! جرّب أن تعدّ الأشكال ببطء، أنت قريب جداً!",
                                    "Nice try! Count the shapes slowly — you're so close!"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF92400E),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
