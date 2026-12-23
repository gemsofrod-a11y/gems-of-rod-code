package fr.gemsofrod.gestion.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import fr.gemsofrod.gestion.widget.TableauSettings

/**
 * Saisie de la clé du widget « tableau de bord » (menu ⋮ → Widget tableau de
 * bord) : la même clé que DASH_KEY dans Cloudflare, gardée dans les
 * préférences privées du téléphone, jamais sauvegardée.
 */
@Composable
fun WidgetKeyDialog(onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var key by remember { mutableStateOf(TableauSettings(context).key) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.Card,
        title = { Text("Widget tableau de bord") },
        text = {
            Column {
                Text(
                    "Collez la clé du tableau de bord (réglage DASH_KEY du site dans Cloudflare). " +
                        "Ajoutez ensuite le widget « Tableau de bord » depuis l'écran d'accueil : " +
                        "appui long sur un espace vide → Widgets → Gems of Rod Gestion.",
                )
                Spacer(Modifier.height(12.dp))
                Field("Clé", key, { key = it })
            }
        },
        confirmButton = { TextButton(onClick = { onSave(key.trim()) }) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}
