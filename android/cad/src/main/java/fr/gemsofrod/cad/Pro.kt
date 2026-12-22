package fr.gemsofrod.cad

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Une formule Studio Pro telle que Google Play la propose (prix et essai venus de Play, dans la devise de l'acheteur). */
data class ProOffer(val id: String, val title: String, val price: String, val detail: String)

/**
 * État Studio Pro, partagé par toute l'app. Rempli par Store (src/atelier : toujours Pro ;
 * src/play : Google Play Billing). Version gratuite (règles de Sébastien, 12/12/2026 : « donner l'envie
 * de payer ») : bijoux classiques et quelques modèles, une sélection du catalogue (le reste est montré
 * verrouillé), rendu signé d'un filigrane, 3 projets. Pro : création libre et mode Dessin, tout le catalogue,
 * exports STL/3MF/OBJ et plans PDF, rendu sans filigrane, vidéo 360°, projets et bibliothèque illimités,
 * chiffrage avec ses propres tarifs.
 */
object Pro {
    const val FREE_PROJECTS = 3
    var active by mutableStateOf(false)
    var offers by mutableStateOf<List<ProOffer>>(emptyList())
    /** Message à montrer (achat en attente, Google Play indisponible…). */
    var message by mutableStateOf<String?>(null)
    var busy by mutableStateOf(false)
    /** Ouvre l'écran Studio Pro pour une fonction verrouillée (branché par l'app au démarrage). */
    var onLocked: (String) -> Unit = {}
    /** Fonction réservée : l'action si Pro est actif, sinon l'écran des formules. */
    fun ask(reason: String, action: () -> Unit) { if (active) action() else onLocked(reason) }
}

/**
 * Ce qui reste ouvert dans la version gratuite. Tout le reste du catalogue est montré, avec un cadenas :
 * on voit ce que Pro apporte. Les réglages déjà présents dans un projet ne sont jamais retirés.
 */
object Free {
    /** Cases « Créer de A à Z » ouvertes : la création libre et le collier libre sont Pro. */
    val creations = setOf("chevaliere", "pendentif", "jonc", "creole", "boucle", "pendante", "contour", "collier", "oreille")
    val templates = setOf("solitaire", "halo", "trilogie")
    val gems = setOf("diamant", "rubis", "saphir", "emeraude")
    val cuts = setOf("rond", "ovale", "poire")
    val shanks = setOf("droit", "effile", "fendu", "chevaliere", "bombe")
    val settings = setOf("griffes", "clos", "demi-clos", "clos-ras")
    /** Motifs, breloques et gravures : les premiers de chaque famille. */
    const val PER_FAMILY = 3
    fun allows(kind: String, id: String): Boolean = when (kind) {
        "gem", "accentGem" -> id in gems
        "cut" -> id in cuts
        "shank" -> id in shanks
        "setting" -> id in settings
        else -> true
    }
}
