package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

/**
 * Semantic spec for rendering unmistakably accurate, cheerful cartoon illustrations
 * for abstract values, Islamic terms, prophet story props, and science concepts
 * so NO word ever displays an unrelated animal or fruit photo.
 */
data class ConceptArtSpec(
    val bgTop: Color,
    val bgBottom: Color,
    val badgeColor: Color,
    val icon: ImageVector,
    val accentDot: Color = Color.White.copy(alpha = 0.28f),
    val customDrawKey: String? = null
)

object ConceptArtLibrary {

    private val map: Map<String, ConceptArtSpec> = mapOf(
        // Prophet Props & Stories
        "pen" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFB45309), Icons.Rounded.Edit, customDrawKey = "pen"),
        "shirt" to ConceptArtSpec(Color(0xFFDBEAFE), Color(0xFF93C5FD), Color(0xFF1D4ED8), Icons.Rounded.Checkroom, customDrawKey = "shirt"),
        "basket" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFF92400E), Icons.Rounded.ShoppingBasket),
        "ant" to ConceptArtSpec(Color(0xFFFEE2E2), Color(0xFFFCA5A5), Color(0xFF991B1B), Icons.Rounded.BugReport),
        "hoopoe" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFFEA580C), Icons.Rounded.FlutterDash),
        "tasbih" to ConceptArtSpec(Color(0xFFD1FAE5), Color(0xFF6EE7B7), Color(0xFF047857), Icons.Rounded.RadioButtonChecked, customDrawKey = "tasbih"),
        "sacrifice" to ConceptArtSpec(Color(0xFFECFDF5), Color(0xFFA7F3D0), Color(0xFF059669), Icons.Rounded.VolunteerActivism),
        "fair_rule" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFA16207), Icons.Rounded.Balance),
        "she_camel" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFED7AA), Color(0xFFC2410C), Icons.Rounded.Pets),
        "flock" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF0284C7), Icons.Rounded.Air),

        // Core Moral & Islamic Values
        "honesty" to ConceptArtSpec(Color(0xFFECFDF5), Color(0xFF6EE7B7), Color(0xFF047857), Icons.Rounded.VerifiedUser),
        "trustworthiness" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF0369A1), Icons.Rounded.Shield),
        "mercy" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFFF9A8D4), Color(0xFFBE185D), Icons.Rounded.Favorite),
        "patience" to ConceptArtSpec(Color(0xFFEDE9FE), Color(0xFFC4B5FD), Color(0xFF6D28D9), Icons.Rounded.HourglassBottom),
        "modesty" to ConceptArtSpec(Color(0xFFFDF2F8), Color(0xFFFBCFE8), Color(0xFFDB2777), Icons.Rounded.Spa),
        "courage" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFFC2410C), Icons.Rounded.LocalFireDepartment),
        "teamwork" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF86EFAC), Color(0xFF15803D), Icons.Rounded.Groups),
        "gentleness" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFFF5D0FE), Color(0xFF9333EA), Icons.Rounded.AutoAwesome),
        "blessing" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFDE68A), Color(0xFFB45309), Icons.Rounded.CardGiftcard),
        "generosity" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFCA5A5), Color(0xFFE11D48), Icons.Rounded.Redeem),
        "wonder" to ConceptArtSpec(Color(0xFFE0E7FF), Color(0xFFA5B4FC), Color(0xFF4338CA), Icons.Rounded.AutoAwesome),
        "greeting" to ConceptArtSpec(Color(0xFFCCFBF1), Color(0xFF5EEAD4), Color(0xFF0F766E), Icons.Rounded.WavingHand),
        "wisdom" to ConceptArtSpec(Color(0xFFE0E7FF), Color(0xFFC7D2FE), Color(0xFF4F46E5), Icons.Rounded.Lightbulb),
        "calmness" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF0284C7), Icons.Rounded.SelfImprovement),
        "barakah" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFDE047), Color(0xFFA16207), Icons.Rounded.Stars),
        "perseverance" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF4ADE80), Color(0xFF166534), Icons.Rounded.TrendingUp),
        "strength" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFB923C), Color(0xFF9A3412), Icons.Rounded.FitnessCenter),
        "cleanliness" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF0284C7), Icons.Rounded.CleanHands),
        "order" to ConceptArtSpec(Color(0xFFEDE9FE), Color(0xFFA78BFA), Color(0xFF5B21B6), Icons.Rounded.Checklist),
        "cleverness" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFF854D0E), Icons.Rounded.Psychology),
        "serenity" to ConceptArtSpec(Color(0xFFCCFBF1), Color(0xFF99F6E4), Color(0xFF0D9488), Icons.Rounded.NightsStay),
        "loyalty" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFFFDA4AF), Color(0xFFBE123C), Icons.Rounded.Handshake),
        "gratitude" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF86EFAC), Color(0xFF047857), Icons.Rounded.FavoriteBorder),
        "energy" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFCA8A04), Icons.Rounded.Bolt),
        "health" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF6EE7B7), Color(0xFF059669), Icons.Rounded.HealthAndSafety),
        "caring" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFFFBCFE8), Color(0xFFBE185D), Icons.Rounded.Diversity1),
        "hospitality" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFFC2410C), Icons.Rounded.EmojiFoodBeverage),
        "smile" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFD97706), Icons.Rounded.SentimentVerySatisfied, customDrawKey = "smile"),
        "journey" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF93C5FD), Color(0xFF1D4ED8), Icons.Rounded.Route),
        "kindness" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFFF9A8D4), Color(0xFFDB2777), Icons.Rounded.VolunteerActivism),
        "breakfast" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFED7AA), Color(0xFFEA580C), Icons.Rounded.BakeryDining),
        "balance" to ConceptArtSpec(Color(0xFFE0E7FF), Color(0xFFA5B4FC), Color(0xFF3730A3), Icons.Rounded.Balance),
        "early_rising" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFDBA74), Color(0xFFEA580C), Icons.Rounded.WbTwilight),
        "punctuality" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF93C5FD), Color(0xFF1E40AF), Icons.Rounded.Alarm),
        "pathway" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF86EFAC), Color(0xFF166534), Icons.Rounded.AltRoute),
        "team" to ConceptArtSpec(Color(0xFFDBEAFE), Color(0xFF93C5FD), Color(0xFF1D4ED8), Icons.Rounded.Groups3),
        "lantern" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFBBF24), Color(0xFF92400E), Icons.Rounded.Highlight),

        // Science, Universe & Learning Concepts
        "compass" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF0369A1), Icons.Rounded.Explore, customDrawKey = "compass"),
        "gravity" to ConceptArtSpec(Color(0xFFFEE2E2), Color(0xFFFECACA), Color(0xFFB91C1C), Icons.Rounded.ArrowDownward),
        "senses" to ConceptArtSpec(Color(0xFFEDE9FE), Color(0xFFC4B5FD), Color(0xFF6D28D9), Icons.Rounded.Visibility),
        "season" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFF86EFAC), Color(0xFF0F766E), Icons.Rounded.Thermostat),
        "migration" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF0284C7), Icons.Rounded.FlightTakeoff),
        "glacier" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF0369A1), Icons.Rounded.AcUnit),
        "wings" to ConceptArtSpec(Color(0xFFE0E7FF), Color(0xFFC7D2FE), Color(0xFF4338CA), Icons.Rounded.Air),
        "shell" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF6EE7B7), Color(0xFF047857), Icons.Rounded.Shield),
        "wool" to ConceptArtSpec(Color(0xFFF1F5F9), Color(0xFFCBD5E1), Color(0xFF475569), Icons.Rounded.Cloud),
        "fur_coat" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFF9A3412), Icons.Rounded.Checkroom),
        "fitness" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF4ADE80), Color(0xFF15803D), Icons.Rounded.DirectionsRun),
        "agility" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFCA8A04), Icons.Rounded.Speed),
        "protection" to ConceptArtSpec(Color(0xFFDBEAFE), Color(0xFF93C5FD), Color(0xFF1E40AF), Icons.Rounded.VerifiedUser),
        "waterproof" to ConceptArtSpec(Color(0xFFCCFBF1), Color(0xFF5EEAD4), Color(0xFF0F766E), Icons.Rounded.WaterDrop),
        "summit" to ConceptArtSpec(Color(0xFFE0E7FF), Color(0xFFA5B4FC), Color(0xFF312E81), Icons.Rounded.Terrain),
        "spectrum" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFF93C5FD), Color(0xFF7C3AED), Icons.Rounded.Looks, customDrawKey = "rainbow"),
        "memory" to ConceptArtSpec(Color(0xFFEDE9FE), Color(0xFFC4B5FD), Color(0xFF6D28D9), Icons.Rounded.Psychology),
        "adaptation" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF6EE7B7), Color(0xFF047857), Icons.Rounded.AutoFixHigh),
        "intelligence" to ConceptArtSpec(Color(0xFFE0E7FF), Color(0xFFA5B4FC), Color(0xFF4338CA), Icons.Rounded.TipsAndUpdates),
        "diligence" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFFB45309), Icons.Rounded.WorkspacePremium),
        "vitamins" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFFEA580C), Icons.Rounded.Medication),
        "nutrients" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF86EFAC), Color(0xFF15803D), Icons.Rounded.Eco),
        "cluster" to ConceptArtSpec(Color(0xFFEDE9FE), Color(0xFFD8B4FE), Color(0xFF7E22CE), Icons.Rounded.Grain),
        "citrus" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFFA16207), Icons.Rounded.LocalBar),
        "experiment" to ConceptArtSpec(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF0284C7), Icons.Rounded.Science),
        "velocity" to ConceptArtSpec(Color(0xFFFEE2E2), Color(0xFFFCA5A5), Color(0xFFDC2626), Icons.Rounded.RocketLaunch),
        "sunlight" to ConceptArtSpec(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFD97706), Icons.Rounded.WbSunny),
        "sunrise" to ConceptArtSpec(Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFFEA580C), Icons.Rounded.WbTwilight),
        "energy_boost" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFFD97706), Icons.Rounded.ElectricBolt),
        "recycling" to ConceptArtSpec(Color(0xFFDCFCE7), Color(0xFF4ADE80), Color(0xFF15803D), Icons.Rounded.Recycling),
        "creativity" to ConceptArtSpec(Color(0xFFFCE7F3), Color(0xFFC4B5FD), Color(0xFF7C3AED), Icons.Rounded.Palette),
        "leadership" to ConceptArtSpec(Color(0xFFFEF3C7), Color(0xFFFBBF24), Color(0xFFB45309), Icons.Rounded.Flag)
    )

    fun specOrNull(key: String): ConceptArtSpec? = map[key.trim().lowercase()]

    fun allConceptKeys(): Set<String> = map.keys
}

@Composable
fun ConceptCartoonArt(
    spec: ConceptArtSpec,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom))
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft joyful background bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(spec.accentDot, radius = w * 0.28f, center = Offset(w * 0.16f, h * 0.18f))
            drawCircle(spec.accentDot, radius = w * 0.20f, center = Offset(w * 0.86f, h * 0.82f))
            drawSparkleStar(Offset(w * 0.82f, h * 0.20f), w * 0.06f, Color.White.copy(alpha = 0.72f))
            drawSparkleStar(Offset(w * 0.18f, h * 0.78f), w * 0.05f, Color.White.copy(alpha = 0.65f))

            when (spec.customDrawKey) {
                "rainbow" -> {
                    val colors = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFF8B5CF6))
                    colors.forEachIndexed { idx, c ->
                        val inset = idx * (w * 0.055f)
                        drawArc(
                            color = c,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(w * 0.12f + inset, h * 0.28f + inset),
                            size = Size((w * 0.76f) - inset * 2f, (h * 0.90f) - inset * 2f),
                            style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
                        )
                    }
                }
                "tasbih" -> {
                    val cx = w / 2f
                    val cy = h / 2f
                    val ringR = w.coerceAtMost(h) * 0.29f
                    for (i in 0 until 12) {
                        val angle = (i * 30.0) * Math.PI / 180.0
                        val bx = cx + (ringR * kotlin.math.cos(angle)).toFloat()
                        val by = cy + (ringR * kotlin.math.sin(angle)).toFloat()
                        drawCircle(Color(0xFF047857), radius = w * 0.048f, center = Offset(bx, by))
                        drawCircle(Color.White.copy(alpha = 0.45f), radius = w * 0.018f, center = Offset(bx - w * 0.015f, by - w * 0.015f))
                    }
                    drawLine(Color(0xFF047857), Offset(cx, cy + ringR), Offset(cx, cy + ringR * 1.48f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
                }
                "smile" -> {
                    val cx = w / 2f
                    val cy = h / 2f
                    val r = w.coerceAtMost(h) * 0.30f
                    drawCircle(Color(0xFFFDE047), radius = r, center = Offset(cx, cy))
                    drawCircle(Color(0xFFF59E0B), radius = r, center = Offset(cx, cy), style = Stroke(width = r * 0.09f))
                    drawCircle(NoorInk, radius = r * 0.11f, center = Offset(cx - r * 0.32f, cy - r * 0.16f))
                    drawCircle(NoorInk, radius = r * 0.11f, center = Offset(cx + r * 0.32f, cy - r * 0.16f))
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.45f), radius = r * 0.15f, center = Offset(cx - r * 0.52f, cy + r * 0.08f))
                    drawCircle(Color(0xFFFB7185).copy(alpha = 0.45f), radius = r * 0.15f, center = Offset(cx + r * 0.52f, cy + r * 0.08f))
                    val smilePath = Path().apply {
                        moveTo(cx - r * 0.42f, cy + r * 0.16f)
                        quadraticTo(cx, cy + r * 0.62f, cx + r * 0.42f, cy + r * 0.16f)
                    }
                    drawPath(smilePath, color = NoorInk, style = Stroke(width = r * 0.10f, cap = StrokeCap.Round))
                }
                "compass" -> {
                    val cx = w / 2f
                    val cy = h / 2f
                    val r = w.coerceAtMost(h) * 0.30f
                    drawCircle(Color.White, radius = r, center = Offset(cx, cy))
                    drawCircle(spec.badgeColor, radius = r, center = Offset(cx, cy), style = Stroke(width = r * 0.12f))
                    val north = Path().apply {
                        moveTo(cx, cy - r * 0.72f); lineTo(cx + r * 0.18f, cy); lineTo(cx - r * 0.18f, cy); close()
                    }
                    val south = Path().apply {
                        moveTo(cx, cy + r * 0.72f); lineTo(cx + r * 0.18f, cy); lineTo(cx - r * 0.18f, cy); close()
                    }
                    drawPath(north, Color(0xFFEF4444))
                    drawPath(south, Color(0xFF334155))
                    drawCircle(NoorGold, radius = r * 0.10f, center = Offset(cx, cy))
                }
                "shirt" -> {
                    val cx = w / 2f
                    val cy = h / 2f
                    val s = w.coerceAtMost(h) * 0.30f
                    val body = Path().apply {
                        moveTo(cx - s * 0.45f, cy - s * 0.80f)
                        lineTo(cx - s * 1.15f, cy - s * 0.32f)
                        lineTo(cx - s * 0.82f, cy + s * 0.12f)
                        lineTo(cx - s * 0.56f, cy - s * 0.08f)
                        lineTo(cx - s * 0.56f, cy + s * 0.90f)
                        lineTo(cx + s * 0.56f, cy + s * 0.90f)
                        lineTo(cx + s * 0.56f, cy - s * 0.08f)
                        lineTo(cx + s * 0.82f, cy + s * 0.12f)
                        lineTo(cx + s * 1.15f, cy - s * 0.32f)
                        lineTo(cx + s * 0.45f, cy - s * 0.80f)
                        quadraticTo(cx, cy - s * 0.42f, cx - s * 0.45f, cy - s * 0.80f)
                        close()
                    }
                    drawPath(body, Color(0xFF2563EB))
                    drawPath(body, Color.White, style = Stroke(width = s * 0.08f))
                }
                "pen" -> {
                    val cx = w / 2f
                    val cy = h / 2f
                    val s = w.coerceAtMost(h) * 0.32f
                    drawRoundRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(cx - s * 0.18f, cy - s * 0.85f),
                        size = Size(s * 0.36f, s * 1.25f),
                        cornerRadius = CornerRadius(s * 0.12f)
                    )
                    val tip = Path().apply {
                        moveTo(cx - s * 0.18f, cy + s * 0.38f)
                        lineTo(cx + s * 0.18f, cy + s * 0.38f)
                        lineTo(cx, cy + s * 0.88f)
                        close()
                    }
                    drawPath(tip, Color(0xFF78350F))
                }
            }
        }

        if (spec.customDrawKey == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.54f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(spec.badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.fillMaxSize(0.62f)
                    )
                }
            }
        }
    }
}
