package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Distinct, animated multi-layered storybook vector illustrations so every narration beat
 * displays a brand-new colorful scene that comes alive while the voice reads!
 */
@Composable
fun MultiSceneStoryStage(
    storyId: String,
    pageIndex: Int,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "stage_life")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    val sway by inf.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway"
    )

    AnimatedContent(
        targetState = Pair(storyId, pageIndex),
        transitionSpec = { fadeIn(tween(550)) togetherWith fadeOut(tween(400)) },
        label = "scene_crossfade",
        modifier = modifier
    ) { (sid, idx) ->
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (sid) {
                "story_mama_bismillah" -> when (idx % 4) {
                    0 -> drawHomeMorningScene(w, h, t, sway)
                    1 -> drawKitchenBismillahScene(w, h, t, sway)
                    2 -> drawGardenQuestionScene(w, h, t, sway)
                    else -> drawStarryGratitudeScene(w, h, t, sway)
                }
                "story_truth_lamp" -> when (idx % 4) {
                    0 -> drawParkDiscoveryScene(w, h, t, sway)
                    1 -> drawThinkingLampScene(w, h, t, sway)
                    2 -> drawHomeMomAdviceScene(w, h, t, sway)
                    else -> drawHappyReturnScene(w, h, t, sway)
                }
                "story_kind_stars" -> when (idx % 4) {
                    0 -> drawThirstyBirdScene(w, h, t, sway)
                    1 -> drawSharingWaterScene(w, h, t, sway)
                    2 -> drawMasjidCourtyardScene(w, h, t, sway)
                    else -> drawStarryGratitudeScene(w, h, t, sway)
                }
                "story_seed" -> when (idx % 4) {
                    0 -> drawSoilSeedScene(w, h, t, sway)
                    1 -> drawRainyGardenScene(w, h, t, sway)
                    2 -> drawSproutButterfliesScene(w, h, t, sway)
                    else -> drawSunflowerBloomScene(w, h, t, sway)
                }
                "story_space" -> when (idx % 4) {
                    0 -> drawRocketLaunchScene(w, h, t, sway)
                    1 -> drawRingedPlanetScene(w, h, t, sway)
                    2 -> drawCountingStarsScene(w, h, t, sway)
                    else -> drawStarryGratitudeScene(w, h, t, sway)
                }
                else -> when (idx % 4) {
                    0 -> drawAppleOrchardScene(w, h, t, sway)
                    1 -> drawSharingWaterScene(w, h, t, sway)
                    2 -> drawGardenQuestionScene(w, h, t, sway)
                    else -> drawHappyReturnScene(w, h, t, sway)
                }
            }
        }
    }
}

private fun DrawScope.drawSky(top: Color, bottom: Color) {
    drawRect(Brush.verticalGradient(listOf(top, bottom)))
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, scale: Float = 1f, color: Color = Color.White.copy(alpha = 0.9f)) {
    drawCircle(color, 22f * scale, Offset(cx - 24f * scale, cy + 4f * scale))
    drawCircle(color, 30f * scale, Offset(cx, cy - 6f * scale))
    drawCircle(color, 22f * scale, Offset(cx + 26f * scale, cy + 4f * scale))
}

private fun DrawScope.drawSun(cx: Float, cy: Float, r: Float, sway: Float) {
    repeat(8) { i ->
        rotate(i * 45f + sway * 10f, Offset(cx, cy)) {
            drawRoundRect(
                color = NoorGold.copy(alpha = 0.55f),
                topLeft = Offset(cx - r * 0.14f, cy - r * 1.65f),
                size = Size(r * 0.28f, r * 0.48f),
                cornerRadius = CornerRadius(r * 0.14f)
            )
        }
    }
    drawCircle(Color(0xFFFDE047), r * 1.15f, Offset(cx, cy))
    drawCircle(NoorGold, r * 0.85f, Offset(cx, cy))
}

private fun DrawScope.drawRollingHills(w: Float, h: Float, back: Color, front: Color) {
    val p1 = Path().apply {
        moveTo(0f, h * 0.72f)
        quadraticTo(w * 0.3f, h * 0.52f, w * 0.65f, h * 0.70f)
        quadraticTo(w * 0.85f, h * 0.58f, w, h * 0.68f)
        lineTo(w, h); lineTo(0f, h); close()
    }
    drawPath(p1, back)
    val p2 = Path().apply {
        moveTo(0f, h * 0.80f)
        quadraticTo(w * 0.4f, h * 0.64f, w, h * 0.78f)
        lineTo(w, h); lineTo(0f, h); close()
    }
    drawPath(p2, front)
}

private fun DrawScope.drawKidFigure(cx: Float, cy: Float, scale: Float, shirtColor: Color, bounce: Float) {
    val y = cy + bounce * 6f
    // Shadow
    drawOval(Color.Black.copy(alpha = 0.12f), Offset(cx - 26f * scale, cy + 56f * scale), Size(52f * scale, 12f * scale))
    // Body tunic
    drawRoundRect(shirtColor, Offset(cx - 24f * scale, y), Size(48f * scale, 56f * scale), CornerRadius(18f * scale))
    // Head
    drawCircle(Color(0xFFFCD5B5), 26f * scale, Offset(cx, y - 24f * scale))
    // Kufi cap / hair
    drawArc(Color(0xFF1F2937), 180f, 180f, true, Offset(cx - 27f * scale, y - 52f * scale), Size(54f * scale, 34f * scale))
    // Eyes & smile
    drawCircle(NoorInk, 3.8f * scale, Offset(cx - 9f * scale, y - 26f * scale))
    drawCircle(NoorInk, 3.8f * scale, Offset(cx + 9f * scale, y - 26f * scale))
    val smile = Path().apply {
        moveTo(cx - 8f * scale, y - 15f * scale)
        quadraticTo(cx, y - 8f * scale, cx + 8f * scale, y - 15f * scale)
    }
    drawPath(smile, NoorInk, style = Stroke(3f * scale, cap = StrokeCap.Round))
}

private fun DrawScope.drawHomeMorningScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF7DD3FC), Color(0xFFFEF3C7))
    drawSun(w * 0.80f, h * 0.22f, w * 0.08f, sway)
    drawCloud(w * ((0.18f + t * 0.65f) % 1.15f), h * 0.20f, 1.1f)
    drawRollingHills(w, h, Color(0xFF86EFAC), Color(0xFF22C55E))
    // Cozy house
    val hx = w * 0.22f
    val hy = h * 0.42f
    drawRoundRect(Color(0xFFFFFBEB), Offset(hx, hy), Size(w * 0.34f, h * 0.34f), CornerRadius(14f))
    val roof = Path().apply {
        moveTo(hx - 18f, hy + 8f)
        lineTo(hx + w * 0.17f, hy - h * 0.16f)
        lineTo(hx + w * 0.34f + 18f, hy + 8f)
        close()
    }
    drawPath(roof, NoorCoral)
    drawRoundRect(NoorOcean, Offset(hx + w * 0.12f, hy + h * 0.16f), Size(w * 0.10f, h * 0.18f), CornerRadius(10f))
    drawRoundRect(NoorGold, Offset(hx + w * 0.04f, hy + h * 0.10f), Size(w * 0.07f, h * 0.08f), CornerRadius(8f))
    // Kid waving happily
    drawKidFigure(w * 0.72f, h * 0.62f, (w / 460f).coerceIn(0.8f, 1.35f), NoorTeal, sway)
}

private fun DrawScope.drawKitchenBismillahScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFFFF7ED), Color(0xFFFFEDD5))
    // Window with sunlight
    drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.64f, h * 0.10f), Size(w * 0.26f, h * 0.30f), CornerRadius(16f))
    drawCircle(NoorGold, 22f, Offset(w * 0.78f, h * 0.22f))
    // Warm wooden table
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.08f, h * 0.64f), Size(w * 0.84f, h * 0.12f), CornerRadius(18f))
    drawRect(Color(0xFF92400E), Offset(w * 0.16f, h * 0.76f), Size(22f, h * 0.24f))
    drawRect(Color(0xFF92400E), Offset(w * 0.84f - 22f, h * 0.76f), Size(22f, h * 0.24f))
    // Bowl of apples & glowing steam
    drawArc(NoorCoral, 0f, 180f, true, Offset(w * 0.36f, h * 0.50f), Size(w * 0.28f, h * 0.20f))
    drawCircle(Color(0xFFEF4444), w * 0.045f, Offset(w * 0.44f, h * 0.56f))
    drawCircle(Color(0xFF22C55E), w * 0.045f, Offset(w * 0.52f, h * 0.54f))
    drawCircle(Color(0xFFF59E0B), w * 0.045f, Offset(w * 0.58f, h * 0.58f))
    // Sparkles rising as Bismillah is said
    repeat(6) { i ->
        val sx = w * (0.36f + i * 0.055f)
        val sy = h * (0.48f - ((t + i * 0.17f) % 1f) * 0.30f)
        drawSparkleStar(Offset(sx, sy), 9f + (i % 2) * 4f, NoorGold)
    }
    drawKidFigure(w * 0.24f, h * 0.50f, (w / 480f).coerceIn(0.78f, 1.3f), NoorOcean, sway * 0.6f)
}

private fun DrawScope.drawGardenQuestionScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF93C5FD), Color(0xFFDCFCE7))
    drawSun(w * 0.18f, h * 0.20f, w * 0.075f, sway)
    drawCloud(w * ((0.55f + t * 0.35f) % 1.1f), h * 0.18f, 0.9f)
    drawRollingHills(w, h, Color(0xFF4ADE80), Color(0xFF16A34A))
    // Curious kid + floating blooming flowers + glowing question lightbulb
    drawKidFigure(w * 0.34f, h * 0.58f, (w / 450f).coerceIn(0.8f, 1.35f), NoorLavender, sway * 0.5f)
    // Bright floating idea orb
    drawCircle(NoorGold.copy(alpha = 0.38f + abs(sway) * 0.25f), 34f, Offset(w * 0.64f, h * 0.32f))
    drawCircle(NoorGold, 20f, Offset(w * 0.64f, h * 0.32f))
    drawSparkleStar(Offset(w * 0.72f, h * 0.24f), 11f, Color.White)
    // Fluttering butterfly
    val bx = w * (0.58f + sin(t * 2 * PI).toFloat() * 0.14f)
    val by = h * (0.52f + sin(t * 4 * PI).toFloat() * 0.06f)
    drawCircle(NoorCoral, 12f, Offset(bx - 10f, by))
    drawCircle(NoorCoral, 12f, Offset(bx + 10f, by))
    // Little flowers
    repeat(5) { i ->
        val fx = w * (0.12f + i * 0.19f)
        drawCircle(if (i % 2 == 0) NoorGold else Color(0xFFF472B6), 11f, Offset(fx, h * 0.84f))
        drawCircle(Color.White, 5f, Offset(fx, h * 0.84f))
    }
}

private fun DrawScope.drawStarryGratitudeScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF1E1B4B), Color(0xFF312E81))
    // Twinkling stars
    repeat(18) { i ->
        val sx = ((i * 57 + 13) % 94) / 100f * w
        val sy = ((i * 31 + 7) % 58) / 100f * h
        val pulse = 0.45f + 0.55f * abs(sin(t * 2 * PI + i).toFloat())
        drawSparkleStar(Offset(sx, sy), (6f + (i % 3) * 4f) * pulse, Color(0xFFFEF08A))
    }
    // Glowing crescent moon
    drawCircle(Color(0xFFFDE047), w * 0.10f, Offset(w * 0.78f, h * 0.24f))
    drawCircle(Color(0xFF252062), w * 0.085f, Offset(w * 0.81f, h * 0.21f))
    // Peaceful hills & golden mosque dome silhouette
    drawRollingHills(w, h, Color(0xFF1E3A5F), Color(0xFF0F172A))
    val mx = w * 0.24f
    val my = h * 0.52f
    drawArc(Color(0xFF14B8A6), 180f, 180f, true, Offset(mx, my), Size(w * 0.26f, h * 0.28f))
    drawRect(Color(0xFF0F766E), Offset(mx + w * 0.28f, my - h * 0.06f), Size(w * 0.05f, h * 0.30f))
    drawSparkleStar(Offset(mx + w * 0.13f, my - 10f), 10f + sway * 2f, NoorGold)
}

private fun DrawScope.drawParkDiscoveryScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF7DD3FC), Color(0xFFBBF7D0))
    drawCloud(w * ((0.25f + t * 0.5f) % 1.1f), h * 0.18f, 1f)
    drawRollingHills(w, h, Color(0xFF4ADE80), Color(0xFF15803D))
    // Glowing golden lost toy/lamp on the grass
    val gx = w * 0.56f
    val gy = h * 0.70f
    drawCircle(NoorGold.copy(alpha = 0.32f + abs(sway) * 0.25f), 42f, Offset(gx, gy))
    drawRoundRect(NoorGold, Offset(gx - 18f, gy - 22f), Size(36f, 44f), CornerRadius(12f))
    drawSparkleStar(Offset(gx, gy - 30f), 12f, Color.White)
    drawKidFigure(w * 0.30f, h * 0.56f, (w / 460f).coerceIn(0.8f, 1.3f), NoorCoral, sway * 0.5f)
}

private fun DrawScope.drawThinkingLampScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFFEF3C7), Color(0xFFFDE68A))
    repeat(8) { i ->
        val ax = w * (0.14f + i * 0.11f)
        val ay = h * (0.20f + ((t + i * 0.13f) % 0.6f) * 0.45f)
        drawSparkleStar(Offset(ax, ay), 8f, Color.White.copy(alpha = 0.8f))
    }
    drawCircle(NoorGold.copy(alpha = 0.3f), w * 0.22f, Offset(w * 0.5f, h * 0.42f))
    drawCircle(Color(0xFFF59E0B), w * 0.11f, Offset(w * 0.5f, h * 0.40f))
    drawRoundRect(Color(0xFF92400E), Offset(w * 0.44f, h * 0.50f), Size(w * 0.12f, h * 0.08f), CornerRadius(10f))
    drawKidFigure(w * 0.28f, h * 0.58f, (w / 460f).coerceIn(0.8f, 1.3f), NoorTeal, sway * 0.6f)
    drawKidFigure(w * 0.72f, h * 0.58f, (w / 460f).coerceIn(0.8f, 1.3f), NoorLavender, -sway * 0.6f)
}

private fun DrawScope.drawHomeMomAdviceScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFFFF1F2), Color(0xFFFEE2E2))
    repeat(5) { i ->
        val hx = w * (0.20f + i * 0.16f)
        val hy = h * (0.22f + sin(t * 2 * PI + i).toFloat() * 0.05f)
        drawCircle(NoorCoral.copy(alpha = 0.26f), 14f, Offset(hx, hy))
    }
    drawRollingHills(w, h, Color(0xFFFBCFE8), Color(0xFFFDA4AF))
    drawKidFigure(w * 0.36f, h * 0.50f, (w / 390f).coerceIn(0.95f, 1.45f), NoorRose, sway * 0.4f)
    drawKidFigure(w * 0.64f, h * 0.60f, (w / 500f).coerceIn(0.75f, 1.15f), NoorOcean, -sway * 0.5f)
}

private fun DrawScope.drawHappyReturnScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFBAE6FD), Color(0xFFFEF9C3))
    drawSun(w * 0.5f, h * 0.22f, w * 0.08f, sway)
    drawRollingHills(w, h, Color(0xFF86EFAC), Color(0xFF22C55E))
    repeat(10) { i ->
        val cx = ((i * 83) % 95) / 100f * w
        val cy = ((t + i * 0.14f) % 0.8f) * h
        drawCircle(listOf(NoorCoral, NoorGold, NoorLavender, NoorTeal)[i % 4], 7f, Offset(cx, cy))
    }
    drawKidFigure(w * 0.35f, h * 0.56f, (w / 460f).coerceIn(0.8f, 1.3f), NoorTeal, sway)
    drawKidFigure(w * 0.65f, h * 0.56f, (w / 460f).coerceIn(0.8f, 1.3f), NoorCoral, -sway)
}

private fun DrawScope.drawThirstyBirdScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFFEF3C7), Color(0xFFBAE6FD))
    drawSun(w * 0.82f, h * 0.20f, w * 0.09f, sway)
    drawRollingHills(w, h, Color(0xFFFDE68A), Color(0xFF4ADE80))
    // Cute bluebird flapping gently
    val bx = w * 0.56f
    val by = h * 0.54f + sway * 8f
    drawOval(NoorOcean, Offset(bx - 28f, by - 18f), Size(56f, 36f))
    drawCircle(Color.White, 6f, Offset(bx - 12f, by - 4f))
    drawCircle(NoorInk, 3f, Offset(bx - 14f, by - 4f))
    drawKidFigure(w * 0.28f, h * 0.56f, (w / 460f).coerceIn(0.8f, 1.3f), NoorMeadow, 0f)
}

private fun DrawScope.drawSharingWaterScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFE0F2FE), Color(0xFFDCFCE7))
    drawRollingHills(w, h, Color(0xFF86EFAC), Color(0xFF16A34A))
    // Shimmering water bowl
    drawArc(Color(0xFF38BDF8), 0f, 180f, true, Offset(w * 0.36f, h * 0.62f), Size(w * 0.28f, h * 0.16f))
    repeat(6) { i ->
        val dy = h * (0.40f + ((t + i * 0.16f) % 1f) * 0.24f)
        drawCircle(Color(0xFF38BDF8), 6f, Offset(w * (0.42f + (i % 3) * 0.08f), dy))
    }
    drawKidFigure(w * 0.24f, h * 0.54f, (w / 460f).coerceIn(0.8f, 1.3f), NoorTeal, sway * 0.5f)
    drawKidFigure(w * 0.76f, h * 0.54f, (w / 460f).coerceIn(0.8f, 1.3f), NoorCoral, -sway * 0.5f)
}

private fun DrawScope.drawMasjidCourtyardScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF7DD3FC), Color(0xFFFEF3C7))
    drawSun(w * 0.20f, h * 0.22f, w * 0.07f, sway)
    drawCloud(w * ((0.3f + t * 0.4f) % 1.05f), h * 0.16f, 0.9f)
    drawRollingHills(w, h, Color(0xFF86EFAC), Color(0xFF22C55E))
    // Cheerful pastel masjid
    val cx = w * 0.5f
    drawArc(NoorTeal, 180f, 180f, true, Offset(cx - w * 0.16f, h * 0.30f), Size(w * 0.32f, h * 0.34f))
    drawRoundRect(Color(0xFFFFFBEB), Offset(cx - w * 0.24f, h * 0.48f), Size(w * 0.48f, h * 0.30f), CornerRadius(14f))
    drawArc(NoorGold, 180f, 180f, true, Offset(cx - w * 0.07f, h * 0.56f), Size(w * 0.14f, h * 0.22f))
    drawRect(Color(0xFF0F766E), Offset(cx + w * 0.26f, h * 0.26f), Size(w * 0.055f, h * 0.50f))
    drawSparkleStar(Offset(cx, h * 0.26f), 11f, NoorGold)
}

private fun DrawScope.drawSoilSeedScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFFBAE6FD), Color(0xFFFEF9C3))
    drawSun(w * 0.20f, h * 0.22f, w * 0.08f, sway)
    drawRect(Color(0xFF92400E), Offset(0f, h * 0.62f), Size(w, h * 0.38f))
    drawOval(NoorGold, Offset(w * 0.45f, h * 0.72f + sway * 3f), Size(w * 0.10f, h * 0.09f))
}

private fun DrawScope.drawRainyGardenScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF64748B), Color(0xFFCBD5E1))
    drawCloud(w * 0.35f, h * 0.20f, 1.4f, Color.White.copy(alpha = 0.92f))
    drawCloud(w * 0.68f, h * 0.22f, 1.2f, Color(0xFFE2E8F0))
    repeat(20) { i ->
        val rx = ((i * 53) % 98) / 100f * w
        val ry = ((t * 1.4f + i * 0.17f) % 1f) * h
        drawLine(Color(0xFF38BDF8), Offset(rx, ry), Offset(rx - 6f, ry + 20f), strokeWidth = 4f, cap = StrokeCap.Round)
    }
    drawRollingHills(w, h, Color(0xFF4ADE80), Color(0xFF16A34A))
}

private fun DrawScope.drawSproutButterfliesScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF93C5FD), Color(0xFFDCFCE7))
    drawSun(w * 0.78f, h * 0.20f, w * 0.08f, sway)
    drawRollingHills(w, h, Color(0xFF4ADE80), Color(0xFF16A34A))
    drawLine(NoorMeadowDark, Offset(w * 0.5f, h * 0.85f), Offset(w * 0.5f, h * 0.48f), strokeWidth = 10f, cap = StrokeCap.Round)
    drawOval(NoorMeadow, Offset(w * 0.36f, h * 0.52f), Size(w * 0.14f, h * 0.09f))
    drawOval(NoorMeadow, Offset(w * 0.50f, h * 0.48f), Size(w * 0.14f, h * 0.09f))
    drawCircle(NoorLavender, 14f, Offset(w * (0.28f + sin(t * 2 * PI).toFloat() * 0.15f), h * 0.36f))
}

private fun DrawScope.drawSunflowerBloomScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF7DD3FC), Color(0xFFFEF08A))
    drawRollingHills(w, h, Color(0xFF4ADE80), Color(0xFF15803D))
    val cx = w * 0.5f
    val cy = h * 0.42f
    drawLine(NoorMeadowDark, Offset(cx, h * 0.90f), Offset(cx, cy), strokeWidth = 14f)
    repeat(10) { i ->
        rotate(i * 36f + sway * 6f, Offset(cx, cy)) {
            drawOval(NoorGold, Offset(cx - 12f, cy - 66f), Size(24f, 44f))
        }
    }
    drawCircle(Color(0xFF78350F), 32f, Offset(cx, cy))
}

private fun DrawScope.drawRocketLaunchScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF0F172A), Color(0xFF312E81))
    repeat(16) { i ->
        drawSparkleStar(Offset(((i * 61) % 95) / 100f * w, ((i * 37) % 85) / 100f * h), 6f, Color(0xFFFEF08A))
    }
    val rx = w * (0.2f + t * 0.6f)
    val ry = h * (0.72f - t * 0.45f)
    rotate(48f, Offset(rx, ry)) {
        drawOval(NoorCoral, Offset(rx - 20f, ry - 40f), Size(40f, 80f))
        drawCircle(NoorSoftSky, 10f, Offset(rx, ry - 12f))
    }
}

private fun DrawScope.drawRingedPlanetScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF1E1B4B), Color(0xFF4C1D95))
    repeat(18) { i ->
        drawCircle(Color.White.copy(alpha = 0.7f), 3f, Offset(((i * 53) % 96) / 100f * w, ((i * 41) % 90) / 100f * h))
    }
    val cx = w * 0.5f
    val cy = h * 0.5f + sway * 10f
    drawCircle(NoorLavender, w * 0.16f, Offset(cx, cy))
    rotate(-20f, Offset(cx, cy)) {
        drawOval(NoorGold, Offset(cx - w * 0.28f, cy - w * 0.06f), Size(w * 0.56f, w * 0.12f), style = Stroke(14f))
    }
}

private fun DrawScope.drawCountingStarsScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF0F172A), Color(0xFF1E3A5F))
    repeat(5) { i ->
        val sx = w * (0.16f + i * 0.17f)
        val sy = h * (0.40f + if (i % 2 == 0) -0.10f else 0.08f) + sway * 8f
        drawRoundedStar(Offset(sx, sy), 34f, 16f, NoorGold, -90f)
    }
}

private fun DrawScope.drawAppleOrchardScene(w: Float, h: Float, t: Float, sway: Float) {
    drawSky(Color(0xFF93C5FD), Color(0xFFDCFCE7))
    drawSun(w * 0.80f, h * 0.20f, w * 0.075f, sway)
    drawRollingHills(w, h, Color(0xFF4ADE80), Color(0xFF16A34A))
    drawRect(Color(0xFF78350F), Offset(w * 0.44f, h * 0.48f), Size(w * 0.12f, h * 0.34f))
    drawCircle(NoorMeadow, w * 0.22f, Offset(w * 0.5f, h * 0.38f))
    repeat(5) { i ->
        drawCircle(Color(0xFFEF4444), 12f, Offset(w * (0.36f + i * 0.07f), h * (0.36f + (i % 2) * 0.08f)))
    }
}
