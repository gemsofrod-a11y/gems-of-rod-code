package fr.gemsofrod.cad

import android.app.Activity
import android.content.Context

/** Variante atelier (APK de Sébastien) : tout est débloqué, pas de Google Play. */
object Store {
    val PAID = false
    fun start(ctx: Context) { Pro.active = true }
    fun buy(activity: Activity, offerId: String) {}
    fun restore() {}
    fun manage(ctx: Context) {}
}
