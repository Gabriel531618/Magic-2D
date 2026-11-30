package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.game.GameCatalog
import com.example.game.ParticleKind
import com.example.game.WizardCharacterDef
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

fun DrawScope.drawStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int, color: Color) {
    val path = Path()
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = (PI * i / points - PI / 2.0).toFloat()
        val x = cx + cos(a) * r
        val y = cy + sin(a) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

fun DrawScope.drawThematicParticle(
    x: Float,
    y: Float,
    size: Float,
    color: Color,
    kind: ParticleKind,
    alpha: Float,
    tSec: Float
) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.01f) return
    val c = color.copy(alpha = a)
    val glow = color.copy(alpha = a * 0.35f)
    drawCircle(glow, radius = size * 1.9f, center = Offset(x, y))

    when (kind) {
        ParticleKind.STARLIGHT, ParticleKind.SPARKLE -> {
            drawStarPath(x, y, size * 1.35f, size * 0.55f, 4, c)
        }
        ParticleKind.LEAF -> {
            rotate(degrees = (tSec * 180f + x * 2f) % 360f, pivot = Offset(x, y)) {
                drawOval(
                    color = c,
                    topLeft = Offset(x - size * 1.3f, y - size * 0.65f),
                    size = Size(size * 2.6f, size * 1.3f)
                )
            }
        }
        ParticleKind.FROST -> {
            rotate(degrees = (tSec * 140f + y * 2f) % 360f, pivot = Offset(x, y)) {
                val p = Path().apply {
                    moveTo(x, y - size * 1.3f)
                    lineTo(x + size * 0.85f, y)
                    lineTo(x, y + size * 1.3f)
                    lineTo(x - size * 0.85f, y)
                    close()
                }
                drawPath(p, color = c)
            }
        }
        ParticleKind.VOID -> {
            drawCircle(c, radius = max(2f, size * (1.4f - a * 0.6f)), center = Offset(x, y), style = Stroke(width = 2f))
            drawCircle(c, radius = max(1f, size * 0.45f * a), center = Offset(x, y))
        }
        ParticleKind.SOLAR -> {
            drawStarPath(x, y, size * 1.5f, size * 0.45f, 6, c)
        }
        ParticleKind.EMBER, ParticleKind.ELECTRIC -> {
            drawCircle(c, radius = max(1.5f, size * a), center = Offset(x, y))
        }
    }
}

private fun DrawScope.drawStaffShaft(
    shaftColor: Color,
    highlightColor: Color,
    collarColor: Color,
    gripColor: Color,
    twisted: Boolean = false
) {
    // Bottom metal pommel cap
    drawCircle(collarColor, radius = 3.8f, center = Offset(0f, 34f))
    drawCircle(highlightColor, radius = 1.6f, center = Offset(-1f, 33f))

    // Full-length staff shaft (from near ground up to above shoulder)
    if (twisted) {
        val shaftPath = Path().apply {
            moveTo(0f, 33f)
            cubicTo(-4.5f, 14f, 4.5f, -8f, -1.5f, -29f)
        }
        drawPath(shaftPath, color = shaftColor, style = Stroke(width = 5.4f, cap = StrokeCap.Round))
        drawPath(shaftPath, color = highlightColor.copy(alpha = 0.45f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
    } else {
        drawLine(shaftColor, Offset(0f, 33f), Offset(0f, -29f), strokeWidth = 5.2f, cap = StrokeCap.Round)
        drawLine(highlightColor.copy(alpha = 0.55f), Offset(-1.3f, 30f), Offset(-1.3f, -27f), strokeWidth = 1.7f, cap = StrokeCap.Round)
    }

    // Wrapped arcane leather grip around hand position (y = -4 .. +11)
    drawRoundRect(
        color = gripColor,
        topLeft = Offset(-3.6f, -4f),
        size = Size(7.2f, 15f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    for (gy in -1..9 step 4) {
        drawLine(highlightColor.copy(alpha = 0.5f), Offset(-3.2f, gy.toFloat()), Offset(3.2f, gy + 1.5f), strokeWidth = 1.1f)
    }

    // Ornate double collar below staff head
    drawRoundRect(collarColor, Offset(-5.2f, -31f), Size(10.4f, 4.6f), CornerRadius(1.6f, 1.6f))
    drawRoundRect(highlightColor, Offset(-4.0f, -25.5f), Size(8.0f, 3.2f), CornerRadius(1.2f, 1.2f))
}

private fun DrawScope.drawStaffCradleAndGem(
    gemY: Float,
    gemRadius: Float,
    glowCol: Color,
    coreCol: Color,
    cradleCol: Color,
    pulse: Float,
    time: Float
) {
    // Curved wizard staff cradle prongs embracing the floating crystal/orb
    val leftProng = Path().apply {
        moveTo(-2f, -29f)
        cubicTo(-13f, -32f, -14f, gemY + 4f, -8f, gemY - gemRadius * 0.6f)
    }
    val rightProng = Path().apply {
        moveTo(2f, -29f)
        cubicTo(13f, -32f, 14f, gemY + 4f, 8f, gemY - gemRadius * 0.6f)
    }
    drawPath(leftProng, color = cradleCol, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
    drawPath(rightProng, color = cradleCol, style = Stroke(width = 2.8f, cap = StrokeCap.Round))

    // Ambient halo + glowing core gem
    val haloR = gemRadius * 3.5f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowCol.copy(alpha = 0.82f), glowCol.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(0f, gemY),
            radius = haloR
        ),
        radius = haloR,
        center = Offset(0f, gemY)
    )
    drawCircle(color = glowCol, radius = gemRadius * pulse, center = Offset(0f, gemY))
    drawCircle(color = coreCol, radius = gemRadius * 0.42f * pulse, center = Offset(-gemRadius * 0.26f, gemY - gemRadius * 0.26f))

    // Orbiting tiny rune spark
    val orbAngle = time * 3.4f
    val ox = cos(orbAngle) * (gemRadius * 1.75f)
    val oy = gemY + sin(orbAngle) * (gemRadius * 0.75f)
    drawCircle(coreCol.copy(alpha = 0.9f), radius = 2.1f, center = Offset(ox, oy))
}

fun DrawScope.drawTrueWizardHat(charId: String, charDef: WizardCharacterDef, time: Float, tipDroopOffset: Float) {
    val primary = charDef.auraColors.firstOrNull() ?: Color(0xFF3B82F6)
    val accent = charDef.eyeColor

    var coneTop = Color(0xFF2563EB)
    var coneMid = Color(0xFF1D4ED8)
    var coneBot = Color(0xFF172554)
    var brimEdge = Color(0xFF93C5FD)
    var bandColor = accent

    when (charId) {
        "pyromancer", "runesmith" -> {
            coneTop = Color(0xFFF97316); coneMid = Color(0xFFB91C1C); coneBot = Color(0xFF450A0A)
            brimEdge = Color(0xFFFDBA74); bandColor = Color(0xFFFDE047)
        }
        "druid", "verdant", "jade_monk" -> {
            coneTop = Color(0xFF10B981); coneMid = Color(0xFF047857); coneBot = Color(0xFF062E22)
            brimEdge = Color(0xFF6EE7B7); bandColor = Color(0xFFFDE047)
        }
        "mushroom_sage" -> {
            coneTop = Color(0xFFC084FC); coneMid = Color(0xFF7E22CE); coneBot = Color(0xFF2E1065)
            brimEdge = Color(0xFF6EE7B7); bandColor = Color(0xFF34D399)
        }
        "crimson_vampire" -> {
            coneTop = Color(0xFFEF4444); coneMid = Color(0xFF7F1D1D); coneBot = Color(0xFF1A050A)
            brimEdge = Color(0xFFFCA5A5); bandColor = Color(0xFFFDE047)
        }
        "clockwork" -> {
            coneTop = Color(0xFFD97706); coneMid = Color(0xFF78350F); coneBot = Color(0xFF291406)
            brimEdge = Color(0xFFFDE047); bandColor = Color(0xFF38BDF8)
        }
        "aurora_queen" -> {
            coneTop = Color(0xFF2DD4BF); coneMid = Color(0xFF6D28D9); coneBot = Color(0xFF1E1B4B)
            brimEdge = Color(0xFFA7F3D0); bandColor = Color(0xFFF472B6)
        }
        "cyber" -> {
            coneTop = Color(0xFF06B6D4); coneMid = Color(0xFF1E293B); coneBot = Color(0xFF090D16)
            brimEdge = Color(0xFF22D3EE); bandColor = Color(0xFFE879F9)
        }
        "frost", "cryo" -> {
            coneTop = Color(0xFF7DD3FC); coneMid = Color(0xFF0284C7); coneBot = Color(0xFF0F172A)
            brimEdge = Color(0xFFE0F2FE); bandColor = Color.White
        }
        "abyssal" -> {
            coneTop = Color(0xFF2DD4BF); coneMid = Color(0xFF0F766E); coneBot = Color(0xFF042F2E)
            brimEdge = Color(0xFF99F6E4); bandColor = Color(0xFFFDE047)
        }
        "celestial", "solar", "valkyrie" -> {
            coneTop = Color(0xFFFDE047); coneMid = Color(0xFFD97706); coneBot = Color(0xFF451A03)
            brimEdge = Color(0xFFFEF08A); bandColor = Color(0xFF38BDF8)
        }
        "storm", "aetherion" -> {
            coneTop = Color(0xFF38BDF8); coneMid = Color(0xFF1D4ED8); coneBot = Color(0xFF172554)
            brimEdge = Color(0xFFBAE6FD); bandColor = Color(0xFFFDE047)
        }
        "void", "bloodmoon" -> {
            coneTop = if (charId == "bloodmoon") Color(0xFFF43F5E) else Color(0xFFA855F7)
            coneMid = if (charId == "bloodmoon") Color(0xFF881337) else Color(0xFF3B0764)
            coneBot = Color(0xFF090514)
            brimEdge = if (charId == "bloodmoon") Color(0xFFFDA4AF) else Color(0xFFE9D5FF)
            bandColor = Color(0xFFFDE047)
        }
        "chrono", "nebula" -> {
            coneTop = Color(0xFFE879F9); coneMid = Color(0xFF7E22CE); coneBot = Color(0xFF1E1B4B)
            brimEdge = Color(0xFFF5D0FE); bandColor = Color(0xFF38BDF8)
        }
        "eternal" -> {
            coneTop = charDef.auraColors[floor((time * 5f) % charDef.auraColors.size).toInt()]
            coneMid = Color(0xFF4C1D95); coneBot = Color(0xFF090514)
            brimEdge = Color(0xFFFEF08A); bandColor = Color.White
        }
    }

    val tipY = -94f + tipDroopOffset + sin(time * 3.4f) * 2.2f
    val tipX = -16f + cos(time * 2.5f) * 1.6f

    val conePath = Path().apply {
        moveTo(-16f, -57f)
        cubicTo(-15f, -72f, -11f, -85f, tipX, tipY)
        cubicTo(-5f, -98f, 4f, -89f, 7f, -75f)
        cubicTo(10f, -66f, 13f, -61f, 15f, -57f)
        close()
    }
    drawPath(
        path = conePath,
        brush = Brush.linearGradient(
            colors = listOf(coneBot, coneMid, coneTop),
            start = Offset(-16f, -57f),
            end = Offset(14f, -98f)
        )
    )
    drawPath(conePath, color = brimEdge, style = Stroke(width = 2.1f, join = StrokeJoin.Round))

    val creasePath = Path().apply {
        moveTo(-3f, -58f)
        quadraticTo(-5f, -76f, tipX + 4f, tipY + 4f)
    }
    drawPath(creasePath, color = primary.copy(alpha = 0.65f), style = Stroke(width = 1.2f))

    // Unique hat decorations per wizard archetype
    when (charId) {
        "mushroom_sage" -> {
            drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.88f), radius = 3.2f, center = Offset(-7f, -72f))
            drawCircle(Color(0xFF6EE7B7).copy(alpha = 0.9f), radius = 2.4f, center = Offset(2f, -68f))
            drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.85f), radius = 2.1f, center = Offset(-4f, -84f))
        }
        "clockwork" -> {
            // Brass steampunk goggles on hat
            drawCircle(Color(0xFF78350F), radius = 5.5f, center = Offset(-4f, -63f))
            drawCircle(Color(0xFF38BDF8), radius = 3.8f, center = Offset(-4f, -63f))
            drawCircle(Color(0xFFFDE047), radius = 5.5f, center = Offset(6f, -63f), style = Stroke(1.6f))
            drawCircle(Color(0xFF38BDF8), radius = 3.6f, center = Offset(6f, -63f))
        }
        "aurora_queen", "eternal", "celestial" -> {
            // Glowing crystal crown spikes along brim
            val crownPath = Path().apply {
                moveTo(-8f, -58f); lineTo(-5f, -67f); lineTo(-1f, -59f)
                lineTo(3f, -69f); lineTo(7f, -59f); lineTo(11f, -66f); lineTo(13f, -58f)
            }
            drawPath(crownPath, color = Color(0xFFFEF08A), style = Stroke(width = 1.8f, join = StrokeJoin.Round))
        }
        "valkyrie", "aetherion" -> {
            // Small side feather / wing crest on hat
            val wing = Path().apply {
                moveTo(-12f, -58f)
                quadraticTo(-25f, -72f, -22f, -80f)
                quadraticTo(-15f, -71f, -10f, -63f)
                close()
            }
            drawPath(wing, color = Color(0xFFFEF9C3))
        }
        "crimson_vampire", "bloodmoon" -> {
            // Glowing ruby gem crest
            val ruby = Path().apply {
                moveTo(0f, -75f); lineTo(4.5f, -67f); lineTo(0f, -61f); lineTo(-4.5f, -67f); close()
            }
            drawPath(ruby, color = Color(0xFFF43F5E))
            drawPath(ruby, color = Color(0xFFFDA4AF), style = Stroke(1.1f))
        }
        else -> {
            drawStarPath(-6f, -68f, 4.2f, 1.7f, 4, Color(0xFFFEF08A))
            drawStarPath(5f, -63f, 2.8f, 1.2f, 4, Color(0xFFFEF08A))
        }
    }

    // Wide wavy wizard brim
    val brimPath = Path().apply {
        moveTo(-28f, -55f)
        quadraticTo(-13f, -60f, 0f, -56.5f)
        quadraticTo(14f, -53f, 29f, -56f)
        quadraticTo(31f, -51f, 22f, -50f)
        quadraticTo(4f, -48f, -20f, -50f)
        quadraticTo(-30f, -51f, -28f, -55f)
        close()
    }
    drawPath(brimPath, color = coneMid)
    drawPath(brimPath, color = brimEdge, style = Stroke(width = 2.2f, join = StrokeJoin.Round))

    // Decorative hatband & jewel buckle
    val bandPath = Path().apply {
        moveTo(-15f, -57f)
        quadraticTo(0f, -54.5f, 14f, -57f)
    }
    drawPath(bandPath, color = bandColor, style = Stroke(width = 3.5f))

    drawRoundRect(Color(0xFFFDE047), Offset(2f, -59.5f), Size(6.8f, 5.6f), CornerRadius(1.2f, 1.2f))
    drawRoundRect(Color(0xFF78350F), Offset(2f, -59.5f), Size(6.8f, 5.6f), CornerRadius(1.2f, 1.2f), style = Stroke(1.2f))
}

fun DrawScope.drawCustomWand(charId: String, time: Float, excited: Boolean, castProgress: Float) {
    val castBoost = if (castProgress > 0f) sin(castProgress * PI.toFloat()) * 0.45f else 0f
    val pulse = 1f + sin(time * 6.5f) * 0.16f + (if (excited) 0.22f else 0f) + castBoost

    when (charId) {
        "mushroom_sage" -> {
            drawStaffShaft(Color(0xFF4A3525), Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF291D14), twisted = true)
            // Glowing mushroom cap atop gnarled staff
            drawRect(Color(0xFFFEF9C3), Offset(-3f, -38f), Size(6f, 10f))
            drawArc(Color(0xFFC084FC), 180f, 180f, true, Offset(-14f, -50f), Size(28f, 22f))
            drawCircle(Color(0xFFFEF9C3), radius = 2.4f, center = Offset(-5f, -43f))
            drawCircle(Color(0xFF6EE7B7), radius = 2f, center = Offset(4f, -45f))
            drawStaffCradleAndGem(-35f, 4.5f, Color(0xFF34D399), Color.White, Color(0xFF059669), pulse, time)
        }
        "crimson_vampire" -> {
            drawStaffShaft(Color(0xFF1E1B18), Color(0xFFFCA5A5), Color(0xFF991B1B), Color(0xFF450A0A))
            // Bat-wing silver/crimson mount
            val wings = Path().apply {
                moveTo(0f, -34f); quadraticTo(-18f, -52f, -20f, -34f); lineTo(-11f, -31f); lineTo(-6f, -35f); close()
                moveTo(0f, -34f); quadraticTo(18f, -52f, 20f, -34f); lineTo(11f, -31f); lineTo(6f, -35f); close()
            }
            drawPath(wings, color = Color(0xFF991B1B))
            drawPath(wings, color = Color(0xFFFCA5A5), style = Stroke(1.2f))
            drawStaffCradleAndGem(-40f, 7.2f, Color(0xFFF43F5E), Color(0xFFFDE047), Color(0xFFFCA5A5), pulse, time)
        }
        "jade_monk" -> {
            drawStaffShaft(Color(0xFF065F46), Color(0xFFA7F3D0), Color(0xFFFDE047), Color(0xFF78350F))
            drawCircle(Color(0xFF34D399), radius = 12f, center = Offset(0f, -41f), style = Stroke(3.2f))
            drawStaffCradleAndGem(-41f, 6.2f, Color(0xFF10B981), Color(0xFFFEF08A), Color(0xFFFDE047), pulse, time)
        }
        "clockwork" -> {
            drawStaffShaft(Color(0xFF78350F), Color(0xFFFDE047), Color(0xFFD97706), Color(0xFF334155))
            rotate(degrees = (time * 95f) % 360f, pivot = Offset(0f, -41f)) {
                drawCircle(Color(0xFFFBBF24), radius = 12.5f, center = Offset(0f, -41f), style = Stroke(2.6f))
                for (i in 0 until 6) {
                    val a = i * 60f
                    rotate(a, pivot = Offset(0f, -41f)) {
                        drawRect(Color(0xFFFDE047), Offset(-2f, -56f), Size(4f, 4f))
                    }
                }
            }
            drawStaffCradleAndGem(-41f, 6.2f, Color(0xFF38BDF8), Color.White, Color(0xFFFBBF24), pulse, time)
        }
        "aurora_queen" -> {
            drawStaffShaft(Color(0xFF312E81), Color(0xFFA7F3D0), Color(0xFFF472B6), Color(0xFF1E1B4B))
            val auroraCols = GameCatalog.characterMap["aurora_queen"]!!.auraColors
            val col = auroraCols[floor((time * 5f) % auroraCols.size).toInt()]
            val crystal = Path().apply {
                moveTo(0f, -57f); lineTo(9f, -41f); lineTo(0f, -29f); lineTo(-9f, -41f); close()
            }
            drawPath(crystal, color = col.copy(alpha = 0.85f))
            drawPath(crystal, color = Color.White, style = Stroke(1.4f))
            drawStaffCradleAndGem(-41f, 6.8f, col, Color.White, Color(0xFF7DD3FC), pulse, time)
        }
        "valkyrie" -> {
            drawStaffShaft(Color(0xFFCBD5E1), Color.White, Color(0xFFFBBF24), Color(0xFF475569))
            val spear = Path().apply {
                moveTo(0f, -56f); lineTo(8f, -36f); lineTo(0f, -28f); lineTo(-8f, -36f); close()
            }
            drawPath(spear, color = Color(0xFFE2E8F0))
            drawPath(spear, color = Color(0xFF38BDF8), style = Stroke(width = 1.4f))
            val wings = Path().apply {
                moveTo(0f, -33f); quadraticTo(-18f, -44f, -21f, -30f); quadraticTo(-8f, -30f, 0f, -33f)
                moveTo(0f, -33f); quadraticTo(18f, -44f, 21f, -30f); quadraticTo(8f, -30f, 0f, -33f)
            }
            drawPath(wings, color = Color(0xFFFDE047))
            drawStaffCradleAndGem(-39f, 5.5f, Color(0xFF38BDF8), Color.White, Color(0xFFFDE047), pulse, time)
        }
        "abyssal" -> {
            drawStaffShaft(Color(0xFF134E4A), Color(0xFF99F6E4), Color(0xFF2DD4BF), Color(0xFF0F172A))
            drawLine(Color(0xFF5EEAD4), Offset(-12f, -32f), Offset(-12f, -48f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Color(0xFF5EEAD4), Offset(12f, -32f), Offset(12f, -48f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Color(0xFF5EEAD4), Offset(-12f, -32f), Offset(12f, -32f), strokeWidth = 3f)
            drawStaffCradleAndGem(-41f, 6.8f, Color(0xFF2DD4BF), Color.White, Color(0xFF5EEAD4), pulse, time)
        }
        "runesmith" -> {
            drawStaffShaft(Color(0xFF451A03), Color(0xFFFDBA74), Color(0xFFEA580C), Color(0xFF1C1917))
            drawRoundRect(Color(0xFF334155), Offset(-14f, -46f), Size(28f, 14f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFFB923C), Offset(-14f, -46f), Size(28f, 14f), CornerRadius(3f, 3f), style = Stroke(width = 2f))
            drawStaffCradleAndGem(-39f, 5.5f, Color(0xFFF97316), Color(0xFFFEF08A), Color(0xFFEA580C), pulse, time)
        }
        "verdant", "druid" -> {
            drawStaffShaft(Color(0xFF4A3525), Color(0xFFA7F3D0), Color(0xFF10B981), Color(0xFF2E1E14), twisted = true)
            drawOval(Color(0xFF86EFAC), topLeft = Offset(-10f, -52f), size = Size(20f, 24f), style = Stroke(width = 2.4f))
            drawStaffCradleAndGem(-40f, 6.5f, Color(0xFF4ADE80), Color(0xFFFEF9C3), Color(0xFF34D399), pulse, time)
        }
        "nebula" -> {
            drawStaffShaft(Color(0xFF311042), Color(0xFFFAE8FF), Color(0xFFE879F9), Color(0xFF1E1B4B))
            rotate(degrees = (time * 126f) % 360f, pivot = Offset(0f, -41f)) {
                drawOval(Color(0xFF38BDF8), topLeft = Offset(-15f, -46.5f), size = Size(30f, 11f), style = Stroke(width = 2.2f))
            }
            drawStaffCradleAndGem(-41f, 6.8f, Color(0xFFE879F9), Color.White, Color(0xFFC084FC), pulse, time)
        }
        "cryo", "frost" -> {
            drawStaffShaft(Color(0xFF1E3A8A), Color(0xFFF0F9FF), Color(0xFF7DD3FC), Color(0xFF0F172A))
            val diamond = Path().apply {
                moveTo(0f, -56f); lineTo(10f, -40f); lineTo(0f, -29f); lineTo(-10f, -40f); close()
            }
            drawPath(diamond, color = Color(0xFF38BDF8))
            drawPath(diamond, color = Color(0xFFE0F2FE), style = Stroke(1.4f))
            drawStaffCradleAndGem(-40f, 6.0f, Color(0xFF67E8F9), Color.White, Color(0xFFBAE6FD), pulse, time)
        }
        "bloodmoon" -> {
            drawStaffShaft(Color(0xFF270912), Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF0F050A))
            drawArc(
                color = Color(0xFFFB7185),
                startAngle = 63f,
                sweepAngle = 234f,
                useCenter = false,
                topLeft = Offset(-12f, -52f),
                size = Size(24f, 24f),
                style = Stroke(width = 3.2f)
            )
            drawStaffCradleAndGem(-40f, 6.5f, Color(0xFFF43F5E), Color(0xFFFDE047), Color(0xFFFB7185), pulse, time)
        }
        "aetherion", "storm" -> {
            drawStaffShaft(Color(0xFF1E293B), Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFF0F172A))
            val fins = Path().apply {
                moveTo(0f, -31f); lineTo(-16f, -43f); lineTo(-6f, -29f)
                moveTo(0f, -31f); lineTo(16f, -43f); lineTo(6f, -29f)
            }
            drawPath(fins, color = Color(0xFF7DD3FC))
            drawStaffCradleAndGem(-41f, 6.8f, Color(0xFF38BDF8), Color(0xFFFEF08A), Color(0xFFFDE047), pulse, time)
        }
        "eternal" -> {
            drawStaffShaft(Color(0xFFEAB308), Color.White, Color(0xFFFEF08A), Color(0xFF4C1D95))
            val cols = GameCatalog.characterMap["eternal"]!!.auraColors
            val prismCol = cols[floor((time * 7f) % cols.size).toInt()]
            drawStaffCradleAndGem(-41f, 8.0f, prismCol, Color.White, Color(0xFFFDE047), pulse, time)
        }
        "pyromancer" -> {
            drawStaffShaft(Color(0xFF1C1917), Color(0xFFFEF08A), Color(0xFFF97316), Color(0xFF450A0A), twisted = true)
            drawStaffCradleAndGem(-40f, 7.2f, Color(0xFFEF4444), Color(0xFFFDE047), Color(0xFFF97316), pulse, time)
        }
        "cyber" -> {
            drawStaffShaft(Color(0xFF475569), Color(0xFFCFFAFE), Color(0xFF22D3EE), Color(0xFF0F172A))
            drawStaffCradleAndGem(-40f, 6.8f, Color(0xFF22D3EE), Color.White, Color(0xFFA855F7), pulse, time)
        }
        "void" -> {
            drawStaffShaft(Color(0xFF1E1B4B), Color(0xFFFAE8FF), Color(0xFFC084FC), Color(0xFF090514), twisted = true)
            drawStaffCradleAndGem(-40f, 7.0f, Color(0xFFE879F9), Color(0xFFF5D0FE), Color(0xFFC084FC), pulse, time)
        }
        "solar", "celestial" -> {
            drawStaffShaft(Color(0xFFD97706), Color.White, Color(0xFFFDE047), Color(0xFF78350F))
            drawStaffCradleAndGem(-41f, 7.5f, Color(0xFFFB923C), Color(0xFFFEF08A), Color(0xFFFDE047), pulse, time)
        }
        "chrono" -> {
            drawStaffShaft(Color(0xFF78350F), Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF311042))
            drawStaffCradleAndGem(-40f, 6.8f, Color(0xFFE879F9), Color.White, Color(0xFFF59E0B), pulse, time)
        }
        else -> {
            drawStaffShaft(Color(0xFF6B3E26), Color(0xFFDBEAFE), Color(0xFF60A5FA), Color(0xFF3E2723), twisted = true)
            drawStaffCradleAndGem(-40f, 7.2f, Color(0xFF38BDF8), Color.White, Color(0xFF93C5FD), pulse, time)
        }
    }

    if (castProgress > 0f) {
        val ringAlpha = sin(castProgress * PI.toFloat()).coerceIn(0f, 1f)
        val ringR = 10f + (1f - castProgress) * 28f
        drawCircle(
            color = Color.White.copy(alpha = ringAlpha * 0.85f),
            radius = ringR,
            center = Offset(0f, -40f),
            style = Stroke(width = 2.5f)
        )
    }
}

fun DrawScope.drawCharacterModel(
    charId: String,
    time: Float,
    walkBob: Float,
    legSwing: Float,
    isBlinking: Boolean,
    staffAngle: Float,
    onGround: Boolean,
    excited: Boolean,
    castProgress: Float
) {
    val charDef = GameCatalog.characterMap[charId] ?: GameCatalog.characters.first()

    var castLean = 0f
    var castThrustX = 0f
    var castLiftY = 0f
    var castStaffSwing = 0f
    var castSquashX = 1f
    var castSquashY = 1f

    if (castProgress > 0f) {
        val t = 1f - castProgress
        if (t < 0.35f) {
            val p = t / 0.35f
            val ease = sin(p * PI.toFloat() * 0.5f)
            castLean = 0.24f * ease
            castThrustX = 8f * ease
            castLiftY = 5f * ease
            castStaffSwing = 1.08f * ease
            castSquashX = 1.07f
            castSquashY = 0.94f
        } else {
            val p = (t - 0.35f) / 0.65f
            val decay = (1f - p) * (1f - p)
            castLean = (0.24f - sin(p * PI.toFloat()) * 0.12f) * decay
            castThrustX = 8f * decay
            castLiftY = 5f * decay
            castStaffSwing = 1.08f * decay
            castSquashX = 1f + 0.04f * decay
            castSquashY = 1f - 0.03f * decay
        }
    }

    val capeSway = sin(time * 3.5f) * 3.5f - castThrustX * 1.4f

    if (onGround) {
        drawOval(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(castThrustX * 0.4f - 22f * castSquashX, -6f),
            size = Size(44f * castSquashX, 12f)
        )
    }

    translate(left = castThrustX, top = -walkBob - castLiftY) {
        scale(scaleX = castSquashX, scaleY = castSquashY, pivot = Offset.Zero) {
            val bootBase = when (charId) {
                "cyber", "crimson_vampire" -> Color(0xFF0F172A)
                "celestial", "solar", "valkyrie", "clockwork" -> Color(0xFF92400E)
                else -> Color(0xFF1E293B)
            }
            val bootTrim = charDef.auraColors.firstOrNull() ?: Color(0xFF94A3B8)

            // Boots with cuffs and metallic buckles
            drawRoundRect(
                color = bootBase,
                topLeft = Offset(-13f - legSwing - castThrustX * 0.5f, -12f + castLiftY),
                size = Size(13f, 12f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = bootBase,
                topLeft = Offset(1f + legSwing + castThrustX * 0.3f, -12f + castLiftY * 0.6f),
                size = Size(13f, 12f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRect(bootTrim, Offset(-12f - legSwing - castThrustX * 0.5f, -12f + castLiftY), Size(11f, 2.5f))
            drawRect(bootTrim, Offset(2f + legSwing + castThrustX * 0.3f, -12f + castLiftY * 0.6f), Size(11f, 2.5f))

            rotate(degrees = castLean * (180f / PI.toFloat()), pivot = Offset(0f, -10f)) {
                val capeFill = when (charId) {
                    "pyromancer", "runesmith", "bloodmoon", "crimson_vampire" -> Color(0xFF7F1D1D)
                    "celestial", "nebula", "aurora_queen" -> Color(0xFF312E81)
                    "frost", "cryo", "abyssal" -> Color(0xFF0369A1)
                    "void", "mushroom_sage" -> Color(0xFF2E1065)
                    "solar", "clockwork" -> Color(0xFF9A3412)
                    "storm", "aetherion" -> Color(0xFF1D4ED8)
                    "chrono" -> Color(0xFF701A75)
                    "verdant", "jade_monk" -> Color(0xFF065F46)
                    "valkyrie" -> Color(0xFFB45309)
                    "eternal" -> Color(0xFF4C1D95)
                    else -> Color(0xFF1E3A8A)
                }

                // Multi-layered flowing cloak
                val capePath = Path().apply {
                    moveTo(-12f, -45f)
                    quadraticTo(-27f - capeSway, -24f, -29f - capeSway * 1.4f, -6f)
                    lineTo(-8f, -10f)
                    close()
                }
                drawPath(capePath, color = capeFill)
                drawPath(capePath, color = charDef.auraColors.firstOrNull() ?: Color(0xFF60A5FA), style = Stroke(width = 1.6f))

                // Detailed robe with center embroidery
                val robeColors = when (charId) {
                    "pyromancer", "runesmith" -> listOf(Color(0xFFDC2626), Color(0xFF7F1D1D))
                    "bloodmoon", "crimson_vampire" -> listOf(Color(0xFFBE123C), Color(0xFF1E0610))
                    "druid", "verdant", "jade_monk" -> listOf(Color(0xFF059669), Color(0xFF064E3B))
                    "mushroom_sage" -> listOf(Color(0xFF7E22CE), Color(0xFF064E3B))
                    "abyssal" -> listOf(Color(0xFF0D9488), Color(0xFF134E4A))
                    "cyber" -> listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                    "frost", "cryo" -> listOf(Color(0xFF0284C7), Color(0xFF1E3A8A))
                    "storm", "aetherion" -> listOf(Color(0xFF2563EB), Color(0xFF1E1B4B))
                    "void" -> listOf(Color(0xFF3B0764), Color(0xFF090D16))
                    "chrono", "nebula" -> listOf(Color(0xFFA21CAF), Color(0xFF1E1B4B))
                    "aurora_queen" -> listOf(Color(0xFF0D9488), Color(0xFF4C1D95))
                    "solar", "valkyrie", "clockwork" -> listOf(Color(0xFFF59E0B), Color(0xFF7C2D12))
                    "celestial", "eternal" -> listOf(Color(0xFFF59E0B), Color(0xFF1E1B4B))
                    else -> listOf(Color(0xFF2563EB), Color(0xFF1E3A8A))
                }
                val robePath = Path().apply {
                    moveTo(-16f, -46f); lineTo(16f, -46f); lineTo(22f, -8f); lineTo(-22f, -8f); close()
                }
                drawPath(
                    path = robePath,
                    brush = Brush.verticalGradient(robeColors, startY = -52f, endY = -8f)
                )
                drawPath(robePath, color = bootTrim.copy(alpha = 0.55f), style = Stroke(width = 1.2f))

                // Ornate arcane trim & glowing runes down front of robe
                val trimCol = charDef.auraColors.getOrElse(1) { Color(0xFFFDE047) }
                drawLine(color = trimCol, start = Offset(4f, -44f), end = Offset(5f, -9f), strokeWidth = 2.0f)
                drawCircle(trimCol, radius = 1.5f, center = Offset(-6f, -15f))
                drawCircle(trimCol, radius = 1.5f, center = Offset(11f, -15f))
                drawStarPath(10f, -31f, 2.6f, 1.1f, 4, trimCol.copy(alpha = 0.85f))

                // Layered Wizard Shoulder Mantle
                val mantlePath = Path().apply {
                    moveTo(-19f, -43f)
                    quadraticTo(0f, -35f, 19f, -43f)
                    lineTo(15f, -48f)
                    lineTo(-15f, -48f)
                    close()
                }
                drawPath(mantlePath, color = capeFill)
                drawPath(mantlePath, color = trimCol, style = Stroke(width = 1.4f))

                // Sash belt + jewelled buckle
                drawRect(Color(0xFF3F2E21), Offset(-18f, -24f), Size(36f, 5f))
                drawRect(Color(0xFFFDE047), Offset(-4.5f, -25.5f), Size(9f, 8f), style = Stroke(width = 1.8f))
                drawCircle(charDef.eyeColor, radius = 2.0f, center = Offset(0f, -21.5f))

                // High nocturnal collar for vampire / aurora / void
                if (charId == "crimson_vampire" || charId == "aurora_queen" || charId == "void") {
                    val collar = Path().apply {
                        moveTo(-16f, -45f); lineTo(-22f, -58f); lineTo(-9f, -49f)
                        close()
                    }
                    drawPath(collar, color = capeFill)
                    drawPath(collar, color = trimCol, style = Stroke(1.3f))
                }

                // Head & eyes
                drawCircle(
                    color = if (charId == "void") Color(0xFF090514) else Color(0xFF0F172A),
                    radius = 13.5f,
                    center = Offset(0f, -50f)
                )

                // Classic flowing wizard beard for elder/sage wizard archetypes
                if (charId in setOf("apprentice", "celestial", "frost", "storm", "chrono", "mushroom_sage", "clockwork", "runesmith")) {
                    val beardColor = when (charId) {
                        "frost" -> Color(0xFFE0F2FE)
                        "mushroom_sage" -> Color(0xFFA7F3D0)
                        "clockwork" -> Color(0xFFFDE68A)
                        else -> Color(0xFFE2E8F0)
                    }
                    val beard = Path().apply {
                        moveTo(-2f, -43f)
                        quadraticTo(10f, -42f, 12f, -38f)
                        quadraticTo(10f, -29f, 3f, -26f)
                        quadraticTo(-3f, -31f, -4f, -39f)
                        close()
                    }
                    drawPath(beard, color = beardColor.copy(alpha = 0.92f))
                }

                if (charId == "cyber") {
                    drawCircle(Color(0xFF22D3EE).copy(alpha = 0.35f), radius = 12f, center = Offset(6f, -50f))
                    drawRoundRect(
                        color = Color(0xFF22D3EE),
                        topLeft = Offset(-2f, -53.5f),
                        size = Size(16.5f, 6.5f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                } else if (!isBlinking || castProgress > 0f) {
                    val eyeR = if (castProgress > 0f) 3.6f else 3.0f
                    drawCircle(charDef.eyeColor.copy(alpha = 0.35f), radius = eyeR * 2f, center = Offset(4f, -50f))
                    drawCircle(charDef.eyeColor.copy(alpha = 0.35f), radius = eyeR * 2f, center = Offset(11.5f, -50f))
                    drawCircle(charDef.eyeColor, radius = eyeR, center = Offset(4f, -50f))
                    drawCircle(charDef.eyeColor, radius = eyeR, center = Offset(11.5f, -50f))
                }

                drawTrueWizardHat(charId, charDef, time, castLiftY * 0.4f)

                // Wizard's Full-Length Staff + Gauntlet Hand
                translate(left = 17f + castThrustX * 0.7f, top = -30f - castLiftY * 0.6f) {
                    rotate(degrees = (staffAngle + castStaffSwing) * (180f / PI.toFloat()), pivot = Offset.Zero) {
                        drawCustomWand(charId, time, excited, castProgress)
                        // Hand gripping the staff shaft cleanly
                        drawCircle(charDef.eyeColor, radius = 4.5f, center = Offset(0f, 3f))
                        drawCircle(Color(0xFF0F172A), radius = 4.5f, center = Offset(0f, 3f), style = Stroke(1.2f))
                    }
                }
            }
        }
    }
}
