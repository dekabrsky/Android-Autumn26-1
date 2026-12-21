import parser.CsvParser
import visualization.TransferCharts
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertTrue
import javax.imageio.ImageIO

class TransferChartsTest {
    @Test
    fun `both charts are valid PNG images`() {
        val players = checkNotNull(javaClass.getResourceAsStream("/fakePlayersDirty.csv"))
            .bufferedReader().useLines { CsvParser.parse(it).players }
        val directory = createTempDirectory("transfer-charts").toFile()
        try {
            TransferCharts.save(players, directory)
            for (name in listOf("transfer-distribution.png", "transfer-by-position.png")) {
                val image = ImageIO.read(File(directory, name))
                assertTrue(image.width > 0 && image.height > 0)
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}
