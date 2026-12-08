package com.example.viewmodel

import android.app.Application
import android.media.AudioManager
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoxPreferencesRepository
import com.example.i18n.copyFor
import com.example.model.AppFilter
import com.example.model.AppLanguage
import com.example.model.BoxControlUiState
import com.example.model.FocusRingStyle
import com.example.model.InputMode
import com.example.model.NavTab
import com.example.model.RemoteKeyLog
import com.example.model.TargetDensity
import com.example.system.SystemShortcut
import com.example.system.TvBoxSystemController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BoxControlViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = BoxPreferencesRepository(application)
  private val systemController = TvBoxSystemController(application)

  private val _uiState = MutableStateFlow(BoxControlUiState())
  val uiState: StateFlow<BoxControlUiState> = _uiState.asStateFlow()

  private var lastFavorites: Set<String> = emptySet()

  init {
    refreshSystemMetrics()
    viewModelScope.launch {
      prefsRepo.preferencesFlow.collectLatest { prefs ->
        val favoritesChanged = prefs.favoritePackages != lastFavorites || _uiState.value.appsLoading
        lastFavorites = prefs.favoritePackages
        _uiState.update { state ->
          state.copy(
            language = prefs.language,
            focusRingStyle = prefs.focusRingStyle,
            targetDensity = prefs.targetDensity,
            hapticEnabled = prefs.hapticEnabled,
            soundEnabled = prefs.soundEnabled,
            screenDimmer = prefs.screenDimmer,
            apps =
              state.apps.map { app -> app.copy(isFavorite = app.packageName in prefs.favoritePackages) }
                .sortedWith(
                  compareByDescending<com.example.model.InstalledAppInfo> { it.isFavorite }
                    .thenByDescending { it.isLeanback }
                    .thenBy { it.label.lowercase() }
                ),
          )
        }
        if (favoritesChanged) {
          loadInstalledApps(prefs.favoritePackages)
        }
      }
    }
  }

  fun selectTab(tab: NavTab) {
    _uiState.update { it.copy(currentTab = tab) }
  }

  fun onTouchPointerActivity() {
    if (_uiState.value.inputMode != InputMode.TOUCH) {
      _uiState.update { it.copy(inputMode = InputMode.TOUCH) }
    }
  }

  fun onRemoteFocusActivity() {
    if (_uiState.value.inputMode != InputMode.TV_REMOTE) {
      _uiState.update { it.copy(inputMode = InputMode.TV_REMOTE) }
    }
  }

  fun toggleLanguage() {
    val next =
      if (_uiState.value.language == AppLanguage.MALAYALAM) {
        AppLanguage.ENGLISH
      } else {
        AppLanguage.MALAYALAM
      }
    setLanguage(next)
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.setLanguage(language) }
  }

  fun setFocusRingStyle(style: FocusRingStyle) {
    viewModelScope.launch { prefsRepo.setFocusRingStyle(style) }
  }

  fun setTargetDensity(density: TargetDensity) {
    viewModelScope.launch { prefsRepo.setTargetDensity(density) }
  }

  fun setHapticEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setHapticEnabled(enabled) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
  }

  fun setScreenDimmer(level: Float) {
    viewModelScope.launch { prefsRepo.setScreenDimmer(level) }
  }

  fun updateAppSearchQuery(query: String) {
    _uiState.update { it.copy(appSearchQuery = query) }
  }

  fun setAppFilter(filter: AppFilter) {
    _uiState.update { it.copy(appFilter = filter) }
  }

  fun toggleFavoriteApp(packageName: String) {
    viewModelScope.launch { prefsRepo.toggleFavoritePackage(packageName) }
  }

  fun refreshSystemMetrics() {
    val metrics = systemController.readSystemMetrics()
    _uiState.update { it.copy(systemMetrics = metrics) }
  }

  fun refreshApps() {
    viewModelScope.launch { loadInstalledApps(lastFavorites) }
  }

  private suspend fun loadInstalledApps(favorites: Set<String>) {
    _uiState.update { it.copy(appsLoading = true) }
    val apps = systemController.queryInstalledApps(favorites)
    _uiState.update { it.copy(apps = apps, appsLoading = false) }
  }

  fun launchApp(packageName: String, label: String) {
    val copy = copyFor(_uiState.value.language)
    val launched = systemController.launchApp(packageName)
    if (launched) {
      logAction(
        keyName = "LAUNCH",
        keyCode = KeyEvent.KEYCODE_DPAD_CENTER,
        summary = "${copy.launchedPrefix} $label",
        source = _uiState.value.inputMode,
      )
    } else {
      showStatusBanner(copy.launchFailed)
    }
  }

  fun openSystemShortcut(shortcut: SystemShortcut, label: String) {
    val copy = copyFor(_uiState.value.language)
    val opened = systemController.openSystemShortcut(shortcut)
    if (opened) {
      logAction(
        keyName = shortcut.name,
        keyCode = KeyEvent.KEYCODE_SETTINGS,
        summary = label,
        source = _uiState.value.inputMode,
      )
    } else {
      showStatusBanner(copy.settingsUnavailable)
    }
  }

  fun adjustVolumeUp() {
    systemController.adjustVolume(AudioManager.ADJUST_RAISE, _uiState.value.soundEnabled)
    refreshSystemMetrics()
    logAction("VOL+", KeyEvent.KEYCODE_VOLUME_UP, "Volume +", _uiState.value.inputMode)
  }

  fun adjustVolumeDown() {
    systemController.adjustVolume(AudioManager.ADJUST_LOWER, _uiState.value.soundEnabled)
    refreshSystemMetrics()
    logAction("VOL-", KeyEvent.KEYCODE_VOLUME_DOWN, "Volume -", _uiState.value.inputMode)
  }

  fun setVolumeExact(level: Int) {
    systemController.setVolume(level)
    refreshSystemMetrics()
    logAction("VOL", KeyEvent.KEYCODE_VOLUME_UP, "Volume $level", InputMode.TOUCH)
  }

  fun toggleMute() {
    val currentlyMuted = _uiState.value.systemMetrics.isMuted
    systemController.toggleMute(currentlyMuted)
    refreshSystemMetrics()
    val copy = copyFor(_uiState.value.language)
    logAction(
      "MUTE",
      KeyEvent.KEYCODE_VOLUME_MUTE,
      if (currentlyMuted) copy.unmute else copy.mute,
      _uiState.value.inputMode,
    )
  }

  fun sendMediaAction(keyCode: Int, label: String, virtualKeyTag: String) {
    systemController.dispatchMediaKey(keyCode, _uiState.value.soundEnabled)
    flashVirtualKey(virtualKeyTag)
    logAction(virtualKeyTag, keyCode, label, _uiState.value.inputMode)
  }

  fun triggerVirtualRemoteButton(
    virtualKeyTag: String,
    keyCode: Int,
    label: String,
    source: InputMode = InputMode.TOUCH,
  ) {
    if (_uiState.value.soundEnabled) {
      val isDir =
        keyCode in
          setOf(
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
          )
      systemController.playNavigationSound(isDirectional = isDir)
    }
    flashVirtualKey(virtualKeyTag)
    when (keyCode) {
      KeyEvent.KEYCODE_VOLUME_UP -> adjustVolumeUp()
      KeyEvent.KEYCODE_VOLUME_DOWN -> adjustVolumeDown()
      KeyEvent.KEYCODE_VOLUME_MUTE -> toggleMute()
      KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
      KeyEvent.KEYCODE_MEDIA_NEXT,
      KeyEvent.KEYCODE_MEDIA_PREVIOUS,
      KeyEvent.KEYCODE_MEDIA_REWIND,
      KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
        systemController.dispatchMediaKey(keyCode, _uiState.value.soundEnabled)
        logAction(virtualKeyTag, keyCode, label, source)
      }
      KeyEvent.KEYCODE_HOME -> {
        logAction("HOME", keyCode, label, source)
        selectTab(NavTab.HOME)
      }
      else -> logAction(virtualKeyTag, keyCode, label, source)
    }
  }

  fun onTouchpadMove(dxNormalized: Float, dyNormalized: Float) {
    _uiState.update { state ->
      val nextX = (state.touchpadState.normalizedX + dxNormalized).coerceIn(0.05f, 0.95f)
      val nextY = (state.touchpadState.normalizedY + dyNormalized).coerceIn(0.05f, 0.95f)
      state.copy(
        inputMode = InputMode.TOUCH,
        touchpadState = state.touchpadState.copy(normalizedX = nextX, normalizedY = nextY),
      )
    }
  }

  fun onTouchpadTap() {
    val copy = copyFor(_uiState.value.language)
    if (_uiState.value.soundEnabled) {
      systemController.playNavigationSound(isDirectional = false)
    }
    _uiState.update { state ->
      state.copy(
        inputMode = InputMode.TOUCH,
        touchpadState =
          state.touchpadState.copy(
            lastGestureLabel = copy.tapSelect,
            tapPulseCount = state.touchpadState.tapPulseCount + 1,
          ),
      )
    }
    logAction("TOUCH_OK", KeyEvent.KEYCODE_DPAD_CENTER, copy.tapSelect, InputMode.TOUCH)
  }

  fun onTouchpadSwipe(direction: String, keyCode: Int) {
    if (_uiState.value.soundEnabled) {
      systemController.playNavigationSound(isDirectional = true)
    }
    _uiState.update { state ->
      state.copy(
        inputMode = InputMode.TOUCH,
        touchpadState = state.touchpadState.copy(lastGestureLabel = direction),
      )
    }
    flashVirtualKey(direction)
    logAction("SWIPE", keyCode, direction, InputMode.TOUCH)
  }

  fun appendNumpadDigit(digit: String) {
    _uiState.update { state ->
      val updated = (state.numpadChannelInput + digit).take(4)
      state.copy(numpadChannelInput = updated)
    }
    val keyCode = KeyEvent.KEYCODE_0 + (digit.toIntOrNull() ?: 0)
    logAction("CH_$digit", keyCode, "Digit $digit", _uiState.value.inputMode)
  }

  fun clearNumpad() {
    _uiState.update { it.copy(numpadChannelInput = "") }
  }

  fun tuneNumpadChannel() {
    val channel = _uiState.value.numpadChannelInput
    if (channel.isBlank()) return
    val copy = copyFor(_uiState.value.language)
    val summary = "${copy.tunedChannelPrefix} $channel"
    logAction("TUNE", KeyEvent.KEYCODE_ENTER, summary, _uiState.value.inputMode)
    showStatusBanner(summary)
    _uiState.update { it.copy(numpadChannelInput = "") }
  }

  fun handleHardwareKeyEvent(keyCode: Int): Boolean {
    val tagAndLabel = mapHardwareKey(keyCode) ?: return false
    _uiState.update { it.copy(inputMode = InputMode.TV_REMOTE) }
    flashVirtualKey(tagAndLabel.first)
    logAction(tagAndLabel.first, keyCode, tagAndLabel.second, InputMode.TV_REMOTE)

    when (keyCode) {
      KeyEvent.KEYCODE_VOLUME_UP,
      KeyEvent.KEYCODE_VOLUME_DOWN,
      KeyEvent.KEYCODE_VOLUME_MUTE -> {
        viewModelScope.launch {
          delay(120)
          refreshSystemMetrics()
        }
      }
      KeyEvent.KEYCODE_MENU -> selectTab(NavTab.SETTINGS)
      KeyEvent.KEYCODE_CHANNEL_UP -> Unit
      KeyEvent.KEYCODE_CHANNEL_DOWN -> Unit
    }
    // Never swallow navigation keys so Compose focus traversal works naturally!
    return false
  }

  fun clearBanner() {
    _uiState.update { it.copy(statusBannerMessage = null) }
  }

  private fun showStatusBanner(message: String) {
    _uiState.update { it.copy(statusBannerMessage = message) }
    viewModelScope.launch {
      delay(2600)
      _uiState.update { state ->
        if (state.statusBannerMessage == message) state.copy(statusBannerMessage = null) else state
      }
    }
  }

  private fun flashVirtualKey(tag: String) {
    _uiState.update { it.copy(activeVirtualKey = tag) }
    viewModelScope.launch {
      delay(240)
      _uiState.update { state ->
        if (state.activeVirtualKey == tag) state.copy(activeVirtualKey = null) else state
      }
    }
  }

  private fun logAction(keyName: String, keyCode: Int, summary: String, source: InputMode) {
    val entry =
      RemoteKeyLog(
        keyName = keyName,
        keyCode = keyCode,
        actionSummary = summary,
        sourceMode = source,
      )
    _uiState.update { state ->
      state.copy(
        lastActionLabel = summary,
        keyLogs = (listOf(entry) + state.keyLogs).take(14),
      )
    }
  }

  private fun mapHardwareKey(keyCode: Int): Pair<String, String>? {
    return when (keyCode) {
      KeyEvent.KEYCODE_DPAD_UP -> "UP" to "D-Pad Up"
      KeyEvent.KEYCODE_DPAD_DOWN -> "DOWN" to "D-Pad Down"
      KeyEvent.KEYCODE_DPAD_LEFT -> "LEFT" to "D-Pad Left"
      KeyEvent.KEYCODE_DPAD_RIGHT -> "RIGHT" to "D-Pad Right"
      KeyEvent.KEYCODE_DPAD_CENTER,
      KeyEvent.KEYCODE_ENTER,
      KeyEvent.KEYCODE_NUMPAD_ENTER -> "OK" to "Remote Select (OK)"
      KeyEvent.KEYCODE_BACK -> "BACK" to "Remote Back"
      KeyEvent.KEYCODE_MENU -> "MENU" to "Remote Menu"
      KeyEvent.KEYCODE_VOLUME_UP -> "VOL+" to "Volume +"
      KeyEvent.KEYCODE_VOLUME_DOWN -> "VOL-" to "Volume -"
      KeyEvent.KEYCODE_VOLUME_MUTE -> "MUTE" to "Volume Mute"
      KeyEvent.KEYCODE_CHANNEL_UP -> "CH+" to "Channel +"
      KeyEvent.KEYCODE_CHANNEL_DOWN -> "CH-" to "Channel -"
      KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> "PLAY_PAUSE" to "Media Play/Pause"
      KeyEvent.KEYCODE_MEDIA_NEXT -> "NEXT" to "Media Next"
      KeyEvent.KEYCODE_MEDIA_PREVIOUS -> "PREV" to "Media Previous"
      KeyEvent.KEYCODE_MEDIA_REWIND -> "REW" to "Media Rewind"
      KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> "FF" to "Media Forward"
      in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
        val digit = keyCode - KeyEvent.KEYCODE_0
        "NUM_$digit" to "Number $digit"
      }
      else -> null
    }
  }
}
