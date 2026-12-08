package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.model.AppFilter
import com.example.model.BoxControlUiState
import com.example.model.InstalledAppInfo
import com.example.ui.components.DualFocusSurface
import com.example.ui.components.targetMinHeight
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateSurface

@Composable
fun AppsLauncherScreen(
  state: BoxControlUiState,
  copy: AppCopy,
  onSearchChange: (String) -> Unit,
  onFilterSelect: (AppFilter) -> Unit,
  onLaunchApp: (InstalledAppInfo) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onRefreshApps: () -> Unit,
  onRemoteFocus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val minTarget = targetMinHeight(state.targetDensity)

  val filteredApps =
    remember(state.apps, state.appSearchQuery, state.appFilter) {
      state.apps.filter { app ->
        val matchesQuery =
          state.appSearchQuery.isBlank() ||
            app.label.contains(state.appSearchQuery, ignoreCase = true) ||
            app.packageName.contains(state.appSearchQuery, ignoreCase = true)
        val matchesFilter =
          when (state.appFilter) {
            AppFilter.ALL -> true
            AppFilter.FAVORITES -> app.isFavorite
            AppFilter.TV_OPTIMIZED -> app.isLeanback
          }
        matchesQuery && matchesFilter
      }
    }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Spacer(modifier = Modifier.height(4.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedTextField(
        value = state.appSearchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text(copy.searchAppsPlaceholder) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = copy.searchAppsPlaceholder,
            tint = ElectricCyan,
          )
        },
        trailingIcon = {
          if (state.appSearchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = copy.clearChannel,
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = BorderSubtle,
            focusedContainerColor = SlateSurface,
            unfocusedContainerColor = SlateSurface,
          ),
        modifier = Modifier.weight(1f).testTag("apps_search_field"),
      )

      DualFocusSurface(
        onClick = onRefreshApps,
        focusRingStyle = state.focusRingStyle,
        hapticEnabled = state.hapticEnabled,
        onRemoteFocus = onRemoteFocus,
        minHeight = minTarget,
        modifier = Modifier.size(minTarget).testTag("apps_refresh_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = copy.refreshMetrics,
            tint = ElectricCyan,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val filters =
        listOf(
          AppFilter.ALL to copy.filterAll,
          AppFilter.FAVORITES to copy.filterFavorites,
          AppFilter.TV_OPTIMIZED to copy.filterTvOptimized,
        )
      filters.forEach { (filter, label) ->
        val selected = state.appFilter == filter
        DualFocusSurface(
          onClick = { onFilterSelect(filter) },
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          selected = selected,
          containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else SlateSurface,
          shape = RoundedCornerShape(999.dp),
          minHeight = 48.dp,
          modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
              color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }
      }
    }

    if (state.appsLoading) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = ElectricCyan)
      }
    } else if (filteredApps.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Apps,
            contentDescription = copy.noAppsFound,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = copy.noAppsFound,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(filteredApps, key = { it.packageName }) { app ->
          AppGridCard(
            app = app,
            copy = copy,
            state = state,
            minHeight = minTarget,
            onLaunch = { onLaunchApp(app) },
            onToggleFavorite = { onToggleFavorite(app.packageName) },
            onRemoteFocus = onRemoteFocus,
          )
        }
      }
    }
  }
}

@Composable
private fun AppGridCard(
  app: InstalledAppInfo,
  copy: AppCopy,
  state: BoxControlUiState,
  minHeight: androidx.compose.ui.unit.Dp,
  onLaunch: () -> Unit,
  onToggleFavorite: () -> Unit,
  onRemoteFocus: () -> Unit,
) {
  DualFocusSurface(
    onClick = onLaunch,
    onLongClick = onToggleFavorite,
    focusRingStyle = state.focusRingStyle,
    hapticEnabled = state.hapticEnabled,
    onRemoteFocus = onRemoteFocus,
    minHeight = minHeight,
    containerColor = SlateSurface,
    modifier = Modifier.fillMaxWidth().testTag("app_card_${app.packageName}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        if (app.iconBitmap != null) {
          Image(
            bitmap = app.iconBitmap,
            contentDescription = app.label,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)),
          )
        } else {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(CarbonElevated),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Tv,
              contentDescription = app.label,
              tint = ElectricCyan,
            )
          }
        }

        DualFocusSurface(
          onClick = onToggleFavorite,
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          shape = RoundedCornerShape(12.dp),
          containerColor = CarbonElevated,
          minHeight = 48.dp,
          modifier = Modifier.size(48.dp).testTag("pin_${app.packageName}"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (app.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
              contentDescription = if (app.isFavorite) copy.unpinFavorite else copy.pinFavorite,
              tint = if (app.isFavorite) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = app.label,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (app.isLeanback) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = ElectricCyan.copy(alpha = 0.16f),
            ) {
              Text(
                text = copy.tvBadge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ElectricCyan,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
          Text(
            text = copy.launchApp,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }
  }
}
