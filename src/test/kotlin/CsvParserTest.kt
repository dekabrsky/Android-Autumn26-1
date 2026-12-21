import model.Position
import parser.CsvParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CsvParserTest {
    @Test
    fun `blank agency is null and text is trimmed`() {
        val player = assertNotNull(CsvParser.parseRow(" Anna ; Bears ; Boston ; dEfEnDeR ; Germany ;  ;100;20;3;2;1;0"))
        assertNull(player.agency)
        assertEquals("Anna", player.name)
        assertEquals("Bears", player.team.name)
        assertEquals("Boston", player.team.city)
        assertEquals("Germany", player.country)
        assertEquals(Position.DEFENDER, player.position)
        assertEquals(100L, player.transferCost)
    }

    @Test
    fun `positions ignore case and spaces`() {
        assertEquals(Position.FORWARD, Position.fromCsvTokenOrNull(" forward "))
        assertEquals(Position.MIDFIELD, Position.fromCsvTokenOrNull("MiDfIeLd"))
        assertEquals(Position.GOALKEEPER, Position.fromCsvTokenOrNull(" goalkeeper "))
        assertNull(Position.fromCsvTokenOrNull("unknown"))
        assertNull(Position.fromCsvTokenOrNull(" "))
    }

    @Test
    fun `all invalid numeric and required text fields skip rows`() {
        val valid = "Anna;Bears;Boston;DEFENDER;Germany;Agency;100;20;3;2;1;0".split(';')
        val invalidRows = (0..11).filter { it != 5 }.map { index ->
            valid.toMutableList().apply { this[index] = "" }.joinToString(";")
        } + (6..11).map { index ->
            valid.toMutableList().apply { this[index] = "not a number" }.joinToString(";")
        } + listOf("short;row", valid.toMutableList().apply { this[3] = "unknown" }.joinToString(";"))
        val result = CsvParser.parse((listOf("header", valid.joinToString(";")) + invalidRows).asSequence())
        assertEquals(1, result.players.size)
        assertEquals(invalidRows.size, result.skippedCount)
    }
}
