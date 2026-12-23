package fr.gemsofrod.gestion.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.text.NumberFormat
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Dessine le widget « tableau de bord » dans une image, aux couleurs du site
 * (Rubis nuit : bordeaux, or champagne) : quatre tuiles — ventes, visites,
 * or, lettre — chacune avec son chiffre et sa courbe des 30 derniers jours.
 * Une seule série par graphique, un seul axe, la dernière valeur écrite au
 * bout de la courbe.
 */
object TableauRenderer {
    private const val BG = 0xFF1A050B.toInt()
    private const val BG2 = 0xFF2C0B14.toInt()
    private const val TILE = 0x993D121D.toInt()
    private const val BORDER = 0x59D9B673
    private const val GOLD = 0xFFD9B673.toInt()
    private const val INK = 0xFFF6EBE2.toInt()
    private const val MUTE = 0xFFD2B9B6.toInt()
    private const val AXIS = 0x4DD2B9B6
    private const val UP = 0xFF9FD3A8.toInt()
    private const val DOWN = 0xFFF0A3A3.toInt()

    private val FR = Locale.FRANCE
    private fun eur(v: Double, decimals: Int = 0): String = NumberFormat.getCurrencyInstance(FR).apply {
        maximumFractionDigits = decimals; minimumFractionDigits = decimals
    }.format(v).replace(' ', ' ').replace(' ', ' ')
    private fun num(v: Number): String = NumberFormat.getIntegerInstance(FR).format(v).replace(' ', ' ').replace(' ', ' ')

    /**
     * @param widthDp / heightDp taille du widget sur l'écran d'accueil
     * @param density densité de l'écran (pixels par dp)
     * @param data null tant qu'aucune donnée n'a été reçue
     * @param message ligne d'état (clé manquante, hors ligne…) ou null
     */
    fun render(widthDp: Int, heightDp: Int, density: Float, data: Tableau?, message: String?): Bitmap {
        // Plafond raisonnable : les images de widget passent par un Binder limité en taille.
        val scale = min(density, 2.5f)
        val w = max(1, (widthDp * scale).roundToInt())
        val h = max(1, (heightDp * scale).roundToInt())
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val dp = scale
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        // Fond
        val r = 22 * dp
        p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), BG2, BG, Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), r, r, p)
        p.shader = null

        val pad = 10 * dp
        var top = pad
        val showHeader = heightDp >= 170
        if (showHeader) {
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            p.color = GOLD; p.textSize = 9.5f * dp; p.letterSpacing = 0.22f
            c.drawText("GEMS OF ROD", pad + 2 * dp, top + 10 * dp, p)
            p.letterSpacing = 0f
            p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            p.color = INK; p.textSize = 17 * dp
            c.drawText("Tableau de bord", pad + 2 * dp, top + 29 * dp, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            p.textSize = 9.5f * dp; p.textAlign = Paint.Align.RIGHT
            val state = if (data == null) "" else message ?: ("Mis à jour " + time(data.updated))
            p.color = if (message != null) GOLD else MUTE
            c.drawText(fit(state, p, w - 2 * pad - 130 * dp), w - pad - 2 * dp, top + 29 * dp, p)
            p.textAlign = Paint.Align.LEFT
            top += 38 * dp
        }

        val gap = 7 * dp
        val tw = (w - 2 * pad - gap) / 2
        val th = (h - top - pad - gap) / 2
        val cells = listOf(
            RectF(pad, top, pad + tw, top + th), RectF(pad + tw + gap, top, w - pad, top + th),
            RectF(pad, top + th + gap, pad + tw, h - pad), RectF(pad + tw + gap, top + th + gap, w - pad, h - pad),
        )
        if (data == null) {
            cells.forEach { tile(c, it, dp) }
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            p.color = GOLD; p.textSize = 11 * dp; p.textAlign = Paint.Align.CENTER
            c.drawText(fit(message ?: "Chargement…", p, w - 2 * pad), w / 2f, h / 2f + 4 * dp, p)
            p.textAlign = Paint.Align.LEFT
            return bmp
        }

        // Ventes
        run {
            val diff = if (data.salesPrevMonth != null && data.salesPrevMonth > 0 && data.salesMonth != null)
                ((data.salesMonth - data.salesPrevMonth) / data.salesPrevMonth * 100).roundToInt() else null
            val sub = data.salesCount?.let { n -> "$n vente" + (if (n > 1) "s" else "") + " ce mois" } ?: ""
            card(c, cells[0], dp, "VENTES", data.salesMonth?.let { eur(it) }, sub, data.salesError,
                diff?.let { (if (it >= 0) "▲ " else "▼ ") + "${kotlin.math.abs(it)} %" to (if (it >= 0) UP else DOWN) }) { box ->
                bars(c, box, dp, data.salesDays)
            }
        }
        // Visites
        card(c, cells[1], dp, "VISITES", data.visits7?.let { num(it) }, data.visits30?.let { "7 jours · ${num(it)} en 30 j" } ?: "7 jours",
            data.visitsError, null) { box -> line(c, box, dp, data.visitDays) { num(it.roundToInt()) } }
        // Or
        card(c, cells[2], dp, "OR · € LE GRAMME", data.gold?.let { eur(it, 2) },
            listOfNotNull(data.silver?.let { "Argent " + eur(it, 2) }, data.platinum?.let { "Platine " + eur(it, 2) }).joinToString(" · "),
            data.metalsError, null) { box ->
            if (data.goldHistory.size >= 2) line(c, box, dp, data.goldHistory) { eur(it) } else note(c, box, dp, "Courbe relevée chaque jour")
        }
        // Lettre
        val letterSub = listOfNotNull(
            data.openRate?.let { "${num(it.roundToInt())} % d'ouverture" },
            data.nextLetter?.let { d -> runCatching { "prochaine le " + OffsetDateTime.parse(d).format(DateTimeFormatter.ofPattern("d MMM", FR)) }.getOrNull() },
        ).joinToString(" · ").ifBlank { "inscrits" }
        card(c, cells[3], dp, "LETTRE", data.subscribers?.let { num(it) }, letterSub, data.letterError, null) { box ->
            if (data.subscriberHistory.size >= 2) line(c, box, dp, data.subscriberHistory) { num(it.roundToInt()) }
            else note(c, box, dp, "Courbe relevée chaque jour")
        }
        if (!showHeader && message != null) {
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            p.color = GOLD; p.textSize = 8.5f * dp; p.textAlign = Paint.Align.CENTER
            c.drawText(fit(message, p, w - 2 * pad), w / 2f, h - 2 * dp, p)
        }
        return bmp
    }

    private fun time(iso: String): String = runCatching {
        val t = OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault())
        if (t.toLocalDate() == LocalDate.now()) t.format(DateTimeFormatter.ofPattern("HH:mm"))
        else t.format(DateTimeFormatter.ofPattern("d MMM HH:mm", FR))
    }.getOrDefault("")

    private fun fit(text: String, p: Paint, maxW: Float): String {
        if (p.measureText(text) <= maxW) return text
        var t = text
        while (t.isNotEmpty() && p.measureText("$t…") > maxW) t = t.dropLast(1)
        return "$t…"
    }

    private fun tile(c: Canvas, b: RectF, dp: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = TILE
        c.drawRoundRect(b, 14 * dp, 14 * dp, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = max(1f, dp * 0.8f); p.color = BORDER
        c.drawRoundRect(b, 14 * dp, 14 * dp, p)
    }

    private fun card(
        c: Canvas, b: RectF, dp: Float, label: String, value: String?, sub: String, error: String?,
        badge: Pair<String, Int>?, chart: (RectF) -> Unit,
    ) {
        tile(c, b, dp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val ip = 9 * dp
        val inner = b.width() - 2 * ip
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.color = GOLD; p.textSize = 8 * dp; p.letterSpacing = 0.18f
        c.drawText(fit(label, p, inner), b.left + ip, b.top + ip + 7 * dp, p)
        p.letterSpacing = 0f
        if (error != null) {
            p.color = 0xFFF0C2A3.toInt(); p.textSize = 9 * dp
            c.drawText(fit(error, p, inner), b.left + ip, b.top + ip + 24 * dp, p)
            return
        }
        // Chiffre principal, réduit s'il ne tient pas
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        p.color = INK
        var size = min(24 * dp, b.height() * 0.24f)
        p.textSize = size
        val v = value ?: "—"
        val badgeW = badge?.let { Paint(p).apply { typeface = Typeface.SANS_SERIF; textSize = 9 * dp }.measureText(it.first) + 6 * dp } ?: 0f
        while (p.measureText(v) > inner - badgeW && size > 10 * dp) { size -= dp; p.textSize = size }
        val vy = b.top + ip + 9 * dp + size
        c.drawText(v, b.left + ip, vy, p)
        if (badge != null) {
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            p.textSize = 9 * dp; p.color = badge.second; p.textAlign = Paint.Align.RIGHT
            c.drawText(badge.first, b.right - ip, vy - 2 * dp, p)
            p.textAlign = Paint.Align.LEFT
        }
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.color = MUTE; p.textSize = 8.5f * dp
        val sy = vy + 12 * dp
        if (sub.isNotBlank()) c.drawText(fit(sub, p, inner), b.left + ip, sy, p)
        val box = RectF(b.left + ip, sy + 5 * dp, b.right - ip, b.bottom - ip + 2 * dp)
        if (box.height() > 14 * dp) chart(box)
    }

    private fun note(c: Canvas, b: RectF, dp: Float, text: String) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        p.color = MUTE; p.textSize = 9 * dp
        c.drawText(fit(text, p, b.width()), b.left, b.centerY(), p)
    }

    /** Barres des ventes par jour, bouts arrondis, posées sur la ligne de base. */
    private fun bars(c: Canvas, b: RectF, dp: Float, pts: List<Point>) {
        if (pts.isEmpty()) return
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val base = b.bottom
        p.color = AXIS; p.strokeWidth = max(1f, dp * 0.7f)
        c.drawLine(b.left, base, b.right, base, p)
        val maxV = max(pts.maxOf { it.value }, 1.0)
        val bw = b.width() / pts.size
        val gap = max(2 * dp, bw * 0.22f)
        p.color = GOLD
        pts.forEachIndexed { i, pt ->
            if (pt.value <= 0) return@forEachIndexed
            val bh = max(2.5f * dp, ((b.height() - 2 * dp) * pt.value / maxV).toFloat())
            val x = b.left + i * bw + gap / 2
            val rr = min(3 * dp, (bw - gap) / 2)
            val path = Path()
            path.addRoundRect(RectF(x, base - bh, x + bw - gap, base), floatArrayOf(rr, rr, rr, rr, 0f, 0f, 0f, 0f), Path.Direction.CW)
            c.drawPath(path, p)
        }
    }

    /** Courbe d'une seule série, aire dégradée dessous, dernière valeur au bout. */
    private fun line(c: Canvas, b: RectF, dp: Float, pts: List<Point>, fmt: (Double) -> String) {
        if (pts.isEmpty()) return
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textSize = 8.5f * dp
        val lastLabel = fmt(pts.last().value)
        val right = b.right - p.measureText(lastLabel) - 6 * dp
        val top = b.top + 4 * dp
        val lo = pts.minOf { it.value }; val hi = pts.maxOf { it.value }
        val span = (hi - lo).takeIf { it > 0 } ?: (kotlin.math.abs(hi) * 0.05).takeIf { it > 0 } ?: 1.0
        val minV = lo - span * 0.12; val maxV = hi + span * 0.12
        fun x(i: Int) = if (pts.size < 2) (b.left + right) / 2 else b.left + i * (right - b.left) / (pts.size - 1)
        fun y(v: Double) = (top + (b.bottom - top) * (1 - (v - minV) / (maxV - minV))).toFloat()
        p.color = AXIS; p.strokeWidth = max(1f, dp * 0.7f)
        c.drawLine(b.left, b.bottom, right, b.bottom, p)
        val path = Path()
        pts.forEachIndexed { i, pt -> if (i == 0) path.moveTo(x(i), y(pt.value)) else path.lineTo(x(i), y(pt.value)) }
        if (pts.size > 1) {
            val area = Path(path).apply { lineTo(x(pts.size - 1), b.bottom); lineTo(x(0), b.bottom); close() }
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, top, 0f, b.bottom, 0x52D9B673, 0x00D9B673, Shader.TileMode.CLAMP)
            }
            c.drawPath(area, fill)
        }
        p.style = Paint.Style.STROKE; p.color = GOLD; p.strokeWidth = 1.6f * dp
        p.strokeJoin = Paint.Join.ROUND; p.strokeCap = Paint.Cap.ROUND
        c.drawPath(path, p)
        val lx = x(pts.size - 1); val ly = y(pts.last().value)
        p.style = Paint.Style.FILL; p.color = BG
        c.drawCircle(lx, ly, 3.6f * dp, p)
        p.color = GOLD
        c.drawCircle(lx, ly, 2.4f * dp, p)
        p.color = INK
        c.drawText(lastLabel, lx + 5 * dp, min(max(ly + 3 * dp, b.top + 9 * dp), b.bottom), p)
    }
}
