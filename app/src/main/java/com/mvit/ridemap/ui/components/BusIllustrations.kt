package com.mvit.ridemap.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.mvit.ridemap.data.BusThumbnailType
import com.mvit.ridemap.ui.theme.BusTreeGreen
import com.mvit.ridemap.ui.theme.BusWhiteBody
import com.mvit.ridemap.ui.theme.BusWhiteShade
import com.mvit.ridemap.ui.theme.BusWindowDark
import com.mvit.ridemap.ui.theme.BusYellowBody
import com.mvit.ridemap.ui.theme.BusYellowShade
import com.mvit.ridemap.ui.theme.PosterBusYellow
import com.mvit.ridemap.ui.theme.PosterBusYellowDark
import com.mvit.ridemap.ui.theme.PosterHeadingBlue
import com.mvit.ridemap.ui.theme.PrimaryGreen

@Composable
fun BusThumbnail(
    type: BusThumbnailType,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.clip(RoundedCornerShape(10.dp))
    ) {
        val w = size.width
        val h = size.height

        // Background sky & campus trees (matching screenshot thumbnails)
        drawRect(color = Color(0xFFB5C5CC))
        drawRect(
            color = Color(0xFF4A5358),
            topLeft = Offset(0f, h * 0.72f),
            size = Size(w, h * 0.28f)
        )
        drawCircle(color = BusTreeGreen, radius = w * 0.26f, center = Offset(w * 0.14f, h * 0.22f))
        drawCircle(color = Color(0xFF4B663D), radius = w * 0.22f, center = Offset(w * 0.86f, h * 0.20f))

        when (type) {
            BusThumbnailType.YellowFront, BusThumbnailType.YellowFrontAlt -> {
                // Front-facing yellow college bus
                drawRoundRect(
                    color = BusYellowBody,
                    topLeft = Offset(w * 0.16f, h * 0.12f),
                    size = Size(w * 0.68f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                // Roof cap
                drawRoundRect(
                    color = if (type == BusThumbnailType.YellowFront) BusYellowShade else Color(0xFFDDE3E7),
                    topLeft = Offset(w * 0.20f, h * 0.10f),
                    size = Size(w * 0.60f, h * 0.09f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Windshield
                drawRoundRect(
                    color = BusWindowDark,
                    topLeft = Offset(w * 0.22f, h * 0.24f),
                    size = Size(w * 0.56f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Windshield reflection line
                drawLine(
                    color = Color(0xFF5D727E),
                    start = Offset(w * 0.28f, h * 0.46f),
                    end = Offset(w * 0.44f, h * 0.28f),
                    strokeWidth = w * 0.04f
                )
                // Route board
                drawRoundRect(
                    color = Color(0xFFF3F6F4),
                    topLeft = Offset(w * 0.29f, h * 0.55f),
                    size = Size(w * 0.42f, h * 0.08f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                // Grille
                drawRoundRect(
                    color = Color(0xFF2B353B),
                    topLeft = Offset(w * 0.30f, h * 0.66f),
                    size = Size(w * 0.40f, h * 0.10f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // Headlights
                drawCircle(color = Color(0xFFF7F2D0), radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.72f))
                drawCircle(color = Color(0xFFF7F2D0), radius = w * 0.055f, center = Offset(w * 0.76f, h * 0.72f))
                // Wheels
                drawRoundRect(
                    color = Color(0xFF1A2024),
                    topLeft = Offset(w * 0.20f, h * 0.80f),
                    size = Size(w * 0.12f, h * 0.11f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = Color(0xFF1A2024),
                    topLeft = Offset(w * 0.68f, h * 0.80f),
                    size = Size(w * 0.12f, h * 0.11f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            BusThumbnailType.WhiteGreenCoach, BusThumbnailType.WhiteCoach -> {
                // 3/4 view white coach bus
                val bodyPath = Path().apply {
                    moveTo(w * 0.08f, h * 0.30f)
                    lineTo(w * 0.54f, h * 0.18f)
                    lineTo(w * 0.90f, h * 0.26f)
                    lineTo(w * 0.90f, h * 0.76f)
                    lineTo(w * 0.46f, h * 0.84f)
                    lineTo(w * 0.08f, h * 0.72f)
                    close()
                }
                drawPath(path = bodyPath, color = BusWhiteBody)

                // Front panel shading
                val frontPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.20f)
                    lineTo(w * 0.90f, h * 0.26f)
                    lineTo(w * 0.90f, h * 0.76f)
                    lineTo(w * 0.48f, h * 0.84f)
                    close()
                }
                drawPath(path = frontPath, color = BusWhiteShade)

                // Accent stripe on white-green coach
                if (type == BusThumbnailType.WhiteGreenCoach) {
                    val stripePath = Path().apply {
                        moveTo(w * 0.08f, h * 0.56f)
                        lineTo(w * 0.48f, h * 0.60f)
                        lineTo(w * 0.48f, h * 0.67f)
                        lineTo(w * 0.08f, h * 0.62f)
                        close()
                    }
                    drawPath(path = stripePath, color = PrimaryGreen)
                }

                // Side windows
                drawRoundRect(
                    color = BusWindowDark,
                    topLeft = Offset(w * 0.12f, h * 0.35f),
                    size = Size(w * 0.30f, h * 0.17f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // Front windshield
                val windPath = Path().apply {
                    moveTo(w * 0.52f, h * 0.29f)
                    lineTo(w * 0.86f, h * 0.32f)
                    lineTo(w * 0.86f, h * 0.54f)
                    lineTo(w * 0.52f, h * 0.56f)
                    close()
                }
                drawPath(path = windPath, color = BusWindowDark)
                // Grille & headlights
                drawRect(
                    color = Color(0xFF283238),
                    topLeft = Offset(w * 0.56f, h * 0.66f),
                    size = Size(w * 0.26f, h * 0.09f)
                )
                // Wheels
                drawCircle(color = Color(0xFF1A2024), radius = w * 0.08f, center = Offset(w * 0.22f, h * 0.77f))
                drawCircle(color = Color(0xFF1A2024), radius = w * 0.08f, center = Offset(w * 0.44f, h * 0.81f))
                drawCircle(color = Color(0xFF1A2024), radius = w * 0.065f, center = Offset(w * 0.80f, h * 0.78f))
            }
        }
    }
}

@Composable
fun PosterYellowBus(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Main bus body
        drawRoundRect(
            color = PosterBusYellow,
            topLeft = Offset(w * 0.02f, h * 0.14f),
            size = Size(w * 0.96f, h * 0.66f),
            cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
        )
        // Lower shade strip
        drawRect(
            color = PosterBusYellowDark,
            topLeft = Offset(w * 0.02f, h * 0.58f),
            size = Size(w * 0.96f, h * 0.10f)
        )
        // Black chassis line
        drawRect(
            color = Color(0xFF263036),
            topLeft = Offset(w * 0.02f, h * 0.72f),
            size = Size(w * 0.96f, h * 0.08f)
        )
        // Windows row
        val winCount = 7
        val startX = w * 0.06f
        val gap = w * 0.02f
        val winW = (w * 0.88f - gap * (winCount - 1)) / winCount
        for (i in 0 until winCount) {
            drawRoundRect(
                color = Color(0xFF2E3A42),
                topLeft = Offset(startX + i * (winW + gap), h * 0.24f),
                size = Size(winW, h * 0.26f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        // Wheels
        val wheelPositions = listOf(w * 0.22f, w * 0.76f)
        wheelPositions.forEach { cx ->
            drawCircle(color = Color(0xFF1E262B), radius = h * 0.16f, center = Offset(cx, h * 0.80f))
            drawCircle(color = Color(0xFFD5DDE2), radius = h * 0.075f, center = Offset(cx, h * 0.80f))
        }
    }
}

@Composable
fun MiniGreenBusIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = PrimaryGreen,
            topLeft = Offset(w * 0.10f, h * 0.10f),
            size = Size(w * 0.80f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        drawRoundRect(
            color = Color(0xFFD9F0B8),
            topLeft = Offset(w * 0.20f, h * 0.24f),
            size = Size(w * 0.60f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(color = Color(0xFFFFFFFF), radius = w * 0.07f, center = Offset(w * 0.28f, h * 0.68f))
        drawCircle(color = Color(0xFFFFFFFF), radius = w * 0.07f, center = Offset(w * 0.72f, h * 0.68f))
        drawRect(
            color = Color(0xFF2B3D1B),
            topLeft = Offset(w * 0.18f, h * 0.82f),
            size = Size(w * 0.18f, h * 0.12f)
        )
        drawRect(
            color = Color(0xFF2B3D1B),
            topLeft = Offset(w * 0.64f, h * 0.82f),
            size = Size(w * 0.18f, h * 0.12f)
        )
    }
}

@Composable
fun MvitEmblemBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = Color(0xFF235C36), radius = r, center = c)
        drawCircle(color = Color(0xFFF4F7F5), radius = r * 0.76f, center = c)
        drawCircle(color = PosterHeadingBlue, radius = r * 0.56f, center = c)
        drawCircle(color = PosterBusYellow, radius = r * 0.28f, center = c)
    }
}

@Composable
fun ProfileCardMapPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lineColor = Color(0xFF34434D).copy(alpha = 0.55f)

        // Subtle tilted grid lines on the right side matching Profile screenshot
        for (i in 0..5) {
            val x = w * (0.28f + i * 0.14f)
            drawLine(lineColor, Offset(x, 0f), Offset(x - w * 0.18f, h), strokeWidth = 1.5f)
        }
        for (i in 0..4) {
            val y = h * (0.14f + i * 0.22f)
            drawLine(lineColor, Offset(w * 0.22f, y), Offset(w, y - h * 0.10f), strokeWidth = 1.5f)
        }

        // Dashed path leading to pin
        val route = Path().apply {
            moveTo(w * 0.34f, h * 0.66f)
            quadraticTo(w * 0.66f, h * 0.58f, w * 0.98f, h * 0.80f)
        }
        drawPath(
            path = route,
            color = Color(0xFF6B7F8B).copy(alpha = 0.65f),
            style = Stroke(
                width = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
            )
        )

        // Small flat olive-green bus silhouette
        val bx = w * 0.68f
        val by = h * 0.44f
        drawRoundRect(
            color = PrimaryGreen.copy(alpha = 0.78f),
            topLeft = Offset(bx, by),
            size = Size(w * 0.20f, h * 0.16f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(
            color = Color(0xFF1D272E),
            topLeft = Offset(bx + w * 0.025f, by + h * 0.03f),
            size = Size(w * 0.15f, h * 0.055f)
        )
        drawCircle(color = Color(0xFF1D272E), radius = h * 0.03f, center = Offset(bx + w * 0.05f, by + h * 0.16f))
        drawCircle(color = Color(0xFF1D272E), radius = h * 0.03f, center = Offset(bx + w * 0.15f, by + h * 0.16f))

        // Small green pin above right
        val px = w * 0.89f
        val py = h * 0.28f
        val pin = Path().apply {
            moveTo(px, py + h * 0.11f)
            cubicTo(px - w * 0.045f, py + h * 0.05f, px - w * 0.045f, py - h * 0.03f, px, py - h * 0.03f)
            cubicTo(px + w * 0.045f, py - h * 0.03f, px + w * 0.045f, py + h * 0.05f, px, py + h * 0.11f)
            close()
        }
        drawPath(pin, color = PrimaryGreen.copy(alpha = 0.8f))
        drawCircle(color = Color(0xFF212B32), radius = w * 0.015f, center = Offset(px, py + h * 0.02f))
    }
}
