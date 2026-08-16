package rs.bg.parking.data

import androidx.compose.ui.graphics.Color

data class ZoneColors(
    val surface: Color,
    val onSurface: Color,
    val accent: Color,
)

enum class ParkingZone(
    val label: String,
    val shortLabel: String,
    val smsNumber: String,
    val durationHint: String,
    /** SMS ticket price in RSD (Parking Servis, od feb 2025). */
    val priceRsd: Int,
    private val light: ZoneColors,
    private val dark: ZoneColors,
) {
    PURPLE(
        label = "Ljubičasta A",
        shortLabel = "A",
        smsNumber = "9114",
        durationHint = "30 min",
        priceRsd = 120,
        light = ZoneColors(
            surface = Color(0xFFE8D4F2),
            onSurface = Color(0xFF3A1848),
            accent = Color(0xFF8B3AB0),
        ),
        dark = ZoneColors(
            surface = Color(0xFF4A2E58),
            onSurface = Color(0xFFF4E6FA),
            accent = Color(0xFFD4A0EC),
        ),
    ),
    RED(
        label = "Crvena 1",
        shortLabel = "1",
        smsNumber = "9111",
        durationHint = "60 min",
        priceRsd = 80,
        light = ZoneColors(
            surface = Color(0xFFF8D4D0),
            onSurface = Color(0xFF4A1814),
            accent = Color(0xFFC43A32),
        ),
        dark = ZoneColors(
            surface = Color(0xFF5A2C28),
            onSurface = Color(0xFFF8E4E0),
            accent = Color(0xFFF09088),
        ),
    ),
    WHITE(
        label = "Bela B",
        shortLabel = "B",
        smsNumber = "9116",
        durationHint = "120 min",
        priceRsd = 65,
        light = ZoneColors(
            surface = Color(0xFFF2F0EA),
            onSurface = Color(0xFF2A2C32),
            accent = Color(0xFF6A6660),
        ),
        dark = ZoneColors(
            surface = Color(0xFF4A4B50),
            onSurface = Color(0xFFF6F4EE),
            accent = Color(0xFFE8E4DC),
        ),
    ),
    YELLOW(
        label = "Žuta 2",
        shortLabel = "2",
        smsNumber = "9112",
        durationHint = "120 min",
        priceRsd = 65,
        light = ZoneColors(
            surface = Color(0xFFF8E8B8),
            onSurface = Color(0xFF3E3008),
            accent = Color(0xFFC49410),
        ),
        dark = ZoneColors(
            surface = Color(0xFF5A4A20),
            onSurface = Color(0xFFF8F0D4),
            accent = Color(0xFFF0D060),
        ),
    ),
    GREEN(
        label = "Zelena 3",
        shortLabel = "3",
        smsNumber = "9113",
        durationHint = "180 min",
        priceRsd = 55,
        light = ZoneColors(
            surface = Color(0xFFC8E8D0),
            onSurface = Color(0xFF143820),
            accent = Color(0xFF2E8A48),
        ),
        dark = ZoneColors(
            surface = Color(0xFF2E4A34),
            onSurface = Color(0xFFDCF4E4),
            accent = Color(0xFF7EDC94),
        ),
    ),
    BLUE_HOUR(
        label = "Plava sat",
        shortLabel = "P",
        smsNumber = "9119",
        durationHint = "1 sat",
        priceRsd = 45,
        light = ZoneColors(
            surface = Color(0xFFC8DCF0),
            onSurface = Color(0xFF142838),
            accent = Color(0xFF2E6AA8),
        ),
        dark = ZoneColors(
            surface = Color(0xFF2A4058),
            onSurface = Color(0xFFDCECF8),
            accent = Color(0xFF78B8EC),
        ),
    ),
    BLUE_DAY(
        label = "Plava dan",
        shortLabel = "D",
        smsNumber = "9118",
        durationHint = "ceo dan",
        priceRsd = 400,
        light = ZoneColors(
            surface = Color(0xFFB8D0EC),
            onSurface = Color(0xFF102030),
            accent = Color(0xFF1E5088),
        ),
        dark = ZoneColors(
            surface = Color(0xFF243C58),
            onSurface = Color(0xFFD4E8F8),
            accent = Color(0xFF5AA0E0),
        ),
    ),
    ;

    val priceLabel: String get() = "$priceRsd din"

    fun colors(isDark: Boolean): ZoneColors = if (isDark) dark else light

    /** Light-mode aliases kept for call sites that don't need theme. */
    val color: Color get() = light.surface
    val onColor: Color get() = light.onSurface
    val accent: Color get() = light.accent
}
