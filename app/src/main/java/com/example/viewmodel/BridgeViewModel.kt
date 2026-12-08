package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BridgePreferencesRepository
import com.example.i18n.copyFor
import com.example.model.AppLanguage
import com.example.model.BridgeUiState
import com.example.model.ClipTransferItem
import com.example.model.ConnectionStatus
import com.example.model.PeerDevice
import com.example.model.TransferDirection
import com.example.model.UiLayoutPreference
import com.example.network.LanClipboardBridge
import com.example.system.DeviceBridgeHelper
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BridgeViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = BridgePreferencesRepository(application)
  private val deviceHelper = DeviceBridgeHelper(application)
  private val lanBridge = LanClipboardBridge()

  private val _uiState =
    MutableStateFlow(
      BridgeUiState(
        detectedFormFactor = deviceHelper.detectDeviceFormFactor(),
        deviceName = deviceHelper.deviceDisplayName(),
        localIpAddress = lanBridge.getLocalIpv4Address(),
      )
    )
  val uiState: StateFlow<BridgeUiState> = _uiState.asStateFlow()

  private var receiverJob: Job? = null
  private var discoveryResponderJob: Job? = null
  private var hasSeededSavedPeer = false

  init {
    viewModelScope.launch {
      prefsRepo.prefsFlow.collectLatest { prefs ->
        _uiState.update { state ->
          val nextHost =
            if (!hasSeededSavedPeer && state.targetHostInput.isBlank() && prefs.lastPeerHost.isNotBlank()) {
              hasSeededSavedPeer = true
              prefs.lastPeerHost
            } else {
              state.targetHostInput
            }
          val nextPort =
            if (state.targetPortInput == "8765" && prefs.lastPeerPort != 8765) {
              prefs.lastPeerPort.toString()
            } else {
              state.targetPortInput
            }
          state.copy(
            language = prefs.language,
            uiLayoutPreference = prefs.uiLayoutPreference,
            autoCopyOnReceive = prefs.autoCopyOnReceive,
            targetHostInput = nextHost,
            targetPortInput = nextPort,
          )
        }
      }
    }
    startReceiver()
  }

  fun startReceiver() {
    refreshLocalIp()
    if (receiverJob?.isActive == true) return
    val state = _uiState.value
    receiverJob =
      viewModelScope.launch {
        lanBridge.runTcpReceiver(
          port = state.receiverPort,
          thisDeviceName = state.deviceName,
          thisFormFactor = state.detectedFormFactor,
          onServerStateChanged = { running ->
            _uiState.update { it.copy(isReceiverRunning = running) }
          },
          onClipReceived = { payload ->
            val item =
              ClipTransferItem(
                id = UUID.randomUUID().toString(),
                text = payload.text,
                senderName = payload.senderName,
                direction = TransferDirection.RECEIVED,
              )
            if (_uiState.value.autoCopyOnReceive) {
              deviceHelper.copyToClipboard(payload.text)
            }
            val copy = copyFor(_uiState.value.language)
            _uiState.update { current ->
              current.copy(
                latestReceivedItem = item,
                historyItems = (listOf(item) + current.historyItems).take(40),
              )
            }
            showStatus("${copy.receivedFeedbackPrefix} ${payload.senderName}")
          },
        )
      }
    discoveryResponderJob?.cancel()
    discoveryResponderJob =
      viewModelScope.launch {
        lanBridge.runDiscoveryResponder(
          thisDeviceName = state.deviceName,
          thisFormFactor = state.detectedFormFactor,
          tcpPort = state.receiverPort,
        )
      }
  }

  fun stopReceiver() {
    receiverJob?.cancel()
    discoveryResponderJob?.cancel()
    lanBridge.stopAll()
    _uiState.update { it.copy(isReceiverRunning = false) }
  }

  fun toggleReceiver(enabled: Boolean) {
    if (enabled) startReceiver() else stopReceiver()
  }

  fun refreshLocalIp() {
    val ip = lanBridge.getLocalIpv4Address()
    _uiState.update { it.copy(localIpAddress = ip) }
  }

  fun scanForPeers() {
    refreshLocalIp()
    if (_uiState.value.isScanningPeers) return
    viewModelScope.launch {
      _uiState.update { it.copy(isScanningPeers = true) }
      val peers = lanBridge.discoverPeers()
      _uiState.update { it.copy(discoveredPeers = peers, isScanningPeers = false) }
    }
  }

  fun updateTargetHost(host: String) {
    _uiState.update { it.copy(targetHostInput = host) }
  }

  fun updateTargetPort(port: String) {
    _uiState.update { it.copy(targetPortInput = port.filter { ch -> ch.isDigit() }.take(5)) }
  }

  fun connectToPeer(host: String = _uiState.value.targetHostInput, portString: String = _uiState.value.targetPortInput) {
    val cleanHost = host.trim()
    val copy = copyFor(_uiState.value.language)
    if (cleanHost.isBlank()) {
      showStatus(copy.invalidIpFeedback)
      return
    }
    val port = portString.toIntOrNull()?.takeIf { it in 1024..65535 } ?: LanClipboardBridge.DEFAULT_TCP_PORT

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          targetHostInput = cleanHost,
          targetPortInput = port.toString(),
          connectionStatus = ConnectionStatus.CONNECTING,
        )
      }
      val current = _uiState.value
      val result =
        lanBridge.pingPeer(
          host = cleanHost,
          port = port,
          thisDeviceName = current.deviceName,
          thisFormFactor = current.detectedFormFactor,
        )
      result.fold(
        onSuccess = { peer ->
          prefsRepo.saveLastPeer(peer.host, peer.port)
          _uiState.update {
            it.copy(
              connectedPeer = peer,
              connectionStatus = ConnectionStatus.CONNECTED,
            )
          }
          showStatus("${copy.connectedFeedbackPrefix} ${peer.name}")
        },
        onFailure = {
          _uiState.update { it.copy(connectionStatus = ConnectionStatus.ERROR) }
          showStatus(copy.connectFailedFeedback)
        },
      )
    }
  }

  fun connectDiscoveredPeer(peer: PeerDevice) {
    connectToPeer(peer.host, peer.port.toString())
  }

  fun disconnectPeer() {
    _uiState.update {
      it.copy(
        connectedPeer = null,
        connectionStatus = ConnectionStatus.IDLE,
      )
    }
  }

  fun updateDraftText(text: String) {
    _uiState.update { it.copy(draftText = text) }
  }

  fun pasteFromClipboardIntoDraft() {
    val copy = copyFor(_uiState.value.language)
    val clip = deviceHelper.readFromClipboard()
    if (clip == null) {
      showStatus(copy.clipboardEmptyFeedback)
    } else {
      _uiState.update { it.copy(draftText = clip) }
    }
  }

  fun clearDraft() {
    _uiState.update { it.copy(draftText = "") }
  }

  fun sendDraftToPeer() {
    sendTextToPeer(_uiState.value.draftText, clearDraftAfter = true)
  }

  fun sendTextToPeer(text: String, clearDraftAfter: Boolean = false) {
    val trimmed = text.trim()
    if (trimmed.isBlank()) return
    val state = _uiState.value
    val copy = copyFor(state.language)
    val peer = state.connectedPeer
    if (peer == null) {
      showStatus(copy.connectFirstHint)
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSending = true) }
      val result =
        lanBridge.sendClip(
          host = peer.host,
          port = peer.port,
          senderName = state.deviceName,
          text = trimmed,
        )
      result.fold(
        onSuccess = {
          val item =
            ClipTransferItem(
              id = UUID.randomUUID().toString(),
              text = trimmed,
              senderName = peer.name,
              direction = TransferDirection.SENT,
            )
          _uiState.update { current ->
            current.copy(
              isSending = false,
              draftText = if (clearDraftAfter) "" else current.draftText,
              historyItems = (listOf(item) + current.historyItems).take(40),
            )
          }
          showStatus(copy.sentFeedback)
        },
        onFailure = {
          _uiState.update { it.copy(isSending = false) }
          showStatus(copy.sendFailedFeedback)
        },
      )
    }
  }

  fun copyTextToClipboard(text: String) {
    val copy = copyFor(_uiState.value.language)
    deviceHelper.copyToClipboard(text)
    showStatus(copy.copiedFeedback)
  }

  fun isHttpUrl(text: String): Boolean = deviceHelper.isHttpUrl(text)

  fun openUrl(text: String) {
    deviceHelper.openUrl(text)
  }

  fun deleteHistoryItem(id: String) {
    _uiState.update { state ->
      state.copy(historyItems = state.historyItems.filterNot { it.id == id })
    }
  }

  fun clearHistory() {
    _uiState.update { it.copy(historyItems = emptyList(), latestReceivedItem = null) }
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

  fun setUiLayoutPreference(preference: UiLayoutPreference) {
    viewModelScope.launch { prefsRepo.setUiLayoutPreference(preference) }
  }

  fun setAutoCopyOnReceive(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAutoCopyOnReceive(enabled) }
  }

  private fun showStatus(message: String) {
    _uiState.update { it.copy(statusMessage = message) }
    viewModelScope.launch {
      delay(2800)
      _uiState.update { state ->
        if (state.statusMessage == message) state.copy(statusMessage = null) else state
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    lanBridge.stopAll()
  }
}
