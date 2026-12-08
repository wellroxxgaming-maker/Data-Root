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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.model.BridgeUiState
import com.example.model.ClipTransferItem
import com.example.model.TransferDirection
import com.example.ui.components.AdaptiveActionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateSurface

@Composable
fun HistoryScreen(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onCopyText: (String) -> Unit,
  onResendText: (String) -> Unit,
  isHttpUrl: (String) -> Boolean,
  onOpenUrl: (String) -> Unit,
  onDeleteItem: (String) -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = if (isTvUi) 24.dp else 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = copy.historyTitle,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      if (state.historyItems.isNotEmpty()) {
        AdaptiveActionCard(
          onClick = onClearAll,
          isTvUi = isTvUi,
          accentColor = CrimsonAlert,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.testTag("clear_history_button"),
        ) {
          Text(
            text = copy.clearHistoryButton,
            style = MaterialTheme.typography.labelLarge,
            color = CrimsonAlert,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }
    }

    if (state.historyItems.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = copy.historyEmpty,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = copy.historyEmpty,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else if (isTvUi) {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(state.historyItems, key = { it.id }) { item ->
          HistoryClipCard(
            item = item,
            copy = copy,
            isTvUi = true,
            canResend = state.connectedPeer != null,
            onCopy = { onCopyText(item.text) },
            onResend = { onResendText(item.text) },
            showOpenLink = isHttpUrl(item.text),
            onOpenUrl = { onOpenUrl(item.text) },
            onDelete = { onDeleteItem(item.id) },
          )
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(state.historyItems, key = { it.id }) { item ->
          HistoryClipCard(
            item = item,
            copy = copy,
            isTvUi = false,
            canResend = state.connectedPeer != null,
            onCopy = { onCopyText(item.text) },
            onResend = { onResendText(item.text) },
            showOpenLink = isHttpUrl(item.text),
            onOpenUrl = { onOpenUrl(item.text) },
            onDelete = { onDeleteItem(item.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun HistoryClipCard(
  item: ClipTransferItem,
  copy: AppCopy,
  isTvUi: Boolean,
  canResend: Boolean,
  onCopy: () -> Unit,
  onResend: () -> Unit,
  showOpenLink: Boolean,
  onOpenUrl: () -> Unit,
  onDelete: () -> Unit,
) {
  val isReceived = item.direction == TransferDirection.RECEIVED
  val tagColor = if (isReceived) EmeraldMint else ElectricCyan

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = Modifier.fillMaxWidth().testTag("history_item_${item.id}"),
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
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = tagColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = if (isReceived) copy.receivedTag else copy.sentTag,
            style = MaterialTheme.typography.labelSmall,
            color = tagColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = item.senderName,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianDeep,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = item.text,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(12.dp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AdaptiveActionCard(
          onClick = onCopy,
          isTvUi = isTvUi,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.weight(1f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = copy.copyNowButton,
              tint = ElectricCyan,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = copy.copyNowButton,
              style = MaterialTheme.typography.labelLarge,
              color = ElectricCyan,
              maxLines = 1,
            )
          }
        }

        if (canResend) {
          AdaptiveActionCard(
            onClick = onResend,
            isTvUi = isTvUi,
            modifier = Modifier.weight(1f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = copy.resendButton,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = copy.resendButton,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }

        if (showOpenLink) {
          AdaptiveActionCard(
            onClick = onOpenUrl,
            isTvUi = isTvUi,
            accentColor = AmberGold,
          ) {
            Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = copy.openLinkButton,
                tint = AmberGold,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        AdaptiveActionCard(
          onClick = onDelete,
          isTvUi = isTvUi,
          accentColor = CrimsonAlert,
        ) {
          Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = copy.deleteButton,
              tint = CrimsonAlert,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}
