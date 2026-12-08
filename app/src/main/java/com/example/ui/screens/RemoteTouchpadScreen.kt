package com.example.ui.screens

import android.view.KeyEvent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.model.BoxControlUiState
import com.example.model.InputMode
import com.example.ui.components.DualFocusSurface
import com.example.ui.components.targetMinHeight
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateSurface
import kotlin.math.abs

@Composable
fun RemoteTouchpadScreen(
  state: BoxControlUiState,
  copy: AppCopy,
  onTouchpadMove: (Float, Float) -> Unit,
  onTouchpadTap: () -> Unit,
  onTouchpadSwipe: (String, Int) -> Unit,
  onVirtualKey: (String, Int, String) -> Unit,
  onAppendDigit: (String) -> Unit,
  onClearChannel: () -> Unit,
  onTuneChannel: () -> Unit,
  onRemoteFocus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val minTarget = targetMinHeight(state.targetDensity)

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 720.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      if (isWide) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              TouchpadSurfaceCard(
                state = state,
                copy = copy,
                minTarget = minTarget,
                onTouchpadMove = onTouchpadMove,
                onTouchpadTap = onTouchpadTap,
                onTouchpadSwipe = onTouchpadSwipe,
                onVirtualKey = onVirtualKey,
                onRemoteFocus = onRemoteFocus,
              )
              LiveKeyMonitorCard(state = state, copy = copy)
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              RemoteDPadCard(
                state = state,
                copy = copy,
                minTarget = minTarget,
                onVirtualKey = onVirtualKey,
                onRemoteFocus = onRemoteFocus,
              )
              NumpadCard(
                state = state,
                copy = copy,
                minTarget = minTarget,
                onAppendDigit = onAppendDigit,
                onClearChannel = onClearChannel,
                onTuneChannel = onTuneChannel,
                onRemoteFocus = onRemoteFocus,
              )
            }
          }
        }
      } else {
        item {
          TouchpadSurfaceCard(
            state = state,
            copy = copy,
            minTarget = minTarget,
            onTouchpadMove = onTouchpadMove,
            onTouchpadTap = onTouchpadTap,
            onTouchpadSwipe = onTouchpadSwipe,
            onVirtualKey = onVirtualKey,
            onRemoteFocus = onRemoteFocus,
          )
        }
        item {
          RemoteDPadCard(
            state = state,
            copy = copy,
            minTarget = minTarget,
            onVirtualKey = onVirtualKey,
            onRemoteFocus = onRemoteFocus,
          )
        }
        item {
          NumpadCard(
            state = state,
            copy = copy,
            minTarget = minTarget,
            onAppendDigit = onAppendDigit,
            onClearChannel = onClearChannel,
            onTuneChannel = onTuneChannel,
            onRemoteFocus = onRemoteFocus,
          )
        }
        item { LiveKeyMonitorCard(state = state, copy = copy) }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun TouchpadSurfaceCard(
  state: BoxControlUiState,
  copy: AppCopy,
  minTarget: androidx.compose.ui.unit.Dp,
  onTouchpadMove: (Float, Float) -> Unit,
  onTouchpadTap: () -> Unit,
  onTouchpadSwipe: (String, Int) -> Unit,
  onVirtualKey: (String, Int, String) -> Unit,
  onRemoteFocus: () -> Unit,
) {
  var dragAccumX by remember { mutableFloatStateOf(0f) }
  var dragAccumY by remember { mutableFloatStateOf(0f) }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
            imageVector = Icons.Rounded.TouchApp,
            contentDescription = copy.touchpadTitle,
            tint = ElectricCyan,
          )
          Text(
            text = copy.touchpadTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        if (state.touchpadState.lastGestureLabel.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = ElectricCyan.copy(alpha = 0.14f),
          ) {
            Text(
              text = state.touchpadState.lastGestureLabel,
              style = MaterialTheme.typography.labelSmall,
              color = ElectricCyan,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      Text(
        text = copy.touchpadHint,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianDeep,
        border = BorderStroke(1.5.dp, BorderSubtle),
        modifier =
          Modifier.fillMaxWidth()
            .height(210.dp)
            .testTag("precision_touchpad")
            .pointerInput(Unit) {
              detectTapGestures(onTap = { onTouchpadTap() })
            }
            .pointerInput(copy) {
              detectDragGestures(
                onDragStart = {
                  dragAccumX = 0f
                  dragAccumY = 0f
                },
                onDrag = { change, dragAmount ->
                  change.consume()
                  dragAccumX += dragAmount.x
                  dragAccumY += dragAmount.y
                  val normDx = dragAmount.x / size.width.coerceAtLeast(1)
                  val normDy = dragAmount.y / size.height.coerceAtLeast(1)
                  onTouchpadMove(normDx, normDy)
                },
                onDragEnd = {
                  val threshold = 64f
                  if (abs(dragAccumX) > abs(dragAccumY) && abs(dragAccumX) > threshold) {
                    if (dragAccumX > 0) {
                      onTouchpadSwipe(copy.swipeRight, KeyEvent.KEYCODE_DPAD_RIGHT)
                    } else {
                      onTouchpadSwipe(copy.swipeLeft, KeyEvent.KEYCODE_DPAD_LEFT)
                    }
                  } else if (abs(dragAccumY) > threshold) {
                    if (dragAccumY > 0) {
                      onTouchpadSwipe(copy.swipeDown, KeyEvent.KEYCODE_DPAD_DOWN)
                    } else {
                      onTouchpadSwipe(copy.swipeUp, KeyEvent.KEYCODE_DPAD_UP)
                    }
                  }
                },
              )
            },
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val step = 36.dp.toPx()
          val gridColor = Color(0xFF1A253A)
          var x = step
          while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
          }
          var y = step
          while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
          }

          val cx = state.touchpadState.normalizedX * size.width
          val cy = state.touchpadState.normalizedY * size.height
          val center = Offset(cx, cy)

          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(ElectricCyan.copy(alpha = 0.35f), Color.Transparent),
                center = center,
                radius = 48.dp.toPx(),
              ),
            radius = 48.dp.toPx(),
            center = center,
          )
          drawCircle(color = ElectricCyan, radius = 9.dp.toPx(), center = center)
          drawCircle(
            color = Color.White,
            radius = 3.5.dp.toPx(),
            center = center,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val navActions =
          listOf(
            Triple("BACK", KeyEvent.KEYCODE_BACK, copy.backButton to Icons.AutoMirrored.Rounded.ArrowBack),
            Triple("HOME", KeyEvent.KEYCODE_HOME, copy.homeButton to Icons.Rounded.Home),
            Triple("MENU", KeyEvent.KEYCODE_MENU, copy.menuButton to Icons.Rounded.Menu),
          )
        navActions.forEach { (tag, code, pair) ->
          val (label, icon) = pair
          DualFocusSurface(
            onClick = { onVirtualKey(tag, code, label) },
            focusRingStyle = state.focusRingStyle,
            hapticEnabled = state.hapticEnabled,
            onRemoteFocus = onRemoteFocus,
            selected = state.activeVirtualKey == tag,
            minHeight = minTarget,
            modifier = Modifier.weight(1f).testTag("touchbar_${tag.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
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
}

@Composable
private fun RemoteDPadCard(
  state: BoxControlUiState,
  copy: AppCopy,
  minTarget: androidx.compose.ui.unit.Dp,
  onVirtualKey: (String, Int, String) -> Unit,
  onRemoteFocus: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = copy.remotePadTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "D-Pad / OK",
          style = MaterialTheme.typography.labelSmall,
          color = AmberGold,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        // Left Rocker: Volume +/-
        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          RemoteRockerButton(
            label = copy.volUp,
            tag = "VOL+",
            active = state.activeVirtualKey == "VOL+",
            state = state,
            minHeight = minTarget,
            onRemoteFocus = onRemoteFocus,
            onClick = { onVirtualKey("VOL+", KeyEvent.KEYCODE_VOLUME_UP, copy.volUp) },
          )
          RemoteRockerButton(
            label = copy.volDown,
            tag = "VOL-",
            active = state.activeVirtualKey == "VOL-",
            state = state,
            minHeight = minTarget,
            onRemoteFocus = onRemoteFocus,
            onClick = { onVirtualKey("VOL-", KeyEvent.KEYCODE_VOLUME_DOWN, copy.volDown) },
          )
        }

        // Center D-Pad Cluster
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DPadArrowButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = "Up",
            tag = "UP",
            active = state.activeVirtualKey == "UP",
            state = state,
            onRemoteFocus = onRemoteFocus,
            onClick = { onVirtualKey("UP", KeyEvent.KEYCODE_DPAD_UP, "D-Pad Up") },
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            DPadArrowButton(
              icon = Icons.Rounded.KeyboardArrowLeft,
              contentDescription = "Left",
              tag = "LEFT",
              active = state.activeVirtualKey == "LEFT",
              state = state,
              onRemoteFocus = onRemoteFocus,
              onClick = { onVirtualKey("LEFT", KeyEvent.KEYCODE_DPAD_LEFT, "D-Pad Left") },
            )
            val okActive = state.activeVirtualKey == "OK"
            DualFocusSurface(
              onClick = { onVirtualKey("OK", KeyEvent.KEYCODE_DPAD_CENTER, copy.okButton) },
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              selected = okActive,
              shape = CircleShape,
              containerColor =
                if (okActive) ElectricCyan else MaterialTheme.colorScheme.primaryContainer,
              minHeight = 64.dp,
              modifier = Modifier.size(64.dp).testTag("dpad_ok"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = copy.okButton,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (okActive) ObsidianDeep else ElectricCyan,
                )
              }
            }
            DPadArrowButton(
              icon = Icons.Rounded.KeyboardArrowRight,
              contentDescription = "Right",
              tag = "RIGHT",
              active = state.activeVirtualKey == "RIGHT",
              state = state,
              onRemoteFocus = onRemoteFocus,
              onClick = { onVirtualKey("RIGHT", KeyEvent.KEYCODE_DPAD_RIGHT, "D-Pad Right") },
            )
          }
          DPadArrowButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Down",
            tag = "DOWN",
            active = state.activeVirtualKey == "DOWN",
            state = state,
            onRemoteFocus = onRemoteFocus,
            onClick = { onVirtualKey("DOWN", KeyEvent.KEYCODE_DPAD_DOWN, "D-Pad Down") },
          )
        }

        // Right Rocker: Channel +/-
        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          RemoteRockerButton(
            label = copy.chUp,
            tag = "CH+",
            active = state.activeVirtualKey == "CH+",
            state = state,
            minHeight = minTarget,
            onRemoteFocus = onRemoteFocus,
            onClick = { onVirtualKey("CH+", KeyEvent.KEYCODE_CHANNEL_UP, copy.chUp) },
          )
          RemoteRockerButton(
            label = copy.chDown,
            tag = "CH-",
            active = state.activeVirtualKey == "CH-",
            state = state,
            minHeight = minTarget,
            onRemoteFocus = onRemoteFocus,
            onClick = { onVirtualKey("CH-", KeyEvent.KEYCODE_CHANNEL_DOWN, copy.chDown) },
          )
        }
      }

      DualFocusSurface(
        onClick = {
          onVirtualKey("PLAY_PAUSE", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, copy.playPause)
        },
        focusRingStyle = state.focusRingStyle,
        hapticEnabled = state.hapticEnabled,
        onRemoteFocus = onRemoteFocus,
        selected = state.activeVirtualKey == "PLAY_PAUSE",
        minHeight = minTarget,
        modifier = Modifier.fillMaxWidth().testTag("remote_play_pause"),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = copy.playPause,
            tint = ElectricCyan,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = copy.playPause,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun DPadArrowButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  tag: String,
  active: Boolean,
  state: BoxControlUiState,
  onRemoteFocus: () -> Unit,
  onClick: () -> Unit,
) {
  val bg by animateColorAsState(
    targetValue = if (active) AmberGold.copy(alpha = 0.28f) else CarbonElevated,
    label = "dpad_bg",
  )
  DualFocusSurface(
    onClick = onClick,
    focusRingStyle = state.focusRingStyle,
    hapticEnabled = state.hapticEnabled,
    onRemoteFocus = onRemoteFocus,
    selected = active,
    selectedBorderColor = AmberGold,
    containerColor = bg,
    shape = RoundedCornerShape(16.dp),
    minHeight = 56.dp,
    modifier = Modifier.size(56.dp).testTag("dpad_${tag.lowercase()}"),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (active) AmberGold else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(30.dp),
      )
    }
  }
}

@Composable
private fun RemoteRockerButton(
  label: String,
  tag: String,
  active: Boolean,
  state: BoxControlUiState,
  minHeight: androidx.compose.ui.unit.Dp,
  onRemoteFocus: () -> Unit,
  onClick: () -> Unit,
) {
  DualFocusSurface(
    onClick = onClick,
    focusRingStyle = state.focusRingStyle,
    hapticEnabled = state.hapticEnabled,
    onRemoteFocus = onRemoteFocus,
    selected = active,
    selectedBorderColor = AmberGold,
    minHeight = minHeight,
    modifier = Modifier.width(72.dp).testTag("rocker_${tag.lowercase()}"),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (active) AmberGold else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun NumpadCard(
  state: BoxControlUiState,
  copy: AppCopy,
  minTarget: androidx.compose.ui.unit.Dp,
  onAppendDigit: (String) -> Unit,
  onClearChannel: () -> Unit,
  onTuneChannel: () -> Unit,
  onRemoteFocus: () -> Unit,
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
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = copy.numpadTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = ObsidianDeep,
          border = BorderStroke(1.dp, BorderSubtle),
        ) {
          Text(
            text = state.numpadChannelInput.ifBlank { "---" },
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = ElectricCyan,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }

      val rows =
        listOf(
          listOf("1", "2", "3"),
          listOf("4", "5", "6"),
          listOf("7", "8", "9"),
        )
      rows.forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          row.forEach { digit ->
            DualFocusSurface(
              onClick = { onAppendDigit(digit) },
              focusRingStyle = state.focusRingStyle,
              hapticEnabled = state.hapticEnabled,
              onRemoteFocus = onRemoteFocus,
              selected = state.activeVirtualKey == "NUM_$digit",
              minHeight = minTarget,
              modifier = Modifier.weight(1f).testTag("numpad_$digit"),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                  text = digit,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DualFocusSurface(
          onClick = onClearChannel,
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          minHeight = minTarget,
          modifier = Modifier.weight(1f).testTag("numpad_clear"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
              text = copy.clearChannel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }

        DualFocusSurface(
          onClick = { onAppendDigit("0") },
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          selected = state.activeVirtualKey == "NUM_0",
          minHeight = minTarget,
          modifier = Modifier.weight(1f).testTag("numpad_0"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
              text = "0",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        DualFocusSurface(
          onClick = onTuneChannel,
          focusRingStyle = state.focusRingStyle,
          hapticEnabled = state.hapticEnabled,
          onRemoteFocus = onRemoteFocus,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          minHeight = minTarget,
          modifier = Modifier.weight(1f).testTag("numpad_tune"),
        ) {
          Row(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = copy.tuneChannel,
              tint = ElectricCyan,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = copy.tuneChannel,
              style = MaterialTheme.typography.labelLarge,
              color = ElectricCyan,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LiveKeyMonitorCard(
  state: BoxControlUiState,
  copy: AppCopy,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    modifier = Modifier.fillMaxWidth().testTag("live_key_monitor"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = copy.liveKeyTesterTitle,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = copy.liveKeyTesterHint,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (state.keyLogs.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianDeep,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = copy.noKeysYet,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          state.keyLogs.take(6).forEach { log ->
            val modeColor = if (log.sourceMode == InputMode.TOUCH) ElectricCyan else AmberGold
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = ObsidianDeep,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Box(
                    modifier = Modifier.size(8.dp).clip(CircleShape).background(modeColor)
                  )
                  Text(
                    text = log.actionSummary,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = "${log.keyName} (${log.keyCode})",
                  style = MaterialTheme.typography.labelSmall,
                  color = modeColor,
                )
              }
            }
          }
        }
      }
    }
  }
}
