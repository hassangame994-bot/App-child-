package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicContent
import com.example.data.SpellingWordItem
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class SnakeDir(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: SnakeDir): Boolean = dx == -other.dx && dy == -other.dy
}

data class GridPos(val x: Int, val y: Int)

data class BoardLetterTile(
    val pos: GridPos,
    val letter: String,
    val isTarget: Boolean
)

object LetterSnakeCatalog {
    fun buildTiles(
        targetChar: String,
        isArabic: Boolean,
        occupied: Set<GridPos>,
        gridSize: Int = 8
    ): List<BoardLetterTile> {
        val decoyPool = if (isArabic) {
            listOf("ب", "ت", "ج", "ح", "ر", "ع", "ف", "ك", "ل", "م", "و")
        } else {
            listOf("A", "B", "D", "K", "P", "R", "T", "W", "Z")
        }.filter { it != targetChar }.shuffled()

        val freeCells = buildList {
            for (y in 0 until gridSize) {
                for (x in 0 until gridSize) {
                    val p = GridPos(x, y)
                    if (p !in occupied) add(p)
                }
            }
        }.shuffled()

        val result = mutableListOf<BoardLetterTile>()
        freeCells.getOrNull(0)?.let { result.add(BoardLetterTile(it, targetChar, isTarget = true)) }
        freeCells.getOrNull(1)?.let { result.add(BoardLetterTile(it, decoyPool.getOrElse(0) { "?" }, isTarget = false)) }
        freeCells.getOrNull(2)?.let { result.add(BoardLetterTile(it, decoyPool.getOrElse(1) { "?" }, isTarget = false)) }
        return result
    }
}

@Composable
fun LetterSnakeGameView(
    language: AppLanguage,
    embeddedMode: Boolean = false,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit = {},
    onWon: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!embeddedMode) {
        BackHandler { onBack() }
    }

    val gridSize = 8
    val roundsTarget = if (embeddedMode) 2 else 3
    val words = remember(language) { IslamicContent.spellingWords.shuffled().take(roundsTarget) }

    var roundIdx by remember { mutableIntStateOf(0) }
    var letterStep by remember(roundIdx) { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var hintText by remember(roundIdx, language) {
        mutableStateOf(
            language.pick(
                "وجّه الثعبان بالأسهم أو السحب ليأكل حروف الكلمة بالترتيب!",
                "Steer the snake with arrows or swipe to eat letters in order!"
            )
        )
    }

    val currentWord: SpellingWordItem = words[roundIdx.coerceIn(0, words.lastIndex)]
    val targetLetters = if (language.isArabic) currentWord.lettersAr else currentWord.lettersEn
    val neededLetter = targetLetters.getOrElse(letterStep) { "" }

    var snake by remember(roundIdx) {
        mutableStateOf(listOf(GridPos(3, 4), GridPos(2, 4), GridPos(1, 4)))
    }
    var direction by remember(roundIdx) { mutableStateOf(SnakeDir.RIGHT) }
    var pendingDir by remember(roundIdx) { mutableStateOf(SnakeDir.RIGHT) }
    var tiles by remember(roundIdx, letterStep, language) {
        mutableStateOf(
            if (neededLetter.isNotEmpty()) {
                LetterSnakeCatalog.buildTiles(neededLetter, language.isArabic, snake.toSet(), gridSize)
            } else emptyList()
        )
    }

    // Gentle child-paced snake loop
    LaunchedEffect(roundIdx, letterStep, finished, isPaused) {
        while (!finished && !isPaused && neededLetter.isNotEmpty()) {
            delay(430L)
            direction = pendingDir
            val head = snake.first()
            val nextHead = GridPos(
                x = (head.x + direction.dx + gridSize) % gridSize,
                y = (head.y + direction.dy + gridSize) % gridSize
            )

            // Self collision softens cleanly: trim back instead of frustrating game-over
            if (nextHead in snake.dropLast(1)) {
                snake = snake.take(3)
                hintText = language.pick("انتبه! تجنّب لمس جسم الثعبان!", "Careful! Don't bump the snake's tail!")
                continue
            }

            val hitTile = tiles.find { it.pos == nextHead }
            if (hitTile != null) {
                if (hitTile.isTarget) {
                    snake = listOf(nextHead) + snake
                    onSpeak(hitTile.letter, language.isArabic)
                    if (letterStep + 1 < targetLetters.size) {
                        letterStep += 1
                        hintText = language.pick(
                            "رائع! الآن ابحث عن حرف «${targetLetters[letterStep]}»",
                            "Awesome! Now find letter \"${targetLetters[letterStep]}\"!"
                        )
                    } else {
                        val completedWord = language.pick(currentWord.wordAr, currentWord.wordEn)
                        onSpeak(completedWord, language.isArabic)
                        if (roundIdx + 1 < words.size) {
                            roundIdx += 1
                        } else {
                            finished = true
                            onSpeakPraise()
                            onWon()
                        }
                    }
                } else {
                    // Gently respawn decoy elsewhere so child keeps going
                    snake = listOf(nextHead) + snake.dropLast(1)
                    hintText = language.pick(
                        "ليس هذا! ابحث عن الحرف الذهبي «$neededLetter»",
                        "Not that one! Find golden \"$neededLetter\""
                    )
                    onSpeak(language.pick("ابحث عن $neededLetter", "Find $neededLetter"), language.isArabic)
                    tiles = LetterSnakeCatalog.buildTiles(neededLetter, language.isArabic, snake.toSet(), gridSize)
                }
            } else {
                snake = listOf(nextHead) + snake.dropLast(1)
            }
        }
    }

    fun updateDir(next: SnakeDir) {
        if (!direction.isOpposite(next)) {
            pendingDir = next
        }
    }

    val containerContent: @Composable () -> Unit = {
        if (!embeddedMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("snake_back_button")) {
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
                        text = language.pick("ثعبان الحروف", "Letter Snake"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorMeadowDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                IconButton(onClick = { isPaused = !isPaused }) {
                    IconBadge(
                        icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        containerColor = NoorMeadow,
                        size = 42.dp,
                        iconSize = 22.dp
                    )
                }
            }
        }

        if (finished) {
            BouncyCard(
                containerColor = NoorSoftMint,
                lipColor = NoorMeadow,
                cornerRadius = 26.dp,
                lipHeight = 5.dp,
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
                        text = language.pick("ما شاء الله! بطل ثعبان الحروف!", "MashaAllah! Letter Snake Hero!"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = NoorMeadowDark,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    if (!embeddedMode) {
                        ChunkyButton(
                            text = language.pick("العب مجدداً", "Play Again"),
                            onClick = {
                                roundIdx = 0
                                letterStep = 0
                                finished = false
                                isPaused = false
                            },
                            containerColor = NoorMeadow,
                            lipColor = NoorMeadowDark,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            // Target Word & Real Photo Bar
            BouncyCard(
                containerColor = NoorSoftMint,
                lipColor = NoorMeadow.copy(alpha = 0.45f),
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RealWordPhoto(
                        keyOrCode = currentWord.artCode,
                        contentDescription = language.pick(currentWord.wordAr, currentWord.wordEn),
                        cornerRadius = 16.dp,
                        fallbackCode = currentWord.artCode,
                        modifier = Modifier.size(66.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = language.pick(
                                "كوّن كلمة: ${currentWord.wordAr} (${roundIdx + 1}/${words.size})",
                                "Spell: ${currentWord.wordEn} (${roundIdx + 1}/${words.size})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = NoorMeadowDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            targetLetters.forEachIndexed { idx, ch ->
                                val collected = idx < letterStep
                                val isCurrent = idx == letterStep
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                collected -> NoorMeadow
                                                isCurrent -> NoorGold
                                                else -> NoorWarmSurface
                                            }
                                        )
                                        .border(
                                            width = if (isCurrent) 2.dp else 1.dp,
                                            color = if (isCurrent) NoorGoldDark else NoorOutline,
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (collected) Color.White else NoorInk,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8x8 Interactive Snake Grid with Swipe Support
            var dragSumX by remember { mutableFloatStateOf(0f) }
            var dragSumY by remember { mutableFloatStateOf(0f) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFECFDF5))
                    .border(3.dp, NoorMeadow, RoundedCornerShape(22.dp))
                    .padding(6.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                dragSumX = 0f
                                dragSumY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragSumX += dragAmount.x
                                dragSumY += dragAmount.y
                                val threshold = 24f
                                if (abs(dragSumX) > threshold || abs(dragSumY) > threshold) {
                                    if (abs(dragSumX) > abs(dragSumY)) {
                                        updateDir(if (dragSumX > 0) SnakeDir.RIGHT else SnakeDir.LEFT)
                                    } else {
                                        updateDir(if (dragSumY > 0) SnakeDir.DOWN else SnakeDir.UP)
                                    }
                                    dragSumX = 0f
                                    dragSumY = 0f
                                }
                            }
                        )
                    }
                    .testTag("letter_snake_board")
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (y in 0 until gridSize) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (x in 0 until gridSize) {
                                val cell = GridPos(x, y)
                                val snakeIdx = snake.indexOf(cell)
                                val tile = tiles.find { it.pos == cell }
                                val cellBg = when {
                                    snakeIdx == 0 -> NoorTealDark
                                    snakeIdx > 0 -> NoorMeadow
                                    tile != null && tile.isTarget -> NoorGold
                                    tile != null -> NoorSoftPeach
                                    (x + y) % 2 == 0 -> Color.White.copy(alpha = 0.72f)
                                    else -> Color(0xFFD1FAE5).copy(alpha = 0.55f)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cellBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        snakeIdx == 0 -> Icon(
                                            Icons.Rounded.SentimentSatisfiedAlt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        tile != null -> Text(
                                            text = tile.letter,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (tile.isTarget) Color(0xFF7C2D12) else NoorCoralDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = hintText,
                style = MaterialTheme.typography.bodyMedium,
                color = NoorTealDark,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // Kid-friendly 56dp+ Touch D-Pad Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SnakeControlButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDesc = language.pick("أعلى", "Up"),
                    tag = "snake_up",
                    onClick = { updateDir(SnakeDir.UP) }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                    SnakeControlButton(
                        icon = Icons.Rounded.KeyboardArrowLeft,
                        contentDesc = language.pick("يسار", "Left"),
                        tag = "snake_left",
                        onClick = { updateDir(SnakeDir.LEFT) }
                    )
                    SnakeControlButton(
                        icon = Icons.Rounded.KeyboardArrowRight,
                        contentDesc = language.pick("يمين", "Right"),
                        tag = "snake_right",
                        onClick = { updateDir(SnakeDir.RIGHT) }
                    )
                }
                SnakeControlButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDesc = language.pick("أسفل", "Down"),
                    tag = "snake_down",
                    onClick = { updateDir(SnakeDir.DOWN) }
                )
            }
        }
    }

    if (embeddedMode) {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            containerContent()
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            containerContent()
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SnakeControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    tag: String,
    onClick: () -> Unit
) {
    BouncyCard(
        containerColor = NoorTeal,
        lipColor = NoorTealDark,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        onClick = onClick,
        modifier = Modifier
            .size(58.dp)
            .testTag(tag)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDesc, tint = Color.White, modifier = Modifier.size(34.dp))
        }
    }
}
