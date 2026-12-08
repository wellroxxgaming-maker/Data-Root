package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.SoundEffectConstants
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.InstalledAppInfo
import com.example.model.NetworkKind
import com.example.model.SystemMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class SystemShortcut {
  WIFI,
  DISPLAY,
  SOUND,
  BLUETOOTH,
  MAIN_SETTINGS,
}

class TvBoxSystemController(private val context: Context) {

  private val audioManager: AudioManager? =
    context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

  fun readSystemMetrics(): SystemMetrics {
    val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
    val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
    val isMuted =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        audioManager?.isStreamMute(AudioManager.STREAM_MUSIC) == true || curVol == 0
      } else {
        curVol == 0
      }

    val (freeGb, totalGb) = readStorageStats()
    val (availRamGb, totalRamGb) = readRamStats()
    val dm = context.resources.displayMetrics
    val pm = context.packageManager

    return SystemMetrics(
      deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
      androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
      networkKind = readNetworkKind(),
      volumeLevel = curVol,
      maxVolume = maxVol,
      isMuted = isMuted,
      freeStorageGb = freeGb,
      totalStorageGb = totalGb,
      availRamGb = availRamGb,
      totalRamGb = totalRamGb,
      hasTouchscreen = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN),
      hasLeanback = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK),
      screenResolution = "${dm.widthPixels} × ${dm.heightPixels} (${dm.densityDpi} dpi)",
    )
  }

  fun adjustVolume(direction: Int, playClickSound: Boolean) {
    val am = audioManager ?: return
    am.adjustStreamVolume(
      AudioManager.STREAM_MUSIC,
      direction,
      AudioManager.FLAG_SHOW_UI,
    )
    if (playClickSound) {
      am.playSoundEffect(SoundEffectConstants.CLICK)
    }
  }

  fun setVolume(level: Int) {
    val am = audioManager ?: return
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    am.setStreamVolume(
      AudioManager.STREAM_MUSIC,
      level.coerceIn(0, max),
      AudioManager.FLAG_SHOW_UI,
    )
  }

  fun toggleMute(currentlyMuted: Boolean): Boolean {
    val am = audioManager ?: return currentlyMuted
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      am.adjustStreamVolume(
        AudioManager.STREAM_MUSIC,
        if (currentlyMuted) AudioManager.ADJUST_UNMUTE else AudioManager.ADJUST_MUTE,
        AudioManager.FLAG_SHOW_UI,
      )
      !currentlyMuted
    } else {
      val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
      val target = if (currentlyMuted) (max / 3).coerceAtLeast(1) else 0
      am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
      !currentlyMuted
    }
  }

  fun dispatchMediaKey(keyCode: Int, playClickSound: Boolean) {
    val am = audioManager ?: return
    val now = SystemClock.uptimeMillis()
    am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
    am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
    if (playClickSound) {
      am.playSoundEffect(SoundEffectConstants.CLICK)
    }
  }

  fun playNavigationSound(isDirectional: Boolean = false) {
    val effect =
      if (isDirectional) SoundEffectConstants.NAVIGATION_RIGHT else SoundEffectConstants.CLICK
    audioManager?.playSoundEffect(effect)
  }

  suspend fun queryInstalledApps(favoritePackages: Set<String>): List<InstalledAppInfo> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val ownPackage = context.packageName

      val leanbackIntent =
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
      val leanbackPackages =
        pm.queryIntentActivities(leanbackIntent, 0)
          .mapNotNull { it.activityInfo?.packageName }
          .toSet()

      val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
      val launcherResolves = pm.queryIntentActivities(launcherIntent, 0)

      val combinedPackages = LinkedHashMap<String, InstalledAppInfo>()
      for (info in launcherResolves) {
        val pkg = info.activityInfo?.packageName ?: continue
        if (pkg == ownPackage || combinedPackages.containsKey(pkg)) continue
        val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
        val bitmap = drawableToImageBitmap(info.loadIcon(pm))
        combinedPackages[pkg] =
          InstalledAppInfo(
            packageName = pkg,
            label = label,
            isLeanback = pkg in leanbackPackages,
            isFavorite = pkg in favoritePackages,
            iconBitmap = bitmap,
          )
      }

      // Include leanback-only TV apps that might not expose standard LAUNCHER category
      val leanbackResolves = pm.queryIntentActivities(leanbackIntent, 0)
      for (info in leanbackResolves) {
        val pkg = info.activityInfo?.packageName ?: continue
        if (pkg == ownPackage || combinedPackages.containsKey(pkg)) continue
        val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
        val bitmap = drawableToImageBitmap(info.loadIcon(pm))
        combinedPackages[pkg] =
          InstalledAppInfo(
            packageName = pkg,
            label = label,
            isLeanback = true,
            isFavorite = pkg in favoritePackages,
            iconBitmap = bitmap,
          )
      }

      combinedPackages.values.sortedWith(
        compareByDescending<InstalledAppInfo> { it.isFavorite }
          .thenByDescending { it.isLeanback }
          .thenBy { it.label.lowercase() }
      )
    }

  fun launchApp(packageName: String): Boolean {
    val pm = context.packageManager
    val intent =
      pm.getLeanbackLaunchIntentForPackage(packageName)
        ?: pm.getLaunchIntentForPackage(packageName)
        ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  fun openSystemShortcut(shortcut: SystemShortcut): Boolean {
    val action =
      when (shortcut) {
        SystemShortcut.WIFI -> Settings.ACTION_WIFI_SETTINGS
        SystemShortcut.DISPLAY -> Settings.ACTION_DISPLAY_SETTINGS
        SystemShortcut.SOUND -> Settings.ACTION_SOUND_SETTINGS
        SystemShortcut.BLUETOOTH -> Settings.ACTION_BLUETOOTH_SETTINGS
        SystemShortcut.MAIN_SETTINGS -> Settings.ACTION_SETTINGS
      }
    val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrElse {
      if (shortcut != SystemShortcut.MAIN_SETTINGS) {
        val fallback =
          Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
          context.startActivity(fallback)
          true
        }.getOrDefault(false)
      } else {
        false
      }
    }
  }

  private fun readNetworkKind(): NetworkKind {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return NetworkKind.OFFLINE
    val network = cm.activeNetwork ?: return NetworkKind.OFFLINE
    val caps = cm.getNetworkCapabilities(network) ?: return NetworkKind.OFFLINE
    return when {
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkKind.ETHERNET
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkKind.WIFI
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkKind.CELLULAR
      else -> NetworkKind.OFFLINE
    }
  }

  private fun readStorageStats(): Pair<Float, Float> {
    return runCatching {
      val stat = StatFs(Environment.getDataDirectory().path)
      val bytesToGb = 1024f * 1024f * 1024f
      val free = stat.availableBytes / bytesToGb
      val total = stat.totalBytes / bytesToGb
      free to total
    }.getOrDefault(0f to 0f)
  }

  private fun readRamStats(): Pair<Float, Float> {
    return runCatching {
      val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
      val memInfo = ActivityManager.MemoryInfo()
      am?.getMemoryInfo(memInfo)
      val bytesToGb = 1024f * 1024f * 1024f
      (memInfo.availMem / bytesToGb) to (memInfo.totalMem / bytesToGb)
    }.getOrDefault(0f to 0f)
  }

  private fun drawableToImageBitmap(drawable: Drawable?): ImageBitmap? {
    if (drawable == null) return null
    return runCatching {
      val targetSize = 96
      if (drawable is BitmapDrawable && drawable.bitmap != null) {
        val bmp = drawable.bitmap
        val scaled =
          if (bmp.width > targetSize || bmp.height > targetSize) {
            Bitmap.createScaledBitmap(bmp, targetSize, targetSize, true)
          } else {
            bmp
          }
        return scaled.asImageBitmap()
      }
      val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(targetSize) ?: targetSize
      val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(targetSize) ?: targetSize
      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)
      drawable.setBounds(0, 0, canvas.width, canvas.height)
      drawable.draw(canvas)
      bitmap.asImageBitmap()
    }.getOrNull()
  }
}
