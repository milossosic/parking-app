package rs.bg.parking.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import rs.bg.parking.data.ParkingZone
import rs.bg.parking.data.StreetZoneIndex
import rs.bg.parking.location.GpsCandidatePicker.Candidate
import java.io.File

class GpsCandidatePickerTest {
    @Test
    fun resavskaWithoutHouseIsAmbiguousNotYellow() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Resavska", house = null, source = "geocoder")),
        )
        assertNotNull(result)
        assertTrue(result!!.isAmbiguous)
        assertNull(result.match)
        assertTrue(result.ambiguousZones.contains(ParkingZone.YELLOW))
        assertTrue(result.ambiguousZones.contains(ParkingZone.GREEN))
    }

    @Test
    fun resavska78IsGreen() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Resavska", house = 78, source = "geocoder")),
        )
        assertEquals(ParkingZone.GREEN, result!!.match!!.zone)
        assertTrue(result.match!!.street.contains("68-94"))
    }

    @Test
    fun resavska10IsYellow() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Resavska", house = 10, source = "geocoder")),
        )
        assertEquals(ParkingZone.YELLOW, result!!.match!!.zone)
    }

    @Test
    fun ukcsHospitalHouseNotAppliedToResavska() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(
                Candidate("Pasterova", house = 2, source = "nominatim", fromAmenity = true),
                Candidate("Resavska", house = 2, source = "geocoder"),
            ),
        )
        assertFalse(result!!.isAmbiguous)
        assertEquals(ParkingZone.GREEN, result.match!!.zone)
        assertTrue(
            "Should keep Pasterova, not Resavska 2 yellow",
            result.match!!.street.contains("PASTEROVA", ignoreCase = true),
        )
    }

    @Test
    fun geocoderHouseOnResavskaBeatsAmenityPasterova() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(
                Candidate("Pasterova", house = 2, source = "nominatim", fromAmenity = true),
                Candidate("Resavska", house = 78, source = "geocoder"),
            ),
        )
        assertEquals(ParkingZone.GREEN, result!!.match!!.zone)
        assertTrue(result.match!!.street.contains("RESAVSKA", ignoreCase = true))
    }

    @Test
    fun francuskaWithoutHouseIsAmbiguous() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Francuska", house = null, source = "geocoder")),
        )
        assertTrue(result!!.isAmbiguous)
        assertNull(result.match)
    }

    @Test
    fun francuska3IsPurple() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Francuska", house = 3, source = "geocoder")),
        )
        assertEquals(ParkingZone.PURPLE, result!!.match!!.zone)
    }

    @Test
    fun terazijeWithoutHouseIsPurple() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Terazije", house = null, source = "geocoder")),
        )
        assertFalse(result!!.isAmbiguous)
        assertEquals(ParkingZone.PURPLE, result.match!!.zone)
    }

    @Test
    fun cyrillicResavska78() {
        val result = GpsCandidatePicker.pick(
            index,
            listOf(Candidate("Ресавска", house = 78, source = "geocoder")),
        )
        assertEquals(ParkingZone.GREEN, result!!.match!!.zone)
    }

    companion object {
        private lateinit var index: StreetZoneIndex

        @JvmStatic
        @BeforeClass
        fun load() {
            index = StreetZoneIndex.fromJson(File("src/main/assets/ps_streets.json").readText())
        }
    }
}
