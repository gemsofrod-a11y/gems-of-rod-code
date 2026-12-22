package fr.gemsofrod.encyclopedie

import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.gemsofrod.encyclopedie.data.FavoritesRepository
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.data.ThemeMode
import fr.gemsofrod.encyclopedie.data.ThemeRepository
import fr.gemsofrod.encyclopedie.ui.navigation.GemsNavGraph
import fr.gemsofrod.encyclopedie.ui.screens.AchievementsScreen
import fr.gemsofrod.encyclopedie.ui.screens.ColorListScreen
import fr.gemsofrod.encyclopedie.ui.screens.FavoritesScreen
import fr.gemsofrod.encyclopedie.ui.screens.FossilesMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemDetailScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemmologieMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemsListScreen
import fr.gemsofrod.encyclopedie.ui.screens.LabMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.LithotherapieMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.QuizScreen
import fr.gemsofrod.encyclopedie.ui.screens.StockFormScreen
import fr.gemsofrod.encyclopedie.ui.screens.ThemeScreen
import fr.gemsofrod.encyclopedie.ui.theme.GemsEncyclopedieTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Captures des écrans au repos, en thème sombre et clair (branche
 * motion-screenshots). Les animations elles-mêmes sont filmées dans un
 * émulateur : workflow « Encyclopedie emulator ».
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xhdpi")
class MotionScreenshotTest {

    private val out = File("build/outputs/motion-screenshots").apply { mkdirs() }

    private class Screen(val view: View, private val out: File) {
        fun shot(name: String) = view.saveScreen(File(out, "$name.png"))
    }

    private fun open(mode: ThemeMode, content: @Composable () -> Unit): Screen {
        prepareScreenCapture()
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        ThemeRepository.setMode(activity, mode)
        activity.setContent {
            key("capture") { GemsEncyclopedieTheme { Surface(Modifier.fillMaxSize()) { content() } } }
        }
        val view = activity.window.decorView
        settle()
        view.layoutToScreen()
        settle()
        return Screen(view, out)
    }

    private fun both(name: String, content: @Composable () -> Unit) {
        open(ThemeMode.SOMBRE, content = content).shot("${name}_sombre")
        open(ThemeMode.CLAIR, content = content).shot("${name}_clair")
    }

    @Test
    fun home() = both("01_accueil") { GemsNavGraph() }

    @Test
    fun colors() = both("05_couleurs") { ColorListScreen(onCategoryClick = {}, onBackClick = {}) }

    @Test
    fun gemMenu() = both("06_menu_gemmologie") {
        GemmologieMenuScreen({}, {}, {}, {}, {}, {})
    }

    @Test
    fun gemsList() = both("07_liste") {
        GemsListScreen(title = "Bleu", gems = fr.gemsofrod.encyclopedie.data.GemsRepository.byColor(GemColorCategory.BLEU), onGemClick = {}, onBackClick = {})
    }

    @Test
    fun gemDetail() = both("08_fiche") { GemDetailScreen(gemId = "rubis", onBackClick = {}, onCertificateClick = {}) }

    @Test
    fun quiz() = both("09_quiz") { QuizScreen(onBackClick = {}) }

    @Test
    fun achievements() = both("10_succes") { AchievementsScreen(onBackClick = {}) }

    @Test
    fun theme() = both("11_theme") { ThemeScreen(onBackClick = {}) }

    @Test
    fun menus() {
        both("12_labo") {
            LabMenuScreen({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
        }
        both("13_lithotherapie") { LithotherapieMenuScreen({}, {}, {}, {}, {}) }
        both("14_fossiles") { FossilesMenuScreen({}, {}, {}, {}) }
    }

    @Test
    fun forms() = both("15_stock") { StockFormScreen(itemId = null, onSaveComplete = {}, onBackClick = {}) }

    @Test
    fun favorites() {
        open(ThemeMode.SOMBRE) { }
        listOf("rubis", "emeraude", "saphir_bleu").filterNot { FavoritesRepository.isFavorite(it) }.forEach { FavoritesRepository.toggle(it) }
        both("16_favoris") { FavoritesScreen({}, {}, {}, {}, {}) }
    }

    /** Animations 3D coupées : mêmes écrans, à plat et tout de suite en place. */
    @Test
    fun flat() {
        prepareScreenCapture()
        val screen = open(ThemeMode.SOMBRE) { }
        ThemeRepository.setAnimations3D(screen.view.context, false)
        try {
            open(ThemeMode.SOMBRE) { GemsNavGraph() }.shot("17_sans_animation")
        } finally {
            ThemeRepository.setAnimations3D(screen.view.context, true)
        }
    }
}
