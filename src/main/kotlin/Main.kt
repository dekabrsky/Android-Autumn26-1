import parser.CsvParser
import resolver.Resolver

fun main() {
    val file = requireNotNull(CsvParser::class.java.getResource("/fakePlayersDirty.csv"))
    val (players, skipped) = CsvParser.parse(file.openStream().bufferedReader().use { it.readLines() })
    val resolver = Resolver(players)

    println("Игроков: ${players.size}, пропущено строк: $skipped")
    println("1. Игроков без агентства: ${resolver.getCountWithoutAgency()}")
    val (name, goals) = resolver.getBestScorerDefender()
    println("2. Лучший бомбардир среди защитников: $name ($goals гол.)")
    println("3. Позиция самого дорогого игрока Германии: ${resolver.getTheExpensiveGermanPlayerPosition()}")
    val team = resolver.getTheRudestTeam()
    println("4. Больше всего красных карточек на игрока: ${team.name} (${team.city})")

    println("5. Средняя трансферная стоимость по позициям:")
    for ((position, cost) in resolver.getAverageTransferCostByPosition()) {
        println("   ${position.russianName} — %.2f".format(cost))
    }

    println("6. Три самых полезных игрока:")
    for (player in resolver.getMostValuablePlayers()) {
        println("   ${player.name} — ${player.goals + 2 * player.assists}")
    }

    println("7. Самые популярные агентства по странам:")
    for ((country, agency) in resolver.getMostPopularAgencyByCountry().toSortedMap()) {
        println("   $country — $agency")
    }

    val (lower, higher) = resolver.getGoalsShareByMedianCost()
    println("8. Медианная стоимость: %.2f".format(resolver.getMedianTransferCost()))
    println("   Доля голов игроков не дороже медианы: %.2f%%".format(lower * 100))
    println("   Доля голов игроков дороже медианы: %.2f%%".format(higher * 100))

    saveCharts(players)
}
