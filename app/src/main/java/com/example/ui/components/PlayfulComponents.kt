package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.ChildProfileEntity
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.CelebrationState
import com.example.ui.theme.*

@Composable
fun PlayfulBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isBedtime = LocalBedtimeMode.current
    val baseColor = if (isBedtime) Color(0xFF121826) else NoorCreamBg
    val glowA = if (isBedtime) Color(0x307C5CFC) else Color(0x55FFD6A5)
    val glowB = if (isBedtime) Color(0x28FBBF24) else Color(0x40A7F3D0)
    val glowC = if (isBedtime) Color(0x2414B8A6) else Color(0x38DDD6FE)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowA, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowB, Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.35f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.9f, size.height * 0.35f),
                    radius = size.width * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowC, Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.85f),
                        radius = size.width * 0.6f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.85f),
                    radius = size.width * 0.6f
                )
            },
        content = content
    )
}

@Composable
fun BouncyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = NoorWarmSurface,
    lipColor: Color = Color(0xFFE7D7C5),
    cornerRadius: Dp = 24.dp,
    lipHeight: Dp = 5.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bouncy_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(lipColor)
            .padding(bottom = lipHeight)
            .clip(shape)
            .background(containerColor)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = NoorCoral.copy(alpha = 0.2f)),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        content = content
    )
}

@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = NoorCoral,
    lipColor: Color = NoorCoralDark,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val bg = if (enabled) containerColor else Color(0xFFD1D5DB)
    val lip = if (enabled) lipColor else Color(0xFF9CA3AF)
    BouncyCard(
        modifier = modifier.heightIn(min = 52.dp),
        containerColor = bg,
        lipColor = lip,
        cornerRadius = 20.dp,
        lipHeight = 4.dp,
        onClick = if (enabled) onClick else null
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TopKidHeader(
    activeChild: ChildProfileEntity?,
    language: AppLanguage,
    soundEnabled: Boolean,
    onChildClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleSound: () -> Unit,
    onParentGateClick: () -> Unit,
    bedtimeMode: Boolean = false,
    onToggleBedtime: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Active child pill with crisp vector avatar
        Surface(
            onClick = onChildClick,
            shape = CircleShape,
            color = NoorWarmSurface,
            shadowElevation = 2.dp,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .border(1.5.dp, NoorOutline, CircleShape)
                .testTag("switch_child_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChildAvatarArt(
                    avatarId = activeChild?.avatarEmoji ?: "lion",
                    colorHex = activeChild?.avatarColorHex ?: 0xFFFF6B4AL,
                    size = 34.dp
                )
                Column {
                    Text(
                        text = activeChild?.name ?: language.pick("بطل", "Hero"),
                        style = MaterialTheme.typography.labelLarge,
                        color = NoorInk,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = NoorGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${activeChild?.stars ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NoorGoldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = language.pick("تبديل الطفل", "Switch child"),
                    tint = NoorInkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                onClick = onToggleLanguage,
                shape = CircleShape,
                color = NoorSoftMint,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .border(1.dp, NoorTeal.copy(alpha = 0.4f), CircleShape)
                    .testTag("toggle_language_button")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language.isArabic) "EN" else "ع",
                        style = MaterialTheme.typography.labelLarge,
                        color = NoorTealDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (onToggleBedtime != null) {
                IconButton(
                    onClick = onToggleBedtime,
                    modifier = Modifier.testTag("toggle_bedtime_button")
                ) {
                    Icon(
                        imageVector = if (bedtimeMode) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                        contentDescription = language.pick("وضع السكينة قبل النوم", "Bedtime Calm Mode"),
                        tint = if (bedtimeMode) NoorGold else NoorLavender,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("toggle_sound_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = language.pick("الصوت", "Sound"),
                    tint = if (soundEnabled) NoorOcean else NoorInkMuted,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onParentGateClick,
                modifier = Modifier.testTag("parent_gate_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(NoorSoftLavender)
                        .border(1.dp, NoorLavender.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = language.pick("بوابة ولي الأمر", "Parental Gate"),
                        tint = NoorLavender,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CelebrationOverlay(
    state: CelebrationState,
    language: AppLanguage
) {
    AnimatedVisibility(
        visible = state.visible,
        enter = fadeIn() + scaleIn(initialScale = 0.65f, animationSpec = spring(dampingRatio = 0.55f)),
        exit = fadeOut() + scaleOut(targetScale = 0.85f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            ConfettiLayer()
            BouncyCard(
                containerColor = NoorWarmSurface,
                lipColor = NoorGoldDark,
                cornerRadius = 32.dp,
                lipHeight = 8.dp,
                modifier = Modifier
                    .padding(32.dp)
                    .widthIn(max = 320.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NoorMascot(size = 86.dp)
                    Text(
                        text = language.pick(state.messageAr, state.messageEn),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        color = NoorSoftLemon,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGoldDark, modifier = Modifier.size(22.dp))
                            Text(
                                text = "+${state.stars}",
                                style = MaterialTheme.typography.titleLarge,
                                color = NoorGoldDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
