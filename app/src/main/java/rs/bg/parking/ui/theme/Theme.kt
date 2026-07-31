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

private val Ink = Color(0xFF1C222B)
private val Mist = Color(0xFFF3F4F6)
private val Stone = Color(0xFFE8EAEE)
private val Slate = Color(0xFF5A6270)
private val Accent = Color(0xFF3D5A73)

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Mist,
    secondary = Accent,
    onSecondary = Mist,
    background = Mist,
    onBackground = Ink,
    surface = Color(0xFFEBEDF1),
    onSurface = Ink,
    surfaceVariant = Stone,
    onSurfaceVariant = Slate,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC5CDD8),
    onPrimary = Color(0xFF14181F),
    secondary = Color(0xFF8FA8BC),
    onSecondary = Color(0xFF14181F),
    background = Color(0xFF12151A),
    onBackground = Color(0xFFE8EAEE),
    surface = Color(0xFF1A1F27),
    onSurface = Color(0xFFE8EAEE),
    surfaceVariant = Color(0xFF262C36),
    onSurfaceVariant = Color(0xFFA8B0BC),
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
