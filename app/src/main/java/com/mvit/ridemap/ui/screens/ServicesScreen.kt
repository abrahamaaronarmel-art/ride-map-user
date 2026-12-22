package com.mvit.ridemap.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvit.ridemap.data.BusRoute
import com.mvit.ridemap.data.BusStatus
import com.mvit.ridemap.ui.components.RideMapTopBar
import com.mvit.ridemap.ui.components.TopBarActionType
import com.mvit.ridemap.ui.theme.AlertRed
import com.mvit.ridemap.ui.theme.BgDarkBottom
import com.mvit.ridemap.ui.theme.BgDarkTop
import com.mvit.ridemap.ui.theme.PrimaryGreen
import com.mvit.ridemap.ui.theme.PrimaryGreenBorder
import com.mvit.ridemap.ui.theme.StatusOfflineBg
import com.mvit.ridemap.ui.theme.SurfaceCard
import com.mvit.ridemap.ui.theme.SurfaceCardBorder
import com.mvit.ridemap.ui.theme.SurfaceCardElevated
import com.mvit.ridemap.ui.theme.SurfaceSelectedBg
import com.mvit.ridemap.ui.theme.TextMuted
import com.mvit.ridemap.ui.theme.TextPrimary
import com.mvit.ridemap.ui.theme.TextSecondary

private data class NotificationMessage(
    val id: String,
    val title: String,
    val message: String,
    val tag: String,
    val icon: ImageVector,
    val accentColor: Color,
    val isHighlighted: Boolean = false
)

@Composable
fun ServicesScreen(
    buses: List<BusRoute>,
    modifier: Modifier = Modifier
) {
    // ONLY live notification messages derived directly from the WebSocket stream
    val messages = remember(buses) {
        val list = mutableListOf<NotificationMessage>()
        if (buses.isNotEmpty()) {
            val running = buses.count { it.status == BusStatus.Running }
            val idle = buses.count { it.status == BusStatus.Idle }
            val offline = buses.count { it.status == BusStatus.Offline }
            list.add(
                NotificationMessage(
                    id = "fleet_summary",
                    title = "Live Fleet Status",
                    message = "${buses.size} MVIT buses connected — $running Running, $idle Idle, $offline Offline.",
                    tag = "Live",
                    icon = Icons.Filled.Notifications,
                    accentColor = PrimaryGreen,
                    isHighlighted = true
                )
            )
            buses.filter { it.isOverspeed }.forEach { bus ->
                list.add(
                    NotificationMessage(
                        id = "over_${bus.id}",
                        title = "Speed Limit Alert · Bus ${bus.number}",
                        message = "${bus.displayPlate} on ${bus.displayRoute} is at ${bus.speedKmh} km/h (limit ${bus.speedLimitKmh} km/h).",
                        tag = "Overspeed",
                        icon = Icons.Filled.Speed,
                        accentColor = AlertRed
                    )
                )
            }
            buses.filter { it.status == BusStatus.Offline }.forEach { bus ->
                list.add(
                    NotificationMessage(
                        id = "off_${bus.id}",
                        title = "Bus ${bus.number} Offline",
                        message = "${bus.displayRoute} (${bus.displayPlate}) has no recent GPS signal.",
                        tag = "Offline",
                        icon = Icons.Filled.WifiOff,
                        accentColor = StatusOfflineBg
                    )
                )
            }
        }
        list
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDarkTop, BgDarkBottom)))
            .statusBarsPadding()
    ) {
        RideMapTopBar(
            actionType = TopBarActionType.BellSquareGreen,
            onActionClick = {}
        )

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 104.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No notifications yet. Waiting for live bus updates...",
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
                items(messages, key = { it.id }) { item ->
                    NotificationMessageCard(item = item)
                }
            }
        }
    }
}

@Composable
private fun NotificationMessageCard(item: NotificationMessage) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (item.isHighlighted) SurfaceSelectedBg else SurfaceCard,
        border = BorderStroke(
            width = if (item.isHighlighted) 1.5.dp else 1.dp,
            color = if (item.isHighlighted) PrimaryGreenBorder else SurfaceCardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(SurfaceCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.tag,
                    tint = item.accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        color = TextPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(item.accentColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.tag,
                            color = if (item.accentColor == StatusOfflineBg) TextMuted else item.accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.message,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
