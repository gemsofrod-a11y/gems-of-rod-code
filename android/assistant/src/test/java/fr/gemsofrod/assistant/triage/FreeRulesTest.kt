package fr.gemsofrod.assistant.triage

import fr.gemsofrod.assistant.gmail.ParsedEmail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FreeRulesTest {

    private fun email(
        from: String,
        subject: String,
        body: String = "",
        labels: List<String>,
        listUnsubscribe: String = "",
        listId: String = "",
        precedence: String = "",
    ) = ParsedEmail(
        id = "1", threadId = "1", messageIdHeader = "", from = from, to = "gemsofrod@gmail.com",
        subject = subject, date = "", snippet = body.take(80), bodyText = body, labels = labels,
        listUnsubscribe = listUnsubscribe, listUnsubscribePost = "", attachments = emptyList(),
        listId = listId, precedence = precedence,
    )

    private val unsub = "<https://exemple.fr/unsub?u=1>"

    @Test fun publicite_onglet_promotions_supprimee_sans_claude() {
        val d = FreeRules.decide(email("Boutique <promo@boutique.fr>", "-30 % sur toute la collection",
            "Profitez de nos prix exceptionnels sur les bagues", listOf("INBOX", "CATEGORY_PROMOTIONS"), unsub))
        assertEquals("auto_delete", d?.category)
    }

    @Test fun promotion_sans_envoi_de_masse_part_chez_claude() {
        assertNull(FreeRules.decide(email("Paul <paul@exemple.fr>", "Offre", "Bonjour", listOf("INBOX", "CATEGORY_PROMOTIONS"))))
    }

    @Test fun confirmation_de_commande_classee_promotions_part_chez_claude() {
        assertNull(FreeRules.decide(email("Fournisseur <no-reply@fournisseur.com>", "Confirmation de votre commande n°1234",
            "", listOf("INBOX", "CATEGORY_PROMOTIONS"), unsub)))
    }

    @Test fun notification_instagram_archivee_sans_claude() {
        val d = FreeRules.decide(email("Instagram <no-reply@mail.instagram.com>", "Marie a aimé votre publication",
            "Marie a aimé votre publication.", listOf("INBOX", "CATEGORY_SOCIAL"), unsub))
        assertEquals("auto_triage", d?.category)
        assertEquals("Réseaux sociaux", d?.label)
    }

    @Test fun notification_qui_parle_de_bague_part_chez_claude() {
        assertNull(FreeRules.decide(email("Instagram <no-reply@mail.instagram.com>", "Nouveau commentaire",
            "Marie : combien pour cette bague émeraude ?", listOf("INBOX", "CATEGORY_SOCIAL"), unsub)))
    }

    @Test fun formulaire_du_site_jamais_tranche_par_les_regles() {
        assertNull(FreeRules.decide(email("Site <noreply@gems-of-rod.fr>", "Nouveau message du formulaire de contact",
            "Bonjour, je souhaite un devis.", listOf("INBOX", "CATEGORY_UPDATES"))))
    }

    @Test fun email_personnel_jamais_tranche_par_les_regles() {
        assertNull(FreeRules.decide(email("Max Joy <maxime.maxjoy@gmail.com>", "Demande de devis sur mesure",
            "Je cherche à réaliser la réplique d'une bague.", listOf("INBOX", "CATEGORY_PERSONAL", "IMPORTANT"))))
    }

    @Test fun mise_a_jour_automatique_archivee() {
        val d = FreeRules.decide(email("GitHub <notifications@github.com>", "Run finished", "All jobs completed.",
            listOf("INBOX", "CATEGORY_UPDATES")))
        assertEquals("auto_triage", d?.category)
    }

    @Test fun mot_avec_accent_reconnu() {
        assertNull(FreeRules.decide(email("Alerts <alerts@service.com>", "Alerte", "Votre émeraude est prête",
            listOf("INBOX", "CATEGORY_UPDATES"))))
    }
}
