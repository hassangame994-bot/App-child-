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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
                    text = lang.pick("غرفة الجوائز والملصقات", "Trophies & Sticker Album"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = NoorInk
                )
            }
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
