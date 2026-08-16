package rs.bg.parking.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import rs.bg.parking.data.ParkingZone

class ZoneDetectorTest {
    @Test
    fun resavskaUkcsNotGuessedYellow() {
        // 44°48'03.3"N 20°27'27.3"E — gornja Resavska, green on the sign
        val s = ZoneDetector.suggest(44.8009167, 20.4575833)
        assertNotNull(s)
        assertNull("Overlapping rings must not pick yellow", s!!.zone)
    }

    @Test
    fun newBelgradeIsBlue() {
        val s = ZoneDetector.suggest(44.814, 20.410)
        assertEquals(ParkingZone.BLUE_HOUR, s!!.zone)
    }

    @Test
    fun republicSquareCoreIsRed() {
        val s = ZoneDetector.suggest(44.8165, 20.4605)
        assertEquals(ParkingZone.RED, s!!.zone)
    }

    @Test
    fun outsideBelgradeIsNull() {
        assertNull(ZoneDetector.suggest(45.25, 19.84))
    }
}
