package com.mvit.ridemap.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvit.ridemap.ui.components.ProfileCardMapPattern
import com.mvit.ridemap.ui.components.RideMapTopBar
import com.mvit.ridemap.ui.components.StudentAvatar
import com.mvit.ridemap.ui.components.TopBarActionType
import com.mvit.ridemap.ui.theme.AlertRed
import com.mvit.ridemap.ui.theme.BgDarkBottom
import com.mvit.ridemap.ui.theme.BgDarkTop
import com.mvit.ridemap.ui.theme.PrimaryGreen
import com.mvit.ridemap.ui.theme.PrimaryGreenDarkText
import com.mvit.ridemap.ui.theme.SurfaceCard
import com.mvit.ridemap.ui.theme.SurfaceCardBorder
import com.mvit.ridemap.ui.theme.SurfaceCardElevated
import com.mvit.ridemap.ui.theme.TextPrimary
import com.mvit.ridemap.ui.theme.TextSecondary

private enum class ProfileModal {
    MapSettings,
    HowToUse,
    PrivacyPolicy,
    Logout
}

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier
) {
    var activeModal by remember { mutableStateOf<ProfileModal?>(null) }
    var autoFollowBus by remember { mutableStateOf(true) }
    var showTraffic by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDarkTop, BgDarkBottom)))
            .statusBarsPadding()
    ) {
        RideMapTopBar(
            actionType = TopBarActionType.SettingsCircle,
            onActionClick = { activeModal = ProfileModal.MapSettings }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 42.dp, bottom = 104.dp)
        ) {
            // Student Profile header card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, SurfaceCardBorder)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProfileCardMapPattern(modifier = Modifier.fillMaxSize())

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular student avatar + edit button
                        Box(modifier = Modifier.size(102.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .border(2.5.dp, Color(0xFF475753), CircleShape)
                                    .padding(3.dp)
                            ) {
                                StudentAvatar(modifier = Modifier.fillMaxSize())
                            }
                            Surface(
                                modifier = Modifier
                                    .size(26.dp)
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 2.dp, bottom = 2.dp)
                                    .clip(CircleShape)
                                    .clickable { activeModal = ProfileModal.MapSettings },
                                shape = CircleShape,
                                color = SurfaceCardElevated,
                                border = BorderStroke(1.dp, SurfaceCardBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit avatar",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(18.dp))

                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = "User",
                                color = TextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = PrimaryGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    ) {
                                        append("Institute: ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    ) {
                                        append("MVIT")
                                    }
                                },
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SurfaceCardElevated,
                                border = BorderStroke(1.dp, SurfaceCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ListAlt,
                                        contentDescription = "Register Number",
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Register Number: 2024-MVIT-084",
                                        color = TextPrimary,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Stacked profile option rows
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileOptionRow(
                    icon = Icons.Filled.Map,
                    title = "Map Settings",
                    onClick = { activeModal = ProfileModal.MapSettings }
                )
                ProfileOptionRow(
                    icon = Icons.Filled.MenuBook,
                    title = "How to Use",
                    onClick = { activeModal = ProfileModal.HowToUse }
                )
                ProfileOptionRow(
                    icon = Icons.Filled.Security,
                    title = "Privacy Policy",
                    onClick = { activeModal = ProfileModal.PrivacyPolicy }
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Right-aligned Logout pill button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activeModal = ProfileModal.Logout },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, SurfaceCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = AlertRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Logout",
                            color = AlertRed,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    when (activeModal) {
        ProfileModal.MapSettings -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                containerColor = SurfaceCard,
                title = {
                    Text("Map Settings", color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Auto-follow priority bus", color = TextPrimary, fontSize = 14.sp)
                            Switch(
                                checked = autoFollowBus,
                                onCheckedChange = { autoFollowBus = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PrimaryGreenDarkText,
                                    checkedTrackColor = PrimaryGreen
                                )
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Show campus traffic", color = TextPrimary, fontSize = 14.sp)
                            Switch(
                                checked = showTraffic,
                                onCheckedChange = { showTraffic = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PrimaryGreenDarkText,
                                    checkedTrackColor = PrimaryGreen
                                )
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeModal = null }) {
                        Text("Done", color = PrimaryGreen)
                    }
                }
            )
        }

        ProfileModal.HowToUse -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                containerColor = SurfaceCard,
                title = { Text("How to Use", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "1. Track live bus pins and routes on the Map tab.\n" +
                            "2. Search or filter buses on the Routes tab and tap any bus to view it on the map.\n" +
                            "3. Check daily MVIT bus boards and contact the Bus Incharge on the Board tab.\n" +
                            "4. View your student bus pass, alerts, and reports in Services.",
                        color = TextSecondary,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { activeModal = null }) {
                        Text("Got it", color = PrimaryGreen)
                    }
                }
            )
        }

        ProfileModal.PrivacyPolicy -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                containerColor = SurfaceCard,
                title = { Text("Privacy Policy", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "RideMap uses your location only while the app is open to center the MVIT campus map near your position. Student pass details are stored securely for campus transport verification.",
                        color = TextSecondary,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { activeModal = null }) {
                        Text("Close", color = PrimaryGreen)
                    }
                }
            )
        }

        ProfileModal.Logout -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                containerColor = SurfaceCard,
                title = { Text("Logout", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "Are you sure you want to sign out of RideMap?",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { activeModal = null }) {
                        Text("Logout", color = AlertRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeModal = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }

        null -> Unit
    }
}

@Composable
private fun ProfileOptionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PrimaryGreen,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Open",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
