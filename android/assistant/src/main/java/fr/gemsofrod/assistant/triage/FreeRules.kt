package fr.gemsofrod.assistant.triage

import fr.gemsofrod.assistant.gmail.ParsedEmail
import java.util.Locale

/**
 * Règles gratuites du tri automatique : décident seules, sans appeler Claude,
 * pour les cas évidents (newsletters et publicités, notifications automatiques
 * de services). Demandées par Sébastien le 13/12/2026 pour réduire le coût de
 * Saphir : tout ce qui n'est pas tranché ici part chez Claude Haiku.
 *
 * Règle d'or, héritée du classificateur : en cas de doute on ne décide pas
 * (renvoie null → Claude), et entre « supprimer » et « archiver » on archive.
 * Un email qui parle de devis, commande, rendez-vous, facture… n'est jamais
 * tranché ici, même s'il vient d'une adresse automatique (formulaire du site,
 * plateforme de vente…).
 *
 * Kotlin pur (testé sur JVM par FreeRulesTest).
 */
object FreeRules {

    data class Decision(val category: String, val reasoning: String, val label: String?)

    /** Mots qui imposent un vrai examen par Claude (sujet ou début du corps). */
    private val BUSINESS = Regex(
        "(?iU)\\b(devis|estimation|chiffrage|tarif|prix|rendez[- ]vous|rdv|formulaire|nouveau message|" +
            "vous a (envoyé|écrit)|demande|question|réclamation|litige|remboursement|retour produit|" +
            "facture|reçu|paiement|virement|commande|livraison|expédi|colis|order|invoice|receipt|payment|" +
            "contrat|signature|impôt|urssaf|douane|banque|sécurité|connexion|mot de passe|code de vérification|" +
            "bague|bijou|pierre|diamant|saphir|rubis|émeraude|gemme|carat|lapidaire|sertissage)",
    )

    /** Sujet transactionnel : une « promotion » qui en parle part chez Claude
     * (confirmation de commande d'un fournisseur classée Promotions par Gmail…). */
    private val TRANSACTIONAL_SUBJECT = Regex(
        "(?iU)\\b(facture|reçu|votre commande|commande n|confirmation|expédi|livraison|colis|paiement|" +
            "remboursement|devis|rendez[- ]vous|order|invoice|receipt|shipped|payment)",
    )

    /** Adresses d'envoi automatique (personne ne lit les réponses). */
    private val AUTOMATED_SENDER = Regex(
        "(?i)(^|[._+-])(no-?reply|do-?not-?reply|ne-?pas-?repondre|nepasrepondre|notifications?|notify|" +
            "alerts?|mailer-daemon|postmaster|bounce[s]?|news|newsletter|info-?lettre|marketing|promo)([._+-]|@)",
    )

    private fun address(from: String): String =
        (Regex("<([^>]+)>").find(from)?.groupValues?.get(1) ?: from).trim().lowercase(Locale.ROOT)

    fun decide(email: ParsedEmail): Decision? {
        val labels = email.labels.toSet()
        val addr = address(email.from)
        val bulk = email.listUnsubscribe.isNotBlank() || email.listId.isNotBlank() ||
            email.precedence.lowercase(Locale.ROOT).trim() in setOf("bulk", "list", "junk")
        val automated = AUTOMATED_SENDER.containsMatchIn(addr) ||
            email.autoSubmitted.isNotBlank() && !email.autoSubmitted.equals("no", ignoreCase = true)
        val text = email.subject + "\n" + email.bodyText.take(1500)
        val business = BUSINESS.containsMatchIn(text)

        // Message déjà au spam ou dans la corbeille : rien à faire.
        if ("SPAM" in labels || "TRASH" in labels) return null

        // 1. Publicité ou newsletter : classée « Promotions » par Gmail ET envoi
        //    de masse (lien de désabonnement, liste de diffusion).
        // Le corps d'une pub parle toujours de prix : seul le sujet compte ici.
        if ("CATEGORY_PROMOTIONS" in labels && bulk && !TRANSACTIONAL_SUBJECT.containsMatchIn(email.subject)) {
            return Decision("auto_delete", "Règle gratuite : publicité/newsletter (onglet Promotions, envoi de masse).", null)
        }

        // 2. Notification automatique d'un service (réseaux sociaux, mises à jour) :
        //    étiquetée et archivée, jamais supprimée.
        val serviceTab = labels.any { it in setOf("CATEGORY_UPDATES", "CATEGORY_SOCIAL", "CATEGORY_FORUMS") }
        if (serviceTab && "CATEGORY_PERSONAL" !in labels && (automated || bulk) && !business) {
            val label = if ("CATEGORY_SOCIAL" in labels) "Réseaux sociaux" else "Notifications"
            return Decision("auto_triage", "Règle gratuite : notification automatique d'un service.", label)
        }

        return null
    }
}
