package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.model.BridgeUiState
import com.example.ui.components.AdaptiveActionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateSurface

@Composable
fun TransferScreen(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onDraftChange: (String) -> Unit,
  onPasteClipboard: () -> Unit,
  onClearDraft: () -> Unit,
  onSendDraft: () -> Unit,
  onCopyText: (String) -> Unit,
  isHttpUrl: (String) -> Boolean,
  onOpenUrl: (String) -> Unit,
  onGoToConnect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = if (isTvUi) 24.dp else 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    if (state.connectedPeer == null) {
      item {
        AdaptiveActionCard(
          onClick = onGoToConnect,
          isTvUi = isTvUi,
          accentColor = AmberGold,
          containerColor = SlateSurface,
          modifier = Modifier.fillMaxWidth().testTag("connect_prompt_banner"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Link,
              contentDescription = copy.routeConnect,
              tint = AmberGold,
            )
            Text(
              text = copy.connectFirstHint,
              style = MaterialTheme.typography.bodyMedium,
              color = AmberGold,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    if (isTvUi) {
      // On TV UI: Show Received Copy prominently on the left, Composer on the right
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(18.dp),
          verticalAlignment = Alignment.Top,
        ) {
          LatestReceivedCard(
            state = state,
            copy = copy,
            isTvUi = true,
            onCopyText = onCopyText,
            isHttpUrl = isHttpUrl,
            onOpenUrl = onOpenUrl,
            modifier = Modifier.weight(1f),
          )
          CopySendComposerCard(
            state = state,
            copy = copy,
            isTvUi = true,
            onDraftChange = onDraftChange,
            onPasteClipboard = onPasteClipboard,
            onClearDraft = onClearDraft,
            onSendDraft = onSendDraft,
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      // On Mobile UI: Show Copy & Send composer on top, Received Copy below
      item {
        CopySendComposerCard(
          state = state,
          copy = copy,
          isTvUi = false,
          onDraftChange = onDraftChange,
          onPasteClipboard = onPasteClipboard,
          onClearDraft = onClearDraft,
          onSendDraft = onSendDraft,
          modifier = Modifier.fillMaxWidth(),
        )
      }
      item {
        LatestReceivedCard(
          state = state,
          copy = copy,
          isTvUi = false,
          onCopyText = onCopyText,
          isHttpUrl = isHttpUrl,
          onOpenUrl = onOpenUrl,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun CopySendComposerCard(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onDraftChange: (String) -> Unit,
  onPasteClipboard: () -> Unit,
  onClearDraft: () -> Unit,
  onSendDraft: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier.testTag("copy_send_card"),
  ) {
    Column(
      modifier = Modifier.padding(if (isTvUi) 20.dp else 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = copy.sendCardTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        state.connectedPeer?.let { peer ->
          Text(
            text = peer.name,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldMint,
          )
        }
      }

      OutlinedTextField(
        value = state.draftText,
        onValueChange = onDraftChange,
        placeholder = { Text(copy.sendPlaceholder) },
        minLines = if (isTvUi) 4 else 5,
        maxLines = 8,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = BorderSubtle,
            focusedContainerColor = ObsidianDeep,
            unfocusedContainerColor = ObsidianDeep,
          ),
        modifier = Modifier.fillMaxWidth().testTag("draft_text_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AdaptiveActionCard(
          onClick = onPasteClipboard,
          isTvUi = isTvUi,
          modifier = Modifier.weight(1f).testTag("paste_clipboard_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentPaste,
              contentDescription = copy.pasteClipboardButton,
              tint = ElectricCyan,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = copy.pasteClipboardButton,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        AdaptiveActionCard(
          onClick = onClearDraft,
          isTvUi = isTvUi,
          enabled = state.draftText.isNotEmpty(),
          modifier = Modifier.testTag("clear_draft_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Clear,
              contentDescription = copy.clearButton,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = copy.clearButton,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      AdaptiveActionCard(
        onClick = onSendDraft,
        isTvUi = isTvUi,
        enabled = !state.isSending && state.draftText.isNotBlank(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth().testTag("send_clip_button"),
      ) {
        Row(
          modifier = Modifier.padding(vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          if (state.isSending) {
            CircularProgressIndicator(
              color = ElectricCyan,
              strokeWidth = 2.dp,
              modifier = Modifier.size(18.dp),
            )
          } else {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = copy.sendToDeviceButton,
              tint = ElectricCyan,
              modifier = Modifier.size(20.dp),
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (state.isSending) copy.sendingLabel else copy.sendToDeviceButton,
            style = MaterialTheme.typography.titleMedium,
            color = ElectricCyan,
          )
        }
      }
    }
  }
}

@Composable
private fun LatestReceivedCard(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onCopyText: (String) -> Unit,
  isHttpUrl: (String) -> Boolean,
  onOpenUrl: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latest = state.latestReceivedItem
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border =
      BorderStroke(
        1.dp,
        if (latest != null) ElectricCyan.copy(alpha = 0.45f) else BorderSubtle,
      ),
    modifier = modifier.testTag("latest_received_card"),
  ) {
    Column(
      modifier = Modifier.padding(if (isTvUi) 20.dp else 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = copy.latestReceivedTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (latest != null) {
          Text(
            text = latest.senderName,
            style = MaterialTheme.typography.labelSmall,
            color = AmberGold,
          )
        }
      }

      if (latest == null) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ObsidianDeep,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = copy.waitingForClip,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
          )
        }
      } else {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ObsidianDeep,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = latest.text,
            style = if (isTvUi) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdaptiveActionCard(
            onClick = { onCopyText(latest.text) },
            isTvUi = isTvUi,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f).testTag("copy_latest_button"),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = copy.copyNowButton,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = copy.copyNowButton,
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
              )
            }
          }

          if (isHttpUrl(latest.text)) {
            AdaptiveActionCard(
              onClick = { onOpenUrl(latest.text) },
              isTvUi = isTvUi,
              accentColor = AmberGold,
              modifier = Modifier.weight(1f).testTag("open_latest_link_button"),
            ) {
              Row(
                modifier = Modifier.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                  contentDescription = copy.openLinkButton,
                  tint = AmberGold,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = copy.openLinkButton,
                  style = MaterialTheme.typography.labelLarge,
                  color = AmberGold,
                )
              }
            }
          }
        }
      }
    }
  }
}
