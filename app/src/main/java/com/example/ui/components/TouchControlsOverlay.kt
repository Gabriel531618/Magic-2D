package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NunitoFontFamily

@Composable
fun TouchControlsOverlay(
    onLeftChanged: (Boolean) -> Unit,
    onRightChanged: (Boolean) -> Unit,
    onRunChanged: (Boolean) -> Unit,
    onJumpChanged: (Boolean) -> Unit,
    onMagicPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Movement Controls (Left, Right, Run)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HoldTouchButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                label = "LEFT",
                contentDesc = stringResource(R.string.cd_move_left),
                testTag = "btn_left",
                baseBrush = Brush.verticalGradient(listOf(Color(0xBA10262C), Color(0xD60C1D22))),
                borderColor = Color(0x6BA7F3D0),
                onHeldChanged = onLeftChanged
            )
            HoldTouchButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                label = "RIGHT",
                contentDesc = stringResource(R.string.cd_move_right),
                testTag = "btn_right",
                baseBrush = Brush.verticalGradient(listOf(Color(0xBA10262C), Color(0xD60C1D22))),
                borderColor = Color(0x6BA7F3D0),
                onHeldChanged = onRightChanged
            )
            HoldTouchButton(
                icon = Icons.Filled.Bolt,
                label = "RUN",
                contentDesc = stringResource(R.string.cd_sprint),
                testTag = "btn_run",
                baseBrush = Brush.verticalGradient(listOf(Color(0xBA1E3A5F), Color(0xD60F243D))),
                borderColor = Color(0x9938BDF8),
                onHeldChanged = onRunChanged
            )
        }

        // Action Controls (Magic, Jump)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TapTouchButton(
                icon = Icons.Filled.AutoAwesome,
                label = "MAGIC",
                contentDesc = stringResource(R.string.cd_cast_magic),
                testTag = "btn_magic",
                baseBrush = Brush.linearGradient(listOf(Color(0xB3EC4899), Color(0xB33B82F6))),
                borderColor = Color(0xFFF472B6),
                onTap = onMagicPressed
            )
            HoldTouchButton(
                icon = Icons.Filled.KeyboardArrowUp,
                label = "JUMP",
                contentDesc = stringResource(R.string.cd_jump),
                testTag = "btn_jump",
                baseBrush = Brush.verticalGradient(listOf(Color(0xB310B981), Color(0xC9047857))),
                borderColor = Color(0xFF34D399),
                onHeldChanged = onJumpChanged
            )
        }
    }
}

@Composable
private fun HoldTouchButton(
    icon: ImageVector,
    label: String,
    contentDesc: String,
    testTag: String,
    baseBrush: Brush,
    borderColor: Color,
    onHeldChanged: (Boolean) -> Unit
) {
    var held by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(62.dp)
            .graphicsLayer {
                scaleX = if (held) 0.91f else 1f
                scaleY = if (held) 0.91f else 1f
            }
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (held) Brush.verticalGradient(listOf(Color(0x9934D399), Color(0xB310B981)))
                else baseBrush
            )
            .border(2.dp, if (held) Color(0xFF6EE7B7) else borderColor, RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    held = true
                    onHeldChanged(true)
                    waitForUpOrCancellation()
                    held = false
                    onHeldChanged(false)
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
                color = Color(0xFFE2E8F0)
            )
        }
    }
}

@Composable
private fun TapTouchButton(
    icon: ImageVector,
    label: String,
    contentDesc: String,
    testTag: String,
    baseBrush: Brush,
    borderColor: Color,
    onTap: () -> Unit
) {
    var held by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(62.dp)
            .graphicsLayer {
                scaleX = if (held) 0.91f else 1f
                scaleY = if (held) 0.91f else 1f
            }
            .clip(RoundedCornerShape(18.dp))
            .background(baseBrush)
            .border(2.dp, if (held) Color(0xFFFEF08A) else borderColor, RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    held = true
                    onTap()
                    waitForUpOrCancellation()
                    held = false
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
                color = Color.White
            )
        }
    }
}
