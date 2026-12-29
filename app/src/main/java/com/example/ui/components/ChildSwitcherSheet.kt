package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChildProfileEntity
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildSwitcherSheet(
    children: List<ChildProfileEntity>,
    activeChildId: Int?,
    language: AppLanguage,
    onSelect: (Int) -> Unit,
    onOpenParentDashboard: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NoorCreamBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = language.pick("من سيتعلم اليوم؟ 🌟", "Who's learning today? 🌟"),
                style = MaterialTheme.typography.headlineMedium,
                color = NoorInk
            )
            children.forEach { child ->
                val isSelected = child.id == activeChildId
                BouncyCard(
                    containerColor = if (isSelected) NoorSoftPeach else NoorWarmSurface,
                    lipColor = if (isSelected) NoorCoral.copy(alpha = 0.5f) else NoorOutline,
                    cornerRadius = 22.dp,
                    lipHeight = 4.dp,
                    onClick = {
                        onSelect(child.id)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) NoorCoral else Color.Transparent,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
                        )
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
                                .clip(CircleShape)
                                .background(Color(child.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = child.avatarEmoji, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = child.name, style = MaterialTheme.typography.titleLarge, color = NoorInk)
                            Text(
                                text = language.pick(
                                    "${child.age} سنوات • ⭐ ${child.stars} نجمة",
                                    "Age ${child.age} • ⭐ ${child.stars} stars"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoorInkMuted
                            )
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NoorCoral)
                        }
                    }
                }
            }
            ChunkyButton(
                text = language.pick("إدارة الأطفال من بوابة ولي الأمر 🔒", "Manage kids in Parent Gate 🔒"),
                onClick = {
                    onDismiss()
                    onOpenParentDashboard()
                },
                containerColor = NoorLavender,
                lipColor = NoorLavenderDark,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
