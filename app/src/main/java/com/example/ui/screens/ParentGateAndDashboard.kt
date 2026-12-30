package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CurriculumContent
import com.example.data.ParentInsightsHelper
import com.example.data.local.ChildProfileEntity
import com.example.data.local.OfflinePackEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.QuizMistakeEntity
import com.example.data.local.SpacedReviewItemEntity
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.NoorUiState
import com.example.ui.components.BouncyCard
import com.example.ui.components.ChildAvatarArt
import com.example.ui.components.ChunkyButton
import com.example.ui.components.IconBadge
import com.example.ui.theme.*
import kotlin.random.Random

@Composable
fun ParentalGateDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val challenge = remember {
        val pairs = listOf(
            Triple("سبعة + ثمانية", "Seven + Eight", 15),
            Triple("ستة + تسعة", "Six + Nine", 15),
            Triple("ثمانية + أربعة", "Eight + Four", 12),
            Triple("تسعة + سبعة", "Nine + Seven", 16),
            Triple("خمسة + تسعة", "Five + Nine", 14)
        )
        pairs[Random.nextInt(pairs.size)]
    }
    var input by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = NoorLavender.copy(alpha = 0.5f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(NoorSoftLavender),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = NoorLavender,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = language.pick("بوابة ولي الأمر", "Parental Gate"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
                Text(
                    text = language.pick(
                        "للكبار فقط: كم يساوي ${challenge.first}؟",
                        "Grown-ups only: What is ${challenge.second}?"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInkMuted,
                    textAlign = TextAlign.Center
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }
                        showError = false
                    },
                    singleLine = true,
                    placeholder = { Text(language.pick("اكتب الرقم هنا", "Enter number")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_gate_input")
                )
                if (showError) {
                    Text(
                        text = language.pick(
                            "الإجابة غير صحيحة، حاول مرة أخرى",
                            "Incorrect answer, please try again"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = NoorRose
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(language.pick("إلغاء", "Cancel"), color = NoorInkMuted)
                    }
                    ChunkyButton(
                        text = language.pick("دخول", "Unlock"),
                        onClick = {
                            val normalized = input.trim().map { ch ->
                                when (ch) {
                                    in '٠'..'٩' -> '0' + (ch - '٠')
                                    else -> ch
                                }
                            }.joinToString("")
                            if (normalized.toIntOrNull() == challenge.third) {
                                onUnlocked()
                            } else {
                                showError = true
                            }
                        },
                        containerColor = NoorLavender,
                        lipColor = NoorLavenderDark,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("parent_gate_submit")
                    )
                }
            }
        }
    }
}

private enum class ParentSection(val labelAr: String, val labelEn: String) {
    PROGRESS("التقدم", "Progress"),
    CHILDREN("الأطفال", "Children"),
    OFFLINE("أوفلاين", "Offline"),
    ALERTS("الإشعارات", "Alerts")
}

@Composable
fun ParentDashboardScreen(
    uiState: NoorUiState,
    formatBytes: (Long) -> String,
    onSelectChild: (Int) -> Unit,
    onAddChild: (String, Int, String, Long) -> Unit,
    onDeleteChild: (Int) -> Unit,
    onUpdateSettings: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onUpdateScreenTime: (childId: Int, minutes: Int) -> Unit,
    onDownloadPack: (OfflinePackEntity) -> Unit,
    onDeletePack: (OfflinePackEntity) -> Unit,
    onDeleteAllPacks: () -> Unit,
    onSyncNow: () -> Unit,
    onBack: () -> Unit,
    recentMistakes: List<QuizMistakeEntity> = emptyList(),
    dueReviews: List<SpacedReviewItemEntity> = emptyList(),
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val lang = uiState.language
    var section by remember { mutableStateOf(ParentSection.PROGRESS) }
    var showAddChildDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("parent_dashboard_back")) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NoorWarmSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NoorInk)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lang.pick("لوحة تحكم ولي الأمر", "Parent Dashboard"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
                Text(
                    text = lang.pick("متابعة التقدم، الحسابات، التحميل أوفلاين والتنبيهات", "Progress, kids, offline packs & alerts"),
                    style = MaterialTheme.typography.labelMedium,
                    color = NoorInkMuted
                )
            }
            Surface(color = NoorSoftLavender, shape = CircleShape) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = NoorLavender,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
        }

        // Section chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ParentSection.entries.forEach { tab ->
                val selected = tab == section
                Surface(
                    onClick = { section = tab },
                    color = if (selected) NoorLavender else NoorWarmSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .border(1.dp, if (selected) NoorLavender else NoorOutline, RoundedCornerShape(16.dp))
                        .testTag("parent_tab_${tab.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = lang.pick(tab.labelAr, tab.labelEn),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else NoorInk,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Sync toast banner
        AnimatedVisibility(visible = uiState.syncToastAr != null) {
            Surface(
                color = NoorSoftMint,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = NoorTealDark)
                    Text(
                        text = lang.pick(uiState.syncToastAr ?: "", uiState.syncToastEn ?: ""),
                        style = MaterialTheme.typography.labelLarge,
                        color = NoorTealDark
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                ParentSection.PROGRESS -> {
                    item {
                        ParentProgressOverview(
                            uiState = uiState,
                            language = lang,
                            recentMistakes = recentMistakes,
                            dueReviews = dueReviews,
                            onUpdateScreenTime = onUpdateScreenTime
                        )
                    }
                }
                ParentSection.CHILDREN -> {
                    item {
                        ChunkyButton(
                            text = lang.pick("+ إضافة ملف طفل جديد", "+ Add Child Profile"),
                            onClick = { showAddChildDialog = true },
                            containerColor = NoorCoral,
                            lipColor = NoorCoralDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_child_button")
                        )
                    }
                    items(uiState.children, key = { it.id }) { child ->
                        ChildManageCard(
                            child = child,
                            isActive = child.id == uiState.activeChild?.id,
                            canDelete = uiState.children.size > 1,
                            language = lang,
                            onSelect = { onSelectChild(child.id) },
                            onDelete = { onDeleteChild(child.id) }
                        )
                    }
                    item {
                        PrivacyAssuranceCard(language = lang)
                    }
                }
                ParentSection.OFFLINE -> {
                    item {
                        OfflineStorageSummaryCard(
                            usedBytes = uiState.totalOfflineBytes,
                            pendingSyncCount = uiState.pendingSyncCount,
                            isSyncing = uiState.isSyncing,
                            language = lang,
                            formatBytes = formatBytes,
                            onSyncNow = onSyncNow,
                            onDeleteAll = onDeleteAllPacks
                        )
                    }
                    items(uiState.offlinePacks, key = { it.packId }) { pack ->
                        OfflinePackRow(
                            pack = pack,
                            isBusy = uiState.busyPackId == pack.packId,
                            language = lang,
                            formatBytes = formatBytes,
                            onDownloadOrUpdate = { onDownloadPack(pack) },
                            onDelete = { onDeletePack(pack) }
                        )
                    }
                }
                ParentSection.ALERTS -> {
                    item {
                        ParentNotificationsPanel(
                            settings = uiState.settings,
                            language = lang,
                            onUpdate = onUpdateSettings
                        )
                    }
                }
            }
        }
    }

    if (showAddChildDialog) {
        AddChildDialog(
            language = lang,
            onDismiss = { showAddChildDialog = false },
            onCreate = { name, age, emoji, color ->
                onAddChild(name, age, emoji, color)
                showAddChildDialog = false
            }
        )
    }
}

@Composable
private fun ParentProgressOverview(
    uiState: NoorUiState,
    language: AppLanguage,
    recentMistakes: List<QuizMistakeEntity>,
    dueReviews: List<SpacedReviewItemEntity>,
    onUpdateScreenTime: (childId: Int, minutes: Int) -> Unit
) {
    val child = uiState.activeChild ?: return
    val childEvents = uiState.events.filter { it.childId == child.id }
    val insights = remember(child, recentMistakes, dueReviews) {
        ParentInsightsHelper.buildSnapshot(child, recentMistakes, dueReviews)
    }

    val bars = listOf(
        Triple(language.pick("حروف", "ABC"), childEvents.count { it.subjectId == SubjectId.LETTERS.id }, NoorCoral),
        Triple(language.pick("رياضيات", "Math"), childEvents.count { it.subjectId == SubjectId.MATH.id }, NoorOcean),
        Triple(language.pick("قيم", "Values"), childEvents.count { it.subjectId == SubjectId.VALUES.id }, NoorMeadow),
        Triple(language.pick("علوم", "Sci"), childEvents.count { it.subjectId == SubjectId.SCIENCE.id }, NoorLavender),
        Triple(language.pick("طبيعة", "Nature"), childEvents.count { it.subjectId == SubjectId.NATURE.id }, NoorTeal),
        Triple(language.pick("قصص", "Story"), childEvents.count { it.subjectId == "stories" }, NoorGold),
        Triple(language.pick("ألعاب", "Games"), childEvents.count { it.subjectId == "games" }, NoorRose)
    )
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 24.dp, lipHeight = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChildAvatarArt(
                        avatarId = child.avatarEmoji,
                        colorHex = child.avatarColorHex,
                        size = 54.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${child.name} (${language.pick("${child.age} سنوات", "Age ${child.age}")})",
                            style = MaterialTheme.typography.titleLarge,
                            color = NoorInk
                        )
                        Text(
                            text = language.pick(
                                "المستوى ${child.level} • سلسلة ${child.streakDays} أيام",
                                "Level ${child.level} • ${child.streakDays}-day streak"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted
                        )
                    }
                    Surface(color = NoorSoftLemon, shape = CircleShape) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${child.stars}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NoorGoldDark
                            )
                        }
                    }
                }
            }
        }

        // Canvas activity bar chart
        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 24.dp, lipHeight = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = language.pick("نشاط الطفل حسب الأقسام", "Activity by Subject"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val slotWidth = size.width / bars.size
                    val barWidth = slotWidth * 0.56f
                    bars.forEachIndexed { idx, item ->
                        val ratio = item.second.toFloat() / maxVal
                        val barH = (size.height * 0.85f * ratio).coerceAtLeast(10f)
                        val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val y = size.height - barH
                        drawRoundRect(
                            color = item.third,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    bars.forEach { item ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = item.second.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorInk
                            )
                            Text(
                                text = item.first,
                                style = MaterialTheme.typography.labelSmall,
                                color = NoorInkMuted
                            )
                        }
                    }
                }
            }
        }

        // Per-child Screen-Time Limit selector
        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 24.dp, lipHeight = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = NoorOcean)
                    Column {
                        Text(
                            text = language.pick("حد وقت الشاشة لـ ${child.name}", "Screen-Time Limit for ${child.name}"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NoorInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = language.pick(
                                "ينبه التطبيق الطفل بلطف للراحة عند انتهاء الوقت",
                                "Gently reminds your child to rest when time is up"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorInkMuted
                        )
                    }
                }
                val options = listOf(10, 20, 30, 45, 0)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { min ->
                        val selected = child.screenTimeLimitMin == min
                        val label = if (min == 0) {
                            language.pick("بلا حد", "Off")
                        } else {
                            language.pick("${min}د", "${min}m")
                        }
                        Surface(
                            onClick = { onUpdateScreenTime(child.id, min) },
                            color = if (selected) NoorOcean else NoorSoftSky,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("screen_time_${min}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else NoorOceanDark,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Weekly Mastery + Weak-Area Insights (Khan Academy Kids style)
        BouncyCard(
            containerColor = NoorWarmSurface,
            lipColor = NoorLavender.copy(alpha = 0.45f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("parent_insights_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Insights, contentDescription = null, tint = NoorLavender)
                        Text(
                            text = language.pick("خريطة الإتقان ونقاط الضعف", "Mastery & Focus Areas"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NoorInk,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(color = NoorSoftLavender, shape = CircleShape) {
                        Text(
                            text = "${insights.masteredPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = NoorLavenderDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = language.pick(insights.encouragementAr, insights.encouragementEn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = NoorSoftMint, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${insights.dueReviewCount}", style = MaterialTheme.typography.titleLarge, color = NoorTealDark, fontWeight = FontWeight.ExtraBold)
                            Text(language.pick("مراجعة ٣/٧/٢١ يوم", "Due Reviews"), style = MaterialTheme.typography.labelSmall, color = NoorInkMuted)
                        }
                    }
                    Surface(color = NoorSoftLemon, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${insights.weakAreas.size}", style = MaterialTheme.typography.titleLarge, color = NoorGoldDark, fontWeight = FontWeight.ExtraBold)
                            Text(language.pick("نقاط للتقوية", "Focus Topics"), style = MaterialTheme.typography.labelSmall, color = NoorInkMuted)
                        }
                    }
                }
                if (insights.weakAreas.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        insights.weakAreas.forEach { area ->
                            Surface(color = NoorSoftPeach, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = language.pick(area.labelAr, area.labelEn),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NoorCoralDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = language.pick(area.tipAr, area.tipEn),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NoorInkMuted
                                        )
                                    }
                                    Surface(color = NoorCoral, shape = CircleShape) {
                                        Text(
                                            text = "${area.mistakeCount}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Offline Real-World Family Activity Suggestion (Lingokids style)
        BouncyCard(
            containerColor = NoorSoftMint,
            lipColor = NoorTeal.copy(alpha = 0.45f),
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("parent_offline_activity_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(Icons.Rounded.Diversity3, NoorTeal, size = 48.dp, iconSize = 26.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = language.pick(
                            "نشاط اليوم مع بابا وماما (${insights.offlineActivity.durationMinutes} دقائق بدون شاشة)",
                            "Today's Offline Family Activity (${insights.offlineActivity.durationMinutes} min)"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = NoorTealDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = language.pick(insights.offlineActivity.titleAr, insights.offlineActivity.titleEn),
                        style = MaterialTheme.typography.titleMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = language.pick(insights.offlineActivity.instructionAr, insights.offlineActivity.instructionEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = NoorInkMuted
                    )
                }
            }
        }

        PrivacyAssuranceCard(language = language)
    }
}

@Composable
private fun ChildManageCard(
    child: ChildProfileEntity,
    isActive: Boolean,
    canDelete: Boolean,
    language: AppLanguage,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    BouncyCard(
        containerColor = if (isActive) NoorSoftPeach else NoorWarmSurface,
        lipColor = if (isActive) NoorCoral.copy(alpha = 0.5f) else NoorOutline,
        cornerRadius = 22.dp,
        lipHeight = 4.dp,
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChildAvatarArt(
                avatarId = child.avatarEmoji,
                colorHex = child.avatarColorHex,
                size = 50.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = child.name, style = MaterialTheme.typography.titleMedium, color = NoorInk)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = language.pick("${child.age} سنوات •", "Age ${child.age} •"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold, modifier = Modifier.size(15.dp))
                    Text(
                        text = language.pick("${child.stars} • مستوى ${child.level}", "${child.stars} • Lv.${child.level}"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                }
            }
            if (isActive) {
                Surface(color = NoorCoral, shape = CircleShape) {
                    Text(
                        text = language.pick("نشط", "Active"),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = NoorRose)
                }
            }
        }
    }
}

@Composable
private fun OfflineStorageSummaryCard(
    usedBytes: Long,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    language: AppLanguage,
    formatBytes: (Long) -> String,
    onSyncNow: () -> Unit,
    onDeleteAll: () -> Unit
) {
    BouncyCard(
        containerColor = NoorSoftSky,
        lipColor = NoorOcean.copy(alpha = 0.4f),
        cornerRadius = 24.dp,
        lipHeight = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.pick("التخزين المحمي أوفلاين", "Protected Offline Storage"),
                        style = MaterialTheme.typography.titleLarge,
                        color = NoorInk
                    )
                    Text(
                        text = language.pick(
                            "المساحة المستخدمة: ${formatBytes(usedBytes)} (ملفات محمية داخل التطبيق)",
                            "Space used: ${formatBytes(usedBytes)} (sealed inside private storage)"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoorInkMuted
                    )
                }
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = NoorOcean)
            }

            // Sync queue indicator
            Surface(color = NoorWarmSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.pick("مزامنة تقدم الطفل", "Progress Sync Queue"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NoorInk
                        )
                        Text(
                            text = if (pendingSyncCount == 0) {
                                language.pick("كل البيانات متزامنة بأمان ✅", "All records synced safely ✅")
                            } else {
                                language.pick("$pendingSyncCount نشاط بانتظار المزامنة", "$pendingSyncCount events queued for sync")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorInkMuted
                        )
                    }
                    ChunkyButton(
                        text = if (isSyncing) "..." else language.pick("مزامنة", "Sync"),
                        onClick = onSyncNow,
                        enabled = !isSyncing,
                        containerColor = NoorOcean,
                        lipColor = NoorOceanDark
                    )
                }
            }

            if (usedBytes > 0L) {
                TextButton(
                    onClick = onDeleteAll,
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = NoorRose)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(language.pick("حذف جميع التحميلات", "Delete All Downloads"), color = NoorRose)
                }
            }
        }
    }
}

@Composable
private fun OfflinePackRow(
    pack: OfflinePackEntity,
    isBusy: Boolean,
    language: AppLanguage,
    formatBytes: (Long) -> String,
    onDownloadOrUpdate: () -> Unit,
    onDelete: () -> Unit
) {
    val hasUpdate = pack.isDownloaded && pack.version < pack.latestVersion
    BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 22.dp, lipHeight = 4.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(
                icon = when (pack.packId) {
                    "pack_letters" -> Icons.Rounded.Translate
                    "pack_stories" -> Icons.Rounded.AutoStories
                    else -> Icons.Rounded.Science
                },
                containerColor = if (pack.isDownloaded) NoorTeal else NoorCoral,
                size = 48.dp,
                iconSize = 24.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.pick(pack.titleAr, pack.titleEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk
                )
                Text(
                    text = when {
                        hasUpdate -> language.pick("تحديث متاح v${pack.latestVersion} • ${formatBytes(pack.sizeBytes)}", "Update v${pack.latestVersion} available")
                        pack.isDownloaded -> language.pick("محمّل ومشفّر v${pack.version} • ${formatBytes(pack.sizeBytes)}", "Downloaded & sealed v${pack.version} • ${formatBytes(pack.sizeBytes)}")
                        else -> language.pick("الحجم التقريبي: ${formatBytes(pack.estimatedBytes)}", "Est. size: ${formatBytes(pack.estimatedBytes)}")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasUpdate) NoorCoralDark else NoorInkMuted
                )
            }
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp, color = NoorTeal)
            } else if (!pack.isDownloaded || hasUpdate) {
                ChunkyButton(
                    text = if (hasUpdate) language.pick("تحديث", "Update") else language.pick("تحميل", "Get"),
                    onClick = onDownloadOrUpdate,
                    containerColor = if (hasUpdate) NoorCoral else NoorTeal,
                    lipColor = if (hasUpdate) NoorCoralDark else NoorTealDark,
                    modifier = Modifier.testTag("download_pack_${pack.packId}")
                )
            } else {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete pack", tint = NoorRose)
                }
            }
        }
    }
}

@Composable
private fun ParentNotificationsPanel(
    settings: ParentSettingsEntity,
    language: AppLanguage,
    onUpdate: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit
) {
    var emailInput by remember(settings.parentEmail) { mutableStateOf(settings.parentEmail) }
    var waInput by remember(settings.parentWhatsapp) { mutableStateOf(settings.parentWhatsapp) }
    var showSavedHint by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 24.dp, lipHeight = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = language.pick("بيانات تواصل ولي الأمر فقط", "Parent-Only Contact Info"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
                Text(
                    text = language.pick(
                        "تُرسل التنبيهات لولي الأمر فقط ولا يُجمع أي بريد أو هاتف من الطفل.",
                        "Alerts are sent to parents only. No personal data is collected from children."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoorInkMuted
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        showSavedHint = false
                    },
                    label = { Text(language.pick("البريد الإلكتروني لولي الأمر", "Parent Email")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = waInput,
                    onValueChange = {
                        waInput = it
                        showSavedHint = false
                    },
                    label = { Text(language.pick("رقم الواتساب (WhatsApp Business)", "Parent WhatsApp Number")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                ChunkyButton(
                    text = language.pick("حفظ التفضيلات", "Save Contact Preferences"),
                    onClick = {
                        onUpdate { it.copy(parentEmail = emailInput.trim(), parentWhatsapp = waInput.trim()) }
                        showSavedHint = true
                    },
                    containerColor = NoorLavender,
                    lipColor = NoorLavenderDark,
                    modifier = Modifier.fillMaxWidth()
                )
                AnimatedVisibility(visible = showSavedHint) {
                    Text(
                        text = language.pick("تم حفظ التفضيلات بنجاح ✅", "Contact preferences saved ✅"),
                        style = MaterialTheme.typography.labelLarge,
                        color = NoorMeadowDark
                    )
                }
            }
        }

        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 24.dp, lipHeight = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = language.pick("قنوات الإشعارات", "Notification Channels"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
                ToggleRow(
                    title = language.pick("موافقة ولي الأمر على الإشعارات", "Parental Consent for Alerts"),
                    checked = settings.notificationsConsent,
                    onCheckedChange = { v -> onUpdate { it.copy(notificationsConsent = v) } }
                )
                HorizontalDivider(color = NoorOutline)
                ToggleRow(
                    title = language.pick("إشعارات التطبيق (Push / FCM)", "App Push Notifications (FCM)"),
                    checked = settings.pushEnabled && settings.notificationsConsent,
                    enabled = settings.notificationsConsent,
                    onCheckedChange = { v -> onUpdate { it.copy(pushEnabled = v) } }
                )
                ToggleRow(
                    title = language.pick("رسائل البريد الإلكتروني", "Email Reports"),
                    checked = settings.emailEnabled && settings.notificationsConsent,
                    enabled = settings.notificationsConsent,
                    onCheckedChange = { v -> onUpdate { it.copy(emailEnabled = v) } }
                )
                ToggleRow(
                    title = language.pick("تنبيهات الواتساب الرسمية", "WhatsApp Business Alerts"),
                    checked = settings.whatsappEnabled && settings.notificationsConsent,
                    enabled = settings.notificationsConsent,
                    onCheckedChange = { v -> onUpdate { it.copy(whatsappEnabled = v) } }
                )
            }
        }

        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 24.dp, lipHeight = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = language.pick("أنواع التنبيهات", "Alert Topics"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NoorInk
                )
                ToggleRow(
                    title = language.pick("تقارير تقدم الطفل", "Child Progress Summaries"),
                    checked = settings.alertProgress,
                    onCheckedChange = { v -> onUpdate { it.copy(alertProgress = v) } }
                )
                ToggleRow(
                    title = language.pick("الإنجازات والمستويات الجديدة", "New Achievements & Levels"),
                    checked = settings.alertAchievements,
                    onCheckedChange = { v -> onUpdate { it.copy(alertAchievements = v) } }
                )
                ToggleRow(
                    title = language.pick("تذكير المهام اليومية", "Daily Mission Reminders"),
                    checked = settings.alertMissions,
                    onCheckedChange = { v -> onUpdate { it.copy(alertMissions = v) } }
                )
                ToggleRow(
                    title = language.pick("تنبيهات الاشتراك", "Subscription Reminders"),
                    checked = settings.alertSubscription,
                    onCheckedChange = { v -> onUpdate { it.copy(alertSubscription = v) } }
                )
                ToggleRow(
                    title = language.pick("ساعات الهدوء الليلية", "Quiet Hours (No Night Alerts)"),
                    checked = settings.quietHoursEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(quietHoursEnabled = v) } }
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) NoorInk else NoorInkMuted,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun PrivacyAssuranceCard(language: AppLanguage) {
    Surface(
        color = NoorSoftMint,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = NoorTealDark, modifier = Modifier.size(28.dp))
            Text(
                text = language.pick(
                    "حماية الأطفال أولاً: لا إعلانات، لا تتبع خارجي، ولا جمع لأي بريد أو هاتف من الطفل.",
                    "Child Privacy First: Zero ads, no third-party tracking, and no personal contact data collected from kids."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = NoorTealDark
            )
        }
    }
}

@Composable
private fun AddChildDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onCreate: (String, Int, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(6) }
    var selectedAvatar by remember { mutableStateOf(CurriculumContent.avatarOptions.first()) }

    Dialog(onDismissRequest = onDismiss) {
        BouncyCard(containerColor = NoorWarmSurface, cornerRadius = 28.dp, lipHeight = 6.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = language.pick("إضافة طفل جديد", "Add New Child"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(language.pick("اسم الطفل الأول فقط", "Child's first name only")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val previewTier = remember(age) { com.example.data.AgeTier.forAge(age) }
                Text(
                    text = language.pick("العمر: $age سنوات", "Age: $age years"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.Bold
                )
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items((3..10).toList()) { value ->
                        Surface(
                            onClick = { age = value },
                            shape = CircleShape,
                            color = if (age == value) previewTier.accent else NoorSoftPeach,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_child_age_$value")
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = value.toString(),
                                    color = if (age == value) Color.White else NoorInk,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
                Surface(
                    color = previewTier.accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = language.pick(previewTier.titleAr, previewTier.titleEn),
                            style = MaterialTheme.typography.labelLarge,
                            color = previewTier.accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(previewTier.descAr, previewTier.descEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = NoorInk
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurriculumContent.avatarOptions.forEach { option ->
                        val isPicked = option == selectedAvatar
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .border(
                                    width = if (isPicked) 3.dp else 0.dp,
                                    color = if (isPicked) NoorInk else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAvatar = option },
                            contentAlignment = Alignment.Center
                        ) {
                            ChildAvatarArt(
                                avatarId = option.first,
                                colorHex = option.second,
                                size = 44.dp
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text(language.pick("إلغاء", "Cancel"), color = NoorInkMuted)
                    }
                    ChunkyButton(
                        text = language.pick("إضافة", "Add"),
                        onClick = { onCreate(name, age, selectedAvatar.first, selectedAvatar.second) },
                        enabled = name.isNotBlank(),
                        containerColor = NoorCoral,
                        lipColor = NoorCoralDark,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }
    }
}
