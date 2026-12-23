package fr.gemsofrod.gestion.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Données du tableau de bord, lues sur https://gemsofrod.com/api/tableau
 * (fonction Cloudflare du site, mêmes chiffres que le fond d'écran Windows) :
 * ventes SumUp, visites du site, cours des métaux, lettre d'information.
 * La clé (DASH_KEY, choisie par Sébastien dans Cloudflare) est saisie dans
 * l'app (menu ⋮ → Widget tableau de bord), gardée dans les préférences
 * privées « tableau », exclue des sauvegardes, jamais dans le code.
 */
data class Point(val day: String, val value: Double)

data class Tableau(
    val updated: String,
    val salesMonth: Double?,
    val salesCount: Int?,
    val salesPrevMonth: Double?,
    val salesDays: List<Point>,
    val salesError: String?,
    val visits7: Int?,
    val visits30: Int?,
    val visitDays: List<Point>,
    val visitsError: String?,
    val gold: Double?,
    val silver: Double?,
    val platinum: Double?,
    val goldHistory: List<Point>,
    val metalsError: String?,
    val subscribers: Int?,
    val openRate: Double?,
    val nextLetter: String?,
    val subscriberHistory: List<Point>,
    val letterError: String?,
) {
    companion object {
        const val URL_TABLEAU = "https://gemsofrod.com/api/tableau"

        fun parse(json: String): Tableau {
            val o = JSONObject(json)
            val v = o.optJSONObject("ventes") ?: JSONObject()
            val vi = o.optJSONObject("visites") ?: JSONObject()
            val m = o.optJSONObject("metaux") ?: JSONObject()
            val l = o.optJSONObject("lettre") ?: JSONObject()
            val h = o.optJSONArray("histo") ?: JSONArray()
            fun days(a: JSONArray?, key: String) = (0 until (a?.length() ?: 0)).mapNotNull { i ->
                val p = a!!.optJSONObject(i) ?: return@mapNotNull null
                if (p.isNull(key)) null else Point(p.optString("d"), p.optDouble(key))
            }
            fun dbl(obj: JSONObject?, key: String) = if (obj == null || obj.isNull(key) || !obj.has(key)) null else obj.optDouble(key).takeIf { !it.isNaN() }
            fun int(obj: JSONObject?, key: String) = dbl(obj, key)?.toInt()
            return Tableau(
                updated = o.optString("maj"),
                salesMonth = dbl(v.optJSONObject("mois"), "ca"),
                salesCount = int(v.optJSONObject("mois"), "n"),
                salesPrevMonth = dbl(v.optJSONObject("moisPrec"), "ca"),
                salesDays = days(v.optJSONArray("jours"), "ca"),
                salesError = v.optString("erreur").ifBlank { null },
                visits7 = int(vi.optJSONObject("semaine"), "visites"),
                visits30 = int(vi.optJSONObject("mois"), "visites"),
                visitDays = days(vi.optJSONArray("jours"), "visites"),
                visitsError = vi.optString("erreur").ifBlank { null },
                gold = dbl(m, "or"),
                silver = dbl(m, "argent"),
                platinum = dbl(m, "platine"),
                goldHistory = days(h, "or"),
                metalsError = m.optString("erreur").ifBlank { null },
                subscribers = int(l, "inscrits"),
                openRate = dbl(l.optJSONObject("derniere"), "tauxOuverture"),
                nextLetter = l.optJSONObject("prochaine")?.optString("date")?.ifBlank { null },
                subscriberHistory = days(h, "inscrits"),
                letterError = l.optString("erreur").ifBlank { null },
            )
        }

        /** Appel réseau (à faire hors du fil principal). Renvoie le JSON brut. */
        fun fetch(key: String): String {
            val c = URL(URL_TABLEAU).openConnection() as HttpURLConnection
            try {
                c.connectTimeout = 8000
                c.readTimeout = 8000
                c.setRequestProperty("x-cle", key)
                c.setRequestProperty("Accept", "application/json")
                val code = c.responseCode
                val body = (if (code in 200..299) c.inputStream else c.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val msg = runCatching { JSONObject(body).optString("erreur") }.getOrNull().orEmpty()
                    throw IllegalStateException(msg.ifBlank { "Erreur $code" })
                }
                return body
            } finally {
                c.disconnect()
            }
        }
    }
}

/** Préférences privées du widget (exclues des sauvegardes : backup_rules.xml). */
class TableauSettings(context: Context) {
    private val prefs = context.getSharedPreferences("tableau", Context.MODE_PRIVATE)

    var key: String
        get() = prefs.getString("cle", "").orEmpty()
        set(v) = prefs.edit().putString("cle", v.trim()).apply()

    /** Dernière réponse reçue, pour afficher quelque chose hors ligne. */
    var cache: String
        get() = prefs.getString("cache", "").orEmpty()
        set(v) = prefs.edit().putString("cache", v).apply()

    /** Dernier message d'erreur (clé refusée, hors ligne…), vide si tout va bien. */
    var error: String
        get() = prefs.getString("erreur", "").orEmpty()
        set(v) = prefs.edit().putString("erreur", v).apply()
}
