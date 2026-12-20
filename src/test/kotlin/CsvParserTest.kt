import model.Player
import model.Position
import model.Team
import parser.CsvParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CsvParserTest {
    private val row = " Max ; Stars ; Berlin ; dEfEnDeR ; Germany ; Alpha ;100;12;3;4;2;1"

    @Test
    fun `trims fields and maps all columns`() {
        val expected = Player("Max", Team("Stars", "Berlin"), Position.DEFENDER,
            "Germany", "Alpha", 100, 12, 3, 4, 2, 1)
        assertEquals(expected, CsvParser.parseLine(row))
    }

    @Test
    fun `blank agency keeps the player`() {
        val player = assertNotNull(CsvParser.parseLine(row.replace("Alpha", "")))
        assertNull(player.agency)
    }

    @Test
    fun `positions ignore case and spaces`() {
        for (position in Position.entries) {
            assertEquals(position, Position.fromCsvTokenOrNull("  ${position.name.lowercase()}  "))
        }
        assertNull(Position.fromCsvTokenOrNull("unknown"))
    }

    @Test
    fun `rejects missing required fields and invalid numbers`() {
        val fields = row.split(';')
        for (index in fields.indices) {
            if (index == 5) continue
            val cells = fields.toMutableList()
            cells[index] = " "
            assertNull(CsvParser.parseLine(cells.joinToString(";")), "column $index")
            if (index >= 6) {
                cells[index] = "abc"
                assertNull(CsvParser.parseLine(cells.joinToString(";")), "column $index")
            }
        }
    }

    @Test
    fun `counts invalid rows without counting the header`() {
        val lines = listOf("header", row, "too;short", row.replace("dEfEnDeR", "unknown"),
            row + ";extra", row.replace("Max", "Leo"))
        val result = CsvParser.parse(lines)
        assertEquals(3, result.skippedCount)
        assertEquals(listOf("Max", "Leo"), result.players.map { it.name })
    }
}
