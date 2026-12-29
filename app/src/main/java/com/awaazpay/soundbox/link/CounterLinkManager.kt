package com.awaazpay.soundbox.link

import android.content.Context
import android.net.wifi.WifiManager
import com.awaazpay.soundbox.audio.VoiceAnnouncer
import com.awaazpay.soundbox.data.AppSettings
import com.awaazpay.soundbox.data.LinkRole
import com.awaazpay.soundbox.data.PaymentRepository
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.SettingsStore
import com.awaazpay.soundbox.data.TxDirection
import com.awaazpay.soundbox.data.TxSource
import com.awaazpay.soundbox.widget.TodaySummaryWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.URL
import java.util.concurrent.CopyOnWriteArrayList

data class LinkStatus(
    val active: Boolean = false,
    val role: LinkRole = LinkRole.OFF,
    val hostIp: String = "",
    val port: Int = CounterLinkManager.DEFAULT_PORT,
    val message: String = "Counter linking is off.",
    val lastSyncedEvent: String = ""
)

/**
 * Local Wi-Fi Counter Phone relay (no external cloud server required):
 * - OWNER phone runs a tiny HTTP server on port 45454 protected by a 4-digit PIN.
 * - COUNTER phone polls the OWNER phone every 1.5s and speaks any new payment alerts aloud!
 */
class CounterLinkManager(
    private val context: Context,
    private val repository: PaymentRepository,
    private val settingsStore: SettingsStore,
    private val voiceAnnouncer: VoiceAnnouncer
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private var pollJob: Job? = null

    private val recentEvents = CopyOnWriteArrayList<JSONObject>()
    private var eventSeq = 0L
    private var lastReceivedSeq = 0L

    private val _status = MutableStateFlow(LinkStatus())
    val status: StateFlow<LinkStatus> = _status.asStateFlow()

    fun syncWithSettings(settings: AppSettings) {
        when (settings.linkRole) {
            LinkRole.OFF -> stopAll()
            LinkRole.OWNER -> {
                stopPolling()
                startOwnerServer(settings.linkPin)
            }
            LinkRole.COUNTER -> {
                stopServer()
                startCounterPolling(settings.linkHostAddress, settings.linkPin)
            }
        }
    }

    fun getLocalIpAddress(): String {
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        if (!ip.startsWith("127.")) return ip
                    }
                }
            }
        }
        return runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            val ipInt = wm.connectionInfo.ipAddress
            if (ipInt != 0) {
                "${ipInt and 0xff}.${ipInt shr 8 and 0xff}.${ipInt shr 16 and 0xff}.${ipInt shr 24 and 0xff}"
            } else ""
        }.getOrDefault("")
    }

    fun buildPairingPayload(pin: String): String {
        val ip = getLocalIpAddress().ifBlank { "192.168.1.10" }
        return JSONObject().apply {
            put("app", "AwaazPay")
            put("host", ip)
            put("port", DEFAULT_PORT)
            put("pin", pin)
        }.toString()
    }

    fun broadcastIfOwner(tx: PaymentTransaction, settings: AppSettings) {
        if (settings.linkRole != LinkRole.OWNER) return
        val seq = ++eventSeq
        val obj = JSONObject().apply {
            put("seq", seq)
            put("amount", tx.amount)
            put("direction", tx.direction)
            put("walletId", tx.walletId)
            put("walletName", tx.walletName)
            put("partyName", tx.partyName)
            put("timestamp", tx.timestamp)
        }
        recentEvents.add(obj)
        while (recentEvents.size > 40) recentEvents.removeAt(0)
        _status.value = _status.value.copy(
            lastSyncedEvent = "Broadcast Rs. ${tx.amount.toInt()} (${tx.walletName})"
        )
    }

    private fun startOwnerServer(pin: String) {
        if (serverJob?.isActive == true) {
            _status.value = _status.value.copy(
                active = true,
                role = LinkRole.OWNER,
                hostIp = getLocalIpAddress(),
                message = "Hosting on Wi-Fi. Scan QR or enter IP & PIN on counter phone."
            )
            return
        }

        serverJob = scope.launch {
            val ip = getLocalIpAddress()
            runCatching {
                val socket = ServerSocket(DEFAULT_PORT)
                serverSocket = socket
                _status.value = LinkStatus(
                    active = true,
                    role = LinkRole.OWNER,
                    hostIp = ip,
                    port = DEFAULT_PORT,
                    message = if (ip.isNotBlank()) "Ready on $ip:$DEFAULT_PORT" else "Connect to Wi-Fi to share IP."
                )

                while (isActive && !socket.isClosed) {
                    val client = socket.accept()
                    scope.launch {
                        runCatching {
                            client.use { c ->
                                val reader = BufferedReader(InputStreamReader(c.getInputStream()))
                                val requestLine = reader.readLine() ?: return@use
                                val parts = requestLine.split(" ")
                                val path = parts.getOrNull(1).orEmpty()

                                val queryParams = path.substringAfter("?", "")
                                    .split("&")
                                    .mapNotNull {
                                        val idx = it.indexOf('=')
                                        if (idx > 0) it.substring(0, idx) to it.substring(idx + 1) else null
                                    }
                                    .toMap()

                                val reqPin = queryParams["pin"].orEmpty()
                                val currentPin = settingsStore.settings.value.linkPin
                                val sinceSeq = queryParams["since"]?.toLongOrNull() ?: 0L

                                val (code, body) = if (reqPin != currentPin) {
                                    "403 Forbidden" to """{"error":"invalid_pin"}"""
                                } else {
                                    val items = JSONArray()
                                    for (evt in recentEvents) {
                                        if (evt.optLong("seq") > sinceSeq) items.put(evt)
                                    }
                                    "200 OK" to JSONObject().apply {
                                        put("ok", true)
                                        put("latestSeq", eventSeq)
                                        put("events", items)
                                    }.toString()
                                }

                                val response = buildString {
                                    append("HTTP/1.1 $code\r\n")
                                    append("Content-Type: application/json\r\n")
                                    append("Content-Length: ${body.toByteArray().size}\r\n")
                                    append("Connection: close\r\n\r\n")
                                    append(body)
                                }
                                c.getOutputStream().write(response.toByteArray())
                                c.getOutputStream().flush()
                            }
                        }
                    }
                }
            }.onFailure { err ->
                _status.value = LinkStatus(
                    active = false,
                    role = LinkRole.OWNER,
                    hostIp = ip,
                    message = "Host stopped: ${err.message ?: "port unavailable"}"
                )
            }
        }
    }

    private fun startCounterPolling(rawHost: String, pin: String) {
        stopPolling()
        val host = rawHost.trim().removePrefix("http://").removePrefix("https://").substringBefore("/")
        if (host.isBlank()) {
            _status.value = LinkStatus(
                active = false,
                role = LinkRole.COUNTER,
                message = "Enter Owner phone IP address to connect."
            )
            return
        }

        val target = if (host.contains(":")) host else "$host:$DEFAULT_PORT"
        pollJob = scope.launch {
            _status.value = LinkStatus(
                active = true,
                role = LinkRole.COUNTER,
                hostIp = target,
                message = "Connecting to $target..."
            )
            var initializedSeq = false

            while (isActive) {
                runCatching {
                    val currentPin = settingsStore.settings.value.linkPin
                    val url = URL("http://$target/events?pin=$currentPin&since=$lastReceivedSeq")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        connectTimeout = 2500
                        readTimeout = 2500
                        requestMethod = "GET"
                    }
                    val code = conn.responseCode
                    if (code == 200) {
                        val jsonStr = conn.inputStream.bufferedReader().use { it.readText() }
                        val root = JSONObject(jsonStr)
                        val latestSeq = root.optLong("latestSeq", lastReceivedSeq)
                        val events = root.optJSONArray("events") ?: JSONArray()

                        if (!initializedSeq) {
                            initializedSeq = true
                            lastReceivedSeq = latestSeq
                        } else {
                            for (i in 0 until events.length()) {
                                val evt = events.getJSONObject(i)
                                val seq = evt.optLong("seq")
                                if (seq > lastReceivedSeq) {
                                    lastReceivedSeq = seq
                                    handleIncomingRelayedEvent(evt)
                                }
                            }
                        }
                        _status.value = _status.value.copy(
                            active = true,
                            role = LinkRole.COUNTER,
                            hostIp = target,
                            message = "Connected to Owner ($target)"
                        )
                    } else if (code == 403) {
                        _status.value = _status.value.copy(
                            active = false,
                            message = "Wrong pairing PIN. Check Owner phone."
                        )
                    }
                    conn.disconnect()
                }.onFailure {
                    _status.value = _status.value.copy(
                        active = false,
                        message = "Waiting for Owner phone on Wi-Fi ($target)..."
                    )
                }
                delay(1500L)
            }
        }
    }

    private suspend fun handleIncomingRelayedEvent(evt: JSONObject) {
        val tx = PaymentTransaction(
            amount = evt.optDouble("amount", 0.0),
            direction = evt.optString("direction", TxDirection.INCOMING.name),
            walletId = evt.optString("walletId", "other"),
            walletName = evt.optString("walletName", "Payment"),
            partyName = evt.optString("partyName", ""),
            note = "Synced from Owner phone",
            source = TxSource.COUNTER_LINK.name,
            timestamp = evt.optLong("timestamp", System.currentTimeMillis()),
            announced = true
        )
        if (tx.amount <= 0.0) return
        repository.insertWithDedup(tx)
        val settings = settingsStore.settings.value
        voiceAnnouncer.announceTransaction(tx, settings)
        TodaySummaryWidget.requestRefresh(context)
        _status.value = _status.value.copy(
            lastSyncedEvent = "Heard Rs. ${tx.amount.toInt()} (${tx.walletName})"
        )
    }

    private fun stopServer() {
        serverJob?.cancel()
        serverJob = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    private fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
    }

    fun stopAll() {
        stopServer()
        stopPolling()
        _status.value = LinkStatus(active = false, role = LinkRole.OFF, message = "Counter linking is off.")
    }

    companion object {
        const val DEFAULT_PORT = 45454
    }
}
