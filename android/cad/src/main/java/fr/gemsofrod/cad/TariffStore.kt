package fr.gemsofrod.cad

import android.content.Context
import org.json.JSONObject

/** Tarifs de l'utilisateur, gardés dans les préférences de l'app (« Mes tarifs »). */
object TariffStore {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("studio-cao", Context.MODE_PRIVATE)

    fun load(ctx: Context): Tariffs {
        val p = prefs(ctx)
        p.getString("tarifs", null)?.let { s -> runCatching { return Tariffs.fromJson(JSONObject(s)) } }
        // Ancienne version : seul le cours de l'or 18 ct était gardé.
        val init = TariffDefaults.initial
        return if (p.contains("gold18")) init.copy(gold18 = p.getFloat("gold18", 0f).toDouble()) else init
    }

    fun save(ctx: Context, t: Tariffs) { prefs(ctx).edit().putString("tarifs", t.toJson().toString()).apply() }
}
