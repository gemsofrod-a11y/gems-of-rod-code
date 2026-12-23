package fr.gemsofrod.cad

import fr.gemsofrod.cad.ui.climbCfg
import fr.gemsofrod.cad.ui.climbSummary
import fr.gemsofrod.cad.ui.dropCfg
import fr.gemsofrod.cad.ui.dropSummary
import fr.gemsofrod.cad.ui.hoopCfg
import fr.gemsofrod.cad.ui.canRows
import fr.gemsofrod.cad.ui.hoopRows
import fr.gemsofrod.cad.ui.stoneRowText
import fr.gemsofrod.cad.ui.stoneRows
import fr.gemsofrod.cad.ui.hoopTypeLabel
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject

/** Catalogue du moteur (assets/engine/catalog.json, généré par engine/scripts/catalog.mjs). */
data class Cut(val id: String, val label: String, val family: String, val ratio: Double, val style: String,
               val pointed: Boolean = false, val griffes: List<Int> = listOf(3, 4, 5, 6, 8), val couronne: List<Int> = listOf(6, 8, 10)) {
    /** Nombres de griffes possibles pour ce serti (formes à pointes : seulement ceux qui restent symétriques). */
    fun prongChoices(setting: String) = if (setting == "couronne") couronne else griffes
}
data class Gem(val id: String, val name: String, val group: String, val ri: Double, val sg: Double, val disp: Double, val mohs: Double, val look: String, val cut: String)
data class Item(val id: String, val label: String)
data class Metal(val id: String, val label: String, val density: Double)
/** Motif décoratif (moteur : engine/src/motifs.js) avec sa taille et son épaisseur par défaut (mm). */
/** Motif à graver (moteur : engine/src/engrave.js). */
data class Engraving(val id: String, val label: String, val family: String)
/** Colliers montés (05/12/2026) : perles de pierre, montages, chaînes, cadres du cabochon, métaux d'apprêts. */
data class Bead(val id: String, val label: String, val color: Int)
data class NeckCatalog(val beads: List<Bead> = emptyList(), val shapes: List<Item> = emptyList(), val rows: List<Item> = emptyList(), val chains: List<Item> = emptyList(),
                       val frames: List<Item> = emptyList(), val metals: List<Metal> = emptyList(), val charmExclude: List<String> = emptyList()) {
    fun bead(id: String) = beads.firstOrNull { it.id == id } ?: beads.firstOrNull() ?: Bead(id, id, 0xffffff)
    fun metal(id: String) = metals.firstOrNull { it.id == id } ?: metals.firstOrNull() ?: Metal(id, id, 8.0)
}
data class Motif(val id: String, val label: String, val size: Double, val thick: Double, val petals: Int, val stoneD: Double, val family: String = tr("Motifs"))

class Catalog(
    val cuts: List<Cut>, val gems: List<Gem>, val groups: List<String>, val shanks: List<Item>, val profiles: List<Item>,
    val settings: List<Item>, val accents: List<Item>, val accentCuts: List<Item>, val metals: List<Metal>,
    val motifs: List<Motif> = emptyList(), val plateaux: List<Item> = emptyList(), val fonts: List<Item> = emptyList(),
    val bodies: List<Item> = emptyList(), val engravings: List<Engraving> = emptyList(), val neck: NeckCatalog = NeckCatalog(),
    val ear: fr.gemsofrod.cad.ui.EarCatalog = fr.gemsofrod.cad.ui.EarCatalog(),
) {
    fun engraving(id: String) = engravings.firstOrNull { it.id == id } ?: engravings.firstOrNull() ?: Engraving(id, id, "")
    fun motif(id: String) = motifs.firstOrNull { it.id == id } ?: motifs.firstOrNull() ?: Motif(id, id, 4.0, 0.7, 0, 0.0)

    /** Résumé de la pièce en une ligne (rendu, rapport, fiche PDF), selon le mode du projet. */
    fun summary(r: Ring): String = when (if (r.jewel == "collier" || r.jewel == "oreille") r.jewel else r.mode) {
        "chevaliere" -> {
            val s = r.at("signet") as? JSONObject ?: JSONObject()
            val shape = label(plateaux, s.optString("shape", "ovale")).lowercase()
            val face = when (s.optString("face", "gravure")) {
                "pierre" -> tr("pierre {0}", gem(s.optString("gem", "onyx")).name.lowercase())
                "gravure" -> if (s.optString("text").isNotBlank()) tr("gravure « {0} » {1}", s.optString("text"), if (s.optString("textMode") == "relief") tr("en relief") else tr("en creux")) else tr("plateau lisse")
                else -> tr("plateau lisse")
            }
            val n = r.elements.count { it.optString("type") in listOf("gravure", "texte") }
            val body = s.optString("body", "pose").let { if (it == "pose") "" else " ${label(bodies, it).lowercase()}" }
            tr("Chevalière{0}, plateau {1} {2} × {3} mm · {4}", body, shape, fmtMm(s.optDouble("w", 11.0)), fmtMm(if (s.optString("shape") in listOf("rond", "carre")) s.optDouble("w", 11.0) else s.optDouble("l", 13.0)), face) + if (n > 0) tr(" · {0} gravure{1}", n, if (n > 1) "s" else "") else ""
        }
        "collier" -> necklaceSummary(r)
        "oreille" -> earSummary(r)
        "libre" -> if (r.climbCfg != null) climbSummary(r, this) else if (r.dropCfg != null) dropSummary(r, this) else if (r.hoopCfg != null) (listOf(tr("Créole Ø {0} mm (la paire : deux pièces) · ", fmtMm(r.num("innerD", 12.0))) + hoopTypeLabel(r.hoopCfg!!.optString("type", "huggie")).lowercase()) +
            r.hoopRows().map { "${gem(it.optString("gem", "diamant")).name} ${fmtMm(it.optDouble("d", 1.5))} mm" } + r.sides.map { "${gem(it.optString("gem", "diamant")).name} ${fmtMm(it.optDouble("d", 3.5))} mm" } +
            (if (r.at("charm.on") == true) listOf(tr("Breloque")) else emptyList())).joinToString(" · ") else (when (r.jewel) { "jonc" -> tr("Jonc Ø {0} mm · ", fmtMm(r.num("innerD", 60.0))); "creole" -> tr("Créole Ø {0} mm (la paire : deux pièces) · ", fmtMm(r.num("innerD", 16.0))); else -> tr("Création libre · ") }) + r.elements.groupBy { it.optString("type") }.entries.joinToString(", ") { (t, l) -> tr("{0} × {1}", l.size, motif(t).label.lowercase()) }.ifEmpty { if (r.canRows && r.stoneRows().isNotEmpty()) r.stoneRows().joinToString(" · ") { stoneRowText(it, this) } else tr("anneau seul") }
        else -> (if (r.jewel == "pendentif") tr("Pendentif · ") else "") + tr("{0}, {1} {2} mm · {3}", gem(r.str("gem", "diamant")).name, cut(r.str("cut", "rond")).label.lowercase(), fmtMm(r.num("center", 6.5)), label(settings, r.str("setting", "griffes")).lowercase())
    }
    /** Oreille composée : côté, nombre de trous, bijoux posés. */
    fun earSummary(r: Ring): String {
        val e = r.at("ear") as? JSONObject ?: JSONObject(); val h = e.optJSONArray("holes") ?: org.json.JSONArray()
        if (e.optBoolean("free")) {                     // boucle libre : attache et éléments
            val j = h.optJSONObject(0) ?: JSONObject(); val n = j.optJSONArray("els") ?: org.json.JSONArray()
            val kinds = (0 until n.length()).map { n.getJSONObject(it).optString("kind", "pierre") }.groupingBy { it }.eachCount()
            return (listOf(if (e.optBoolean("pair", true)) tr("Boucle libre (la paire)") else tr("Boucle libre"), label(ear.freeBacks, j.optString("back", "papillon"))) + kinds.map { (k, c) -> tr("{0} × {1}", c, label(ear.freeKinds, k).lowercase()) }).joinToString(" · ")
        }
        val types = (0 until h.length()).map { h.getJSONObject(it).optString("type", "puce") }.groupingBy { it }.eachCount()
        return tr("Oreille {0} · {1} trou(s)", if (e.optString("side") == "gauche") tr("gauche") else tr("droite"), h.length()) +
            if (types.isEmpty()) "" else " · " + types.entries.joinToString(", ") { (t, n) -> tr("{0} × {1}", n, label(ear.types, t).lowercase()) }
    }
    /** Collier : longueur du 1er rang, nombre de rangs, perles principales, festons, pièce centrale. */
    private fun riverStones(row: JSONObject): List<JSONObject> = row.optJSONArray("stones")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
    fun necklaceSummary(r: Ring): String {
        val n = r.at("necklace") as? JSONObject ?: JSONObject()
        val rows = n.optJSONArray("rows"); val first = rows?.optJSONObject(0)
        val parts = mutableListOf(tr("Collier {0} mm", first?.optInt("length", 420) ?: 420) + if ((rows?.length() ?: 1) > 1) tr(" · {0} rangs", rows!!.length()) else "")
        if (n.optString("mode") == "libre") parts[0] = tr("Collier libre {0} mm", first?.optInt("length", 450) ?: 450)
        if (first?.optString("type") == "riviere") parts += tr("rivière ") + riverStones(first).map { gem(it.optString("gem", "diamant")).name.lowercase() }.distinct().joinToString(", ")
        else if (first?.optString("type") != "chaine") first?.optJSONArray("pattern")?.let { a -> (0 until a.length()).map { neck.bead(a.getJSONObject(it).optString("gem", "perle")).label.lowercase() }.distinct().takeIf { it.isNotEmpty() }?.let { parts += tr("perles ") + it.joinToString(", ") } }
        n.optJSONObject("swags")?.optInt("count", 0)?.takeIf { it > 0 }?.let { parts += tr("{0} festons", it) }
        n.optJSONObject("dangles")?.optInt("count", 0)?.takeIf { it > 0 }?.let { parts += tr("{0} pampilles", it) }
        val f = n.optJSONObject("focal") ?: JSONObject()
        if (f.optString("type", "cabochon") == "cabochon") parts += "${gem(f.optString("gem", "labradorite")).name.lowercase()} ${label(neck.frames, f.optString("frame", "dentelle")).lowercase()}"
        if (f.optString("type") == "breloque") parts += tr("breloque {0}", motif(f.optString("motif", "libellule")).label.lowercase())
        n.optJSONArray("items")?.length()?.takeIf { it > 0 }?.let { parts += if (it == 1) tr("1 élément") else tr("{0} éléments", it) }
        return parts.joinToString(" · ")
    }
    private fun fmtMm(v: Double) = String.format(I18n.locale, "%.1f", v).removeSuffix(",0").removeSuffix(".0")

    fun gem(id: String) = gems.firstOrNull { it.id == id } ?: gems.first()
    fun cut(id: String) = cuts.firstOrNull { it.id == id } ?: cuts.first()
    fun label(list: List<Item>, id: String) = list.firstOrNull { it.id == id }?.label ?: id
    fun metal(id: String) = metals.firstOrNull { it.id == id } ?: metals.first()
    /** Vrai si une partie (chaton, élément) a un autre métal que la bague. */
    fun otherMetals(r: Ring): Boolean { val b = r.str("metal", "jaune")
        return ((r.at("head.metal") as? String) ?: b) != b || (r.sides + r.elements).any { it.optString("metal").let { m -> m.isNotBlank() && m != b } } }

    companion object {
        private fun ints(a: org.json.JSONArray?) = a?.let { (0 until it.length()).map { i -> it.getInt(i) } }?.takeIf { it.isNotEmpty() }
        fun parse(text: String): Catalog {
            val o = JSONObject(text)
            fun items(k: String) = o.getJSONArray(k).let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Item(j.getString("id"), tr(j.getString("label"))) } } }
            val cuts = o.getJSONArray("cuts").let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Cut(j.getString("id"), tr(j.getString("label")), tr(j.getString("family")), j.getDouble("ratio"), j.getString("style"), j.optBoolean("pointed"),
                ints(j.optJSONObject("prongs")?.optJSONArray("griffes")) ?: listOf(3, 4, 5, 6, 8), ints(j.optJSONObject("prongs")?.optJSONArray("couronne")) ?: listOf(6, 8, 10)) } } }
            val gems = o.getJSONArray("gems").let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j ->
                Gem(j.getString("id"), tr(j.getString("name")), tr(j.getString("group")), j.getDouble("ri"), j.getDouble("sg"), j.getDouble("disp"), j.getDouble("mohs"), j.getString("look"), j.getString("cut")) } } }
            val groups = o.getJSONArray("groups").let { a -> (0 until a.length()).map { tr(a.getString(it)) } }
            val metals = o.getJSONArray("metals").let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Metal(j.getString("id"), tr(j.getString("label")), j.getDouble("density")) } } }
            val motifs = o.optJSONArray("motifs")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j ->
                Motif(j.getString("id"), tr(j.getString("label")), j.optDouble("size", 4.0), j.optDouble("thick", 0.7), j.optInt("petals", 0), j.optDouble("stoneD", 0.0), j.optString("family", tr("Motifs"))) } } } ?: emptyList()
            fun opt(k: String) = if (o.has(k)) items(k) else emptyList()
            val engr = o.optJSONArray("engravings")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Engraving(j.getString("id"), tr(j.getString("label")), tr(j.optString("family"))) } } } ?: emptyList()
            val neck = o.optJSONObject("necklace")?.let { k ->
                fun its(key: String) = k.optJSONArray(key)?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Item(j.getString("id"), tr(j.getString("label"))) } } } ?: emptyList()
                NeckCatalog(
                    beads = k.optJSONArray("beads")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Bead(j.getString("id"), tr(j.getString("label")), j.optInt("color", 0xffffff)) } } } ?: emptyList(),
                    shapes = its("shapes"), rows = its("rows"), chains = its("chains"), frames = its("frames"),
                    metals = k.optJSONArray("metals")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Metal(j.getString("id"), tr(j.getString("label")), j.getDouble("density")) } } } ?: emptyList(),
                    charmExclude = k.optJSONArray("charmExclude")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList())
            } ?: NeckCatalog()
            return Catalog(cuts, gems, groups, items("shanks"), items("profiles"), items("settings"), items("accents"), items("accentCuts"), metals, motifs, opt("plateaux"), opt("fonts"), opt("bodies"), engr, neck, fr.gemsofrod.cad.ui.EarCatalog.parse(o.optJSONObject("ear")))
        }
        fun load(ctx: Context) = parse(ctx.assets.open("engine/catalog.json").bufferedReader().readText())
    }
}

/** Vignettes pré-rendues par le moteur (assets/thumbs/<dossier>/<id>.jpg), gardées en mémoire. */
object Thumbs {
    private val cache = HashMap<String, Bitmap?>()
    fun get(ctx: Context, folder: String, id: String): Bitmap? = cache.getOrPut("$folder/$id") {
        runCatching { ctx.assets.open("thumbs/$folder/$id.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull()
    }
}

/** Carats d'un brillant rond (approximation de bijoutier : 0,0037 × Ø³ pour un diamant), corrigés de la densité. */
fun carats(diameterMm: Double, density: Double = 3.52): Double = 0.0037 * diameterMm * diameterMm * diameterMm * density / 3.52
