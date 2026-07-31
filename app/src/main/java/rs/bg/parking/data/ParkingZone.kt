package rs.bg.parking.data

import androidx.compose.ui.graphics.Color

enum class ParkingZone(
    val label: String,
    val shortLabel: String,
    val smsNumber: String,
    val durationHint: String,
    /** Soft surface tint for buttons/badges. */
    val color: Color,
    /** Text/icons on [color]. */
    val onColor: Color,
    /** Narrow accent (strip / border) — muted zone identity. */
    val accent: Color,
) {
    PURPLE(
        label = "Ljubičasta A",
        shortLabel = "A",
        smsNumber = "9114",
        durationHint = "30 min",
        color = Color(0xFFECE6EE),
        onColor = Color(0xFF3D2F42),
        accent = Color(0xFF7A5F82),
    ),
    RED(
        label = "Crvena 1",
        shortLabel = "1",
        smsNumber = "9111",
        durationHint = "60 min",
        color = Color(0xFFF1E8E7),
        onColor = Color(0xFF4A3331),
        accent = Color(0xFFA05C56),
    ),
    WHITE(
        label = "Bela B",
        shortLabel = "B",
        smsNumber = "9116",
        durationHint = "120 min",
        color = Color(0xFFF4F3F0),
        onColor = Color(0xFF2C3038),
        accent = Color(0xFF8E8A82),
    ),
    YELLOW(
        label = "Žuta 2",
        shortLabel = "2",
        smsNumber = "9112",
        durationHint = "120 min",
        color = Color(0xFFF3EEE3),
        onColor = Color(0xFF433A28),
        accent = Color(0xFFB8974E),
    ),
    GREEN(
        label = "Zelena 3",
        shortLabel = "3",
        smsNumber = "9113",
        durationHint = "180 min",
        color = Color(0xFFE6EBE7),
        onColor = Color(0xFF2F3A32),
        accent = Color(0xFF5F7A63),
    ),
    BLUE_HOUR(
        label = "Plava sat",
        shortLabel = "P",
        smsNumber = "9119",
        durationHint = "1 sat",
        color = Color(0xFFE5EAF0),
        onColor = Color(0xFF2A3440),
        accent = Color(0xFF5A7390),
    ),
    BLUE_DAY(
        label = "Plava dan",
        shortLabel = "D",
        smsNumber = "9118",
        durationHint = "ceo dan",
        color = Color(0xFFE0E6ED),
        onColor = Color(0xFF243040),
        accent = Color(0xFF4A6582),
    ),
}
