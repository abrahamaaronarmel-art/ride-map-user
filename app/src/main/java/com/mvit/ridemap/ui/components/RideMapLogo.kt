package com.mvit.ridemap.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvit.ridemap.ui.theme.PrimaryGreen
import com.mvit.ridemap.ui.theme.SurfaceCard
import com.mvit.ridemap.ui.theme.SurfaceCardBorder
import com.mvit.ridemap.ui.theme.TextPrimary

@Composable
fun RideMapPinMark(
    modifier: Modifier = Modifier,
    color: Color = PrimaryGreen,
    holeColor: Color = SurfaceCard
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Pin silhouette matching attached RIDEMAP logo
        val pinPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.24f, h * 0.08f, w * 0.14f, h * 0.25f, w * 0.14f, h * 0.42f)
            cubicTo(w * 0.14f, h * 0.62f, w * 0.34f, h * 0.78f, w * 0.47f, h * 0.87f)
            lineTo(w * 0.55f, h * 0.87f)
            cubicTo(w * 0.68f, h * 0.78f, w * 0.86f, h * 0.62f, w * 0.86f, h * 0.42f)
            cubicTo(w * 0.86f, h * 0.25f, w * 0.76f, h * 0.08f, w * 0.50f, h * 0.08f)
            close()
        }
        drawPath(path = pinPath, color = color)

        // Base horizontal underline/shadow stroke
        drawLine(
            color = color,
            start = Offset(w * 0.16f, h * 0.90f),
            end = Offset(w * 0.84f, h * 0.90f),
            strokeWidth = h * 0.11f,
            cap = StrokeCap.Round
        )

        // Inner circular cutout
        drawCircle(
            color = holeColor,
            radius = w * 0.19f,
            center = Offset(w * 0.50f, h * 0.42f)
        )
    }
}

@Composable
fun RideMapLogoPill(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceCard
) {
    Surface(
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            RideMapPinMark(
                modifier = Modifier.size(22.dp),
                color = PrimaryGreen,
                holeColor = containerColor
            )
            Spacer(modifier = Modifier.width(8.dp))
            RideMapWordmark(fontSize = 15.sp, rightColor = TextPrimary)
        }
    }
}

@Composable
fun RideMapWordmark(
    fontSize: TextUnit = 15.sp,
    rightColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = PrimaryGreen,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            ) {
                append("RIDE")
            }
            withStyle(
                SpanStyle(
                    color = rightColor,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            ) {
                append("MAP")
            }
        },
        fontSize = fontSize
    )
}
