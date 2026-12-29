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
import androidx.compose.material.icons.rounded.*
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
import com.example.data.AiQuizUiState
import com.example.data.AiReviewUiState
import com.example.data.CurriculumContent
import com.example.data.local.QuizMistakeEntity
import com.example.model.AppLanguage
import com.example.model.GameType
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GamesScreen(
    language: AppLanguage,
    aiQuizState: AiQuizUiState,
    aiReviewState: AiReviewUiState,
    recentMistakes: List<QuizMistakeEntity> = emptyList(),
    onGenerateAiQuiz: (String) -> Unit,
    onRequestAiReview: (Int, Int, String, List<String>) -> Unit,
    onResetAiStates: () -> Unit,
    onRecordMistake: (String, String) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit = {},
    onPlayNote: (Double) -> Unit,
    onGameWon: (gameId: String, stars: Int, msgAr: String, msgEn: String) -> Unit,
    initialOpenQuizHub: Boolean = false,
    onQuizHubOpened: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<GameType?>(null) }
    var openXylophone by remember { mutableStateOf(false) }
    var openQuizHub by remember { mutableStateOf(false) }

    LaunchedEffect(initialOpenQuizHub) {
        if (initialOpenQuizHub) {
            openQuizHub = true
            onQuizHubOpened()
        }
    }

    if (openQuizHub) {
        SmartQuizHubScreen(
            language = language,
            aiQuizState = aiQuizState,
            aiReviewState = aiReviewState,
            recentMistakes = recentMistakes,
            onGenerateAiQuiz = onGenerateAiQuiz,
            onRequestAiReview = onRequestAiReview,
            onResetAiStates = onResetAiStates,
            onSpeak = onSpeak,
            onSpeakPraise = onSpeakPraise,
            onRecordMistake = onRecordMistake,
            onQuizReward = { stars, _, msgAr, msgEn ->
                onGameWon("quiz", stars, msgAr, msgEn)
            },
            onBack = {
                onResetAiStates()
                openQuizHub = false
            }
        )
        return
    }

    if (openXylophone) {
        MusicalXylophoneView(
            language = language,
            onPlayNote = onPlayNote,
            onMelodyComplete = {
                onGameWon(
                    "music",
                    10,
                    "عازف مبدع! أتقنت لحن النجمة",
                    "Amazing musician! You played Twinkle Star!"
                )
            },
            onBack = { openXylophone = false }
        )
        return
    }

    when (activeGame) {
        GameType.MEMORY -> MemoryGameView(
            language = language,
            onSpeak = onSpeak,
            onWon = { moves ->
                onGameWon(
                    GameType.MEMORY.id,
                    8,
                    "ذاكرة بطل! أنهيتها في $moves محاولة",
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
                    "عبقري الأنماط! عمل رائع",
                    "Pattern genius! Awesome job"
                )
            },
            onBack = { activeGame = null }
        )
        GameType.SNAKE -> LetterSnakeGameView(
            language = language,
            embeddedMode = false,
            onSpeak = onSpeak,
            onSpeakPraise = onSpeakPraise,
            onWon = {
                onGameWon(
                    GameType.SNAKE.id,
                    10,
                    "بارك الله فيك! أكلت كل الحروف بالترتيب!",
                    "Awesome! You spelled the word with the snake!"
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconBadge(
                            icon = Icons.Rounded.SportsEsports,
                            containerColor = NoorTeal,
                            size = 48.dp,
                            iconSize = 26.dp
                        )
                        Column {
                            Text(
                                text = language.pick("صالة الألعاب والموسيقى", "Games & Music Arcade"),
                                style = MaterialTheme.typography.headlineLarge,
                                color = NoorInk
                            )
                            Text(
                                text = language.pick(
                                    "تحديات ذكاء وموسيقى تفاعلية لتنمية التركيز",
                                    "Brain games & musical studio to spark curiosity"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted
                            )
                        }
                    }
                }

                // Featured Smart AI Quiz & Thinking Hub Card
                item {
                    BouncyCard(
                        containerColor = Color(0xFF7C3AED),
                        lipColor = Color(0xFF5B21B6),
                        cornerRadius = 28.dp,
                        lipHeight = 6.dp,
                        onClick = { openQuizHub = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("game_card_smart_quiz")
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
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(color = NoorGold, shape = CircleShape) {
                                    Text(
                                        text = language.pick("ذكاء اصطناعي", "AI SMART QUIZ"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF7C2D12),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = language.pick("قسم الاختبارات الذكية", "Smart Quiz & AI Coach"),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(
                                        "صور وكلمات • توصيل حروف • نعم/لا • أحاديث • ذكاء اصطناعي",
                                        "Pictures • Spelling • Yes/No • Hadith • AI Coach"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                // NEW: Featured Rainbow Musical Xylophone Card
                item {
                    BouncyCard(
                        containerColor = NoorGold,
                        lipColor = NoorGoldDark,
                        cornerRadius = 28.dp,
                        lipHeight = 6.dp,
                        onClick = { openXylophone = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("game_card_xylophone")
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
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Piano,
                                    contentDescription = null,
                                    tint = Color(0xFF7C2D12),
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(color = Color(0xFF7C2D12), shape = CircleShape) {
                                    Text(
                                        text = language.pick("جديد", "NEW"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = language.pick("إكسيليفون النغمات", "Music Xylophone"),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color(0xFF451A03),
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick("اعزف ألحاناً حقيقية أو تعلّم لحن النجمة", "Play real chimes or follow Twinkle Star"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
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
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = gameIcon(game),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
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
                                Surface(color = NoorGold, shape = CircleShape) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = language.pick("العب الآن +8", "Play Now +8"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF7C2D12)
                                        )
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFF7C2D12), modifier = Modifier.size(14.dp))
                                    }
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
    val artCode: String,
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

    val pool = remember { listOf("lion", "rabbit", "panda", "fox", "owl", "butterfly") }
    fun createDeck(): List<MemoryCardState> =
        (pool + pool).shuffled().mapIndexed { idx, code -> MemoryCardState(idx, code) }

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
            deck = if (cardA.artCode == cardB.artCode) {
                onSpeak(language.pick("رائع!", "Match!"), language.isArabic)
                deck.map { if (it.id == aId || it.id == bId) it.copy(isMatched = true) else it }
            } else {
                deck.map { if (it.id == aId || it.id == bId) it.copy(isFlipped = false) else it }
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
            title = language.pick("لعبة الذاكرة", "Memory Match"),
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

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBadge(language.pick("المحاولات", "Moves"), moves.toString(), NoorSoftLavender, NoorLavenderDark)
            StatBadge(language.pick("الأزواج", "Matched"), "\u200E${deck.count { it.isMatched } / 2}/6\u200E", NoorSoftMint, NoorTealDark)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            deck.chunked(3).forEach { rowCards ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    if (firstFlippedId == null) firstFlippedId = card.id
                                    else {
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
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (revealed) {
                                    RealWordPhoto(
                                        keyOrCode = card.artCode,
                                        contentDescription = card.artCode,
                                        fallbackCode = card.artCode,
                                        cornerRadius = 16.dp,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (allMatched) {
            ChunkyButton(
                text = language.pick("العب مجدداً", "Play Again"),
                onClick = {
                    deck = createDeck()
                    firstFlippedId = null
                    secondFlippedId = null
                    moves = 0
                    wonReported = false
                },
                containerColor = NoorMeadow,
                lipColor = NoorMeadowDark,
                leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

private data class VectorOddRound(
    val codes: List<String>,
    val oddIndex: Int,
    val hintAr: String,
    val hintEn: String
)

@Composable
private fun OddOneGameView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onWon: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val rounds = remember {
        listOf(
            VectorOddRound(listOf("apple", "apple", "apple", "green_apple", "apple", "apple", "apple", "apple", "apple"), 3, "ابحث عن التفاحة الخضراء", "Find the green apple!"),
            VectorOddRound(listOf("star", "star", "moon", "star", "star", "star", "star", "star", "star"), 2, "ابحث عن الهلال", "Spot the crescent moon!"),
            VectorOddRound(listOf("blue_dot", "blue_dot", "blue_dot", "blue_dot", "yellow_dot", "blue_dot", "blue_dot", "blue_dot", "blue_dot"), 4, "أين الدائرة الصفراء؟", "Find the yellow circle!"),
            VectorOddRound(listOf("fish", "fish", "planet", "fish", "fish", "fish", "fish", "fish", "fish"), 2, "من لا يعيش في البحر؟", "Which one isn't a fish?"),
            VectorOddRound(listOf("flower", "flower", "flower", "flower", "flower", "flower", "sun", "flower", "flower"), 6, "ابحث عن الشمس المشرقة", "Spot the bright sun!")
        )
    }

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
        GameHeaderBar(language.pick("الملاحظة السريعة", "Spot the Odd One"), NoorTealDark, onBack)

        LinearProgressIndicator(
            progress = { if (finished) 1f else (roundIdx + 1) / rounds.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = NoorTeal,
            trackColor = NoorSoftMint
        )

        BouncyCard(containerColor = NoorSoftMint, lipColor = NoorTeal.copy(alpha = 0.4f), cornerRadius = 24.dp, lipHeight = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(language.pick("أين الشكل المختلف؟", "Tap the odd one out!"), style = MaterialTheme.typography.titleLarge, color = NoorInk)
                Text(language.pick(round.hintAr, round.hintEn), style = MaterialTheme.typography.bodyMedium, color = NoorTealDark)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            round.codes.chunked(3).forEachIndexed { r, rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEachIndexed { c, code ->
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
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                VectorPictogram(code = code, size = 56.dp)
                            }
                        }
                    }
                }
            }
        }

        if (finished) {
            ChunkyButton(
                text = language.pick("العب مجدداً", "Play Again"),
                onClick = { roundIdx = 0; finished = false; wrongIdx = null },
                containerColor = NoorTeal,
                lipColor = NoorTealDark,
                leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

private data class VectorPatternRound(
    val sequence: List<String>,
    val options: List<String>,
    val answer: String,
    val tipAr: String,
    val tipEn: String
)

@Composable
private fun PatternPuzzleView(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onWon: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val rounds = remember {
        listOf(
            VectorPatternRound(listOf("apple", "banana", "apple", "banana", "?"), listOf("apple", "berry", "orange"), "apple", "تفاحة ثم موزة بالتناوب", "Apple then banana!"),
            VectorPatternRound(listOf("star", "star", "moon", "star", "star", "?"), listOf("sun", "moon", "star"), "moon", "نجمتان ثم هلال", "Two stars then a moon!"),
            VectorPatternRound(listOf("blue_dot", "green_dot", "yellow_dot", "blue_dot", "green_dot", "?"), listOf("red_dot", "yellow_dot", "blue_dot"), "yellow_dot", "أزرق، أخضر، أصفر", "Blue, green, then yellow!"),
            VectorPatternRound(listOf("lion", "rabbit", "lion", "rabbit", "?"), listOf("lion", "panda", "owl"), "lion", "أسد ثم أرنب بالتناوب", "Lion, rabbit, lion..."),
            VectorPatternRound(listOf("triangle", "diamond", "triangle", "diamond", "?"), listOf("blue_dot", "triangle", "green_dot"), "triangle", "مثلث ثم معيّن", "Triangle then diamond!")
        )
    }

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
        GameHeaderBar(language.pick("الألغاز والأنماط", "Pattern Puzzle"), NoorCoralDark, onBack)

        LinearProgressIndicator(
            progress = { if (finished) 1f else (roundIdx + 1) / rounds.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = NoorCoral,
            trackColor = NoorSoftPeach
        )

        BouncyCard(containerColor = NoorSoftPeach, lipColor = NoorCoral.copy(alpha = 0.4f), cornerRadius = 26.dp, lipHeight = 5.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(language.pick("أكمل النمط التالي", "Complete the pattern!"), style = MaterialTheme.typography.titleLarge, color = NoorInk)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    round.sequence.forEach { code ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (code == "?") NoorGold else NoorWarmSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (code == "?") {
                                Icon(Icons.Rounded.QuestionMark, contentDescription = null, tint = Color(0xFF7C2D12), modifier = Modifier.size(26.dp))
                            } else {
                                VectorPictogram(code = code, size = 34.dp)
                            }
                        }
                    }
                }
                Text(language.pick(round.tipAr, round.tipEn), style = MaterialTheme.typography.bodyMedium, color = NoorCoralDark, textAlign = TextAlign.Center)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    modifier = Modifier.weight(1f).height(94.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        VectorPictogram(code = option, size = 54.dp)
                    }
                }
            }
        }

        if (finished) {
            ChunkyButton(
                text = language.pick("العب مجدداً", "Play Again"),
                onClick = { roundIdx = 0; finished = false; wrongOpt = null },
                containerColor = NoorCoral,
                lipColor = NoorCoralDark,
                leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun StatBadge(label: String, value: String, bg: Color, color: Color) {
    Surface(color = bg, shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.ExtraBold)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = NoorInkMuted)
        }
    }
}
