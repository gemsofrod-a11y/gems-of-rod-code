package fr.gemsofrod.encyclopedie

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.compose.runtime.snapshots.Snapshot
import fr.gemsofrod.encyclopedie.ui.CaptureMode
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.FileOutputStream

/**
 * À appeler avant d'ouvrir l'activité dans un test de capture : les photos
 * sont décodées tout de suite et les pierres ne tournent pas d'elles-mêmes
 * (une rotation sans fin empêcherait l'écran d'être un jour au repos).
 */
fun prepareScreenCapture() {
    CaptureMode.active = true
}

/** Laisse les animations en cours aller jusqu'au bout. */
fun settle() = repeat(3) {
    // D'un test à l'autre, Compose peut perdre son abonnement aux
    // changements d'état faits hors composition : on les annonce nous-mêmes.
    Snapshot.sendApplyNotifications()
    shadowOf(Looper.getMainLooper()).idle()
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
