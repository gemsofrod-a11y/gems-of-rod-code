package fr.gemsofrod.encyclopedie

import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.gemsofrod.encyclopedie.data.BirthCardImage
import fr.gemsofrod.encyclopedie.data.BirthCardTexts
import fr.gemsofrod.encyclopedie.data.BirthStones
import fr.gemsofrod.encyclopedie.data.FavoritesRepository
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.data.GemLocalization
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.GlobeGame
import fr.gemsofrod.encyclopedie.data.NewsRepository
import fr.gemsofrod.encyclopedie.data.PlaceKind
import fr.gemsofrod.encyclopedie.data.ThemeMode
import fr.gemsofrod.encyclopedie.data.ThemeRepository
import fr.gemsofrod.encyclopedie.ui.components.wholeWordStyle
import fr.gemsofrod.encyclopedie.ui.navigation.GemsNavGraph
import fr.gemsofrod.encyclopedie.ui.screens.AchievementsScreen
import fr.gemsofrod.encyclopedie.ui.screens.BirthStoneScreen
import fr.gemsofrod.encyclopedie.ui.screens.ColorListScreen
import fr.gemsofrod.encyclopedie.ui.screens.FavoritesScreen
import fr.gemsofrod.encyclopedie.ui.screens.FossilesMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemComparisonScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemDetailScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemmologieMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.GemsListScreen
import fr.gemsofrod.encyclopedie.ui.screens.GlobeGameScreen
import fr.gemsofrod.encyclopedie.ui.screens.LabMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.LithotherapieGemsScreen
import fr.gemsofrod.encyclopedie.ui.screens.LithotherapieLabelListScreen
import fr.gemsofrod.encyclopedie.ui.screens.LithotherapieMenuScreen
import fr.gemsofrod.encyclopedie.ui.screens.LithotherapieSchemes
import fr.gemsofrod.encyclopedie.ui.screens.PaysGemsScreen
import fr.gemsofrod.encyclopedie.ui.screens.PaysListScreen
import fr.gemsofrod.encyclopedie.ui.screens.QuizScreen
import fr.gemsofrod.encyclopedie.ui.screens.StockFormScreen
import fr.gemsofrod.encyclopedie.ui.screens.ThemeScreen
import fr.gemsofrod.encyclopedie.ui.screens.WorldPlacesScreen
import fr.gemsofrod.encyclopedie.ui.theme.GemsEncyclopedieTheme
import java.io.File
import kotlin.random.Random
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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
        val activity = launchForCapture()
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

    @After
    fun close() = closeCapture()

    @Test
    fun home() = both("01_accueil") { GemsNavGraph() }

    /** L'étiquette « NOUVEAU » reste jusqu'à l'ouverture, puis ne revient plus. */
    @Test
    fun newBadgesLeaveOnceOpened() {
        launchForCapture()
        NewsRepository.resetAsUpdated()
        try {
            both("51_nouveau_menu") { GemmologieMenuScreen({}, {}, {}, {}, {}, {}, {}, {}, {}) }
            both("52_nouveau_couleurs") { ColorListScreen(onCategoryClick = {}, onBackClick = {}) }
            both("53_nouveau_liste") {
                GemsListScreen(title = "Orange", gems = GemsRepository.byColor(GemColorCategory.ORANGE), onGemClick = {}, onBackClick = {})
            }
            lateinit var nav: NavHostController
            val screen = open(ThemeMode.SOMBRE) {
                nav = rememberNavController()
                GemsNavGraph(nav)
            }
            screen.shot("54_nouveau_accueil_avant")
            listOf(
                "birth_stone" to "birth_stone",
                "categories" to "categories",
                "world_places" to "world_places",
                "gems/ORANGE" to NewsRepository.color(GemColorCategory.ORANGE),
                "gem/zincite?color=ORANGE" to NewsRepository.gem("zincite"),
                "lithotherapie_detail/colombianite" to NewsRepository.gem("colombianite")
            ).forEach { (route, key) ->
                assertTrue("$key devrait être signalé", NewsRepository.isNew(key))
                nav.navigate(route)
                settle(800)
                assertFalse("$key encore signalé après ouverture", NewsRepository.isNew(key))
                nav.popBackStack("home", false)
                settle(800)
            }
            screen.view.layoutToScreen()
            settle()
            screen.shot("55_nouveau_accueil_apres")
            assertTrue("une pierre jamais ouverte reste signalée", NewsRepository.isNew(NewsRepository.gem("vanadinite")))
        } finally {
            NewsRepository.newGems.values.flatten().forEach { NewsRepository.markSeen(NewsRepository.gem(it)) }
        }
    }

    @Test
    fun colors() = both("05_couleurs") { ColorListScreen(onCategoryClick = {}, onBackClick = {}) }

    @Test
    fun gemMenu() = both("06_menu_gemmologie") {
        GemmologieMenuScreen({}, {}, {}, {}, {}, {}, {}, {}, {})
    }

    @Test
    fun gemsList() = both("07_liste") {
        GemsListScreen(title = "Bleu", gems = GemsRepository.byColor(GemColorCategory.BLEU), onGemClick = {}, onBackClick = {})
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
        listOf("rubis", "emeraude", "saphir-bleu", "topaze-imperiale", "vesuvianite", "opale-noire", "aigue-marine").filterNot { FavoritesRepository.isFavorite(it) }.forEach { FavoritesRepository.toggle(it) }
        both("16_favoris") { FavoritesScreen({}, {}, {}, {}, {}) }
    }

    @Test
    fun symbols() {
        both("19_signes") { LithotherapieLabelListScreen(LithotherapieSchemes.ZODIAC, {}, {}) }
        both("20_chakras") { LithotherapieLabelListScreen(LithotherapieSchemes.CHAKRA, {}, {}) }
        both("21_bienfaits") { LithotherapieLabelListScreen(LithotherapieSchemes.BIENFAIT, {}, {}) }
        both("22_mois") { LithotherapieLabelListScreen(LithotherapieSchemes.MOIS, {}, {}) }
        both("23_scorpion") { LithotherapieGemsScreen(LithotherapieSchemes.ZODIAC, "Scorpion", {}, {}) }
        both("24_coeur") { LithotherapieGemsScreen(LithotherapieSchemes.CHAKRA, "Cœur", {}, {}) }
    }

    @Test
    fun countries() {
        both("25_pays") { PaysListScreen({}, {}) }
        for (country in listOf("Madagascar", "Russie", "Suisse", "Cachemire", "Groenland")) {
            both("26_pays_$country") { PaysGemsScreen(country, {}, {}) }
        }
    }

    @Test
    fun places() {
        both("50_lieux") { WorldPlacesScreen({}, {}) }
        both("51_lieux_mine") { WorldPlacesScreen({}, {}, initialPlaceId = "M/Tanzanie/Mererani") }
        both("52_lieux_laboratoires") {
            WorldPlacesScreen({}, {}, initialKind = PlaceKind.LABORATORY, initialPlaceId = "L/Émirats arabes unis/GIA Dubaï")
        }
        both("53_lieux_taille") { WorldPlacesScreen({}, {}, initialKind = PlaceKind.CUTTING, initialPlaceId = "T/Inde/Jaipur") }
    }

    @Test
    fun novelties() {
        both("27_naissance") { BirthStoneScreen({}, {}, initialMonth = 11, initialDay = 8) }
        both("27_naissance_perle") { BirthStoneScreen({}, {}, initialMonth = 6, initialDay = 12) }
        both("28_jeu") { GlobeGameScreen(onBackClick = {}, newGame = { GlobeGame.create(Random(3)) }) }
        both("29_comparer") { GemComparisonScreen(onBackClick = {}, initialGemAId = "rubis", initialGemBId = "emeraude") }
        // une première erreur : l'indice en or ; puis la bonne réponse
        val miss = GlobeGame.create(Random(3)).apply { guess("mongolia") }
        both("28_jeu_indice") { GlobeGameScreen(onBackClick = {}, newGame = { miss }) }
        val activity = launchForCapture()
        for ((month, day) in listOf(11 to 8, 6 to 12, 9 to 23)) {
            val sign = BirthStones.sign(month, day)
            val stones = BirthStones.monthStones(month)
            val texts = BirthCardTexts(
                "$day/$month", sign, "23 octobre – 21 novembre", "Pierre du mois", stones.joinToString(" · ") { it.nom },
                "Pierres du signe", BirthStones.signStones(sign, 4).joinToString(" · ") { it.nom }
            )
            BirthCardImage.write(activity, sign, stones, texts).copyTo(File(out, "30_carte_partagee_$month.png"), overwrite = true)
        }
    }

    /** Petit écran et textes agrandis, comme sur le téléphone de Sébastien : aucun nom coupé. */
    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun largeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        both("18_grands_textes_accueil") { GemsNavGraph() }
        both("18_grands_textes_couleurs") { ColorListScreen(onCategoryClick = {}, onBackClick = {}) }
        both("18_grands_textes_liste") {
            GemsListScreen(title = "Bleu", gems = GemsRepository.byColor(GemColorCategory.BLEU), onGemClick = {}, onBackClick = {})
        }
        both("18_grands_textes_bienfaits") { LithotherapieLabelListScreen(LithotherapieSchemes.BIENFAIT, {}, {}) }
        both("18_grands_textes_pays") { PaysListScreen({}, {}) }
        both("18_grands_textes_lieux") { WorldPlacesScreen({}, {}, initialPlaceId = "L/France/LFG, Laboratoire Français de Gemmologie") }
        both("18_grands_textes_scorpion") { LithotherapieGemsScreen(LithotherapieSchemes.ZODIAC, "Scorpion", {}, {}) }
        both("18_grands_textes_naissance") { BirthStoneScreen({}, {}, initialMonth = 11, initialDay = 8) }
        both("18_grands_textes_jeu") { GlobeGameScreen(onBackClick = {}, newGame = { GlobeGame.create(Random(3)) }) }
        listOf("rubis", "emeraude", "vesuvianite").filterNot { FavoritesRepository.isFavorite(it) }.forEach { FavoritesRepository.toggle(it) }
        both("18_grands_textes_ecrin") { FavoritesScreen({}, {}, {}, {}, {}) }
        both("18_grands_textes_labo") { LabMenuScreen({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) }
    }

    /**
     * Tous les noms du catalogue, dans les 9 langues, dans la place étroite de la
     * « gemme du jour » avec les plus grands textes d'Android : chaque retour à la
     * ligne tombe entre deux mots.
     */
    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun noNameIsEverSplit() {
        RuntimeEnvironment.setFontScale(1.5f)
        val split = mutableListOf<String>()
        var checked = 0
        open(ThemeMode.SOMBRE) {
            val measurer = rememberTextMeasurer(cacheSize = 0)
            val style = MaterialTheme.typography.headlineMedium
            val width = with(LocalDensity.current) { 122.dp.roundToPx() }
            remember {
                for (language in listOf("fr", "en", "es", "it", "de", "pt", "ru", "nl", "zh")) {
                    for (gem in GemsRepository.gems) {
                        val name = GemLocalization.localize(gem, language).nom
                        val layout = measurer.measure(
                            name, wholeWordStyle(name, style, width, measurer), constraints = Constraints(maxWidth = width)
                        )
                        for (line in 0 until layout.lineCount - 1) {
                            val end = layout.getLineEnd(line)
                            if (end in 1 until name.length && name[end - 1].isLetter() && name[end].isLetter() && language != "zh") {
                                split += "$language : $name"
                            }
                        }
                        checked++
                    }
                }
            }
        }
        assertTrue("aucun nom vérifié", checked >= GemsRepository.gems.size * 9)
        assertTrue("noms coupés : ${split.take(20)}", split.isEmpty())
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
