package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameScreenMode
import com.example.ui.GameViewModel
import com.example.ui.components.GameHudOverlay
import com.example.ui.components.MainMenuOverlay
import com.example.ui.components.TouchControlsOverlay
import com.example.ui.components.WizardShopModal
import com.example.ui.components.computeVirtualViewport
import com.example.ui.components.drawCavernWorld
import com.example.ui.theme.RainbowWizardTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RainbowWizardTheme {
                RainbowWizardApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RainbowWizardApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val engine = viewModel.engine

    var canvasSize by remember { mutableStateOf(IntSize(1280, 720)) }
    var frameTickNs by remember { mutableLongStateOf(0L) }
    val focusRequester = remember { FocusRequester() }

    BackHandler(enabled = uiState.shopOpen || uiState.screenMode == GameScreenMode.PLAYING) {
        if (uiState.shopOpen) {
            viewModel.closeShop()
        } else if (uiState.screenMode == GameScreenMode.PLAYING) {
            viewModel.returnToMenu()
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    val dt = (ns - lastNs) / 1_000_000_000f
                    val (_, vWidth, vHeight) = computeVirtualViewport(
                        canvasSize.width.toFloat(),
                        canvasSize.height.toFloat()
                    )
                    engine.update(dt, vWidth, vHeight)
                }
                lastNs = ns
                frameTickNs = ns
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                if (!isDown && !isUp) return@onPreviewKeyEvent false

                when (event.key) {
                    Key.B -> {
                        if (isDown) {
                            if (uiState.shopOpen) viewModel.closeShop() else viewModel.openShop()
                        }
                        true
                    }
                    Key.Escape -> {
                        if (isDown && uiState.shopOpen) {
                            viewModel.closeShop()
                            true
                        } else false
                    }
                    Key.A, Key.DirectionLeft -> {
                        viewModel.setMoveLeft(isDown)
                        true
                    }
                    Key.D, Key.DirectionRight -> {
                        viewModel.setMoveRight(isDown)
                        true
                    }
                    Key.ShiftLeft, Key.ShiftRight -> {
                        viewModel.setRun(isDown)
                        true
                    }
                    Key.Spacebar, Key.W, Key.DirectionUp -> {
                        viewModel.setJump(isDown)
                        true
                    }
                    Key.E, Key.F, Key.Enter -> {
                        if (isDown) viewModel.triggerMagic()
                        true
                    }
                    else -> false
                }
            }
    ) {
        // Live 60fps Cavern Game Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(uiState.screenMode, uiState.shopOpen) {
                    detectTapGestures(
                        onTap = {
                            if (uiState.screenMode == GameScreenMode.PLAYING && !uiState.shopOpen) {
                                viewModel.triggerMagic()
                            }
                        }
                    )
                }
        ) {
            // Read frameTickNs to trigger redraw at display refresh rate
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTickNs
            drawCavernWorld(engine, engine.elapsedTimeSec)
        }

        // Main Menu Overlay
        if (uiState.screenMode == GameScreenMode.MENU) {
            MainMenuOverlay(
                onPlayClick = { viewModel.startGame() },
                onShopClick = { viewModel.openShop(playMenuSound = true) }
            )
        }

        // Gameplay Touch Controls
        if (uiState.screenMode == GameScreenMode.PLAYING && !uiState.shopOpen) {
            TouchControlsOverlay(
                onLeftChanged = viewModel::setMoveLeft,
                onRightChanged = viewModel::setMoveRight,
                onRunChanged = viewModel::setRun,
                onJumpChanged = viewModel::setJump,
                onMagicPressed = viewModel::triggerMagic,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Top HUD (Audio, Home, Stats, Level Banner, Shop Trigger)
        GameHudOverlay(
            uiState = uiState,
            onToggleMute = viewModel::toggleMute,
            onReturnHome = viewModel::returnToMenu,
            onOpenShop = { viewModel.openShop(playMenuSound = false) }
        )

        // Interactive Arcane Cavern Shop Modal
        if (uiState.shopOpen) {
            WizardShopModal(
                uiState = uiState,
                onSelectTab = viewModel::selectShopTab,
                onCharacterAction = viewModel::onCharacterAction,
                onMagicAction = viewModel::onMagicAction,
                onUpgradeAction = viewModel::onUpgradeAction,
                onClose = viewModel::closeShop
            )
        }
    }
}
