import model.Player
import model.Position
import model.Team
import resolver.Resolver
import kotlin.test.Test
import kotlin.test.assertEquals

class ResolverTest {
    private val stars = Team("Stars", "Berlin")
    private val lions = Team("Lions", "Rome")
    private val max = Player("Max", stars, Position.DEFENDER, "Germany", "Beta", 10, 12, 1, 3, 0, 4)
    private val leo = Player("Leo", stars, Position.FORWARD, "Germany", "Alpha", 30, 12, 5, 1, 0, 0)
    private val ben = Player("Ben", lions, Position.DEFENDER, "Italy", null, 50, 12, 4, 2, 0, 3)
    private val resolver = Resolver(listOf(max, leo, ben))

    @Test
    fun `counts players without agency`() {
        assertEquals(1, resolver.getCountWithoutAgency())
    }

    @Test
    fun `only defenders compete for best scorer`() {
        assertEquals("Ben" to 4, resolver.getBestScorerDefender())
    }

    @Test
    fun `returns Russian position of most expensive German player`() {
        assertEquals("нападающий", resolver.getTheExpensiveGermanPlayerPosition())
    }

    @Test
    fun `compares average red cards per player`() {
        assertEquals(lions, resolver.getTheRudestTeam())
    }

    @Test
    fun `orders positions by descending average cost`() {
        val players = listOf(max, leo.copy(transferCost = 45), ben)
        val averages = Resolver(players).getAverageTransferCostByPosition()
        assertEquals(listOf(Position.FORWARD to 45.0, Position.DEFENDER to 30.0), averages.toList())
    }

    @Test
    fun `takes three players and breaks score ties by name`() {
        val fourth = max.copy(name = "Alex", goals = 0, assists = 0)
        val result = Resolver(listOf(max, fourth, leo, ben)).getMostValuablePlayers()
        assertEquals(listOf(ben, leo, max), result)
    }

    @Test
    fun `selects agencies per country and breaks ties alphabetically`() {
        val italian = ben.copy(name = "Luca", agency = "Beta")
        val result = Resolver(listOf(max, leo, ben, italian)).getMostPopularAgencyByCountry()
        assertEquals(mapOf("Germany" to "Alpha", "Italy" to "Beta"), result)
    }

    @Test
    fun `frequency takes priority over alphabetical order`() {
        val extra = max.copy(name = "Tom")
        val result = Resolver(listOf(max, leo, extra)).getMostPopularAgencyByCountry()
        assertEquals("Beta", result["Germany"])
    }

    @Test
    fun `includes players at the median in the lower group`() {
        assertEquals(0.6 to 0.4, resolver.getGoalsShareByMedianCost())
    }

    @Test
    fun `even sample uses the mean of the two middle costs`() {
        val pair = Resolver(listOf(ben, max.copy(transferCost = 11)))
        assertEquals(30.5, pair.getMedianTransferCost())
        assertEquals(0.2 to 0.8, pair.getGoalsShareByMedianCost())
    }

    @Test
    fun `no goals gives zero shares`() {
        val players = listOf(max.copy(goals = 0), ben.copy(goals = 0))
        assertEquals(0.0 to 0.0, Resolver(players).getGoalsShareByMedianCost())
    }
}
