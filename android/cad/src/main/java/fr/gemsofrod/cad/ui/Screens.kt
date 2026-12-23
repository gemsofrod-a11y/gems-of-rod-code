package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import fr.gemsofrod.cad.trName
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.cad.Catalog
import fr.gemsofrod.cad.MetalWeight
import fr.gemsofrod.cad.OrthoView
import fr.gemsofrod.cad.Pricing
import fr.gemsofrod.cad.Pro
import fr.gemsofrod.cad.Tariffs
import fr.gemsofrod.cad.Project
import fr.gemsofrod.cad.ProjectStore
import fr.gemsofrod.cad.Report
import fr.gemsofrod.cad.Ring
import fr.gemsofrod.cad.Thumbs
import fr.gemsofrod.cad.carats
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopBar(title: String, sub: String, onBack: () -> Unit, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour"), tint = Color(0xFFCFCAC0)) }
        Column(Modifier.weight(1f)) { Text(title, color = C.text, fontWeight = FontWeight.SemiBold, fontSize = 17.sp); if (sub.isNotEmpty()) Text(sub, color = C.text2, fontSize = 12.sp) }
        action?.invoke()
    }
}

@Composable
fun GoldButton(label: String, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp)).background(if (enabled) C.gold else C.line).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = Color(0xFF1A1408), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

private val cellBg = Brush.radialGradient(listOf(Color(0xFF262A31), Color(0xFF14171B)))

// ---------------- Projets ----------------

@Composable
fun ProjectsScreen(store: ProjectStore, refresh: Int, onOpen: (Project) -> Unit, onNew: (String, String, Ring) -> Unit, onDelete: (Project) -> Unit,
                   onPro: () -> Unit = {}, onTariffs: () -> Unit = {}) {
    val ctx = LocalContext.current
    val projects = remember(refresh) { store.list() }
    var asking by remember { mutableStateOf<Pair<String, Ring>?>(null) }
    var deleting by remember { mutableStateOf<Project?>(null) }
    var choosingLang by remember { mutableStateOf(false) }
    if (choosingLang) AlertDialog(onDismissRequest = { choosingLang = false }, containerColor = C.panel,
        title = { Text(tr("Langue de l’application"), color = C.text) },
        text = { Column { fr.gemsofrod.cad.I18n.LANGS.forEach { l ->
            Text((if (l == fr.gemsofrod.cad.I18n.lang) "✓  " else "     ") + fr.gemsofrod.cad.I18n.NAMES[l], color = if (l == fr.gemsofrod.cad.I18n.lang) C.gold2 else C.text, fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth().clickable { choosingLang = false; if (l != fr.gemsofrod.cad.I18n.lang) (ctx as? android.app.Activity)?.let { fr.gemsofrod.cad.I18n.choose(it, l) } }.padding(vertical = 10.dp))
        } } },
        confirmButton = { TextButton({ choosingLang = false }) { Text(tr("Fermer"), color = C.gold2) } })
    Box(Modifier.fillMaxSize().background(C.bg)) {
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, bottom = 100.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item(span = { GridItemSpan(3) }) {
                Column(Modifier.padding(top = 18.dp)) {
                    Text(tr("GEMS OF ROD"), color = C.gold, fontSize = 10.5.sp, letterSpacing = 3.sp)
                    Text(if (fr.gemsofrod.cad.BuildConfig.FLAVOR == "play") tr("Studio") else tr("Studio CAO"), style = TitleStyle.copy(fontSize = 30.sp))
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (fr.gemsofrod.cad.Store.PAID || !Pro.active) Chip(if (Pro.active) tr("Studio Pro ✓") else tr("Passer à Studio Pro"), Pro.active, onPro)
                        Chip(tr("Mes tarifs"), false, onTariffs)
                        Chip("🌐 " + (fr.gemsofrod.cad.I18n.NAMES[fr.gemsofrod.cad.I18n.lang] ?: ""), false) { choosingLang = true }
                    }
                    if (!Pro.active) Text(tr("Version gratuite : {0} projet{1} sur {2}", projects.size, if (projects.size > 1) "s" else "", Pro.FREE_PROJECTS), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 4.dp))
                    Text(tr("Nouveau projet"), color = C.text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp))
                }
            }
            item(span = { GridItemSpan(3) }) { Text(tr("Créer de A à Z"), color = C.text2, fontSize = 12.sp) }
            items(Ring.CREATIONS, span = { GridItemSpan(1) }) { (id, label, ring) ->
                val locked = !Pro.active && id !in fr.gemsofrod.cad.Free.creations
                Box {
                    Column(Modifier.clip(RoundedCornerShape(14.dp)).background(cellBg).border(1.dp, C.gold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .clickable { if (locked) Pro.onLocked("« $label »") else asking = label to ring }.padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Thumbs.get(ctx, "templates", id)?.let { Image(it.asImageBitmap(), label, Modifier.fillMaxWidth().aspectRatio(120f / 104f)) }
                        Text(label, color = C.gold2, fontSize = 12.sp)
                    }
                    if (locked) ProTag(Modifier.align(Alignment.TopEnd))
                }
            }
            item(span = { GridItemSpan(3) }) { Text(tr("Modèles"), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
            items(Ring.TEMPLATES) { (id, label, ring) ->
                val locked = !Pro.active && id !in fr.gemsofrod.cad.Free.templates
                Box {
                    Column(Modifier.clip(RoundedCornerShape(14.dp)).background(cellBg).border(1.dp, C.line, RoundedCornerShape(14.dp))
                        .clickable { if (locked) Pro.onLocked(tr("Le modèle « {0} »", label)) else asking = label to ring }.padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Thumbs.get(ctx, "templates", id)?.let { Image(it.asImageBitmap(), label, Modifier.fillMaxWidth().aspectRatio(120f / 104f)) }
                        Text(label, color = Color(0xFFCFCAC0), fontSize = 12.sp)
                    }
                    if (locked) ProTag(Modifier.align(Alignment.TopEnd))
                }
            }
            item(span = { GridItemSpan(3) }) { Text(if (projects.isEmpty()) tr("Aucun projet pour l’instant : touchez un modèle pour commencer.") else tr("Récents"), color = if (projects.isEmpty()) C.text2 else C.text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp)) }
            items(projects, span = { GridItemSpan(3) }) { p ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(14.dp)).clickable { onOpen(p) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    val f = store.thumb(p)
                    val bmp = remember(p.updatedAt) { if (f.exists()) BitmapFactory.decodeFile(f.path) else null }
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(C.panel2)) { bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) } }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(p.name + if (p.client.isNotBlank()) " — ${p.client}" else "", color = C.text, fontWeight = FontWeight.SemiBold)
                        Text(SimpleDateFormat(tr("d MMM yyyy, HH:mm"), fr.gemsofrod.cad.I18n.locale).format(Date(p.updatedAt)), color = C.text2, fontSize = 12.sp)
                        Text(if (p.ready) tr("Prêt à imprimer") else tr("Étape {0} · {1}", p.stage, p.ring.stageNames[p.stage - 1]), color = if (p.ready) C.ok else C.text2, fontSize = 11.sp,
                            modifier = Modifier.padding(top = 3.dp).border(1.dp, if (p.ready) Color(0xFF2E5B45) else C.line, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                    Box(Modifier.size(40.dp).clip(CircleShape).clickable { deleting = p }, contentAlignment = Alignment.Center) { Icon(Icons.Filled.Delete, tr("Supprimer"), tint = C.text2) }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(20.dp).size(58.dp).clip(RoundedCornerShape(18.dp)).background(C.gold).clickable { asking = tr("Nouvelle bague") to Ring.default() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Add, tr("Nouveau projet"), tint = Color(0xFF1A1408), modifier = Modifier.size(28.dp))
        }
    }
    asking?.let { (label, ring) ->
        var name by remember { mutableStateOf(label) }; var client by remember { mutableStateOf("") }; var start by remember { mutableStateOf("papillon") }
        AlertDialog(onDismissRequest = { asking = null }, containerColor = C.panel,
            title = { Text(tr("Nouveau projet"), color = C.text) },
            text = { Column { OutlinedTextField(name, { name = it }, label = { Text(tr("Nom du projet")) }, singleLine = true); Gap(); OutlinedTextField(client, { client = it }, label = { Text(tr("Cliente ou client")) }, singleLine = true)
                // boucle libre : les deux départs demandés par Sébastien (attache déjà posée, ou oreille nue)
                if (ring.isFreeEar) { Label(tr("Pour commencer")); Chips(listOf("papillon" to tr("Attache déjà posée"), "sans" to tr("Oreille nue")), start) { start = it } } } },
            confirmButton = { TextButton({ asking = null; onNew(name.ifBlank { label }, client, if (ring.isFreeEar) Ring.freeEarring(start) else ring) }) { Text(tr("Créer"), color = C.gold2) } },
            dismissButton = { TextButton({ asking = null }) { Text(tr("Annuler"), color = C.text2) } })
    }
    deleting?.let { p ->
        AlertDialog(onDismissRequest = { deleting = null }, containerColor = C.panel,
            title = { Text(tr("Supprimer « {0} » ?", p.name), color = C.text) }, text = { Text(tr("Le projet et sa vignette seront effacés du téléphone."), color = C.text2) },
            confirmButton = { TextButton({ deleting = null; onDelete(p) }) { Text(tr("Supprimer"), color = C.err) } },
            dismissButton = { TextButton({ deleting = null }) { Text(tr("Garder"), color = C.text2) } })
    }
}

/** Pastille « PRO » posée sur une case verrouillée dans la version gratuite. */
@Composable
fun ProTag(modifier: Modifier = Modifier) =
    Row(modifier.padding(5.dp).clip(RoundedCornerShape(50)).background(Color(0xE6101216)).border(1.dp, C.gold, RoundedCornerShape(50)).padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Lock, null, tint = C.gold, modifier = Modifier.size(11.dp)); Text(tr(" PRO"), color = C.gold, fontSize = 9.sp, letterSpacing = 1.sp)
    }

// ---------------- Catalogues (choix de la pierre, de la taille, du corps, du serti) ----------------

@Composable
fun PickerScreen(kind: String, catalog: Catalog, current: String, onBack: () -> Unit, onPick: (String) -> Unit) {
    val ctx = LocalContext.current
    data class Entry(val id: String, val label: String, val sub: String, val group: String)
    val (title, folder, entries) = when (kind) {
        "gem", "accentGem" -> Triple(tr("Pierre"), "gems", catalog.gems.map { g -> Entry(g.id, g.name, (if (g.disp > 0) tr("IR {0} · ", fmt(g.ri, 3)) else "") + tr("d {0} · Mohs {1}", fmt(g.sg), fmt(g.mohs, if (g.mohs % 1.0 == 0.0) 0 else 2)), g.group) })
        "cut" -> Triple(tr("Taille de la pierre"), "cuts", catalog.cuts.map { Entry(it.id, it.label, "", it.family) })
        "shank" -> Triple(tr("Corps de bague"), "shanks", catalog.shanks.map { Entry(it.id, it.label, "", tr("Style")) })
        "motif" -> Triple(tr("Ajouter un élément"), "motifs", catalog.motifs.map { Entry(it.id, it.label, "", it.family) })
        "gravure" -> Triple(tr("Motif à graver"), "gravures", catalog.engravings.map { Entry(it.id, it.label, "", it.family) })
        "gravureType" -> Triple(tr("Changer de motif"), "gravures", catalog.engravings.map { Entry(it.id, it.label, "", it.family) })
        // collier : breloques suspendues (motifs de bijouterie qui pendent seuls)
        "breloque" -> Triple(tr("Breloque"), "motifs", catalog.motifs.filter { it.family in listOf(tr("Feuillages"), tr("Fleurs"), tr("Animaux"), tr("Ornements")) && it.id !in catalog.neck.charmExclude }.map { Entry(it.id, it.label, "", it.family) })
        "pierre" -> Triple(tr("Ajouter une pierre"), "motifs", catalog.motifs.filter { it.family == tr("Pierres") }.map { Entry(it.id, it.label, "", tr("Pierres d’ornement")) })
        else -> Triple(tr("Serti de la pierre centrale"), "settings", catalog.settings.map { Entry(it.id, it.label, "", tr("Serti")) })
    }
    val list = kind == "gem" || kind == "accentGem"
    // version gratuite : une sélection ouverte, le reste montré avec un cadenas (Studio Pro)
    val rank = entries.groupBy { it.group }.values.flatMap { l -> l.mapIndexed { i, e -> e.id to i } }.toMap()
    fun locked(e: Entry) = !Pro.active && e.id != current && when (kind) {
        "motif", "breloque", "pierre", "gravure", "gravureType" -> (rank[e.id] ?: 0) >= fr.gemsofrod.cad.Free.PER_FAMILY
        else -> !fr.gemsofrod.cad.Free.allows(kind, e.id)
    }
    val open = entries.count { !locked(it) }
    val pick = { e: Entry -> if (locked(e)) Pro.onLocked(tr("Le catalogue complet « {0} » ({1} choix)", title, entries.size)) else onPick(e.id) }
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(title, if (open < entries.size) tr("{0} ouverts sur {1} · tout avec Studio Pro", open, entries.size) else tr("{0} choix", entries.size), onBack)
        LazyVerticalGrid(GridCells.Fixed(if (list) 1 else 3), contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(if (list) 4.dp else 8.dp)) {
            entries.groupBy { it.group }.forEach { (group, inGroup) ->
                item(span = { GridItemSpan(maxLineSpan) }) { Label("$group · ${inGroup.size}") }
                items(inGroup) { e ->
                    val on = e.id == current; val bmp = Thumbs.get(ctx, folder, e.id); val lock = locked(e)
                    val dim = if (lock) Modifier.alpha(0.55f) else Modifier
                    if (list) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(C.panel).border(1.dp, if (on) C.gold else Color(0xFF1F232A), RoundedCornerShape(10.dp)).clickable { pick(e) }.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        bmp?.let { Image(it.asImageBitmap(), null, dim.size(54.dp, 46.dp).clip(RoundedCornerShape(8.dp))) }
                        Column(dim.weight(1f).padding(start = 10.dp)) { Text(e.label, color = C.text, fontSize = 14.sp); Text(e.sub, color = C.text2, fontSize = 11.5.sp) }
                        if (on) Icon(Icons.Filled.Check, null, tint = C.gold2)
                        if (lock) Icon(Icons.Filled.Lock, tr("Studio Pro"), tint = C.gold, modifier = Modifier.size(18.dp))
                    } else Box {
                        Column(Modifier.clip(RoundedCornerShape(12.dp)).background(cellBg).border(if (on) 2.dp else 1.dp, if (on) C.gold else C.line, RoundedCornerShape(12.dp)).clickable { pick(e) }.padding(bottom = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            bmp?.let { Image(it.asImageBitmap(), e.label, dim.fillMaxWidth().aspectRatio(it.width.toFloat() / it.height)) }
                            Text(e.label, color = Color(0xFFCFCAC0), fontSize = 11.sp, lineHeight = 13.sp, modifier = dim.padding(horizontal = 4.dp))
                        }
                        if (lock) ProTag(Modifier.align(Alignment.TopEnd))
                    }
                }
            }
        }
    }
}

// ---------------- Rapport technique ----------------

/** Rapport d'une oreille composée : un bijou par trou (tige, fermoir, épaisseur d'oreille mesurée), contrôles de part et d'autre de la peau. */
@Composable
private fun EarReport(project: Project, catalog: Catalog, report: Report, e: EarInfo, t: Tariffs, onTariffs: () -> Unit, onPro: () -> Unit, onCopy: (String) -> Unit) {
    val r = project.ring; val metal = r.str("metal", "jaune")
    val lines = report.metals.ifEmpty { listOf(MetalWeight(metal, report.metal, report.grams)) }
    val metalCost = lines.sumOf { it.grams * (Pricing.pricePerGram(it.key, t) ?: 0.0) }
    val ct = report.stones.sumOf { carats(it) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (r.isFreeEar) Kpi(tr("Éléments"), "${r.freeEls().size}", if (r.earPair) tr("par boucle") else tr("une seule boucle"), Modifier.weight(1f)) else Kpi(tr("Bijoux"), "${e.lines.size}", tr("un par trou"), Modifier.weight(1f))
            Kpi(tr("Métal"), tr("{0} g", fmt(report.grams)), if (lines.size > 1) tr("{0} métaux", lines.size) else report.metal, Modifier.weight(1f))
            Kpi(tr("Pierres"), "${report.stones.size}", tr("{0} ct (diamant)", fmt(ct)), Modifier.weight(1f))
        }
        Card(if (r.isFreeEar) tr("Votre boucle") else tr("Les bijoux de l’oreille")) {
            e.lines.forEach { (a, b, q) -> TableRow(a, b, if (q.isBlank()) "" else tr("× {0}", q), "") }
            if (r.isFreeEar) Text(if (r.earPair) tr("Poids, pierres et prix comptés pour la paire ; la 2e boucle est le miroir de la 1re. Poussettes et chaînes s’achètent toutes faites.") else tr("Poids, pierres et prix comptés pour une seule boucle. Poussettes et chaînes s’achètent toutes faites."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
            else Text(tr("Chaque bijou est vendu à l’unité. L’oreille sert seulement à présenter : elle n’est ni pesée ni exportée."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Card(tr("Dessus et dessous de la peau")) {
            Check(report.floating.isEmpty(), tr("Pose sur l’oreille"), if (report.floating.isEmpty()) tr("Décor posé sur la peau, tige au travers, fermoir derrière, anneaux qui ne touchent la peau qu’au trou") else report.floating.joinToString { trName(it) })
            e.holes.filter { it.post != null }.forEach { h -> Check(h.post!! > h.skin + 0.4, catalog.ear.hole(h.at)?.label ?: h.at, tr("Tige Ø {0} × {1} mm pour {2} mm d’oreille", fmt(h.gauge, 1), fmt(h.post, 1), fmt(h.skin, 1))) }
        }
        if (!Pro.active) LockedPricing(onPro) else Card(tr("Chiffrage indicatif")) {
            Line(tr("Métal · {0} g", fmt(report.grams)), "${fmt(metalCost, 0)} €")
            val set = if (report.stones.isEmpty()) 0.0 else t.accentSetting?.let { it * report.stones.size }
            val stones = if (report.stones.isEmpty()) 0.0 else t.accentPerCt?.let { it * ct }
            Line(tr("Pierres ({0}) · {1} ct", report.stones.size, fmt(ct)), stones?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
            Line(tr("Serti des pierres"), set?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
            Line(tr("Impression, fonte, polissage"), t.labour?.let { "${fmt(it, 0)} €" } ?: tr("à saisir"))
            Line(tr("Sous-total connu"), "${fmt(metalCost + (stones ?: 0.0) + (set ?: 0.0) + (t.labour ?: 0.0), 0)} €", strong = true)
            TariffNote(t, tr("Poids du métal fusionné bijou par bijou (tiges et fermoirs compris)."), onTariffs)
            Gap(10)
            GoldButton(tr("Copier le récapitulatif")) {
                onCopy(buildString {
                    appendLine("${project.name}${if (project.client.isNotBlank()) " — " + project.client else ""}")
                    appendLine(catalog.summary(r))
                    e.lines.forEach { (a, b, _) -> appendLine("• $a : $b") }
                    append(tr("Métal {0} g ({1}) · {2} pierres", fmt(report.grams), report.metal, report.stones.size))
                })
            }
        }
        Gap(24)
    }
}

/** Rapport d'un collier : nomenclature de montage (perles, chaînes, apprêts), poids estimé, accroches contrôlées. */
@Composable
private fun NecklaceReport(project: Project, catalog: Catalog, report: Report, n: fr.gemsofrod.cad.NeckInfo, t: Tariffs, onTariffs: () -> Unit, onPro: () -> Unit, onCopy: (String) -> Unit) {
    val r = project.ring; val price = Pricing.pricePerGram(r.str("metal", "acier-dore"), t)
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Kpi(tr("Longueur"), n.lengths.joinToString(" + ") { fmt(it / 10, 1) } + tr(" cm"), tr("fermoir compris"), Modifier.weight(1f))
            if (n.beads == 0 && n.stones > 0) Kpi(tr("Pierres"), "${n.stones}", "", Modifier.weight(1f))
            else Kpi(tr("Perles"), "${n.beads}", tr("{0} g de pierre", fmt(n.stoneGrams)), Modifier.weight(1f))
            Kpi(tr("Métal"), tr("≈ {0} g", fmt(report.grams)), report.metal, Modifier.weight(1f))
        }
        Card(tr("Nomenclature de montage")) {
            n.lines.forEach { (a, b, q) -> TableRow(a, b, if (q.isBlank()) "" else tr("× {0}", q), "") }
            Text(tr("Chaînes et apprêts s’achètent au mètre et à la pièce ; prévoir 10 % de chaîne en plus pour la coupe."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Card(tr("Contrôles de montage")) {
            Check(report.floating.isEmpty(), tr("Accroches"), if (report.floating.isEmpty()) tr("Chaque pièce pend à son anneau, sa boucle ou sa bélière") else tr("Pièces décrochées : {0}", report.floating.joinToString { trName(it) }))
            Check(true, tr("Tombée sur le buste"), tr("Largeur {0} cm · tombée {1} cm sous la base du cou", fmt(n.width / 10, 1), fmt(n.drop / 10, 1)))
        }
        if (!Pro.active) LockedPricing(onPro) else Card(tr("Chiffrage indicatif")) {
            val metalCost = price?.let { report.grams * it }; val beads = t.bead?.let { it * n.beads }
            Line(tr("Métal · ≈ {0} g{1}", fmt(report.grams), price?.let { tr(" ({0} €/g)", fmt(it)) } ?: ""), metalCost?.let { "${fmt(it, 0)} €" } ?: tr("prix des apprêts à saisir"))
            Line(tr("Perles de pierre ({0}){1}", n.beads, t.bead?.let { tr(" · {0} € la perle", fmt(it)) } ?: ""), beads?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
            Line(tr("Montage (clous, anneaux, fermoir)"), t.neckMounting?.let { "${fmt(it, 0)} €" } ?: tr("à saisir"))
            val sub = (metalCost ?: 0.0) + (beads ?: 0.0) + (t.neckMounting ?: 0.0)
            Line(tr("Sous-total connu"), "${fmt(sub, 0)} €", strong = true)
            TariffNote(t, tr("Poids du métal estimé pièce par pièce (chaînes au mètre, clous, apprêts, pièces coulées)."), onTariffs)
            Gap(10)
            GoldButton(tr("Copier le récapitulatif")) {
                onCopy(buildString {
                    appendLine("${project.name}${if (project.client.isNotBlank()) " — " + project.client else ""}")
                    appendLine(catalog.summary(r))
                    n.lines.forEach { (a, b, q) -> appendLine("• $a : $b${if (q.isNotBlank()) tr(" × {0}", q) else ""}") }
                    append(tr("Métal ≈ {0} g ({1}) · {2} perles", fmt(report.grams), report.metal, n.beads))
                })
            }
        }
        Gap(24)
    }
}

@Composable
fun ReportScreen(project: Project, catalog: Catalog, report: Report?, error: String?, tariffs: Tariffs, onTariffs: () -> Unit, onPro: () -> Unit, onBack: () -> Unit, onCopy: (String) -> Unit) {
    val t = tariffs
    val r = project.ring
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Rapport technique"), project.name, onBack)
        if (report == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (error == null) { CircularProgressIndicator(color = C.gold); Gap(); Text(tr("Fusion du métal et contrôles…"), color = C.text2) }
                    else { Icon(Icons.Filled.Warning, null, tint = C.warn); Gap(); Text(tr("Le rapport n’a pas pu être calculé : {0}. Revenez à l’atelier puis rouvrez le rapport.", error), color = C.text2) }
                }
            }
            return
        }
        if (r.jewel == "oreille" && report.ear != null) { EarReport(project, catalog, report, report.ear, t, onTariffs, onPro, onCopy); return }
        if (r.jewel == "collier" && report.necklace != null) { NecklaceReport(project, catalog, report, report.necklace, t, onTariffs, onPro, onCopy); return }
        val metal = r.str("metal", "jaune")
        val lines = report.metals.ifEmpty { listOf(MetalWeight(metal, report.metal, report.grams)) }
        val metalCost = lines.sumOf { it.grams * (Pricing.pricePerGram(it.key, t) ?: 0.0) }
        val center = r.num("center", 6.5); val serti = if (r.mode == "bague") Pricing.centerSetting(r.str("setting", "griffes"), center, t) else null
        val totalCt = report.stones.sumOf { carats(it) }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Kpi(tr("Métal"), tr("{0} g", fmt(report.grams)), if (lines.size > 1) tr("{0} métaux", lines.size) else report.metal, Modifier.weight(1f))
                Kpi(tr("Volume"), tr("{0} cm³", fmt(report.volume / 1000, 3)), tr("solide fusionné"), Modifier.weight(1f))
                Kpi(tr("Pierres"), "${report.stones.size}", tr("{0} ct (diamant)", fmt(totalCt)), Modifier.weight(1f))
            }
            Card(tr("Pierres")) {
                val center0 = report.stones.firstOrNull()
                report.stones.groupBy { it }.entries.sortedByDescending { it.key }.forEach { (d, l) ->
                    TableRow(if (d == center0 && l.size <= 9 && d >= 2.0) tr("Centrale") else tr("Accompagnement"), tr("Ø {0} mm", fmt(d)), tr("× {0}", l.size), tr("{0} ct", fmt(carats(d) * l.size)))
                }
            }
            if (lines.size > 1) Card(tr("Métaux")) {
                lines.forEach { TableRow(it.label, tr("{0} g", fmt(it.grams)), "", "") }
                Text(tr("Chaque métal se fond à part, puis les pièces sont assemblées par soudure."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
            }
            if (report.cast.size > 1) Card(tr("Pièces à couler")) {
                report.cast.forEach { TableRow(it, tr("× 2 pour la paire"), "", "") }
                Text(if (r.climbCfg != null) tr("Rangées côte à côte dans le fichier d’impression. La poussette est un apprêt du commerce.") else if (r.dropCfg != null) tr("Rangées côte à côte dans le fichier d’impression. Anneaux, chaînes et crochet sont des apprêts, montés et soudés après la fonte.") else tr("Rangées côte à côte dans le fichier d’impression. La charnière s’assemble après la fonte avec un fil Ø 0,7 mm."), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
            }
            Card(tr("Contrôles de fabrication")) {
                Check(report.floating.isEmpty(), tr("Liaisons entre pièces"), if (report.floating.isEmpty()) tr("{0} pièces, un seul bloc (contrôle au 0,02 mm)", report.parts) else tr("Pièces flottantes : {0}", report.floating.joinToString { trName(it) }))
                Check(true, tr("Maillage étanche pour l’impression"), tr("Métal fusionné en un seul solide · {0} triangles", report.triangles))
                if (r.hoopCfg == null && !r.hangs) Check(report.topT >= 1.2, tr("Épaisseur du corps sous la tête"), tr("{0} mm (minimum conseillé 1,20)", fmt(report.topT)))
                Check(report.prongD >= 0.7, tr("Diamètre des griffes"), tr("{0} mm (minimum conseillé 0,70)", fmt(report.prongD)))
                report.gemGap?.let { g -> Check(report.gemCollisions == 0, tr("Écart entre pierres"), if (report.gemCollisions == 0) tr("{0} mm au plus serré", fmt(g)) else tr("{0} paire(s) de pierres se touchent ({1} mm)", report.gemCollisions, fmt(g))) }
                if (report.stones.isNotEmpty()) Check(report.gemCuts.isEmpty(), tr("Pierres et métal"), if (report.gemCuts.isEmpty()) tr("Aucune pierre ne coupe le métal") else report.gemCuts.joinToString("\n") { gemCutText(it) })
                if (report.seats && report.stones.isNotEmpty()) Check(report.pieces <= 1, tr("Sièges et trous sous les pierres"), if (report.pieces <= 1) tr("Creusés dans le métal (poids et fichier d’impression)") else tr("Le métal se coupe en {0} morceaux une fois les sièges creusés : à revoir", report.pieces))
            }
            if (!Pro.active) LockedPricing(onPro) else Card(tr("Chiffrage indicatif")) {
                lines.forEach { l -> val p = Pricing.pricePerGram(l.key, t); Line(tr("{0} · {1} g{2}", l.label, fmt(l.grams), p?.let { tr(" ({0} €/g)", fmt(it)) } ?: ""), p?.let { "${fmt(l.grams * it, 0)} €" } ?: tr("à chiffrer")) }
                Line(if (r.mode == "chevaliere") tr("Gravure ou serti du plateau") else if (r.mode == "libre") tr("Ciselure des motifs et serti") else tr("Serti de la pierre centrale"), serti?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
                // pierres : la plus grosse est la centrale (bague) ; poids équivalent diamant d'après le diamètre
                val stones = report.stones.sortedDescending()
                val centerD = if (r.mode == "bague") stones.firstOrNull() else null
                val accents = if (centerD != null) stones.drop(1) else stones
                val centerCost = centerD?.let { d -> t.centerPerCt?.let { it * carats(d) } }
                if (centerD != null) Line(tr("Pierre centrale · {0} ct{1}", fmt(carats(centerD)), t.centerPerCt?.let { tr(" ({0} €/ct)", fmt(it, 0)) } ?: ""), centerCost?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
                val accentCt = accents.sumOf { carats(it) }
                val accentCost = if (accents.isEmpty()) 0.0 else t.accentPerCt?.let { it * accentCt }
                val accentSet = if (accents.isEmpty()) 0.0 else t.accentSetting?.let { it * accents.size }
                if (accents.isNotEmpty()) {
                    Line(tr("Pierres d’accompagnement ({0}) · {1} ct{2}", accents.size, fmt(accentCt), t.accentPerCt?.let { tr(" ({0} €/ct)", fmt(it, 0)) } ?: ""), accentCost?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
                    Line(tr("Serti des pierres d’accompagnement{0}", t.accentSetting?.let { tr(" ({0} € la pierre)", fmt(it)) } ?: ""), accentSet?.let { "${fmt(it, 0)} €" } ?: tr("à chiffrer"))
                }
                Line(tr("Impression, fonte, polissage"), t.labour?.let { "${fmt(it, 0)} €" } ?: tr("à saisir"))
                val sub = metalCost + (serti ?: 0.0) + (centerCost ?: 0.0) + (accentCost ?: 0.0) + (accentSet ?: 0.0) + (t.labour ?: 0.0)
                Line(tr("Sous-total connu"), "${fmt(sub, 0)} €", strong = true)
                TariffNote(t, null, onTariffs)
                Gap(10)
                GoldButton(tr("Copier le récapitulatif")) {
                    onCopy(buildString {
                        appendLine("${project.name}${if (project.client.isNotBlank()) " — " + project.client else ""}")
                        appendLine(catalog.summary(r))
                        appendLine("${lines.joinToString(" + ") { tr("{0} {1} g", it.label, fmt(it.grams)) }}${r.sizeInfo?.let { " · " + it.third } ?: ""}")
                        appendLine(tr("{0} pierres · {1} ct au total (équivalent diamant)", report.stones.size, fmt(totalCt)))
                        append(tr("Sous-total connu : {0} € (indicatif, devis valable {1} jours)", fmt(sub, 0), t.validityDays))
                    })
                }
            }
            Gap(24)
        }
    }
}

/** Rappel des tarifs utilisés, avec un lien vers « Mes tarifs ». */
@Composable private fun TariffNote(t: Tariffs, lead: String?, onTariffs: () -> Unit) {
    val src = if (t.isEmpty) tr("Aucun tarif saisi pour l’instant") else t.label + (if (t.date.isNotBlank()) tr(" (cours du {0})", t.date) else "")
    Text(listOfNotNull(lead, tr("{0} · acompte de {1} % à la commande · devis valable {2} jours.", src, t.depositPercent, t.validityDays)).joinToString(" "), color = C.text2, fontSize = 11.5.sp, modifier = Modifier.padding(top = 6.dp))
    Text(tr("Modifier mes tarifs"), color = C.gold2, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onTariffs).padding(vertical = 8.dp))
}

/** Version gratuite : le chiffrage est réservé à Studio Pro. */
@Composable private fun LockedPricing(onPro: () -> Unit) = Card(tr("Chiffrage indicatif")) {
    Text(tr("Chiffrez chaque création avec vos propres prix : métal au gramme, pierres au carat, serti, perles, main d’œuvre."), color = C.text2, fontSize = 13.sp)
    ProBadge(); Gap(8)
    GoldButton(tr("Découvrir Studio Pro"), onClick = onPro)
}

@Composable private fun Kpi(label: String, value: String, sub: String, modifier: Modifier) =
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(14.dp)).padding(10.dp)) {
        Text(label, color = C.text2, fontSize = 11.sp); Text(value, fontFamily = Serif, color = C.gold2, fontSize = 19.sp); Text(sub, color = C.text2, fontSize = 10.5.sp)
    }

@Composable private fun Card(title: String, content: @Composable () -> Unit) =
    Column(Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.panel).border(1.dp, C.line, RoundedCornerShape(14.dp)).padding(14.dp)) {
        Text(title, color = C.text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp)); content()
    }

@Composable private fun TableRow(a: String, b: String, c: String, d: String) = Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
    Text(a, color = C.text, fontSize = 13.sp, modifier = Modifier.weight(1.4f)); Text(b, color = C.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
    Text(c, color = C.text, fontSize = 13.sp, modifier = Modifier.weight(0.6f)); Text(d, color = C.text, fontSize = 13.sp, modifier = Modifier.weight(0.8f))
}

@Composable private fun Check(ok: Boolean, title: String, sub: String) = Row(Modifier.padding(vertical = 6.dp)) {
    Icon(if (ok) Icons.Filled.Check else Icons.Filled.Warning, null, tint = if (ok) C.ok else C.warn, modifier = Modifier.size(18.dp)); HGap(10)
    Column { Text(title, color = C.text, fontSize = 13.5.sp); Text(sub, color = C.text2, fontSize = 11.5.sp) }
}

@Composable private fun Line(a: String, b: String, strong: Boolean = false) = Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
    Text(a, color = Color(0xFFCFCAC0), fontSize = 13.5.sp, modifier = Modifier.weight(1f))
    Text(b, color = if (strong) C.gold2 else if (b in setOf(tr("à chiffrer"), tr("à saisir"), tr("prix des apprêts à saisir"))) C.text2 else C.text, fontSize = if (strong) 17.sp else 13.5.sp, fontFamily = if (strong) Serif else null)
}

// ---------------- Vues cotées ----------------

@Composable
fun ViewsScreen(project: Project, views: List<OrthoView>?, onBack: () -> Unit, onPdf: () -> Unit) {
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Vues cotées"), project.name + tr(" · cotes en mm, mesurées sur le modèle"), onBack)
        if (views == null) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = C.gold) }; return }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            views.forEach { v -> DimensionedView(v) }
        }
        GoldButton(tr("Exporter la fiche PDF"), modifier = Modifier.padding(16.dp), onClick = onPdf)
    }
}

@Composable
fun DimensionedView(v: OrthoView) {
    val bmp = remember(v) { BitmapFactory.decodeByteArray(v.png, 0, v.png.size) }
    Box(Modifier.fillMaxWidth().aspectRatio(v.w.toFloat() / v.h).clip(RoundedCornerShape(12.dp))) {
        Image(bmp.asImageBitmap(), v.name, Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize()) {
            val k = size.width / v.w; val ink = Color(0xFF9B6F22)
            v.dims.forEach { d ->
                val a = Offset(d.ax * k, d.ay * k); val b = Offset(d.bx * k, d.by * k)
                drawLine(ink, a, b, 2f)
                val t = if (d.vertical) Offset(10f, 0f) else Offset(0f, 10f)
                drawLine(ink, a - t, a + t, 2f); drawLine(ink, b - t, b + t, 2f)
                drawIntoCanvas { c ->
                    // cotes à taille de lecture fixe (13 sp), sous le trait quand il touche le haut de l'image
                    val p = android.graphics.Paint().apply { color = android.graphics.Color.rgb(122, 84, 20); textSize = 13.sp.toPx(); isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true }
                    val off = 13.sp.toPx()
                    if (d.vertical) { c.nativeCanvas.save(); c.nativeCanvas.rotate(-90f, a.x + off, (a.y + b.y) / 2); c.nativeCanvas.drawText(d.text, a.x + off, (a.y + b.y) / 2, p); c.nativeCanvas.restore() }
                    else c.nativeCanvas.drawText(d.text, (a.x + b.x) / 2, if (a.y < off * 2) a.y + off * 1.3f else a.y - off * 0.5f, p)
                }
            }
        }
        Text(v.name, color = Color(0xFF6B6457), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(10.dp))
    }
}

// ---------------- Rendu ----------------

@Composable
fun RenderScreen(project: Project, catalog: Catalog, image: ByteArray?, ambiance: String, onAmbiance: (String) -> Unit, onBack: () -> Unit,
                 videoMsg: String? = null, onVideo: () -> Unit = {}, locked: Boolean = false, onShare: () -> Unit) {
    val r = project.ring
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Rendu"), "${catalog.summary(r).substringBefore(" · ")} · ${if (r.jewel == "collier") catalog.neck.metal(r.str("metal", "acier-dore")).label else catalog.metal(r.str("metal", "jaune")).label}", onBack)
        Box(Modifier.fillMaxWidth().weight(1f).background(Brush.radialGradient(listOf(Color(0xFF2B2F37), Color(0xFF0D0F12)))), contentAlignment = Alignment.Center) {
            val bmp = remember(image) { image?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
            if (bmp == null) CircularProgressIndicator(color = C.gold) else Image(bmp.asImageBitmap(), tr("Rendu de la bague"), Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }
        Column(Modifier.padding(16.dp)) {
            Chips(listOf("studio" to tr("Studio"), "jour" to tr("Lumière du jour"), "bougie" to tr("Bougie"), "clair" to tr("Fond clair")), ambiance, onAmbiance)
            Gap(12)
            GoldButton(tr("Envoyer l’image à la cliente"), enabled = image != null, onClick = onShare)
            Gap(8)
            // vidéo 360° (lot 5) : 2 tours de 4 s, format carré pour Instagram et TikTok
            val busy = videoMsg != null && videoMsg.endsWith("…")   // tournage, montage : « … » ; prête ou impossible : fini
            GoldButton(if (busy) videoMsg!! else if (locked) tr("Vidéo 360° · Studio Pro") else tr("Vidéo 360° (Instagram, TikTok)"), enabled = image != null && !busy, onClick = onVideo)
            if (locked) Text(tr("Version gratuite : l’image porte un filigrane discret. Studio Pro le retire."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            if (videoMsg != null && !busy) Text(videoMsg, color = if (videoMsg.contains("impossible")) C.err else C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

// ---------------- Export ----------------

@Composable
fun ExportScreen(project: Project, busy: Boolean, last: String?, cuts: List<fr.gemsofrod.cad.GemCut>, floating: List<String>, shrink: Boolean, sprue: Boolean, onShrink: (Boolean) -> Unit, onSprue: (Boolean) -> Unit, seats: Boolean, onSeats: (Boolean) -> Unit,
                 onBack: () -> Unit, onMesh: (String) -> Unit, onPdf: () -> Unit, onViews: () -> Unit, locked: Boolean = false) {
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Exporter"), project.name, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
            if (locked) { Text(tr("Les plans PDF et les fichiers d’impression 3D font partie de Studio Pro."), color = C.text, fontSize = 13.5.sp); ProBadge() }
            Label(tr("Plans de la bague"))
            Text(tr("PDF A4 paysage, 2 pages : vues de face, de profil et de dessus cotées en millimètres, puis la nomenclature (métal, corps, tour de doigt, chaque pierre et chaque motif)."), color = C.text2, fontSize = 13.sp)
            Gap(8)
            GoldButton(if (busy) tr("Préparation…") else tr("Exporter les plans (PDF)"), enabled = !busy, onClick = onPdf)
            Gap(6)
            Text(tr("Voir les vues cotées à l’écran"), color = C.gold2, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onViews).padding(vertical = 6.dp))
            Label(tr("Impression 3D (cire ou résine)"))
            Text(tr("Métal seul, fusionné en un seul solide étanche, en millimètres."), color = C.text2, fontSize = 13.sp)
            // fichier pour la fonte : signalé avant d'exporter si une pierre coupe le métal ou si une pièce flotte
            if (cuts.isNotEmpty() || floating.isNotEmpty()) Column(Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.err.copy(alpha = 0.12f)).border(1.dp, C.err.copy(alpha = 0.5f), RoundedCornerShape(12.dp)).padding(12.dp)) {
                Text(tr("Fichier pas encore propre pour la fonte"), color = C.err, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                cuts.forEach { Text("• " + gemCutText(it), color = C.text, fontSize = 12.5.sp, modifier = Modifier.padding(top = 4.dp)) }
                if (floating.isNotEmpty()) Text("• " + tr("Pièces flottantes : {0}", floating.joinToString { trName(it) }), color = C.text, fontSize = 12.5.sp, modifier = Modifier.padding(top = 4.dp))
                Text(tr("Corrigez dans l’atelier (en rouge sur la bague) avant d’envoyer le fichier au fondeur."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            }
            Toggle(tr("Sièges et trous de dégagement sous les pierres"), seats, tr("Le métal est creusé au rondiste de chaque pierre, puis percé dessous (lumière, nettoyage) — compté aussi dans le poids"), onSeats)
            Toggle(tr("Compensation du retrait de fonte"), shrink, tr("+1,5 % sur toutes les cotes (à confirmer avec le fondeur selon l’alliage)"), onShrink)
            if (project.ring.hoopCfg == null && !project.ring.hangs) Toggle(tr("Ajouter une tige de coulée"), sprue, tr("Sous le corps, Ø 2,5 mm × 8 mm"), onSprue)
            Gap(8)
            GoldButton(if (busy) tr("Fusion du métal…") else tr("STL — tous les logiciels d’impression"), enabled = !busy) { onMesh("stl") }
            Gap(8)
            GoldButton(tr("3MF — imprimantes résine récentes"), enabled = !busy) { onMesh("3mf") }
            Gap(8)
            GoldButton(tr("OBJ — logiciels de modélisation"), enabled = !busy) { onMesh("obj") }
            if (last != null) Text(last, color = if (last.contains("impossible") || last.contains("\n")) C.err else C.ok, fontSize = 12.5.sp, modifier = Modifier.padding(top = 10.dp))
            Gap(24)
        }
    }
}

/** Ma bibliothèque : éléments, chatons et compositions gardés ; toucher pour reposer sur la création en cours. */
@Composable
fun LibraryScreen(onBack: () -> Unit, onPick: (fr.gemsofrod.cad.LibraryEntry) -> Unit) {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(fr.gemsofrod.cad.Library.all(ctx)) }
    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Ma bibliothèque"), tr("{0} élément{1} gardé{2}", list.size, if (list.size > 1) "s" else "", if (list.size > 1) "s" else ""), onBack)
        if (list.isEmpty()) Text(tr("Rien pour l’instant. Sur un élément, un chaton ou une composition : « Garder dans ma bibliothèque »."), color = C.text2, fontSize = 13.sp, modifier = Modifier.padding(18.dp))
        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(list, key = { it.id }) { e ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(C.panel).clickable { onPick(e) }.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val thumb = when (e.kind) { "element" -> e.data.optString("type").let { t -> Thumbs.get(ctx, if (t == "gravure") "gravures" else "motifs", if (t == "gravure") e.data.optString("pattern") else t) }; else -> null }
                    thumb?.let { Image(it.asImageBitmap(), null, Modifier.size(42.dp, 36.dp).clip(RoundedCornerShape(6.dp))) }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(e.name, color = C.text, fontSize = 14.sp)
                        Text(e.kindLabel + " · " + java.text.SimpleDateFormat(tr("d MMM yyyy"), fr.gemsofrod.cad.I18n.locale).format(java.util.Date(e.created)), color = C.text2, fontSize = 11.5.sp)
                    }
                    Box(Modifier.size(38.dp).clip(CircleShape).clickable { fr.gemsofrod.cad.Library.delete(ctx, e.id); list = fr.gemsofrod.cad.Library.all(ctx) }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Delete, tr("Supprimer"), tint = C.text2, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}
