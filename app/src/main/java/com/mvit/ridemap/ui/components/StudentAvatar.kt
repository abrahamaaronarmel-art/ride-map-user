package com.mvit.ridemap.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun StudentAvatar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clip(CircleShape)) {
        val w = size.width
        val h = size.height

        // Clean soft background matching Profile screenshot
        drawRect(color = Color(0xFFE7ECEF))

        val ink = Color(0xFF202A30)
        val skin = Color(0xFFF3C59B)
        val capSlate = Color(0xFF6B7F8D)
        val capDark = Color(0xFF4F626F)
        val backpack = Color(0xFF7B8E9B)

        // Backpack shoulders
        drawRoundRect(
            color = backpack,
            topLeft = Offset(w * 0.19f, h * 0.66f),
            size = Size(w * 0.62f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            color = ink,
            topLeft = Offset(w * 0.19f, h * 0.66f),
            size = Size(w * 0.62f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.03f)
        )

        // White T-shirt torso
        val shirt = Path().apply {
            moveTo(w * 0.24f, h * 0.72f)
            quadraticTo(w * 0.50f, h * 0.66f, w * 0.76f, h * 0.72f)
            lineTo(w * 0.78f, h)
            lineTo(w * 0.22f, h)
            close()
        }
        drawPath(shirt, color = Color(0xFFF7F9FA))
        drawPath(shirt, color = ink, style = Stroke(width = w * 0.03f))

        // Backpack straps
        drawLine(ink, Offset(w * 0.33f, h * 0.70f), Offset(w * 0.31f, h), strokeWidth = w * 0.06f)
        drawLine(capDark, Offset(w * 0.33f, h * 0.70f), Offset(w * 0.31f, h), strokeWidth = w * 0.03f)
        drawLine(ink, Offset(w * 0.67f, h * 0.70f), Offset(w * 0.69f, h), strokeWidth = w * 0.06f)
        drawLine(capDark, Offset(w * 0.67f, h * 0.70f), Offset(w * 0.69f, h), strokeWidth = w * 0.03f)

        // Neck
        drawRect(color = skin, topLeft = Offset(w * 0.43f, h * 0.62f), size = Size(w * 0.14f, h * 0.10f))

        // Ears
        drawCircle(color = skin, radius = w * 0.06f, center = Offset(w * 0.29f, h * 0.48f))
        drawCircle(color = ink, radius = w * 0.06f, center = Offset(w * 0.29f, h * 0.48f), style = Stroke(w * 0.025f))
        drawCircle(color = skin, radius = w * 0.06f, center = Offset(w * 0.71f, h * 0.48f))
        drawCircle(color = ink, radius = w * 0.06f, center = Offset(w * 0.71f, h * 0.48f), style = Stroke(w * 0.025f))

        // Head
        drawRoundRect(
            color = skin,
            topLeft = Offset(w * 0.30f, h * 0.30f),
            size = Size(w * 0.40f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            color = ink,
            topLeft = Offset(w * 0.30f, h * 0.30f),
            size = Size(w * 0.40f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.03f)
        )

        // Eyes & smile
        drawCircle(color = ink, radius = w * 0.024f, center = Offset(w * 0.42f, h * 0.47f))
        drawCircle(color = ink, radius = w * 0.024f, center = Offset(w * 0.58f, h * 0.47f))
        val smile = Path().apply {
            moveTo(w * 0.43f, h * 0.55f)
            quadraticTo(w * 0.50f, h * 0.60f, w * 0.57f, h * 0.55f)
        }
        drawPath(smile, color = ink, style = Stroke(width = w * 0.026f, cap = StrokeCap.Round))

        // Hair fringe under cap
        drawRect(color = ink, topLeft = Offset(w * 0.30f, h * 0.34f), size = Size(w * 0.05f, h * 0.08f))
        drawRect(color = ink, topLeft = Offset(w * 0.65f, h * 0.34f), size = Size(w * 0.05f, h * 0.08f))

        // Cap crown
        val capPath = Path().apply {
            moveTo(w * 0.28f, h * 0.36f)
            cubicTo(w * 0.28f, h * 0.16f, w * 0.72f, h * 0.16f, w * 0.72f, h * 0.36f)
            close()
        }
        drawPath(capPath, color = capSlate)
        drawPath(capPath, color = ink, style = Stroke(width = w * 0.03f))

        // Cap brim
        drawRoundRect(
            color = capDark,
            topLeft = Offset(w * 0.34f, h * 0.31f),
            size = Size(w * 0.52f, h * 0.065f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = ink,
            topLeft = Offset(w * 0.34f, h * 0.31f),
            size = Size(w * 0.52f, h * 0.065f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(width = w * 0.026f)
        )
    }
}
