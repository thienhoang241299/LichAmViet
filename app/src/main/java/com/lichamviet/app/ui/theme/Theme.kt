package com.lichamviet.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CrimsonPrimary = Color(0xFFB3261E)
val CrimsonDark = Color(0xFF8C1D18)
val GoldAccent = Color(0xFFC88A04)
val JadeGood = Color(0xFF1B6B52)
val JadeGoodBg = Color(0xFFE6F4EE)
val SlateBad = Color(0xFF5C626E)
val SlateBadBg = Color(0xFFECEEF2)
val PaperBg = Color(0xFFFAF6F0)
val CardBg = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE7DFD5)
val InkText = Color(0xFF1E1B18)
val MutedText = Color(0xFF6B625A)
val AlertAmber = Color(0xFF9A5B00)
val AlertAmberBg = Color(0xFFFFF3DC)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDECEA),
    onPrimaryContainer = CrimsonDark,
    secondary = JadeGood,
    onSecondary = Color.White,
    secondaryContainer = JadeGoodBg,
    onSecondaryContainer = JadeGood,
    tertiary = GoldAccent,
    background = PaperBg,
    onBackground = InkText,
    surface = CardBg,
    onSurface = InkText,
    surfaceVariant = Color(0xFFF2ECE4),
    onSurfaceVariant = MutedText,
    outline = SoftBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFF2B8B5),
    onPrimary = Color(0xFF601410),
    primaryContainer = Color(0xFF8C1D18),
    onPrimaryContainer = Color(0xFFF9DEDC),
    secondary = Color(0xFF7FD4B5),
    onSecondary = Color(0xFF003828),
    secondaryContainer = Color(0xFF144D3B),
    onSecondaryContainer = Color(0xFFBCEBD8),
    tertiary = Color(0xFFEAC15B),
    background = Color(0xFF181512),
    onBackground = Color(0xFFEDE6DE),
    surface = Color(0xFF231F1B),
    onSurface = Color(0xFFEDE6DE),
    surfaceVariant = Color(0xFF302A24),
    onSurfaceVariant = Color(0xFFC2B7AC),
    outline = Color(0xFF473F37)
)

@Composable
fun LichAmVietTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
