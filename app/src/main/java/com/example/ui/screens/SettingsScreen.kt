package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.i18n.formFactorLabel
import com.example.model.AppLanguage
import com.example.model.BridgeUiState
import com.example.model.UiLayoutPreference
import com.example.ui.components.AdaptiveActionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateSurface

@Composable
fun SettingsScreen(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onSelectUiLayout: (UiLayoutPreference) -> Unit,
  onToggleAutoCopy: (Boolean) -> Unit,
  onToggleReceiver: (Boolean) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = if (isTvUi) 24.dp else 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = copy.settingsTitle,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    item {
      SettingsCard(title = copy.uiModeSectionTitle) {
        Text(
          text = "${copy.detectedAsPrefix} ${copy.formFactorLabel(state.detectedFormFactor)}",
          style = MaterialTheme.typography.bodyMedium,
          color = AmberGold,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(
            UiLayoutPreference.AUTO to copy.uiModeAuto,
            UiLayoutPreference.TV to copy.uiModeTv,
            UiLayoutPreference.MOBILE to copy.uiModeMobile,
          ).forEach { (pref, label) ->
            val selected = state.uiLayoutPreference == pref
            AdaptiveActionCard(
              onClick = { onSelectUiLayout(pref) },
              isTvUi = isTvUi,
              selected = selected,
              containerColor =
                if (selected) MaterialTheme.colorScheme.primaryContainer else CarbonElevated,
              modifier = Modifier.weight(1f).testTag("ui_pref_${pref.name.lowercase()}"),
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

    item {
      SettingsCard(title = copy.clipboardSectionTitle) {
        AdaptiveActionCard(
          onClick = { onToggleAutoCopy(!state.autoCopyOnReceive) },
          isTvUi = isTvUi,
          modifier = Modifier.fillMaxWidth().testTag("toggle_auto_copy"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = copy.autoCopyLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = copy.autoCopyDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = state.autoCopyOnReceive,
              onCheckedChange = onToggleAutoCopy,
              colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan),
            )
          }
        }

        AdaptiveActionCard(
          onClick = { onToggleReceiver(!state.isReceiverRunning) },
          isTvUi = isTvUi,
          modifier = Modifier.fillMaxWidth().testTag("toggle_receiver"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = copy.receiverToggleLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = copy.receiverToggleDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = state.isReceiverRunning,
              onCheckedChange = onToggleReceiver,
              colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan),
            )
          }
        }
      }
    }

    item {
      SettingsCard(title = copy.languageSectionTitle) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(
            AppLanguage.MALAYALAM to "മലയാളം",
            AppLanguage.ENGLISH to "English",
          ).forEach { (lang, label) ->
            val selected = state.language == lang
            AdaptiveActionCard(
              onClick = { onSelectLanguage(lang) },
              isTvUi = isTvUi,
              selected = selected,
              containerColor =
                if (selected) MaterialTheme.colorScheme.primaryContainer else CarbonElevated,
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

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun SettingsCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, BorderSubtle),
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
