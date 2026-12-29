package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GameType
import com.example.model.SubjectId
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Crisp Material Rounded icons mapping for every learning subject & game (zero raw emojis).
 */
fun subjectIcon(subject: SubjectId): ImageVector = when (subject) {
    SubjectId.LETTERS -> Icons.Rounded.Translate
    SubjectId.MATH -> Icons.Rounded.Calculate
    SubjectId.VALUES -> Icons.Rounded.Favorite
    SubjectId.SCIENCE -> Icons.Rounded.Science
    SubjectId.NATURE -> Icons.Rounded.Forest
}

fun gameIcon(game: GameType): ImageVector = when (game) {
    GameType.MEMORY -> Icons.Rounded.GridView
    GameType.OBSERVATION -> Icons.Rounded.Search
    GameType.PUZZLE -> Icons.Rounded.Extension
    GameType.SNAKE -> Icons.Rounded.AltRoute
}

/**
 * Friendly animated Noor Star-Owl Mascot drawn with layered flat-vector shapes.
 * Breathes gently, blinks naturally, and reacts cheerfully when tapped.
 */
@Composable
fun NoorMascot(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    onClick: (() -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "mascot")
    val breath by infinite.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val blinkProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                0f at 0
                0f at 3200
                1f at 3360
                0f at 3520
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )
    val sparklePulse by infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "sparkle"
    )

    Box(
        modifier = modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = w.coerceAtMost(h) * 0.36f * breath

            // Soft golden halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NoorGold.copy(alpha = 0.32f * sparklePulse), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(cx, cy)
            )

            // 5-point plump rounded star body
            drawRoundedStar(
                center = Offset(cx, cy + h * 0.02f),
                outerRadius = r * 1.18f,
                innerRadius = r * 0.72f,
                color = NoorGoldDark,
                rotationOffset = -90f
            )
            drawRoundedStar(
                center = Offset(cx, cy - h * 0.01f),
                outerRadius = r * 1.12f,
                innerRadius = r * 0.70f,
                color = NoorGold,
                rotationOffset = -90f
            )

            // Warm highlight sheen
            drawCircle(
                color = Color.White.copy(alpha = 0.38f),
                radius = r * 0.24f,
                center = Offset(cx - r * 0.28f, cy - r * 0.25f)
            )

            // Eyes with natural blink
            val eyeY = cy - r * 0.04f
            val eyeOffset = r * 0.28f
            val eyeRadius = r * 0.14f
            val eyeScaleY = (1f - blinkProgress * 0.88f).coerceAtLeast(0.12f)
            for (side in listOf(-1f, 1f)) {
                drawOval(
                    color = NoorInk,
                    topLeft = Offset(cx + side * eyeOffset - eyeRadius, eyeY - eyeRadius * eyeScaleY),
                    size = Size(eyeRadius * 2f, eyeRadius * 2f * eyeScaleY)
                )
                if (eyeScaleY > 0.45f) {
                    drawCircle(
                        color = Color.White,
                        radius = eyeRadius * 0.36f,
                        center = Offset(cx + side * eyeOffset - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f)
                    )
                }
            }

            // Rosy cheeks
            drawOval(
                color = NoorCoral.copy(alpha = 0.35f),
                topLeft = Offset(cx - r * 0.50f, eyeY + r * 0.10f),
                size = Size(r * 0.24f, r * 0.14f)
            )
            drawOval(
                color = NoorCoral.copy(alpha = 0.35f),
                topLeft = Offset(cx + r * 0.26f, eyeY + r * 0.10f),
                size = Size(r * 0.24f, r * 0.14f)
            )

            // Happy smile curve
            val smile = Path().apply {
                moveTo(cx - r * 0.18f, cy + r * 0.16f)
                quadraticTo(cx, cy + r * 0.36f, cx + r * 0.18f, cy + r * 0.16f)
            }
            drawPath(smile, color = NoorInk, style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))

            // Corner sparkle diamond
            drawSparkleStar(
                center = Offset(cx + r * 0.88f, cy - r * 0.62f),
                radius = r * 0.20f * sparklePulse,
                color = Color.White
            )
        }
    }
}

/**
 * Clean geometric vector animal avatar replacing Unicode emojis across child profiles.
 */
@Composable
fun ChildAvatarArt(
    avatarId: String,
    colorHex: Long,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(colorHex)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.76f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = w.coerceAtMost(h) * 0.36f

            when (avatarId) {
                "rabbit", "🐰" -> {
                    // Long soft ears
                    drawOval(Color.White, Offset(cx - r * 0.68f, 0f), Size(r * 0.48f, r * 1.1f))
                    drawOval(Color(0xFFFFB5C2), Offset(cx - r * 0.56f, r * 0.15f), Size(r * 0.24f, r * 0.72f))
                    drawOval(Color.White, Offset(cx + r * 0.20f, 0f), Size(r * 0.48f, r * 1.1f))
                    drawOval(Color(0xFFFFB5C2), Offset(cx + r * 0.32f, r * 0.15f), Size(r * 0.24f, r * 0.72f))
                    drawCircle(Color.White, radius = r * 0.88f, center = Offset(cx, cy + r * 0.22f))
                    drawCuteFace(cx, cy + r * 0.24f, r * 0.85f, Color(0xFFFF8BA7))
                }
                "panda", "🐼" -> {
                    drawCircle(Color(0xFF1F2937), radius = r * 0.38f, center = Offset(cx - r * 0.65f, cy - r * 0.55f))
                    drawCircle(Color(0xFF1F2937), radius = r * 0.38f, center = Offset(cx + r * 0.65f, cy - r * 0.55f))
                    drawCircle(Color.White, radius = r * 0.90f, center = Offset(cx, cy + r * 0.12f))
                    drawOval(Color(0xFF1F2937), Offset(cx - r * 0.52f, cy - r * 0.16f), Size(r * 0.38f, r * 0.42f))
                    drawOval(Color(0xFF1F2937), Offset(cx + r * 0.14f, cy - r * 0.16f), Size(r * 0.38f, r * 0.42f))
                    drawCircle(Color.White, r * 0.08f, Offset(cx - r * 0.33f, cy + r * 0.01f))
                    drawCircle(Color.White, r * 0.08f, Offset(cx + r * 0.33f, cy + r * 0.01f))
                    drawCircle(Color(0xFF1F2937), r * 0.12f, Offset(cx, cy + r * 0.30f))
                }
                "fox", "🦊" -> {
                    val leftEar = Path().apply {
                        moveTo(cx - r * 0.82f, cy - r * 0.1f)
                        lineTo(cx - r * 0.65f, cy - r * 0.95f)
                        lineTo(cx - r * 0.12f, cy - r * 0.45f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(cx + r * 0.82f, cy - r * 0.1f)
                        lineTo(cx + r * 0.65f, cy - r * 0.95f)
                        lineTo(cx + r * 0.12f, cy - r * 0.45f)
                        close()
                    }
                    drawPath(leftEar, Color(0xFFEA580C))
                    drawPath(rightEar, Color(0xFFEA580C))
                    drawOval(Color(0xFFFFEDD5), Offset(cx - r * 0.9f, cy - r * 0.5f), Size(r * 1.8f, r * 1.4f))
                    val forehead = Path().apply {
                        moveTo(cx - r * 0.88f, cy + r * 0.1f)
                        quadraticTo(cx, cy - r * 0.78f, cx + r * 0.88f, cy + r * 0.1f)
                        quadraticTo(cx, cy + r * 0.36f, cx - r * 0.88f, cy + r * 0.1f)
                        close()
                    }
                    drawPath(forehead, Color(0xFFF97316))
                    drawCuteFace(cx, cy + r * 0.25f, r * 0.78f, NoorInk)
                }
                "owl", "🦉" -> {
                    drawCircle(Color(0xFF0F766E), radius = r * 0.92f, center = Offset(cx, cy + r * 0.08f))
                    drawCircle(Color.White, radius = r * 0.36f, center = Offset(cx - r * 0.34f, cy - r * 0.04f))
                    drawCircle(Color.White, radius = r * 0.36f, center = Offset(cx + r * 0.34f, cy - r * 0.04f))
                    drawCircle(NoorInk, radius = r * 0.16f, center = Offset(cx - r * 0.32f, cy - r * 0.02f))
                    drawCircle(NoorInk, radius = r * 0.16f, center = Offset(cx + r * 0.32f, cy - r * 0.02f))
                    val beak = Path().apply {
                        moveTo(cx - r * 0.16f, cy + r * 0.22f)
                        lineTo(cx + r * 0.16f, cy + r * 0.22f)
                        lineTo(cx, cy + r * 0.48f)
                        close()
                    }
                    drawPath(beak, NoorGold)
                }
                "butterfly", "🦋" -> {
                    drawCircle(Color(0xFFFFD1DC), r * 0.56f, Offset(cx - r * 0.48f, cy - r * 0.22f))
                    drawCircle(Color(0xFFFFD1DC), r * 0.56f, Offset(cx + r * 0.48f, cy - r * 0.22f))
                    drawCircle(Color(0xFFFFE5B4), r * 0.40f, Offset(cx - r * 0.38f, cy + r * 0.38f))
                    drawCircle(Color(0xFFFFE5B4), r * 0.40f, Offset(cx + r * 0.38f, cy + r * 0.38f))
                    drawRoundRect(
                        color = NoorInk,
                        topLeft = Offset(cx - r * 0.14f, cy - r * 0.55f),
                        size = Size(r * 0.28f, r * 1.15f),
                        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
                    )
                    drawCircle(NoorGold, r * 0.16f, Offset(cx - r * 0.52f, cy - r * 0.24f))
                    drawCircle(NoorGold, r * 0.16f, Offset(cx + r * 0.52f, cy - r * 0.24f))
                }
                else -> {
                    // Lion default
                    drawCircle(Color(0xFFD97706), radius = r * 1.05f, center = Offset(cx, cy + r * 0.05f))
                    drawCircle(Color(0xFFFDE68A), radius = r * 0.74f, center = Offset(cx, cy + r * 0.12f))
                    drawCuteFace(cx, cy + r * 0.18f, r * 0.72f, Color(0xFF92400E))
                }
            }
        }
    }
}

private fun DrawScope.drawCuteFace(cx: Float, cy: Float, r: Float, noseColor: Color) {
    drawCircle(NoorInk, radius = r * 0.12f, center = Offset(cx - r * 0.30f, cy - r * 0.10f))
    drawCircle(NoorInk, radius = r * 0.12f, center = Offset(cx + r * 0.30f, cy - r * 0.10f))
    drawCircle(Color.White, radius = r * 0.045f, center = Offset(cx - r * 0.34f, cy - r * 0.14f))
    drawCircle(Color.White, radius = r * 0.045f, center = Offset(cx + r * 0.26f, cy - r * 0.14f))
    drawOval(noseColor, Offset(cx - r * 0.12f, cy + r * 0.06f), Size(r * 0.24f, r * 0.16f))
}

/**
 * Clean flat-vector pictogram renderer for math counters, games, letters, and discovery cards.
 * Replaces raw Unicode emojis with consistent colorful storybook vector icons.
 */
@Composable
fun VectorPictogram(
    code: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = w.coerceAtMost(h) * 0.38f

            when (code) {
                "apple", "🍎" -> {
                    drawCircle(Color(0xFFEF4444), r * 0.90f, Offset(cx, cy + r * 0.12f))
                    drawCircle(Color(0xFFDC2626), r * 0.42f, Offset(cx + r * 0.30f, cy + r * 0.22f))
                    drawCircle(Color.White.copy(alpha = 0.4f), r * 0.22f, Offset(cx - r * 0.28f, cy - r * 0.14f))
                    drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.65f), Offset(cx + r * 0.12f, cy - r * 1.05f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                    drawOval(Color(0xFF22C55E), Offset(cx + r * 0.08f, cy - r * 1.02f), Size(r * 0.56f, r * 0.30f))
                }
                "green_apple", "🍏" -> {
                    drawCircle(Color(0xFF22C55E), r * 0.90f, Offset(cx, cy + r * 0.12f))
                    drawCircle(Color.White.copy(alpha = 0.38f), r * 0.22f, Offset(cx - r * 0.28f, cy - r * 0.14f))
                    drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.65f), Offset(cx + r * 0.12f, cy - r * 1.05f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                }
                "star", "⭐", "🌟" -> {
                    drawRoundedStar(Offset(cx, cy + r * 0.05f), r * 1.08f, r * 0.54f, NoorGoldDark, -90f)
                    drawRoundedStar(Offset(cx, cy), r * 1.00f, r * 0.50f, NoorGold, -90f)
                    drawCircle(Color.White.copy(alpha = 0.45f), r * 0.18f, Offset(cx - r * 0.2f, cy - r * 0.2f))
                }
                "moon", "🌙" -> {
                    drawCircle(Color(0xFFFBBF24), r * 0.92f, Offset(cx, cy))
                    drawCircle(Color(0xFF1E3A5F), r * 0.74f, Offset(cx + r * 0.36f, cy - r * 0.20f))
                    drawSparkleStar(Offset(cx + r * 0.52f, cy - r * 0.34f), r * 0.22f, Color(0xFFFEF3C7))
                }
                "sun", "☀️" -> {
                    for (i in 0 until 8) {
                        rotate(i * 45f, Offset(cx, cy)) {
                            drawRoundRect(
                                color = NoorGold,
                                topLeft = Offset(cx - r * 0.12f, cy - r * 1.12f),
                                size = Size(r * 0.24f, r * 0.36f),
                                cornerRadius = CornerRadius(r * 0.12f)
                            )
                        }
                    }
                    drawCircle(Color(0xFFF59E0B), r * 0.68f, Offset(cx, cy))
                    drawCircle(NoorGold, r * 0.54f, Offset(cx, cy))
                }
                "heart", "💚", "💖" -> {
                    val p = Path().apply {
                        moveTo(cx, cy + r * 0.85f)
                        cubicTo(cx - r * 1.35f, cy + r * 0.05f, cx - r * 0.85f, cy - r * 1.0f, cx, cy - r * 0.32f)
                        cubicTo(cx + r * 0.85f, cy - r * 1.0f, cx + r * 1.35f, cy + r * 0.05f, cx, cy + r * 0.85f)
                        close()
                    }
                    drawPath(p, if (code == "💚") NoorMeadow else NoorRose)
                }
                "flower", "🌸", "🌻" -> {
                    val petalColor = if (code == "🌻") NoorGold else Color(0xFFF472B6)
                    val centerColor = if (code == "🌻") Color(0xFF78350F) else NoorGold
                    for (i in 0 until 6) {
                        rotate(i * 60f, Offset(cx, cy)) {
                            drawCircle(petalColor, r * 0.40f, Offset(cx, cy - r * 0.56f))
                        }
                    }
                    drawCircle(centerColor, r * 0.38f, Offset(cx, cy))
                }
                "berry", "🍓" -> {
                    val berry = Path().apply {
                        moveTo(cx, cy + r * 0.92f)
                        cubicTo(cx - r * 1.05f, cy + r * 0.25f, cx - r * 0.95f, cy - r * 0.72f, cx, cy - r * 0.58f)
                        cubicTo(cx + r * 0.95f, cy - r * 0.72f, cx + r * 1.05f, cy + r * 0.25f, cx, cy + r * 0.92f)
                        close()
                    }
                    drawPath(berry, Color(0xFFF43F5E))
                    drawOval(NoorMeadow, Offset(cx - r * 0.45f, cy - r * 0.86f), Size(r * 0.90f, r * 0.34f))
                    drawCircle(Color(0xFFFEF08A), r * 0.08f, Offset(cx - r * 0.25f, cy))
                    drawCircle(Color(0xFFFEF08A), r * 0.08f, Offset(cx + r * 0.24f, cy - r * 0.08f))
                    drawCircle(Color(0xFFFEF08A), r * 0.08f, Offset(cx, cy + r * 0.30f))
                }
                "orange", "🍊" -> {
                    drawCircle(Color(0xFFF97316), r * 0.90f, Offset(cx, cy + r * 0.08f))
                    drawOval(NoorMeadow, Offset(cx - r * 0.1f, cy - r * 0.95f), Size(r * 0.52f, r * 0.28f))
                    drawCircle(Color.White.copy(alpha = 0.3f), r * 0.22f, Offset(cx - r * 0.28f, cy - r * 0.18f))
                }
                "banana", "🍌" -> {
                    drawArc(
                        color = Color(0xFFFACC15),
                        startAngle = 35f,
                        sweepAngle = 190f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f),
                        size = Size(r * 1.7f, r * 1.7f),
                        style = Stroke(width = r * 0.48f, cap = StrokeCap.Round)
                    )
                }
                "fish", "🐟" -> {
                    val tail = Path().apply {
                        moveTo(cx + r * 0.48f, cy)
                        lineTo(cx + r * 1.05f, cy - r * 0.48f)
                        lineTo(cx + r * 1.05f, cy + r * 0.48f)
                        close()
                    }
                    drawPath(tail, NoorOceanDark)
                    drawOval(NoorOcean, Offset(cx - r * 0.92f, cy - r * 0.58f), Size(r * 1.56f, r * 1.16f))
                    drawCircle(Color.White, r * 0.18f, Offset(cx - r * 0.42f, cy - r * 0.12f))
                    drawCircle(NoorInk, r * 0.09f, Offset(cx - r * 0.45f, cy - r * 0.12f))
                }
                "balloon", "🎈" -> {
                    drawLine(Color(0xFF94A3B8), Offset(cx, cy + r * 0.65f), Offset(cx, cy + r * 1.15f), strokeWidth = w * 0.05f)
                    drawOval(NoorCoral, Offset(cx - r * 0.68f, cy - r * 0.95f), Size(r * 1.36f, r * 1.65f))
                    drawCircle(Color.White.copy(alpha = 0.4f), r * 0.20f, Offset(cx - r * 0.22f, cy - r * 0.36f))
                }
                "droplet", "💧" -> {
                    val drop = Path().apply {
                        moveTo(cx, cy - r * 0.98f)
                        cubicTo(cx + r * 0.95f, cy + r * 0.15f, cx + r * 0.85f, cy + r * 0.95f, cx, cy + r * 0.95f)
                        cubicTo(cx - r * 0.85f, cy + r * 0.95f, cx - r * 0.95f, cy + r * 0.15f, cx, cy - r * 0.98f)
                        close()
                    }
                    drawPath(drop, Color(0xFF38BDF8))
                    drawCircle(Color.White.copy(alpha = 0.45f), r * 0.16f, Offset(cx - r * 0.22f, cy + r * 0.22f))
                }
                "leaf", "🌱", "🌿" -> {
                    val leaf = Path().apply {
                        moveTo(cx, cy + r * 0.9f)
                        cubicTo(cx - r * 0.95f, cy + r * 0.15f, cx - r * 0.6f, cy - r * 0.88f, cx, cy - r * 0.92f)
                        cubicTo(cx + r * 0.6f, cy - r * 0.88f, cx + r * 0.95f, cy + r * 0.15f, cx, cy + r * 0.9f)
                        close()
                    }
                    drawPath(leaf, NoorMeadow)
                    drawLine(Color.White.copy(alpha = 0.6f), Offset(cx, cy + r * 0.72f), Offset(cx, cy - r * 0.55f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                }
                "blue_dot", "🔵" -> drawCircle(NoorOcean, r * 0.84f, Offset(cx, cy))
                "green_dot", "🟢" -> drawCircle(NoorMeadow, r * 0.84f, Offset(cx, cy))
                "yellow_dot", "🟡" -> drawCircle(NoorGold, r * 0.84f, Offset(cx, cy))
                "red_dot", "🔴" -> drawCircle(NoorRose, r * 0.84f, Offset(cx, cy))
                "diamond", "💠" -> {
                    val d = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r * 0.85f, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r * 0.85f, cy)
                        close()
                    }
                    drawPath(d, NoorLavender)
                }
                "triangle", "🔺" -> {
                    val t = Path().apply {
                        moveTo(cx, cy - r * 0.88f)
                        lineTo(cx + r * 0.92f, cy + r * 0.78f)
                        lineTo(cx - r * 0.92f, cy + r * 0.78f)
                        close()
                    }
                    drawPath(t, NoorCoral)
                }
                "bee", "🐝" -> {
                    drawCircle(Color.White.copy(alpha = 0.88f), r * 0.36f, Offset(cx - r * 0.3f, cy - r * 0.42f))
                    drawCircle(Color.White.copy(alpha = 0.88f), r * 0.36f, Offset(cx + r * 0.3f, cy - r * 0.42f))
                    drawOval(NoorGold, Offset(cx - r * 0.78f, cy - r * 0.40f), Size(r * 1.56f, r * 1.02f))
                    drawRect(NoorInk, Offset(cx - r * 0.28f, cy - r * 0.38f), Size(r * 0.20f, r * 0.98f))
                    drawRect(NoorInk, Offset(cx + r * 0.14f, cy - r * 0.36f), Size(r * 0.20f, r * 0.94f))
                }
                "rocket", "🚀" -> {
                    rotate(25f, Offset(cx, cy)) {
                        val flame = Path().apply {
                            moveTo(cx - r * 0.24f, cy + r * 0.62f)
                            lineTo(cx + r * 0.24f, cy + r * 0.62f)
                            lineTo(cx, cy + r * 1.18f)
                            close()
                        }
                        drawPath(flame, NoorGold)
                        drawOval(NoorCoral, Offset(cx - r * 0.46f, cy - r * 0.88f), Size(r * 0.92f, r * 1.58f))
                        drawCircle(NoorSoftSky, r * 0.24f, Offset(cx, cy - r * 0.24f))
                        drawCircle(NoorOcean, r * 0.14f, Offset(cx, cy - r * 0.24f))
                    }
                }
                "planet", "🪐" -> {
                    drawCircle(NoorLavender, r * 0.66f, Offset(cx, cy))
                    rotate(-22f, Offset(cx, cy)) {
                        drawOval(
                            color = NoorGold,
                            topLeft = Offset(cx - r * 1.12f, cy - r * 0.26f),
                            size = Size(r * 2.24f, r * 0.52f),
                            style = Stroke(width = r * 0.16f)
                        )
                    }
                }
                "lion", "🦁" -> {
                    drawCircle(Color(0xFFD97706), r * 0.94f, Offset(cx, cy))
                    drawCircle(Color(0xFFFDE68A), r * 0.66f, Offset(cx, cy + r * 0.08f))
                    drawCuteFace(cx, cy + r * 0.12f, r * 0.65f, Color(0xFF92400E))
                }
                "rabbit", "🐰" -> {
                    drawOval(Color(0xFFE2E8F0), Offset(cx - r * 0.58f, cy - r * 1.0f), Size(r * 0.40f, r * 0.95f))
                    drawOval(Color(0xFFE2E8F0), Offset(cx + r * 0.18f, cy - r * 1.0f), Size(r * 0.40f, r * 0.95f))
                    drawCircle(Color(0xFFF1F5F9), r * 0.72f, Offset(cx, cy + r * 0.18f))
                    drawCuteFace(cx, cy + r * 0.20f, r * 0.7f, Color(0xFFF472B6))
                }
                "panda", "🐼" -> {
                    drawCircle(NoorInk, r * 0.34f, Offset(cx - r * 0.56f, cy - r * 0.50f))
                    drawCircle(NoorInk, r * 0.34f, Offset(cx + r * 0.56f, cy - r * 0.50f))
                    drawCircle(Color.White, r * 0.78f, Offset(cx, cy + r * 0.10f))
                    drawCircle(NoorInk, r * 0.22f, Offset(cx - r * 0.28f, cy - r * 0.02f))
                    drawCircle(NoorInk, r * 0.22f, Offset(cx + r * 0.28f, cy - r * 0.02f))
                    drawCircle(Color.White, r * 0.07f, Offset(cx - r * 0.28f, cy - r * 0.04f))
                    drawCircle(Color.White, r * 0.07f, Offset(cx + r * 0.28f, cy - r * 0.04f))
                    drawCircle(NoorInk, r * 0.11f, Offset(cx, cy + r * 0.28f))
                }
                "fox", "🦊" -> {
                    val earL = Path().apply {
                        moveTo(cx - r * 0.75f, cy); lineTo(cx - r * 0.58f, cy - r * 0.85f); lineTo(cx - r * 0.10f, cy - r * 0.38f); close()
                    }
                    val earR = Path().apply {
                        moveTo(cx + r * 0.75f, cy); lineTo(cx + r * 0.58f, cy - r * 0.85f); lineTo(cx + r * 0.10f, cy - r * 0.38f); close()
                    }
                    drawPath(earL, Color(0xFFEA580C)); drawPath(earR, Color(0xFFEA580C))
                    drawOval(Color(0xFFF97316), Offset(cx - r * 0.80f, cy - r * 0.45f), Size(r * 1.6f, r * 1.25f))
                    drawCuteFace(cx, cy + r * 0.20f, r * 0.68f, NoorInk)
                }
                "owl", "🦉" -> {
                    drawCircle(NoorTealDark, r * 0.82f, Offset(cx, cy + r * 0.08f))
                    drawCircle(Color.White, r * 0.30f, Offset(cx - r * 0.28f, cy - r * 0.05f))
                    drawCircle(Color.White, r * 0.30f, Offset(cx + r * 0.28f, cy - r * 0.05f))
                    drawCircle(NoorInk, r * 0.13f, Offset(cx - r * 0.28f, cy - r * 0.05f))
                    drawCircle(NoorInk, r * 0.13f, Offset(cx + r * 0.28f, cy - r * 0.05f))
                    val beak = Path().apply {
                        moveTo(cx - r * 0.14f, cy + r * 0.18f); lineTo(cx + r * 0.14f, cy + r * 0.18f); lineTo(cx, cy + r * 0.42f); close()
                    }
                    drawPath(beak, NoorGold)
                }
                "butterfly", "🦋" -> {
                    drawCircle(NoorLavender, r * 0.48f, Offset(cx - r * 0.44f, cy - r * 0.18f))
                    drawCircle(NoorLavender, r * 0.48f, Offset(cx + r * 0.44f, cy - r * 0.18f))
                    drawCircle(Color(0xFFA78BFA), r * 0.36f, Offset(cx - r * 0.36f, cy + r * 0.34f))
                    drawCircle(Color(0xFFA78BFA), r * 0.36f, Offset(cx + r * 0.36f, cy + r * 0.34f))
                    drawRoundRect(NoorInk, Offset(cx - r * 0.12f, cy - r * 0.50f), Size(r * 0.24f, r * 1.0f), CornerRadius(r * 0.12f))
                }
                "magnet", "🧲" -> {
                    drawArc(
                        color = NoorRose,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.68f, cy - r * 0.60f),
                        size = Size(r * 1.36f, r * 1.36f),
                        style = Stroke(width = r * 0.34f, cap = StrokeCap.Butt)
                    )
                    drawRect(Color(0xFF94A3B8), Offset(cx - r * 0.85f, cy + r * 0.08f), Size(r * 0.34f, r * 0.36f))
                    drawRect(Color(0xFF94A3B8), Offset(cx + r * 0.51f, cy + r * 0.08f), Size(r * 0.34f, r * 0.36f))
                }
                else -> {
                    // Fallback crisp geometric badge with subtle inner ring
                    drawCircle(NoorSoftPeach, r * 0.92f, Offset(cx, cy))
                    drawCircle(NoorCoral, r * 0.62f, Offset(cx, cy))
                    drawSparkleStar(Offset(cx, cy), r * 0.42f, Color.White)
                }
            }
        }
    }
}

fun DrawScope.drawRoundedStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
    rotationOffset: Float = 0f
) {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val angleDeg = rotationOffset + i * (180f / points)
        val angleRad = angleDeg * (PI / 180.0)
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (radius * cos(angleRad)).toFloat()
        val y = center.y + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = outerRadius * 0.24f, join = StrokeJoin.Round))
    drawPath(path, color = color)
}

fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + radius * 0.22f, center.y - radius * 0.22f, center.x + radius, center.y)
        quadraticTo(center.x + radius * 0.22f, center.y + radius * 0.22f, center.x, center.y + radius)
        quadraticTo(center.x - radius * 0.22f, center.y + radius * 0.22f, center.x - radius, center.y)
        quadraticTo(center.x - radius * 0.22f, center.y - radius * 0.22f, center.x, center.y - radius)
        close()
    }
    drawPath(p, color)
}

/**
 * Cheerful colorful confetti animation overlay rendered on pure Canvas during celebrations.
 */
@Composable
fun ConfettiLayer(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "fall"
    )
    val colors = listOf(NoorCoral, NoorGold, NoorTeal, NoorLavender, NoorMeadow, NoorRose)
    Canvas(modifier = modifier.fillMaxSize()) {
        repeat(28) { idx ->
            val seedX = ((idx * 137) % 100) / 100f
            val speed = 0.7f + ((idx * 29) % 45) / 100f
            val y = ((progress * speed + (idx * 0.13f)) % 1.15f) * size.height - 40f
            val sway = sin((progress * 2 * PI + idx).toDouble()).toFloat() * 18f
            val x = seedX * size.width + sway
            rotate(progress * 360f * (if (idx % 2 == 0) 1 else -1) + idx * 17f, Offset(x, y)) {
                drawRoundRect(
                    color = colors[idx % colors.size],
                    topLeft = Offset(x - 7f, y - 4f),
                    size = Size(14f, 8f),
                    cornerRadius = CornerRadius(3f)
                )
            }
        }
    }
}

/**
 * Crisp circular icon container helper used across cards, missions, and badges.
 */
@Composable
fun IconBadge(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color = Color.White,
    size: Dp = 46.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}
