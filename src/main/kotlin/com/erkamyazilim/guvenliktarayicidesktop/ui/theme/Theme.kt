package com.erkamyazilim.guvenliktarayicidesktop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BackgroundDark = Color(0xFF0B1014)
val SurfaceDark = Color(0xFF10171C)
val SurfaceDarkAlt = Color(0xFF151D22)
val BorderDark = Color(0xFF1E2A30)
val BorderDarkStrong = Color(0xFF2A3940)
val AccentTeal = Color(0xFF2DD4BF)
val AccentTealSoft = Color(0x262DD4BF)
val WarningAmber = Color(0xFFFBBF24)
val WarningAmberSoft = Color(0x26FBBF24)
val DangerRed = Color(0xFFF87171)
val DangerRedSoft = Color(0x26F87171)
val TextPrimary = Color(0xFFE7EEF0)
val TextSecondary = Color(0xFF8A9BA3)
val TextTertiary = Color(0xFF55666E)
val TextQuaternary = Color(0xFF4E5E66)

private val DarkColors = darkColorScheme(
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceDarkAlt,
    primary = AccentTeal,
    onPrimary = BackgroundDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderDark,
    error = DangerRed
)

@Composable
fun GuvenlikTarayiciTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
