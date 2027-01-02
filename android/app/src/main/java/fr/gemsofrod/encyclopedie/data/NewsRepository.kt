package fr.gemsofrod.encyclopedie.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf

private const val PREFS_NAME = "gems_of_rod_news"
private const val KEY_SEEN = "seen"
private const val KEY_BASELINE = "baseline"

/**
 * Nouveautés signalées par l'étiquette « NOUVEAU » tant qu'on ne les a pas
 * ouvertes : une fois entré dedans, l'étiquette ne revient plus (gardé sur le
 * téléphone, rien n'est envoyé).
 *
 * À chaque version, ajouter ici ce qui est nouveau, avec le `versionCode` de
 * la version : une clé est soit l'adresse d'un écran (voir `Routes` dans
 * GemsNavGraph), soit une pierre ([gem]), soit une couleur ([color]).
 */
object NewsRepository {
    fun gem(id: String) = "gem/$id"
    fun color(color: GemColorCategory) = "gems/${color.name}"

    /** Pierres ajoutées au catalogue, par version. */
    val newGems: Map<Int, List<String>> = mapOf(
        217 to listOf(
            "heliotrope", "agate-mousse", "agate-de-feu", "sardonyx", "prasiolite", "jaspe-ocean",
            "calcedoine-chromifere", "larvikite", "shungite", "nuummite", "magnesite", "septaria", "bronzite",
            "nacre", "colombianite", "tektite", "oeil-de-chat", "grenat-mali", "grenat-melanite", "triphane",
            "bresilianite", "clinohumite", "dravite", "moissanite", "saphir-du-carmel",
            "musgravite", "pezzottaite", "poudretteite", "serendibite", "tugtupite", "ekanite", "johnkoivulaite",
            "cassiterite", "cuprite", "wulfenite", "willemite", "anatase", "amblygonite", "herderite", "pollucite",
            "datolite", "beryllonite", "anglesite", "triplite", "natrolite", "zincite", "phosphophyllite",
            "liddicoatite", "vanadinite"
        )
    )

    /** Écrans nouveaux, et menus à ouvrir pour trouver les nouvelles pierres. */
    private val newScreens: Map<String, Int> = mapOf(
        "birth_stone" to 211,
        "crystal_systems" to 214,
        "world_places" to 216,
        "categories" to 217,
        "couleur_list" to 217,
        "gemmes_organiques" to 217
    )

    private val news: Map<String, Int> by lazy {
        buildMap {
            putAll(newScreens)
            newGems.toSortedMap().forEach { (version, ids) ->
                ids.forEach { put(gem(it), version) }
                // une matière organique (nacre) n'est pas rangée par couleur
                GemColorCategory.entries
                    .filter { c -> GemsRepository.byColor(c).any { it.id in ids } }
                    .forEach { put(color(it), version) }
            }
        }
    }

    private var prefs: SharedPreferences? = null
    private val seen = mutableStateListOf<String>()

    /** Dernière version dont les nouveautés ne sont pas signalées : pour qui vient d'installer l'app, rien n'est « nouveau ». */
    private var baseline = 0

    fun init(context: Context) {
        if (prefs != null) return
        val app = context.applicationContext
        val store = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store
        seen.addAll(store.getStringSet(KEY_SEEN, emptySet()).orEmpty())
        if (!store.contains(KEY_BASELINE)) {
            store.edit().putInt(KEY_BASELINE, if (isFirstInstall(app)) news.values.max() else 0).apply()
        }
        baseline = store.getInt(KEY_BASELINE, 0)
    }

    private fun isFirstInstall(context: Context): Boolean = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        info.firstInstallTime == info.lastUpdateTime
    }.getOrDefault(false)

    fun isNew(key: String): Boolean = (news[key] ?: 0) > baseline && key !in seen

    /** À appeler quand l'écran ou la fiche s'ouvre, quel que soit le chemin pris. */
    fun markSeen(key: String) {
        if (key !in news || key in seen) return
        seen.add(key)
        prefs?.edit()?.putStringSet(KEY_SEEN, seen.toSet())?.apply()
    }

    /** Pour les tests et les captures : tout redevient nouveau, comme après une mise à jour. */
    internal fun resetAsUpdated() {
        seen.clear()
        baseline = 0
        prefs?.edit()?.remove(KEY_SEEN)?.putInt(KEY_BASELINE, 0)?.apply()
    }

    /** Pour les tests : relit ce qui est enregistré, comme à un nouveau lancement. */
    internal fun reload(context: Context) {
        prefs = null
        seen.clear()
        init(context)
    }
}
