package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

data class GameSnapshot(
    val level: Int,
    val coins: Int,
    val score: Int,
    val checkpointReached: Boolean,
    val activePerkName: String,
    val unlockedCharacters: Set<String>,
    val equippedCharacter: String,
    val unlockedMagic: Set<String>,
    val equippedMagic: String,
    val upgradeLevels: Map<String, Int>,
    val levelBannerVersion: Int,
    val bannerLevel: Int
)

class GameEngine(
    private val sound: SoundEngine,
    private val onStateChanged: (GameSnapshot) -> Unit
) {
    var screenMode: GameScreenMode = GameScreenMode.MENU
    var shopOpen: Boolean = false

    var level: Int = 1
    var coinsCount: Int = 0
    var score: Int = 0
    var checkpointReached: Boolean = false
    private var levelBannerVersion: Int = 0
    private var bannerLevel: Int = 1

    val unlockedCharacters = mutableSetOf("apprentice")
    var equippedCharacter: String = "apprentice"
    val unlockedMagic = mutableSetOf("rainbow")
    var equippedMagic: String = "rainbow"
    val upgradeLevels = mutableMapOf("boots" to 0, "wand" to 0, "magnet" to 0)

    var flashAlpha: Float = 0f
    var flashColor: Color = Color(0xFFEF4444)

    var worldMaxX: Float = 7920f
    private var activeRespawnX: Float = PhysicsConstants.START_SPAWN_X
    private var activeRespawnY: Float = PhysicsConstants.START_SPAWN_Y

    val platforms = mutableListOf<Platform>()
    val hangingPlants = mutableListOf<HangingPlant>()
    val caveBushes = mutableListOf<CaveBush>()
    val grassBlades = mutableListOf<GrassBlade>()
    val bgPillars = mutableListOf<BgPillar>()
    val coins = mutableListOf<CoinEntity>()
    val enemies = mutableListOf<EnemyEntity>()
    val projectiles = mutableListOf<ProjectileEntity>()
    val particles = mutableListOf<ParticleEntity>()

    var checkpoint = CheckpointState()
    var goalCrystal = GoalCrystalState()

    val ambientSpores: List<AmbientSpore> = List(65) { i ->
        AmbientSpore(
            x = ((i * 155) % 8800).toFloat(),
            y = 120f + ((i * 137) % 680),
            size = 2.5f + (i % 4),
            speedX = 12f + (i % 15),
            speedY = 16f + (i % 12),
            phase = i * 0.7f,
            color = when (i % 3) {
                0 -> Color(0xFF6EE7B7)
                1 -> Color(0xFF7DD3FC)
                else -> Color(0xFFF9A8D4)
            }
        )
    }

    val player = PlayerState()
    val camera = CameraState()
    val input = InputState()

    var elapsedTimeSec: Float = 0f
        private set

    init {
        generateLevel(1)
        emitSnapshot()
    }

    fun emitSnapshot() {
        val ch = GameCatalog.characterMap[equippedCharacter] ?: GameCatalog.characters.first()
        onStateChanged(
            GameSnapshot(
                level = level,
                coins = coinsCount,
                score = score,
                checkpointReached = checkpointReached,
                activePerkName = ch.perkName,
                unlockedCharacters = unlockedCharacters.toSet(),
                equippedCharacter = equippedCharacter,
                unlockedMagic = unlockedMagic.toSet(),
                equippedMagic = equippedMagic,
                upgradeLevels = upgradeLevels.toMap(),
                levelBannerVersion = levelBannerVersion,
                bannerLevel = bannerLevel
            )
        )
    }

    fun startNewRun() {
        shopOpen = false
        level = 1
        score = 0
        checkpointReached = false
        generateLevel(1)
        respawnAtActivePoint(withEntranceAnim = true)
        camera.x = 0f
        camera.y = 0f
        screenMode = GameScreenMode.PLAYING
        sound.updatePlaybackContext(playing = true, shopOpen = false)
        sound.startBgm()
        triggerLevelBanner(1)
        emitSnapshot()
    }

    fun returnToMenu() {
        shopOpen = false
        screenMode = GameScreenMode.MENU
        sound.updatePlaybackContext(playing = false, shopOpen = false)
        sound.stopBgm()
        emitSnapshot()
    }

    fun setShopOpenState(open: Boolean) {
        shopOpen = open
        sound.updatePlaybackContext(playing = screenMode == GameScreenMode.PLAYING, shopOpen = open)
    }

    fun buyOrEquipCharacter(id: String): Boolean {
        val ch = GameCatalog.characterMap[id] ?: return false
        if (unlockedCharacters.contains(id)) {
            equippedCharacter = id
            sound.playShopBuy()
            emitSnapshot()
            return true
        }
        if (coinsCount >= ch.cost) {
            coinsCount -= ch.cost
            unlockedCharacters.add(id)
            equippedCharacter = id
            sound.playShopBuy()
            emitSnapshot()
            return true
        }
        sound.playShopError()
        return false
    }

    fun buyOrEquipMagic(id: String): Boolean {
        val m = GameCatalog.magicStyleMap[id] ?: return false
        if (unlockedMagic.contains(id)) {
            equippedMagic = id
            sound.playShopBuy()
            emitSnapshot()
            return true
        }
        if (coinsCount >= m.cost) {
            coinsCount -= m.cost
            unlockedMagic.add(id)
            equippedMagic = id
            sound.playShopBuy()
            emitSnapshot()
            return true
        }
        sound.playShopError()
        return false
    }

    fun buyUpgrade(id: String): Boolean {
        val u = GameCatalog.statUpgradeMap[id] ?: return false
        val lv = upgradeLevels[id] ?: 0
        if (lv >= u.maxLevel) return false
        val cost = u.costs[lv]
        if (coinsCount >= cost) {
            coinsCount -= cost
            upgradeLevels[id] = lv + 1
            sound.playShopBuy()
            emitSnapshot()
            return true
        }
        sound.playShopError()
        return false
    }

    private fun triggerLevelBanner(lv: Int) {
        bannerLevel = lv
        levelBannerVersion += 1
    }

    private fun addScore(basePts: Int) {
        val ch = GameCatalog.characterMap[equippedCharacter] ?: GameCatalog.characters.first()
        score += kotlin.math.round(basePts * ch.scoreMult).toInt()
    }

    fun generateLevel(levelNum: Int) {
        val seedOffset = levelNum * 17.3f
        fun rand(n: Float): Float {
            val s = sin(n * 91.7f + seedOffset) * 43758.5453f
            return s - floor(s)
        }

        val difficulty = min(1.65f, 1f + (levelNum - 1) * 0.08f)
        val glowPalette = listOf(
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
            Color(0xFFFDE047),
            Color(0xFF34D399),
            Color(0xFFC084FC),
            Color(0xFF22D3EE)
        )
        val plantTypes = HangingPlantType.entries

        platforms.clear()
        platforms.addAll(
            listOf(
                Platform(0f, 660f, 1240f, 360f, true),
                Platform(520f, 460f, 300f, 64f, true),
                Platform(940f, 315f, 230f, 56f, true),
                Platform(1420f, 660f, 940f, 360f, true),
                Platform(1720f, 455f, 320f, 64f, true),
                Platform(2540f, 620f, 1080f, 400f, true),
                Platform(2840f, 390f, 420f, 64f, true),
                Platform(3420f, 280f, 220f, 54f, true),
                Platform(3780f, 640f, 480f, 380f, true),
                Platform(4440f, 620f, 920f, 400f, true),
                Platform(4720f, 410f, 340f, 60f, true),
                Platform(5540f, 560f, 250f, 64f, true),
                Platform(5950f, 445f, 270f, 64f, true),
                Platform(6380f, 520f, 270f, 64f, true),
                Platform(6820f, 620f, 1120f, 400f, true)
            )
        )

        var cursorX = 7820f
        val extraChambers = min(4, (levelNum - 1) / 2)
        for (c in 0 until extraChambers) {
            val stepY = 580f + sin(c * 1.4f + levelNum) * 65f
            platforms.add(Platform(cursorX + 160f, stepY, 250f, 60f, true))
            platforms.add(Platform(cursorX + 560f, 620f, 720f, 400f, true))
            cursorX += 1280f
        }

        val finalPlat = platforms.last()
        worldMaxX = finalPlat.x + finalPlat.w + 140f

        platforms.add(Platform(-160f, -200f, 160f, 1300f, hasGrass = false))
        var cx = 180f
        while (cx < worldMaxX - 400f) {
            platforms.add(Platform(cx, -10f, 980f, 130f, hasGrass = false, ceiling = true))
            cx += 1280f
        }
        platforms.add(Platform(worldMaxX - 60f, 40f, 160f, 1000f, hasGrass = false))

        checkpoint = CheckpointState(x = 4020f, y = 640f, activated = false, pulse = 0f)
        activeRespawnX = PhysicsConstants.START_SPAWN_X
        activeRespawnY = PhysicsConstants.START_SPAWN_Y
        checkpointReached = false

        goalCrystal = GoalCrystalState(
            x = finalPlat.x + finalPlat.w - 280f,
            y = finalPlat.y - 95f,
            radius = 48f
        )

        hangingPlants.clear()
        caveBushes.clear()
        grassBlades.clear()
        val bushKinds = BushKind.entries
        for (i in platforms.indices) {
            val p = platforms[i]
            if (p.ceiling && p.w > 300f) {
                val count = (p.w / 82f).toInt()
                for (k in 0 until count) {
                    val px = p.x + 52f + k * 82f + (rand(i * 30f + k) - 0.5f) * 24f
                    val tIdx = (rand(i * 50f + k) * plantTypes.size).toInt().coerceIn(0, plantTypes.lastIndex)
                    val gIdx = (rand(i * 70f + k) * glowPalette.size).toInt().coerceIn(0, glowPalette.lastIndex)
                    hangingPlants.add(
                        HangingPlant(
                            x = px,
                            y = p.y + p.h,
                            len = 90f + rand(i * 90f + k) * 110f,
                            phase = rand(i * 11f + k) * (2f * PI.toFloat()),
                            type = plantTypes[tIdx],
                            glowColor = glowPalette[gIdx]
                        )
                    )
                }
            } else if (p.hasGrass) {
                // Place multiple varied, cool interactive plants across every grassy platform
                val bushCount = when {
                    p.w >= 900f -> 4
                    p.w >= 420f -> 2
                    p.w >= 200f -> 1
                    else -> 0
                }
                for (bIdx in 0 until bushCount) {
                    val frac = (bIdx + 0.55f + (rand(i * 19f + bIdx * 5f) - 0.5f) * 0.28f) / bushCount.toFloat()
                    val bx = (p.x + p.w * frac).coerceIn(p.x + 48f, p.x + p.w - 48f)
                    if (kotlin.math.abs(bx - checkpoint.x) < 95f) continue
                    val kindIdx = (rand(i * 37f + bIdx * 13f) * bushKinds.size).toInt().coerceIn(0, bushKinds.lastIndex)
                    caveBushes.add(
                        CaveBush(
                            x = bx,
                            y = p.y,
                            scale = 0.88f + rand(i * 23f + bIdx * 3f) * 0.42f,
                            phase = rand(i * 29f + bIdx) * (2f * PI.toFloat()),
                            flowerColor = glowPalette[(i + bIdx * 2) % glowPalette.size],
                            kind = bushKinds[kindIdx]
                        )
                    )
                }

                var gx = p.x + 12f
                var gIdx = 0
                while (gx < p.x + p.w - 12f) {
                    val r1 = rand(i * 101f + gIdx * 7.3f)
                    val r2 = rand(i * 137f + gIdx * 11.1f)
                    grassBlades.add(
                        GrassBlade(
                            x = gx + (r1 - 0.5f) * 6f,
                            y = p.y + 2f,
                            height = 28f + r1 * 24f,
                            width = 7.5f + r2 * 4.5f,
                            phase = r2 * (2f * PI.toFloat()),
                            colorVariant = gIdx % 3
                        )
                    )
                    gx += 15f + r2 * 7f
                    gIdx++
                }
            }
        }

        bgPillars.clear()
        var px = 180f
        while (px < worldMaxX) {
            bgPillars.add(BgPillar(px, 150f + floor(rand(px) * 70f)))
            px += 620f
        }

        coins.clear()
        for (i in platforms.indices) {
            val p = platforms[i]
            if (!p.hasGrass || p.w < 200f) continue
            val coinCount = if (p.w > 700f) 3 else 2
            for (c in 0 until coinCount) {
                val frac = (c + 1f) / (coinCount + 1f)
                coins.add(
                    CoinEntity(
                        x = p.x + p.w * frac,
                        y = p.y - 60f,
                        collected = false,
                        phase = rand(i * 13f + c) * (2f * PI.toFloat())
                    )
                )
            }
        }

        enemies.clear()
        var enemyIdCounter = 1
        val enemyCandidates = platforms.filter { it.hasGrass && it.w >= 700f && it.x > 1300f }
        enemyCandidates.forEachIndexed { idx, p ->
            val countOnDeck = if (levelNum >= 3 && p.w > 900f) 2 else 1
            for (e in 0 until countOnDeck) {
                val ex = p.x + 240f + e * 380f
                if (abs(ex - checkpoint.x) < 160f) continue
                enemies.add(
                    EnemyEntity(
                        id = enemyIdCounter++,
                        x = ex,
                        y = p.y - 52f,
                        dir = if (e % 2 == 0) 1f else -1f,
                        speed = (210f + idx * 14f) * difficulty,
                        animTime = rand(idx * 7f + e) * 4f,
                        alive = true
                    )
                )
            }
        }

        projectiles.clear()
        particles.clear()
    }

    private fun respawnAtActivePoint(withEntranceAnim: Boolean) {
        player.x = activeRespawnX
        player.y = if (withEntranceAnim) activeRespawnY - 140f else activeRespawnY
        player.vx = 0f
        player.vy = if (withEntranceAnim) -240f else 0f
        player.onGround = false
        player.flipH = false
        player.animState = PlayerAnimState.IDLE
        player.shootCooldown = 0f
        player.castTimer = if (withEntranceAnim) 0.34f else 0f

        if (withEntranceAnim) {
            val charDef = GameCatalog.characterMap[equippedCharacter] ?: GameCatalog.characters.first()
            for (i in 0 until 22) {
                val ang = (2f * PI.toFloat() * i) / 22f
                val spd = 110f + Random.nextFloat() * 180f
                particles.add(
                    ParticleEntity(
                        x = player.x + player.w / 2f,
                        y = player.y + player.h / 2f,
                        vx = cos(ang) * spd,
                        vy = sin(ang) * spd - 40f,
                        life = 0.65f,
                        maxLife = 0.65f,
                        size = 6f + Random.nextFloat() * 5f,
                        color = charDef.auraColors[i % charDef.auraColors.size],
                        type = charDef.particleType
                    )
                )
            }
        }
    }

    private fun killPlayer() {
        sound.playHurt()
        flashColor = Color(0xFFEF4444)
        flashAlpha = 0.45f
        val charDef = GameCatalog.characterMap[equippedCharacter] ?: GameCatalog.characters.first()
        for (i in 0 until 18) {
            val ang = (2f * PI.toFloat() * i) / 18f
            val spd = 120f + Random.nextFloat() * 180f
            particles.add(
                ParticleEntity(
                    x = player.x + player.w / 2f,
                    y = player.y + player.h / 2f,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    life = 0.55f,
                    maxLife = 0.55f,
                    size = 6f + Random.nextFloat() * 5f,
                    color = charDef.auraColors[i % charDef.auraColors.size],
                    type = charDef.particleType
                )
            )
        }
        respawnAtActivePoint(true)
    }

    private fun rectIntersect(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean = ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by

    private fun raycastFloorAhead(enemy: EnemyEntity): Boolean {
        val probeX = if (enemy.dir > 0f) enemy.x + enemy.w + 18f else enemy.x - 18f
        val probeY = enemy.y + enemy.h + 12f
        for (p in platforms) {
            if (probeX >= p.x && probeX <= p.x + p.w && probeY >= p.y && probeY <= p.y + p.h) {
                return true
            }
        }
        return false
    }

    private fun emitPlantBurst(x: Float, y: Float, color: Color, count: Int) {
        for (i in 0 until count) {
            val ang = -PI.toFloat() * Random.nextFloat()
            val spd = 45f + Random.nextFloat() * 110f
            particles.add(
                ParticleEntity(
                    x = x + (Random.nextFloat() - 0.5f) * 18f,
                    y = y + (Random.nextFloat() - 0.5f) * 14f,
                    vx = cos(ang) * spd + (Random.nextFloat() - 0.5f) * 60f,
                    vy = sin(ang) * spd - 20f,
                    life = 0.45f + Random.nextFloat() * 0.25f,
                    maxLife = 0.7f,
                    size = 3.5f + Random.nextFloat() * 4f,
                    color = color,
                    type = ParticleKind.SPARKLE
                )
            )
        }
    }

    private fun updateFloraPhysics(dt: Float) {
        val moveFactor = max(0.65f, min(2.2f, abs(player.vx) / 360f + 0.8f))

        for (pl in hangingPlants) {
            if (pl.soundCooldown > 0f) pl.soundCooldown = max(0f, pl.soundCooldown - dt)
            if (pl.hitGlow > 0f) pl.hitGlow = max(0f, pl.hitGlow - dt * 2.2f)

            val accel = -42f * pl.swayAngle - 5.5f * pl.swayVel
            pl.swayVel += accel * dt
            pl.swayAngle += pl.swayVel * dt

            val currentTipX = pl.x + sin(elapsedTimeSec * 2.1f + pl.phase) * 14f + pl.swayAngle * 24f
            val currentTipY = pl.y + pl.len * 0.65f
            val boxX = min(pl.x, currentTipX) - 24f
            val boxW = abs(currentTipX - pl.x) + 48f

            if (screenMode == GameScreenMode.PLAYING &&
                rectIntersect(player.x, player.y, player.w, player.h, boxX, pl.y, boxW, pl.len + 18f)
            ) {
                val pushDir = if (player.vx >= 0f) 1f else -1f
                pl.swayVel += pushDir * 6.2f * moveFactor * dt * 20f
                pl.swayAngle = (pl.swayAngle + pushDir * 0.14f * moveFactor).coerceIn(-1.35f, 1.35f)
                pl.hitGlow = 1f
                if (pl.soundCooldown <= 0f) {
                    pl.soundCooldown = 0.35f
                    sound.playPlantRustle()
                    emitPlantBurst(currentTipX, pl.y + pl.len * 0.85f, pl.glowColor, 6)
                }
            }

            for (proj in projectiles) {
                val dist = hypot(proj.x - currentTipX, proj.y - currentTipY)
                if (dist < proj.style.radius + 36f) {
                    pl.swayVel += proj.dir * 9.5f
                    pl.hitGlow = 1f
                    emitPlantBurst(currentTipX, pl.y + pl.len * 0.85f, pl.glowColor, 5)
                }
            }
        }

        for (b in caveBushes) {
            if (b.soundCooldown > 0f) b.soundCooldown = max(0f, b.soundCooldown - dt)
            val accel = -48f * b.sway - 6.0f * b.swayVel
            b.swayVel += accel * dt
            b.sway += b.swayVel * dt

            if (screenMode == GameScreenMode.PLAYING &&
                rectIntersect(
                    player.x, player.y, player.w, player.h,
                    b.x - 36f * b.scale, b.y - 42f * b.scale, 72f * b.scale, 46f * b.scale
                )
            ) {
                val pushDir = if (player.vx >= 0f) 1f else -1f
                b.swayVel += pushDir * 5.8f * moveFactor * dt * 18f
                b.sway = (b.sway + pushDir * 0.12f * moveFactor).coerceIn(-1.1f, 1.1f)
                if (b.soundCooldown <= 0f) {
                    b.soundCooldown = 0.35f
                    sound.playPlantRustle()
                    emitPlantBurst(b.x, b.y - 20f * b.scale, b.flowerColor, 7)
                }
            }
        }

        val playerCenterX = player.x + player.w / 2f
        val playerFeetY = player.y + player.h
        val isPlayerMoving = abs(player.vx) > 25f
        for (blade in grassBlades) {
            if (blade.particleCooldown > 0f) {
                blade.particleCooldown = max(0f, blade.particleCooldown - dt)
            }

            // Spring-damper physics so grass bends smoothly and bounces back
            val accel = -88f * blade.bendAngle - 7.8f * blade.bendVel
            blade.bendVel += accel * dt
            blade.bendAngle = (blade.bendAngle + blade.bendVel * dt).coerceIn(-1.25f, 1.25f)

            if (screenMode == GameScreenMode.PLAYING) {
                val dx = blade.x - playerCenterX
                val dy = abs(playerFeetY - blade.y)
                if (abs(dx) < 42f && dy < 52f) {
                    val proximity = 1f - (abs(dx) / 42f)
                    val pushDir = when {
                        isPlayerMoving -> sign(player.vx)
                        dx >= 0f -> 1f
                        else -> -1f
                    }
                    val walkForce = if (isPlayerMoving) moveFactor * 18f else 4.5f
                    blade.bendVel += pushDir * walkForce * proximity * dt * 26f
                    blade.bendAngle = (blade.bendAngle + pushDir * 0.16f * proximity * moveFactor).coerceIn(-1.25f, 1.25f)

                    if (isPlayerMoving && player.onGround && blade.particleCooldown <= 0f && Random.nextFloat() < 0.28f) {
                        blade.particleCooldown = 0.32f
                        particles.add(
                            ParticleEntity(
                                x = blade.x,
                                y = blade.y - blade.height * 0.5f,
                                vx = -pushDir * (28f + Random.nextFloat() * 48f),
                                vy = -35f - Random.nextFloat() * 55f,
                                life = 0.38f,
                                maxLife = 0.38f,
                                size = 3.2f + Random.nextFloat() * 2.5f,
                                color = if (blade.colorVariant == 0) Color(0xFF6EE7B7) else Color(0xFF34D399),
                                type = ParticleKind.LEAF
                            )
                        )
                    }
                }
            }

            for (proj in projectiles) {
                val pdx = abs(proj.x - blade.x)
                val pdy = abs(proj.y - (blade.y - blade.height * 0.5f))
                if (pdx < proj.style.radius + 26f && pdy < 52f) {
                    blade.bendVel += proj.dir * 16f
                }
            }
        }
    }

    private fun spawnMagicProjectile() {
        val style = GameCatalog.magicStyleMap[equippedMagic] ?: GameCatalog.magicStyles.first()
        val charDef = GameCatalog.characterMap[equippedCharacter] ?: GameCatalog.characters.first()
        val wandLv = upgradeLevels["wand"] ?: 0
        val dir = if (player.flipH) -1f else 1f
        val spawnX = if (player.flipH) player.x - 18f else player.x + player.w + 18f
        val spawnY = player.y + player.h * 0.45f

        player.castTimer = player.castDuration

        for (i in 0 until 16) {
            val spread = (Random.nextFloat() - 0.5f) * 1.4f
            val spd = 130f + Random.nextFloat() * 210f
            val col = if (i % 2 == 0) style.colors[i % style.colors.size] else charDef.auraColors[i % charDef.auraColors.size]
            particles.add(
                ParticleEntity(
                    x = spawnX,
                    y = spawnY,
                    vx = dir * cos(spread) * spd,
                    vy = sin(spread) * spd - 25f,
                    life = 0.38f,
                    maxLife = 0.38f,
                    size = 5f + Random.nextFloat() * 4.5f,
                    color = col,
                    type = charDef.particleType
                )
            )
        }

        projectiles.add(
            ProjectileEntity(
                x = spawnX,
                y = spawnY,
                dir = dir,
                speed = 980f * style.speedMult * (1f + wandLv * 0.16f) * (0.9f + charDef.castMult * 0.1f),
                life = 2.0f,
                particleTimer = 0f,
                style = style
            )
        )
        sound.playMagic()
    }

    private fun advanceToNextLevel() {
        level += 1
        addScore(500 * level)
        coinsCount += 2
        sound.playLevelUp()
        flashColor = Color(0xFF38BDF8)
        flashAlpha = 0.28f

        generateLevel(level)
        respawnAtActivePoint(true)
        camera.x = 0f
        camera.y = 0f
        triggerLevelBanner(level)
        emitSnapshot()
    }

    fun update(dtRaw: Float, virtualWidth: Float, virtualHeight: Float) {
        val dt = dtRaw.coerceAtMost(0.05f)
        elapsedTimeSec += dt

        if (flashAlpha > 0f) {
            flashAlpha = max(0f, flashAlpha - dt * 1.4f)
        }
        if (checkpoint.pulse > 0f) {
            checkpoint.pulse = max(0f, checkpoint.pulse - dt * 1.6f)
        }

        if (shopOpen) {
            input.jumpJustPressed = false
            input.magicJustPressed = false
            return
        }

        if (screenMode != GameScreenMode.PLAYING) {
            camera.x = (180f + sin(elapsedTimeSec * 0.4f) * 140f).coerceAtLeast(0f)
            camera.y = -40f
            updateFloraPhysics(dt)
            for (i in particles.indices.reversed()) {
                val pt = particles[i]
                pt.x += pt.vx * dt
                pt.y += pt.vy * dt
                pt.life -= dt
                if (pt.life <= 0f) particles.removeAt(i)
            }
            input.jumpJustPressed = false
            input.magicJustPressed = false
            return
        }

        val activeChar = GameCatalog.characterMap[equippedCharacter] ?: GameCatalog.characters.first()
        var snapshotDirty = false

        player.vy += PhysicsConstants.GRAVITY * dt
        if (input.jumpJustPressed && player.onGround) {
            player.vy = PhysicsConstants.JUMP_VELOCITY * activeChar.jumpMult
            player.onGround = false
            sound.playJump()
        }

        val bootsLv = upgradeLevels["boots"] ?: 0
        val bootsBonus = 1f + bootsLv * 0.18f
        val runMultiplier = (if (input.run) 2.0f else 1.0f) * bootsBonus * activeChar.speedMult
        val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)

        if (moveDir != 0f) {
            player.vx = moveDir * PhysicsConstants.SPEED * runMultiplier
            player.flipH = moveDir < 0f
        } else {
            val decel = PhysicsConstants.SPEED * runMultiplier * 12f * dt
            if (abs(player.vx) <= decel) player.vx = 0f
            else player.vx -= sign(player.vx) * decel
        }

        player.x += player.vx * dt
        for (p in platforms) {
            if (rectIntersect(player.x, player.y, player.w, player.h, p.x, p.y, p.w, p.h)) {
                if (player.vx > 0f) {
                    player.x = p.x - player.w
                    player.vx = 0f
                } else if (player.vx < 0f) {
                    player.x = p.x + p.w
                    player.vx = 0f
                }
            }
        }

        player.y += player.vy * dt
        player.onGround = false
        for (p in platforms) {
            if (rectIntersect(player.x, player.y, player.w, player.h, p.x, p.y, p.w, p.h)) {
                if (player.vy > 0f) {
                    player.y = p.y - player.h
                    player.vy = 0f
                    player.onGround = true
                } else if (player.vy < 0f) {
                    player.y = p.y + p.h
                    player.vy = 0f
                }
            }
        }

        if (!player.onGround) {
            player.animState = PlayerAnimState.JUMP
        } else if (abs(player.vx) > 20f) {
            player.animState = PlayerAnimState.WALK
            player.animTimer += dt * (if (input.run) 1.55f else 1.0f)
        } else {
            player.animState = PlayerAnimState.IDLE
            player.animTimer = 0f
        }

        player.blinkTimer += dt
        if (!player.isBlinking && player.blinkTimer > 2.8f) {
            player.isBlinking = true
            player.blinkTimer = 0f
        } else if (player.isBlinking && player.blinkTimer > 0.14f) {
            player.isBlinking = false
            player.blinkTimer = 0f
        }

        if (player.castTimer > 0f) {
            player.castTimer = max(0f, player.castTimer - dt)
        }
        if (player.shootCooldown > 0f) player.shootCooldown -= dt
        if (input.magicJustPressed && player.shootCooldown <= 0f) {
            spawnMagicProjectile()
            val wandLv = upgradeLevels["wand"] ?: 0
            val baseCd = max(0.11f, 0.25f - wandLv * 0.045f)
            player.shootCooldown = max(0.08f, baseCd / activeChar.castMult)
        }

        player.auraTimer += dt
        if (player.auraTimer >= 0.12f) {
            player.auraTimer = 0f
            val col = activeChar.auraColors[Random.nextInt(activeChar.auraColors.size)]
            particles.add(
                ParticleEntity(
                    x = player.x + player.w / 2f + (Random.nextFloat() - 0.5f) * 34f,
                    y = player.y + player.h * (0.25f + Random.nextFloat() * 0.6f),
                    vx = (Random.nextFloat() - 0.5f) * 35f,
                    vy = if (activeChar.particleType == ParticleKind.LEAF || activeChar.particleType == ParticleKind.FROST) 26f else -36f,
                    life = 0.55f,
                    maxLife = 0.55f,
                    size = 4f + Random.nextFloat() * 3f,
                    color = col,
                    type = activeChar.particleType
                )
            )
        }

        if (!checkpoint.activated) {
            if (rectIntersect(player.x, player.y, player.w, player.h, checkpoint.x - 36f, checkpoint.y - 110f, 72f, 115f)) {
                checkpoint.activated = true
                checkpoint.pulse = 1f
                activeRespawnX = checkpoint.x - 16f
                activeRespawnY = checkpoint.y - 90f
                checkpointReached = true
                addScore(250)
                snapshotDirty = true
                sound.playCheckpoint()

                for (k in 0 until 24) {
                    val ang = (2f * PI.toFloat() * k) / 24f
                    val spd = 90f + Random.nextFloat() * 170f
                    particles.add(
                        ParticleEntity(
                            x = checkpoint.x,
                            y = checkpoint.y - 65f,
                            vx = cos(ang) * spd,
                            vy = sin(ang) * spd - 40f,
                            life = 0.7f,
                            maxLife = 0.7f,
                            size = 5f + Random.nextFloat() * 4f,
                            color = if (k % 2 == 0) Color(0xFF34D399) else Color(0xFFFDE047),
                            type = ParticleKind.STARLIGHT
                        )
                    )
                }
            }
        }

        if (player.y > PhysicsConstants.DEATH_Y) {
            killPlayer()
        }

        for (i in projectiles.indices.reversed()) {
            val proj = projectiles[i]
            proj.x += proj.dir * proj.speed * dt
            proj.life -= dt
            proj.particleTimer += dt

            val pStyle = proj.style
            if (proj.particleTimer >= 0.018f) {
                proj.particleTimer = 0f
                for (k in 0 until 3) {
                    val col = pStyle.colors[Random.nextInt(pStyle.colors.size)]
                    particles.add(
                        ParticleEntity(
                            x = proj.x,
                            y = proj.y + (Random.nextFloat() - 0.5f) * (pStyle.radius * 0.8f),
                            vx = -proj.dir * (90f + Random.nextFloat() * 140f),
                            vy = (Random.nextFloat() - 0.5f) * 140f,
                            life = 0.42f,
                            maxLife = 0.42f,
                            size = (pStyle.radius * 0.22f) + Random.nextFloat() * 5f,
                            color = col,
                            type = activeChar.particleType
                        )
                    )
                }
            }

            var removeProj = proj.life <= 0f
            val r = pStyle.radius
            for (enemy in enemies) {
                if (!enemy.alive || proj.hitEnemyIds.contains(enemy.id)) continue
                if (rectIntersect(proj.x - r, proj.y - r, r * 2f, r * 2f, enemy.x, enemy.y, enemy.w, enemy.h)) {
                    enemy.alive = false
                    proj.hitEnemyIds.add(enemy.id)
                    if (!pStyle.piercing) removeProj = true
                    addScore(1000)
                    snapshotDirty = true
                    sound.playEnemyHit()

                    coins.add(
                        CoinEntity(
                            x = enemy.x + enemy.w / 2f,
                            y = enemy.y + enemy.h / 2f - 10f,
                            collected = false,
                            phase = 0f
                        )
                    )

                    for (k in 0 until 24) {
                        val ang = (2f * PI.toFloat() * k) / 24f
                        val spd = 110f + Random.nextFloat() * 240f
                        particles.add(
                            ParticleEntity(
                                x = enemy.x + enemy.w / 2f,
                                y = enemy.y + enemy.h / 2f,
                                vx = cos(ang) * spd,
                                vy = sin(ang) * spd - 80f,
                                life = 0.65f,
                                maxLife = 0.65f,
                                size = 7f + Random.nextFloat() * 6f,
                                color = when (k % 3) {
                                    0 -> Color(0xFFF43F5E)
                                    1 -> Color(0xFF34D399)
                                    else -> pStyle.colors[k % pStyle.colors.size]
                                },
                                type = if (k % 2 == 0) ParticleKind.LEAF else activeChar.particleType
                            )
                        )
                    }
                    if (removeProj) break
                }
            }

            if (removeProj) {
                projectiles.removeAt(i)
            }
        }

        val magnetLv = upgradeLevels["magnet"] ?: 0
        val magnetRadius = if (magnetLv > 0) 150f + magnetLv * 115f else 0f
        val pcx = player.x + player.w / 2f
        val pcy = player.y + player.h / 2f

        for (coin in coins) {
            if (coin.collected) continue
            coin.phase += dt * 4.5f

            if (magnetRadius > 0f) {
                val dx = pcx - coin.x
                val dy = pcy - coin.y
                val dist = hypot(dx, dy)
                if (dist < magnetRadius && dist > 1f) {
                    val pullSpeed = 480f + magnetLv * 160f
                    coin.x += (dx / dist) * pullSpeed * dt
                    coin.y += (dy / dist) * pullSpeed * dt
                }
            }

            if (rectIntersect(player.x, player.y, player.w, player.h, coin.x - 20f, coin.y - 20f, 40f, 40f)) {
                coin.collected = true
                coinsCount += 1
                addScore(100)
                snapshotDirty = true
                sound.playCoin()

                for (k in 0 until 12) {
                    val ang = (2f * PI.toFloat() * k) / 12f
                    val spd = 90f + Random.nextFloat() * 120f
                    particles.add(
                        ParticleEntity(
                            x = coin.x,
                            y = coin.y,
                            vx = cos(ang) * spd,
                            vy = sin(ang) * spd - 50f,
                            life = 0.45f,
                            maxLife = 0.45f,
                            size = 5f + Random.nextFloat() * 4f,
                            color = Color(0xFFFDE047),
                            type = ParticleKind.STARLIGHT
                        )
                    )
                }
            }
        }

        for (enemy in enemies) {
            if (!enemy.alive) continue
            enemy.animTime += dt * 7f
            if (!raycastFloorAhead(enemy)) {
                enemy.dir *= -1f
            }
            enemy.x += enemy.dir * enemy.speed * dt
            for (p in platforms) {
                if (p.hasGrass && rectIntersect(enemy.x, enemy.y, enemy.w, enemy.h, p.x, p.y, p.w, p.h)) {
                    enemy.dir *= -1f
                    enemy.x += enemy.dir * 8f
                    break
                }
            }
            if (rectIntersect(player.x, player.y, player.w, player.h, enemy.x, enemy.y, enemy.w, enemy.h)) {
                killPlayer()
                break
            }
        }

        updateFloraPhysics(dt)

        for (i in particles.indices.reversed()) {
            val pt = particles[i]
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.life -= dt
            if (pt.life <= 0f) particles.removeAt(i)
        }

        val gdx = (player.x + player.w / 2f) - goalCrystal.x
        val gdy = (player.y + player.h / 2f) - goalCrystal.y
        if (hypot(gdx, gdy) < goalCrystal.radius + 38f) {
            advanceToNextLevel()
        } else if (snapshotDirty) {
            emitSnapshot()
        }

        // Smooth camera tracking
        val targetX = player.x + player.w / 2f - virtualWidth * 0.42f
        val targetY = player.y + player.h / 2f - virtualHeight * 0.54f
        camera.x += (targetX - camera.x) * min(1f, dt * 8f)
        camera.y += (targetY - camera.y) * min(1f, dt * 8f)
        val maxCamX = max(0f, worldMaxX - virtualWidth)
        camera.x = camera.x.coerceIn(0f, maxCamX)
        val maxCamY = max(-180f, PhysicsConstants.CAMERA_BOTTOM_LIMIT - virtualHeight)
        camera.y = camera.y.coerceIn(-180f, maxCamY)

        input.jumpJustPressed = false
        input.magicJustPressed = false
    }
}
