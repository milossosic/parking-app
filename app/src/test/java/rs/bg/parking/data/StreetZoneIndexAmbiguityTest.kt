package rs.bg.parking.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

class StreetZoneIndexAmbiguityTest {
    @Test
    fun resavskaConflictsWithoutHouse() {
        assertTrue(index.hasConflictingZones("Resavska"))
        assertTrue(index.zonesFor("Resavska").contains(ParkingZone.YELLOW))
        assertTrue(index.zonesFor("Resavska").contains(ParkingZone.GREEN))
    }

    @Test
    fun pasterovaDoesNotConflict() {
        assertFalse(index.hasConflictingZones("Pasterova"))
        assertEquals(setOf(ParkingZone.GREEN), index.zonesFor("Pasterova"))
    }

    @Test
    fun terazijeDoesNotConflict() {
        assertFalse(index.hasConflictingZones("Terazije"))
    }

    @Test
    fun francuskaConflictsWithoutHouse() {
        assertTrue(index.hasConflictingZones("Francuska"))
    }

    @Test
    fun cyrillicNormalizesToLatin() {
        assertEquals("resavska", StreetZoneIndex.normalize("Ресавска"))
        assertEquals("pasterova", StreetZoneIndex.normalize("Пастерова"))
        assertEquals("trg republike", StreetZoneIndex.normalize("Трг Републике"))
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
