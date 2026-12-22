package fr.gemsofrod.encyclopedie.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import fr.gemsofrod.encyclopedie.R
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/**
 * Fiche de taille à poser près de la machine (A4) : trois vues, puis chaque
 * passe avec l'angle à afficher, les index, jusqu'où couper et les dimensions à
 * retrouver au pied à coulisse.
 */
object FacetSheetPdf {
    internal const val W = 595
    internal const val H = 842
    private const val M = 36f

    private fun f(v: Double, d: Int) = String.format(Locale.getDefault(), "%.${d}f", v)
    private fun ink(size: Float, bold: Boolean = false, tone: Int = Color.BLACK) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; isFakeBoldText = bold; color = tone }

    fun generate(context: Context, design: FacetDesign, machine: MachineSetup): File {
        val doc = PdfDocument()
        var number = 0
        var page: PdfDocument.Page? = null
        draw(context, design, machine) {
            page?.let { doc.finishPage(it) }
            number++
            doc.startPage(PdfDocument.PageInfo.Builder(W, H, number).create()).also { page = it }.canvas
        }
        page?.let { doc.finishPage(it) }
        val dir = File(context.cacheDir, "facet_renders").apply { mkdirs() }
        val name = design.name.map { if (it.isLetterOrDigit()) it else '_' }.joinToString("").take(40).ifBlank { "taille" }
        val out = File(dir, "fiche_$name.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }

    /** Dessine la fiche ; [newPage] ouvre une page de [W] × [H] points et rend sa surface. */
    internal fun draw(context: Context, design: FacetDesign, machine: MachineSetup, newPage: () -> Canvas) {
        val stone = FacetGeometry.build(design)
        val metrics = FacetGeometry.metrics(design, stone)
        val checks = FacetPro.checks(design).associateBy { it.tier }
        val gold = Color.rgb(150, 112, 40)
        val rule = Paint().apply { color = Color.rgb(205, 200, 188); strokeWidth = 0.7f }
        var c = newPage()
        var y = M

        fun text(s: String, x: Float, width: Float, p: TextPaint, top: Float): Float {
            val l = StaticLayout.Builder.obtain(s, 0, s.length, p, max(1, width.toInt())).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
            c.save(); c.translate(x, top); l.draw(c); c.restore()
            return l.height.toFloat()
        }
        fun next() { c = newPage(); y = M }

        y += text(design.name, M, W - 2 * M - 130, ink(21f, true), y) + 2
        c.drawText("GEMS OF ROD", W - M - 96, M + 15, ink(12f, true, gold))
        val locale = context.resources.configuration.locales[0]
        y += text(context.getString(R.string.pro_sheet) + " · " + DateFormat.getDateInstance(DateFormat.LONG, locale).format(Date()), M, W - 2 * M, ink(10f, tone = Color.DKGRAY), y) + 8
        val material = design.material
        val facts = buildList {
            add(context.getString(R.string.facet_material_constants, f(material.ri, 3), f(material.sg, 2), f(material.dispersion, 3)))
            add(context.getString(R.string.facet_critical_line, f(material.criticalAngleDeg, 1)))
            add(context.getString(R.string.pro_indices, design.wheel))
            if (machine.angleOffsetDeg != 0.0) add(context.getString(R.string.pro_offset) + " : " + (if (machine.angleOffsetDeg > 0) "+" else "") + f(machine.angleOffsetDeg, 2) + "°")
        }
        y += text(facts.joinToString("   ·   "), M, W - 2 * M, ink(10f), y) + 4
        if (metrics != null) {
            val size = "${f(metrics.lengthMm, 2)} × ${f(metrics.widthMm, 2)} × ${f(metrics.heightMm, 2)} mm   ·   ${f(metrics.carats, 2)} ct"
            val shares = if (!metrics.complete) "" else "   ·   " + listOf(R.string.facet_sum_table to metrics.tablePercent, R.string.facet_sum_crown to metrics.crownPercent, R.string.facet_sum_pavilion to metrics.pavilionPercent, R.string.facet_sum_total to metrics.totalPercent)
                .joinToString("   ·   ") { (l, v) -> context.getString(l) + " " + f(v, 1) + " %" }
            y += text(size + shares, M, W - 2 * M, ink(10f, true), y) + 10
        }

        // trois vues
        val box = (W - 2 * M - 20) / 3f
        listOf(R.string.facet_tab_crown, R.string.facet_tab_pavilion, R.string.pro_sheet_profile).forEachIndexed { i, label ->
            val x = M + i * (box + 10)
            c.drawText(context.getString(label), x, y + 9, ink(9.5f, true, gold))
            drawView(c, design, stone, i, x + box / 2, y + 16 + box / 2, box / 2)
        }
        y += box + 28

        // passes
        val cols = floatArrayOf(M, M + 38, M + 92, M + 146, M + 310, M + 430)
        val head = ink(8.5f, true, Color.DKGRAY)
        fun header() {
            val titles = listOf(
                context.getString(R.string.pro_col_pass), context.getString(R.string.pro_dial), context.getString(R.string.pro_true_angle),
                context.getString(R.string.pro_col_index), context.getString(R.string.pro_col_cut), context.getString(R.string.pro_after)
            )
            var tall = 0f
            titles.forEachIndexed { i, s -> tall = max(tall, text(s, cols[i], (if (i < 5) cols[i + 1] else W - M) - cols[i] - 6, head, y)) }
            y += tall + 3; c.drawLine(M, y, W - M, y, rule); y += 5
        }
        header()
        val body = ink(10f); val strong = ink(12f, true)
        var side: FacetSide? = null
        design.tiers.forEachIndexed { i, t ->
            if (t.hidden) return@forEachIndexed
            if (y > H - M - 70) { next(); header() }
            if (t.side != side) {
                side = t.side
                c.drawText(context.getString(when (t.side) { FacetSide.PAVILION -> R.string.facet_tab_pavilion; FacetSide.GIRDLE -> R.string.facet_tab_girdle; FacetSide.CROWN -> R.string.facet_tab_crown }), M, y + 9, ink(9.5f, true, gold)); y += 15
            }
            val check = checks[i]
            val cells = listOf(
                t.name to strong, f(machine.dial(t.angleDeg), 2) + "°" to strong, f(t.angleDeg, 2) + "°" to body,
                t.indices.joinToString("  ") { FacetWheels.display(it, design.wheel) } to body, (cut(context, t) + (check?.acrossFlatsMm?.let { "\n" + context.getString(R.string.pro_across, f(it, 2)) } ?: "")) to body,
                (check?.let { "${f(it.lengthMm, 2)} × ${f(it.widthMm, 2)} × ${f(it.heightMm, 2)}" } ?: "") to body
            )
            var tall = 0f
            cells.forEachIndexed { k, (s, p) -> tall = max(tall, text(s, cols[k], (if (k < 5) cols[k + 1] else W - M) - cols[k] - 6, p, y)) }
            y += tall + 5
            if ((check?.criticalMarginDeg ?: 1.0) < 0) y += text(context.getString(R.string.pro_margin_bad, f(-(check!!.criticalMarginDeg!!), 1)), cols[1], W - M - cols[1], ink(9f, tone = Color.rgb(170, 30, 40)), y) + 4
            c.drawLine(M, y, W - M, y, rule); y += 5
        }
        if (y > H - M - 60) next()
        y += 4
        text(context.getString(R.string.pro_sheet_note), M, W - 2 * M, ink(8.5f, tone = Color.DKGRAY), y)
    }

    private fun cut(context: Context, t: FacetTier): String = when (t.rule) {
        FacetRule.CENTER -> context.getString(R.string.facet_ins_center)
        FacetRule.WIDTH -> if (t.value == 1.0) context.getString(R.string.facet_ins_width) else context.getString(R.string.facet_ins_width_value, f(t.value, 2))
        FacetRule.LEVEL -> context.getString(R.string.facet_ins_level)
        FacetRule.GIRDLE_TOP -> context.getString(R.string.facet_ins_girdle_top)
        FacetRule.MEET -> context.getString(R.string.facet_ins_meet, t.meet.joinToString(", "))
        FacetRule.TABLE -> context.getString(R.string.facet_ins_table, f(t.value * 100, 1))
        FacetRule.VALUE -> context.getString(R.string.facet_ins_value, f(t.value, 3))
    }

    /** [view] 0 : couronne de dessus ; 1 : pavillon de dessous ; 2 : profil. */
    private fun drawView(c: Canvas, design: FacetDesign, stone: FacetStone, view: Int, cx: Float, cy: Float, half: Float) {
        val all = stone.faces.flatMap { it.points }
        if (all.isEmpty()) return
        val mid = (all.maxOf { it.y } + all.minOf { it.y }) / 2
        val reach = if (view < 2) all.maxOf { hypot(it.x, it.z) } else all.maxOf { max(kotlin.math.abs(it.x), kotlin.math.abs(it.y - mid)) }
        val k = half * (if (view < 2) 0.80 else 0.92) / reach
        fun x(p: Vec3) = (cx + p.x * k).toFloat()
        fun y(p: Vec3) = (cy + when (view) { 0 -> p.z; 1 -> -p.z; else -> mid - p.y } * k).toFloat()
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 0.8f; color = Color.rgb(40, 40, 40) }
        for (f in stone.faces) {
            val n = f.plane?.n ?: continue
            if (when (view) { 0 -> n.y < 1e-6; 1 -> n.y > -1e-6; else -> n.z < 1e-6 }) continue
            val path = Path()
            f.points.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(p), y(p)) else path.lineTo(x(p), y(p)) }
            path.close(); c.drawPath(path, line)
        }
        if (view == 2) return
        // couronne d'index : une graduation tous les 1/16 de tour
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 7f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        for (i in 0 until 16) {
            if (design.wheel * i % 16 != 0) continue
            val a = i / 16.0 * 2 * PI
            val s = if (view == 0) 1 else -1
            c.drawText(FacetWheels.display(design.wheel * i / 16, design.wheel), (cx + cos(a) * half * 0.92).toFloat(), (cy + s * sin(a) * half * 0.92).toFloat() + 2.5f, p)
        }
    }
}
