package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainMenuOverlay(
    onPlayClick: () -> Unit,
    onShopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "menu_anim")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_float"
    )
    val floatRot by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_rot"
    )
    val rainbowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbow_shift"
    )
    val plantSway by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "plant_sway"
    )

    val rainbowColors = listOf(
        Color(0xFFFF595E),
        Color(0xFFFFCA3A),
        Color(0xFF8AC926),
        Color(0xFF1982C4),
        Color(0xFFA855F7),
        Color(0xFFFF595E)
    )
    val shiftPx = rainbowPhase * 600f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x4D122C33),
                        Color(0x9E081418)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Wizard Hat Emblem
            Canvas(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer {
                        translationY = floatY.dp.toPx()
                        rotationZ = floatRot
                    }
            ) {
                val s = size.minDimension / 110f
                scale(s, s, pivot = Offset.Zero) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0x5560A5FA), Color.Transparent),
                            center = Offset(55f, 52f),
                            radius = 52f
                        ),
                        radius = 52f,
                        center = Offset(55f, 52f)
                    )
                    val cone = Path().apply {
                        moveTo(27f, 72f)
                        cubicTo(30f, 48f, 38f, 22f, 48f, 12f)
                        cubicTo(56f, 5f, 72f, 10f, 82f, 24f)
                        cubicTo(86f, 30f, 84f, 36f, 78f, 35f)
                        cubicTo(72f, 34f, 68f, 24f, 58f, 23f)
                        cubicTo(54f, 36f, 62f, 56f, 76f, 72f)
                        close()
                    }
                    drawPath(
                        cone,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF172554)),
                            start = Offset(25f, 10f),
                            end = Offset(80f, 80f)
                        )
                    )
                    drawPath(cone, Color(0xFF93C5FD), style = Stroke(2.5f, join = StrokeJoin.Round))

                    val brim = Path().apply {
                        moveTo(10f, 74f)
                        cubicTo(24f, 66f, 40f, 78f, 55f, 77f)
                        cubicTo(72f, 76f, 86f, 66f, 100f, 74f)
                        cubicTo(104f, 77f, 102f, 84f, 92f, 86f)
                        cubicTo(72f, 90f, 38f, 90f, 18f, 86f)
                        cubicTo(8f, 84f, 6f, 77f, 10f, 74f)
                        close()
                    }
                    drawPath(
                        brim,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFF172554)),
                            startX = 10f,
                            endX = 100f
                        )
                    )
                    drawPath(brim, Color(0xFFBFDBFE), style = Stroke(2.5f, join = StrokeJoin.Round))

                    val band = Path().apply {
                        moveTo(27f, 65f)
                        quadraticTo(52f, 71f, 76f, 65f)
                        lineTo(77f, 73f)
                        quadraticTo(52f, 79f, 26f, 73f)
                        close()
                    }
                    drawPath(
                        band,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF595E),
                                Color(0xFFFFCA3A),
                                Color(0xFF4ADE80),
                                Color(0xFF38BDF8),
                                Color(0xFFC084FC)
                            ),
                            startX = 26f,
                            endX = 77f
                        )
                    )
                    drawRoundRect(
                        color = Color(0xFFFDE047),
                        topLeft = Offset(47f, 65f),
                        size = Size(11f, 10f),
                        cornerRadius = CornerRadius(2f, 2f),
                        style = Stroke(2.4f)
                    )
                    drawCircle(Color(0xFFFEF08A), radius = 2.6f, center = Offset(44f, 42f))
                    drawCircle(Color(0xFFFDE047), radius = 2.2f, center = Offset(57f, 34f))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.game_title),
                style = TextStyle(
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    letterSpacing = 2.5.sp,
                    brush = Brush.linearGradient(
                        colors = rainbowColors,
                        start = Offset(-shiftPx, 0f),
                        end = Offset(600f - shiftPx, 0f)
                    )
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.game_subtitle),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFFA7D7C5),
                    letterSpacing = 1.6.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Primary Menu Buttons with Swaying Plants
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PlantMenuButton(
                    label = stringResource(R.string.play_game),
                    isGold = false,
                    plantSway = plantSway,
                    testTag = "play_button",
                    onClick = onPlayClick
                )
                PlantMenuButton(
                    label = stringResource(R.string.wizard_shop),
                    isGold = true,
                    plantSway = -plantSway,
                    testTag = "menu_shop_button",
                    onClick = onShopClick
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Controls Hint Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xAD0A181C),
                border = BorderStroke(1.dp, Color(0x33A7D7C5))
            ) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ControlHintChip("A / D", "Move")
                    ControlHintChip("SHIFT", "Run")
                    ControlHintChip("SPACE", "Jump")
                    ControlHintChip("E / TAP", "Magic")
                    ControlHintChip("B", "Shop")
                }
            }
        }
    }
}

@Composable
private fun PlantMenuButton(
    label: String,
    isGold: Boolean,
    plantSway: Float,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleAnim by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "btn_scale"
    )
    val plantKick by animateFloatAsState(
        targetValue = if (pressed) 22f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 380f),
        label = "plant_kick"
    )

    val topGrad = if (isGold) Color(0xFFFDE047) else Color(0xFF4ADE80)
    val midGrad = if (isGold) Color(0xFFF59E0B) else Color(0xFF10B981)
    val botGrad = if (isGold) Color(0xFFB45309) else Color(0xFF047857)
    val borderCol = if (isGold) Color(0xFFFEF9C3) else Color(0xFFBBF7D0)
    val shadowLip = if (isGold) Color(0xFF78350F) else Color(0xFF064E3B)
    val textColor = if (isGold) Color(0xFF1C1917) else Color.White
    val flowerLeft = if (isGold) Color(0xFFFDE047) else Color(0xFF38BDF8)
    val flowerRight = if (isGold) Color(0xFFC084FC) else Color(0xFFF472B6)

    Box(
        modifier = Modifier
            .padding(8.dp)
            .graphicsLayer {
                scaleX = scaleAnim
                scaleY = scaleAnim
            },
        contentAlignment = Alignment.Center
    ) {
        // Button base lip for 3D bevel
        Box(
            modifier = Modifier
                .offset(y = if (pressed) 2.dp else 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(shadowLip)
                .padding(horizontal = 32.dp, vertical = 16.dp)
        ) {
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Transparent
            )
        }

        // Main Button Face
        Box(
            modifier = Modifier
                .offset(y = if (pressed) 4.dp else 0.dp)
                .shadow(10.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(topGrad, midGrad, botGrad)))
                .border(3.dp, borderCol, RoundedCornerShape(20.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag(testTag)
                .padding(horizontal = 32.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 1.4.sp,
                color = textColor
            )
        }

        // Top-Left Swaying Vine & Blossom
        Canvas(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-10).dp, y = (-12).dp)
                .size(44.dp)
        ) {
            rotate(plantSway - plantKick, pivot = Offset(size.width * 0.3f, size.height * 0.85f)) {
                val s = size.minDimension / 64f
                scale(s, s, pivot = Offset.Zero) {
                    val vine = Path().apply {
                        moveTo(12f, 56f)
                        quadraticTo(16f, 32f, 34f, 14f)
                    }
                    drawPath(vine, Color(0xFF10B981), style = Stroke(4.5f, cap = StrokeCap.Round))
                    rotate(-35f, pivot = Offset(17f, 39f)) {
                        drawOval(Color(0xFF34D399), Offset(8f, 34.5f), Size(18f, 9f))
                    }
                    rotate(-22f, pivot = Offset(25f, 25f)) {
                        drawOval(Color(0xFF6EE7B7), Offset(16f, 20.5f), Size(18f, 9f))
                    }
                    drawCircle(flowerLeft, radius = 6f, center = Offset(35f, 13f))
                    drawCircle(Color(0xFFFEF08A), radius = 2.5f, center = Offset(35f, 13f))
                }
            }
        }

        // Bottom-Right Swaying Fern & Blossom
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 12.dp)
                .size(46.dp)
        ) {
            rotate(-plantSway + plantKick, pivot = Offset(size.width * 0.7f, size.height * 0.85f)) {
                val s = size.minDimension / 64f
                scale(s, s, pivot = Offset.Zero) {
                    val stem = Path().apply {
                        moveTo(52f, 54f)
                        quadraticTo(40f, 42f, 22f, 36f)
                    }
                    drawPath(stem, Color(0xFF059669), style = Stroke(4.5f, cap = StrokeCap.Round))
                    rotate(24f, pivot = Offset(42f, 44f)) {
                        drawOval(Color(0xFF34D399), Offset(32f, 39f), Size(20f, 10f))
                    }
                    rotate(14f, pivot = Offset(31f, 38f)) {
                        drawOval(Color(0xFFA7F3D0), Offset(22f, 33.5f), Size(18f, 9f))
                    }
                    drawCircle(flowerRight, radius = 5.5f, center = Offset(21f, 35f))
                    drawCircle(Color(0xFFFDE047), radius = 2.2f, center = Offset(21f, 35f))
                }
            }
        }
    }
}

@Composable
private fun ControlHintChip(keyLabel: String, actionLabel: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF1E3F47))
                .border(1.dp, Color(0xFF4FD1C5), RoundedCornerShape(6.dp))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = keyLabel,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color(0xFFE6FFFA)
            )
        }
        Text(
            text = actionLabel,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = Color(0xFFCBD5E1)
        )
    }
}
