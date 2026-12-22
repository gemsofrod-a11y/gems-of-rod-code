package fr.gemsofrod.encyclopedie.ui

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Résout un drawable par nom (voir [rememberDrawableResId]) et le décode à une
 * résolution proche de sa taille d'affichage, plutôt qu'à sa résolution
 * intrinsèque comme le ferait painterResource(). Les photos de gemmes vivent
 * dans drawable-nodpi (aucun sous-échantillonnage par densité) et proviennent
 * pour beaucoup de téléchargements Wikimedia Commons non redimensionnés —
 * certaines décodent à ~45 Mo en mémoire pleine résolution alors qu'elles ne
 * s'affichent jamais qu'en vignette de quelques dizaines de dp.
 *
 * Le décodage se fait hors du fil d'affichage (le défilement reste fluide) :
 * le painter renvoyé a tout de suite les bonnes proportions, montre un fond
 * neutre, puis la photo en fondu. Renvoie null si le nom ne résout à aucune
 * image.
 */
@Composable
fun rememberSampledDrawablePainter(name: String?, targetSize: Dp): Painter? {
    val resources = LocalContext.current.resources
    val resId = rememberDrawableResId(name)
    val targetPx = with(LocalDensity.current) { targetSize.roundToPx() }
    val placeholder = MaterialTheme.colorScheme.surfaceVariant
    val key = "$name@$targetPx"
    val painter = remember(resId, targetPx, placeholder) {
        if (resId == 0) return@remember null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(resources, resId, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@remember null
        // Facteur 2 de marge par rapport à la taille cible : les vignettes
        // sont souvent recadrées (ContentScale.Crop) sur un appareil à forte
        // densité, une marge évite un flou perceptible tout en restant très
        // loin de la résolution source.
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > targetPx * 2 || bounds.outHeight / sampleSize > targetPx * 2) {
            sampleSize *= 2
        }
        AsyncPhotoPainter(
            intrinsicSize = Size(bounds.outWidth.toFloat() / sampleSize, bounds.outHeight.toFloat() / sampleSize),
            sampleSize = sampleSize,
            placeholder = placeholder
        ).apply {
            val ready = if (PhotoCache.decodeSynchronously) decode(resources, resId, key, sampleSize) else PhotoCache[key]
            if (ready != null) show(ready)
        }
    } ?: return null
    LaunchedEffect(painter) {
        if (painter.isShown) return@LaunchedEffect
        val bitmap = withContext(Dispatchers.IO) { decode(resources, resId, key, painter.sampleSize) } ?: return@LaunchedEffect
        painter.show(bitmap, alpha = 0f)
        Animatable(0f).animateTo(1f, tween(220)) { painter.fade = value }
    }
    return painter
}

private fun decode(resources: Resources, resId: Int, key: String, sampleSize: Int): Bitmap? = PhotoCache.decode(key) {
    BitmapFactory.decodeResource(resources, resId, BitmapFactory.Options().apply { inSampleSize = sampleSize })
}

private class AsyncPhotoPainter(
    override val intrinsicSize: Size,
    val sampleSize: Int,
    private val placeholder: Color
) : Painter() {
    private var image by mutableStateOf<ImageBitmap?>(null)
    var fade by mutableFloatStateOf(1f)
    private var layerAlpha = 1f
    private var filter: ColorFilter? = null

    val isShown: Boolean get() = image != null

    fun show(bitmap: Bitmap, alpha: Float = 1f) {
        fade = alpha
        image = bitmap.asImageBitmap()
    }

    override fun applyAlpha(alpha: Float): Boolean {
        layerAlpha = alpha
        return true
    }

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        filter = colorFilter
        return true
    }

    override fun DrawScope.onDraw() {
        val shown = image
        if (shown == null || fade < 1f) drawRect(placeholder, alpha = layerAlpha)
        if (shown != null) {
            drawImage(
                image = shown,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = layerAlpha * fade,
                colorFilter = filter
            )
        }
    }
}
