package fr.gemsofrod.encyclopedie.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import fr.gemsofrod.encyclopedie.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Retrouve l'Activity sous-jacente d'un [Context] Compose. `LocalContext.current`
 * n'est pas toujours l'Activity elle-même : Compose peut fournir un
 * `ContextWrapper` (ex. thème, decor view) autour de celle-ci. Un simple
 * `context as? Activity` échoue alors silencieusement — notamment pour
 * `Activity.recreate()`, nécessaire au rechargement des ressources après un
 * changement de langue.
 */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Ouvre un lien web, ou le dit si le téléphone n'a aucune application pour l'ouvrir (au lieu de planter). */
fun Context.openWebLink(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(this, R.string.link_open_error, Toast.LENGTH_LONG).show() }
}

/**
 * Exécute une action qui écrit ou partage un fichier : si elle échoue
 * (mémoire pleine, stockage saturé…), l'utilisateur en est averti et l'écran
 * reste utilisable. Renvoie false en cas d'échec.
 */
suspend fun Context.reportingFailure(action: suspend () -> Unit): Boolean = try {
    action()
    true
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Toast.makeText(this, R.string.action_failed, Toast.LENGTH_LONG).show()
    false
}

/** Crée un fichier hors du fil principal puis ouvre le partage Android. Renvoie false si l'un des deux a échoué. */
suspend fun Context.shareGeneratedFile(mimeType: String, chooserTitle: String, generate: () -> File): Boolean =
    reportingFailure {
        val file = withContext(Dispatchers.IO) { generate() }
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, chooserTitle))
    }
