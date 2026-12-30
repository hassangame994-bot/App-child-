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
 * Resolves any semantic sceneKey to our unified collection of 17+ cohesive,
 * studio-quality hand-painted gouache & watercolor storybook illustrations.
 * (No borders, no open-book mockups, zero mismatched styles!)
 */
@DrawableRes
fun storybookDrawableForKey(sceneKey: String): Int = when (sceneKey.lowercase().trim()) {
    "home", "kitchen", "morning", "mom" -> R.drawable.img_story_home_bismillah_1798534666162
    "family", "parents", "sharing", "hospitality", "generosity", "teamwork", "respect" -> R.drawable.img_story_kind_family_1798621924695
    "lantern", "park", "honesty", "forest", "dusk", "path", "patience" -> R.drawable.img_story_lantern_honesty_1798534666887
    "masjid", "courtyard", "bird", "kindness", "kitten", "mercy" -> R.drawable.img_story_kind_bird_masjid_1798534666973
    "moon", "night", "bedtime", "sleep", "village" -> R.drawable.img_story_bedtime_moon_1798534667656
    "ark", "noah", "ship", "boat", "rainbow", "animals" -> R.drawable.img_story_noah_ark_1798535141809
    "sky", "stars", "ibrahim", "rooftop" -> R.drawable.img_story_starry_sky_1798535142159
    "space", "planet", "rocket", "galaxy" -> R.drawable.img_story_space_1798530606475
    "ocean", "whale", "yunus", "sea", "fish", "underwater" -> R.drawable.img_story_whale_ocean_1798535143952
    "water", "spring", "stream", "rain", "wudu" -> R.drawable.img_word_clear_water_1798620981159
    "zamzam", "well", "dates", "fountain", "sunrise", "dawn" -> R.drawable.img_story_zamzam_oasis_1798621924037
    "ant", "hoopoe", "sulayman", "dawud", "meadow", "flock" -> R.drawable.img_story_ant_hoopoe_1798621922605
    "orchard", "fruit", "pomegranate", "harvest", "grapes", "apple" -> R.drawable.img_story_pomegranate_orchard_1798621925848
    "science", "discovery", "compass", "prism", "experiment", "learning", "school", "pen" -> R.drawable.img_story_science_discovery_1798621924780
    "kaaba", "makkah", "hajj", "umrah", "ismail", "pilgrimage" -> R.drawable.img_word_kaaba_makkah_1798620981327
    "quran", "book", "reading", "dhikr" -> R.drawable.img_word_quran_book_1798620981484
    "earth", "nature", "world", "recycling", "ecology" -> R.drawable.img_word_earth_nature_1798620981922
    "trophy", "graduation", "achievement", "winner", "celebration" -> R.drawable.img_word_graduation_trophy_1798620981763
    "seed", "sprout", "plant", "growth" -> R.drawable.img_story_seed_1798530606404
    "olive", "garden", "rabbit", "adam", "flower" -> R.drawable.img_story_olive_garden_1798535143138
    "oasis", "desert", "muhammad", "lamb", "palm", "peace" -> R.drawable.img_story_desert_oasis_1798535143993
    else -> R.drawable.img_story_desert_oasis_1798535143993
}

/**
 * Fallback curated page-by-page illustration mapping for built-in stories when
 * a page does not supply an explicit sceneKey.
 */
@DrawableRes
fun storybookDrawableForPage(storyId: String, pageIndex: Int): Int {
    val sequence = when (storyId) {
        "story_mama_bismillah" -> listOf("home", "family", "orchard", "masjid", "science", "moon")
        "story_truth_lamp" -> listOf("lantern", "family", "zamzam", "masjid", "olive", "moon")
        "story_kind_stars" -> listOf("masjid", "family", "ant", "home", "lantern", "moon")
        "story_seed" -> listOf("seed", "water", "orchard", "earth", "sky", "family")
        "story_space" -> listOf("space", "sky", "earth", "science", "moon", "home")
        "story_rabbit" -> listOf("olive", "orchard", "ant", "zamzam", "family", "moon")
        "story_prophet_adam" -> listOf("olive", "earth", "orchard", "masjid", "sky", "moon")
        "story_prophet_nuh" -> listOf("ark", "ocean", "water", "earth", "masjid", "moon")
        "story_prophet_ibrahim" -> listOf("sky", "zamzam", "kaaba", "lantern", "family", "masjid")
        else -> listOf("home", "family", "ant", "zamzam", "science", "moon")
    }
    val key = sequence[pageIndex.coerceAtLeast(0) % sequence.size]
    return storybookDrawableForKey(key)
}

/**
 * Cinematic animated picture-book theater stage:
 * - Full-bleed studio-painted watercolor artwork (zero distracting boxes!)
 * - Smooth Ken Burns camera pan/zoom unique per scene beat
 * - Living atmospheric effects tuned to each world (underwater bubbles, shooting stars,
 *   sunbeams, glowing fireflies, drifting rainbow sparkles)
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
        drawableRes == R.drawable.img_story_starry_sky_1798535142159
    val isOceanScene = drawableRes == R.drawable.img_story_whale_ocean_1798535143952
    val isArkScene = drawableRes == R.drawable.img_story_noah_ark_1798535141809
    val isLanternScene = drawableRes == R.drawable.img_story_lantern_honesty_1798534666887

    val inf = rememberInfiniteTransition(label = "storybook_theater_life")
    val cameraPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ken_burns_phase"
    )
    val particleT by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5600, easing = LinearEasing), RepeatMode.Restart),
        label = "particle_time"
    )
    val voicePulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "voice_pulse"
    )

    AnimatedContent(
        targetState = Pair(drawableRes, pageIndex),
        transitionSpec = {
            (fadeIn(tween(650)) + scaleIn(initialScale = 1.05f, animationSpec = tween(700))) togetherWith
                fadeOut(tween(450))
        },
        label = "painterly_scene_crossfade",
        modifier = modifier
    ) { (resId, idx) ->
        val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
        val panSignX = if (idx % 2 == 0) 1f else -1f
        val panSignY = if ((idx / 2) % 2 == 0) -1f else 1f
        val zoomTarget = if (isNarrating) 1.14f else 1.09f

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
                        val s = 1.03f + cameraPhase * (zoomTarget - 1.03f)
                        scaleX = s
                        scaleY = s
                        translationX = panSignX * (cameraPhase - 0.5f) * 26f
                        translationY = panSignY * (cameraPhase - 0.5f) * 14f
                    }
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Gentle cinematic vignette keeping the artwork luminous & readable
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.08f),
                        0.60f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.28f)
                    )
                )

                when {
                    isNightScene -> {
                        repeat(14) { i ->
                            val sx = ((i * 67 + 19) % 94) / 100f * w
                            val sy = ((i * 41 + 9) % 58) / 100f * h
                            val alpha = 0.32f + 0.68f * abs(sin(particleT * 2 * PI + i * 1.1).toFloat())
                            val r = (4f + (i % 3) * 3f) * (0.85f + voicePulse * 0.25f)
                            drawSparkleStar(Offset(sx, sy), r, Color(0xFFFFF59D).copy(alpha = alpha))
                        }
                        // Gentle diagonal shooting star
                        val meteorP = (particleT * 1.6f) % 1f
                        if (meteorP < 0.45f) {
                            val t = meteorP / 0.45f
                            val mx = w * (0.18f + t * 0.55f)
                            val my = h * (0.10f + t * 0.22f)
                            drawLine(
                                brush = Brush.linearGradient(
                                    listOf(Color.Transparent, Color(0xFFFFFBEB).copy(alpha = 0.85f * (1f - t))),
                                    start = Offset(mx - 48f, my - 18f),
                                    end = Offset(mx, my)
                                ),
                                start = Offset(mx - 48f, my - 18f),
                                end = Offset(mx, my),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    isOceanScene -> {
                        repeat(14) { i ->
                            val bx = w * (0.08f + ((i * 0.07f) % 0.86f) + sin(particleT * 2 * PI + i).toFloat() * 0.02f)
                            val by = h * (1f - ((particleT * 0.9f + i * 0.14f) % 1f))
                            val br = 4f + (i % 4) * 3f
                            drawCircle(Color.White.copy(alpha = 0.26f), br, Offset(bx, by))
                            drawCircle(Color.White.copy(alpha = 0.55f), br * 0.35f, Offset(bx - br * 0.25f, by - br * 0.25f))
                        }
                    }
                    isArkScene -> {
                        repeat(10) { i ->
                            val rx = ((i * 71 + 17) % 92) / 100f * w
                            val ry = h * (0.64f + (i % 3) * 0.09f)
                            val shimmer = 0.25f + 0.65f * abs(sin(particleT * 3 * PI + i).toFloat())
                            drawSparkleStar(Offset(rx, ry), 6f + (i % 2) * 3f, Color(0xFFFFFBEB).copy(alpha = shimmer))
                        }
                    }
                    isLanternScene -> {
                        repeat(12) { i ->
                            val fx = w * ((0.10f + (i * 0.075f) + sin(particleT * 2 * PI + i).toFloat() * 0.035f) % 0.95f)
                            val fy = h * (0.30f + cos(particleT * 2 * PI + i * 0.8).toFloat() * 0.14f + (i % 3) * 0.12f)
                            val glow = 0.35f + 0.60f * abs(sin(particleT * 3 * PI + i).toFloat())
                            drawCircle(NoorGold.copy(alpha = glow * 0.35f), 14f, Offset(fx, fy))
                            drawCircle(Color(0xFFFEF08A).copy(alpha = glow), 4.5f, Offset(fx, fy))
                        }
                    }
                    else -> {
                        repeat(10) { i ->
                            val sx = w * (0.08f + (i * 0.09f) + sin(particleT * 2 * PI + i).toFloat() * 0.028f)
                            val sy = h * (0.16f + (1f - ((particleT + i * 0.13f) % 1f)) * 0.56f)
                            val alpha = 0.28f + 0.55f * abs(sin(particleT * 2 * PI + i).toFloat())
                            drawSparkleStar(Offset(sx, sy), 6f + (i % 2) * 3f, Color(0xFFFFF8DC).copy(alpha = alpha))
                        }
                    }
                }
            }
        }
    }
}
