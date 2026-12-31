package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.SubjectId
import com.example.model.pick
import com.example.ui.theme.*

/**
 * Prominent 3-card quick-access strip for the core early-childhood modules:
 * 1) Quran Teacher (Sheikh Al-Husary default + Al-Minshawi toggle, 13 Surahs)
 * 2) Numbers & Counting (1–20 across 3 progressive levels)
 * 3) Arabic Alphabet (all 28 letters with Harakat, photos & games)
 */
@Composable
fun QuickLearningCardsRow(
    language: AppLanguage,
    onOpenQuran: () -> Unit,
    onOpenSubject: (SubjectId) -> Unit,
    tagPrefix: String = "quick",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = language.pick("أركان التعلّم السريع", "Quick Learning Corners"),
            style = MaterialTheme.typography.titleMedium,
            color = NoorInk,
            fontWeight = FontWeight.ExtraBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickAccessCard(
                title = language.pick("معلّم القرآن", "Quran Teacher"),
                subtitle = language.pick("الحصري • ١٣ سورة", "Al-Husary • 13"),
                icon = Icons.Rounded.MenuBook,
                accent = NoorTeal,
                accentDark = NoorTealDark,
                softBg = NoorSoftMint,
                testTag = "${tagPrefix}_card_quran",
                onClick = onOpenQuran,
                modifier = Modifier.weight(1f)
            )
            QuickAccessCard(
                title = language.pick("الأرقام والعدّ", "Numbers 1–20"),
                subtitle = language.pick("١ إلى ٢٠ • ٣ مستويات", "3 fun levels"),
                icon = Icons.Rounded.Pin,
                accent = NoorOcean,
                accentDark = NoorOceanDark,
                softBg = NoorSoftSky,
                testTag = "${tagPrefix}_card_numbers",
                onClick = { onOpenSubject(SubjectId.MATH) },
                modifier = Modifier.weight(1f)
            )
            QuickAccessCard(
                title = language.pick("الحروف العربية", "Arabic Letters"),
                subtitle = language.pick("٢٨ حرفاً وألعاباً", "28 letters"),
                icon = Icons.Rounded.Abc,
                accent = NoorCoral,
                accentDark = NoorCoralDark,
                softBg = NoorSoftPeach,
                testTag = "${tagPrefix}_card_letters",
                onClick = { onOpenSubject(SubjectId.LETTERS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickAccessCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    accentDark: Color,
    softBg: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BouncyCard(
        containerColor = softBg,
        lipColor = accent.copy(alpha = 0.5f),
        cornerRadius = 22.dp,
        lipHeight = 5.dp,
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 122.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = NoorInk,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                maxLines = 2
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentDark,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
