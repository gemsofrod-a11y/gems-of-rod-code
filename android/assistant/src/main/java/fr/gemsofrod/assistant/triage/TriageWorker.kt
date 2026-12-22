package fr.gemsofrod.assistant.triage

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import fr.gemsofrod.assistant.AppConfig
import fr.gemsofrod.assistant.ai.ClassificationDecision
import fr.gemsofrod.assistant.ai.Classifier
import fr.gemsofrod.assistant.auth.GoogleAuthManager
import fr.gemsofrod.assistant.auth.TokenStore
import fr.gemsofrod.assistant.data.LocalStore
import fr.gemsofrod.assistant.gmail.GmailClient
import fr.gemsofrod.assistant.gmail.ParsedEmail
import fr.gemsofrod.assistant.security.MailScanner
import fr.gemsofrod.assistant.security.MailSecurity

/** Cycle de triage automatique en tâche de fond — port Kotlin de
 * backend/app/triage.py : parcourt les nouveaux emails, les fait classer,
 * et applique l'action correspondant à l'autonomie choisie (voir
 * ai/Classifier.kt). Tourne périodiquement via WorkManager (voir
 * TriageScheduler) — au moins toutes les 15 minutes, le minimum
 * qu'Android autorise pour un travail périodique (contre 5 minutes en
 * continu côté serveur).
 */
class TriageWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val tokenStore = TokenStore(applicationContext)
        // Sans clé Anthropic, le tri tourne quand même : analyse de sécurité et
        // règles gratuites ; seuls les emails qui demandent Claude restent intacts.
        val apiKey = tokenStore.anthropicApiKey

        val authManager = GoogleAuthManager(applicationContext, tokenStore)
        if (!authManager.isSignedIn) {
            authManager.dispose()
            return Result.success()
        }

        val gmailClient = GmailClient(authManager)
        val localStore = LocalStore(applicationContext)

        return try {
            runCycle(gmailClient, localStore, apiKey, tokenStore.virusTotalApiKey)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        } finally {
            authManager.dispose()
        }
    }

    private suspend fun runCycle(gmailClient: GmailClient, localStore: LocalStore, apiKey: String, virusTotalKey: String) {
        val messages = gmailClient.searchMessages(TRIAGE_QUERY, TRIAGE_MAX_RESULTS)
        for (meta in messages) {
            if (localStore.isProcessed(meta.id)) continue
            try {
                processOne(meta.id, gmailClient, localStore, apiKey, virusTotalKey)
            } catch (e: Exception) {
                localStore.logAction(meta.id, "triage_error", e.message ?: "erreur inconnue")
            }
        }
    }

    private suspend fun processOne(
        messageId: String,
        gmailClient: GmailClient,
        localStore: LocalStore,
        apiKey: String,
        virusTotalKey: String,
    ) {
        val email = gmailClient.getMessage(messageId)
        val subject = email.subject.ifBlank { "(sans objet)" }

        // 1. Sécurité d'abord (liens, pièces jointes, images, expéditeur) — voir
        // security/MailScanner.kt. Rien n'est ouvert ni visité, seulement lu.
        val security = runCatching { MailSecurity.analyze(gmailClient, email, virusTotalKey) }
            .onFailure { localStore.logAction(messageId, "security_error", it.message ?: "erreur inconnue") }
            .getOrNull()
        if (security != null) {
            MailSecurity.labelFor(security)?.let { gmailClient.addLabel(messageId, it) }
            if (security.level != MailScanner.Level.SUR || security.hasContentToCheck) {
                localStore.logAction(messageId, "security_scan", security.toText())
            }
        }
        if (security != null && security.level == MailScanner.Level.DANGER) {
            // Email dangereux : aucune action automatique (pas de réponse, pas de
            // désabonnement — ce serait visiter un lien piégé), il reste dans la
            // boîte de réception, étiqueté, et Sébastien est prévenu.
            localStore.createPending(
                messageId = messageId,
                threadId = email.threadId,
                fromAddr = email.from,
                subject = email.subject,
                snippet = email.snippet,
                category = "security_danger",
                reasoning = "⚠ SÉCURITÉ — ${security.summary()}",
                suggestedReply = null,
            )
            Notifications.notifySecurity(applicationContext, subject, email.from, security.summary())
            localStore.markProcessed(messageId, "security_danger")
            return
        }
        val suspicious = security?.level == MailScanner.Level.ATTENTION

        // 2. Règles gratuites pour les cas évidents, sinon Claude Haiku.
        val free = FreeRules.decide(email)
        val decision = when {
            free != null -> ClassificationDecision(free.category, free.reasoning, free.label, null)
            apiKey.isNotBlank() -> Classifier.classifyEmail(apiKey, AppConfig.TRIAGE_MODEL, email)
            else -> {
                // Pas de clé : on laisse l'email tel quel dans la boîte de réception.
                localStore.logAction(messageId, "unclassified_no_key", subject)
                localStore.markProcessed(messageId, "unclassified")
                return
            }
        }
        if (free != null) localStore.logAction(messageId, "free_rule", free.reasoning)
        var category = decision.category
        // Email « à vérifier » : jamais de réponse automatique.
        if (suspicious && category == "auto_reply") category = "needs_confirmation"
        val securityNote = security?.takeIf { it.hasContentToCheck || suspicious }?.let { "Sécurité : ${it.summary()}\n" } ?: ""

        when (category) {
            "ignore" -> {
                if (looksLikeSpam(email)) gmailClient.markSpam(messageId) else gmailClient.markRead(messageId)
                localStore.logAction(messageId, "auto_ignore", decision.reasoning)
            }
            "auto_delete" -> {
                // Email suspect : on ne suit pas son lien de désabonnement.
                if (!suspicious) {
                    val unsub = gmailClient.unsubscribe(messageId)
                    localStore.logAction(messageId, "auto_unsubscribe", unsub.detail)
                }
                gmailClient.trashMessage(messageId)
                localStore.logAction(messageId, "auto_delete", subject)
            }
            "auto_triage" -> {
                decision.suggestedLabel?.let { gmailClient.addLabel(messageId, it) }
                gmailClient.addLabel(messageId, LABEL_AUTO_TRAITE)
                gmailClient.archiveMessage(messageId)
                localStore.logAction(messageId, "auto_triage", decision.reasoning)
            }
            "auto_reply" -> {
                val reply = decision.suggestedReply
                if (!reply.isNullOrBlank()) {
                    gmailClient.sendReply(messageId, reply)
                    gmailClient.addLabel(messageId, LABEL_AUTO_REPONDU)
                    gmailClient.archiveMessage(messageId)
                    localStore.logAction(messageId, "auto_reply", reply)
                } else {
                    category = "needs_confirmation"
                }
            }
        }

        if (category == "needs_confirmation") {
            gmailClient.addLabel(messageId, LABEL_EN_ATTENTE)
            localStore.createPending(
                messageId = messageId,
                threadId = email.threadId,
                fromAddr = email.from,
                subject = email.subject,
                snippet = email.snippet,
                category = category,
                reasoning = securityNote + decision.reasoning,
                suggestedReply = decision.suggestedReply,
            )
            localStore.logAction(messageId, "queued_for_confirmation", decision.reasoning)
            Notifications.notifyPending(applicationContext, subject, email.from)
        }

        localStore.markProcessed(messageId, category)
    }

    private fun looksLikeSpam(email: ParsedEmail): Boolean =
        email.bodyText.lowercase().contains("unsubscribe") && "SPAM" !in email.labels

    companion object {
        const val UNIQUE_WORK_NAME = "saphir_triage"
        private const val TRIAGE_QUERY = "in:inbox is:unread"
        private const val TRIAGE_MAX_RESULTS = 20
        private const val LABEL_AUTO_TRAITE = "GoR-Traité auto"
        private const val LABEL_AUTO_REPONDU = "GoR-Répondu auto"
        private const val LABEL_EN_ATTENTE = "GoR-En attente"
    }
}
