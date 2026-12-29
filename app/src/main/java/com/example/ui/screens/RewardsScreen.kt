package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.NoorUiState
import com.example.ui.components.BouncyCard
import com.example.ui.theme.*

private data class BadgeDef(
    val emoji: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val unlocked: Boolean,
    val color: Color
)

@Composable
fun RewardsScreen(
    uiState: NoorUiState,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val child = uiState.activeChild
    val xpFraction = (child?.xpInCurrentLevel ?: 0) / 100f

    val rankTitle = when (child?.level ?: 1) {
        1 -> lang.pick("مستكشف مبتدئ", "Little Explorer")
        2 -> lang.pick("قارئ النجوم", "Star Reader")
        3 -> lang.pick("عالم المستقبل", "Young Scientist")
        else -> lang.pick("بطل المعرفة", "Wisdom Champion")
    }

    val badges = listOf(
        BadgeDef("🌟", "أول نجمة", "First Star", "جمع أول 10 نجوم", "Earn 10 stars", (child?.stars ?: 0) >= 10, NoorGold),
        BadgeDef("📚", "متعلّم نشيط", "Eager Learner", "إكمال 5 دروس", "Finish 5 lessons", (child?.lessonsCompleted ?: 0) >= 5, NoorCoral),
        BadgeDef("📖", "صديق القصص", "Book Friend", "قراءة قصة واحدة", "Read 1 story", (child?.storiesCompleted ?: 0) >= 1, NoorLavender),
        BadgeDef("🎮", "بطل الألعاب", "Game Hero", "لعب 3 ألعاب", "Play 3 games", (child?.gamesPlayed ?: 0) >= 3, NoorTeal),
        BadgeDef("🔥", "مثابرة رائعة", "Super Streak", "3 أيام متتالية", "3-day streak", (child?.streakDays ?: 0) >= 3, NoorRose),
        BadgeDef("🏆", "كنز النجوم", "Star Collector", "جمع 50 نجمة", "Reach 50 stars", (child?.stars ?: 0) >= 50, NoorMeadow)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = lang.pick("غرفة الجوائز والإنجازات 🏆", "Trophy & Badges Room 🏆"),
                style = MaterialTheme.typography.headlineLarge,
                color = NoorInk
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
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
                            Text(text = child?.avatarEmoji ?: "🦁", fontSize = 30.sp)
                            Text(
                                text = "Lv.${child?.level ?: 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorLavenderDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = child?.name ?: "",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NoorInk
                        )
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

        // Quick counters row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CounterTile("⭐", "${child?.stars ?: 0}", lang.pick("النجوم", "Stars"), NoorSoftLemon, Modifier.weight(1f))
                CounterTile("📚", "${child?.lessonsCompleted ?: 0}", lang.pick("دروس", "Lessons"), NoorSoftPeach, Modifier.weight(1f))
                CounterTile("📖", "${child?.storiesCompleted ?: 0}", lang.pick("قصص", "Stories"), NoorSoftLavender, Modifier.weight(1f))
                CounterTile("🎮", "${child?.gamesPlayed ?: 0}", lang.pick("ألعاب", "Games"), NoorSoftMint, Modifier.weight(1f))
            }
        }

        item {
            Text(
                text = lang.pick("أوسمة التميّز", "Unlocked Badges"),
                style = MaterialTheme.typography.headlineMedium,
                color = NoorInk
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                badges.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { badge ->
                            BouncyCard(
                                containerColor = if (badge.unlocked) NoorWarmSurface else Color(0xFFF3ECE4),
                                lipColor = if (badge.unlocked) badge.color.copy(alpha = 0.5f) else Color(0xFFE0D5C8),
                                cornerRadius = 22.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (badge.unlocked) badge.color.copy(alpha = 0.2f)
                                                else Color(0xFFE5DCD1)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (badge.unlocked) badge.emoji else "🔒",
                                            fontSize = 26.sp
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
private fun CounterTile(emoji: String, value: String, label: String, bg: Color, modifier: Modifier) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = NoorInk, fontWeight = FontWeight.ExtraBold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = NoorInkMuted)
        }
    }
}
