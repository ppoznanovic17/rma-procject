package rs.edu.raf.rma.presentation.common

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val ShowtimeBackground = Color(0xFF0D1421)
val ShowtimeCard = Color(0xFF1A2332)
val ShowtimeAccentRed = Color(0xFFE53935)
val ShowtimeMuted = Color(0xFF8B95A5)

val ShowtimeColorScheme = darkColorScheme(
    primary = ShowtimeAccentRed,
    onPrimary = Color.White,
    background = ShowtimeBackground,
    onBackground = Color.White,
    surface = ShowtimeCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF252F3F),
    onSurfaceVariant = ShowtimeMuted,
    outline = ShowtimeMuted,
)
