package parser

import model.Player
import model.Position
import model.Team

data class ParseResult(val players: List<Player>, val skippedCount: Int)

object CsvParser {
    fun parse(lines: List<String>): ParseResult {
        val rows = lines.drop(1)
        val players = rows.mapNotNull { parseLine(it) }
        return ParseResult(players, rows.size - players.size)
    }

    fun parseLine(line: String): Player? {
        val fields = line.split(';').map { it.trim() }
        if (fields.size != 12) return null
        val (name, team, city, position, country) = fields
        if (name.isEmpty() || team.isEmpty() || city.isEmpty() || country.isEmpty()) return null

        return Player(
            name = name,
            team = Team(team, city),
            position = Position.fromCsvTokenOrNull(position) ?: return null,
            country = country,
            agency = fields[5].ifEmpty { null },
            transferCost = fields[6].toLongOrNull() ?: return null,
            matches = fields[7].toIntOrNull() ?: return null,
            goals = fields[8].toIntOrNull() ?: return null,
            assists = fields[9].toIntOrNull() ?: return null,
            yellowCards = fields[10].toIntOrNull() ?: return null,
            redCards = fields[11].toIntOrNull() ?: return null
        )
    }
}
