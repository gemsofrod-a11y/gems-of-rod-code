package fr.gemsofrod.gestion

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.gemsofrod.gestion.widget.Tableau
import fr.gemsofrod.gestion.widget.TableauRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.OffsetDateTime

/**
 * Widget « tableau de bord » : lecture de la réponse de /api/tableau et
 * captures de l'image dessinée (données d'exemple), écrites avec les autres
 * captures par le workflow « Gestion screenshots ».
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33])
class WidgetScreenshotTest {
    private val outputDir = File("build/outputs/screenshots").apply { mkdirs() }

    private fun sample(): String {
        val days = (29 downTo 0).map { LocalDate.now().minusDays(it.toLong()).toString() }
        fun r(i: Int) = kotlin.math.abs(kotlin.math.sin(i * 12.9898) * 43758.5453 % 1)
        val ventes = days.mapIndexed { i, d -> """{"d":"$d","ca":${if (r(i) > 0.62) (40 + r(i + 7) * 260).toInt() else 0},"n":1}""" }
        val visites = days.mapIndexed { i, d -> """{"d":"$d","visites":${(18 + i * 0.9 + r(i) * 22).toInt()},"pages":0}""" }
        val histo = days.mapIndexed { i, d -> """{"d":"$d","or":${118 + i * 0.18 + r(i) * 1.4},"argent":1.5,"platine":38.2,"inscrits":${20 + (i * 0.75).toInt()}}""" }
        return """{"maj":"${OffsetDateTime.now()}",
          "ventes":{"jours":[${ventes.joinToString(",")}],"mois":{"ca":1284,"n":9},"moisPrec":{"ca":1105,"n":8}},
          "visites":{"jours":[${visites.joinToString(",")}],"semaine":{"visites":312,"pages":1040},"mois":{"visites":1180,"pages":3920},"top":[]},
          "metaux":{"or":123.41,"argent":1.52,"platine":38.9,"palladium":31.0},
          "lettre":{"inscrits":42,"derniere":{"nom":"Janvier","tauxOuverture":58.3,"clics":11},"prochaine":{"nom":"Février","date":"2027-02-02T09:00:00.000+01:00"}},
          "histo":[${histo.joinToString(",")}]}"""
    }

    private fun save(name: String, bmp: Bitmap) =
        FileOutputStream(File(outputDir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

    @Test
    fun parse() {
        val t = Tableau.parse(sample())
        assertEquals(1284.0, t.salesMonth!!, 0.01)
        assertEquals(30, t.salesDays.size)
        assertEquals(312, t.visits7)
        assertEquals(42, t.subscribers)
        assertEquals(30, t.goldHistory.size)
        assertNull(t.salesError)
        val err = Tableau.parse("""{"maj":"2026-12-14T10:00:00Z","visites":{"erreur":"Visites : réglage CF_API_TOKEN manquant"},"histo":[]}""")
        assertEquals("Visites : réglage CF_API_TOKEN manquant", err.visitsError)
    }

    @Test
    fun captures() {
        val data = Tableau.parse(sample())
        save("15_widget_4x3", TableauRenderer.render(340, 250, 3f, data, null))
        save("16_widget_4x2", TableauRenderer.render(340, 150, 3f, data, null))
        save("17_widget_sans_cle", TableauRenderer.render(340, 250, 3f, null, "Clé à saisir dans l'app : menu ⋮ → Widget"))
    }
}
