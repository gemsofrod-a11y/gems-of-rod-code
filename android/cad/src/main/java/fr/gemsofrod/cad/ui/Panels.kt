package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.EngineState
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.Thumbs
import fr.gemsofrod.cad.carats
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.abs

// Panneaux des étapes selon le mode du projet, panneau de l'élément sélectionné,
// motifs décoratifs (création libre), plateau et gravure de la chevalière.

/** Panneau de l'étape en cours, quand rien n'est sélectionné. */
@Composable
internal fun StagePanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    if (m.ring.jewel == "collier") { NecklacePanel(m, cat, state, onPicker); return }
    if (m.ring.jewel == "oreille") { m.earCatalog = cat.ear; EarPanel(m, cat, state, onPicker); return }
    if (m.ring.jewel == "dessin") {                      // mode Dessin : dessin, attache, décor
        when (m.stage) {
            1 -> DrawingPanel(m) { onPicker("dessin") }
            2 -> AttachPanel(m)
            else -> { EngravePanel(m, cat, onPicker); Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, m.ring.str("metal", "jaune")) { m.edit(m.ring.with("metal", it)) } }
        }
        return
    }
    when (m.ring.mode to m.stage) {
        "chevaliere" to 1 -> PlateauPanel(m, cat)
        "chevaliere" to 2 -> { SignetBody(m, cat); CorpsPanel(m, cat, onPicker, withSides = false, state = state) }
        "chevaliere" to 3 -> { FacePanel(m, cat, onPicker); EngravePanel(m, cat, onPicker); OrnamentStones(m, cat, onPicker); ElementsPanel(m, cat, withChatons = false, onPicker) }
        "libre" to 1 -> if (m.ring.climbCfg != null) ClimbPanel(m, cat, state, onPicker) else if (m.ring.dropCfg != null) DropPanel(m, cat, state) else if (m.ring.jewel == "creole") HoopPanel(m, cat, state, onPicker) else if (m.ring.jewel == "jonc") BraceletPanel(m, cat, onPicker, state) else { Text(tr("Commencez par l’anneau : style, profil, tour de doigt. Les éléments se posent dessus à l’étape suivante."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp)); CorpsPanel(m, cat, onPicker, withSides = false, state = state) }
        "libre" to 2 -> if (m.ring.climbCfg != null) ClimbItemsPanel(m, cat, state, onPicker) else if (m.ring.dropCfg != null) DropTiersPanel(m, cat, state, onPicker) else ElementsPanel(m, cat, withChatons = true, onPicker)
        "libre" to 3 -> if (m.ring.hangs) EngravePanel(m, cat, onPicker) else if (m.ring.jewel == "creole" && m.ring.hoopCfg != null) { HoopRowsPanel(m, cat, state, onPicker); HoopCharmPanel(m, cat, onPicker); OrnamentStones(m, cat, onPicker); EngravePanel(m, cat, onPicker) }
            else { if (m.ring.jewel == "creole") CharmPanel(m, cat); OrnamentStones(m, cat, onPicker); EngravePanel(m, cat, onPicker); if (m.ring.jewel != "creole") StoneRowsPanel(m, cat, state, onPicker); if (m.ring.stoneRows().isEmpty() || !m.ring.canRows) { Label(tr("Pavé automatique (facultatif)")); DecorPanel(m, cat, onPicker) } }
        "bague" to 1 -> if (m.ring.jewel == "pendentif") PendantMainPanel(m, cat, state, onPicker) else ChatonPanel(m, cat, state, onPicker)
        "bague" to 2 -> if (m.ring.jewel == "pendentif") { BailPanel(m); if (m.ring.at("medal.on") != true) FramePanel(m) } else if (m.ring.jewel == "boucle") EarringPanel(m, cat) else CorpsPanel(m, cat, onPicker, state = state)
        "bague" to 3 -> if (m.ring.jewel == "pendentif" || m.ring.jewel == "boucle") { Text(if (m.ring.jewel == "pendentif") tr("Pendentif : pierres et motifs posés autour de la pierre (ou sur la médaille), gravures partout.") else tr("Boucles : gravures posées partout (chaton, attache)."), color = C.text2, fontSize = 12.sp)
            if (m.ring.jewel == "pendentif") ElementsPanel(m, cat, withChatons = m.ring.at("medal.on") != true, onPicker)
            EngravePanel(m, cat, onPicker); Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, m.ring.str("metal", "jaune")) { m.edit(m.ring.with("metal", it)) } }
            else { StoneRowsPanel(m, cat, state, onPicker); DecorPanel(m, cat, onPicker); OrnamentStones(m, cat, onPicker); EngravePanel(m, cat, onPicker); ElementsPanel(m, cat, withChatons = false, onPicker) }
        else -> { DecorPanel(m, cat, onPicker); OrnamentStones(m, cat, onPicker); EngravePanel(m, cat, onPicker); ElementsPanel(m, cat, withChatons = false, onPicker) }
    }
}

/** Outil « Choisir » avec un élément sélectionné : ses réglages à lui seul. */
@Composable
internal fun SelectionPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring
    SelBar(m, when (m.selKind) {
        "prong", "top", "low", "stone", "halo" -> tr("Réglé seul · « Tout le chaton » pour l’ensemble")
        "elem" -> if (isEngraving(r.elements.getOrNull(m.elemIndex)?.optString("type") ?: "")) tr("Gravure : calque à placer, puis « Graver »") else tr("Motif posé sur le corps")
        "side" -> tr("Chaton ajouté sur le corps")
        else -> tr("Élément sélectionné")
    })
    if (m.chatonOfSelection != null && m.selKind != "drop" && m.selKind != "climb") Row(Modifier.padding(bottom = 6.dp)) { Chip(tr("Sélectionner tout le chaton"), false) { m.widen() } }
    when (m.selKind) {
        "prong" -> {
            val p = m.prong ?: return
            ProngControls(m, p)
            Text(if (m.chatonKey == "main") tr("Pour la déplacer seule : outil Déplacer (la pointe bouge, le pied reste soudé).") else tr("Outil Déplacer : le chaton se déplace en entier."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
            if (m.hAt("prong.$p") != null) Row(Modifier.padding(top = 8.dp)) { Chip(tr("Remettre cette griffe d’origine"), false) { m.hSet("prong.$p", null) } }
        }
        "stone" -> if (m.chatonKey == "main") ChatonPanel(m, cat, state, onPicker) else SideStonePanel(m, cat, onPicker)
        "chaton" -> ChatonPanel(m, cat, state, onPicker)
        "top" -> ChatonParts(m, top = true, low = false)
        "low" -> ChatonParts(m, top = false, low = true)
        "halo" -> {
            Label(tr("Halo")); Chips(listOf("0" to tr("Aucun"), "1" to tr("1 halo"), "2" to tr("2 halos")), r.int("halo", 1).toString()) { m.edit(r.with("halo", it.toInt())); m.pick("", "") }
            ValueSlider(tr("Ø pierres de halo"), r.num("haloStone", 1.3), 0.8..2.2, "mm") { m.edit(r.with("haloStone", it)) }
        }
        "hoop" -> HoopRowsPanel(m, cat, state, onPicker)
        "rows" -> StoneRowsPanel(m, cat, state, onPicker, only = m.rowIndex)
        "drop" -> DropTiersPanel(m, cat, state, onPicker, m.dropIndex)
        "climb" -> ClimbItemsPanel(m, cat, state, onPicker, m.climbIndex ?: -1)
        "charm" -> HoopCharmPanel(m, cat, onPicker)
        "shank" -> if (r.climbCfg != null) ClimbPanel(m, cat, state, onPicker) else if (r.dropCfg != null) DropPanel(m, cat, state) else if (r.hoopCfg != null) HoopPanel(m, cat, state, onPicker) else {
            Label(tr("Profil")); Chips(cat.profiles.map { it.id to it.label }, r.str("profile", "confort")) { m.edit(r.with("profile", it)) }
            ValueSlider(tr("Largeur dessous"), r.num("bottomW", 2.2), 1.4..4.5, "mm") { m.edit(r.with("bottomW", it)) }
            ValueSlider(tr("Largeur sous la tête"), r.num("topW", 1.7), 1.2..4.5, "mm") { m.edit(r.with("topW", it)) }
            ValueSlider(tr("Courbure du corps (en S)"), r.num("shankBend", 0.0), -3.0..3.0, "mm") { m.edit(r.with("shankBend", it)) }
        }
        "pave" -> DecorPanel(m, cat, onPicker)
        "elem" -> if (isEngraving(r.elements.getOrNull(m.elemIndex)?.optString("type") ?: "")) EngraveEditor(m, cat, onPicker) else ElementEditor(m, cat, onPicker)
        "side" -> SideEditor(m, cat, onPicker)
        "plateau" -> PlateauPanel(m, cat)
        "face" -> FacePanel(m, cat, onPicker)
        else -> Text(tr("Pas de réglage propre à cet élément : utilisez les outils à gauche."), color = C.text2, fontSize = 12.sp)
    }
}

// ---------------- Motifs ----------------

/** Angle libre sur l'anneau pour un nouvel élément : sommet, puis de part et d'autre. */
internal fun freeAngle(r: Ring): Double {
    val used = r.elements.map { it.optDouble("th", 0.0) } + r.sides.map { it.optDouble("th", 0.0) } + if (r.mode == "bague") listOf(0.0) else emptyList()
    val tries = listOf(0.0, 0.45, -0.45, 0.9, -0.9, 1.35, -1.35, 1.8, -1.8, 2.3, -2.3, PI)
    return tries.firstOrNull { t -> used.none { abs(it - t) < 0.3 } } ?: (used.maxOrNull() ?: 0.0) + 0.4
}

@Composable
internal fun ElementsPanel(m: EditorModel, cat: Catalog, withChatons: Boolean, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val r = m.ring
    Label(if (r.mode == "bague") tr("Motifs décoratifs (facultatif)") else tr("Éléments"))
    // rien n'est posé d'office : chaque élément s'ajoute à la demande, un par un, puis se place librement
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.gold).clickable { onPicker("motif") }.padding(vertical = 11.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Add, null, tint = Color(0xFF1A1408), modifier = Modifier.size(18.dp))
        Text(tr("  Ajouter un élément ({0} motifs)", cat.motifs.size), color = Color(0xFF1A1408), fontSize = 14.sp)
    }
    if (withChatons) AddChatons(m)
    LibraryRow(m, onPicker)
    val shown = r.elements.withIndex().filter { !isEngraving(it.value.optString("type")) }
    if (shown.isEmpty() && r.sides.isEmpty()) Text(tr("Aucun élément posé. Touchez « Ajouter un élément », choisissez une feuille, une fleur… puis placez-la avec les flèches."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    else {
        Label(tr("Éléments posés · touchez pour régler"))
        shown.forEach { (k, e) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).clickable { m.pick("elem:${k + 1}", e.optString("label")) }.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Thumbs.get(ctx, "motifs", e.optString("type"))?.let { Image(it.asImageBitmap(), null, Modifier.size(34.dp).clip(RoundedCornerShape(6.dp))) }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(e.optString("label").ifBlank { cat.motif(e.optString("type")).label }, color = C.text, fontSize = 13.5.sp)
                    Text(tr("à {0}° du sommet", fmt(Math.toDegrees(e.optDouble("th", 0.0)), 0)), color = C.text2, fontSize = 11.sp)
                }
                Box(Modifier.size(36.dp).clip(CircleShape).clickable { m.pick("", ""); m.edit(r.withElements(r.elements.filterIndexed { i, _ -> i != k })) }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/** Ajoute un motif du catalogue sur l'anneau (à une place libre), le sélectionne et ouvre les flèches pour le placer. */
internal fun addMotif(m: EditorModel, cat: Catalog, type: String) {
    val r = m.ring; val mo = cat.motif(type)
    val n = r.elements.count { it.optString("type") == type }
    val label = mo.label + if (n > 0) " ${n + 1}" else ""
    val e = Ring.element(type, freeAngle(r), label)
    // chevalière : une pierre au détail se pose d'abord sur le plateau, côte à côte avec les précédentes
    if (r.mode == "chevaliere" && isStoneMotif(type)) { val c = r.elements.count { it.optString("on") == "plateau" }; e.put("on", "plateau").put("th", 0.0).put("px", (if (c % 2 == 0) 1 else -1) * ((c + 1) / 2) * 2.6) }
    m.edit(r.withElements(r.elements + e))
    m.pick("elem:${r.elements.size + 1}", label)
    m.tool = "deplacer"
}

private fun JSONObject.num(k: String, def: Double) = if (has(k)) optDouble(k, def) else def

/** Pierres d'ornement posées une à une sur le corps : chacune est un élément indépendant. */
@Composable
internal fun OrnamentStones(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val r = m.ring
    Label(tr("Pierres d’ornement"))
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.gold).clickable { onPicker("pierre") }.padding(vertical = 11.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Add, null, tint = Color(0xFF1A1408), modifier = Modifier.size(18.dp))
        Text(tr("  Ajouter une pierre"), color = Color(0xFF1A1408), fontSize = 14.sp)
    }
    val stones = r.elements.withIndex().filter { isStoneMotif(it.value.optString("type")) }
    if (stones.isEmpty()) Text(tr("Chaque pierre se pose à la main, puis se place aux flèches : serti à grains, clos, à griffes, étoilé, ou un rang de pierres."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    stones.forEach { (k, e) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).clickable { m.pick("elem:${k + 1}", e.optString("label")) }.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Thumbs.get(ctx, "gems", e.optString("gem", "diamant"))?.let { Image(it.asImageBitmap(), null, Modifier.size(34.dp).clip(RoundedCornerShape(6.dp))) }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(e.optString("label"), color = C.text, fontSize = 13.5.sp)
                Text(tr("{0} · {1} mm", cat.gem(e.optString("gem", "diamant")).name, fmt(e.num("size", defaultSize(e.optString("type"))))), color = C.text2, fontSize = 11.sp)
            }
            Box(Modifier.size(36.dp).clip(CircleShape).clickable { m.pick("", ""); m.edit(r.withElements(r.elements.filterIndexed { i, _ -> i != k })) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.size(18.dp))
            }
        }
    }
}
internal fun isStoneMotif(type: String) = type.startsWith("pierre-") || type == "rang-pierres"

/** Tous les réglages d'un motif sélectionné. */
@Composable
internal fun ElementEditor(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val k = m.elemIndex; val e = m.ring.elements.getOrNull(k) ?: return
    if (e.optString("type") == "fil") {                 // fil dessiné sur la bague (mode Dessin)
        PartMetal(cat, m.ring, e.optString("metal").ifBlank { null }) { v -> m.edit(m.ring.withElement(k, "metal", v)) }
        ValueSlider(tr("Épaisseur du fil"), e.num("r", 0.5) * 2, 0.5..3.0, tr("mm Ø"), step = 0.05) { m.edit(m.ring.withElement(k, "r", it / 2)) }
        Text(tr("Fil tracé au doigt sur le métal. Outil Déplacer : flèches et anneaux pour le décaler ou le tourner ; corbeille rouge pour le retirer."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
        return
    }
    val mo = cat.motif(e.optString("type"))
    ElementLook(m, cat, k)                               // miroir et métal en haut : visibles sans faire défiler
    PlateOrRing(m, k)
    if (m.ring.mode == "libre") ValueSlider(tr("Répéter tout autour"), e.num("repeat", 1.0), 1.0..24.0, "fois", 0, if (e.num("repeat", 1.0) > 1) tr("copies réparties sur tout le tour (jonc décoré partout)") else null, step = 1.0) { m.edit(m.ring.withElement(k, "repeat", if (it <= 1.0) null else it.toInt())) }
    if (isStoneMotif(mo.id)) {                           // pierre d'ornement : la pierre d'abord
        val ctx = LocalContext.current; val g = cat.gem(e.optString("gem", "diamant"))
        PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("elemGem:$k") }
        Label(tr("Taille de la pierre"))
        Chips(listOf("rond", "princesse", "ovale", "poire", "marquise", "coeur", "baguette", "emeraude").map { it to cat.cut(it).label }, e.optString("cut", "rond")) { m.edit(m.ring.withElement(k, "cut", it)) }
        if (mo.id == "rang-pierres") ValueSlider(tr("Nombre de pierres"), e.num("count", 5.0), 1.0..15.0, "", 0, step = 1.0) { m.edit(m.ring.withElement(k, "count", it.toInt())) }
        // lot 3 (d'après Drakon) : rang qui suit un tracé, pavé de surface, micro-cluster
        if (mo.id == "pierre-rang-onde") {
            ValueSlider(tr("Nombre de pierres"), e.num("count", 9.0), 2.0..25.0, "", 0, step = 1.0) { m.edit(m.ring.withElement(k, "count", it.toInt())) }
            ValueSlider(tr("Largeur de la dernière pierre (dégradé)"), e.num("sizeEnd", e.num("size", 1.4)), 0.8..6.0, "mm", step = 0.05) { m.edit(m.ring.withElement(k, "sizeEnd", it)) }
            ValueSlider(tr("Ondulation le long du doigt"), e.num("wave", 0.8), 0.0..3.0, "mm", step = 0.05) { m.edit(m.ring.withElement(k, "wave", it)) }
            ValueSlider(tr("Nombre d’ondes"), e.num("waves", 1.0), 0.5..4.0, "", 1, step = 0.5) { m.edit(m.ring.withElement(k, "waves", it)) }
        }
        if (mo.id == "pierre-pave") {
            Label(tr("Forme du pavé")); Chips(listOf("ovale" to tr("Ovale"), "rectangle" to tr("Rectangle")), e.optString("shape", "ovale")) { m.edit(m.ring.withElement(k, "shape", it)) }
            ValueSlider(tr("Largeur couverte"), e.num("width", 6.0), 2.0..18.0, "mm", 1, step = 0.1) { m.edit(m.ring.withElement(k, "width", it)) }
            ValueSlider(tr("Longueur couverte (le long du doigt)"), e.num("length", 6.0), 2.0..20.0, "mm", 1, step = 0.1) { m.edit(m.ring.withElement(k, "length", it)) }
            Text(tr("Pierres en quinconce, au ras du métal, tenues par un grain entre trois pierres ; jamais deux pierres qui se touchent."), color = C.text2, fontSize = 11.5.sp)
        }
        if (mo.id == "pierre-cluster") {
            ValueSlider(tr("Pierres de la couronne"), e.num("sizeRing", 1.0), 0.6..3.0, "mm", step = 0.05) { m.edit(m.ring.withElement(k, "sizeRing", it)) }
            ValueSlider(tr("Nombre (au plus)"), e.num("count", 8.0), 5.0..16.0, "", 0, step = 1.0) { m.edit(m.ring.withElement(k, "count", it.toInt())) }
        }
    }
    ElementPlacement(m, k)
    ElementSize(m, k)
    if (mo.id != "boule") ElementThick(m, k)
    ElementTilt(m, k)
    if (mo.id == "fleur" || mo.id == "marguerite") {
        Label(tr("Pétales"))
        val opts = if (mo.id == "fleur") listOf(4, 5, 6, 8) else listOf(8, 10, 12, 16)
        Chips(opts.map { it.toString() to "$it" }, e.optInt("petals", mo.petals).toString()) { m.edit(m.ring.withElement(k, "petals", it.toInt())) }
    }
    if (mo.id == "fleur") {
        val d = e.num("stoneD", mo.stoneD)
        Toggle(tr("Pierre sertie au cœur"), d > 0, tr("Serti clos dans le bouton de la fleur")) { m.edit(m.ring.withElement(k, "stoneD", if (it) 2.0 else 0.0)) }
        if (d > 0) {
            ValueSlider(tr("Ø de la pierre"), d, 1.0..4.0, "mm") { m.edit(m.ring.withElement(k, "stoneD", it)) }
            val g = cat.gem(e.optString("gem", "diamant"))
            PickRow(tr("Pierre du cœur"), g.name, Thumbs.get(LocalContext.current, "gems", g.id)) { onPicker("elemGem:$k") }
        }
    }
    Row(Modifier.padding(top = 10.dp)) { Chip(tr("+ Ajouter un élément"), false) { onPicker("motif") } }
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KeepChip("element", e.optString("label").ifBlank { mo.label }, e)
        Chip(tr("Dupliquer en symétrie"), false) {
            // vraie symétrie : position et angle opposés, et motif retourné (une feuille qui penche à gauche penchera à droite)
            val c = JSONObject(e.toString()).put("th", -e.num("th", 0.0)).put("rot", 180 - e.num("rot", 0.0)).put("mirror", !e.optBoolean("mirror")).put("label", e.optString("label") + tr(" (symétrie)"))
            m.edit(m.ring.withElements(m.ring.elements + c)); m.pick("elem:${m.ring.elements.size}", c.optString("label"))
        }
        Chip(tr("Dupliquer"), false) {
            val c = JSONObject(e.toString()).put("th", e.num("th", 0.0) + 0.35).put("label", e.optString("label") + tr(" (copie)"))
            m.edit(m.ring.withElements(m.ring.elements + c)); m.pick("elem:${m.ring.elements.size}", c.optString("label"))
        }
        Chip(tr("Retirer"), false) { val r = m.ring; m.pick("", ""); m.edit(r.withElements(r.elements.filterIndexed { i, _ -> i != k })) }
    }
}

@Composable
internal fun ElementPlacement(m: EditorModel, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    fun set(key: String, v: Any) = m.edit(m.ring.withElement(k, key, v))
    if (e.optString("on") == "plateau" && m.ring.mode == "chevaliere") ValueSlider(tr("Position en largeur du plateau"), e.num("px", 0.0), -8.0..8.0, "mm") { set("px", it) }
    else ValueSlider(tr("Position sur l’anneau"), Math.toDegrees(e.num("th", 0.0)), -180.0..180.0, tr("° du sommet"), 0, step = 1.0) { set("th", Math.toRadians(it)) }
    ValueSlider(tr("Décalage le long du doigt"), e.num("z", 0.0), -3.0..3.0, "mm") { set("z", it) }
    ValueSlider(tr("Hauteur au-dessus du corps"), e.num("h", 0.0), -0.5..2.0, "mm", hint = tr("0 = posé et soudé sur le corps")) { set("h", it) }
    ValueSlider(tr("Rotation"), e.num("rot", 0.0), -180.0..180.0, "°", 0, step = 5.0) { set("rot", it) }
}
@Composable
internal fun ElementSize(m: EditorModel, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    if (e.optString("type") == "texte") { ValueSlider(tr("Hauteur des lettres"), e.num("textSize", 1.6), 0.8..6.0, "mm", 1, step = 0.1) { m.edit(m.ring.withElement(k, "textSize", it)) }; return }
    if (e.optString("type") in listOf("gravure", "image")) { ValueSlider(tr("Largeur du motif"), e.num("size", 8.0), 1.5..20.0, "mm", 1, step = 0.1) { m.edit(m.ring.withElement(k, "size", it)) }; return }
    val size = e.num("size", defaultSize(e.optString("type")))
    if (isStoneMotif(e.optString("type"))) ValueSlider(tr("Largeur de la pierre"), size, 0.8..6.0, "mm", hint = tr("{0} ct environ (diamant rond)", fmt(carats(size), 3))) { m.edit(m.ring.withElement(k, "size", it)) }
    else ValueSlider(tr("Taille"), size, 1.0..14.0, "mm") { m.edit(m.ring.withElement(k, "size", it)) }
}
@Composable
internal fun ElementThick(m: EditorModel, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    val t = e.num("thick", defaultThick(e.optString("type")))
    ValueSlider(tr("Épaisseur du métal"), t, 0.3..1.6, "mm", hint = if (t < 0.5) tr("fin : à vérifier avec le fondeur") else null) { m.edit(m.ring.withElement(k, "thick", it)) }
}
@Composable
internal fun ElementTilt(m: EditorModel, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    ValueSlider(tr("Inclinaison"), e.num("tilt", 0.0), -40.0..40.0, "°", 0, tr("relève un bout du motif"), step = 2.0) { m.edit(m.ring.withElement(k, "tilt", it)) }
}
// Tailles et épaisseurs par défaut (mêmes valeurs que MOTIF_DEFAULTS du moteur, recopiées dans catalog.json).
private var motifDefaults: Map<String, Pair<Double, Double>> = emptyMap()
internal fun rememberMotifDefaults(cat: Catalog) { if (motifDefaults.isEmpty()) motifDefaults = cat.motifs.associate { it.id to (it.size to it.thick) } }
private fun defaultSize(type: String) = motifDefaults[type]?.first ?: 5.0
private fun defaultThick(type: String) = motifDefaults[type]?.second ?: 0.7

// ---------------- Chatons ajoutés ----------------

@Composable
internal fun SideEditor(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val k = m.sideIndex; val s = m.ring.sides.getOrNull(k) ?: return
    ValueSlider(tr("Position sur l’anneau"), Math.toDegrees(s.optDouble("th", 0.0)), -150.0..150.0, tr("° du sommet"), 0, step = 1.0) { m.hSet("th", Math.toRadians(it)) }
    SideStonePanel(m, cat, onPicker)
    ChatonParts(m, top = true, low = true)
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KeepChip("chaton", s.optString("label").ifBlank { tr("Chaton") }, s)
        Chip(tr("Retirer ce chaton"), false) { val r = m.ring; m.pick("", ""); m.edit(r.withSides(r.sides.filterIndexed { i, _ -> i != k })) }
    }
}

/** Pierre d'un chaton ajouté : n'importe quelle pierre du catalogue, sa taille, son serti, ses griffes. */
@Composable
internal fun SideStonePanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val k = m.sideIndex; val s = m.ring.sides.getOrNull(k) ?: return
    val gem = cat.gem(s.optString("gem").ifBlank { m.ring.str("gem", "diamant") }); val cut = cat.cut(s.optString("cut", "rond"))
    SideMetal(m, cat)
    PickRow(tr("Pierre"), gem.name, Thumbs.get(ctx, "gems", gem.id)) { onPicker("sideGem:$k") }
    PickRow(tr("Taille"), cut.label, Thumbs.get(ctx, "cuts", cut.id)) { onPicker("sideCut:$k") }
    StoneSize(m)
    val set = s.optString("setting", "griffes")
    Label(tr("Serti")); Chips(cat.settings.filter { it.id !in listOf("tension", "invisible", "illusion") }.map { it.id to it.label }, set) { m.hSet("setting", it) }
    if (set == "clos" || set == "clos-ras") Toggle(tr("Perlage (millegrain)"), s.optBoolean("millegrain"), tr("Petites billes au bord du serti")) { m.hSet("millegrain", it) }
    if (set.startsWith("griff") || set == "couronne" || set == "tulipe") {
        // mêmes nombres que le moteur : sur une marquise, un nombre pair, pour une griffe en face de chaque griffe
        val ch = cut.prongChoices(set); val n = s.optInt("prongs", 4).let { p -> ch.minByOrNull { kotlin.math.abs(it - p) } ?: p }
        Label(tr("Griffes")); Chips(ch.map { it.toString() to "$it" }, n.toString()) { m.hSet("prongs", it.toInt()) }
        if (cut.pointed) Text(tr("Une griffe en V sur chaque pointe, les autres réparties en miroir."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

/** Miroir (sauf pierres d'ornement) et métal d'un élément : affichés avec l'outil Choisir comme avec l'outil Déplacer. */
@Composable
internal fun ElementLook(m: EditorModel, cat: Catalog, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    if (!isStoneMotif(e.optString("type"))) {
        val on = e.optBoolean("mirror")
        Row(Modifier.padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Chip(if (on) tr("⇋ Miroir : retourné") else tr("⇋ Miroir"), on) { m.edit(m.ring.withElement(k, "mirror", !on)) }
            Text(tr("retourne le motif gauche ↔ droite"), color = C.text2, fontSize = 11.sp)
        }
    }
    PartMetal(cat, m.ring, e.optString("metal").ifEmpty { null }) { m.edit(m.ring.withElement(k, "metal", it)) }
}
@Composable
internal fun SideMetal(m: EditorModel, cat: Catalog) {
    val s = m.ring.sides.getOrNull(m.sideIndex) ?: return
    PartMetal(cat, m.ring, s.optString("metal").ifEmpty { null }) { m.hSet("metal", it) }
}

/** Métal d'une partie (élément, chaton) : celui de la bague, ou un autre métal fondu à part puis soudé. */
@Composable
internal fun PartMetal(cat: Catalog, ring: Ring, current: String?, onSet: (String?) -> Unit) {
    Label(tr("Métal de cette partie"))
    Chips(listOf("" to tr("Comme la bague ({0})", cat.metal(ring.str("metal", "jaune")).label)) + cat.metals.map { it.id to it.label }, current ?: "") { onSet(it.ifEmpty { null }) }
}

/** Largeur de la pierre sélectionnée : pierre centrale (center) ou pierre d'un chaton ajouté (d). */
@Composable
internal fun StoneSize(m: EditorModel) {
    if (m.chatonKey == "main") ValueSlider(tr("Largeur de la pierre"), m.ring.num("center", 6.5), 2.0..14.0, "mm") { m.edit(m.ring.with("center", it)) }
    else ValueSlider(tr("Largeur de la pierre"), m.hNum("d", 3.5), 1.5..10.0, "mm", hint = tr("{0} ct environ (diamant rond)", fmt(carats(m.hNum("d", 3.5))))) { m.hSet("d", it) }
}

// ---------------- Chevalière ----------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlateauPanel(m: EditorModel, cat: Catalog) {
    val ctx = LocalContext.current; val r = m.ring
    val shape = r.at("signet.shape") as? String ?: "ovale"
    Label(tr("Forme du plateau"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        cat.plateaux.forEach { pl ->
            val on = pl.id == shape
            Column(Modifier.width(74.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).border(if (on) 2.dp else 1.dp, if (on) C.gold else C.line, RoundedCornerShape(10.dp)).clickable {
                var n = r.with("signet.shape", pl.id)
                if (pl.id == "rectangle" && abs(r.numAt("signet.l", 13.0) - r.numAt("signet.w", 11.0)) < 2.5) n = n.with("signet.w", 10.0).with("signet.l", 14.0)
                m.edit(n)
            }.padding(bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Thumbs.get(ctx, "plateaux", pl.id)?.let { Image(it.asImageBitmap(), pl.label, Modifier.fillMaxWidth().aspectRatio(it.width.toFloat() / it.height)) }
                Text(pl.label, color = if (on) C.gold2 else Color(0xFFCFCAC0), fontSize = 10.5.sp)
            }
        }
    }
    SignetBody(m, cat)
    PlateauSize(m)
    ValueSlider(tr("Arrondi du bord"), r.numAt("signet.bevel", 0.7), 0.0..1.5, "mm") { m.edit(r.with("signet.bevel", it)) }
    Toggle(tr("Perlage (millegrain) autour du plateau"), r.at("signet.millegrain") as? Boolean ?: false, tr("Rangée de petites billes au bord du plat")) { m.edit(r.with("signet.millegrain", it)) }
    Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, r.str("metal", "jaune")) { m.edit(r.with("metal", it)) }
}
@Composable
internal fun PlateauSize(m: EditorModel) {
    val r = m.ring; val shape = r.at("signet.shape") as? String ?: "ovale"; val sym = shape == "rond" || shape == "carre"
    ValueSlider(if (sym) tr("Diamètre / côté du plateau") else tr("Largeur du plateau"), r.numAt("signet.w", 11.0), 7.0..18.0, "mm", 1, step = 0.1) { m.edit(r.with("signet.w", it)) }
    if (!sym) ValueSlider(tr("Longueur du plateau (le long du doigt)"), r.numAt("signet.l", 13.0), 7.0..20.0, "mm", 1, step = 0.1) { m.edit(r.with("signet.l", it)) }
    ValueSlider(tr("Hauteur du plateau"), r.numAt("signet.h", 2.4), 1.0..5.0, "mm", 1, tr("au-dessus du corps"), step = 0.1) { m.edit(r.with("signet.h", it)) }
}

@Composable
internal fun FacePanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val r = m.ring; val face = r.at("signet.face") as? String ?: "gravure"
    Label(tr("Dessus du plateau"))
    Chips(listOf("gravure" to tr("Monogramme"), "pierre" to tr("Pierre sertie"), "lisse" to tr("Lisse")), face) { m.edit(r.with("signet.face", it)) }
    when (face) {
        "gravure" -> {
            var text by remember(r.at("signet.text")) { mutableStateOf(r.at("signet.text") as? String ?: "") }
            OutlinedTextField(text, { v -> text = v.take(6); m.edit(m.ring.with("signet.text", text)) }, label = { Text(tr("Initiales (6 lettres au plus)")) }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Label(tr("Police")); Chips(cat.fonts.map { it.id to it.label }, r.at("signet.font") as? String ?: "serif") { m.edit(r.with("signet.font", it)) }
            Label(tr("Gravure")); Chips(listOf("creux" to tr("En creux"), "relief" to tr("En relief")), r.at("signet.textMode") as? String ?: "creux") { m.edit(r.with("signet.textMode", it)) }
            Toggle(tr("Inversée pour cachet"), r.at("signet.mirror") as? Boolean ?: false, tr("Lettres en miroir : l’empreinte dans la cire se lit à l’endroit")) { m.edit(r.with("signet.mirror", it)) }
            ValueSlider(tr("Taille des lettres"), r.numAt("signet.textSize", 0.85) * 100, 30.0..100.0, "% du plateau", 0, step = 5.0) { m.edit(r.with("signet.textSize", it / 100)) }
            if ((r.at("signet.textMode") as? String ?: "creux") == "creux") ValueSlider(tr("Profondeur de gravure"), r.numAt("signet.depth", 0.45), 0.2..0.8, "mm") { m.edit(r.with("signet.depth", it)) }
        }
        "pierre" -> {
            val ctx = LocalContext.current
            val g = cat.gem(r.at("signet.gem") as? String ?: "onyx"); val c = cat.cut(r.at("signet.cut") as? String ?: "cabochon-ovale")
            PickRow(tr("Pierre"), g.name, Thumbs.get(ctx, "gems", g.id)) { onPicker("signetGem") }
            PickRow(tr("Taille"), c.label, Thumbs.get(ctx, "cuts", c.id)) { onPicker("signetCut") }
            ValueSlider(tr("Largeur de la pierre"), r.numAt("signet.stoneD", 7.0), 3.0..14.0, "mm", hint = tr("limitée au plateau, serti clos")) { m.edit(r.with("signet.stoneD", it)) }
        }
        else -> Text(tr("Plateau poli, prêt pour une gravure à la main."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

/**
 * Modèles de bélière (moteur : cfg.bail.type, engine/src/bail.js et ring.js) — demande de Sébastien : « ce qui se fait
 * de mieux sur le marché ». Gamme des catalogues d'apprêts joaillerie : fils (anneau, double, perlée, goutte, cœur, en V)
 * et bandes (effilée soudée, cannelée, pavée, ruban, coulissante), avec les réglages d'un « bail builder » de CAO.
 */
internal val BAILS = listOf("anneau" to tr("Anneau"), "double" to tr("Double anneau"), "perlee" to tr("Perlée"), "goutte" to tr("Goutte"), "coeur" to tr("Cœur"), "v" to tr("En V"),
    "effilee" to tr("Effilée"), "cannelee" to tr("Cannelée"), "pavee" to tr("Pavée"), "ruban" to tr("Ruban"), "coulissante" to tr("Coulissante"))
private val BAIL_HINTS = mapOf(
    "anneau" to tr("Anneau rond en travers : le classique, discret."),
    "double" to tr("Anneau de jonction à plat puis bélière en travers : le pendentif reste bien de face."),
    "perlee" to tr("Anneau classique coiffé de trois grains."),
    "goutte" to tr("Boucle en goutte, pointe vers la pierre : élégante sur une poire ou un ovale."),
    "coeur" to tr("Cœur ajouré de face, anneau au creux du cœur : pendentif cadeau, fête des mères."),
    "v" to tr("Deux bras en V saisissent la pointe : fait pour la poire et la marquise."),
    "effilee" to tr("Bande effilée soudée, large en haut, fine au pendentif : la bélière de haute joaillerie."),
    "cannelee" to tr("Bande effilée nervurée de cannelures : accroche la lumière."),
    "pavee" to tr("Bande effilée sertie d’un rang de diamants sur la face avant (pierre d’accompagnement)."),
    "ruban" to tr("Bande droite plate et large, allure moderne."),
    "coulissante" to tr("Tube large : le pendentif coulisse sur la chaîne sans balancer."))
private val BAIL_BANDS = setOf("effilee", "cannelee", "pavee", "ruban", "coulissante")

/** Bélière du pendentif : modèle (vignettes), passage de chaîne, épaisseur, largeur, effilement, hauteur, diamants. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BailPanel(m: EditorModel) {
    val r = m.ring; val ctx = LocalContext.current
    val type = (r.at("bail.type") as? String) ?: "anneau"
    Text(tr("La bélière est soudée au cadre du chaton (halo, serti clos ou rail) ; la chaîne passe dedans. Le métal sort en un seul morceau."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
    Label(tr("Modèle de bélière"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BAILS.forEach { (id, label) ->
            val on = id == type
            Column(Modifier.width(74.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).border(if (on) 2.dp else 1.dp, if (on) C.gold else C.line, RoundedCornerShape(10.dp))
                .clickable { m.edit(r.with("bail.type", id)) }.padding(bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Thumbs.get(ctx, "belieres", id)?.let { Image(it.asImageBitmap(), label, Modifier.fillMaxWidth().aspectRatio(it.width.toFloat() / it.height)) }
                Text(label, color = if (on) C.gold2 else Color(0xFFCFCAC0), fontSize = 10.5.sp, maxLines = 1)
            }
        }
    }
    Text(BAIL_HINTS[type] ?: "", color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp, bottom = 6.dp))
    val size = r.numAt("bail.size", 4.4); val thick = r.numAt("bail.thick", 1.2)
    ValueSlider(if (type in BAIL_BANDS) tr("Ouverture de la bélière") else tr("Diamètre de la bélière"), size, 2.5..8.0, "mm", 1, tr("passage de la chaîne : {0} mm", fmt(size - thick)), step = 0.1) { m.edit(r.with("bail.size", it)) }
    ValueSlider(if (type in BAIL_BANDS) tr("Épaisseur de la bande") else tr("Épaisseur du fil"), thick, 0.7..2.2, "mm", step = 0.05) { m.edit(r.with("bail.thick", it)) }
    if (type in BAIL_BANDS) ValueSlider(tr("Largeur"), r.numAt("bail.width", if (type == "coulissante") size * 1.1 else if (type == "ruban") size * 0.4 else size * 0.55), 1.2..9.0, "mm", 1, step = 0.1) { m.edit(r.with("bail.width", it)) }
    if (type in setOf("effilee", "cannelee", "pavee")) ValueSlider(tr("Effilement"), r.numAt("bail.taper", 0.45) * 100, 25.0..100.0, "% en bas", 0, tr("100 % = bande droite"), step = 5.0) { m.edit(r.with("bail.taper", it / 100)) }
    ValueSlider(tr("Hauteur au-dessus du pendentif"), r.numAt("bail.gap", 0.9), 0.3..3.0, "mm", 1, step = 0.1) { m.edit(r.with("bail.gap", it)) }
    if (type == "pavee") ValueSlider(tr("Ø des diamants"), r.numAt("bail.stone", 1.1), 0.8..2.0, "mm", 2, tr("{0} ct / pierre · plus la bélière est grande, plus elle en reçoit", fmt(carats(r.numAt("bail.stone", 1.1)), 3)), step = 0.05) { m.edit(r.with("bail.stone", it)) }
}

/** Boucles d'oreilles (phase 3, 01/12/2026, demande de Sébastien) : l'attache soudée au chaton. Vendues par paire. */
@Composable
internal fun EarringPanel(m: EditorModel, cat: Catalog) {
    val r = m.ring; val e = r.json().optJSONObject("earring") ?: JSONObject(); val type = e.optString("type", "puce")
    fun set(key: String, v: Any?) = m.edit(r.with("earring", JSONObject(e.toString()).also { if (v == null) it.remove(key) else it.put(key, v) }))
    Label(tr("Attache"))
    Chips(listOf("puce" to tr("Puce"), "dormeuse" to tr("Dormeuse"), "pendante" to tr("Pendante")), type) { if (it == "pendante") { m.pick("", ""); m.edit(dropFrom(r)) } else set("type", it) }   // pendante : étages articulés (Drop.kt)
    Text(when (type) {
        "puce" -> tr("Tige Ø 0,8 × 11 mm soudée sur une pastille sous le chaton ; la poussette est un apprêt du commerce.")
        "dormeuse" -> tr("Crochet qui passe dans l’oreille et redescend derrière ; fermoir à levier en option.")
        else -> tr("Une petite pierre (ou une bille) sur tige à l’oreille, puis la pierre principale suspendue en dessous.")
    }, color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
    when (type) {
        "dormeuse" -> {
            ValueSlider(tr("Hauteur du crochet"), e.optDouble("hook", 12.0), 6.0..20.0, "mm", 1, step = 0.5) { set("hook", it) }
            ValueSlider(tr("Épaisseur du fil"), e.optDouble("wire", 0.8), 0.6..1.2, tr("mm Ø"), step = 0.05) { set("wire", it) }
            Toggle(tr("Fermoir à levier"), e.optBoolean("lever"), tr("Ferme le crochet derrière l’oreille")) { set("lever", it) }
        }
        "pendante" -> {
            Label(tr("Tête (à l’oreille)")); Chips(listOf("pierre" to tr("Petite pierre"), "bille" to tr("Bille d’or")), e.optString("top", "pierre")) { set("top", it) }
            ValueSlider(if (e.optString("top", "pierre") == "bille") tr("Ø de la bille") else tr("Ø de la petite pierre"), e.optDouble("topD", 3.5), 2.0..6.0, "mm", 1, step = 0.1) { set("topD", it) }
            if (e.optString("top", "pierre") != "bille") { Label(tr("Pierre de la tête")); Chips(listOf("diamant", "saphir", "rubis", "emeraude").map { it to cat.gem(it).name }, e.optString("topGem", r.str("gem", "diamant"))) { set("topGem", it) } }
            ValueSlider(tr("Longueur de la liaison"), e.optDouble("len", 8.0), 2.0..30.0, "mm", 1, step = 0.5) { set("len", it) }
            ValueSlider(tr("Épaisseur du fil"), e.optDouble("wire", 0.8), 0.6..1.2, tr("mm Ø"), step = 0.05) { set("wire", it) }
        }
    }
    Text(tr("Vendues par paire : le rapport et le PDF comptent deux boucles."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
}

/** Créole ornée : breloque suspendue (anneau + petite pierre en serti clos) en bas de la créole. */
@Composable
internal fun CharmPanel(m: EditorModel, cat: Catalog) {
    val r = m.ring; val c = r.json().optJSONObject("charm") ?: JSONObject()
    fun set(key: String, v: Any?) = m.edit(r.with("charm", JSONObject(c.toString()).put(key, v)))
    Label(tr("Créole ornée"))
    Toggle(tr("Breloque suspendue"), c.optBoolean("on"), tr("Anneau et petite pierre en serti clos en bas de la créole")) { set("on", it) }
    if (c.optBoolean("on")) {
        ValueSlider(tr("Ø de la pierre"), c.optDouble("d", 4.0), 2.0..8.0, "mm", 1, step = 0.1) { set("d", it) }
        Chips(listOf("diamant", "saphir", "rubis", "emeraude").map { it to cat.gem(it).name }, c.optString("gem", "diamant")) { set("gem", it) }
    }
    Text(tr("Pierres tout autour : « Pavé automatique » ci-dessous, ou pierres d’ornement posées une à une."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
}

/** Bracelets (phase 4, 01/12/2026, demande de Sébastien) : jonc, jonc ouvert à têtes, manchette, tennis, gourmette. */
@Composable
internal fun BraceletPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit, state: EngineState) {
    val r = m.ring; val b = r.json().optJSONObject("bracelet") ?: JSONObject(); val type = b.optString("type", "jonc")
    fun set(key: String, v: Any?) = m.edit(r.with("bracelet", JSONObject(b.toString()).also { if (v == null) it.remove(key) else it.put(key, v) }))
    Label(tr("Modèle de bracelet"))
    Chips(listOf("jonc" to tr("Jonc"), "ouvert" to tr("Jonc ouvert"), "manchette" to tr("Manchette"), "tennis" to tr("Tennis"), "gourmette" to tr("Gourmette")), type) { v ->
        var n = r.with("bracelet", JSONObject(b.toString()).put("type", v))
        if (v == "manchette" && r.str("profile", "confort") == "confort") n = n.with("profile", "plat")
        m.edit(n)
    }
    Text(when (type) {
        "ouvert" -> tr("Jonc ouvert en haut, les deux têtes face à face : billes ou pierres en serti clos.")
        "manchette" -> tr("Bande large ouverte dessous pour passer le poignet ; gravures et pierres à poser ensuite.")
        "tennis" -> tr("Rang de pierres en paniers à 4 griffes tout autour du poignet.")
        "gourmette" -> tr("Mailles gourmette soudées et plaque gravable en haut (gravure « Partout » à l’étape Décor).")
        else -> tr("Jonc fermé : style, profil et diamètre ci-dessous ; motifs et pierres tout autour à l’étape suivante.")
    }, color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
    ValueSlider(tr("Diamètre intérieur"), r.num("innerD", 60.0), 50.0..75.0, "mm", 1, tr("tour de poignet ≈ {0} mm", fmt(r.num("innerD", 60.0) * Math.PI, 0)), step = 0.5) { m.edit(r.with("innerD", it)) }
    when (type) {
        "ouvert", "manchette" -> {
            ValueSlider(tr("Ouverture"), b.optDouble("gap", 25.0), 8.0..45.0, "mm", 0, step = 1.0) { set("gap", it) }
            if (type == "manchette") ValueSlider(tr("Largeur de la manchette"), b.optDouble("width", 22.0), 6.0..45.0, "mm", 1, step = 0.5) { set("width", it) }
            Label(tr("Têtes")); Chips(listOf("bille" to tr("Billes"), "pierre" to tr("Pierres"), "aucun" to tr("Sans")), b.optString("ends", if (type == "ouvert") "bille" else "aucun")) { set("ends", it) }
            if (b.optString("ends", if (type == "ouvert") "bille" else "aucun") != "aucun") ValueSlider(tr("Ø des têtes"), b.optDouble("endD", 6.0), 3.0..14.0, "mm", 1, step = 0.1) { set("endD", it) }
            if (b.optString("ends") == "pierre") Chips(listOf("diamant", "saphir", "rubis", "emeraude").map { it to cat.gem(it).name }, b.optString("endGem", "diamant")) { set("endGem", it) }
        }
        "tennis" -> {
            ValueSlider(tr("Ø des pierres"), b.optDouble("stone", 2.5), 1.5..6.0, "mm", 2, tr("{0} ct / pierre", fmt(carats(b.optDouble("stone", 2.5)), 3)), step = 0.05) { set("stone", it) }
            Chips(listOf("diamant", "saphir", "rubis", "emeraude").map { it to cat.gem(it).name }, b.optString("gem", "diamant")) { set("gem", it) }
        }
        "gourmette" -> {
            ValueSlider(tr("Épaisseur des mailles"), b.optDouble("wire", 1.2), 0.6..2.5, "mm", step = 0.05) { set("wire", it) }
            ValueSlider(tr("Longueur de la plaque"), b.optDouble("plateL", 30.0), 12.0..60.0, "mm", 0, step = 1.0) { set("plateL", it) }
            ValueSlider(tr("Largeur de la plaque"), b.optDouble("plateW", 8.0), 5.0..20.0, "mm", 1, step = 0.5) { set("plateW", it) }
        }
    }
    if (type == "jonc" || type == "ouvert" || type == "manchette") { Gap(4); CorpsPanel(m, cat, onPicker, withSides = false, state = state) }
}

/** Pendentif, étape 1 (phase 5, 01/12/2026) : pièce principale — une pierre sertie, ou une médaille sans pierre. */
@Composable
internal fun PendantMainPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val r = m.ring; val md = r.json().optJSONObject("medal") ?: JSONObject(); val isMedal = md.optBoolean("on")
    fun set(key: String, v: Any?) = m.edit(r.with("medal", JSONObject(md.toString()).put(key, v)))
    Label(tr("Pièce principale")); Chips(listOf("pierre" to tr("Pierre sertie"), "medaille" to tr("Médaille sans pierre")), if (isMedal) "medaille" else "pierre") { set("on", it == "medaille") }
    if (!isMedal) { ChatonPanel(m, cat, state, onPicker); return }
    Label(tr("Forme de la médaille"))
    Chips(listOf("rond" to tr("Ronde"), "ovale" to tr("Ovale"), "coeur" to tr("Cœur"), "carre" to tr("Carrée"), "ecusson" to tr("Écusson")), md.optString("shape", "rond")) { set("shape", it) }
    ValueSlider(tr("Largeur"), md.optDouble("w", 16.0), 6.0..35.0, "mm", 1, step = 0.5) { set("w", it) }
    if (md.optString("shape", "rond") !in listOf("rond", "carre")) ValueSlider(tr("Hauteur"), md.optDouble("l", 20.0), 6.0..45.0, "mm", 1, step = 0.5) { set("l", it) }
    ValueSlider(tr("Épaisseur"), md.optDouble("t", 1.2), 0.6..3.0, "mm", step = 0.05) { set("t", it) }
    Toggle(tr("Rebord en relief"), md.optBoolean("rim"), tr("Fil d’encadrement autour de la face")) { set("rim", it) }
    Text(tr("La face se grave à l’étape Décor : texte, monogramme, image ou motif (« Posé sur : Partout »)."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
}

/** Pendentif, étape 2 : cadre de forme libre autour de la pierre (relié par des rayons), simple ou double. */
@Composable
internal fun FramePanel(m: EditorModel) {
    val r = m.ring; val f = r.json().optJSONObject("frame") ?: JSONObject(); val shape = f.optString("shape", "aucun")
    fun set(key: String, v: Any?) = m.edit(r.with("frame", JSONObject(f.toString()).put(key, v)))
    Label(tr("Cadre autour de la pierre"))
    Chips(listOf("aucun" to tr("Sans"), "cercle" to tr("Cercle"), "ovale" to tr("Ovale"), "coeur" to tr("Cœur"), "etoile" to tr("Étoile"), "goutte" to tr("Goutte"), "losange" to tr("Losange")), shape) { set("shape", it) }
    if (shape != "aucun") {
        ValueSlider(tr("Taille du cadre"), f.optDouble("size", 18.0), 8.0..45.0, "mm", 1, tr("le cadre reste toujours autour de la pierre"), step = 0.5) { set("size", it) }
        ValueSlider(tr("Épaisseur du fil"), f.optDouble("wire", 1.0), 0.6..2.5, tr("mm Ø"), step = 0.05) { set("wire", it) }
        ValueSlider(tr("Rayons de liaison"), f.optDouble("spokes", 4.0), 2.0..8.0, "", 0, step = 1.0) { set("spokes", it.toInt()) }
        Toggle(tr("Double cadre"), f.optBoolean("double"), tr("Un second contour à l’intérieur du premier")) { set("double", it) }
    }
}

// ---------------- Ma bibliothèque (lot 5) ----------------

/** « Garder » : met l'élément, le chaton ou la composition dans la bibliothèque de l'app. */
@Composable
internal fun KeepChip(kind: String, name: String, data: JSONObject, label: String = tr("Garder dans ma bibliothèque")) {
    val ctx = LocalContext.current
    Chip(label, false) { fr.gemsofrod.cad.Library.add(ctx, name, kind, data); android.widget.Toast.makeText(ctx, tr("« {0} » gardé dans ma bibliothèque", name), android.widget.Toast.LENGTH_SHORT).show() }
}

/** Accès à la bibliothèque, et « garder toute la composition » quand il y a des éléments posés. */
@Composable
internal fun LibraryRow(m: EditorModel, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val r = m.ring
    val n = remember(r) { fr.gemsofrod.cad.Library.all(ctx).size }
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip(tr("Ma bibliothèque ({0})", n), false) { onPicker("bibliotheque") }
        if (r.elements.isNotEmpty() || r.sides.isNotEmpty())
            KeepChip("composition", m.project.name.ifBlank { tr("Composition") }, JSONObject().put("elements", org.json.JSONArray(r.elements)).put("sides", org.json.JSONArray(r.sides)), tr("Garder toute la composition"))
    }
}
