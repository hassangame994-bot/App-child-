package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.NoorGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Resolves a semantic sceneKey ("home", "lantern", "masjid", "moon", "rabbit", "seed", "space")
 * to our rich, studio-quality painterly children's storybook drawable illustrations.
 */
@DrawableRes
fun storybookDrawableForKey(sceneKey: String): Int = when (sceneKey.lowercase()) {
    "home", "kitchen", "morning", "mom" -> R.drawable.img_story_home_bismillah_1798534666162
    "lantern", "park", "honesty", "forest" -> R.drawable.img_story_lantern_honesty_1798534666887
    "masjid", "courtyard", "bird", "kindness" -> R.drawable.img_story_kind_bird_masjid_1798534666973
    "moon", "night", "bedtime", "stars" -> R.drawable.img_story_bedtime_moon_1798534667656
    "rabbit", "apple", "sharing", "orchard" -> R.drawable.img_story_rabbit_1798530606560
    "seed", "garden", "rain", "flower" -> R.drawable.img_story_seed_1798530606404
    "space", "rocket", "planet" -> R.drawable.img_story_space_1798530606475
    else -> R.drawable.img_story_home_bismillah_1798534666162
}

/**
 * Resolves a distinct painterly illustration for every single narration page of a built-in story
 * so the picture changes richly with the plot instead of staying static or looking boxy!
 */
@DrawableRes
fun storybookDrawableForPage(storyId: String, pageIndex: Int): Int {
    val sequence = when (storyId) {
        "story_mama_bismillah" -> listOf("home", "seed", "rabbit", "moon")
        "story_truth_lamp" -> listOf("lantern", "home", "masjid", "moon")
        "story_kind_stars" -> listOf("masjid", "seed", "lantern", "moon")
        "story_seed" -> listOf("seed", "home", "rabbit", "moon")
        "story_space" -> listOf("space", "moon", "lantern", "masjid")
        "story_rabbit" -> listOf("rabbit", "seed", "masjid", "home")
        "story_prophet_adam" -> listOf("seed", "rabbit", "masjid", "moon")
        "story_prophet_nuh" -> listOf("masjid", "seed", "rabbit", "moon")
        "story_prophet_ibrahim" -> listOf("moon", "space", "lantern", "masjid")
        else -> listOf("home", "lantern", "masjid", "moon")
    }
    val key = sequence[pageIndex.coerceAtLeast(0) % sequence.size]
    return storybookDrawableForKey(key)
}

/**
 * Cinematic animated picture-book theater stage:
 * - Full-bleed studio-quality painterly watercolor illustrations that change per page!
 * - Smooth Ken Burns camera pan/zoom unique per scene beat so it feels like a live cartoon!
 * - Gentle atmospheric sparkles, fireflies, sunbeams, or soft raindrops layered over the art!
 */
@Composable
fun MultiSceneStoryStage(
    storyId: String,
    pageIndex: Int,
    explicitSceneKey: String? = null,
    isNarrating: Boolean = false,
    modifier: Modifier = Modifier
) {
    val drawableRes = if (!explicitSceneKey.isNullOrBlank()) {
        storybookDrawableForKey(explicitSceneKey)
    } else {
        storybookDrawableForPage(storyId, pageIndex)
    }

    val isNightScene = drawableRes == R.drawable.img_story_bedtime_moon_1798534667656 ||
        drawableRes == R.drawable.img_story_space_1798530606475
    val isRainySeedScene = drawableRes == R.drawable.img_story_seed_1798530606404
    val isLanternScene = drawableRes == R.drawable.img_story_lantern_honesty_1798534666887

    val inf = rememberInfiniteTransition(label = "storybook_theater_life")
    val cameraPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ken_burns_phase"
    )
    val particleT by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "particle_time"
    )
    val voicePulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "voice_pulse"
    )

    AnimatedContent(
        targetState = Pair(drawableRes, pageIndex),
        transitionSpec = {
            (fadeIn(tween(650)) + scaleIn(initialScale = 1.06f, animationSpec = tween(700))) togetherWith
                fadeOut(tween(450))
        },
        label = "painterly_scene_crossfade",
        modifier = modifier
    ) { (resId, idx) ->
        val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
        val panSignX = if (idx % 2 == 0) 1f else -1f
        val panSignY = if ((idx / 2) % 2 == 0) -1f else 1f
        val zoomTarget = if (isNarrating) 1.15f else 1.10f

        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = resId,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 1.04f + cameraPhase * (zoomTarget - 1.04f)
                        scaleX = s
                        scaleY = s
                        translationX = panSignX * (cameraPhase - 0.5f) * 28f
                        translationY = panSignY * (cameraPhase - 0.5f) * 14f
                    }
            )

            // Rich subtle vignette + living animated atmospheric particles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Soft cinematic bottom glow for depth & readability
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.08f),
                        0.55f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.34f)
                    )
                )

                // Warm sunlight shimmer or starry sparkles
                when {
                    isNightScene -> {
                        repeat(14) { i ->
                            val sx = ((i * 67 + 19) % 94) / 100f * w
                            val sy = ((i * 41 + 9) % 62) / 100f * h
                            val alpha = 0.35f + 0.65f * abs(sin(particleT * 2 * PI + i * 1.1).toFloat())
                            val r = (4f + (i % 3) * 3f) * (0.85f + voicePulse * 0.25f)
                            drawSparkleStar(Offset(sx, sy), r, Color(0xFFFFF59D).copy(alpha = alpha))
                        }
                    }
                    isRainySeedScene -> {
                        repeat(12) { i ->
                            val rx = ((i * 73 + 11) % 96) / 100f * w
                            val ry = ((particleT * 1.25f + i * 0.19f) % 1f) * h
                            drawLine(
                                color = Color.White.copy(alpha = 0.35f),
                                start = Offset(rx, ry),
                                end = Offset(rx - 5f, ry + 18f),
                                strokeWidth = 2.6f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    isLanternScene -> {
                        repeat(12) { i ->
                            val fx = w * ((0.1f + (i * 0.075f) + sin(particleT * 2 * PI + i).toFloat() * 0.04f) % 0.95f)
                            val fy = h * (0.28f + cos(particleT * 2 * PI + i * 0.8).toFloat() * 0.16f + (i % 3) * 0.12f)
                            val glow = 0.35f + 0.60f * abs(sin(particleT * 3 * PI + i).toFloat())
                            drawCircle(NoorGold.copy(alpha = glow * 0.36f), 14f, Offset(fx, fy))
                            drawCircle(Color(0xFFFEF08A).copy(alpha = glow), 4.5f, Offset(fx, fy))
                        }
                    }
                    else -> {
                        repeat(10) { i ->
                            val sx = w * (0.08f + (i * 0.09f) + sin(particleT * 2 * PI + i).toFloat() * 0.03f)
                            val sy = h * (0.18f + (1f - ((particleT + i * 0.13f) % 1f)) * 0.58f)
                            val alpha = 0.30f + 0.55f * abs(sin(particleT * 2 * PI + i).toFloat())
                            drawSparkleStar(Offset(sx, sy), 6.5f + (i % 2) * 3f, Color(0xFFFFF8DC).copy(alpha = alpha))
                        }
                    }
                }
            }
        }
    }
}
