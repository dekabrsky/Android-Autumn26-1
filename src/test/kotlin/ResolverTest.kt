import model.Player
import model.Position
import model.Team
import resolver.Resolver
import kotlin.test.Test
import kotlin.test.assertEquals

class ResolverTest {
    private val bears = Team("Bears", "Boston")
    private val wolves = Team("Wolves", "Denver")

    private val anna = Player("Anna", bears, Position.DEFENDER, "Germany", null, 100, 20, 10, 4, 1, 2)
    private val boris = Player("Boris", bears, Position.DEFENDER, "Germany", "Beta", 300, 20, 4, 7, 0, 0)
    private val clara = Player("Clara", wolves, Position.FORWARD, "Germany", "Alpha", 500, 20, 4, 2, 1, 3)
    private val resolver = Resolver(listOf(boris, clara, anna))

    @Test fun `count players without agency`() {
        assertEquals(1, resolver.getCountWithoutAgency())
    }

    @Test fun `best scorer among defenders`() {
        assertEquals("Anna" to 10, resolver.getBestScorerDefender())
    }

    @Test fun `position of most expensive German`() {
        assertEquals("нападающий", resolver.getTheExpensiveGermanPlayerPosition())
    }

    @Test fun `team with highest mean number of red cards`() {
        assertEquals(wolves, resolver.getTheRudestTeam())
    }

    @Test fun `average costs are sorted by descending value`() {
        val result = resolver.getAverageTransferCostByPosition()
        assertEquals(listOf(Position.FORWARD, Position.DEFENDER), result.keys.toList())
        assertEquals(500.0, result.getValue(Position.FORWARD))
        assertEquals(200.0, result.getValue(Position.DEFENDER))
    }

    @Test fun `value ranking resolves ties alphabetically`() {
        assertEquals(listOf(anna, boris, clara), resolver.getMostValuablePlayers())
        val dan = clara.copy(name = "Dan", goals = 0, assists = 0)
        assertEquals(3, Resolver(listOf(dan, clara, boris, anna)).getMostValuablePlayers().size)
    }

    @Test fun `most popular agency ignores absent agency and resolves ties alphabetically`() {
        assertEquals(mapOf("Germany" to "Alpha"), resolver.getMostPopularAgencyByCountry())
        val extra = anna.copy(name = "Dan", agency = "Beta")
        assertEquals("Beta", Resolver(listOf(anna, boris, clara, extra)).getMostPopularAgencyByCountry()["Germany"])
    }

    @Test fun `goal shares for odd and even medians`() {
        assertEquals(300.0, resolver.getMedianTransferCost())
        assertEquals(200.0, Resolver(listOf(anna, boris)).getMedianTransferCost())
        val (below, above) = resolver.getGoalsShareByMedianCost()
        assertEquals(14.0 / 18, below, 1e-10)
        assertEquals(4.0 / 18, above, 1e-10)
        val even = Resolver(listOf(anna, boris)).getGoalsShareByMedianCost()
        assertEquals(10.0 / 14, even.first, 1e-10)
        assertEquals(4.0 / 14, even.second, 1e-10)
        assertEquals(0.0 to 0.0, Resolver(listOf(anna.copy(goals = 0))).getGoalsShareByMedianCost())
    }
}
