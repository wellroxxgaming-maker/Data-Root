package com.example.network

import android.util.Base64
import com.example.model.DeviceFormFactor
import com.example.model.PeerDevice
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

data class IncomingClipPayload(
  val senderName: String,
  val text: String,
  val remoteHost: String,
)

class LanClipboardBridge {

  companion object {
    const val DEFAULT_TCP_PORT = 8765
    const val DISCOVERY_UDP_PORT = 8766
    private const val DISCOVER_REQUEST = "BOXCONTROL_DISCOVER_V1"
    private const val DISCOVER_RESPONSE_PREFIX = "BOXCONTROL_HERE_V1|"
    private const val CONNECT_TIMEOUT_MS = 2800
  }

  @Volatile private var tcpServerSocket: ServerSocket? = null
  @Volatile private var udpDiscoverySocket: DatagramSocket? = null

  fun getLocalIpv4Address(): String {
    return runCatching {
      val interfaces = NetworkInterface.getNetworkInterfaces() ?: return ""
      val candidates = mutableListOf<Pair<String, String>>()
      while (interfaces.hasMoreElements()) {
        val nif = interfaces.nextElement()
        if (!nif.isUp || nif.isLoopback || nif.isVirtual) continue
        val addrs = nif.inetAddresses
        while (addrs.hasMoreElements()) {
          val addr = addrs.nextElement()
          if (addr is Inet4Address && !addr.isLoopbackAddress) {
            val ip = addr.hostAddress ?: continue
            candidates.add(nif.name.lowercase() to ip)
          }
        }
      }
      // Prefer wlan / eth interfaces first
      candidates.firstOrNull { (name, _) ->
        name.startsWith("wlan") || name.startsWith("eth") || name.startsWith("en")
      }?.second ?: candidates.firstOrNull()?.second.orEmpty()
    }.getOrDefault("")
  }

  suspend fun runTcpReceiver(
    port: Int,
    thisDeviceName: String,
    thisFormFactor: DeviceFormFactor,
    onServerStateChanged: (Boolean) -> Unit,
    onClipReceived: (IncomingClipPayload) -> Unit,
  ) = withContext(Dispatchers.IO) {
    stopTcpReceiver()
    try {
      val server = ServerSocket().apply {
        reuseAddress = true
        bind(InetSocketAddress(port))
      }
      tcpServerSocket = server
      onServerStateChanged(true)

      while (isActive && !server.isClosed) {
        val client =
          try {
            server.accept()
          } catch (_: Exception) {
            break
          }
        handleIncomingClient(
          client = client,
          thisDeviceName = thisDeviceName,
          thisFormFactor = thisFormFactor,
          onClipReceived = onClipReceived,
        )
      }
    } catch (ce: CancellationException) {
      throw ce
    } catch (_: Exception) {
      // Socket closed or port unavailable
    } finally {
      stopTcpReceiver()
      onServerStateChanged(false)
    }
  }

  suspend fun runDiscoveryResponder(
    thisDeviceName: String,
    thisFormFactor: DeviceFormFactor,
    tcpPort: Int,
  ) = withContext(Dispatchers.IO) {
    stopDiscoveryResponder()
    try {
      val socket = DatagramSocket(null).apply {
        reuseAddress = true
        broadcast = true
        bind(InetSocketAddress(DISCOVERY_UDP_PORT))
      }
      udpDiscoverySocket = socket
      val buf = ByteArray(512)
      val safeName = sanitizeField(thisDeviceName)
      val responseBytes =
        "$DISCOVER_RESPONSE_PREFIX$safeName|${thisFormFactor.name}|$tcpPort"
          .toByteArray(StandardCharsets.UTF_8)

      while (isActive && !socket.isClosed) {
        val packet = DatagramPacket(buf, buf.size)
        try {
          socket.receive(packet)
        } catch (_: Exception) {
          break
        }
        val msg = String(packet.data, 0, packet.length, StandardCharsets.UTF_8).trim()
        if (msg == DISCOVER_REQUEST) {
          val reply = DatagramPacket(responseBytes, responseBytes.size, packet.address, packet.port)
          runCatching { socket.send(reply) }
        }
      }
    } catch (ce: CancellationException) {
      throw ce
    } catch (_: Exception) {
      // Ignore if UDP discovery port is already bound
    } finally {
      stopDiscoveryResponder()
    }
  }

  suspend fun discoverPeers(timeoutMs: Int = 1800): List<PeerDevice> =
    withContext(Dispatchers.IO) {
      val localIp = getLocalIpv4Address()
      val found = LinkedHashMap<String, PeerDevice>()

      runCatching {
        DatagramSocket().use { socket ->
          socket.broadcast = true
          socket.soTimeout = 350

          val reqBytes = DISCOVER_REQUEST.toByteArray(StandardCharsets.UTF_8)
          val broadcastTargets = collectBroadcastAddresses()
          for (addr in broadcastTargets) {
            runCatching {
              socket.send(DatagramPacket(reqBytes, reqBytes.size, addr, DISCOVERY_UDP_PORT))
            }
          }

          val deadline = System.currentTimeMillis() + timeoutMs
          val recvBuf = ByteArray(512)
          while (System.currentTimeMillis() < deadline) {
            val packet = DatagramPacket(recvBuf, recvBuf.size)
            try {
              socket.receive(packet)
              val host = packet.address.hostAddress ?: continue
              if (host == localIp) continue
              val payload = String(packet.data, 0, packet.length, StandardCharsets.UTF_8).trim()
              parseDiscoveryResponse(payload, host)?.let { peer ->
                found["${peer.host}:${peer.port}"] = peer
              }
            } catch (_: SocketTimeoutException) {
              // Keep listening until overall timeout
            }
          }
        }
      }

      found.values.toList()
    }

  suspend fun pingPeer(
    host: String,
    port: Int,
    thisDeviceName: String,
    thisFormFactor: DeviceFormFactor,
  ): Result<PeerDevice> = withContext(Dispatchers.IO) {
    runCatching {
      Socket().use { socket ->
        socket.connect(InetSocketAddress(host.trim(), port), CONNECT_TIMEOUT_MS)
        socket.soTimeout = CONNECT_TIMEOUT_MS
        val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))
        val reader = BufferedReader(InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))

        writer.write("PING|${sanitizeField(thisDeviceName)}|${thisFormFactor.name}\n")
        writer.flush()

        val line = reader.readLine() ?: error("No response from peer")
        val parts = line.split("|")
        if (parts.firstOrNull() != "PONG") error("Unexpected handshake response")
        val remoteName = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: host
        val remoteForm =
          parts.getOrNull(2)?.let { runCatching { DeviceFormFactor.valueOf(it) }.getOrNull() }
            ?: DeviceFormFactor.TV

        PeerDevice(
          name = remoteName,
          host = host.trim(),
          port = port,
          formFactor = remoteForm,
        )
      }
    }
  }

  suspend fun sendClip(
    host: String,
    port: Int,
    senderName: String,
    text: String,
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val encoded =
        Base64.encodeToString(text.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)
      Socket().use { socket ->
        socket.connect(InetSocketAddress(host.trim(), port), CONNECT_TIMEOUT_MS)
        socket.soTimeout = CONNECT_TIMEOUT_MS
        val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))
        val reader = BufferedReader(InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))

        writer.write("CLIP|${sanitizeField(senderName)}|$encoded\n")
        writer.flush()

        val response = reader.readLine()
        if (response != "OK") error("Peer rejected clip")
      }
    }
  }

  fun stopAll() {
    stopTcpReceiver()
    stopDiscoveryResponder()
  }

  fun stopTcpReceiver() {
    runCatching { tcpServerSocket?.close() }
    tcpServerSocket = null
  }

  private fun stopDiscoveryResponder() {
    runCatching { udpDiscoverySocket?.close() }
    udpDiscoverySocket = null
  }

  private fun handleIncomingClient(
    client: Socket,
    thisDeviceName: String,
    thisFormFactor: DeviceFormFactor,
    onClipReceived: (IncomingClipPayload) -> Unit,
  ) {
    runCatching {
      client.use { socket ->
        socket.soTimeout = 4000
        val reader = BufferedReader(InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
        val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))
        val line = reader.readLine() ?: return
        val parts = line.split("|", limit = 3)
        when (parts.firstOrNull()) {
          "PING" -> {
            writer.write("PONG|${sanitizeField(thisDeviceName)}|${thisFormFactor.name}\n")
            writer.flush()
          }
          "CLIP" -> {
            val sender = parts.getOrNull(1)?.ifBlank { "Paired Device" } ?: "Paired Device"
            val encoded = parts.getOrNull(2).orEmpty()
            val decodedBytes = Base64.decode(encoded, Base64.DEFAULT)
            val decodedText = String(decodedBytes, StandardCharsets.UTF_8)
            writer.write("OK\n")
            writer.flush()
            if (decodedText.isNotBlank()) {
              onClipReceived(
                IncomingClipPayload(
                  senderName = sender,
                  text = decodedText,
                  remoteHost = socket.inetAddress.hostAddress.orEmpty(),
                )
              )
            }
          }
        }
      }
    }
  }

  private fun collectBroadcastAddresses(): List<InetAddress> {
    val result = LinkedHashSet<InetAddress>()
    runCatching { result.add(InetAddress.getByName("255.255.255.255")) }
    runCatching {
      val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching
      while (interfaces.hasMoreElements()) {
        val nif = interfaces.nextElement()
        if (!nif.isUp || nif.isLoopback) continue
        for (ifaceAddr in nif.interfaceAddresses) {
          ifaceAddr.broadcast?.let { result.add(it) }
        }
      }
    }
    return result.toList()
  }

  private fun sanitizeField(value: String): String =
    value.replace("|", " ").replace("\n", " ").replace("\r", " ").trim().ifBlank { "Device" }

  internal fun parseDiscoveryResponse(payload: String, host: String): PeerDevice? {
    if (!payload.startsWith(DISCOVER_RESPONSE_PREFIX)) return null
    val body = payload.removePrefix(DISCOVER_RESPONSE_PREFIX)
    val parts = body.split("|")
    if (parts.size < 3) return null
    val name = parts[0].ifBlank { host }
    val formFactor = runCatching { DeviceFormFactor.valueOf(parts[1]) }.getOrDefault(DeviceFormFactor.TV)
    val port = parts[2].toIntOrNull() ?: DEFAULT_TCP_PORT
    return PeerDevice(name = name, host = host, port = port, formFactor = formFactor)
  }
}
