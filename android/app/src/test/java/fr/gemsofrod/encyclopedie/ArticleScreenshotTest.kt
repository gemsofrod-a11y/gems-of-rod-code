package fr.gemsofrod.encyclopedie

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.gemsofrod.encyclopedie.data.LithotherapieInfo
import fr.gemsofrod.encyclopedie.ui.screens.BuyingGuidesScreen
import fr.gemsofrod.encyclopedie.ui.screens.CoquillageClassificationScreen
import fr.gemsofrod.encyclopedie.ui.screens.CrystalSystemsScreen
import fr.gemsofrod.encyclopedie.ui.screens.DiamondGradingScreen
import fr.gemsofrod.encyclopedie.ui.screens.FossileClassificationScreen
import fr.gemsofrod.encyclopedie.ui.screens.InstrumentsScreen
import fr.gemsofrod.encyclopedie.ui.screens.LapidaireScreen
import fr.gemsofrod.encyclopedie.ui.screens.LithotherapieInfoScreen
import fr.gemsofrod.encyclopedie.ui.screens.MeteoriteClassificationScreen
import fr.gemsofrod.encyclopedie.ui.screens.NuancierScreen
import fr.gemsofrod.encyclopedie.ui.screens.RochesMeresScreen
import fr.gemsofrod.encyclopedie.ui.screens.TreatmentsScreen
import fr.gemsofrod.encyclopedie.ui.theme.GemsEncyclopedieTheme
import java.io.File
import java.io.FileOutputStream
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Les articles et leurs animations explicatives, rendus par l'app compilée (workflow « Motion screenshots »). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "fr-w392dp-h1900dp-xhdpi")
class ArticleScreenshotTest {
    private val outputDir = File("build/outputs/motion-screenshots").apply { mkdirs() }

    private fun capture(name: String, content: @Composable () -> Unit) {
        val activity = launchForCapture()
        activity.setContent { GemsEncyclopedieTheme { Surface(Modifier.fillMaxSize(), content = content) } }
        settle()
        val root: View = activity.window.decorView
        root.layoutToScreen()
        settle(320)
        val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        FileOutputStream(File(outputDir, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @After
    fun close() = closeCapture()

    @Test fun rocks() = capture("30_article_roches") { RochesMeresScreen {} }
    @Test fun crystals() = capture("31_article_cristaux") { CrystalSystemsScreen {} }
    @Test fun treatments() = capture("32_article_traitements") { TreatmentsScreen {} }
    @Test fun instruments() = capture("33_article_instruments") { InstrumentsScreen {} }
    @Test fun diamond() = capture("34_article_diamant") { DiamondGradingScreen {} }
    @Test fun buying() = capture("35_article_achat") { BuyingGuidesScreen {} }
    @Test fun colours() = capture("36_article_nuancier") { NuancierScreen {} }
    @Test fun meteorites() = capture("37_article_meteorites") { MeteoriteClassificationScreen {} }
    @Test fun fossils() = capture("38_article_fossiles") { FossileClassificationScreen {} }
    @Test fun shells() = capture("39_article_coquillages") { CoquillageClassificationScreen {} }

    @Test fun recharge() = capture("41_article_rechargement") { LithotherapieInfoScreen(LithotherapieInfo.NETTOYAGE_RECHARGEMENT) {} }
    @Test fun pairing() = capture("42_article_associations") { LithotherapieInfoScreen(LithotherapieInfo.ASSOCIATIONS) {} }

    @Test
    @Config(qualifiers = "fr-w392dp-h6500dp-mdpi")
    fun lapidary() = capture("43_article_lapidaire") { LapidaireScreen {} }

    @Test
    @Config(qualifiers = "fr-w360dp-h1900dp-night-xhdpi")
    fun largeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        capture("40_article_grands_textes") { CrystalSystemsScreen {} }
    }
}
