package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
import com.example.data.MujtahidContent
import com.example.data.VoiceNasheed
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Voice-only children's Nasheeds (ZERO musical instruments / no backing music),
 * featuring gentle rhythmic spoken lines and a swaying animated mascot.
 */
@Composable
fun VoiceNasheedsScreen(
    language: AppLanguage,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onReward: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onStopSpeaking()
        onBack()
    }

    var activeNasheed by remember { mutableStateOf<VoiceNasheed?>(null) }

    if (activeNasheed != null) {
        VoiceNasheedPlayer(
            nasheed = activeNasheed!!,
            language = language,
            onSpeak = onSpeak,
            onStopSpeaking = onStopSpeaking,
            onCompleted = onReward,
            onBack = {
                onStopSpeaking()
                activeNasheed = null
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("nasheeds_back_button")) {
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
                Column {
                    Text(
                        text = language.pick("أناشيد بدون موسيقى", "Voice-Only Nasheeds"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick("أصوات هادئة فقط بدون أي آلات موسيقية", "Pure gentle voice • zero musical instruments"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorTealDark
                    )
                }
            }
        }

        items(MujtahidContent.voiceNasheeds, key = { it.id }) { item ->
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = item.accent.copy(alpha = 0.45f),
                cornerRadius = 24.dp,
                lipHeight = 5.dp,
                onClick = { activeNasheed = item },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VectorPictogram(code = item.artCode, size = 50.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.pick(item.titleAr, item.titleEn),
                            style = MaterialTheme.typography.titleLarge,
                            color = NoorInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(item.subtitleAr, item.subtitleEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.PlayCircleFilled,
                        contentDescription = null,
                        tint = item.accent,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceNasheedPlayer(
    nasheed: VoiceNasheed,
    language: AppLanguage,
    embeddedMode: Boolean = false,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit = {},
    onCompleted: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    if (!embeddedMode) {
        BackHandler {
            onStopSpeaking()
            onBack()
        }
    }

    val lines = if (language.isArabic) nasheed.linesAr else nasheed.linesEn
    var activeLine by remember { mutableIntStateOf(-1) }
    var playing by remember { mutableStateOf(false) }

    LaunchedEffect(playing, nasheed.id, language) {
        if (!playing) return@LaunchedEffect
        lines.forEachIndexed { idx, line ->
            activeLine = idx
            onSpeak(line, language.isArabic)
            delay(2800L)
        }
        playing = false
        onCompleted()
    }

    val sway by rememberInfiniteTransition(label = "nasheed_sway").animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway_deg"
    )

    Column(
        modifier = Modifier
            .then(if (embeddedMode) Modifier.fillMaxWidth() else Modifier.fillMaxSize().padding(16.dp))
            .widthIn(max = 700.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!embeddedMode) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                }
                Text(
                    text = language.pick(nasheed.titleAr, nasheed.titleEn),
                    style = MaterialTheme.typography.headlineMedium,
                    color = nasheed.accent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Surface(color = NoorSoftMint, shape = CircleShape) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = NoorTealDark, modifier = Modifier.size(16.dp))
                Text(
                    text = language.pick("صوت فقط • بلا موسيقى", "Voice Only • No Music"),
                    style = MaterialTheme.typography.labelLarge,
                    color = NoorTealDark
                )
            }
        }

        NoorMascot(
            size = 92.dp,
            modifier = Modifier.graphicsLayer {
                rotationZ = if (playing) sway else 0f
            }
        )

        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = nasheed.accent.copy(alpha = 0.45f),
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
                lines.forEachIndexed { idx, line ->
                    val isCurrent = idx == activeLine
                    Surface(
                        color = if (isCurrent) nasheed.accent.copy(alpha = 0.16f) else Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (isCurrent) nasheed.accent else NoorInk,
                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 34.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        ChunkyButton(
            text = if (playing) {
                language.pick("إيقاف النشيد", "Stop Chant")
            } else {
                language.pick("شغّل النشيد بصوت نور", "Play Voice Chant")
            },
            onClick = {
                if (playing) {
                    playing = false
                    onStopSpeaking()
                } else {
                    playing = true
                }
            },
            containerColor = nasheed.accent,
            lipColor = nasheed.accent.copy(alpha = 0.72f),
            leadingIcon = {
                Icon(
                    if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
