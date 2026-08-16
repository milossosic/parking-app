package rs.bg.parking.location

import org.json.JSONObject

/**
 * Street candidates from a Nominatim reverse payload.
 *
 * Large POIs (hospital, mall) own the default reverse hit. Use only road /
 * pedestrian / square + that address's house number — never the amenity name,
 * neighbourhood, or suburb, and never apply the POI house number to another street.
 */
object NominatimCandidates {
    private val STREET_KEYS = listOf("road", "pedestrian", "square")

    fun fromJson(json: JSONObject): List<GpsCandidatePicker.Candidate> {
        val address = json.optJSONObject("address") ?: return emptyList()
        val house = address.optString("house_number").filter { it.isDigit() }.toIntOrNull()
        val fromAmenity = json.optString("class") == "amenity" ||
            json.optString("addresstype") == "amenity"

        val streets = STREET_KEYS
            .mapNotNull { key -> address.optString(key).takeIf { it.isNotBlank() } }
            .distinct()

        return streets.map { name ->
            GpsCandidatePicker.Candidate(
                name = name,
                house = house,
                source = "nominatim",
                fromAmenity = fromAmenity,
            )
        }
    }
}
