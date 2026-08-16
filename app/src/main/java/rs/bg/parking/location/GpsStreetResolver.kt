package rs.bg.parking.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import org.json.JSONObject
import rs.bg.parking.data.StreetZoneIndex
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Resolves GPS → Parking Servis street/zone.
 * Prefer precise PS matches; Android Geocoder alone is often wrong in BG center.
 */
class GpsStreetResolver(
    private val streetIndex: StreetZoneIndex,
) {
    fun resolve(context: Context, lat: Double, lng: Double): GpsStreetResolve? {
        val candidates = linkedSetOf<GpsCandidatePicker.Candidate>()

        // Known squares / aliases near tourist center (helps when Geocoder returns a POI).
        for ((_, canonical) in GpsCandidatePicker.LANDMARK_ALIASES) {
            val box = LANDMARK_BOXES[canonical]
            if (box != null && box.contains(lat, lng)) {
                candidates += GpsCandidatePicker.Candidate(canonical, house = null, source = "landmark")
            }
        }

        collectFromNominatim(lat, lng, candidates)
        collectFromAndroidGeocoder(context, lat, lng, candidates)

        return GpsCandidatePicker.pick(streetIndex, candidates)
    }

    private fun collectFromAndroidGeocoder(
        context: Context,
        lat: Double,
        lng: Double,
        out: MutableSet<GpsCandidatePicker.Candidate>,
    ) {
        if (!Geocoder.isPresent()) return
        try {
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale("sr", "RS"))
                .getFromLocation(lat, lng, 5)
                .orEmpty()
            for (addr in addresses) {
                addAddressCandidates(addr, out)
            }
        } catch (_: Exception) {
            // ignore
        }
    }

    private fun collectFromNominatim(
        lat: Double,
        lng: Double,
        out: MutableSet<GpsCandidatePicker.Candidate>,
    ) {
        try {
            val uri = Uri.parse("https://nominatim.openstreetmap.org/reverse").buildUpon()
                .appendQueryParameter("lat", lat.toString())
                .appendQueryParameter("lon", lng.toString())
                .appendQueryParameter("format", "json")
                .appendQueryParameter("addressdetails", "1")
                .appendQueryParameter("accept-language", "sr-Latn,en")
                .build()
            val conn = (URL(uri.toString()).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("User-Agent", "ParkingBG/1.0 (personal; Belgrade parking helper)")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            out += NominatimCandidates.fromJson(JSONObject(body))
        } catch (_: Exception) {
            // offline / blocked — keep geocoder-only
        }
    }

    private fun addAddressCandidates(addr: Address, out: MutableSet<GpsCandidatePicker.Candidate>) {
        val house = addr.subThoroughfare?.filter { it.isDigit() }?.toIntOrNull()
            ?: addr.premises?.filter { it.isDigit() }?.toIntOrNull()

        val thoroughfare = addr.thoroughfare
        if (!thoroughfare.isNullOrBlank() && StreetZoneIndex.normalize(thoroughfare).length >= 3) {
            out += GpsCandidatePicker.Candidate(thoroughfare, house, "geocoder")
        }

        // POI / address-line names: useful for squares, but do not inherit the house
        // number (hospital "2" must not become Resavska 2).
        listOfNotNull(
            addr.featureName?.takeIf { feature ->
                feature.any { it.isLetter() } && feature.filter { it.isDigit() }.length < feature.length / 2
            },
            addr.getAddressLine(0)?.substringBefore(',')?.trim(),
        ).forEach { name ->
            if (StreetZoneIndex.normalize(name).length < 3) return@forEach
            if (thoroughfare != null &&
                StreetZoneIndex.normalize(name) == StreetZoneIndex.normalize(thoroughfare)
            ) {
                return@forEach
            }
            out += GpsCandidatePicker.Candidate(name, house = null, source = "geocoder")

            val norm = StreetZoneIndex.normalize(name)
            GpsCandidatePicker.LANDMARK_ALIASES.forEach { (alias, canonical) ->
                if (norm.contains(alias)) {
                    out += GpsCandidatePicker.Candidate(canonical, house = null, source = "geocoder")
                }
            }
        }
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
        private val LANDMARK_BOXES = mapOf(
            "TRG REPUBLIKE" to LatLngBox(44.8158, 44.8176, 20.4595, 20.4620),
            "TERAZIJE" to LatLngBox(44.8120, 44.8145, 20.4590, 20.4625),
            "TRG NIKOLE PAŠIĆA" to LatLngBox(44.8110, 44.8135, 20.4615, 20.4645),
            "OBILIĆEV VENAC" to LatLngBox(44.8165, 44.8185, 20.4565, 20.4595),
            "KOLARČEVA" to LatLngBox(44.8155, 44.8170, 20.4590, 20.4610),
        )
    }
}
