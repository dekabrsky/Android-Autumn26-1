package parser

import model.Player
import model.Position
import model.Team

data class ParseResult(val players: List<Player>, val skippedCount: Int)

object CsvParser {
    // Первая строка содержит заголовки столбцов.
    fun parse(lines: Sequence<String>): ParseResult {
        val players = mutableListOf<Player>()
        var skippedCount = 0

        lines.drop(1).forEach { line ->
            val player = parseRow(line)
            if (player == null) skippedCount++ else players.add(player)
        }
        return ParseResult(players, skippedCount)
    }

    fun parseRow(line: String): Player? {
        val fields = line.split(';').map { it.trim() }
        if (fields.size != 12) return null

        val name = fields[0]
        val team = fields[1]
        val city = fields[2]
        val position = Position.fromCsvTokenOrNull(fields[3]) ?: return null
        val country = fields[4]
        if (listOf(name, team, city, country).any { it.isBlank() }) return null

        return Player(
            name = name,
            team = Team(team, city),
            position = position,
            country = country,
            agency = fields[5].ifBlank { null },
            transferCost = fields[6].toLongOrNull() ?: return null,
            participations = fields[7].toIntOrNull() ?: return null,
            goals = fields[8].toIntOrNull() ?: return null,
            assists = fields[9].toIntOrNull() ?: return null,
            yellowCards = fields[10].toIntOrNull() ?: return null,
            redCards = fields[11].toIntOrNull() ?: return null
        )
    }
}
