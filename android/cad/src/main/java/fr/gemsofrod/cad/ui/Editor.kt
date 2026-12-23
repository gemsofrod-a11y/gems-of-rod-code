package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import fr.gemsofrod.cad.trName
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.OutlinedTextField
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.LineWeight
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.EngineState
import fr.gemsofrod.cad.Project
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.RingSizes
import fr.gemsofrod.cad.Thumbs
import fr.gemsofrod.cad.carats
import org.json.JSONArray
import org.json.JSONObject

val TOOLS = listOf(
    Triple("choisir", tr("Choisir"), Icons.Outlined.NearMe), Triple("deplacer", tr("Déplacer"), Icons.Outlined.OpenWith),
    Triple("echelle", tr("Échelle"), Icons.Outlined.OpenInFull), Triple("epaisseur", tr("Épaisseur"), Icons.Outlined.LineWeight),
    Triple("courber", tr("Courber"), Icons.Outlined.Gesture), Triple("dessin", tr("Dessiner"), Icons.Filled.Draw), Triple("mesurer", tr("Mesurer"), Icons.Filled.Straighten),
)
private val CHATON = listOf("stone:main", "low:main", "top:main", "prong:main", "halo:main", "halostone", "halograin")

/** État de l'atelier : projet ouvert, historique (annuler / rétablir), étape, outil, sélection. */
class EditorModel(start: Project) {
    var project by mutableStateOf(start)
    private val history = mutableStateListOf(start.ring)
    private var index by mutableIntStateOf(0)
    val ring: Ring get() = history[index]
    var stage by mutableIntStateOf(start.stage.coerceIn(1, 3))
    var tool by mutableStateOf("choisir")
    /** Défilement du panneau de réglages, gardé quand on revient d'une liste (pierre, taille…) : on retrouve l'élément réglé. */
    val panelScroll = androidx.compose.foundation.ScrollState(0)
    var panelKey = ""
    var selectTags by mutableStateOf<List<String>>(emptyList())
    var selectName by mutableStateOf("")
    var moveTarget by mutableStateOf<String?>(null)
    var prong by mutableStateOf<Int?>(null)
    /** Élément exactement touché (« prong:main:2 », « top:main », « elem:3 »…), « chaton:main » une fois élargi. */
    var selTag by mutableStateOf("")
    var step by mutableStateOf(0.1)
    /** Outil Mesurer : métal coloré selon son épaisseur (rouge sous le minimum de fonte). */
    var thickness by mutableStateOf(false)
    /** Photo de référence : relue quand elle change (fichier propre au projet). */
    var refVersion by mutableStateOf(0)
    /** Mode Dessin sur la bague : rayon du fil tracé au doigt (mm). */
    var penR by mutableStateOf(0.5)
    /** Collier : rang dont les réglages sont affichés (étape 1). */
    var neckRow by mutableIntStateOf(0)
    /** Oreille composée : trou dont le bijou est réglé (étape Bijoux). */
    var earHole by mutableStateOf("")
    /** Choisit le bijou du trou `at` : surligné, réglages ouverts à l'étape Bijoux. */
    fun selectEarHole(at: String) {
        earHole = at; earChain = -1; selTag = ""; prong = null; moveTarget = null
        selectTags = if (at.isEmpty()) emptyList() else listOf("trou:$at"); selectName = ""
    }
    /** Oreille : chaîne posée (cfg.ear.chains) dont les réglages sont ouverts, -1 : aucune (liste des chaînes). */
    var earChain by mutableIntStateOf(-1)
    /** Ouvre l'onglet « Chaînes » de l'étape Bijoux, chaîne `i` dépliée et surlignée (-1 : aucune). */
    fun selectEarChain(i: Int) {
        earHole = CHAINS; earChain = i; selTag = ""; prong = null; moveTarget = null
        selectTags = if (i >= 0) listOf("chaine:$i") else emptyList(); selectName = ""
    }
    /**
     * Oreille : toucher un bijou ouvre ses réglages (étape Bijoux) ; toucher un trou libre (point gris) y pose un bijou ;
     * toucher la peau près d'un trou percé choisit ce trou.
     */
    private fun pickEar(exact: String, anchor: org.json.JSONObject?, near: org.json.JSONObject? = null) {
        // le doigt est tombé juste à côté d'une chaîne ou d'un bijou : c'est lui qu'on voulait
        val tag = exact.ifEmpty { if (earPierce) "" else near?.optString("tag") ?: "" }
        if (earChainPick > 0) { onEarChainPoint(anchor, near); return }
        // « Percer ici » : un trou à soi là où l'on touche la peau, avec une puce pour commencer
        if (earPierce) {
            val pt = anchor?.optJSONArray("pt") ?: return
            val cat = earCatalog ?: return
            val holes = ring.earHoles(); val id = nextCustomHole(holes)
            edit(ring.withEarHoles(holes + cat.first(id).put("p", org.json.JSONArray(listOf(pt.getDouble(0), pt.getDouble(1))))))
            earPierce = false; selectEarHole(id); stage = 2; return
        }
        // l'attache d'une chaîne (anneau et tige) : elle seule est choisie, avec ses réglages en haut du panneau et ses flèches
        Regex("^trou:([^:]+)(?::e(\\d+))?:attache").find(tag)?.let { h -> selectEarHook(h.groupValues[1], h.groupValues[2].toIntOrNull()); if (tool == "choisir") stage = 2; return }
        if (tool == "deplacer") {
            // outil Déplacer : un bijou entier, un élément d'une création libre ou un élément posé sur une chaîne
            val el = Regex("^trou:([^:]+):e(\\d+)").find(tag); val item = Regex("^chaine:(\\d+):k(\\d+)").find(tag); val jw = Regex("^trou:([^:]+)").find(tag)
            when {
                el != null -> { val (at, i) = el.destructured; earHole = at; selectTags = listOf("trou:$at:e$i"); selectName = tr("Élément {0}", i.toInt() + 1); moveTarget = "earE:$at:$i" }
                item != null -> { val (c, k) = item.destructured; earHole = CHAINS; earChain = c.toInt(); selectTags = listOf("chaine:$c:k$k"); selectName = tr("Chaîne {0}", c.toInt() + 1); moveTarget = "earC:$c:$k" }
                jw != null -> { val at = jw.groupValues[1]; earHole = at; selectTags = listOf("trou:$at"); selectName = if (ring.isFreeEar) tr("L’attache") else earCatalog?.hole(at)?.label ?: at; moveTarget = if (ring.isFreeEar) null else "earJ:$at" }   // boucle libre : l'attache reste au trou, ce sont les éléments qui bougent
                else -> { selectTags = emptyList(); selectName = ""; moveTarget = null }
            }
            return
        }
        if (tag.startsWith("chaine:")) {
            tag.removePrefix("chaine:").substringBefore(':').toIntOrNull()?.let { selectEarChain(it); if (tool == "choisir") stage = 2; return }
        }
        if (ring.isFreeEar) {                            // boucle libre : l'élément touché, sinon l'attache ; la peau nue désélectionne
            val el = Regex("^trou:([^:]+):e(\\d+)").find(tag); val at = ring.earHoles().firstOrNull()?.optString("at") ?: return
            if (el != null) { selectEarEl(at, el.groupValues[2].toInt()); stage = 2 } else { selectEarHole(at); if (tag.startsWith("trou:")) { selectTags = listOf("trou:$at"); selectName = tr("L’attache"); stage = 1 } }
            return
        }
        val holes = ring.earHoles(); val used = holes.map { it.optString("at") }
        val at = when {
            tag.startsWith("trou:") -> tag.removePrefix("trou:").substringBefore(':')
            tag.startsWith("libre:") -> tag.removePrefix("libre:")
            else -> anchor?.optString("hole")?.takeIf { it.isNotEmpty() && it in used }
        }
        if (at == null) { selectEarHole(""); return }
        if (at !in used) {
            val cat = earCatalog ?: return
            edit(ring.withEarHoles(holes + cat.first(at)))
        }
        selectEarHole(at); if (tool == "choisir") stage = 2
        // création libre : seul l'élément touché s'allume, pas tout le bijou
        Regex("^trou:[^:]+:e(\\d+)").find(tag)?.let { selectTags = listOf(it.value); selectName = tr("Élément {0}", it.groupValues[1].toInt() + 1) }
    }
    /** Élément d'une création libre choisi : surligné, ses réglages ouverts, déjà pris par les flèches de l'outil Déplacer. */
    fun selectEarEl(at: String, i: Int) { earHole = at; earChain = -1; selTag = ""; prong = null; selectTags = listOf("trou:$at:e$i"); selectName = tr("Élément {0}", i + 1); moveTarget = "earE:$at:$i" }
    /** Numéro de l'élément choisi du trou `at`, -1 : aucun. */
    fun freeSel(at: String): Int = selectTags.firstOrNull()?.let { Regex("^trou:$at:e(\\d+)").find(it)?.groupValues?.get(1)?.toInt() } ?: -1
    /** Boucle libre : les deux points touchés seront reliés par un fil soudé (et non par une chaîne). */
    var earWire by mutableStateOf(false)
    fun startEarWire() { startEarChain(-1); earWire = true }
    /** Oreille : choisit seulement l'attache d'un bijou (`el` nul) ou d'un élément d'une création libre. */
    fun selectEarHook(at: String, el: Int?) {
        earHole = at; earChain = -1; selTag = ""; prong = null
        selectTags = listOf("trou:$at" + (if (el != null) ":e$el" else "") + ":attache"); selectName = tr("Attache de la chaîne")
        moveTarget = "earH:$at" + if (el != null) ":$el" else ""
    }
    /** Catalogue des trous (pour poser un bijou en touchant un trou libre), donné par l'écran. */
    var earCatalog: EarCatalog? = null
    /** Oreille : le prochain toucher sur la peau perce un trou à cet endroit (« Percer ici »). */
    var earPierce by mutableStateOf(false)
    /**
     * Oreille : chaîne tendue en touchant deux points (comme le pont du collier libre) — 1 = on attend le premier point,
     * 2 = le second ; earChainFor = chaîne qu'on retend (-1 : une nouvelle). Un point = un bijou, un élément d'une création
     * libre ou un point d'une autre chaîne ; un second toucher sur la peau nue fait une chaîne qui pend jusque-là.
     */
    var earChainPick by mutableIntStateOf(0)
    private var earChainA: org.json.JSONObject? = null
    private var earChainAPt: org.json.JSONArray? = null
    var earChainFor by mutableIntStateOf(-1)
    fun startEarChain(forChain: Int = -1) { earChainPick = 1; earChainA = null; earChainAPt = null; earChainFor = forChain; earPierce = false; earWire = false; tool = "choisir" }
    fun cancelEarChain() { earWire = false; if (earChainPick == 2) selectTags = emptyList(); earChainPick = 0; earChainA = null; earChainAPt = null; earChainFor = -1 }
    private fun earEnd(a: org.json.JSONObject?): org.json.JSONObject? = when {
        a == null -> null
        a.has("chain") -> org.json.JSONObject().put("chain", a.getInt("chain")).put("t", a.optDouble("t", 0.5))
        a.has("hole") && a.has("el") -> org.json.JSONObject().put("hole", a.getString("hole")).put("el", a.getInt("el"))
        a.has("hole") && ring.earHoles().any { it.optString("at") == a.getString("hole") } -> org.json.JSONObject().put("hole", a.getString("hole"))
        else -> null
    }
    private fun onEarChainPoint(anchor: org.json.JSONObject?, near: org.json.JSONObject? = null) {
        val close = earEnd(near?.optJSONObject("anchor"))?.takeIf { it.toString() != earChainA?.toString() }
        val e = close ?: earEnd(anchor)
        if (earChainPick == 1) {
            if (e == null || (earWire && e.has("chain"))) return
            earChainA = e; earChainAPt = (if (close != null) near?.optJSONObject("anchor") else anchor)?.optJSONArray("pt"); earChainPick = 2
            // le départ choisi passe en bleu : on voit d'où part la chaîne avant de toucher l'arrivée
            selectTags = listOf(if (e.has("chain")) "chaine:${e.getInt("chain")}" else "trou:${e.getString("hole")}" + if (e.has("el")) ":e${e.getInt("el")}" else "")
            return
        }
        if (earWire) {
            if (e == null || e.has("chain") || e.toString() == earChainA?.toString()) return
            earChainA?.let { a0 -> if (!a0.has("chain")) edit(ring.withEarWire(a0, e)) }
            cancelEarChain(); if (e.has("el")) selectEarEl(e.getString("hole"), e.getInt("el")); stage = 2; return
        }
        val a = earChainA ?: return; val chains = ring.earChains()
        // une chaîne ne s'accroche qu'à une chaîne déjà posée avant elle
        val idx = if (earChainFor in chains.indices) earChainFor else chains.size
        if (e != null && e.has("chain") && e.getInt("chain") >= idx) return
        val c = if (earChainFor in chains.indices) org.json.JSONObject(chains[earChainFor].toString()) else
            org.json.JSONObject().put("chain", "fine").put("drop", 5.0).put("items", org.json.JSONArray())
        c.put("a", a)
        if (e != null && e.toString() != a.toString()) c.put("b", e)
        else {                                           // peau nue : la chaîne pend depuis le premier point jusqu'au toucher
            val p0 = earChainAPt; val p1 = anchor?.optJSONArray("pt"); c.remove("b")
            c.put("len", if (p0 != null && p1 != null) Math.round(Math.max(5.0, Math.hypot(p0.getDouble(0) - p1.getDouble(0), p0.getDouble(1) - p1.getDouble(1)))).toDouble() else 20.0)
            if (!c.has("end")) c.put("end", "perle").put("endBead", "perle").put("endSize", 3.0)
        }
        edit(ring.withEarChains(if (earChainFor in chains.indices) chains.mapIndexed { k, x -> if (k == earChainFor) c else x } else chains + c))
        cancelEarChain(); selectEarChain(idx); stage = 2
    }
    /** Élément de collier en cours de réglage (cfg.necklace.items), -1 : aucun. */
    var neckItem by mutableIntStateOf(-1)
    /**
     * Pont de chaîne (06/12/2026) : 1 = on attend le premier point touché, 2 = le second ; pontFor = élément qu'on retend
     * (-1 : un nouveau pont). Le point touché vient du moteur (point du rang le plus proche, ou bout d'une chaîne droite).
     */
    var pontPick by mutableIntStateOf(0)
    var pontA by mutableStateOf<org.json.JSONObject?>(null)
    var pontFor by mutableIntStateOf(-1)
    fun startPont(forItem: Int = -1) { pontPick = 1; pontA = null; pontFor = forItem; tool = "choisir" }
    fun cancelPont() { pontPick = 0; pontA = null; pontFor = -1 }
    private fun pontAnchor(a: org.json.JSONObject): org.json.JSONObject? = when {
        a.has("item") -> org.json.JSONObject().put("item", a.getInt("item"))
        a.has("row") -> org.json.JSONObject().put("row", a.getInt("row")).put("s", a.optDouble("s", 0.0))
        else -> null                                     // un point d'un pont ne sert pas d'extrémité
    }
    private fun onPontPoint(anchor: org.json.JSONObject?) {
        val a = anchor?.let { pontAnchor(it) } ?: return
        if (pontPick == 1) { pontA = a; pontPick = 2; return }
        val first = pontA ?: return
        val items = (ring.neckAt("items") as? org.json.JSONArray)?.let { arr -> (0 until arr.length()).map { arr.getJSONObject(it) } } ?: emptyList()
        if (pontFor in items.indices) {
            edit(ring.neckSet("items.$pontFor.a", first).neckSet("items.$pontFor.b", a)); selectNeckItem(pontFor)
        } else {
            val o = org.json.JSONObject().put("type", "pont").put("a", first).put("b", a).put("drop", 10.0).put("chain", "fine").put("beads", 0).put("gem", "perle").put("d", 4.0).put("shape", "ronde")
            edit(ring.neckSet("items", org.json.JSONArray(items + o))); selectNeckItem(items.size)
        }
        cancelPont()
    }
    /** Pièce de collier renvoyée telle quelle par le moteur à la fin d'un geste aux flèches. */
    fun setNeckPiece(target: String, o: org.json.JSONObject) {
        when {
            target.startsWith("earC:") -> { val i = target.removePrefix("earC:").substringBefore(':').toInt(); edit(ring.withEarChains(ring.earChains().mapIndexed { k, c -> if (k == i) o else c })) }
            target.startsWith("ear") -> { val at = o.optString("at"); edit(ring.withEarHoles(ring.earHoles().map { if (it.optString("at") == at) o else it })) }
            else -> edit(ring.neckSet(neckPath(target), o))
        }
    }

    val canUndo get() = index > 0
    val canRedo get() = index < history.size - 1
    fun edit(r: Ring) { if (r == ring) return; while (history.size > index + 1) history.removeAt(history.size - 1); history.add(r); index = history.size - 1; project = project.copy(ring = r, stage = stage, updatedAt = System.currentTimeMillis()) }
    fun undo() { if (canUndo) { index--; project = project.copy(ring = ring) } }
    fun redo() { if (canRedo) { index++; project = project.copy(ring = ring) } }

    /** Ce que le moteur doit savoir de l'interface (outil, sélection, flèches). */
    fun view(): JSONObject = JSONObject().put("motion", Motion.on).put("thickness", tool == "mesurer" && thickness).put("penR", penR).put("tool", tool).put("select", JSONArray(selectTags)).put("moveTarget", moveTarget ?: JSONObject.NULL).put("step", step)

    /**
     * Un toucher dans la vue 3D sélectionne exactement l'élément touché : une griffe, le rail haut,
     * le rail bas, la pierre, une branche du corps, une pierre de pavé, un motif… (demande de Sébastien :
     * pas tout le chaton). « Tout le chaton » élargit ensuite la sélection si besoin (widen).
     */
    fun pick(tag: String, name: String, anchor: org.json.JSONObject? = null, near: org.json.JSONObject? = null) {
        if (ring.jewel == "collier") { if (pontPick > 0) onPontPoint(anchor) else pickNecklace(tag, name); return }
        if (ring.jewel == "oreille") { pickEar(tag, anchor, near); return }
        selTag = tag; prong = null
        if (tag.isEmpty()) { selectTags = emptyList(); selectName = ""; moveTarget = null; return }
        selectTags = listOf(tag)
        val side = Regex("side(\\d+)").find(tag)?.groupValues?.get(1)
        selectName = when {
            tag.startsWith("elem:") -> ring.elements.getOrNull(elemIndex)?.optString("label")?.ifBlank { null } ?: trName(name.substringBefore(" ·"))
            tag.startsWith("prong:main:") -> tr("Griffe {0} du chaton central", tag.substringAfterLast(':'))
            tag == "stone:main" -> tr("Pierre centrale")
            side != null && tag.startsWith("stone:") -> tr("Pierre · ") + (ring.sides.getOrNull(side.toInt() - 1)?.optString("label")?.ifBlank { null } ?: tr("Chaton {0}", side.toInt() + 1))
            tag.startsWith("pavestone") -> tr("Pierre de pavé")
            else -> trName(name).replaceFirstChar { it.uppercase() }
        }
        moveTarget = when {
            tag.startsWith("prong:main:") -> { prong = tag.substringAfterLast(':').toIntOrNull(); "prong$prong" }
            tag.startsWith("prong:side") -> { prong = tag.substringAfterLast(':').toIntOrNull(); "side$side" }   // griffe d'un chaton ajouté : réglée seule, déplacée avec son chaton
            tag == "stone:main" -> "stone"
            tag.startsWith("elem:") -> "elem${elemIndex + 1}"
            side != null -> "side$side"
            tag.endsWith(":main") || tag.startsWith("halo") || tag == "plateau" || tag == "gravure" || tag.endsWith(":signet") -> "head"
            else -> null
        }
    }
    /**
     * Collier : toucher une pièce ouvre l'étape qui la règle (un rang → ses perles, un feston → les festons,
     * la pièce centrale → l'étape 3) et la surligne ; pas de panneau de sélection propre (rien ne se déplace au gizmo).
     */
    private fun pickNecklace(tag: String, name: String) {
        selTag = ""; prong = null; moveTarget = null
        if (tag.isEmpty()) { selectTags = emptyList(); selectName = ""; return }
        val group = when {
            tag.startsWith("row:") -> "row:" + tag.removePrefix("row:").substringBefore(':')
            tag.startsWith("deco:") -> "deco"
            tag.startsWith("item:") -> "item:" + tag.removePrefix("item:").substringBefore(':')   // le double en miroir (« item:k:b ») choisit l'élément
            else -> tag.substringBefore(':')
        }
        selectTags = listOf(group); selectName = trName(name.substringBefore(" ·")).replaceFirstChar { it.uppercase() }
        val free = ring.at("necklace.mode") == "libre"
        when (group.substringBefore(':')) {
            "row" -> { if (tool == "choisir") stage = 1; neckRow = (group.removePrefix("row:").toIntOrNull() ?: 1) - 1 }
            "swag", "dangle" -> { if (tool == "choisir") stage = 2 }
            "deco", "clasp" -> { if (tool == "choisir") stage = 3 }
            // pièces qui se déplacent aux flèches (comme sur une bague) : la pièce centrale et chaque élément posé
            "focal" -> { if (tool == "choisir") stage = 3; moveTarget = "neckFocal" }
            "item" -> { neckItem = (group.removePrefix("item:").toIntOrNull() ?: 1) - 1; if (tool == "choisir") stage = if (free) 2 else 3; moveTarget = "neckItem${neckItem + 1}" }
        }
    }
    /** Choisit l'élément de collier k (liste) : surligné, réglages ouverts, prêt à être déplacé aux flèches. */
    fun selectNeckItem(k: Int) {
        neckItem = k
        if (k < 0) { selectTags = emptyList(); selectName = ""; moveTarget = null; return }
        selectTags = listOf("item:${k + 1}"); selectName = tr("Élément {0}", k + 1); moveTarget = "neckItem${k + 1}"
    }
    /** Le chaton (central ou ajouté) auquel appartient l'élément sélectionné, ou null. */
    val chatonOfSelection: String? get() = when {
        selTag.startsWith("chaton:") -> null
        selTag.endsWith(":main") || selTag.startsWith("prong:main:") || selTag.startsWith("halo") -> "main"
        Regex("side\\d+").containsMatchIn(selTag) -> Regex("side\\d+").find(selTag)!!.value
        else -> null
    }
    fun widen() {
        val c = chatonOfSelection ?: return
        selTag = "chaton:$c"; prong = null
        if (c == "main") { selectTags = CHATON; selectName = tr("Chaton central (entier)"); moveTarget = "head" }
        else { selectTags = listOf("stone:$c", "low:$c", "top:$c", "prong:$c"); selectName = (ring.sides.getOrNull(c.removePrefix("side").toInt() - 1)?.optString("label") ?: tr("Chaton")) + tr(" (entier)"); moveTarget = c }
    }
    /**
     * Ce que « Supprimer » retirerait pour la sélection en cours (libellé de confirmation), ou null si l'élément
     * ne se supprime pas seul (pierre et griffes du chaton central, corps : ils se règlent, ils ne s'enlèvent pas).
     */
    val deleteLabel: String? get() = when {
        selTag.startsWith("elem:") && ring.elements.getOrNull(elemIndex) != null -> tr("Supprimer « {0} »", selectName)
        sideIndex >= 0 && ring.sides.getOrNull(sideIndex) != null -> tr("Supprimer ce chaton ajouté")
        selTag.startsWith("halo") -> tr("Supprimer le halo")
        selTag.startsWith("pavestone") || selTag == "grain" -> tr("Supprimer le pavé")
        rowIndex != null -> tr("Supprimer ce rang de pierres")
        (selTag == "gravure" || selTag.endsWith(":signet")) && ring.mode == "chevaliere" && (ring.at("signet.face") as? String ?: "gravure") != "lisse" -> tr("Effacer la face du plateau")
        else -> null
    }
    /** Supprime la sélection (annulable comme toute modification), puis désélectionne. */
    fun deleteSelection() {
        val r = ring
        val next = when {
            selTag.startsWith("elem:") -> r.withElements(r.elements.filterIndexed { i, _ -> i != elemIndex })
            sideIndex >= 0 -> r.withSides(r.sides.filterIndexed { i, _ -> i != sideIndex })
            selTag.startsWith("halo") -> r.with("halo", 0)
            selTag.startsWith("pavestone") || selTag == "grain" -> r.with("pave", false)
            rowIndex != null -> rowIndex!!.let { k -> r.withStoneRows(r.stoneRows().filterIndexed { i, _ -> i != k }) }
            selTag == "gravure" || selTag.endsWith(":signet") -> r.with("signet.face", "lisse")
            else -> return
        }
        pick("", ""); edit(next)
    }
    /** Famille de l'élément sélectionné : choisit le panneau de réglages. */
    val selKind: String get() = when {
        selTag.isEmpty() -> ""
        selTag.startsWith("chaton:main") -> "chaton"
        selTag.startsWith("chaton:") -> "side"
        selTag == "gravure" || selTag.endsWith(":signet") -> "face"
        ring.climbCfg != null && (climbIndex != null || selTag.endsWith(":front")) -> "climb"   // pièce d'un contour d'oreille
        dropIndex != null -> "drop"                            // étage d'une boucle pendante
        rowIndex != null -> "rows"                             // rang de pierres du corps
        selTag.startsWith("hoop") -> "hoop"                    // rang de pierres de la créole
        ring.hoopCfg != null && selTag.contains("charm") -> "charm"
        selTag.startsWith("prong:") -> "prong"                // griffe du chaton central ou d'un chaton ajouté
        selTag.startsWith("stone:") -> "stone"
        selTag.startsWith("top:") -> "top"
        selTag.startsWith("low:") -> "low"
        selTag.startsWith("halo") -> "halo"
        selTag.startsWith("shank") -> "shank"
        selTag.startsWith("pavestone") || selTag == "grain" -> "pave"
        selTag.startsWith("elem:") -> "elem"
        Regex("side\\d+").containsMatchIn(selTag) -> "side"
        selTag == "plateau" -> "plateau"
        else -> "other"
    }
    /** Étage touché d'une boucle pendante (« …:d2c0… »), ou null. */
    val dropIndex: Int? get() = if (ring.dropCfg == null) null else Regex(":d(\\d+)c\\d").find(selTag)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it < ring.dropTiers().size }
    val climbIndex: Int? get() = if (ring.climbCfg == null) null else Regex(":d(\\d+)c\\d").find(selTag)?.groupValues?.get(1)?.toIntOrNull()
    /** Rang de pierres touché sur le corps (« rowstone:2:5 », « rowset:2 »), ou null. */
    val rowIndex: Int? get() = Regex("^row(?:stone|set):(\\d+)").find(selTag)?.groupValues?.get(1)?.toIntOrNull()?.minus(1)?.takeIf { it < ring.stoneRows().size }
    val elemIndex: Int get() = if (selTag.startsWith("elem:")) (selTag.removePrefix("elem:").substringBefore(':').toIntOrNull() ?: 0) - 1 else -1
    val sideIndex: Int get() = (Regex("side(\\d+)").find(selTag)?.groupValues?.get(1)?.toIntOrNull() ?: 0) - 1
    /** Décalage X/Y/Z (mm) et rotation X/Y/Z (degrés, null si l'élément ne tourne pas) de la cible du gizmo. */
    fun transformOf(target: String): Pair<List<Double>, List<Double>?> {
        val r = ring
        fun arr(o: JSONObject?, k: String) = o?.optJSONArray(k)?.let { a -> listOf(a.optDouble(0), a.optDouble(1), a.optDouble(2)) } ?: listOf(0.0, 0.0, 0.0)
        return when {
            target == "head" -> r.vec("head.off") to r.vec("head.rot")
            target == "stone" -> r.vec("head.stoneOff") to r.vec("head.stoneRot")
            target.startsWith("prong") -> r.vec("head.prong.${target.removePrefix("prong")}.off") to null
            target.startsWith("side") -> r.sides.getOrNull(target.removePrefix("side").toInt() - 1).let { arr(it, "off") to arr(it, "rot") }
            target.startsWith("elem") -> r.elements.getOrNull(target.removePrefix("elem").toInt() - 1).let { arr(it, "off") to arr(it, "rot3") }
            // collier : X = position le long du rang, Y = −longueur de la chaîne d'accroche, rotation Z = inclinaison
            target.startsWith("neck") -> neckPiece(target).let { (o, def) -> listOf(o.optDouble("s", 0.0), -o.optDouble("len", def), 0.0) to null }
            else -> listOf(0.0, 0.0, 0.0) to null
        }
    }
    fun setTransform(target: String, off: List<Double>?, rot: List<Double>?) {
        var r = ring
        fun put(list: List<JSONObject>, k: Int, key: String, v: List<Double>) = list.mapIndexed { i, s -> if (i == k) JSONObject(s.toString()).put(key, JSONArray(v)) else s }
        when {
            target == "head" -> { off?.let { r = r.with("head.off", it) }; rot?.let { r = r.with("head.rot", it) } }
            target == "stone" -> { off?.let { r = r.with("head.stoneOff", it) }; rot?.let { r = r.with("head.stoneRot", it) } }
            target.startsWith("prong") -> off?.let { r = r.with("head.prong.${target.removePrefix("prong")}.off", it) }
            target.startsWith("side") -> { val k = target.removePrefix("side").toInt() - 1; off?.let { r = r.withSides(put(r.sides, k, "off", it)) }; rot?.let { r = r.withSides(put(r.sides, k, "rot", it)) } }
            target.startsWith("elem") -> { val k = target.removePrefix("elem").toInt() - 1; off?.let { r = r.withElements(put(r.elements, k, "off", it)) }; rot?.let { r = r.withElements(put(r.elements, k, "rot3", it)) } }
            target.startsWith("neck") -> {
                val p = neckPath(target)
                off?.let { r = r.neckSet("$p.s", Math.round(it[0] * 10) / 10.0).neckSet("$p.len", (Math.round(-it[1] * 10) / 10.0).coerceIn(0.0, 300.0)) }
            }
        }
        edit(r)
    }
    /** Chemin dans cfg.necklace de la pièce visée (« focal » ou « items.k ») et longueur par défaut de sa chaîne d'accroche. */
    private fun neckPath(target: String) = if (target == "neckFocal") "focal" else "items.${target.removePrefix("neckItem").toInt() - 1}"
    private fun neckPiece(target: String): Pair<JSONObject, Double> {
        val o = ring.neckAt(neckPath(target)) as? JSONObject ?: JSONObject()
        return o to (if (o.optString("type") == "chaine" && target != "neckFocal") 40.0 else 0.0)
    }
    /** Chaton visé par la sélection : « main » (réglages head.*) ou « sideK » (réglages du chaton ajouté K). */
    val chatonKey: String get() = chatonOfSelection ?: if (selTag.startsWith("chaton:")) selTag.removePrefix("chaton:") else "main"
    private val sideK: Int get() = chatonKey.removePrefix("side").toIntOrNull()?.minus(1) ?: -1
    /** Réglage du chaton visé (« top », « prong.2.len »…), même chemin pour le central et un chaton ajouté. */
    fun hNum(key: String, def: Double): Double = if (chatonKey == "main") ring.numAt("head.$key", def) else ring.sides.getOrNull(sideK)?.let { Ring(it).numAt(key, def) } ?: def
    fun hAt(key: String): Any? = if (chatonKey == "main") ring.at("head.$key") else ring.sides.getOrNull(sideK)?.let { Ring(it).at(key) }
    fun hSet(key: String, v: Any?) {
        if (chatonKey == "main") edit(ring.with("head.$key", v))
        else edit(ring.withSides(ring.sides.mapIndexed { i, s -> if (i == sideK) Ring(s).with(key, v).json() else s }))
    }
    fun goStage(n: Int) { stage = n.coerceIn(1, 3); tool = "choisir"; pick("", "") }
}

@Composable
fun EditorScreen(m: EditorModel, catalog: Catalog, state: EngineState, onViewport: (IntRect) -> Unit, onBack: () -> Unit,
                 onOpen: (String) -> Unit, onPicker: (String) -> Unit) {
    rememberMotifDefaults(catalog)
    Column(Modifier.fillMaxSize().background(C.bg)) {
        // ---- barre du haut ----
        Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBtn(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour"), onClick = onBack)
            Column(Modifier.weight(1f)) {
                Text(m.project.name, color = C.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(listOf(m.project.client, tr("enregistré")).filter { it.isNotBlank() }.joinToString(" · "), color = C.text2, fontSize = 11.5.sp)
            }
            IconBtn(Icons.AutoMirrored.Filled.Undo, tr("Annuler"), enabled = m.canUndo) { m.undo() }
            IconBtn(Icons.AutoMirrored.Filled.Redo, tr("Rétablir"), enabled = m.canRedo) { m.redo() }
            IconBtn(Icons.Filled.Description, tr("Rapport")) { onOpen("rapport") }
            IconBtn(Icons.Filled.PhotoCamera, tr("Rendu")) { onOpen("rendu") }
            IconBtn(Icons.Filled.FileDownload, tr("Export")) { onOpen("export") }
        }
        Stepper(m.stage, m.ring.stageNames) { m.goStage(it) }
        // ---- vue 3D (la WebView du moteur est posée à cet endroit par l'écran racine) ----
        Box(Modifier.fillMaxWidth().weight(1f).onGloballyPositioned { c ->
            val p = c.positionInRoot(); onViewport(IntRect(p.x.toInt(), p.y.toInt(), (p.x + c.size.width).toInt(), (p.y + c.size.height).toInt()))
        })
        // ---- panneau de réglages ----
        Column(Modifier.fillMaxWidth().height(318.dp).clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)).background(C.panel)) {
            val pk = "${m.stage}|${m.tool}"
            LaunchedEffect(pk) { if (m.panelKey != pk) { if (m.panelKey.isNotEmpty()) m.panelScroll.scrollTo(0); m.panelKey = pk } }   // nouvelle étape ou nouvel outil : en haut
            Column(Modifier.weight(1f).verticalScroll(m.panelScroll).padding(horizontal = 18.dp, vertical = 10.dp)) {
                when (m.tool) {
                    "deplacer" -> MovePanel(m, catalog, onPicker)
                    "echelle" -> ScalePanel(m)
                    "epaisseur" -> ThickPanel(m)
                    "courber" -> BendPanel(m)
                    "mesurer" -> MeasurePanel(m, state, onPicker)
                    "dessin" -> PenPanel(m)
                    else -> if (m.selKind.isNotEmpty()) SelectionPanel(m, catalog, state, onPicker) else StagePanel(m, catalog, state, onPicker)
                }
            }
            NextBar(m, onDone = { onOpen("rapport") }, onExport = { onOpen("export") })
        }
    }
}

/**
 * Commandes posées sur la vue 3D (outils, vues, contrôle des liaisons). Dessinées par l'écran racine
 * AU-DESSUS de la WebView du moteur : sinon la WebView reçoit les touchers à leur place.
 * Le fond de ce calque ne capte rien : un glissé hors des boutons fait tourner la bague.
 */
@Composable
fun EditorOverlay(m: EditorModel, state: EngineState, onLean: (Double) -> Unit = {}, onCamera: (String) -> Unit, modifier: Modifier) {
    val ctx = LocalContext.current
    if (m.ring.hangs && Motion.on) PhoneLean(onLean)
    val ref = remember(m.project.id, m.refVersion) { fr.gemsofrod.cad.Images.reference(ctx, m.project.id) }
    Box(modifier) {
        // photo ou croquis de référence, en transparence par-dessus la bague (comme un calque de dessinateur)
        if (ref != null && m.ring.at("reference.on") as? Boolean != false) {
            val k = m.ring.numAt("reference.scale", 1.0).toFloat()
            Image(ref.asImageBitmap(), null, Modifier.fillMaxSize().graphicsLayer(scaleX = k, scaleY = k, alpha = m.ring.numAt("reference.opacity", 0.45).toFloat()), contentScale = ContentScale.Fit)
        }
        ToolRail(m.tool, Modifier.align(Alignment.CenterStart).padding(start = 10.dp), necklace = m.ring.jewel == "collier", ear = m.ring.jewel == "oreille") { t -> if (t == "dessin") fr.gemsofrod.cad.Pro.ask(tr("Dessiner sur la bague")) { m.tool = t } else m.tool = t }
        LinkChip(state, Modifier.align(Alignment.TopStart).padding(start = 82.dp, top = 10.dp, end = 78.dp))
        Column(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (m.ring.hangs) Text(tr("MOUV."), color = if (Motion.on) Color(0xFF1A1408) else C.text2, fontSize = 10.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(if (Motion.on) C.gold else C.panel.copy(alpha = 0.85f)).border(1.dp, C.line, RoundedCornerShape(8.dp)).clickable { Motion.on = !Motion.on }.padding(horizontal = 9.dp, vertical = 7.dp))
            listOf("iso" to tr("ISO"), "face" to tr("FACE"), "profil" to tr("PROFIL"), "dessus" to tr("DESSUS")).forEach { (id, l) ->
                Text(l, color = C.text2, fontSize = 10.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(C.panel.copy(alpha = 0.85f)).border(1.dp, C.line, RoundedCornerShape(8.dp)).clickable { onCamera(id) }.padding(horizontal = 9.dp, vertical = 7.dp))
            }
        }
        InfoLine(m, state, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
    }
}

@Composable
private fun IconBtn(icon: ImageVector, desc: String, enabled: Boolean = true, onClick: () -> Unit) =
    Box(Modifier.size(40.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, desc, tint = if (enabled) Color(0xFFCFCAC0) else C.line, modifier = Modifier.size(21.dp))
    }

@Composable
private fun Stepper(stage: Int, names: List<String>, onStage: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        names.forEachIndexed { i, name ->
            val n = i + 1; val on = n == stage; val done = n < stage
            Row(Modifier.clickable { onStage(n) }, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(if (on) C.gold else Color.Transparent).border(1.dp, if (on) C.gold else if (done) C.ok else C.line, CircleShape), contentAlignment = Alignment.Center) {
                    Text(if (done) "✓" else "$n", fontSize = 11.sp, color = if (on) Color(0xFF1A1408) else if (done) C.ok else C.text2)
                }
                Text(" $name", fontSize = 12.sp, color = if (on) C.gold2 else if (done) Color(0xFFCFCAC0) else C.text2, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
            }
            if (i < 2) Box(Modifier.weight(1f).padding(horizontal = 6.dp).height(1.dp).background(C.line))
        }
    }
}

/** « Chaton 2 coupe le corps » / « ne laisse que 0,12 mm de métal sous elle » + quoi faire. */
fun gemCutText(c: fr.gemsofrod.cad.GemCut) =
    if (c.left <= 0.0) tr("{0} coupe le métal de « {1} » : remontez ou déplacez la pierre", c.gem, c.into)
    else tr("{0} ne laisse que {1} mm de métal dans « {2} » : remontez ou déplacez la pierre", c.gem, fmt(c.left), c.into)

@Composable
private fun LinkChip(s: EngineState, modifier: Modifier) {
    val cut = s.gemCuts.firstOrNull()
    val bad = s.floating.isNotEmpty() || cut != null
    // message d'alerte en entier sur 3 lignes au plus (captures du 19/12/2026 : « …déplacez la pierre » était coupé à 2 lignes)
    val shape = RoundedCornerShape(if (cut != null || s.floating.isNotEmpty()) 14.dp else 50.dp)
    Row(modifier.clip(shape).background(C.panel.copy(alpha = 0.92f)).border(1.dp, if (bad) Color(0xFF7A2A24) else Color(0xFF2E5B45), shape).padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(if (bad) Icons.Filled.Warning else Icons.Filled.Link, null, tint = if (bad) C.err else C.ok, modifier = Modifier.size(15.dp))
        Text(
            when { s.checking -> tr("  Contrôle des liaisons…"); s.floating.isNotEmpty() -> "  ${s.floating.size} ${if (s.floating.size > 1) tr("pièces flottantes") else tr("pièce flottante")} : ${s.floating.joinToString(", ") { trName(it) }}"
                // pierre qui coupe le métal (en rouge) : le fichier de fonte serait entamé
                cut != null -> "  " + gemCutText(cut) + if (s.gemCuts.size > 1) " " + tr("(+{0})", s.gemCuts.size - 1) else ""
                s.parts > 1 -> tr("  {0} pièces · toutes reliées", s.parts); else -> tr("  {0} pièce", s.parts) },
            color = if (bad) C.err else C.ok, fontSize = 11.5.sp, lineHeight = 14.sp, maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ToolRail(tool: String, modifier: Modifier, necklace: Boolean = false, ear: Boolean = false, onTool: (String) -> Unit) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(C.panel.copy(alpha = 0.85f)).border(1.dp, C.line, RoundedCornerShape(14.dp)).padding(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        // collier : assemblage articulé posé sur le buste — on choisit et on déplace (pièce centrale, éléments), sans étirer ni courber
        // oreille : chaque bijou se règle à ses curseurs, de part et d’autre de la peau ; on choisit le bijou à régler
        TOOLS.filter { if (ear) it.first == "choisir" || it.first == "deplacer" else !necklace || it.first == "choisir" || it.first == "deplacer" }.forEach { (id, label, icon) ->
            val on = id == tool
            Column(Modifier.width(52.dp).clip(RoundedCornerShape(10.dp)).background(if (on) C.gold.copy(alpha = 0.15f) else Color.Transparent).clickable { onTool(id) }.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                // version gratuite : l'outil Dessiner est montré avec un cadenas (Studio Pro)
                val locked = id == "dessin" && !fr.gemsofrod.cad.Pro.active
                Icon(if (locked) Icons.Filled.Lock else icon, label, tint = if (on) C.gold2 else if (locked) C.gold else Color(0xFFBDB8AE), modifier = Modifier.size(19.dp))
                Text(label, fontSize = 8.5.sp, color = if (on) C.gold2 else Color(0xFFBDB8AE))
            }
        }
    }
}

@Composable
private fun InfoLine(m: EditorModel, s: EngineState, modifier: Modifier) {
    val r = m.ring; val size = r.num("size", 54.0)
    val ring = r.sizeInfo?.let { if (r.jewel == "bague") tr("Tour de doigt {0} · Ø int. {1} mm", fmt(size, 1), fmt(RingSizes.diameterMm(size))) else it.third.replaceFirstChar { c -> c.uppercase() } } ?: if (r.jewel == "boucle") tr("Boucles d’oreilles · la paire") else if (r.jewel == "dessin") tr("Dessin à plat") else tr("Bélière {0} · ouverture {1} mm", bailLabelUi(r), fmt(r.numAt("bail.size", 4.4)))
    val stones = s.stones.entries.sortedByDescending { it.key }.joinToString(" · ") { tr("{0} × {1} mm", it.value, fmt(it.key)) }.ifEmpty { tr("aucune pierre") }
    val neck = s.necklace
    val text = if (r.isFreeEar) tr("Boucle libre · {0} élément(s) · {1}", r.freeEls().size, stones) else if (r.jewel == "oreille") {
        val n = r.earHoles().size
        tr("Oreille {0} · {1} bijou(x) · {2}", if (r.ear().optString("side") == "gauche") tr("gauche") else tr("droite"), n, stones)
    } else if (r.jewel == "collier") {
        if (neck == null) tr("Collier") else when (m.stage) {
            1 -> neck.lengths.joinToString(" + ") { tr("{0} cm", fmt(it / 10, 1)) } + (if (neck.beads == 0 && neck.stones > 0) " · " + tr("{0} pierres", neck.stones) else tr(" · {0} perles", neck.beads))
            2 -> tr("Largeur {0} cm · tombée {1} cm", fmt(neck.width / 10, 1), fmt(neck.drop / 10, 1))
            else -> if (neck.beads == 0) (if (neck.stones > 0) tr("{0} pierres", neck.stones) + " · " else "") + tr("{0} × {1} cm", fmt(neck.width / 10, 1), fmt(neck.drop / 10, 1))
            else tr("{0} perles · {1} × {2} cm", neck.beads, fmt(neck.width / 10, 1), fmt(neck.drop / 10, 1))
        }
    } else when (r.mode to m.stage) {
        "chevaliere" to 1 -> tr("Plateau {0} × {1} mm · hauteur {2} mm", fmt(r.numAt("signet.w", 11.0), 1), fmt(if ((r.at("signet.shape") as? String) in listOf("rond", "carre")) r.numAt("signet.w", 11.0) else r.numAt("signet.l", 13.0), 1), fmt(r.numAt("signet.h", 2.4), 1))
        "chevaliere" to 3 -> {
            val n = r.elements.count { isEngraving(it.optString("type")) }
            val face = when (r.at("signet.face") as? String ?: "gravure") { "pierre" -> tr("Pierre du plateau · {0}", stones); "lisse" -> tr("Plateau lisse"); else -> tr("Monogramme « {0} »", r.at("signet.text") as? String ?: "") }
            face + if (n > 0) tr(" · {0} gravure{1}", n, if (n > 1) "s" else "") else ""
        }
        "libre" to 1, "chevaliere" to 2, "bague" to 2 -> ring
        "libre" to 2 -> (r.elements.size + r.sides.size).let { n -> if (n == 0) tr("aucun élément posé") else if (n == 1) tr("1 élément posé") else tr("{0} éléments posés", n) }
        "bague" to 1 -> tr("{0} · pierre {1} mm", r.stageNames[0], fmt(r.num("center", 6.5)))
        else -> stones
    }
    Text(text, color = Color(0xFFCFCAC0), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = modifier.clip(RoundedCornerShape(50)).background(C.panel.copy(alpha = 0.85f)).padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable
private fun NextBar(m: EditorModel, onDone: () -> Unit, onExport: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(C.panel).padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        val names = m.ring.stageNames
        Text(if (m.stage > 1) "← ${names[m.stage - 2]}" else "", color = C.text2, fontSize = 13.sp, modifier = Modifier.clickable(enabled = m.stage > 1) { m.goStage(m.stage - 1) })
        Box(Modifier.weight(1f))
        if (m.stage == 3) {                                  // dernière étape : plans PDF et fichiers d'impression 3D à portée de main
            Row(Modifier.padding(end = 8.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, C.gold, RoundedCornerShape(14.dp)).clickable(onClick = onExport).padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.FileDownload, null, tint = C.gold2, modifier = Modifier.size(18.dp))
                Text(tr(" Exporter"), color = C.gold2, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
        Row(Modifier.clip(RoundedCornerShape(14.dp)).background(C.gold).clickable { if (m.stage < 3) m.goStage(m.stage + 1) else onDone() }.padding(horizontal = 18.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(if (m.stage < 3) tr("Suivant : {0}", names[m.stage]) else tr("Rapport"), color = Color(0xFF1A1408), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color(0xFF1A1408), modifier = Modifier.padding(start = 8.dp).size(18.dp))
        }
    }
}

// ---------------- Panneaux des trois étapes ----------------

@Composable
fun PickRow(label: String, value: String, thumb: Bitmap?, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(C.panel2).clickable(onClick = onClick).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (thumb != null) Image(thumb.asImageBitmap(), null, Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))) else Box(Modifier.size(44.dp))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(label, color = C.text2, fontSize = 11.sp); Text(value, color = C.text, fontSize = 14.5.sp)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = C.text2)
    }
}

@Composable
internal fun ChatonPanel(m: EditorModel, cat: Catalog, state: EngineState, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val r = m.ring
    val gem = cat.gem(r.str("gem", "diamant")); val cut = cat.cut(r.str("cut", "rond")); val d = r.num("center", 6.5)
    PickRow(tr("Pierre"), gem.name, Thumbs.get(ctx, "gems", gem.id)) { onPicker("gem") }
    PickRow(tr("Taille"), cut.label, Thumbs.get(ctx, "cuts", cut.id)) { onPicker("cut") }
    val ct = carats(d, gem.sg) * cut.ratio * (if (cut.style == "step") 1.08 else 1.0)
    ValueSlider(tr("Largeur de la pierre"), d, 2.0..14.0, "mm", hint = if (cut.style == "pearl") "perle" else tr("≈ {0} ct ({1}, estimation)", fmt(ct), gem.name.lowercase())) { m.edit(r.with("center", it)) }
    PickRow(tr("Serti"), cat.label(cat.settings, r.str("setting", "griffes")), Thumbs.get(ctx, "settings", r.str("setting", "griffes"))) { onPicker("setting") }
    val set = r.str("setting", "griffes")
    if ((set.startsWith("griff") || set == "couronne" || set == "tulipe") && state.prongChoices.isNotEmpty()) {
        val unit = if (set == "griffes-doubles") tr("paires de griffes") else if (set == "tulipe") tr("pétales") else "griffes"
        Label(tr("Griffes"))
        if (state.prongChoices.size == 1) Text(tr("{0} {1}, une par coin de la pierre (fixé par la taille {2})", state.prongCount, unit, cut.label.lowercase()), color = Color(0xFFCFCAC0), fontSize = 13.sp)
        else {
            Chips(state.prongChoices.map { it.toString() to "$it $unit" }, state.prongCount.toString()) { m.edit(r.with("prongs", it.toInt())) }
            if (set == "couronne") Text(tr("Une couronne compte au moins 6 griffes."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            else if (cut.pointed) Text(tr("Une griffe en V sur chaque pointe de la pierre, les autres réparties en miroir."), color = C.text2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
    if (set in listOf("clos", "clos-ras", "invisible")) Toggle(tr("Perlage (millegrain) sur le serti"), r.at("head.millegrain") as? Boolean ?: false, tr("Rangée de petites billes au bord du muret, à l’ancienne")) { m.edit(r.with("head.millegrain", it)) }
    PartMetal(cat, r, r.at("head.metal") as? String) { m.edit(r.with("head.metal", it)) }
    Label(tr("Halo")); Chips(listOf("0" to tr("Aucun"), "1" to tr("1 halo"), "2" to tr("2 halos")), r.int("halo", 1).toString()) { m.edit(r.with("halo", it.toInt())) }
}

@Composable
internal fun CorpsPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit, withSides: Boolean = true, state: EngineState? = null) {
    val ctx = LocalContext.current; val r = m.ring; val size = r.num("size", 54.0)
    PickRow(tr("Style du corps"), cat.label(cat.shanks, r.str("shankStyle", "fendu")), Thumbs.get(ctx, "shanks", r.str("shankStyle", "fendu"))) { onPicker("shank") }
    when (r.str("shankStyle", "fendu")) {
        "chevron" -> ValueSlider(tr("Hauteur du V"), r.num("wave", 3.0), 0.5..7.0, "mm", 1, step = 0.1) { m.edit(r.with("wave", it)) }
        "contour" -> ValueSlider(tr("Creux du contour"), r.num("wave", 3.0), 0.5..7.0, "mm", 1, tr("la place de la pierre de la bague voisine"), step = 0.1) { m.edit(r.with("wave", it)) }
        "ouvert" -> OpenRingPanel(m)
        "spirale" -> {
            ValueSlider(tr("Nombre de tours"), r.num("coils", 3.0), 2.0..5.0, "", 0, step = 1.0) { m.edit(r.with("coils", it.toInt())) }
            ValueSlider(tr("Écart entre les tours"), r.num("coilGap", 0.5), 0.2..3.0, "mm", 1, step = 0.1) { m.edit(r.with("coilGap", it)) }
        }
    }
    Label(tr("Profil")); Chips(cat.profiles.map { it.id to it.label }, r.str("profile", "confort")) { m.edit(r.with("profile", it)) }
    if (r.at("innerD") != null) {
        val jonc = r.jewel == "jonc"
        ValueSlider(if (jonc) tr("Diamètre intérieur du jonc") else tr("Diamètre intérieur de la créole"), r.num("innerD", 60.0), if (jonc) 50.0..75.0 else 8.0..60.0, "mm", 1, if (jonc) tr("poignet : 55 à 65 mm le plus souvent") else tr("une paire : poids et chiffrage à doubler"), step = 0.5) { m.edit(r.with("innerD", it)) }
    } else ValueSlider(tr("Tour de doigt (taille FR)"), size, 40.0..72.0, "", 1, tr("US {0} · UK {1} · Ø {2} mm", RingSizes.usLabel(size), RingSizes.uk(size), fmt(RingSizes.diameterMm(size))), step = 0.5) { m.edit(r.with("size", it)) }
    ValueSlider(tr("Largeur dessous"), r.num("bottomW", 2.2), 1.4..4.5, "mm") { m.edit(r.with("bottomW", it)) }
    ValueSlider(tr("Largeur sous la tête"), r.num("topW", 1.7), 1.2..4.5, "mm") { m.edit(r.with("topW", it)) }
    ValueSlider(tr("Épaisseur dessous"), r.num("bottomT", 1.8), 1.0..3.0, "mm", hint = if (r.num("bottomT", 1.8) < 1.2) tr("sous le minimum conseillé de 1,20 mm") else null) { m.edit(r.with("bottomT", it)) }
    ValueSlider(tr("Épaisseur sous la tête"), r.num("topT", 1.5), 1.0..3.0, "mm") { m.edit(r.with("topT", it)) }
    Label(tr("Métal")); Chips(cat.metals.map { it.id to it.label }, r.str("metal", "jaune")) { m.edit(r.with("metal", it)) }
    // évidement intérieur (Drakon « Hollow Ring ») : moins d'or, même allure de l'extérieur
    val hollow = r.at("hollow.on") as? Boolean ?: false
    Toggle(tr("Évider l’intérieur"), hollow, tr("Canal creusé côté doigt, parois gardées partout : bague plus légère, moins de métal")) { m.edit(r.with("hollow.on", it)) }
    if (hollow) {
        ValueSlider(tr("Épaisseur des parois"), r.numAt("hollow.wall", 0.8), 0.5..1.5, "mm", hint = if (r.numAt("hollow.wall", 0.8) < 0.7) tr("fin : à valider avec le fondeur") else null) { m.edit(r.with("hollow.wall", it)) }
        if (state != null && !state.checking && state.hollowed == 0) Text(tr("Corps trop fin pour être évidé avec ces parois : élargissez ou épaississez le dessous, ou réduisez les parois."), color = C.warn, fontSize = 12.sp)
    }
    if (withSides) AddChatons(m)
}

/** Chatons ajoutés sur le corps (trilogie, création libre). */
@Composable
internal fun AddChatons(m: EditorModel) {
    val r = m.ring
    Label(tr("Chatons posés sur le corps"))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip(tr("+ Ajouter un chaton"), false) {
            val n = r.sides.size; val th = if (n % 2 == 0) 0.6 + 0.25 * (n / 2) else -(0.6 + 0.25 * (n / 2))
            m.edit(r.withSides(r.sides + Ring.side(th, 3.5, tr("Chaton {0}", n + 2))))
        }
        if (r.sides.isNotEmpty()) Chip(tr("Retirer le dernier"), false) { m.edit(r.withSides(r.sides.dropLast(1))) }
    }
}

@Composable
internal fun DecorPanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current; val r = m.ring
    if (r.mode == "bague" && r.int("halo", 1) > 0) ValueSlider(tr("Ø pierres de halo"), r.num("haloStone", 1.3), 0.8..2.2, "mm", hint = tr("{0} ct / pierre", fmt(carats(r.num("haloStone", 1.3)), 3))) { m.edit(r.with("haloStone", it)) }
    if (r.stoneRows().isEmpty() || !r.canRows) Toggle(tr("Pavé sur les épaules"), r.bool("pave", true), if (r.mode == "bague") tr("Commence à la sortie du chaton, s’arrête à 60°") else tr("Laisse la place aux motifs et au plateau")) { m.edit(r.with("pave", it)) }
    if (r.bool("pave", true) && (r.stoneRows().isEmpty() || !r.canRows)) ValueSlider(tr("Ø pierres de pavé"), r.num("paveStone", 1.2), 0.8..2.2, "mm") { m.edit(r.with("paveStone", it)) }
    Label(tr("Serti d’accompagnement")); Chips(cat.accents.map { it.id to it.label }, r.str("accent", "grains")) { m.edit(r.with("accent", it)) }
    Label(tr("Taille des pierres d’accompagnement")); Chips(cat.accentCuts.map { it.id to it.label }, r.str("accentCut", "rond")) { m.edit(r.with("accentCut", it)) }
    val ag = cat.gem(r.str("accentGem", "diamant"))
    PickRow(tr("Pierre d’accompagnement"), ag.name, Thumbs.get(ctx, "gems", ag.id)) { onPicker("accentGem") }
}

// ---------------- Panneaux des outils ----------------

@Composable
internal fun SelBar(m: EditorModel, hint: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x5516304D)).border(1.dp, Color(0xFF2B4F78), RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Dot(C.sel); HGap(10)
        Column(Modifier.weight(1f)) { Text(m.selectName.ifEmpty { tr("Aucune sélection") }, color = C.text, fontWeight = FontWeight.SemiBold); Text(hint, color = C.text2, fontSize = 11.5.sp) }
        m.deleteLabel?.let { label ->
            Box(Modifier.size(34.dp).clip(CircleShape).clickable { m.deleteSelection() }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Delete, label, tint = C.err, modifier = Modifier.size(19.dp))
            }
        }
        if (m.selTag.isNotEmpty()) Box(Modifier.size(34.dp).clip(CircleShape).clickable { m.pick("", "") }, contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Close, tr("Désélectionner"), tint = C.text2, modifier = Modifier.size(18.dp))
        }
    }
}

/** Valeur encadrée de − et + (d = −1 ou +1). */
@Composable
private fun Stepper2(text: String, modifier: Modifier, onStep: (Int) -> Unit) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = C.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
        listOf(Icons.Filled.Remove to -1, Icons.Filled.Add to 1).forEach { (ic, d) ->
            Box(Modifier.padding(start = 4.dp).size(width = 32.dp, height = 30.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, C.line, RoundedCornerShape(8.dp)).clickable { onStep(d) },
                contentAlignment = Alignment.Center) { Icon(ic, null, tint = Color(0xFFCFCAC0), modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun MovePanel(m: EditorModel, cat: Catalog, onPicker: (String) -> Unit) {
    if (m.ring.jewel == "collier") { NeckMovePanel(m); return }
    if (m.ring.jewel == "oreille") { EarMovePanel(m, cat, onPicker); return }
    val target = m.moveTarget
    SelBar(m, if (target == null) tr("Touchez un élément : motif, chaton, pierre, griffe…") else tr("Glissez une flèche pour déplacer, un anneau pour tourner"))
    if (target == null) return
    if (target == "head" && m.selKind !in listOf("chaton", "")) Text(if (m.ring.mode == "chevaliere") tr("Le plateau se déplace en entier : le corps le suit.") else tr("Cet élément se déplace avec tout son chaton."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
    val engraving = target.startsWith("elem") && isEngraving(m.ring.elements.getOrNull(m.elemIndex)?.optString("type") ?: "")
    if (engraving) { EngraveButton(m, m.elemIndex); Text(if (m.ring.elements.getOrNull(m.elemIndex)?.optString("on") == "libre") tr("Partout : flèches = déplacer le projecteur, anneaux = l’orienter ; le dessin épouse le métal qu’il touche (flancs, côtés, épaules…).") else tr("Le calque glisse sur le métal : flèches X, Y, Z ; anneau vert = tourner le dessin, bleu = faire le tour du doigt (du plateau vers le corps), rouge = glisser en travers de l’anneau. Pour graver n’importe où, choisissez « Posé sur : Partout »."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(bottom = 4.dp)) }
    if (target.startsWith("elem") && !engraving) Row(Modifier.padding(bottom = 4.dp)) { Chip(tr("+ Ajouter un élément"), false) { onPicker("motif") } }   // en haut : visible sans faire défiler
    if (target.startsWith("elem") && !engraving) ElementLook(m, cat, m.elemIndex)          // miroir et métal aussi avec l'outil Déplacer
    if (target.startsWith("side")) SideMetal(m, cat)
    val (off, rot) = m.transformOf(target)
    // une ligne par axe : position (mm) et, pour ce qui tourne, rotation (°) côte à côte — tout reste visible sans défiler
    val stepDeg = if (m.step >= 0.5) 15.0 else if (m.step >= 0.1) 5.0 else 1.0
    Label(if (rot != null) tr("Position (mm) · rotation (°)") else tr("Position (mm)"))
    listOf(Triple("X", C.axisX, 0), Triple("Y", C.axisY, 1), Triple("Z", C.axisZ, 2)).forEach { (n, c, i) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2).border(1.dp, C.line, RoundedCornerShape(10.dp)).padding(start = 10.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(n, color = c, fontWeight = FontWeight.Bold, modifier = Modifier.width(16.dp))
            Stepper2((if (off[i] > 0) "+" else "") + fmt(off[i]), Modifier.weight(1f)) { d -> m.setTransform(target, off.toMutableList().also { it[i] = Math.round((off[i] + d * m.step) * 1000) / 1000.0 }, null) }
            if (rot != null) Stepper2(fmt(rot[i], 0) + "°", Modifier.weight(1f)) { d -> m.setTransform(target, null, rot.toMutableList().also { it[i] = ((rot[i] + d * stepDeg + 540) % 360) - 180 }) }
        }
    }
    Label(tr("Pas")); Chips(listOf("0.01", "0.05", "0.1", "0.5").map { it to it.replace('.', ',') + tr(" mm") + when (it) { "0.5" -> " · 15°"; "0.1" -> " · 5°"; "0.05", "0.01" -> " · 1°"; else -> "" } }, m.step.toString()) { m.step = it.toDouble() }
    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip(tr("Remettre à zéro"), false) { m.setTransform(target, listOf(0.0, 0.0, 0.0), if (rot != null) listOf(0.0, 0.0, 0.0) else null) }
        if (m.chatonOfSelection != null) Chip(tr("Tout le chaton"), false) { m.widen() }
    }
    if (target.startsWith("prong")) Text(tr("Seule la pointe de la griffe se déplace ; son pied reste soudé au rail bas."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
    if (target.startsWith("elem") && !engraving) Text(tr("Pour le glisser le long de l’anneau en épousant le corps : outil Choisir → Position sur l’anneau."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
    if (target == "head") Toggle(tr("Le corps suit le chaton"), m.ring.bool("follow", true), tr("Les épaules se déforment en douceur pour rester soudées")) { m.edit(m.ring.with("follow", it)) }
}

@Composable
private fun ScalePanel(m: EditorModel) {
    val r = m.ring; val p = m.prong
    when (m.selKind) {
        "elem" -> { SelBar(m, tr("Taille du motif")); ElementSize(m, m.elemIndex); return }
        "stone" -> { SelBar(m, tr("Taille de la pierre")); StoneSize(m); return }
        "pave" -> { SelBar(m, tr("Pierres d’accompagnement")); ValueSlider(tr("Ø pierres de pavé"), r.num("paveStone", 1.2), 0.8..2.2, "mm") { m.edit(r.with("paveStone", it)) }; return }
        "halo" -> { SelBar(m, tr("Halo")); ValueSlider(tr("Ø pierres de halo"), r.num("haloStone", 1.3), 0.8..2.2, "mm") { m.edit(r.with("haloStone", it)) }; return }
        "plateau" -> { SelBar(m, tr("Dimensions du plateau")); PlateauSize(m); return }
        "side" -> { SelBar(m, tr("Taille du chaton ajouté")); StoneSize(m); ChatonParts(m, top = true, low = true); return }
    }
    SelBar(m, if (p == null && m.selKind !in listOf("top", "low")) tr("Touchez une griffe, le rail haut ou le rail bas pour le régler seul") else tr("Réglé seul"))
    if (p != null) { ProngControls(m, p, bend = false); return }
    if (m.selKind !in listOf("top", "low")) {
        ValueSlider(tr("Longueur de toutes les griffes"), m.hNum("len", 1.0) * 100, 70.0..160.0, "%", 0, step = 5.0) { m.hSet("len", it / 100) }
        ValueSlider(tr("Épaisseur de toutes les griffes"), 2 * m.hNum("prongR", 0.36), 0.6..1.4, tr("mm Ø"), hint = tr("minimum conseillé 0,70 mm")) { m.hSet("prongR", it / 2) }
    }
    ChatonParts(m, top = m.selKind != "low", low = m.selKind != "top", thickness = false)
}

/** Rail haut et rail bas du chaton visé (central ou ajouté) : taille et, si demandé, épaisseur. */
@Composable
internal fun ChatonParts(m: EditorModel, top: Boolean, low: Boolean, thickness: Boolean = true) {
    if (top) {
        ValueSlider(tr("Partie haute du chaton"), m.hNum("top", 1.0) * 100, 70.0..140.0, "%", 0, tr("rail sous le rondiste"), step = 5.0) { m.hSet("top", it / 100) }
        if (thickness) ValueSlider(tr("Diamètre du rail haut"), 2 * m.hNum("railR", 0.3), 0.4..1.4, tr("mm Ø")) { m.hSet("railR", it / 2) }
    }
    if (low) {
        ValueSlider(tr("Partie basse du chaton"), m.hNum("bottom", 1.0) * 100, 50.0..150.0, "%", 0, tr("largeur du pied du panier"), step = 5.0) { m.hSet("bottom", it / 100) }
        if (thickness) ValueSlider(tr("Diamètre du rail bas"), 2 * m.hNum("lowRailR", 0.32), 0.4..1.6, tr("mm Ø")) { m.hSet("lowRailR", it / 2) }
    }
}

/** Une griffe du chaton visé : longueur, diamètre et courbure, réglés pour elle seule. */
@Composable
internal fun ProngControls(m: EditorModel, p: Int, len: Boolean = true, thick: Boolean = true, bend: Boolean = true) {
    if (len) ValueSlider(tr("Longueur de la griffe {0}", p), m.hNum("prong.$p.len", m.hNum("len", 1.0)) * 100, 70.0..160.0, "%", 0, step = 5.0) { m.hSet("prong.$p.len", it / 100) }
    if (thick) ValueSlider(tr("Diamètre de la griffe {0}", p), 2 * m.hNum("prong.$p.r", m.hNum("prongR", 0.36)), 0.6..1.4, tr("mm Ø"), hint = tr("minimum conseillé 0,70 mm")) { m.hSet("prong.$p.r", it / 2) }
    if (bend) ValueSlider(tr("Courbure de la griffe {0} (pétale)", p), m.hNum("prong.$p.bend", m.hNum("bend", 0.0)), 0.0..0.8, "mm") { m.hSet("prong.$p.bend", it) }
}

@Composable
private fun ThickPanel(m: EditorModel) {
    val r = m.ring; val p = m.prong
    when {
        p != null -> { SelBar(m, tr("Épaisseur de cette griffe seule")); ProngControls(m, p, len = false, bend = false); return }
        m.selKind == "top" -> { SelBar(m, tr("Épaisseur du rail haut")); ValueSlider(tr("Diamètre du rail haut"), 2 * m.hNum("railR", 0.3), 0.4..1.4, tr("mm Ø")) { m.hSet("railR", it / 2) }; return }
        m.selKind == "low" -> { SelBar(m, tr("Épaisseur du rail bas")); ValueSlider(tr("Diamètre du rail bas"), 2 * m.hNum("lowRailR", 0.32), 0.4..1.6, tr("mm Ø")) { m.hSet("lowRailR", it / 2) }; return }
        m.selKind == "elem" -> { SelBar(m, tr("Épaisseur du métal du motif")); ElementThick(m, m.elemIndex); return }
        m.selKind == "side" -> { SelBar(m, tr("Épaisseur du chaton ajouté")); ValueSlider(tr("Diamètre des griffes"), 2 * m.hNum("prongR", 0.36), 0.6..1.4, tr("mm Ø")) { m.hSet("prongR", it / 2) }; ChatonParts(m, top = true, low = true); return }
        r.climbCfg != null -> { SelBar(m, tr("Contour d’oreille")); ClimbNote(); return }
        r.dropCfg != null -> { SelBar(m, tr("Boucles pendantes")); DropTiersNote(); return }
        r.hoopCfg != null -> { SelBar(m, tr("Épaisseur de la créole")); ValueSlider(tr("Épaisseur"), r.numAt("hoop.thick", 1.7), 1.0..6.0, "mm", 1, step = 0.1) { m.edit(r.hoopSet("thick", it)) }; return }
        m.selKind == "shank" -> {
            SelBar(m, tr("Épaisseur du corps"))
            ValueSlider(tr("Épaisseur dessous"), r.num("bottomT", 1.8), 1.0..3.0, "mm", hint = if (r.num("bottomT", 1.8) < 1.2) tr("sous le minimum conseillé de 1,20 mm") else null) { m.edit(r.with("bottomT", it)) }
            ValueSlider(tr("Épaisseur sous la tête"), r.num("topT", 1.5), 1.0..3.0, "mm") { m.edit(r.with("topT", it)) }
            return
        }
        m.selKind == "plateau" -> { SelBar(m, tr("Hauteur du plateau")); ValueSlider(tr("Hauteur du plateau"), r.numAt("signet.h", 2.4), 1.0..5.0, "mm") { m.edit(r.with("signet.h", it)) }; return }
    }
    val t = r.num("thick", 0.0)
    SelBar(m, tr("Rien de sélectionné : le réglage vaut pour tout le métal"))
    ValueSlider(tr("Épaisseur ajoutée à tout le métal"), t, -0.3..0.5, "mm", hint = tr("Le tour de doigt ne change pas · le poids se recalcule dans le Rapport")) { m.edit(r.with("thick", it)) }
    Text(tr("Corps sous la tête : {0} mm · griffes Ø {1} mm", fmt(r.num("topT", 1.5) + t), fmt(0.72 + t)), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun BendPanel(m: EditorModel) {
    val r = m.ring; val p = m.prong
    when {
        p != null -> { SelBar(m, tr("Courbure de cette griffe seule")); ProngControls(m, p, len = false, thick = false); return }
        m.selKind == "elem" -> { SelBar(m, tr("Inclinaison du motif")); ElementTilt(m, m.elemIndex); return }
        m.selKind == "side" -> { SelBar(m, tr("Courbure des griffes du chaton ajouté")); ValueSlider(tr("Courbure des griffes (pétale)"), m.hNum("bend", 0.0), 0.0..0.8, "mm") { m.hSet("bend", it) }; return }
    }
    if (r.climbCfg != null) { SelBar(m, tr("Contour d’oreille")); ClimbNote(); return }
    if (r.dropCfg != null) { SelBar(m, tr("Boucles pendantes")); DropTiersNote(); return }
    if (r.hoopCfg != null) { SelBar(m, tr("Forme de la créole")); ValueSlider(tr("Allongement"), r.numAt("hoop.ratio", 1.0), 0.8..2.4, "×", step = 0.05) { v -> m.edit(r.hoopSet("ratio", v).let { if (r.at("hoop.shape") == "rond") it.hoopSet("shape", "ovale") else it }) }; return }
    SelBar(m, if (m.selKind == "shank") tr("Courbure du corps") else tr("Touchez une griffe ou un motif pour le courber seul"))
    ValueSlider(tr("Courbure du corps (en S)"), r.num("shankBend", 0.0), -3.0..3.0, "mm", hint = tr("Courbe douce sur tout le tour, le sommet reste sous la tête")) { m.edit(r.with("shankBend", it)) }
    if (r.mode == "bague" && m.selKind != "shank") ValueSlider(tr("Courbure de toutes les griffes (pétale)"), r.numAt("head.bend", 0.0), 0.0..0.8, "mm") { m.edit(r.with("head.bend", it)) }
}

@Composable
private fun MeasurePanel(m: EditorModel, s: EngineState, onPicker: (String) -> Unit) {
    val size = m.ring.num("size", 54.0); val rr = m.ring
    val sizeRows = when (rr.jewel) {
        "pendentif", "boucle" -> emptyList()
        "jonc", "creole" -> listOf(tr("Diamètre intérieur") to tr("{0} mm", fmt(rr.num("innerD", 60.0), 1))) + (if (rr.jewel == "jonc") listOf(tr("Tour de poignet") to tr("≈ {0} mm", fmt(rr.num("innerD", 60.0) * Math.PI, 0))) else emptyList())
        else -> listOf(tr("Diamètre intérieur") to tr("{0} mm", fmt(RingSizes.diameterMm(size))), tr("Tour de doigt") to tr("{0} mm (FR {1} · US {2} · UK {3})", fmt(size, 1), fmt(size, 1), RingSizes.usLabel(size), RingSizes.uk(size)))
    }
    val rows = sizeRows + listOf(
        tr("Largeur de la tête") to if (s.headWidth > 0) tr("{0} mm", fmt(s.headWidth)) else "—", (if (rr.jewel == "bague") tr("Hauteur au-dessus du doigt") else tr("Hauteur de la pièce")) to tr("{0} mm", fmt(s.headHeight)),
        tr("Encombrement (L × H × P)") to tr("{0} × {1} × {2} mm", fmt(s.size[0]), fmt(s.size[1]), fmt(s.size[2])),
    ) + (if (s.splitGap > 0) listOf(tr("Écart des branches") to tr("{0} mm", fmt(s.splitGap))) else emptyList())
    rows.forEach { (a, b) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp)) { Text(a, color = Color(0xFFCFCAC0), fontSize = 13.5.sp, modifier = Modifier.weight(1f)); Text(b, color = C.text, fontSize = 13.5.sp) }
    }
    // fabrication (d'après Drakon) : écart entre pierres, carte des épaisseurs
    s.gemGap?.let { g ->
        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
            Text(tr("Écart mini entre pierres"), color = Color(0xFFCFCAC0), fontSize = 13.5.sp, modifier = Modifier.weight(1f))
            Text(if (g < 0) tr("chevauchement {0} mm", fmt(-g)) else tr("{0} mm", fmt(g)), color = if (s.gemCollisions > 0) C.err else C.text, fontSize = 13.5.sp)
        }
        if (s.gemCollisions > 0) Text(tr("{0} paire{1} de pierres se touchent (moins de 0,08 mm) : elles sont en rouge. Écartez-les ou réduisez leur taille.", s.gemCollisions, if (s.gemCollisions > 1) "s" else ""), color = C.err, fontSize = 12.sp)
    }
    Toggle(tr("Carte des épaisseurs"), m.thickness, tr("Rouge : moins de 0,60 mm (risque à la fonte) · orange : 0,60 à 0,80 mm · vert puis bleu : confortable à massif")) { m.thickness = it }
    ReferencePanel(m, onPicker)
    if (m.thickness) Text(s.thickMin?.let { tr("Épaisseur mini {0} mm · {1} % de la surface sous 0,60 mm", fmt(it), fmt(s.thickShare * 100, 1)) } ?: tr("Calcul de la carte…"), color = if ((s.thickMin ?: 1.0) < 0.6) C.warn else C.text2, fontSize = 12.sp)
}

/** Photo ou croquis de référence (Drakon « Blueprint ») : affiché en transparence sur la vue 3D. */
@Composable
private fun ReferencePanel(m: EditorModel, onPicker: (String) -> Unit) {
    val ctx = LocalContext.current
    val has = remember(m.project.id, m.refVersion) { fr.gemsofrod.cad.Images.reference(ctx, m.project.id) != null }
    Label(tr("Photo ou croquis de référence"))
    if (!has) { Row { Chip(tr("Choisir une photo ou un croquis"), false) { onPicker("reference") } }; Text(tr("Affiché en transparence sur la bague pour dessiner d’après lui (croquis du client, photo d’une bague)."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp)); return }
    val r = m.ring
    Toggle(tr("Afficher la référence"), r.at("reference.on") as? Boolean != false) { m.edit(r.with("reference.on", it)) }
    ValueSlider(tr("Transparence"), r.numAt("reference.opacity", 0.45) * 100, 10.0..90.0, "%", 0, step = 5.0) { m.edit(r.with("reference.opacity", it / 100)) }
    ValueSlider(tr("Taille"), r.numAt("reference.scale", 1.0) * 100, 30.0..250.0, "%", 0, step = 5.0) { m.edit(r.with("reference.scale", it / 100)) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip(tr("Changer"), false) { onPicker("reference") }
        Chip(tr("Retirer"), false) { fr.gemsofrod.cad.Images.deleteReference(ctx, m.project.id); m.refVersion++ }
    }
}

internal fun bailLabelUi(r: Ring): String = BAILS.firstOrNull { it.first == ((r.at("bail.type") as? String) ?: "anneau") }?.second?.lowercase() ?: "anneau"

/** Dessiner sur la bague (mode Dessin, 01/12/2026) : un trait au doigt ou au stylet sur le métal devient un fil soudé. */
@Composable
private fun PenPanel(m: EditorModel) {
    val wires = m.ring.elements.withIndex().filter { it.value.optString("type") == "fil" }
    Text(tr("Tracez directement sur le métal, au doigt ou au stylet : le trait suit la surface et devient un fil soudé, à moitié noyé dans le métal. Un trait commencé hors du métal fait tourner la vue."),
        color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
    ValueSlider(tr("Épaisseur du fil"), m.penR * 2, 0.5..3.0, tr("mm Ø"), step = 0.05) { m.penR = it / 2 }
    Text(tr("{0} fil(s) dessiné(s) · « Annuler » en haut retire le dernier trait. Chaque fil se sélectionne ensuite pour être déplacé, tourné ou supprimé.", wires.size), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
}

/** Pesanteur et mouvement (22/12/2026, demande de Sébastien) : ce qui pend balance quand on tourne la vue ou qu'on penche le téléphone. */
object Motion { var on by androidx.compose.runtime.mutableStateOf(true) }

/** Téléphone penché sur le côté : l'angle (degrés) est donné au moteur, la pesanteur suit. Capteur coupé dès que la vue disparaît. */
@Composable
private fun PhoneLean(onLean: (Double) -> Unit) {
    val ctx = LocalContext.current
    val send by androidx.compose.runtime.rememberUpdatedState(onLean)
    androidx.compose.runtime.DisposableEffect(ctx) {
        val sm = ctx.getSystemService(android.content.Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val sensor = sm?.getDefaultSensor(android.hardware.Sensor.TYPE_GRAVITY)
        var last = 0.0
        val l = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(e: android.hardware.SensorEvent) {
                val deg = Math.toDegrees(kotlin.math.asin((e.values[0] / 9.81).toDouble().coerceIn(-1.0, 1.0)))
                if (kotlin.math.abs(deg - last) >= 2.0) { last = deg; send(deg) }   // une main qui tremble ne réveille pas le bijou
            }
            override fun onAccuracyChanged(s: android.hardware.Sensor?, a: Int) {}
        }
        if (sensor != null) sm?.registerListener(l, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(l); send(0.0) }
    }
}
