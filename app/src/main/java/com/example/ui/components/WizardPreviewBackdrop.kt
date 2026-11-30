package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.WizardCharacterDef
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun DrawScope.drawCharacterPreviewBackdrop(
    charDef: WizardCharacterDef,
    animTimeSec: Float,
    phaseOffset: Float
) {
    val w = size.width
    val h = size.height
    // Density-independent scale factor relative to a 170x142 base preview card
    val s = min(w / 170f, h / 142f).coerceAtLeast(0.75f)
    val t = animTimeSec + phaseOffset * 0.45f
    val primary = charDef.auraColors.firstOrNull() ?: Color(0xFF38BDF8)
    val secondary = charDef.auraColors.getOrElse(1) { Color(0xFF818CF8) }

    when (charDef.id) {
        "pyromancer", "runesmith" -> {
            // Vivid volcanic magma chamber with jagged obsidian peaks, bubbling lava & bright rising flames
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF3B0712), Color(0xFF881D13), Color(0xFFDC2626))
                )
            )
            // Obsidian cavern mountains framing the sides
            val peaks = Path().apply {
                moveTo(0f, h); lineTo(0f, h * 0.38f); lineTo(w * 0.22f, h * 0.68f)
                lineTo(w * 0.42f, h * 0.56f); lineTo(w * 0.64f, h * 0.70f)
                lineTo(w * 0.84f, h * 0.34f); lineTo(w, h * 0.54f); lineTo(w, h); close()
            }
            drawPath(peaks, color = Color(0xFF1F0808))

            // Glowing molten lava pool at bottom
            val lavaPulse = 0.88f + 0.12f * sin(t * 2.6f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF97316), Color(0xFFFDE047)),
                    startY = h * 0.80f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.82f),
                size = Size(w, h * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xCCFDE047), Color(0x77F97316), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.84f),
                    radius = w * 0.55f * lavaPulse
                ),
                radius = w * 0.55f * lavaPulse,
                center = Offset(w * 0.5f, h * 0.84f)
            )

            // Smooth rising flame ribbons & bright embers
            for (i in 0..4) {
                val fx = w * (0.14f + i * 0.18f) + sin(t * 2.4f + i) * 8f * s
                val fh = (28f + sin(t * 3.1f + i * 1.4f) * 10f) * s
                val flame = Path().apply {
                    moveTo(fx - 11f * s, h * 0.84f)
                    quadraticTo(fx - 4f * s, h * 0.84f - fh * 0.6f, fx + sin(t * 4f + i) * 5f * s, h * 0.84f - fh)
                    quadraticTo(fx + 6f * s, h * 0.84f - fh * 0.5f, fx + 11f * s, h * 0.84f)
                    close()
                }
                drawPath(flame, color = if (i % 2 == 0) Color(0xCCFB923C) else Color(0xCCFDE047))
            }
            for (i in 0..12) {
                val progress = ((t * (0.34f + (i % 3) * 0.08f) + i * 0.11f) % 1f)
                val ex = (w * (0.10f + (i * 0.09f) % 0.82f)) + sin(t * 2.8f + i) * 11f * s
                val ey = h * (0.92f - progress * 0.88f)
                val alpha = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
                drawCircle(Color(0xFFFDE047).copy(alpha = alpha), radius = (2.4f + (i % 2)) * s, center = Offset(ex, ey))
            }
        }

        "druid", "verdant", "jade_monk", "mushroom_sage" -> {
            // Enchanted luminous forest / giant bioluminescent mushroom grove
            val isMush = charDef.id == "mushroom_sage"
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isMush) {
                        listOf(Color(0xFF24104A), Color(0xFF471B82), Color(0xFF0C3328))
                    } else {
                        listOf(Color(0xFF064232), Color(0xFF107054), Color(0xFF04261D))
                    }
                )
            )
            // Diagonal sun/moon light shafts
            for (i in 0..2) {
                val shift = sin(t * 0.9f + i) * 14f * s
                val beam = Path().apply {
                    moveTo(w * (0.12f + i * 0.28f) + shift, 0f)
                    lineTo(w * (0.28f + i * 0.28f) + shift, 0f)
                    lineTo(w * (0.08f + i * 0.28f) - shift, h)
                    lineTo(w * (-0.06f + i * 0.28f) - shift, h)
                    close()
                }
                drawPath(beam, color = primary.copy(alpha = 0.26f))
            }
            // Framing giant glowing mushrooms or swaying enchanted vines
            if (isMush) {
                val mushSpots = listOf(
                    Triple(w * 0.14f, h * 0.64f, 22f * s) to Color(0xFFC084FC),
                    Triple(w * 0.86f, h * 0.58f, 26f * s) to Color(0xFF34D399)
                )
                for ((pos, c) in mushSpots) {
                    val x = pos.first
                    val y = pos.second
                    val rad = pos.third
                    drawRoundRect(
                        color = Color(0xFFD1FAE5),
                        topLeft = Offset(x - 4.5f * s, y),
                        size = Size(9f * s, h - y),
                        cornerRadius = CornerRadius(3f * s, 3f * s)
                    )
                    drawCircle(c.copy(alpha = 0.42f), radius = rad * 1.45f, center = Offset(x, y))
                    drawArc(c, 180f, 180f, true, Offset(x - rad, y - rad * 0.7f), Size(rad * 2f, rad * 1.4f))
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = 2.6f * s, center = Offset(x - rad * 0.35f, y - rad * 0.32f))
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = 2.0f * s, center = Offset(x + rad * 0.30f, y - rad * 0.20f))
                }
            } else {
                for (i in 0..3) {
                    val vx = w * (0.10f + i * 0.27f)
                    val sway = sin(t * 1.5f + i) * 12f * s
                    val vine = Path().apply {
                        moveTo(vx, 0f)
                        quadraticTo(vx + sway * 0.5f, h * 0.42f, vx + sway, h * 0.82f)
                    }
                    drawPath(vine, color = Color(0xBB10B981), style = Stroke(width = 3.6f * s, cap = StrokeCap.Round))
                    drawCircle(primary.copy(alpha = 0.9f), radius = 4.6f * s, center = Offset(vx + sway, h * 0.82f))
                }
            }
            // Mossy ground hill
            drawOval(Color(0xFF065F46), Offset(-w * 0.1f, h * 0.82f), Size(w * 1.2f, h * 0.35f))
            drawOval(Color(0xFF10B981), Offset(w * 0.1f, h * 0.84f), Size(w * 0.8f, h * 0.25f))

            // Bright drifting fireflies
            for (i in 0..10) {
                val fx = w * (0.08f + (i * 0.11f) % 0.84f) + sin(t * 1.4f + i * 1.7f) * 14f * s
                val fy = h * (0.14f + (i * 0.17f) % 0.72f) + cos(t * 1.6f + i) * 10f * s
                val pulse = 0.45f + 0.55f * abs(sin(t * 2.3f + i))
                drawCircle(primary.copy(alpha = pulse * 0.6f), radius = 8f * s, center = Offset(fx, fy))
                drawCircle(Color(0xFFFEF9C3).copy(alpha = pulse), radius = 2.6f * s, center = Offset(fx, fy))
            }
        }

        "frost", "cryo", "abyssal" -> {
            val isSea = charDef.id == "abyssal"
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isSea) {
                        listOf(Color(0xFF05445E), Color(0xFF0E8AA8), Color(0xFF042630))
                    } else {
                        listOf(Color(0xFF0E537D), Color(0xFF0284C7), Color(0xFF0F172A))
                    }
                )
            )
            if (isSea) {
                for (r in 0..2) {
                    val baseY = h * (0.34f + r * 0.22f)
                    val wave = Path().apply {
                        moveTo(0f, baseY + sin(t * 2f + r) * 8f * s)
                        cubicTo(w * 0.33f, baseY - 14f * s, w * 0.66f, baseY + 14f * s, w, baseY + cos(t * 2f + r) * 8f * s)
                    }
                    drawPath(wave, color = Color(0x775EEAD4), style = Stroke(width = 5.5f * s, cap = StrokeCap.Round))
                }
            } else {
                // Glowing ice crystal spires framing the sides
                for ((cx, ch) in listOf(
                    w * 0.11f to 60f * s,
                    w * 0.23f to 40f * s,
                    w * 0.77f to 44f * s,
                    w * 0.89f to 64f * s
                )) {
                    val spire = Path().apply {
                        moveTo(cx - 12f * s, h); lineTo(cx, h - ch); lineTo(cx + 12f * s, h); close()
                    }
                    drawPath(spire, color = Color(0xFF7DD3FC).copy(alpha = 0.60f))
                    drawPath(spire, color = Color.White.copy(alpha = 0.75f), style = Stroke(1.5f * s))
                }
            }
            // Bright falling snowflakes / rising sea bubbles
            for (i in 0..11) {
                val progress = ((t * (0.24f + (i % 3) * 0.06f) + i * 0.12f) % 1f)
                val px = w * (0.08f + (i * 0.11f) % 0.84f) + sin(t * 2f + i) * 10f * s
                val py = if (isSea) h * (1f - progress) else h * progress
                val alpha = sin(progress * PI.toFloat()).coerceIn(0f, 1f) * 0.92f
                if (isSea) {
                    drawCircle(Color(0xFFA5F3FC).copy(alpha = alpha), radius = (3.5f + (i % 3)) * s, center = Offset(px, py), style = Stroke(1.6f * s))
                } else {
                    drawStarPath(px, py, 4.6f * s, 1.8f * s, 6, Color.White.copy(alpha = alpha))
                }
            }
        }

        "cyber", "clockwork" -> {
            if (charDef.id == "clockwork") {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF361A08), Color(0xFF6B350F), Color(0xFF1F0E05))
                    )
                )
                // Bright, bold interlocking brass gears turning smoothly
                drawBackgroundGear(Offset(w * 0.20f, h * 0.36f), 32f * s, (t * 34f) % 360f, Color(0xCCFB923C), s)
                drawBackgroundGear(Offset(w * 0.80f, h * 0.56f), 28f * s, (-t * 42f) % 360f, Color(0xCCFDE047), s)
                drawBackgroundGear(Offset(w * 0.52f, h * 0.20f), 21f * s, (t * 54f) % 360f, Color(0xAA38BDF8), s)
                // Floor brass plate
                drawRect(Color(0xFF451A03), Offset(0f, h * 0.85f), Size(w, h * 0.15f))
                drawLine(Color(0xFFFBBF24), Offset(0f, h * 0.85f), Offset(w, h * 0.85f), strokeWidth = 2.4f * s)
            } else {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A102E), Color(0xFF231F5C), Color(0xFF0F172A))
                    )
                )
                // Bright synthwave horizon & scrolling neon cyan/magenta grid
                val horizonY = h * 0.52f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xCCE879F9), Color(0x6622D3EE), Color.Transparent),
                        center = Offset(w * 0.5f, horizonY),
                        radius = 54f * s
                    ),
                    radius = 54f * s,
                    center = Offset(w * 0.5f, horizonY)
                )
                val scrollY = (t * 28f * s) % (18f * s)
                for (row in 0..4) {
                    val y = horizonY + row * 16f * s + scrollY * 0.8f
                    if (y <= h) drawLine(Color(0x9922D3EE), Offset(0f, y), Offset(w, y), strokeWidth = 1.6f * s)
                }
                for (col in -3..3) {
                    drawLine(
                        Color(0x77A855F7),
                        Offset(w * 0.5f + col * 20f * s, horizonY),
                        Offset(w * 0.5f + col * 52f * s, h),
                        strokeWidth = 1.6f * s
                    )
                }
                val ringR = (36f + sin(t * 2.8f) * 4f) * s
                drawCircle(Color(0xBB22D3EE), radius = ringR, center = Offset(w * 0.5f, h * 0.46f), style = Stroke(2.2f * s))
            }
        }

        "void", "bloodmoon", "crimson_vampire" -> {
            val isCrimson = charDef.id != "void"
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isCrimson) {
                        listOf(Color(0xFF2E0613), Color(0xFF6E0E28), Color(0xFF140308))
                    } else {
                        listOf(Color(0xFF1A0838), Color(0xFF47128C), Color(0xFF090214))
                    }
                )
            )
            val moonCenter = Offset(w * 0.5f, h * 0.42f)
            val moonPulse = 1f + sin(t * 2f) * 0.06f
            val moonCol = if (isCrimson) Color(0xFFF43F5E) else Color(0xFFC084FC)
            // Bright glowing Moon / Eclipse behind wizard
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(moonCol.copy(alpha = 0.88f), moonCol.copy(alpha = 0.28f), Color.Transparent),
                    center = moonCenter,
                    radius = 56f * s * moonPulse
                ),
                radius = 56f * s * moonPulse,
                center = moonCenter
            )
            drawCircle(moonCol.copy(alpha = 0.72f), radius = 30f * s * moonPulse, center = moonCenter)
            if (charDef.id == "void") {
                drawCircle(Color(0xFF0D031C), radius = 24f * s * moonPulse, center = moonCenter.copy(x = moonCenter.x + 5f * s))
            }
            // Rotating glowing arcane rune ring
            rotate(degrees = (t * 28f) % 360f, pivot = moonCenter) {
                drawCircle(Color(0xCCFEF08A), radius = 42f * s, center = moonCenter, style = Stroke(1.8f * s))
                for (k in 0..5) {
                    val a = (k * 60f) * (PI.toFloat() / 180f)
                    drawStarPath(
                        moonCenter.x + cos(a) * 42f * s,
                        moonCenter.y + sin(a) * 42f * s,
                        4.2f * s,
                        1.6f * s,
                        4,
                        Color(0xFFFEF08A)
                    )
                }
            }
        }

        "aurora_queen" -> {
            // Vivid Northern Lights curtains waving over snowy polar peaks
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF071A3B), Color(0xFF14427A), Color(0xFF0B2042))
                )
            )
            val ribbonCols = listOf(Color(0xAA2DD4BF), Color(0x99A855F7), Color(0x99F472B6))
            for (r in 0..2) {
                val baseY = h * (0.24f + r * 0.14f)
                val p = Path().apply {
                    moveTo(0f, baseY + sin(t * 1.8f + r) * 14f * s)
                    cubicTo(
                        w * 0.33f, baseY + cos(t * 2f + r * 1.3f) * 22f * s,
                        w * 0.66f, baseY - sin(t * 1.7f + r) * 22f * s,
                        w, baseY + cos(t * 1.6f + r) * 14f * s
                    )
                }
                drawPath(p, color = ribbonCols[r], style = Stroke(width = 18f * s, cap = StrokeCap.Round))
            }
            // Snowy mountain silhouettes
            val peaks = Path().apply {
                moveTo(0f, h); lineTo(w * 0.18f, h * 0.66f); lineTo(w * 0.40f, h * 0.84f)
                lineTo(w * 0.65f, h * 0.68f); lineTo(w * 0.86f, h * 0.60f); lineTo(w, h * 0.80f); lineTo(w, h); close()
            }
            drawPath(peaks, color = Color(0xFF0F294A))
            for (i in 0..9) {
                val sx = w * (0.1f + (i * 0.12f) % 0.82f)
                val sy = h * (0.10f + (i * 0.16f) % 0.45f)
                val alpha = 0.45f + 0.55f * abs(sin(t * 2.5f + i))
                drawStarPath(sx, sy, 3.8f * s, 1.4f * s, 4, Color.White.copy(alpha = alpha))
            }
        }

        "storm", "aetherion", "valkyrie", "solar" -> {
            val isSolar = charDef.id == "solar" || charDef.id == "valkyrie"
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isSolar) {
                        listOf(Color(0xFF5E1C09), Color(0xFFB33E14), Color(0xFF2E0D04))
                    } else {
                        listOf(Color(0xFF12346E), Color(0xFF235CB3), Color(0xFF0C1F47))
                    }
                )
            )
            val sunCenter = Offset(w * 0.5f, h * 0.44f)
            rotate(degrees = (t * 22f) % 360f, pivot = sunCenter) {
                for (i in 0 until 8) {
                    rotate(i * 45f, pivot = sunCenter) {
                        val ray = Path().apply {
                            moveTo(sunCenter.x, sunCenter.y)
                            lineTo(sunCenter.x - 13f * s, sunCenter.y - 84f * s)
                            lineTo(sunCenter.x + 13f * s, sunCenter.y - 84f * s)
                            close()
                        }
                        drawPath(ray, color = primary.copy(alpha = 0.30f))
                    }
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.65f), Color.Transparent),
                    center = sunCenter,
                    radius = 52f * s
                ),
                radius = 52f * s,
                center = sunCenter
            )
            // Crackling lightning bolts for storm/aetherion
            if (!isSolar) {
                val boltAlpha = if (sin(t * 5.2f) > 0.25f) 0.92f else 0.40f
                val bolt = Path().apply {
                    moveTo(w * 0.18f, 6f * s); lineTo(w * 0.25f, 34f * s); lineTo(w * 0.16f, 38f * s); lineTo(w * 0.24f, 70f * s)
                    moveTo(w * 0.84f, 8f * s); lineTo(w * 0.76f, 36f * s); lineTo(w * 0.85f, 40f * s); lineTo(w * 0.77f, 68f * s)
                }
                drawPath(bolt, color = Color(0xFFFEF08A).copy(alpha = boltAlpha), style = Stroke(2.4f * s, cap = StrokeCap.Round))
            }
            // Fluffy drifting clouds
            for (i in 0..2) {
                val cx = ((w * 0.25f + t * (16f + i * 5f) * s + i * 60f * s) % (w + 60f * s)) - 30f * s
                val cy = h * (0.24f + i * 0.24f)
                drawOval(Color.White.copy(alpha = 0.26f), Offset(cx - 28f * s, cy - 9f * s), Size(56f * s, 18f * s))
            }
        }

        else -> {
            // Arcane Starlight / Nebula / Prismatic Portal (apprentice, celestial, nebula, chrono, eternal)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF162857), Color(0xFF2E478C), Color(0xFF0E1733))
                )
            )
            val center = Offset(w * 0.5f, h * 0.46f)
            val haloCol = if (charDef.id == "eternal" || charDef.id == "chrono") {
                charDef.auraColors[((t * 2.4f).toInt()) % charDef.auraColors.size]
            } else {
                primary
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloCol.copy(alpha = 0.65f), secondary.copy(alpha = 0.30f), Color.Transparent),
                    center = center,
                    radius = w * 0.54f
                ),
                radius = w * 0.54f,
                center = center
            )
            // Bright rotating arcane magic portal rings
            rotate(degrees = (t * 28f) % 360f, pivot = center) {
                drawCircle(haloCol.copy(alpha = 0.70f), radius = 40f * s, center = center, style = Stroke(2.2f * s))
                drawCircle(secondary.copy(alpha = 0.52f), radius = 52f * s, center = center, style = Stroke(1.6f * s))
                for (k in 0..3) {
                    val a = (k * 90f) * (PI.toFloat() / 180f)
                    drawStarPath(
                        center.x + cos(a) * 40f * s,
                        center.y + sin(a) * 40f * s,
                        4.2f * s,
                        1.6f * s,
                        4,
                        Color(0xFFFEF9C3)
                    )
                }
            }
            // Bright twinkling stars
            for (i in 0..10) {
                val sx = w * (0.08f + (i * 0.11f) % 0.85f) + sin(t * 0.8f + i) * 4f * s
                val sy = h * (0.10f + (i * 0.17f) % 0.75f)
                val tw = 0.45f + 0.55f * abs(sin(t * 2.4f + i * 1.1f))
                drawStarPath(sx, sy, 3.8f * s * tw, 1.4f * s * tw, 4, Color(0xFFFEF9C3).copy(alpha = tw))
            }
        }
    }
}

private fun DrawScope.drawBackgroundGear(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    s: Float
) {
    rotate(degrees = rotationDeg, pivot = center) {
        drawCircle(color = color, radius = radius, center = center, style = Stroke(width = 5.5f * s))
        drawCircle(color = color, radius = radius * 0.42f, center = center, style = Stroke(width = 2.8f * s))
        for (i in 0 until 8) {
            rotate(i * 45f, pivot = center) {
                drawRect(
                    color = color,
                    topLeft = Offset(center.x - 4f * s, center.y - radius - 5.5f * s),
                    size = Size(8f * s, 8.5f * s)
                )
            }
        }
    }
}
