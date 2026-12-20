import model.Player
import org.jfree.chart.ChartFactory
import org.jfree.chart.ChartUtils
import org.jfree.chart.JFreeChart
import org.jfree.chart.axis.CategoryLabelPositions
import org.jfree.chart.axis.NumberAxis
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator
import org.jfree.chart.labels.StandardPieSectionLabelGenerator
import org.jfree.chart.plot.DatasetRenderingOrder
import org.jfree.chart.plot.PiePlot
import org.jfree.chart.renderer.category.BarRenderer
import org.jfree.chart.renderer.category.LineAndShapeRenderer
import org.jfree.chart.renderer.category.StandardBarPainter
import org.jfree.data.category.DefaultCategoryDataset
import org.jfree.data.general.DefaultPieDataset
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.io.File
import java.text.DecimalFormat

fun saveCharts(players: List<Player>) {
    val directory = File("build/charts")
    directory.mkdirs()
    ChartUtils.saveChartAsPNG(directory.resolve("countries.png"), countryChart(players), 1300, 780)
    ChartUtils.saveChartAsPNG(directory.resolve("teams.png"), teamChart(players), 1400, 850)
    println("Графики сохранены в ${directory.path}")
}

private fun countryChart(players: List<Player>): JFreeChart {
    val data = DefaultPieDataset<String>()
    val counts = players.groupingBy { it.country }.eachCount()
    for ((country, count) in counts.toList().sortedByDescending { it.second }) {
        data.setValue(country, count)
    }

    val chart = ChartFactory.createPieChart("Игроки по странам (всего ${players.size})", data, false, false, false)
    val plot = chart.plot as PiePlot<*>
    plot.backgroundPaint = Color.WHITE
    plot.isOutlineVisible = false
    plot.shadowPaint = null
    plot.labelGenerator = StandardPieSectionLabelGenerator("{0} — {1} ({2})", DecimalFormat("0"), DecimalFormat("0.0%"))
    plot.labelFont = Font("SansSerif", Font.PLAIN, 18)
    plot.labelBackgroundPaint = Color.WHITE
    plot.labelOutlinePaint = null
    plot.labelShadowPaint = null
    val colors = listOf(0x235789, 0x14A098, 0xF5B547, 0xD65A45, 0x795FB3,
        0x5BA7D6, 0x77AC5B, 0xCB6493, 0x40516B, 0xE98B44)
    data.keys.forEachIndexed { index, country ->
        plot.setSectionPaint(country, Color(colors[index % colors.size]))
    }
    return chart
}

private fun teamChart(players: List<Player>): JFreeChart {
    val teams = players.groupBy { it.team }.mapValues { (_, group) -> group.sumOf { it.transferCost } }
    val total = teams.values.sum()
    val costs = DefaultCategoryDataset()
    val shares = DefaultCategoryDataset()
    var cumulative = 0L
    for ((team, cost) in teams.toList().sortedByDescending { it.second }.take(10)) {
        cumulative += cost
        costs.addValue(cost / 1_000_000.0, "Стоимость состава, млн", team.name)
        shares.addValue(cumulative.toDouble() / total, "Накопленная доля общей стоимости", team.name)
    }

    val chart = ChartFactory.createBarChart("Топ-10 команд по трансферной стоимости", null, "Стоимость, млн", costs)
    val plot = chart.categoryPlot
    plot.backgroundPaint = Color.WHITE
    plot.rangeGridlinePaint = Color(0xDBE3EB)
    plot.isOutlineVisible = false
    plot.domainAxis.categoryLabelPositions = CategoryLabelPositions.UP_45
    plot.domainAxis.tickLabelFont = Font("SansSerif", Font.PLAIN, 16)
    val bars = plot.renderer as BarRenderer
    bars.barPainter = StandardBarPainter()
    bars.setShadowVisible(false)
    bars.setSeriesPaint(0, Color(0x94C7E4))

    val axis = NumberAxis("Накопленная доля")
    axis.setRange(0.0, 1.08)
    axis.numberFormatOverride = DecimalFormat("0%")
    plot.setRangeAxis(1, axis)
    plot.setDataset(1, shares)
    plot.mapDatasetToRangeAxis(1, 1)
    val line = LineAndShapeRenderer(true, true)
    line.setSeriesPaint(0, Color(0xF57C22))
    line.setSeriesStroke(0, BasicStroke(4f))
    line.defaultItemLabelGenerator = StandardCategoryItemLabelGenerator("{2}", DecimalFormat("0.#%"))
    line.itemLabelAnchorOffset = 14.0
    line.defaultItemLabelFont = Font("SansSerif", Font.BOLD, 16)
    line.defaultItemLabelPaint = Color(0xB33F00)
    line.setDefaultItemLabelsVisible(true)
    plot.setRenderer(1, line)
    plot.datasetRenderingOrder = DatasetRenderingOrder.FORWARD
    return chart
}
