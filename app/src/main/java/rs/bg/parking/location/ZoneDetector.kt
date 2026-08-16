package rs.bg.parking.location

import rs.bg.parking.data.ParkingZone

/**
 * Rough Belgrade zone guess from GPS. Official zones follow street lists,
 * so this is only a hint — always check the parking sign.
 */
object ZoneDetector {
    data class LatLng(val lat: Double, val lng: Double)

    data class Suggestion(
        val zone: ParkingZone?,
        val confidenceNote: String,
    )

    fun suggest(lat: Double, lng: Double): Suggestion? {
        if (!isInBelgrade(lat, lng)) return null

        // West of Sava / New Belgrade / Zemun → typically blue (no time limit zones)
        if (lng < 20.430 || (lat in 44.795..44.860 && lng in 20.370..20.435)) {
            return Suggestion(
                zone = ParkingZone.BLUE_HOUR,
                confidenceNote = "Predlog: plava zona (NBG/Zemun). Proveri znak.",
            )
        }

        // Innermost core ≈ red / purple
        if (pointInPolygon(LatLng(lat, lng), RED_CORE)) {
            return Suggestion(
                zone = ParkingZone.RED,
                confidenceNote = "Predlog: crvena zona. U užem centru može i ljubičasta — proveri znak.",
            )
        }

        val inYellow = pointInPolygon(LatLng(lat, lng), YELLOW_RING)
        val inGreen = pointInPolygon(LatLng(lat, lng), GREEN_RING)
        // Rings overlap; do not prefer yellow just because it is checked first.
        return when {
            inYellow && inGreen -> Suggestion(
                zone = null,
                confidenceNote = "Žuta ili zelena zona. Proveri znak na mestu.",
            )
            inYellow -> Suggestion(
                zone = ParkingZone.YELLOW,
                confidenceNote = "Predlog: žuta zona. Proveri znak na mestu.",
            )
            inGreen -> Suggestion(
                zone = ParkingZone.GREEN,
                confidenceNote = "Predlog: zelena zona. Proveri znak na mestu.",
            )
            else -> Suggestion(
                zone = ParkingZone.BLUE_HOUR,
                confidenceNote = "Van poznatog zonskog prstena — predlog plava. Proveri znak.",
            )
        }
    }

    private fun isInBelgrade(lat: Double, lng: Double): Boolean =
        lat in 44.70..44.95 && lng in 20.20..20.65

    private fun pointInPolygon(point: LatLng, polygon: List<LatLng>): Boolean {
        var inside = false
        var j = polygon.lastIndex
        for (i in polygon.indices) {
            val pi = polygon[i]
            val pj = polygon[j]
            val intersect = ((pi.lng > point.lng) != (pj.lng > point.lng)) &&
                (point.lat < (pj.lat - pi.lat) * (point.lng - pi.lng) / (pj.lng - pi.lng + 1e-12) + pi.lat)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    // Approximate polygons around central Belgrade (not official boundaries).
    private val RED_CORE = listOf(
        LatLng(44.8225, 20.4480),
        LatLng(44.8220, 20.4655),
        LatLng(44.8115, 20.4710),
        LatLng(44.8055, 20.4620),
        LatLng(44.8070, 20.4485),
        LatLng(44.8160, 20.4440),
    )

    private val YELLOW_RING = listOf(
        LatLng(44.8300, 20.4380),
        LatLng(44.8290, 20.4800),
        LatLng(44.8020, 20.4900),
        LatLng(44.7920, 20.4680),
        LatLng(44.7950, 20.4380),
        LatLng(44.8120, 20.4300),
    )

    private val GREEN_RING = listOf(
        LatLng(44.8400, 20.4250),
        LatLng(44.8380, 20.5000),
        LatLng(44.7900, 20.5150),
        LatLng(44.7750, 20.4700),
        LatLng(44.7800, 20.4200),
        LatLng(44.8100, 20.4100),
    )
}
