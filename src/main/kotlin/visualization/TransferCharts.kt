package visualization

import model.Player
import model.Position
import org.jfree.chart.ChartFactory
import org.jfree.chart.ChartUtils
import org.jfree.chart.plot.PlotOrientation
import org.jfree.chart.renderer.category.BoxAndWhiskerRenderer
import org.jfree.chart.renderer.xy.StandardXYBarPainter
import org.jfree.chart.renderer.xy.XYBarRenderer
import org.jfree.data.statistics.DefaultBoxAndWhiskerCategoryDataset
import org.jfree.data.statistics.HistogramDataset
import java.awt.Color
import java.io.File

object TransferCharts {
    fun save(players: List<Player>, outputDir: File = File("build/reports/charts")) {
        require(players.isNotEmpty()) { "Нет данных для графиков" }
        outputDir.mkdirs()

        // Стоимость переводим в миллионы, чтобы подписи осей были компактнее.
        val histogram = HistogramDataset()
        histogram.addSeries(
            "Игроки",
            players.map { it.transferCost / 1_000_000.0 }.toDoubleArray(),
            12
        )
        val distribution = ChartFactory.createHistogram(
            "Распределение трансферной стоимости",
            "Стоимость, млн",
            "Количество игроков",
            histogram,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        )
        distribution.xyPlot.backgroundPaint = Color.WHITE
        distribution.xyPlot.rangeGridlinePaint = Color.LIGHT_GRAY
        distribution.xyPlot.domainGridlinePaint = Color.LIGHT_GRAY
        val barRenderer = distribution.xyPlot.renderer as XYBarRenderer
        barRenderer.setSeriesPaint(0, Color(51, 112, 165))
        barRenderer.setBarPainter(StandardXYBarPainter())
        barRenderer.setShadowVisible(false)
        barRenderer.setDrawBarOutline(true)
        barRenderer.setSeriesOutlinePaint(0, Color.WHITE)
        ChartUtils.saveChartAsPNG(File(outputDir, "transfer-distribution.png"), distribution, 1100, 700)

        // Box plot показывает медиану, квартили, разброс и выбросы.
        val boxData = DefaultBoxAndWhiskerCategoryDataset()
        for (position in Position.entries) {
            val costs = players.filter { it.position == position }
                .map { it.transferCost / 1_000_000.0 }
            if (costs.isNotEmpty()) {
                boxData.add(costs, "Стоимость", position.russianName)
            }
        }
        val byPosition = ChartFactory.createBoxAndWhiskerChart(
            "Трансферная стоимость по позициям",
            "Позиция",
            "Стоимость, млн",
            boxData,
            false
        )
        byPosition.categoryPlot.backgroundPaint = Color.WHITE
        byPosition.categoryPlot.rangeGridlinePaint = Color.LIGHT_GRAY
        val boxRenderer = byPosition.categoryPlot.renderer as BoxAndWhiskerRenderer
        boxRenderer.setSeriesPaint(0, Color(51, 112, 165))
        boxRenderer.setMeanVisible(false)
        boxRenderer.setMaximumBarWidth(0.15)
        ChartUtils.saveChartAsPNG(File(outputDir, "transfer-by-position.png"), byPosition, 1100, 700)
    }
}
