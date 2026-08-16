package rs.bg.parking.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppTheme(
    val id: String,
    val label: String,
    val blurb: String,
    val swatch: Color,
    val isDark: Boolean,
) {
    Ink(
        id = "ink",
        label = "Ink",
        blurb = "Ugalj sa toplim amberom",
        swatch = Color(0xFFE8A54B),
        isDark = true,
    ),
    Harbor(
        id = "harbor",
        label = "Harbor",
        blurb = "Srednji slate sa seafoam",
        swatch = Color(0xFF5EC4B2),
        isDark = true,
    ),
    Grove(
        id = "grove",
        label = "Grove",
        blurb = "Kadulja sa tamno zelenom",
        swatch = Color(0xFF2F6B45),
        isDark = false,
    ),
    Mist(
        id = "mist",
        label = "Mist",
        blurb = "Svetli sivi plavi",
        swatch = Color(0xFF3D5A73),
        isDark = false,
    ),
    Sand(
        id = "sand",
        label = "Sand",
        blurb = "Topla slonovača, umber",
        swatch = Color(0xFF8A5A32),
        isDark = false,
    );

    val colorScheme: ColorScheme
        get() = when (this) {
            Ink -> darkColorScheme(
                primary = Color(0xFFE8A54B),
                onPrimary = Color(0xFF141210),
                primaryContainer = Color(0xFF3D2E18),
                onPrimaryContainer = Color(0xFFF3D19A),
                secondary = Color(0xFFE8A54B),
                onSecondary = Color(0xFF141210),
                background = Color(0xFF141210),
                onBackground = Color(0xFFF3EBE0),
                surface = Color(0xFF1C1916),
                onSurface = Color(0xFFF3EBE0),
                surfaceVariant = Color(0xFF241F1A),
                onSurfaceVariant = Color(0xFFA89A88),
                error = Color(0xFFE07070),
                onError = Color(0xFF141210),
                outline = Color(0xFF5A5046),
            )
            Harbor -> darkColorScheme(
                primary = Color(0xFF5EC4B2),
                onPrimary = Color(0xFF1A242A),
                primaryContainer = Color(0xFF2A4A48),
                onPrimaryContainer = Color(0xFFA8E6DC),
                secondary = Color(0xFF5EC4B2),
                onSecondary = Color(0xFF1A242A),
                background = Color(0xFF2A3540),
                onBackground = Color(0xFFE7F2F6),
                surface = Color(0xFF33424C),
                onSurface = Color(0xFFE7F2F6),
                surfaceVariant = Color(0xFF3C4D58),
                onSurfaceVariant = Color(0xFFA8C2CC),
                error = Color(0xFFEF8A8A),
                onError = Color(0xFF1A242A),
                outline = Color(0xFF5A7080),
            )
            Grove -> lightColorScheme(
                primary = Color(0xFF2F6B45),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFC5E4CC),
                onPrimaryContainer = Color(0xFF1D2A1F),
                secondary = Color(0xFF2F6B45),
                onSecondary = Color(0xFFFFFFFF),
                background = Color(0xFFE8EFE6),
                onBackground = Color(0xFF1D2A1F),
                surface = Color(0xFFF4F8F2),
                onSurface = Color(0xFF1D2A1F),
                surfaceVariant = Color(0xFFDCE7D8),
                onSurfaceVariant = Color(0xFF5D6D5F),
                error = Color(0xFFB44A4A),
                onError = Color(0xFFFFFFFF),
                outline = Color(0xFFB5C4B4),
            )
            Mist -> lightColorScheme(
                primary = Color(0xFF3D5A73),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFC5D4E0),
                onPrimaryContainer = Color(0xFF1C222B),
                secondary = Color(0xFF3D5A73),
                onSecondary = Color(0xFFFFFFFF),
                background = Color(0xFFF3F4F6),
                onBackground = Color(0xFF1C222B),
                surface = Color(0xFFEBEDF1),
                onSurface = Color(0xFF1C222B),
                surfaceVariant = Color(0xFFE0E4EA),
                onSurfaceVariant = Color(0xFF5A6270),
                error = Color(0xFFB44A4A),
                onError = Color(0xFFFFFFFF),
                outline = Color(0xFFC5CDD8),
            )
            Sand -> lightColorScheme(
                primary = Color(0xFF8A5A32),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE8D4BC),
                onPrimaryContainer = Color(0xFF3A2C1C),
                secondary = Color(0xFF8A5A32),
                onSecondary = Color(0xFFFFFFFF),
                background = Color(0xFFF3EBDD),
                onBackground = Color(0xFF3A2C1C),
                surface = Color(0xFFFAF4EA),
                onSurface = Color(0xFF3A2C1C),
                surfaceVariant = Color(0xFFE6D8C4),
                onSurfaceVariant = Color(0xFF7A6A54),
                error = Color(0xFFB44A4A),
                onError = Color(0xFFFFFFFF),
                outline = Color(0xFFD4C4A8),
            )
        }

    companion object {
        fun fromId(id: String?): AppTheme =
            entries.firstOrNull { it.id == id } ?: Ink
    }
}

val LocalAppTheme = staticCompositionLocalOf { AppTheme.Ink }
