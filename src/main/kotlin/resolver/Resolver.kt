package resolver

import model.Player
import model.Position
import model.Team

class Resolver(private val players: List<Player>) : IResolver {
    override fun getCountWithoutAgency(): Int =
        players.count { it.agency == null }

    override fun getBestScorerDefender(): Pair<String, Int> {
        val best = players.filter { it.position == Position.DEFENDER }.maxBy { it.goals }
        return best.name to best.goals
    }

    override fun getTheExpensiveGermanPlayerPosition(): String =
        players.filter { it.country.equals("Germany", ignoreCase = true) }
            .maxBy { it.transferCost }.position.russianName

    override fun getTheRudestTeam(): Team =
        players.groupBy { it.team }
            .maxBy { (_, members) -> members.map { it.redCards }.average() }.key

    override fun getAverageTransferCostByPosition(): Map<Position, Double> =
        players.groupBy { it.position }
            .mapValues { (_, members) -> members.map { it.transferCost }.average() }
            .toList()
            .sortedByDescending { it.second }
            .toMap()

    override fun getMostValuablePlayers(): List<Player> =
        players.sortedWith(
            compareByDescending<Player> { it.goals.toLong() + 2L * it.assists }
                .thenBy { it.name }
        ).take(3)

    override fun getMostPopularAgencyByCountry(): Map<String, String> =
        players.filter { it.agency != null }
            .groupBy { it.country }
            .mapValues { (_, members) ->
                members.groupingBy { requireNotNull(it.agency) }.eachCount()
                    .entries.sortedWith(
                        compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }
                    ).first().key
            }

    fun getMedianTransferCost(): Double? {
        if (players.isEmpty()) return null
        val costs = players.map { it.transferCost }.sorted()
        val middle = costs.size / 2
        return if (costs.size % 2 == 0) {
            costs[middle - 1] / 2.0 + costs[middle] / 2.0
        } else {
            costs[middle].toDouble()
        }
    }

    override fun getGoalsShareByMedianCost(): Pair<Double, Double> {
        val median = getMedianTransferCost() ?: return 0.0 to 0.0
        val totalGoals = players.sumOf { it.goals.toLong() }
        if (totalGoals == 0L) return 0.0 to 0.0
        val (cheaper, expensive) = players.partition { it.transferCost <= median }
        return cheaper.sumOf { it.goals.toLong() }.toDouble() / totalGoals to
            expensive.sumOf { it.goals.toLong() }.toDouble() / totalGoals
    }
}
