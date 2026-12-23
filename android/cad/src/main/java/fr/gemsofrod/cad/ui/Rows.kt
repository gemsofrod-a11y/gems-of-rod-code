package fr.gemsofrod.cad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * Rangs de pierres le long du corps d'une bague ou d'un jonc (22/12/2026, demande de Sébastien, d'après « Gems by Curve » de
 * Drakon). Géométrie et contrôles : engine/src/rows.js (cfg.rows).
 */
internal fun Ring.stoneRows(): List<JSONObject> = json().optJSONArray("rows")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
internal fun Ring.withStoneRows(l: List<JSONObject>): Ring = with("rows", JSONArray(l))
/** Corps dont les brins se croisent, à facettes ou ouverts sous la pierre : le moteur n'y pose pas de rang réglable (NO_ROWS). */
private val NO_ROWS = setOf("torsade", "tresse", "infini", "criss-cross", "facette", "tension", "chevaliere")
internal val Ring.canRows: Boolean get() = str("shankStyle", "fendu") !in NO_ROWS && (jewel == "bague" || jewel == "jonc" && (at("bracelet.type") as? String) !in setOf("tennis", "gourmette"))

internal fun stoneRow(from: Int, to: Int, d: Double, d2: Double = d, set: String = "grains", off: Double = 0.0, gem: String = "diamant"): JSONObject = JSONObject().put("side", "deux").put("from", from).put("to", to)
    .put("d", d).put("d2", d2).put("graded", d != d2).put("grade", "haut").put("cut", "rond").put("gem", gem).put("set", set).put("gap", 0.12).put("off", off)

private fun band(vararg rows: JSONObject) = Ring.free().with("shankStyle", "droit").withStoneRows(rows.toList())
/** Alliances et bagues à rangs, proposées parmi les modèles : tout reste modifiable ensuite. */
internal val ROW_MODELS: List<Triple<String, String, Ring>> get() = listOf(
    Triple("alliance", tr("Alliance tour complet"), band(stoneRow(0, 180, 2.4, set = "griffes"))),
    Triple("trois-rangs", tr("Trois rangs"), band(stoneRow(0, 85, 1.4, off = -1.7), stoneRow(0, 85, 1.4, gem = "saphir"), stoneRow(0, 85, 1.4, off = 1.7))),
    Triple("chevron", tr("Chevron pavé"), band(stoneRow(0, 75, 1.5)).with("shankStyle", "chevron")),
    Triple("ouverte", tr("Ouverte, deux pierres"), Ring.free().with("shankStyle", "ouvert").with("open.gap", 2.0).withSides(listOf(endStone(0, 4.6, "poire", "emeraude"), endStone(1, 4.6, "rond", "diamant")))),
    Triple("croisee", tr("Ouverte, bouts croisés"), band(stoneRow(0, 80, 1.4)).with("shankStyle", "ouvert").with("open.gap", -7.0).with("open.cross", 4.5).with("open.ends", "arrondi").with("metal", "rose")),
    Triple("spirale", tr("Spirale"), band(stoneRow(0, 150, 1.4)).with("shankStyle", "spirale").with("metal", "rose")),
)

/** Chaton posé au ras d'un bout de la bague ouverte (`end` 0 ou 1) : il se règle ensuite comme tout chaton ajouté. */
internal fun endStone(end: Int, d: Double, cut: String, gem: String): JSONObject = JSONObject().put("end", end).put("th", if (end == 0) 0.2 else -0.2).put("d", d).put("cut", cut).put("gem", gem).put("setting", "griffes").put("label", tr("Bout {0}", end + 1))

/** Bague ouverte (22/12/2026) : deux bouts face à face ou qui se croisent ; engine/src/ring.js, cfg.open. */
@Composable
internal fun OpenRingPanel(m: EditorModel) {
    val r = m.ring; val gap = r.numAt("open.gap", 3.0)
    ValueSlider(tr("Ouverture"), gap, -14.0..16.0, "mm", 1, if (gap < 0.5) tr("les deux bouts se croisent, côte à côte") else tr("espace entre les deux bouts ; en dessous de 0, ils se croisent"), step = 0.5) { m.edit(r.with("open.gap", it)) }
    ValueSlider(tr("Décalage des bouts"), r.numAt("open.cross", 0.0), -9.0..9.0, "mm", 1, tr("un bout vers la main, l’autre vers l’ongle"), step = 0.5) { m.edit(r.with("open.cross", it)) }
    Label(tr("Forme des bouts")); Chips(listOf("bille" to tr("Billes"), "arrondi" to tr("Arrondis"), "pointe" to tr("Effilés")), (r.at("open.ends") as? String) ?: "bille") { m.edit(r.with("open.ends", it)) }
    if (((r.at("open.ends") as? String) ?: "bille") == "bille") ValueSlider(tr("Ø des billes"), r.numAt("open.endD", 3.4), 2.0..8.0, "mm", 1, step = 0.1) { m.edit(r.with("open.endD", it)) }
    for (e in 0..1) Toggle(tr("Pierre au bout {0}", e + 1), r.sides.any { it.optInt("end", -1) == e }, if (e == 0) tr("Un vrai chaton, à régler ensuite en le touchant (pierre, taille, serti)") else null) { on ->
        m.edit(r.withSides(r.sides.filter { it.optInt("end", -1) != e } + if (on) listOf(endStone(e, 4.5, "rond", if (e == 0) "saphir" else "diamant")) else emptyList()))
    }
}

/** Description d'un rang pour le plan PDF : pierre, taille, Ø. */
internal fun stoneRowText(o: JSONObject, cat: Catalog): String {
    val d = o.optDouble("d", 1.5); val d2 = o.optDouble("d2", d)
    val gems = listOfNotNull(o.optString("gem", "diamant"), o.optString("gem2").ifEmpty { null }).joinToString(" / ") { cat.gem(it).name }
    return "$gems, ${cat.cut(o.optString("cut", "rond")).label.lowercase()} ${if (d == d2) fmt(d) else fmt(minOf(d, d2)) + " → " + fmt(maxOf(d, d2))} mm"
}

@Composable
internal fun StoneRowsPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit, only: Int? = null) {
    val r = m.ring; val rows = r.stoneRows(); val ctx = LocalContext.current
    if (only == null) Label(tr("Rangs de pierres sur le corps"))
    if (!r.canRows) { Text(tr("Ce corps ne porte pas de rang réglable (brins croisés, facettes ou anneau ouvert) : choisissez un autre corps, ou le pavé automatique."), color = C.text2, fontSize = 12.sp); return }
    rows.forEachIndexed { i, o ->
        if (only != null && only != i) return@forEachIndexed
        val info = state.rows.getOrNull(i)
        fun put(vararg kv: Pair<String, Any?>) = m.edit(r.withStoneRows(rows.mapIndexed { k, x -> if (k != i) x else JSONObject(x.toString()).also { n -> kv.forEach { (a, b) -> if (b == null) n.remove(a) else n.put(a, b) } } }))
        val d = o.optDouble("d", 1.5); val d2 = o.optDouble("d2", d); val graded = kotlin.math.abs(d - d2) > 0.001 || o.optBoolean("graded"); val side = o.optString("side", "deux")
        Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(12.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(12.dp)).padding(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Rang {0}", i + 1) + (info?.let { " · " + tr("{0} pierres", it.n) } ?: ""), color = C.gold2, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(top = 7.dp))
                Chip(tr("Retirer"), false) { m.edit(r.withStoneRows(rows.filterIndexed { k, _ -> k != i })) }
            }
            // écart réel affiché en direct, en rouge s'il devient trop faible pour le serti
            info?.gap?.let { g -> Text(tr("Écart entre pierres : {0} mm", fmt(g)) + if (g < 0.08) " · " + tr("trop serré, 0,08 mm au moins") else "", color = if (g < 0.08) C.err else C.text2, fontSize = 12.sp) }
            if (info != null && info.n == 0) Text(tr("Aucune pierre ne tient ici : allongez le rang ou réduisez les pierres."), color = C.err, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {   // plages courantes d'une alliance
                listOf(tr("Demi-tour") to 90, tr("Trois quarts") to 135, tr("Tour complet") to 180).forEach { (l, a) -> Chip(l, side == "deux" && o.optDouble("from", 25.0) == 0.0 && o.optDouble("to", 90.0) == a.toDouble()) { put("side" to "deux", "from" to 0, "to" to a) } }
            }
            Label(tr("Côté")); Chips(listOf("deux" to tr("Les deux côtés"), "gauche" to tr("Gauche"), "droite" to tr("Droite")), side) { put("side" to it) }
            ValueSlider(tr("Début"), o.optDouble("from", 25.0), 0.0..175.0, "°", 0, tr("0° = sommet, 90° = côté, 180° = sous le doigt"), step = 1.0) { put("from" to it) }
            ValueSlider(tr("Fin"), o.optDouble("to", 90.0), 5.0..180.0, "°", 0, step = 1.0) { put("to" to it) }
            ValueSlider(tr("Décalage dans la largeur"), o.optDouble("off", 0.0), -8.0..8.0, "mm", 1, tr("pour poser plusieurs rangs côte à côte"), step = 0.1) { put("off" to it) }
            PickRow(tr("Pierre"), cat.gem(o.optString("gem", "diamant")).name, Thumbs.get(ctx, "gems", o.optString("gem", "diamant"))) { onPicker("rows:gem:$i:gem") }
            PickRow(tr("Taille"), cat.cut(o.optString("cut", "rond")).label, Thumbs.get(ctx, "cuts", o.optString("cut", "rond"))) { onPicker("rows:cut:$i:cut") }
            Toggle(tr("Alterner deux pierres"), o.optString("gem2").isNotEmpty()) { put("gem2" to if (it) "saphir" else null) }
            if (o.optString("gem2").isNotEmpty()) PickRow(tr("Deuxième pierre"), cat.gem(o.optString("gem2")).name, Thumbs.get(ctx, "gems", o.optString("gem2"))) { onPicker("rows:gem:$i:gem2") }
            Label(tr("Serti")); Chips(HOOP_SETS, o.optString("set", "grains")) { put("set" to it) }
            Toggle(tr("Pierres en dégradé"), graded, tr("Tailles qui changent le long du rang")) { if (it) put("graded" to true, "d" to d, "d2" to maxOf(0.8, Math.round(d * 6) / 10.0)) else put("graded" to null, "d2" to d) }
            if (graded) {
                Chips(listOf("haut" to tr("Plus grosses vers le haut"), "milieu" to tr("Plus grosses au milieu"), "bas" to tr("Plus grosses vers le bas")), o.optString("grade", "haut")) { put("grade" to it) }
                ValueSlider(tr("Ø des plus grosses"), d, 0.8..8.0, "mm", 2, step = 0.05) { put("d" to it) }
                ValueSlider(tr("Ø des plus petites"), d2, 0.8..8.0, "mm", 2, step = 0.05) { put("d2" to it, "graded" to true) }
            } else ValueSlider(tr("Ø des pierres"), d, 0.8..8.0, "mm", 2, step = 0.05) { put("d" to it, "d2" to it) }
            val count = o.optInt("count", 0)
            Toggle(tr("Nombre automatique"), count == 0, tr("Autant de pierres que le rang en contient")) { put("count" to if (it) 0 else (info?.n ?: 5).coerceAtLeast(1)) }
            if (count > 0) ValueSlider(tr("Nombre de pierres"), count.toDouble(), 1.0..maxOf(info?.max ?: count, count, 2).toDouble(), "", 0, info?.let { tr("{0} au plus avec ces tailles", it.max) }, step = 1.0) { put("count" to it.toInt()) }
            else ValueSlider(tr("Écart voulu"), o.optDouble("gap", 0.12), 0.08..3.0, "mm", 2, step = 0.01) { put("gap" to it) }
            if (cat.cut(o.optString("cut", "rond")).ratio != 1.0) Toggle(tr("Pierres en travers"), o.optBoolean("turn"), tr("Quart de tour : la longueur dans la largeur de la bande")) { put("turn" to it) }
        }
    }
    if (only == null && rows.size < 4) Row(Modifier.padding(vertical = 6.dp)) { Chip(tr("+ Ajouter un rang de pierres"), false) {
        val last = rows.lastOrNull(); val w = last?.let { maxOf(it.optDouble("d", 1.5), it.optDouble("d2", 1.5)) + 0.3 } ?: 0.0
        // le rang suivant se pose à côté du précédent, une fois devant, une fois derrière
        val o = last?.let { JSONObject(it.toString()).put("off", listOf(0.0, w, -w, 2 * w)[rows.size]) } ?: stoneRow(if (r.mode == "bague") 5 else 0, 90, 1.5)
        m.edit(r.withStoneRows(rows + o).with("pave", false)) } }
    if (only == null) Text(tr("Le corps s’élargit de lui-même sous les pierres ; le rang s’arrête au chaton et aux éléments posés."), color = C.text2, fontSize = 11.5.sp)
}
