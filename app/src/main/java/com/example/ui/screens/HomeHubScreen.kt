package com.example.ui.screens

import android.view.KeyEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppCopy
import com.example.i18n.networkLabel
import com.example.model.BoxControlUiState
import com.example.model.InstalledAppInfo
import com.example.model.NavTab
import com.example.model.NetworkKind
import com.example.system.SystemShortcut
import com.example.ui.components.DualFocusSurface
import com.example.ui.components.targetMinHeight
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import kotlin.math.roundToInt

@Composable
fun HomeHubScreen(
  state: BoxControlUiState,
  copy: AppCopy,
  onNavigateTab: (NavTab) -> Unit,
  onVolumeUp: () -> Unit,
  onVolumeDown: () -> Unit,
  onSetVolume: (Int) -> Unit,
  onToggleMute: () -> Unit,
  onMediaKey: (Int, String, String) -> Unit,
  onLaunchApp: (InstalledAppInfo) -> Unit,
  onOpenShortcut: (SystemShortcut, String) -> Unit,
  onRemoteFocus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val minTarget = targetMinHeight(state.targetDensity)
  val metrics = state.systemMetrics
  val pinnedOrTopApps =
    state.apps
      .sortedWith(compareByDescending<InstalledAppInfo> { it.isFavorite }.thenByDescending { it.isLeanback })
      .take(10)

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    item {
      HeroBannerCard(
        copy = copy,
        deviceModel = metrics.deviceModel,
        androidVersion = metrics.androidVersion,
        networkLabel = copy.networkLabel(metrics.networkKind),
        isOnline = metrics.networkKind != NetworkKind.OFFLINE,
      )
    }

    item {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            HighlightAdvantageCard(
              title = copy.benefitTouchTitle,
              description = copy.benefitTouchDesc,
              icon = Icons.Rounded.TouchApp,
              accentColor = ElectricCyan,
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              minHeight = minTarget,
              onRemoteFocus = onRemoteFocus,
              onClick = { onNavigateTab(NavTab.REMOTE) },
              modifier = Modifier.weight(1f).testTag("card_benefit_touch"),
            )
            HighlightAdvantageCard(
              title = copy.benefitRemoteTitle,
              description = copy.benefitRemoteDesc,
              icon = Icons.Rounded.SettingsRemote,
              accentColor = AmberGold,
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              minHeight = minTarget,
              onRemoteFocus = onRemoteFocus,
              onClick = { onNavigateTab(NavTab.REMOTE) },
              modifier = Modifier.weight(1f).testTag("card_benefit_remote"),
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HighlightAdvantageCard(
              title = copy.benefitTouchTitle,
              description = copy.benefitTouchDesc,
              icon = Icons.Rounded.TouchApp,
              accentColor = ElectricCyan,
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              minHeight = minTarget,
              onRemoteFocus = onRemoteFocus,
              onClick = { onNavigateTab(NavTab.REMOTE) },
              modifier = Modifier.fillMaxWidth().testTag("card_benefit_touch"),
            )
            HighlightAdvantageCard(
              title = copy.benefitRemoteTitle,
              description = copy.benefitRemoteDesc,
              icon = Icons.Rounded.SettingsRemote,
              accentColor = AmberGold,
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              minHeight = minTarget,
              onRemoteFocus = onRemoteFocus,
              onClick = { onNavigateTab(NavTab.REMOTE) },
              modifier = Modifier.fillMaxWidth().testTag("card_benefit_remote"),
            )
          }
        }
      }
    }

    item {
      VolumeAndMediaCard(
        state = state,
        copy = copy,
        minTarget = minTarget,
        onVolumeUp = onVolumeUp,
        onVolumeDown = onVolumeDown,
        onSetVolume = onSetVolume,
        onToggleMute = onToggleMute,
        onMediaKey = onMediaKey,
        onRemoteFocus = onRemoteFocus,
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = copy.pinnedAppsTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          DualFocusSurface(
            onClick = { onNavigateTab(NavTab.APPS) },
            focusRingStyle = state.focusRingStyle,
            hapticEnabled = state.hapticEnabled,
            onRemoteFocus = onRemoteFocus,
            shape = RoundedCornerShape(999.dp),
            minHeight = 48.dp,
            modifier = Modifier.testTag("view_all_apps_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = copy.viewAllApps,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = copy.viewAllApps,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }

        if (pinnedOrTopApps.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateSurface,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(18.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = copy.noAppsFound,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(pinnedOrTopApps, key = { it.packageName }) { app ->
              QuickAppTile(
                app = app,
                copy = copy,
                focusRingStyle = state.focusRingStyle,
                hapticEnabled = state.hapticEnabled,
                onRemoteFocus = onRemoteFocus,
                onClick = { onLaunchApp(app) },
              )
            }
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = copy.quickSettingsTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        val shortcuts =
          listOf(
            Triple(SystemShortcut.WIFI, copy.wifiSettings, Icons.Rounded.Wifi),
            Triple(SystemShortcut.DISPLAY, copy.displaySettings, Icons.Rounded.Brightness6),
            Triple(SystemShortcut.SOUND, copy.soundSettings, Icons.Rounded.GraphicEq),
            Triple(SystemShortcut.BLUETOOTH, copy.bluetoothSettings, Icons.Rounded.Bluetooth),
            Triple(SystemShortcut.MAIN_SETTINGS, copy.systemSettings, Icons.Rounded.Settings),
          )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(shortcuts, key = { it.first.name }) { (shortcut, label, icon) ->
            DualFocusSurface(
              onClick = { onOpenShortcut(shortcut, label) },
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              minHeight = minTarget,
              modifier = Modifier.width(122.dp).testTag("shortcut_${shortcut.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.Start,
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = label,
                  tint = ElectricCyan,
                  modifier = Modifier.size(24.dp),
                )
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun HeroBannerCard(
  copy: AppCopy,
  deviceModel: String,
  androidVersion: String,
  networkLabel: String,
  isOnline: Boolean,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = SlateSurface,
    modifier = Modifier.fillMaxWidth().height(196.dp),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_tvbox_hero_1796734707218),
        contentDescription = copy.heroTitle,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    ObsidianBg.copy(alpha = 0.94f),
                    ObsidianBg.copy(alpha = 0.72f),
                    Color.Transparent,
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color =
              (if (isOnline) EmeraldMint else MaterialTheme.colorScheme.error).copy(alpha = 0.16f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(7.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) EmeraldMint else MaterialTheme.colorScheme.error)
              )
              Text(
                text = networkLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isOnline) EmeraldMint else MaterialTheme.colorScheme.error,
              )
            }
          }
          if (deviceModel.isNotBlank()) {
            Text(
              text = deviceModel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = copy.heroTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = copy.heroSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          if (androidVersion.isNotBlank()) {
            Text(
              text = androidVersion,
              style = MaterialTheme.typography.labelSmall,
              color = ElectricCyan,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HighlightAdvantageCard(
  title: String,
  description: String,
  icon: ImageVector,
  accentColor: Color,
  focusRingStyle: com.example.model.FocusRingStyle,
  hapticEnabled: Boolean,
  minHeight: androidx.compose.ui.unit.Dp,
  onRemoteFocus: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  DualFocusSurface(
    onClick = onClick,
    focusRingStyle = focusRingStyle,
    hapticEnabled = hapticEnabled,
    onRemoteFocus = onRemoteFocus,
    minHeight = minHeight,
    containerColor = SlateSurface,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accentColor,
          modifier = Modifier.size(26.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun VolumeAndMediaCard(
  state: BoxControlUiState,
  copy: AppCopy,
  minTarget: androidx.compose.ui.unit.Dp,
  onVolumeUp: () -> Unit,
  onVolumeDown: () -> Unit,
  onSetVolume: (Int) -> Unit,
  onToggleMute: () -> Unit,
  onMediaKey: (Int, String, String) -> Unit,
  onRemoteFocus: () -> Unit,
) {
  val metrics = state.systemMetrics
  val percent = ((metrics.volumeLevel.toFloat() / metrics.maxVolume.coerceAtLeast(1)) * 100).roundToInt()

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = copy.mediaAndVolumeTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = if (metrics.isMuted) copy.mute else "${copy.volumeLabel} $percent%",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = if (metrics.isMuted) AmberGold else ElectricCyan,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DualFocusSurface(
          onClick = onVolumeDown,
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          minHeight = minTarget,
          modifier = Modifier.size(minTarget).testTag("home_vol_down"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
              contentDescription = copy.volDown,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Slider(
          value = metrics.volumeLevel.toFloat(),
          onValueChange = { onSetVolume(it.roundToInt()) },
          valueRange = 0f..metrics.maxVolume.toFloat().coerceAtLeast(1f),
          colors =
            SliderDefaults.colors(
              thumbColor = ElectricCyan,
              activeTrackColor = ElectricCyan,
              inactiveTrackColor = CarbonElevated,
            ),
          modifier = Modifier.weight(1f).testTag("home_volume_slider"),
        )

        DualFocusSurface(
          onClick = onVolumeUp,
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          minHeight = minTarget,
          modifier = Modifier.size(minTarget).testTag("home_vol_up"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = copy.volUp,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        DualFocusSurface(
          onClick = onToggleMute,
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          selected = metrics.isMuted,
          selectedBorderColor = AmberGold,
          minHeight = minTarget,
          modifier = Modifier.size(minTarget).testTag("home_vol_mute"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
              contentDescription = if (metrics.isMuted) copy.unmute else copy.mute,
              tint = if (metrics.isMuted) AmberGold else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val controls =
          listOf(
            Triple(KeyEvent.KEYCODE_MEDIA_PREVIOUS, Icons.Rounded.SkipPrevious, copy.prevTrack to "PREV"),
            Triple(KeyEvent.KEYCODE_MEDIA_REWIND, Icons.Rounded.FastRewind, copy.rewind to "REW"),
            Triple(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, Icons.Rounded.PlayArrow, copy.playPause to "PLAY_PAUSE"),
            Triple(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, Icons.Rounded.FastForward, copy.fastForward to "FF"),
            Triple(KeyEvent.KEYCODE_MEDIA_NEXT, Icons.Rounded.SkipNext, copy.nextTrack to "NEXT"),
          )
        controls.forEach { (keyCode, icon, meta) ->
          val (label, tag) = meta
          val isPlay = keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
          DualFocusSurface(
            onClick = { onMediaKey(keyCode, label, tag) },
            focusRingStyle = state.focusRingStyle,
            hapticEnabled = state.hapticEnabled,
            onRemoteFocus = onRemoteFocus,
            containerColor = if (isPlay) MaterialTheme.colorScheme.primaryContainer else CarbonElevated,
            minHeight = minTarget,
            modifier = Modifier.weight(1f).testTag("media_${tag.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
              Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isPlay) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(26.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuickAppTile(
  app: InstalledAppInfo,
  copy: AppCopy,
  focusRingStyle: com.example.model.FocusRingStyle,
  hapticEnabled: Boolean,
  onRemoteFocus: () -> Unit,
  onClick: () -> Unit,
) {
  DualFocusSurface(
    onClick = onClick,
    focusRingStyle = focusRingStyle,
    hapticEnabled = hapticEnabled,
    onRemoteFocus = onRemoteFocus,
    minHeight = 112.dp,
    modifier = Modifier.width(126.dp).testTag("quick_app_${app.packageName}"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (app.iconBitmap != null) {
          Image(
            bitmap = app.iconBitmap,
            contentDescription = app.label,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Tv,
            contentDescription = app.label,
            tint = ElectricCyan,
            modifier = Modifier.size(40.dp),
          )
        }
        if (app.isFavorite) {
          Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = copy.pinFavorite,
            tint = AmberGold,
            modifier = Modifier.size(16.dp).align(Alignment.TopEnd),
          )
        }
      }
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
