package fr.gemsofrod.gestion.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.widget.RemoteViews
import fr.gemsofrod.gestion.R
import kotlin.concurrent.thread

/**
 * Widget « tableau de bord » de l'écran d'accueil (demande de Sébastien du
 * 14/12/2026). Rafraîchi toutes les 5 minutes (demande de Sébastien) par une
 * alarme qui ne réveille pas le téléphone : elle ne sonne que lorsqu'il est
 * allumé, donc pas de batterie dépensée écran éteint. Android ajoute son propre
 * passage toutes les 30 minutes (updatePeriodMillis) ; un toucher le
 * rafraîchit tout de suite. L'image est redessinée à chaque changement de
 * taille du widget.
 */
class TableauWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        schedule(context)
        refresh(context, ids, fetch = true)
    }

    override fun onEnabled(context: Context) = schedule(context)

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(refreshIntent(context))
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        refresh(context, intArrayOf(id), fetch = false)
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) {
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, TableauWidget::class.java))
            if (ids.isNotEmpty()) schedule(context)
            refresh(context, ids, fetch = true)
            return
        }
        super.onReceive(context, intent)
    }

    private fun refresh(context: Context, ids: IntArray, fetch: Boolean) {
        if (ids.isEmpty()) return
        val settings = TableauSettings(context)
        // Image tout de suite avec les dernières données connues, puis appel réseau.
        draw(context, ids, settings, if (fetch && settings.key.isNotBlank()) "Mise à jour…" else null)
        if (!fetch || settings.key.isBlank()) return
        val pending = goAsync()
        thread(name = "tableau-widget") {
            try {
                val json = Tableau.fetch(settings.key)
                Tableau.parse(json) // ne garder qu'une réponse lisible
                settings.cache = json
                settings.error = ""
            } catch (e: Exception) {
                settings.error = when {
                    e is java.net.UnknownHostException || e is java.net.SocketTimeoutException -> "Hors ligne"
                    else -> e.message?.take(60) ?: "Erreur"
                }
            } finally {
                draw(context, ids, settings, null)
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "fr.gemsofrod.gestion.TABLEAU_REFRESH"
        private const val INTERVAL_MS = 5 * 60 * 1000L

        private fun refreshIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 0, Intent(context, TableauWidget::class.java).setAction(ACTION_REFRESH),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        /** Alarme répétée toutes les 5 minutes, sans réveiller le téléphone (ELAPSED_REALTIME). */
        private fun schedule(context: Context) {
            val alarms = context.getSystemService(AlarmManager::class.java) ?: return
            alarms.setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + INTERVAL_MS,
                INTERVAL_MS,
                refreshIntent(context),
            )
        }

        /** À appeler après avoir changé la clé dans l'app. */
        fun requestUpdate(context: Context) {
            context.sendBroadcast(Intent(context, TableauWidget::class.java).setAction(ACTION_REFRESH))
        }

        private fun draw(context: Context, ids: IntArray, settings: TableauSettings, busy: String?) {
            val manager = AppWidgetManager.getInstance(context)
            val data = settings.cache.takeIf { it.isNotBlank() }?.let { runCatching { Tableau.parse(it) }.getOrNull() }
            val message = when {
                settings.key.isBlank() -> "Clé à saisir dans l'app : menu ⋮ → Widget"
                busy != null -> busy
                settings.error.isNotBlank() -> settings.error
                else -> null
            }
            val density = context.resources.displayMetrics.density
            val tap = refreshIntent(context)
            for (id in ids) {
                val o = manager.getAppWidgetOptions(id)
                // En portrait, la largeur est la plus petite valeur et la hauteur la plus grande.
                val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: 320
                val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).takeIf { it > 0 } ?: 220
                val views = RemoteViews(context.packageName, R.layout.widget_tableau)
                views.setImageViewBitmap(R.id.tableau_image, TableauRenderer.render(w, h, density, data, message))
                views.setOnClickPendingIntent(R.id.tableau_image, tap)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
