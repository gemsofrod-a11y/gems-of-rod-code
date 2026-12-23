@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import fr.gemsofrod.cad.trName
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.Cut
import fr.gemsofrod.cad.EngineState
import fr.gemsofrod.cad.Item
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.Thumbs
import org.json.JSONArray
import org.json.JSONObject

// Oreille composée (13/12/2026, demande de Sébastien d'après une planche de perceur) : une oreille de présentation et
// ses trous, un bijou par trou, lu par le moteur (engine/src/piercing.js, cfg.ear). Chaque bijou se règle de part et
// d'autre de la peau : décor posé sur la face avant, tige qui traverse l'épaisseur réelle de l'oreille, fermoir derrière
// (poussette papillon, disque plat, bille vissée) ; un anneau passe dans le trou. Trois étapes : trous, bijoux, finitions.

/** Un trou de l'oreille : bijoux possibles et réglages de départ de chacun (calculés par le moteur, catalog.json). */
data class EarHole(val id: String, val label: String, val edge: Boolean, val fold: Boolean, val types: List<String>, val defaults: Map<String, JSONObject>)
data class EarCatalog(val holes: List<EarHole> = emptyList(), val types: List<Item> = emptyList(), val backs: List<Item> = emptyList(),
                      val skins: List<Item> = emptyList(), val sets: List<Item> = emptyList(), val start: JSONObject = JSONObject(),
                      val chains: List<Item> = emptyList(), val ends: List<Item> = emptyList(), val patterns: List<Item> = emptyList(),
                      val styles: List<Item> = emptyList(), val cuffStyles: List<Item> = emptyList(), val cuffs: Set<String> = emptySet(),
                      val custom: EarHole? = null, val freeKinds: List<Item> = emptyList(), val chainItems: List<Item> = emptyList(),
                      val freeBacks: List<Item> = emptyList(), val frameShapes: List<Item> = emptyList()) {
    /** Un trou de la planche, ou un trou percé où l'on veut (« p1 », « p2 »… : réglages de départ communs). */
    fun hole(id: String): EarHole? = holes.firstOrNull { it.id == id } ?: if (isCustomHole(id)) custom?.copy(id = id, label = tr("Trou {0}", id.drop(1))) else null
    fun jewel(at: String, type: String): JSONObject = JSONObject((hole(at)?.defaults?.get(type) ?: JSONObject().put("at", at).put("type", type)).toString()).put("at", at)
    /** Bijou posé quand on ajoute un trou : une puce, ou le seul bijou possible (la barre de l'industriel). */
    fun first(at: String): JSONObject {
        val h = hole(at) ?: return JSONObject().put("at", at).put("type", "puce")
        return jewel(at, if ("puce" in h.types) "puce" else h.types.firstOrNull() ?: "puce")
    }
    companion object {
        fun parse(o: JSONObject?): EarCatalog {
            o ?: return EarCatalog()
            fun its(k: String) = o.optJSONArray(k)?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> Item(j.getString("id"), tr(j.getString("label"))) } } } ?: emptyList()
            val holes = o.optJSONArray("holes")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { h ->
                val d = h.optJSONObject("defaults") ?: JSONObject()
                EarHole(h.getString("id"), tr(h.getString("label")), h.optBoolean("edge"), h.optBoolean("fold"),
                    h.optJSONArray("types")?.let { t -> (0 until t.length()).map { t.getString(it) } } ?: emptyList(),
                    d.keys().asSequence().associateWith { d.getJSONObject(it) })
            } } } ?: emptyList()
            val custom = o.optJSONObject("custom")?.let { c -> val d = c.optJSONObject("defaults") ?: JSONObject()
                EarHole("p0", "", false, false, c.optJSONArray("types")?.let { t -> (0 until t.length()).map { t.getString(it) } } ?: emptyList(), d.keys().asSequence().associateWith { d.getJSONObject(it) }) }
            return EarCatalog(holes, its("types"), its("backs"), its("skins"), its("sets"), o.optJSONObject("start") ?: JSONObject(),
                its("chains"), its("ends"), its("patterns"), its("styles"), its("cuffStyles"),
                o.optJSONArray("cuffs")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() } ?: emptySet(),
                custom, its("freeKinds"), its("chainItems"), its("freeBacks"), its("frameShapes"))
        }
    }
}

private const val BACK = "back:"
/** Bijoux sans fermoir derrière l'oreille (anneaux, barre, manchette) : pas de chaîne qui remonte au fermoir. */
private val NO_BACK = setOf("anneau", "clicker", "barre", "manchette")
/** Pièces qui pendent de la chaîne (comme sur le collier libre) : elles peuvent pendre au bout d'une chaîne d'accroche. */
private val HANGS = setOf("breloque", "perle-clou", "grappe", "gland", "cabochon", "medaille", "initiale", "barrette", "cadenas")
/** Trou percé où l'on veut (19/12/2026) : « p1 », « p2 »…, sa position (mm) est gardée dans le bijou (« p »). */
internal fun isCustomHole(id: String) = Regex("^p\\d+$").matches(id)
internal fun nextCustomHole(holes: List<JSONObject>): String = "p" + ((holes.mapNotNull { it.optString("at").takeIf(::isCustomHole)?.drop(1)?.toIntOrNull() }.maxOrNull() ?: 0) + 1)

/** Réglages de l'oreille (copie). */
internal fun Ring.ear(): JSONObject = json().optJSONObject("ear") ?: JSONObject()
internal fun Ring.earHoles(): List<JSONObject> = ear().optJSONArray("holes")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
internal fun Ring.withEar(key: String, v: Any?): Ring { val e = ear(); if (v == null) e.remove(key) else e.put(key, v); return with("ear", e) }
internal fun Ring.withEarHoles(list: List<JSONObject>): Ring = withEar("holes", JSONArray(list))
/** Chaînes posées une à une (d'un bijou à un autre, ou qui pendent d'un bijou). */
internal fun Ring.earChains(): List<JSONObject> = ear().optJSONArray("chains")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
internal fun Ring.withEarChains(list: List<JSONObject>): Ring = withEar("chains", JSONArray(list))
/** Retire le bijou du trou `at` et les chaînes qui s'y accrochaient. */
internal fun Ring.withoutEarHole(at: String): Ring = withEarHoles(earHoles().filter { it.optString("at") != at }).let { r ->
    r.withEarChains(r.earChains().filter { c -> c.optJSONObject("a")?.optString("hole") != at && c.optJSONObject("b")?.optString("hole") != at }) }
/** Retire la chaîne i : les chaînes accrochées à elle partent aussi, les numéros des suivantes sont recalés. */
internal fun Ring.withoutEarChain(i: Int): Ring {
    val list = earChains(); val gone = mutableSetOf(i)
    list.forEachIndexed { k, c -> if (k > i && listOfNotNull(c.optJSONObject("a"), c.optJSONObject("b")).any { e -> e.has("chain") && e.getInt("chain") in gone }) gone += k }
    return withEarChains(list.filterIndexed { k, _ -> k !in gone }.map { c -> JSONObject(c.toString()).also { o ->
        listOf("a", "b").forEach { s -> o.optJSONObject(s)?.let { e -> if (e.has("chain")) e.put("chain", e.getInt("chain") - gone.count { it < e.getInt("chain") }) } } } })
}
internal fun Ring.withEarChain(i: Int, key: String, v: Any?): Ring = withEarChains(earChains().mapIndexed { k, c ->
    if (k != i) c else JSONObject(c.toString()).also { if (v == null) it.remove(key) else it.put(key, v) } })
/** Copie avec le bijou du trou `at` modifié (clé → valeur, null retire la clé). */
internal fun Ring.withJewel(at: String, key: String, v: Any?): Ring = withEarHoles(earHoles().map { j ->
    if (j.optString("at") != at) j else JSONObject(j.toString()).also { if (v == null) it.remove(key) else it.put(key, v) } })

/** Panneau de l'étape en cours pour une oreille. */
@Composable
internal fun EarPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    if (m.ring.isFreeEar) { FreeEarringPanel(m, cat, state, onPicker); return }
    when (m.stage) {
        1 -> HolesPanel(m, cat)
        2 -> JewelsPanel(m, cat, state, onPicker)
        else -> EarFinishPanel(m, cat, state)
    }
}

// ---------------- Palette « Ajouter sur l'oreille » ----------------

/** Réglages de départ d'un élément de création libre (pierre, bille, perle, motif, barrette, pampille). */
internal fun newFreeEl(kind: String, last: JSONObject?): JSONObject {
    val o = JSONObject().put("kind", kind)
    when (kind) {
        "pierre" -> o.put("gem", last?.optString("gem", "diamant") ?: "diamant").put("cut", "rond").put("size", 2.4)
        "bille" -> o.put("size", 1.8); "perle" -> o.put("bead", "perle").put("size", 4.0)
        "cadre" -> o.put("shape", "rond").put("size", 12.0).put("wire", 0.9)
        "motif" -> o.put("motif", "feuille").put("size", 6.0); "barrette" -> o.put("len", 8.0).put("size", 1.2)
        else -> o.put("size", 1.6).put("chain", "fine").put("len", 15.0).put("end", "perle").put("endBead", "perle").put("endSize", 3.0)
    }
    return o
}

/**
 * Ajoute un élément choisi dans la palette (20/12/2026, demande de Sébastien : « créer la boucle directement sur l'oreille,
 * en plein centre, des éléments que je choisis dans une liste, et les placer comme j'ai envie ») : il apparaît au centre de
 * l'oreille, déjà pris par les flèches de l'outil Déplacer. Si une création libre est ouverte, il s'y ajoute (relié par
 * un fil) ; sinon une nouvelle boucle naît là, sur un trou percé au centre qui se déplace avec elle.
 */
internal fun addEarElement(m: EditorModel, cat: Catalog, kind: String) {
    val r = m.ring; val holes = r.earHoles()
    val target = holes.firstOrNull { it.optString("at") == m.earHole && it.optString("type") == "libre" }
    if (target != null) {
        val at = target.optString("at"); val els = target.optJSONArray("els")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
        val o = newFreeEl(kind, els.lastOrNull()).put("c", els.count { it.has("c") && !it.has("x") } + 1)
        m.edit(r.withJewel(at, "els", JSONArray(els + o)))
        m.earHole = at; m.tool = "deplacer"; m.selectTags = listOf("trou:$at:e${els.size}"); m.selectName = tr("Élément {0}", els.size + 1); m.moveTarget = "earE:$at:${els.size}"
    } else {
        val id = nextCustomHole(holes)
        val j = cat.ear.jewel(id, "libre").put("p", "centre").put("rot", 0.0).put("els", JSONArray(listOf(newFreeEl(kind, null))))
        if (!j.has("back")) j.put("back", "disque")
        m.edit(r.withEarHoles(holes + j))
        m.selectEarHole(id); m.tool = "deplacer"; m.selectTags = listOf("trou:$id"); m.selectName = cat.ear.hole(id)?.label ?: id; m.moveTarget = "earJ:$id"
    }
    m.earPierce = false; m.cancelEarChain(); m.stage = 2
}

@Composable
private fun EarAddBar(m: EditorModel, cat: Catalog) {
    val holes = m.ring.earHoles()
    val target = holes.firstOrNull { it.optString("at") == m.earHole && it.optString("type") == "libre" }?.optString("at")
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).padding(10.dp)) {
        Text(if (target != null) tr("Ajouter à « {0} »", cat.ear.hole(target)?.label ?: target) else tr("Ajouter sur l’oreille"), color = C.gold, fontSize = 13.sp)
        Row(Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            cat.ear.freeKinds.forEach { (id, label) -> Chip("+ $label", false) { addEarElement(m, cat, id) } }
            Chip(if (m.earChainPick > 0 && m.earChainFor < 0) tr("Touchez les deux points…") else tr("+ Chaîne"), m.earChainPick > 0 && m.earChainFor < 0) { m.startEarChain(-1); m.stage = 2 }
            if (target != null) Chip(tr("Nouvelle boucle"), false) { m.selectEarHole("") }
        }
        Text(if (target != null) tr("Chaque élément apparaît au centre de l’oreille, relié à la boucle : faites-le glisser avec les flèches.")
             else tr("L’élément apparaît au centre de l’oreille : faites-le glisser avec les flèches, puis ajoutez les suivants, ils s’y relient."),
             color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

// ---------------- Étape 1 : trous ----------------

@Composable
private fun HolesPanel(m: EditorModel, cat: Catalog) {
    val r = m.ring; val used = r.earHoles().map { it.optString("at") }.toSet()
    EarAddBar(m, cat)
    Text(tr("Choisissez les trous percés, autant que vous voulez. Chaque trou reçoit son bijou à l’étape suivante. Les points gris sur l’oreille sont les trous libres : touchez-en un pour l’ajouter."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
    Label(tr("Oreille"))
    Chips(listOf("droite" to tr("Droite"), "gauche" to tr("Gauche")), r.ear().optString("side", "droite")) { m.edit(r.withEar("side", it)) }
    Label(tr("Trous percés ({0})", used.size))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        cat.ear.holes.forEach { h ->
            Chip(h.label, h.id in used) {
                val list = r.earHoles()
                m.edit(if (h.id in used) r.withoutEarHole(h.id) else r.withEarHoles(list + cat.ear.first(h.id)))
                if (h.id !in used) m.earHole = h.id
            }
        }
    }
    Label(tr("Percer où vous voulez"))
    Row { Chip(if (m.earPierce) tr("Touchez l’oreille à l’endroit voulu…") else tr("+ Percer ici"), m.earPierce) { m.earPierce = !m.earPierce; if (m.earPierce) m.cancelEarChain() } }
    Text(tr("Touchez ensuite n’importe quel point de l’oreille : un trou s’y perce, avec une puce pour commencer. Outil Déplacer pour le faire glisser au doigt."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    val mine = r.earHoles().map { it.optString("at") }.filter(::isCustomHole)
    if (mine.isNotEmpty()) FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        mine.forEach { id -> Chip("✕ " + (cat.ear.hole(id)?.label ?: id), true) { m.edit(r.withoutEarHole(id)) } }
    }
    Text(tr("Lobe, 2e et 3e trou : tige de 0,8 mm et poussette. Cartilage : tige de 1,2 mm et disque plat, comme chez les perceurs."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
    Text(tr("Les manchettes se posent sans trou : elles enserrent le rebord de l’oreille."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
}

// ---------------- Étape 2 : un bijou par trou ----------------

@Composable
private fun JewelsPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val holes = r.earHoles()
    EarAddBar(m, cat)
    if (holes.isEmpty()) { Text(tr("Aucun trou choisi : ajoutez-en à l’étape Trous."), color = C.text2, fontSize = 12.sp); return }
    val chainsOn = m.earHole == CHAINS
    val at = holes.map { it.optString("at") }.let { l -> if (m.earHole in l) m.earHole else l.first() }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            holes.forEach { j -> val id = j.optString("at"); Chip(cat.ear.hole(id)?.label ?: id, !chainsOn && id == at) { m.selectEarHole(id) } }
            Chip(tr("Chaînes ({0})", r.earChains().size), chainsOn) { m.selectEarChain(-1) }
        }
    }
    if (chainsOn) { ChainsPanel(m, cat, state, onPicker); return }
    val j = holes.first { it.optString("at") == at }; val hole = cat.ear.hole(at)
    val type = j.optString("type", "puce")
    fun set(key: String, v: Any?) = m.edit(r.withJewel(at, key, v))
    fun num(key: String, def: Double) = if (j.has(key)) j.optDouble(key, def) else def
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Bijou du trou « {0} »", hole?.label ?: at), color = C.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.Delete, tr("Retirer ce bijou"), tint = C.text2, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { m.edit(r.withoutEarHole(at)) }.padding(6.dp))
    }
    HookPanel(m, at)
    Label(tr("Bijou"))
    Chips((hole?.types ?: listOf(type)).map { it to cat.label(cat.ear.types, it) }, type) { t ->
        // un autre bijou repart de ses réglages de départ, en gardant la pierre, le métal et le fermoir choisis
        val n = cat.ear.jewel(at, t); listOf("gem", "metal", "back").forEach { k -> if (j.has(k) && k != "back" || (k == "back" && j.has(k) && t !in listOf("anneau", "clicker", "barre"))) n.put(k, j.get(k)) }
        m.edit(r.withEarHoles(holes.map { if (it.optString("at") == at) n else it }))
    }
    val ctx = LocalContext.current
    @Composable fun gemRow(label: String, key: String, def: String) { val g = cat.gem(j.optString(key, def)); PickRow(label, g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:$at.$key") } }
    @Composable fun cutRow(label: String, key: String, def: String) { val c = cat.cut(j.optString(key, def)); PickRow(label, c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("ear:cut:$at.$key") } }
    when (type) {
        "puce" -> {
            Text(tr("Pierre sertie posée sur la peau, tige au travers de l’oreille, fermoir derrière."), color = C.text2, fontSize = 12.sp)
            if (j.optString("set") != "bille") { gemRow(tr("Pierre"), "gem", "diamant"); cutRow(tr("Taille"), "cut", "rond") }
            EarSetting(cat, j, cat.cut(j.optString("cut", "rond")), withBall = true, pickHaloGem = { onPicker("ear:gem:$at.haloGem") }) { k, v -> set(k, v) }
            ValueSlider(if (j.optString("set") == "bille") tr("Diamètre de la bille") else tr("Taille de la pierre"), num("size", 3.0), 1.5..8.0, "mm", 1, step = 0.1) { set("size", it) }
        }
        "grappe" -> {
            gemRow(tr("Pierre du cœur"), "gem", "saphir")
            ValueSlider(tr("Pierre du cœur"), num("size", 2.8), 1.5..5.0, "mm", 1, step = 0.1) { set("size", it) }
            gemRow(tr("Pierres des pétales"), "petalGem", "diamant")
            ValueSlider(tr("Pétales"), num("petal", 2.1), 1.2..4.0, "mm", 1, step = 0.1) { set("petal", it) }
            ValueSlider(tr("Nombre de pétales"), num("n", 6.0), 5.0..8.0, "", 0, step = 1.0) { set("n", it.toInt()) }
        }
        "eventail" -> {
            gemRow(tr("Pierre"), "gem", "diamant"); cutRow(tr("Taille"), "cut", "marquise")
            ValueSlider(tr("Nombre de pierres"), num("n", 5.0), 3.0..7.0, "", 0, step = 1.0) { set("n", it.toInt()) }
            ValueSlider(tr("Largeur des pierres"), num("size", 1.55), 1.0..3.0, "mm", 2) { set("size", it) }
            ValueSlider(tr("Ouverture de l’éventail"), num("spread", 88.0), 40.0..160.0, "°", 0, step = 1.0) { set("spread", it) }
        }
        "grimpeur" -> {
            Text(tr("Les pierres montent le long du bourrelet (hélix, anthélix) en suivant son sommet ; la première est sur le trou."), color = C.text2, fontSize = 12.sp)
            gemRow(tr("Pierre"), "gem", "diamant")
            ValueSlider(tr("Nombre de pierres"), num("n", 5.0), 3.0..9.0, "", 0, step = 1.0) { set("n", it.toInt()) }
            ValueSlider(tr("Longueur"), num("len", 12.0), 5.0..22.0, "mm", 1, step = 0.5) { set("len", it) }
            ValueSlider(tr("Pierre du milieu"), num("size", 2.6), 1.2..4.0, "mm", 1, step = 0.1) { set("size", it) }
            ValueSlider(tr("Pierres des bouts"), num("small", 1.6), 1.0..3.0, "mm", 1, step = 0.1) { set("small", it) }
            ValueSlider(tr("Direction"), num("dir", -96.0), -180.0..180.0, "°", 0, step = 1.0) { set("dir", it) }
            Label(tr("Taille de la pierre du milieu"))
            Chips(listOf("" to tr("Comme les autres"), "poire" to cat.cut("poire").label, "marquise" to cat.cut("marquise").label, "ovale" to cat.cut("ovale").label), j.optString("middle", "")) { set("middle", it.ifEmpty { null }) }
        }
        "pendant" -> {
            gemRow(tr("Pierre du haut"), "gem", "diamant")
            ValueSlider(tr("Pierre du haut"), num("size", 2.0), 1.2..4.0, "mm", 1, step = 0.1) { set("size", it) }
            gemRow(tr("Pierre qui pend"), "dropGem", "diamant"); cutRow(tr("Taille de la pierre qui pend"), "drop", "marquise")
            ValueSlider(tr("Largeur de la pierre qui pend"), num("dropSize", 2.2), 1.2..5.0, "mm", 1, step = 0.1) { set("dropSize", it) }
        }
        "anneau", "clicker" -> {
            Text(if (hole?.fold == true) tr("Le trou traverse un pli du cartilage : l’anneau passe dans le pli et pend devant l’oreille.") else tr("L’anneau passe dans le trou et enjambe le bord de l’oreille."), color = C.text2, fontSize = 12.sp)
            val wire = num("wire", 1.0); val R = num("R", 4.0)
            ValueSlider(tr("Diamètre intérieur"), 2 * (R - wire / 2), 3.0..20.0, "mm", 1, step = 0.1, hint = state.ear?.holes?.firstOrNull { it.at == at }?.takeIf { it.fitted }?.let { tr("Agrandi à {0} mm pour ne toucher la peau qu’au trou", fmt(it.inner ?: 0.0, 1)) }) { set("R", it / 2 + wire / 2) }
            ValueSlider(tr("Épaisseur du fil"), wire, 0.8..2.0, "mm", 1, step = 0.1) { set("wire", it); set("R", R - wire / 2 + it / 2) }
            if (hole?.fold != true) ValueSlider(tr("Inclinaison vers l’oreille"), num("tilt", 45.0), 0.0..85.0, "°", 0, step = 1.0) { set("tilt", it) }
            ValueSlider(tr("Pierres serties sur l’anneau"), num("stones", 0.0), 0.0..15.0, "", 0, step = 1.0) { set("stones", it.toInt()) }
            if (num("stones", 0.0) > 0) gemRow(tr("Pierre"), "gem", "diamant")
            if (type == "anneau") Toggle(tr("Anneau torsadé"), j.optBoolean("twist"), tr("Trois brins tressés")) { set("twist", it) }
            if (type == "clicker") { Label(tr("Pierre du milieu")); Chips(listOf("" to tr("Aucune"), "marquise" to cat.cut("marquise").label, "poire" to cat.cut("poire").label, "rond" to cat.cut("rond").label), j.optString("middle", "")) { set("middle", it.ifEmpty { null }) } }
        }
        "barre" -> {
            Text(tr("La barre traverse deux fois le cartilage du rebord ; ses bouts restent cachés dans le repli, seules les billes ressortent."), color = C.text2, fontSize = 12.sp)
            ValueSlider(tr("Épaisseur de la barre"), num("wire", 1.6), 1.2..2.0, "mm", 1, step = 0.1) { set("wire", it) }
            ValueSlider(tr("Diamètre des billes"), num("ball", 3.2), 2.4..4.0, "mm", 1, step = 0.1) { set("ball", it) }
        }
        "cascade" -> {
            Text(tr("Une pierre sur le trou et des chaînes qui pendent dessous, chacune terminée par une pièce."), color = C.text2, fontSize = 12.sp)
            if (j.optString("set") != "bille") { gemRow(tr("Pierre"), "gem", "diamant"); cutRow(tr("Taille"), "cut", "rond") }
            EarSetting(cat, j, cat.cut(j.optString("cut", "rond")), withBall = true, pickHaloGem = { onPicker("ear:gem:$at.haloGem") }) { k, v -> set(k, v) }
            ValueSlider(if (j.optString("set") == "bille") tr("Diamètre de la bille") else tr("Taille de la pierre"), num("size", 3.0), 1.5..8.0, "mm", 1, step = 0.1) { set("size", it) }
            Label(tr("Montage des chaînes")); Chips(cat.ear.styles.map { it.id to it.label }, j.optString("style", "barre")) { set("style", it) }
            val gland = j.optString("style") == "gland"
            ValueSlider(tr("Nombre de chaînes"), num("n", 3.0), 1.0..(if (gland) 15.0 else 9.0), "", 0, step = 1.0) { set("n", it.toInt()) }
            if (j.optString("style", "barre") == "barre") ValueSlider(tr("Largeur de la barrette"), num("spread", 4.0), 0.0..12.0, "mm", 1, step = 0.5) { set("spread", it) }
            Label(tr("Chaîne")); Chips(cat.ear.chains.map { it.id to it.label }, j.optString("chain", "fine")) { set("chain", it) }
            ValueSlider(tr("Grosseur de la chaîne"), j.optDouble("ck", 1.0), 0.6..2.0, "×", 2, step = 0.05) { set("ck", if (it == 1.0) null else it) }
            ValueSlider(tr("Chaîne la plus courte"), num("len", 14.0), 3.0..50.0, "mm", 0, step = 1.0) { set("len", it) }
            Label(tr("Longueurs")); Chips(cat.ear.patterns.map { it.id to it.label }, j.optString("pattern", "degrade")) { set("pattern", it) }
            if (j.optString("pattern", "degrade") != "egal") ValueSlider(tr("Écart de longueur"), num("step", 6.0), 1.0..20.0, "mm", 0, step = 1.0) { set("step", it) }
            if (!gland) BeadsOn(cat, j, "$at.", onPicker) { k, v -> set(k, v) }
            EndOf(cat, j, "$at.", onPicker) { k, v -> set(k, v) }
        }
        "manchette" -> {
            Text(tr("Sans trou : la manchette enserre le rebord de l’oreille, devant et derrière, sans jamais toucher la peau."), color = C.text2, fontSize = 12.sp)
            ValueSlider(tr("Nombre de bandes"), num("bands", 2.0), 1.0..3.0, "", 0, step = 1.0) { set("bands", it.toInt()) }
            ValueSlider(tr("Épaisseur du fil"), num("wire", 1.1), 0.7..1.8, "mm", 1, step = 0.1) { set("wire", it) }
            Label(tr("Style")); Chips(cat.ear.cuffStyles.map { it.id to it.label }, j.optString("style", "pave")) { set("style", it) }
            if (j.optString("style", "pave") in listOf("pave", "pierre")) {
                gemRow(tr("Pierre"), "gem", "diamant")
                if (j.optString("style") == "pierre") cutRow(tr("Taille"), "cut", "rond")
                ValueSlider(tr("Taille des pierres"), num("size", 1.3), 0.8..3.0, "mm", 1, step = 0.1) { set("size", it) }
            }
            Text(tr("Des chaînes peuvent partir de la manchette : entrée « Chaînes » ci-dessus."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        "libre" -> FreeEarPanel(m, cat, j, at, onPicker)
    }
    if (type !in listOf("anneau", "clicker", "barre", "manchette")) {
        Label(tr("Fermoir derrière l’oreille")); Chips(cat.ear.backs.map { it.id to it.label }, j.optString("back", if (at.startsWith("lobe")) "papillon" else "disque")) { set("back", it) }
        state.ear?.holes?.firstOrNull { it.at == at }?.let { h -> if (h.post != null) Text(tr("Tige Ø {0} × {1} mm pour {2} mm d’oreille à cet endroit", fmt(h.gauge, 1), fmt(h.post, 1), fmt(h.skin, 1)), color = C.text2, fontSize = 11.sp) }
    }
    if (type != "barre") {
        Label(tr("Position"))
        if (type == "manchette") Text(tr("Glisser la manchette le long du rebord :"), color = C.text2, fontSize = 11.sp)
        Text(tr("Ou outil Déplacer : touchez le bijou et faites-le glisser au doigt sur l’oreille."), color = C.text2, fontSize = 11.sp)
        val key = if (isCustomHole(at)) "p" else "off"; val lim = if (isCustomHole(at)) 45.0 else 8.0
        val off = j.optJSONArray(key) ?: JSONArray(listOf(0.0, 0.0))
        ValueSlider(if (key == "p") tr("Vers l’arrière") else tr("Décaler vers l’arrière"), off.optDouble(0, 0.0).coerceIn(-lim, lim), -lim..lim, "mm", 1, step = 0.1) { set(key, JSONArray(listOf(it, off.optDouble(1, 0.0)))) }
        ValueSlider(if (key == "p") tr("Vers le haut") else tr("Décaler vers le haut"), off.optDouble(1, 0.0).coerceIn(-lim, lim), -lim..lim, "mm", 1, step = 0.1) { set(key, JSONArray(listOf(off.optDouble(0, 0.0), it))) }
        ValueSlider(tr("Tourner"), num("rot", 0.0), -180.0..180.0, "°", 0, step = 1.0) { set("rot", it) }
    }
    Label(tr("Métal de ce bijou"))
    Chips(listOf("" to tr("Comme l’oreille")) + cat.metals.map { it.id to it.label }, j.optString("metal", "")) { set("metal", it.ifEmpty { null }) }
}

internal const val CHAINS = "#chaines"

/** Perles enfilées sur une chaîne (nombre, pierre, diamètre). `path` = préfixe du chemin pour le choix de la perle. */
@Composable
internal fun BeadsOn(cat: Catalog, j: JSONObject, path: String, onPicker: (String) -> Unit, set: (String, Any?) -> Unit) {
    val n = j.optInt("beads", 0)
    ValueSlider(tr("Perles enfilées"), n.toDouble(), 0.0..12.0, "", 0, step = 1.0) { set("beads", it.toInt()) }
    if (n > 0) {
        val b = cat.neck.bead(j.optString("beadGem", "perle"))
        PickRow(tr("Perle"), b.label, null) { onPicker("ear:bead:${path}beadGem") }
        ValueSlider(tr("Diamètre des perles"), j.optDouble("beadD", 2.5), 1.5..6.0, "mm", 1, step = 0.1) { set("beadD", it) }
    }
}

/** Pièce au bout d'une chaîne qui pend : perle, pierre ou goutte sertie, bille, étoile, croissant, cœur. */
@Composable
internal fun EndOf(cat: Catalog, j: JSONObject, path: String, onPicker: (String) -> Unit, set: (String, Any?) -> Unit) {
    val ctx = LocalContext.current; val end = j.optString("end", "")
    Label(tr("Au bout de la chaîne")); Chips(cat.ear.ends.map { it.id to it.label }, end) { set("end", it) }
    when (end) {
        "perle" -> { val b = cat.neck.bead(j.optString("endBead", "perle")); PickRow(tr("Perle"), b.label, null) { onPicker("ear:bead:${path}endBead") } }
        "pierre", "goutte" -> {
            val g = cat.gem(j.optString("endGem", "diamant")); PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:${path}endGem") }
            if (end == "pierre") { val c = cat.cut(j.optString("endCut", "rond")); PickRow(tr("Taille"), c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("ear:cut:${path}endCut") } }
        }
    }
    if (end.isNotEmpty()) ValueSlider(tr("Taille de la pièce"), j.optDouble("endSize", 3.0), 1.5..10.0, "mm", 1, step = 0.1) { set("endSize", it) }
}

/** Bandeau du choix des deux points d'une chaîne (comme le pont du collier libre), par-dessus les réglages. */
@Composable
internal fun EarPickBanner(m: EditorModel) {
    if (m.earChainPick == 0) return
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(14.dp)).background(C.gold.copy(alpha = 0.14f)).padding(12.dp)) {
        Text(if (m.earChainPick == 1) tr("Chaîne · 1er point") else tr("Chaîne · 2e point"), color = C.gold, fontSize = 15.sp)
        Text(if (m.earChainPick == 1) tr("Touchez sur l’oreille où la chaîne part : un bijou, un élément d’une création libre ou une autre chaîne.")
             else tr("Touchez où elle arrive : elle se tend entre les deux points. Touchez la peau nue pour une chaîne qui pend jusque-là."), color = C.text2, fontSize = 12.5.sp)
        Row(Modifier.padding(top = 8.dp)) { Chip(tr("Annuler"), false) { m.cancelEarChain() } }
    }
}

/**
 * Chaînes posées une à une (comme le collier libre, 19/12/2026) : tendues entre deux points touchés sur l'oreille — un bijou,
 * un élément d'une création libre ou une autre chaîne — ou qui pendent ; des éléments s'accrochent où l'on veut le long
 * (perle enfilée, pierre sertie, pampille, breloque).
 */
@Composable
internal fun ChainsPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val chains = r.earChains(); val holes = r.earHoles().map { it.optString("at") }
    // boucle libre : une chaîne part d'un élément (« trou#n° ») ou de l'attache ; sinon d'un bijou
    val free = r.isFreeEar
    val named = if (free) r.freeEnds() else holes.map { it to (cat.ear.hole(it)?.label ?: it) }
    fun end(id: String): JSONObject = JSONObject().put("hole", id.substringBefore('#')).also { o -> if ('#' in id) o.put("el", id.substringAfter('#').toInt()) }
    fun idOf(o: JSONObject?): String = (o?.optString("hole") ?: "") + (if (o?.has("el") == true) "#${o.optInt("el")}" else "")
    // bijoux à fermoir derrière l'oreille : une chaîne peut passer sous le lobe et remonter à leur fermoir
    val backed = r.earHoles().filter { it.optString("type") !in NO_BACK && (!free || it.optString("back") in POST_BACKS) }.map { it.optString("at") }
    val ctx = LocalContext.current
    fun put(list: List<JSONObject>) = m.edit(r.withEarChains(list))
    EarPickBanner(m)
    if (!free) Text(tr("Comme sur le collier libre : touchez deux points de l’oreille (un bijou, un élément ou une autre chaîne) et la chaîne se tend entre les deux, ou passe sous le lobe jusqu’au fermoir ; posez ensuite le long les mêmes pièces que sur le collier : perles, pierres serties, breloques, médailles, initiales, glands…"), color = C.text2, fontSize = 12.sp)
    chains.forEachIndexed { i, c ->
        val on = m.earChain == i
        fun set(key: String, v: Any?) = m.edit(r.withEarChain(i, key, v))
        val a = idOf(c.optJSONObject("a")); val bObj = c.optJSONObject("b"); val b = idOf(bObj)
        val bBack = bObj?.optBoolean("back") == true
        val info = state.ear?.chains?.firstOrNull { it.i == i }
        val items = c.optJSONArray("items")?.let { arr -> (0 until arr.length()).map { arr.getJSONObject(it) } } ?: emptyList()
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).padding(10.dp)) {
            Row(Modifier.fillMaxWidth().clickable { m.selectEarChain(if (on) -1 else i) }, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Chaîne {0}", i + 1), color = C.text, fontSize = 14.sp)
                    val from = info?.aLabel?.ifEmpty { null } ?: cat.ear.hole(a)?.label
                    val to = if (bObj == null) tr("pend librement") else info?.bLabel?.ifEmpty { null } ?: cat.ear.hole(b)?.label
                    Text(listOfNotNull(from, to, info?.let { tr("{0} mm", fmt(it.len, 0)) }, if (items.isNotEmpty()) tr("{0} élément(s)", items.size) else null).joinToString(" → "), color = C.text2, fontSize = 11.5.sp)
                }
                Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { m.edit(r.withoutEarChain(i)); m.selectEarChain(-1) }.padding(4.dp))
            }
            if (info?.missing == true) Text(tr("Un des deux points a été retiré : touchez-en un autre."), color = C.err, fontSize = 11.5.sp)
            if (info?.far == true) Text(tr("Trop loin du bord : la chaîne ne peut pas passer sous l’oreille. Partez d’un trou du lobe."), color = C.err, fontSize = 11.5.sp)
            if (!on) return@Column
            Row(Modifier.padding(top = 4.dp)) { Chip(if (m.earChainPick > 0 && m.earChainFor == i) tr("Touchez les deux points…") else tr("Choisir à nouveau les deux points"), m.earChainPick > 0 && m.earChainFor == i) { m.startEarChain(i) } }
            Label(tr("Part de")); Chips(named, a) { set("a", end(it)) }
            Label(tr("Va jusqu’à"))
            Chips(listOf("" to tr("Pend librement")) + named.filter { it.first != a } + (if (free) backed.map { it to tr("L’attache") } else named.filter { it.first in backed }).map { (id, l) -> "$BACK$id" to tr("{0} : derrière, au fermoir", l) },
                if (bBack) "$BACK$b" else b) { v -> set("b", when { v.isEmpty() -> null; v.startsWith(BACK) -> JSONObject().put("hole", v.removePrefix(BACK)).put("back", true); else -> end(v) }) }
            if (bBack) Text(tr("La chaîne part devant, passe sous le lobe et remonte derrière jusqu’au fermoir : une boucle soudée sous le fermoir la tient."), color = C.text2, fontSize = 11.5.sp)
            Label(tr("Chaîne")); Chips(cat.ear.chains.map { it.id to it.label }, c.optString("chain", "fine")) { set("chain", it) }
            ValueSlider(tr("Grosseur de la chaîne"), c.optDouble("ck", 1.0), 0.6..2.0, "×", 2, step = 0.05) { set("ck", if (it == 1.0) null else it) }
            if (bObj != null) {
                ValueSlider(if (bBack) tr("Creux sous le lobe") else tr("Creux de la chaîne"), c.optDouble("drop", if (bBack) 4.0 else 6.0), (if (bBack) 1.0 else 0.0)..25.0, "mm", 1, step = 0.5) { set("drop", it) }
                ValueSlider(tr("Nombre de brins"), c.optDouble("strands", 1.0), 1.0..3.0, "", 0, step = 1.0) { set("strands", it.toInt()) }
                if (c.optInt("strands", 1) > 1) ValueSlider(tr("Écart entre les brins"), c.optDouble("gap", 3.0), 1.0..10.0, "mm", 1, step = 0.5) { set("gap", it) }
            } else ValueSlider(tr("Longueur"), c.optDouble("len", 20.0), 3.0..70.0, "mm", 0, step = 1.0) { set("len", it) }
            BeadsOn(cat, c, "$CHAINS.$i.", onPicker) { k, v -> set(k, v) }
            if (bObj == null) EndOf(cat, c, "$CHAINS.$i.", onPicker) { k, v -> set(k, v) }
            // éléments posés le long de la chaîne
            Label(tr("Éléments sur la chaîne ({0})", items.size))
            fun putItems(list: List<JSONObject>) = set("items", JSONArray(list))
            items.forEachIndexed { k, it ->
                fun setIt(key: String, v: Any?) = putItems(items.mapIndexed { q, x -> if (q != k) x else JSONObject(x.toString()).also { o -> if (v == null) o.remove(key) else o.put(key, v) } })
                val kind = it.optString("kind", "perle"); val path = "$CHAINS.$i.items.$k."
                Column(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(10.dp)).background(C.panel).padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(cat.label(cat.ear.chainItems, kind), color = C.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { putItems(items.filterIndexed { q, _ -> q != k }) }.padding(4.dp))
                    }
                    ValueSlider(tr("Position sur la chaîne"), it.optDouble("t", 0.5) * 100, 3.0..97.0, "%", 0, step = 1.0) { v -> setIt("t", v / 100) }
                    when (kind) {
                        "perle" -> { val bd = cat.neck.bead(it.optString("bead", "perle")); PickRow(tr("Perle"), bd.label, null) { onPicker("ear:bead:${path}bead") }
                            ValueSlider(tr("Diamètre"), it.optDouble("size", 3.0), 1.5..8.0, "mm", 1, step = 0.1) { v -> setIt("size", v) } }
                        "station" -> { val g = cat.gem(it.optString("gem", "diamant")); val cu = cat.cut(it.optString("cut", "rond"))
                            PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:${path}gem") }
                            PickRow(tr("Taille"), cu.label, Thumbs.get(ctx, "cuts", cu.id)) { onPicker("ear:cut:${path}cut") }
                            ValueSlider(tr("Taille de la pierre"), it.optDouble("size", 3.0), 1.5..8.0, "mm", 1, step = 0.1) { v -> setIt("size", v) } }
                        "pampille" -> { ValueSlider(tr("Longueur de la pampille"), it.optDouble("len", 12.0), 0.0..50.0, "mm", 0, step = 1.0) { v -> setIt("len", v) }
                            EndOf(cat, it, path, onPicker) { key, v -> setIt(key, v) } }
                        "breloque" -> { val mo = cat.motif(it.optString("motif", "etoile")); PickRow(tr("Motif"), mo.label, Thumbs.get(ctx, "motifs", mo.id)) { onPicker("ear:motif:${path}motif") }
                            ValueSlider(tr("Taille"), it.optDouble("size", 5.0), 2.0..14.0, "mm", 1, step = 0.1) { v -> setIt("size", v) }
                            TurnChips(it) { v -> setIt("turn", v) } }
                        "perle-clou", "grappe" -> { val bd = cat.neck.bead(it.optString("bead", "perle")); PickRow(tr("Perle"), bd.label, null) { onPicker("ear:bead:${path}bead") }
                            Label(tr("Forme")); Chips(cat.neck.shapes.map { s -> s.id to s.label.substringBefore(" (") }, it.optString("shape", "ronde")) { v -> setIt("shape", v) }
                            ValueSlider(tr("Diamètre"), it.optDouble("size", 3.0), 1.5..8.0, "mm", 1, step = 0.1) { v -> setIt("size", v) }
                            if (kind == "grappe") ValueSlider(tr("Perles dans la grappe"), it.optDouble("n", 5.0), 2.0..9.0, "", 0, step = 1.0) { v -> setIt("n", v.toInt()) } }
                        "gland" -> { ValueSlider(tr("Chaînettes"), it.optDouble("n", 7.0), 3.0..12.0, "", 0, step = 1.0) { v -> setIt("n", v.toInt()) }
                            ValueSlider(tr("Longueur des chaînettes"), it.optDouble("tl", 10.0), 4.0..30.0, "mm", 0, step = 1.0) { v -> setIt("tl", v) } }
                        "cabochon" -> { val g = cat.gem(it.optString("gem", "labradorite")); val cu = cat.cut(it.optString("cut", "cabochon-ovale"))
                            PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:${path}gem") }
                            PickRow(tr("Taille"), cu.label, Thumbs.get(ctx, "cuts", cu.id)) { onPicker("ear:cut:${path}cut") }
                            ValueSlider(tr("Largeur de la pierre"), it.optDouble("size", 4.0), 2.0..10.0, "mm", 1, step = 0.1) { v -> setIt("size", v) }
                            TurnChips(it) { v -> setIt("turn", v) } }
                        "medaille" -> { ValueSlider(tr("Diamètre"), it.optDouble("size", 7.0), 4.0..14.0, "mm", 1, step = 0.5) { v -> setIt("size", v) }
                            Label(tr("Style")); Chips(listOf("lisse" to tr("Lisse"), "rebord" to tr("À rebord"), "perle" to tr("Perlée"), "pierre" to tr("Pierre au centre")), it.optString("style", "lisse")) { v -> setIt("style", v) }
                            if (it.optString("style") == "pierre") { val g = cat.gem(it.optString("gem", "diamant")); PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:${path}gem") } } }
                        "initiale" -> { Label(tr("Lettre")); Chips(('A'..'Z').map { ch -> "$ch" to "$ch" }, it.optString("letter", "A")) { v -> setIt("letter", v) }
                            Label(tr("Police")); Chips(INITIAL_FONTS, it.optString("font", "didot")) { v -> setIt("font", v) }
                            ValueSlider(tr("Hauteur"), it.optDouble("size", 6.0), 4.0..12.0, "mm", 1, step = 0.5) { v -> setIt("size", v) } }
                        "barrette" -> { ValueSlider(tr("Longueur"), it.optDouble("size", 10.0), 4.0..20.0, "mm", 0, step = 1.0) { v -> setIt("size", v) }
                            Label(tr("Sens")); Chips(listOf("0" to tr("Verticale"), "90" to tr("Horizontale")), "${it.optInt("turn", 0)}") { v -> setIt("turn", v.toInt()) } }
                        "cadenas" -> ValueSlider(tr("Largeur"), it.optDouble("size", 5.0), 3.0..10.0, "mm", 1, step = 0.5) { v -> setIt("size", v) }
                    }
                    if (kind in HANGS) ValueSlider(tr("Chaîne d’accroche"), it.optDouble("len", 0.0), 0.0..40.0, "mm", 0, tr("0 = accroché directement à la chaîne"), step = 1.0) { v -> setIt("len", v) }
                }
            }
            FlowRow(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                val t = listOf(0.5, 0.3, 0.7, 0.2, 0.8)[items.size % 5]
                cat.ear.chainItems.forEach { (id, label) -> Chip("+ $label", false) {
                    val o = JSONObject().put("kind", id).put("t", t)
                    when (id) { "perle" -> o.put("bead", "perle").put("size", 3.0); "station" -> o.put("gem", "diamant").put("cut", "rond").put("size", 2.5)
                        "pampille" -> o.put("len", 10.0).put("end", "perle").put("endBead", "perle").put("endSize", 3.0)
                        "perle-clou" -> o.put("bead", "perle").put("shape", "goutte").put("size", 3.0).put("len", 0.0)
                        "grappe" -> o.put("bead", "perle").put("shape", "ronde").put("size", 2.4).put("n", 5).put("len", 0.0)
                        "gland" -> o.put("n", 7).put("tl", 10.0).put("len", 0.0)
                        "cabochon" -> o.put("gem", "labradorite").put("cut", "cabochon-ovale").put("size", 4.0).put("turn", 0).put("len", 0.0)
                        "medaille" -> o.put("size", 7.0).put("style", "perle").put("len", 0.0)
                        "initiale" -> o.put("letter", "A").put("font", "didot").put("size", 6.0).put("len", 0.0)
                        "barrette" -> o.put("size", 10.0).put("turn", 0).put("len", 0.0)
                        "cadenas" -> o.put("size", 5.0).put("len", 0.0)
                        else -> o.put("motif", "etoile").put("size", 5.0).put("len", 0.0).put("turn", 0) }
                    putItems(items + o) } }
            }
            Text(tr("Outil Déplacer : touchez un élément de la chaîne pour le faire glisser le long, ou allonger sa chaîne d’accroche."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            Label(tr("Métal de cette chaîne"))
            Chips(listOf("" to tr("Comme l’oreille")) + cat.metals.map { it.id to it.label }, c.optString("metal", "")) { set("metal", it.ifEmpty { null }) }
        }
    }
    if (free && named.isEmpty()) { Text(tr("Ajoutez d’abord un élément ou une attache : une chaîne s’y accroche."), color = C.text2, fontSize = 12.sp); return }
    if (holes.isEmpty()) { Text(tr("Posez d’abord des bijoux : une chaîne s’accroche à un bijou."), color = C.text2, fontSize = 12.sp); return }
    FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Chip(if (m.earChainPick > 0 && m.earChainFor < 0) tr("Touchez les deux points…") else tr("+ Chaîne : touchez deux points"), m.earChainPick > 0 && m.earChainFor < 0) { m.startEarChain(-1) }
        if (holes.size >= 2) Chip(tr("+ Chaîne entre deux bijoux"), false) {
            val a = holes[0]; val b = holes.firstOrNull { it != a && it.startsWith("lobe") } ?: holes[1]
            put(chains + JSONObject().put("a", JSONObject().put("hole", a)).put("b", JSONObject().put("hole", b)).put("chain", "fine").put("drop", 5.0)); m.selectEarChain(chains.size)
        }
        Chip(tr("+ Chaîne qui pend"), false) {
            put(chains + JSONObject().put("a", end(named.last().first)).put("chain", "fine").put("len", 20.0).put("end", "perle").put("endBead", "perle").put("endSize", 3.0)); m.selectEarChain(chains.size)
        }
        if (backed.isNotEmpty()) Chip(tr("+ Chaîne sous le lobe"), false) {
            val h = backed.firstOrNull { it.startsWith("lobe") } ?: backed.first()
            put(chains + JSONObject().put("a", JSONObject().put("hole", h)).put("b", JSONObject().put("hole", h).put("back", true)).put("chain", "fine").put("drop", 4.0)); m.selectEarChain(chains.size)
        }
    }
    if (!free) Text(tr("Une chaîne repose sur la peau là où elle passe devant l’oreille, jamais dedans. Le rapport donne la longueur de chaque chaîne à couper."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
}

/**
 * Création libre (19/12/2026, demande de Sébastien : « créer moi-même les boucles avec les éléments que je veux ») :
 * pierre, bille, perle, motif du catalogue, barrette ou pampille, posés un à un sur la peau et reliés par un fil de métal ;
 * chacun se déplace au doigt (outil Déplacer) ou aux curseurs.
 */
@Composable
internal fun FreeEarPanel(m: EditorModel, cat: Catalog, j: JSONObject, at: String, onPicker: (String) -> Unit) {
    val r = m.ring; val els = j.optJSONArray("els")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
    fun put(list: List<JSONObject>) = m.edit(r.withJewel(at, "els", JSONArray(list)))
    fun setEl(i: Int, key: String, v: Any?) = put(els.mapIndexed { k, e -> if (k != i) e else JSONObject(e.toString()).also { if (v == null) it.remove(key) else it.put(key, v) } })
    val free = r.isFreeEar; val lim = if (free) 45.0 else 25.0
    val sel = m.freeSel(at)
    if (!free) Text(tr("Composez votre boucle élément par élément : chacun se pose sur la peau, un fil de métal les relie. Le premier élément est sur le trou. Outil Déplacer : touchez un élément et faites-le glisser au doigt."), color = C.text2, fontSize = 12.sp)
    val ctx = LocalContext.current
    els.forEachIndexed { i, e ->
        val kind = e.optString("kind", "pierre"); val path = "$at.els.$i."
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).padding(10.dp)) {
            Row(Modifier.clickable(enabled = free) { if (sel == i) m.selectEarHole(at) else m.selectEarEl(at, i) }, verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Élément {0}", i + 1) + " · " + cat.label(cat.ear.freeKinds, kind), color = C.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
                if (free || els.size > 1) Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { m.edit(r.withoutEarEl(at, i)); m.selectEarHole(at) }.padding(4.dp))
            }
            // boucle libre : seul l’élément choisi est déplié
            if (free && sel != i) return@Column
            Chips(cat.ear.freeKinds.map { it.id to it.label }, kind) { setEl(i, "kind", it) }
            when (kind) {
                "pierre" -> {
                    val g = cat.gem(e.optString("gem", "diamant")); val c = cat.cut(e.optString("cut", "rond"))
                    PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:${path}gem") }
                    PickRow(tr("Taille"), c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("ear:cut:${path}cut") }
                    ValueSlider(tr("Taille de la pierre"), e.optDouble("size", 2.4), 1.0..8.0, "mm", 1, step = 0.1) { setEl(i, "size", it) }
                    EarSetting(cat, e, c, pickHaloGem = { onPicker("ear:gem:${path}haloGem") }) { k, v -> setEl(i, k, v) }
                }
                "bille" -> ValueSlider(tr("Diamètre de la bille"), e.optDouble("size", 2.0), 1.0..6.0, "mm", 1, step = 0.1) { setEl(i, "size", it) }
                "perle" -> {
                    val b = cat.neck.bead(e.optString("bead", "perle")); PickRow(tr("Perle"), b.label, null) { onPicker("ear:bead:${path}bead") }
                    ValueSlider(tr("Diamètre"), e.optDouble("size", 4.0), 2.0..10.0, "mm", 1, step = 0.1) { setEl(i, "size", it) }
                }
                "motif" -> {
                    val mo = cat.motif(e.optString("motif", "feuille")); PickRow(tr("Motif"), mo.label, Thumbs.get(ctx, "motifs", mo.id)) { onPicker("ear:motif:${path}motif") }
                    ValueSlider(tr("Taille"), e.optDouble("size", 6.0), 2.0..16.0, "mm", 1, step = 0.1) { setEl(i, "size", it) }
                }
                "barrette" -> {
                    ValueSlider(tr("Longueur"), e.optDouble("len", 8.0), 2.0..25.0, "mm", 1, step = 0.5) { setEl(i, "len", it) }
                    ValueSlider(tr("Épaisseur"), e.optDouble("size", 1.2), 0.7..2.5, "mm", 1, step = 0.1) { setEl(i, "size", it) }
                    ValueSlider(tr("Pierres serties"), e.optDouble("n", 0.0), 0.0..15.0, "", 0, step = 1.0) { setEl(i, "n", it.toInt()) }
                    if (e.optInt("n", 0) > 0) { val g = cat.gem(e.optString("gem", "diamant")); PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("ear:gem:${path}gem") } }
                }
                "cadre" -> {
                    Label(tr("Forme")); Chips(cat.ear.frameShapes.map { it.id to it.label }, e.optString("shape", "rond")) { setEl(i, "shape", it) }
                    ValueSlider(tr("Largeur"), e.optDouble("size", 12.0), 4.0..40.0, "mm", 1, step = 0.5) { setEl(i, "size", it) }
                    ValueSlider(tr("Épaisseur du fil"), e.optDouble("wire", 0.9), 0.7..2.0, "mm", 1, step = 0.1) { setEl(i, "wire", it) }
                }
                "pampille" -> {
                    ValueSlider(tr("Bille d’accroche"), e.optDouble("size", 1.6), 1.0..4.0, "mm", 1, step = 0.1) { setEl(i, "size", it) }
                    Label(tr("Chaîne")); Chips(cat.ear.chains.map { it.id to it.label }, e.optString("chain", "fine")) { setEl(i, "chain", it) }
                    ValueSlider(tr("Grosseur de la chaîne"), e.optDouble("ck", 1.0), 0.6..2.0, "×", 2, step = 0.05) { setEl(i, "ck", if (it == 1.0) null else it) }
                    ValueSlider(tr("Longueur"), e.optDouble("len", 15.0), 2.0..60.0, "mm", 0, step = 1.0) { setEl(i, "len", it) }
                    BeadsOn(cat, e, path, onPicker) { k, v -> setEl(i, k, v) }
                    EndOf(cat, e, path, onPicker) { k, v -> setEl(i, k, v) }
                }
            }
            if (i > 0 && e.has("c") && !e.has("x")) Text(tr("Au centre de l’oreille : placez-le avec les flèches de l’outil Déplacer."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            else if (i > 0 || free) {
                ValueSlider(tr("Vers l’arrière"), e.optDouble("x", 0.0).coerceIn(-lim, lim), -lim..lim, "mm", 1, step = 0.1) { setEl(i, "x", it) }
                ValueSlider(tr("Vers le haut"), e.optDouble("y", 0.0).coerceIn(-lim, lim), -lim..lim, "mm", 1, step = 0.1) { setEl(i, "y", it) }
            }
            ValueSlider(tr("Tourner"), e.optDouble("rot", 0.0), -180.0..180.0, "°", 0, step = 1.0) { setEl(i, "rot", it) }
            if (free) FreeElTools(m, at, els, i) { k, v -> setEl(i, k, v) }
        }
    }
    if (!free && els.size < 16) {
        Label(tr("Ajouter un élément"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            cat.ear.freeKinds.forEach { (id, label) -> Chip("+ $label", false) {
                val last = els.lastOrNull() ?: JSONObject().put("x", 0.0).put("y", 0.0)
                val o = JSONObject().put("kind", id).put("x", last.optDouble("x", 0.0)).put("y", last.optDouble("y", 0.0) - 4.0)
                when (id) { "pierre" -> o.put("gem", last.optString("gem", "diamant")).put("cut", "rond").put("size", 2.0); "bille" -> o.put("size", 1.8); "perle" -> o.put("bead", "perle").put("size", 4.0)
                    "motif" -> o.put("motif", "feuille").put("size", 6.0); "barrette" -> o.put("len", 8.0).put("size", 1.2); else -> o.put("size", 1.6).put("chain", "fine").put("len", 15.0).put("end", "perle").put("endBead", "perle").put("endSize", 3.0) }
                put(els + o) } }
        }
    }
    if (!free) Text(tr("Une chaîne peut aussi partir d’un élément : onglet « Chaînes », puis touchez l’élément."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
}

/**
 * Attaches des chaînes du bijou (23/12/2026, demande de Sébastien : « juste la sélectionner pour la rétrécir ») : anneau soudé
 * au bord de la pièce, tige en plus si on veut, à tourner autour d'elle. Une ligne par attache ; celle qu'on a touchée est ouverte.
 */
@Composable
internal fun HookPanel(m: EditorModel, at: String) {
    val r = m.ring; val j = r.earHoles().firstOrNull { it.optString("at") == at } ?: return
    val type = j.optString("type", "puce"); val fit = r.isFreeEar; if (type in listOf("anneau", "clicker", "barre", "manchette", "cascade")) return
    val els = if (type == "libre") j.optJSONArray("els")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList() else emptyList()
    val ends = r.earChains().flatMap { c -> listOfNotNull(c.optJSONObject("a"), c.optJSONObject("b")) }.filter { it.optString("hole") == at && !it.optBoolean("back") }
    // -1 : attache du bijou entier ; sinon numéro de l'élément
    val hooks = (ends.map { if (it.has("el")) it.optInt("el") else -1 } + els.indices.filter { els[it].optString("kind") == "pampille" }).distinct().filter { it < els.size }.sorted()
    if (hooks.isEmpty()) return
    val open = m.selectTags.firstOrNull { it.startsWith("trou:$at:") && it.endsWith(":attache") }?.let { Regex(":e(\\d+):").find(it)?.groupValues?.get(1)?.toInt() ?: -1 }
    Label(tr("Attache de la chaîne"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        hooks.forEach { k -> Chip(if (k < 0) (if (fit) tr("L’attache") else tr("Attache")) else tr("Élément {0}", k + 1), open == k) { m.selectEarHook(at, k.takeIf { it >= 0 }) } }
    }
    if (open == null || open !in hooks) return
    val o = (if (open < 0) j.optJSONObject("hook") else els[open].optJSONObject("hook")) ?: JSONObject()
    fun set(key: String, v: Double, def: Double) {
        val n = JSONObject(o.toString()).also { if (v == def) it.remove(key) else it.put(key, v) }.takeIf { it.length() > 0 }
        m.edit(if (open < 0) r.withJewel(at, "hook", n) else r.withJewel(at, "els", JSONArray(els.mapIndexed { k, e -> if (k != open) e else JSONObject(e.toString()).also { if (n == null) it.remove("hook") else it.put("hook", n) } })))
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).padding(10.dp)) {
        ValueSlider(tr("Longueur de la tige"), o.optDouble("len", 0.0), 0.0..20.0, "mm", 1, tr("0 = l’anneau est soudé contre la pièce, sans tige"), step = 0.1) { set("len", it, 0.0) }
        ValueSlider(tr("Tourner autour de la pièce"), o.optDouble("a", 0.0), -180.0..180.0, "°", 0, tr("0° = du côté où part la chaîne"), step = 1.0) { set("a", it, 0.0) }
        ValueSlider(tr("Épaisseur du fil"), o.optDouble("w", 0.4), 0.3..1.2, tr("mm Ø"), step = 0.05) { set("w", it, 0.4) }
    }
}

/** Outil Déplacer sur l'oreille : un bijou, un élément d'une création libre ou un élément posé sur une chaîne, au doigt. */
@Composable
internal fun EarMovePanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val t = m.moveTarget; val free = m.ring.isFreeEar
    if (t?.startsWith("earH:") == true) HookPanel(m, m.earHole) else if (free) FreeAddBar(m, cat) else EarAddBar(m, cat)
    SelBar(m, when {
        t?.startsWith("earH:") == true -> tr("Flèche verte : longueur de la tige · anneau bleu : la tourner autour de la pièce")
        t == null -> tr("Touchez un bijou, un élément d’une création libre ou un élément posé sur une chaîne")
        t.startsWith("earC:") -> tr("Flèche rouge : le long de la chaîne · verte : longueur de sa chaîne d’accroche")
        free -> tr("Flèches : placer l’élément où vous voulez, même au-delà de l’oreille · anneau bleu : tourner")
        else -> tr("Flèches : faire glisser sur l’oreille (il reste posé sur la peau) · anneau bleu : tourner")
    })
    if (!free) Text(tr("Un trou percé où vous voulez se déplace avec son bijou. Sur un trou de la planche, le bijou s’écarte du trou et la tige le suit."), color = C.text2, fontSize = 11.5.sp)
    Label(tr("Pas")); Chips(listOf("0.1", "0.5", "1.0").map { it to it.replace('.', ',') + tr(" mm") }, m.step.toString()) { m.step = it.toDouble() }
    if (free && t?.startsWith("earE:") == true) m.ring.earHoles().firstOrNull()?.let { FreeEarPanel(m, cat, it, it.optString("at"), onPicker) }
}

// ---------------- Étape 3 : finitions ----------------

@Composable
internal fun EarFinishPanel(m: EditorModel, cat: Catalog, state: EngineState) {
    val r = m.ring
    Label(tr("Métal"))
    Chips(cat.metals.map { it.id to it.label }, r.str("metal", "jaune")) { m.edit(r.with("metal", it)) }
    Label(tr("Oreille de présentation"))
    Chips(cat.ear.skins.map { it.id to it.label }, r.ear().optString("skin", "claire")) { m.edit(r.withEar("skin", it)) }
    Toggle(tr("Voir à travers la peau"), r.ear().optBoolean("see"), tr("Montre les tiges dans l’oreille et les fermoirs derrière")) { m.edit(r.withEar("see", it)) }
    if (r.isFreeEar) FreePairOptions(m) else Text(tr("L’oreille sert seulement à présenter les bijoux : elle n’est ni pesée ni exportée. Tournez la vue pour voir les fermoirs derrière."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
    state.ear?.lines?.takeIf { it.isNotEmpty() }?.let { lines ->
        Label(if (r.isFreeEar) tr("Votre boucle") else tr("Les bijoux de l’oreille"))
        lines.forEach { (a, b, _) -> Column(Modifier.padding(vertical = 3.dp)) { Text(a, color = C.text, fontSize = 13.sp); Text(b, color = C.text2, fontSize = 11.5.sp) } }
    }
}

/** Ce que le moteur dit des trous : épaisseur de l'oreille, tige, anneau agrandi. */
data class EarHoleInfo(val at: String, val type: String, val skin: Double, val post: Double?, val gauge: Double, val inner: Double?, val fitted: Boolean)
data class EarChainInfo(val i: Int, val a: String, val b: String?, val missing: Boolean, val len: Double, val aLabel: String = "", val bLabel: String = "", val far: Boolean = false)
data class EarInfo(val lines: List<Triple<String, String, String>>, val holes: List<EarHoleInfo>, val chains: List<EarChainInfo> = emptyList()) {
    companion object {
        fun parse(o: JSONObject?): EarInfo? = o?.let { e -> EarInfo(
            lines = e.optJSONArray("lines")?.let { a -> (0 until a.length()).map { a.getJSONArray(it).let { l -> Triple(trName(l.optString(0)), trName(l.optString(1)), l.optString(2)) } } } ?: emptyList(),
            holes = e.optJSONArray("holes")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { h ->
                EarHoleInfo(h.optString("at"), h.optString("type"), h.optDouble("skin", 0.0), if (h.isNull("post") || !h.has("post")) null else h.optDouble("post"),
                    h.optDouble("gauge", 0.0), if (h.isNull("inner") || !h.has("inner")) null else h.optDouble("inner"), h.optBoolean("fitted")) } } } ?: emptyList(),
            chains = e.optJSONArray("chains")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { c ->
                EarChainInfo(c.optInt("i"), c.optString("a"), if (c.isNull("b") || !c.has("b")) null else c.optString("b"), c.optBoolean("missing"), c.optDouble("len", 0.0),
                    trName(c.optString("aLabel")), trName(c.optString("bLabel")), c.optBoolean("far")) } } } ?: emptyList()) }
    }
}

/**
 * Serti d'une pierre de l'oreille (19/12/2026, refonte demandée par Sébastien) : les mêmes sertis que le chaton de la bague,
 * nombre de griffes symétrique selon la taille, halo de petites pierres autour (0 à 2 rangs).
 */
@Composable
internal fun EarSetting(cat: Catalog, o: JSONObject, cut: Cut, withBall: Boolean = false, pickHaloGem: () -> Unit, put: (String, Any) -> Unit) {
    val ctx = LocalContext.current
    val set = o.optString("set", "griffes")
    val list = cat.settings.filter { it.id !in listOf("tension", "invisible", "illusion") }.map { it.id to it.label } + (if (withBall) listOf("bille" to tr("Bille d’or")) else emptyList())
    Label(tr("Serti")); Chips(list, set) { put("set", it) }
    if (set == "bille") return
    if (set.startsWith("griff") || set == "couronne" || set == "tulipe") {
        val ch = cut.prongChoices(set); val n = o.optInt("prongs", 4).let { p -> ch.minByOrNull { kotlin.math.abs(it - p) } ?: p }
        Label(tr("Griffes")); Chips(ch.map { it.toString() to "$it" }, n.toString()) { put("prongs", it.toInt()) }
        if (cut.pointed) Text(tr("Une griffe en V sur chaque pointe, les autres réparties en miroir."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
    Label(tr("Halo"))
    Chips(listOf("0" to tr("Sans"), "1" to tr("1 rang"), "2" to tr("2 rangs")), o.optInt("halo", 0).toString()) { put("halo", it.toInt()) }
    if (o.optInt("halo", 0) > 0) {
        val g = cat.gem(o.optString("haloGem", "diamant")); PickRow(tr("Pierres du halo"), g.name, Thumbs.get(ctx, "gems", g.id)) { pickHaloGem() }
    }
}
