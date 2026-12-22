package com.mvit.ridemap.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mvit.ridemap.R
import com.mvit.ridemap.data.BusFilter
import com.mvit.ridemap.data.BusRoute
import com.mvit.ridemap.data.BusStatus
import com.mvit.ridemap.data.RideMapConfig
import com.mvit.ridemap.data.WsConnectionState
import com.mvit.ridemap.ui.components.RideMapSearchBar
import com.mvit.ridemap.ui.components.RideMapTopBar
import com.mvit.ridemap.ui.components.TopBarActionType
import com.mvit.ridemap.ui.theme.AlertRed
import com.mvit.ridemap.ui.theme.MapBadgeBg
import com.mvit.ridemap.ui.theme.MapBadgeText
import com.mvit.ridemap.ui.theme.MapNavBg
import com.mvit.ridemap.ui.theme.PrimaryGreen
import com.mvit.ridemap.ui.theme.PrimaryGreenDarkText
import com.mvit.ridemap.ui.theme.StatusIdleBg
import com.mvit.ridemap.ui.theme.StatusOfflineBg
import com.mvit.ridemap.ui.theme.StatusRunningBg
import com.mvit.ridemap.ui.theme.SurfaceCard
import com.mvit.ridemap.ui.theme.SurfaceCardBorder
import com.mvit.ridemap.ui.theme.SurfaceCardElevated
import com.mvit.ridemap.ui.theme.SurfaceDivider
import com.mvit.ridemap.ui.theme.SurfaceSheetMatte
import com.mvit.ridemap.ui.theme.TextMuted
import com.mvit.ridemap.ui.theme.TextPrimary
import com.mvit.ridemap.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun MapScreen(
    buses: List<BusRoute>,
    pinnedBus: BusRoute?,
    connectionState: WsConnectionState,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onPinBus: (BusRoute) -> Unit,
    onNavigateToRoutesWithFilter: (BusFilter) -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var isExpanded by remember { mutableStateOf(true) }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    val mapStyle = remember(context) {
        loadMapStyle(context, R.raw.map_style_ridemap)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(RideMapConfig.MvitCampus, 15.8f)
    }

    // Smoothly follow the pinned bus's live coordinates when Track is active
    LaunchedEffect(pinnedBus?.id, pinnedBus?.position, isFollowing) {
        if (isFollowing && pinnedBus != null && pinnedBus.hasValidCoords) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLng(pinnedBus.position)
            )
        }
    }

    val mapProperties = remember(mapStyle) {
        MapProperties(mapStyleOptions = mapStyle)
    }

    val mapUiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = false,
            compassEnabled = false,
            mapToolbarEnabled = false
        )
    }

    // Strictly live buses from WebSocket with valid GPS coordinates
    val visibleBuses = remember(buses, searchQuery) {
        buses.filter { bus ->
            bus.hasValidCoords && (
                searchQuery.isBlank() ||
                    bus.number.contains(searchQuery, ignoreCase = true) ||
                    bus.displayRoute.contains(searchQuery, ignoreCase = true) ||
                    bus.displayPlate.contains(searchQuery, ignoreCase = true)
                )
        }
    }

    val isOverLimit = pinnedBus?.isOverspeed == true

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = mapUiSettings
        ) {
            visibleBuses.forEach { bus ->
                val isPrimary = bus.id == pinnedBus?.id
                val markerState = remember(bus.id) { MarkerState(position = bus.position) }
                // Update MarkerState position directly without recreating the marker (prevents flicker)
                LaunchedEffect(bus.position) {
                    markerState.position = bus.position
                }

                MarkerComposable(
                    keys = arrayOf(bus.id, bus.number, bus.speedKmh, bus.status, isPrimary),
                    state = markerState,
                    zIndex = if (isPrimary) 10f else 1f,
                    onClick = {
                        onPinBus(bus)
                        true
                    }
                ) {
                    BusMapMarkerChip(
                        busLabel = "Bus ${bus.number}",
                        speedLabel = when (bus.status) {
                            BusStatus.Offline -> "Offline"
                            BusStatus.Idle -> "0 km/h"
                            BusStatus.Running -> "${bus.speedKmh} km/h"
                        },
                        status = bus.status,
                        isOverLimit = bus.isOverspeed,
                        isPrimary = isPrimary
                    )
                }
            }
        }

        // Top floating RIDEMAP bar + Search bar + subtle WebSocket connection pill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 4.dp)
        ) {
            RideMapTopBar(
                actionType = TopBarActionType.BellCircleGreen,
                onActionClick = onNotificationsClick,
                logoBackground = MapNavBg
            )
            RideMapSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search bus",
                onFilterClick = { onNavigateToRoutesWithFilter(BusFilter.All) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
            ConnectionStatusBadge(
                state = connectionState,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp)
            )
        }

        // Left-side compact matte Speed Limit badge
        if (pinnedBus != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = if (isExpanded) 278.dp else 188.dp),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceSheetMatte,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isOverLimit) AlertRed else SurfaceCardBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LIMIT",
                        color = if (isOverLimit) AlertRed else TextSecondary,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "${pinnedBus.speedLimitKmh}",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = if (pinnedBus.status == BusStatus.Offline) "-- km/h" else "${pinnedBus.speedKmh} km/h",
                        color = if (isOverLimit) AlertRed else PrimaryGreen,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Right-side floating map controls (recenter + zoom +/-)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = if (isExpanded) 278.dp else 188.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable {
                        val target = pinnedBus?.takeIf { it.hasValidCoords }?.position ?: RideMapConfig.MvitCampus
                        scope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 16.2f))
                        }
                    },
                shape = CircleShape,
                color = SurfaceCard,
                border = BorderStroke(1.dp, SurfaceCardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Recenter",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.width(44.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, SurfaceCardBorder)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clickable {
                                scope.launch {
                                    cameraPositionState.animate(CameraUpdateFactory.zoomIn())
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Zoom in",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        thickness = 1.dp,
                        color = SurfaceDivider
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clickable {
                                scope.launch {
                                    cameraPositionState.animate(CameraUpdateFactory.zoomOut())
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Zoom out",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Compact matte dark-slate swipeable "Pinned Bus" floating card (#2A333B, ZERO neon glow)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 92.dp)
                .animateContentSize(animationSpec = tween(durationMillis = 180))
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccumulated = 0f },
                        onVerticalDrag = { _, dragAmount -> dragAccumulated += dragAmount },
                        onDragEnd = {
                            if (dragAccumulated < -24f) isExpanded = true
                            else if (dragAccumulated > 24f) isExpanded = false
                        }
                    )
                },
            shape = RoundedCornerShape(20.dp),
            color = SurfaceSheetMatte,
            border = BorderStroke(1.dp, SurfaceCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF56636E))
                    )
                }

                // Filter pill row: Pinned Bus | All | Running | Idle | Offline
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        val target = pinnedBus?.takeIf { it.hasValidCoords }?.position ?: RideMapConfig.MvitCampus
                                        scope.launch {
                                            cameraPositionState.animate(
                                                CameraUpdateFactory.newLatLngZoom(target, 16.2f)
                                            )
                                        }
                                    },
                                shape = RoundedCornerShape(50),
                                color = PrimaryGreen
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PushPin,
                                        contentDescription = "Pinned Bus",
                                        tint = PrimaryGreenDarkText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Pinned Bus",
                                        color = PrimaryGreenDarkText,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            BusFilter.entries.forEach { filter ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onNavigateToRoutesWithFilter(filter) },
                                    shape = RoundedCornerShape(50),
                                    color = SurfaceCardElevated,
                                    border = BorderStroke(1.dp, SurfaceCardBorder)
                                ) {
                                    Text(
                                        text = filter.label,
                                        color = TextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(thickness = 1.dp, color = SurfaceDivider)
                        Spacer(modifier = Modifier.height(9.dp))
                    }
                }

                if (pinnedBus == null) {
                    // Subtle loading state until first WebSocket payload arrives
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = PrimaryGreen
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Connecting to live MVIT bus stream...",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    // Header row (collapsed & expanded)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isExpanded) "Bus No: ${pinnedBus.number}" else "Pinned Bus · Bus No: ${pinnedBus.number}",
                                color = TextPrimary,
                                fontSize = if (isExpanded) 17.sp else 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceCardElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isOverLimit) AlertRed else SurfaceCardBorder
                                )
                            ) {
                                Text(
                                    text = if (pinnedBus.status == BusStatus.Offline) {
                                        "-- / ${pinnedBus.speedLimitKmh}"
                                    } else {
                                        "${pinnedBus.speedKmh} / ${pinnedBus.speedLimitKmh} km/h"
                                    },
                                    color = if (isOverLimit) AlertRed else TextPrimary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            DynamicStatusPill(status = pinnedBus.status)
                        }
                    }

                    // Expanded details + actions
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(7.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Route",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = pinnedBus.displayRoute,
                                        color = TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(3.dp),
                                        color = TextSecondary
                                    ) {
                                        Text(
                                            text = "IND",
                                            color = SurfaceSheetMatte,
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = pinnedBus.displayPlate,
                                        color = TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "Driver",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (pinnedBus.bestPhone != null) {
                                            "Driver: ${pinnedBus.bestPhone}"
                                        } else {
                                            "${pinnedBus.stopsCount} stops"
                                        },
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val phone = pinnedBus.bestPhone
                                    Surface(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable(enabled = phone != null) {
                                                if (phone != null) {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                                    )
                                                }
                                            },
                                        shape = RoundedCornerShape(50),
                                        color = SurfaceCardElevated,
                                        border = BorderStroke(1.dp, SurfaceCardBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Call,
                                                contentDescription = "Call",
                                                tint = if (phone != null) TextPrimary else TextMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Call",
                                                color = if (phone != null) TextPrimary else TextMuted,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                onToggleFollow()
                                                if (pinnedBus.hasValidCoords) {
                                                    scope.launch {
                                                        cameraPositionState.animate(
                                                            CameraUpdateFactory.newLatLngZoom(pinnedBus.position, 16.5f)
                                                        )
                                                    }
                                                }
                                            },
                                        shape = RoundedCornerShape(50),
                                        color = PrimaryGreen
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.GpsFixed,
                                                contentDescription = "Track",
                                                tint = PrimaryGreenDarkText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isFollowing) "Tracking" else "Track",
                                                color = PrimaryGreenDarkText,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionStatusBadge(
    state: WsConnectionState,
    modifier: Modifier = Modifier
) {
    val dotColor = when (state) {
        is WsConnectionState.Live -> PrimaryGreen
        is WsConnectionState.Connecting -> StatusIdleBg
        is WsConnectionState.Reconnecting -> AlertRed
    }
    val text = when (state) {
        is WsConnectionState.Live -> "Live · ${state.totalBuses} buses"
        is WsConnectionState.Connecting -> "Connecting live feed..."
        is WsConnectionState.Reconnecting -> "Reconnecting (${state.attempt})..."
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MapNavBg,
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                color = TextPrimary,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DynamicStatusPill(status: BusStatus) {
    val bgColor = when (status) {
        BusStatus.Running -> StatusRunningBg
        BusStatus.Idle -> StatusIdleBg
        BusStatus.Offline -> StatusOfflineBg
    }
    val textColor = if (status == BusStatus.Running) PrimaryGreenDarkText else Color.White

    Surface(shape = RoundedCornerShape(8.dp), color = bgColor) {
        Text(
            text = status.label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun BusMapMarkerChip(
    busLabel: String,
    speedLabel: String,
    status: BusStatus,
    isOverLimit: Boolean,
    isPrimary: Boolean
) {
    val circleColor = when {
        isOverLimit -> AlertRed
        isPrimary -> PrimaryGreen
        status == BusStatus.Running -> PrimaryGreen
        status == BusStatus.Idle -> StatusIdleBg
        else -> StatusOfflineBg
    }
    val iconTint = when {
        isOverLimit -> Color.White
        circleColor == PrimaryGreen -> PrimaryGreenDarkText
        else -> Color.White
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            modifier = Modifier.size(if (isPrimary) 30.dp else 23.dp),
            shape = CircleShape,
            color = circleColor,
            border = BorderStroke(1.5.dp, Color(0xFF232D33))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.DirectionsBus,
                    contentDescription = busLabel,
                    tint = iconTint,
                    modifier = Modifier.size(if (isPrimary) 17.dp else 13.dp)
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MapBadgeBg,
            border = BorderStroke(0.8.dp, if (isOverLimit) AlertRed else Color(0xFFD0D8DC))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = busLabel,
                    color = MapBadgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "· $speedLabel",
                    color = if (isOverLimit) AlertRed else Color(0xFF4C5B66),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun loadMapStyle(context: Context, resId: Int): MapStyleOptions? {
    return try {
        MapStyleOptions.loadRawResourceStyle(context, resId)
    } catch (_: Exception) {
        null
    }
}
