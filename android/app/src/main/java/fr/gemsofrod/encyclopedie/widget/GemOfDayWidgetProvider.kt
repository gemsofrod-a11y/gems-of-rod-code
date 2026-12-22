package fr.gemsofrod.encyclopedie.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.os.Bundle
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import fr.gemsofrod.encyclopedie.MainActivity
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.GemLocalization
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.LanguageRepository
import java.time.LocalDate
import java.util.Locale

/**
 * Widget d'écran d'accueil « Gemme du jour » : affiche une pierre choisie de
 * façon déterministe selon le jour de l'année (même pierre pour tout le
 * monde le même jour, sans état à synchroniser). Implémenté en
 * [AppWidgetProvider]/[RemoteViews] classiques (API du framework Android,
 * aucune dépendance ajoutée) plutôt qu'avec Glance.
 *
 * Le fond du widget est une photo de la pierre quand une existe (crédits
 * [GemImages]), sinon un aplat de sa couleur dominante ([androidx.compose.ui.graphics.Color]
 * — la même que celle utilisée dans le reste de l'application) — les deux
 * cas sont composés en un seul bitmap arrondi (mêmes coins que l'ancien
 * fond statique) car `RemoteViews` ne peut pas découper les coins d'une
 * `ImageView` selon la forme d'une vue voisine.
 *
 * La pierre du jour balaie tout [GemsRepository.gems] (`dayOfYear % taille`),
 * pas une poignée de pierres fixes. Le rafraîchissement quotidien
 * s'appuie sur une alarme explicite ([scheduleNextRefresh]) plutôt que sur
 * `updatePeriodMillis` seul (peu fiable sur de nombreux appareils, voir sa
 * documentation) — sans elle le widget pouvait sembler bloqué sur les
 * mêmes quelques pierres faute de rafraîchissement régulier.
 */
class GemOfDayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        // Filet de sécurité : chaque fois que l'OS déclenche onUpdate (à
        // l'ajout du widget, ou lors d'un des rares passages de son horloge
        // interne peu fiable — voir scheduleNextRefresh), on (re)arme aussi
        // notre propre alarme explicite.
        scheduleNextRefresh(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        // Redessine le fond à la nouvelle taille lors d'un redimensionnement
        // du widget (resizeMode="horizontal|vertical" dans le manifeste).
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onEnabled(context: Context) {
        scheduleNextRefresh(context)
    }

    override fun onDisabled(context: Context) {
        // Plus aucune instance du widget sur un écran d'accueil : inutile de
        // continuer à réveiller l'appareil chaque jour pour rien.
        cancelScheduledRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH, Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                refreshAllWidgets(context)
                scheduleNextRefresh(context)
            }
        }
    }

    companion object {
        private const val DEFAULT_WIDTH_DP = 180
        private const val DEFAULT_HEIGHT_DP = 90
        private const val CORNER_RADIUS_DP = 16f
        private const val BORDER_WIDTH_DP = 1f
        private const val BORDER_COLOR = 0x33D6B872
        private const val SCRIM_COLOR = 0x59000000

        private const val ACTION_REFRESH = "fr.gemsofrod.encyclopedie.widget.ACTION_REFRESH_GEM_OF_DAY"
        private const val REFRESH_INTERVAL_MILLIS = 24L * 60 * 60 * 1000

        private fun refreshPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, GemOfDayWidgetProvider::class.java).apply { action = ACTION_REFRESH }
            return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /**
         * Programme un rafraîchissement dans ~24h via une alarme explicite.
         * `updatePeriodMillis` dans le manifeste widget (mécanisme natif de
         * l'OS) n'est pas fiable, surtout au-delà de 30 minutes : de
         * nombreux appareils le retardent, le fusionnent avec d'autres
         * réveils ou le laissent filer plusieurs jours sous Doze/économie de
         * batterie — d'où l'impression d'un widget « bloqué » qui ne montre
         * qu'une poignée de pierres au lieu de tourner sur tout le
         * catalogue. `setAndAllowWhileIdle` (imprécis mais livré même en
         * Doze, sans permission spéciale contrairement à son équivalent
         * exact) et une alarme qui se reprogramme elle-même à chaque
         * déclenchement offrent un vrai changement quotidien.
         */
        private fun scheduleNextRefresh(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val triggerAt = System.currentTimeMillis() + REFRESH_INTERVAL_MILLIS
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, refreshPendingIntent(context))
            }
        }

        private fun cancelScheduledRefresh(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            alarmManager.cancel(refreshPendingIntent(context))
        }

        private fun refreshAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, GemOfDayWidgetProvider::class.java))
            for (appWidgetId in widgetIds) {
                updateWidget(context, appWidgetManager, appWidgetId)
            }
        }

        /**
         * Plafond de sécurité en pixels pour le bitmap composé : RemoteViews
         * transmet les bitmaps tels quels via Binder IPC (pas de compression
         * automatique), et un widget agrandi par l'utilisateur sur un écran
         * haute densité peut sinon produire un bitmap assez lourd pour
         * dépasser la limite de transaction Binder et faire échouer
         * silencieusement (ou plus rarement, planter) la mise à jour.
         */
        private const val MAX_BITMAP_WIDTH_PX = 640
        private const val MAX_BITMAP_HEIGHT_PX = 400

        /**
         * Contexte dont les ressources sont résolues dans la langue choisie
         * par l'utilisateur dans l'application (indépendante de la langue
         * système), même patron que `MainActivity.attachBaseContext` — un
         * widget est inflaté hors du cycle de vie de l'Activity, donc sans
         * ce contournement ses textes statiques suivraient la langue système
         * plutôt que la préférence in-app.
         */
        private fun localizedContext(context: Context): Context {
            val locale = Locale(LanguageRepository.getLanguage(context).code)
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)
            return context.createConfigurationContext(config)
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            // Ne doit jamais faire planter l'appelant (MainActivity.onCreate
            // rafraîchit les widgets à chaque ouverture de l'app) : au pire,
            // le widget garde son affichage précédent.
            runCatching { updateWidgetInternal(context, appWidgetManager, appWidgetId) }
        }

        private fun updateWidgetInternal(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val gemOfDay = GemsRepository.gemOfDay(LocalDate.now().dayOfYear)
            val languageCode = LanguageRepository.getLanguage(context).code
            val localizedGem = GemLocalization.localize(gemOfDay, languageCode)
            val labelContext = localizedContext(context)

            val density = context.resources.displayMetrics.density
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val widthPx = (options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, DEFAULT_WIDTH_DP) * density)
                .toInt().coerceIn(1, MAX_BITMAP_WIDTH_PX)
            val heightPx = (options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, DEFAULT_HEIGHT_DP) * density)
                .toInt().coerceIn(1, MAX_BITMAP_HEIGHT_PX)

            val photo = loadGemPhoto(context, gemOfDay.id, widthPx, heightPx)
            val background = buildBackgroundBitmap(
                density = density,
                widthPx = widthPx,
                heightPx = heightPx,
                photo = photo,
                fallbackColorArgb = gemOfDay.couleur.swatch.toArgb()
            )

            val views = RemoteViews(context.packageName, R.layout.widget_gem_of_day).apply {
                setTextViewText(R.id.widget_label, labelContext.getString(R.string.widget_gem_of_day_label))
                setTextViewText(R.id.widget_gem_name, localizedGem.nom)
                setTextViewText(R.id.widget_gem_family, localizedGem.famille)
                setImageViewBitmap(R.id.widget_gem_image, background)
            }

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        /**
         * Charge la photo « facettée » de la pierre si elle existe (même
         * priorité que [fr.gemsofrod.encyclopedie.ui.screens.FavoritesScreen] :
         * FACETTEE d'abord, sinon la première photo disponible), sous-échantillonnée
         * à la taille cible pour limiter la mémoire utilisée. `null` si la
         * pierre n'a aucune photo créditée.
         */
        private fun loadGemPhoto(context: Context, gemId: String, targetWidthPx: Int, targetHeightPx: Int): Bitmap? {
            val credit = GemImages.creditsFor(gemId).let { credits ->
                credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull()
            } ?: return null

            val resId = context.resources.getIdentifier(credit.drawableName, "drawable", context.packageName)
            if (resId == 0) return null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > targetWidthPx * 2 || bounds.outHeight / sampleSize > targetHeightPx * 2) {
                sampleSize *= 2
            }
            return BitmapFactory.decodeResource(
                context.resources,
                resId,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            )
        }

        /**
         * Compose le fond du widget en un seul bitmap : la photo de la pierre
         * (recadrée en « center crop ») si elle existe, sinon un aplat de sa
         * couleur ; un voile semi-transparent par-dessus pour garder le texte
         * lisible dans les deux cas ; le tout découpé aux coins arrondis avec
         * une bordure dorée, pour reprendre exactement l'apparence de l'ancien
         * fond statique (drawable/widget_background, désormais inutile).
         */
        private fun buildBackgroundBitmap(
            density: Float,
            widthPx: Int,
            heightPx: Int,
            photo: Bitmap?,
            fallbackColorArgb: Int
        ): Bitmap {
            val cornerRadiusPx = CORNER_RADIUS_DP * density
            val borderWidthPx = BORDER_WIDTH_DP * density

            val result = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(result)
            val rect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())

            // Masque aux coins arrondis : tout ce qui est dessiné ensuite avec
            // ce même Paint (mode SRC_IN) reste confiné à cette forme.
            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, maskPaint)
            maskPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)

            if (photo != null) {
                val scale = maxOf(widthPx.toFloat() / photo.width, heightPx.toFloat() / photo.height)
                val scaledWidth = photo.width * scale
                val scaledHeight = photo.height * scale
                val left = (widthPx - scaledWidth) / 2f
                val top = (heightPx - scaledHeight) / 2f
                canvas.drawBitmap(photo, null, RectF(left, top, left + scaledWidth, top + scaledHeight), maskPaint)
            } else {
                canvas.drawRect(rect, Paint(maskPaint).apply { color = fallbackColorArgb })
            }

            // Voile semi-transparent par-dessus le contenu déjà posé
            // (photo ou couleur) : SRC_ATOP superpose normalement le voile
            // tout en restant confiné à la forme arrondie déjà établie —
            // contrairement à SRC_IN (utilisé ci-dessus pour poser le
            // contenu), qui REMPLACE la destination au lieu de la
            // superposer et effacerait donc entièrement la photo/couleur.
            canvas.drawRect(
                rect,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = SCRIM_COLOR
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
                }
            )

            val inset = borderWidthPx / 2f
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = borderWidthPx
                color = BORDER_COLOR
            }
            canvas.drawRoundRect(
                RectF(inset, inset, widthPx - inset, heightPx - inset),
                cornerRadiusPx,
                cornerRadiusPx,
                borderPaint
            )

            return result
        }
    }
}
