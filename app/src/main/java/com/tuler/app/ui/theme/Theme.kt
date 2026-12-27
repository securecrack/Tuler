package com.tuler.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val HoneyGold = Color(0xFFFFC933)
val HoneyAmber = Color(0xFFF5B301)
val HiveBackground = Color(0xFF14100A)
val HiveSurface = Color(0xFF211A0E)
val HiveSurfaceAlt = Color(0xFF2E2415)
val HiveInk = Color(0xFFFFF4D6)
val HiveMuted = Color(0xFFD9C79B)

private val TulerColors = darkColorScheme(
    primary = HoneyGold,
    onPrimary = Color(0xFF2B2116),
    primaryContainer = Color(0xFF5C4310),
    onPrimaryContainer = Color(0xFFFFE6A3),
    secondary = HoneyAmber,
    onSecondary = Color(0xFF2B2116),
    background = HiveBackground,
    onBackground = HiveInk,
    surface = HiveSurface,
    onSurface = HiveInk,
    surfaceVariant = HiveSurfaceAlt,
    onSurfaceVariant = HiveMuted,
    outline = Color(0xFF5B4824),
    error = Color(0xFFFF6B6B),
)

private val TulerTypography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
)

@Composable
fun TulerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TulerColors,
        typography = TulerTypography,
        content = content,
    )
}
