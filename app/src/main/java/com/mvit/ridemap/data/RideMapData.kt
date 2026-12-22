package com.mvit.ridemap.data

import com.google.android.gms.maps.model.LatLng

enum class NavTab(val label: String) {
    Routes("Routes"),
    Board("Board"),
    Map("Map"),
    Notification("Notification"),
    Profile("Profile")
}

enum class BusStatus(val label: String) {
    Running("Running"),
    Idle("Idle"),
    Offline("Offline")
}

enum class BusFilter(val label: String) {
    All("All"),
    Running("Running"),
    Idle("Idle"),
    Offline("Offline")
}

enum class BusThumbnailType {
    YellowFront,
    YellowFrontAlt,
    WhiteGreenCoach,
    WhiteCoach
}

sealed class WsConnectionState {
    data object Connecting : WsConnectionState()
    data class Live(val totalBuses: Int) : WsConnectionState()
    data class Reconnecting(val attempt: Int) : WsConnectionState()
}

data class BusRoute(
    val id: String,
    val number: String,
    val regNumber: String,
    val routeCorridor: String,
    val stopsList: List<String>,
    val stopsCount: Int,
    val driverPhone: String?,
    val staffPhone: String?,
    val speedKmh: Int,
    val speedLimitKmh: Int = 60,
    val isOverspeed: Boolean,
    val course: Int,
    val battery: Int,
    val accStatus: Int,
    val dataStatus: Int,
    val systemTimeSec: Long,
    val status: BusStatus,
    val position: LatLng,
    val busImageUrl: String?
) {
    val bestPhone: String?
        get() = driverPhone?.takeIf { it.isNotBlank() } ?: staffPhone?.takeIf { it.isNotBlank() }

    val displayPlate: String
        get() = regNumber.takeIf { it.isNotBlank() && it != "-" } ?: "N/A"

    val displayRoute: String
        get() = routeCorridor.takeIf { it.isNotBlank() } ?: "MVIT Route"

    val hasValidCoords: Boolean
        get() = position.latitude != 0.0 && position.longitude != 0.0
}

data class BoardRouteEntry(
    val number: String,
    val title: String,
    val stops: String
)

data class BoardPoster(
    val id: String,
    val headingPrefix: String?,
    val heading: String,
    val isRedHeading: Boolean,
    val date: String,
    val departureTime: String,
    val entries: List<BoardRouteEntry>
)

data class BusReport(
    val id: String,
    val busNumber: String,
    val issue: String,
    val status: String,
    val date: String
)

object RideMapConfig {
    const val WEBSOCKET_URL = "wss://map.ridemap365.in/bus/mvit"
    const val DEFAULT_SPEED_LIMIT_KMH = 60
    const val STALE_THRESHOLD_SECONDS = 1800L // 30 minutes without GPS update => Offline
    val MvitCampus = LatLng(11.9226, 79.6269)
}

object RideMapBoardData {
    // Official printed notice board schedules (static notice board posters on Board tab)
    val boardPosters = listOf(
        BoardPoster(
            id = "1yr",
            headingPrefix = "1yr",
            heading = "BUS ROUTES",
            isRedHeading = true,
            date = "12.01.2026",
            departureTime = "04:40 PM",
            entries = listOf(
                BoardRouteEntry("01", "KOTTAKUPPAM", "NEW BUS STAND, MUTHIYALPET"),
                BoardRouteEntry("02", "LAWSPET", "SARADHAMBAL KOIL, I G SQUARE"),
                BoardRouteEntry("03", "RAINBOW NAGAR", "IYYANKUTTIPALAYAM, KATHIRKAMMAM"),
                BoardRouteEntry("04", "ANTHONIYAR KOVIL", "CEMENT ROAD, VILLIANUR"),
                BoardRouteEntry("31", "VVP NAGAR", "AGRAM, PORAIYUR, JIPMER")
            )
        ),
        BoardPoster(
            id = "general",
            headingPrefix = null,
            heading = "BUS ROUTES",
            isRedHeading = false,
            date = "12.01.2026",
            departureTime = "04:20 PM",
            entries = listOf(
                BoardRouteEntry("07", "CUDDALORE (OT)", "KANNIYA KOVIL, KARIKALAMPAKKAM"),
                BoardRouteEntry("11", "CUDDALORE (DEVANAPATTINAM)", "POST OFFICE, NELLIKUPPAM"),
                BoardRouteEntry("12", "KILLYANUR", "SELVAPATTU, VANUR, SEDHARAPET")
            )
        )
    )
}
