package fr.gemsofrod.cad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.EngineState
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.tr
import org.json.JSONArray
import org.json.JSONObject

// Boucle libre (23/12/2026, demande de Sébastien : « construire ma propre boucle d'oreille librement », avec « une oreille comme
// base de travail » et deux départs : attache déjà posée ou oreille nue). C'est l'oreille composée réduite à une seule boucle
// (cfg.ear.free, engine/src/piercing.js freeEarring) : l'attache au trou, puis des éléments posés où l'on veut, soudés par un
// fil ou réunis par des chaînes. Trois étapes : attache, éléments, finitions.

internal val Ring.isFreeEar: Boolean get() = jewel == "oreille" && at("ear.free") == true
internal val Ring.earPair: Boolean get() = isFreeEar && ear().optBoolean("pair", true)
internal val POST_BACKS = setOf("papillon", "disque", "bille")
private val WIRE_BACKS = setOf("crochet", "dormeuse")
private const val MAX_ELS = 24

internal fun JSONObject.elements(): List<JSONObject> = optJSONArray("els")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
internal fun Ring.freeEls(): List<JSONObject> = earHoles().firstOrNull()?.elements() ?: emptyList()

/** D'où une chaîne peut partir sur une boucle libre : l'attache (« trou »), ou un élément (« trou#n° »). */
internal fun Ring.freeEnds(): List<Pair<String, String>> {
    val j = earHoles().firstOrNull() ?: return emptyList(); val at = j.optString("at")
    return (if (j.optString("back") != "sans") listOf(at to tr("L’attache")) else emptyList()) + j.elements().indices.map { "$at#$it" to tr("Élément {0}", it + 1) }
}

/** Retire l'élément i : les chaînes accrochées à lui partent aussi, les numéros des suivants (liaisons, chaînes) sont recalés. */
internal fun Ring.withoutEarEl(at: String, i: Int): Ring {
    var r = this
    fun on(e: JSONObject?) = e != null && e.optString("hole") == at && e.has("el") && e.optInt("el") == i
    while (true) { val k = r.earChains().indexOfFirst { on(it.optJSONObject("a")) || on(it.optJSONObject("b")) }; if (k < 0) break; r = r.withoutEarChain(k) }
    r = r.withEarChains(r.earChains().map { c -> JSONObject(c.toString()).also { o -> listOf("a", "b").forEach { s ->
        o.optJSONObject(s)?.let { e -> if (e.optString("hole") == at && e.has("el") && e.optInt("el") > i) e.put("el", e.optInt("el") - 1) } } } })
    val els = r.earHoles().firstOrNull { it.optString("at") == at }?.elements() ?: return r
    return r.withJewel(at, "els", JSONArray(els.filterIndexed { k, _ -> k != i }.map { e -> JSONObject(e.toString()).also { o ->
        if (o.has("to") && o.optString("to") != "attache") o.optInt("to").let { t -> if (t == i) o.remove("to") else if (t > i) o.put("to", t - 1) } } }))
}

/** Soude deux éléments touchés l'un après l'autre par un fil ({ hole } sans élément : l'attache). */
internal fun Ring.withEarWire(a: JSONObject, b: JSONObject): Ring {
    val at = a.optString("hole"); if (b.optString("hole") != at) return this
    val (from, to) = if (b.has("el")) a to b else b to a
    if (!to.has("el")) return this
    val i = to.getInt("el"); val f = if (from.has("el")) from.getInt("el") else -1
    val els = earHoles().firstOrNull { it.optString("at") == at }?.elements() ?: return this
    return withJewel(at, "els", JSONArray(els.mapIndexed { k, e -> JSONObject(e.toString()).also { o ->
        if (k == i) { o.remove("link"); o.put("to", if (f < 0) "attache" else f) }
        if (k == f && o.has("to") && o.optString("to") == "$i") o.remove("to") } }))   // jamais l'un vers l'autre dans les deux sens
}

private fun halfHeight(cat: Catalog, e: JSONObject): Double {
    val s = e.optDouble("size", 2.4)
    return when (e.optString("kind", "pierre")) {
        "pierre" -> s * cat.cut(e.optString("cut", "rond")).ratio / 2 + 1.6 * e.optInt("halo", 0)
        "cadre" -> s * e.optString("shape", "rond").let { if (it == "losange") 1.4 else cat.cut(it).ratio } / 2
        "barrette" -> e.optDouble("len", 8.0) / 2
        else -> s / 2
    }
}

/** Ajoute un élément sous le dernier (une pierre va au milieu d'un cadre resté vide) ; il est déjà pris par les flèches. */
internal fun addFreeEl(m: EditorModel, cat: Catalog, kind: String) {
    val j = m.ring.earHoles().firstOrNull() ?: return; val at = j.optString("at"); val els = j.elements(); if (els.size >= MAX_ELS) return
    val o = newFreeEl(kind, els.lastOrNull { it.optString("kind") == "pierre" })
    val last = els.getOrNull(m.freeSel(at)) ?: els.lastOrNull(); val h = halfHeight(cat, o)
    var x = 0.0; var y = if (j.optString("back") in WIRE_BACKS) -(7.5 + h) else 0.0
    if (last != null) {
        val lx = last.optDouble("x", 0.0); val ly = last.optDouble("y", 0.0)
        val empty = last.optString("kind") == "cadre" && kind == "pierre" && els.none { it !== last && Math.hypot(it.optDouble("x", 0.0) - lx, it.optDouble("y", 0.0) - ly) < 1.5 }
        x = lx; y = if (empty) ly else ly - halfHeight(cat, last) - h - 1.5
        while (!empty && els.any { Math.hypot(it.optDouble("x", 0.0) - x, it.optDouble("y", 0.0) - y) < 1.5 }) x += 4.0   // jamais posé pile sur un autre
        if (y < -45) { y = ly; x = lx + 6 }
    }
    m.edit(m.ring.withJewel(at, "els", JSONArray(els + o.put("x", Math.round(x * 10) / 10.0).put("y", Math.round(y * 10) / 10.0).put("rot", 0.0))))
    m.cancelEarChain(); m.stage = 2; m.tool = "deplacer"; m.selectEarEl(at, els.size)
}

/** Change l'attache ; entre une tige et un crochet, la boucle descend sous le lobe ou remonte sur le trou. */
private fun setFreeBack(m: EditorModel, cat: Catalog, j: JSONObject, back: String) {
    val at = j.optString("at"); val els = j.elements(); val was = j.optString("back") in WIRE_BACKS; val now = back in WIRE_BACKS
    val top = els.maxByOrNull { it.optDouble("y", 0.0) }; val ty = top?.optDouble("y", 0.0) ?: 0.0
    val dy = if (top == null) 0.0 else if (now && !was && ty > -6) -(7.5 + halfHeight(cat, top)) - ty else if (was && !now) -ty else 0.0
    var r = m.ring.withJewel(at, "back", back)
    if (dy != 0.0) r = r.withJewel(at, "els", JSONArray(els.map { JSONObject(it.toString()).put("y", Math.round((it.optDouble("y", 0.0) + dy) * 10) / 10.0) }))
    m.edit(r)
}

@Composable
internal fun FreeEarringPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val j = m.ring.earHoles().firstOrNull() ?: return
    when (m.stage) {
        1 -> FreeFitPanel(m, cat, j, state)
        2 -> FreeElementsPanel(m, cat, j, state, onPicker)
        else -> EarFinishPanel(m, cat, state)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FreeAddBar(m: EditorModel, cat: Catalog) {
    val n = m.ring.freeEls().size
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).padding(10.dp)) {
        Text(tr("Ajouter à la boucle"), color = C.gold, fontSize = 13.sp)
        Row(Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (n < MAX_ELS) cat.ear.freeKinds.forEach { (id, label) -> Chip("+ $label", false) { addFreeEl(m, cat, id) } }
        }
        if (n > 0) FlowRow(Modifier.padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip(tr("+ Chaîne : touchez deux points"), m.earChainPick > 0 && !m.earWire) { m.startEarChain(-1); m.stage = 2 }
            Chip(tr("+ Fil soudé : touchez deux éléments"), m.earChainPick > 0 && m.earWire) { m.startEarWire(); m.stage = 2 }
        }
        Text(tr("Chaque élément arrive sous le précédent, déjà soudé par un fil : faites-le glisser avec les flèches."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Étape 1 : l'attache, son trou, et l'oreille qui sert de base de travail. */
@Composable
private fun FreeFitPanel(m: EditorModel, cat: Catalog, j: JSONObject, state: EngineState) {
    val r = m.ring; val at = j.optString("at"); val back = j.optString("back", "papillon")
    Label(tr("Attache")); Chips(cat.ear.freeBacks.map { it.id to it.label }, back) { setFreeBack(m, cat, j, it) }
    when (back) {
        "sans" -> Text(tr("Oreille nue : composez d’abord, l’attache se choisit ici quand vous voulez."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
        "crochet" -> ValueSlider(tr("Descente devant le lobe"), j.optDouble("drop", 4.5), 3.2..25.0, "mm", 1, step = 0.1) { m.edit(r.withJewel(at, "drop", it)) }
        "dormeuse" -> Text(tr("Le levier passe derrière le lobe, dessous, et se referme sur l’anneau."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
        else -> state.ear?.holes?.firstOrNull { it.at == at }?.let { h -> if (h.post != null) Text(tr("Tige Ø {0} × {1} mm pour {2} mm d’oreille à cet endroit", fmt(h.gauge, 1), fmt(h.post, 1), fmt(h.skin, 1)), color = C.text2, fontSize = 11.sp) }
    }
    Label(tr("Trou")); Chips(listOf("lobe1", "lobe2", "lobe3", "helix").map { it to (cat.ear.hole(it)?.label ?: it) }, at) { v ->
        // la boucle entière change de trou, ses chaînes avec elle
        if (v != at) { m.edit(r.withEarHoles(listOf(JSONObject(j.toString()).put("at", v))).withEarChains(r.earChains().map { c -> JSONObject(c.toString()).also { o -> listOf("a", "b").forEach { s -> o.optJSONObject(s)?.let { e -> if (e.has("hole")) e.put("hole", v) } } } })); m.selectEarHole(v) }
    }
    Label(tr("Oreille")); Chips(listOf("droite" to tr("Droite"), "gauche" to tr("Gauche")), r.ear().optString("side", "droite")) { m.edit(r.withEar("side", it)) }
    Toggle(tr("Montrer l’oreille"), !r.ear().optBoolean("hide"), tr("Votre base de travail : ni pesée, ni exportée")) { m.edit(r.withEar("hide", if (it) null else true)) }
    HookPanel(m, at)
}

/** Étape 2 : les éléments, un à un, puis les chaînes. */
@Composable
private fun FreeElementsPanel(m: EditorModel, cat: Catalog, j: JSONObject, state: EngineState, onPicker: (String) -> Unit) {
    val at = j.optString("at"); val chains = m.earHole == CHAINS
    EarPickBanner(m); FreeAddBar(m, cat)
    Chips(listOf("e" to tr("Éléments ({0})", m.ring.freeEls().size), "c" to tr("Chaînes ({0})", m.ring.earChains().size)), if (chains) "c" else "e") { if (it == "c") m.selectEarChain(-1) else m.selectEarHole(at) }
    if (chains) ChainsPanel(m, cat, state, onPicker) else { HookPanel(m, at); FreeEarPanel(m, cat, j, at, onPicker) }
}

/** Réglages propres à la boucle libre pour l'élément i : liaison, hauteur, copie, miroir. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FreeElTools(m: EditorModel, at: String, els: List<JSONObject>, i: Int, set: (String, Any?) -> Unit) {
    val e = els[i]
    ValueSlider(tr("Décoller de la peau"), e.optDouble("z", 0.0), 0.0..8.0, "mm", 1, tr("Pour poser un élément par-dessus un autre"), step = 0.1) { set("z", if (it == 0.0) null else it) }
    Label(tr("Soudé à"))
    val cur = if (e.optString("link") == "sans") "sans" else if (e.has("to")) e.optString("to") else ""
    Chips(listOf("" to tr("Le plus proche"), "attache" to tr("L’attache")) + els.indices.filter { it != i }.map { "$it" to tr("Élément {0}", it + 1) } + listOf("sans" to tr("Rien")), cur) { v ->
        if (v == "" || v == "sans") m.edit(m.ring.withJewel(at, "els", JSONArray(els.mapIndexed { k, x -> if (k != i) x else JSONObject(x.toString()).also { o -> o.remove("to"); if (v == "sans") o.put("link", "sans") else o.remove("link") } })))
        else m.edit(m.ring.withEarWire(JSONObject().put("hole", at).also { if (v != "attache") it.put("el", v.toInt()) }, JSONObject().put("hole", at).put("el", i)))
    }
    if (cur == "sans") Text(tr("Sans fil, l’élément doit toucher un autre élément : s’il ne tient à rien, il passe en rouge."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    if (e.optString("kind") == "motif") Toggle(tr("Motif retourné en miroir"), e.optBoolean("flip")) { set("flip", if (it) true else null) }
    if (els.size < MAX_ELS) FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        fun copy(change: (JSONObject) -> Unit) { val o = JSONObject(e.toString()); o.remove("to"); change(o); m.edit(m.ring.withJewel(at, "els", JSONArray(els + o))); m.selectEarEl(at, els.size) }
        val x = e.optDouble("x", 0.0)
        Chip(tr("Dupliquer"), false) { copy { it.put("x", x + maxOf(3.0, e.optDouble("size", 2.4) + 1)) } }
        if (Math.abs(x) >= 0.5) Chip(tr("Dupliquer en symétrie"), false) { copy { it.put("x", -x).put("rot", -e.optDouble("rot", 0.0)); if (e.optString("kind") == "motif") { if (e.optBoolean("flip")) it.remove("flip") else it.put("flip", true) } } }
    }
}

/** Finitions : la paire (2e boucle en miroir) et l'oreille masquée. */
@Composable
internal fun FreePairOptions(m: EditorModel) {
    val r = m.ring
    Toggle(tr("Montrer l’oreille"), !r.ear().optBoolean("hide"), tr("Votre base de travail : ni pesée, ni exportée")) { m.edit(r.withEar("hide", if (it) null else true)) }
    Toggle(tr("Faire la paire"), r.earPair, tr("La 2e boucle est le miroir de la 1re : fichier de fonte, poids et prix comptent les deux")) { m.edit(r.withEar("pair", it)) }
}
