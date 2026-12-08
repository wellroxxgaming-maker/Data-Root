package com.example.system

import android.app.UiModeManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import com.example.model.DeviceFormFactor
import com.example.model.UiLayoutPreference

class DeviceBridgeHelper(private val context: Context) {

  private val clipboardManager: ClipboardManager? =
    context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager

  fun detectDeviceFormFactor(): DeviceFormFactor {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTelevisionUiMode =
      uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val hasLeanback = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    val noTouchscreen = !context.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
    return if (isTelevisionUiMode || hasLeanback || noTouchscreen) {
      DeviceFormFactor.TV
    } else {
      DeviceFormFactor.MOBILE
    }
  }

  fun deviceDisplayName(): String {
    val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
    val model = Build.MODEL.orEmpty()
    return if (model.startsWith(manufacturer, ignoreCase = true)) {
      model
    } else {
      "$manufacturer $model".trim()
    }.ifBlank { "Android Device" }
  }

  fun copyToClipboard(text: String, label: String = "BoxControl") {
    val cm = clipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  fun readFromClipboard(): String? {
    val cm = clipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()?.takeIf { it.isNotBlank() }
  }

  fun isHttpUrl(text: String): Boolean {
    val trimmed = text.trim()
    return trimmed.startsWith("https://", ignoreCase = true) ||
      trimmed.startsWith("http://", ignoreCase = true)
  }

  fun openUrl(url: String): Boolean {
    if (!isHttpUrl(url)) return false
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }
}

fun resolveEffectiveFormFactor(
  detected: DeviceFormFactor,
  preference: UiLayoutPreference,
  availableWidthDp: Float,
): DeviceFormFactor {
  return when (preference) {
    UiLayoutPreference.TV -> DeviceFormFactor.TV
    UiLayoutPreference.MOBILE -> DeviceFormFactor.MOBILE
    UiLayoutPreference.AUTO -> {
      if (detected == DeviceFormFactor.TV || availableWidthDp >= 720f) {
        DeviceFormFactor.TV
      } else {
        DeviceFormFactor.MOBILE
      }
    }
  }
}
