package com.mvit.ridemap.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvit.ridemap.data.BusFilter
import com.mvit.ridemap.data.BusRoute
import com.mvit.ridemap.data.BusStatus
import com.mvit.ridemap.data.BusThumbnailType
import com.mvit.ridemap.data.WsConnectionState
import com.mvit.ridemap.ui.components.BusThumbnail
import com.mvit.ridemap.ui.components.RideMapSearchBar
import com.mvit.ridemap.ui.components.RideMapTopBar
import com.mvit.ridemap.ui.components.TopBarActionType
import com.mvit.ridemap.ui.theme.AlertRed
import com.mvit.ridemap.ui.theme.BgDarkBottom
import com.mvit.ridemap.ui.theme.BgDarkTop
import com.mvit.ridemap.ui.theme.PrimaryGreen
import com.mvit.ridemap.ui.theme.PrimaryGreenBorder
import com.mvit.ridemap.ui.theme.PrimaryGreenDarkText
import com.mvit.ridemap.ui.theme.StatusIdleBg
import com.mvit.ridemap.ui.theme.StatusOfflineBg
import com.mvit.ridemap.ui.theme.StatusRunningBg
import com.mvit.ridemap.ui.theme.SurfaceCard
import com.mvit.ridemap.ui.theme.SurfaceCardBorder
import com.mvit.ridemap.ui.theme.SurfaceCardElevated
import com.mvit.ridemap.ui.theme.SurfaceSelectedBg
import com.mvit.ridemap.ui.theme.TextMuted
import com.mvit.ridemap.ui.theme.TextPrimary
import com.mvit.ridemap.ui.theme.TextSecondary

@Composable
fun RoutesScreen(
    buses: List<BusRoute>,
    connectionState: WsConnectionState,
    pinnedBusId: String?,
    activeFilter: BusFilter,
    onFilterChange: (BusFilter) -> Unit,
    onPinBus: (BusRoute) -> Unit,
    onSelectBus: (BusRoute) -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredBuses = remember(buses, searchQuery, activeFilter) {
        buses.filter { bus ->
            val matchesFilter = when (activeFilter) {
                BusFilter.All -> true
                BusFilter.Running -> bus.status == BusStatus.Running
                BusFilter.Idle -> bus.status == BusStatus.Idle
                BusFilter.Offline -> bus.status == BusStatus.Offline
            }
            val matchesQuery = searchQuery.isBlank() ||
                bus.number.contains(searchQuery, ignoreCase = true) ||
                bus.displayRoute.contains(searchQuery, ignoreCase = true) ||
                bus.displayPlate.contains(searchQuery, ignoreCase = true) ||
                bus.stopsList.any { it.contains(searchQuery, ignoreCase = true) }
            matchesFilter && matchesQuery
        }
    }

    val counts = remember(buses) {
        mapOf(
            BusFilter.All to buses.size,
            BusFilter.Running to buses.count { it.status == BusStatus.Running },
            BusFilter.Idle to buses.count { it.status == BusStatus.Idle },
            BusFilter.Offline to buses.count { it.status == BusStatus.Offline }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDarkTop, BgDarkBottom)))
            .statusBarsPadding()
    ) {
        RideMapTopBar(
            actionType = TopBarActionType.BellCircleGreen,
            onActionClick = onNotificationsClick
        )

        RideMapSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search bus number, plate or route...",
            onFilterClick = {
                val next = (activeFilter.ordinal + 1) % BusFilter.entries.size
                onFilterChange(BusFilter.entries[next])
            },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(42.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, SurfaceCardBorder)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BusFilter.entries.forEach { filter ->
                    val isActive = filter == activeFilter
                    val count = counts[filter] ?: 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable { onFilterChange(filter) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${filter.label} ($count)",
                            color = if (isActive) PrimaryGreen else TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .width(44.dp)
                                    .height(3.dp)
                                    .background(
                                        PrimaryGreen,
                                        RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        if (buses.isEmpty() && connectionState !is WsConnectionState.Live) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 104.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading live MVIT buses...",
                        color = TextSecondary,
                        fontSize = 13.5.sp
                    )
                }
            }
        } else if (filteredBuses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 104.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No ${activeFilter.label.lowercase()} buses right now.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBuses, key = { it.id }) { bus ->
                    val isPinned = bus.id == pinnedBusId
                    BusRouteListCard(
                        bus = bus,
                        isPinned = isPinned,
                        onPinClick = { onPinBus(bus) },
                        onClick = { onSelectBus(bus) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BusRouteListCard(
    bus: BusRoute,
    isPinned: Boolean,
    onPinClick: () -> Unit,
    onClick: () -> Unit
) {
    val statusColor = when {
        bus.isOverspeed -> AlertRed
        bus.status == BusStatus.Running -> StatusRunningBg
        bus.status == BusStatus.Idle -> StatusIdleBg
        else -> StatusOfflineBg
    }
    val thumbType = remember(bus.number) {
        val types = BusThumbnailType.entries
        val idx = (bus.number.toIntOrNull() ?: 0) % types.size
        types[idx]
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (isPinned) SurfaceSelectedBg else SurfaceCard,
        border = BorderStroke(
            width = if (isPinned) 1.5.dp else 1.dp,
            color = if (isPinned) PrimaryGreenBorder else SurfaceCardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BusThumbnail(
                type = thumbType,
                modifier = Modifier.size(width = 60.dp, height = 56.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bus ${bus.number}",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceCardElevated,
                        border = BorderStroke(0.5.dp, SurfaceCardBorder)
                    ) {
                        Text(
                            text = bus.displayPlate,
                            color = TextPrimary,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (bus.status == BusStatus.Offline) {
                        "${bus.displayRoute} · --/${bus.speedLimitKmh} km/h"
                    } else {
                        "${bus.displayRoute} · ${bus.speedKmh}/${bus.speedLimitKmh} km/h"
                    },
                    color = if (bus.isOverspeed) AlertRed else TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = bus.status.label,
                        color = if (bus.status == BusStatus.Offline) TextMuted else statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isPinned) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PrimaryGreen
                        ) {
                            Text(
                                text = "Pinned",
                                color = PrimaryGreenDarkText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { onPinClick() },
                shape = CircleShape,
                color = if (isPinned) PrimaryGreen else SurfaceCardElevated,
                border = BorderStroke(1.dp, if (isPinned) PrimaryGreenBorder else SurfaceCardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (isPinned) "Pinned bus" else "Pin bus",
                        tint = if (isPinned) PrimaryGreenDarkText else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
