package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.model.AppLanguage
import com.example.model.DeviceFormFactor
import com.example.navigation.AppRoutes
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SlateSurface

@Composable
fun AdaptiveActionCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isTvUi: Boolean = false,
  enabled: Boolean = true,
  selected: Boolean = false,
  accentColor: Color = ElectricCyan,
  containerColor: Color = CarbonElevated,
  focusedContainerColor: Color = Color(0xFF23304A),
  shape: Shape = RoundedCornerShape(16.dp),
  minHeight: Dp = if (isTvUi) 58.dp else 48.dp,
  content: @Composable () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  val interactionSource = remember { MutableInteractionSource() }

  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.03f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "adaptive_focus_scale",
  )

  val borderColor by animateColorAsState(
    targetValue =
      when {
        isFocused -> accentColor
        selected -> accentColor.copy(alpha = 0.85f)
        else -> BorderSubtle
      },
    label = "adaptive_focus_border",
  )

  val bgColor by animateColorAsState(
    targetValue =
      when {
        !enabled -> containerColor.copy(alpha = 0.45f)
        isFocused -> focusedContainerColor
        else -> containerColor
      },
    label = "adaptive_focus_bg",
  )

  Surface(
    modifier =
      modifier
        .scale(scale)
        .heightIn(min = minHeight)
        .onFocusChanged { isFocused = it.isFocused }
        .onKeyEvent { keyEvent ->
          if (enabled && keyEvent.type == KeyEventType.KeyUp) {
            val code = keyEvent.key.nativeKeyCode
            if (
              code == android.view.KeyEvent.KEYCODE_DPAD_CENTER ||
                code == android.view.KeyEvent.KEYCODE_ENTER ||
                code == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
            ) {
              onClick()
              return@onKeyEvent true
            }
          }
          false
        }
        .focusable(enabled = enabled, interactionSource = interactionSource)
        .clip(shape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(color = accentColor),
          onClick = onClick,
        ),
    shape = shape,
    color = bgColor,
    border = BorderStroke(if (isFocused) 2.5.dp else 1.dp, borderColor),
    tonalElevation = if (isFocused) 8.dp else 2.dp,
  ) {
    content()
  }
}

@Composable
fun BridgeTopBar(
  copy: AppCopy,
  effectiveFormFactor: DeviceFormFactor,
  connectedPeerName: String?,
  language: AppLanguage,
  onToggleLanguage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isTvUi = effectiveFormFactor == DeviceFormFactor.TV
  val modeColor = if (isTvUi) AmberGold else ElectricCyan

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = if (isTvUi) 24.dp else 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier =
          Modifier.size(if (isTvUi) 44.dp else 38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isTvUi) Icons.Rounded.Tv else Icons.Rounded.PhoneAndroid,
          contentDescription = copy.appTitle,
          tint = modeColor,
          modifier = Modifier.size(if (isTvUi) 26.dp else 22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(
          text = copy.appTitle,
          style = if (isTvUi) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            if (connectedPeerName != null) {
              "${copy.connectedToPrefix} $connectedPeerName"
            } else {
              copy.appSubtitle
            },
          style = MaterialTheme.typography.labelSmall,
          color = if (connectedPeerName != null) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = modeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, modeColor.copy(alpha = 0.65f)),
        modifier = Modifier.testTag("ui_mode_badge"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(modeColor))
          Text(
            text = if (isTvUi) copy.tvUiBadge else copy.mobileUiBadge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = modeColor,
            maxLines = 1,
          )
        }
      }

      AdaptiveActionCard(
        onClick = onToggleLanguage,
        isTvUi = isTvUi,
        shape = RoundedCornerShape(999.dp),
        minHeight = 48.dp,
        modifier = Modifier.testTag("language_toggle_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Translate,
            contentDescription = copy.languageSectionTitle,
            tint = ElectricCyan,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (language == AppLanguage.MALAYALAM) "EN" else "മലയാളം",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

private data class RouteNavItem(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val testTag: String,
)

private fun routeItems(copy: AppCopy): List<RouteNavItem> =
  listOf(
    RouteNavItem(AppRoutes.CONNECT, copy.routeConnect, Icons.Rounded.Link, "route_connect"),
    RouteNavItem(AppRoutes.TRANSFER, copy.routeTransfer, Icons.Rounded.ContentCopy, "route_transfer"),
    RouteNavItem(AppRoutes.HISTORY, copy.routeHistory, Icons.Rounded.History, "route_history"),
    RouteNavItem(AppRoutes.SETTINGS, copy.routeSettings, Icons.Rounded.Settings, "route_settings"),
  )

@Composable
fun BridgeBottomNavBar(
  copy: AppCopy,
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationBar(
    containerColor = SlateSurface,
    tonalElevation = 6.dp,
    modifier = modifier.navigationBarsPadding(),
  ) {
    routeItems(copy).forEach { item ->
      val selected = currentRoute == item.route
      NavigationBarItem(
        selected = selected,
        onClick = { onNavigate(item.route) },
        modifier = Modifier.testTag(item.testTag),
        icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
        label = { Text(text = item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        colors =
          NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
      )
    }
  }
}

@Composable
fun BridgeTvNavRail(
  copy: AppCopy,
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    containerColor = SlateSurface,
    modifier = modifier.padding(vertical = 8.dp),
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    routeItems(copy).forEach { item ->
      val selected = currentRoute == item.route
      NavigationRailItem(
        selected = selected,
        onClick = { onNavigate(item.route) },
        modifier = Modifier.padding(vertical = 8.dp).testTag("rail_${item.testTag}"),
        icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
        label = { Text(text = item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        colors =
          NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
      )
    }
  }
}
