package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DailyMissionEntity
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.NoorUiState
import com.example.ui.components.BouncyCard
import com.example.ui.components.ChunkyButton
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    uiState: NoorUiState,
    onSubjectClick: (SubjectId) -> Unit,
    onStoriesShortcut: () -> Unit,
    onClaimMission: (DailyMissionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val child = uiState.activeChild

    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero storybook banner
        item {
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = Color(0xFFEBD2BC),
                cornerRadius = 28.dp,
                lipHeight = 6.dp,
                onClick = onStoriesShortcut,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_banner_card")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_kids_hero_1798530607387)
                        } else {
                            null
                        }
                        AsyncImage(
                            model = R.drawable.img_kids_hero_1798530607387,
                            contentDescription = stringResource(R.string.content_desc_hero_banner),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle bottom scrim for readable greeting badge
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.pick(
                                        "أهلاً يا ${child?.name ?: "صغيري"}! 👋",
                                        "Hello, ${child?.name ?: "Explorer"}! 👋"
                                    ),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = lang.pick(
                                        "جاهز لمغامرة تعليمية اليوم؟",
                                        "Ready for today's fun adventure?"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            Surface(
                                color = NoorGold,
                                shape = CircleShape,
                                modifier = Modifier
                                    .offset { IntOffset(0, floatOffset.dp.roundToPx()) }
                                    .shadow(4.dp, CircleShape)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = Color(0xFF7C2D12),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${child?.streakDays ?: 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF7C2D12),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    // Level XP strip inside hero card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = NoorSoftLavender,
                            shape = CircleShape
                        ) {
                            Text(
                                text = lang.pick("المستوى ${child?.level ?: 1}", "Level ${child?.level ?: 1}"),
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorLavenderDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (child?.xpInCurrentLevel ?: 0) / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(CircleShape),
                            color = NoorLavender,
                            trackColor = NoorSoftLavender
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = NoorGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${child?.stars ?: 0}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorInk
                            )
                        }
                    }
                }
            }
        }

        // Section title: 5 Learning Worlds
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = NoorCoral,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = lang.pick("عوالم التعلّم الممتعة", "Explore Learning Worlds"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
            }
        }

        // Grid of 5 interactive subjects
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SubjectTile(
                        subject = SubjectId.LETTERS,
                        language = lang,
                        completedCount = uiState.events.count { it.subjectId == SubjectId.LETTERS.id && it.childId == child?.id },
                        onClick = { onSubjectClick(SubjectId.LETTERS) },
                        modifier = Modifier.weight(1f)
                    )
                    SubjectTile(
                        subject = SubjectId.MATH,
                        language = lang,
                        completedCount = uiState.events.count { it.subjectId == SubjectId.MATH.id && it.childId == child?.id },
                        onClick = { onSubjectClick(SubjectId.MATH) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SubjectTile(
                        subject = SubjectId.VALUES,
                        language = lang,
                        completedCount = uiState.events.count { it.subjectId == SubjectId.VALUES.id && it.childId == child?.id },
                        onClick = { onSubjectClick(SubjectId.VALUES) },
                        modifier = Modifier.weight(1f)
                    )
                    SubjectTile(
                        subject = SubjectId.SCIENCE,
                        language = lang,
                        completedCount = uiState.events.count { it.subjectId == SubjectId.SCIENCE.id && it.childId == child?.id },
                        onClick = { onSubjectClick(SubjectId.SCIENCE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Panoramic Nature Explorer card
                NatureWideTile(
                    subject = SubjectId.NATURE,
                    language = lang,
                    completedCount = uiState.events.count { it.subjectId == SubjectId.NATURE.id && it.childId == child?.id },
                    onClick = { onSubjectClick(SubjectId.NATURE) }
                )
            }
        }

        // Daily Missions Section
        item {
            Text(
                text = lang.pick("مهام اليوم ⭐", "Today's Missions ⭐"),
                style = MaterialTheme.typography.headlineMedium,
                color = NoorInk
            )
        }

        items(uiState.missions, key = { it.missionId }) { mission ->
            DailyMissionCard(
                mission = mission,
                language = lang,
                onClaim = { onClaimMission(mission) }
            )
        }
    }
}

@Composable
private fun SubjectTile(
    subject: SubjectId,
    language: AppLanguage,
    completedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BouncyCard(
        containerColor = subject.softBg,
        lipColor = subject.accent.copy(alpha = 0.45f),
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 152.dp)
            .testTag("subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(subject.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = subject.emoji, fontSize = 24.sp)
                }
                if (completedCount > 0) {
                    Surface(
                        color = NoorWarmSurface.copy(alpha = 0.88f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "⭐ $completedCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = subject.accentDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Column {
                Text(
                    text = language.pick(subject.titleAr, subject.titleEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = language.pick(subject.subtitleAr, subject.subtitleEn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NatureWideTile(
    subject: SubjectId,
    language: AppLanguage,
    completedCount: Int,
    onClick: () -> Unit
) {
    BouncyCard(
        containerColor = subject.accent,
        lipColor = subject.accentDark,
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = subject.emoji, fontSize = 30.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.pick("الاستكشاف والطبيعة", "Explore & Nature"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = language.pick(
                        "تعرف على الحيوانات والمحيطات والفصول الأربعة",
                        "Discover animals, oceans & the four seasons"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = Color.White.copy(alpha = 0.25f),
                shape = CircleShape
            ) {
                Text(
                    text = if (completedCount > 0) "⭐ $completedCount" else "▶",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyMissionCard(
    mission: DailyMissionEntity,
    language: AppLanguage,
    onClaim: () -> Unit
) {
    val progress = (mission.currentCount.toFloat() / mission.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
    val readyToClaim = mission.currentCount >= mission.targetCount && !mission.isClaimed

    BouncyCard(
        containerColor = if (mission.isClaimed) NoorSoftMint else NoorWarmSurface,
        lipColor = if (mission.isClaimed) NoorTeal.copy(alpha = 0.35f) else Color(0xFFE7D7C5),
        cornerRadius = 22.dp,
        lipHeight = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${mission.missionId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (mission.isClaimed) NoorTeal.copy(alpha = 0.2f) else NoorSoftLemon),
                contentAlignment = Alignment.Center
            ) {
                Text(text = mission.emoji, fontSize = 24.sp)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = language.pick(mission.titleAr, mission.titleEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape),
                        color = if (mission.isClaimed || readyToClaim) NoorMeadow else NoorGold,
                        trackColor = Color(0xFFEDE2D6)
                    )
                    Text(
                        text = "${mission.currentCount}/${mission.targetCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NoorInkMuted
                    )
                }
            }
            when {
                mission.isClaimed -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = NoorMeadow,
                        modifier = Modifier.size(30.dp)
                    )
                }
                readyToClaim -> {
                    ChunkyButton(
                        text = "+${mission.rewardStars} ⭐",
                        onClick = onClaim,
                        containerColor = NoorMeadow,
                        lipColor = NoorMeadowDark
                    )
                }
                else -> {
                    Surface(
                        color = NoorSoftLemon,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "+${mission.rewardStars} ⭐",
                            style = MaterialTheme.typography.labelLarge,
                            color = NoorGoldDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
