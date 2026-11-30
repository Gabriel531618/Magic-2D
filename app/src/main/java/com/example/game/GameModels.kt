package com.example.game

import androidx.compose.ui.graphics.Color

enum class GameScreenMode {
    MENU,
    PLAYING
}

enum class ShopTab {
    CHARACTERS,
    MAGIC,
    UPGRADES
}

enum class HangingPlantType {
    GLOW_VINE,
    GLOW_MUSHROOM,
    FERN,
    BLOSSOM_VINE,
    CRYSTAL_VINE,
    VINE,
    ROOT
}

data class Platform(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val hasGrass: Boolean = true,
    val ceiling: Boolean = false
)

data class HangingPlant(
    val x: Float,
    val y: Float,
    val len: Float,
    val phase: Float,
    val type: HangingPlantType,
    val glowColor: Color,
    var swayAngle: Float = 0f,
    var swayVel: Float = 0f,
    var hitGlow: Float = 0f,
    var soundCooldown: Float = 0f
)

enum class BushKind {
    GLOW_SHRUB,
    LOTUS_CLUSTER,
    SPORE_MUSHROOMS,
    CRYSTAL_FLORA,
    BELL_FLOWER
}

data class CaveBush(
    val x: Float,
    val y: Float,
    val scale: Float,
    val phase: Float,
    val flowerColor: Color,
    val kind: BushKind = BushKind.GLOW_SHRUB,
    var sway: Float = 0f,
    var swayVel: Float = 0f,
    var soundCooldown: Float = 0f
)

data class GrassBlade(
    val x: Float,
    val y: Float,
    val height: Float,
    val width: Float,
    val phase: Float,
    val colorVariant: Int,
    var bendAngle: Float = 0f,
    var bendVel: Float = 0f,
    var particleCooldown: Float = 0f
)

data class BgPillar(
    val x: Float,
    val w: Float
)

data class CoinEntity(
    var x: Float,
    var y: Float,
    var collected: Boolean = false,
    var phase: Float = 0f
)

data class EnemyEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    val w: Float = 62f,
    val h: Float = 52f,
    var dir: Float = 1f,
    val speed: Float = 210f,
    var animTime: Float = 0f,
    var alive: Boolean = true
)

data class ProjectileEntity(
    var x: Float,
    var y: Float,
    val dir: Float,
    val speed: Float,
    var life: Float,
    var particleTimer: Float,
    val style: MagicStyleDef,
    val hitEnemyIds: MutableSet<Int> = mutableSetOf()
)

data class ParticleEntity(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
    val type: ParticleKind
)

data class AmbientSpore(
    val x: Float,
    val y: Float,
    val size: Float,
    val speedX: Float,
    val speedY: Float,
    val phase: Float,
    val color: Color
)

data class CheckpointState(
    val x: Float = 4020f,
    val y: Float = 640f,
    var activated: Boolean = false,
    var pulse: Float = 0f
)

data class GoalCrystalState(
    val x: Float = 7450f,
    val y: Float = 525f,
    val radius: Float = 48f
)

enum class PlayerAnimState {
    IDLE,
    WALK,
    JUMP
}

data class PlayerState(
    var x: Float = 220f,
    var y: Float = 520f,
    val w: Float = 52f,
    val h: Float = 78f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var onGround: Boolean = false,
    var flipH: Boolean = false,
    var animState: PlayerAnimState = PlayerAnimState.IDLE,
    var animTimer: Float = 0f,
    var blinkTimer: Float = 0f,
    var isBlinking: Boolean = false,
    var shootCooldown: Float = 0f,
    var castTimer: Float = 0f,
    val castDuration: Float = 0.34f,
    var auraTimer: Float = 0f
)

data class CameraState(
    var x: Float = 0f,
    var y: Float = 0f
)

data class InputState(
    var left: Boolean = false,
    var right: Boolean = false,
    var jumpHeld: Boolean = false,
    var jumpJustPressed: Boolean = false,
    var run: Boolean = false,
    var magicJustPressed: Boolean = false
)

object PhysicsConstants {
    const val VIRTUAL_HEIGHT = 900f
    const val SPEED = 460f
    const val JUMP_VELOCITY = -1120f
    const val GRAVITY = 2600f
    const val CAMERA_BOTTOM_LIMIT = 920f
    const val DEATH_Y = 1220f
    const val START_SPAWN_X = 220f
    const val START_SPAWN_Y = 520f
}
