package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DailyMissionEntity
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.NoorUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    uiState: NoorUiState,
    onSubjectClick: (SubjectId) -> Unit,
    onQuranShortcut: () -> Unit,
    onQuizShortcut: () -> Unit,
    onStoriesShortcut: () -> Unit,
    onGamesShortcut: () -> Unit,
    onMascotTap: () -> Unit,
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
        // Hero storybook banner with animated Noor mascot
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
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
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
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NoorMascot(
                                    size = 54.dp,
                                    onClick = onMascotTap
                                )
                                Column {
                                    Text(
                                        text = lang.pick(
                                            "أهلاً يا ${child?.name ?: "صغيري"}!",
                                            "Hello, ${child?.name ?: "Explorer"}!"
                                        ),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = lang.pick(
                                            "اضغط لفتح مسرح القصص المتحركة",
                                            "Tap to open Story Theater"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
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

        // Quick Featured Shortcuts: Quran Al-Minshawi & AI Smart Quiz
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BouncyCard(
                    containerColor = NoorTeal,
                    lipColor = NoorTealDark,
                    cornerRadius = 22.dp,
                    lipHeight = 5.dp,
                    onClick = onQuranShortcut,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_shortcut_quran")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(
                                text = lang.pick("القرآن المعلم", "Quran Hifz"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lang.pick("المنشاوي • أذكار", "Al-Minshawi"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                        }
                    }
                }
                BouncyCard(
                    containerColor = Color(0xFF7C3AED),
                    lipColor = Color(0xFF5B21B6),
                    cornerRadius = 22.dp,
                    lipHeight = 5.dp,
                    onClick = onQuizShortcut,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_shortcut_quiz")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(
                                text = lang.pick("اختبار ذكي", "AI Quiz Hub"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lang.pick("أسئلة متجددة", "Smart Coach"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Guided Daily Learning Path (Khan Academy Kids & Duolingo ABC inspired!)
        item {
            GuidedAdventurePath(
                language = lang,
                lessonsDone = child?.lessonsCompleted ?: 0,
                storiesDone = child?.storiesCompleted ?: 0,
                gamesDone = child?.gamesPlayed ?: 0,
                onStepClick = { step ->
                    when (step) {
                        0 -> onSubjectClick(SubjectId.LETTERS)
                        1 -> onSubjectClick(SubjectId.MATH)
                        2 -> onStoriesShortcut()
                        3 -> onSubjectClick(SubjectId.SCIENCE)
                        else -> onGamesShortcut()
                    }
                }
            )
        }

        // Section title: 5 Learning Worlds
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = NoorCoral,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = lang.pick("عوالم التعلّم التفاعلية", "Explore Learning Worlds"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
            }
        }

        // Grid of 5 interactive subjects using crisp Material Rounded vector icons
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TaskAlt,
                    contentDescription = null,
                    tint = NoorGoldDark,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = lang.pick("مهام اليوم", "Today's Missions"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
            }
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

private data class PathStep(
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector,
    val color: Color,
    val done: Boolean
)

@Composable
private fun GuidedAdventurePath(
    language: AppLanguage,
    lessonsDone: Int,
    storiesDone: Int,
    gamesDone: Int,
    onStepClick: (Int) -> Unit
) {
    val steps = listOf(
        PathStep("حروف", "ABC", Icons.Rounded.Translate, NoorCoral, lessonsDone >= 1),
        PathStep("حساب", "Math", Icons.Rounded.Calculate, NoorOcean, lessonsDone >= 2),
        PathStep("قصة", "Story", Icons.Rounded.AutoStories, NoorLavender, storiesDone >= 1),
        PathStep("علوم", "Lab", Icons.Rounded.Science, NoorTeal, lessonsDone >= 4),
        PathStep("موسيقى", "Play", Icons.Rounded.MusicNote, NoorGold, gamesDone >= 1)
    )
    val activeIdx = steps.indexOfFirst { !it.done }.let { if (it == -1) steps.lastIndex else it }

    val pulse by rememberInfiniteTransition(label = "node_pulse").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse"
    )

    BouncyCard(
        containerColor = NoorWarmSurface,
        lipColor = Color(0xFFE7D7C5),
        cornerRadius = 24.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Route, contentDescription = null, tint = NoorLavender, modifier = Modifier.size(20.dp))
                Text(
                    text = language.pick("مسار مغامرة اليوم", "Today's Learning Path"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                // Dashed connecting trail line
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 28.dp)
                ) {
                    drawLine(
                        color = NoorOutline,
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    steps.forEachIndexed { idx, step ->
                        val isActive = idx == activeIdx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onStepClick(idx) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isActive) (52.dp * pulse) else 48.dp)
                                    .clip(CircleShape)
                                    .background(if (step.done || isActive) step.color else Color(0xFFEDE2D6))
                                    .border(
                                        width = if (isActive) 3.dp else 0.dp,
                                        color = if (isActive) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (step.done) Icons.Rounded.Check else step.icon,
                                    contentDescription = language.pick(step.labelAr, step.labelEn),
                                    tint = if (step.done || isActive) Color.White else NoorInkMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = language.pick(step.labelAr, step.labelEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) step.color else NoorInkMuted,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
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
                    Icon(
                        imageVector = subjectIcon(subject),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                if (completedCount > 0) {
                    Surface(
                        color = NoorWarmSurface.copy(alpha = 0.9f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold, modifier = Modifier.size(13.dp))
                            Text(
                                text = "$completedCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = subject.accentDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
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
                Icon(
                    imageVector = subjectIcon(subject),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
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
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (completedCount > 0) Icons.Rounded.Star else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    if (completedCount > 0) {
                        Text(text = "$completedCount", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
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
    val icon = when (mission.category) {
        "lesson" -> Icons.Rounded.MenuBook
        "story" -> Icons.Rounded.AutoStories
        else -> Icons.Rounded.SportsEsports
    }
    val iconColor = when (mission.category) {
        "lesson" -> NoorCoral
        "story" -> NoorLavender
        else -> NoorTeal
    }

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
            IconBadge(
                icon = icon,
                containerColor = if (mission.isClaimed) NoorMeadow else iconColor,
                size = 46.dp,
                iconSize = 24.dp
            )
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
                        text = "\u200E${mission.currentCount}/${mission.targetCount}\u200E",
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
                        text = "+${mission.rewardStars}",
                        onClick = onClaim,
                        containerColor = NoorMeadow,
                        lipColor = NoorMeadowDark,
                        leadingIcon = {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold, modifier = Modifier.size(18.dp))
                        }
                    )
                }
                else -> {
                    Surface(
                        color = NoorSoftLemon,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(15.dp))
                            Text(
                                text = "+${mission.rewardStars}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorGoldDark
                            )
                        }
                    }
                }
            }
        }
    }
}
