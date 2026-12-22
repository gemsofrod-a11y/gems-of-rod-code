package fr.gemsofrod.assistant.security

import android.util.Base64
import fr.gemsofrod.assistant.security.MailScanner.Finding
import fr.gemsofrod.assistant.security.MailScanner.Level
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/**
 * Deuxième avis, optionnel : demande à VirusTotal (≈ 70 antivirus) s'il
 * connaît déjà une pièce jointe ou un lien. Ne fonctionne que si Sébastien a
 * saisi sa clé API gratuite dans les Réglages.
 *
 * Confidentialité : on n'envoie JAMAIS le fichier lui-même, seulement son
 * empreinte SHA-256 (une suite de chiffres qui ne permet pas de reconstituer
 * la photo), et l'adresse des liens. Une photo de client jamais vue ailleurs
 * est donc simplement « inconnue » de VirusTotal, ce qui est normal.
 *
 * Offre gratuite : 4 requêtes par minute — d'où un plafond par email et
 * l'arrêt silencieux dès que VirusTotal répond « trop de requêtes ».
 */
class VirusTotalClient(private val apiKey: String) {

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private sealed interface Answer {
        data class Known(val malicious: Int, val suspicious: Int, val engines: Int) : Answer
        data object Unknown : Answer
        data object Stop : Answer
    }

    private suspend fun get(path: String): Answer = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("https://www.virustotal.com/api/v3/$path")
            .header("x-apikey", apiKey)
            .header("accept", "application/json")
            .build()
        runCatching {
            http.newCall(req).execute().use { resp ->
                when (resp.code) {
                    200 -> {
                        val stats = JSONObject(resp.body?.string() ?: "{}")
                            .optJSONObject("data")?.optJSONObject("attributes")?.optJSONObject("last_analysis_stats")
                            ?: return@use Answer.Unknown
                        val engines = stats.keys().asSequence().sumOf { stats.optInt(it) }
                        Answer.Known(stats.optInt("malicious"), stats.optInt("suspicious"), engines)
                    }
                    404 -> Answer.Unknown
                    else -> Answer.Stop   // 401 clé invalide, 429 quota atteint…
                }
            }
        }.getOrDefault(Answer.Stop)
    }

    /** Interroge VirusTotal pour au plus [maxRequests] éléments, pièces jointes d'abord. */
    suspend fun check(report: MailScanner.Report, maxRequests: Int = 4): List<Finding> {
        val out = mutableListOf<Finding>()
        var budget = maxRequests
        for (att in report.attachments) {
            val hash = att.sha256 ?: continue
            if (budget-- <= 0) return out
            when (val a = get("files/$hash")) {
                is Answer.Known -> out += verdict("« ${att.filename} »", a)
                Answer.Unknown -> Unit
                Answer.Stop -> return out
            }
        }
        for (link in report.links.filter { it.url.startsWith("http", ignoreCase = true) }) {
            if (budget-- <= 0) return out
            val id = Base64.encodeToString(link.url.toByteArray(), Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            when (val a = get("urls/$id")) {
                is Answer.Known -> out += verdict("le lien ${link.host}", a)
                Answer.Unknown -> Unit
                Answer.Stop -> return out
            }
        }
        return out
    }

    private fun verdict(what: String, a: Answer.Known): Finding = when {
        a.malicious >= 2 -> Finding(Level.DANGER, "Reconnu comme malveillant",
            "VirusTotal : ${a.malicious} antivirus sur ${a.engines} signalent $what.")
        a.malicious == 1 || a.suspicious >= 1 -> Finding(Level.ATTENTION, "Signalé par un antivirus",
            "VirusTotal : ${a.malicious + a.suspicious} antivirus sur ${a.engines} ont un doute sur $what.")
        else -> Finding(Level.SUR, "Vérifié par VirusTotal",
            "Aucun des ${a.engines} antivirus ne signale $what.")
    }
}
