package fr.gemsofrod.assistant.security

import java.net.URLDecoder
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.CRC32

/**
 * Analyse de sécurité d'un email (liens, pièces jointes, images, en-têtes)
 * SANS JAMAIS OUVRIR NI AFFICHER le contenu : les pièces jointes ne sont lues
 * que comme une suite d'octets (signatures de fichiers, structure interne),
 * aucun lien n'est visité, aucune image n'est décodée ni affichée.
 *
 * Kotlin pur (aucune API Android) : testé sur JVM par MailScannerTest.
 * L'analyse complémentaire par VirusTotal (optionnelle, empreintes et adresses
 * seulement, jamais de fichier envoyé) vit dans VirusTotalClient.kt.
 *
 * Ce qui est réellement dangereux dans un email, par ordre de fréquence :
 *  1. un lien vers une fausse page de connexion (Google, WeTransfer, banque…) ;
 *  2. une pièce jointe qui n'est pas ce qu'elle prétend (programme, page web,
 *     archive, document à macros déguisé en photo ou en PDF) ;
 *  3. une usurpation d'expéditeur (adresse imitée, Reply-To détourné).
 * Une vraie photo JPEG/PNG affichée par Gmail ne peut pas exécuter de code par
 * elle-même ; le scanner vérifie donc surtout qu'une « image » en est bien une,
 * et qu'aucun fichier n'est caché à l'intérieur.
 */
object MailScanner {

    enum class Level(val label: String) { SUR("Sans danger"), ATTENTION("À vérifier"), DANGER("Dangereux") }

    data class Finding(val level: Level, val title: String, val detail: String)

    data class AttachmentInput(
        val filename: String,
        val declaredMime: String,
        /** Contenu brut ; null si la pièce n'a pas pu être téléchargée (trop grosse…). */
        val bytes: ByteArray?,
        val declaredSize: Int = bytes?.size ?: 0,
    )

    data class EmailInput(
        val from: String,
        val replyTo: String = "",
        val returnPath: String = "",
        val authenticationResults: String = "",
        val subject: String = "",
        val bodyText: String = "",
        val bodyHtml: String = "",
        val attachments: List<AttachmentInput> = emptyList(),
    )

    data class LinkInfo(val url: String, val shownText: String?, val host: String)

    data class AttachmentReport(
        val filename: String,
        val realType: String,
        val sha256: String?,
        val size: Int,
        val level: Level,
    )

    data class Report(
        val level: Level,
        val findings: List<Finding>,
        val links: List<LinkInfo>,
        val attachments: List<AttachmentReport>,
    ) {
        val hasContentToCheck: Boolean get() = links.isNotEmpty() || attachments.isNotEmpty()

        /** Ajoute des constats (ex. VirusTotal) et recalcule le verdict. */
        fun withFindings(extra: List<Finding>): Report {
            if (extra.isEmpty()) return this
            val all = (findings + extra).distinct()
            return copy(level = all.maxOfOrNull { it.level } ?: Level.SUR, findings = all)
        }

        /** Une phrase, pour une notification ou une lecture à voix haute. */
        fun summary(): String {
            val what = buildList {
                if (attachments.isNotEmpty()) add("${attachments.size} pièce(s) jointe(s)")
                if (links.isNotEmpty()) add("${links.size} lien(s)")
            }.joinToString(" et ").ifEmpty { "ni lien ni pièce jointe" }
            return when (level) {
                Level.SUR -> "Sans danger détecté ($what analysé(s))."
                Level.ATTENTION -> "À vérifier : " +
                    findings.filter { it.level == Level.ATTENTION }.joinToString(" ; ") { it.title } + "."
                Level.DANGER -> "Dangereux : " +
                    findings.filter { it.level == Level.DANGER }.joinToString(" ; ") { it.title } +
                    ". N'ouvrez ni les pièces jointes ni les liens."
            }
        }

        /** Rapport complet en texte (pour Saphir et le journal). */
        fun toText(): String = buildString {
            appendLine("Verdict : ${level.label}")
            appendLine(summary())
            if (findings.isNotEmpty()) {
                appendLine("Constats :")
                findings.forEach { appendLine("- [${it.level.label}] ${it.title} — ${it.detail}") }
            }
            if (attachments.isNotEmpty()) {
                appendLine("Pièces jointes :")
                attachments.forEach {
                    appendLine("- ${it.filename} : ${it.realType}, ${it.size} octets, ${it.level.label}" +
                        (it.sha256?.let { h -> ", SHA-256 $h" } ?: ""))
                }
            }
            if (links.isNotEmpty()) {
                appendLine("Liens :")
                links.forEach { appendLine("- ${it.host} (${it.url.take(120)})") }
            }
        }.trim()
    }

    // ---------------------------------------------------------------- entrée

    fun scan(email: EmailInput): Report {
        val findings = mutableListOf<Finding>()
        checkSender(email, findings)
        val links = extractLinks(email.bodyHtml, email.bodyText)
        links.forEach { checkLink(it, findings) }
        val attachmentReports = email.attachments.map { checkAttachment(it, findings) }
        val level = findings.maxOfOrNull { it.level } ?: Level.SUR
        return Report(level, findings.distinct(), links, attachmentReports)
    }

    // ---------------------------------------------------------- expéditeur

    private val FREEMAIL = setOf(
        "gmail.com", "googlemail.com", "outlook.com", "outlook.fr", "hotmail.com", "hotmail.fr",
        "live.com", "live.fr", "yahoo.com", "yahoo.fr", "icloud.com", "me.com", "aol.com",
        "orange.fr", "wanadoo.fr", "free.fr", "sfr.fr", "laposte.net", "gmx.fr", "gmx.com", "proton.me",
        "protonmail.com",
    )

    /** Marques souvent imitées : un nom d'expéditeur qui s'en réclame depuis une
     * autre adresse est un signal classique d'hameçonnage. */
    private val BRANDS = mapOf(
        "google" to listOf("google.com", "accounts.google.com", "gmail.com"),
        "gmail" to listOf("google.com", "gmail.com"),
        "paypal" to listOf("paypal.com", "paypal.fr"),
        "sumup" to listOf("sumup.com", "sumup.fr"),
        "wetransfer" to listOf("wetransfer.com"),
        "dropbox" to listOf("dropbox.com", "dropboxmail.com"),
        "microsoft" to listOf("microsoft.com", "office.com", "outlook.com"),
        "docusign" to listOf("docusign.com", "docusign.net"),
        "apple" to listOf("apple.com", "icloud.com"),
        "amazon" to listOf("amazon.com", "amazon.fr"),
        "instagram" to listOf("instagram.com", "facebookmail.com", "mail.instagram.com"),
        "facebook" to listOf("facebook.com", "facebookmail.com"),
        "meta" to listOf("meta.com", "facebookmail.com"),
        "revolut" to listOf("revolut.com"),
        "chronopost" to listOf("chronopost.fr"),
        "colissimo" to listOf("laposte.fr", "colissimo.fr"),
        "dhl" to listOf("dhl.com", "dhl.fr"),
        "ups" to listOf("ups.com"),
        "fedex" to listOf("fedex.com"),
        "impots" to listOf("dgfip.finances.gouv.fr", "impots.gouv.fr"),
        "ameli" to listOf("ameli.fr", "assurance-maladie.fr"),
        "gemsofrod" to listOf("gems-of-rod.fr"),
        "gems of rod" to listOf("gems-of-rod.fr"),
    )

    /** Adresses de la maison elle-même. */
    private val OWN_ADDRESSES = setOf("gemsofrod@gmail.com")

    internal fun emailAddress(header: String): String {
        val angle = Regex("<([^<>@\\s]+@[^<>\\s]+)>").find(header)?.groupValues?.get(1)
        val plain = Regex("[A-Za-z0-9._%+'-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").find(header)?.value
        return (angle ?: plain ?: "").lowercase(Locale.ROOT)
    }

    internal fun domainOf(address: String): String = address.substringAfter('@', "").lowercase(Locale.ROOT)

    private fun displayName(header: String): String =
        header.substringBefore('<').trim().trim('"').trim()

    /** Domaine « enregistrable » approximatif (deux derniers labels, trois pour
     * les suffixes du type co.uk / com.br). */
    internal fun baseDomain(host: String): String {
        val parts = host.lowercase(Locale.ROOT).trimEnd('.').split('.').filter { it.isNotEmpty() }
        if (parts.size <= 2) return parts.joinToString(".")
        val twoLevel = parts[parts.size - 2] in setOf("co", "com", "org", "net", "gouv", "ac", "gov", "or", "ne")
        val n = if (twoLevel && parts.last().length == 2) 3 else 2
        return parts.takeLast(n).joinToString(".")
    }

    private fun checkSender(email: EmailInput, out: MutableList<Finding>) {
        val fromAddr = emailAddress(email.from)
        val fromDomain = domainOf(fromAddr)
        val auth = email.authenticationResults.lowercase(Locale.ROOT)

        if (auth.isNotBlank()) {
            fun result(key: String): String? =
                Regex("\\b$key=([a-z]+)").find(auth)?.groupValues?.get(1)
            val spf = result("spf")
            val dkim = result("dkim")
            val dmarc = result("dmarc")
            if (dmarc == "fail") {
                out += Finding(Level.DANGER, "Expéditeur usurpé",
                    "Le contrôle DMARC a échoué : ce message ne vient très probablement pas de $fromDomain.")
            } else if (spf == "fail" && dkim != "pass") {
                out += Finding(Level.DANGER, "Expéditeur usurpé",
                    "Le serveur d'envoi n'est pas autorisé par $fromDomain (SPF en échec, sans signature DKIM valide).")
            } else if ((spf == "softfail" || spf == "none" || dkim == "fail") && dkim != "pass") {
                out += Finding(Level.ATTENTION, "Authenticité de l'expéditeur non prouvée",
                    "Ni SPF ni DKIM ne confirment que le message vient bien de $fromDomain.")
            }
        }

        if (fromDomain.startsWith("xn--") || fromDomain.contains(".xn--")) {
            out += Finding(Level.DANGER, "Adresse d'expéditeur trompeuse",
                "Le domaine $fromDomain utilise des caractères étrangers qui imitent des lettres latines.")
        }

        val replyAddr = emailAddress(email.replyTo)
        if (replyAddr.isNotEmpty() && fromAddr.isNotEmpty() &&
            baseDomain(domainOf(replyAddr)) != baseDomain(fromDomain)
        ) {
            out += Finding(Level.ATTENTION, "Réponse détournée",
                "Le message vient de $fromAddr mais une réponse partirait vers $replyAddr.")
        }

        val name = displayName(email.from)
        val nameAddr = emailAddress(name)
        if (nameAddr.isNotEmpty() && nameAddr != fromAddr) {
            out += Finding(Level.DANGER, "Nom d'expéditeur trompeur",
                "Le nom affiché montre « $nameAddr » alors que l'adresse réelle est $fromAddr.")
        }

        val nameLower = name.lowercase(Locale.ROOT)
        for ((brand, domains) in BRANDS) {
            val inName = Regex("\\b${Regex.escape(brand)}\\b").containsMatchIn(nameLower)
            val official = domains.any { fromDomain == it || fromDomain.endsWith(".$it") } ||
                fromAddr in OWN_ADDRESSES
            if (inName && !official && fromDomain.isNotEmpty()) {
                val how = if (fromDomain in FREEMAIL) "depuis une adresse de messagerie gratuite" else "depuis $fromDomain"
                out += Finding(Level.ATTENTION, "Se réclame de « $brand »",
                    "Le nom affiché évoque ${brand.replaceFirstChar { it.uppercase() }} mais le message est envoyé $how.")
            }
        }
        // Domaine qui imite gems-of-rod.fr (ex. gems-0f-rod.fr, gemsofrod-fr.com).
        val squashed = fromDomain.replace("0", "o").replace("1", "l").replace(Regex("[^a-z]"), "")
        if (squashed.contains("gemsofrod") && fromDomain != "gems-of-rod.fr" && fromAddr !in OWN_ADDRESSES) {
            out += Finding(Level.DANGER, "Imitation de Gems of Rod",
                "L'adresse $fromAddr imite le nom de la maison.")
        }
    }

    // --------------------------------------------------------------- liens

    private val SHORTENERS = setOf(
        "bit.ly", "tinyurl.com", "t.co", "is.gd", "cutt.ly", "rebrand.ly", "shorturl.at", "ow.ly",
        "tiny.cc", "buff.ly", "rb.gy", "t.ly", "s.id", "v.gd", "shorturl.gg", "lnkd.in", "qrco.de", "goo.su",
    )

    /** Hébergements légitimes mais très utilisés pour héberger de fausses pages
     * de connexion ou des fichiers piégés : jamais dangereux en soi, mais il
     * ne faut jamais y saisir un mot de passe. */
    private val SHARE_HOSTS = setOf(
        "wetransfer.com", "we.tl", "drive.google.com", "docs.google.com", "sites.google.com",
        "forms.gle", "dropbox.com", "onedrive.live.com", "1drv.ms", "sharepoint.com", "box.com",
        "mega.nz", "mediafire.com", "firebasestorage.googleapis.com", "web.app", "firebaseapp.com",
        "pages.dev", "workers.dev", "netlify.app", "vercel.app", "github.io", "glitch.me",
        "weebly.com", "wixsite.com", "webflow.io", "ngrok.io", "ngrok-free.app", "ipfs.io",
        "dweb.link", "notion.site", "canva.site", "framer.website", "smugmug.com", "swisstransfer.com",
        "transfernow.net", "filetransfer.io", "gofile.io", "anonfiles.com", "pixeldrain.com",
        "storage.googleapis.com", "blob.core.windows.net", "s3.amazonaws.com", "r2.dev",
    )

    private val RISKY_TLDS = setOf(
        "zip", "mov", "xyz", "top", "click", "country", "gq", "tk", "ml", "cf", "ga", "work", "rest",
        "cam", "icu", "sbs", "cfd", "lol", "quest", "monster", "buzz", "bond", "beauty", "hair", "kim",
        "loan", "mom", "support", "zone", "online", "site", "live", "shop",
    )

    private val DANGEROUS_EXTS = setOf(
        "exe", "scr", "com", "pif", "bat", "cmd", "msi", "msp", "msix", "appx", "jar", "js", "jse",
        "vbs", "vbe", "wsf", "wsh", "ps1", "psm1", "hta", "cpl", "lnk", "reg", "dll", "apk", "xapk",
        "dmg", "pkg", "app", "iso", "img", "vhd", "vhdx", "one", "chm", "url", "scf", "inf", "sh",
        "desktop", "library-ms", "settingcontent-ms", "xll", "iqy", "slk", "gadget", "application",
    )
    private val ARCHIVE_EXTS = setOf("zip", "rar", "7z", "gz", "tgz", "tar", "cab", "arj", "ace", "z", "bz2", "xz", "uue", "lzh")
    private val MACRO_EXTS = setOf("docm", "dotm", "xlsm", "xltm", "xlam", "pptm", "potm", "ppam", "ppsm", "sldm")
    private val WEB_EXTS = setOf("html", "htm", "shtml", "xhtml", "mht", "mhtml", "svg", "svgz", "xht")
    private val IMAGE_EXTS = setOf("jpg", "jpeg", "jfif", "png", "gif", "webp", "heic", "heif", "bmp", "tif", "tiff", "avif")

    internal fun extractLinks(html: String, text: String): List<LinkInfo> {
        val found = linkedMapOf<String, LinkInfo>()
        val anchor = Regex("<a\\b[^>]*?href\\s*=\\s*(\"([^\"]*)\"|'([^']*)'|([^\\s>]+))[^>]*>(.*?)</a>",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        for (m in anchor.findAll(html)) {
            val href = htmlUnescape(m.groupValues[2].ifEmpty { m.groupValues[3] }.ifEmpty { m.groupValues[4] }).trim()
            if (href.isEmpty() || href.startsWith("#") || href.startsWith("mailto:", true) || href.startsWith("tel:", true) || href.startsWith("cid:", true)) continue
            val shown = htmlUnescape(m.groupValues[5].replace(Regex("<[^>]+>"), " ")).replace(Regex("\\s+"), " ").trim()
            if (href !in found) found[href] = LinkInfo(href, shown.ifEmpty { null }, hostOf(href))
        }
        // Autres attributs qui chargent ou ouvrent une adresse (formulaires, images distantes exclues).
        Regex("<(?:form|area|iframe|meta)\\b[^>]*?(?:action|href|src|content)\\s*=\\s*[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
            .findAll(html).forEach { m ->
                val raw = htmlUnescape(m.groupValues[1]).substringAfter("url=", htmlUnescape(m.groupValues[1])).trim()
                if (raw.contains("://") || raw.startsWith("javascript:", true) || raw.startsWith("data:", true)) {
                    if (raw !in found) found[raw] = LinkInfo(raw, null, hostOf(raw))
                }
            }
        val plain = Regex("(?i)\\b(?:https?://|www\\.)[^\\s<>\"')\\]]+")
        val htmlAsText = html.replace(Regex("<[^>]+>"), " ")
        for (m in plain.findAll(text + "\n" + htmlUnescape(htmlAsText))) {
            val url = m.value.trimEnd('.', ',', ';', ':', '!', '?')
            val full = if (url.startsWith("www.", true)) "http://$url" else url
            if (found.keys.none { it == full || it == url || it.startsWith(full) }) {
                found[full] = LinkInfo(full, null, hostOf(full))
            }
        }
        return found.values.toList()
    }

    private fun htmlUnescape(s: String): String = s
        .replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&#x27;", "'")
        .replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ")
        .replace(Regex("&#(\\d+);")) { it.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: it.value }

    internal fun hostOf(url: String): String {
        val u = url.trim()
        if (u.startsWith("javascript:", true)) return "javascript"
        if (u.startsWith("data:", true)) return "data"
        val afterScheme = u.substringAfter("://", u)
        val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        return authority.substringAfterLast('@').substringBefore(':').lowercase(Locale.ROOT).trimEnd('.')
    }

    private fun isSubOf(host: String, set: Set<String>): Boolean =
        set.any { host == it || host.endsWith(".$it") }

    /** Le texte visible du lien ressemble-t-il à une adresse ? Si oui, laquelle. */
    private fun hostShownIn(text: String?): String? {
        if (text == null) return null
        val m = Regex("(?i)(?:https?://)?((?:[a-z0-9-]+\\.)+[a-z]{2,})(?:[/:?#]\\S*)?").find(text) ?: return null
        if (m.range.first > 0 && text[m.range.first - 1] == '@') return null
        if (text.contains("@") && !text.contains("://")) return null
        val host = m.groupValues[1].lowercase(Locale.ROOT)
        val explicit = m.value.contains("://") || host.startsWith("www.")
        val tld = host.substringAfterLast('.')
        // « devis.pdf », « photo.jpg » ne sont pas des adresses de site.
        if (!explicit && (tld in IMAGE_EXTS || tld in DANGEROUS_EXTS || tld in ARCHIVE_EXTS || tld in WEB_EXTS ||
                tld in setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "mp4", "mov"))
        ) return null
        return host
    }

    private fun checkLink(link: LinkInfo, out: MutableList<Finding>) {
        val url = link.url
        val host = link.host
        val lower = url.lowercase(Locale.ROOT)
        val short = if (url.length > 70) url.take(70) + "…" else url

        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            out += Finding(Level.DANGER, "Lien piégé", "Un lien exécute du code au lieu d'ouvrir une page ($short).")
            return
        }
        if (lower.startsWith("file:") || lower.startsWith("\\\\") || lower.startsWith("smb:") || lower.startsWith("search-ms:") || lower.startsWith("ms-")) {
            out += Finding(Level.DANGER, "Lien piégé", "Un lien ouvre un fichier ou un programme de l'appareil ($short).")
            return
        }
        val authority = url.substringAfter("://", "").substringBefore('/').substringBefore('?')
        if (authority.contains('@')) {
            out += Finding(Level.DANGER, "Adresse de lien truquée",
                "Le lien commence par « ${authority.substringBefore('@')} » mais mène en réalité à $host.")
        }
        if (Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host) || host.startsWith("[")) {
            out += Finding(Level.DANGER, "Lien vers une adresse IP", "Un lien mène à un serveur sans nom de domaine ($host).")
        }
        if (host.startsWith("xn--") || host.contains(".xn--")) {
            out += Finding(Level.DANGER, "Nom de site trompeur",
                "Le lien $host utilise des caractères étrangers qui imitent des lettres latines.")
        }

        // Texte affiché ≠ destination réelle.
        val shownHost = hostShownIn(link.shownText)
        if (shownHost != null && host.isNotEmpty() && baseDomain(shownHost) != baseDomain(host) && !isSubOf(host, SHORTENERS) &&
            !isTrackingRedirect(host)
        ) {
            out += Finding(Level.DANGER, "Lien déguisé",
                "Le lien affiche « $shownHost » mais mène en réalité à $host.")
        }

        // Marque connue dans un sous-domaine ou un chemin d'un autre site (paypal.com.securite-xyz.top).
        val base = baseDomain(host)
        for ((brand, domains) in BRANDS) {
            val b = brand.replace(" ", "")
            if (b.length < 4) continue
            val official = domains.any { host == it || host.endsWith(".$it") } || base.startsWith("$b.")
            if (!official && host.removeSuffix(base).contains(b)) {
                out += Finding(Level.DANGER, "Imitation de site",
                    "Le lien $host place « $brand » devant un autre site ($base).")
            }
        }

        val path = url.substringAfter(authority, "").substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        val ext = path.substringAfterLast('/').substringAfterLast('.', "")
        when {
            ext in DANGEROUS_EXTS && ext != "com" -> out += Finding(Level.DANGER, "Lien vers un programme",
                "Un lien télécharge directement un fichier .$ext ($host).")
            ext in ARCHIVE_EXTS || ext in MACRO_EXTS -> out += Finding(Level.ATTENTION, "Lien vers un fichier à risque",
                "Un lien télécharge directement un fichier .$ext ($host) : ne l'ouvrez pas.")
        }

        if (isSubOf(host, SHORTENERS)) {
            out += Finding(Level.ATTENTION, "Lien raccourci",
                "Le lien $host cache sa vraie destination.")
        } else if (isSubOf(host, SHARE_HOSTS)) {
            out += Finding(Level.ATTENTION, "Lien de partage de fichiers",
                "Lien vers $base : souvent légitime, mais aussi très utilisé pour les fausses pages de connexion. " +
                    "Ne saisissez jamais votre mot de passe Gmail après avoir cliqué.")
        }
        val tld = host.substringAfterLast('.', "")
        if (tld in RISKY_TLDS && !isSubOf(host, SHARE_HOSTS)) {
            out += Finding(Level.ATTENTION, "Extension de site inhabituelle",
                "Le lien $host utilise .$tld, une extension très prisée des sites d'arnaque.")
        }
        if (lower.contains("login") || lower.contains("signin") || lower.contains("verify") || lower.contains("verification") ||
            lower.contains("password") || lower.contains("motdepasse") || lower.contains("account-update")
        ) {
            if (!isSubOf(host, setOf("google.com", "accounts.google.com", "microsoft.com", "live.com", "apple.com", "paypal.com", "sumup.com"))) {
                out += Finding(Level.ATTENTION, "Lien vers une page de connexion",
                    "Le lien $host semble demander un identifiant ou un mot de passe.")
            }
        }
        // Redirection ouverte vers un autre site (…?url=https://autre-site).
        val query = url.substringAfter('?', "")
        if (query.isNotEmpty()) {
            val decoded = runCatching { URLDecoder.decode(query, "UTF-8") }.getOrDefault(query)
            Regex("(?i)https?://([^/&?#\\s]+)").findAll(decoded).map { it.groupValues[1].lowercase(Locale.ROOT) }
                .filter { baseDomain(it) != base }
                .firstOrNull()?.let { target ->
                    if (!isTrackingRedirect(host)) {
                        out += Finding(Level.ATTENTION, "Lien qui redirige ailleurs",
                            "Le lien passe par $host puis renvoie vers $target.")
                    }
                }
        }
    }

    /** Redirections de suivi des grandes plateformes (Gmail, Outlook…) qui
     * réécrivent les liens : le texte affiché et la destination diffèrent
     * normalement. */
    private fun isTrackingRedirect(host: String): Boolean = isSubOf(host, setOf(
        "google.com", "safelinks.protection.outlook.com", "l.facebook.com", "l.instagram.com",
        "linkedin.com", "list-manage.com", "sendibt3.com", "sendibm1.com", "brevo.com", "sendinblue.com",
        "mailchimp.com", "klclick.com", "klclick1.com", "ct.sendgrid.net", "sendgrid.net", "mjt.lu",
        "hubspotlinks.com", "hs-sites.com", "awstrack.me", "urldefense.com", "mandrillapp.com",
    ))

    // ------------------------------------------------------- pièces jointes

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun ByteArray.startsWithBytes(prefix: ByteArray, at: Int = 0): Boolean =
        at >= 0 && size >= at + prefix.size && prefix.indices.all { this[at + it] == prefix[it] }

    private fun ascii(s: String) = s.toByteArray(Charsets.ISO_8859_1)

    private fun ByteArray.indexOf(needle: ByteArray, from: Int = 0, until: Int = size): Int {
        if (needle.isEmpty()) return from
        val end = minOf(until, size) - needle.size
        var i = maxOf(0, from)
        outer@ while (i <= end) {
            for (j in needle.indices) if (this[i + j] != needle[j]) { i++; continue@outer }
            return i
        }
        return -1
    }

    private fun ByteArray.lastIndexOf(needle: ByteArray): Int {
        var i = size - needle.size
        outer@ while (i >= 0) {
            for (j in needle.indices) if (this[i + j] != needle[j]) { i--; continue@outer }
            return i
        }
        return -1
    }

    private fun u32be(b: ByteArray, at: Int): Long =
        ((b[at].toLong() and 0xff) shl 24) or ((b[at + 1].toLong() and 0xff) shl 16) or
            ((b[at + 2].toLong() and 0xff) shl 8) or (b[at + 3].toLong() and 0xff)

    private fun u16le(b: ByteArray, at: Int): Int = (b[at].toInt() and 0xff) or ((b[at + 1].toInt() and 0xff) shl 8)
    private fun u32le(b: ByteArray, at: Int): Long =
        u16le(b, at).toLong() or (u16le(b, at + 2).toLong() shl 16)

    /** Vrai programme Windows (en-tête MZ suivi d'un en-tête PE valide), pas
     * deux octets « MZ » tombés par hasard dans des données compressées. */
    internal fun isPe(b: ByteArray, at: Int = 0): Boolean {
        if (!b.startsWithBytes(ascii("MZ"), at) || b.size < at + 0x40) return false
        val lfanew = u32le(b, at + 0x3C)
        if (lfanew < 0x40 || lfanew > 0x10000) return false
        val pe = at + lfanew.toInt()
        return b.startsWithBytes(byteArrayOf(0x50, 0x45, 0, 0), pe)
    }

    /** Nature réelle d'un fichier, d'après ses octets (jamais son nom). */
    internal fun sniff(b: ByteArray): String {
        fun at(s: String, off: Int = 0) = b.startsWithBytes(ascii(s), off)
        val head = String(b, 0, minOf(b.size, 1024), Charsets.ISO_8859_1).trimStart('\uFEFF', ' ', '\r', '\n', '\t', '\u00EF', '\u00BB', '\u00BF').lowercase(Locale.ROOT)
        return when {
            b.isEmpty() -> "vide"
            isPe(b) -> "programme Windows"
            at("MZ") -> "programme Windows"
            b.startsWithBytes(byteArrayOf(0x7F, 0x45, 0x4C, 0x46)) -> "programme Linux/Android"
            b.startsWithBytes(byteArrayOf(0xCF.toByte(), 0xFA.toByte(), 0xED.toByte(), 0xFE.toByte())) ||
                b.startsWithBytes(byteArrayOf(0xCA.toByte(), 0xFE.toByte(), 0xBA.toByte(), 0xBE.toByte())) -> "programme Mac"
            at("dex\n") -> "programme Android"
            b.startsWithBytes(byteArrayOf(0x4C, 0, 0, 0, 0x01, 0x14, 0x02, 0)) -> "raccourci Windows"
            b.startsWithBytes(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) -> "image PNG"
            b.startsWithBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())) -> "image JPEG"
            at("GIF87a") || at("GIF89a") -> "image GIF"
            at("RIFF") && at("WEBP", 8) -> "image WebP"
            at("ftyp", 4) && (at("heic", 8) || at("heix", 8) || at("mif1", 8) || at("msf1", 8) || at("heim", 8) || at("hevc", 8)) -> "image HEIC"
            at("ftyp", 4) && (at("avif", 8) || at("avis", 8)) -> "image AVIF"
            at("ftyp", 4) -> "vidéo MP4/MOV"
            at("BM") && b.size > 26 && u32le(b, 2) == b.size.toLong() -> "image BMP"
            at("II*\u0000") || at("MM\u0000*") -> "image TIFF"
            at("%PDF") || b.indexOf(ascii("%PDF-"), 0, 1024) >= 0 -> "document PDF"
            at("PK\u0003\u0004") || at("PK\u0005\u0006") -> zipKind(b)
            at("Rar!\u001A\u0007") -> "archive RAR"
            b.startsWithBytes(byteArrayOf(0x37, 0x7A, 0xBC.toByte(), 0xAF.toByte(), 0x27, 0x1C)) -> "archive 7z"
            b.startsWithBytes(byteArrayOf(0x1F, 0x8B.toByte())) -> "archive GZIP"
            at("MSCF") -> "archive CAB"
            at("CD001", 0x8001) || at("CD001", 0x8801) || at("CD001", 0x9001) -> "image disque ISO"
            at("koly", maxOf(0, b.size - 512)) -> "image disque Mac"
            b.startsWithBytes(byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(), 0xA1.toByte(), 0xB1.toByte(), 0x1A, 0xE1.toByte())) ->
                if (b.indexOf(ascii("_VBA_PROJECT")) >= 0 || b.indexOf(ascii("V\u0000B\u0000A\u0000")) >= 0) "document Office à macros"
                else if (b.indexOf(ascii("O\u0000L\u0000E\u00001\u00000\u0000N\u0000a\u0000t\u0000i\u0000v\u0000e")) >= 0) "document Office avec objet intégré"
                else "document Office (ancien format)"
            at("{\\rtf") -> "document RTF"
            head.startsWith("<?xml") && head.contains("<svg") || head.startsWith("<svg") -> "image SVG"
            head.startsWith("<!doctype html") || head.startsWith("<html") || head.startsWith("<head") ||
                head.startsWith("<script") || head.contains("<html") || head.contains("<body") -> "page web HTML"
            head.startsWith("<?xml") -> "fichier XML"
            head.startsWith("#!") -> "script"
            looksLikeText(b) -> "texte"
            else -> "inconnu"
        }
    }

    private fun looksLikeText(b: ByteArray): Boolean {
        val n = minOf(b.size, 4096)
        if (n == 0) return false
        var bad = 0
        for (i in 0 until n) {
            val c = b[i].toInt() and 0xff
            if (c < 9 || (c in 14..31)) bad++
        }
        return bad * 50 < n
    }

    private data class ZipEntry(val name: String, val encrypted: Boolean)

    private fun zipEntries(b: ByteArray): List<ZipEntry> {
        val out = mutableListOf<ZipEntry>()
        var i = 0
        val sig = byteArrayOf(0x50, 0x4B, 0x01, 0x02)
        while (out.size < 2000) {
            i = b.indexOf(sig, i)
            if (i < 0 || i + 46 > b.size) break
            val flags = u16le(b, i + 8)
            val nameLen = u16le(b, i + 28)
            val extraLen = u16le(b, i + 30)
            val commentLen = u16le(b, i + 32)
            if (i + 46 + nameLen > b.size) break
            val name = String(b, i + 46, nameLen, if (flags and 0x800 != 0) Charsets.UTF_8 else Charsets.ISO_8859_1)
            out += ZipEntry(name, flags and 1 != 0)
            i += 46 + nameLen + extraLen + commentLen
        }
        if (out.isEmpty()) {
            // Répertoire central absent (fichier tronqué) : en-têtes locaux.
            val local = byteArrayOf(0x50, 0x4B, 0x03, 0x04)
            i = 0
            while (out.size < 2000) {
                i = b.indexOf(local, i)
                if (i < 0 || i + 30 > b.size) break
                val flags = u16le(b, i + 6)
                val nameLen = u16le(b, i + 26)
                if (i + 30 + nameLen > b.size) break
                out += ZipEntry(String(b, i + 30, nameLen, Charsets.ISO_8859_1), flags and 1 != 0)
                i += 30 + nameLen
            }
        }
        return out
    }

    private fun zipKind(b: ByteArray): String {
        val names = zipEntries(b).map { it.name }
        return when {
            names.any { it == "AndroidManifest.xml" } || names.any { it == "classes.dex" } -> "application Android (APK)"
            names.any { it.equals("META-INF/MANIFEST.MF", true) } && names.any { it.endsWith(".class") } -> "programme Java (JAR)"
            names.any { it == "[Content_Types].xml" } -> when {
                names.any { it.endsWith("vbaProject.bin", true) } -> "document Office à macros"
                names.any { it.contains("/embeddings/", true) && it.endsWith(".bin", true) } -> "document Office avec objet intégré"
                names.any { it.startsWith("word/") } -> "document Word"
                names.any { it.startsWith("xl/") } -> "classeur Excel"
                names.any { it.startsWith("ppt/") } -> "présentation PowerPoint"
                else -> "document Office"
            }
            names.any { it == "mimetype" } && names.any { it == "content.xml" } -> "document OpenDocument"
            else -> "archive ZIP"
        }
    }

    private fun extOf(name: String): String = name.substringAfterLast('/').substringAfterLast('.', "").lowercase(Locale.ROOT).trim()

    private fun checkAttachment(att: AttachmentInput, out: MutableList<Finding>): AttachmentReport {
        val local = mutableListOf<Finding>()
        val name = att.filename.ifBlank { "(sans nom)" }
        val ext = extOf(name)

        // Nom de fichier piégé.
        if (name.any { it in "\u202E\u202D\u202A\u202B\u200F\u200E\u2066\u2067\u2068" }) {
            local += Finding(Level.DANGER, "Nom de fichier truqué",
                "« $name » contient un caractère invisible qui inverse l'affichage de son extension.")
        }
        val parts = name.lowercase(Locale.ROOT).split('.')
        if (parts.size >= 3) {
            val inner = parts[parts.size - 2].trim()
            if ((inner in IMAGE_EXTS || inner in setOf("pdf", "doc", "docx", "xls", "xlsx", "txt")) &&
                (ext in DANGEROUS_EXTS || ext in WEB_EXTS || ext in ARCHIVE_EXTS)
            ) {
                local += Finding(Level.DANGER, "Double extension",
                    "« $name » se fait passer pour un .$inner mais c'est un .$ext.")
            }
        }
        if (Regex("\\s{5,}").containsMatchIn(name)) {
            local += Finding(Level.ATTENTION, "Nom de fichier suspect", "« $name » contient une longue suite d'espaces qui masque sa fin.")
        }
        when {
            ext in DANGEROUS_EXTS -> local += Finding(Level.DANGER, "Pièce jointe exécutable",
                "« $name » est un fichier .$ext qui peut lancer un programme. Ne l'ouvrez pas.")
            ext in MACRO_EXTS -> local += Finding(Level.DANGER, "Document à macros",
                "« $name » peut contenir des macros, le moyen le plus courant d'installer un virus via Office.")
            ext in WEB_EXTS -> local += Finding(Level.DANGER, "Page web en pièce jointe",
                "« $name » est une page web : c'est presque toujours une fausse page de connexion. Ne l'ouvrez pas.")
        }

        val bytes = att.bytes
        var realType = "non analysé"
        var hash: String? = null
        if (bytes == null) {
            local += Finding(Level.ATTENTION, "Pièce jointe non analysée",
                "« $name » (${att.declaredSize / 1024} Ko) est trop volumineuse pour être téléchargée et vérifiée.")
        } else {
            hash = sha256(bytes)
            realType = sniff(bytes)
            checkContent(name, ext, att.declaredMime, realType, bytes, local)
        }

        out += local
        return AttachmentReport(name, realType, hash, att.declaredSize, local.maxOfOrNull { it.level } ?: Level.SUR)
    }

    private fun expectedTypes(ext: String): Set<String>? = when (ext) {
        "jpg", "jpeg", "jfif", "jpe" -> setOf("image JPEG")
        "png" -> setOf("image PNG")
        "gif" -> setOf("image GIF")
        "webp" -> setOf("image WebP")
        "heic", "heif" -> setOf("image HEIC")
        "avif" -> setOf("image AVIF")
        "bmp" -> setOf("image BMP")
        "tif", "tiff" -> setOf("image TIFF")
        "pdf" -> setOf("document PDF")
        "docx", "dotx" -> setOf("document Word")
        "xlsx", "xltx" -> setOf("classeur Excel")
        "pptx", "ppsx" -> setOf("présentation PowerPoint")
        "doc", "xls", "ppt" -> setOf("document Office (ancien format)", "document Office avec objet intégré")
        "odt", "ods", "odp" -> setOf("document OpenDocument")
        "txt", "csv" -> setOf("texte")
        "mp4", "mov", "m4v" -> setOf("vidéo MP4/MOV")
        "zip" -> setOf("archive ZIP")
        else -> null
    }

    private val EXECUTABLE_TYPES = setOf(
        "programme Windows", "programme Linux/Android", "programme Mac", "programme Android", "raccourci Windows",
        "application Android (APK)", "programme Java (JAR)", "script", "image disque ISO", "image disque Mac",
    )

    private fun checkContent(name: String, ext: String, mime: String, realType: String, b: ByteArray, out: MutableList<Finding>) {
        val expected = expectedTypes(ext)
        if (realType in EXECUTABLE_TYPES) {
            out += Finding(Level.DANGER, "Programme déguisé",
                "« $name » est en réalité un(e) $realType. Ne l'ouvrez surtout pas.")
        } else if (expected != null && realType !in expected && realType != "inconnu" && realType != "vide") {
            val level = if (realType == "page web HTML" || realType == "image SVG" || realType.contains("macros") ||
                realType.contains("objet intégré") || realType.startsWith("archive") || realType == "document RTF"
            ) Level.DANGER else Level.ATTENTION
            out += Finding(level, "Fichier déguisé",
                "« $name » se présente comme un .$ext mais c'est en réalité un(e) $realType.")
        } else if (expected != null && realType == "inconnu" && ext in IMAGE_EXTS + "pdf") {
            out += Finding(Level.ATTENTION, "Fichier illisible",
                "« $name » ne ressemble à aucun format connu malgré son extension .$ext.")
        }
        if (mime.startsWith("image/") && !realType.startsWith("image") && realType !in setOf("inconnu", "vide")) {
            if (out.none { it.title == "Fichier déguisé" || it.title == "Programme déguisé" }) {
                out += Finding(Level.ATTENTION, "Type annoncé trompeur",
                    "« $name » est annoncé comme une image mais c'est un(e) $realType.")
            }
        }

        when {
            realType == "image PNG" -> checkPng(name, b, out)
            realType == "image JPEG" -> checkJpeg(name, b, out)
            realType == "image GIF" -> checkTrailer(name, b, b.lastIndexOf(byteArrayOf(0x3B)) + 1, "GIF", out)
            realType == "image SVG" -> checkSvg(name, b, out)
            realType == "page web HTML" -> if (out.none { it.title == "Page web en pièce jointe" }) out += Finding(Level.DANGER,
                "Page web en pièce jointe", "« $name » est une page web : c'est presque toujours une fausse page de connexion.")
            realType == "document PDF" -> checkPdf(name, b, out)
            realType.contains("macros") -> out += Finding(Level.DANGER, "Document à macros",
                "« $name » contient des macros : n'activez jamais « Activer le contenu ».")
            realType.contains("objet intégré") -> out += Finding(Level.ATTENTION, "Document avec objet intégré",
                "« $name » contient un fichier intégré (OLE), parfois utilisé pour lancer un programme.")
            realType == "document RTF" -> {
                val s = String(b, Charsets.ISO_8859_1).lowercase(Locale.ROOT)
                if (s.contains("\\objdata") || s.contains("\\objupdate") || s.contains("\\objocx")) {
                    out += Finding(Level.DANGER, "Document RTF piégé", "« $name » contient un objet intégré, technique d'attaque connue.")
                }
            }
            realType.startsWith("archive") -> checkArchive(name, realType, b, out)
        }

        // Contenu actif lisible n'importe où dans un fichier « image » ou « document ».
        if (realType.startsWith("image") && realType != "image SVG") {
            val s = String(b, Charsets.ISO_8859_1)
            val markers = listOf("<script", "<?php", "eval(", "powershell", "cmd.exe", "wscript", "<iframe", "base64_decode(", "document.write(")
            val hit = markers.firstOrNull { s.contains(it, ignoreCase = true) }
            if (hit != null) {
                out += Finding(Level.ATTENTION, "Code caché dans une image",
                    "« $name » contient du texte de programme (« $hit »). Sans danger à l'affichage dans Gmail, mais anormal pour une photo.")
            }
        }
    }

    /** Analyse ce qui suit la fin officielle d'une image. */
    private fun checkTrailer(name: String, b: ByteArray, end: Int, format: String, out: MutableList<Finding>) {
        if (end <= 0 || end >= b.size) return
        val extra = b.size - end
        val t = b.copyOfRange(end, b.size)
        if (t.all { it.toInt() == 0 }) return                     // remplissage
        if (extra < 64) return                                      // quelques octets, banal
        fun has(sig: String) = t.indexOf(ascii(sig)) >= 0
        val kind = when {
            isPe(t) || t.startsWithBytes(ascii("MZ")) -> "un programme Windows"
            t.startsWithBytes(ascii("PK\u0003\u0004")) || (t.indexOf(ascii("PK\u0003\u0004")) in 0..512) -> "une archive ZIP"
            t.startsWithBytes(ascii("Rar!")) -> "une archive RAR"
            has("%PDF-") -> "un document PDF"
            has("<script") || has("<html") || has("<?php") -> "du code web"
            t.startsWithBytes(byteArrayOf(0x7F, 0x45, 0x4C, 0x46)) -> "un programme Linux/Android"
            else -> null
        }
        if (kind != null) {
            out += Finding(Level.DANGER, "Fichier caché dans l'image",
                "« $name » contient $kind dissimulé(e) après l'image (${extra / 1024} Ko). Ne l'enregistrez pas et ne l'ouvrez pas.")
            return
        }
        // Données connues et inoffensives ajoutées par les téléphones.
        if (has("SEFT") || has("SEFH")) return                       // Samsung (métadonnées de l'appareil photo)
        if (t.indexOf(ascii("ftyp")) in 0..64) return                // photo animée Google / Samsung (vidéo intégrée)
        if (format == "PNG" && has("IEND") && has("IDAT")) {
            out += Finding(Level.SUR, "Restes d'une capture d'écran recadrée",
                "« $name » contient encore ${extra / 1024} Ko de l'image d'origine, laissés par l'outil de recadrage " +
                    "du téléphone de l'expéditeur (bug connu « aCropalypse »). Ce n'est pas un virus ; cela peut juste révéler " +
                    "la partie coupée de sa capture.")
            return
        }
        if (format == "JPEG" && (t.startsWithBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte())) || has("\u00FF\u00D8\u00FF"))) {
            out += Finding(Level.SUR, "Seconde image intégrée",
                "« $name » contient une seconde image après la première (aperçu ou photo HDR) : courant et sans danger.")
            return
        }
        out += Finding(Level.ATTENTION, "Données cachées dans l'image",
            "« $name » contient ${extra / 1024} Ko de données inconnues après la fin de l'image. Sans danger tant qu'on se " +
                "contente de la regarder, mais ne l'ouvrez pas avec un autre logiciel.")
    }

    private fun checkPng(name: String, b: ByteArray, out: MutableList<Finding>) {
        var i = 8
        val crc = CRC32()
        var badCrc = 0
        var end = -1
        while (i + 12 <= b.size) {
            val len = u32be(b, i)
            if (len > b.size) break
            val typeEnd = i + 8
            val dataEnd = typeEnd + len.toInt()
            if (dataEnd + 4 > b.size) break
            crc.reset(); crc.update(b, i + 4, 4 + len.toInt())
            if (crc.value != u32be(b, dataEnd)) badCrc++
            val type = String(b, i + 4, 4, Charsets.ISO_8859_1)
            i = dataEnd + 4
            if (type == "IEND") { end = i; break }
        }
        if (end < 0) {
            out += Finding(Level.ATTENTION, "Image abîmée", "« $name » est un PNG incomplet ou mal formé.")
            return
        }
        if (badCrc > 0) {
            out += Finding(Level.ATTENTION, "Image modifiée", "« $name » contient $badCrc bloc(s) altéré(s) après sa création.")
        }
        checkTrailer(name, b, end, "PNG", out)
    }

    private fun checkJpeg(name: String, b: ByteArray, out: MutableList<Finding>) {
        // Parcourt les segments jusqu'aux données d'image, puis cherche la fin (FFD9).
        var i = 2
        while (i + 4 <= b.size && b[i] == 0xFF.toByte()) {
            val marker = b[i + 1].toInt() and 0xff
            if (marker == 0xD8 || marker in 0xD0..0xD7 || marker == 0x01 || marker == 0xFF) { i += if (marker == 0xFF) 1 else 2; continue }
            val len = ((b[i + 2].toInt() and 0xff) shl 8) or (b[i + 3].toInt() and 0xff)
            if (marker == 0xDA) { i += 2 + len; break }
            i += 2 + len
        }
        var end = -1
        var j = i
        while (j + 1 < b.size) {
            if (b[j] == 0xFF.toByte()) {
                val m = b[j + 1].toInt() and 0xff
                if (m == 0xD9) { end = j + 2; break }
            }
            j++
        }
        if (end < 0) {
            out += Finding(Level.ATTENTION, "Image abîmée", "« $name » est un JPEG incomplet.")
            return
        }
        checkTrailer(name, b, end, "JPEG", out)
    }

    private fun checkSvg(name: String, b: ByteArray, out: MutableList<Finding>) {
        val s = String(b, Charsets.UTF_8).lowercase(Locale.ROOT)
        val active = listOf("<script", "javascript:", "onload=", "onerror=", "onclick=", "onmouseover=", "<foreignobject", "<iframe", "<embed", "window.location", "atob(")
            .filter { s.contains(it) }
        if (active.isNotEmpty()) {
            out += Finding(Level.DANGER, "Image SVG piégée",
                "« $name » contient du code (${active.joinToString(", ")}) : une technique d'hameçonnage très répandue en 2025-2026.")
        } else {
            out += Finding(Level.ATTENTION, "Image SVG",
                "« $name » est une image vectorielle, un format qui peut contenir du code. Préférez demander un JPEG ou un PNG.")
        }
    }

    private fun checkPdf(name: String, b: ByteArray, out: MutableList<Finding>) {
        val s = String(b, Charsets.ISO_8859_1)
        fun has(k: String) = Regex("/${Regex.escape(k)}(?![A-Za-z])").containsMatchIn(s)
        if (has("Launch")) out += Finding(Level.DANGER, "PDF piégé", "« $name » contient une commande qui lance un programme.")
        if (has("JavaScript") || has("JS")) out += Finding(Level.DANGER, "PDF avec code",
            "« $name » contient du JavaScript, inutile dans un devis ou une facture.")
        if (has("EmbeddedFile")) out += Finding(Level.ATTENTION, "PDF avec fichier intégré", "« $name » transporte un autre fichier à l'intérieur.")
        if (has("OpenAction") && (has("URI") || has("SubmitForm"))) out += Finding(Level.ATTENTION, "PDF qui ouvre un lien",
            "« $name » tente d'ouvrir une adresse web dès son ouverture.")
        if (has("XFA") || has("AcroForm") && has("SubmitForm")) out += Finding(Level.ATTENTION, "PDF formulaire",
            "« $name » contient un formulaire qui envoie des données : ne saisissez aucun identifiant dedans.")
        if (has("Encrypt") && !s.contains("/Encrypt 0")) {
            // Un PDF chiffré n'est pas dangereux en soi, mais échappe aux antivirus.
            out += Finding(Level.ATTENTION, "PDF protégé", "« $name » est chiffré : son contenu n'a pas pu être entièrement vérifié.")
        }
        // Liens présents dans le PDF (souvent : « cliquez pour voir le document »).
        Regex("/URI\\s*\\(([^)]{4,300})\\)").findAll(s).map { it.groupValues[1] }.distinct().take(20).forEach { url ->
            checkLink(LinkInfo(url, null, hostOf(url)), out)
        }
    }

    private fun checkArchive(name: String, realType: String, b: ByteArray, out: MutableList<Finding>) {
        if (realType != "archive ZIP") {
            out += Finding(Level.ATTENTION, "Archive non inspectée",
                "« $name » est une $realType : son contenu ne peut pas être vérifié ici. Ne l'ouvrez que si vous l'attendiez.")
            return
        }
        val entries = zipEntries(b)
        if (entries.any { it.encrypted }) {
            out += Finding(Level.DANGER, "Archive protégée par mot de passe",
                "« $name » est chiffrée : technique classique pour cacher un virus aux antivirus.")
        }
        val bad = entries.map { it.name }.filter {
            val e = extOf(it)
            e in DANGEROUS_EXTS || e in MACRO_EXTS || e in WEB_EXTS || e in ARCHIVE_EXTS ||
                it.any { c -> c in "\u202E\u202D" }
        }
        if (bad.isNotEmpty()) {
            out += Finding(Level.DANGER, "Archive contenant des fichiers à risque",
                "« $name » contient : ${bad.take(5).joinToString(", ")}.")
        } else if (entries.isNotEmpty()) {
            out += Finding(Level.ATTENTION, "Archive ZIP",
                "« $name » contient ${entries.size} fichier(s) sans extension dangereuse. À n'ouvrir que si vous l'attendiez.")
        }
    }
}
