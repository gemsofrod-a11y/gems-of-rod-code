@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.EngineState
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.Thumbs
import org.json.JSONArray
import org.json.JSONObject

// Colliers montés (05/12/2026, demande de Sébastien d'après des colliers de créatrice) : rangs de perles de
// pierre sur clous à œil, festons drapés, pampilles, cabochon serti ou breloque. Réglages lus par le moteur
// (engine/src/necklace.js, cfg.necklace). Trois étapes : rangs de perles, festons et pampilles, pièce centrale.

/** Réglages du collier (copie). */
internal fun Ring.neck(): JSONObject = json().optJSONObject("necklace") ?: JSONObject()

/** Valeur sous « rows.0.pattern.1.gem » dans cfg.necklace (indices de liste compris), ou null. */
internal fun Ring.neckAt(path: String): Any? {
    var cur: Any? = neck()
    for (k in path.split('.')) { val c = cur; cur = when (c) { is JSONObject -> c.opt(k); is JSONArray -> k.toIntOrNull()?.let { c.opt(it) }; else -> null } ?: return null }
    return cur
}
internal fun Ring.neckNum(path: String, def: Double) = (neckAt(path) as? Number)?.toDouble() ?: def
internal fun Ring.neckStr(path: String, def: String) = (neckAt(path) as? String)?.ifBlank { null } ?: def

/** Copie avec la valeur remplacée sous le chemin (objets créés au besoin ; null retire la clé). */
internal fun Ring.neckSet(path: String, v: Any?): Ring {
    val n = neck(); val keys = path.split('.'); var cur: Any = n
    for ((i, k) in keys.dropLast(1).withIndex()) {
        val nextIsIndex = keys[i + 1].toIntOrNull() != null
        cur = when (val c = cur) {
            is JSONObject -> c.opt(k)?.takeIf { it is JSONObject || it is JSONArray } ?: (if (nextIsIndex) JSONArray() else JSONObject()).also { c.put(k, it) }
            is JSONArray -> c.opt(k.toInt()) ?: JSONObject().also { c.put(k.toInt(), it) }
            else -> return this
        }
    }
    when (val c = cur) {
        is JSONObject -> if (v == null) c.remove(keys.last()) else c.put(keys.last(), v)
        is JSONArray -> if (v == null) c.remove(keys.last().toInt()) else c.put(keys.last().toInt(), v)
    }
    return with("necklace", n)
}

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

/** Longueurs usuelles des colliers (nom de bijoutier → mm, fermoir compris). */
private val LENGTHS = listOf(360 to tr("Ras-de-cou"), 420 to tr("Princesse"), 500 to tr("Matinée"), 600 to tr("Matinée longue"), 760 to tr("Opéra"), 900 to tr("Sautoir"))
private fun lengthName(mm: Double) = LENGTHS.minByOrNull { kotlin.math.abs(it.first - mm) }!!.second

/** Panneau de l'étape en cours pour un collier. */
@Composable
internal fun NecklacePanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    if (m.ring.at("necklace.mode") == "libre") when (m.stage) {     // collier libre : chaîne vierge, puis éléments posés un à un
        1 -> RowsPanel(m, cat, state, onPicker)
        2 -> ItemsPanel(m, cat, onPicker)
        else -> FinishPanel(m, cat)
    } else when (m.stage) {
        1 -> RowsPanel(m, cat, state, onPicker)
        2 -> { SwagsPanel(m, cat, onPicker); Gap(6); DanglesPanel(m, cat, onPicker) }
        else -> { FocalPanel(m, cat, onPicker); Gap(6); ItemsPanel(m, cat, onPicker); Gap(6); DecoPanel(m, cat, onPicker); Gap(6); FinishPanel(m, cat) }
    }
}

/** Pastille couleur d'une perle de pierre. */
@Composable
private fun BeadDot(color: Int, size: Int = 22) = Box(Modifier.size(size.dp).clip(CircleShape).background(Color(0xFF000000.toInt() or color)).border(1.dp, C.line, CircleShape))

/** Ligne « pierre de la perle » : pastille, nom, ouvre la liste des 36 perles de pierre. */
@Composable
private fun BeadRow(label: String, cat: Catalog, gem: String, onClick: () -> Unit) {
    val b = cat.neck.bead(gem)
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).clickable(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        BeadDot(b.color, 26)
        Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(label, color = C.text2, fontSize = 11.sp); Text(b.label, color = C.text, fontSize = 14.sp) }
        Text(tr("Changer"), color = C.gold2, fontSize = 12.sp)
    }
}

// ---------------- Étape 1 : rangs de perles ----------------

@Composable
private fun RowsPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val rows = (r.neckAt("rows") as? JSONArray)?.objects() ?: emptyList()
    val k = m.neckRow.coerceIn(0, (rows.size - 1).coerceAtLeast(0))
    if (r.at("necklace.mode") != "libre") { Label(tr("Modèles prêts à modifier")); Chips(NECK_MODELS.map { it.first to it.second }, null) { id -> m.pick("", ""); m.neckRow = 0; m.edit(NECK_MODELS.first { it.first == id }.third) } }
    Text(if (r.at("necklace.mode") == "libre") tr("La chaîne de départ suit le cou sur le buste. Posez ensuite ce que vous voulez dessus à l’étape Éléments (chaînes droites, perles, grappes, glands, breloques, cabochons).")
        else if (rows.getOrNull(k)?.optString("type") == "riviere") tr("Un vrai chaton par pierre, relié au suivant par deux anneaux soudés passés l’un dans l’autre : la rivière suit le cou.")
        else tr("Chaque rang suit le cou sur le buste. Les perles de pierre se montent sur clous à œil (chapelet), entre des bouts de chaîne, ou enfilées."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        rows.forEachIndexed { i, _ -> Chip(tr("Rang {0}", i + 1), i == k) { m.neckRow = i } }
        if (rows.size < 4) Chip(tr("+ Rang"), false) {
            val last = rows.lastOrNull() ?: JSONObject()
            // un rang de plus, un peu plus long que le précédent (colliers superposés)
            val add = JSONObject(last.toString()).put("length", (last.optDouble("length", 420.0) + 50).coerceAtMost(900.0))
            m.edit(r.neckSet("rows", JSONArray(rows + add))); m.neckRow = rows.size
        }
    }
    val row = rows.getOrNull(k) ?: return
    val p = "rows.$k"; val type = row.optString("type", "chapelet")
    fun set(key: String, v: Any?) = m.edit(r.neckSet("$p.$key", v))
    Label(tr("Montage")); Chips(cat.neck.rows.map { it.id to it.label }, type) { v ->
        if (v != "riviere" || row.optJSONArray("stones") != null) set("type", v)
        else m.edit(r.neckSet(p, JSONObject(row.toString()).put("type", v).put("setting", "griffes").put("front", 1.0).put("count", 0).put("stones", JSONArray(listOf(braceStone("rond", "diamant", 3.0))))))
    }
    val len = row.optDouble("length", 420.0)
    ValueSlider(tr("Longueur"), len, 300.0..900.0, "mm", 0, tr("{0} · fermoir compris", lengthName(len)), step = 5.0) { set("length", it) }
    if (type == "espacees") ValueSlider(tr("Chaîne entre deux perles"), row.optDouble("step", 14.0), 4.0..40.0, "mm", 0, step = 1.0) { set("step", it) }
    if (type == "riviere") RiverRow(m, cat, p, row, state.necklace?.rows?.getOrNull(k), onPicker)
    else if (type != "chaine") {
        // nombre de perles : imposé (le moteur dit combien la longueur du rang en contient vraiment avec ces Ø), ou selon la partie perlée
        val info = state.necklace?.rows?.getOrNull(k); val count = row.optInt("count", 0)
        val max = (info?.max ?: 0).coerceAtLeast(count).coerceAtLeast(1)
        Label(tr("Nombre de perles"))
        Chips(listOf("auto" to tr("Selon la partie perlée"), "fixe" to tr("Nombre choisi")), if (count > 0) "fixe" else "auto") {
            set("count", if (it == "fixe") (info?.beads ?: 15).coerceAtLeast(1) else 0)
        }
        if (count > 0) ValueSlider(tr("Perles sur le rang"), count.toDouble(), 1.0..max.toDouble(), "perles", 0,
            info?.let { tr("au plus {0} perles de ce motif sur {1} cm · perles sur {2} cm", it.max, fmt(len / 10, 0), fmt(it.cover / 10, 1)) + (if (count > it.max) tr(" — trop : {0} posées", it.beads) else "") + (if (count % 2 == 1) tr(" · une perle au milieu") else "") },
            step = 1.0) { set("count", it.toInt()) }
        else {
            ValueSlider(tr("Partie perlée devant"), row.optDouble("front", 0.6) * 100, 10.0..100.0, "%", 0, tr("le reste du tour est en chaîne jusqu’au fermoir"), step = 5.0) { set("front", it / 100) }
            info?.let { Text(tr("{0} perles posées sur {1} cm (au plus {2} sur ce rang)", it.beads, fmt(it.cover / 10, 1), it.max), color = C.text2, fontSize = 11.5.sp) }
        }
    }
    Label(tr("Chaîne")); Chips(cat.neck.chains.map { it.id to it.label }, row.optString("chain", "forcat")) { set("chain", it) }
    if (type != "chaine" && type != "riviere") {
        Toggle(tr("Perles intercalaires"), row.optBoolean("spacer"), tr("Petite perle de métal de chaque côté de chaque perle de pierre")) { set("spacer", it) }
        Label(tr("Motif de perles (répété)"))
        val pat = row.optJSONArray("pattern")?.objects() ?: emptyList()
        pat.forEachIndexed { j, b ->
            val q = "$p.pattern.$j"
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, C.line, RoundedCornerShape(14.dp)).padding(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { BeadRow(tr("Perle {0}", j + 1), cat, b.optString("gem", "perle")) { onPicker("neck:bead:$q.gem") } }
                    if (pat.size > 1) Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.padding(start = 6.dp).size(22.dp).clickable { m.edit(r.neckSet("$p.pattern", JSONArray(pat.filterIndexed { i, _ -> i != j }))) })
                }
                Chips(cat.neck.shapes.map { it.id to it.label.substringBefore(" (") }, b.optString("shape", "ronde")) { m.edit(r.neckSet("$q.shape", it)) }
                ValueSlider(tr("Ø"), b.optDouble("d", 6.0), 2.0..20.0, "mm", 1, step = 0.5) { m.edit(r.neckSet("$q.d", it)) }
            }
        }
        if (pat.size < 6) Row(Modifier.padding(top = 4.dp)) { Chip(tr("+ Perle dans le motif"), false) {
            val last = pat.lastOrNull() ?: JSONObject().put("gem", "perle").put("d", 6.0).put("shape", "ronde")
            m.edit(r.neckSet("$p.pattern", JSONArray(pat + JSONObject(last.toString())))); onPicker("neck:bead:$p.pattern.${pat.size}.gem")
        } }
    }
    if (rows.size > 1) Row(Modifier.padding(top = 10.dp)) { Chip(tr("Supprimer le rang {0}", k + 1), false) {
        var n = r.neckSet("rows", JSONArray(rows.filterIndexed { i, _ -> i != k }))
        // festons et pièce centrale accrochés à un rang qui disparaît : repris sur le 1er rang
        listOf("swags.row", "focal.row").forEach { key -> if ((n.neckNum(key, 0.0)).toInt() >= rows.size - 1) n = n.neckSet(key, 0) }
        m.neckRow = 0; m.edit(n)
    } }
}

/** Rivière d'un rang : jusqu'à quatre pierres répétées à partir du milieu, écart réel affiché en direct. */
@Composable
private fun RiverRow(m: EditorModel, cat: Catalog, p: String, row: JSONObject, info: fr.gemsofrod.cad.NeckRow?, onPicker: (String) -> Unit) {
    val r = m.ring; val stones = row.optJSONArray("stones")?.objects() ?: listOf(braceStone("rond", "diamant", 3.0)); val count = row.optInt("count", 0)
    fun set(key: String, v: Any?) = m.edit(r.neckSet("$p.$key", v))
    info?.let { Text(tr("{0} pierres", it.beads) + (it.gap?.let { g -> " · " + tr("Écart entre pierres : {0} mm", fmt(g)) } ?: ""), color = C.gold2, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp)) }
    stones.forEachIndexed { i, o ->
        StoneCard(cat, i, o, stones.size > 1, { onPicker("neck:gem:$p.stones.$i.$it") }, { onPicker("neck:cut:$p.stones.$i.cut") }, { set("stones", JSONArray(stones.filterIndexed { x, _ -> x != i })) }) { key, v -> set("stones.$i.$key", v) }
    }
    if (stones.size < 4) Row(Modifier.padding(vertical = 6.dp)) { Chip(tr("+ Alterner avec une autre pierre"), false) { set("stones", JSONArray(stones + braceStone("rond", if (stones.last().optString("gem") == "diamant") "saphir" else "diamant", stones.last().optDouble("d", 3.0)))) } }
    BraceSetting(row, cat) { key, v -> set(key, v) }
    ValueSlider(tr("Écart voulu"), row.optDouble("gap", 0.15), 0.08..8.0, "mm", 2, tr("un peu plus dans les courbes, pour que rien ne se touche"), step = 0.01) { set("gap", it) }
    ValueSlider(tr("Dégradé vers les bouts"), row.optDouble("grad", 0.0) * 100, 0.0..65.0, "%", 0, tr("les plus grosses pierres au milieu, devant"), step = 1.0) { set("grad", it / 100) }
    Toggle(tr("Nombre automatique"), count == 0, tr("Autant de pierres que le rang en contient")) { set("count", if (it) 0 else (info?.beads ?: 21).coerceAtLeast(1)) }
    if (count > 0) ValueSlider(tr("Nombre de pierres"), count.toDouble(), 1.0..maxOf(info?.max ?: count, count, 3).toDouble(), "", 0, info?.let { tr("{0} au plus avec ces tailles", it.max) }, step = 2.0) { set("count", it.toInt()) }
    else ValueSlider(tr("Partie sertie devant"), row.optDouble("front", 1.0) * 100, 10.0..100.0, "%", 0, tr("le reste du tour est en chaîne jusqu’au fermoir"), step = 5.0) { set("front", it / 100) }
}

/** Chaton de joaillerie d'une pièce qui pend ou posée sur la chaîne : serti, griffes et halo de la bague. */
@Composable
private fun HeadPanel(m: EditorModel, cat: Catalog, p: String, o: JSONObject, onPicker: (String) -> Unit) {
    val r = m.ring; val halo = o.optInt("halo", 0); val hg = o.optString("haloGem", "diamant").ifEmpty { "diamant" }
    BraceSetting(o, cat) { k, v -> m.edit(r.neckSet("$p.$k", v)) }
    Label(tr("Halo")); Chips(listOf("0" to tr("Sans"), "1" to tr("1 rang"), "2" to tr("2 rangs")), "$halo") { m.edit(r.neckSet("$p.halo", it.toInt())) }
    if (halo > 0) PickRow(tr("Pierres du halo"), cat.gem(hg).name, Thumbs.get(LocalContext.current, "gems", hg)) { onPicker("neck:gem:$p.haloGem") }
}

/** Colliers prêts à modifier : tout se règle ensuite pierre par pierre. */
internal val NECK_MODELS: List<Triple<String, String, Ring>> get() {
    fun neck(metal: String, focal: JSONObject?, row: JSONObject) = Ring(JSONObject().put("jewel", "collier").put("metal", metal).put("necklace", JSONObject().put("rows", JSONArray(listOf(row)))
        .put("swags", JSONObject().put("count", 0)).put("dangles", JSONObject().put("count", 0)).put("focal", focal ?: JSONObject().put("type", "aucun")).put("clasp", JSONObject().put("ext", 0)).put("bust", true)))
    fun river(len: Int, vararg s: JSONObject) = JSONObject().put("type", "riviere").put("length", len).put("front", 1.0).put("count", 0).put("chain", "forcat").put("setting", "griffes").put("stones", JSONArray(s.toList()))
    fun head(cut: String, gem: String, w: Double, halo: Int) = JSONObject().put("type", "cabochon").put("frame", "joaillerie").put("setting", "griffes").put("cut", cut).put("gem", gem).put("w", w).put("halo", halo).put("turn", 0)
    val chain = JSONObject().put("type", "chaine").put("length", 420).put("chain", "forcat")
    return listOf(
        Triple("riviere", tr("Rivière de diamants"), neck("blanc", null, river(420, braceStone("rond", "diamant", 3.5)))),
        Triple("saphirs", tr("Rivière de saphirs en dégradé"), neck("blanc", null, river(420, braceStone("ovale", "saphir", 7.0, 1)).put("grad", 0.45))),
        Triple("duo", tr("Émeraudes et diamants"), neck("jaune", null, river(420, braceStone("emeraude", "emeraude", 4.0), braceStone("rond", "diamant", 3.0)))),
        Triple("goutte", tr("Rivière et goutte"), neck("jaune", head("poire", "emeraude", 10.0, 1), river(420, braceStone("rond", "diamant", 2.5)))),
        Triple("solitaire", tr("Pendentif halo sur chaîne"), neck("jaune", head("coussin", "tanzanite", 9.0, 1), chain)),
        Triple("chapelet", tr("Chapelet de perles"), Ring.necklace()),
    )
}

// ---------------- Étape 2 : festons et pampilles ----------------

@Composable
private fun SwagsPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val n = r.neckNum("swags.count", 0.0).toInt(); val rows = (r.neckAt("rows") as? JSONArray)?.length() ?: 1
    fun set(key: String, v: Any?) = m.edit(r.neckSet("swags.$key", v))
    Label(tr("Festons"))
    Text(tr("Chaînes drapées entre deux points du rang, sur un à trois étages."), color = C.text2, fontSize = 12.sp)
    ValueSlider(tr("Nombre de festons"), n.toDouble(), 0.0..9.0, if (n == 0) tr("(aucun)") else "", 0, step = 1.0) { set("count", it.toInt()) }
    if (n == 0) return
    ValueSlider(tr("Étages"), r.neckNum("swags.levels", 2.0), 1.0..3.0, "", 0, step = 1.0) { set("levels", it.toInt()) }
    ValueSlider(tr("Tombée"), r.neckNum("swags.drop", 14.0), 4.0..40.0, "mm", 0, step = 1.0) { set("drop", it) }
    ValueSlider(tr("Largeur couverte"), r.neckNum("swags.span", 0.42) * 100, 10.0..90.0, "% du tour", 0, step = 5.0) { set("span", it / 100) }
    if (rows > 1) { Label(tr("Accrochés au")); Chips((0 until rows).map { "$it" to tr("Rang {0}", it + 1) }, "${r.neckNum("swags.row", 0.0).toInt()}") { set("row", it.toInt()) } }
    val style = r.neckStr("swags.style", "chaine")
    Label(tr("Style")); Chips(listOf("chaine" to tr("Chaîne"), "mixte" to tr("Chaîne et perles"), "perles" to tr("Tout en perles")), style) { set("style", it) }
    if (style != "perles") { Label(tr("Chaîne des festons")); Chips(cat.neck.chains.map { it.id to it.label }, r.neckStr("swags.chain", "fine")) { set("chain", it) } }
    if (style != "chaine" || r.neckNum("swags.beads", 1.0) > 0) {
        if (style != "perles") ValueSlider(tr("Perles par feston"), r.neckNum("swags.beads", 1.0), 0.0..5.0, "", 0, step = 1.0) { set("beads", it.toInt()) }
        BeadRow(tr("Perles des festons"), cat, r.neckStr("swags.gem", "perle")) { onPicker("neck:bead:swags.gem") }
        ValueSlider(tr("Ø des perles"), r.neckNum("swags.d", 4.0), 2.0..12.0, "mm", 1, step = 0.5) { set("d", it) }
    } else Row { Chip(tr("+ Perles sur les festons"), false) { set("beads", 1) } }
}

@Composable
private fun DanglesPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val n = r.neckNum("dangles.count", 0.0).toInt()
    fun set(key: String, v: Any?) = m.edit(r.neckSet("dangles.$key", v))
    Label(tr("Pampilles"))
    Text(tr("Chaînettes terminées par une perle sur clou à tête."), color = C.text2, fontSize = 12.sp)
    ValueSlider(tr("Nombre de pampilles"), n.toDouble(), 0.0..15.0, if (n == 0) tr("(aucune)") else "", 0, step = 1.0) { set("count", it.toInt()) }
    if (n == 0) return
    val hasFocal = r.neckStr("focal.type", "cabochon") != "aucun"
    Label(tr("Accrochées")); Chips(listOf("centre" to tr("Au centre du rang"), "rang" to tr("Le long du rang"), "festons" to tr("Sous les festons")) + (if (hasFocal) listOf("focal" to tr("Sous la pièce centrale")) else emptyList()), r.neckStr("dangles.at", "centre")) { set("at", it) }
    ValueSlider(tr("Longueur"), r.neckNum("dangles.len", 30.0), 4.0..80.0, "mm", 0, step = 1.0) { set("len", it) }
    Toggle(tr("Longueurs en dégradé"), r.neckAt("dangles.graded") as? Boolean ?: true, tr("Plus longues au milieu, plus courtes vers les côtés")) { set("graded", it) }
    Label(tr("Chaînette")); Chips(cat.neck.chains.map { it.id to it.label }, r.neckStr("dangles.chain", "fine")) { set("chain", it) }
    BeadRow(tr("Perle au bout"), cat, r.neckStr("dangles.gem", "perle")) { onPicker("neck:bead:dangles.gem") }
    Chips(cat.neck.shapes.map { it.id to it.label.substringBefore(" (") }, r.neckStr("dangles.shape", "goutte")) { set("shape", it) }
    ValueSlider(tr("Ø de la perle"), r.neckNum("dangles.d", 5.0), 2.0..14.0, "mm", 1, step = 0.5) { set("d", it) }
}

// ---------------- Étape 3 : pièce centrale, breloques, finitions ----------------

@Composable
private fun FocalPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val ctx = LocalContext.current; val type = r.neckStr("focal.type", "cabochon")
    fun set(key: String, v: Any?) = m.edit(r.neckSet("focal.$key", v))
    Label(tr("Pièce centrale"))
    Chips(listOf("aucun" to tr("Sans"), "cabochon" to tr("Pierre sertie"), "breloque" to tr("Breloque")), type) { set("type", it) }
    when (type) {
        "cabochon" -> {
            val g = cat.gem(r.neckStr("focal.gem", "labradorite")); val c = cat.cut(r.neckStr("focal.cut", "cabochon-poire"))
            PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("neck:gem:focal.gem") }
            PickRow(tr("Taille"), c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("neck:cut:focal.cut") }
            ValueSlider(tr("Largeur de la pierre"), r.neckNum("focal.w", 9.0), 5.0..30.0, "mm", 1, tr("longueur {0} mm", fmt(r.neckNum("focal.w", 9.0) * c.ratio, 1)), step = 0.5) { set("w", it) }
            if (c.id == "briolette") Text(tr("Briolette : coiffée d’une calotte à pétales sous la bélière, elle pend toujours en goutte, pointe en haut."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 2.dp))
            else { Label(tr("Cadre")); Chips(cat.neck.frames.map { it.id to it.label }, r.neckStr("focal.frame", "dentelle")) { set("frame", it) }; if (r.neckStr("focal.frame", "dentelle") == "joaillerie") HeadPanel(m, cat, "focal", r.neckAt("focal") as? JSONObject ?: JSONObject(), onPicker) }
            if (c.id != "briolette") { Label(tr("Sens")); Chips(TURNS, "${(((r.neckNum("focal.turn", if (r.neckAt("focal.flip") == true) 180.0 else 0.0)).toInt() % 360) + 360) % 360}") { m.edit(r.neckSet("focal.turn", it.toInt()).neckSet("focal.flip", null)) } }
            Text(tr("Le serti (muret, fond, cadre, bélière) sort en un seul morceau à couler : c’est la pièce exportée en STL."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 2.dp))
        }
        "breloque" -> {
            val mo = cat.motif(r.neckStr("focal.motif", "libellule"))
            PickRow(tr("Motif"), mo.label, Thumbs.get(ctx, "motifs", mo.id)) { onPicker("neck:motif:focal.motif") }
            ValueSlider(tr("Taille"), r.neckNum("focal.size", 22.0), 8.0..45.0, "mm", 0, step = 1.0) { set("size", it) }
            Label(tr("Sens")); Chips(TURNS, "${((r.neckNum("focal.turn", 0.0).toInt() % 360) + 360) % 360}") { set("turn", it.toInt()) }
        }
    }
    val rows = (r.neckAt("rows") as? JSONArray)?.length() ?: 1
    if (type != "aucun" && rows > 1) { Label(tr("Accrochée au")); Chips((0 until rows).map { "$it" to tr("Rang {0}", it + 1) }, "${r.neckNum("focal.row", 0.0).toInt()}") { set("row", it.toInt()) } }
}

@Composable
private fun DecoPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val ctx = LocalContext.current; val type = r.neckStr("deco.type", "aucun")
    fun set(key: String, v: Any?) = m.edit(r.neckSet("deco.$key", v))
    Label(tr("Petites breloques"))
    Chips(listOf("non" to tr("Sans"), "oui" to tr("Avec")), if (type == "aucun") "non" else "oui") { if (it == "non") set("type", "aucun") else onPicker("neck:motif:deco.type") }
    if (type == "aucun") return
    val mo = cat.motif(type)
    PickRow(tr("Motif"), mo.label, Thumbs.get(ctx, "motifs", mo.id)) { onPicker("neck:motif:deco.type") }
    ValueSlider(tr("Taille"), r.neckNum("deco.size", 7.0), 4.0..16.0, "mm", 0, step = 1.0) { set("size", it) }
    Label(tr("Posées")); Chips(listOf("festons" to tr("Entre les festons"), "rang" to tr("Le long du rang")), r.neckStr("deco.at", "festons")) { set("at", it) }
    if (r.neckStr("deco.at", "festons") == "festons" && r.neckNum("swags.count", 0.0) < 2) Text(tr("Ajoutez au moins deux festons (étape 2) : les breloques se posent à leurs points d’accroche."), color = C.gold2, fontSize = 11.5.sp)
}

@Composable
private fun FinishPanel(m: EditorModel, cat: Catalog) {
    val r = m.ring
    Label(tr("Fermoir"))
    ValueSlider(tr("Chaînette de rallonge"), r.neckNum("clasp.ext", 50.0), 0.0..120.0, "mm", 0, tr("terminée par une petite goutte de la 1re perle du motif"), step = 5.0) { m.edit(r.neckSet("clasp.ext", it)) }
    Label(tr("Métal des apprêts"))
    Chips(cat.neck.metals.map { it.id to it.label }, r.str("metal", "acier-dore")) { m.edit(r.with("metal", it)) }
    Toggle(tr("Buste de présentation"), r.neckAt("bust") as? Boolean ?: true, tr("Le collier reste posé à l’identique ; le buste n’est ni pesé ni exporté")) { m.edit(r.neckSet("bust", it)) }
}

// ---------------- Éléments posés un à un (collier libre, ou en plus à l'étape 3) ----------------

/** Types d'éléments (même liste que ITEM_TYPES dans engine/src/necklace.js). */
private val ITEM_TYPES = listOf("chaine" to tr("Chaîne droite"), "pont" to tr("Pont de chaîne"), "perle" to tr("Perle sur clou"), "perle-rang" to tr("Perle enfilée sur la chaîne"),
    "grappe" to tr("Grappe de perles"), "gland" to tr("Gland"), "breloque" to tr("Breloque"), "cabochon" to tr("Pendentif serti"), "station" to tr("Pierre sertie sur la chaîne"),
    "medaille" to tr("Médaille"), "initiale" to tr("Initiale"), "barrette" to tr("Barrette"), "cadenas" to tr("Cadenas"))
/** Ce qui peut se poser sur un pont (tout sauf un autre pont). */
private val ON_PONT = ITEM_TYPES.filter { it.first != "pont" }
private fun itemLabel(type: String) = ITEM_TYPES.firstOrNull { it.first == type }?.second ?: type
/** Perles qu'une chaîne droite de len mm peut porter (Ø d) : une tous les d + 1,5 mm, bouts libres — même règle que beadsMax du moteur. */
private fun beadsMax(len: Double, d: Double) = kotlin.math.floor((len - 4) / (d.coerceAtLeast(2.0) + 1.5)).toInt().coerceAtLeast(0)
/** Sens d'un pendentif (quart de tour) : une goutte ou un cœur pointe en bas, en haut, ou de côté. */
internal val TURNS = listOf("0" to tr("Normal"), "180" to tr("Retourné"), "90" to tr("Quart à droite"), "270" to tr("Quart à gauche"))
internal val INITIAL_FONTS = listOf("didot" to tr("Didot"), "classique" to tr("Classique"), "baton" to tr("Bâton"), "anglaise" to tr("Anglaise"), "art-deco" to tr("Art déco"), "gothique" to tr("Gothique"))

/** Nouvel élément de type id, avec ses réglages de départ ; on = pont qui le porte (numéro 1-based), sinon posé sur le rang. */
private fun newItem(id: String, row: Int, s: Double, on: Int = 0): JSONObject {
    val o = JSONObject().put("type", id).put("len", if (id == "chaine") 40.0 else 0.0).put("gem", "perle").put("d", if (id == "grappe") 4.0 else 6.0)
        .put("shape", if (id == "perle") "goutte" else "ronde")
    if (on > 0) o.put("on", on).put("t", 0.5) else o.put("row", row).put("s", s)
    when (id) {
        "chaine" -> o.put("chain", "fine").put("beads", 0).put("end", "perle")
        "grappe" -> o.put("n", 5)
        "gland" -> o.put("n", 7).put("tl", 25.0)
        "breloque" -> o.put("motif", "coeur").put("size", 12.0).put("turn", 0)
        "cabochon" -> o.put("gem", "labradorite").put("cut", "cabochon-ovale").put("w", 8.0).put("frame", "clos").put("turn", 0)
        "station" -> o.put("stone", "diamant").put("cut", "rond").put("w", 3.5)
        "medaille" -> o.put("w", 14.0).put("style", "perle").put("stone", "diamant")
        "initiale" -> o.put("letter", "A").put("font", "didot").put("size", 14.0)
        "barrette" -> o.put("size", 20.0).put("turn", 0)
        "cadenas" -> o.put("size", 10.0)
    }
    return o
}
/**
 * Retire l'élément k : avec lui ce qui pend de lui (pièces posées sur ce pont, ponts partis du bout de cette chaîne),
 * puis renumérote les renvois des éléments suivants (on, a.item, b.item).
 */
private fun removeItem(items: List<JSONObject>, k: Int): JSONArray {
    val gone = mutableSetOf(k + 1)
    var grew = true
    while (grew) {
        grew = false
        items.forEachIndexed { i, o ->
            val n = i + 1
            if (n !in gone && (o.optInt("on", 0) in gone || o.optJSONObject("a")?.optInt("item", 0) in gone || o.optJSONObject("b")?.optInt("item", 0) in gone)) { gone += n; grew = true }
        }
    }
    fun renum(x: Int) = x - gone.count { it < x }
    val out = JSONArray()
    items.forEachIndexed { i, o0 ->
        if (i + 1 in gone) return@forEachIndexed
        val o = JSONObject(o0.toString())
        if (o.optInt("on", 0) > 0) o.put("on", renum(o.getInt("on")))
        for (e in listOf("a", "b")) o.optJSONObject(e)?.let { if (it.optInt("item", 0) > 0) it.put("item", renum(it.getInt("item"))) }
        out.put(o)
    }
    return out
}
/** Description d'une extrémité de pont. */
private fun endLabel(e: JSONObject?, rows: Int): String = when {
    e == null -> "—"
    e.has("item") -> tr("bout de la chaîne {0}", e.optInt("item"))
    else -> (if (rows > 1) tr("rang {0}, ", e.optInt("row") + 1) else "") + tr("{0} mm du milieu", fmt(e.optDouble("s", 0.0), 0))
}

/** Bandeau du choix des deux points d'un pont : affiché par-dessus les réglages tant qu'on touche les points. */
@Composable
internal fun PontPickBanner(m: EditorModel) {
    if (m.pontPick == 0) return
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(14.dp)).background(C.gold.copy(alpha = 0.14f)).border(1.dp, C.gold, RoundedCornerShape(14.dp)).padding(12.dp)) {
        Text(if (m.pontPick == 1) tr("Pont de chaîne · 1er point") else tr("Pont de chaîne · 2e point"), color = C.gold, fontSize = 15.sp)
        Text(if (m.pontPick == 1) tr("Touchez sur le buste le point de départ : un endroit d’un rang, ou le bout d’une chaîne droite.")
             else tr("Touchez maintenant le point d’arrivée. La chaîne se tend entre les deux ; vous réglerez ensuite sa courbure."), color = C.text2, fontSize = 12.5.sp)
        Row(Modifier.padding(top = 8.dp)) { Chip(tr("Annuler"), false) { m.cancelPont() } }
    }
}

@Composable
private fun ItemsPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val items = (r.neckAt("items") as? JSONArray)?.objects() ?: emptyList()
    val free = r.at("necklace.mode") == "libre"
    PontPickBanner(m)
    Label(if (free) tr("Éléments") else tr("Éléments en plus"))
    Text(tr("Chaque élément s’accroche à un rang ou à un pont : touchez-le sur le buste ou dans la liste, puis réglez-le ici ou déplacez-le aux flèches (outil Déplacer). Un pont se tend entre deux points que vous touchez."), color = C.text2, fontSize = 12.sp)
    Label(tr("Ajouter"))
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ITEM_TYPES.forEach { (id, label) -> Chip("+ $label", id == "pont" && m.pontPick > 0) {
            if (id == "pont") { m.startPont(); return@Chip }
            // posé un peu à côté du précédent pour ne pas le recouvrir
            val s = items.filter { !it.has("on") && it.optString("type") != "pont" }.let { l -> if (l.isEmpty()) 0.0 else (l.maxOf { it.optDouble("s", 0.0) } + 12.0).coerceAtMost(180.0) }
            m.edit(r.neckSet("items", JSONArray(items + newItem(id, m.neckRow.coerceAtLeast(0), s)))); m.selectNeckItem(items.size)
            if (id == "breloque") onPicker("neck:motif:items.${items.size}.motif")
        } }
    }
    if (items.isEmpty()) return
    Label(tr("Posés"))
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        items.forEachIndexed { i, o -> Chip("${i + 1} · ${itemLabel(o.optString("type"))}" + (if (o.optInt("on", 0) > 0) tr(" (pont {0})", o.optInt("on")) else ""), i == m.neckItem) { m.selectNeckItem(if (i == m.neckItem) -1 else i) } }
    }
    val k = m.neckItem; val it0 = items.getOrNull(k) ?: return
    ItemEditor(m, cat, k, it0, items, onPicker)
}

@Composable
private fun ItemEditor(m: EditorModel, cat: Catalog, k: Int, o: JSONObject, items: List<JSONObject>, onPicker: (String) -> Unit) {
    val r = m.ring; val ctx = LocalContext.current; val p = "items.$k"; val type = o.optString("type", "chaine")
    fun set(key: String, v: Any?) = m.edit(r.neckSet("$p.$key", v))
    val rows = (r.neckAt("rows") as? JSONArray)?.objects() ?: emptyList()
    val ponts = items.withIndex().filter { (i, x) -> x.optString("type") == "pont" && i != k }.map { it.index + 1 }
    val on = o.optInt("on", 0)
    val half = ((rows.getOrNull(o.optInt("row", 0))?.optDouble("length", 420.0) ?: 420.0) / 2 - 20).coerceAtLeast(40.0)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, C.gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(10.dp)) {
        Text(tr("Élément {0} · {1}", k + 1, itemLabel(type)), color = C.text, fontSize = 15.sp)
        if (type == "pont") { PontEditor(m, cat, k, o, items, rows.size, onPicker); return@Column }
        // accroche : un rang, ou un pont déjà posé
        if (rows.size > 1 || ponts.isNotEmpty()) {
            Label(tr("Accroché à"))
            Chips(rows.indices.map { "r$it" to tr("Rang {0}", it + 1) } + ponts.map { "p$it" to tr("Pont {0}", it) }, if (on > 0) "p$on" else "r${o.optInt("row", 0)}") { v ->
                val c = JSONObject(o.toString())
                if (v.startsWith("p")) c.put("on", v.drop(1).toInt()).put("t", c.optDouble("t", 0.5)) else { c.remove("on"); c.put("row", v.drop(1).toInt()) }
                m.edit(r.neckSet(p, c))
            }
        }
        if (on > 0) ValueSlider(tr("Position sur le pont"), o.optDouble("t", 0.5) * 100, 3.0..97.0, "%", 0, tr("0 = 1er point, 100 = 2e point"), step = 1.0) { set("t", it / 100) }
        else ValueSlider(tr("Position le long du rang"), o.optDouble("s", 0.0), -half..half, "mm", 0, tr("0 = milieu devant, positif vers la droite"), step = 1.0) { set("s", it) }
        val len = o.optDouble("len", if (type == "chaine") 40.0 else 0.0)
        if (type != "perle-rang" && type != "station") {
            ValueSlider(if (type == "chaine") tr("Longueur de la chaîne") else tr("Chaîne d’accroche"), len, (if (type == "chaine") 5.0 else 0.0)..300.0, "mm", 0,
                if (type == "chaine") tr("elle pend d’aplomb") else tr("0 = accroché directement à la chaîne"), step = 1.0) { set("len", it) }
            if (len > 0.5 || type == "chaine") { Label(tr("Chaîne")); Chips(cat.neck.chains.map { it.id to it.label }, o.optString("chain", "fine")) { set("chain", it) } }
        }
        Toggle(tr("Doubler en miroir"), o.optBoolean("mirror"), if (on > 0) tr("Le même élément sur le pont jumeau, ou à l’autre bout de ce pont") else tr("Le même élément de l’autre côté (position opposée)")) { set("mirror", it) }
        val d = o.optDouble("d", 6.0)
        when (type) {
            "chaine" -> {
                val nMax = beadsMax(len, d); val nb = o.optInt("beads", 0)
                ValueSlider(tr("Perles enfilées sur la chaîne"), nb.coerceAtMost(nMax).toDouble(), 0.0..nMax.coerceAtLeast(1).toDouble(), "perles", 0,
                    tr("au plus {0} perles de Ø {1} mm sur {2} mm de chaîne", nMax, fmt(d, 1), fmt(len, 0)), step = 1.0) { set("beads", it.toInt()) }
                Label(tr("Au bout")); Chips(listOf("aucun" to tr("Rien"), "perle" to tr("Une perle"), "breloque" to tr("Une breloque")), o.optString("end", "perle")) { set("end", it) }
                if (nb > 0 || o.optString("end", "perle") == "perle") BeadControls(m, cat, p, o, onPicker)
                if (o.optString("end") == "breloque") { MotifControls(m, cat, p, o, onPicker); TurnChips(o) { set("turn", it) } }
                Text(tr("Le bout de cette chaîne peut servir de point de départ à un pont."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
            }
            "perle", "perle-rang", "grappe" -> {
                BeadControls(m, cat, p, o, onPicker)
                if (type == "grappe") ValueSlider(tr("Perles dans la grappe"), o.optDouble("n", 5.0), 2.0..12.0, "", 0, step = 1.0) { set("n", it.toInt()) }
            }
            "gland" -> {
                ValueSlider(tr("Chaînettes"), o.optDouble("n", 7.0), 3.0..15.0, "", 0, step = 1.0) { set("n", it.toInt()) }
                ValueSlider(tr("Longueur des chaînettes"), o.optDouble("tl", 25.0), 8.0..120.0, "mm", 0, step = 1.0) { set("tl", it) }
            }
            "breloque" -> { MotifControls(m, cat, p, o, onPicker); TurnChips(o) { set("turn", it) } }
            "cabochon" -> {
                val g = cat.gem(o.optString("gem", "labradorite")); val c = cat.cut(o.optString("cut", "cabochon-ovale"))
                PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("neck:gem:$p.gem") }
                PickRow(tr("Taille"), c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("neck:cut:$p.cut") }
                ValueSlider(tr("Largeur de la pierre"), o.optDouble("w", 8.0), 5.0..25.0, "mm", 1, step = 0.5) { set("w", it) }
                if (c.id == "briolette") Text(tr("Briolette : calotte à pétales et bélière, toujours en goutte, pointe en haut."), color = C.text2, fontSize = 11.5.sp)
                else { Label(tr("Cadre")); Chips(cat.neck.frames.map { it.id to it.label }, o.optString("frame", "clos")) { set("frame", it) }; if (o.optString("frame") == "joaillerie") HeadPanel(m, cat, p, o, onPicker); TurnChips(o) { set("turn", it) } }
                Text(tr("Pendentif : sa bélière prend directement la chaîne, sans anneau en plus."), color = C.text2, fontSize = 11.5.sp)
            }
            "station" -> {
                val g = cat.gem(o.optString("stone", "diamant")); val c = cat.cut(o.optString("cut", "rond"))
                PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("neck:gem:$p.stone") }
                PickRow(tr("Taille"), c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("neck:cut:$p.cut") }
                ValueSlider(tr("Largeur de la pierre"), o.optDouble("w", 3.5), 2.0..10.0, "mm", 1, step = 0.5) { set("w", it) }
                val jo = o.optString("frame") == "joaillerie"
                Label(tr("Cadre")); Chips(cat.neck.frames.filter { it.id == "clos" || it.id == "joaillerie" }.map { it.id to it.label }, if (jo) "joaillerie" else "clos") { set("frame", it) }
                if (jo) HeadPanel(m, cat, p, o, onPicker)
                else Text(tr("Serti clos posé sur la chaîne, deux boucles de part et d’autre (chaîne « à stations »)."), color = C.text2, fontSize = 11.5.sp)
            }
            "medaille" -> {
                ValueSlider(tr("Diamètre"), o.optDouble("w", 14.0), 6.0..30.0, "mm", 1, step = 0.5) { set("w", it) }
                Label(tr("Style")); Chips(listOf("lisse" to tr("Lisse"), "rebord" to tr("À rebord"), "perle" to tr("Perlée"), "pierre" to tr("Pierre au centre")), o.optString("style", "perle")) { set("style", it) }
                if (o.optString("style") == "pierre") { val g = cat.gem(o.optString("stone", "diamant")); PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("neck:gem:$p.stone") } }
            }
            "initiale" -> {
                Label(tr("Lettre"))
                Chips(('A'..'Z').map { "$it" to "$it" }, o.optString("letter", "A")) { set("letter", it) }
                Label(tr("Police")); Chips(INITIAL_FONTS, o.optString("font", "didot")) { set("font", it) }
                ValueSlider(tr("Hauteur"), o.optDouble("size", 14.0), 6.0..30.0, "mm", 0, step = 1.0) { set("size", it) }
            }
            "barrette" -> {
                ValueSlider(tr("Longueur"), o.optDouble("size", 20.0), 8.0..45.0, "mm", 0, step = 1.0) { set("size", it) }
                Label(tr("Sens")); Chips(listOf("0" to tr("Verticale"), "90" to tr("Horizontale")), "${o.optInt("turn", 0)}") { set("turn", it.toInt()) }
            }
            "cadenas" -> ValueSlider(tr("Largeur"), o.optDouble("size", 10.0), 6.0..20.0, "mm", 0, step = 1.0) { set("size", it) }
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(tr("Déplacer aux flèches"), m.tool == "deplacer") { m.tool = "deplacer"; m.selectNeckItem(k) }
            Chip(tr("Dupliquer"), false) {
                val c = JSONObject(o.toString()).put("mirror", false)
                if (on > 0) c.put("t", (o.optDouble("t", 0.5) + 0.15).coerceAtMost(0.95)) else c.put("s", (o.optDouble("s", 0.0) + 10).coerceAtMost(half))
                m.edit(r.neckSet("items", JSONArray(items + c))); m.selectNeckItem(items.size)
            }
            Chip(tr("Supprimer"), false) { m.edit(r.neckSet("items", removeItem(items, k))); m.selectNeckItem(-1) }
        }
    }
}

@Composable
internal fun TurnChips(o: JSONObject, onSet: (Int) -> Unit) {
    Label(tr("Sens")); Chips(TURNS, "${((o.optInt("turn", 0) % 360) + 360) % 360}") { onSet(it.toInt()) }
}

/** Réglages d'un pont : ses deux points, sa courbure, sa chaîne et ses perles ; les pièces qu'on y accroche. */
@Composable
private fun PontEditor(m: EditorModel, cat: Catalog, k: Int, o: JSONObject, items: List<JSONObject>, rowCount: Int, onPicker: (String) -> Unit) {
    val r = m.ring; val p = "items.$k"
    fun set(key: String, v: Any?) = m.edit(r.neckSet("$p.$key", v))
    Text(tr("De : {0}\nÀ : {1}", endLabel(o.optJSONObject("a"), rowCount), endLabel(o.optJSONObject("b"), rowCount)), color = C.text2, fontSize = 12.5.sp, modifier = Modifier.padding(top = 4.dp))
    Row(Modifier.padding(top = 6.dp)) { Chip(if (m.pontPick > 0 && m.pontFor == k) tr("Touchez les deux points…") else tr("Choisir à nouveau les deux points"), m.pontPick > 0 && m.pontFor == k) { m.startPont(k) } }
    if (m.pontPick > 0 && m.pontFor == k) PontPickBanner(m)
    ValueSlider(tr("Courbure"), o.optDouble("drop", 10.0), 0.0..150.0, "mm", 0, tr("creux du pont sous la ligne droite ; 0 = tendu"), step = 1.0) { set("drop", it) }
    Label(tr("Chaîne")); Chips(cat.neck.chains.map { it.id to it.label }, o.optString("chain", "fine")) { set("chain", it) }
    ValueSlider(tr("Perles enfilées sur le pont"), o.optDouble("beads", 0.0), 0.0..30.0, "perles", 0, tr("réparties sur sa longueur (le moteur s’arrête à ce que la chaîne contient)"), step = 1.0) { set("beads", it.toInt()) }
    if (o.optInt("beads", 0) > 0) BeadControls(m, cat, p, o, onPicker)
    Toggle(tr("Doubler en miroir"), o.optBoolean("mirror"), tr("Le même pont de l’autre côté (points sur un rang ou bouts de chaînes doublées)")) { set("mirror", it) }
    Label(tr("Accrocher sur ce pont"))
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ON_PONT.forEach { (id, label) -> Chip("+ $label", false) {
            val sameT = items.count { it.optInt("on", 0) == k + 1 }
            val c = newItem(id, 0, 0.0, on = k + 1).put("t", listOf(0.5, 0.3, 0.7, 0.2, 0.8)[sameT % 5])
            m.edit(r.neckSet("items", JSONArray(items + c))); m.selectNeckItem(items.size)
            if (id == "breloque") onPicker("neck:motif:items.${items.size}.motif")
        } }
    }
    val hung = items.withIndex().filter { it.value.optInt("on", 0) == k + 1 }
    if (hung.isNotEmpty()) Text(tr("Sur ce pont : ") + hung.joinToString(", ") { "${it.index + 1} · ${itemLabel(it.value.optString("type")).lowercase()}" }, color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip(tr("Déplacer aux flèches"), m.tool == "deplacer") { m.tool = "deplacer"; m.selectNeckItem(k) }
        Chip(tr("Supprimer"), false) { m.edit(r.neckSet("items", removeItem(items, k))); m.selectNeckItem(-1) }
    }
    if (hung.isNotEmpty()) Text(tr("Supprimer le pont retire aussi ce qui y est accroché."), color = C.text2, fontSize = 11.sp)
}

@Composable
private fun BeadControls(m: EditorModel, cat: Catalog, p: String, o: JSONObject, onPicker: (String) -> Unit) {
    val r = m.ring
    BeadRow(tr("Perle"), cat, o.optString("gem", "perle")) { onPicker("neck:bead:$p.gem") }
    Chips(cat.neck.shapes.map { it.id to it.label.substringBefore(" (") }, o.optString("shape", "ronde")) { m.edit(r.neckSet("$p.shape", it)) }
    ValueSlider(tr("Ø de la perle"), o.optDouble("d", 6.0), 2.0..20.0, "mm", 1, step = 0.5) { m.edit(r.neckSet("$p.d", it)) }
}

@Composable
private fun MotifControls(m: EditorModel, cat: Catalog, p: String, o: JSONObject, onPicker: (String) -> Unit) {
    val mo = cat.motif(o.optString("motif", "libellule")); val ctx = LocalContext.current
    PickRow(tr("Motif"), mo.label, Thumbs.get(ctx, "motifs", mo.id)) { onPicker("neck:motif:$p.motif") }
    ValueSlider(tr("Taille"), o.optDouble("size", 14.0), 6.0..40.0, "mm", 0, step = 1.0) { m.edit(m.ring.neckSet("$p.size", it)) }
}

/** Outil Déplacer sur un collier : la pièce centrale ou un élément glissé le long de sa chaîne et descendu d'aplomb ; un pont glissé et courbé. */
@Composable
internal fun NeckMovePanel(m: EditorModel) {
    val target = m.moveTarget
    val items = (m.ring.neckAt("items") as? JSONArray)?.objects() ?: emptyList()
    val k = target?.removePrefix("neckItem")?.toIntOrNull()?.minus(1) ?: -1
    val o = if (target == "neckFocal") (m.ring.neckAt("focal") as? JSONObject ?: JSONObject()) else items.getOrNull(k)
    val type = if (target == "neckFocal") "focal" else o?.optString("type") ?: ""
    SelBar(m, when {
        target == null -> tr("Touchez la pièce centrale, un élément ou un pont")
        type == "pont" -> tr("Flèche rouge : faire glisser le pont · verte : sa courbure")
        else -> tr("Flèche rouge : le long de la chaîne · verte : plus haut ou plus bas (la pièce pend toujours d’aplomb)")
    })
    if (items.isNotEmpty() || m.ring.neckStr("focal.type", "aucun") != "aucun") androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(bottom = 6.dp)) {
        if (m.ring.at("necklace.mode") != "libre" && m.ring.neckStr("focal.type", "aucun") != "aucun") Chip(tr("Pièce centrale"), target == "neckFocal") { m.selectNeckItem(-1); m.selectTags = listOf("focal"); m.selectName = tr("Pièce centrale"); m.moveTarget = "neckFocal" }
        items.forEachIndexed { i, x -> Chip("${i + 1} · ${itemLabel(x.optString("type"))}", target == "neckItem${i + 1}") { m.selectNeckItem(i) } }
    }
    if (target == null || o == null) { if (items.isEmpty() && m.ring.at("necklace.mode") == "libre") Text(tr("Ajoutez d’abord des éléments (étape 2)."), color = C.text2, fontSize = 12.sp); return }
    val p = if (target == "neckFocal") "focal" else "items.$k"
    fun set(key: String, v: Any?) = m.edit(m.ring.neckSet("$p.$key", v))
    val rowLen = (m.ring.neckAt("rows.0.length") as? Number)?.toDouble() ?: 450.0
    val lim = rowLen / 2 - 20
    when {
        type == "pont" -> {
            for (e in listOf("a", "b")) { val end = o.optJSONObject(e) ?: continue
                if (!end.has("item")) ValueSlider(if (e == "a") tr("1er point (X)") else tr("2e point (X)"), end.optDouble("s", 0.0), -lim..lim, "mm", 1, tr("le long du rang"), step = m.step.coerceAtLeast(0.1)) { v -> m.edit(m.ring.neckSet("$p.$e", JSONObject(end.toString()).put("s", v))) } }
            ValueSlider(tr("Courbure (Y)"), o.optDouble("drop", 10.0), 0.0..150.0, "mm", 1, tr("0 = tendu"), step = m.step.coerceAtLeast(0.1)) { set("drop", it) }
        }
        o.optInt("on", 0) > 0 -> {
            ValueSlider(tr("Le long du pont (X)"), o.optDouble("t", 0.5) * 100, 3.0..97.0, "%", 0, step = 1.0) { set("t", it / 100) }
            ValueSlider(tr("Chaîne d’accroche (Y)"), o.optDouble("len", 0.0), 0.0..300.0, "mm", 1, tr("plus longue = la pièce descend"), step = m.step.coerceAtLeast(0.1)) { set("len", it) }
        }
        else -> {
            val (off, _) = m.transformOf(target)
            val isChain = type == "chaine"
            ValueSlider(tr("Le long du rang (X)"), off[0], -lim..lim, "mm", 1, tr("0 = milieu devant"), step = m.step.coerceAtLeast(0.1)) { m.setTransform(target, listOf(it, off[1], 0.0), null) }
            ValueSlider(if (isChain) tr("Longueur de la chaîne (Y)") else tr("Chaîne d’accroche (Y)"), -off[1], (if (isChain) 5.0 else 0.0)..300.0, "mm", 1, tr("plus longue = la pièce descend"), step = m.step.coerceAtLeast(0.1)) { m.setTransform(target, listOf(off[0], -it, 0.0), null) }
            if (type in listOf("cabochon", "breloque", "focal", "barrette") && o.optString("cut") != "briolette") TurnChips(o) { set("turn", it) }
        }
    }
    Label(tr("Pas des flèches")); Chips(listOf("0.1", "0.5", "1.0", "5.0").map { it to it.replace('.', ',').removeSuffix(",0") + tr(" mm") }, m.step.toString()) { m.step = it.toDouble() }
    Text(tr("Un collier pend : la pesanteur tient chaque pièce d’aplomb sous son accroche, rien ne penche. Toutes les valeurs se tapent aussi au clavier (touchez le nombre)."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
}

/** Liste des perles de pierre (perlerie) : pastille de couleur, nom. */
@Composable
internal fun BeadPickerScreen(cat: Catalog, current: String, onBack: () -> Unit, onPick: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Perle de pierre"), tr("{0} pierres", cat.neck.beads.size), onBack)
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
            cat.neck.beads.forEach { b ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(10.dp)).background(C.panel).border(1.dp, if (b.id == current) C.gold else Color(0xFF1F232A), RoundedCornerShape(10.dp))
                    .clickable { onPick(b.id) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    BeadDot(b.color, 30)
                    Text(b.label, color = C.text, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    if (b.id == current) Text("✓", color = C.gold2, fontSize = 16.sp)
                }
            }
            Gap(24)
        }
    }
}
