package rs.bg.parking.data

import android.content.Context
import org.json.JSONArray
import java.text.Normalizer
import java.util.Locale

data class StreetMatch(
    val street: String,
    val zone: ParkingZone,
    val zoneLabel: String,
    val subzone: String,
    val score: Int,
)

/**
 * Matches free-text street queries against Parking Servis street list
 * bundled from https://www.parking-servis.co.rs/pretraga-ulica
 */
class StreetZoneIndex private constructor(
    private val entries: List<Entry>,
) {
    data class Entry(
        val street: String,
        val streetNorm: String,
        val streetBaseNorm: String,
        val zoneLabel: String,
        val subzone: String,
        val zone: ParkingZone,
    )

    fun search(query: String, limit: Int = 8, houseNumber: Int? = null): List<StreetMatch> {
        val q = normalize(query)
        if (q.length < 2) return emptyList()

        val scored = ArrayList<StreetMatch>()
        for (e in entries) {
            var score = scoreMatch(q, e) ?: continue
            if (houseNumber != null) {
                score += if (StreetNumberRanges.containsHouse(e.street, houseNumber)) 25 else -40
            }
            scored.add(
                StreetMatch(
                    street = e.street,
                    zone = e.zone,
                    zoneLabel = e.zoneLabel,
                    subzone = e.subzone,
                    score = score,
                ),
            )
        }
        return scored
            .sortedWith(compareByDescending<StreetMatch> { it.score }.thenBy { it.street })
            .take(limit)
    }

    fun bestMatch(query: String, houseNumber: Int? = null): StreetMatch? =
        search(query, limit = 1, houseNumber = houseNumber).firstOrNull()

    /**
     * Strong name matches (exact / prefix) for this query. Used to detect streets
     * that change zone along their length when GPS has no house number.
     */
    fun zonesFor(query: String): Set<ParkingZone> =
        search(query, limit = 30, houseNumber = null)
            .filter { it.score >= 90 }
            .map { it.zone }
            .toSet()

    fun hasConflictingZones(query: String): Boolean = zonesFor(query).size > 1

    companion object {
        @Volatile
        private var instance: StreetZoneIndex? = null

        fun get(context: Context): StreetZoneIndex {
            return instance ?: synchronized(this) {
                instance ?: fromJson(
                    context.assets.open("ps_streets.json").bufferedReader().use { it.readText() },
                ).also { instance = it }
            }
        }

        fun fromJson(json: String): StreetZoneIndex {
            val arr = JSONArray(json)
            val entries = ArrayList<Entry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val street = obj.getString("street").trim()
                val zoneLabel = obj.getString("zone").trim()
                val subzone = obj.optString("subzone").trim()
                val zone = mapZone(zoneLabel) ?: continue
                entries.add(
                    Entry(
                        street = street,
                        streetNorm = normalize(street),
                        streetBaseNorm = normalize(streetBase(street)),
                        zoneLabel = zoneLabel,
                        subzone = subzone,
                        zone = zone,
                    ),
                )
            }
            return StreetZoneIndex(entries)
        }

        fun mapZone(label: String): ParkingZone? = when (label.trim().lowercase(Locale.ROOT)) {
            "crvena" -> ParkingZone.RED
            "žuta", "zuta" -> ParkingZone.YELLOW
            "zelena" -> ParkingZone.GREEN
            "zona a" -> ParkingZone.PURPLE
            "bela" -> ParkingZone.WHITE
            "opšta parkirališta", "opsta parkirališta", "opsta parkiralista",
            "opšta parkirališta ", "opsta parkirališta ",
            -> ParkingZone.BLUE_HOUR
            else -> {
                val n = normalize(label)
                when {
                    n.contains("crvena") -> ParkingZone.RED
                    n.contains("zuta") -> ParkingZone.YELLOW
                    n.contains("zelena") -> ParkingZone.GREEN
                    n.contains("zona a") || n == "a" -> ParkingZone.PURPLE
                    n.contains("bela") -> ParkingZone.WHITE
                    n.contains("opsta") || n.contains("plava") -> ParkingZone.BLUE_HOUR
                    else -> null
                }
            }
        }

        /** Strip house-number range in parentheses for looser matching. */
        fun streetBase(street: String): String =
            street.replace(Regex("\\([^)]*\\)"), " ").trim()

        fun normalize(raw: String): String {
            var s = raw.lowercase(Locale.ROOT)
            s = transliterateSrCyrillic(s)
            s = s.replace('đ', 'd').replace('Đ', 'd')
            s = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
            s = s.replace(Regex("[^a-z0-9]+"), " ").trim()
            s = s.replace(Regex("\\s+"), " ")
            return s
        }

        /** Geocoder/Nominatim often return Cyrillic; PS list is Latin. */
        internal fun transliterateSrCyrillic(raw: String): String {
            val out = StringBuilder(raw.length)
            var i = 0
            while (i < raw.length) {
                when (val c = raw[i]) {
                    'а' -> out.append('a')
                    'б' -> out.append('b')
                    'в' -> out.append('v')
                    'г' -> out.append('g')
                    'д' -> out.append('d')
                    'ђ' -> out.append('đ')
                    'е' -> out.append('e')
                    'ж' -> out.append('ž')
                    'з' -> out.append('z')
                    'и' -> out.append('i')
                    'ј' -> out.append('j')
                    'к' -> out.append('k')
                    'л' -> out.append('l')
                    'љ' -> out.append("lj")
                    'м' -> out.append('m')
                    'н' -> out.append('n')
                    'њ' -> out.append("nj")
                    'о' -> out.append('o')
                    'п' -> out.append('p')
                    'р' -> out.append('r')
                    'с' -> out.append('s')
                    'т' -> out.append('t')
                    'ћ' -> out.append('ć')
                    'у' -> out.append('u')
                    'ф' -> out.append('f')
                    'х' -> out.append('h')
                    'ц' -> out.append('c')
                    'ч' -> out.append('č')
                    'џ' -> out.append("dž")
                    'ш' -> out.append('š')
                    else -> out.append(c)
                }
                i++
            }
            return out.toString()
        }

        private fun scoreMatch(query: String, entry: Entry): Int? {
            val full = entry.streetNorm
            val base = entry.streetBaseNorm
            // Ignore ultra-short queries — they cause false positives (e.g. "trg").
            if (query.length < 4 && !query.contains(' ')) return null
            return when {
                full == query || base == query -> 100
                full.startsWith("$query ") || base.startsWith("$query ") -> 95
                full.startsWith(query) || base.startsWith(query) -> 90
                full.contains(" $query") || base.contains(" $query") -> 80
                // Require query to be a substantial part of the street name
                query.length >= 6 && (full.contains(query) || base.contains(query)) -> 70
                queryTokensMatch(query, base) -> 65
                else -> null
            }
        }

        private fun queryTokensMatch(query: String, base: String): Boolean {
            val qTokens = query.split(' ').filter { it.length >= 3 }
            if (qTokens.size < 2) return false
            return qTokens.all { base.contains(it) }
        }
    }
}
