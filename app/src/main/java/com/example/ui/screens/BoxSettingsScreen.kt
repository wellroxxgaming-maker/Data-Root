package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.i18n.networkLabel
import com.example.model.AppLanguage
import com.example.model.BoxControlUiState
import com.example.model.FocusRingStyle
import com.example.model.TargetDensity
import com.example.ui.components.DualFocusSurface
import com.example.ui.components.targetMinHeight
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun BoxSettingsScreen(
  state: BoxControlUiState,
  copy: AppCopy,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectFocusRing: (FocusRingStyle) -> Unit,
  onSelectDensity: (TargetDensity) -> Unit,
  onToggleHaptic: (Boolean) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onSetDimmer: (Float) -> Unit,
  onRefreshMetrics: () -> Unit,
  onRemoteFocus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val minTarget = targetMinHeight(state.targetDensity)
  val metrics = state.systemMetrics

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = copy.settingsTitle,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    // Language Selection
    item {
      SettingsSectionCard(title = copy.languageSection) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(
            AppLanguage.MALAYALAM to "മലയാളം",
            AppLanguage.ENGLISH to "English",
          ).forEach { (lang, label) ->
            val selected = state.language == lang
            DualFocusSurface(
              onClick = { onSelectLanguage(lang) },
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              selected = selected,
              containerColor =
                if (selected) MaterialTheme.colorScheme.primaryContainer else CarbonElevated,
              minHeight = minTarget,
              modifier = Modifier.weight(1f).testTag("settings_lang_${lang.name.lowercase()}"),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.titleMedium,
                  color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }

    // Remote Focus Ring Color
    item {
      SettingsSectionCard(title = copy.focusStyleSection) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(
            Triple(FocusRingStyle.CYAN, copy.focusCyan, ElectricCyan),
            Triple(FocusRingStyle.AMBER, copy.focusAmber, AmberGold),
            Triple(FocusRingStyle.WHITE, copy.focusWhite, TextPrimary),
          ).forEach { (style, label, color) ->
            val selected = state.focusRingStyle == style
            DualFocusSurface(
              onClick = { onSelectFocusRing(style) },
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              selected = selected,
              selectedBorderColor = color,
              minHeight = minTarget,
              modifier = Modifier.weight(1f).testTag("focus_ring_${style.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = label,
                  tint = if (selected) color else color.copy(alpha = 0.45f),
                )
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) color else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }

    // Touch Target Size
    item {
      SettingsSectionCard(title = copy.targetSizeSection) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(
            TargetDensity.STANDARD to copy.densityStandard,
            TargetDensity.LARGE_TV_BOX to copy.densityLargeTv,
          ).forEach { (density, label) ->
            val selected = state.targetDensity == density
            DualFocusSurface(
              onClick = { onSelectDensity(density) },
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              selected = selected,
              containerColor =
                if (selected) MaterialTheme.colorScheme.primaryContainer else CarbonElevated,
              minHeight = minTarget,
              modifier = Modifier.weight(1f).testTag("density_${density.name.lowercase()}"),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }

    // Screen Night Dimmer + Feedback Toggles
    item {
      SettingsSectionCard(title = copy.feedbackSection) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          DualFocusSurface(
            onClick = { onToggleHaptic(!state.hapticEnabled) },
            focusRingStyle = state.focusRingStyle,
            hapticEnabled = state.hapticEnabled,
            onRemoteFocus = onRemoteFocus,
            minHeight = minTarget,
            modifier = Modifier.fillMaxWidth().testTag("toggle_haptic"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = copy.hapticFeedback,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Switch(
                checked = state.hapticEnabled,
                onCheckedChange = onToggleHaptic,
                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan),
              )
            }
          }

          DualFocusSurface(
            onClick = { onToggleSound(!state.soundEnabled) },
            focusRingStyle = state.focusRingStyle,
            hapticEnabled = state.hapticEnabled,
            onRemoteFocus = onRemoteFocus,
            minHeight = minTarget,
            modifier = Modifier.fillMaxWidth().testTag("toggle_sound"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = copy.soundFeedback,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Switch(
                checked = state.soundEnabled,
                onCheckedChange = onToggleSound,
                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan),
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Brightness4,
                  contentDescription = copy.nightDimmerLabel,
                  tint = AmberGold,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = copy.nightDimmerLabel,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = "${(state.screenDimmer * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = AmberGold,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              DualFocusSurface(
                onClick = { onSetDimmer((state.screenDimmer - 0.1f).coerceAtLeast(0f)) },
                focusRingStyle = state.focusRingStyle,
                hapticEnabled = state.hapticEnabled,
                onRemoteFocus = onRemoteFocus,
                minHeight = 48.dp,
                modifier = Modifier.size(48.dp).testTag("dimmer_minus"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text("-", style = MaterialTheme.typography.titleLarge)
                }
              }
              Slider(
                value = state.screenDimmer,
                onValueChange = onSetDimmer,
                valueRange = 0f..0.7f,
                colors =
                  SliderDefaults.colors(
                    thumbColor = AmberGold,
                    activeTrackColor = AmberGold,
                    inactiveTrackColor = CarbonElevated,
                  ),
                modifier = Modifier.weight(1f).testTag("dimmer_slider"),
              )
              DualFocusSurface(
                onClick = { onSetDimmer((state.screenDimmer + 0.1f).coerceAtMost(0.7f)) },
                focusRingStyle = state.focusRingStyle,
                hapticEnabled = state.hapticEnabled,
                onRemoteFocus = onRemoteFocus,
                minHeight = 48.dp,
                modifier = Modifier.size(48.dp).testTag("dimmer_plus"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text("+", style = MaterialTheme.typography.titleLarge)
                }
              }
            }
          }
        }
      }
    }

    // TV Box Hardware Info
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = SlateSurface,
        modifier = Modifier.fillMaxWidth().testTag("diagnostics_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = copy.diagnosticsTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            DualFocusSurface(
              onClick = onRefreshMetrics,
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              shape = RoundedCornerShape(999.dp),
              minHeight = 48.dp,
              modifier = Modifier.testTag("refresh_metrics_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = copy.refreshMetrics,
                  tint = ElectricCyan,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = copy.refreshMetrics,
                  style = MaterialTheme.typography.labelLarge,
                  color = ElectricCyan,
                )
              }
            }
          }

          DiagnosticRow(copy.deviceModelLabel, metrics.deviceModel)
          DiagnosticRow(copy.androidVersionLabel, metrics.androidVersion)
          DiagnosticRow(copy.networkLabel, copy.networkLabel(metrics.networkKind))
          DiagnosticRow(
            copy.storageLabel,
            String.format(
              Locale.US,
              "%.1f GB / %.1f GB",
              metrics.freeStorageGb,
              metrics.totalStorageGb,
            ),
          )
          DiagnosticRow(
            copy.ramLabel,
            String.format(Locale.US, "%.1f GB / %.1f GB", metrics.availRamGb, metrics.totalRamGb),
          )
          DiagnosticRow("Display", metrics.screenResolution)

          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CapabilityChip(
              label = copy.touchCapable,
              enabled = metrics.hasTouchscreen,
              icon = Icons.Rounded.TouchApp,
            )
            CapabilityChip(
              label = copy.tvRemoteCapable,
              enabled = true,
              icon = Icons.Rounded.SettingsRemote,
            )
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      content()
    }
  }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun CapabilityChip(
  label: String,
  enabled: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
  val color = if (enabled) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = color.copy(alpha = 0.14f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = color,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = color,
      )
    }
  }
}
