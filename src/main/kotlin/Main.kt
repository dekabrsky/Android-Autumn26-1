import parser.CsvParser
import resolver.Resolver
import visualization.TransferCharts
import java.util.Locale

fun main() {
    val result = checkNotNull(object {}.javaClass.getResourceAsStream("/fakePlayersDirty.csv"))
        .bufferedReader(Charsets.UTF_8).useLines { CsvParser.parse(it) }
    val players = result.players
    val resolver = Resolver(players)

    println("Футбольная статистика")
    println("Загружено игроков: ${players.size}; пропущено строк: ${result.skippedCount}")
    println("1. Игроков без агентства: ${resolver.getCountWithoutAgency()}")
    val (name, goals) = resolver.getBestScorerDefender()
    println("2. Лучший защитник по голам: $name ($goals)")
    println("3. Позиция самого дорогого игрока из Германии: ${resolver.getTheExpensiveGermanPlayerPosition()}")
    val team = resolver.getTheRudestTeam()
    println("4. Самая грубая команда: ${team.name}, ${team.city}")
    println("5. Средняя стоимость по позициям:")
    resolver.getAverageTransferCostByPosition().forEach { (position, cost) ->
        println("   ${position.russianName}: ${String.format(Locale.US, "%.2f", cost)}")
    }
    println("6. Топ-3 по полезности:")
    resolver.getMostValuablePlayers().forEach { player ->
        println("   ${player.name}: ${player.goals + 2 * player.assists}")
    }
    println("7. Самые популярные агентства по странам:")
    resolver.getMostPopularAgencyByCountry().toSortedMap().forEach { (country, agency) ->
        println("   $country: $agency")
    }
    println("8. Медианная трансферная стоимость: " +
        String.format(Locale.US, "%.2f", resolver.getMedianTransferCost()))
    val (below, above) = resolver.getGoalsShareByMedianCost()
    println("   Доля голов (не дороже медианы / дороже медианы): " +
        String.format(Locale.US, "%.2f%% / %.2f%%", below * 100, above * 100))

    TransferCharts.save(players)
    println("Графики сохранены в build/reports/charts/")
}
