package fr.gemsofrod.encyclopedie.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.nio.charset.Charset

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], application = android.app.Application::class)
class StockImportTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val header = "Nom;Référence;Poids (ct);Taille;Couleur;Pureté;Traitement;N° certificat;Laboratoire;Fournisseur;Date d'achat;Coût d'achat (€);Prix de vente (€);Statut;Notes;Photo"

    private fun row(nom: String, ref: String = "", poids: String = "", cout: String = "", prix: String = "", statut: String = "EN_STOCK") =
        "$nom;$ref;$poids;;;;;;;;;$cout;$prix;$statut;;"

    private fun import(vararg rows: String, charset: Charset = Charsets.UTF_8) =
        StockCsvImporter.importBytes(context, (listOf(header) + rows).joinToString("\n").toByteArray(charset))

    @Before
    fun setUp() {
        StockRepository.init(context)
        clear()
    }

    @After
    fun clear() = StockRepository.allItems().forEach { StockRepository.deleteItem(it.id) }

    @Test
    fun readsFrenchDecimals() {
        import(row("Saphir", poids = "1,25", cout = "1 250,50 €", prix = "2.400,00"))
        val item = StockRepository.allItems().single()
        assertEquals(1.25, item.poidsCarats!!, 1e-9)
        assertEquals(1250.5, item.coutAchat!!, 1e-9)
        assertEquals(2400.0, item.prixVente!!, 1e-9)
    }

    @Test
    fun readsWindowsEncodedFile() {
        import(row("Émeraude dorée"), charset = Charset.forName("windows-1252"))
        assertEquals("Émeraude dorée", StockRepository.allItems().single().nom)
    }

    @Test
    fun reimportUpdatesWithoutLosingWhatTheFileDoesNotSay() {
        import(row("Rubis", ref = "R1", poids = "2", cout = "900"))
        val first = StockRepository.allItems().single()
        StockRepository.updateItem(first.copy(catalogGemId = "rubis", acheteurNom = "Acheteur test"))
        val result = import(row("Rubis", ref = "R1", poids = "2", cout = "illisible", prix = "1500"))
        val item = StockRepository.allItems().single()
        assertEquals(1, result.updated)
        assertEquals(first.id, item.id)
        assertEquals("rubis", item.catalogGemId)
        assertEquals("Acheteur test", item.acheteurNom)
        assertEquals(900.0, item.coutAchat!!, 1e-9)
        assertEquals(1500.0, item.prixVente!!, 1e-9)
    }

    @Test
    fun emptyCellClearsTheValue() {
        import(row("Rubis", ref = "R1", poids = "2", cout = "900"))
        import(row("Rubis", ref = "R1", poids = "2"))
        assertNull(StockRepository.allItems().single().coutAchat)
    }

    @Test
    fun identicalRowsAndDistinctReferencesStaySeparate() {
        val result = import(row("Grenat", poids = "1"), row("Grenat", poids = "1"), row("Spinelle", "A", "1"), row("Spinelle", "B", "1"))
        assertEquals(4, result.imported)
        assertEquals(4, StockRepository.allItems().size)
        val again = import(row("Grenat", poids = "1"), row("Grenat", poids = "1"), row("Spinelle", "A", "1"), row("Spinelle", "B", "1"))
        assertEquals(4, again.updated)
        assertEquals(4, StockRepository.allItems().size)
    }

    @Test
    fun brokenArchiveImportsNothingAndDoesNotCrash() {
        val result = StockCsvImporter.importBytes(context, byteArrayOf(0x50, 0x4B, 3, 4, 9, 9, 9, 1, 2))
        assertEquals(0, result.imported)
    }

    @Test
    fun damagedEntryDoesNotHideTheFollowingOnes() {
        val prefs = context.getSharedPreferences("test_liste", Context.MODE_PRIVATE)
        val raw = """[{"nom":"un"},{"autre":1},{"nom":"trois"}]"""
        prefs.edit().putString("cle", raw).commit()
        val read = prefs.readJsonList("cle") { it.getString("nom") }
        assertEquals(listOf("un", "trois"), read)
        assertEquals(raw, prefs.getString("cle$JSON_BACKUP_SUFFIX", null))
        prefs.edit().clear().putString("cle", "pas du json").commit()
        assertTrue(prefs.readJsonList("cle") { it.getString("nom") }.isEmpty())
        assertNotNull(prefs.getString("cle$JSON_BACKUP_SUFFIX", null))
    }

    @Test
    fun healthyListLeavesNoBackup() {
        val prefs = context.getSharedPreferences("test_saine", Context.MODE_PRIVATE)
        prefs.edit().putString("cle", """[{"nom":"un"}]""").commit()
        assertEquals(listOf("un"), prefs.readJsonList("cle") { it.getString("nom") })
        assertNull(prefs.getString("cle$JSON_BACKUP_SUFFIX", null))
    }

    @Test
    fun favoritesKeepTheirOrder() {
        assertEquals(listOf("c", "a", "b"), orderedFavorites(setOf("a", "b", "c"), listOf("c", "a", "b")))
        // favoris d'une ancienne version, sans ordre connu : avant les autres
        assertEquals(listOf("x", "y", "b", "a"), orderedFavorites(setOf("a", "b", "x", "y"), listOf("b", "supprimé", "a")))
        assertEquals(emptyList<String>(), orderedFavorites(emptySet(), listOf("")))
    }

    @Test
    fun quizNeverAsksTheSameThingTwice() {
        repeat(200) {
            val quiz = QuizEngine.generateQuiz()
            assertEquals(QuizEngine.QUESTION_COUNT, quiz.size)
            assertEquals(quiz.size, quiz.map { it.subjectKey }.distinct().size)
        }
    }
}
