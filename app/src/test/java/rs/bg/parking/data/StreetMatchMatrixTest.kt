package rs.bg.parking.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.io.File

/**
 * Data-driven matrix: query (+ optional house) → expected PS street snippet + zone.
 * Source table: src/test/resources/street_match_matrix.csv
 */
@RunWith(Parameterized::class)
class StreetMatchMatrixTest(
    private val query: String,
    private val house: Int?,
    private val expectedStreetContains: String,
    private val expectedZone: ParkingZone,
    private val note: String,
) {
    @Test
    fun matchesExpectedZoneAndStreet() {
        val match = index.bestMatch(query, house)
        assertNotNull("No match for '$query' (house=$house) — $note", match)
        assertTrue(
            "Street '${match!!.street}' should contain '$expectedStreetContains' — $note",
            match.street.contains(expectedStreetContains, ignoreCase = true),
        )
        assertEquals(
            "Zone mismatch for '$query' (house=$house) → ${match.street} — $note",
            expectedZone,
            match.zone,
        )
    }

    companion object {
        private lateinit var index: StreetZoneIndex

        @JvmStatic
        @BeforeClass
        fun loadIndex() {
            val asset = File("src/main/assets/ps_streets.json")
            check(asset.exists()) { "Missing ${asset.absolutePath} — run tests from :app module" }
            index = StreetZoneIndex.fromJson(asset.readText())
        }

        @JvmStatic
        @Parameterized.Parameters(name = "{0} #{1} → {3}")
        fun matrix(): List<Array<Any?>> {
            val csv = File("src/test/resources/street_match_matrix.csv")
            check(csv.exists()) { "Missing matrix ${csv.absolutePath}" }
            return csv.readLines()
                .drop(1)
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .map { line -> parseCsvLine(line) }
                .map { cols ->
                    arrayOf(
                        cols[0],
                        cols[1].ifBlank { null }?.toInt(),
                        cols[2],
                        ParkingZone.valueOf(cols[3]),
                        cols.getOrElse(4) { "" },
                    )
                }
        }

        /** Minimal CSV parser supporting quoted fields. */
        private fun parseCsvLine(line: String): List<String> {
            val out = ArrayList<String>()
            val cur = StringBuilder()
            var inQuotes = false
            var i = 0
            while (i < line.length) {
                when (val c = line[i]) {
                    '"' -> inQuotes = !inQuotes
                    ',' -> if (inQuotes) cur.append(c) else {
                        out += cur.toString()
                        cur.clear()
                    }
                    else -> cur.append(c)
                }
                i++
            }
            out += cur.toString()
            return out
        }
    }
}
