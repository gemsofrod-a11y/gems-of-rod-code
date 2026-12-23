package fr.gemsofrod.encyclopedie.data

import fr.gemsofrod.encyclopedie.scene.ArticleScene
import fr.gemsofrod.encyclopedie.scene.ClassificationScenes
import fr.gemsofrod.encyclopedie.scene.CrystalScenes
import fr.gemsofrod.encyclopedie.scene.FormationScenes
import fr.gemsofrod.encyclopedie.scene.Ink
import fr.gemsofrod.encyclopedie.scene.InstrumentScenes
import fr.gemsofrod.encyclopedie.scene.RockScenes
import fr.gemsofrod.encyclopedie.scene.ScenePath
import fr.gemsofrod.encyclopedie.scene.ScenePen
import fr.gemsofrod.encyclopedie.scene.TreatmentScenes
import fr.gemsofrod.encyclopedie.scene.WorkshopScenes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleScenesTest {
    private val all: List<ArticleScene> = RockScenes.all + CrystalScenes.all + FormationScenes.all + TreatmentScenes.all +
        InstrumentScenes.all + WorkshopScenes.all + ClassificationScenes.all

    @Test
    fun everySceneHasItsCaptionsInEveryLanguage() {
        assertEquals(all.size, all.map { it.id }.toSet().size, "identifiants en double")
        for (language in ArticleSceneTexts.languages) {
            val table = ArticleSceneTexts.table(language)
            assertEquals(all.map { it.id }.toSet() + "ui", table.keys, language)
            assertEquals(4, ArticleSceneTexts.player(language).size)
            for (scene in all) {
                val steps = ArticleSceneTexts.steps(scene.id, language)
                assertEquals(scene.steps, steps.size, "$language ${scene.id}")
                assertTrue(steps.all { it.isNotBlank() && it.trim() == it }, "$language ${scene.id}")
            }
        }
    }

    /** Aucune forme impossible, à aucun moment, et un dessin qui reste léger pour le téléphone. */
    @Test
    fun scenesDrawCleanlyAllAlong() {
        val pen = Checker()
        for (scene in all) for (i in 0..scene.steps * 60) {
            val t = (scene.steps * 0.9995f) * i / (scene.steps * 60)
            pen.start("${scene.id} à $t")
            scene.draw(pen, t)
            assertTrue(pen.shapes in 1..1300, "${pen.where} : ${pen.shapes} formes")
            assertTrue(pen.gradients <= 26, "${pen.where} : ${pen.gradients} dégradés")
        }
    }

    @Test
    fun unknownLanguageFallsBackToEnglish() {
        assertEquals(ArticleSceneTexts.steps("roche_pegmatite", "en"), ArticleSceneTexts.steps("roche_pegmatite", "ja"))
    }

    private class Checker : ScenePen {
        var where = ""; var shapes = 0; var gradients = 0
        fun start(at: String) { where = at; shapes = 0; gradients = 0 }
        private fun number(v: Float) = assertTrue(v.isFinite() && v > -20000f && v < 20000f, "$where : coordonnée $v")
        private fun path(p: ScenePath) { shapes++; for (i in 0 until p.ptCount) number(p.pts[i]); assertTrue(p.opCount > 0 && p.ops[0] == ScenePath.MOVE, "$where : tracé sans départ") }
        override fun fill(path: ScenePath, ink: Ink) {
            path(path)
            if (ink is Ink.Radial) { gradients++; assertTrue(ink.r > 0f && ink.colors.size in 2..3, "$where : halo sans rayon ou à plus de 3 couleurs") }
            if (ink is Ink.Linear) { gradients++; assertTrue(ink.colors.size in 2..3 && (ink.x0 != ink.x1 || ink.y0 != ink.y1), "$where : dégradé sans longueur ou à plus de 3 couleurs") }
        }
        override fun stroke(path: ScenePath, color: Int, width: Float) { path(path); assertTrue(width >= 0f, "$where : trait $width") }
        override fun disc(x: Float, y: Float, r: Float, color: Int) { shapes++; number(x); number(y); number(r) }
        override fun clip(path: ScenePath, draw: () -> Unit) { path(path); draw() }
    }
}
