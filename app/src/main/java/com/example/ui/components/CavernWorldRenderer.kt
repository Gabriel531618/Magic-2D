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
import com.example.game.BushKind
import com.example.game.GameEngine
import com.example.game.GameScreenMode
import com.example.game.HangingPlantType
import com.example.game.PlayerAnimState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

fun computeVirtualViewport(canvasW: Float, canvasH: Float): Triple<Float, Float, Float> {
    if (canvasW <= 0f || canvasH <= 0f) return Triple(1f, 1600f, 900f)
    // In landscape, lock virtualHeight = 900f; in portrait, guarantee at least 640f width so platforms & gaps are clearly visible
    val scale = if (canvasW >= canvasH) {
        canvasH / 900f
    } else {
        min(canvasH / 900f, canvasW / 640f)
    }
    val safeScale = max(0.15f, scale)
    return Triple(safeScale, canvasW / safeScale, canvasH / safeScale)
}

fun DrawScope.drawCavernWorld(engine: GameEngine, time: Float) {
    val (scaleFactor, vWidth, vHeight) = computeVirtualViewport(size.width, size.height)
    val camX = engine.camera.x
    val camY = engine.camera.y

    scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
        // 1. Animated Enchanted Rainbow Cavern Background (auroras, crystal ridges, god-rays, runes & pillars)
        drawAnimatedCavernBackdrop(
            engine = engine,
            time = time,
            vWidth = vWidth,
            vHeight = vHeight
        )

        // 2. Hanging interactive plants & ambient spores
        for (pl in engine.hangingPlants) {
            val sx = pl.x - camX
            val sy = pl.y - camY
            if (sx < -140f || sx > vWidth + 140f) continue

            val sway = sin(time * 2.1f + pl.phase) * 14f + pl.swayAngle * 34f
            val endX = sx + sway
            val endY = sy + pl.len

            if (pl.type == HangingPlantType.ROOT) {
                val p = Path().apply {
                    moveTo(sx, sy)
                    cubicTo(sx - 12f + sway * 0.3f, sy + pl.len * 0.4f, endX + 12f, sy + pl.len * 0.75f, endX, endY)
                }
                drawPath(p, color = Color(0xFF4A3525), style = Stroke(width = 7f, cap = StrokeCap.Round))
                continue
            }

            val stemPath = Path().apply {
                moveTo(sx, sy)
                quadraticTo(sx + sway * 0.45f, sy + pl.len * 0.5f, endX, endY)
            }
            drawPath(
                stemPath,
                color = if (pl.hitGlow > 0.2f) Color(0xFF4ADE80) else Color(0xFF227A58),
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            when (pl.type) {
                HangingPlantType.FERN -> {
                    val steps = 5
                    for (s in 1..steps) {
                        val t = s.toFloat() / (steps + 1f)
                        val lx = sx + (endX - sx) * t
                        val ly = sy + (endY - sy) * t
                        val leafSize = (1f - t * 0.35f) * 15f
                        val leafCol = if (s % 2 == 0) Color(0xFF34D399) else Color(0xFF10B981)
                        val deg = (-0.4f + pl.swayAngle * 0.25f) * (180f / PI.toFloat())
                        rotate(deg, pivot = Offset(lx - leafSize * 0.65f, ly)) {
                            drawOval(leafCol, Offset(lx - leafSize * 1.65f, ly - 5f), Size(leafSize * 2f, 10f))
                        }
                        rotate(-deg, pivot = Offset(lx + leafSize * 0.65f, ly)) {
                            drawOval(leafCol, Offset(lx - leafSize * 0.35f, ly - 5f), Size(leafSize * 2f, 10f))
                        }
                    }
                }
                HangingPlantType.GLOW_MUSHROOM -> {
                    val pulse = 0.88f + sin(time * 3.6f + pl.phase) * 0.18f + pl.hitGlow * 0.35f
                    drawRect(Color(0xFFE2E8F0), Offset(endX - 3.5f, endY - 4f), Size(7f, 13f))
                    drawArc(
                        color = pl.glowColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(endX - 15f * pulse, endY - 16f * pulse),
                        size = Size(30f * pulse, 20f * pulse)
                    )
                }
                HangingPlantType.CRYSTAL_VINE -> {
                    val pulse = 0.9f + sin(time * 4.2f + pl.phase) * 0.2f + pl.hitGlow * 0.4f
                    drawCircle(pl.glowColor.copy(alpha = 0.28f), radius = 20f * pulse, center = Offset(endX, endY + 6f))
                    val crystal = Path().apply {
                        moveTo(endX, endY - 6f)
                        lineTo(endX + 9f * pulse, endY + 6f)
                        lineTo(endX, endY + 20f * pulse)
                        lineTo(endX - 9f * pulse, endY + 6f)
                        close()
                    }
                    drawPath(crystal, color = pl.glowColor)
                }
                else -> {
                    val leaves = max(3, (pl.len / 34f).toInt())
                    for (l in 1..leaves) {
                        val t = l.toFloat() / (leaves + 1f)
                        val lx = sx + (endX - sx) * t
                        val ly = sy + (endY - sy) * t
                        val side = if (l % 2 == 0) 1f else -1f
                        val leafCol = if (l % 2 == 0) Color(0xFF34D399) else Color(0xFF2DD4BF)
                        rotate(side * 25.8f, pivot = Offset(lx + side * 9f, ly)) {
                            drawOval(leafCol, Offset(lx + side * 9f - 11f, ly - 5.5f), Size(22f, 11f))
                        }
                    }
                    drawOval(pl.glowColor, Offset(endX - 8f, endY - 7f), Size(16f, 22f))
                }
            }
        }

        for (sp in engine.ambientSpores) {
            val wx = (sp.x + time * sp.speedX) % max(2000f, engine.worldMaxX)
            val wy = sp.y + sin(time * 1.6f + sp.phase) * sp.speedY
            val sx = wx - camX
            val sy = wy - camY
            if (sx < -20f || sx > vWidth + 20f || sy < -20f || sy > vHeight + 20f) continue
            val alpha = (0.55f + sin(time * 3f + sp.phase) * 0.3f).coerceIn(0f, 1f)
            drawCircle(sp.color.copy(alpha = alpha), radius = sp.size, center = Offset(sx, sy))
        }

        // 3. Platforms base
        for (p in engine.platforms) {
            val sx = p.x - camX
            val sy = p.y - camY
            if (sx + p.w < -80f || sx > vWidth + 80f) continue

            if (p.ceiling) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0C1D22), Color(0xFF1D373F), Color(0xFF265C4B)),
                        startY = sy,
                        endY = sy + p.h
                    ),
                    topLeft = Offset(sx, sy),
                    size = Size(p.w, p.h)
                )
                var tx = 16f
                while (tx < p.w - 16f) {
                    drawArc(
                        color = Color(0xFF2D8A68),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(sx + tx - 24f, sy + p.h - 24f),
                        size = Size(48f, 48f)
                    )
                    tx += 48f
                }
            } else {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2B474E), Color(0xFF1D3137), Color(0xFF101D21)),
                        startY = sy,
                        endY = sy + p.h
                    ),
                    topLeft = Offset(sx, sy),
                    size = Size(p.w, p.h)
                )
            }
        }

        // 4. Diverse Interactive Cavern Plants
        for (b in engine.caveBushes) {
            val sx = b.x - camX
            val sy = b.y - camY
            if (sx < -120f || sx > vWidth + 120f) continue
            val idleSway = sin(time * 2.4f + b.phase) * 0.06f
            val pulse = 1f + sin(time * 3.8f + b.phase) * 0.16f
            translate(left = sx, top = sy) {
                rotate(degrees = (idleSway + b.sway * 0.35f) * (180f / PI.toFloat()), pivot = Offset.Zero) {
                    scale(b.scale, b.scale, pivot = Offset.Zero) {
                        when (b.kind) {
                            BushKind.GLOW_SHRUB -> {
                                drawCircle(Color(0xFF1B6B4D), radius = 16f, center = Offset(-18f, -8f))
                                drawCircle(Color(0xFF1B6B4D), radius = 16f, center = Offset(18f, -8f))
                                drawCircle(Color(0xFF1B6B4D), radius = 20f, center = Offset(0f, -17f))
                                drawCircle(Color(0xFF34D399), radius = 11f, center = Offset(-10f, -15f))
                                drawCircle(Color(0xFF34D399), radius = 10f, center = Offset(11f, -14f))
                                drawCircle(b.flowerColor.copy(alpha = 0.32f), radius = 14f * pulse, center = Offset(0f, -24f))
                                drawStarPath(-14f, -22f, 6.2f * pulse, 2.8f, 5, b.flowerColor)
                                drawStarPath(12f, -20f, 5.5f * pulse, 2.5f, 5, b.flowerColor)
                                drawStarPath(1f, -30f, 6.8f * pulse, 3.0f, 5, b.flowerColor)
                            }
                            BushKind.LOTUS_CLUSTER -> {
                                // Broad emerald lily-leaves + glowing cupped lotus bloom
                                drawOval(Color(0xFF065F46), Offset(-28f, -10f), Size(26f, 11f))
                                drawOval(Color(0xFF047857), Offset(2f, -10f), Size(26f, 11f))
                                drawOval(Color(0xFF10B981), Offset(-14f, -14f), Size(28f, 12f))
                                drawCircle(b.flowerColor.copy(alpha = 0.34f), radius = 22f * pulse, center = Offset(0f, -22f))
                                rotate(-22f, pivot = Offset(-6f, -16f)) {
                                    drawOval(b.flowerColor, Offset(-13f, -32f), Size(14f, 22f))
                                }
                                rotate(22f, pivot = Offset(6f, -16f)) {
                                    drawOval(b.flowerColor, Offset(-1f, -32f), Size(14f, 22f))
                                }
                                drawOval(Color(0xFFFEF9C3), Offset(-6.5f, -35f), Size(13f, 22f))
                                drawCircle(Color(0xFFFDE047), radius = 4f * pulse, center = Offset(0f, -27f))
                            }
                            BushKind.SPORE_MUSHROOMS -> {
                                // Cluster of 3 glowing cavern mushrooms
                                val stems = listOf(Triple(-14f, -18f, 0.72f), Triple(13f, -15f, 0.65f), Triple(0f, -27f, 1.0f))
                                for ((mx, my, ms) in stems) {
                                    drawRoundRect(Color(0xFFE2E8F0), Offset(mx - 3f * ms, my), Size(6f * ms, -my), CornerRadius(2f, 2f))
                                    drawCircle(b.flowerColor.copy(alpha = 0.32f), radius = 16f * ms * pulse, center = Offset(mx, my))
                                    drawArc(
                                        color = b.flowerColor,
                                        startAngle = 180f,
                                        sweepAngle = 180f,
                                        useCenter = true,
                                        topLeft = Offset(mx - 15f * ms, my - 11f * ms),
                                        size = Size(30f * ms, 20f * ms)
                                    )
                                    drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.9f), radius = 2.4f * ms, center = Offset(mx - 5f * ms, my - 5f * ms))
                                    drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.85f), radius = 2.0f * ms, center = Offset(mx + 5f * ms, my - 4f * ms))
                                }
                            }
                            BushKind.CRYSTAL_FLORA -> {
                                // Succulent leafy rosette cradling glowing spire crystals
                                for (ang in listOf(-48f, -22f, 22f, 48f)) {
                                    rotate(ang, pivot = Offset(0f, -2f)) {
                                        drawOval(Color(0xFF059669), Offset(-5f, -24f), Size(10f, 24f))
                                    }
                                }
                                drawCircle(b.flowerColor.copy(alpha = 0.35f), radius = 20f * pulse, center = Offset(0f, -24f))
                                val spire = Path().apply {
                                    moveTo(0f, -42f * pulse); lineTo(8f, -18f); lineTo(0f, -6f); lineTo(-8f, -18f); close()
                                }
                                drawPath(spire, color = b.flowerColor)
                                drawPath(spire, color = Color.White.copy(alpha = 0.8f), style = Stroke(1.5f))
                            }
                            BushKind.BELL_FLOWER -> {
                                // Arching stem with hanging glowing bell blossoms
                                val stem = Path().apply {
                                    moveTo(-6f, 0f)
                                    cubicTo(-8f, -28f, 6f, -42f, 20f, -34f)
                                }
                                drawPath(stem, color = Color(0xFF10B981), style = Stroke(4f, cap = StrokeCap.Round))
                                drawOval(Color(0xFF34D399), Offset(-20f, -14f), Size(16f, 8f))
                                drawCircle(b.flowerColor.copy(alpha = 0.35f), radius = 14f * pulse, center = Offset(18f, -25f))
                                for (bx in listOf(4f, 18f)) {
                                    val by = if (bx < 10f) -31f else -24f
                                    drawArc(
                                        color = b.flowerColor,
                                        startAngle = 180f,
                                        sweepAngle = 180f,
                                        useCenter = true,
                                        topLeft = Offset(bx - 7f, by - 4f),
                                        size = Size(14f, 16f)
                                    )
                                    drawCircle(Color(0xFFFEF08A), radius = 2.5f * pulse, center = Offset(bx, by + 5f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Checkpoint
        val cpX = engine.checkpoint.x - camX
        val cpY = engine.checkpoint.y - camY
        if (cpX in -120f..(vWidth + 120f)) {
            drawRoundRect(Color(0xFF334155), Offset(cpX - 24f, cpY - 14f), Size(48f, 16f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFF64748B), Offset(cpX - 24f, cpY - 14f), Size(48f, 16f), CornerRadius(5f, 5f), style = Stroke(2.5f))
            drawRect(Color(0xFF475569), Offset(cpX - 6f, cpY - 88f), Size(12f, 76f))
            val active = engine.checkpoint.activated
            val pulse = 1f + sin(time * 4.5f) * 0.14f + engine.checkpoint.pulse * 0.35f
            if (active) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x8C34D399), Color.Transparent),
                        center = Offset(cpX, cpY - 96f),
                        radius = 54f * pulse
                    ),
                    radius = 54f * pulse,
                    center = Offset(cpX, cpY - 96f)
                )
            }
            drawCircle(if (active) Color(0xFF34D399) else Color(0xFF94A3B8), radius = 15f * pulse, center = Offset(cpX, cpY - 96f))
            drawCircle(if (active) Color(0xFFECFDF5) else Color(0xFFCBD5E1), radius = 4.5f, center = Offset(cpX - 4f, cpY - 100f))
        }

        // 6. Goal crystal
        val gx = engine.goalCrystal.x - camX
        val bob = sin(time * 2.5f) * 10f
        val gy = engine.goalCrystal.y - camY + bob
        if (gx in -120f..(vWidth + 120f)) {
            drawRect(Color(0xFF334155), Offset(gx - 30f, engine.goalCrystal.y - camY + 62f), Size(60f, 24f))
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x8C38BDF8), Color.Transparent),
                    center = Offset(gx, gy),
                    radius = 68f
                ),
                radius = 68f,
                center = Offset(gx, gy)
            )
            val crystal = Path().apply {
                moveTo(gx, gy - 44f); lineTo(gx + 26f, gy); lineTo(gx, gy + 44f); lineTo(gx - 26f, gy); close()
            }
            drawPath(crystal, color = Color(0xFF38BDF8))
            drawPath(crystal, color = Color(0xFFE0F2FE), style = Stroke(width = 3f))
        }

        // 7. Detailed Chunky 3D Spinning Round Coins
        for (c in engine.coins) {
            if (c.collected) continue
            val sx = c.x - camX
            val sy = c.y - camY + sin(c.phase) * 6f
            if (sx < -60f || sx > vWidth + 60f) continue

            drawDetailed3DRoundCoin(cx = sx, cy = sy, radius = 19f, rotAngle = c.phase * 0.85f)
        }

        // 8. Carnivorous Chomper Plant Enemies
        for (e in engine.enemies) {
            if (!e.alive) continue
            val sx = e.x - camX
            val sy = e.y - camY
            if (sx + e.w < -80f || sx > vWidth + 80f) continue

            val bob = sin(e.animTime) * 3.5f
            val chomp = abs(sin(e.animTime * 0.9f)) * 24f // jaw opening degrees
            translate(sx + e.w / 2f, sy + e.h) {
                scale(scaleX = if (e.dir < 0f) -1f else 1f, scaleY = 1f, pivot = Offset.Zero) {
                    // Creeping thorny leaf root-base
                    for (ang in listOf(-42f, -16f, 18f, 44f)) {
                        rotate(ang, pivot = Offset(0f, -2f)) {
                            drawOval(Color(0xFF065F46), Offset(-7f, -16f), Size(14f, 18f))
                            drawOval(Color(0xFF10B981), Offset(-4f, -14f), Size(8f, 12f))
                        }
                    }

                    // Swaying thorny stalk
                    val stalk = Path().apply {
                        moveTo(-2f, -6f)
                        quadraticTo(-10f, -24f, 4f, -34f - bob)
                    }
                    drawPath(stalk, color = Color(0xFF15803D), style = Stroke(width = 9f, cap = StrokeCap.Round))
                    drawPath(stalk, color = Color(0xFF4ADE80), style = Stroke(width = 3f, cap = StrokeCap.Round))

                    // Chomping carnivorous flower head facing forward (+X)
                    translate(left = 6f, top = -37f - bob) {
                        // Leafy collar sepals
                        rotate(-30f) { drawOval(Color(0xFF16A34A), Offset(-11f, -4f), Size(12f, 8f)) }
                        rotate(30f) { drawOval(Color(0xFF16A34A), Offset(-11f, -4f), Size(12f, 8f)) }

                        // Upper jaw
                        rotate(-10f - chomp) {
                            drawArc(
                                brush = Brush.radialGradient(listOf(Color(0xFFF43F5E), Color(0xFF9F1239))),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = true,
                                topLeft = Offset(-14f, -18f),
                                size = Size(34f, 24f)
                            )
                            drawArc(
                                color = Color(0xFFFDA4AF),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(-14f, -18f),
                                size = Size(34f, 24f),
                                style = Stroke(2f)
                            )
                            // White spots & fangs on upper jaw
                            drawCircle(Color(0xFFFEF08A), radius = 2.4f, center = Offset(-3f, -12f))
                            drawCircle(Color(0xFFFEF08A), radius = 2.0f, center = Offset(6f, -13f))
                            for (fx in listOf(4f, 11f, 17f)) {
                                val fang = Path().apply {
                                    moveTo(fx - 2.2f, -6f); lineTo(fx, -0.5f); lineTo(fx + 2.2f, -6f); close()
                                }
                                drawPath(fang, color = Color.White)
                            }
                        }

                        // Lower jaw
                        rotate(10f + chomp) {
                            drawArc(
                                brush = Brush.radialGradient(listOf(Color(0xFFE11D48), Color(0xFF881337))),
                                startAngle = 0f,
                                sweepAngle = 180f,
                                useCenter = true,
                                topLeft = Offset(-14f, -6f),
                                size = Size(34f, 22f)
                            )
                            for (fx in listOf(5f, 12f, 17f)) {
                                val fang = Path().apply {
                                    moveTo(fx - 2.2f, 5f); lineTo(fx, -0.5f); lineTo(fx + 2.2f, 5f); close()
                                }
                                drawPath(fang, color = Color.White)
                            }
                        }

                        // Glowing venomous eye on flower bulb
                        drawCircle(Color(0xFFBEF264), radius = 4.2f, center = Offset(-2f, -9f))
                        drawCircle(Color(0xFF1C1917), radius = 1.9f, center = Offset(-0.8f, -9f))
                    }
                }
            }
        }

        // 9. Player Wizard
        if (engine.screenMode != GameScreenMode.MENU) {
            val p = engine.player
            val px = p.x - camX
            val py = p.y - camY
            val walkBob = if (p.animState == PlayerAnimState.WALK) abs(sin(p.animTimer * 12f)) * 4f else 0f
            val legSwing = if (p.animState == PlayerAnimState.WALK) sin(p.animTimer * 12f) * 9f else 0f
            val staffAngle = if (p.animState == PlayerAnimState.JUMP) -0.35f else 0.12f
            val castProgress = if (p.castTimer > 0f) p.castTimer / p.castDuration else 0f

            translate(px + p.w / 2f, py + p.h) {
                scale(scaleX = if (p.flipH) -1f else 1f, scaleY = 1f, pivot = Offset.Zero) {
                    drawCharacterModel(
                        charId = engine.equippedCharacter,
                        time = time,
                        walkBob = walkBob,
                        legSwing = legSwing,
                        isBlinking = p.isBlinking,
                        staffAngle = staffAngle,
                        onGround = p.onGround,
                        excited = p.shootCooldown > 0f,
                        castProgress = castProgress
                    )
                }
            }
        }

        // 10. Foreground Moss Lip & Tall Reactive Ground Grass
        for (p in engine.platforms) {
            if (!p.hasGrass) continue
            val sx = p.x - camX
            val sy = p.y - camY
            if (sx + p.w < -80f || sx > vWidth + 80f) continue
            drawRect(Color(0xFF237A58), Offset(sx, sy - 7f), Size(p.w, 24f))
            var bx = 0f
            while (bx < p.w) {
                drawArc(
                    color = Color(0xFF34B87A),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(sx + bx - 2f, sy - 14f),
                    size = Size(32f, 34f)
                )
                bx += 28f
            }
        }

        for (blade in engine.grassBlades) {
            val bx = blade.x - camX
            val by = blade.y - camY
            if (bx < -40f || bx > vWidth + 40f) continue

            val idleSway = sin(time * 2.6f + blade.phase) * 0.12f
            val totalBend = (idleSway + blade.bendAngle).coerceIn(-1.35f, 1.35f)
            val tipX = bx + sin(totalBend) * blade.height * 0.92f
            val tipY = by - cos(totalBend * 0.75f) * blade.height
            val ctrlX = bx + sin(totalBend * 0.45f) * blade.height * 0.4f
            val ctrlY = by - blade.height * 0.55f

            val baseColor = when (blade.colorVariant) {
                0 -> Color(0xFF15803D)
                1 -> Color(0xFF059669)
                else -> Color(0xFF047857)
            }
            val tipColor = when (blade.colorVariant) {
                0 -> Color(0xFF6EE7B7)
                1 -> Color(0xFF4ADE80)
                else -> Color(0xFFA7F3D0)
            }

            val bladePath = Path().apply {
                moveTo(bx - blade.width * 0.5f, by + 2f)
                quadraticTo(ctrlX - blade.width * 0.28f, ctrlY, tipX, tipY)
                quadraticTo(ctrlX + blade.width * 0.28f, ctrlY, bx + blade.width * 0.5f, by + 2f)
                close()
            }
            drawPath(
                path = bladePath,
                brush = Brush.verticalGradient(
                    colors = listOf(tipColor, baseColor),
                    startY = tipY,
                    endY = by + 2f
                )
            )
            // Crisp highlight vein along blade edge
            val highlightPath = Path().apply {
                moveTo(bx, by)
                quadraticTo(ctrlX, ctrlY, tipX, tipY)
            }
            drawPath(
                path = highlightPath,
                color = Color(0x55ECFDF5),
                style = Stroke(width = 1.2f, cap = StrokeCap.Round)
            )
        }

        // 11. Projectiles & particles
        for (proj in engine.projectiles) {
            val px = proj.x - camX
            val py = proj.y - camY
            val style = proj.style
            val glowCol = style.colors[floor((time * 15f) % style.colors.size).toInt()]
            drawCircle(glowCol.copy(alpha = 0.45f), radius = style.radius * 0.9f, center = Offset(px, py))
            drawCircle(style.coreColor, radius = style.radius * 0.42f, center = Offset(px, py))
        }

        for (pt in engine.particles) {
            drawThematicParticle(
                x = pt.x - camX,
                y = pt.y - camY,
                size = pt.size,
                color = pt.color,
                kind = pt.type,
                alpha = pt.life / pt.maxLife,
                tSec = time
            )
        }

        // 12. Flash overlay
        if (engine.flashAlpha > 0f) {
            drawRect(
                color = engine.flashColor.copy(alpha = engine.flashAlpha.coerceIn(0f, 1f)),
                topLeft = Offset.Zero,
                size = Size(vWidth, vHeight)
            )
        }
    }
}

fun DrawScope.drawDetailed3DRoundCoin(
    cx: Float,
    cy: Float,
    radius: Float,
    rotAngle: Float
) {
    // Warm golden ambient glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x66FDE047), Color(0x22F59E0B), Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 1.95f
        ),
        radius = radius * 1.95f,
        center = Offset(cx, cy)
    )

    val cosA = cos(rotAngle)
    val sinA = sin(rotAngle)
    val scaleX = max(0.14f, abs(cosA))
    val rx = radius * scaleX
    val ry = radius

    // Extruded chunky 3D coin thickness
    val thickness = radius * 0.44f * sinA
    val frontX = cx + thickness * 0.5f
    val backX = cx - thickness * 0.5f

    // 1. Extruded 3D Cylindrical Side Rim (connects back face to front face)
    if (abs(thickness) > 0.8f) {
        val leftEdge = min(backX, frontX)
        val rightEdge = max(backX, frontX)

        // Back cap oval
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFB45309), Color(0xFF78350F)),
                startY = cy - ry,
                endY = cy + ry
            ),
            topLeft = Offset(backX - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f)
        )

        // Chunky metallic bridge body between back & front ovals
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFEF08A),
                    Color(0xFFD97706),
                    Color(0xFF92400E),
                    Color(0xFF78350F)
                ),
                startY = cy - ry,
                endY = cy + ry
            ),
            topLeft = Offset(leftEdge, cy - ry),
            size = Size(rightEdge - leftEdge, ry * 2f)
        )

        // Milled coin edge grooves for realistic chunky feel
        for (i in -3..3) {
            val ny = cy + (i / 4.2f) * ry
            drawLine(
                color = Color(0x6678350F),
                start = Offset(leftEdge, ny),
                end = Offset(rightEdge, ny),
                strokeWidth = 1.3f
            )
        }
    }

    // 2. Front Coin Face (round with raised metallic bevel)
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFD97706)),
            start = Offset(frontX - rx, cy - ry),
            end = Offset(frontX + rx, cy + ry)
        ),
        topLeft = Offset(frontX - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f)
    )

    // Outer crisp highlight rim
    drawOval(
        color = Color(0xFFFEF08A),
        topLeft = Offset(frontX - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 2.2f)
    )

    // 3. Recessed Inner Well (creates chunky stamped depth)
    val innerRx = rx * 0.72f
    val innerRy = ry * 0.72f
    if (innerRx > 2f) {
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFB45309), Color(0xFFD97706), Color(0xFFF59E0B)),
                start = Offset(frontX - innerRx, cy - innerRy),
                end = Offset(frontX + innerRx, cy + innerRy)
            ),
            topLeft = Offset(frontX - innerRx, cy - innerRy),
            size = Size(innerRx * 2f, innerRy * 2f)
        )
        drawOval(
            color = Color(0xFF78350F).copy(alpha = 0.65f),
            topLeft = Offset(frontX - innerRx, cy - innerRy),
            size = Size(innerRx * 2f, innerRy * 2f),
            style = Stroke(width = 1.4f)
        )

        // 4. Chunky Embossed Wizard Hat Emblem inside the round coin
        if (innerRx > 3.2f) {
            val hatScale = (innerRy / 14f).coerceIn(0.45f, 1.35f)
            val hatCone = Path().apply {
                moveTo(-5.8f, 2.2f)
                cubicTo(-5.0f, -2.5f, -3.2f, -6.2f, -0.8f, -8.5f)
                cubicTo(1.5f, -10.4f, 5.2f, -9.2f, 7.2f, -5.8f)
                cubicTo(7.9f, -4.4f, 7.2f, -3.2f, 5.8f, -3.5f)
                cubicTo(4.4f, -3.8f, 3.6f, -6.0f, 1.4f, -6.0f)
                cubicTo(0.8f, -3.0f, 2.5f, 0.2f, 5.6f, 2.2f)
                close()
            }
            val hatBrim = Path().apply {
                moveTo(-10.2f, 3.0f)
                quadraticTo(-4.8f, 1.2f, 0f, 2.4f)
                quadraticTo(5.0f, 3.6f, 10.2f, 2.6f)
                quadraticTo(11.0f, 4.4f, 8.2f, 5.0f)
                quadraticTo(1.0f, 6.2f, -7.8f, 5.0f)
                quadraticTo(-10.8f, 4.6f, -10.2f, 3.0f)
                close()
            }

            translate(left = frontX, top = cy + 1.0f * hatScale) {
                scale(scaleX = scaleX * hatScale, scaleY = hatScale, pivot = Offset.Zero) {
                    // Embossed drop shadow for 3D relief
                    translate(left = 0.8f, top = 1.2f) {
                        drawPath(hatCone, color = Color(0xAA78350F))
                        drawPath(hatBrim, color = Color(0xAA78350F))
                    }
                    // Raised golden wizard hat cone
                    drawPath(
                        path = hatCone,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFF59E0B)),
                            start = Offset(-6f, -9f),
                            end = Offset(7f, 3f)
                        )
                    )
                    drawPath(hatCone, color = Color(0xFFFEF9C3), style = Stroke(width = 0.9f))

                    // Raised golden wavy brim
                    drawPath(
                        path = hatBrim,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFF59E0B), Color(0xFFFEF9C3), Color(0xFFD97706)),
                            startX = -10f,
                            endX = 10f
                        )
                    )
                    drawPath(hatBrim, color = Color(0xFFFEF9C3), style = Stroke(width = 0.85f))

                    // Embossed hatband & tiny star
                    drawLine(
                        color = Color(0xFF92400E),
                        start = Offset(-5.4f, 1.8f),
                        end = Offset(5.2f, 1.8f),
                        strokeWidth = 1.5f
                    )
                    drawStarPath(
                        cx = -1.2f,
                        cy = -2.6f,
                        outerR = 1.8f,
                        innerR = 0.75f,
                        points = 4,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }

    // 5. Specular glint star on upper rim
    val glintAlpha = (0.35f + 0.65f * abs(sin(rotAngle * 1.5f))).coerceIn(0f, 1f)
    drawStarPath(
        cx = frontX - rx * 0.45f,
        cy = cy - ry * 0.52f,
        outerR = 4.8f * glintAlpha,
        innerR = 1.6f * glintAlpha,
        points = 4,
        color = Color.White.copy(alpha = glintAlpha * 0.92f)
    )
}
