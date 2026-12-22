package com.mvit.ridemap.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvit.ridemap.data.BoardPoster
import com.mvit.ridemap.data.RideMapBoardData
import com.mvit.ridemap.ui.components.MiniGreenBusIcon
import com.mvit.ridemap.ui.components.MvitEmblemBadge
import com.mvit.ridemap.ui.components.PosterYellowBus
import com.mvit.ridemap.ui.components.RideMapPinMark
import com.mvit.ridemap.ui.components.RideMapTopBar
import com.mvit.ridemap.ui.components.RideMapWordmark
import com.mvit.ridemap.ui.components.TopBarActionType
import com.mvit.ridemap.ui.theme.BgDarkBottom
import com.mvit.ridemap.ui.theme.BgDarkTop
import com.mvit.ridemap.ui.theme.GreenIconCircleBg
import com.mvit.ridemap.ui.theme.PosterBadgeBorder
import com.mvit.ridemap.ui.theme.PosterBadgeGreen
import com.mvit.ridemap.ui.theme.PosterBg
import com.mvit.ridemap.ui.theme.PosterHeadingBlue
import com.mvit.ridemap.ui.theme.PosterHeadingRed
import com.mvit.ridemap.ui.theme.PosterStripeGreen
import com.mvit.ridemap.ui.theme.PosterTextDark
import com.mvit.ridemap.ui.theme.PrimaryGreen
import com.mvit.ridemap.ui.theme.PrimaryGreenBorder
import com.mvit.ridemap.ui.theme.PrimaryGreenDarkText
import com.mvit.ridemap.ui.theme.SurfaceCard
import com.mvit.ridemap.ui.theme.SurfaceCardBorder
import com.mvit.ridemap.ui.theme.SurfaceSelectedBg
import com.mvit.ridemap.ui.theme.TextPrimary
import com.mvit.ridemap.ui.theme.TextSecondary

@Composable
fun BoardScreen(
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun openDialer() {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919840000000"))
        context.startActivity(intent)
    }

    fun openSms() {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:+919840000000"))
        context.startActivity(intent)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDarkTop, BgDarkBottom)))
            .statusBarsPadding()
    ) {
        RideMapTopBar(
            actionType = TopBarActionType.BellCircleRed,
            onActionClick = onNotificationsClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Board",
                    color = TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            // Summary & Bus Incharge contact card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, SurfaceCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Last Updated Jan 12, 2026, 4:23 PM",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Contact Bus Incharge to update Bus List",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { openDialer() },
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryGreen
                        ) {
                            Text(
                                text = "Contact",
                                color = PrimaryGreenDarkText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        // Inner Bus Incharge row with flat green border
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceSelectedBg,
                            border = BorderStroke(1.dp, PrimaryGreenBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "Bus Incharge",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ramesh K. (Bus Incharge)",
                                        color = TextPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Transport Department",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(GreenIconCircleBg)
                                            .clickable { openDialer() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = "Call",
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(GreenIconCircleBg)
                                            .clickable { openSms() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ChatBubble,
                                            contentDescription = "Message",
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Light-background official notice board poster cards
            items(RideMapBoardData.boardPosters, key = { it.id }) { poster ->
                BoardPosterCard(poster = poster)
            }
        }
    }
}

@Composable
private fun BoardPosterCard(poster: BoardPoster) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            shape = RoundedCornerShape(12.dp),
            color = PosterBg
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header stripe top accent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(PosterStripeGreen)
                )

                // Title row: mini bus + emblem + heading + date pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniGreenBusIcon(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    MvitEmblemBadge(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        modifier = Modifier.weight(1f),
                        text = buildAnnotatedString {
                            if (poster.headingPrefix != null) {
                                withStyle(
                                    SpanStyle(
                                        color = PosterHeadingRed,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append("${poster.headingPrefix} ")
                                }
                            }
                            withStyle(
                                SpanStyle(
                                    color = if (poster.isRedHeading) PosterHeadingRed else PosterHeadingBlue,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append(poster.heading)
                            }
                        },
                        maxLines = 1
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PosterBadgeGreen,
                        border = BorderStroke(1.dp, PosterBadgeBorder)
                    ) {
                        Text(
                            text = poster.date,
                            color = PosterTextDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Route entries
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    poster.entries.forEach { entry ->
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = PosterTextDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append("${entry.number} - ")
                                }
                                withStyle(
                                    SpanStyle(
                                        color = PosterHeadingRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(entry.title)
                                }
                                withStyle(
                                    SpanStyle(
                                        color = PosterTextDark,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append("  – ${entry.stops}")
                                }
                            },
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Poster bottom banner with RideMap branding + yellow bus + time badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.width(110.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RideMapPinMark(
                                modifier = Modifier.size(16.dp),
                                color = PosterStripeGreen,
                                holeColor = PosterBg
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            RideMapWordmark(
                                fontSize = 11.5.sp,
                                rightColor = PosterTextDark
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(PosterStripeGreen, RoundedCornerShape(3.dp))
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    PosterYellowBus(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PosterBadgeGreen,
                        border = BorderStroke(1.dp, PosterBadgeBorder)
                    ) {
                        Text(
                            text = poster.departureTime,
                            color = PosterTextDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
