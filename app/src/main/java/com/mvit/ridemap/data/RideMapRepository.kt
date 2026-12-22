package com.mvit.ridemap.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Single shared WebSocket store for wss://map.ridemap365.in/bus/mvit.
 * Both MapScreen and RoutesScreen observe the exact same StateFlows with zero duplicate sockets.
 */
object RideMapLiveStore {
    private const val PREFS_NAME = "ridemap_prefs"
    private const val KEY_PINNED_BUS_ID = "pinned_bus_id"

    private val mainHandler = Handler(Looper.getMainLooper())
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var prefs: SharedPreferences? = null
    private var shouldStayConnected = false
    private var reconnectAttempt = 0
    private val busMap = LinkedHashMap<String, BusRoute>()

    private val _buses = MutableStateFlow<List<BusRoute>>(emptyList())
    val buses: StateFlow<List<BusRoute>> = _buses.asStateFlow()

    private val _connectionState = MutableStateFlow<WsConnectionState>(WsConnectionState.Connecting)
    val connectionState: StateFlow<WsConnectionState> = _connectionState.asStateFlow()

    private val _pinnedBusId = MutableStateFlow<String?>(null)
    val pinnedBusId: StateFlow<String?> = _pinnedBusId.asStateFlow()

    private val reconnectRunnable = Runnable {
        if (shouldStayConnected) openSocket()
    }

    fun initAndConnect(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _pinnedBusId.value = prefs?.getString(KEY_PINNED_BUS_ID, null)
        }
        if (shouldStayConnected && webSocket != null) return
        shouldStayConnected = true
        reconnectAttempt = 0
        openSocket()
    }

    fun pinBus(busId: String) {
        _pinnedBusId.value = busId
        prefs?.edit()?.putString(KEY_PINNED_BUS_ID, busId)?.apply()
    }

    fun disconnect() {
        shouldStayConnected = false
        mainHandler.removeCallbacks(reconnectRunnable)
        webSocket?.close(1000, "App closed")
        webSocket = null
    }

    private fun openSocket() {
        mainHandler.removeCallbacks(reconnectRunnable)
        webSocket?.cancel()

        if (busMap.isEmpty()) {
            _connectionState.value = WsConnectionState.Connecting
        }

        val request = Request.Builder()
            .url(RideMapConfig.WEBSOCKET_URL)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reconnectAttempt = 0
                if (busMap.isNotEmpty()) {
                    _connectionState.value = WsConnectionState.Live(busMap.size)
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handlePayload(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                scheduleReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        if (!shouldStayConnected) return
        reconnectAttempt += 1
        _connectionState.value = WsConnectionState.Reconnecting(reconnectAttempt)
        val delayMs = min(15_000L, (1_500L shl min(reconnectAttempt - 1, 3)))
        mainHandler.removeCallbacks(reconnectRunnable)
        mainHandler.postDelayed(reconnectRunnable, delayMs)
    }

    @Synchronized
    private fun handlePayload(rawJson: String) {
        try {
            val root = JSONObject(rawJson)
            val nowSec = System.currentTimeMillis() / 1000L
            val keys = root.keys()

            while (keys.hasNext()) {
                val key = keys.next()
                val obj = root.optJSONObject(key) ?: continue
                val busId = obj.optString("busID", key).ifBlank { key }
                val busNo = obj.optString("busNo", "").ifBlank { busId }
                val plate = obj.optString("platenumber", "")
                    .ifBlank { obj.optString("trackNumber", "") }
                val boarding = obj.optString("boarding", "MVIT Route")
                val lat = obj.optDouble("latitude", 0.0)
                val lng = obj.optDouble("longitude", 0.0)
                val speed = obj.optDouble("speed", 0.0).roundToInt().coerceAtLeast(0)
                val course = obj.optDouble("course", 0.0).roundToInt()
                val battery = obj.optDouble("battery", 0.0).roundToInt()
                val accStatus = obj.optInt("accstatus", 0)
                val dataStatus = obj.optInt("datastatus", 2)
                val systemTime = obj.optLong("systemtime", 0L)
                val isOverspeed = obj.optBoolean("isOverspeed", false) ||
                    speed > RideMapConfig.DEFAULT_SPEED_LIMIT_KMH

                val driverPhone = obj.optStringOrNull("driverPhone")
                val staffPhone = obj.optStringOrNull("staffPhone")
                val busImage = obj.optStringOrNull("busImage")

                val stopsArray = obj.optJSONArray("stops")
                val stopsList = ArrayList<String>()
                if (stopsArray != null) {
                    for (i in 0 until stopsArray.length()) {
                        val stopObj = stopsArray.optJSONObject(i) ?: continue
                        val name = stopObj.optString("name", "").trim()
                        if (name.isNotEmpty()) stopsList.add(name)
                    }
                }

                val isStale = systemTime <= 0L || (nowSec - systemTime) > RideMapConfig.STALE_THRESHOLD_SECONDS
                val hasValidCoords = !lat.isNaN() && !lng.isNaN() && lat != 0.0 && lng != 0.0
                val status = when {
                    dataStatus == 4 || !hasValidCoords || isStale -> BusStatus.Offline
                    speed > 0 -> BusStatus.Running
                    else -> BusStatus.Idle
                }

                busMap[busId] = BusRoute(
                    id = busId,
                    number = busNo,
                    regNumber = plate,
                    routeCorridor = boarding,
                    stopsList = stopsList,
                    stopsCount = stopsList.size,
                    driverPhone = driverPhone,
                    staffPhone = staffPhone,
                    speedKmh = if (status == BusStatus.Offline) 0 else speed,
                    speedLimitKmh = RideMapConfig.DEFAULT_SPEED_LIMIT_KMH,
                    isOverspeed = status == BusStatus.Running && isOverspeed,
                    course = course,
                    battery = battery,
                    accStatus = accStatus,
                    dataStatus = dataStatus,
                    systemTimeSec = systemTime,
                    status = status,
                    position = LatLng(
                        if (lat.isNaN()) 0.0 else lat,
                        if (lng.isNaN()) 0.0 else lng
                    ),
                    busImageUrl = busImage
                )
            }

            val sorted = busMap.values.sortedWith(
                compareBy<BusRoute> { it.number.toIntOrNull() ?: Int.MAX_VALUE }
                    .thenBy { it.number }
            )
            _buses.value = sorted
            _connectionState.value = WsConnectionState.Live(sorted.size)

            // Ensure there is always a valid pinned bus once first live payload arrives
            val currentPinned = _pinnedBusId.value
            if (currentPinned == null || sorted.none { it.id == currentPinned }) {
                val defaultBus = sorted.firstOrNull { it.status == BusStatus.Running }
                    ?: sorted.firstOrNull { it.number == "03" }
                    ?: sorted.firstOrNull()
                if (defaultBus != null) {
                    _pinnedBusId.value = defaultBus.id
                }
            }
        } catch (_: Exception) {
            // Ignore malformed individual frames without crashing or wiping live data
        }
    }

    private fun JSONObject.optStringOrNull(name: String): String? {
        if (!has(name) || isNull(name)) return null
        val value = optString(name, "").trim()
        return if (value.isEmpty() || value.equals("null", ignoreCase = true)) null else value
    }
}
