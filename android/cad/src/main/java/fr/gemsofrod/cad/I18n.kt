package fr.gemsofrod.cad

import android.app.Activity
import android.content.Context
import android.content.Intent
import org.json.JSONObject
import java.util.Locale

/**
 * Langues de l'app (12/12/2026, demande de Sébastien : « traduire pour toucher plus de public ») : les 9 langues de
 * l'encyclopédie. Le texte français du code est la clé : `tr("Taille de la pierre")`, `tr("{0} mm", d)`. Les
 * traductions vivent dans assets/i18n/<langue>.json (clé française → texte traduit), générées et contrôlées par
 * scripts/i18n.py ; une clé absente retombe sur le français. Langue du téléphone par défaut (anglais si elle n'est
 * pas proposée), changeable dans le menu de l'accueil.
 */
object I18n {
    val LANGS = listOf("fr", "en", "es", "it", "de", "pt", "ru", "nl", "zh")
    val NAMES = mapOf("fr" to "Français", "en" to "English", "es" to "Español", "it" to "Italiano", "de" to "Deutsch",
        "pt" to "Português", "ru" to "Русский", "nl" to "Nederlands", "zh" to "中文")
    @Volatile var lang = "fr"
        private set
    @Volatile internal var map: Map<String, String> = emptyMap()
    /** Format des nombres et des dates dans la langue choisie. */
    val locale: Locale get() = if (lang == "zh") Locale.SIMPLIFIED_CHINESE else Locale.forLanguageTag(lang)

    /** [force] : langue imposée au lancement (option « lang » des captures), sans changer le choix enregistré. */
    fun init(ctx: Context, force: String? = null) {
        val saved = ctx.getSharedPreferences("langue", Context.MODE_PRIVATE).getString("lang", null)
        val sys = Locale.getDefault().language
        lang = force?.takeIf { it in LANGS } ?: saved?.takeIf { it in LANGS } ?: if (sys in LANGS) sys else "en"
        map = if (lang == "fr") emptyMap() else load(ctx, lang)
    }

    fun load(ctx: Context, l: String): Map<String, String> = runCatching {
        val o = JSONObject(ctx.assets.open("i18n/$l.json").bufferedReader().readText())
        o.keys().asSequence().associateWith { o.getString(it) }
    }.getOrDefault(emptyMap())

    /** Change de langue et relance l'app (les textes déjà calculés sont refaits). */
    fun choose(activity: Activity, l: String) {
        activity.getSharedPreferences("langue", Context.MODE_PRIVATE).edit().putString("lang", l).commit()
        activity.startActivity(Intent(activity, activity.javaClass).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        Runtime.getRuntime().exit(0)
    }
}

/** Texte traduit ; {0}, {1}… remplacés par les arguments. */
fun tr(fr: String, vararg args: Any?): String {
    var s = I18n.map[fr] ?: fr
    args.forEachIndexed { i, v -> s = s.replace("{$i}", v?.toString() ?: "") }
    return s
}

/**
 * Texte venu du moteur 3D (nom de pièce, métal, message) : traduit tel quel s'il est connu, sinon morceau par morceau
 * autour de « · », les nombres devenant {0}, {1}… (« Rang 2 · perle rubis » → « Row 2 · bead ruby »).
 */
fun trName(s: String): String {
    if (I18n.map.isEmpty()) return s
    I18n.map[s]?.let { return it }
    return s.split(" · ").joinToString(" · ") { part ->
        I18n.map[part] ?: run {
            val nums = NUM.findAll(part).map { it.value }.toList()
            var i = 0
            val key = NUM.replace(part) { "{${i++}}" }
            I18n.map[key]?.let { t -> nums.foldIndexed(t) { k, a, n -> a.replace("{$k}", n) } }
                ?: I18n.map[part.substringBefore(' ')]?.let { it + part.removePrefix(part.substringBefore(' ')) }   // « perle rubis » : premier mot
                ?: part
        }
    }
}
private val NUM = Regex("\\d+(?:[.,]\\d+)?")
