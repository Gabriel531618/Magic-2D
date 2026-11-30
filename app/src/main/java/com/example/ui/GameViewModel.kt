package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.GameScreenMode
import com.example.game.GameSnapshot
import com.example.game.ShopTab
import com.example.game.SoundEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val screenMode: GameScreenMode = GameScreenMode.MENU,
    val shopOpen: Boolean = false,
    val activeShopTab: ShopTab = ShopTab.CHARACTERS,
    val muted: Boolean = false,
    val showLevelBanner: Boolean = false,
    val bannerLevel: Int = 1,
    val snapshot: GameSnapshot = GameSnapshot(
        level = 1,
        coins = 0,
        score = 0,
        checkpointReached = false,
        activePerkName = GameCatalog.characters.first().perkName,
        unlockedCharacters = setOf("apprentice"),
        equippedCharacter = "apprentice",
        unlockedMagic = setOf("rainbow"),
        equippedMagic = "rainbow",
        upgradeLevels = mapOf("boots" to 0, "wand" to 0, "magnet" to 0),
        levelBannerVersion = 0,
        bannerLevel = 1
    )
)

class GameViewModel : ViewModel() {
    val sound = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var lastSeenBannerVersion = 0
    private var bannerJob: Job? = null

    val engine: GameEngine = GameEngine(sound) { snap ->
        _uiState.update { cur ->
            cur.copy(snapshot = snap)
        }
        if (snap.levelBannerVersion != lastSeenBannerVersion) {
            lastSeenBannerVersion = snap.levelBannerVersion
            triggerBanner(snap.bannerLevel)
        }
    }

    private fun triggerBanner(lv: Int) {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            _uiState.update { it.copy(showLevelBanner = true, bannerLevel = lv) }
            delay(1450L)
            _uiState.update { it.copy(showLevelBanner = false) }
        }
    }

    fun startGame() {
        sound.playMenuBtnPress(isGold = false)
        _uiState.update { it.copy(screenMode = GameScreenMode.PLAYING, shopOpen = false) }
        engine.startNewRun()
    }

    fun returnToMenu() {
        _uiState.update { it.copy(screenMode = GameScreenMode.MENU, shopOpen = false, showLevelBanner = false) }
        engine.returnToMenu()
    }

    fun openShop(playMenuSound: Boolean = false) {
        if (playMenuSound) sound.playMenuBtnPress(isGold = true)
        engine.setShopOpenState(true)
        _uiState.update { it.copy(shopOpen = true) }
    }

    fun closeShop() {
        engine.setShopOpenState(false)
        _uiState.update { it.copy(shopOpen = false) }
    }

    fun selectShopTab(tab: ShopTab) {
        _uiState.update { it.copy(activeShopTab = tab) }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.muted
        sound.muted = nextMuted
        _uiState.update { it.copy(muted = nextMuted) }
    }

    fun onCharacterAction(id: String) {
        engine.buyOrEquipCharacter(id)
    }

    fun onMagicAction(id: String) {
        engine.buyOrEquipMagic(id)
    }

    fun onUpgradeAction(id: String) {
        engine.buyUpgrade(id)
    }

    fun setMoveLeft(pressed: Boolean) {
        engine.input.left = pressed
    }

    fun setMoveRight(pressed: Boolean) {
        engine.input.right = pressed
    }

    fun setRun(pressed: Boolean) {
        engine.input.run = pressed
    }

    fun setJump(pressed: Boolean) {
        if (pressed && !engine.input.jumpHeld) {
            engine.input.jumpJustPressed = true
        }
        engine.input.jumpHeld = pressed
    }

    fun triggerMagic() {
        if (_uiState.value.screenMode == GameScreenMode.PLAYING && !_uiState.value.shopOpen) {
            engine.input.magicJustPressed = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        sound.release()
    }
}
