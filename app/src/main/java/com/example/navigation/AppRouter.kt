package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.i18n.AppCopy
import com.example.model.BridgeUiState
import com.example.ui.screens.ConnectScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransferScreen
import com.example.viewmodel.BridgeViewModel

object AppRoutes {
  const val CONNECT = "connect"
  const val TRANSFER = "transfer"
  const val HISTORY = "history"
  const val SETTINGS = "settings"
}

fun NavHostController.navigateSingleTop(route: String) {
  navigate(route) {
    popUpTo(graph.findStartDestination().id) {
      saveState = true
    }
    launchSingleTop = true
    restoreState = true
  }
}

@Composable
fun AppRouter(
  navController: NavHostController,
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  viewModel: BridgeViewModel,
  modifier: Modifier = Modifier,
) {
  NavHost(
    navController = navController,
    startDestination = AppRoutes.CONNECT,
    modifier = modifier,
  ) {
    composable(route = AppRoutes.CONNECT) {
      ConnectScreen(
        state = state,
        copy = copy,
        isTvUi = isTvUi,
        onCopyLocalIp = viewModel::copyTextToClipboard,
        onRefreshIp = viewModel::refreshLocalIp,
        onScanPeers = viewModel::scanForPeers,
        onConnectPeer = viewModel::connectDiscoveredPeer,
        onHostChange = viewModel::updateTargetHost,
        onPortChange = viewModel::updateTargetPort,
        onConnectManual = { viewModel.connectToPeer() },
        onDisconnect = viewModel::disconnectPeer,
        onGoToTransfer = { navController.navigateSingleTop(AppRoutes.TRANSFER) },
      )
    }

    composable(route = AppRoutes.TRANSFER) {
      TransferScreen(
        state = state,
        copy = copy,
        isTvUi = isTvUi,
        onDraftChange = viewModel::updateDraftText,
        onPasteClipboard = viewModel::pasteFromClipboardIntoDraft,
        onClearDraft = viewModel::clearDraft,
        onSendDraft = viewModel::sendDraftToPeer,
        onCopyText = viewModel::copyTextToClipboard,
        isHttpUrl = viewModel::isHttpUrl,
        onOpenUrl = viewModel::openUrl,
        onGoToConnect = { navController.navigateSingleTop(AppRoutes.CONNECT) },
      )
    }

    composable(route = AppRoutes.HISTORY) {
      HistoryScreen(
        state = state,
        copy = copy,
        isTvUi = isTvUi,
        onCopyText = viewModel::copyTextToClipboard,
        onResendText = { text -> viewModel.sendTextToPeer(text) },
        isHttpUrl = viewModel::isHttpUrl,
        onOpenUrl = viewModel::openUrl,
        onDeleteItem = viewModel::deleteHistoryItem,
        onClearAll = viewModel::clearHistory,
      )
    }

    composable(route = AppRoutes.SETTINGS) {
      SettingsScreen(
        state = state,
        copy = copy,
        isTvUi = isTvUi,
        onSelectUiLayout = viewModel::setUiLayoutPreference,
        onToggleAutoCopy = viewModel::setAutoCopyOnReceive,
        onToggleReceiver = viewModel::toggleReceiver,
        onSelectLanguage = viewModel::setLanguage,
      )
    }
  }
}
