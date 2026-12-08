package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AppLanguage {
  MALAYALAM,
  ENGLISH,
}

enum class InputMode {
  TOUCH,
  TV_REMOTE,
}

enum class NavTab {
  HOME,
  APPS,
  REMOTE,
  SETTINGS,
}

enum class FocusRingStyle {
  CYAN,
  AMBER,
  WHITE,
}

enum class TargetDensity {
  STANDARD,
  LARGE_TV_BOX,
}

enum class AppFilter {
  ALL,
  FAVORITES,
  TV_OPTIMIZED,
}

enum class NetworkKind {
  WIFI,
  ETHERNET,
  CELLULAR,
  OFFLINE,
}

data class InstalledAppInfo(
  val packageName: String,
  val label: String,
  val isLeanback: Boolean,
  val isFavorite: Boolean,
  val iconBitmap: ImageBitmap?,
)

data class SystemMetrics(
  val deviceModel: String = "",
  val androidVersion: String = "",
  val networkKind: NetworkKind = NetworkKind.OFFLINE,
  val volumeLevel: Int = 5,
  val maxVolume: Int = 15,
  val isMuted: Boolean = false,
  val freeStorageGb: Float = 0f,
  val totalStorageGb: Float = 0f,
  val availRamGb: Float = 0f,
  val totalRamGb: Float = 0f,
  val hasTouchscreen: Boolean = true,
  val hasLeanback: Boolean = false,
  val screenResolution: String = "",
)

data class RemoteKeyLog(
  val keyName: String,
  val keyCode: Int,
  val actionSummary: String,
  val sourceMode: InputMode,
  val timestampMillis: Long = System.currentTimeMillis(),
)

data class TouchpadCursorState(
  val normalizedX: Float = 0.5f,
  val normalizedY: Float = 0.5f,
  val lastGestureLabel: String = "",
  val tapPulseCount: Int = 0,
)

data class BoxControlUiState(
  val currentTab: NavTab = NavTab.HOME,
  val language: AppLanguage = AppLanguage.MALAYALAM,
  val inputMode: InputMode = InputMode.TOUCH,
  val focusRingStyle: FocusRingStyle = FocusRingStyle.CYAN,
  val targetDensity: TargetDensity = TargetDensity.LARGE_TV_BOX,
  val hapticEnabled: Boolean = true,
  val soundEnabled: Boolean = true,
  val screenDimmer: Float = 0f,
  val apps: List<InstalledAppInfo> = emptyList(),
  val appsLoading: Boolean = true,
  val appSearchQuery: String = "",
  val appFilter: AppFilter = AppFilter.ALL,
  val systemMetrics: SystemMetrics = SystemMetrics(),
  val lastActionLabel: String = "",
  val keyLogs: List<RemoteKeyLog> = emptyList(),
  val activeVirtualKey: String? = null,
  val touchpadState: TouchpadCursorState = TouchpadCursorState(),
  val numpadChannelInput: String = "",
  val statusBannerMessage: String? = null,
)
