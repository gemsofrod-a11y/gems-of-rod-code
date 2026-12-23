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
import androidx.compose.foundation.layout.height
import androidx.compose.ui.layout.ContentScale
import fr.gemsofrod.cad.Images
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.Thumbs
import org.json.JSONObject
import kotlin.math.PI

// Gravures (demande de Sébastien, 30/11/2026) : un motif ou un texte se pose comme un calque sur la
// bague (plateau, dessus ou intérieur de l'anneau), se place, puis « Graver » l'incruste dans le métal.
// Côté moteur : engine/src/engrave.js. Un élément de type « gravure » ou « texte » dans ring.elements.

internal fun isEngraving(type: String) = type == "gravure" || type == "texte" || type == "image"
private fun JSONObject.d(k: String, def: Double) = if (has(k)) optDouble(k, def) else def

/** Support par défaut : le plateau d'une chevalière, sinon le flanc de l'anneau (le dessus porte le chaton). */
private fun defaultOn(r: Ring) = if (r.jewel == "pendentif" || r.jewel == "dessin" || r.jewel == "boucle" || (r.at("bracelet.type") as? String) in listOf("gourmette", "tennis")) "libre" else if (r.mode == "chevaliere") "plateau" else "anneau"

internal fun addEngraving(m: EditorModel, cat: Catalog, pattern: String?) {
    val r = m.ring; val text = pattern == null
    val n = r.elements.count { it.optString("type") == if (text) "texte" else "gravure" }
    val label = (if (text) tr("Texte") else cat.engraving(pattern!!).label) + if (n > 0) " ${n + 1}" else ""
    val on = defaultOn(r)
    val e = JSONObject().put("type", if (text) "texte" else "gravure").put("label", label).put("on", on).put("engraved", false)
        .put("th", if (on == "anneau") 0.9 else 0.0)
    if (text) e.put("text", if (r.mode == "chevaliere") (if (fr.gemsofrod.cad.BuildConfig.FLAVOR == "play") tr("Initiales") else tr("Gems of Rod")) else tr("Pour toujours")).put("font", "anglaise").put("textSize", if (on == "plateau") 2.0 else 1.4)
    else e.put("pattern", pattern).put("size", if (on == "plateau") 8.0 else 5.0)
    m.edit(r.withElements(r.elements + e))
    m.pick("elem:${r.elements.size + 1}", label)
}

/** Image à graver (logo, armoiries) : nouvel élément, ou nouvelle image pour l'élément k. */
internal fun addImageEngraving(m: EditorModel, img: JSONObject, k: Int = -1) {
    val r = m.ring
    if (k >= 0 && k < r.elements.size) { m.edit(r.withElement(k, "img", img)); return }
    val n = r.elements.count { it.optString("type") == "image" }
    val label = tr("Image gravée") + if (n > 0) " ${n + 1}" else ""
    val on = defaultOn(r)
    val e = JSONObject().put("type", "image").put("label", label).put("on", on).put("engraved", false).put("img", img)
        .put("th", if (on == "anneau") 0.9 else 0.0).put("size", if (on == "plateau") 8.0 else 4.0).put("threshold", 128)
    m.edit(r.withElements(r.elements + e))
    m.pick("elem:${r.elements.size + 1}", label)
}
@Composable
private fun imagePreview(e: JSONObject) = remember(e.optJSONObject("img")?.optString("data")?.length, e.optInt("threshold", 128), e.optBoolean("invert")) {
    Images.preview(e.optJSONObject("img"), e.optInt("threshold", 128), e.optBoolean("invert"))
}

/** Liste des gravures et boutons d'ajout (motif à graver, texte). */
@Composable
internal fun EngravePanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val r = m.ring
    Label(tr("Gravures et textes"))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GoldButton(tr("Motif à graver ({0})", cat.engravings.size), Modifier.weight(1f)) { onPicker("gravure") }
        GoldButton(tr("Écrire un texte"), Modifier.weight(1f)) { addEngraving(m, cat, null) }
    }
    Row(Modifier.padding(top = 8.dp)) { GoldButton(tr("Graver une image (logo, blason, dessin)"), Modifier.fillMaxWidth()) { onPicker("image") } }
    val list = r.elements.withIndex().filter { isEngraving(it.value.optString("type")) }
    if (list.isEmpty()) Text(tr("Le motif ou le texte se pose d’abord en calque bleu, que l’on place sur la bague ; « Graver » l’incruste ensuite dans le métal."),
        color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    list.forEach { (k, e) ->
        val done = e.optBoolean("engraved")
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).clickable { m.pick("elem:${k + 1}", e.optString("label")) }.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            val bmp = when (e.optString("type")) { "texte" -> Thumbs.get(ctx, "fonts", e.optString("font", "anglaise")); "image" -> imagePreview(e); else -> Thumbs.get(ctx, "gravures", e.optString("pattern")) }
            bmp?.let { Image(it.asImageBitmap(), null, Modifier.size(40.dp, 34.dp).clip(RoundedCornerShape(6.dp))) }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(if (e.optString("type") == "texte") "« ${e.optString("text").replace('\n', ' ')} »" else e.optString("label"), color = C.text, fontSize = 13.5.sp, maxLines = 1)
                Text((if (done) (if (e.optBoolean("relief")) tr("En relief") else tr("Gravé en creux")) else tr("Calque, pas encore gravé")) + " · " + onLabel(e.optString("on", defaultOn(r))),
                    color = if (done) C.gold2 else C.text2, fontSize = 11.sp)
            }
            Box(Modifier.size(36.dp).clip(CircleShape).clickable { m.pick("", ""); m.edit(r.withElements(r.elements.filterIndexed { i, _ -> i != k })) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Delete, tr("Retirer"), tint = C.text2, modifier = Modifier.size(18.dp))
            }
        }
    }
}
private fun onLabel(on: String) = when (on) { "plateau" -> "plateau"; "interieur" -> tr("intérieur de l’anneau"); "libre" -> tr("posé librement"); else -> tr("dessus de l’anneau") }

@Composable
private fun GoldButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(modifier.clip(RoundedCornerShape(12.dp)).background(C.gold).clickable(onClick = onClick).padding(vertical = 11.dp, horizontal = 6.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Add, null, tint = Color(0xFF1A1408), modifier = Modifier.size(17.dp))
        Text(" $text", color = Color(0xFF1A1408), fontSize = 13.sp, maxLines = 1)
    }
}

/** Le bouton « Graver » (ou « Retirer la gravure ») : en haut des réglages d'une gravure, avec tous les outils. */
@Composable
internal fun EngraveButton(m: EditorModel, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    val done = e.optBoolean("engraved")
    if (!done) Row(Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(12.dp)).background(C.gold).clickable { m.edit(m.ring.withElement(k, "engraved", true)) }.padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.Center) { Text(tr("Graver"), color = Color(0xFF1A1408), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    else Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(if (e.optBoolean("relief")) tr("✓ Incrusté en relief") else tr("✓ Gravé dans le métal"), color = C.gold2, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Chip(tr("Revenir au calque"), false) { m.edit(m.ring.withElement(k, "engraved", false)) }
    }
}

/** Tous les réglages d'une gravure ou d'un texte sélectionné. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EngraveEditor(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val k = m.elemIndex; val e = m.ring.elements.getOrNull(k) ?: return
    fun set(key: String, v: Any?) = m.edit(m.ring.withElement(k, key, v))
    val text = e.optString("type") == "texte"; val r = m.ring
    EngraveButton(m, k)
    if (text) {
        var value by remember(k, e.optString("text")) { mutableStateOf(e.optString("text")) }
        OutlinedTextField(value, { v -> value = v.take(60).lines().take(3).joinToString("\n"); set("text", value) }, label = { Text(tr("Texte à graver (3 lignes au plus)")) },
            modifier = Modifier.fillMaxWidth(), maxLines = 3)
        Label(tr("Police"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cat.fonts.forEach { f ->
                val on = f.id == e.optString("font", "anglaise")
                Column(Modifier.width(102.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).border(if (on) 2.dp else 1.dp, if (on) C.gold else C.line, RoundedCornerShape(10.dp)).clickable { set("font", f.id) }.padding(bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Thumbs.get(ctx, "fonts", f.id)?.let { Image(it.asImageBitmap(), f.label, Modifier.fillMaxWidth().aspectRatio(it.width.toFloat() / it.height)) }
                    Text(f.label, color = if (on) C.gold2 else Color(0xFFCFCAC0), fontSize = 10.5.sp, maxLines = 1)
                }
            }
        }
        ValueSlider(tr("Hauteur des lettres"), e.d("textSize", 1.6), 0.8..6.0, "mm", 1, hint = if (e.d("textSize", 1.6) < 1.0) tr("petit : lisible à la loupe") else null, step = 0.1) { set("textSize", it) }
        if (e.optString("font") in listOf("fleurie", "anglaise", "parisienne", "calligraphie")) Text(tr("Écriture fine : préférer 1,5 mm de hauteur ou plus pour une gravure nette à la fonte."), color = C.text2, fontSize = 11.sp)
    } else if (e.optString("type") == "image") {
        imagePreview(e)?.let { Image(it.asImageBitmap(), tr("Image telle qu’elle sera gravée"), Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2), contentScale = ContentScale.Fit) }
        Row(Modifier.padding(top = 6.dp)) { Chip(tr("Changer d’image"), false) { onPicker("image:$k") } }
        Text(tr("Sombre = gravé. Une image en noir et blanc bien contrastée (logo, armoiries, dessin au trait) donne la gravure la plus nette."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
        ValueSlider(tr("Seuil clair / foncé"), e.d("threshold", 128.0), 10.0..245.0, "", 0, step = 1.0) { set("threshold", it.toInt()) }
        Toggle(tr("Inverser"), e.optBoolean("invert"), tr("Grave le clair au lieu du foncé")) { set("invert", it) }
        ValueSlider(tr("Largeur de l’image"), e.d("size", 8.0), 1.5..20.0, "mm", 1, step = 0.1) { set("size", it) }
        ValueSlider(tr("Lissage des bords"), e.d("smooth", 0.5) * 100, 0.0..150.0, "%", 0, step = 10.0) { set("smooth", it / 100) }
    } else {
        val g = cat.engraving(e.optString("pattern"))
        PickRow(tr("Motif"), g.label, Thumbs.get(ctx, "gravures", g.id)) { onPicker("gravureType:$k") }
        ValueSlider(tr("Largeur du motif"), e.d("size", 8.0), 1.5..20.0, "mm", 1, step = 0.1) { set("size", it) }
        ValueSlider(tr("Étirer en hauteur"), e.d("stretch", 1.0) * 100, 50.0..200.0, "%", 0, step = 5.0) { set("stretch", it / 100) }
        ValueSlider(tr("Épaisseur du trait"), e.d("line", 0.3), 0.15..0.8, "mm", hint = if (e.d("line", 0.3) < 0.25) tr("trait fin : à valider avec le graveur") else null, step = 0.01) { set("line", it) }
    }
    Label(tr("Posé sur"))
    val supports = listOfNotNull("libre" to tr("Partout"), if (r.mode == "chevaliere") "plateau" to tr("Plateau") else null, "anneau" to tr("Dessus de l’anneau"), "interieur" to tr("Intérieur de l’anneau"))
    val on = e.optString("on", defaultOn(r))
    Chips(supports, on) { v ->
        // « Partout » : le calque devient un projecteur placé au gizmo ; il part de là où il était (plateau ou anneau)
        val th: Any? = when (v) { "interieur" -> PI; "anneau" -> if (r.mode != "libre") 0.9 else 0.0
            "libre" -> if (on == "plateau" || (on != "anneau" && on != "interieur" && r.mode == "chevaliere")) null else e.d("th", 0.0); else -> 0.0 }
        m.edit(r.withElement(k, "on", v).withElement(k, "th", th).withElement(k, "off", org.json.JSONArray(listOf(0.0, 0.0, 0.0))).withElement(k, "rot3", org.json.JSONArray(listOf(0.0, 0.0, 0.0))))
        if (v == "libre") m.tool = "deplacer"
    }
    if (on == "libre") {
        Text(tr("Partout : le calque est un projecteur. Les flèches X, Y, Z le déplacent, les trois anneaux l’orientent ; le dessin épouse le métal qu’il rencontre — dessus, flancs, côtés du plateau, épaules, bélière."),
            color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
    } else if (on == "plateau") {
        ValueSlider(tr("Position en largeur"), e.d("px", 0.0), -8.0..8.0, "mm", step = 0.05) { set("px", it) }
    } else ValueSlider(tr("Position sur l’anneau"), Math.toDegrees(e.d("th", if (on == "interieur") PI else 0.0)), -180.0..180.0, tr("° du sommet"), 0, step = 1.0) { set("th", Math.toRadians(it)) }
    if (on != "libre") ValueSlider(tr("Décalage le long du doigt"), e.d("z", 0.0), -8.0..8.0, "mm", step = 0.05) { set("z", it) }
    ValueSlider(tr("Rotation du dessin"), e.d("rot", 0.0), -180.0..180.0, "°", 0, step = 5.0) { set("rot", it) }
    // Déformations (demande de Sébastien, 01/12/2026) : le dessin se plie avant d'être posé sur le métal
    Label(tr("Déformer"))
    ValueSlider(tr("Courbure"), e.d("bend", 0.0) * 100, -100.0..100.0, "%", 0, tr("100 % = le dessin s’enroule en demi-cercle"), step = 5.0) { set("bend", if (it == 0.0) null else it / 100) }
    ValueSlider(tr("Ondulation"), e.d("wave", 0.0), 0.0..2.5, "mm", 2, step = 0.05) { set("wave", if (it == 0.0) null else it) }
    if (e.d("wave", 0.0) > 0) ValueSlider(tr("Nombre d’ondes"), e.d("waveN", 2.0), 0.5..8.0, "", 1, step = 0.5) { set("waveN", it) }
    ValueSlider(tr("Inclinaison"), e.d("shear", 0.0), -50.0..50.0, "°", 0, step = 1.0) { set("shear", if (it == 0.0) null else it) }
    ValueSlider(tr("Évasement"), e.d("taper", 0.0) * 100, -90.0..90.0, "%", 0, tr("le haut s’élargit, le bas se resserre (ou l’inverse)"), step = 5.0) { set("taper", if (it == 0.0) null else it / 100) }
    if (listOf("bend", "wave", "shear", "taper").any { e.has(it) }) Chip(tr("Annuler les déformations"), false) {
        var rr = m.ring; listOf("bend", "wave", "waveN", "shear", "taper").forEach { key -> rr = rr.withElement(k, key, null) }; m.edit(rr)
    }
    Toggle(tr("Miroir"), e.optBoolean("mirror"), if (text) tr("Lettres inversées pour cachet : l’empreinte se lit à l’endroit") else tr("Motif retourné gauche ↔ droite")) { set("mirror", it) }
    Label(tr("Gravure"))
    Chips(listOf("creux" to tr("En creux"), "relief" to tr("En relief")), if (e.optBoolean("relief")) "relief" else "creux") { set("relief", it == "relief") }
    if (!e.optBoolean("relief")) Toggle(tr("Ajourer (percer de part en part)"), e.optBoolean("through"), tr("Les creux traversent le métal : dentelle, voronoï, quadrillage… à vérifier : la bague doit rester d’un seul bloc")) { set("through", it) }
    ValueSlider(if (e.optBoolean("relief")) tr("Hauteur du relief") else tr("Profondeur de gravure"), e.d("depth", 0.3), 0.1..1.0, "mm", step = 0.05) { set("depth", it) }
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KeepChip("element", e.optString("label").ifBlank { tr("Gravure") }, e, tr("Garder"))
        Chip(tr("Dupliquer"), false) {
            val c = JSONObject(e.toString()).put("label", e.optString("label") + tr(" (copie)")).put("z", e.d("z", 0.0) + 1.5)
            m.edit(m.ring.withElements(m.ring.elements + c)); m.pick("elem:${m.ring.elements.size}", c.optString("label"))
        }
        Chip(tr("Retirer"), false) { val rr = m.ring; m.pick("", ""); m.edit(rr.withElements(rr.elements.filterIndexed { i, _ -> i != k })) }
    }
}

/** Corps de la chevalière : du plateau posé à l'anneau plein dont la tête est prise dans la masse. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SignetBody(m: EditorModel, cat: Catalog) {
    val ctx = LocalContext.current; val r = m.ring
    if (cat.bodies.isEmpty() || r.str("shankStyle", "chevaliere") != "chevaliere") return
    val body = r.at("signet.body") as? String ?: "pose"
    Label(tr("Forme de l’anneau"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        cat.bodies.forEach { b ->
            val on = b.id == body
            Column(Modifier.width(100.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).border(if (on) 2.dp else 1.dp, if (on) C.gold else C.line, RoundedCornerShape(10.dp)).clickable {
                // corps plein : profil plat, les flancs du corps restent au ras de ceux du plateau
                var n = r.with("signet.body", b.id)
                if (b.id in listOf("monobloc", "tank", "ceinturon") && r.str("profile", "confort") == "confort") n = n.with("profile", "plat")
                m.edit(n)
            }.padding(bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Thumbs.get(ctx, "corps-chevaliere", b.id)?.let { Image(it.asImageBitmap(), b.label, Modifier.fillMaxWidth().aspectRatio(it.width.toFloat() / it.height)) }
                Text(b.label, color = if (on) C.gold2 else Color(0xFFCFCAC0), fontSize = 10.5.sp, lineHeight = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
            }
        }
    }
    if (body != "pose") Text(tr("Anneau plein : le corps s’élargit jusqu’à la longueur du plateau et monte sous son bord, la tête est prise dans la masse."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
}

/** Pierres et motifs d'une chevalière : posés sur le plateau ou sur l'anneau. */
@Composable
internal fun PlateOrRing(m: EditorModel, k: Int) {
    val e = m.ring.elements.getOrNull(k) ?: return
    if (m.ring.mode != "chevaliere") return
    Label(tr("Posé sur"))
    Chips(listOf("plateau" to tr("Le plateau"), "anneau" to tr("L’anneau")), if (e.optString("on") == "plateau") "plateau" else "anneau") {
        m.edit(m.ring.withElement(k, "on", if (it == "plateau") "plateau" else null).withElement(k, "th", if (it == "plateau") 0.0 else 0.75))
    }
}
