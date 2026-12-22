package fr.gemsofrod.assistant.security

import fr.gemsofrod.assistant.gmail.GmailClient
import fr.gemsofrod.assistant.gmail.ParsedEmail
import fr.gemsofrod.assistant.security.MailScanner.AttachmentInput
import fr.gemsofrod.assistant.security.MailScanner.EmailInput

/**
 * Relie MailScanner à la boîte Gmail : télécharge les pièces jointes en
 * mémoire (jamais enregistrées sur le téléphone, jamais ouvertes), lance
 * l'analyse, puis, si une clé VirusTotal est configurée, demande un second
 * avis. Utilisé par le tri automatique (TriageWorker) et par Saphir
 * (outil check_email_security).
 */
object MailSecurity {

    /** Au-delà, la pièce n'est pas téléchargée (et signalée « à vérifier »). */
    private const val MAX_ATTACHMENT_BYTES = 20 * 1024 * 1024

    const val LABEL_DANGER = "GoR-⚠ Dangereux"
    const val LABEL_ATTENTION = "GoR-⚠ À vérifier"
    const val LABEL_SUR = "GoR-✓ Sans danger"

    suspend fun analyze(gmailClient: GmailClient, email: ParsedEmail, virusTotalKey: String = ""): MailScanner.Report {
        val attachments = email.attachments.map { info ->
            val bytes = if (info.size in 0..MAX_ATTACHMENT_BYTES) {
                runCatching { gmailClient.getAttachmentBytes(email.id, info.attachmentId) }.getOrNull()
            } else null
            AttachmentInput(info.filename, info.mimeType, bytes, info.size)
        }
        val report = MailScanner.scan(
            EmailInput(
                from = email.from,
                replyTo = email.replyTo,
                returnPath = email.returnPath,
                authenticationResults = email.authenticationResults,
                subject = email.subject,
                bodyText = email.bodyText,
                bodyHtml = email.bodyHtml,
                attachments = attachments,
            )
        )
        if (virusTotalKey.isBlank() || !report.hasContentToCheck) return report
        val extra = runCatching { VirusTotalClient(virusTotalKey).check(report) }.getOrDefault(emptyList())
        return report.withFindings(extra)
    }

    fun labelFor(report: MailScanner.Report): String? = when (report.level) {
        MailScanner.Level.DANGER -> LABEL_DANGER
        MailScanner.Level.ATTENTION -> LABEL_ATTENTION
        // Un email sans lien ni pièce jointe n'a rien à « certifier » : pas d'étiquette.
        MailScanner.Level.SUR -> if (report.hasContentToCheck) LABEL_SUR else null
    }
}
