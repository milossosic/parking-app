package rs.bg.parking.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreetNumberRangesTest {
    @Test
    fun francuskaPurpleSegment() {
        val label = "FRANCUSKA (1-7 2-4)"
        assertTrue(StreetNumberRanges.containsHouse(label, 3))
        assertTrue(StreetNumberRanges.containsHouse(label, 2))
        assertFalse(StreetNumberRanges.containsHouse(label, 15))
    }

    @Test
    fun francuskaRedSegment() {
        val label = "FRANCUSKA (9-33 6-30)"
        assertTrue(StreetNumberRanges.containsHouse(label, 15))
        assertTrue(StreetNumberRanges.containsHouse(label, 10))
        assertFalse(StreetNumberRanges.containsHouse(label, 3))
    }

    @Test
    fun alphanumericSuffixRange() {
        // 34A-40G must parse as 34-40, not "whole street"
        assertTrue(StreetNumberRanges.containsHouse("RESAVSKA (34A-40G)", 36))
        assertFalse(StreetNumberRanges.containsHouse("RESAVSKA (34A-40G)", 70))
        assertTrue(StreetNumberRanges.containsHouse("RESAVSKA (68-94)", 70))
    }

    @Test
    fun wholeStreetWithoutRange() {
        assertTrue(StreetNumberRanges.containsHouse("TERAZIJE", 1))
        assertTrue(StreetNumberRanges.containsHouse("TRG REPUBLIKE", 99))
    }
}
