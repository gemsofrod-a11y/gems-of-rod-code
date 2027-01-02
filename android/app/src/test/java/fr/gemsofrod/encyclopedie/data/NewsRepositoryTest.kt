package fr.gemsofrod.encyclopedie.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], application = android.app.Application::class)
class NewsRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        NewsRepository.reload(context)
        NewsRepository.resetAsUpdated()
    }

    @Test
    fun everyNewGemExists() {
        val ids = NewsRepository.newGems.values.flatten()
        assertEquals(emptyList<String>(), ids.filter { GemsRepository.byId(it) == null })
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun staysUntilOpenedThenNeverComesBack() {
        val key = NewsRepository.gem("colombianite")
        NewsRepository.reload(context)
        assertTrue(NewsRepository.isNew(key))
        NewsRepository.markSeen(key)
        assertFalse(NewsRepository.isNew(key))
        NewsRepository.reload(context)
        assertFalse("revenue au lancement suivant", NewsRepository.isNew(key))
        assertTrue("les autres restent", NewsRepository.isNew(NewsRepository.gem("tektite")))
    }

    @Test
    fun oldContentIsNeverNew() {
        assertFalse(NewsRepository.isNew(NewsRepository.gem("rubis")))
        assertFalse(NewsRepository.isNew("quiz"))
    }

    @Test
    fun everyNewGemHasAWayMarked() {
        val colors = GemColorCategory.entries.filter { NewsRepository.isNew(NewsRepository.color(it)) }
        val reachable = (colors.flatMap { GemsRepository.byColor(it) } + GemsRepository.organiques()).map { it.id }.toSet()
        assertEquals(emptyList<String>(), NewsRepository.newGems.values.flatten().filter { it !in reachable })
    }
}
