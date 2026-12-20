package resolver

import model.Player
import model.Position
import model.Team

class Resolver(private val players: List<Player>) : IResolver {
    override fun getCountWithoutAgency(): Int = players.count { it.agency == null }

    override fun getBestScorerDefender(): Pair<String, Int> {
        val defender = players.filter { it.position == Position.DEFENDER }.maxBy { it.goals }
        return defender.name to defender.goals
    }

    override fun getTheExpensiveGermanPlayerPosition(): String {
        return players.filter { it.country == "Germany" }
            .maxBy { it.transferCost }.position.russianName
    }

    override fun getTheRudestTeam(): Team {
        return players.groupBy { it.team }
            .maxBy { (_, teamPlayers) -> teamPlayers.map { it.redCards }.average() }.key
    }

    override fun getAverageTransferCostByPosition(): Map<Position, Double> {
        return players.groupBy { it.position }
            .mapValues { (_, group) -> group.map { it.transferCost }.average() }
            .toList()
            .sortedByDescending { it.second }
            .toMap()
    }

    override fun getMostValuablePlayers(): List<Player> {
        return players.sortedWith(
            compareByDescending<Player> { it.goals + 2 * it.assists }.thenBy { it.name }
        ).take(3)
    }

    override fun getMostPopularAgencyByCountry(): Map<String, String> {
        return players.filter { it.agency != null }
            .groupBy { it.country }
            .mapValues { (_, group) ->
                group.mapNotNull { it.agency }
                    .groupingBy { it }.eachCount()
                    .toSortedMap()
                    .maxBy { it.value }.key
            }
    }

    fun getMedianTransferCost(): Double {
        val costs = players.map { it.transferCost }.sorted()
        val middle = costs.size / 2
        return if (costs.size % 2 == 0) {
            (costs[middle - 1].toDouble() + costs[middle]) / 2
        } else {
            costs[middle].toDouble()
        }
    }

    override fun getGoalsShareByMedianCost(): Pair<Double, Double> {
        val total = players.sumOf { it.goals.toLong() }
        if (total == 0L) return 0.0 to 0.0

        val median = getMedianTransferCost()
        val goals = players.filter { it.transferCost <= median }.sumOf { it.goals.toLong() }
        return goals.toDouble() / total to (total - goals).toDouble() / total
    }
}
