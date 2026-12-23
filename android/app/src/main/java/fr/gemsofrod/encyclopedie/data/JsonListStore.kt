package fr.gemsofrod.encyclopedie.data

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** Suffixe de la copie de secours écrite quand une liste enregistrée est en partie illisible. */
internal const val JSON_BACKUP_SUFFIX = "_secours"

/**
 * Relit une liste enregistrée en JSON (stock, clients, fournisseurs, carnet)
 * fiche par fiche : une fiche abîmée est laissée de côté sans faire perdre
 * les suivantes. Dans ce cas, le texte d'origine est gardé tel quel sous
 * [key] + [JSON_BACKUP_SUFFIX], car la prochaine modification réécrira la
 * liste sans la fiche illisible.
 */
internal fun <T> SharedPreferences.readJsonList(key: String, parse: (JSONObject) -> T): List<T> {
    val raw = getString(key, null) ?: return emptyList()
    val result = mutableListOf<T>()
    var damaged = false
    val array = runCatching { JSONArray(raw) }.getOrNull()
    if (array == null) {
        damaged = true
    } else {
        for (i in 0 until array.length()) {
            runCatching { parse(array.getJSONObject(i)) }
                .onSuccess { result.add(it) }
                .onFailure { damaged = true }
        }
    }
    if (damaged) edit().putString(key + JSON_BACKUP_SUFFIX, raw).apply()
    return result
}

/**
 * Enregistre la liste. Une fiche impossible à écrire (JSONObject refuse par
 * exemple un nombre infini) fait échouer l'écriture avant de toucher à ce qui
 * est déjà enregistré.
 */
internal fun <T> SharedPreferences.writeJsonList(key: String, items: List<T>, toJson: (T) -> JSONObject) {
    val array = JSONArray()
    items.forEach { array.put(toJson(it)) }
    edit().putString(key, array.toString()).apply()
}
