package fr.gemsofrod.cad

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Ma bibliothèque (lot 5, d'après Drakon « Gallery ») : un élément (motif, pierre, gravure, texte, image),
 * un chaton ajouté ou toute une composition, gardés pour être reposés sur une autre création.
 * Un seul fichier JSON dans le stockage privé de l'app (rien ne quitte le téléphone).
 */
data class LibraryEntry(val id: String, val name: String, val kind: String, val data: JSONObject, val created: Long) {
    /** « element » : data = l'élément ; « chaton » : data = le chaton ajouté ; « composition » : data = { elements, sides }. */
    val kindLabel: String get() = when (kind) { "chaton" -> tr("Chaton"); "composition" -> tr("Composition"); else -> tr("Élément") }
}

object Library {
    private fun file(ctx: Context) = File(ctx.filesDir, "bibliotheque.json")

    fun all(ctx: Context): List<LibraryEntry> = runCatching {
        val a = JSONArray(file(ctx).readText())
        (0 until a.length()).map { i -> a.getJSONObject(i).let { o -> LibraryEntry(o.getString("id"), o.getString("name"), o.getString("kind"), o.getJSONObject("data"), o.optLong("created")) } }
    }.getOrDefault(emptyList())

    private fun write(ctx: Context, list: List<LibraryEntry>) {
        val a = JSONArray(); list.forEach { e -> a.put(JSONObject().put("id", e.id).put("name", e.name).put("kind", e.kind).put("data", e.data).put("created", e.created)) }
        writeAtomically(file(ctx), a.toString())
    }

    /** Bibliothèque présente mais illisible : on ne l'écrase pas (on la garde de côté avant d'en commencer une neuve). */
    private fun keepUnreadable(ctx: Context) {
        val f = file(ctx); if (f.exists() && runCatching { JSONArray(f.readText()) }.isFailure) f.renameTo(File(ctx.filesDir, "bibliotheque-illisible-${System.currentTimeMillis()}.json"))
    }

    fun add(ctx: Context, name: String, kind: String, data: JSONObject): LibraryEntry {
        keepUnreadable(ctx)
        val e = LibraryEntry(UUID.randomUUID().toString(), name.ifBlank { tr("Sans nom") }, kind, JSONObject(data.toString()), System.currentTimeMillis())
        write(ctx, listOf(e) + all(ctx)); return e
    }

    fun delete(ctx: Context, id: String) = write(ctx, all(ctx).filter { it.id != id })

    /** Repose une entrée sur la création : nouvelle position libre pour un élément ou un chaton, tout le reste tel quel. */
    fun apply(ring: Ring, e: LibraryEntry, freeAngle: (Ring) -> Double): Ring = when (e.kind) {
        "chaton" -> ring.withSides(ring.sides + JSONObject(e.data.toString()).put("th", freeAngle(ring)))
        "composition" -> {
            val els = e.data.optJSONArray("elements"); val sds = e.data.optJSONArray("sides")
            ring.withElements(ring.elements + (0 until (els?.length() ?: 0)).map { JSONObject(els!!.getJSONObject(it).toString()) })
                .withSides(ring.sides + (0 until (sds?.length() ?: 0)).map { JSONObject(sds!!.getJSONObject(it).toString()) })
        }
        else -> {
            val el = JSONObject(e.data.toString())
            if (el.optString("on") != "plateau" || ring.mode != "chevaliere") el.put("th", freeAngle(ring))
            if (el.optString("on") == "plateau" && ring.mode != "chevaliere") el.remove("on")
            ring.withElements(ring.elements + el)
        }
    }
}
