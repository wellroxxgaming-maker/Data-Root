package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppCopy
import com.example.i18n.formFactorLabel
import com.example.model.BridgeUiState
import com.example.model.ConnectionStatus
import com.example.model.DeviceFormFactor
import com.example.model.PeerDevice
import com.example.ui.components.AdaptiveActionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateSurface

@Composable
fun ConnectScreen(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onCopyLocalIp: (String) -> Unit,
  onRefreshIp: () -> Unit,
  onScanPeers: () -> Unit,
  onConnectPeer: (PeerDevice) -> Unit,
  onHostChange: (String) -> Unit,
  onPortChange: (String) -> Unit,
  onConnectManual: () -> Unit,
  onDisconnect: () -> Unit,
  onGoToTransfer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = if (isTvUi) 24.dp else 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    if (isTvUi) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(18.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ThisDeviceAddressCard(
              state = state,
              copy = copy,
              isTvUi = true,
              onCopyLocalIp = onCopyLocalIp,
              onRefreshIp = onRefreshIp,
            )
            ConnectionStatusCard(
              state = state,
              copy = copy,
              isTvUi = true,
              onDisconnect = onDisconnect,
              onGoToTransfer = onGoToTransfer,
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            DiscoveredPeersCard(
              state = state,
              copy = copy,
              isTvUi = true,
              onScanPeers = onScanPeers,
              onConnectPeer = onConnectPeer,
            )
            ManualConnectCard(
              state = state,
              copy = copy,
              isTvUi = true,
              onHostChange = onHostChange,
              onPortChange = onPortChange,
              onConnectManual = onConnectManual,
            )
          }
        }
      }
    } else {
      item {
        ThisDeviceAddressCard(
          state = state,
          copy = copy,
          isTvUi = false,
          onCopyLocalIp = onCopyLocalIp,
          onRefreshIp = onRefreshIp,
        )
      }
      if (state.connectedPeer != null) {
        item {
          ConnectionStatusCard(
            state = state,
            copy = copy,
            isTvUi = false,
            onDisconnect = onDisconnect,
            onGoToTransfer = onGoToTransfer,
          )
        }
      }
      item {
        DiscoveredPeersCard(
          state = state,
          copy = copy,
          isTvUi = false,
          onScanPeers = onScanPeers,
          onConnectPeer = onConnectPeer,
        )
      }
      item {
        ManualConnectCard(
          state = state,
          copy = copy,
          isTvUi = false,
          onHostChange = onHostChange,
          onPortChange = onPortChange,
          onConnectManual = onConnectManual,
        )
      }
    }
    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun ThisDeviceAddressCard(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onCopyLocalIp: (String) -> Unit,
  onRefreshIp: () -> Unit,
) {
  val statusColor = if (state.isReceiverRunning) EmeraldMint else CrimsonAlert
  val fullAddress =
    if (state.localIpAddress.isNotBlank()) {
      "${state.localIpAddress}:${state.receiverPort}"
    } else {
      copy.noWifiIp
    }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = Modifier.fillMaxWidth().testTag("this_device_card"),
  ) {
    Column(
      modifier = Modifier.padding(if (isTvUi) 22.dp else 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = copy.thisDeviceCardTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = statusColor.copy(alpha = 0.14f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(statusColor))
            Text(
              text = if (state.isReceiverRunning) copy.receiverActive else copy.receiverStopped,
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
            )
          }
        }
      }

      Text(
        text = "${state.deviceName} • ${copy.formFactorLabel(state.detectedFormFactor)}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianDeep,
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = copy.ipAddressLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = fullAddress,
            style =
              if (isTvUi) {
                MaterialTheme.typography.displaySmall
              } else {
                MaterialTheme.typography.headlineMedium
              },
            color = ElectricCyan,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AdaptiveActionCard(
          onClick = { if (state.localIpAddress.isNotBlank()) onCopyLocalIp(state.localIpAddress) },
          isTvUi = isTvUi,
          enabled = state.localIpAddress.isNotBlank(),
          modifier = Modifier.weight(1f).testTag("copy_local_ip_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = copy.copyIpButton,
              tint = ElectricCyan,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = copy.copyIpButton,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        AdaptiveActionCard(
          onClick = onRefreshIp,
          isTvUi = isTvUi,
          modifier = Modifier.testTag("refresh_ip_button"),
        ) {
          Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = copy.scanWifiButton,
              tint = ElectricCyan,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ConnectionStatusCard(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onDisconnect: () -> Unit,
  onGoToTransfer: () -> Unit,
) {
  val peer = state.connectedPeer
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border =
      BorderStroke(
        1.dp,
        if (peer != null) EmeraldMint.copy(alpha = 0.5f) else BorderSubtle,
      ),
    modifier = Modifier.fillMaxWidth().testTag("connection_status_card"),
  ) {
    Column(
      modifier = Modifier.padding(if (isTvUi) 20.dp else 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (peer != null) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (peer.formFactor == DeviceFormFactor.TV) Icons.Rounded.Tv else Icons.Rounded.PhoneAndroid,
            contentDescription = peer.name,
            tint = EmeraldMint,
            modifier = Modifier.size(28.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${copy.connectedToPrefix} ${peer.name}",
              style = MaterialTheme.typography.titleMedium,
              color = EmeraldMint,
            )
            Text(
              text = "${peer.host}:${peer.port}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdaptiveActionCard(
            onClick = onGoToTransfer,
            isTvUi = isTvUi,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f).testTag("go_to_transfer_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Text(
                text = copy.routeTransfer,
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = copy.routeTransfer,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          AdaptiveActionCard(
            onClick = onDisconnect,
            isTvUi = isTvUi,
            accentColor = CrimsonAlert,
            modifier = Modifier.testTag("disconnect_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LinkOff,
                contentDescription = copy.disconnectButton,
                tint = CrimsonAlert,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = copy.disconnectButton,
                style = MaterialTheme.typography.labelLarge,
                color = CrimsonAlert,
              )
            }
          }
        }
      } else {
        Text(
          text = copy.notConnectedLabel,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = copy.autoUiNote,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun DiscoveredPeersCard(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onScanPeers: () -> Unit,
  onConnectPeer: (PeerDevice) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = Modifier.fillMaxWidth().testTag("discovered_peers_card"),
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
          text = copy.discoverSectionTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        AdaptiveActionCard(
          onClick = onScanPeers,
          isTvUi = isTvUi,
          enabled = !state.isScanningPeers,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.testTag("scan_wifi_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (state.isScanningPeers) {
              CircularProgressIndicator(
                color = ElectricCyan,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp),
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.Radar,
                contentDescription = copy.scanWifiButton,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
            }
            Text(
              text = if (state.isScanningPeers) copy.scanningLabel else copy.scanWifiButton,
              style = MaterialTheme.typography.labelLarge,
              color = ElectricCyan,
            )
          }
        }
      }

      if (state.discoveredPeers.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianDeep,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = copy.noDevicesFound,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          state.discoveredPeers.forEach { peer ->
            val isConnected = state.connectedPeer?.host == peer.host
            AdaptiveActionCard(
              onClick = { onConnectPeer(peer) },
              isTvUi = isTvUi,
              selected = isConnected,
              accentColor = if (isConnected) EmeraldMint else ElectricCyan,
              modifier = Modifier.fillMaxWidth().testTag("peer_${peer.host}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector =
                      if (peer.formFactor == DeviceFormFactor.TV) Icons.Rounded.Tv else Icons.Rounded.PhoneAndroid,
                    contentDescription = peer.name,
                    tint = if (peer.formFactor == DeviceFormFactor.TV) AmberGold else ElectricCyan,
                  )
                  Column {
                    Text(
                      text = peer.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${peer.host}:${peer.port}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Text(
                  text = copy.tapToConnect,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (isConnected) EmeraldMint else ElectricCyan,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ManualConnectCard(
  state: BridgeUiState,
  copy: AppCopy,
  isTvUi: Boolean,
  onHostChange: (String) -> Unit,
  onPortChange: (String) -> Unit,
  onConnectManual: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = Modifier.fillMaxWidth().testTag("manual_connect_card"),
  ) {
    Column(
      modifier = Modifier.padding(if (isTvUi) 20.dp else 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = copy.manualConnectTitle,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = state.targetHostInput,
          onValueChange = onHostChange,
          label = { Text(copy.ipInputLabel) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ElectricCyan,
              unfocusedBorderColor = BorderSubtle,
              focusedContainerColor = ObsidianDeep,
              unfocusedContainerColor = ObsidianDeep,
            ),
          modifier = Modifier.weight(2.2f).testTag("target_ip_input"),
        )
        OutlinedTextField(
          value = state.targetPortInput,
          onValueChange = onPortChange,
          label = { Text(copy.portInputLabel) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ElectricCyan,
              unfocusedBorderColor = BorderSubtle,
              focusedContainerColor = ObsidianDeep,
              unfocusedContainerColor = ObsidianDeep,
            ),
          modifier = Modifier.weight(1f).testTag("target_port_input"),
        )
      }

      val isConnecting = state.connectionStatus == ConnectionStatus.CONNECTING
      AdaptiveActionCard(
        onClick = onConnectManual,
        isTvUi = isTvUi,
        enabled = !isConnecting,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth().testTag("connect_manual_button"),
      ) {
        Row(
          modifier = Modifier.padding(vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          if (isConnecting) {
            CircularProgressIndicator(
              color = ElectricCyan,
              strokeWidth = 2.dp,
              modifier = Modifier.size(18.dp),
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.Link,
              contentDescription = copy.connectButton,
              tint = ElectricCyan,
              modifier = Modifier.size(20.dp),
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = copy.connectButton,
            style = MaterialTheme.typography.titleMedium,
            color = ElectricCyan,
          )
        }
      }
    }
  }
}
