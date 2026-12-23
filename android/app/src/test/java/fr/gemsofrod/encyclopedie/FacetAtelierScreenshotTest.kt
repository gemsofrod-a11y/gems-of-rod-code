package fr.gemsofrod.encyclopedie

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.data.RingCutShape
import fr.gemsofrod.encyclopedie.data.RingSertissage
import fr.gemsofrod.encyclopedie.ui.components.RingCutPreview
import fr.gemsofrod.encyclopedie.ui.components.RingSertissagePreview
import fr.gemsofrod.encyclopedie.ui.labelRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.gemsofrod.encyclopedie.data.FacetMaterial
import fr.gemsofrod.encyclopedie.data.FacetPresets
import fr.gemsofrod.encyclopedie.data.FacetPro
import fr.gemsofrod.encyclopedie.data.FacetRenderSettings
import fr.gemsofrod.encyclopedie.data.ZoneLayout
import fr.gemsofrod.encyclopedie.data.FacetSheetPdf
import fr.gemsofrod.encyclopedie.data.FacetWheels
import fr.gemsofrod.encyclopedie.data.MachineSetup
import fr.gemsofrod.encyclopedie.data.RoughStone
import fr.gemsofrod.encyclopedie.ui.screens.FacetDemoScreen
import fr.gemsofrod.encyclopedie.ui.screens.FacetDesignScreen
import fr.gemsofrod.encyclopedie.ui.screens.FacetLibraryScreen
import fr.gemsofrod.encyclopedie.ui.screens.FacetProScreen
import fr.gemsofrod.encyclopedie.ui.screens.FacetRenderScreen
import fr.gemsofrod.encyclopedie.ui.screens.ProTab
import fr.gemsofrod.encyclopedie.ui.theme.GemsEncyclopedieTheme
import java.io.File
import java.io.FileOutputStream
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures de l'Atelier de facettage rendues par l'app compilée (Robolectric),
 * pour vérifier les écrans avant publication (workflow « Facet screenshots »).
 *
 * Les écrans sont affichés dans la vraie activité de l'app (MainActivity) :
 * createComposeRule() lance une activité de test que Robolectric ne trouve pas
 * dans ce projet multiplateforme (« Unable to resolve activity », la raison
 * pour laquelle le workflow « Screenshots » n'a jamais abouti).
 * La vue 3D (WebView) ne se dessine pas ici : on montre le dessin des facettes,
 * le même que le repli de l'app quand WebGL manque.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h1500dp-xxhdpi")
class FacetAtelierScreenshotTest {

    private val outputDir = File("build/outputs/facet-screenshots").apply { mkdirs() }

    private fun capture(name: String, content: @Composable () -> Unit) {
        val activity = launchForCapture()
        activity.setContent {
            GemsEncyclopedieTheme { Surface(modifier = Modifier.fillMaxSize(), content = content) }
        }
        settle()
        val root: View = activity.window.decorView
        val res = activity.resources.displayMetrics
        val w = res.widthPixels; val h = res.heightPixels
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, w, h)
        settle()
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        FileOutputStream(File(outputDir, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @After
    fun close() = closeCapture()

    @Test
    fun library() = capture("atelier_01_bibliotheque") {
        FacetLibraryScreen(
            designs = listOf(FacetPresets.brilliantRound.copy(name = "Mon brillant"), FacetPresets.blank("Ma taille")),
            onOpenPreset = {}, onOpen = {}, onNew = {}, onBack = {}
        )
    }

    @Test
    fun blankCube() = capture("atelier_02_cube_brut") {
        FacetDesignScreen(FacetPresets.blank("Ma taille"), {}, {}, {}, {}, allow3d = false)
    }

    @Test
    fun brilliant() = capture("atelier_03_brillant") {
        FacetDesignScreen(FacetPresets.brilliantRound, {}, {}, {}, {}, allow3d = false)
    }

    @Test
    fun cushion() = capture("atelier_04_coussin") {
        FacetDesignScreen(FacetPresets.cushionGor, {}, {}, {}, {}, allow3d = false)
    }

    @Test
    fun cutMeetingPoint() = capture("atelier_05_couper_rencontre") {
        val d = FacetPresets.brilliantRound
        FacetDesignScreen(d, {}, {}, {}, {}, allow3d = false, startEditing = d.tiers.indexOfFirst { it.name == "C3" })
    }

    @Test
    fun cutSlider() = capture("atelier_06_couper_curseur") {
        val d = FacetPresets.cushionGor
        val i = d.tiers.indexOfFirst { it.name == "P3" }
        // curseur réglé un peu plus profond que « niveler le rondiste »
        val depth = fr.gemsofrod.encyclopedie.data.FacetGeometry.build(d).depths.getValue(i)
        val slid = d.copy(tiers = d.tiers.mapIndexed { k, t -> if (k == i) t.copy(rule = fr.gemsofrod.encyclopedie.data.FacetRule.VALUE, value = depth - 0.01) else t })
        FacetDesignScreen(slid, {}, {}, {}, {}, allow3d = false, startEditing = i)
    }

    @Test
    fun problems() = capture("atelier_07_alertes") {
        // pavillon sous l'angle critique et facettes recoupées : l'atelier le signale
        val d = FacetPresets.cushionGor
        val bad = d.copy(tiers = d.tiers.map {
            when (it.name) {
                "P1" -> it.copy(angleDeg = 38.0)
                "P3" -> it.copy(indices = FacetWheels.indicesFor(3, 16, 96))
                else -> it
            }
        })
        FacetDesignScreen(bad, {}, {}, {}, {}, allow3d = false)
    }

    @Test
    fun renderDiamond() = capture("atelier_08_rendu_diamant") {
        FacetRenderScreen(FacetPresets.brilliantRound, {}, synchronous = true)
    }

    @Test
    fun renderCitrine() = capture("atelier_09_rendu_citrine") {
        FacetRenderScreen(FacetPresets.cushionGor.copy(material = FacetMaterial.QUARTZ), {}, synchronous = true)
    }

    @Test
    fun renderRuby() = capture("atelier_10_rendu_rubis") {
        FacetRenderScreen(FacetPresets.brilliantRound.copy(material = FacetMaterial.RUBIS), {}, synchronous = true)
    }

    /** Pierres à plusieurs couleurs : plan des zones et rendu. */
    @Test
    fun renderZones() {
        for (m in listOf(FacetMaterial.AMETRINE, FacetMaterial.TOURMALINE_TRICOLORE)) capture("atelier_12_${m.name.lowercase()}") {
            FacetRenderScreen(FacetPresets.stepRectangle.copy(material = m), {}, onKeep = {}, synchronous = true)
        }
        capture("atelier_12_melon") { FacetRenderScreen(FacetPresets.cushionGor.copy(material = FacetMaterial.TOURMALINE_MELON), {}, onKeep = {}, synchronous = true) }
        val layers = FacetRenderSettings.forMaterial(FacetMaterial.SAPHIR_BICOLORE).let { it.copy(zones = it.zones!!.withLayout(ZoneLayout.LAYERS)) }
        capture("atelier_12_couches") { FacetRenderScreen(FacetPresets.brilliantRound.copy(material = FacetMaterial.SAPHIR_BICOLORE, look = layers), {}, onKeep = {}, synchronous = true, initial = layers.copy(density = 0.8)) }
        capture("atelier_13_rectangle") { FacetDesignScreen(FacetPresets.stepRectangle, {}, {}, {}, {}, allow3d = false) }
    }

    /** À la taille d'un vrai téléphone : la pierre reste visible quand on descend jusqu'à la palette. */
    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun renderPhone() {
        val a = FacetPresets.stepRectangle
        capture("atelier_14_telephone_haut") { FacetRenderScreen(a, {}, onKeep = {}, synchronous = true) }
        capture("atelier_14_telephone_bas") { FacetRenderScreen(a, {}, onKeep = {}, synchronous = true, initialScroll = 900) }
        capture("atelier_14_une_couleur") { FacetRenderScreen(FacetPresets.brilliantRound, {}, onKeep = {}, synchronous = true) }
    }

    @Test
    @Config(qualifiers = "w360dp-h2000dp-xhdpi")
    fun renderZonesLargeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        capture("atelier_12_grands_textes") { FacetRenderScreen(FacetPresets.stepRectangle, {}, onKeep = {}, synchronous = true) }
    }

    /** Conception libre sur un téléphone aux textes agrandis : « Symétrie » en entier. */
    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun designLargeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        capture("atelier_02c_couper_grands_textes") { FacetDesignScreen(FacetPresets.brilliantRound, {}, {}, {}, {}, allow3d = false, startEditing = 4) }
        // index irréguliers : le mode libre s'ouvre tout seul
        val odd = FacetPresets.brilliantRound.let { b -> b.copy(tiers = b.tiers.mapIndexed { i, t -> if (i == 4) t.copy(indices = listOf(3, 21, 27, 45, 51, 70, 75, 93)) else t }) }
        capture("atelier_02d_libre") { FacetDesignScreen(odd, {}, {}, {}, {}, allow3d = false, startEditing = 4) }
        capture("atelier_02b_grands_textes") { FacetDesignScreen(FacetPresets.blank("Ma taille"), {}, {}, {}, {}, allow3d = false) }
    }

    /** Pilotage au doigt : palette de couleur, valeurs à toucher, textes agrandis. */
    @Test
    @Config(qualifiers = "w360dp-h1300dp-xhdpi")
    fun renderLargeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        capture("atelier_10b_rendu_grands_textes") {
            FacetRenderScreen(FacetPresets.brilliantRound.copy(material = FacetMaterial.TANZANITE), {}, synchronous = true)
        }
    }

    @Test
    fun demo() = capture("atelier_11_demo") {
        // la vidéo elle-même ne se lit pas sous Robolectric : on vérifie la page et ses textes
        FacetDemoScreen {}
    }

    private val ruby = FacetPresets.brilliantRound.copy(name = "Mon rubis", material = FacetMaterial.RUBIS)

    @Test
    fun proTabs() {
        for (tab in ProTab.entries) capture("pro_${tab.ordinal + 1}_${tab.name.lowercase()}") {
            FacetProScreen(ruby, onBack = {}, onApply = {}, startTab = tab, startRough = RoughStone(11.8, 9.4, 7.2, 9.5), allow3d = false, synchronous = true)
        }
        // pavillon trop plat : la fuite et l'avertissement doivent se voir
        val flat = FacetPro.withMainAngles(ruby, 33.0, null)
        capture("pro_5_trop_plat") { FacetProScreen(flat, onBack = {}, startTab = ProTab.ANGLES, allow3d = false, synchronous = true) }
        capture("pro_6_aset_fuite") { FacetProScreen(flat, onBack = {}, startTab = ProTab.ASET, allow3d = false, synchronous = true) }
    }

    @Test
    @Config(qualifiers = "w360dp-h1700dp-xhdpi")
    fun proLargeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        for (tab in ProTab.entries) capture("pro_grands_textes_${tab.ordinal + 1}") {
            FacetProScreen(ruby, onBack = {}, onApply = {}, startTab = tab, startRough = RoughStone(11.8, 9.4, 7.2, 9.5), allow3d = false, synchronous = true)
        }
    }

    /** Pages de la fiche de taille, telles qu'elles partent dans le PDF. */
    @Test
    fun cuttingSheet() {
        val activity = launchForCapture()
        for ((name, design) in listOf("rubis" to ruby, "coussin" to FacetPresets.cushionGor)) {
            val pages = mutableListOf<Bitmap>()
            FacetSheetPdf.draw(activity, design, MachineSetup(0.3)) {
                Bitmap.createBitmap(FacetSheetPdf.W * 2, FacetSheetPdf.H * 2, Bitmap.Config.ARGB_8888).also { pages += it }
                    .let { b -> Canvas(b).apply { drawColor(android.graphics.Color.WHITE); scale(2f, 2f) } }
            }
            pages.forEachIndexed { i, b -> FileOutputStream(File(outputDir, "fiche_${name}_${i + 1}.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }
        }
    }

    /** Images du quiz : chaque taille et chaque sertissage, avec son nom, pour relecture. */
    @Test
    fun quizPictures() {
        capture("quiz_tailles") { Sheet(RingCutShape.entries.map { s -> stringResource(s.labelRes) to @Composable { RingCutPreview(s) } }) }
        capture("quiz_sertissages") { Sheet(RingSertissage.entries.map { s -> stringResource(s.labelRes) to @Composable { RingSertissagePreview(s) } }) }
    }

    @Composable
    private fun Sheet(items: List<Pair<String, @Composable () -> Unit>>) = Column {
        items.chunked(3).forEach { row ->
            Row {
                row.forEach { (name, picture) -> Column(Modifier.weight(1f).padding(8.dp)) { picture(); Text(name) } }
                repeat(3 - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}
