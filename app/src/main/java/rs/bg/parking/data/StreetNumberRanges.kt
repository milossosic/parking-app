package rs.bg.parking.data

/**
 * Parses Parking Servis street labels like:
 * - FRANCUSKA (1-7 2-4)
 * - DIVČIBARSKA (5-9 8-12)
 * - RESAVSKA (34A-40G)
 * - TERAZIJE
 * and checks whether a house number belongs to that segment.
 */
object StreetNumberRanges {
    data class Parsed(
        val baseName: String,
        val odds: IntRange?,
        val evens: IntRange?,
        val anyRange: IntRange?,
        val hasUnparsedNumbers: Boolean,
    )

    private val rangeRegex = Regex("""(\d+)[A-Za-z]?\s*-\s*(\d+)[A-Za-z]?""")

    fun parse(streetLabel: String): Parsed {
        val base = streetLabel.replace(Regex("\\([^)]*\\)"), " ").trim()
        val paren = Regex("\\(([^)]*)\\)").find(streetLabel)?.groupValues?.get(1)?.trim().orEmpty()
        if (paren.isBlank()) {
            return Parsed(base, null, null, null, hasUnparsedNumbers = false)
        }

        val ranges = rangeRegex
            .findAll(paren)
            .map { it.groupValues[1].toInt() to it.groupValues[2].toInt() }
            .toList()

        val hasDigits = paren.any { it.isDigit() }

        return when (ranges.size) {
            0 -> Parsed(base, null, null, null, hasUnparsedNumbers = hasDigits)
            1 -> {
                val (a, b) = ranges[0]
                val range = minOf(a, b)..maxOf(a, b)
                Parsed(base, range, range, range, hasUnparsedNumbers = false)
            }
            else -> {
                val (o1, o2) = ranges[0]
                val (e1, e2) = ranges[1]
                Parsed(
                    baseName = base,
                    odds = minOf(o1, o2)..maxOf(o1, o2),
                    evens = minOf(e1, e2)..maxOf(e1, e2),
                    anyRange = null,
                    hasUnparsedNumbers = false,
                )
            }
        }
    }

    fun containsHouse(streetLabel: String, house: Int): Boolean {
        val parsed = parse(streetLabel)
        if (house % 2 == 0) {
            parsed.evens?.let { return house in it }
        } else {
            parsed.odds?.let { return house in it }
        }
        parsed.anyRange?.let { return house in it }
        // Parentheses with numbers we couldn't parse → don't claim membership.
        if (parsed.hasUnparsedNumbers) return false
        // No numeric range on this PS row — whole-street match.
        return true
    }
}
