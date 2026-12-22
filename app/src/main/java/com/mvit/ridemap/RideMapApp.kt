package com.mvit.ridemap

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.mvit.ridemap.data.BusFilter
import com.mvit.ridemap.data.NavTab
import com.mvit.ridemap.data.RideMapLiveStore
import com.mvit.ridemap.ui.components.RideMapBottomNav
import com.mvit.ridemap.ui.screens.BoardScreen
import com.mvit.ridemap.ui.screens.MapScreen
import com.mvit.ridemap.ui.screens.ProfileScreen
import com.mvit.ridemap.ui.screens.RoutesScreen
import com.mvit.ridemap.ui.screens.ServicesScreen

@Composable
fun RideMapApp() {
    val context = LocalContext.current

    DisposableEffect(context) {
        RideMapLiveStore.initAndConnect(context)
        onDispose {
            RideMapLiveStore.disconnect()
        }
    }

    val buses by RideMapLiveStore.buses.collectAsState()
    val connectionState by RideMapLiveStore.connectionState.collectAsState()
    val pinnedBusId by RideMapLiveStore.pinnedBusId.collectAsState()

    val pinnedBus = remember(buses, pinnedBusId) {
        buses.firstOrNull { it.id == pinnedBusId } ?: buses.firstOrNull()
    }

    var selectedTab by remember { mutableStateOf(NavTab.Map) }
    var activeRouteFilter by remember { mutableStateOf(BusFilter.All) }
    var followPinnedBus by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedTab) {
            NavTab.Routes -> {
                RoutesScreen(
                    buses = buses,
                    connectionState = connectionState,
                    pinnedBusId = pinnedBusId,
                    activeFilter = activeRouteFilter,
                    onFilterChange = { activeRouteFilter = it },
                    onPinBus = { bus -> RideMapLiveStore.pinBus(bus.id) },
                    onSelectBus = { bus ->
                        RideMapLiveStore.pinBus(bus.id)
                        followPinnedBus = true
                        selectedTab = NavTab.Map
                    },
                    onNotificationsClick = { selectedTab = NavTab.Notification }
                )
            }

            NavTab.Board -> {
                BoardScreen(
                    onNotificationsClick = { selectedTab = NavTab.Notification }
                )
            }

            NavTab.Map -> {
                MapScreen(
                    buses = buses,
                    pinnedBus = pinnedBus,
                    connectionState = connectionState,
                    isFollowing = followPinnedBus,
                    onToggleFollow = { followPinnedBus = !followPinnedBus },
                    onPinBus = { bus ->
                        RideMapLiveStore.pinBus(bus.id)
                        followPinnedBus = true
                    },
                    onNavigateToRoutesWithFilter = { filter ->
                        activeRouteFilter = filter
                        selectedTab = NavTab.Routes
                    },
                    onNotificationsClick = { selectedTab = NavTab.Notification }
                )
            }

            NavTab.Notification -> {
                ServicesScreen(buses = buses)
            }

            NavTab.Profile -> {
                ProfileScreen()
            }
        }

        RideMapBottomNav(
            selectedTab = selectedTab,
            onSelectTab = { tab -> selectedTab = tab },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}
