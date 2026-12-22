package fr.gemsofrod.encyclopedie.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import fr.gemsofrod.encyclopedie.data.StockPhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Charge la photo d'une fiche de stock (voir [StockPhotoStorage]) sous-
 * échantillonnée à la taille d'affichage — même principe que
 * [rememberSampledDrawablePainter], mais depuis un fichier du stockage
 * interne plutôt qu'une ressource drawable. Renvoie null tant que la photo
 * n'est pas décodée (hors du fil d'affichage), ou s'il n'y en a pas. Chaque
 * photo enregistrée a son propre nom de fichier : la garder en mémoire sous
 * ce nom ne peut pas montrer une ancienne photo.
 */
@Composable
fun rememberStockPhotoBitmap(fileName: String?, targetSize: Dp): Bitmap? {
    val context = LocalContext.current
    val targetPx = with(LocalDensity.current) { targetSize.roundToPx() }
    val key = "stock/$fileName@$targetPx"
    fun load() = PhotoCache.decode(key) { StockPhotoStorage.loadSampledBitmap(context, fileName, targetPx) }
    var bitmap by remember(key) {
        mutableStateOf(if (fileName == null) null else if (PhotoCache.decodeSynchronously) load() else PhotoCache[key])
    }
    LaunchedEffect(key) {
        if (fileName != null && bitmap == null) bitmap = withContext(Dispatchers.IO) { load() }
    }
    return bitmap
}
