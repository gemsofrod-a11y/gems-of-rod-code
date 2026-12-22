package fr.gemsofrod.encyclopedie

import android.os.SystemClock
import android.view.MotionEvent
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
 * Captures des écrans et de leurs animations 3D, en thème sombre et clair :
 * entrée des cartes, carte appuyée, passage d'une fiche à l'autre, question de
 * quiz qui se retourne. Workflow « Motion screenshots » → branche motion-screenshots.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xhdpi")
class MotionScreenshotTest {

    private val out = File("build/outputs/motion-screenshots").apply { mkdirs() }

    private class Screen(val view: View, private val out: File) {
        private val density = view.resources.displayMetrics.density
        private var downTime = 0L

        fun shot(name: String) = view.saveScreen(File(out, "$name.png"))

        fun touch(action: Int, xDp: Float, yDp: Float) {
            if (action == MotionEvent.ACTION_DOWN) downTime = SystemClock.uptimeMillis()
            val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, xDp * density, yDp * density, 0)
            view.dispatchTouchEvent(event)
            event.recycle()
        }

        fun drag(fromX: Float, fromY: Float, toX: Float, toY: Float) {
            touch(MotionEvent.ACTION_DOWN, fromX, fromY)
            for (i in 1..10) {
                advance(16)
                touch(MotionEvent.ACTION_MOVE, fromX + (toX - fromX) * i / 10f, fromY + (toY - fromY) * i / 10f)
            }
            advance(32)
        }

        fun tap(xDp: Float, yDp: Float) {
            touch(MotionEvent.ACTION_DOWN, xDp, yDp)
            advance(60)
            touch(MotionEvent.ACTION_UP, xDp, yDp)
        }
    }

    private fun open(mode: ThemeMode, settle: Long = 1500, content: @Composable () -> Unit): Screen {
        prepareScreenCapture()
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        advance(64) // la fenêtre s'attache à la première image
        ThemeRepository.setMode(activity, mode)
        activity.setContent {
            key("capture") { GemsEncyclopedieTheme { Surface(Modifier.fillMaxSize()) { content() } } }
        }
        val view = activity.window.decorView
        view.layoutToScreen()
        advance(16)
        view.layoutToScreen()
        advance(settle)
        return Screen(view, out)
    }

    private fun both(name: String, content: @Composable () -> Unit) {
        open(ThemeMode.SOMBRE, content = content).shot("${name}_sombre")
        open(ThemeMode.CLAIR, content = content).shot("${name}_clair")
    }

    @Test
    fun home() {
        both("01_accueil") { GemsNavGraph() }
        val screen = open(ThemeMode.SOMBRE) { GemsNavGraph() }
        screen.drag(200f, 800f, 200f, 250f)
        advance(200)
        screen.shot("01_accueil_defile")
    }

    @Test
    fun homeEntrance() {
        val screen = open(ThemeMode.SOMBRE, settle = 0) { GemsNavGraph() }
        for (i in 1..6) {
            advance(96)
            screen.shot("02_entree_$i")
        }
    }

    @Test
    fun homePress() {
        val screen = open(ThemeMode.SOMBRE) { GemsNavGraph() }
        screen.touch(MotionEvent.ACTION_DOWN, 370f, 320f)
        advance(320)
        screen.shot("03_carte_appuyee_droite")
        val left = open(ThemeMode.CLAIR) { GemsNavGraph() }
        left.touch(MotionEvent.ACTION_DOWN, 40f, 320f)
        advance(320)
        left.shot("03_carte_appuyee_gauche")
    }

    /** Appui, ouverture de l'écran suivant, retour : le parcours complet, sans plantage. */
    @Test
    fun navigation() {
        val screen = open(ThemeMode.SOMBRE) { GemsNavGraph() }
        screen.tap(200f, 320f)
        advance(140)
        screen.shot("04_transition")
        advance(1200)
        screen.shot("04_apres_transition")
    }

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
    fun gemDetail() {
        both("08_fiche") { GemDetailScreen(gemId = "rubis", onBackClick = {}, onCertificateClick = {}) }
        val screen = open(ThemeMode.SOMBRE) { GemDetailScreen(gemId = "rubis", onBackClick = {}, onCertificateClick = {}) }
        screen.drag(380f, 700f, 190f, 700f)
        screen.shot("08_fiche_cube")
    }

    @Test
    fun quiz() {
        val screen = open(ThemeMode.SOMBRE) { QuizScreen(onBackClick = {}) }
        screen.shot("09_quiz_intro")
        screen.tap(200f, 205f)
        advance(110)
        screen.shot("09_quiz_retourne")
        advance(1200)
        screen.shot("09_quiz_question")
    }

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
        val screen = open(ThemeMode.SOMBRE, settle = 0) { }
        ThemeRepository.setAnimations3D(screen.view.context, false)
        try {
            open(ThemeMode.SOMBRE, settle = 500) { GemsNavGraph() }.shot("17_sans_animation")
        } finally {
            ThemeRepository.setAnimations3D(screen.view.context, true)
        }
    }
}
