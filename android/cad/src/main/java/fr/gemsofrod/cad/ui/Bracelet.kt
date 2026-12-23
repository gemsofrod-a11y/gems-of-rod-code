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
import fr.gemsofrod.cad.carats
import fr.gemsofrod.cad.tr
import org.json.JSONArray
import org.json.JSONObject

/**
 * Bracelets articulés (22/12/2026, demande de Sébastien, d'après Drakon) : rivières à charnières, demi-rivières sur chaîne,
 * chaînes à mailles entrelacées avec plaque, pierres serties ou motifs. Géométrie : engine/src/bracelet.js (cfg.bracelet).
 */
data class BraceInfo(val n: Int, val max: Int, val gap: Double?, val links: Int, val chain: Double, val ok: Boolean) {
    companion object {
        fun parse(o: JSONObject?): BraceInfo? = o?.let { BraceInfo(it.optInt("n"), it.optInt("max"), if (it.isNull("gap") || !it.has("gap")) null else it.optDouble("gap"), it.optInt("links"), it.optDouble("chain", 0.0), it.optBoolean("ok", true)) }
    }
}

internal val Ring.braceCfg: JSONObject get() = json().optJSONObject("bracelet") ?: JSONObject()
internal val Ring.braceLinked: Boolean get() = jewel == "jonc" && braceCfg.optString("type") in setOf("tennis", "gourmette")
/** Pierres du motif de la rivière, répétées dans l'ordre à partir du sommet (1 à 4). */
internal fun Ring.braceStones(): List<JSONObject> = braceCfg.optJSONArray("stones")?.takeIf { it.length() > 0 }?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } }
    ?: listOf(braceStone("rond", braceCfg.optString("gem", "diamant").ifEmpty { "diamant" }, braceCfg.optDouble("stone", 2.5)))
internal fun Ring.withBraceStones(l: List<JSONObject>): Ring = with("bracelet", JSONObject(braceCfg.toString()).put("stones", JSONArray(l)))
internal fun braceStone(cut: String, gem: String, d: Double, halo: Int = 0): JSONObject = JSONObject().put("cut", cut).put("gem", gem).put("d", d).put("halo", halo)
/** Cible d'un choix dans le catalogue : une pierre du motif (son numéro) ou la pièce posée sur la chaîne (« mid »). */
internal fun Ring.braceTarget(t: String): JSONObject = t.toIntOrNull()?.let { braceStones().getOrNull(it) } ?: braceCfg
internal fun Ring.withBraceTarget(t: String, o: JSONObject): Ring = t.toIntOrNull()?.let { i -> withBraceStones(braceStones().mapIndexed { k, x -> if (k == i) o else x }) } ?: with("bracelet", o)

private val BRACE_TYPES get() = listOf("tennis" to tr("Rivière"), "gourmette" to tr("Chaîne"), "jonc" to tr("Jonc"), "ouvert" to tr("Jonc ouvert"), "manchette" to tr("Manchette"))
private val BRACE_CHAINS get() = listOf("gourmette" to tr("Gourmette"), "figaro" to tr("Figaro"), "forcat" to tr("Forçat"), "trombone" to tr("Trombone"), "marine" to tr("Marine"))
private val BRACE_MIDS get() = listOf("aucun" to tr("Chaîne seule"), "plaque" to tr("Plaque à graver"), "pierre" to tr("Pierres serties"), "motif" to tr("Motifs"))
private val BRACE_PLATES get() = listOf("rect" to tr("Rectangle"), "ovale" to tr("Ovale"), "barre" to tr("Barre fine"))
private val BRACE_SETS = listOf("griffes", "griffes-v", "clos", "clos-ras", "demi-clos", "couronne")
private fun chainName(id: String) = BRACE_CHAINS.firstOrNull { it.first == id }?.second ?: id

private fun brace(o: JSONObject) = Ring.bangle().with("innerD", 58.0).with("bracelet", o)
private fun river(vararg s: JSONObject) = JSONObject().put("type", "tennis").put("setting", "griffes").put("stones", JSONArray(s.toList()))
private fun links(chain: String, wire: Double, mid: String) = JSONObject().put("type", "gourmette").put("chain", chain).put("wire", wire).put("mid", mid)
/** Bracelets prêts à modifier : tout se règle ensuite pierre par pierre. */
val BRACE_MODELS: List<Triple<String, String, Ring>> get() = listOf(
    Triple("riviere", tr("Rivière de diamants"), brace(river(braceStone("rond", "diamant", 3.0)))),
    Triple("duo", tr("Rivière deux pierres"), brace(river(braceStone("ovale", "saphir", 3.6), braceStone("rond", "diamant", 2.6))).with("metal", "blanc")),
    Triple("demi", tr("Demi-rivière sur chaîne"), brace(river(braceStone("rond", "diamant", 3.6)).put("span", 130).put("grad", 0.4).put("chain", "forcat").put("wire", 0.9))),
    Triple("identite", tr("Gourmette à plaque"), brace(links("gourmette", 1.5, "plaque"))),
    Triple("solitaire", tr("Chaîne et pierre halo"), brace(links("forcat", 1.0, "pierre").put("cut", "poire").put("gem", "emeraude").put("d", 6.0).put("halo", 1).put("count", 1))),
    Triple("motifs", tr("Chaîne marine à motifs"), brace(links("marine", 1.1, "motif").put("motif", "etoile").put("size", 9.0).put("count", 3))),
)

/** Bracelets, étape 1 : modèle, tour de poignet, puis pierres et mailles. */
@Composable
internal fun BraceletPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit, state: EngineState) {
    val r = m.ring; val b = r.braceCfg; val type = b.optString("type", "jonc").ifEmpty { "jonc" }
    fun set(vararg kv: Pair<String, Any?>) = m.edit(r.with("bracelet", JSONObject(b.toString()).also { n -> kv.forEach { (k, v) -> if (v == null) n.remove(k) else n.put(k, v) } }))
    Label(tr("Modèles prêts à modifier"))
    Chips(BRACE_MODELS.map { it.first to it.second }, null) { id -> m.pick("", ""); m.edit(BRACE_MODELS.first { it.first == id }.third) }
    Label(tr("Modèle de bracelet"))
    Chips(BRACE_TYPES, type) { v ->
        var n = r.with("bracelet", JSONObject(b.toString()).put("type", v).also { if ((v == "tennis") != (type == "tennis")) it.remove("gap") })   // « gap » : écart des pierres d'une rivière, ouverture d'un jonc
        if (v == "manchette" && r.str("profile", "confort") == "confort") n = n.with("profile", "plat")
        m.edit(n)
    }
    Text(when (type) {
        "ouvert" -> tr("Jonc ouvert en haut, les deux têtes face à face : billes ou pierres en serti clos.")
        "manchette" -> tr("Bande large ouverte dessous pour passer le poignet ; gravures et pierres à poser ensuite.")
        "tennis" -> tr("Un vrai chaton par pierre, relié au suivant par une charnière sur son axe ; fermoir à cliquet, ou chaîne et mousqueton si la rivière ne fait pas le tour.")
        "gourmette" -> tr("Mailles séparées, entrelacées et tendues, mousqueton et anneau ; au milieu, une plaque à graver, des pierres ou des motifs.")
        else -> tr("Jonc fermé : style, profil et diamètre ci-dessous ; motifs et pierres tout autour à l’étape suivante.")
    }, color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
    ValueSlider(tr("Diamètre intérieur"), r.num("innerD", 60.0), 50.0..75.0, "mm", 1, tr("tour de poignet ≈ {0} mm", fmt(r.num("innerD", 60.0) * Math.PI, 0)), step = 0.5) { m.edit(r.with("innerD", it)) }
    when (type) {
        "ouvert", "manchette" -> {
            ValueSlider(tr("Ouverture"), b.optDouble("gap", 25.0), 8.0..45.0, "mm", 0, step = 1.0) { set("gap" to it) }
            if (type == "manchette") ValueSlider(tr("Largeur de la manchette"), b.optDouble("width", 22.0), 6.0..45.0, "mm", 1, step = 0.5) { set("width" to it) }
            val ends = b.optString("ends", if (type == "ouvert") "bille" else "aucun")
            Label(tr("Têtes")); Chips(listOf("bille" to tr("Billes"), "pierre" to tr("Pierres"), "aucun" to tr("Sans")), ends) { set("ends" to it) }
            if (ends != "aucun") ValueSlider(tr("Ø des têtes"), b.optDouble("endD", 6.0), 3.0..14.0, "mm", 1, step = 0.1) { set("endD" to it) }
            if (ends == "pierre") PickRow(tr("Pierre"), cat.gem(b.optString("endGem", "diamant")).name, Thumbs.get(LocalContext.current, "gems", b.optString("endGem", "diamant"))) { onPicker("brace:gem:mid:endGem") }
        }
        "tennis" -> RiverPanel(m, cat, onPicker, state.bracelet, ::set)
        "gourmette" -> LinksPanel(m, cat, onPicker, state.bracelet, ::set)
    }
    if (type == "jonc" || type == "ouvert" || type == "manchette") { Gap(4); CorpsPanel(m, cat, onPicker, withSides = false, state = state) }
}

/** Rivière : jusqu'à quatre pierres différentes répétées, écart réel affiché en direct. */
@Composable
private fun RiverPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit, info: BraceInfo?, set: (Array<out Pair<String, Any?>>) -> Unit) {
    val r = m.ring; val b = r.braceCfg; val stones = r.braceStones(); val span = b.optDouble("span", 360.0); val count = b.optInt("count", 0)
    fun put(vararg kv: Pair<String, Any?>) = set(kv)
    info?.let { i ->
        Text(tr("{0} pierres", i.n) + (i.gap?.let { " · " + tr("Écart entre pierres : {0} mm", fmt(it)) } ?: ""), color = C.gold2, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
        if (!i.ok) Text(tr("La chaîne n’a pas la place de se fermer : réduisez la rivière ou les mailles."), color = C.err, fontSize = 12.sp)
    }
    stones.forEachIndexed { i, o ->
        StoneCard(cat, i, o, stones.size > 1, { onPicker("brace:gem:$i:$it") }, { onPicker("brace:cut:$i:cut") }, { m.edit(r.withBraceStones(stones.filterIndexed { k, _ -> k != i })) }) { k, v -> m.edit(r.withBraceTarget("$i", JSONObject(o.toString()).put(k, v))) }
    }
    if (stones.size < 4) Row(Modifier.padding(vertical = 6.dp)) { Chip(tr("+ Alterner avec une autre pierre"), false) { m.edit(r.withBraceStones(stones + braceStone("rond", if (stones.last().optString("gem") == "diamant") "saphir" else "diamant", stones.last().optDouble("d", 2.5)))) } }
    BraceSetting(b, cat) { k, v -> put(k to v) }
    ValueSlider(tr("Écart voulu"), b.optDouble("gap", 0.15), 0.08..6.0, "mm", 2, tr("ajusté pour que le tour tombe juste"), step = 0.01) { put("gap" to it) }
    ValueSlider(tr("Dégradé vers les bouts"), b.optDouble("grad", 0.0) * 100, 0.0..65.0, "%", 0, tr("les plus grosses pierres au sommet"), step = 1.0) { put("grad" to it / 100) }
    Toggle(tr("Tour complet"), span > 300, tr("Sinon : demi-rivière, terminée par une chaîne et un mousqueton")) { put("span" to if (it) 360 else 140, "count" to 0) }
    if (span <= 300) {
        ValueSlider(tr("Étendue de la rivière"), span, 40.0..280.0, "°", 0, step = 5.0) { put("span" to it) }
        ChainPick(b, info) { k, v -> put(k to v) }
    }
    Toggle(tr("Nombre automatique"), count == 0, tr("Autant de pierres que le rang en contient")) { put("count" to if (it) 0 else (info?.n ?: 21)) }
    if (count > 0) ValueSlider(tr("Nombre de pierres"), count.toDouble(), 3.0..maxOf(info?.max ?: count, count, 5).toDouble(), "", 0, info?.let { tr("{0} au plus avec ces tailles", it.max) }, step = 2.0) { put("count" to it.toInt()) }
}

/** Une pierre du motif d'une rivière (bracelet ou collier) : pierre, taille, Ø, sens et halo. */
@Composable
internal fun StoneCard(cat: Catalog, i: Int, o: JSONObject, removable: Boolean, onGem: (String) -> Unit, onCut: () -> Unit, onRemove: () -> Unit, set: (String, Any?) -> Unit) {
    val ctx = LocalContext.current; val cut = o.optString("cut", "rond"); val gem = o.optString("gem", "diamant"); val halo = o.optInt("halo", 0)
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(12.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (i == 0) tr("Pierre {0} (au sommet)", 1) else tr("Pierre {0}", i + 1), color = C.gold2, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(top = 7.dp))
            if (removable) Chip(tr("Retirer"), false) { onRemove() }
        }
        PickRow(tr("Pierre"), cat.gem(gem).name, Thumbs.get(ctx, "gems", gem)) { onGem("gem") }
        PickRow(tr("Taille"), cat.cut(cut).label, Thumbs.get(ctx, "cuts", cut)) { onCut() }
        ValueSlider(tr("Ø des pierres"), o.optDouble("d", 2.5), 1.3..14.0, "mm", 2, tr("{0} ct / pierre", fmt(carats(o.optDouble("d", 2.5)), 3)), step = 0.05) { set("d", it) }
        if (cat.cut(cut).ratio != 1.0) Toggle(tr("Pierres en travers"), o.optBoolean("turn"), tr("Quart de tour : la longueur dans la largeur de la bande")) { set("turn", it) }
        Label(tr("Halo")); Chips(listOf("0" to tr("Sans"), "1" to tr("1 rang"), "2" to tr("2 rangs")), "$halo") { set("halo", it.toInt()) }
        if (halo > 0) PickRow(tr("Pierres du halo"), cat.gem(o.optString("haloGem", "diamant")).name, Thumbs.get(ctx, "gems", o.optString("haloGem", "diamant"))) { onGem("haloGem") }
    }
}

@Composable
internal fun BraceSetting(b: JSONObject, cat: Catalog, set: (String, Any?) -> Unit) {
    val s = b.optString("setting", "griffes").ifEmpty { "griffes" }
    Label(tr("Serti")); Chips(BRACE_SETS.map { it to cat.label(cat.settings, it) }, s) { set("setting", it) }
    if (s == "griffes" || s == "griffes-v") { Label(tr("Griffes par pierre")); Chips(listOf(4, 6).map { "$it" to "$it" }, "${b.optInt("prongs", 4)}") { set("prongs", it.toInt()) } }
}

@Composable
private fun ChainPick(b: JSONObject, info: BraceInfo?, set: (String, Any?) -> Unit) {
    Label(tr("Mailles")); Chips(BRACE_CHAINS, b.optString("chain", "gourmette").ifEmpty { "gourmette" }) { set("chain", it) }
    ValueSlider(tr("Épaisseur du fil"), b.optDouble("wire", 1.2), 0.5..3.0, "mm", 2, info?.takeIf { it.links > 0 }?.let { tr("{0} mailles · {1} mm de chaîne", it.links, fmt(it.chain, 0)) }, step = 0.05) { set("wire", it) }
}

/** Chaîne : mailles, puis ce qu'elle porte. */
@Composable
private fun LinksPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit, info: BraceInfo?, set: (Array<out Pair<String, Any?>>) -> Unit) {
    val b = m.ring.braceCfg; val ctx = LocalContext.current; val mid = b.optString("mid", "plaque").ifEmpty { "plaque" }
    fun put(vararg kv: Pair<String, Any?>) = set(kv)
    ChainPick(b, info) { k, v -> put(k to v) }
    if (info?.ok == false) Text(tr("Les mailles ne tombent pas juste ici : réduisez le fil ou ce que porte la chaîne."), color = C.err, fontSize = 12.sp)
    Label(tr("Au milieu de la chaîne")); Chips(BRACE_MIDS, mid) { put("mid" to it) }
    if (mid == "plaque") {
        Label(tr("Forme de la plaque")); Chips(BRACE_PLATES, b.optString("plateS", "rect")) { put("plateS" to it) }
        ValueSlider(tr("Longueur de la plaque"), b.optDouble("plateL", 30.0), 8.0..60.0, "mm", 0, step = 1.0) { put("plateL" to it) }
        if (b.optString("plateS", "rect") == "barre") ValueSlider(tr("Largeur de la plaque"), minOf(3.2, b.optDouble("plateW", 3.2)), 1.6..3.2, "mm", 1, step = 0.1) { put("plateW" to it) }
        else ValueSlider(tr("Largeur de la plaque"), b.optDouble("plateW", 8.0), 3.0..20.0, "mm", 1, step = 0.5) { put("plateW" to it) }
        ValueSlider(tr("Épaisseur de la plaque"), b.optDouble("plateT", 1.4), 0.8..3.0, "mm", 1, tr("gravure « Partout » à l’étape Décor"), step = 0.1) { put("plateT" to it) }
        return
    }
    if (mid == "aucun") return
    if (mid == "pierre") {
        val cut = b.optString("cut", "rond"); val gem = b.optString("gem", "diamant"); val halo = b.optInt("halo", 0); val hg = b.optString("haloGem", "diamant")
        PickRow(tr("Pierre"), cat.gem(gem).name, Thumbs.get(ctx, "gems", gem)) { onPicker("brace:gem:mid:gem") }
        PickRow(tr("Taille"), cat.cut(cut).label, Thumbs.get(ctx, "cuts", cut)) { onPicker("brace:cut:mid:cut") }
        ValueSlider(tr("Ø des pierres"), b.optDouble("d", 5.0), 2.0..24.0, "mm", 1, step = 0.1) { put("d" to it) }
        if (cat.cut(cut).ratio != 1.0) Toggle(tr("Pierres en long"), b.optBoolean("turn"), tr("La longueur de la pierre suit la chaîne")) { put("turn" to it) }
        BraceSetting(b, cat) { k, v -> put(k to v) }
        Label(tr("Halo")); Chips(listOf("0" to tr("Sans"), "1" to tr("1 rang"), "2" to tr("2 rangs")), "$halo") { put("halo" to it.toInt()) }
        if (halo > 0) PickRow(tr("Pierres du halo"), cat.gem(hg).name, Thumbs.get(ctx, "gems", hg)) { onPicker("brace:gem:mid:haloGem") }
    } else {
        val mo = b.optString("motif", "trefle").ifEmpty { "trefle" }
        PickRow(tr("Motif"), cat.motif(mo).label, Thumbs.get(ctx, "motifs", mo)) { onPicker("brace:motif:mid:motif") }
        ValueSlider(tr("Taille du motif"), b.optDouble("size", 9.0), 4.0..24.0, "mm", 1, step = 0.5) { put("size" to it) }
    }
    val most = (info?.max ?: 9).coerceIn(1, 9); val n = b.optInt("count", 1).coerceIn(1, 9)
    if (most > 1 || n > 1) ValueSlider(tr("Nombre sur la chaîne"), n.toDouble(), 1.0..maxOf(most, n, 2).toDouble(), "", 0, tr("{0} au plus avec ces tailles", most), step = 1.0) { put("count" to it.toInt()) }
    if (n > 1) ValueSlider(tr("Étalement"), b.optDouble("spread", 40.0), 5.0..170.0, "°", 0, tr("groupés au sommet ou répartis tout autour"), step = 5.0) { put("spread" to it) }
}

/** Lignes du plan PDF : pierres de la rivière, chaîne, pièce du milieu. */
internal fun braceLines(r: Ring, cat: Catalog, info: BraceInfo?): List<Triple<String, String, String>> {
    if (!r.braceLinked) return emptyList()
    val b = r.braceCfg; val out = ArrayList<Triple<String, String, String>>(); val river = b.optString("type") == "tennis"; val set = cat.label(cat.settings, b.optString("setting", "griffes").ifEmpty { "griffes" }).lowercase()
    if (river) r.braceStones().let { l -> l.forEachIndexed { i, o ->
        val n = info?.let { q -> val h = q.n / 2; (-h..h).count { kotlin.math.abs(it) % l.size == i } }
        out += Triple(tr("Pierre {0}", i + 1), "${cat.gem(o.optString("gem", "diamant")).name}, ${cat.cut(o.optString("cut", "rond")).label.lowercase()} ${fmt(o.optDouble("d", 2.5))} mm · $set", n?.toString() ?: "")
    } }
    if (!river || b.optDouble("span", 360.0) <= 300) out += Triple(tr("Chaîne"), tr("{0} · fil {1} mm", chainName(b.optString("chain", "gourmette").ifEmpty { "gourmette" }), fmt(b.optDouble("wire", 1.2))) + (info?.let { " · " + tr("{0} mailles · {1} mm de chaîne", it.links, fmt(it.chain, 0)) } ?: ""), "1")
    if (!river) when (b.optString("mid", "plaque").ifEmpty { "plaque" }) {
        "plaque" -> out += Triple(tr("Plaque"), "${BRACE_PLATES.firstOrNull { it.first == b.optString("plateS", "rect") }?.second ?: ""} ${fmt(b.optDouble("plateL", 30.0), 0)} × ${fmt(b.optDouble("plateW", 8.0), 1)} × ${fmt(b.optDouble("plateT", 1.4), 1)} mm", "1")
        "pierre" -> out += Triple(tr("Pierres serties"), "${cat.gem(b.optString("gem", "diamant")).name}, ${cat.cut(b.optString("cut", "rond")).label.lowercase()} ${fmt(b.optDouble("d", 5.0))} mm · $set", "${info?.n ?: b.optInt("count", 1)}")
        "motif" -> out += Triple(tr("Motifs"), "${cat.motif(b.optString("motif", "trefle")).label} ${fmt(b.optDouble("size", 9.0), 1)} mm", "${info?.n ?: b.optInt("count", 1)}")
    }
    out += Triple(tr("Fermoir"), if (river && b.optDouble("span", 360.0) > 300) tr("Cliquet : boîte et languette") else tr("Mousqueton et anneau"), "1")
    return out
}
