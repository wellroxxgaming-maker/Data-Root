package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.model.AppLanguage
import com.example.model.FocusRingStyle
import com.example.model.InputMode
import com.example.model.NavTab
import com.example.model.TargetDensity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary

fun focusRingColor(style: FocusRingStyle): Color =
  when (style) {
    FocusRingStyle.CYAN -> ElectricCyan
    FocusRingStyle.AMBER -> AmberGold
    FocusRingStyle.WHITE -> TextPrimary
  }

fun targetMinHeight(density: TargetDensity): Dp =
  when (density) {
    TargetDensity.STANDARD -> 48.dp
    TargetDensity.LARGE_TV_BOX -> 58.dp
  }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DualFocusSurface(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  focusRingStyle: FocusRingStyle = FocusRingStyle.CYAN,
  hapticEnabled: Boolean = true,
  onRemoteFocus: () -> Unit = {},
  shape: Shape = RoundedCornerShape(18.dp),
  containerColor: Color = CarbonElevated,
  focusedContainerColor: Color = Color(0xFF23304A),
  selected: Boolean = false,
  selectedBorderColor: Color = focusRingColor(focusRingStyle),
  minHeight: Dp = 52.dp,
  content: @Composable () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  val haptic = LocalHapticFeedback.current
  val ringColor = focusRingColor(focusRingStyle)
  val interactionSource = remember { MutableInteractionSource() }

  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.03f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "dual_focus_scale",
  )

  val borderColor by animateColorAsState(
    targetValue =
      when {
        isFocused -> ringColor
        selected -> selectedBorderColor.copy(alpha = 0.85f)
        else -> BorderSubtle
      },
    label = "dual_focus_border",
  )

  val bgColor by animateColorAsState(
    targetValue = if (isFocused) focusedContainerColor else containerColor,
    label = "dual_focus_bg",
  )

  val triggerAction = {
    if (hapticEnabled) {
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    onClick()
  }

  Surface(
    modifier =
      modifier
        .scale(scale)
        .heightIn(min = minHeight)
        .onFocusChanged { focusState ->
          val nowFocused = focusState.isFocused
          if (nowFocused && !isFocused) {
            onRemoteFocus()
          }
          isFocused = nowFocused
        }
        .onKeyEvent { keyEvent ->
          if (keyEvent.type == KeyEventType.KeyUp) {
            val code = keyEvent.key.nativeKeyCode
            if (
              code == android.view.KeyEvent.KEYCODE_DPAD_CENTER ||
                code == android.view.KeyEvent.KEYCODE_ENTER ||
                code == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
            ) {
              triggerAction()
              return@onKeyEvent true
            }
          }
          false
        }
        .focusable(interactionSource = interactionSource)
        .clip(shape)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(color = ringColor),
          onClick = triggerAction,
          onLongClick = onLongClick,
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
fun InputModeTopBar(
  copy: AppCopy,
  inputMode: InputMode,
  language: AppLanguage,
  lastActionLabel: String,
  focusRingStyle: FocusRingStyle,
  onToggleLanguage: () -> Unit,
  onRemoteFocus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (inputMode == InputMode.TOUCH) {
              Icons.Rounded.TouchApp
            } else {
              Icons.Rounded.SettingsRemote
            },
          contentDescription = copy.appTitle,
          tint =
            if (inputMode == InputMode.TOUCH) ElectricCyan else AmberGold,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = copy.appTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = lastActionLabel.ifBlank { copy.tagline },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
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
      val modeColor = if (inputMode == InputMode.TOUCH) ElectricCyan else AmberGold
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = modeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, modeColor.copy(alpha = 0.6f)),
        modifier = Modifier.testTag("input_mode_badge"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(modeColor))
          Text(
            text =
              if (inputMode == InputMode.TOUCH) copy.touchModeBadge else copy.remoteModeBadge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = modeColor,
            maxLines = 1,
          )
        }
      }

      DualFocusSurface(
        onClick = onToggleLanguage,
        focusRingStyle = focusRingStyle,
        onRemoteFocus = onRemoteFocus,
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
            contentDescription = copy.languageSection,
            tint = MaterialTheme.colorScheme.primary,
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

private data class NavItemSpec(
  val tab: NavTab,
  val label: String,
  val icon: ImageVector,
  val testTag: String,
)

@Composable
fun DualControlBottomBar(
  copy: AppCopy,
  currentTab: NavTab,
  onSelectTab: (NavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val items =
    listOf(
      NavItemSpec(NavTab.HOME, copy.navHome, Icons.Rounded.Home, "nav_home"),
      NavItemSpec(NavTab.APPS, copy.navApps, Icons.Rounded.Apps, "nav_apps"),
      NavItemSpec(NavTab.REMOTE, copy.navRemote, Icons.Rounded.SettingsRemote, "nav_remote"),
      NavItemSpec(NavTab.SETTINGS, copy.navSettings, Icons.Rounded.Settings, "nav_settings"),
    )

  NavigationBar(
    containerColor = SlateSurface,
    tonalElevation = 6.dp,
    modifier = modifier.navigationBarsPadding(),
  ) {
    items.forEach { item ->
      val selected = currentTab == item.tab
      NavigationBarItem(
        selected = selected,
        onClick = { onSelectTab(item.tab) },
        modifier = Modifier.testTag(item.testTag),
        icon = {
          Icon(
            imageVector = item.icon,
            contentDescription = item.label,
          )
        },
        label = {
          Text(
            text = item.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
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
fun DualControlNavRail(
  copy: AppCopy,
  currentTab: NavTab,
  onSelectTab: (NavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val items =
    listOf(
      NavItemSpec(NavTab.HOME, copy.navHome, Icons.Rounded.Home, "rail_home"),
      NavItemSpec(NavTab.APPS, copy.navApps, Icons.Rounded.Apps, "rail_apps"),
      NavItemSpec(NavTab.REMOTE, copy.navRemote, Icons.Rounded.SettingsRemote, "rail_remote"),
      NavItemSpec(NavTab.SETTINGS, copy.navSettings, Icons.Rounded.Settings, "rail_settings"),
    )

  NavigationRail(
    containerColor = SlateSurface,
    modifier = modifier.padding(vertical = 8.dp),
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    items.forEach { item ->
      val selected = currentTab == item.tab
      NavigationRailItem(
        selected = selected,
        onClick = { onSelectTab(item.tab) },
        modifier = Modifier.padding(vertical = 6.dp).testTag(item.testTag),
        icon = {
          Icon(
            imageVector = item.icon,
            contentDescription = item.label,
          )
        },
        label = {
          Text(
            text = item.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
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
