package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ColoringTemplate
import com.example.data.MujtahidContent
import com.example.model.AppLanguage
import com.example.model.pick
import com.example.ui.theme.*

private data class PaintStroke(
    val color: Color,
    val width: Float,
    val points: List<Offset>
)

@Composable
fun ColoringStudioView(
    language: AppLanguage,
    initialTemplateIndex: Int = 0,
    showTemplatePicker: Boolean = true,
    embeddedMode: Boolean = false,
    onPaintProgress: (strokeCount: Int) -> Unit = {},
    onColorStatsChanged: (strokeCount: Int, uniqueColors: Int) -> Unit = { _, _ -> },
    onFinishPainting: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    if (!embeddedMode) {
        BackHandler { onBack() }
    }

    val templates = MujtahidContent.coloringTemplates
    var selectedIdx by remember { mutableIntStateOf(initialTemplateIndex.coerceIn(0, templates.lastIndex)) }
    val activeTemplate: ColoringTemplate = templates[selectedIdx]

    val crayons = listOf(
        NoorCoral,
        NoorGold,
        NoorMeadow,
        NoorTeal,
        NoorOcean,
        NoorLavender,
        NoorRose,
        Color(0xFFF97316)
    )
    var activeColor by remember { mutableStateOf(crayons.first()) }
    var strokes by remember(selectedIdx) { mutableStateOf(listOf<PaintStroke>()) }
    var currentPoints by remember(selectedIdx) { mutableStateOf(listOf<Offset>()) }

    LaunchedEffect(strokes.size) {
        val uniqueColors = strokes.map { it.color }.distinct().size
        onPaintProgress(strokes.size)
        onColorStatsChanged(strokes.size, uniqueColors)
    }

    Column(
        modifier = Modifier
            .then(if (embeddedMode) Modifier.fillMaxWidth() else Modifier.fillMaxSize().padding(horizontal = 16.dp))
            .widthIn(max = 700.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!embeddedMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("coloring_back_button")) {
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
                    Text(
                        text = language.pick("ركن التلوين", "Coloring Studio"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NoorInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Row {
                    IconButton(
                        onClick = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) },
                        modifier = Modifier.testTag("coloring_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = language.pick("تراجع", "Undo"), tint = NoorOcean)
                    }
                    IconButton(
                        onClick = { strokes = emptyList(); currentPoints = emptyList() },
                        modifier = Modifier.testTag("coloring_clear_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = language.pick("مسح", "Clear"), tint = NoorRose)
                    }
                }
            }
        }

        if (showTemplatePicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                templates.forEachIndexed { idx, tpl ->
                    val selected = idx == selectedIdx
                    FilterChip(
                        selected = selected,
                        onClick = { selectedIdx = idx },
                        label = { Text(language.pick(tpl.titleAr, tpl.titleEn)) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        // Giant finger-painting canvas with crisp bold outline guide
        BouncyCard(
            containerColor = Color.White,
            lipColor = activeTemplate.accent.copy(alpha = 0.45f),
            cornerRadius = 28.dp,
            lipHeight = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (embeddedMode) 1.15f else 1f)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeColor, selectedIdx) {
                        detectTapGestures { pos ->
                            strokes = strokes + PaintStroke(activeColor, 48f, listOf(pos, pos))
                        }
                    }
                    .pointerInput(activeColor, selectedIdx) {
                        detectDragGestures(
                            onDragStart = { start -> currentPoints = listOf(start) },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes = strokes + PaintStroke(activeColor, 42f, currentPoints)
                                    currentPoints = emptyList()
                                }
                            },
                            onDragCancel = { currentPoints = emptyList() }
                        )
                    }
            ) {
                // Soft cream background
                drawRect(Color(0xFFFFFDF9))

                // Painted finger strokes underneath outline
                strokes.forEach { s -> drawPaintStroke(s) }
                if (currentPoints.isNotEmpty()) {
                    drawPaintStroke(PaintStroke(activeColor, 42f, currentPoints))
                }

                // Bold kid-friendly dark outline template on top
                drawTemplateOutline(activeTemplate.id, size.width, size.height)
            }
        }

        // Big Chunky Crayon Palette (48dp+ easy toddler taps!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            crayons.forEach { color ->
                val selected = color == activeColor
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(if (selected) 54.dp else 46.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 4.dp else 2.dp,
                            color = if (selected) NoorInk else Color.White,
                            shape = CircleShape
                        )
                        .clickable { activeColor = color }
                )
            }
        }

        if (!embeddedMode && strokes.size >= 3) {
            ChunkyButton(
                text = language.pick("خلصت لوحتي الجميلة!", "Finish My Painting!"),
                onClick = onFinishPainting,
                containerColor = NoorMeadow,
                lipColor = NoorMeadowDark,
                leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, tint = NoorGold) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun DrawScope.drawPaintStroke(stroke: PaintStroke) {
    if (stroke.points.size == 1) {
        drawCircle(stroke.color.copy(alpha = 0.85f), stroke.width * 0.55f, stroke.points.first())
        return
    }
    val path = Path().apply {
        val first = stroke.points.first()
        moveTo(first.x, first.y)
        stroke.points.drop(1).forEach { p -> lineTo(p.x, p.y) }
    }
    drawPath(
        path = path,
        color = stroke.color.copy(alpha = 0.78f),
        style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawTemplateOutline(id: String, w: Float, h: Float) {
    val line = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val ink = NoorInk.copy(alpha = 0.82f)
    val cx = w / 2f
    val cy = h / 2f
    val r = w.coerceAtMost(h) * 0.30f

    when (id) {
        "col_mosque" -> {
            drawArc(ink, 180f, 180f, false, Offset(cx - r * 0.85f, cy - r * 0.9f), Size(r * 1.7f, r * 1.5f), style = line)
            drawRoundRect(ink, Offset(cx - r * 1.15f, cy - r * 0.1f), Size(r * 2.3f, r * 1.2f), CornerRadius(18f), style = line)
            drawArc(ink, 180f, 180f, false, Offset(cx - r * 0.35f, cy + r * 0.25f), Size(r * 0.7f, r * 0.85f), style = line)
            drawLine(ink, Offset(cx, cy - r * 1.25f), Offset(cx, cy - r * 0.90f), strokeWidth = 9f, cap = StrokeCap.Round)
            drawCircle(ink, r * 0.16f, Offset(cx, cy - r * 1.38f), style = line)
        }
        "col_flower" -> {
            repeat(6) { i ->
                rotate(i * 60f, Offset(cx, cy - r * 0.1f)) {
                    drawCircle(ink, r * 0.44f, Offset(cx, cy - r * 0.72f), style = line)
                }
            }
            drawCircle(ink, r * 0.42f, Offset(cx, cy - r * 0.1f), style = line)
            drawLine(ink, Offset(cx, cy + r * 0.85f), Offset(cx, cy + r * 1.38f), strokeWidth = 10f, cap = StrokeCap.Round)
        }
        "col_fish" -> {
            drawOval(ink, Offset(cx - r * 1.05f, cy - r * 0.65f), Size(r * 1.7f, r * 1.3f), style = line)
            val tail = Path().apply {
                moveTo(cx + r * 0.65f, cy)
                lineTo(cx + r * 1.28f, cy - r * 0.56f)
                lineTo(cx + r * 1.28f, cy + r * 0.56f)
                close()
            }
            drawPath(tail, ink, style = line)
            drawCircle(ink, r * 0.14f, Offset(cx - r * 0.52f, cy - r * 0.15f), style = line)
        }
        "col_moon" -> {
            drawCircle(ink, r * 0.95f, Offset(cx - r * 0.08f, cy), style = line)
            drawRoundedStar(Offset(cx + r * 0.52f, cy - r * 0.45f), r * 0.34f, r * 0.16f, ink)
            drawRoundedStar(Offset(cx - r * 0.55f, cy + r * 0.68f), r * 0.24f, r * 0.12f, ink)
        }
        "col_butterfly" -> {
            drawCircle(ink, r * 0.58f, Offset(cx - r * 0.55f, cy - r * 0.25f), style = line)
            drawCircle(ink, r * 0.58f, Offset(cx + r * 0.55f, cy - r * 0.25f), style = line)
            drawCircle(ink, r * 0.44f, Offset(cx - r * 0.46f, cy + r * 0.45f), style = line)
            drawCircle(ink, r * 0.44f, Offset(cx + r * 0.46f, cy + r * 0.45f), style = line)
            drawRoundRect(ink, Offset(cx - r * 0.16f, cy - r * 0.62f), Size(r * 0.32f, r * 1.35f), CornerRadius(r * 0.16f), style = line)
        }
        else -> {
            // Rocket
            drawOval(ink, Offset(cx - r * 0.52f, cy - r * 0.98f), Size(r * 1.04f, r * 1.85f), style = line)
            drawCircle(ink, r * 0.24f, Offset(cx, cy - r * 0.26f), style = line)
            val finL = Path().apply { moveTo(cx - r * 0.50f, cy + r * 0.25f); lineTo(cx - r * 0.95f, cy + r * 0.85f); lineTo(cx - r * 0.36f, cy + r * 0.68f); close() }
            val finR = Path().apply { moveTo(cx + r * 0.50f, cy + r * 0.25f); lineTo(cx + r * 0.95f, cy + r * 0.85f); lineTo(cx + r * 0.36f, cy + r * 0.68f); close() }
            drawPath(finL, ink, style = line)
            drawPath(finR, ink, style = line)
        }
    }
}
