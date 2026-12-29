package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumContent
import com.example.model.AppLanguage
import com.example.model.GameType
import com.example.model.pick
import com.example.ui.components.BouncyCard
import com.example.ui.components.ChunkyButton
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GamesScreen(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onGameWon: (gameId: String, stars: Int, msgAr: String, msgEn: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<GameType?>(null) }

    when (activeGame) {
        GameType.MEMORY -> MemoryGameView(
            language = language,
            onSpeak = onSpeak,
            onWon = { moves ->
                onGameWon(
                    GameType.MEMORY.id,
                    8,
                    "ذاكرة بطل! انهيتها في $moves محاولة",
                    "Memory hero! Finished in $moves moves"
                )
            },
            onBack = { activeGame = null }
        )
        GameType.OBSERVATION -> OddOneGameView(
            language = language,
            onSpeak = onSpeak,
            onWon = {
                onGameWon(
                    GameType.OBSERVATION.id,
                    8,
                    "ملاحظة حادة! أنهيت كل الجولات",
                    "Sharp eyes! You beat every round"
                )
            },
            onBack = { activeGame = null }
        )
        GameType.PUZZLE -> PatternPuzzleView(
            language = language,
            onSpeak = onSpeak,
            onWon = {
                onGameWon(
                    GameType.PUZZLE.id,
                    8,
                    "عبقري الأنماط! +8 نجوم",
                    "Pattern genius! +8 stars"
                )
            },
            onBack = { activeGame = null }
        )
        null -> {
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
                            text = language.pick("صالة الألعاب الذكية 🎮", "Brain Games Arcade 🎮"),
                            style = MaterialTheme.typography.headlineLarge,
                            color = NoorInk
                        )
                        Text(
                            text = language.pick(
                                "العب واكسب النجوم مع ألعاب الذاكرة والملاحظة والألغاز",
                                "Play memory, observation & pattern puzzles to earn stars"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted
                        )
                    }
                }

                items(GameType.entries) { game ->
                    BouncyCard(
                        containerColor = game.accent,
                        lipColor = game.accentDark,
                        cornerRadius = 28.dp,
                        lipHeight = 6.dp,
                        onClick = { activeGame = game },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("game_card_${game.id}")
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
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = game.emoji, fontSize = 38.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = language.pick(game.titleAr, game.titleEn),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(game.descAr, game.descEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = NoorGold,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = language.pick("العب الآن +8 ⭐", "Play Now +8 ⭐"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF7C2D12),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameHeaderBar(
    title: String,
    accent: Color,
    onBack: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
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
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (trailing != null) trailing()
    }
}

private data class MemoryCardState(
    val id: Int,
    val emoji: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
private fun MemoryGameView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onWon: (moves: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    fun createDeck(): List<MemoryCardState> =
        (CurriculumContent.memoryEmojiPool + CurriculumContent.memoryEmojiPool)
            .shuffled()
            .mapIndexed { idx, emoji -> MemoryCardState(idx, emoji) }

    var deck by remember { mutableStateOf(createDeck()) }
    var firstFlippedId by remember { mutableStateOf<Int?>(null) }
    var secondFlippedId by remember { mutableStateOf<Int?>(null) }
    var lockBoard by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var wonReported by remember { mutableStateOf(false) }

    val allMatched = deck.all { it.isMatched }

    LaunchedEffect(secondFlippedId) {
        val aId = firstFlippedId
        val bId = secondFlippedId
        if (aId != null && bId != null) {
            lockBoard = true
            val cardA = deck.first { it.id == aId }
            val cardB = deck.first { it.id == bId }
            delay(650L)
            deck = if (cardA.emoji == cardB.emoji) {
                onSpeak(language.pick("رائع!", "Match!"), language.isArabic)
                deck.map {
                    if (it.id == aId || it.id == bId) it.copy(isMatched = true) else it
                }
            } else {
                deck.map {
                    if (it.id == aId || it.id == bId) it.copy(isFlipped = false) else it
                }
            }
            firstFlippedId = null
            secondFlippedId = null
            lockBoard = false
        }
    }

    LaunchedEffect(allMatched) {
        if (allMatched && !wonReported) {
            wonReported = true
            onWon(moves)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GameHeaderBar(
            title = language.pick("لعبة الذاكرة 🃏", "Memory Match 🃏"),
            accent = NoorLavenderDark,
            onBack = onBack,
            trailing = {
                IconButton(onClick = {
                    deck = createDeck()
                    firstFlippedId = null
                    secondFlippedId = null
                    lockBoard = false
                    moves = 0
                    wonReported = false
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = NoorLavender)
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatBadge(
                label = language.pick("المحاولات", "Moves"),
                value = moves.toString(),
                bg = NoorSoftLavender,
                color = NoorLavenderDark
            )
            StatBadge(
                label = language.pick("الأزواج", "Matched"),
                value = "\u200E${deck.count { it.isMatched } / 2}/6\u200E",
                bg = NoorSoftMint,
                color = NoorTealDark
            )
        }

        // 4x3 tactile flipping grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            deck.chunked(3).forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCards.forEach { card ->
                        val revealed = card.isFlipped || card.isMatched
                        val rotation by animateFloatAsState(
                            targetValue = if (revealed) 0f else 180f,
                            animationSpec = tween(260),
                            label = "flip"
                        )
                        BouncyCard(
                            containerColor = when {
                                card.isMatched -> NoorSoftMint
                                revealed -> NoorWarmSurface
                                else -> NoorLavender
                            },
                            lipColor = when {
                                card.isMatched -> NoorTeal
                                revealed -> NoorOutline
                                else -> NoorLavenderDark
                            },
                            cornerRadius = 20.dp,
                            lipHeight = 4.dp,
                            onClick = {
                                if (!lockBoard && !card.isFlipped && !card.isMatched) {
                                    deck = deck.map { if (it.id == card.id) it.copy(isFlipped = true) else it }
                                    if (firstFlippedId == null) {
                                        firstFlippedId = card.id
                                    } else {
                                        secondFlippedId = card.id
                                        moves++
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 12f * density
                                }
                        ) {
                            Text(
                                text = if (revealed) card.emoji else "⭐",
                                fontSize = if (revealed) 38.sp else 26.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }

        if (allMatched) {
            ChunkyButton(
                text = language.pick("العب مجدداً 🔄", "Play Again 🔄"),
                onClick = {
                    deck = createDeck()
                    firstFlippedId = null
                    secondFlippedId = null
                    moves = 0
                    wonReported = false
                },
                containerColor = NoorMeadow,
                lipColor = NoorMeadowDark,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun OddOneGameView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onWon: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val rounds = CurriculumContent.oddOneRounds
    var roundIdx by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var wrongIdx by remember { mutableStateOf<Int?>(null) }

    val round = rounds[roundIdx.coerceIn(0, rounds.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameHeaderBar(
            title = language.pick("الملاحظة السريعة 🔍", "Spot the Odd One 🔍"),
            accent = NoorTealDark,
            onBack = onBack
        )

        LinearProgressIndicator(
            progress = { if (finished) 1f else (roundIdx + 1) / rounds.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = NoorTeal,
            trackColor = NoorSoftMint
        )

        BouncyCard(
            containerColor = NoorSoftMint,
            lipColor = NoorTeal.copy(alpha = 0.4f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = language.pick("أين الشكل المختلف؟", "Tap the one that looks different!"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
                Text(
                    text = language.pick(round.hintAr, round.hintEn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorTealDark
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            round.gridEmojis.chunked(3).forEachIndexed { r, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEachIndexed { c, emoji ->
                        val flatIdx = r * 3 + c
                        val isWrong = wrongIdx == flatIdx
                        BouncyCard(
                            containerColor = if (isWrong) Color(0xFFFFE4E6) else NoorWarmSurface,
                            lipColor = if (isWrong) NoorRose else NoorOutline,
                            cornerRadius = 22.dp,
                            lipHeight = 5.dp,
                            onClick = {
                                if (!finished) {
                                    if (flatIdx == round.oddIndex) {
                                        wrongIdx = null
                                        if (roundIdx < rounds.lastIndex) {
                                            roundIdx++
                                            onSpeak(language.pick("ممتاز!", "Found it!"), language.isArabic)
                                        } else {
                                            finished = true
                                            onWon()
                                        }
                                    } else {
                                        wrongIdx = flatIdx
                                        onSpeak(language.pick("ركّز جيداً!", "Look closely!"), language.isArabic)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .testTag("odd_tile_$flatIdx")
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 44.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }

        if (finished) {
            ChunkyButton(
                text = language.pick("العب مجدداً 🔄", "Play Again 🔄"),
                onClick = {
                    roundIdx = 0
                    finished = false
                    wrongIdx = null
                },
                containerColor = NoorTeal,
                lipColor = NoorTealDark,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PatternPuzzleView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onWon: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val rounds = CurriculumContent.patternRounds
    var roundIdx by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var wrongOpt by remember { mutableStateOf<String?>(null) }

    val round = rounds[roundIdx.coerceIn(0, rounds.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameHeaderBar(
            title = language.pick("الألغاز والأنماط 🧩", "Pattern Puzzle 🧩"),
            accent = NoorCoralDark,
            onBack = onBack
        )

        LinearProgressIndicator(
            progress = { if (finished) 1f else (roundIdx + 1) / rounds.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = NoorCoral,
            trackColor = NoorSoftPeach
        )

        BouncyCard(
            containerColor = NoorSoftPeach,
            lipColor = NoorCoral.copy(alpha = 0.4f),
            cornerRadius = 26.dp,
            lipHeight = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = language.pick("أكمل النمط التالي!", "Complete the pattern!"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    round.sequence.forEach { symbol ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (symbol == "❓") NoorGold else NoorWarmSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = symbol, fontSize = 26.sp)
                        }
                    }
                }
                Text(
                    text = language.pick(round.tipAr, round.tipEn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorCoralDark,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            round.options.forEach { option ->
                val isWrong = wrongOpt == option
                BouncyCard(
                    containerColor = if (isWrong) Color(0xFFFFE4E6) else NoorWarmSurface,
                    lipColor = if (isWrong) NoorRose else NoorCoral.copy(alpha = 0.4f),
                    cornerRadius = 24.dp,
                    lipHeight = 5.dp,
                    onClick = {
                        if (!finished) {
                            if (option == round.answer) {
                                wrongOpt = null
                                if (roundIdx < rounds.lastIndex) {
                                    roundIdx++
                                    onSpeak(language.pick("ذكي جداً!", "Smart!"), language.isArabic)
                                } else {
                                    finished = true
                                    onWon()
                                }
                            } else {
                                wrongOpt = option
                                onSpeak(language.pick("جرب شكلاً آخر", "Try another shape"), language.isArabic)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                ) {
                    Text(
                        text = option,
                        fontSize = 42.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        if (finished) {
            ChunkyButton(
                text = language.pick("العب مجدداً 🔄", "Play Again 🔄"),
                onClick = {
                    roundIdx = 0
                    finished = false
                    wrongOpt = null
                },
                containerColor = NoorCoral,
                lipColor = NoorCoralDark,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun StatBadge(label: String, value: String, bg: Color, color: Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.ExtraBold)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = NoorInkMuted)
        }
    }
}
