package com.mvit.ridemap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RideMapColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = PrimaryGreenDarkText,
    secondary = PrimaryGreenMuted,
    onSecondary = PrimaryGreenDarkText,
    background = BgDarkBottom,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceCardBorder,
    error = AlertRed,
    onError = TextPrimary
)

@Composable
fun RideMapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RideMapColorScheme,
        content = content
    )
}
