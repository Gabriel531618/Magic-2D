package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameScreenMode
import com.example.ui.GameUiState
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

@Composable
fun GameHudOverlay(
    uiState: GameUiState,
    onToggleMute: () -> Unit,
    onReturnHome: () -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snap = uiState.snapshot
    val coinSpinTransition = rememberInfiniteTransition(label = "hud_coin_spin")
    val coinPhase by coinSpinTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "coin_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Top-left Audio & Home buttons
        Row(
            modifier = Modifier.align(Alignment.TopStart),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xD10D1E23),
                border = BorderStroke(2.dp, Color(0x5994A3B8))
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("mute_button")
                ) {
                    Icon(
                        imageVector = if (uiState.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.cd_toggle_audio),
                        tint = if (uiState.muted) Color(0xFFF87171) else Color(0xFFF1F5F9)
                    )
                }
            }

            if (uiState.screenMode == GameScreenMode.PLAYING) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xD10D1E23),
                    border = BorderStroke(2.dp, Color(0x5994A3B8))
                ) {
                    IconButton(
                        onClick = onReturnHome,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = stringResource(R.string.cd_main_menu),
                            tint = Color(0xFFF1F5F9)
                        )
                    }
                }
            }
        }

        // Top-right Gameplay HUD
        if (uiState.screenMode == GameScreenMode.PLAYING) {
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xCC0D1E23),
                    border = BorderStroke(2.dp, Color(0x596EE7B7))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HudStatItem(label = "LV", value = snap.level.toString(), valueColor = Color(0xFF4ADE80))
                        Box(modifier = Modifier.width(1.5.dp).height(18.dp).background(Color(0x26FFFFFF)))
                        Canvas(modifier = Modifier.size(22.dp)) {
                            translate(size.width / 2f, size.height / 2f) {
                                drawDetailed3DRoundCoin(
                                    cx = 0f,
                                    cy = 0f,
                                    radius = size.minDimension * 0.42f,
                                    rotAngle = coinPhase * 0.85f
                                )
                            }
                        }
                        HudStatItem(label = "", value = snap.coins.toString(), valueColor = Color(0xFFFBBF24))
                        Box(modifier = Modifier.width(1.5.dp).height(18.dp).background(Color(0x26FFFFFF)))
                        HudStatItem(label = "PTS", value = snap.score.toString(), valueColor = Color(0xFF38BDF8))
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (snap.checkpointReached) Color(0x3810B981) else Color(0xB80D1E23),
                        border = BorderStroke(
                            1.dp,
                            if (snap.checkpointReached) Color(0xFF34D399) else Color(0x5994A3B8)
                        )
                    ) {
                        Text(
                            text = if (snap.checkpointReached) "CP ✓" else "CP •",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (snap.checkpointReached) Color(0xFF6EE7B7) else Color(0xFFCBD5E1),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xB80D1E23),
                        border = BorderStroke(1.dp, Color(0x597DD3FC))
                    ) {
                        Text(
                            text = snap.activePerkName,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFFBAE6FD),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                // Shop trigger button
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))))
                        .border(2.dp, Color(0xFFFEF08A), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenShop)
                        .testTag("hud_shop_button")
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = stringResource(R.string.cd_open_shop),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "SHOP",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.8.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // Level Transition Banner
            AnimatedVisibility(
                visible = uiState.showLevelBanner,
                enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.86f),
                exit = fadeOut(tween(320)) + scaleOut(targetScale = 1.06f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 86.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xB809161A),
                    border = BorderStroke(2.dp, Color(0x9938BDF8))
                ) {
                    Text(
                        text = "LEVEL ${uiState.bannerLevel}",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        letterSpacing = 3.sp,
                        color = Color(0xFFFDE047),
                        modifier = Modifier.padding(horizontal = 26.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HudStatItem(label: String, value: String, valueColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color(0xFF94A3B8)
            )
        }
        Text(
            text = value,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = valueColor
        )
    }
}
