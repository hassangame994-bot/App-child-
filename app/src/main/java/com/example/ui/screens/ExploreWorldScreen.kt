package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.components.BouncyCard
import com.example.ui.components.QuickLearningCardsRow
import com.example.ui.theme.*

enum class WorldDestination {
    FOUNDATIONS,
    PROPHETS,
    QURAN,
    COLORING,
    NASHEEDS,
    STORIES,
    AI_QUIZ,
    CODING,
    GAMES,
    REWARDS
}

private data class WorldTileDef(
    val destination: WorldDestination,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val accent: Color,
    val accentDark: Color
)

@Composable
fun ExploreWorldScreen(
    language: AppLanguage,
    trophiesCount: Int,
    onOpenDestination: (WorldDestination) -> Unit,
    onOpenSubject: (SubjectId) -> Unit,
    modifier: Modifier = Modifier
) {
    val tiles = listOf(
        WorldTileDef(
            WorldDestination.FOUNDATIONS,
            "الأصول الثلاثة", "Three Foundations",
            "ربّي الله • الإسلام • محمد ﷺ", "Allah • Islam • Prophet ﷺ",
            Icons.Rounded.Mosque, NoorTeal, NoorTealDark
        ),
        WorldTileDef(
            WorldDestination.PROPHETS,
            "قصص الأنبياء", "Prophet Stories",
            "حكايات مصوّرة وهادئة", "Illustrated tales",
            Icons.Rounded.MenuBook, NoorOcean, NoorOceanDark
        ),
        WorldTileDef(
            WorldDestination.QURAN,
            "القرآن والأذكار", "Quran & Adhkar",
            "الحصري والمنشاوي • ١٣ سورة", "Al-Husary & Minshawi • 13",
            Icons.Rounded.RecordVoiceOver, Color(0xFF0F766E), Color(0xFF115E59)
        ),
        WorldTileDef(
            WorldDestination.COLORING,
            "التلوين والرسم", "Coloring Studio",
            "لوّن بأصابعك وألوانك", "Finger paint outlines",
            Icons.Rounded.Palette, NoorCoral, NoorCoralDark
        ),
        WorldTileDef(
            WorldDestination.NASHEEDS,
            "أناشيد بلا موسيقى", "Voice Nasheeds",
            "صوت فقط بدون موسيقى", "Pure voice • No music",
            Icons.Rounded.GraphicEq, NoorMeadow, NoorMeadowDark
        ),
        WorldTileDef(
            WorldDestination.STORIES,
            "القصص المتحركة", "Animated Stories",
            "مشاهد تتحرك مع الصوت", "Multi-scene theater",
            Icons.Rounded.AutoStories, Color(0xFFEA580C), Color(0xFFC2410C)
        ),
        WorldTileDef(
            WorldDestination.AI_QUIZ,
            "الاختبار الذكي", "Smart AI Quiz",
            "ذكاء اصطناعي + صور وتهجئة", "Adaptive quiz & coach",
            Icons.Rounded.Psychology, Color(0xFF7C3AED), Color(0xFF5B21B6)
        ),
        WorldTileDef(
            WorldDestination.CODING,
            "برمجة الصغار", "Tiny Coders",
            "وجّه نور بالأسهم للنجمة", "Arrow path puzzles",
            Icons.Rounded.Code, Color(0xFF2563EB), Color(0xFF1D4ED8)
        ),
        WorldTileDef(
            WorldDestination.GAMES,
            "ألعاب الذكاء", "Brain Games",
            "ذاكرة • ملاحظة • أنماط", "Memory & puzzles",
            Icons.Rounded.SportsEsports, NoorRose, Color(0xFFBE123C)
        ),
        WorldTileDef(
            WorldDestination.REWARDS,
            "كؤوسي وميدالياتي", "My Trophies",
            "$trophiesCount كأس ذهبي", "$trophiesCount golden trophies",
            Icons.Rounded.EmojiEvents, NoorGoldDark, Color(0xFF92400E)
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = language.pick("عالمي الجميل", "My Learning World"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = language.pick("اختر مكانك المفضل بنقرة واحدة!", "Tap any corner to explore!"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoorInkMuted
                )
            }
        }

        // Prominent Quick-Access Cards: Quran (Al-Husary), Numbers (1-20), Arabic Letters (28)
        item {
            QuickLearningCardsRow(
                language = language,
                onOpenQuran = { onOpenDestination(WorldDestination.QURAN) },
                onOpenSubject = onOpenSubject,
                tagPrefix = "world_quick"
            )
        }

        // Big 2-column toddler-friendly visual shelf
        val rows = tiles.chunked(2)
        items(rows.size) { rowIdx ->
            val pair = rows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { tile ->
                    WorldShelfTile(
                        tile = tile,
                        language = language,
                        onClick = { onOpenDestination(tile.destination) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Classic Learning Corners strip (Letters, Math, Values, Science, Nature)
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = language.pick("دروس الأساسيات", "Core Subjects"),
                style = MaterialTheme.typography.titleLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SubjectId.entries.forEach { subject ->
                    BouncyCard(
                        containerColor = subject.softBg,
                        lipColor = subject.accent.copy(alpha = 0.5f),
                        cornerRadius = 22.dp,
                        lipHeight = 4.dp,
                        onClick = { onOpenSubject(subject) },
                        modifier = Modifier
                            .width(126.dp)
                            .height(104.dp)
                            .testTag("world_subject_${subject.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(subject.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (subject) {
                                        SubjectId.LETTERS -> Icons.Rounded.Translate
                                        SubjectId.MATH -> Icons.Rounded.Calculate
                                        SubjectId.VALUES -> Icons.Rounded.Favorite
                                        SubjectId.SCIENCE -> Icons.Rounded.RocketLaunch
                                        SubjectId.NATURE -> Icons.Rounded.Park
                                    },
                                    contentDescription = language.pick(subject.titleAr, subject.titleEn),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = language.pick(subject.titleAr, subject.titleEn),
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorInk,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldShelfTile(
    tile: WorldTileDef,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BouncyCard(
        containerColor = tile.accent,
        lipColor = tile.accentDark,
        cornerRadius = 28.dp,
        lipHeight = 6.dp,
        onClick = onClick,
        modifier = modifier
            .height(148.dp)
            .testTag("world_tile_${tile.destination.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = language.pick(tile.titleAr, tile.titleEn),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = language.pick(tile.titleAr, tile.titleEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = language.pick(tile.subtitleAr, tile.subtitleEn),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
