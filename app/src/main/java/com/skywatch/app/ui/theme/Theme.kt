package com.skywatch.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Night = Color(0xFF080B18)
val SurfaceNight = Color(0xFF111629)
val SurfaceLift = Color(0xFF19213A)
val Violet = Color(0xFFAA8BFF)
val Teal = Color(0xFF5DE0D0)
val Muted = Color(0xFF9AA5C0)

private val Colors = darkColorScheme(
    primary = Violet, secondary = Teal, background = Night, surface = SurfaceNight,
    onPrimary = Night, onSecondary = Night, onBackground = Color(0xFFF3F4FA),
    onSurface = Color(0xFFF3F4FA), surfaceVariant = SurfaceLift, onSurfaceVariant = Muted,
)

@Composable
fun SkyWatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
