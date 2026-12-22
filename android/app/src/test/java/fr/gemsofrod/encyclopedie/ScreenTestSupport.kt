package fr.gemsofrod.encyclopedie

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.compose.runtime.snapshots.Snapshot
import fr.gemsofrod.encyclopedie.ui.PhotoCache
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowChoreographer
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * À appeler avant d'ouvrir l'activité dans un test de capture. L'accueil fait
 * tourner une pierre en continu : sans horloge figée, Robolectric attendrait
 * indéfiniment la fin de l'animation. Ici le temps n'avance que quand le test
 * le demande ([advance]), image par image, et les photos sont décodées tout de
 * suite au lieu d'arriver en arrière-plan.
 */
fun prepareScreenCapture() {
    ShadowChoreographer.setPaused(true)
    ShadowChoreographer.setFrameDelay(Duration.ofMillis(FRAME_MS))
    PhotoCache.decodeSynchronously = true
}

private const val FRAME_MS = 16L

/**
 * Laisse passer [millis] millisecondes d'animation, image par image : une
 * avance d'un seul bloc ne produirait qu'une image, donc aucune animation.
 */
fun advance(millis: Long) {
    val looper = shadowOf(Looper.getMainLooper())
    repeat(((millis + FRAME_MS - 1) / FRAME_MS).toInt()) {
        // D'un test à l'autre, Compose peut perdre son abonnement aux
        // changements d'état faits hors composition : on les annonce nous-mêmes.
        Snapshot.sendApplyNotifications()
        looper.idleFor(Duration.ofMillis(FRAME_MS))
    }
}

/** Met l'écran à la taille du téléphone simulé puis l'enregistre en PNG. */
fun View.layoutToScreen() {
    val metrics = resources.displayMetrics
    fun exactly(px: Int) = View.MeasureSpec.makeMeasureSpec(px, View.MeasureSpec.EXACTLY)
    measure(exactly(metrics.widthPixels), exactly(metrics.heightPixels))
    layout(0, 0, metrics.widthPixels, metrics.heightPixels)
}

fun View.saveScreen(file: File) {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    draw(Canvas(bitmap))
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
}
