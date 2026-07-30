package rs.bg.parking.data

import androidx.compose.ui.graphics.Color

enum class ParkingZone(
    val label: String,
    val shortLabel: String,
    val smsNumber: String,
    val durationHint: String,
    val color: Color,
    val onColor: Color,
) {
    PURPLE(
        label = "Ljubičasta A",
        shortLabel = "A",
        smsNumber = "9114",
        durationHint = "30 min",
        color = Color(0xFF7B2D8E),
        onColor = Color.White,
    ),
    RED(
        label = "Crvena 1",
        shortLabel = "1",
        smsNumber = "9111",
        durationHint = "60 min",
        color = Color(0xFFC62828),
        onColor = Color.White,
    ),
    WHITE(
        label = "Bela B",
        shortLabel = "B",
        smsNumber = "9116",
        durationHint = "120 min",
        color = Color(0xFFF5F5F5),
        onColor = Color(0xFF1A2332),
    ),
    YELLOW(
        label = "Žuta 2",
        shortLabel = "2",
        smsNumber = "9112",
        durationHint = "120 min",
        color = Color(0xFFF9A825),
        onColor = Color(0xFF1A2332),
    ),
    GREEN(
        label = "Zelena 3",
        shortLabel = "3",
        smsNumber = "9113",
        durationHint = "180 min",
        color = Color(0xFF2E7D32),
        onColor = Color.White,
    ),
    BLUE_HOUR(
        label = "Plava sat",
        shortLabel = "P",
        smsNumber = "9119",
        durationHint = "1 sat",
        color = Color(0xFF1565C0),
        onColor = Color.White,
    ),
    BLUE_DAY(
        label = "Plava dan",
        shortLabel = "D",
        smsNumber = "9118",
        durationHint = "ceo dan",
        color = Color(0xFF0D47A1),
        onColor = Color.White,
    ),
}
