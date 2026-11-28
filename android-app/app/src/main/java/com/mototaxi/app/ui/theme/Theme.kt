package com.mototaxi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PrimaryYellow = Color(0xFFF5C518)
val PrimaryYellowDark = Color(0xFFE5B50A)
val DarkBg = Color(0xFF1A1A1A)
val DarkSurface = Color(0xFF222222)
val LightBg = Color(0xFFF4F5F7)
val CardBg = Color(0xFFFFFFFF)
val TextMain = Color(0xFF1A1A1A)
val TextMuted = Color(0xFF737373)
val BorderGray = Color(0xFFE5E7EB)
val SuccessGreen = Color(0xFF10B981)
val DangerRed = Color(0xFFEF4444)
val WarningAmber = Color(0xFFF59E0B)
val InfoBlue = Color(0xFF3B82F6)

private val MotoTaxiColorScheme = lightColorScheme(
    primary = PrimaryYellow,
    onPrimary = DarkBg,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = DarkBg,
    secondary = DarkBg,
    onSecondary = Color.White,
    background = LightBg,
    onBackground = TextMain,
    surface = CardBg,
    onSurface = TextMain,
    surfaceVariant = Color(0xFFF9FAFB),
    onSurfaceVariant = TextMuted,
    error = DangerRed,
    onError = Color.White,
    outline = BorderGray
)

private val MotoTaxiTypography = Typography(
    headlineLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextMain, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextMain),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMain),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextMain),
    bodyLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextMain),
    bodyMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = TextMuted),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextMain),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
)

@Composable
fun MotoTaxiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MotoTaxiColorScheme,
        typography = MotoTaxiTypography,
        content = content
    )
}
