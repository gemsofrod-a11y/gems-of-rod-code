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
 * Boucles pendantes (22/12/2026, demande de Sébastien : « pierre qui pend, chandelier à étages, articulée », « tout libre ») :
 * des étages accrochés l'un sous l'autre, chacun au choix. Géométrie : engine/src/drop.js (cfg.drop).
 */
data class DropTier(val n: Int, val gap: Double?, val w: Double, val h: Double)
data class DropInfo(val tiers: List<DropTier>, val length: Double, val width: Double) {
    companion object {
        fun parse(o: JSONObject?): DropInfo? = o?.let { d -> DropInfo(
            d.optJSONArray("tiers")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { t -> DropTier(t.optInt("n"), if (t.isNull("gap") || !t.has("gap")) null else t.optDouble("gap"), t.optDouble("w", 0.0), t.optDouble("h", 0.0)) } } } ?: emptyList(),
            d.optDouble("length", 0.0), d.optDouble("width", 0.0)) }
    }
}

internal val Ring.dropCfg: JSONObject? get() = json().optJSONObject("drop")
internal fun Ring.dropTiers(): List<JSONObject> = dropCfg?.optJSONArray("tiers")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
internal fun Ring.dropSet(key: String, v: Any?): Ring = with("drop", (dropCfg ?: JSONObject()).also { if (v == null) it.remove(key) else it.put(key, v) })
internal fun Ring.withDropTiers(l: List<JSONObject>): Ring = dropSet("tiers", JSONArray(l))

internal val DROP_BACKS get() = listOf("puce" to tr("Tige et poussette"), "crochet" to tr("Crochet"), "dormeuse" to tr("Dormeuse"), "traversante" to tr("Chaîne traversante"))
internal val DROP_TYPES get() = listOf("pierre" to tr("Pierre sertie"), "perle" to tr("Perle"), "bille" to tr("Bille"), "motif" to tr("Motif"), "cadre" to tr("Cadre ajouré"), "barrette" to tr("Barrette"), "lustre" to tr("Lustre"))
private val DROP_SHAPES get() = listOf("cercle" to tr("Cercle"), "ovale" to tr("Ovale"), "goutte" to tr("Goutte"), "losange" to tr("Losange"), "marquise" to tr("Marquise"))
private val DROP_LINKS get() = listOf("anneau" to tr("Anneau"), "chaine" to tr("Chaîne"), "tige" to tr("Tige articulée"))
private val DROP_PATTERNS get() = listOf("egal" to tr("Égales"), "v" to tr("En V"), "v-inverse" to tr("En V inversé"), "degrade" to tr("Dégradé"))
private val DROP_SETS = listOf("griffes", "griffes-v", "clos", "clos-ras", "demi-clos")
internal fun dropBackLabel(id: String) = DROP_BACKS.firstOrNull { it.first == id }?.second ?: id
internal fun dropTypeLabel(id: String) = DROP_TYPES.firstOrNull { it.first == id }?.second ?: id
private fun holds(type: String) = type == "barrette" || type == "lustre"

/** Un étage : pierre de `d` mm par défaut. */
private fun stone(d: Double, cut: String = "rond", gem: String = "diamant", setting: String = "griffes", halo: Int = 0) =
    JSONObject().put("type", "pierre").put("d", d).put("cut", cut).put("gem", gem).put("setting", setting).put("halo", halo)
private fun JSONObject.chained(link: String, len: Double) = put("link", link).put("len", len)
private fun JSONObject.lengths(pattern: String, step: Double) = put("pattern", pattern).put("step", step)
private fun dropModel(back: String, metal: String, vararg tiers: JSONObject) = Ring.free().with("jewel", "boucle").with("noHead", true).with("metal", metal)
    .with("drop", JSONObject().put("back", back).put("hook", 12.0).put("tiers", JSONArray(tiers.toList())))

/** Chaîne traversante : un petit U dans le lobe, la pierre devant, une chaîne et sa barrette derrière. */
internal val DROP_THREADER get() = dropModel("traversante", "jaune", stone(5.0, "poire")).dropSet("rear", 25.0).dropSet("stick", 18.0)

/** Modèles de départ : tout reste modifiable ensuite. */
val DROP_MODELS: List<Triple<String, String, Ring>> get() = listOf(
    Triple("goutte", tr("Pierre qui pend"), dropModel("puce", "gris", stone(3.5), stone(7.0, "poire", "saphir", halo = 1))),
    Triple("trois", tr("Trois pierres"), dropModel("crochet", "jaune", stone(4.0, gem = "rubis"), stone(5.0, "ovale", "rubis"), stone(7.0, "poire", "rubis"))),
    Triple("lustre", tr("Lustre"), dropModel("puce", "jaune", stone(5.0, "ovale", "emeraude", halo = 1),
        JSONObject().put("type", "lustre").put("n", 5).put("w", 18.0).put("node", 2.0).put("gem", "diamant"), stone(4.0, "poire", "emeraude", "clos").chained("chaine", 2.0).lengths("v", 3.0))),
    Triple("cadre", tr("Cadre ajouré"), dropModel("dormeuse", "rose", JSONObject().put("type", "cadre").put("shape", "goutte").put("d", 20.0).put("w", 0.7).put("inner", 5.0).put("cut", "poire").put("gem", "morganite").put("setting", "clos"))),
    Triple("perle", tr("Perle sur chaîne"), dropModel("puce", "jaune", stone(4.0), JSONObject().put("type", "perle").put("d", 9.0).put("gem", "perle-akoya").chained("chaine", 14.0))),
    Triple("barrette", tr("Trois chaînes"), dropModel("crochet", "gris", JSONObject().put("type", "barrette").put("n", 3).put("w", 10.0), stone(3.5, "marquise", "aigue-marine").chained("chaine", 6.0).lengths("v", 7.0))),
)

/** Ancienne pendante (tête + une pierre) reprise en étages articulés, avec la pierre déjà choisie. */
internal fun dropFrom(r: Ring): Ring = dropModel("puce", r.str("metal", "jaune"), stone(3.5, gem = (r.at("earring.topGem") as? String) ?: "diamant"),
    stone(r.num("center", 5.0), r.str("cut", "rond"), r.str("gem", "diamant"), r.str("setting", "griffes").takeIf { it in DROP_SETS } ?: "griffes", r.int("halo", 0)))

/** Étape 1 : modèle, attache à l'oreille, métal. */
@Composable
internal fun DropPanel(m: EditorModel, cat: Catalog, state: EngineState) {
    val r = m.ring; val back = (r.at("drop.back") as? String) ?: "puce"
    Label(tr("Partir d’un modèle"))
    Chips(DROP_MODELS.map { it.first to it.second }, null) { id -> m.pick("", ""); m.edit(DROP_MODELS.first { it.first == id }.third) }
    Label(tr("Attache"))
    Chips(DROP_BACKS, back) { m.edit(r.dropSet("back", it)) }
    Text(when (back) {
        "crochet" -> tr("Crochet en fil qui passe dans le lobe ; le premier étage pend dessous.")
        "dormeuse" -> tr("Anse fermée derrière par un levier ; le premier étage pend dessous.")
        "traversante" -> tr("On enfile la barrette dans le trou, la chaîne suit et pend derrière ; le premier étage pend devant.")
        else -> tr("Tige Ø 0,8 mm soudée derrière le premier étage, qui reste contre le lobe.")
    }, color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    if (back == "traversante") {
        ValueSlider(tr("Chaîne de derrière"), r.numAt("drop.rear", 25.0), 4.0..80.0, "mm", 0, step = 1.0) { m.edit(r.dropSet("rear", it)) }
        ValueSlider(tr("Barrette à enfiler"), r.numAt("drop.stick", 18.0), 8.0..30.0, "mm", 0, step = 1.0) { m.edit(r.dropSet("stick", it)) }
    } else if (back != "puce") {
        ValueSlider(tr("Hauteur du crochet"), r.numAt("drop.hook", 12.0), 7.0..25.0, "mm", 1, step = 0.5) { m.edit(r.dropSet("hook", it)) }
        ValueSlider(tr("Épaisseur du fil"), r.numAt("drop.wire", 0.9), 0.7..1.2, tr("mm Ø"), step = 0.05) { m.edit(r.dropSet("wire", it)) }
    }
    state.drop?.let { Text(tr("Longueur {0} mm · largeur {1} mm", fmt(it.length, 1), fmt(it.width, 1)), color = C.gold2, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
    Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, r.str("metal", "jaune")) { m.edit(r.with("metal", it)) }
    Text(tr("Vendues par paire : le rapport et le PDF comptent deux boucles."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
}

/** Étape 2 : les étages, de l'oreille vers le bas. `only` : l'étage touché sur le bijou. */
@Composable
internal fun DropTiersPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit, only: Int? = null) {
    val r = m.ring; val tiers = r.dropTiers()
    if (only == null) Text(tr("Du haut vers le bas. Chaque étage est articulé et balance sous le précédent."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
    tiers.forEachIndexed { i, t -> if (only == null || only == i) DropTierCard(m, cat, state, onPicker, tiers, i, t) }
    if (only == null && tiers.size < 8) {
        Label(tr("Ajouter un étage dessous"))
        Chips(DROP_TYPES, null) { type -> m.edit(r.withDropTiers(tiers + fresh(type))) }
    }
}
private fun fresh(type: String) = when (type) {
    "pierre" -> stone(5.0)
    "perle" -> JSONObject().put("type", type).put("d", 7.0).put("gem", "perle-akoya")
    "bille" -> JSONObject().put("type", type).put("d", 4.0)
    "motif" -> JSONObject().put("type", type).put("d", 8.0).put("motif", "etoile")
    "cadre" -> JSONObject().put("type", type).put("d", 16.0).put("shape", "goutte").put("w", 0.6).put("inner", 4.0).put("cut", "rond").put("gem", "diamant").put("setting", "clos")
    else -> JSONObject().put("type", type).put("n", 3).put("w", 14.0)
}

@Composable
private fun DropTierCard(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit, tiers: List<JSONObject>, i: Int, t: JSONObject) {
    val r = m.ring; val ctx = LocalContext.current; val type = t.optString("type", "pierre"); val info = state.drop?.tiers?.getOrNull(i)
    val hung = i > 0 || ((r.at("drop.back") as? String) ?: "puce") != "puce"
    fun put(vararg kv: Pair<String, Any?>) = m.edit(r.withDropTiers(tiers.mapIndexed { k, x -> if (k != i) x else JSONObject(x.toString()).also { n -> kv.forEach { (a, b) -> if (b == null) n.remove(a) else n.put(a, b) } } }))
    fun move(to: Int) { val l = tiers.toMutableList(); l.add(to, l.removeAt(i)); m.pick("", ""); m.edit(r.withDropTiers(l)) }
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(12.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text(tr("Étage {0}", i + 1) + " · " + dropTypeLabel(type) + (info?.takeIf { it.n > 1 }?.let { " × ${it.n}" } ?: ""), color = C.gold2, fontSize = 14.sp)
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (i > 0) Chip(tr("Monter"), false) { move(i - 1) }
            if (i < tiers.lastIndex) Chip(tr("Descendre"), false) { move(i + 1) }
            if (tiers.size > 1) Chip(tr("Retirer"), false) { m.pick("", ""); m.edit(r.withDropTiers(tiers.filterIndexed { k, _ -> k != i })) }
        }
        info?.gap?.let { g -> Text(tr("Écart entre pendants : {0} mm", fmt(g)), color = if (g < 0.1) C.err else C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
        Label(tr("Type")); Chips(DROP_TYPES, type) { v -> if (v != type) m.edit(r.withDropTiers(tiers.mapIndexed { k, x -> if (k != i) x else fresh(v).also { n -> listOf("link", "len", "pattern", "step").forEach { a -> if (x.has(a)) n.put(a, x.get(a)) } } })) }
        val d = t.optDouble("d", 5.0)
        @Composable fun gemAndCut() {
            PickRow(tr("Pierre"), cat.gem(t.optString("gem", "diamant")).name, Thumbs.get(ctx, "gems", t.optString("gem", "diamant"))) { onPicker("drop:gem:$i:gem") }
            PickRow(tr("Taille"), cat.cut(t.optString("cut", "rond")).label, Thumbs.get(ctx, "cuts", t.optString("cut", "rond"))) { onPicker("drop:cut:$i:cut") }
            Label(tr("Serti")); Chips(DROP_SETS.map { it to cat.label(cat.settings, it) }, t.optString("setting", "griffes")) { put("setting" to it) }
        }
        when (type) {
            "pierre" -> {
                gemAndCut(); ValueSlider(tr("Largeur de la pierre"), d, 1.5..25.0, "mm", 2, step = 0.1) { put("d" to it) }
                Label(tr("Halo")); Chips(listOf("0" to tr("Aucun"), "1" to tr("1 halo"), "2" to tr("2 halos")), t.optInt("halo", 0).toString()) { put("halo" to it.toInt()) }
                if (t.optInt("halo", 0) > 0) PickRow(tr("Pierres du halo"), cat.gem(t.optString("haloGem", "diamant")).name, Thumbs.get(ctx, "gems", t.optString("haloGem", "diamant"))) { onPicker("drop:gem:$i:haloGem") }
            }
            "perle" -> { Chips(cat.gems.filter { it.look == "pearl" || it.id.startsWith("perle") }.map { it.id to it.name }, t.optString("gem")) { put("gem" to it) }; ValueSlider(tr("Diamètre"), d, 3.0..20.0, "mm", 1, step = 0.1) { put("d" to it) } }
            "bille" -> ValueSlider(tr("Diamètre"), d, 1.5..20.0, "mm", 1, step = 0.1) { put("d" to it) }
            "motif" -> { PickRow(tr("Motif"), cat.motif(t.optString("motif", "etoile")).label, Thumbs.get(ctx, "motifs", t.optString("motif", "etoile"))) { onPicker("drop:motif:$i:motif") }; ValueSlider(tr("Taille du motif"), d, 3.0..30.0, "mm", 1, step = 0.5) { put("d" to it) } }
            "cadre" -> {
                Label(tr("Forme")); Chips(DROP_SHAPES, t.optString("shape", "cercle")) { put("shape" to it) }
                ValueSlider(tr("Hauteur du cadre"), d, 5.0..40.0, "mm", 1, info?.takeIf { it.h > d + 7 }?.let { tr("agrandi pour loger la pierre") }, step = 0.5) { put("d" to it) }
                ValueSlider(tr("Épaisseur du fil"), 2 * t.optDouble("w", 0.55), 0.9..3.0, tr("mm Ø"), step = 0.1) { put("w" to it / 2) }
                Toggle(tr("Pierre suspendue dedans"), t.optDouble("inner", 0.0) > 0, tr("Elle balance dans le cadre")) { put("inner" to if (it) 4.0 else 0.0) }
                if (t.optDouble("inner", 0.0) > 0) { gemAndCut(); ValueSlider(tr("Largeur de la pierre"), t.optDouble("inner", 4.0), 2.0..20.0, "mm", 2, step = 0.1) { put("inner" to it) } }
            }
            else -> {
                ValueSlider(tr("Nombre de pendants"), t.optInt("n", 3).toDouble(), 1.0..9.0, "", 0, step = 1.0) { put("n" to it.toInt()) }
                ValueSlider(tr("Largeur"), t.optDouble("w", 14.0), 4.0..60.0, "mm", 1, info?.takeIf { it.w > t.optDouble("w", 14.0) + 3 }?.let { tr("élargi à {0} mm pour que rien ne se touche", fmt(it.w, 1)) }, step = 0.5) { put("w" to it) }
                Toggle(tr("Petite pierre à chaque attache"), t.optDouble("node", 0.0) >= 1.2) { put("node" to if (it) 2.0 else 0.0) }
                if (t.optDouble("node", 0.0) >= 1.2) { PickRow(tr("Pierre"), cat.gem(t.optString("gem", "diamant")).name, Thumbs.get(ctx, "gems", t.optString("gem", "diamant"))) { onPicker("drop:gem:$i:gem") }; ValueSlider(tr("Diamètre"), t.optDouble("node", 2.0), 1.2..4.0, "mm", 1, step = 0.1) { put("node" to it) } }
                Text(when { i == tiers.lastIndex -> tr("Ajoutez un étage dessous : il sera répété sous chaque attache."); tiers.take(i).any { holds(it.optString("type")) } -> tr("Un seul lustre ou une seule barrette par boucle : celui-ci devient une bille."); else -> tr("Les étages suivants sont répétés sous chaque attache.") }, color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        if (hung) {
            val link = t.optString("link", "anneau")
            Label(tr("Accroche")); Chips(DROP_LINKS, link) { put("link" to it, "len" to if (it == "anneau") null else t.optDouble("len", 6.0).coerceAtLeast(3.0)) }
            if (link != "anneau") ValueSlider(if (link == "tige") tr("Longueur de la tige") else tr("Longueur de la chaîne"), t.optDouble("len", 6.0), 3.0..60.0, "mm", 1, step = 0.5) { put("len" to it) }
        }
        if (i > 0 && holds(tiers[i - 1].optString("type")) && (info?.n ?: 1) > 1) {
            val pattern = t.optString("pattern", "egal")
            Label(tr("Longueurs")); Chips(DROP_PATTERNS, pattern) { put("pattern" to it) }
            if (pattern != "egal") ValueSlider(tr("Différence d’un pendant à l’autre"), t.optDouble("step", 3.0), 1.0..15.0, "mm", 1, step = 0.5) { put("step" to it) }
        }
    }
}

/** Outils Épaisseur et Courbure : ces réglages vivent dans chaque étage. */
@Composable
internal fun DropTiersNote() = Text(tr("Touchez un étage avec l’outil Choisir : tailles, serti, fil et accroche s’y règlent."), color = C.text2, fontSize = 12.sp)

/** Boucle lisible (récapitulatif, PDF). */
internal fun dropSummary(r: Ring, cat: Catalog): String = (listOf(tr("Boucles pendantes (la paire)"), dropBackLabel((r.at("drop.back") as? String) ?: "puce")) + r.dropTiers().map { dropTierText(it, cat) }).joinToString(" · ")
internal fun dropTierText(t: JSONObject, cat: Catalog): String = when (val type = t.optString("type", "pierre")) {
    "pierre" -> "${cat.gem(t.optString("gem", "diamant")).name} ${cat.cut(t.optString("cut", "rond")).label.lowercase()} ${fmt(t.optDouble("d", 5.0), 1)} mm"
    "motif" -> "${cat.motif(t.optString("motif", "etoile")).label} ${fmt(t.optDouble("d", 8.0), 1)} mm"
    "perle", "bille" -> "${dropTypeLabel(type)} ${fmt(t.optDouble("d", 5.0), 1)} mm"
    "cadre" -> dropTypeLabel(type) + (t.optDouble("inner", 0.0).takeIf { it > 0 }?.let { " + ${cat.gem(t.optString("gem", "diamant")).name} ${fmt(it, 1)} mm" } ?: "")
    else -> "${dropTypeLabel(type)} × ${t.optInt("n", 3)}"
}
