package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.copyFor
import com.example.model.AppLanguage
import com.example.model.NavTab
import com.example.ui.components.DualControlBottomBar
import com.example.ui.components.DualControlNavRail
import com.example.ui.components.InputModeTopBar
import com.example.ui.screens.AppsLauncherScreen
import com.example.ui.screens.BoxSettingsScreen
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.RemoteTouchpadScreen
import com.example.ui.theme.BoxControlTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.viewmodel.BoxControlViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { BoxControlApp() }
  }
}

@Composable
fun BoxControlApp(viewModel: BoxControlViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val copy = copyFor(state.language)

  BackHandler(enabled = state.currentTab != NavTab.HOME) {
    viewModel.selectTab(NavTab.HOME)
  }

  BoxControlTheme(useMalayalamFont = state.language == AppLanguage.MALAYALAM) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0xFF0E1525), ObsidianBg, ObsidianDeep)
            )
          )
          .pointerInput(Unit) {
            awaitPointerEventScope {
              while (true) {
                awaitPointerEvent(PointerEventPass.Initial)
                viewModel.onTouchPointerActivity()
              }
            }
          }
          .onPreviewKeyEvent { keyEvent ->
            if (keyEvent.type == KeyEventType.KeyDown) {
              viewModel.handleHardwareKeyEvent(keyEvent.key.nativeKeyCode)
            } else {
              false
            }
          }
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          topBar = {
            InputModeTopBar(
              copy = copy,
              inputMode = state.inputMode,
              language = state.language,
              lastActionLabel = state.lastActionLabel,
              focusRingStyle = state.focusRingStyle,
              onToggleLanguage = viewModel::toggleLanguage,
              onRemoteFocus = viewModel::onRemoteFocusActivity,
            )
          },
          bottomBar = {
            if (!useNavRail) {
              DualControlBottomBar(
                copy = copy,
                currentTab = state.currentTab,
                onSelectTab = viewModel::selectTab,
              )
            }
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
          ) {
            if (useNavRail) {
              DualControlNavRail(
                copy = copy,
                currentTab = state.currentTab,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier.fillMaxHeight(),
              )
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
              AnimatedVisibility(visible = state.statusBannerMessage != null) {
                state.statusBannerMessage?.let { msg ->
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                  ) {
                    Text(
                      text = msg,
                      style = MaterialTheme.typography.labelLarge,
                      color = ElectricCyan,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                  }
                }
              }

              AnimatedContent(
                targetState = state.currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content",
                modifier = Modifier.fillMaxSize(),
              ) { tab ->
                when (tab) {
                  NavTab.HOME ->
                    HomeHubScreen(
                      state = state,
                      copy = copy,
                      onNavigateTab = viewModel::selectTab,
                      onVolumeUp = viewModel::adjustVolumeUp,
                      onVolumeDown = viewModel::adjustVolumeDown,
                      onSetVolume = viewModel::setVolumeExact,
                      onToggleMute = viewModel::toggleMute,
                      onMediaKey = viewModel::sendMediaAction,
                      onLaunchApp = { app -> viewModel.launchApp(app.packageName, app.label) },
                      onOpenShortcut = viewModel::openSystemShortcut,
                      onRemoteFocus = viewModel::onRemoteFocusActivity,
                    )
                  NavTab.APPS ->
                    AppsLauncherScreen(
                      state = state,
                      copy = copy,
                      onSearchChange = viewModel::updateAppSearchQuery,
                      onFilterSelect = viewModel::setAppFilter,
                      onLaunchApp = { app -> viewModel.launchApp(app.packageName, app.label) },
                      onToggleFavorite = viewModel::toggleFavoriteApp,
                      onRefreshApps = viewModel::refreshApps,
                      onRemoteFocus = viewModel::onRemoteFocusActivity,
                    )
                  NavTab.REMOTE ->
                    RemoteTouchpadScreen(
                      state = state,
                      copy = copy,
                      onTouchpadMove = viewModel::onTouchpadMove,
                      onTouchpadTap = viewModel::onTouchpadTap,
                      onTouchpadSwipe = viewModel::onTouchpadSwipe,
                      onVirtualKey = { tag, code, label ->
                        viewModel.triggerVirtualRemoteButton(tag, code, label)
                      },
                      onAppendDigit = viewModel::appendNumpadDigit,
                      onClearChannel = viewModel::clearNumpad,
                      onTuneChannel = viewModel::tuneNumpadChannel,
                      onRemoteFocus = viewModel::onRemoteFocusActivity,
                    )
                  NavTab.SETTINGS ->
                    BoxSettingsScreen(
                      state = state,
                      copy = copy,
                      onSelectLanguage = viewModel::setLanguage,
                      onSelectFocusRing = viewModel::setFocusRingStyle,
                      onSelectDensity = viewModel::setTargetDensity,
                      onToggleHaptic = viewModel::setHapticEnabled,
                      onToggleSound = viewModel::setSoundEnabled,
                      onSetDimmer = viewModel::setScreenDimmer,
                      onRefreshMetrics = viewModel::refreshSystemMetrics,
                      onRemoteFocus = viewModel::onRemoteFocusActivity,
                    )
                }
              }
            }
          }
        }
      }

      // Non-interactive Night Dimmer Overlay for TV Box late-night viewing
      if (state.screenDimmer > 0.01f) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(Color.Black.copy(alpha = state.screenDimmer))
        )
      }
    }
  }
}
