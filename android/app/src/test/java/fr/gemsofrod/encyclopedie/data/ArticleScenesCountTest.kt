package fr.gemsofrod.encyclopedie.data

import fr.gemsofrod.encyclopedie.scene.ClassificationScenes
import fr.gemsofrod.encyclopedie.scene.CrystalScenes
import fr.gemsofrod.encyclopedie.scene.InstrumentScenes
import fr.gemsofrod.encyclopedie.scene.RockScenes
import fr.gemsofrod.encyclopedie.scene.TreatmentScenes
import org.junit.Assert.assertEquals
import org.junit.Test

/** Chaque fiche d'article a son animation, dans chaque langue : une fiche ajoutée sans la sienne se voit ici. */
class ArticleScenesCountTest {
    @Test
    fun everyEntryHasItsScene() = ArticleSceneTexts.languages.forEach { l ->
        assertEquals(l, RockScenes.all.size, RochesMeresInfo.page(l).roches.size)
        assertEquals(l, CrystalScenes.all.size, CrystalSystemsInfo.page(l).systems.size)
        assertEquals(l, TreatmentScenes.all.size, TreatmentsInfo.page(l).traitements.size)
        assertEquals(l, InstrumentScenes.all.size, GemInstrumentsInfo.page(l).instruments.size)
        assertEquals(l, ClassificationScenes.meteorites.size, MeteoriteClassificationInfo.page(l).familles.size)
        assertEquals(l, ClassificationScenes.fossiles.size, FossileClassificationInfo.page(l).familles.size)
        assertEquals(l, ClassificationScenes.coquillages.size, CoquillageClassificationInfo.page(l).familles.size)
    }

    /** L'ordre des systèmes cristallins suit celui des scènes. */
    @Test
    fun crystalScenesFollowTheArticle() = assertEquals(
        listOf("cristal_cubique", "cristal_quadratique", "cristal_hexagonal", "cristal_monoclinique", "cristal_orthorhombique", "cristal_triclinique"),
        CrystalSystemsInfo.page("fr").systems.map { "cristal_" + it.shape.name.lowercase() }
    )
}
