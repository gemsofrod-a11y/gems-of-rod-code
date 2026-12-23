package fr.gemsofrod.cad.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.EngineState
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.Thumbs
import fr.gemsofrod.cad.tr
import org.json.JSONArray
import org.json.JSONObject

/**
 * Contours d'oreille (22/12/2026, demande de Sébastien : « contour d'oreille : grimpeur, ear jacket ») : des chatons posés un à un
 * le long d'une courbe. Géométrie : engine/src/climb.js (cfg.climb). La manchette est une créole sans tige, la chaîne
 * traversante une pendante : elles se choisissent ici parmi les modèles.
 */
data class ClimbInfo(val n: Int, val gap: Double?, val length: Double, val width: Double, val len: Double?, val sizes: List<Double>) {
    companion object {
        fun parse(o: JSONObject?): ClimbInfo? = o?.let { c -> ClimbInfo(c.optInt("n"), if (c.isNull("gap") || !c.has("gap")) null else c.optDouble("gap"), c.optDouble("length", 0.0), c.optDouble("width", 0.0),
            if (c.isNull("len") || !c.has("len")) null else c.optDouble("len"), c.optJSONArray("sizes")?.let { a -> (0 until a.length()).map { a.optDouble(it, 0.0) } } ?: emptyList()) }
    }
}

internal val Ring.climbCfg: JSONObject? get() = json().optJSONObject("climb")
/** Boucle construite d'un seul tenant par le moteur (pendante à étages ou contour d'oreille) : ni corps ni chaton de bague. */
internal val Ring.hangs: Boolean get() = dropCfg != null || climbCfg != null
internal fun Ring.climbSet(vararg kv: Pair<String, Any?>): Ring = with("climb", (climbCfg ?: JSONObject()).also { c -> kv.forEach { (k, v) -> if (v == null) c.remove(k) else c.put(k, v) } })
internal fun Ring.climbItem(i: Int): JSONObject? = climbCfg?.optJSONObject("items")?.optJSONObject(i.toString())
/** Pièce posée à la main au rang `i` (null : comme les autres). */
internal fun Ring.withClimbItem(i: Int, o: JSONObject?): Ring = climbSet("items" to (climbCfg?.optJSONObject("items") ?: JSONObject()).also { if (o == null) it.remove(i.toString()) else it.put(i.toString(), o) })
/** Réglages lus par le choix de pierre, de taille ou de motif : « all », « front » ou un numéro. */
internal fun Ring.climbTarget(t: String): JSONObject? = when (t) { "all" -> climbCfg; "front" -> climbCfg?.optJSONObject("front"); else -> t.toIntOrNull()?.let { climbItem(it) } }
internal fun Ring.withClimbTarget(t: String, o: JSONObject): Ring = when (t) { "all" -> with("climb", o); "front" -> climbSet("front" to o); else -> t.toIntOrNull()?.let { withClimbItem(it, o) } ?: this }

private val CLIMB_KINDS get() = listOf("grimpeur" to tr("Grimpeur"), "jacket" to tr("Ear jacket"))
private val CLIMB_GRADES get() = listOf("bas" to tr("Plus grosses en bas"), "milieu" to tr("Plus grosses au milieu"), "haut" to tr("Plus grosses en haut"))
private val CLIMB_ITEMS get() = listOf("pierre" to tr("Pierre sertie"), "perle" to tr("Perle"), "bille" to tr("Bille"), "motif" to tr("Motif"))
private val CLIMB_SETS = listOf("griffes", "griffes-v", "clos", "clos-ras", "demi-clos")
internal fun climbKindLabel(id: String) = CLIMB_KINDS.firstOrNull { it.first == id }?.second ?: id

private fun climb(metal: String, vararg kv: Pair<String, Any>) = Ring.free().with("jewel", "boucle").with("noHead", true).with("metal", metal)
    .with("climb", JSONObject().put("kind", "grimpeur").put("n", 7).put("d", 3.8).put("d2", 1.6).put("grade", "bas").put("gap", 0.15).put("cut", "rond").put("gem", "diamant").put("setting", "griffes").put("side", "droite").also { c -> kv.forEach { (k, v) -> c.put(k, v) } })

/** Modèles de départ : tout reste modifiable ensuite. */
val CLIMB_MODELS: List<Triple<String, String, Ring>> get() = listOf(
    Triple("grimpeur", tr("Grimpeur dégradé"), climb("jaune")),
    Triple("feuillage", tr("Grimpeur marquise"), climb("rose", "n" to 6, "d" to 3.0, "d2" to 1.8, "cut" to "marquise", "gem" to "emeraude", "gem2" to "diamant")),
    Triple("compose", tr("Grimpeur composé"), climb("jaune", "n" to 5, "d" to 4.0, "d2" to 2.0, "items" to JSONObject()
        .put("1", JSONObject().put("type", "motif").put("motif", "feuille").put("d", 6.0)).put("3", JSONObject().put("type", "perle").put("gem", "perle-akoya").put("d", 3.5)).put("4", JSONObject().put("type", "bille").put("d", 2.2)))),
    Triple("jacket", tr("Ear jacket"), climb("gris", "kind" to "jacket", "d" to 3.2, "d2" to 1.8, "grade" to "milieu", "len" to 9.0, "lobe" to 5.0, "front" to JSONObject().put("d", 5.0).put("cut", "rond").put("gem", "diamant").put("setting", "griffes").put("halo", 1))),
    Triple("jacket-poires", tr("Jacket en poires"), climb("jaune", "kind" to "jacket", "n" to 5, "d" to 4.0, "d2" to 2.6, "grade" to "milieu", "cut" to "poire", "gem" to "saphir", "bend" to 140.0, "len" to 9.0, "lobe" to 5.0, "front" to JSONObject().put("d", 4.0).put("cut", "rond").put("gem", "diamant").put("setting", "griffes"))),
    Triple("manchette", tr("Manchette sans trou"), HOOP_CUFF),
    Triple("traversante", tr("Chaîne traversante"), DROP_THREADER),
)

/** Étape 1 : modèle, type, courbe, tailles. */
@Composable
internal fun ClimbPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val c = r.climbCfg ?: return; val ctx = LocalContext.current; val jacket = c.optString("kind") == "jacket"; val info = state.climb
    Label(tr("Partir d’un modèle"))
    Chips(CLIMB_MODELS.map { it.first to it.second }, null) { id -> m.pick("", ""); m.edit(CLIMB_MODELS.first { it.first == id }.third) }
    Label(tr("Type")); Chips(CLIMB_KINDS, c.optString("kind", "grimpeur")) { v -> if (v != c.optString("kind")) m.edit(r.climbSet("kind" to v, "bend" to null, "lean" to null, "grade" to if (v == "jacket") "milieu" else "bas")) }
    Text(if (jacket) tr("Le jacket s’enfile derrière le lobe sur la tige de la puce : ses pierres dépassent dessous. La puce se porte aussi seule.") else tr("Les pierres montent le long de l’oreille ; un fil caché derrière tient le haut en place."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    if (!jacket) {
        Label(tr("Oreille")); Chips(listOf("droite" to tr("Droite"), "gauche" to tr("Gauche")), c.optString("side", "droite")) { m.edit(r.climbSet("side" to it)) }
        Text(tr("Une paire se fait en miroir : exportez la boucle droite, puis la gauche."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
    }
    info?.let { Text(tr("Hauteur {0} mm · largeur {1} mm", fmt(it.length, 1), fmt(it.width, 1)) + (it.gap?.let { g -> " · " + tr("écart entre pierres {0} mm", fmt(g)) } ?: ""), color = C.gold2, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
    ValueSlider(tr("Nombre de pierres"), c.optInt("n", 5).toDouble(), 1.0..15.0, "", 0, step = 1.0) { m.edit(r.climbSet("n" to it.toInt())) }
    val d = c.optDouble("d", 3.0); val d2 = c.optDouble("d2", d)
    ValueSlider(tr("Largeur des plus grosses"), d, 1.2..12.0, "mm", 2, step = 0.1) { m.edit(r.climbSet("d" to it, "d2" to minOf(d2, it))) }
    ValueSlider(tr("Largeur des plus petites"), d2, 1.2..12.0, "mm", 2, step = 0.1) { m.edit(r.climbSet("d2" to it, "d" to maxOf(d, it))) }
    if (d != d2) Chips(CLIMB_GRADES, c.optString("grade", "bas")) { m.edit(r.climbSet("grade" to it)) }
    ValueSlider(tr("Écart entre les pierres"), c.optDouble("gap", 0.15), 0.0..6.0, "mm", 2, step = 0.05) { m.edit(r.climbSet("gap" to it)) }
    ValueSlider(tr("Courbure"), c.optDouble("bend", if (jacket) 110.0 else 45.0), -200.0..200.0, "°", 0, tr("0° = droit, négatif = dans l’autre sens"), step = 5.0) { m.edit(r.climbSet("bend" to it)) }
    if (jacket) {
        ValueSlider(tr("Descente sous la puce"), c.optDouble("len", 9.0), 3.0..40.0, "mm", 1, info?.len?.takeIf { it > c.optDouble("len", 9.0) + 0.05 }?.let { tr("portée à {0} mm pour ne pas toucher la puce", fmt(it, 1)) }, step = 0.5) { m.edit(r.climbSet("len" to it)) }
        ValueSlider(tr("Épaisseur du lobe"), c.optDouble("lobe", 5.0), 3.0..9.0, "mm", 1, tr("place laissée entre la puce et le jacket"), step = 0.5) { m.edit(r.climbSet("lobe" to it)) }
    } else {
        ValueSlider(tr("Inclinaison"), c.optDouble("lean", 12.0), -60.0..60.0, "°", 0, step = 1.0) { m.edit(r.climbSet("lean" to it)) }
        ValueSlider(tr("Tige derrière la pierre n°"), c.optInt("post", 0) + 1.0, 1.0..maxOf(2, c.optInt("n", 5)).toDouble(), "", 0, tr("1 = la plus basse"), step = 1.0) { m.edit(r.climbSet("post" to it.toInt() - 1)) }
        Toggle(tr("Fil de maintien"), c.optBoolean("hook", true), tr("Passe derrière l’oreille et redescend : le contour ne bascule pas")) { m.edit(r.climbSet("hook" to it)) }
    }
    Label(tr("Pierres")); GemCutSet(cat, c, ctx, { k -> onPicker("climb:$k:all:$k") }) { m.edit(r.climbSet("setting" to it)) }
    Toggle(tr("Alterner deux pierres"), c.optString("gem2").isNotEmpty()) { m.edit(r.climbSet("gem2" to if (it) "saphir" else null)) }
    if (c.optString("gem2").isNotEmpty()) PickRow(tr("Deuxième pierre"), cat.gem(c.optString("gem2")).name, Thumbs.get(ctx, "gems", c.optString("gem2"))) { onPicker("climb:gem:all:gem2") }
    if (cat.cut(c.optString("cut", "rond")).ratio != 1.0) Toggle(tr("Pierres en travers"), c.optBoolean("turn"), tr("Quart de tour : la longueur en travers de la courbe")) { m.edit(r.climbSet("turn" to it)) }
    Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, r.str("metal", "jaune")) { m.edit(r.with("metal", it)) }
}

@Composable
private fun GemCutSet(cat: Catalog, o: JSONObject, ctx: android.content.Context, pick: (String) -> Unit, set: (String) -> Unit) {
    PickRow(tr("Pierre"), cat.gem(o.optString("gem", "diamant")).name, Thumbs.get(ctx, "gems", o.optString("gem", "diamant"))) { pick("gem") }
    PickRow(tr("Taille"), cat.cut(o.optString("cut", "rond")).label, Thumbs.get(ctx, "cuts", o.optString("cut", "rond"))) { pick("cut") }
    Label(tr("Serti")); Chips(CLIMB_SETS.map { it to cat.label(cat.settings, it) }, o.optString("setting", "griffes"), set)
}

/** Étape 2 : chaque pierre à part, et la puce de devant d'un jacket. `only` : la pièce touchée sur le bijou (−1 : la puce). */
@Composable
internal fun ClimbItemsPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit, only: Int? = null) {
    val r = m.ring; val c = r.climbCfg ?: return; val ctx = LocalContext.current; val n = c.optInt("n", 5); val jacket = c.optString("kind") == "jacket"
    var kept by remember { mutableStateOf(if (jacket) -1 else 0) }; val i = (only ?: kept).coerceIn(if (jacket) -1 else 0, n - 1)
    if (only == null) {
        Text(tr("Choisissez une pièce ici, ou touchez-la sur le bijou."), color = C.text2, fontSize = 12.sp)
        Chips((if (jacket) listOf("-1" to tr("Puce de devant")) else emptyList()) + (0 until n).map { "$it" to "${it + 1}" }, "$i") { kept = it.toInt() }
    }
    if (i < 0) {
        val f = c.optJSONObject("front") ?: JSONObject(); fun put(k: String, v: Any) = m.edit(r.climbSet("front" to JSONObject(f.toString()).put(k, v)))
        val type = f.optString("type", "pierre")
        Label(tr("Puce de devant")); Chips(listOf("pierre" to tr("Pierre sertie"), "perle" to tr("Perle")), type) { v -> m.edit(r.climbSet("front" to JSONObject(f.toString()).put("type", v).put("gem", if (v == "perle") "perle-akoya" else "diamant"))) }
        if (type == "perle") Pearls(cat, f) { put("gem", it) } else {
            GemCutSet(cat, f, ctx, { k -> onPicker("climb:$k:front:$k") }) { put("setting", it) }
            Label(tr("Halo")); Chips(listOf("0" to tr("Aucun"), "1" to tr("1 halo"), "2" to tr("2 halos")), f.optInt("halo", 0).toString()) { put("halo", it.toInt()) }
        }
        ValueSlider(tr("Largeur"), f.optDouble("d", 4.0), 2.0..16.0, "mm", 2, step = 0.1) { put("d", it) }
        return
    }
    val own = r.climbItem(i); val size = state.climb?.sizes?.getOrNull(i) ?: c.optDouble("d", 3.0)
    val gem = c.optString("gem2").takeIf { it.isNotEmpty() && i % 2 == 1 } ?: c.optString("gem", "diamant")
    fun base() = JSONObject().put("type", "pierre").put("d", size).put("cut", c.optString("cut", "rond")).put("gem", gem).put("setting", c.optString("setting", "griffes"))
    val o = own ?: base(); val type = o.optString("type", "pierre"); fun put(k: String, v: Any) = m.edit(r.withClimbItem(i, JSONObject(o.toString()).put(k, v)))
    Label(tr("Pièce {0}", i + 1))
    Chips(CLIMB_ITEMS, type) { v -> if (v != type) m.edit(r.withClimbItem(i, when (v) { "perle" -> JSONObject().put("type", v).put("gem", "perle-akoya").put("d", maxOf(size, 2.5)); "bille" -> JSONObject().put("type", v).put("d", size); "motif" -> JSONObject().put("type", v).put("motif", "feuille").put("d", 6.0); else -> base() })) }
    when (type) {
        "perle" -> Pearls(cat, o) { put("gem", it) }
        "motif" -> PickRow(tr("Motif"), cat.motif(o.optString("motif", "feuille")).label, Thumbs.get(ctx, "motifs", o.optString("motif", "feuille"))) { onPicker("climb:motif:$i:motif") }
        "pierre" -> {
            GemCutSet(cat, o, ctx, { k -> if (own == null) m.edit(r.withClimbItem(i, base())); onPicker("climb:$k:$i:$k") }) { put("setting", it) }
            Label(tr("Halo")); Chips(listOf("0" to tr("Aucun"), "1" to tr("1 halo"), "2" to tr("2 halos")), o.optInt("halo", 0).toString()) { put("halo", it.toInt()) }
        }
    }
    ValueSlider(if (type == "motif") tr("Taille du motif") else tr("Largeur"), o.optDouble("d", size), if (type == "motif") 2.5..25.0 else 1.2..16.0, "mm", 2, step = 0.1) { put("d", it) }
    if (own != null) Row(Modifier.padding(top = 8.dp)) { Chip(tr("Remettre comme les autres"), false) { m.edit(r.withClimbItem(i, null)) } }
}
@Composable
private fun Pearls(cat: Catalog, o: JSONObject, set: (String) -> Unit) = Chips(cat.gems.filter { it.look == "pearl" || it.id.startsWith("perle") }.map { it.id to it.name }, o.optString("gem", "perle-akoya"), set)

@Composable
internal fun ClimbNote() = Text(tr("Touchez une pièce avec l’outil Choisir : type, pierre, taille et serti s’y règlent ; la courbe se règle à l’étape 1."), color = C.text2, fontSize = 12.sp)

/** Contour lisible (récapitulatif, PDF). */
internal fun climbItemText(r: Ring, i: Int, size: Double?, cat: Catalog): String {
    val c = r.climbCfg ?: return ""; val o = r.climbItem(i); val d = o?.optDouble("d") ?: size ?: c.optDouble("d", 3.0)
    return when (val t = o?.optString("type", "pierre") ?: "pierre") {
        "perle", "bille" -> "${dropTypeLabel(t)} ${fmt(d, 1)} mm"
        "motif" -> "${cat.motif(o!!.optString("motif", "feuille")).label} ${fmt(d, 1)} mm"
        else -> "${cat.gem(o?.optString("gem") ?: c.optString("gem2").takeIf { it.isNotEmpty() && i % 2 == 1 } ?: c.optString("gem", "diamant")).name} ${cat.cut(o?.optString("cut") ?: c.optString("cut", "rond")).label.lowercase()} ${fmt(d, 1)} mm"
    }
}
/** Largeur de la pierre `i`, même dégradé que le moteur (climb.js, sizeAt). */
internal fun climbSize(c: JSONObject, i: Int): Double {
    val n = c.optInt("n", 5); val d = c.optDouble("d", 3.0); val d2 = c.optDouble("d2", d); val t = if (n > 1) i / (n - 1.0) else 0.0
    return d2 + (d - d2) * when (c.optString("grade", "bas")) { "haut" -> t; "milieu" -> Math.sin(Math.PI * (if (n > 1) t else 0.5)); else -> 1 - t }
}
internal fun climbSummary(r: Ring, cat: Catalog): String { val c = r.climbCfg!!
    return listOf(climbKindLabel(c.optString("kind", "grimpeur")), tr("{0} pièces", c.optInt("n", 5)), "${cat.gem(c.optString("gem", "diamant")).name} ${cat.cut(c.optString("cut", "rond")).label.lowercase()}").joinToString(" · ") }
