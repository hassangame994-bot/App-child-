package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*

private data class XylophoneKey(
    val noteName: String,
    val labelAr: String,
    val freqHz: Double,
    val color: Color,
    val darkColor: Color,
    val heightFraction: Float
)

/**
 * Interactive 8-note rainbow xylophone studio with real synthesized marimba frequencies
 * and a guided melody game ("Twinkle Star") where kids tap the glowing key!
 */
@Composable
fun MusicalXylophoneView(
    language: AppLanguage,
    onPlayNote: (Double) -> Unit,
    onMelodyComplete: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val keys = remember {
        listOf(
            XylophoneKey("C", "دو", 523.25, NoorRose, NoorRoseDark, 1.00f),
            XylophoneKey("D", "ري", 587.33, NoorCoral, NoorCoralDark, 0.93f),
            XylophoneKey("E", "مي", 659.25, NoorGold, NoorGoldDark, 0.86f),
            XylophoneKey("F", "فا", 698.46, NoorMeadow, NoorMeadowDark, 0.80f),
            XylophoneKey("G", "صول", 783.99, NoorTeal, NoorTealDark, 0.74f),
            XylophoneKey("A", "لا", 880.00, NoorOcean, NoorOceanDark, 0.68f),
            XylophoneKey("B", "سي", 987.77, NoorLavender, NoorLavenderDark, 0.62f),
            XylophoneKey("C+", "دو", 1046.50, Color(0xFFEC4899), Color(0xFFBE185D), 0.56f)
        )
    }

    // Guided melody sequence: C C G G A A G (Twinkle Star!)
    val melody = remember { listOf(0, 0, 4, 4, 5, 5, 4) }
    var guidedMode by remember { mutableStateOf(true) }
    var melodyStep by remember { mutableIntStateOf(0) }
    var targetIdx = if (guidedMode && melodyStep < melody.size) melody[melodyStep] else -1

    val pulse by rememberInfiniteTransition(label = "key_pulse").animateFloat(
        initialValue = 0.88f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "p"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("music_back_button")) {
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
                    text = language.pick("إكسيليفون النغمات", "Music Xylophone"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
            }
            Surface(
                onClick = {
                    guidedMode = !guidedMode
                    melodyStep = 0
                },
                color = if (guidedMode) NoorGold else NoorWarmSurface,
                shape = CircleShape,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .border(1.dp, if (guidedMode) NoorGoldDark else NoorOutline, CircleShape)
            ) {
                Text(
                    text = if (guidedMode) language.pick("تحدي اللحن", "Melody Mode") else language.pick("عزف حر", "Free Play"),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (guidedMode) Color(0xFF7C2D12) else NoorInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        BouncyCard(
            containerColor = NoorSoftLavender,
            lipColor = NoorLavender.copy(alpha = 0.4f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(Icons.Rounded.MusicNote, NoorLavender, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (guidedMode) {
                            language.pick("اعزف لحن النجمة الصغيرة", "Play Twinkle Star!")
                        } else {
                            language.pick("اضغط على المفاتيح واصنع لحنك", "Tap bars to compose music!")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInk
                    )
                    if (guidedMode) {
                        LinearProgressIndicator(
                            progress = { melodyStep / melody.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .height(8.dp)
                                .clip(CircleShape),
                            color = NoorLavender,
                            trackColor = Color.White
                        )
                    }
                }
            }
        }

        // Tactile Rainbow Xylophone Bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            keys.forEachIndexed { idx, key ->
                val isTarget = idx == targetIdx
                BouncyCard(
                    containerColor = key.color.copy(alpha = if (isTarget) pulse else 1f),
                    lipColor = key.darkColor,
                    cornerRadius = 18.dp,
                    lipHeight = 6.dp,
                    onClick = {
                        onPlayNote(key.freqHz)
                        if (guidedMode && idx == targetIdx) {
                            melodyStep++
                            if (melodyStep >= melody.size) {
                                melodyStep = 0
                                onMelodyComplete()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(key.heightFraction)
                        .border(
                            width = if (isTarget) 3.dp else 0.dp,
                            color = if (isTarget) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("xylo_key_$idx")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isTarget) 18.dp else 12.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (isTarget) 0.95f else 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTarget) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = key.darkColor, modifier = Modifier.size(12.dp))
                            }
                        }
                        Text(
                            text = if (language.isArabic) key.labelAr else key.noteName,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
