package rs.bg.parking.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A2332),
    onPrimary = Color(0xFFF2EFE8),
    secondary = Color(0xFFE8B931),
    onSecondary = Color(0xFF1A2332),
    background = Color(0xFFF2EFE8),
    onBackground = Color(0xFF1A2332),
    surface = Color(0xFFE8E4DA),
    onSurface = Color(0xFF1A2332),
    surfaceVariant = Color(0xFFD9D3C5),
    onSurfaceVariant = Color(0xFF3D4554),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE8B931),
    onPrimary = Color(0xFF1A2332),
    secondary = Color(0xFFE8B931),
    onSecondary = Color(0xFF1A2332),
    background = Color(0xFF121820),
    onBackground = Color(0xFFF2EFE8),
    surface = Color(0xFF1A2332),
    onSurface = Color(0xFFF2EFE8),
    surfaceVariant = Color(0xFF2A3444),
    onSurfaceVariant = Color(0xFFC8C2B6),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.4.sp,
    ),
)

@Composable
fun ParkingTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
