package fr.gemsofrod.cad

import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Traductions : remplacement des {n}, noms du moteur traduits morceau par morceau, fichiers de langue complets. */
class I18nTest {
    @After fun reset() { I18n.map = emptyMap() }

    @Test fun placeholdersAreFilled() {
        assertEquals("4 ouverts sur 78 · tout avec Studio Pro", tr("{0} ouverts sur {1} · tout avec Studio Pro", 4, 78))
        I18n.map = mapOf("{0} ouverts sur {1} · tout avec Studio Pro" to "{0} of {1} open · everything with Studio Pro")
        assertEquals("4 of 78 open · everything with Studio Pro", tr("{0} ouverts sur {1} · tout avec Studio Pro", 4, 78))
        assertEquals("Texte inconnu", tr("Texte inconnu"))   // clé absente : le français
    }

    @Test fun engineNamesAreTranslatedPieceByPiece() {
        I18n.map = mapOf("Rang {0}" to "Row {0}", "Bélière" to "Bail", "perle" to "bead", "Rubis" to "Ruby")
        assertEquals("Row 2 · Bail", trName("Rang 2 · Bélière"))
        assertEquals("Ruby", trName("Rubis"))
        assertEquals("Row 3 · bead rubis", trName("Rang 3 · perle rubis"))
        assertEquals("Pièce inconnue", trName("Pièce inconnue"))
    }

    /** Chaque langue livrée : JSON valide, aucune traduction vide, aucun {n} qui n'existe pas dans la clé. */
    @Test fun languageFilesAreConsistent() {
        val dir = File("src/main/assets/i18n")
        val files = dir.listFiles { f -> f.extension == "json" }.orEmpty()
        for (f in files) {
            val o = JSONObject(f.readText())
            for (k in o.keys()) {
                val v = o.getString(k)
                assertTrue("${f.name} : traduction vide pour « $k »", v.isNotBlank() || k.isBlank())
                val ph = Regex("\\{\\d+\\}")
                val allowed = ph.findAll(k).map { it.value }.toSet()
                ph.findAll(v).forEach { assertTrue("${f.name} : ${it.value} inventé dans « $v »", it.value in allowed) }
            }
        }
        assertEquals(I18n.LANGS.size - 1, files.size)   // une par langue, sauf le français (la clé)
    }
}
