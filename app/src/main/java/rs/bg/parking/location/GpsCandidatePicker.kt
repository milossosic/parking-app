package rs.bg.parking.location

import rs.bg.parking.data.ParkingZone
import rs.bg.parking.data.StreetMatch
import rs.bg.parking.data.StreetZoneIndex

data class GpsStreetResolve(
    val geocodedStreet: String,
    val match: StreetMatch?,
    val source: String,
    val ambiguousZones: List<ParkingZone> = emptyList(),
) {
    val isAmbiguous: Boolean get() = match == null && ambiguousZones.isNotEmpty()
}

/**
 * Picks a Parking Servis street/zone from geocoded name+house candidates.
 *
 * Without a house number, streets that change zone along their length are not
 * guessed (first-alphabetical segment is usually the downtown yellow/red row).
 * Nominatim amenity house numbers are not applied to a different geocoder street.
 */
object GpsCandidatePicker {
    data class Candidate(
        val name: String,
        val house: Int?,
        val source: String,
        val fromAmenity: Boolean = false,
    ) {
        override fun equals(other: Any?): Boolean {
            if (other !is Candidate) return false
            return StreetZoneIndex.normalize(name) == StreetZoneIndex.normalize(other.name) &&
                house == other.house
        }

        override fun hashCode(): Int =
            31 * StreetZoneIndex.normalize(name).hashCode() + (house ?: 0)
    }

    private const val MIN_ACCEPT_SCORE = 85

    fun pick(
        streetIndex: StreetZoneIndex,
        candidates: Collection<Candidate>,
    ): GpsStreetResolve? {
        val scoped = scopeHouses(candidates)
        var best: GpsStreetResolve? = null
        var bestScore = 0
        var ambiguousStreet: String? = null
        var ambiguousZones: List<ParkingZone> = emptyList()

        for (c in scoped) {
            if (c.house == null && streetIndex.hasConflictingZones(c.name)) {
                if (ambiguousStreet == null) {
                    ambiguousStreet = c.name
                    ambiguousZones = streetIndex.zonesFor(c.name)
                        .sortedBy { it.ordinal }
                }
                continue
            }

            val names = buildList {
                add(c.name)
                LANDMARK_ALIASES[StreetZoneIndex.normalize(c.name)]?.let { add(it) }
            }.distinct()

            for (name in names) {
                val matches = streetIndex.search(name, limit = 12, houseNumber = c.house)
                for (m in matches) {
                    var score = m.score
                    if (StreetZoneIndex.normalize(m.street) == StreetZoneIndex.normalize(name) ||
                        StreetZoneIndex.normalize(StreetZoneIndex.streetBase(m.street)) ==
                        StreetZoneIndex.normalize(name)
                    ) {
                        score += 15
                    }
                    // POI reverse (hospital campus) is a nearby address, not the curb.
                    if (c.fromAmenity) score -= 5
                    if (score > bestScore && score >= MIN_ACCEPT_SCORE) {
                        bestScore = score
                        best = GpsStreetResolve(
                            geocodedStreet = c.name,
                            match = m.copy(score = score),
                            source = c.source,
                        )
                    }
                }
            }
        }

        if (best != null) return best
        if (ambiguousStreet != null) {
            return GpsStreetResolve(
                geocodedStreet = ambiguousStreet,
                match = null,
                source = "ambiguous",
                ambiguousZones = ambiguousZones,
            )
        }
        return null
    }

    /**
     * If Nominatim already bound a house number to a road (e.g. Pasterova 2 on
     * a hospital), drop other sources that reuse that number on a different street
     * (Geocoder "Resavska 2").
     */
    internal fun scopeHouses(candidates: Collection<Candidate>): List<Candidate> {
        val claimedByNominatim = candidates
            .filter { it.source == "nominatim" && it.house != null }
            .groupBy { it.house }
            .mapValues { (_, cs) -> cs.map { StreetZoneIndex.normalize(it.name) }.toSet() }

        if (claimedByNominatim.isEmpty()) return candidates.toList()

        return candidates.filter { c ->
            if (c.source == "nominatim" || c.house == null) return@filter true
            val claimedStreets = claimedByNominatim[c.house] ?: return@filter true
            StreetZoneIndex.normalize(c.name) in claimedStreets
        }
    }

    /** normalized alias → PS street base name */
    val LANDMARK_ALIASES = mapOf(
        "trg republike" to "TRG REPUBLIKE",
        "republic square" to "TRG REPUBLIKE",
        "trg republika" to "TRG REPUBLIKE",
        "trgu republike" to "TRG REPUBLIKE",
        "square of the republic" to "TRG REPUBLIKE",
        "terazije" to "TERAZIJE",
        "trg nikole pasica" to "TRG NIKOLE PAŠIĆA",
        "obilicev venac" to "OBILIĆEV VENAC",
        "kolarceva" to "KOLARČEVA",
        "decanska" to "DEČANSKA",
    )
}
