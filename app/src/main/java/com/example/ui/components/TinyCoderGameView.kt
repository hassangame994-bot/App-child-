package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MujtahidContent
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*
import kotlinx.coroutines.delay

enum class CoderDir(val icon: ImageVector, val dx: Int, val dy: Int) {
    UP(Icons.Rounded.ArrowUpward, 0, -1),
    DOWN(Icons.Rounded.ArrowDownward, 0, 1),
    LEFT(Icons.AutoMirrored.Rounded.ArrowBack, -1, 0),
    RIGHT(Icons.AutoMirrored.Rounded.ArrowForward, 1, 0)
}

@Composable
fun TinyCoderGameView(
    language: AppLanguage,
    embeddedMode: Boolean = false,
    initialLevelIndex: Int = 0,
    onSpeak: (String, Boolean) -> Unit,
    onSpeakPraise: () -> Unit = {},
    onWon: () -> Unit,
    onBack: () -> Unit = {}
) {
    if (!embeddedMode) {
        BackHandler { onBack() }
    }

    val levels = MujtahidContent.tinyCoderLevels
    var levelIdx by remember(initialLevelIndex) { mutableIntStateOf(initialLevelIndex.coerceIn(0, levels.lastIndex)) }
    val level = levels[levelIdx.coerceIn(0, levels.lastIndex)]

    var commands by remember(levelIdx) { mutableStateOf(listOf<CoderDir>()) }
    var posCol by remember(levelIdx) { mutableIntStateOf(level.startCol) }
    var posRow by remember(levelIdx) { mutableIntStateOf(level.startRow) }
    var running by remember(levelIdx) { mutableStateOf(false) }
    var wonLevel by remember(levelIdx) { mutableStateOf(false) }
    var statusAr by remember(levelIdx) { mutableStateOf("") }
    var statusEn by remember(levelIdx) { mutableStateOf("") }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var c = level.startCol
        var r = level.startRow
        posCol = c
        posRow = r
        var hitWall = false
        for (cmd in commands) {
            delay(360L)
            val nc = (c + cmd.dx).coerceIn(0, level.gridSize - 1)
            val nr = (r + cmd.dy).coerceIn(0, level.gridSize - 1)
            if (Pair(nc, nr) in level.obstacles) {
                hitWall = true
                break
            }
            c = nc
            r = nr
            posCol = c
            posRow = r
        }
        running = false
        when {
            c == level.goalCol && r == level.goalRow -> {
                wonLevel = true
                statusAr = "ما شاء الله! وصلت للنجمة!"
                statusEn = "Awesome! You reached the star!"
                onSpeakPraise()
                if (embeddedMode || levelIdx == levels.lastIndex) {
                    onWon()
                }
            }
            hitWall -> {
                statusAr = "صخرة في الطريق! عدّل الأسهم وجرب ثاني"
                statusEn = "A rock is there! Adjust arrows and try again"
                onSpeak(language.pick(statusAr, statusEn), language.isArabic)
            }
            else -> {
                statusAr = "قرّبت جداً! أضف سهماً آخر"
                statusEn = "So close! Add another arrow"
            }
        }
    }

    val containerModifier = if (embeddedMode) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    }

    Column(
        modifier = containerModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!embeddedMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("coder_back_button")) {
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
                        text = language.pick("برمجة الصغار", "Tiny Coders"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorOceanDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(color = NoorSoftSky, shape = CircleShape) {
                    Text(
                        text = "\u200E${levelIdx + 1}/${levels.size}\u200E",
                        style = MaterialTheme.typography.labelLarge,
                        color = NoorOceanDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Text(
            text = language.pick(level.titleAr, level.titleEn),
            style = MaterialTheme.typography.titleLarge,
            color = NoorInk
        )

        // Visual 4x4 grid board
        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = NoorOcean.copy(alpha = 0.4f),
            cornerRadius = 24.dp,
            lipHeight = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(level.gridSize) { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(level.gridSize) { c ->
                            val isPlayer = posCol == c && posRow == r
                            val isGoal = level.goalCol == c && level.goalRow == r
                            val isRock = Pair(c, r) in level.obstacles
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isRock -> Color(0xFF94A3B8)
                                            isGoal -> NoorSoftLemon
                                            else -> NoorSoftMint
                                        }
                                    )
                                    .border(1.dp, NoorOutline.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isPlayer -> NoorMascot(size = 44.dp)
                                    isGoal -> Icon(Icons.Rounded.Star, contentDescription = "Goal", tint = NoorGold, modifier = Modifier.size(34.dp))
                                    isRock -> Icon(Icons.Rounded.Landscape, contentDescription = "Rock", tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Command Queue Strip
        Surface(
            color = NoorSoftSky,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (commands.isEmpty()) {
                    Text(
                        text = language.pick("اضغط على الأسهم بالأسفل...", "Tap arrows below..."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorOceanDark
                    )
                } else {
                    commands.forEach { cmd ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NoorOcean),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(cmd.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Big Chunky Direction Buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CoderDir.entries.forEach { dir ->
                BouncyCard(
                    containerColor = NoorOcean,
                    lipColor = NoorOceanDark,
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        if (!running && commands.size < level.maxSteps) {
                            commands = commands + dir
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(dir.icon, contentDescription = dir.name, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ChunkyButton(
                text = language.pick("مسح", "Clear"),
                onClick = {
                    if (!running) {
                        commands = emptyList()
                        posCol = level.startCol
                        posRow = level.startRow
                        statusAr = ""; statusEn = ""
                    }
                },
                containerColor = NoorWarmSurface,
                lipColor = NoorOutline,
                contentColor = NoorInk,
                modifier = Modifier.weight(0.9f)
            )
            ChunkyButton(
                text = language.pick("تحرّك!", "Run!"),
                onClick = {
                    if (!running && commands.isNotEmpty()) {
                        running = true
                    }
                },
                containerColor = NoorMeadow,
                lipColor = NoorMeadowDark,
                leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White) },
                modifier = Modifier.weight(1.3f)
            )
        }

        if (statusAr.isNotBlank()) {
            Text(
                text = language.pick(statusAr, statusEn),
                style = MaterialTheme.typography.titleMedium,
                color = if (wonLevel) NoorMeadowDark else NoorCoralDark,
                fontWeight = FontWeight.Bold
            )
        }

        if (!embeddedMode && wonLevel && levelIdx < levels.lastIndex) {
            ChunkyButton(
                text = language.pick("المستوى التالي", "Next Level"),
                onClick = { levelIdx++ },
                containerColor = NoorGold,
                lipColor = NoorGoldDark,
                contentColor = Color(0xFF7C2D12),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
