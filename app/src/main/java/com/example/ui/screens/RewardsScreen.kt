package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.NoorUiState
import com.example.ui.components.*
import com.example.ui.theme.*

private data class BadgeDef(
    val icon: ImageVector,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val unlocked: Boolean,
    val color: Color
)

private data class StickerDef(
    val artCode: String,
    val titleAr: String,
    val titleEn: String,
    val starsRequired: Int,
    val bg: Color
)

@Composable
fun RewardsScreen(
    uiState: NoorUiState,
    onStickerTap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val child = uiState.activeChild
    val stars = child?.stars ?: 0
    val xpFraction = (child?.xpInCurrentLevel ?: 0) / 100f

    val rankTitle = when (child?.level ?: 1) {
        1 -> lang.pick("مستكشف مبتدئ", "Little Explorer")
        2 -> lang.pick("قارئ النجوم", "Star Reader")
        3 -> lang.pick("عالم المستقبل", "Young Scientist")
        else -> lang.pick("بطل المعرفة", "Wisdom Champion")
    }

    val badges = listOf(
        BadgeDef(Icons.Rounded.Star, "أول نجمة", "First Star", "جمع أول 10 نجوم", "Earn 10 stars", stars >= 10, NoorGold),
        BadgeDef(Icons.Rounded.MenuBook, "متعلّم نشيط", "Eager Learner", "إكمال 5 دروس", "Finish 5 lessons", (child?.lessonsCompleted ?: 0) >= 5, NoorCoral),
        BadgeDef(Icons.Rounded.AutoStories, "صديق القصص", "Book Friend", "قراءة قصة واحدة", "Read 1 story", (child?.storiesCompleted ?: 0) >= 1, NoorLavender),
        BadgeDef(Icons.Rounded.SportsEsports, "بطل الألعاب", "Game Hero", "لعب 3 ألعاب", "Play 3 games", (child?.gamesPlayed ?: 0) >= 3, NoorTeal),
        BadgeDef(Icons.Rounded.LocalFireDepartment, "مثابرة رائعة", "Super Streak", "3 أيام متتالية", "3-day streak", (child?.streakDays ?: 0) >= 3, NoorRose),
        BadgeDef(Icons.Rounded.EmojiEvents, "كنز النجوم", "Star Collector", "جمع 50 نجمة", "Reach 50 stars", stars >= 50, NoorMeadow)
    )

    val stickers = listOf(
        StickerDef("lion", "الأسد الشجاع", "Brave Lion", 0, NoorSoftPeach),
        StickerDef("star", "النجمة المضيئة", "Bright Star", 10, NoorSoftLemon),
        StickerDef("rocket", "صاروخ الفضاء", "Space Rocket", 20, NoorSoftLavender),
        StickerDef("butterfly", "الفراشة المرحة", "Happy Butterfly", 30, NoorSoftMint),
        StickerDef("planet", "كوكب الحلقات", "Ringed Planet", 40, NoorSoftSky),
        StickerDef("bee", "النحلة النشيطة", "Busy Bee", 50, NoorSoftLemon)
    )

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
                IconBadge(Icons.Rounded.EmojiEvents, NoorGold, iconTint = Color(0xFF7C2D12), size = 48.dp, iconSize = 26.dp)
                Text(
                    text = lang.pick("حديقة الأعمال الصالحة والجوائز", "Good Deeds Garden & Trophies"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = NoorInk
                )
            }
        }

        // Interactive Garden of Good Deeds (grows gently with every lesson, story & game!)
        item {
            val totalBlooms = ((child?.lessonsCompleted ?: 0) + (child?.storiesCompleted ?: 0) + (child?.gamesPlayed ?: 0))
            GardenOfGoodDeedsCard(
                lessons = child?.lessonsCompleted ?: 0,
                stories = child?.storiesCompleted ?: 0,
                games = child?.gamesPlayed ?: 0,
                streakDays = child?.streakDays ?: 0,
                language = lang,
                onTapGarden = {
                    val msg = if (totalBlooms == 0) {
                        lang.pick("ازرع أول زهرة بإكمال درس أو قصة اليوم!", "Plant your first flower by finishing a lesson or story!")
                    } else {
                        lang.pick("ما شاء الله! في حديقتك $totalBlooms نبتة وزهرة مباركة!", "MashaAllah! Your garden has $totalBlooms joyful blooms!")
                    }
                    onStickerTap(msg)
                }
            )
        }

        // Level Progress Ring Card
        item {
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = NoorLavender.copy(alpha = 0.4f),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = NoorSoftLavender,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = NoorLavender,
                                startAngle = -90f,
                                sweepAngle = (xpFraction * 360f).coerceAtLeast(18f),
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ChildAvatarArt(
                                avatarId = child?.avatarEmoji ?: "lion",
                                colorHex = child?.avatarColorHex ?: 0xFFFF6B4AL,
                                size = 46.dp
                            )
                            Text(
                                text = "Lv.${child?.level ?: 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorLavenderDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = child?.name ?: "", style = MaterialTheme.typography.headlineMedium, color = NoorInk)
                        Surface(color = NoorSoftLemon, shape = CircleShape) {
                            Text(
                                text = rankTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorGoldDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = lang.pick(
                                "${child?.xpInCurrentLevel ?: 0} / 100 نقطة للمستوى التالي",
                                "${child?.xpInCurrentLevel ?: 0} / 100 XP to next level"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted
                        )
                    }
                }
            }
        }

        // Counters row with Material Rounded icons
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CounterTile(Icons.Rounded.Star, NoorGoldDark, "$stars", lang.pick("النجوم", "Stars"), NoorSoftLemon, Modifier.weight(1f))
                CounterTile(Icons.Rounded.MenuBook, NoorCoral, "${child?.lessonsCompleted ?: 0}", lang.pick("دروس", "Lessons"), NoorSoftPeach, Modifier.weight(1f))
                CounterTile(Icons.Rounded.AutoStories, NoorLavender, "${child?.storiesCompleted ?: 0}", lang.pick("قصص", "Stories"), NoorSoftLavender, Modifier.weight(1f))
                CounterTile(Icons.Rounded.SportsEsports, NoorTealDark, "${child?.gamesPlayed ?: 0}", lang.pick("ألعاب", "Games"), NoorSoftMint, Modifier.weight(1f))
            }
        }

        // Interactive Collectible Sticker Album
        item {
            Text(
                text = lang.pick("ألبوم الملصقات السحري", "Collectible Sticker Album"),
                style = MaterialTheme.typography.headlineMedium,
                color = NoorInk
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                stickers.chunked(3).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { sticker ->
                            val unlocked = stars >= sticker.starsRequired
                            BouncyCard(
                                containerColor = if (unlocked) sticker.bg else Color(0xFFF3ECE4),
                                lipColor = if (unlocked) NoorGold.copy(alpha = 0.5f) else Color(0xFFE0D5C8),
                                cornerRadius = 22.dp,
                                lipHeight = 4.dp,
                                onClick = {
                                    if (unlocked) onStickerTap(lang.pick(sticker.titleAr, sticker.titleEn))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (unlocked) {
                                        VectorPictogram(code = sticker.artCode, size = 50.dp)
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE5DCD1)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = NoorInkMuted, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Text(
                                        text = if (unlocked) lang.pick(sticker.titleAr, sticker.titleEn) else "${sticker.starsRequired}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) NoorInk else NoorInkMuted,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = lang.pick("أوسمة التميّز", "Achievement Badges"),
                style = MaterialTheme.typography.headlineMedium,
                color = NoorInk
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                badges.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { badge ->
                            BouncyCard(
                                containerColor = if (badge.unlocked) NoorWarmSurface else Color(0xFFF3ECE4),
                                lipColor = if (badge.unlocked) badge.color.copy(alpha = 0.5f) else Color(0xFFE0D5C8),
                                cornerRadius = 22.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(if (badge.unlocked) badge.color.copy(alpha = 0.2f) else Color(0xFFE5DCD1)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (badge.unlocked) badge.color else NoorInkMuted,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Text(
                                        text = lang.pick(badge.titleAr, badge.titleEn),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (badge.unlocked) NoorInk else NoorInkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = lang.pick(badge.descAr, badge.descEn),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NoorInkMuted,
                                        textAlign = TextAlign.Center
                                    )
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
private fun CounterTile(icon: ImageVector, iconColor: Color, value: String, label: String, bg: Color, modifier: Modifier) {
    Surface(color = bg, shape = RoundedCornerShape(20.dp), modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = NoorInk, fontWeight = FontWeight.ExtraBold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = NoorInkMuted)
        }
    }
}

@Composable
private fun GardenOfGoodDeedsCard(
    lessons: Int,
    stories: Int,
    games: Int,
    streakDays: Int,
    language: AppLanguage,
    onTapGarden: () -> Unit
) {
    val flowersCount = (lessons + games).coerceIn(0, 8)
    val treesCount = (stories + (lessons / 3)).coerceIn(0, 4)
    val lanternsCount = streakDays.coerceIn(0, 5)
    val totalBlooms = lessons + stories + games

    BouncyCard(
        containerColor = NoorSoftMint,
        lipColor = NoorMeadow.copy(alpha = 0.55f),
        cornerRadius = 28.dp,
        lipHeight = 6.dp,
        onClick = onTapGarden,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("good_deeds_garden_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Sky gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFBAE6FD), Color(0xFFFEF3C7))
                        )
                    )
                    // Sun / warm moon glow
                    drawCircle(color = NoorGold.copy(alpha = 0.35f), radius = h * 0.28f, center = Offset(w * 0.84f, h * 0.25f))
                    drawCircle(color = Color(0xFFFFD166), radius = h * 0.14f, center = Offset(w * 0.84f, h * 0.25f))

                    // Rolling meadow hills
                    drawCircle(color = Color(0xFF4ADE80), radius = w * 0.48f, center = Offset(w * 0.22f, h * 1.48f))
                    drawCircle(color = Color(0xFF22C55E), radius = w * 0.52f, center = Offset(w * 0.78f, h * 1.54f))

                    // Trees grown from stories & steady learning
                    val treePositions = listOf(0.14f, 0.38f, 0.65f, 0.86f)
                    repeat(treesCount) { i ->
                        val tx = w * treePositions[i % treePositions.size]
                        val ty = h * 0.68f
                        drawRect(color = Color(0xFF8B5A2B), topLeft = Offset(tx - 6f, ty - 22f), size = androidx.compose.ui.geometry.Size(12f, 28f))
                        drawCircle(color = Color(0xFF15803D), radius = 24f, center = Offset(tx, ty - 34f))
                        drawCircle(color = Color(0xFF16A34A), radius = 16f, center = Offset(tx - 10f, ty - 26f))
                        drawCircle(color = Color(0xFF22C55E), radius = 14f, center = Offset(tx + 10f, ty - 28f))
                    }

                    // Flowers grown from lessons & brain games
                    val flowerColors = listOf(NoorCoral, NoorLavender, NoorRose, NoorGold, Color(0xFFFB7185), Color(0xFF38BDF8))
                    repeat(flowersCount) { i ->
                        val fx = w * (0.08f + i * 0.115f)
                        val fy = h * (0.79f + if (i % 2 == 0) 0.04f else 0.0f)
                        drawLine(color = Color(0xFF166534), start = Offset(fx, fy), end = Offset(fx, fy + 18f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                        val fc = flowerColors[i % flowerColors.size]
                        drawCircle(color = fc, radius = 7.5f, center = Offset(fx - 5f, fy))
                        drawCircle(color = fc, radius = 7.5f, center = Offset(fx + 5f, fy))
                        drawCircle(color = fc, radius = 7.5f, center = Offset(fx, fy - 5f))
                        drawCircle(color = Color(0xFFFEF08A), radius = 4.5f, center = Offset(fx, fy - 1f))
                    }

                    // Floating golden lanterns from daily streak
                    repeat(lanternsCount) { i ->
                        val lx = w * (0.12f + i * 0.15f)
                        val ly = h * (0.20f + (i % 2) * 0.09f)
                        drawCircle(color = NoorGold.copy(alpha = 0.28f), radius = 13f, center = Offset(lx, ly))
                        drawCircle(color = Color(0xFFFFF59D), radius = 5.5f, center = Offset(lx, ly))
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.88f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.LocalFlorist, contentDescription = null, tint = NoorMeadowDark, modifier = Modifier.size(16.dp))
                        Text(
                            text = language.pick("$totalBlooms نبتة وزهرة", "$totalBlooms blooms"),
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorMeadowDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = language.pick("حديقتك الجميلة تكبر معك", "Your Good Deeds Garden"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = language.pick(
                        "كل درس أو لعبة تزرع زهرة، وكل قصة تزرع شجرة، وكل يوم متواصل يضيء فانوساً!",
                        "Every lesson plants a flower, every story grows a tree, and every streak lights a lantern!"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NoorInkMuted
                )
            }
        }
    }
}
