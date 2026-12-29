package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.unit.sp
import com.example.core.QuranPlaybackState
import com.example.data.*
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class IslamicSection(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector,
    val accent: Color
) {
    QURAN("quran", "القرآن المعلم", "Quran", Icons.Rounded.MenuBook, NoorTeal),
    ADHAN("adhan", "الأذان", "Adhan", Icons.Rounded.Campaign, NoorOcean),
    ADHKAR("adhkar", "الأذكار", "Adhkar", Icons.Rounded.AutoAwesome, NoorLavender),
    HADITH("hadith", "الأحاديث", "Hadith", Icons.Rounded.HistoryEdu, NoorCoral)
}

@Composable
fun IslamicHubScreen(
    language: AppLanguage,
    playback: QuranPlaybackState,
    memorizedAyahKeys: Set<String>,
    completedDhikrIds: Set<String>,
    onPlayAyah: (QuranSurah, Int) -> Unit,
    onStopQuran: () -> Unit,
    onSetRepeat: (Int) -> Unit,
    onToggleMemorized: (QuranSurah, QuranAyah, Boolean) -> Unit,
    onToggleDhikr: (String, Boolean) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onReward: (subjectId: String, stars: Int, xp: Int, msgAr: String, msgEn: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(IslamicSection.QURAN) }
    var selectedSurah by remember { mutableStateOf<QuranSurah?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            onStopQuran()
            onStopSpeaking()
        }
    }

    if (selectedSurah != null) {
        SurahHifzView(
            surah = selectedSurah!!,
            language = language,
            playback = playback,
            memorizedKeys = memorizedAyahKeys,
            onPlayAyah = { idx -> onPlayAyah(selectedSurah!!, idx) },
            onStop = onStopQuran,
            onSetRepeat = onSetRepeat,
            onToggleMemorized = { ayah, isMem ->
                onToggleMemorized(selectedSurah!!, ayah, isMem)
                if (!isMem) {
                    onReward(
                        "quran",
                        4,
                        15,
                        "ما شاء الله! حفظت آية جديدة!",
                        "MashaAllah! New verse memorized!"
                    )
                }
            },
            onBack = {
                onStopQuran()
                selectedSurah = null
            }
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0D9488), Color(0xFF0F766E))
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = language.pick("واحة القرآن والإيمان", "Quran & Faith Oasis"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick(
                                "بصوت الشيخ المنشاوي المعلم • الأذان • الأذكار • الأحاديث",
                                "Sheikh Al-Minshawi • Adhan • Adhkar • Sahih Hadith"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // Sub-tab Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IslamicSection.entries.forEach { section ->
                    val selected = activeSection == section
                    Surface(
                        onClick = {
                            onStopQuran()
                            onStopSpeaking()
                            activeSection = section
                        },
                        color = if (selected) section.accent else NoorWarmSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = 1.dp,
                                color = if (selected) section.accent else NoorOutline,
                                shape = CircleShape
                            )
                            .testTag("islamic_tab_${section.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else section.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = language.pick(section.labelAr, section.labelEn),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else NoorInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        when (activeSection) {
            IslamicSection.QURAN -> {
                item {
                    BouncyCard(
                        containerColor = NoorSoftMint,
                        lipColor = NoorTeal.copy(alpha = 0.35f),
                        cornerRadius = 22.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                IconBadge(Icons.Rounded.RecordVoiceOver, NoorTeal, size = 42.dp, iconSize = 22.dp)
                                Column {
                                    Text(
                                        text = language.pick("المصحف المعلم — الشيخ المنشاوي", "Teacher Edition — Al-Minshawi"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NoorInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = language.pick(
                                            "تم حفظ ${memorizedAyahKeys.size} آية حتى الآن",
                                            "${memorizedAyahKeys.size} verses memorized so far"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NoorTealDark
                                    )
                                }
                            }
                            Surface(color = NoorGold, shape = CircleShape) {
                                Text(
                                    text = "${memorizedAyahKeys.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF7C2D12),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                items(IslamicContent.surahs, key = { it.number }) { surah ->
                    val doneCount = surah.ayat.count { memorizedAyahKeys.contains(it.key(surah.number)) }
                    BouncyCard(
                        containerColor = NoorWarmSurface,
                        lipColor = surah.accent.copy(alpha = 0.45f),
                        cornerRadius = 24.dp,
                        lipHeight = 5.dp,
                        onClick = { selectedSurah = surah },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("surah_card_${surah.number}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(surah.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${surah.number}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = language.pick(surah.nameAr, surah.nameEn),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NoorInk,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(surah.subtitleAr, surah.subtitleEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NoorInkMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { doneCount.toFloat() / surah.ayat.size.coerceAtLeast(1) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(CircleShape),
                                    color = surah.accent,
                                    trackColor = NoorOutline.copy(alpha = 0.5f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircleFilled,
                                    contentDescription = language.pick("استمع للسورة", "Open surah"),
                                    tint = surah.accent,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "\u200E$doneCount/${surah.ayat.size}\u200E",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NoorInkMuted
                                )
                            }
                        }
                    }
                }
            }

            IslamicSection.ADHAN -> {
                item {
                    BouncyCard(
                        containerColor = NoorSoftSky,
                        lipColor = NoorOcean.copy(alpha = 0.4f),
                        cornerRadius = 24.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = language.pick("تعلّم كلمات الأذان الجميلة", "Learn the Words of Adhan"),
                                style = MaterialTheme.typography.titleLarge,
                                color = NoorOceanDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.pick(
                                    "اضغط على كل عبارة للاستماع إليها ومعرفة معناها الجميل.",
                                    "Tap any phrase to hear it read aloud and learn its sweet meaning."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted
                            )
                            ChunkyButton(
                                text = language.pick("استمع للأذان كاملاً", "Listen to Full Adhan"),
                                onClick = {
                                    val fullText = IslamicContent.adhanPhrases.joinToString(" ، ") { it.arabicText }
                                    onSpeak(fullText, true)
                                },
                                containerColor = NoorOcean,
                                lipColor = NoorOceanDark,
                                leadingIcon = {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                itemsIndexed(IslamicContent.adhanPhrases, key = { _, p -> p.id }) { idx, phrase ->
                    BouncyCard(
                        containerColor = NoorWarmSurface,
                        lipColor = NoorOcean.copy(alpha = 0.35f),
                        cornerRadius = 22.dp,
                        lipHeight = 4.dp,
                        onClick = { onSpeak(phrase.arabicText, true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Rounded.VolumeUp,
                                containerColor = NoorOcean,
                                size = 44.dp,
                                iconSize = 22.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phrase.arabicText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = NoorInk,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = language.pick(phrase.meaningAr, phrase.meaningEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NoorInkMuted
                                )
                            }
                            Surface(color = NoorSoftSky, shape = CircleShape) {
                                Text(
                                    text = "\u200E×${phrase.repeatCount}\u200E",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NoorOceanDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            IslamicSection.ADHKAR -> {
                items(IslamicContent.dailyAdhkar, key = { it.id }) { dhikr ->
                    val isDone = completedDhikrIds.contains(dhikr.id)
                    BouncyCard(
                        containerColor = if (isDone) NoorSoftMint else NoorWarmSurface,
                        lipColor = if (isDone) NoorMeadow.copy(alpha = 0.45f) else dhikr.accent.copy(alpha = 0.38f),
                        cornerRadius = 24.dp,
                        lipHeight = 4.dp,
                        onClick = { onSpeak(dhikr.arabicText, true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    VectorPictogram(code = dhikr.artCode, size = 38.dp)
                                    Surface(color = dhikr.accent.copy(alpha = 0.14f), shape = CircleShape) {
                                        Text(
                                            text = language.pick(dhikr.occasionAr, dhikr.occasionEn),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = dhikr.accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        onToggleDhikr(dhikr.id, isDone)
                                        if (!isDone) {
                                            onReward(
                                                "adhkar",
                                                3,
                                                10,
                                                "بارك الله فيك! رددت الذكر الجميل",
                                                "Great job! You recited a daily Dhikr!"
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("dhikr_check_${dhikr.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = language.pick("تمت القراءة", "Mark done"),
                                        tint = if (isDone) NoorMeadow else NoorOutline,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = dhikr.arabicText,
                                style = MaterialTheme.typography.headlineMedium,
                                color = NoorInk,
                                lineHeight = 36.sp,
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = language.pick(dhikr.explanationAr, dhikr.explanationEn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = { onSpeak(dhikr.arabicText, true) },
                                    label = { Text(language.pick("استمع", "Listen")) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }
            }

            IslamicSection.HADITH -> {
                item {
                    BouncyCard(
                        containerColor = NoorSoftPeach,
                        lipColor = NoorCoral.copy(alpha = 0.4f),
                        cornerRadius = 22.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconBadge(Icons.Rounded.Verified, NoorCoral, size = 40.dp, iconSize = 22.dp)
                            Text(
                                text = language.pick(
                                    "أحاديث قصيرة صحيحة من البخاري ومسلم بنصها الحرفي مع شرح مبسط.",
                                    "Short authentic Hadiths verbatim from Bukhari & Muslim with kid-friendly meanings."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInk
                            )
                        }
                    }
                }

                items(IslamicContent.sahihHadiths, key = { it.id }) { hadith ->
                    HadithLearningCard(
                        hadith = hadith,
                        language = language,
                        onListen = { onSpeak(hadith.verbatimArabic, true) },
                        onQuizSolved = {
                            onReward(
                                "hadith",
                                6,
                                20,
                                "ما شاء الله! فهمت الحديث الصحيح!",
                                "MashaAllah! You mastered this Hadith!"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahHifzView(
    surah: QuranSurah,
    language: AppLanguage,
    playback: QuranPlaybackState,
    memorizedKeys: Set<String>,
    onPlayAyah: (Int) -> Unit,
    onStop: () -> Unit,
    onSetRepeat: (Int) -> Unit,
    onToggleMemorized: (QuranAyah, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val repeatOptions = listOf(1 to "1×", 3 to "3×", 5 to "5×", 0 to "∞")
    var showMeaning by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("surah_back_button")) {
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
                    Column {
                        Text(
                            text = language.pick(surah.nameAr, surah.nameEn),
                            style = MaterialTheme.typography.headlineMedium,
                            color = NoorInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = language.pick("الشيخ محمد صديق المنشاوي (المعلم)", "Sheikh Al-Minshawi (Teacher)"),
                            style = MaterialTheme.typography.labelMedium,
                            color = surah.accent
                        )
                    }
                }
                if (playback.isPlaying || playback.isLoading) {
                    IconButton(onClick = onStop) {
                        Icon(Icons.Rounded.StopCircle, contentDescription = "Stop", tint = NoorCoral, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        // Repeat loop controls & meaning toggle
        item {
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = surah.accent.copy(alpha = 0.35f),
                cornerRadius = 22.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, tint = surah.accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = language.pick("تكرار الآية للحفظ", "Repeat per Verse"),
                                style = MaterialTheme.typography.labelLarge,
                                color = NoorInk
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeatOptions.forEach { (value, label) ->
                                val selected = playback.repeatTarget == value
                                Surface(
                                    onClick = { onSetRepeat(value) },
                                    color = if (selected) surah.accent else NoorSoftMint,
                                    shape = CircleShape,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "\u200E$label\u200E",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else NoorInk,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChunkyButton(
                            text = language.pick("تشغيل السورة كاملة", "Play Full Surah"),
                            onClick = { onPlayAyah(0) },
                            containerColor = surah.accent,
                            lipColor = surah.accent.copy(alpha = 0.72f),
                            leadingIcon = {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            },
                            modifier = Modifier.testTag("play_full_surah")
                        )
                        FilterChip(
                            selected = showMeaning,
                            onClick = { showMeaning = !showMeaning },
                            label = { Text(language.pick("المعنى", "Meaning")) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }

                    val err = language.pick(playback.errorAr.orEmpty(), playback.errorEn.orEmpty())
                    if (err.isNotBlank()) {
                        Surface(
                            color = Color(0xFFFFE4E6),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = NoorRose, modifier = Modifier.size(18.dp))
                                Text(text = err, style = MaterialTheme.typography.bodySmall, color = Color(0xFF9F1239))
                            }
                        }
                    }
                }
            }
        }

        itemsIndexed(surah.ayat, key = { _, ayah -> ayah.key(surah.number) }) { idx, ayah ->
            val key = ayah.key(surah.number)
            val isActive = playback.activeAyahKey == key
            val isMemorized = memorizedKeys.contains(key)

            BouncyCard(
                containerColor = when {
                    isActive -> surah.accent.copy(alpha = 0.14f)
                    isMemorized -> NoorSoftMint
                    else -> NoorWarmSurface
                },
                lipColor = if (isActive || isMemorized) surah.accent.copy(alpha = 0.55f) else NoorOutline,
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                onClick = { onPlayAyah(idx) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ayah_card_$key")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isActive) surah.accent else surah.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${ayah.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) Color.White else surah.accent,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (isActive && playback.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = surah.accent)
                            } else {
                                IconButton(onClick = { onPlayAyah(idx) }) {
                                    Icon(
                                        imageVector = if (isActive && playback.isPlaying) Icons.Rounded.PauseCircleFilled else Icons.Rounded.PlayCircleFilled,
                                        contentDescription = language.pick("تشغيل الآية", "Play verse"),
                                        tint = surah.accent,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onToggleMemorized(ayah, isMemorized) },
                                modifier = Modifier.testTag("memorize_ayah_$key")
                            ) {
                                Icon(
                                    imageVector = if (isMemorized) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = language.pick("تم الحفظ", "Mark memorized"),
                                    tint = if (isMemorized) NoorMeadow else NoorOutline,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = ayah.arabicText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        lineHeight = 42.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showMeaning) {
                        Text(
                            text = language.pick(ayah.meaningAr, ayah.meaningEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoorInkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithLearningCard(
    hadith: HadithItem,
    language: AppLanguage,
    onListen: () -> Unit,
    onQuizSolved: () -> Unit
) {
    var showQuiz by remember { mutableStateOf(false) }
    var solved by remember { mutableStateOf(false) }
    var wrongIdx by remember { mutableStateOf<Int?>(null) }

    BouncyCard(
        containerColor = if (solved) NoorSoftMint else NoorWarmSurface,
        lipColor = if (solved) NoorMeadow else hadith.accent.copy(alpha = 0.42f),
        cornerRadius = 26.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = hadith.narratorAr,
                style = MaterialTheme.typography.labelLarge,
                color = hadith.accent,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = hadith.accent.copy(alpha = 0.1f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = hadith.verbatimArabic,
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Text(
                text = language.pick(hadith.sourceAr, hadith.sourceEn),
                style = MaterialTheme.typography.labelMedium,
                color = NoorInkMuted
            )
            Text(
                text = language.pick(hadith.explanationAr, hadith.explanationEn),
                style = MaterialTheme.typography.bodyLarge,
                color = NoorInk
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = onListen,
                    label = { Text(language.pick("استمع للحديث", "Listen")) },
                    leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                AssistChip(
                    onClick = { showQuiz = !showQuiz },
                    label = { Text(language.pick(if (solved) "أحسنت" else "اختبر فهمك", if (solved) "Solved" else "Quick Quiz")) },
                    leadingIcon = {
                        Icon(
                            if (solved) Icons.Rounded.CheckCircle else Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = if (solved) NoorMeadow else hadith.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }

            if (showQuiz) {
                val options = if (language.isArabic) hadith.optionsAr else hadith.optionsEn
                Text(
                    text = language.pick(hadith.quizQuestionAr, hadith.quizQuestionEn),
                    style = MaterialTheme.typography.titleMedium,
                    color = NoorInk,
                    fontWeight = FontWeight.Bold
                )
                options.forEachIndexed { idx, opt ->
                    val isRight = idx == hadith.correctIndex
                    val isWrong = wrongIdx == idx
                    Surface(
                        onClick = {
                            if (isRight) {
                                if (!solved) {
                                    solved = true
                                    onQuizSolved()
                                }
                                wrongIdx = null
                            } else {
                                wrongIdx = idx
                            }
                        },
                        color = when {
                            solved && isRight -> NoorMeadow
                            isWrong -> Color(0xFFFFE4E6)
                            else -> Color(0xFFF6EFE7)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (solved && isRight) Color.White else NoorInk,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
