package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.GameEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

fun DrawScope.drawAnimatedCavernBackdrop(
    engine: GameEngine,
    time: Float,
    vWidth: Float,
    vHeight: Float
) {
    val camX = engine.camera.x
    val camY = engine.camera.y

    // 1. Deep Enchanted Twilight-Cavern Gradient (subtly breathes over time)
    val breath = 0.5f + 0.5f * sin(time * 0.45f)
    val topSky = Color(0xFF0A1C26)
    val midSky = Color(
        red = 0.09f + breath * 0.02f,
        green = 0.25f + breath * 0.03f,
        blue = 0.34f + breath * 0.03f,
        alpha = 1f
    )
    val lowSky = Color(0xFF0E232B)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topSky, midSky, Color(0xFF193C4A), lowSky),
            startY = 0f,
            endY = vHeight
        ),
        topLeft = Offset.Zero,
        size = Size(vWidth, vHeight)
    )

    // 2. Flowing Rainbow Aurora Ribbons across the upper cavern depths (0.10x parallax)
    val auroraColors = listOf(
        Color(0x4234D399),
        Color(0x3B38BDF8),
        Color(0x38C084FC),
        Color(0x30F472B6)
    )
    val auroraParallax = camX * 0.10f
    for (r in 0..2) {
        val baseY = vHeight * (0.18f + r * 0.12f) - camY * 0.08f
        val path = Path().apply {
            val step = 140f
            var x = -140f
            var first = true
            while (x <= vWidth + 280f) {
                val worldWave = (x + auroraParallax) * 0.0042f + r * 1.35f
                val y = baseY +
                    sin(worldWave + time * (0.65f + r * 0.15f)) * 46f +
                    cos(worldWave * 1.7f - time * 0.4f) * 22f
                if (first) {
                    moveTo(x, y)
                    first = false
                } else {
                    lineTo(x, y)
                }
                x += step
            }
        }
        drawPath(
            path = path,
            color = auroraColors[r % auroraColors.size],
            style = Stroke(width = 74f - r * 10f, cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            color = auroraColors[(r + 1) % auroraColors.size].copy(alpha = 0.18f),
            style = Stroke(width = 24f, cap = StrokeCap.Round)
        )
    }

    // 3. Distant Twinkling Cavern Stars & Arcane Rune Rings (0.18x parallax)
    val starSpan = 720f
    val firstTile = floor((camX * 0.18f) / starSpan).toInt() - 1
    val lastTile = floor((camX * 0.18f + vWidth) / starSpan).toInt() + 1
    for (tile in firstTile..lastTile) {
        val tileX = tile * starSpan - camX * 0.18f
        // Subtle rotating arcane rune ring in the deep background
        val runeCenter = Offset(tileX + 360f, vHeight * 0.34f - camY * 0.10f)
        val runeCol = when (abs(tile) % 3) {
            0 -> Color(0xFF38BDF8)
            1 -> Color(0xFFC084FC)
            else -> Color(0xFF34D399)
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(runeCol.copy(alpha = 0.16f), Color.Transparent),
                center = runeCenter,
                radius = 155f
            ),
            radius = 155f,
            center = runeCenter
        )
        rotate(degrees = (time * 10f + tile * 45f) % 360f, pivot = runeCenter) {
            drawCircle(runeCol.copy(alpha = 0.18f), radius = 108f, center = runeCenter, style = Stroke(2.2f))
            drawCircle(runeCol.copy(alpha = 0.12f), radius = 78f, center = runeCenter, style = Stroke(1.6f))
            for (k in 0..5) {
                val a = (k * 60f) * (PI.toFloat() / 180f)
                drawStarPath(
                    cx = runeCenter.x + cos(a) * 108f,
                    cy = runeCenter.y + sin(a) * 108f,
                    outerR = 7f,
                    innerR = 2.8f,
                    points = 4,
                    color = Color(0xFFFEF08A).copy(alpha = 0.28f)
                )
            }
        }

        // Ambient cavern ceiling crystals / stars
        for (s in 0..5) {
            val sx = tileX + 65f + s * 112f
            val sy = vHeight * (0.08f + ((s * 37 + abs(tile) * 19) % 42) / 100f)
            val tw = 0.35f + 0.65f * abs(sin(time * (1.6f + s * 0.25f) + tile + s))
            drawStarPath(
                cx = sx,
                cy = sy,
                outerR = (4.5f + (s % 2) * 2.5f) * tw,
                innerR = 1.8f * tw,
                points = 4,
                color = Color(0xFFE0F2FE).copy(alpha = 0.55f * tw)
            )
        }
    }

    // 4. Far Parallax Stalagmite Ridges & Glowing Crystal Spires (0.26x parallax)
    val ridgeSpan = 560f
    val rStart = floor((camX * 0.26f) / ridgeSpan).toInt() - 1
    val rEnd = floor((camX * 0.26f + vWidth) / ridgeSpan).toInt() + 1
    for (tile in rStart..rEnd) {
        val rx = tile * ridgeSpan - camX * 0.26f
        val ridgePath = Path().apply {
            moveTo(rx, vHeight + 40f)
            lineTo(rx, vHeight * 0.72f)
            lineTo(rx + 120f, vHeight * 0.54f)
            lineTo(rx + 230f, vHeight * 0.68f)
            lineTo(rx + 360f, vHeight * 0.46f)
            lineTo(rx + 470f, vHeight * 0.65f)
            lineTo(rx + ridgeSpan + 2f, vHeight * 0.72f)
            lineTo(rx + ridgeSpan + 2f, vHeight + 40f)
            close()
        }
        drawPath(ridgePath, color = Color(0xFF0C232B).copy(alpha = 0.72f))

        // Glowing crystal clusters perched on distant ridge peaks
        val crystalCol = when (abs(tile) % 3) {
            0 -> Color(0xFF2DD4BF)
            1 -> Color(0xFF38BDF8)
            else -> Color(0xFFA78BFA)
        }
        val pulse = 0.72f + 0.28f * sin(time * 2.2f + tile * 1.4f)
        for ((cx, peakY, hScale) in listOf(
            Triple(rx + 120f, vHeight * 0.54f, 1.0f),
            Triple(rx + 360f, vHeight * 0.46f, 1.35f)
        )) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(crystalCol.copy(alpha = 0.24f * pulse), Color.Transparent),
                    center = Offset(cx, peakY - 18f * hScale),
                    radius = 52f * hScale
                ),
                radius = 52f * hScale,
                center = Offset(cx, peakY - 18f * hScale)
            )
            val spire = Path().apply {
                moveTo(cx - 11f * hScale, peakY + 4f)
                lineTo(cx, peakY - 36f * hScale)
                lineTo(cx + 11f * hScale, peakY + 4f)
                close()
            }
            drawPath(spire, color = crystalCol.copy(alpha = 0.46f * pulse))
            val sideSpire = Path().apply {
                moveTo(cx + 7f * hScale, peakY + 5f)
                lineTo(cx + 21f * hScale, peakY - 22f * hScale)
                lineTo(cx + 22f * hScale, peakY + 6f)
                close()
            }
            drawPath(sideSpire, color = crystalCol.copy(alpha = 0.34f * pulse))
        }
    }

    // 5. Volumetric Shimmering God-Rays from Cavern Ceiling (0.34x parallax)
    val raySpan = 640f
    val rayStart = floor((camX * 0.34f) / raySpan).toInt() - 1
    val rayEnd = floor((camX * 0.34f + vWidth) / raySpan).toInt() + 1
    for (tile in rayStart..rayEnd) {
        val bx = tile * raySpan - camX * 0.34f + 180f
        val sway = sin(time * 0.85f + tile * 1.1f) * 32f
        val rayAlpha = 0.08f + 0.04f * sin(time * 1.3f + tile)
        val beam = Path().apply {
            moveTo(bx + sway * 0.4f, -40f)
            lineTo(bx + 110f + sway * 0.4f, -40f)
            lineTo(bx + 260f + sway, vHeight + 40f)
            lineTo(bx + 65f + sway, vHeight + 40f)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF5EEAD4).copy(alpha = rayAlpha * 1.4f),
                    Color(0xFF38BDF8).copy(alpha = rayAlpha * 0.6f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = vHeight * 0.92f
            )
        )
    }

    // 6. Sculpted Parallax Ancient Cavern Pillars with Glowing Rune Veins (0.55x parallax)
    for ((idx, pil) in engine.bgPillars.withIndex()) {
        val sx = pil.x - camX * 0.55f
        if (sx + pil.w < -80f || sx > vWidth + 80f) continue

        // Main stone column body
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF0A1D22).copy(alpha = 0.55f),
                    Color(0xFF13333C).copy(alpha = 0.42f),
                    Color(0xFF08171B).copy(alpha = 0.58f)
                ),
                startX = sx,
                endX = sx + pil.w
            ),
            topLeft = Offset(sx, -80f),
            size = Size(pil.w, vHeight + 160f)
        )

        // Glowing carved arcane rune vein running vertically on pillar
        val veinPulse = 0.45f + 0.55f * abs(sin(time * 1.8f + idx * 0.9f))
        val veinColor = when (idx % 3) {
            0 -> Color(0xFF34D399)
            1 -> Color(0xFF38BDF8)
            else -> Color(0xFFA78BFA)
        }
        val cx = sx + pil.w * 0.5f
        drawLine(
            color = veinColor.copy(alpha = 0.24f * veinPulse),
            start = Offset(cx, 0f),
            end = Offset(cx, vHeight),
            strokeWidth = 3f
        )
        // Carved rune diamond nodes along pillar
        for (ry in listOf(vHeight * 0.25f, vHeight * 0.55f)) {
            drawStarPath(cx, ry, 7f, 3f, 4, veinColor.copy(alpha = 0.35f * veinPulse))
        }
    }

    // 7. Drifting Bioluminescent Mist & Magical Fireflies across Cavern Depths
    val wispSpan = 480f
    val wStart = floor((camX * 0.45f) / wispSpan).toInt() - 1
    val wEnd = floor((camX * 0.45f + vWidth) / wispSpan).toInt() + 1
    for (tile in wStart..wEnd) {
        val wx = tile * wispSpan - camX * 0.45f
        // Rolling glowing mist along bottom abyss
        val mistShift = sin(time * 0.7f + tile) * 34f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x2A34D399), Color.Transparent),
                center = Offset(wx + 220f + mistShift, vHeight * 0.93f),
                radius = 220f
            ),
            topLeft = Offset(wx + mistShift, vHeight * 0.78f),
            size = Size(440f, 220f)
        )

        // Bright floating background fireflies
        for (f in 0..4) {
            val fx = wx + 50f + f * 92f + sin(time * (1.1f + f * 0.2f) + tile + f) * 26f
            val fy = vHeight * (0.22f + ((f * 19 + abs(tile) * 13) % 58) / 100f) + cos(time * 1.4f + f) * 18f
            val glow = 0.35f + 0.65f * abs(sin(time * 2.1f + f * 1.3f + tile))
            val fCol = when ((f + abs(tile)) % 3) {
                0 -> Color(0xFFFEF08A)
                1 -> Color(0xFF5EEAD4)
                else -> Color(0xFFC4B5FD)
            }
            drawCircle(fCol.copy(alpha = glow * 0.28f), radius = 14f, center = Offset(fx, fy))
            drawCircle(fCol.copy(alpha = glow * 0.85f), radius = 3.2f, center = Offset(fx, fy))
        }
    }
}
