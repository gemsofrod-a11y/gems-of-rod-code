package fr.gemsofrod.encyclopedie

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.compose.runtime.snapshots.Snapshot
import fr.gemsofrod.encyclopedie.ui.CaptureMode
import org.robolectric.Shadows.shadowOf
import org.robolectric.Robolectric
import org.robolectric.android.controller.ActivityController
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * À appeler avant d'ouvrir l'activité dans un test de capture : les photos
 * sont décodées tout de suite et les pierres ne tournent pas d'elles-mêmes
 * (une rotation sans fin empêcherait l'écran d'être un jour au repos).
 */
fun prepareScreenCapture() {
    CaptureMode.active = true
}

/** Laisse les animations en cours aller jusqu'au bout, image par image. */
fun settle(millis: Long = 1600) = repeat((millis / 16).toInt()) {
    Snapshot.sendApplyNotifications()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
}

private var opened: ActivityController<MainActivity>? = null

/**
 * Ouvre l'app pour une capture, après avoir refermé la précédente. Une image
 * encore attendue par une activité abandonnée bloquerait l'horloge d'affichage
 * de tous les tests suivants : [closeCapture] est à appeler en fin de test.
 */
fun launchForCapture(): MainActivity {
    closeCapture()
    prepareScreenCapture()
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    opened = controller
    return controller.get()
}

fun closeCapture() {
    val controller = opened ?: return
    opened = null
    controller.pause().stop().destroy()
    settle(320)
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
