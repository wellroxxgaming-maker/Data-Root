package com.example.model

enum class AppLanguage {
  MALAYALAM,
  ENGLISH,
}

enum class DeviceFormFactor {
  TV,
  MOBILE,
}

enum class UiLayoutPreference {
  AUTO,
  TV,
  MOBILE,
}

enum class ConnectionStatus {
  IDLE,
  CONNECTING,
  CONNECTED,
  ERROR,
}

enum class TransferDirection {
  SENT,
  RECEIVED,
}

data class PeerDevice(
  val name: String,
  val host: String,
  val port: Int,
  val formFactor: DeviceFormFactor = DeviceFormFactor.TV,
  val lastSeenMillis: Long = System.currentTimeMillis(),
)

data class ClipTransferItem(
  val id: String,
  val text: String,
  val senderName: String,
  val direction: TransferDirection,
  val timestampMillis: Long = System.currentTimeMillis(),
)

data class BridgeUiState(
  val language: AppLanguage = AppLanguage.MALAYALAM,
  val detectedFormFactor: DeviceFormFactor = DeviceFormFactor.MOBILE,
  val uiLayoutPreference: UiLayoutPreference = UiLayoutPreference.AUTO,
  val deviceName: String = "Android Device",
  val localIpAddress: String = "",
  val receiverPort: Int = 8765,
  val isReceiverRunning: Boolean = false,
  val autoCopyOnReceive: Boolean = true,
  val targetHostInput: String = "",
  val targetPortInput: String = "8765",
  val connectedPeer: PeerDevice? = null,
  val connectionStatus: ConnectionStatus = ConnectionStatus.IDLE,
  val isScanningPeers: Boolean = false,
  val discoveredPeers: List<PeerDevice> = emptyList(),
  val draftText: String = "",
  val isSending: Boolean = false,
  val latestReceivedItem: ClipTransferItem? = null,
  val historyItems: List<ClipTransferItem> = emptyList(),
  val statusMessage: String? = null,
)
