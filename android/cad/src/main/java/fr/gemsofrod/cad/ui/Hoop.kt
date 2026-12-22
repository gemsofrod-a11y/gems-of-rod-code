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
 * Créoles (22/12/2026, demande de Sébastien) : vraies boucles portables (charnière, fil, tige) et rangs de pierres posés
 * le long de la courbe, d'après « Gems by Curve » de Drakon. Géométrie : engine/src/hoop.js (cfg.hoop).
 */
data class HoopRow(val n: Int, val max: Int, val gap: Double?)
data class HoopInfo(val type: String, val rows: List<HoopRow>, val width: Double, val height: Double, val thick: Double, val band: Double) {
    companion object {
        fun rows(a: JSONArray?): List<HoopRow> = a?.let { (0 until a.length()).map { a.getJSONObject(it).let { r -> HoopRow(r.optInt("n"), r.optInt("max"), if (r.isNull("gap") || !r.has("gap")) null else r.optDouble("gap")) } } } ?: emptyList()
        fun parse(o: JSONObject?): HoopInfo? = o?.let { h -> HoopInfo(h.optString("type"),
            rows(h.optJSONArray("rows")),
            h.optDouble("width", 0.0), h.optDouble("height", 0.0), h.optDouble("thick", 0.0), h.optDouble("band", 0.0)) }
    }
}

internal val Ring.hoopCfg: JSONObject? get() = json().optJSONObject("hoop")
internal fun Ring.hoopRows(): List<JSONObject> = hoopCfg?.optJSONArray("rows")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
internal fun Ring.hoopSet(key: String, v: Any?): Ring = with("hoop", (hoopCfg ?: JSONObject()).also { if (v == null) it.remove(key) else it.put(key, v) })
internal fun Ring.withHoopRows(l: List<JSONObject>): Ring = hoopSet("rows", JSONArray(l))
internal fun Ring.charmSet(key: String, v: Any?): Ring = with("charm", (json().optJSONObject("charm") ?: JSONObject()).also { if (v == null) it.remove(key) else it.put(key, v) })

internal val HOOP_TYPES get() = listOf("huggie" to tr("Charnière à clip"), "infinie" to tr("Fil continu"), "dormeuse" to tr("Dormeuse"), "tige" to tr("Tige et poussette"), "manchette" to tr("Manchette sans trou"))
internal val HOOP_SHAPES get() = listOf("rond" to tr("Ronde"), "ovale" to tr("Ovale"), "goutte" to tr("Goutte"), "carre" to tr("Carrée"), "trombone" to tr("Trombone"))
internal val HOOP_SETS get() = listOf("grains" to tr("Grains partagés"), "griffes" to tr("Griffes partagées"), "rail" to tr("Rail"), "clos" to tr("Serti clos"))
internal fun hoopTypeLabel(id: String) = HOOP_TYPES.firstOrNull { it.first == id }?.second ?: id
private val RATIO = mapOf("ovale" to 1.35, "goutte" to 1.35, "carre" to 1.05, "trombone" to 1.8)

/** Rang de pierres : de `from` à `to` (degrés, 0 = haut, 90 = devant), `d` au plus gros, `d2` au plus petit. */
private fun hoopRow(from: Int, to: Int, d: Double, d2: Double = d, set: String = "grains", face: String = "dehors") = JSONObject().put("face", face).put("from", from).put("to", to)
    .put("d", d).put("d2", d2).put("graded", d != d2).put("cut", "rond").put("gem", "diamant").put("set", set).put("gap", 0.12)
private fun hoopModel(innerD: Double, type: String, shape: String, width: Double, thick: Double, vararg rows: JSONObject) = Ring.free().with("jewel", "creole").with("innerD", innerD).with("profile", "confort").with("shankStyle", "droit")
    .with("hoop", JSONObject().put("type", type).put("shape", shape).put("width", width).put("thick", thick).put("rows", JSONArray(rows.toList())))

/** Manchette d'oreille : bande ouverte qui serre le cartilage, trois rangs de pierres côte à côte. */
internal val HOOP_CUFF get() = hoopModel(11.0, "manchette", "ovale", 4.6, 1.5, *listOf(-1.6, 0.0, 1.6).map { hoopRow(35, 325, 1.3).put("off", it) }.toTypedArray()).with("hoop.ratio", 1.15).with("hoop.open", 3.5)

/** Modèles de départ : tout reste modifiable ensuite. */
val HOOP_MODELS: List<Triple<String, String, Ring>> get() = listOf(
    Triple("pavee", tr("Huggie pavée"), hoopModel(11.0, "huggie", "rond", 2.6, 1.8, hoopRow(25, 200, 1.6))),
    Triple("devant", tr("Pierre devant"), hoopModel(13.0, "huggie", "ovale", 2.2, 1.7, hoopRow(112, 200, 1.4)).withSides(listOf(
        JSONObject().put("th", 1.25).put("d", 5.0).put("cut", "ovale").put("gem", "saphir").put("setting", "griffes").put("label", tr("Pierre de devant"))))),
    Triple("dormeuse", tr("Dormeuse dégradée"), hoopModel(14.0, "dormeuse", "ovale", 2.4, 1.6, hoopRow(40, 200, 2.2, 1.4, "griffes"))),
    Triple("breloque", tr("Avec breloque"), hoopModel(12.0, "huggie", "rond", 2.2, 1.7, hoopRow(25, 150, 1.3)).with("charm",
        JSONObject().put("on", true).put("type", "pierre").put("gem", "emeraude").put("cut", "poire").put("d", 5.0).put("setting", "clos"))),
    Triple("goutte", tr("Goutte dégradée"), hoopModel(20.0, "tige", "goutte", 1.6, 1.6, hoopRow(30, 230, 3.2, 1.2, "griffes")).with("hoop.taper", 0.7)),
    Triple("dedans", tr("Dedans et dehors"), hoopModel(26.0, "infinie", "rond", 2.2, 1.7, hoopRow(20, 185, 1.8, set = "rail"), hoopRow(195, 335, 1.8, set = "rail", face = "dedans"))),
    Triple("lisse", tr("Lisse"), hoopModel(16.0, "huggie", "rond", 3.0, 2.0).with("profile", "rond")),
)

/** Étape 1 : modèle, fermoir, forme et cotes de la créole. */
@Composable
internal fun HoopPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val h = r.hoopCfg
    Label(tr("Partir d’un modèle"))
    Chips(HOOP_MODELS.map { it.first to it.second }, null) { id -> HOOP_MODELS.first { it.first == id }.third.let { m.pick("", ""); m.edit(it.with("metal", r.str("metal", "jaune"))) } }
    if (h == null) {                                     // projet d'avant le 22/12/2026 : simple anneau fermé
        Text(tr("Ce projet est un anneau fermé, sans tige ni fermoir. Choisissez un modèle ci-dessus, ou ajoutez-lui un fermoir."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
        Row { Chip(tr("Ajouter une charnière à clip"), false) { m.edit(r.with("pave", false).with("hoop", JSONObject().put("type", "huggie").put("shape", "rond").put("width", r.num("bottomW", 2.2)).put("thick", r.num("bottomT", 1.8)).put("rows", JSONArray()))) } }
        CorpsPanel(m, cat, onPicker, state = state); return
    }
    val type = h.optString("type", "huggie"); val shape = h.optString("shape", "rond"); val d = r.num("innerD", 12.0)
    Label(tr("Fermoir"))
    Chips(HOOP_TYPES, type) { m.edit(r.hoopSet("type", it)) }
    Text(when (type) {
        "infinie" -> tr("Un fil fin sort devant, traverse le lobe et se cache dans le bout arrière : aucun fermoir visible.")
        "dormeuse" -> tr("L’anse s’articule devant, passe dans le lobe et se clipse derrière.")
        "tige" -> tr("Tige droite Ø 0,9 mm avec son cran ; la poussette est un apprêt du commerce. La créole reste ouverte derrière.")
        "manchette" -> tr("Aucun trou : la bande ouverte se glisse sur le bord de l’oreille et le serre doucement.")
        else -> tr("Charnière à trois charnons en bas : le bras arrière s’ouvre, le fil traverse le lobe et se clipse dedans.")
    }, color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    Label(tr("Forme"))
    Chips(HOOP_SHAPES, shape) { m.edit(r.hoopSet("shape", it).hoopSet("ratio", RATIO[it])) }
    ValueSlider(tr("Diamètre intérieur"), d, 7.0..70.0, "mm", 1, state.hoop?.let { tr("hors tout {0} × {1} mm", fmt(it.width, 1), fmt(it.height, 1)) }, step = 0.5) { m.edit(r.with("innerD", it)) }
    if (shape != "rond") ValueSlider(tr("Allongement"), h.optDouble("ratio", RATIO[shape] ?: 1.0), 0.8..2.4, "×", step = 0.05) { m.edit(r.hoopSet("ratio", it)) }
    ValueSlider(tr("Largeur de la bande"), h.optDouble("width", 2.2), 1.2..14.0, "mm", 1, state.hoop?.takeIf { it.band > h.optDouble("width", 2.2) + 0.05 }?.let { tr("élargie à {0} mm sous les pierres", fmt(it.band, 1)) }, step = 0.1) { m.edit(r.hoopSet("width", it)) }
    ValueSlider(tr("Épaisseur"), h.optDouble("thick", 1.7), 1.0..6.0, "mm", 1, state.hoop?.takeIf { it.thick > h.optDouble("thick", 1.7) + 0.05 }?.let { tr("portée à {0} mm pour loger les pierres", fmt(it.thick, 1)) }, step = 0.1) { m.edit(r.hoopSet("thick", it)) }
    ValueSlider(tr("Finesse des bouts"), h.optDouble("taper", 1.0) * 100, 35.0..100.0, "%", 0, tr("100 % = même largeur partout"), step = 5.0) { m.edit(r.hoopSet("taper", it / 100)) }
    if (type == "manchette") ValueSlider(tr("Ouverture"), h.optDouble("open", 3.5), 2.0..(d * 0.8).coerceAtLeast(3.0), "mm", 1, tr("2 à 4 mm pour le bord de l’oreille"), step = 0.1) { m.edit(r.hoopSet("open", it)) }
    if (type == "huggie") ValueSlider(tr("Place de la charnière"), h.optDouble("hinge", 212.0), 190.0..250.0, "°", 0, tr("180° = tout en bas, 270° = derrière"), step = 1.0) { m.edit(r.hoopSet("hinge", it)) }
    Label(tr("Profil")); Chips(cat.profiles.map { it.id to it.label }, r.str("profile", "confort")) { m.edit(r.with("profile", it)) }
    Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, r.str("metal", "jaune")) { m.edit(r.with("metal", it)) }
    Text(tr("Vendues par paire : le rapport et le PDF comptent deux boucles."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
}

/** Étape 3 : rangs de pierres le long de la courbe. Nombre, écart et tailles réels, mesurés par le moteur. */
@Composable
internal fun HoopRowsPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val rows = r.hoopRows(); val ctx = LocalContext.current
    Label(tr("Pierres le long de la courbe"))
    rows.forEachIndexed { i, o ->
        val info = state.hoop?.rows?.getOrNull(i); val inside = o.optString("face") == "dedans"
        fun put(vararg kv: Pair<String, Any?>) = m.edit(r.withHoopRows(rows.mapIndexed { k, x -> if (k != i) x else JSONObject(x.toString()).also { n -> kv.forEach { (a, b) -> if (b == null) n.remove(a) else n.put(a, b) } } }))
        val d = o.optDouble("d", 1.5); val d2 = o.optDouble("d2", d); val grade = o.optString("grade", "milieu"); val graded = kotlin.math.abs(d - d2) > 0.001 || o.optBoolean("graded")
        Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(12.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(12.dp)).padding(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Rang {0}", i + 1) + (info?.let { " · " + tr("{0} pierres", it.n) } ?: ""), color = C.gold2, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(top = 7.dp))
                Chip(tr("Retirer"), false) { m.edit(r.withHoopRows(rows.filterIndexed { k, _ -> k != i })) }
            }
            // écart réel affiché en direct, en rouge s'il devient trop faible pour le serti
            info?.gap?.let { g -> Text(tr("Écart entre pierres : {0} mm", fmt(g)) + if (g < 0.08) " · " + tr("trop serré, 0,08 mm au moins") else "", color = if (g < 0.08) C.err else C.text2, fontSize = 12.sp) }
            if (info != null && info.n == 0) Text(tr("Aucune pierre ne tient ici : allongez le rang ou réduisez les pierres."), color = C.err, fontSize = 12.sp)
            Label(tr("Côté")); Chips(listOf("dehors" to tr("Dehors"), "dedans" to tr("Dedans")), if (inside) "dedans" else "dehors") { if (it == "dedans") put("face" to it, "from" to 200, "to" to 330) else put("face" to it, "from" to 25, "to" to 200) }
            ValueSlider(tr("Début"), o.optDouble("from", 25.0), 0.0..355.0, "°", 0, tr("0° = haut, 90° = devant, 180° = bas"), step = 1.0) { put("from" to it) }
            ValueSlider(tr("Fin"), o.optDouble("to", 200.0), 5.0..360.0, "°", 0, step = 1.0) { put("to" to it) }
            ValueSlider(tr("Décalage dans la largeur"), o.optDouble("off", 0.0), -6.0..6.0, "mm", 1, tr("pour poser plusieurs rangs côte à côte"), step = 0.1) { put("off" to it) }
            PickRow(tr("Pierre"), cat.gem(o.optString("gem", "diamant")).name, Thumbs.get(ctx, "gems", o.optString("gem", "diamant"))) { onPicker("hoop:gem:$i:gem") }
            PickRow(tr("Taille"), cat.cut(o.optString("cut", "rond")).label, Thumbs.get(ctx, "cuts", o.optString("cut", "rond"))) { onPicker("hoop:cut:$i:cut") }
            Toggle(tr("Alterner deux pierres"), o.optString("gem2").isNotEmpty()) { put("gem2" to if (it) "saphir" else null) }
            if (o.optString("gem2").isNotEmpty()) PickRow(tr("Deuxième pierre"), cat.gem(o.optString("gem2")).name, Thumbs.get(ctx, "gems", o.optString("gem2"))) { onPicker("hoop:gem:$i:gem2") }
            Label(tr("Serti")); Chips(HOOP_SETS, o.optString("set", "grains")) { put("set" to it) }
            Toggle(tr("Pierres en dégradé"), graded, tr("Tailles qui changent le long du rang")) { if (it) put("graded" to true, "d" to d, "d2" to maxOf(0.8, Math.round(d * 6) / 10.0)) else put("graded" to null, "d2" to d) }
            if (graded) {
                Chips(listOf("milieu" to tr("Plus grosses au milieu"), "bout" to tr("Plus grosses à la fin")), grade) { put("grade" to it) }
                ValueSlider(tr("Ø des plus grosses"), d, 0.8..8.0, "mm", 2, step = 0.05) { put("d" to it) }
                ValueSlider(tr("Ø des plus petites"), d2, 0.8..8.0, "mm", 2, step = 0.05) { put("d2" to it, "graded" to true) }
            } else ValueSlider(tr("Ø des pierres"), d, 0.8..8.0, "mm", 2, step = 0.05) { put("d" to it, "d2" to it) }
            val count = o.optInt("count", 0)
            Toggle(tr("Nombre automatique"), count == 0, tr("Autant de pierres que le rang en contient")) { put("count" to if (it) 0 else (info?.n ?: 5).coerceAtLeast(1)) }
            if (count > 0) ValueSlider(tr("Nombre de pierres"), count.toDouble(), 1.0..(info?.max ?: count).coerceAtLeast(2).toDouble(), "", 0, info?.let { tr("{0} au plus avec ces tailles", it.max) }, step = 1.0) { put("count" to it.toInt()) }
            else ValueSlider(tr("Écart voulu"), o.optDouble("gap", 0.12), 0.08..3.0, "mm", 2, step = 0.01) { put("gap" to it) }
            if (cat.cut(o.optString("cut", "rond")).ratio != 1.0) Toggle(tr("Pierres en travers"), o.optBoolean("turn"), tr("Quart de tour : la longueur dans la largeur de la bande")) { put("turn" to it) }
        }
    }
    if (rows.size < 4) Row(Modifier.padding(vertical = 6.dp)) { Chip(tr("+ Ajouter un rang de pierres"), false) {
        val inside = rows.any { it.optString("face") != "dedans" }
        m.edit(r.withHoopRows(rows + if (inside) hoopRow(200, 330, 1.5, face = "dedans") else hoopRow(25, 200, 1.5))) } }
}

/** Breloque enfilée sur la créole : pierre de toute taille, perle ou motif ; elle se couple à part et se balance. */
@Composable
internal fun HoopCharmPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val c = r.json().optJSONObject("charm") ?: JSONObject(); val ctx = LocalContext.current; val type = c.optString("type", "pierre")
    Label(tr("Breloque"))
    Toggle(tr("Breloque suspendue"), c.optBoolean("on"), tr("Enfilée sur la créole par son anneau : elle glisse et se balance")) { m.edit(r.charmSet("on", it)) }
    if (!c.optBoolean("on")) return
    Chips(listOf("pierre" to tr("Pierre sertie"), "perle" to tr("Perle"), "motif" to tr("Motif")), type) { v -> m.edit(r.charmSet("type", v).let { if (v == "motif" && c.optString("motif").isEmpty()) it.charmSet("motif", "etoile") else it }) }
    when (type) {
        "motif" -> PickRow(tr("Motif"), cat.motif(c.optString("motif", "etoile")).label, Thumbs.get(ctx, "motifs", c.optString("motif", "etoile"))) { onPicker("hoop:motif:charm:motif") }
        "perle" -> Chips(cat.gems.filter { it.look == "pearl" || it.id.startsWith("perle") }.map { it.id to it.name }, c.optString("gem")) { m.edit(r.charmSet("gem", it)) }
        else -> {
            PickRow(tr("Pierre"), cat.gem(c.optString("gem", "diamant")).name, Thumbs.get(ctx, "gems", c.optString("gem", "diamant"))) { onPicker("hoop:gem:charm:gem") }
            PickRow(tr("Taille"), cat.cut(c.optString("cut", "rond")).label, Thumbs.get(ctx, "cuts", c.optString("cut", "rond"))) { onPicker("hoop:cut:charm:cut") }
            Label(tr("Serti")); Chips(listOf("clos", "griffes", "demi-clos").map { it to cat.label(cat.settings, it) }, c.optString("setting", "clos")) { m.edit(r.charmSet("setting", it)) }
        }
    }
    ValueSlider(tr("Taille de la breloque"), c.optDouble("d", 4.0), 2.0..14.0, "mm", 1, step = 0.1) { m.edit(r.charmSet("d", it)) }
}
