package fr.gemsofrod.cad

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import fr.gemsofrod.cad.ui.climbCfg
import fr.gemsofrod.cad.ui.climbItemText
import fr.gemsofrod.cad.ui.climbKindLabel
import fr.gemsofrod.cad.ui.climbSize
import fr.gemsofrod.cad.ui.dropBackLabel
import fr.gemsofrod.cad.ui.dropCfg
import fr.gemsofrod.cad.ui.dropTierText
import fr.gemsofrod.cad.ui.dropTiers
import fr.gemsofrod.cad.ui.hoopCfg
import fr.gemsofrod.cad.ui.canRows
import fr.gemsofrod.cad.ui.hoopRows
import fr.gemsofrod.cad.ui.stoneRowText
import fr.gemsofrod.cad.ui.stoneRows
import fr.gemsofrod.cad.ui.hoopTypeLabel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Fichiers produits par l'app : écrits dans le cache puis partagés (FileProvider) ou enregistrés (Storage Access Framework). */
object Exports {
    /** Version gratuite : filigrane discret en bas du rendu (retiré par Studio Pro). */
    fun watermark(png: ByteArray): ByteArray {
        val src = android.graphics.BitmapFactory.decodeByteArray(png, 0, png.size) ?: return png
        val bmp = src.copy(android.graphics.Bitmap.Config.ARGB_8888, true)
        val c = android.graphics.Canvas(bmp)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(150, 226, 195, 137); textSize = bmp.width * 0.034f
            textAlign = android.graphics.Paint.Align.CENTER; letterSpacing = 0.25f
            setShadowLayer(4f, 0f, 1f, android.graphics.Color.argb(120, 0, 0, 0))
        }
        c.drawText(tr("GEMS OF ROD STUDIO"), bmp.width / 2f, bmp.height - bmp.height * 0.035f, p)
        return java.io.ByteArrayOutputStream().also { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }

    fun file(ctx: Context, name: String): File = File(ctx.cacheDir, "exports").apply { mkdirs() }.let { File(it, name) }

    fun safeName(p: Project, ext: String): String =
        (listOf(p.name, p.client).filter { it.isNotBlank() }.joinToString("-").lowercase(Locale.FRANCE)
            .replace(Regex("[^a-z0-9àâäéèêëîïôöùûüç]+"), "-").trim('-').ifEmpty { "bague" }) + ".$ext"

    fun share(ctx: Context, f: File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uri).putExtra(Intent.EXTRA_SUBJECT, title).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        ctx.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun copy(ctx: Context, text: String) {
        (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(tr("Studio CAO"), text))
    }

    /**
     * Fiche atelier A4 paysage : les trois vues orthogonales cotées et un cartouche
     * (projet, cliente, pierre, métal, tour de doigt, date).
     */
    fun sheetPdf(ctx: Context, p: Project, catalog: Catalog, views: List<OrthoView>, stones: Map<Double, Int> = emptyMap(), neck: NeckInfo? = null, ear: fr.gemsofrod.cad.ui.EarInfo? = null, hoop: fr.gemsofrod.cad.ui.HoopInfo? = null, rowInfo: List<fr.gemsofrod.cad.ui.HoopRow> = emptyList(), brace: fr.gemsofrod.cad.ui.BraceInfo? = null): File {
        val doc = PdfDocument(); val page = doc.startPage(PdfDocument.PageInfo.Builder(842, 595, 1).create()); val c = page.canvas
        val ink = Paint().apply { color = Color.rgb(27, 29, 33); isAntiAlias = true; textSize = 11f }
        val gold = Paint(ink).apply { color = Color.rgb(143, 106, 36) }
        val dim = Paint().apply { color = Color.rgb(155, 111, 34); strokeWidth = 1f; isAntiAlias = true }
        val dimText = Paint(ink).apply { color = Color.rgb(122, 84, 20); textSize = 9.5f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        c.drawColor(Color.WHITE)
        gold.textSize = 9f; gold.letterSpacing = 0.2f; c.drawText(tr("GEMS OF ROD · STUDIO CAO"), 36f, 40f, gold)
        ink.textSize = 20f; ink.typeface = Typeface.SERIF; c.drawText(p.name + if (p.client.isNotBlank()) " — ${p.client}" else "", 36f, 64f, ink)
        val r = p.ring; ink.textSize = 10.5f; ink.typeface = Typeface.DEFAULT
        val info = if (r.jewel == "oreille") listOf(          // oreille : bijoux posés trou par trou (l'oreille n'est que le support)
            tr("Pièce") to catalog.summary(r), tr("Métal") to catalog.metal(r.str("metal", "jaune")).label,
            if (r.at("ear.free") == true) tr("Éléments") to "${(((r.at("ear.holes") as? org.json.JSONArray)?.optJSONObject(0))?.optJSONArray("els"))?.length() ?: 0}" else tr("Bijoux") to "${ear?.lines?.size ?: 0}", tr("Date") to SimpleDateFormat(tr("d MMMM yyyy"), I18n.locale).format(Date()),
        ) else if (r.jewel == "collier") listOf(          // collier : longueur, encombrement sur le buste, perles
            tr("Pièce") to catalog.summary(r).substringAfter(" · ", tr("Collier")), tr("Longueur") to (neck?.lengths?.joinToString(" + ") { tr("{0} cm", fmtFr(it / 10, 1)) } ?: "—"),
            tr("Métal") to catalog.neck.metal(r.str("metal", "acier-dore")).label, tr("Encombrement") to (neck?.let { tr("{0} × {1} cm", fmtFr(it.width / 10, 1), fmtFr(it.drop / 10, 1)) } ?: "—"),
            (if (neck != null && neck.beads == 0 && neck.stones > 0) tr("Pierres") to "${neck.stones}" else tr("Perles") to "${neck?.beads ?: 0}"), tr("Date") to SimpleDateFormat(tr("d MMMM yyyy"), I18n.locale).format(Date()),
        ) else listOf(
            (if (r.mode == "bague") tr("Pierre") to tr("{0}, {1} {2} mm", catalog.gem(r.str("gem", "diamant")).name, catalog.cut(r.str("cut", "rond")).label.lowercase(), fmtFr(r.num("center", 6.5)))
            else tr("Pièce") to catalog.summary(r)),
            (if (r.mode == "bague") tr("Serti") to catalog.label(catalog.settings, r.str("setting", "griffes")) else if (r.climbCfg != null) tr("Pierres") to "${r.climbCfg!!.optInt("n", 5)}" else if (r.dropCfg != null) tr("Étages") to "${r.dropTiers().size}" else tr("Éléments") to tr("{0} motif(s) · {1} chaton(s) ajouté(s)", r.elements.size, r.sides.size)), if (r.jewel == "pendentif") tr("Bélière") to bailLabel(r) else if (r.jewel == "boucle") tr("Attache") to earringLabel(r) else tr("Corps") to "${catalog.label(catalog.shanks, r.str("shankStyle", "fendu"))} · ${catalog.label(catalog.profiles, r.str("profile", "confort")).lowercase()}",
            tr("Métal") to catalog.metal(r.str("metal", "jaune")).label, (r.sizeInfo?.let { it.first to it.third.replaceFirstChar { c -> c.uppercase() } } ?: (tr("Bijou") to if (r.jewel == "boucle") tr("Boucles d’oreilles") else tr("Pendentif"))),
            tr("Date") to SimpleDateFormat(tr("d MMMM yyyy"), I18n.locale).format(Date()),
        )
        info.forEachIndexed { i, (a, b) -> val x = 36f + (i % 3) * 260f; val y = 88f + (i / 3) * 16f; gold.textSize = 8.5f; gold.letterSpacing = 0.05f; c.drawText(a.uppercase(), x, y, gold); c.drawText(b, x + 74f, y, ink) }
        val top = 130f; val w = 250f; val gap = 20f
        views.take(3).forEachIndexed { i, v ->
            val bmp = BitmapFactory.decodeByteArray(v.png, 0, v.png.size); val x = 36f + i * (w + gap); val h = w * v.h / v.w; val k = w / v.w
            c.drawBitmap(bmp, null, RectF(x, top, x + w, top + h), null)
            v.dims.forEach { d ->
                val ax = x + d.ax * k; val ay = top + d.ay * k; val bx = x + d.bx * k; val by = top + d.by * k
                c.drawLine(ax, ay, bx, by, dim)
                if (d.vertical) { c.drawLine(ax - 4, ay, ax + 4, ay, dim); c.drawLine(bx - 4, by, bx + 4, by, dim); c.save(); c.rotate(-90f, ax + 11, (ay + by) / 2); c.drawText(d.text, ax + 11, (ay + by) / 2, dimText); c.restore() }
                else { c.drawLine(ax, ay - 4, ax, ay + 4, dim); c.drawLine(bx, by - 4, bx, by + 4, dim); c.drawText(d.text, (ax + bx) / 2, ay - 5, dimText) }
            }
            gold.textSize = 8.5f; c.drawText(v.name, x + 6, top + 14, gold)
        }
        ink.textSize = 8.5f; ink.color = Color.rgb(93, 97, 105)
        c.drawText(tr("Cotes en millimètres, mesurées sur le modèle 3D. Document de travail interne — à vérifier sur pièce avant fabrication."), 36f, 572f, ink)
        doc.finishPage(page)
        bomPage(doc, p, catalog, stones, neck, ear, hoop, rowInfo, brace)
        val f = file(ctx, safeName(p, "pdf")); f.outputStream().use { doc.writeTo(it) }; doc.close()
        return f
    }

    /** Page 2 des plans : nomenclature de la bague (corps, métal, pierres une à une, motifs, plateau). */
    private fun bomPage(doc: PdfDocument, p: Project, catalog: Catalog, stones: Map<Double, Int>, neck: NeckInfo? = null, ear: fr.gemsofrod.cad.ui.EarInfo? = null, hoop: fr.gemsofrod.cad.ui.HoopInfo? = null, rowInfo: List<fr.gemsofrod.cad.ui.HoopRow> = emptyList(), brace: fr.gemsofrod.cad.ui.BraceInfo? = null) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(842, 595, 2).create()); val c = page.canvas; val r = p.ring
        val ink = Paint().apply { color = Color.rgb(27, 29, 33); isAntiAlias = true; textSize = 10.5f }
        val gold = Paint(ink).apply { color = Color.rgb(143, 106, 36); textSize = 9f; letterSpacing = 0.15f }
        val line = Paint().apply { color = Color.rgb(222, 214, 196); strokeWidth = 0.7f }
        c.drawColor(Color.WHITE)
        c.drawText(tr("GEMS OF ROD · STUDIO CAO · NOMENCLATURE"), 36f, 40f, gold)
        ink.textSize = 18f; ink.typeface = Typeface.SERIF; c.drawText(p.name + if (p.client.isNotBlank()) " — ${p.client}" else "", 36f, 64f, ink)
        ink.textSize = 10.5f; ink.typeface = Typeface.DEFAULT
        val rows = mutableListOf<Triple<String, String, String>>()   // élément, description, quantité
        val size = r.num("size", 54.0)
        if (r.jewel == "oreille") {                      // oreille : un bijou par trou, avec sa tige et son fermoir (calculés par le moteur)
            rows += Triple(tr("Métal"), catalog.metal(r.str("metal", "jaune")).label, "")
            ear?.lines?.let { rows += it }
        } else if (r.jewel == "collier") {                      // collier : nomenclature de montage calculée par le moteur
            rows += Triple(tr("Métal des apprêts"), catalog.neck.metal(r.str("metal", "acier-dore")).label, "")
            neck?.lines?.let { rows += it }
        } else {
        rows += Triple(tr("Métal"), catalog.metal(r.str("metal", "jaune")).label + if (catalog.otherMetals(r)) tr(" (corps) · autres métaux indiqués ci-dessous") else "", "")
        fun own(m: String?) = m?.takeIf { it.isNotBlank() && it != r.str("metal", "jaune") }?.let { " · ${catalog.metal(it).label}" } ?: ""
        if (r.dropCfg != null) {                         // pendante : attache, puis chaque étage (par paire)
            rows += Triple(tr("Attache"), earringLabel(r), "2"); var n = 1
            r.dropTiers().forEachIndexed { i, t -> rows += Triple(tr("Étage {0}", i + 1), dropTierText(t, catalog), "${2 * n}"); if (n == 1 && t.optString("type") in listOf("barrette", "lustre") && i < r.dropTiers().lastIndex) n = t.optInt("n", 3).coerceIn(1, 9) }
        }
        else if (r.climbCfg != null) {                   // contour d'oreille : chaque pièce de bas en haut
            val c = r.climbCfg!!; rows += Triple(tr("Attache"), earringLabel(r), "2")
            c.optJSONObject("front")?.takeIf { c.optString("kind") == "jacket" }?.let { f -> rows += Triple(tr("Puce de devant"), (if (f.optString("type") == "perle") tr("Perle") else "${catalog.gem(f.optString("gem", "diamant")).name} ${catalog.cut(f.optString("cut", "rond")).label.lowercase()}") + " ${fmtFr(f.optDouble("d", 4.0))} mm", "2") }
            (0 until c.optInt("n", 5)).forEach { i -> rows += Triple(tr("Pièce {0}", i + 1), climbItemText(r, i, climbSize(c, i), catalog), "2") }
        }
        else if (r.jewel == "boucle") rows += Triple(tr("Attache"), earringLabel(r), "2")
        else if (r.jewel == "pendentif") rows += Triple(tr("Bélière"), tr("{0} · ouverture {1} mm · épaisseur {2} mm", bailLabel(r), fmtFr(r.numAt("bail.size", 4.4)), fmtFr(r.numAt("bail.thick", 1.2))), "1")
        else if (r.hoopCfg != null) {                    // créole : fermoir, cotes, rangs de pierres, breloque (par paire)
            val h = r.hoopCfg!!
            rows += Triple(tr("Créole"), tr("{0} · largeur {1} mm · épaisseur {2} mm", hoopTypeLabel(h.optString("type", "huggie")), fmtFr(h.optDouble("width", 2.2)), fmtFr(h.optDouble("thick", 1.7))), "2")
            r.hoopRows().forEachIndexed { i, o -> val d = o.optDouble("d", 1.5); val d2 = o.optDouble("d2", d); rows += Triple(tr("Rang {0}", i + 1), "${catalog.gem(o.optString("gem", "diamant")).name}, ${catalog.cut(o.optString("cut", "rond")).label.lowercase()} ${if (d == d2) fmtFr(d) else fmtFr(minOf(d, d2)) + " → " + fmtFr(maxOf(d, d2))} mm", hoop?.rows?.getOrNull(i)?.let { "${2 * it.n}" } ?: "") }
            (r.at("charm") as? org.json.JSONObject)?.takeIf { it.optBoolean("on") }?.let { c -> rows += Triple(tr("Breloque"), if (c.optString("type") == "motif") catalog.motif(c.optString("motif", "etoile")).label else "${catalog.gem(c.optString("gem", "diamant")).name} ${fmtFr(c.optDouble("d", 4.0))} mm", "2") }
        }
        else rows += Triple(if (r.jewel == "bague") tr("Corps") else tr("Anneau"), tr("{0}, profil {1} · largeur {2} → {3} mm · épaisseur {4} → {5} mm", catalog.label(catalog.shanks, r.str("shankStyle", "fendu")), catalog.label(catalog.profiles, r.str("profile", "confort")).lowercase(), fmtFr(r.num("topW", 1.7)), fmtFr(r.num("bottomW", 2.2)), fmtFr(r.num("topT", 1.5)), fmtFr(r.num("bottomT", 1.8))), if (r.jewel == "creole") "2" else "1")
        if (r.canRows) r.stoneRows().forEachIndexed { i, o -> rows += Triple(tr("Rang {0}", i + 1), stoneRowText(o, catalog), rowInfo.getOrNull(i)?.let { "${it.n}" } ?: "") }
        r.sizeInfo?.let { rows += Triple(it.first, it.second, "") }
        if (r.jewel == "jonc") rows += Triple(tr("Modèle de bracelet"), braceletLabel(r), "1")
        rows += fr.gemsofrod.cad.ui.braceLines(r, catalog, brace)
        if (r.mode == "bague") rows += Triple(tr("Pierre centrale"), tr("{0}, {1} {2} mm · {3}{4}", catalog.gem(r.str("gem", "diamant")).name, catalog.cut(r.str("cut", "rond")).label.lowercase(), fmtFr(r.num("center", 6.5)), catalog.label(catalog.settings, r.str("setting", "griffes")).lowercase(), own(r.at("head.metal") as? String)), if (r.jewel == "boucle") "2" else "1")
        if (r.mode == "chevaliere") rows += Triple(tr("Plateau"), catalog.summary(r).substringAfter(", "), "1")
        r.sides.forEachIndexed { i, s ->
            rows += Triple(s.optString("label").ifBlank { tr("Chaton {0}", i + 2) }, tr("{0}, {1} {2} mm · {3}{4}", catalog.gem(s.optString("gem").ifBlank { r.str("gem", "diamant") }).name, catalog.cut(s.optString("cut", "rond")).label.lowercase(), fmtFr(s.optDouble("d", 3.5)), catalog.label(catalog.settings, s.optString("setting", "griffes")).lowercase(), own(s.optString("metal"))), "1")
        }
        r.elements.forEach { e ->
            val mo = catalog.motif(e.optString("type")); val sz = if (e.has("size")) e.optDouble("size") else mo.size
            val stone = e.optString("type").startsWith("pierre-") || e.optString("type") == "rang-pierres"
            rows += Triple(e.optString("label").ifBlank { mo.label }, if (stone) tr("{0}, {1} {2} mm · {3}", catalog.gem(e.optString("gem", "diamant")).name, catalog.cut(e.optString("cut", "rond")).label.lowercase(), fmtFr(sz), mo.label.lowercase()) else tr("{0} · {1} mm · métal {2} mm{3}", mo.label, fmtFr(sz), fmtFr(if (e.has("thick")) e.optDouble("thick") else mo.thick), own(e.optString("metal"))),
                if (e.optString("type") == "rang-pierres") "${e.optInt("count", 5)}" else "1")
        }
        }
        if (stones.isNotEmpty() && r.jewel != "collier") rows += Triple(tr("Total des pierres"), stones.entries.sortedByDescending { it.key }.joinToString(" · ") { tr("{0} × Ø {1} mm", it.value, fmtFr(it.key)) }, "${stones.values.sum()}")
        gold.textSize = 8.5f; var y = 96f
        c.drawText(tr("ÉLÉMENT"), 36f, y, gold); c.drawText(tr("DESCRIPTION"), 200f, y, gold); c.drawText(tr("QTÉ"), 770f, y, gold); y += 8f
        for ((a, b, q) in rows) {
            if (y > 560f) break
            c.drawLine(36f, y, 806f, y, line); y += 15f
            ink.typeface = Typeface.DEFAULT_BOLD; c.drawText(a.take(28), 36f, y, ink); ink.typeface = Typeface.DEFAULT
            c.drawText(b.take(105), 200f, y, ink); c.drawText(q, 770f, y, ink); y += 4f
        }
        ink.textSize = 8.5f; ink.color = Color.rgb(93, 97, 105)
        c.drawText(tr("Dimensions en millimètres, issues du modèle 3D. Document de travail interne — à vérifier sur pièce avant fabrication."), 36f, 572f, ink)
        doc.finishPage(page)
    }

    /**
     * 3MF (format des imprimantes résine récentes) à partir de l'OBJ du moteur : une archive zip
     * contenant le maillage en XML, unité millimètre.
     */
    fun objTo3mf(obj: ByteArray, name: String): ByteArray {
        val v = StringBuilder(); val t = StringBuilder(); var nv = 0; var nt = 0
        obj.inputStream().bufferedReader().forEachLine { l ->
            if (l.startsWith("v ")) { val p = l.split(' '); v.append("<vertex x=\"${p[1]}\" y=\"${p[2]}\" z=\"${p[3]}\"/>"); nv++ }
            else if (l.startsWith("f ")) { val p = l.split(' '); t.append("<triangle v1=\"${p[1].toInt() - 1}\" v2=\"${p[2].toInt() - 1}\" v3=\"${p[3].toInt() - 1}\"/>"); nt++ }
        }
        val model = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<model unit=\"millimeter\" xml:lang=\"fr-FR\" xmlns=\"http://schemas.microsoft.com/3dmanufacturing/core/2015/02\">" +
            "<metadata name=\"Title\">${name.replace("&", "&amp;").replace("<", "&lt;")}</metadata><metadata name=\"Designer\">Gems of Rod · Studio CAO</metadata>" +
            "<resources><object id=\"1\" type=\"model\"><mesh><vertices>$v</vertices><triangles>$t</triangles></mesh></object></resources><build><item objectid=\"1\"/></build></model>"
        val types = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"model\" ContentType=\"application/vnd.ms-package.3dmanufacturing-3dmodel+xml\"/></Types>"
        val rels = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Target=\"/3D/3dmodel.model\" Id=\"rel0\" Type=\"http://schemas.microsoft.com/3dmanufacturing/2013/01/3dmodel\"/></Relationships>"
        val out = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(out).use { z ->
            for ((path, text) in listOf("[Content_Types].xml" to types, "_rels/.rels" to rels, "3D/3dmodel.model" to model)) {
                z.putNextEntry(java.util.zip.ZipEntry(path)); z.write(text.toByteArray(Charsets.UTF_8)); z.closeEntry()
            }
        }
        check(nv > 0 && nt > 0) { tr("maillage vide") }
        return out.toByteArray()
    }

    private fun fmtFr(v: Double, d: Int = 2) = String.format(I18n.locale, "%.${d}f", v)
}

/** Modèle de bélière lisible (PDF, récapitulatif). */
internal fun bailLabel(r: Ring): String = fr.gemsofrod.cad.ui.BAILS.firstOrNull { it.first == ((r.at("bail.type") as? String) ?: "anneau") }?.second ?: tr("Anneau")

/** Attache d'une boucle d'oreille lisible (PDF). */
internal fun earringLabel(r: Ring): String = if (r.climbCfg != null) climbKindLabel(r.climbCfg!!.optString("kind", "grimpeur")) + tr(" · la paire") else if (r.dropCfg != null) dropBackLabel((r.at("drop.back") as? String) ?: "puce") + tr(" · la paire") else when ((r.at("earring.type") as? String) ?: "puce") { "dormeuse" -> tr("Dormeuse (crochet)"); "pendante" -> tr("Pendante (tête + pierre suspendue)"); else -> tr("Puce (tige et poussette)") } + tr(" · la paire")

/** Modèle de bracelet lisible (PDF). */
internal fun braceletLabel(r: Ring): String = when ((r.at("bracelet.type") as? String) ?: "jonc") {
    "ouvert" -> tr("Jonc ouvert à têtes"); "manchette" -> tr("Manchette"); "tennis" -> tr("Rivière articulée"); "gourmette" -> tr("Chaîne à mailles"); else -> tr("Jonc fermé")
}
