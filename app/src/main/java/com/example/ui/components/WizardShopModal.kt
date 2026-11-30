package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameCatalog
import com.example.game.MagicStyleDef
import com.example.game.ShopTab
import com.example.game.StatUpgradeDef
import com.example.game.WizardCharacterDef
import com.example.ui.GameUiState
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WizardShopModal(
    uiState: GameUiState,
    onSelectTab: (ShopTab) -> Unit,
    onCharacterAction: (String) -> Unit,
    onMagicAction: (String) -> Unit,
    onUpgradeAction: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snap = uiState.snapshot
    var animTimeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    val dt = ((ns - lastNs) / 1_000_000_000f).coerceAtMost(0.05f)
                    animTimeSec += dt
                }
                lastNs = ns
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xE0081418))
            .safeDrawingPadding()
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 1020.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF122B32),
            border = BorderStroke(3.dp, Color(0xFF34D399))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xB809161A))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shop_title),
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFFFDE047),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x2EF59E0B))
                                .border(2.dp, Color(0xFFFBBF24), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${snap.coins} Coins",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFFFDE047)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEF4444))
                                .border(2.dp, Color(0xFFFCA5A5), RoundedCornerShape(12.dp))
                                .clickable(onClick = onClose)
                                .testTag("shop_close_button")
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.resume_game),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x7309161A))
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShopTabChip("Wizards (24)", uiState.activeShopTab == ShopTab.CHARACTERS, "tab_characters") {
                        onSelectTab(ShopTab.CHARACTERS)
                    }
                    ShopTabChip("Magic Styles", uiState.activeShopTab == ShopTab.MAGIC, "tab_magic") {
                        onSelectTab(ShopTab.MAGIC)
                    }
                    ShopTabChip("Upgrades", uiState.activeShopTab == ShopTab.UPGRADES, "tab_upgrades") {
                        onSelectTab(ShopTab.UPGRADES)
                    }
                }

                // Content Grid
                when (uiState.activeShopTab) {
                    ShopTab.CHARACTERS -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 190.dp),
                            contentPadding = PaddingValues(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(GameCatalog.characters, key = { _, it -> it.id }) { idx, ch ->
                                val owned = snap.unlockedCharacters.contains(ch.id)
                                val equipped = snap.equippedCharacter == ch.id
                                CharacterShopCard(
                                    charDef = ch,
                                    phaseOffset = idx * 1.15f,
                                    animTimeSec = animTimeSec,
                                    owned = owned,
                                    equipped = equipped,
                                    canAfford = snap.coins >= ch.cost,
                                    onAction = { onCharacterAction(ch.id) }
                                )
                            }
                        }
                    }

                    ShopTab.MAGIC -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 200.dp),
                            contentPadding = PaddingValues(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(GameCatalog.magicStyles, key = { _, it -> it.id }) { _, style ->
                                val owned = snap.unlockedMagic.contains(style.id)
                                val equipped = snap.equippedMagic == style.id
                                MagicStyleCard(
                                    style = style,
                                    owned = owned,
                                    equipped = equipped,
                                    canAfford = snap.coins >= style.cost,
                                    onAction = { onMagicAction(style.id) }
                                )
                            }
                        }
                    }

                    ShopTab.UPGRADES -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 200.dp),
                            contentPadding = PaddingValues(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(GameCatalog.statUpgrades, key = { _, it -> it.id }) { _, upg ->
                                val lv = snap.upgradeLevels[upg.id] ?: 0
                                val isMax = lv >= upg.maxLevel
                                val cost = if (isMax) 0 else upg.costs[lv]
                                UpgradeCard(
                                    upgrade = upg,
                                    level = lv,
                                    cost = cost,
                                    canAfford = snap.coins >= cost,
                                    onAction = { onUpgradeAction(upg.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTabChip(label: String, active: Boolean, testTag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(if (active) Color(0xFF16333B) else Color(0xBF0F242B))
            .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) Color(0x7334D399) else Color.Transparent,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (active) Color(0xFFFDE047) else Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun CharacterShopCard(
    charDef: WizardCharacterDef,
    phaseOffset: Float,
    animTimeSec: Float,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (equipped) Color(0x94103830) else Color(0xE00B1B20),
        border = BorderStroke(2.dp, if (equipped) Color(0xFF34D399) else Color(0x4094A3B8))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val cardAccent = charDef.auraColors.firstOrNull() ?: Color(0xFF60A5FA)
            // Live Animated Wizard Preview Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xE01E404B), Color(0xF5091418))
                        )
                    )
                    .border(1.5.dp, cardAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val t = animTimeSec + phaseOffset
                    val w = size.width
                    val h = size.height
                    val primaryAura = charDef.auraColors.firstOrNull() ?: Color(0xFF60A5FA)

                    val s = (h / 142f).coerceAtLeast(0.75f)

                    // Smooth character-matched animated backdrop
                    drawCharacterPreviewBackdrop(
                        charDef = charDef,
                        animTimeSec = animTimeSec,
                        phaseOffset = phaseOffset
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(primaryAura.copy(alpha = 0.36f), Color.Transparent),
                            center = Offset(w / 2f, h - 14f * s),
                            radius = 58f * s
                        ),
                        radius = 58f * s,
                        center = Offset(w / 2f, h - 14f * s)
                    )

                    // Orbiting aura sparkles
                    for (i in 0 until 5) {
                        val angle = t * 1.4f + i * 1.25f
                        val px = w / 2f + kotlin.math.cos(angle) * (26f + i * 4.5f) * s
                        val py = h * 0.48f + sin(angle * 1.5f) * 20f * s
                        drawThematicParticle(
                            x = px,
                            y = py,
                            size = 3.2f * s,
                            color = charDef.auraColors[i % charDef.auraColors.size],
                            kind = charDef.particleType,
                            alpha = 0.85f,
                            tSec = animTimeSec
                        )
                    }

                    val floatBob = sin(animTimeSec * 3.2f + phaseOffset) * 4f * s
                    val staffSwing = sin(animTimeSec * 2.6f + phaseOffset) * 0.14f
                    val fitScale = (h / 128f).coerceIn(0.85f, 3.6f)
                    translate(left = w / 2f - 4f * s, top = h - 18f * s - floatBob) {
                        scale(fitScale, fitScale, pivot = Offset.Zero) {
                            drawCharacterModel(
                                charId = charDef.id,
                                time = t,
                                walkBob = 0f,
                                legSwing = sin(animTimeSec * 2.4f + phaseOffset) * 2.2f,
                                isBlinking = sin(animTimeSec * 1.7f + phaseOffset) > 0.97f,
                                staffAngle = staffSwing,
                                onGround = false,
                                excited = equipped,
                                castProgress = 0f
                            )
                        }
                    }
                }

                if (charDef.isNew) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF59E0B))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NEW",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFF1C1917)
                        )
                    }
                }
            }

            Text(
                text = charDef.name,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFFF8FAFC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x24FACC15))
                    .border(1.dp, Color(0x59FACC15), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "✦ ${charDef.wandName}",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color(0xFFFDE047),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x2434D399))
                    .border(1.dp, Color(0x5934D399), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${charDef.perkName}: ${charDef.perkDesc}",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color(0xFF6EE7B7),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            ShopActionButton(
                equipped = equipped,
                owned = owned,
                canAfford = canAfford,
                buyLabel = "BUY (${charDef.cost} Coins)",
                testTag = "char_btn_${charDef.id}",
                onClick = onAction
            )
        }
    }
}

@Composable
private fun MagicStyleCard(
    style: MagicStyleDef,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (equipped) Color(0x94103830) else Color(0xE00B1B20),
        border = BorderStroke(2.dp, if (equipped) Color(0xFF34D399) else Color(0x4094A3B8))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(style.colors))
                        .border(2.dp, Color(0x80FFFFFF), RoundedCornerShape(10.dp))
                )
                Text(
                    text = style.name,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFFF8FAFC)
                )
            }

            Text(
                text = style.desc,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )

            ShopActionButton(
                equipped = equipped,
                owned = owned,
                canAfford = canAfford,
                buyLabel = "BUY (${style.cost} Coins)",
                testTag = "magic_btn_${style.id}",
                onClick = onAction
            )
        }
    }
}

@Composable
private fun UpgradeCard(
    upgrade: StatUpgradeDef,
    level: Int,
    cost: Int,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    val isMax = level >= upgrade.maxLevel
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (level > 0) Color(0x94103830) else Color(0xE00B1B20),
        border = BorderStroke(2.dp, if (level > 0) Color(0xFF34D399) else Color(0x4094A3B8))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(upgrade.gradientColors))
                        .border(2.dp, Color(0x80FFFFFF), RoundedCornerShape(10.dp))
                )
                Column {
                    Text(
                        text = upgrade.name,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = "Lv.$level/${upgrade.maxLevel}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFFFBBF24)
                    )
                }
            }

            Text(
                text = upgrade.desc,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )

            ShopActionButton(
                equipped = isMax,
                owned = false,
                canAfford = canAfford,
                equippedLabel = "MAX LEVEL (Lv.$level)",
                buyLabel = "UPGRADE Lv.${level + 1} ($cost Coins)",
                testTag = "upg_btn_${upgrade.id}",
                onClick = onAction
            )
        }
    }
}

@Composable
private fun ShopActionButton(
    equipped: Boolean,
    owned: Boolean,
    canAfford: Boolean,
    buyLabel: String,
    equippedLabel: String = "EQUIPPED",
    testTag: String,
    onClick: () -> Unit
) {
    val bg = when {
        equipped -> Brush.verticalGradient(listOf(Color(0xFF059669), Color(0xFF047857)))
        owned -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1)))
        canAfford -> Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))
        else -> Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF334155)))
    }
    val textColor = when {
        equipped -> Color(0xFFECFDF5)
        owned -> Color.White
        canAfford -> Color(0xFF1E1B18)
        else -> Color(0xFF64748B)
    }
    val label = when {
        equipped -> equippedLabel
        owned -> "EQUIP"
        else -> buyLabel
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(enabled = !equipped && (owned || canAfford), onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = textColor
        )
    }
}
