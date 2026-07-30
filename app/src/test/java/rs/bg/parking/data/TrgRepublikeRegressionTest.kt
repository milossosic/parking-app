package rs.bg.parking.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/**
 * Regression: Trg Republike must not resolve to Divčibarska / green.
 */
class TrgRepublikeRegressionTest {
    @Test
    fun trgRepublikeIsPurpleNotDivcibarska() {
        val trg = index.bestMatch("Trg Republike")!!
        val div = index.bestMatch("Divčibarska")!!

        assertEquals(ParkingZone.PURPLE, trg.zone)
        assertEquals("TRG REPUBLIKE", trg.street)
        assertEquals(ParkingZone.GREEN, div.zone)
        assertNotEquals(trg.street, div.street)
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
