package fr.gemsofrod.cad

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import fr.gemsofrod.cad.ui.withJewel
import fr.gemsofrod.cad.ui.braceTarget
import fr.gemsofrod.cad.ui.withBraceTarget
import fr.gemsofrod.cad.ui.climbTarget
import fr.gemsofrod.cad.ui.dropTiers
import fr.gemsofrod.cad.ui.withClimbTarget
import fr.gemsofrod.cad.ui.hoopRows
import fr.gemsofrod.cad.ui.withDropTiers
import fr.gemsofrod.cad.ui.stoneRows
import fr.gemsofrod.cad.ui.withHoopRows
import fr.gemsofrod.cad.ui.withStoneRows
import fr.gemsofrod.cad.ui.C
import fr.gemsofrod.cad.ui.earChains
import fr.gemsofrod.cad.ui.withEarChain
import fr.gemsofrod.cad.ui.withEarChains
import fr.gemsofrod.cad.ui.EditorModel
import fr.gemsofrod.cad.ui.EditorOverlay
import fr.gemsofrod.cad.ui.DrawScreen
import fr.gemsofrod.cad.ui.EditorScreen
import fr.gemsofrod.cad.ui.ExportScreen
import fr.gemsofrod.cad.ui.PickerScreen
import fr.gemsofrod.cad.ui.ProjectsScreen
import fr.gemsofrod.cad.ui.RenderScreen
import fr.gemsofrod.cad.ui.ReportScreen
import fr.gemsofrod.cad.ui.ViewsScreen
import fr.gemsofrod.cad.ui.addMotif
import fr.gemsofrod.cad.ui.addEngraving
import fr.gemsofrod.cad.ui.neckSet
import fr.gemsofrod.cad.ui.neckStr
import fr.gemsofrod.cad.ui.earHoles
import fr.gemsofrod.cad.ui.withEarHoles
import fr.gemsofrod.cad.ui.withEar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

/**
 * Écran racine. La WebView du moteur 3D reste dans la composition en permanence (elle porte
 * l'état de la scène) : posée sur la zone 3D de l'atelier, et masquée derrière les autres écrans,
 * qui ont un fond opaque, quand on les ouvre.
 */
@Composable
fun StudioCaoApp(engine: Engine, store: ProjectStore, catalog: Catalog, demo: String?) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("studio-cao", Context.MODE_PRIVATE) }
    // Projet ouvert, gardé par Android quand il recrée l'activité (mémoire basse pendant le choix d'une
    // photo, appli remise au premier plan après un long moment) : on rouvre alors ce projet là où il était
    // (enregistré 0,4 s après chaque modification) au lieu de retomber sur l'accueil.
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val restored = remember { if (demo == null) openId?.let { id -> store.list().firstOrNull { it.id == id } } else null }
    var screen by remember { mutableStateOf(demo?.let { demoScreen(it) } ?: if (restored != null) "atelier" else "projets") }
    var picker by remember { mutableStateOf<String?>(when (demo) { "libre-catalogue" -> "motif"; "gravure-catalogue" -> "gravure"; "collier-perles" -> "neck:bead:rows.0.pattern.0.gem"; "gratuit-pierres" -> "gem"; "gratuit-motifs" -> "motif"; else -> null }) }
    var editor by remember { mutableStateOf<EditorModel?>(demo?.let { EditorModel(demoProject(it)).also { m -> demoSetup(m, it) } } ?: restored?.let { EditorModel(it) }) }
    LaunchedEffect(editor) { if (demo == null) openId = editor?.project?.id }
    var refresh by remember { mutableIntStateOf(0) }
    var viewport by remember { mutableStateOf(IntRect(0, 0, 0, 0)) }
    // Origine de la boîte racine dans la fenêtre : le viewport est mesuré dans le repère de la fenêtre
    // (barre d'état comprise), alors que la WebView est placée à l'intérieur de cette boîte déjà décalée.
    var origin by remember { mutableStateOf(IntOffset(0, 0)) }
    val state by engine.state.collectAsState()
    val ready by engine.ready.collectAsState()
    var report by remember { mutableStateOf<Report?>(null) }
    var views by remember { mutableStateOf<List<OrthoView>?>(null) }
    var render by remember { mutableStateOf<ByteArray?>(null) }
    var ambiance by remember { mutableStateOf("studio") }
    var exportBusy by remember { mutableStateOf(false) }
    var exportMsg by remember { mutableStateOf<String?>(null) }
    var shrink by remember { mutableStateOf(true) }
    var sprue by remember { mutableStateOf(false) }
    // tarifs de l'utilisateur (« Mes tarifs ») et Studio Pro (atelier : toujours actif ; Play : Google Play Billing)
    var tariffs by remember { mutableStateOf(TariffStore.load(ctx)) }
    var proReason by remember { mutableStateOf<String?>(null) }
    var backTo by remember { mutableStateOf("projets") }
    LaunchedEffect(Unit) {
        Store.start(ctx)
        // captures de la version gratuite (CI) : Pro coupé, formules d'exemple à la place de celles de Google Play
        if (demo?.startsWith("gratuit") == true) {
            Pro.active = false
            Pro.offers = listOf(ProOffer("mensuel", tr("Mensuel"), tr("12,99 € / mois"), tr("renouvelé chaque mois · résiliable à tout moment")),
                ProOffer("annuel", tr("Annuel"), tr("99,99 € / an"), tr("7 jours d’essai gratuit, puis renouvelé chaque année · résiliable à tout moment")),
                ProOffer("a_vie", tr("À vie"), "249,00 €", tr("Un seul paiement · toutes les mises à jour")))
        }
        if (demo == "gratuit-pro") proReason = tr("L’export STL pour l’impression 3D")
    }
    // fichier prêt à enregistrer (plans PDF ou maillage pour l'impression 3D) et son libellé
    var pending by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }
    val onSaved: (android.net.Uri?) -> Unit = { uri ->
        val p = pending; pending = null
        if (uri != null && p != null) { ctx.contentResolver.openOutputStream(uri)?.use { it.write(p.first) }; toast(ctx, tr("{0} enregistré", p.second)) }
    }
    val saveStl = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("model/stl"), onSaved)
    val save3mf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("model/3mf"), onSaved)
    val saveObj = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("model/obj"), onSaved)
    val savePdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf"), onSaved)
    var pdfWanted by remember { mutableStateOf(false) }
    // vidéo 360° (lot 5) : images reçues du moteur, puis assemblage MP4 et partage
    var videoMsg by remember { mutableStateOf<String?>(null) }
    val videoFrames = remember { mutableListOf<ByteArray>() }
    val videoScope = rememberCoroutineScope()
    // images du téléphone : image à graver (nouvelle, ou remplaçant celle de l'élément imageTarget) et photo de référence
    var imageTarget by remember { mutableStateOf(-1) }
    val pickEngraveImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val mm = editor; if (uri != null && mm != null) {
            val img = Images.grayFromUri(ctx, uri)
            if (img == null) toast(ctx, tr("Image illisible")) else fr.gemsofrod.cad.ui.addImageEngraving(mm, img, imageTarget)
        }
    }
    val pickReference = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val mm = editor; if (uri != null && mm != null) { if (Images.saveReference(ctx, mm.project.id, uri)) { mm.refVersion++; mm.edit(mm.ring.with("reference.on", true)) } else toast(ctx, tr("Image illisible")) }
    }
    val imageRequest = androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    val onPickerOrImage: (String) -> Unit = { p ->
        when {
            p == "image" -> { imageTarget = -1; pickEngraveImage.launch(imageRequest) }
            p.startsWith("image:") -> { imageTarget = p.removePrefix("image:").toIntOrNull() ?: -1; pickEngraveImage.launch(imageRequest) }
            p == "reference" -> pickReference.launch(imageRequest)
            p == "dessin" -> screen = "dessin"
            else -> picker = p
        }
    }

    /** Fonction réservée à Studio Pro : l'action si Pro est actif, sinon l'écran des formules. */
    fun needPro(reason: String, action: () -> Unit) {
        if (Pro.active) action() else { proReason = reason; if (screen !in listOf("pro", "tarifs")) backTo = screen; screen = "pro" }
    }
    Pro.onLocked = { reason -> needPro(reason) {} }
    fun openSide(s: String) { if (screen !in listOf("pro", "tarifs")) backTo = screen; proReason = null; screen = s }

    val m = editor
    fun persist() { m?.let { store.save(it.project) } }

    // Reconstruit la bague à chaque modification, changement d'étape, d'outil ou de sélection.
    LaunchedEffect(m?.ring, m?.stage, m?.tool, m?.selectTags, m?.moveTarget, m?.step, m?.thickness, fr.gemsofrod.cad.ui.Motion.on, ready, screen) {
        val mm = m ?: return@LaunchedEffect
        if (!ready) return@LaunchedEffect
        engine.load(mm.ring, if (screen == "atelier" || screen == "pick") mm.stage else 3, mm.view())
        delay(400); persist()
    }
    LaunchedEffect(engine) { engine.picks.collectLatest { p -> editor?.pick(p.tag, p.name, p.anchor, p.near) } }
    LaunchedEffect(engine) {
        engine.strokes.collect { o ->
            val mm = editor ?: return@collect
            val n = mm.ring.elements.count { it.optString("type") == "fil" } + 1
            val e = org.json.JSONObject().put("type", "fil").put("label", tr("Fil dessiné {0}", n)).put("pts", o.getJSONArray("pts")).put("ns", o.getJSONArray("ns")).put("r", o.optDouble("r", 0.5))
            mm.edit(mm.ring.withElements(mm.ring.elements + e))
        }
    }
    LaunchedEffect(engine) {
        engine.frames.collect { f ->
            if (f.index == 0) videoFrames.clear()
            videoFrames.add(f.jpeg); videoMsg = tr("Tournage : image {0} sur {1}…", f.index + 1, f.total)
            if (videoFrames.size == f.total) {
                val frames = videoFrames.toList(); val name = editor?.project?.let { Exports.safeName(it, "mp4") } ?: "bague-360.mp4"
                videoMsg = tr("Montage de la vidéo…")
                videoScope.launch {
                    val out = Exports.file(ctx, name)
                    val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { VideoEncoder.encode(frames, f.w, f.h, 30, out) } }
                    ok.onSuccess { videoMsg = tr("Vidéo prête ({0} s)", frames.size * 2 / 30); Exports.share(ctx, out, "video/mp4", editor?.project?.name ?: tr("Bague")) }
                        .onFailure { videoMsg = tr("Vidéo impossible : {0}", it.message) }
                }
            }
        }
    }
    LaunchedEffect(engine) {
        engine.moves.collectLatest { mv ->
            val mm = editor ?: return@collectLatest
            if (mv.final) { if (mv.neck != null) mm.setNeckPiece(mv.path, mv.neck) else mm.setTransform(mv.path, mv.off, mv.rot) }
        }
    }
    var reportError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(engine) { engine.errors.collectLatest { toast(ctx, tr("Moteur 3D : {0}", it)); if (it.startsWith("rapport") || it.startsWith("fusion")) reportError = it; if (it.startsWith("export") || it.startsWith("fusion")) exportBusy = false } }
    LaunchedEffect(engine) { engine.restarts.collectLatest { if (it > 0) toast(ctx, tr("Moteur 3D relancé")) } }
    LaunchedEffect(engine) { engine.reports.collectLatest { report = it } }
    LaunchedEffect(engine) {
        engine.views.collectLatest { v ->
            views = v
            val mm = editor
            if (pdfWanted && mm != null) {       // « Plans de la bague (PDF) » : vues cotées + nomenclature, enregistrés directement
                pdfWanted = false; exportBusy = false
                val f = Exports.sheetPdf(ctx, mm.project, catalog, v, state.stones, state.necklace, state.ear, state.hoop, state.rows, state.bracelet)
                pending = f.readBytes() to tr("Plans PDF"); exportMsg = tr("Plans PDF prêts : vues cotées et nomenclature (2 pages)")
                savePdf.launch(Exports.safeName(mm.project, "pdf"))
            }
        }
    }
    LaunchedEffect(engine) {
        engine.files.collectLatest { f ->
            val mm = editor
            when (f) {
                is EngineFile.Mesh -> {
                    exportBusy = false
                    val label = f.format.uppercase()
                    runCatching { if (f.format == "3mf") Exports.objTo3mf(f.bytes, mm?.project?.name ?: tr("Bague")) else f.bytes }
                        .onSuccess { bytes ->
                            exportMsg = tr("{0} prêt : {1} triangles · {2} cm³", label, f.triangles, fmtFr(f.volume / 1000, 3)) +
                                (if (f.pieces > 1) "\n" + tr("Attention : le métal est en {0} morceaux", f.pieces) else "") +
                                f.cuts.joinToString("") { "\n" + tr("Attention : {0}", fr.gemsofrod.cad.ui.gemCutText(it)) }; pending = bytes to tr("Fichier {0}", label)
                            if (mm != null) when (f.format) { "3mf" -> save3mf; "obj" -> saveObj; else -> saveStl }.launch(Exports.safeName(mm.project, f.format))
                        }
                        .onFailure { exportMsg = tr("Export {0} impossible : {1}", label, it.message) }
                }
                is EngineFile.Png -> when (f.purpose) {
                    "vignette" -> if (mm != null) { store.thumb(mm.project).writeBytes(f.bytes); refresh++ }
                    else -> render = if (Pro.active) f.bytes else Exports.watermark(f.bytes)
                }
            }
        }
    }

    fun leaveEditor() {
        val mm = editor ?: return
        persist(); engine.render(320, 320, "studio", "vignette")
        screen = "projets"; editor = null; refresh++
    }
    fun open(s: String) {
        val mm = editor ?: return
        when (s) {
            "rapport" -> { report = null; reportError = null; engine.load(mm.ring, 3, mm.view()); engine.report() }
            "rendu" -> { render = null; engine.load(mm.ring, 3, org.json.JSONObject().put("tool", "choisir")); engine.render(1080, 1350, ambiance, "rendu") }
            "vues" -> { views = null; engine.load(mm.ring, 3, org.json.JSONObject().put("tool", "choisir")); engine.views() }
            "export" -> exportMsg = null
        }
        screen = s
    }

    // Démonstration : ouvrir directement l'écran demandé une fois le moteur prêt.
    LaunchedEffect(ready) { if (ready && demo != null && demoScreen(demo) in listOf("rapport", "rendu", "vues", "export")) { delay(1500); open(demoScreen(demo)) } }

    BackHandler(enabled = screen != "projets") {
        when { picker != null -> picker = null; screen == "atelier" -> leaveEditor(); screen in listOf("pro", "tarifs") -> screen = backTo; else -> screen = "atelier" }
    }

    Box(Modifier.fillMaxSize().background(C.bg).onGloballyPositioned { c -> val p = c.positionInRoot(); origin = IntOffset(p.x.toInt(), p.y.toInt()) }) {
        // ---- moteur 3D, toujours présent ----
        val density = LocalDensity.current
        val inEditor = screen == "atelier" && picker == null && viewport.width > 0
        val web by engine.view.collectAsState()
        key(web) { AndroidView(factory = { (web.parent as? android.view.ViewGroup)?.removeView(web); web },
            // sous une liste (pierre, taille…) la vue garde sa taille, cachée derrière : pas d'image plein écran à recalculer à l'aller et au retour
            modifier = if (inEditor || (screen == "atelier" && viewport.width > 0)) Modifier.zIndex(if (inEditor) 1f else 0f).offset { IntOffset(viewport.left - origin.x, viewport.top - origin.y) }.size(with(density) { viewport.width.toDp() }, with(density) { viewport.height.toDp() })
            else Modifier.zIndex(0f).fillMaxSize()) }
        if (inEditor && m != null) EditorOverlay(m, state, onLean = { engine.lean(it) }, onCamera = { engine.camera(it) },
            Modifier.zIndex(1.5f).offset { IntOffset(viewport.left - origin.x, viewport.top - origin.y) }.size(with(density) { viewport.width.toDp() }, with(density) { viewport.height.toDp() }))
        Box(Modifier.fillMaxSize().zIndex(if (inEditor) 0.5f else 2f)) {
            when {
                picker == "bibliotheque" && m != null && !Pro.active -> { picker = null; needPro(tr("Ma bibliothèque")) {} }
                picker == "bibliotheque" && m != null -> fr.gemsofrod.cad.ui.LibraryScreen(onBack = { picker = null }) { e ->
                    m.edit(Library.apply(m.ring, e) { fr.gemsofrod.cad.ui.freeAngle(it) }); picker = null; toast(ctx, tr("« {0} » posé", e.name)) }
                picker == "gravure" && m != null -> PickerScreen("gravure", catalog, "", onBack = { picker = null }) { id -> addEngraving(m, catalog, id); picker = null }
                picker?.startsWith("gravureType:") == true && m != null -> { val k = picker!!.removePrefix("gravureType:").toInt()
                    PickerScreen("gravureType", catalog, m.ring.elements.getOrNull(k)?.optString("pattern") ?: "", onBack = { picker = null }) { id ->
                        m.edit(m.ring.withElement(k, "pattern", id).withElement(k, "label", catalog.engraving(id).label)); picker = null } }
                picker?.startsWith("neck:") == true && m != null -> {
                    // collier : « neck:<liste>:<chemin dans cfg.necklace> » (perle, pierre, taille ou motif)
                    val kind = picker!!.removePrefix("neck:").substringBefore(':'); val path = picker!!.substringAfter("neck:").substringAfter(':')
                    val cur = m.ring.neckStr(path, "")
                    if (kind == "bead") fr.gemsofrod.cad.ui.BeadPickerScreen(catalog, cur, onBack = { picker = null }) { id -> m.edit(m.ring.neckSet(path, id)); picker = null }
                    else PickerScreen(if (kind == "motif") "breloque" else kind, catalog, cur, onBack = { picker = null }) { id ->
                        var r = m.ring.neckSet(path, id)
                        if (kind == "gem" && !path.endsWith(".haloGem")) { val cp = path.substringBeforeLast('.') + ".cut"; val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(r.neckStr(cp, "cabochon-ovale")).style !in listOf("cabochon", "pearl")) r = r.neckSet(cp, g.cut) }
                        m.edit(r); picker = null
                    }
                }
                picker?.startsWith("hoop:") == true && m != null -> {
                    // créole : « hoop:<gem|cut|motif>:<n° du rang ou charm>:<clé> »
                    val (kind, target, key) = picker!!.removePrefix("hoop:").split(':'); val i = target.toIntOrNull()
                    val o = if (i == null) m.ring.at("charm") as? org.json.JSONObject else m.ring.hoopRows().getOrNull(i)
                    PickerScreen(if (kind == "motif") "breloque" else kind, catalog, o?.optString(key, "") ?: "", onBack = { picker = null }) { id ->
                        val n = org.json.JSONObject(o?.toString() ?: "{}").put(key, id)
                        if (kind == "gem") { val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(n.optString("cut", "rond")).style !in listOf("cabochon", "pearl")) n.put("cut", g.cut) }
                        m.edit(if (i == null) m.ring.with("charm", n) else m.ring.withHoopRows(m.ring.hoopRows().mapIndexed { k, x -> if (k == i) n else x })); picker = null
                    }
                }
                picker?.startsWith("rows:") == true && m != null -> {
                    // rang de pierres du corps : « rows:<gem|cut>:<n° du rang>:<clé> »
                    val (kind, target, key) = picker!!.removePrefix("rows:").split(':'); val i = target.toInt(); val o = m.ring.stoneRows().getOrNull(i)
                    PickerScreen(kind, catalog, o?.optString(key, "") ?: "", onBack = { picker = null }) { id ->
                        val n = org.json.JSONObject(o?.toString() ?: "{}").put(key, id)
                        if (kind == "gem") { val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(n.optString("cut", "rond")).style != "cabochon") n.put("cut", g.cut) }
                        m.edit(m.ring.withStoneRows(m.ring.stoneRows().mapIndexed { k, x -> if (k == i) n else x })); picker = null
                    }
                }
                picker?.startsWith("brace:") == true && m != null -> {
                    // bracelet : « brace:<gem|cut|motif>:<n° de la pierre ou mid>:<clé> »
                    val (kind, target, key) = picker!!.removePrefix("brace:").split(':'); val o = m.ring.braceTarget(target)
                    PickerScreen(if (kind == "motif") "breloque" else kind, catalog, o.optString(key, ""), onBack = { picker = null }) { id ->
                        val n = org.json.JSONObject(o.toString()).put(key, id)
                        if (kind == "gem" && key == "gem") { val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(n.optString("cut", "rond")).style != "cabochon") n.put("cut", g.cut) }
                        m.edit(m.ring.withBraceTarget(target, n)); picker = null
                    }
                }
                picker?.startsWith("climb:") == true && m != null -> {
                    // contour d'oreille : « climb:<gem|cut|motif>:<all|front|numéro>:<clé> »
                    val (kind, target, key) = picker!!.removePrefix("climb:").split(':'); val o = m.ring.climbTarget(target)
                    PickerScreen(if (kind == "motif") "breloque" else kind, catalog, o?.optString(key, "") ?: "", onBack = { picker = null }) { id ->
                        val n = org.json.JSONObject(o?.toString() ?: "{}").put(key, id)
                        if (kind == "gem" && key == "gem") { val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(n.optString("cut", "rond")).style !in listOf("cabochon", "pearl")) n.put("cut", g.cut) }
                        m.edit(m.ring.withClimbTarget(target, n)); picker = null
                    }
                }
                picker?.startsWith("drop:") == true && m != null -> {
                    // boucle pendante : « drop:<gem|cut|motif>:<étage>:<clé> »
                    val (kind, target, key) = picker!!.removePrefix("drop:").split(':'); val i = target.toIntOrNull() ?: 0; val o = m.ring.dropTiers().getOrNull(i)
                    PickerScreen(if (kind == "motif") "breloque" else kind, catalog, o?.optString(key, "") ?: "", onBack = { picker = null }) { id ->
                        val n = org.json.JSONObject(o?.toString() ?: "{}").put(key, id)
                        if (kind == "gem" && key == "gem") { val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(n.optString("cut", "rond")).style !in listOf("cabochon", "pearl")) n.put("cut", g.cut) }
                        m.edit(m.ring.withDropTiers(m.ring.dropTiers().mapIndexed { k, x -> if (k == i) n else x })); picker = null
                    }
                }
                picker?.startsWith("ear:") == true && m != null -> {
                    // oreille : « ear:<gem|cut>:<trou>.<chemin dans le bijou> » (pierre ou taille d'un bijou, ou d'un élément de création libre)
                    val kind = picker!!.removePrefix("ear:").substringBefore(':'); val path = picker!!.substringAfter("ear:").substringAfter(':')
                    val at = path.substringBefore('.'); val keys = path.substringAfter('.').split('.')
                    val listKind = if (kind == "motif") "breloque" else kind
                    if (at == fr.gemsofrod.cad.ui.CHAINS) {
                        // chaîne posée : « ear:<bead|gem|cut|motif>:#chaines.<n°>.<clé> » ou « …<n°>.items.<k>.<clé> » (élément sur la chaîne)
                        val i = keys.first().toInt(); val sub = keys.drop(1)
                        fun nodeC(o: org.json.JSONObject?): Any? = sub.dropLast(1).fold(o as Any?) { c, k -> when (c) { is org.json.JSONObject -> c.opt(k); is org.json.JSONArray -> k.toIntOrNull()?.let { c.opt(it) }; else -> null } }
                        val chain = m.ring.earChains().getOrNull(i)
                        val cur = (nodeC(chain) as? org.json.JSONObject)?.optString(sub.last(), "") ?: ""
                        val done: (String) -> Unit = { id ->
                            val c = org.json.JSONObject(chain?.toString() ?: "{}"); (nodeC(c) as? org.json.JSONObject)?.put(sub.last(), id)
                            m.edit(m.ring.withEarChains(m.ring.earChains().mapIndexed { k, x -> if (k == i) c else x })); picker = null }
                        if (kind == "bead") fr.gemsofrod.cad.ui.BeadPickerScreen(catalog, cur, onBack = { picker = null }, onPick = done)
                        else PickerScreen(listKind, catalog, cur, onBack = { picker = null }, onPick = done)
                    } else {
                    val jewel = m.ring.earHoles().firstOrNull { it.optString("at") == at }
                    fun node(o: org.json.JSONObject?): Any? = keys.dropLast(1).fold(o as Any?) { c, k -> when (c) { is org.json.JSONObject -> c.opt(k); is org.json.JSONArray -> k.toIntOrNull()?.let { c.opt(it) }; else -> null } }
                    val cur = (node(jewel) as? org.json.JSONObject)?.optString(keys.last(), "") ?: ""
                    val put: (String) -> Unit = { id ->
                        val j = org.json.JSONObject(jewel?.toString() ?: "{}"); (node(j) as? org.json.JSONObject)?.put(keys.last(), id)
                        m.edit(m.ring.withEarHoles(m.ring.earHoles().map { if (it.optString("at") == at) j else it })); picker = null
                    }
                    if (kind == "bead") fr.gemsofrod.cad.ui.BeadPickerScreen(catalog, cur, onBack = { picker = null }, onPick = put)
                    else PickerScreen(listKind, catalog, cur, onBack = { picker = null }, onPick = put)
                    }
                }
                (picker == "motif" || picker == "pierre") && m != null -> PickerScreen(picker!!, catalog, "", onBack = { picker = null }) { id -> addMotif(m, catalog, id); picker = null }
                picker?.startsWith("side") == true && m != null -> {
                    // pierre ou taille d'un chaton ajouté (« sideGem:k », « sideCut:k »)
                    val k = picker!!.substringAfter(':').toInt(); val gemPick = picker!!.startsWith("sideGem"); val sd = m.ring.sides.getOrNull(k)
                    PickerScreen(if (gemPick) "gem" else "cut", catalog, if (gemPick) sd?.optString("gem")?.ifBlank { null } ?: m.ring.str("gem", "diamant") else sd?.optString("cut", "rond") ?: "rond", onBack = { picker = null }) { id ->
                        val r = m.ring
                        m.edit(r.withSides(r.sides.mapIndexed { i, s ->
                            if (i != k) s else org.json.JSONObject(s.toString()).put(if (gemPick) "gem" else "cut", id).also { o ->
                                val g = catalog.gem(id)   // une pierre opaque prend sa taille habituelle (cabochon…)
                                if (gemPick && g.look != "facet" && catalog.cut(o.optString("cut", "rond")).style !in listOf("cabochon", "pearl")) o.put("cut", g.cut)
                            }
                        }))
                        picker = null
                    }
                }
                picker != null && m != null -> {
                    val pk = picker!!; val elem = pk.removePrefix("elemGem:").toIntOrNull()
                    // liste à montrer, valeur actuelle et réglage modifié pour chaque bouton de choix
                    val list = when { elem != null || pk in listOf("gem", "accentGem", "signetGem") -> "gem"; pk in listOf("cut", "signetCut") -> "cut"; pk == "shank" -> "shank"; else -> "setting" }
                    val current = when {
                        elem != null -> m.ring.elements.getOrNull(elem)?.optString("gem", "diamant") ?: "diamant"
                        pk == "signetGem" -> m.ring.at("signet.gem") as? String ?: "onyx"; pk == "signetCut" -> m.ring.at("signet.cut") as? String ?: "cabochon-ovale"
                        pk == "gem" -> m.ring.str("gem", "diamant"); pk == "accentGem" -> m.ring.str("accentGem", "diamant"); pk == "cut" -> m.ring.str("cut", "rond")
                        pk == "shank" -> m.ring.str("shankStyle", "fendu"); else -> m.ring.str("setting", "griffes")
                    }
                    PickerScreen(list, catalog, current, onBack = { picker = null }) { id ->
                        val r0 = m.ring
                        val r = when {
                            elem != null -> r0.withElement(elem, "gem", id)
                            pk == "signetGem" -> { val g = catalog.gem(id); r0.with("signet.gem", id).let { if (g.look != "facet") it.with("signet.cut", g.cut) else it } }
                            pk == "signetCut" -> r0.with("signet.cut", id)
                            else -> {
                                val key = when (pk) { "gem" -> "gem"; "accentGem" -> "accentGem"; "cut" -> "cut"; "shank" -> "shankStyle"; else -> "setting" }
                                var x = r0.with(key, id)
                                if (key == "gem") { val g = catalog.gem(id); if (g.look != "facet" && catalog.cut(x.str("cut", "rond")).style !in listOf("cabochon", "pearl")) x = x.with("cut", g.cut) }   // un cabochon reste un cabochon
                                x
                            }
                        }
                        m.edit(r); picker = null
                    }
                }
                screen == "pro" -> fr.gemsofrod.cad.ui.ProScreen(proReason, onBack = { screen = backTo })
                screen == "tarifs" -> fr.gemsofrod.cad.ui.TariffsScreen(tariffs, onSave = { tariffs = it; TariffStore.save(ctx, it); toast(ctx, tr("Tarifs enregistrés")); screen = backTo }, onBack = { screen = backTo })
                screen == "projets" -> ProjectsScreen(store, refresh,
                    onOpen = { p -> editor = EditorModel(p); screen = "atelier" },
                    onNew = { name, client, ring ->
                        // version gratuite : 3 projets ; Studio Pro : illimités
                        if (!Pro.active && store.list().size >= Pro.FREE_PROJECTS) needPro(tr("Créer plus de {0} projets", Pro.FREE_PROJECTS)) {}
                        else { val p = Project(name = name, client = client, ring = ring); store.save(p); editor = EditorModel(p); screen = if (ring.jewel == "dessin") "dessin" else "atelier" }
                    },
                    onDelete = { p -> store.delete(p); refresh++ },
                    onPro = { openSide("pro") }, onTariffs = { if (Pro.active) openSide("tarifs") else needPro(tr("Le chiffrage avec vos tarifs")) {} })
                m == null -> {}
                screen == "dessin" -> DrawScreen(m, demo = demo, onDone = { screen = "atelier" })
                screen == "atelier" -> EditorScreen(m, catalog, state, onViewport = { viewport = it }, onBack = { leaveEditor() }, onOpen = { open(it) }, onPicker = onPickerOrImage)
                screen == "rapport" -> ReportScreen(m.project, catalog, report, reportError, tariffs, onTariffs = { openSide("tarifs") }, onPro = { needPro(tr("Le chiffrage avec vos tarifs")) {} },
                    onBack = { screen = "atelier" }, onCopy = { Exports.copy(ctx, it); toast(ctx, tr("Récapitulatif copié")) })
                screen == "rendu" -> RenderScreen(m.project, catalog, render, ambiance, onAmbiance = { ambiance = it; render = null; engine.render(1080, 1350, it, "rendu") }, onBack = { screen = "atelier" },
                    videoMsg = videoMsg, onVideo = { needPro(tr("La vidéo 360°")) { videoMsg = tr("Préparation…"); engine.turntable(720, 720, 120, ambiance) } }, locked = !Pro.active) {
                    render?.let { val f = Exports.file(ctx, Exports.safeName(m.project, "png")); f.writeBytes(it); Exports.share(ctx, f, "image/png", m.project.name) }
                }
                screen == "vues" -> ViewsScreen(m.project, views, onBack = { screen = "atelier" }) { if (!Pro.active) needPro(tr("Les plans PDF")) {} else views?.let { Exports.share(ctx, Exports.sheetPdf(ctx, m.project, catalog, it, neck = state.necklace, ear = state.ear, hoop = state.hoop, rowInfo = state.rows, brace = state.bracelet), "application/pdf", m.project.name) } }
                screen == "export" -> ExportScreen(m.project, exportBusy, exportMsg, state.gemCuts, state.floating, shrink, sprue, { shrink = it }, { sprue = it }, m.ring.bool("seats", true), { m.edit(m.ring.with("seats", it)) }, onBack = { screen = "atelier" },
                    locked = !Pro.active,
                    onMesh = { format -> if (!Pro.active) needPro(tr("L’export {0} pour l’impression 3D", format.uppercase())) {} else { exportBusy = true; exportMsg = null; engine.load(m.ring, 3, org.json.JSONObject().put("tool", "choisir")); engine.exportMesh(format, shrink, sprue); store.save(m.project.copy(ready = true)); m.project = m.project.copy(ready = true) } },
                    onPdf = { if (!Pro.active) needPro(tr("Les plans PDF")) {} else { exportBusy = true; exportMsg = null; pdfWanted = true; engine.load(m.ring, 3, org.json.JSONObject().put("tool", "choisir")); engine.views() } }, onViews = { open("vues") })
            }
        }
    }
}

private fun demoStroke(pts: List<List<Double>>, w: Double) = org.json.JSONObject().put("w", w).put("pts", org.json.JSONArray(pts.map { org.json.JSONArray(it) }))
private fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
private fun fmtFr(v: Double, d: Int = 2) = String.format(fr.gemsofrod.cad.I18n.locale, "%.${d}f", v)

// ---- Scènes de démonstration (captures d'écran de la CI : adb shell am start … --es demo <nom>) ----
private fun demoScreen(d: String) = when (d) { "projets" -> "projets"; "creole-rapport", "pendante-rapport", "contour-rapport" -> "rapport"; "dessin-feuille", "dessin-formes", "dessin-points" -> "dessin"; "rapport", "rendu", "vues", "export", "pro", "tarifs" -> d; "gratuit-pro" -> "pro"; "gratuit-rapport" -> "rapport"; "gratuit-rendu" -> "rendu"; "dessin-metal-rendu" -> "rendu"; "gratuit-export" -> "export"; "gratuit-projets" -> "projets"; "collier-rapport", "collier-riviere-rapport" -> "rapport"; "collier-rendu", "collier-riviere-rendu" -> "rendu"; "oreille-rapport" -> "rapport"; "oreille-rendu" -> "rendu"; "metal-coupe-export" -> "export"; else -> "atelier" }
private fun demoProject(d: String): Project {
    val t = Ring.TEMPLATES.associate { it.first to it.third }
    val ring = when (d) {
        "rendu", "rapport", "gratuit-rendu", "gratuit-rapport", "gratuit-export", "pro", "gratuit-pro", "tarifs" -> t.getValue("saphir-cathedrale"); "trilogie", "selection" -> t.getValue("trilogie"); "corps" -> t.getValue("corps-fendu")
        // cas signalé par Sébastien : spinelle ovale en serti couronne avec « 4 griffes » demandées
        "couronne", "interactions" -> Ring.default().with("gem", "spinelle-cobalt").with("cut", "ovale").with("center", 8.25).with("setting", "couronne")
            .with("prongs", 4).with("halo", 0).with("pave", false).with("shankStyle", "effile")
        // cas signalé par Sébastien : trilogie au corps effilé courbé en S (cassure sur le flanc)
        "courbure" -> t.getValue("trilogie").with("shankBend", -2.0)
        "chevaliere", "chevaliere-plateau" -> Ring.signet()
        "chevaliere-pierre" -> Ring.signet().with("metal", "rose").with("signet.shape", "coussin").with("signet.face", "pierre").with("signet.gem", "lapis").with("signet.cut", "cabochon-ovale")
        "libre", "libre-catalogue" -> Ring.free()
        // demande de Sébastien (30/11/2026) : chevalière homme monobloc, gravure en calque puis gravée, texte, pierres au détail
        "gravure", "gravure-catalogue", "gravure-texte" -> Ring.signet().with("profile", "plat").with("signet.body", "monobloc").with("signet.shape", "coussin").with("signet.w", 12.0).with("signet.face", "lisse")
            .withElements(listOf(
                org.json.JSONObject().put("type", "gravure").put("pattern", "fleur-de-lys").put("label", tr("Fleur de lys")).put("on", "plateau").put("size", 7.5).put("engraved", true),
                org.json.JSONObject().put("type", "gravure").put("pattern", "double-filet").put("label", tr("Double filet")).put("on", "plateau").put("engraved", true),
                org.json.JSONObject().put("type", "texte").put("text", tr("Pour toujours")).put("label", tr("Texte")).put("font", "anglaise").put("on", "anneau").put("th", 0.95).put("textSize", 1.5).put("engraved", false)))
        // demande de Sébastien : calque de gravure descendu du plateau sur le corps (anneau bleu du gizmo)
        // demande de Sébastien (01/12/2026) : graver partout (flanc de la chevalière) et déformer le dessin
        "gravure-partout" -> Ring.signet().with("profile", "plat").with("signet.body", "monobloc").with("signet.face", "lisse")
            .withElements(listOf(org.json.JSONObject().put("type", "gravure").put("pattern", "nid").put("label", tr("Nid d’abeille")).put("on", "libre").put("th", 1.2).put("size", 7.0).put("bend", 0.3),
                org.json.JSONObject().put("type", "texte").put("text", tr("Mon amour")).put("label", tr("Texte")).put("font", "anglaise").put("on", "libre").put("textSize", 2.0).put("rot3", org.json.JSONArray(listOf(90.0, 0.0, 0.0))).put("off", org.json.JSONArray(listOf(0.0, -3.0, 0.0))).put("wave", 0.3).put("engraved", true)))
        "gravure-corps" -> Ring.signet().with("profile", "plat").with("signet.body", "monobloc").with("signet.face", "lisse")
            .withElements(listOf(org.json.JSONObject().put("type", "gravure").put("pattern", "martele").put("label", tr("Martelé")).put("on", "plateau").put("size", 6.0)
                .put("rot3", org.json.JSONArray(listOf(0.0, 0.0, -45.0)))))
        // fabrication (d'après Drakon) : chevalière anglaise évidée, outil Mesurer avec la carte des épaisseurs
        "epaisseurs" -> Ring.signet().with("signet.body", "anglaise").with("signet.face", "lisse").with("hollow", org.json.JSONObject().put("on", true).put("wall", 0.8))
        // lot 2 (d'après Drakon) : armoiries importées puis gravées sur le plateau
        "image-gravee" -> Ring.signet().with("profile", "plat").with("signet.body", "monobloc").with("signet.face", "lisse")
            .withElements(listOf(org.json.JSONObject().put("type", "image").put("label", tr("Image gravée")).put("on", "plateau").put("size", 8.0).put("threshold", 128).put("engraved", true).put("img", demoShield())))
        // lot 3 (d'après Drakon) : pavé couvrant le plateau, perlage du bord ; serti tulipe
        "pave-plateau" -> Ring.signet().with("metal", "gris").with("profile", "plat").with("signet.body", "monobloc").with("signet.shape", "coussin").with("signet.w", 12.0).with("signet.face", "lisse").with("signet.millegrain", true)
            .withElements(listOf(Ring.element("pierre-pave", 0.0, tr("Pavé de surface")).put("on", "plateau").put("width", 9.5).put("length", 10.5)))
        "rangs-solitaire", "rangs-selection" -> Ring.default().with("cut", "ovale").with("center", 7.0).with("metal", "platine").with("halo", 0).with("pave", false).with("shankStyle", "effile").withStoneRows(listOf(fr.gemsofrod.cad.ui.stoneRow(5, 80, 2.2, 1.1, "griffes")))
        "rangs-trois", "rangs-rapport" -> fr.gemsofrod.cad.ui.ROW_MODELS.first { it.first == "trois-rangs" }.third
        "rangs-alliance", "rangs-chevron", "rangs-spirale", "rangs-ouverte", "rangs-croisee" -> fr.gemsofrod.cad.ui.ROW_MODELS.first { it.first == d.removePrefix("rangs-") }.third
        "tulipe" -> Ring.default().with("setting", "tulipe").with("cut", "ovale").with("gem", "saphir").with("halo", 0).with("pave", false).with("shankStyle", "effile")
        // lot 4 (d'après Drakon) : pendentif à bélière, jonc ajouré, bague tressée
        // mode Dessin (01/12/2026) : un cœur et deux volutes tracés au stylet, en pendentif
        // 09/12/2026 : pendentif dessiné aux formes de base (cercle, étoile pleine, barre courbée par des points)
        "dessin-metal", "dessin-metal-rendu" -> Ring.drawing().with("drawing", org.json.JSONObject().put("profile", "rond").put("thick", 1.0).put("use", "pendentif").put("mirror", false).put("w", 1.0).put("span", 30.0)
            .put("strokes", fr.gemsofrod.cad.ui.demoMetalStrokes()))
        "dessin", "dessin-feuille", "dessin-formes", "dessin-points" -> Ring.drawing().with("drawing", org.json.JSONObject().put("profile", "rond").put("thick", 1.0).put("use", "pendentif").put("mirror", true).put("w", 1.0).put("span", 30.0)
            .put("strokes", org.json.JSONArray().put(demoStroke((0..20).map { i -> val t = i / 20.0 * Math.PI; listOf(8.8 * Math.pow(Math.sin(t), 3.0), -0.55 * (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t))) }, 1.1))
                .put(demoStroke((0..14).map { i -> val t = i / 14.0 * 4.5; listOf(4.5 + t * 1.2, 4.0 + Math.sin(t * 1.4) * 2.2) }, 0.9))))
        // phase 3 (01/12/2026) : boucles d'oreilles pendantes, créole ornée d'une breloque
        "boucle" -> Ring.earring().with("halo", 1).with("cut", "poire").with("gem", "emeraude").with("center", 6.0).with("earring", org.json.JSONObject().put("type", "pendante").put("len", 8.0))
        "creole-ornee", "creole-rapport" -> fr.gemsofrod.cad.ui.HOOP_MODELS.first { it.first == "breloque" }.third
        "pendante", "pendante-etages", "pendante-rapport" -> fr.gemsofrod.cad.ui.DROP_MODELS.first { it.first == "lustre" }.third
        "contour", "contour-pierres", "contour-rapport" -> fr.gemsofrod.cad.ui.CLIMB_MODELS.first { it.first == "compose" }.third
        "contour-jacket", "contour-manchette", "contour-traversante", "contour-feuillage" -> fr.gemsofrod.cad.ui.CLIMB_MODELS.first { it.first == d.removePrefix("contour-") }.third
        "pendante-goutte" -> fr.gemsofrod.cad.ui.DROP_MODELS.first().third
        "creole", "creole-pierres" -> Ring.hoop()
        "creole-goutte", "creole-dormeuse", "creole-devant", "creole-dedans" -> fr.gemsofrod.cad.ui.HOOP_MODELS.first { it.first == d.removePrefix("creole-") }.third
        // phase 4 (01/12/2026) : bracelets
        "tennis" -> Ring.bangle().with("bracelet", org.json.JSONObject().put("type", "tennis").put("stone", 3.0))
        "gourmette" -> Ring.bangle().with("bracelet", org.json.JSONObject().put("type", "gourmette"))
        "bracelet-riviere", "bracelet-duo", "bracelet-demi", "bracelet-identite", "bracelet-solitaire", "bracelet-motifs" -> fr.gemsofrod.cad.ui.BRACE_MODELS.first { it.first == d.removePrefix("bracelet-") }.third
        "manchette" -> Ring.bangle().with("profile", "plat").with("bracelet", org.json.JSONObject().put("type", "manchette").put("gap", 30.0).put("width", 24.0))
        "jonc-ouvert" -> Ring.bangle().with("bracelet", org.json.JSONObject().put("type", "ouvert").put("ends", "pierre").put("endGem", "rubis"))
        // phase 5 (01/12/2026) : pendentifs flexibles
        "medaille" -> Ring.pendant().with("medal", org.json.JSONObject().put("on", true).put("shape", "rond").put("rim", true))
            .withElements(listOf(org.json.JSONObject().put("type", "texte").put("text", tr("Léa")).put("label", tr("Texte")).put("font", "anglaise").put("on", "libre").put("textSize", 3.0).put("engraved", true)))
        "cadre-coeur" -> Ring.pendant().with("cut", "rond").with("gem", "rubis").with("center", 6.0).with("frame", org.json.JSONObject().put("shape", "coeur").put("double", true)).with("bail.type", "effilee")
        "grappe" -> Ring.pendant().with("halo", 0).with("cut", "ovale").with("gem", "emeraude").with("center", 7.0).withSides(listOf(Ring.side(2.4, 3.0, tr("Pierre 2")), Ring.side(3.14, 3.6, tr("Pierre 3")), Ring.side(-2.4, 3.0, tr("Pierre 4"))))
        "pendentif" -> Ring.pendant()
        "belieres" -> Ring.pendant().with("bail.type", "pavee")
        "jonc" -> Ring.bangle().withElements(listOf(org.json.JSONObject().put("type", "gravure").put("pattern", "voronoi").put("label", tr("Voronoï")).put("on", "anneau").put("th", 0.0).put("size", 7.0).put("stretch", 0.6).put("through", true).put("engraved", true)))
        "tresse" -> Ring.default().with("shankStyle", "tresse").with("pave", false)
        "chevaliere-corps" -> Ring.signet().with("profile", "plat").with("signet.body", "anglaise")
        // cas signalé par Sébastien : chaton ajouté en création libre, pierre et rail bas à régler eux-mêmes
        "chaton-ajoute", "chaton-railbas" -> Ring.free().withSides(listOf(Ring.side(0.0, 6.0, tr("Chaton 2")).put("gem", "rubis").put("cut", "ovale")))
        "pierres" -> Ring.free().withElements(listOf(Ring.element("fleur", 0.0, tr("Fleur")),
            Ring.element("pierre-grains", 0.42, tr("Pierre 1")).put("gem", "saphir"), Ring.element("pierre-grains", -0.42, tr("Pierre 2")).put("gem", "saphir"),
            Ring.element("rang-pierres", 0.85, tr("Rang")).put("gem", "emeraude").put("count", 4), Ring.element("pierre-etoile", -0.8, tr("Étoilée")).put("gem", "rubis")))
        // deux éléments ajoutés un par un ; le papillon a été déplacé et tourné aux flèches et aux anneaux
        "libre-motif" -> Ring.free().withElements(listOf(Ring.element("cerisier", 0.0, tr("Fleur de cerisier")),
            Ring.element("papillon", 0.55, tr("Papillon")).put("off", org.json.JSONArray(listOf(0.3, 0.2, 0.5))).put("rot3", org.json.JSONArray(listOf(0.0, 25.0, 10.0)))))
        "libre-composition" -> Ring.free().with("metal", "rose").with("shankStyle", "droit").with("topW", 2.0).withElements(listOf(
            Ring.element("lotus", 0.0, tr("Lotus")), Ring.element("ginkgo", 0.55, tr("Ginkgo")).put("rot", -10), Ring.element("ginkgo", -0.55, tr("Ginkgo 2")).put("rot", 190),
            Ring.element("libellule", 1.05, tr("Libellule")).put("rot", 20), Ring.element("quatre-feuilles", -1.05, tr("Trèfle"))))
        // cas signalé par Sébastien (19/12/2026) : marquise en chaton ajouté posée trop bas, la pierre tranche le corps —
        // alerte en rouge dans l'atelier et avant l'export (« Fichier pas encore propre pour la fonte »)
        "metal-coupe", "metal-coupe-export" -> Ring.free().with("shankStyle", "effile").withSides(listOf(Ring.side(0.0, 10.0, tr("Chaton 2")).put("cut", "marquise").put("off", org.json.JSONArray(listOf(0, -2, 0)))))
            .withElements(listOf(Ring.element("fleur", 0.75, tr("Fleur")), Ring.element("feuille", -0.75, tr("Feuille")).put("rot", 200)))
        // cas signalé par Sébastien : marquise rubis en chaton ajouté, une griffe manquait d'un côté
        "marquise" -> Ring.free().with("shankStyle", "droit").withSides(listOf(Ring.side(0.0, 5.0, tr("Chaton 2")).put("gem", "rubis").put("cut", "marquise").put("prongs", 4)))
        // métal choisi partie par partie, feuille retournée en miroir
        "metaux" -> Ring.free().with("shankStyle", "droit").with("topW", 2.2).withSides(listOf(Ring.side(0.0, 4.5, tr("Chaton 2")).put("gem", "saphir").put("cut", "marquise").put("prongs", 6).put("metal", "gris")))
            .withElements(listOf(Ring.element("saule", 0.42, tr("Feuille")).put("rot", 20).put("metal", "rose"), Ring.element("saule", -0.42, tr("Feuille (symétrie)")).put("rot", 160).put("mirror", true).put("metal", "rose")))
        // colliers montés (05/12/2026, demande de Sébastien d'après des colliers de créatrice)
        "collier", "collier-perles" -> Ring.necklace()
        "collier-festons" -> Ring.necklace().neckSet("rows.0.pattern", org.json.JSONArray("[{\"gem\":\"quartz-rose\",\"d\":5,\"shape\":\"ronde\"},{\"gem\":\"cornaline\",\"d\":5,\"shape\":\"ronde\"}]"))
            .neckSet("swags.count", 6).neckSet("swags.drop", 10).neckSet("dangles.count", 2).neckSet("dangles.len", 38).neckSet("dangles.gem", "quartz-rose").neckSet("dangles.d", 3).neckSet("dangles.shape", "ronde")
            .neckSet("focal.gem", "cornaline").neckSet("focal.cut", "cabochon-ovale").neckSet("focal.w", 9).neckSet("focal.frame", "clos")
        "collier-centre", "collier-rapport", "collier-rendu" -> Ring.necklace().neckSet("rows.0.pattern.1.gem", "agate-grise").neckSet("rows.0.pattern.1.shape", "facettee")
            .neckSet("rows.1", org.json.JSONObject().put("type", "chaine").put("length", 470).put("chain", "fine"))
            .neckSet("dangles.count", 5).neckSet("dangles.at", "focal").neckSet("dangles.gem", "cristal").neckSet("dangles.shape", "briolette").neckSet("dangles.len", 22)
            .neckSet("deco.type", "feuille").neckSet("deco.size", 7)
        // nombre de perles choisi (15, une au milieu), cohérent avec leur Ø et la longueur du rang
        // rivières et chatons de joaillerie (23/12/2026), modèles prêts à modifier
        "collier-m-riviere", "collier-m-saphirs", "collier-m-duo", "collier-m-goutte", "collier-m-solitaire" -> fr.gemsofrod.cad.ui.NECK_MODELS.first { it.first == d.removePrefix("collier-m-") }.third
        "collier-riviere-rendu", "collier-riviere-rapport" -> fr.gemsofrod.cad.ui.NECK_MODELS.first { it.first == "saphirs" }.third
        "collier-libre-chatons" -> Ring.necklaceFree().with("metal", "jaune").neckSet("items", org.json.JSONArray("""[{"type":"station","frame":"joaillerie","stone":"rubis","cut":"ovale","w":6,"halo":1,"row":0,"s":0},
            {"type":"station","frame":"joaillerie","stone":"diamant","cut":"rond","w":3,"row":0,"s":22,"mirror":true},{"type":"cabochon","frame":"joaillerie","gem":"morganite","cut":"coeur","w":8,"row":0,"s":45,"mirror":true,"len":0,"turn":0}]"""))
        "collier-nombre" -> Ring.necklace().neckSet("rows.0.count", 15).neckSet("swags.count", 0)
        // collier libre : chaîne vierge, éléments posés un à un ; puis l'un d'eux déplacé aux flèches
        "collier-libre", "collier-deplacer" -> Ring.necklaceFree().neckSet("items", org.json.JSONArray("""[
            {"type":"chaine","s":0,"len":48,"beads":3,"gem":"amethyste","d":5,"shape":"ronde","end":"perle","chain":"fine"},
            {"type":"perle","s":16,"mirror":true,"gem":"perle","d":7,"shape":"goutte"},
            {"type":"grappe","s":30,"mirror":true,"gem":"cornaline","d":4,"n":5},
            {"type":"gland","s":46,"mirror":true,"n":7,"tl":22},
            {"type":"breloque","s":64,"mirror":true,"motif":"libellule","size":12,"len":10},
            {"type":"cabochon","s":-90,"gem":"labradorite","cut":"cabochon-ovale","w":8,"frame":"perle","len":12}]"""))
        // pont de chaîne entre deux points du rang, courbé, avec des pièces posées dessus ; médaille, initiale, stations
        "collier-pont" -> Ring.necklaceFree().neckSet("items", org.json.JSONArray("""[
            {"type":"pont","a":{"row":0,"s":-70},"b":{"row":0,"s":70},"drop":38,"chain":"fine","beads":6,"gem":"perle","d":4,"shape":"ronde"},
            {"type":"medaille","on":1,"t":0.5,"len":6,"w":14,"style":"perle"},
            {"type":"cabochon","on":1,"t":0.25,"mirror":true,"gem":"labradorite","cut":"cabochon-poire","w":7,"frame":"clos","turn":180},
            {"type":"initiale","s":-25,"letter":"S","font":"didot","size":12},
            {"type":"station","s":34,"mirror":true,"stone":"diamant","cut":"rond","w":3.5}]"""))
        // oreille composée (13/12/2026) : trous, bijoux de part et d'autre de la peau, barre industrielle au travers du rebord
        "oreille", "oreille-bijoux", "oreille-rapport", "oreille-rendu" -> Ring.ear()
        // boucle libre (23/12/2026) : départs, composition, crochet, chaînes entre éléments
        "boucle-libre" -> Ring.freeEarring()
        "boucle-libre-nue" -> Ring.freeEarring("sans")
        "boucle-libre-elements", "boucle-libre-rendu", "boucle-libre-rapport" -> Ring.freeEarring().withJewel("lobe1", "els", org.json.JSONArray("""[{"kind":"pierre","gem":"saphir","cut":"ovale","size":4,"halo":1,"haloGem":"diamant","x":0,"y":0},
            {"kind":"cadre","shape":"poire","size":13,"x":0,"y":-15},{"kind":"pierre","gem":"saphir","cut":"poire","size":4,"x":0,"y":-15.5},{"kind":"perle","bead":"perle","size":5,"x":0,"y":-29}]"""))
        "boucle-libre-chaines" -> Ring.freeEarring().withJewel("lobe1", "els", org.json.JSONArray("""[{"kind":"pierre","gem":"rubis","cut":"ovale","size":4,"x":0,"y":0},{"kind":"bille","size":2,"x":-5,"y":-9},{"kind":"bille","size":2,"x":6,"y":-9}]""")).withEarChains(listOf(
            org.json.JSONObject("""{"a":{"hole":"lobe1","el":1},"b":{"hole":"lobe1","el":2},"chain":"fine","drop":8,"items":[{"kind":"pampille","t":0.5,"len":6,"end":"perle","endBead":"perle","endSize":4}]}"""),
            org.json.JSONObject("""{"a":{"hole":"lobe1","el":1},"chain":"fine","len":18,"end":"pierre","endGem":"rubis","endSize":3}"""), org.json.JSONObject("""{"a":{"hole":"lobe1","el":2},"chain":"fine","len":18,"end":"pierre","endGem":"rubis","endSize":3}""")))
        "oreille-industriel" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"industriel","type":"barre","wire":1.6,"ball":3.2}"""),
            org.json.JSONObject("""{"at":"lobe1","type":"puce","gem":"diamant","cut":"rond","size":3.2,"set":"griffes","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"lobe2","type":"puce","gem":"diamant","cut":"rond","size":2.6,"set":"clos","back":"papillon"}""")))
        "oreille-anneaux" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"helix-bas","type":"anneau","R":4,"wire":1,"tilt":45,"stones":7,"gem":"diamant"}"""),
            org.json.JSONObject("""{"at":"daith","type":"clicker","R":4,"wire":1.2,"middle":"marquise","gem":"diamant"}"""),
            org.json.JSONObject("""{"at":"lobe1","type":"anneau","R":4.5,"wire":1.2,"twist":true}"""),
            org.json.JSONObject("""{"at":"lobe2","type":"pendant","size":2,"drop":"poire","dropSize":3,"dropGem":"emeraude","back":"papillon"}""")))
        "oreille-libre" -> Ring.ear().withEarHoles(listOf(org.json.JSONObject("""{"at":"conque","type":"libre","back":"disque","els":[
            {"kind":"pierre","gem":"saphir","cut":"poire","size":3,"x":0,"y":0,"rot":0},{"kind":"bille","size":1.4,"x":-2.5,"y":-3,"rot":0},
            {"kind":"pierre","gem":"diamant","cut":"rond","size":1.8,"x":-4,"y":-6,"rot":0},{"kind":"bille","size":1.2,"x":2,"y":-4,"rot":0}]}""")))
        "oreille-dessous" -> Ring.ear().withEar("see", true)
        // palette « Ajouter sur l'oreille » (20/12/2026) : éléments apparus au centre de l'oreille, le dernier pris par les flèches
        "oreille-ajouter" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"lobe1","type":"puce","gem":"diamant","cut":"rond","size":3,"set":"griffes","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"p1","p":"centre","type":"libre","back":"disque","rot":0,"els":[
            {"kind":"pierre","gem":"saphir","cut":"poire","size":3.4},{"kind":"perle","bead":"perle","size":3,"c":1},{"kind":"bille","size":1.6,"c":2}]}""")))
        // oreille libre (19/12/2026) : trous percés où l'on veut, bijou composé élément par élément, chaînes tendues comme le collier libre
        "oreille-attache" -> Ring.ear().withEarHoles(listOf(   // poire tournée pointe en haut, chaîne vers l'hélix : l'attache seule choisie
            org.json.JSONObject("""{"at":"lobe1","type":"libre","back":"papillon","off":[0,0],"rot":0,"els":[{"kind":"pierre","gem":"saphir","cut":"poire","size":6,"rot":180,"set":"griffes"}]}"""),
            org.json.JSONObject("""{"at":"helix","type":"puce","gem":"diamant","cut":"rond","size":3,"set":"griffes","back":"disque","off":[0,0],"rot":0}"""))).withEarChains(listOf(
            org.json.JSONObject("""{"a":{"hole":"lobe1","el":0},"b":{"hole":"helix"},"chain":"fine","drop":8,"beads":5,"beadGem":"emeraude"}""")))
        "oreille-percer", "oreille-creation", "oreille-chaines-libres", "oreille-deplacer" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"p1","p":[3,14],"type":"puce","gem":"saphir","cut":"rond","size":2.4,"set":"clos","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"p2","p":[-2,-6],"type":"libre","back":"disque","rot":0,"els":[
            {"kind":"pierre","gem":"emeraude","cut":"poire","size":3.2,"x":0,"y":0,"rot":0},{"kind":"perle","bead":"perle","size":2.4,"x":3.2,"y":1.5,"rot":0},
            {"kind":"motif","motif":"feuille","size":4,"x":-3.4,"y":1.2,"rot":30},{"kind":"barrette","len":6,"size":1.1,"n":3,"gem":"diamant","x":0,"y":-3.8,"rot":90},
            {"kind":"bille","size":1.4,"x":2.6,"y":-2.4,"rot":0},{"kind":"pampille","size":1.6,"len":8,"x":-2.4,"y":-2.8,"rot":0}]}"""),
            org.json.JSONObject("""{"at":"lobe1","type":"puce","gem":"diamant","cut":"rond","size":3,"set":"griffes","back":"papillon"}""")))
            .withEarChains(if (d == "oreille-percer") emptyList() else listOf(
                org.json.JSONObject("""{"a":{"hole":"lobe1"},"b":{"hole":"p1"},"chain":"fine","drop":5,"items":[{"kind":"perle","t":0.3,"gem":"perle","size":2.4},{"kind":"station","t":0.55,"gem":"saphir","size":2},{"kind":"pampille","t":0.75,"len":6,"end":"goutte","endGem":"rubis"}]}"""),
                org.json.JSONObject("""{"a":{"chain":0,"t":0.45},"chain":"fine","len":12,"end":"etoile","items":[{"kind":"breloque","t":1,"motif":"lune","size":3}]}""")))
        // chaînes libres de l'oreille (20/12/2026, d'après les photos de Sébastien) : chaîne qui passe sous le lobe jusqu'au
        // fermoir (2 brins), créoles reliées par une chaîne, pièces du collier libre posées sur les chaînes
        "oreille-chaine-arriere" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"lobe1","type":"puce","gem":"diamant","cut":"rond","size":3.2,"set":"griffes","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"lobe2","type":"puce","gem":"diamant","cut":"rond","size":2.4,"set":"griffes","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"helix","type":"puce","gem":"diamant","cut":"rond","size":2,"set":"clos","back":"disque"}""")))
            .withEarChains(listOf(
                org.json.JSONObject("""{"a":{"hole":"lobe1"},"b":{"hole":"lobe1","back":true},"chain":"fine","drop":4,"strands":2,"gap":4,"items":[{"kind":"perle-clou","t":0.3,"bead":"perle","shape":"ronde","size":2.2}]}"""),
                org.json.JSONObject("""{"a":{"hole":"lobe2"},"b":{"hole":"lobe1"},"chain":"fine","drop":5,"items":[{"kind":"breloque","t":0.5,"motif":"soleil","size":4}]}""")))
        "oreille-pieces" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"lobe1","type":"anneau","R":3.6,"wire":1,"stones":0}"""),
            org.json.JSONObject("""{"at":"lobe2","type":"anneau","R":3.4,"wire":1,"stones":0}"""),
            org.json.JSONObject("""{"at":"helix","type":"puce","gem":"saphir","cut":"rond","size":2.2,"set":"clos","back":"disque"}""")))
            .withEarChains(listOf(
                org.json.JSONObject("""{"a":{"hole":"lobe1"},"b":{"hole":"lobe2"},"chain":"fine","drop":9,"items":[
                    {"kind":"perle-clou","t":0.22,"bead":"perle","shape":"goutte","size":2.6},{"kind":"medaille","t":0.5,"size":5,"style":"perle"},
                    {"kind":"initiale","t":0.78,"letter":"S","font":"didot","size":4.5}]}"""),
                org.json.JSONObject("""{"a":{"hole":"helix"},"chain":"fine","len":24,"items":[
                    {"kind":"barrette","t":0.45,"size":7,"turn":90},{"kind":"cabochon","t":0.97,"gem":"labradorite","cut":"cabochon-poire","size":4,"turn":180}]}""")))
        // chaînes, pendant multi-chaînes et manchette (14/12/2026) : bijoux reliés par des chaînes posées une à une
        "oreille-chaines", "oreille-cascade", "oreille-manchette" -> Ring.ear().withEarHoles(listOf(
            org.json.JSONObject("""{"at":"lobe1","type":"cascade","size":3,"gem":"diamant","cut":"rond","style":"barre","n":5,"len":12,"step":6,"pattern":"v","spread":4,"chain":"fine","end":"goutte","endGem":"saphir","endSize":3,"beads":1}"""),
            org.json.JSONObject("""{"at":"lobe2","type":"puce","gem":"diamant","cut":"rond","size":2.6,"set":"griffes","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"helix","type":"puce","gem":"saphir","cut":"rond","size":2.2,"set":"clos","back":"papillon"}"""),
            org.json.JSONObject("""{"at":"manchette-milieu","type":"manchette","bands":2,"wire":1.1,"style":"pave","gem":"diamant","size":1.3,"off":[0,0],"rot":0}""")))
            .withEarChains(listOf(
                org.json.JSONObject("""{"a":{"hole":"lobe2"},"b":{"hole":"helix"},"chain":"fine","drop":6,"strands":2,"gap":3,"beads":2,"beadGem":"perle"}"""),
                org.json.JSONObject("""{"a":{"hole":"manchette-milieu"},"b":{"hole":"lobe2"},"chain":"forcat","drop":4}"""),
                org.json.JSONObject("""{"a":{"hole":"helix"},"chain":"fine","len":18,"end":"etoile"}""")))
        else -> Ring.default()
    }
    val name = when { d.startsWith("boucle-libre") -> tr("Boucle libre"); d.startsWith("oreille") -> tr("Oreille constellation"); d.startsWith("collier-libre") || d == "collier-deplacer" || d == "collier-pont" -> tr("Collier Bohème"); d.startsWith("collier-m-") || d.startsWith("collier-riviere") -> tr("Rivière de pierres serties"); d.startsWith("collier") -> tr("Collier Chapelet"); d.startsWith("chevaliere") || d.startsWith("gravure") || d == "epaisseurs" || d == "image-gravee" || d == "pave-plateau" -> tr("Chevalière Monogramme"); d.startsWith("libre") -> tr("Jardin d’or"); d == "marquise" || d == "metaux" -> tr("Création libre"); else -> tr("Halo Céleste") }
    return Project(name = name, client = if (d.startsWith("chevaliere") || d.startsWith("gravure")) tr("M. R.") else tr("Mme L."), ring = ring, stage = when (d) {
        "boucle-libre", "boucle-libre-nue", "contour", "contour-jacket", "contour-manchette", "contour-traversante", "contour-feuillage", "rangs-spirale", "rangs-ouverte", "pendante", "creole", "chaton", "couronne", "interactions", "selection", "chevaliere-plateau", "tulipe" -> 1; "corps", "courbure", "libre", "libre-catalogue", "libre-motif", "chaton-ajoute", "chaton-railbas", "marquise", "metaux", "chevaliere-corps", "epaisseurs", "contour-pierres", "pendante-etages", "pendante-goutte", "pendentif", "belieres", "tresse", "dessin", "dessin-metal", "dessin-metal-rendu", "boucle", "cadre-coeur", "collier-festons", "collier-libre", "collier-libre-chatons", "collier-deplacer", "collier-pont", "oreille-bijoux", "oreille-industriel", "oreille-anneaux", "oreille-libre", "boucle-libre-elements", "boucle-libre-chaines", "oreille-attache", "oreille-chaines", "oreille-cascade", "oreille-manchette", "oreille-creation", "oreille-chaines-libres", "oreille-deplacer", "oreille-chaine-arriere", "oreille-pieces", "oreille-ajouter", "metal-coupe" -> 2; "collier", "collier-perles", "collier-nombre", "collier-m-riviere", "collier-m-saphirs", "collier-m-duo", "oreille", "oreille-percer" -> 1; else -> 3 })
}
private fun demoSetup(m: EditorModel, d: String) {
    when (d) {
        "deplacer" -> { m.tool = "deplacer"; m.edit(m.ring.with("head.off", listOf(1.0, 1.2, 0.0))); m.pick("prong:main:1", tr("Chaton central · griffe 1")); m.widen() }
        "echelle" -> { m.tool = "echelle"; m.edit(m.ring.with("halo", 0).with("pave", false).with("shankStyle", "effile").with("head.top", 1.15).with("head.bottom", 0.7).with("head.prong.2.len", 1.35).with("head.prong.2.r", 0.5)); m.pick("prong:main:2", tr("Chaton central · griffe 2")) }
        "mesurer" -> m.tool = "mesurer"
        // une seule griffe sélectionnée (et plus tout le chaton), avec ses réglages à elle
        "rangs-selection" -> m.pick("rowstone:1:2", tr("Pierre du rang"))
        "selection" -> m.pick("prong:main:2", tr("Chaton central · griffe 2"))
        "courbure" -> { m.tool = "courber"; m.pick("shank:1", tr("Corps")) }
        "libre-motif" -> { m.pick("elem:2", tr("Papillon")); m.tool = "deplacer" }
        "chaton-ajoute" -> m.pick("stone:side1", tr("Chaton 2 · pierre"))
        "chaton-railbas" -> { m.tool = "echelle"; m.pick("low:side1", tr("Chaton 2 · rail bas")) }
        "marquise" -> m.pick("stone:side1", tr("Chaton 2 · pierre"))
        "epaisseurs" -> { m.tool = "mesurer"; m.thickness = true }
        "image-gravee" -> m.pick("elem:1", tr("Image gravée"))
        "pave-plateau" -> m.pick("elem:1", tr("Pavé de surface"))
        "collier-festons" -> m.pick("swag:chaine", tr("Festons · chaîne"))   // toucher un feston : surligné, étape 2 ouverte
        "collier-libre-chatons" -> m.selectNeckItem(0)
        "collier-libre" -> m.selectNeckItem(0)                         // chaîne droite choisie : ses réglages (perles au plus selon la longueur)
        "collier-deplacer" -> { m.tool = "deplacer"; m.selectNeckItem(4) }   // breloque : flèches X (le long du rang) et Y (d'aplomb)
        "oreille-bijoux" -> m.selectEarHole("helix")      // grimpeur de l'hélix choisi : ses pierres suivent le bourrelet
        "oreille-industriel" -> m.selectEarHole("industriel")   // barre industrielle : traverse deux fois le cartilage du rebord
        "oreille-anneaux" -> m.selectEarHole("helix-bas")
        "oreille-libre" -> m.selectEarHole("conque")
        "oreille-chaines" -> m.selectEarChain(0)          // onglet Chaînes : la chaîne lobe → hélix dépliée (2 brins, perles)
        "oreille-cascade" -> m.selectEarHole("lobe1")     // pendant multi-chaînes : longueurs en V, gouttes serties au bout
        "oreille-manchette" -> m.selectEarHole("manchette-milieu")   // manchette : enserre le rebord sans trou
        "oreille-ajouter" -> { m.selectEarHole("p1"); m.tool = "deplacer"; m.selectTags = listOf("trou:p1:e2"); m.moveTarget = "earE:p1:2" }   // palette + flèches sur la bille
        "oreille-percer" -> { m.selectEarHole(""); m.earPierce = true }   // mode « Percer ici » : toucher l'oreille perce un trou
        "oreille-creation" -> m.selectEarHole("p2")       // bijou composé : pierre, perle, motif, barrette, bille, pampille
        "boucle-libre-elements" -> { m.tool = "deplacer"; m.selectEarEl("lobe1", 2) }   // pierre au milieu du cadre, prise par les flèches
        "boucle-libre-chaines" -> m.selectEarChain(0)
        "oreille-attache" -> m.selectEarHook("lobe1", 0)   // anneau et tige seuls en bleu, leurs réglages en haut
        "oreille-chaines-libres" -> m.selectEarChain(0)   // chaîne lobe → trou percé, éléments posés le long
        "oreille-chaine-arriere" -> m.selectEarChain(0)   // « Va jusqu'à : derrière, au fermoir », creux sous le lobe
        "oreille-pieces" -> m.selectEarChain(0)           // créoles reliées : perle sur clou, médaille perlée, initiale
        "oreille-deplacer" -> { m.selectEarHole("p2"); m.tool = "deplacer"; m.selectTags = listOf("trou:p2:e0"); m.moveTarget = "earE:p2:0" }   // flèches X/Y + anneau sur la pierre
        "collier-pont" -> m.selectNeckItem(0)   // le pont sélectionné : sa courbure et ce qui y est accroché
        "gravure-corps" -> { m.pick("elem:1", tr("Martelé")); m.tool = "deplacer" }
        "gravure-partout" -> { m.pick("elem:1", tr("Nid d’abeille")); m.tool = "deplacer" }
        "gravure-texte" -> m.pick("elem:3", tr("Texte"))          // calque bleu sélectionné : bouton « Graver », champ texte et polices
        "metaux" -> { m.pick("elem:2", tr("Feuille (symétrie)")); m.tool = "deplacer" }   // cas de Sébastien : miroir et métal visibles avec l’outil Déplacer
    }
}
/** Armoiries de démonstration : écu sombre percé d'un besant clair (niveaux de gris, comme une image importée). */
private fun demoShield(): org.json.JSONObject {
    val w = 120; val h = 140; val g = ByteArray(w * h) { 255.toByte() }
    for (y in 0 until h) for (x in 0 until w) {
        val u = (x - 60) / 55.0; val v = (y - 60) / 60.0
        val inShield = kotlin.math.abs(u) < 1 && (if (v < 0.3) v > -1 else u * u + (v - 0.3) * (v - 0.3) * 1.5 < 1)
        if (inShield && kotlin.math.hypot(x - 60.0, y - 60.0) > 25) g[y * w + x] = 30
    }
    return org.json.JSONObject().put("w", w).put("h", h).put("data", android.util.Base64.encodeToString(g, android.util.Base64.NO_WRAP))
}
