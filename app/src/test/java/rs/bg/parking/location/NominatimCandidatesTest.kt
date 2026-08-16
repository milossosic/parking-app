package rs.bg.parking.location

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NominatimCandidatesTest {
    @Test
    fun amenityHospitalYieldsOnlyRoadAndHouse() {
        val json = JSONObject(
            """
            {
              "class": "amenity",
              "type": "hospital",
              "addresstype": "amenity",
              "name": "Univerzitetski klinicki centar Srbije",
              "address": {
                "amenity": "Univerzitetski klinicki centar Srbije",
                "house_number": "2",
                "road": "Pasterova",
                "suburb": "Beograd (Savski venac)",
                "neighbourhood": "MZ Zapadni Vracar"
              }
            }
            """.trimIndent(),
        )
        val cs = NominatimCandidates.fromJson(json)
        assertEquals(1, cs.size)
        assertEquals("Pasterova", cs[0].name)
        assertEquals(2, cs[0].house)
        assertEquals("nominatim", cs[0].source)
        assertTrue(cs[0].fromAmenity)
    }

    @Test
    fun roadWithoutHouse() {
        val json = JSONObject(
            """
            {
              "class": "highway",
              "addresstype": "road",
              "name": "Resavska",
              "address": { "road": "Resavska" }
            }
            """.trimIndent(),
        )
        val cs = NominatimCandidates.fromJson(json)
        assertEquals(1, cs.size)
        assertEquals("Resavska", cs[0].name)
        assertEquals(null, cs[0].house)
        assertEquals(false, cs[0].fromAmenity)
    }
}
