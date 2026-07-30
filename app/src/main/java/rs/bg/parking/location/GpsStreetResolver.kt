package rs.bg.parking.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import org.json.JSONObject
import rs.bg.parking.data.StreetMatch
import rs.bg.parking.data.StreetZoneIndex
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class GpsStreetResolve(
    val geocodedStreet: String,
    val match: StreetMatch,
    val source: String,
)

/**
 * Resolves GPS → Parking Servis street/zone.
 * Prefer precise PS matches; Android Geocoder alone is often wrong in BG center.
 */
class GpsStreetResolver(
    private val streetIndex: StreetZoneIndex,
) {
    fun resolve(context: Context, lat: Double, lng: Double): GpsStreetResolve? {
        val candidates = linkedSetOf<Candidate>()

        // Known squares / aliases near tourist center (helps when Geocoder returns a POI).
        for ((alias, canonical) in LANDMARK_ALIASES) {
            // scored later only if geocoder/text mentions alias, or coords in landmark box
            val box = LANDMARK_BOXES[canonical]
            if (box != null && box.contains(lat, lng)) {
                candidates += Candidate(canonical, house = null, source = "landmark")
            }
        }

        collectFromAndroidGeocoder(context, lat, lng, candidates)
        collectFromNominatim(lat, lng, candidates)

        return pickBest(candidates)
    }

    private fun pickBest(candidates: Collection<Candidate>): GpsStreetResolve? {
        var best: GpsStreetResolve? = null
        var bestScore = 0

            for (c in candidates) {
                val names = buildList {
                    add(c.name)
                    LANDMARK_ALIASES[StreetZoneIndex.normalize(c.name)]?.let { add(it) }
                }.distinct()

                for (name in names) {
                    val matches = streetIndex.search(name, limit = 12, houseNumber = c.house)
                    for (m in matches) {
                        var score = m.score
                        // Prefer landmark / square exact rows.
                        if (StreetZoneIndex.normalize(m.street) == StreetZoneIndex.normalize(name) ||
                            StreetZoneIndex.normalize(StreetZoneIndex.streetBase(m.street)) ==
                            StreetZoneIndex.normalize(name)
                        ) {
                            score += 15
                        }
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
        return best
    }

    private fun collectFromAndroidGeocoder(
        context: Context,
        lat: Double,
        lng: Double,
        out: MutableSet<Candidate>,
    ) {
        if (!Geocoder.isPresent()) return
        try {
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale("sr", "RS"))
                .getFromLocation(lat, lng, 5)
                .orEmpty()
            for (addr in addresses) {
                addAddressCandidates(addr, out, source = "geocoder")
            }
        } catch (_: Exception) {
            // ignore
        }
    }

    private fun collectFromNominatim(
        lat: Double,
        lng: Double,
        out: MutableSet<Candidate>,
    ) {
        try {
            val uri = Uri.parse("https://nominatim.openstreetmap.org/reverse").buildUpon()
                .appendQueryParameter("lat", lat.toString())
                .appendQueryParameter("lon", lng.toString())
                .appendQueryParameter("format", "json")
                .appendQueryParameter("addressdetails", "1")
                .appendQueryParameter("namedetails", "1")
                .appendQueryParameter("accept-language", "sr,en")
                .build()
            val conn = (URL(uri.toString()).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("User-Agent", "ParkingBG/1.0 (personal; Belgrade parking helper)")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            val address = json.optJSONObject("address") ?: return
            val house = address.optString("house_number").filter { it.isDigit() }.toIntOrNull()

            listOf("road", "pedestrian", "square", "neighbourhood", "suburb", "amenity")
                .mapNotNull { key -> address.optString(key).takeIf { it.isNotBlank() } }
                .forEach { name ->
                    out += Candidate(name, house, "nominatim")
                }

            json.optString("name").takeIf { it.isNotBlank() }?.let {
                out += Candidate(it, house, "nominatim")
            }
            json.optJSONObject("namedetails")?.optString("name:sr")
                ?.takeIf { it.isNotBlank() }
                ?.let { out += Candidate(it, house, "nominatim") }
        } catch (_: Exception) {
            // offline / blocked — keep geocoder-only
        }
    }

    private fun addAddressCandidates(addr: Address, out: MutableSet<Candidate>, source: String) {
        val house = addr.subThoroughfare?.filter { it.isDigit() }?.toIntOrNull()
            ?: addr.premises?.filter { it.isDigit() }?.toIntOrNull()

        listOfNotNull(
            addr.thoroughfare,
            addr.featureName?.takeIf { feature ->
                feature.any { it.isLetter() } && feature.filter { it.isDigit() }.length < feature.length / 2
            },
            addr.getAddressLine(0)?.substringBefore(',')?.trim(),
        ).forEach { name ->
            // Skip pure house numbers / tiny tokens.
            if (StreetZoneIndex.normalize(name).length < 3) return@forEach
            out += Candidate(name, house, source)

            // If address line mentions a known landmark, add canonical name.
            val norm = StreetZoneIndex.normalize(name)
            LANDMARK_ALIASES.forEach { (alias, canonical) ->
                if (norm.contains(alias)) {
                    out += Candidate(canonical, house, source)
                }
            }
        }
    }

    private data class Candidate(
        val name: String,
        val house: Int?,
        val source: String,
    ) {
        override fun equals(other: Any?): Boolean {
            if (other !is Candidate) return false
            return StreetZoneIndex.normalize(name) == StreetZoneIndex.normalize(other.name) &&
                house == other.house
        }

        override fun hashCode(): Int =
            31 * StreetZoneIndex.normalize(name).hashCode() + (house ?: 0)
    }

    private data class LatLngBox(
        val minLat: Double,
        val maxLat: Double,
        val minLng: Double,
        val maxLng: Double,
    ) {
        fun contains(lat: Double, lng: Double) =
            lat in minLat..maxLat && lng in minLng..maxLng
    }

    companion object {
        private const val MIN_ACCEPT_SCORE = 85

        /** normalized alias → PS street base name */
        private val LANDMARK_ALIASES = mapOf(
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

        private val LANDMARK_BOXES = mapOf(
            "TRG REPUBLIKE" to LatLngBox(44.8158, 44.8176, 20.4595, 20.4620),
            "TERAZIJE" to LatLngBox(44.8120, 44.8145, 20.4590, 20.4625),
            "TRG NIKOLE PAŠIĆA" to LatLngBox(44.8110, 44.8135, 20.4615, 20.4645),
            "OBILIĆEV VENAC" to LatLngBox(44.8165, 44.8185, 20.4565, 20.4595),
            "KOLARČEVA" to LatLngBox(44.8155, 44.8170, 20.4590, 20.4610),
        )
    }
}
