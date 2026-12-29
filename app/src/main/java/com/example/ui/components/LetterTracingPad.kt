package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.LetterCard
import com.example.model.pick
import com.example.ui.theme.*

/**
 * Duolingo ABC-inspired multi-sensory finger letter tracing studio.
 * Displays a crisp oversized letter guide where kids draw with glowing magic ink.
 */
@Composable
fun LetterTracingPad(
    letter: LetterCard,
    accent: Color,
    language: AppLanguage,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strokes = remember(letter.id) { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember(letter.id) { mutableStateOf<List<Offset>>(emptyList()) }
    var totalDistance by remember(letter.id) { mutableFloatStateOf(0f) }
    var completedFired by remember(letter.id) { mutableStateOf(false) }

    val targetDistance = 680f
    val progress = (totalDistance / targetDistance).coerceIn(0f, 1f)

    LaunchedEffect(progress) {
        if (progress >= 1f && !completedFired) {
            completedFired = true
            onCompleted()
        }
    }

    BouncyCard(
        containerColor = NoorWarmSurface,
        lipColor = accent.copy(alpha = 0.45f),
        cornerRadius = 28.dp,
        lipHeight = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Text(
                        text = language.pick("تتبّع الحرف بإصبعك", "Trace with your finger"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInk
                    )
                }
                IconButton(
                    onClick = {
                        strokes.clear()
                        activeStroke = emptyList()
                        totalDistance = 0f
                        completedFired = false
                    },
                    modifier = Modifier.testTag("tracing_clear_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Clear", tint = NoorInkMuted)
                }
            }

            // Tracing canvas pad
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(NoorCreamBg)
                    .pointerInput(letter.id) {
                        detectDragGestures(
                            onDragStart = { start ->
                                activeStroke = listOf(start)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val prev = activeStroke.lastOrNull()
                                val next = change.position
                                if (prev != null) {
                                    totalDistance += (next - prev).getDistance()
                                }
                                activeStroke = activeStroke + next
                            },
                            onDragEnd = {
                                if (activeStroke.size > 1) {
                                    strokes.add(activeStroke)
                                }
                                activeStroke = emptyList()
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Soft ruled notebook lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height / 2f
                    drawLine(NoorOutline, Offset(24f, midY - 56f), Offset(size.width - 24f, midY - 56f), strokeWidth = 2f)
                    drawLine(NoorOutline.copy(alpha = 0.7f), Offset(24f, midY), Offset(size.width - 24f, midY), strokeWidth = 2f)
                    drawLine(NoorOutline, Offset(24f, midY + 56f), Offset(size.width - 24f, midY + 56f), strokeWidth = 2f)
                }

                // Giant faint letter guide
                Text(
                    text = letter.symbol,
                    fontSize = 148.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent.copy(alpha = 0.18f)
                )

                // Kid's magic ink strokes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val all = strokes + if (activeStroke.size > 1) listOf(activeStroke) else emptyList()
                    all.forEach { pts ->
                        val p = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        // Outer soft glow
                        drawPath(
                            path = p,
                            color = accent.copy(alpha = 0.25f),
                            style = Stroke(width = 30f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        // Crisp bright ink core
                        drawPath(
                            path = p,
                            color = accent,
                            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        // Sparkle tip at end of active stroke
                        val end = pts.last()
                        drawSparkleStar(end, 14f, NoorGold)
                    }
                }

                if (completedFired) {
                    Surface(
                        color = NoorMeadow,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(
                                text = "+5",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Progress bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = if (completedFired) NoorMeadow else accent,
                trackColor = NoorSoftPeach
            )
        }
    }
}
