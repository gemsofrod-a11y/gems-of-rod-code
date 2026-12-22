package fr.gemsofrod.encyclopedie.ui

import android.graphics.Bitmap
import android.util.LruCache
import java.lang.ref.SoftReference

/**
 * Photos déjà décodées, gardées en mémoire (un huitième de celle accordée à
 * l'app, 64 Mo au plus) : revenir en arrière ou refaire défiler une liste ne
 * relit pas les fichiers.
 */
internal object PhotoCache {
    private const val MAX_KB = 64 * 1024
    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt().coerceIn(4 * 1024, MAX_KB)
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.allocationByteCount / 1024).coerceAtLeast(1)
    }

    @Volatile
    private var gemSheetRef: SoftReference<Bitmap>? = null

    /** Planche de la pierre 3D (voir RotatingGem) : grande, donc libérée si le téléphone manque de mémoire. */
    var gemSheet: Bitmap?
        get() = gemSheetRef?.get()
        set(value) {
            gemSheetRef = value?.let { SoftReference(it) }
        }

    operator fun get(key: String): Bitmap? = cache.get(key)

    fun decode(key: String, load: () -> Bitmap?): Bitmap? {
        cache.get(key)?.let { return it }
        // Mémoire insuffisante ou fichier abîmé : la photo manque, l'écran reste utilisable.
        val bitmap = try {
            load()
        } catch (_: Exception) {
            null
        } catch (_: OutOfMemoryError) {
            cache.evictAll()
            null
        }
        return bitmap?.also { cache.put(key, it) }
    }
}

/**
 * Mode des tests de captures d'écran, qui dessinent l'écran sans attendre :
 * photos décodées immédiatement plutôt qu'en arrière-plan, pierres immobiles.
 */
internal object CaptureMode {
    var active = false
}
