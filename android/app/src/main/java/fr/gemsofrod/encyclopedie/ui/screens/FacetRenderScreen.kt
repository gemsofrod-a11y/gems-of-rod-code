package fr.gemsofrod.encyclopedie.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.ui.components.FacetMaterialDot
import fr.gemsofrod.encyclopedie.ui.components.FacetMaterialMenu
import fr.gemsofrod.encyclopedie.ui.components.FacetZoneMap
import fr.gemsofrod.encyclopedie.ui.components.FacetPro3DView
import fr.gemsofrod.encyclopedie.ui.components.Pro3DMode
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.pro3DJson
import fr.gemsofrod.encyclopedie.ui.components.facetMaterialName
import fr.gemsofrod.encyclopedie.ui.components.toColor
import fr.gemsofrod.encyclopedie.data.ColorZones
import fr.gemsofrod.encyclopedie.data.FacetDesign
import fr.gemsofrod.encyclopedie.data.FacetGeometry
import fr.gemsofrod.encyclopedie.data.FacetLighting
import fr.gemsofrod.encyclopedie.data.FacetMaterial
import fr.gemsofrod.encyclopedie.data.FacetRenderResult
import fr.gemsofrod.encyclopedie.data.FacetRenderSettings
import fr.gemsofrod.encyclopedie.data.FacetRenderer
import fr.gemsofrod.encyclopedie.data.FacetStone
import fr.gemsofrod.encyclopedie.data.StoneColor
import fr.gemsofrod.encyclopedie.data.ZoneLayout
import fr.gemsofrod.encyclopedie.data.enginePlanes
import fr.gemsofrod.encyclopedie.data.hslToRgb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Rendu réaliste de l'Atelier de facettage (étape 2, validée par Sébastien le
 * 17/11/2026) : image calculée par lancer de rayons (FacetRenderer), réglable —
 * matière, indice, dispersion, couleur, éclairage. Depuis le 22/12/2026 (demande de
 * Sébastien), plus aucun curseur : la pierre se tourne au doigt, en direct, et la
 * couleur se prend sur une palette. Sans WebGL, l'image est calculée par FacetRenderer.
 */

private val RenderGold = Color(0xFFD6B872)
private val RenderBackground = 0xFF141D17.toInt()

private fun fmt(v: Double, d: Int) = String.format(Locale.getDefault(), "%.${d}f", v)

/** Calcul réparti par bandes de lignes sur les cœurs du téléphone. */
private suspend fun renderParallel(design: FacetDesign, s: FacetRenderSettings, size: Int, samples: Int): FacetRenderResult =
    withContext(Dispatchers.Default) {
        val stone = FacetGeometry.build(design)
        val bands = 24
        val parts = coroutineScope {
            (0 until bands).map { b ->
                async {
                    val from = b * size / bands; val to = (b + 1) * size / bands
                    FacetRenderer.render(stone, s, size, samples, RenderBackground, from until to)
                }
            }.awaitAll()
        }
        val pixels = IntArray(size * size)
        parts.forEachIndexed { b, r ->
            val from = b * size / bands; val to = (b + 1) * size / bands
            System.arraycopy(r.pixels, from * size, pixels, from * size, (to - from) * size)
        }
        val entered = parts.sumOf { it.entered }
        val returned = parts.sumOf { it.returnedSum }
        FacetRenderResult(size, pixels, if (entered > 0) returned / entered else 0.0, returned, entered)
    }

private fun toBitmap(r: FacetRenderResult): Bitmap = Bitmap.createBitmap(r.pixels, r.size, r.size, Bitmap.Config.ARGB_8888)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun FacetRenderScreen(
    design: FacetDesign,
    onBack: () -> Unit,
    /** Garder les couleurs choisies avec la taille ; absent : rien à garder (captures). */
    onKeep: ((FacetDesign) -> Unit)? = null,
    synchronous: Boolean = false,
    // réglages de départ, et taille de l'image imposés : vidéo de démonstration
    initial: FacetRenderSettings? = null,
    syncSize: Int = 320,
    syncSamples: Int = 1,
    initialScroll: Int = 0
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val saved = design.look ?: FacetRenderSettings.forMaterial(design.material)
    var settings by remember { mutableStateOf(initial ?: saved) }
    var selected by remember { mutableIntStateOf(0) } // couleur réglée sur la palette
    var material by remember { mutableStateOf(design.material) }
    // [synchronous] : image calculée tout de suite (captures de test, sans attendre les cœurs)
    val first = remember { if (synchronous) FacetRenderer.render(FacetGeometry.build(design), settings, syncSize, syncSamples, RenderBackground) else null }
    var image by remember { mutableStateOf(first?.let { toBitmap(it) }) }
    var lightReturn by remember { mutableStateOf(first?.lightReturn) }
    var computing by remember { mutableStateOf(!synchronous) }
    var pickMaterial by remember { mutableStateOf(false) }
    var typing by remember { mutableStateOf<String?>(null) }
    // la pierre tourne en direct sur la carte graphique ; sans WebGL, l'image calculée se pilote au doigt pareil
    var live by remember { mutableStateOf(!synchronous) }
    var snapshot by remember { mutableIntStateOf(0) }
    val stone = remember(design) { FacetGeometry.build(design) }
    val closed = stone.closed
    val planes = remember(stone) { enginePlanes(stone) }

    // aperçu rapide à chaque réglage, puis image fine quand on ne touche plus à rien
    LaunchedEffect(design, if (live) settings.ri else settings, live) {
        if (synchronous) return@LaunchedEffect
        if (live) {
            // l'image vient du moteur 3D : on ne calcule que la part de lumière rendue
            computing = true
            lightReturn = renderParallel(design, settings.copy(tiltX = 0.0, tiltY = 0.0), 150, 1).lightReturn
            computing = false
            return@LaunchedEffect
        }
        computing = true
        val quick = renderParallel(design, settings, 150, 1)
        image = toBitmap(quick); lightReturn = quick.lightReturn
        delay(250)
        val fine = renderParallel(design, settings, 420, 2)
        image = toBitmap(fine); lightReturn = fine.lightReturn
        computing = false
    }

    val accentColor = if (MaterialTheme.colorScheme.background.luminance() > 0.5f) Color(0xFF7E5F1A) else RenderGold
    val shareTitle = stringResource(R.string.facet_render_share)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.facet_render_title), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back)) }
                },
                actions = {
                    IconButton(onClick = {
                        if (live) snapshot++ else image?.let { sharePicture(context, it, design.name, shareTitle) }
                    }, enabled = live || image != null) { Icon(Icons.Default.Share, contentDescription = shareTitle) }
                }
            )
        }
    ) { padding ->
        // la pierre reste en haut, toujours visible pendant qu'on règle ses couleurs plus bas
        Column(Modifier.fillMaxSize().padding(padding)) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141D17)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).height((LocalConfiguration.current.screenHeightDp * 0.40f).dp.coerceAtMost(420.dp))
            ) {
                Box(Modifier.fillMaxSize()) {
                    if (live) {
                        FacetPro3DView(
                            pro3DJson(Pro3DMode.HAND, planes, material, look = settings), sensors = true, snapshot = snapshot,
                            onSnapshot = { sharePicture(context, it, design.name, shareTitle) }, onUnavailable = { live = false }
                        )
                    } else image?.let {
                        Image(
                            it.asImageBitmap(), contentDescription = design.name, contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    settings = settings.copy(tiltX = (settings.tiltX - drag.y / 6).coerceIn(-60.0, 60.0), tiltY = (settings.tiltY + drag.x / 6).coerceIn(-60.0, 60.0))
                                }
                            }
                        )
                    }
                    Text(
                        stringResource(R.string.facet_render_info, lightReturn?.let { fmt(it * 100, 0) } ?: "…") +
                            if (computing) " · " + stringResource(R.string.facet_render_computing) else "",
                        style = MaterialTheme.typography.labelSmall, color = Color(0xFFB9C9BD),
                        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                    )
                }
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState(initialScroll))) {
            if (!closed) {
                Text(
                    stringResource(R.string.facet_render_unfinished), color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            Text(
                stringResource(R.string.facet_render_hint), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Box {
                        Row(
                            Modifier.fillMaxWidth().clickable { pickMaterial = true }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.facet_material_title), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(110.dp))
                            FacetMaterialDot(material, Modifier.padding(end = 8.dp))
                            WholeWordText(facetMaterialName(material), modifier = Modifier.weight(1f))
                            Text("▾", color = accentColor)
                        }
                        FacetMaterialMenu(pickMaterial, material, onDismiss = { pickMaterial = false }) { m ->
                            // la pierre choisie règle d'elle-même indice, dispersion et couleur
                            material = m; selected = 0
                            settings = FacetRenderSettings.forMaterial(m).copy(tiltX = settings.tiltX, tiltY = settings.tiltY, lighting = settings.lighting)
                            pickMaterial = false
                        }
                    }
                    // indice et dispersion viennent de la pierre choisie ; toucher un nombre pour saisir une mesure
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        ValueButton(stringResource(R.string.facet_render_ri), fmt(settings.ri, 3), accentColor, Modifier.weight(1f)) { typing = "ri" }
                        ValueButton(stringResource(R.string.facet_render_dispersion), fmt(settings.dispersion, 3), accentColor, Modifier.weight(1f)) { typing = "dispersion" }
                    }
                    Text(stringResource(R.string.facet_render_color), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
                    ZonePanel(stone, settings, selected, accentColor, onSettings = { settings = it }, onSelect = { selected = it })
                    ColorPad(settings.colors[selected]) { settings = settings.withColor(selected, it) }
                    if (settings.zones?.layout == ZoneLayout.BANDS) {
                        Text(
                            stringResource(R.string.facet_zone_tip), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    Text(stringResource(R.string.facet_render_lighting), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(FacetLighting.STUDIO to R.string.facet_light_studio, FacetLighting.SUN to R.string.facet_light_sun, FacetLighting.SOFT to R.string.facet_light_soft).forEach { (l, label) ->
                            FilterChip(
                                selected = settings.lighting == l, onClick = { settings = settings.copy(lighting = l) },
                                label = { Text(stringResource(label)) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RenderGold.copy(alpha = 0.35f), selectedLabelColor = MaterialTheme.colorScheme.onSurface)
                            )
                        }
                    }
                }
            }
            val look = settings.copy(tiltX = 0.0, tiltY = 0.0)
            val kept = material == design.material && look == saved
            // rien de changé et rien de gardé : pas de bouton
            if (onKeep != null && (!kept || design.look != null)) {
                Button(
                    onClick = { onKeep(design.copy(material = material, look = look)) }, enabled = !kept,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 8.dp)
                ) { Text(stringResource(if (kept) R.string.facet_render_kept else R.string.facet_render_keep), textAlign = TextAlign.Center) }
            }
            OutlinedButton(
                onClick = { settings = FacetRenderSettings.forMaterial(material); selected = 0 },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            ) { Text(stringResource(R.string.facet_render_reset), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface) }
            Spacer(Modifier.height(16.dp))
            }
        }
    }
    when (typing) {
        "ri" -> NumberDialog(stringResource(R.string.facet_render_ri), settings.ri, 1.3, 2.8, { typing = null }, 3) { settings = settings.copy(ri = it) }
        "dispersion" -> NumberDialog(stringResource(R.string.facet_render_dispersion), settings.dispersion, 0.0, 0.2, { typing = null }, 3) { settings = settings.copy(dispersion = it) }
    }
}

private fun sharePicture(context: Context, picture: Bitmap, name: String, title: String) {
    val dir = File(context.cacheDir, "facet_renders").apply { mkdirs() }
    val file = File(dir, name.replace(Regex("[^A-Za-z0-9À-ÿ _-]"), "_") + ".png")
    FileOutputStream(file).use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, title))
}

@Composable
private fun ValueButton(label: String, value: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
        WholeWordText(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Couleurs ajoutées par défaut quand on passe à deux ou trois couleurs. */
private val EXTRA_COLORS = listOf(StoneColor(145.0, 0.70, 0.40), StoneColor(42.0, 0.90, 0.52))

/** Une, deux ou trois couleurs dans la pierre : leur nombre, leur disposition et leur plan à piloter au doigt. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ZonePanel(
    stone: FacetStone, settings: FacetRenderSettings, selected: Int, accent: Color,
    onSettings: (FacetRenderSettings) -> Unit, onSelect: (Int) -> Unit
) {
    val zones = settings.zones
    val colors = settings.colors
    @Composable
    fun Choice(on: Boolean, label: String, onClick: () -> Unit) = FilterChip(
        selected = on, onClick = onClick, label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RenderGold.copy(alpha = 0.35f), selectedLabelColor = MaterialTheme.colorScheme.onSurface)
    )
    Text(stringResource(R.string.facet_zone_count), style = MaterialTheme.typography.bodySmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (n in 1..3) Choice(colors.size == n, "$n") {
            if (n != colors.size) { onSelect(selected.coerceAtMost(n - 1)); onSettings(settings.withColorCount(n, EXTRA_COLORS)) }
        }
    }
    if (zones == null) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(ZoneLayout.BANDS to R.string.facet_zone_bands, ZoneLayout.CORE to R.string.facet_zone_core, ZoneLayout.LAYERS to R.string.facet_zone_layers).forEach { (l, label) ->
            Choice(zones.layout == l, stringResource(label)) { if (zones.layout != l) onSettings(settings.copy(zones = zones.withLayout(l))) }
        }
    }
    FacetZoneMap(stone, zones, colors, selected, accent, onZones = { onSettings(settings.copy(zones = it)) }, onSelect = onSelect, modifier = Modifier.padding(vertical = 6.dp))
    Text(stringResource(R.string.facet_zone_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val soft = zones.width > 0.3
        Choice(!soft, stringResource(R.string.facet_zone_sharp)) { onSettings(settings.copy(zones = zones.copy(width = ColorZones.SHARP))) }
        Choice(soft, stringResource(R.string.facet_zone_soft)) { onSettings(settings.copy(zones = zones.copy(width = ColorZones.SOFT))) }
    }
    // couleur à régler sur la palette juste dessous
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
        colors.forEachIndexed { i, c ->
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(c.toColor())
                    .border(if (i == selected) 3.dp else 1.dp, if (i == selected) accent else MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center
            ) { Text("${i + 1}", fontWeight = FontWeight.Bold, color = if (c.toColor().luminance() > 0.4f) Color.Black else Color.White) }
        }
    }
}

/** Couleurs de la palette, une fois pour toutes : 180 teintes, 64 tons du pâle au foncé. */
private val padImage by lazy {
    val w = 180
    val h = 64
    val tones = List(h) { j -> padTone(j / (h - 1.0)) }
    val pixels = IntArray(w * h) { k ->
        val (sat, l) = tones[k / w]
        val c = hslToRgb((k % w + 0.5) / w * 360, sat, l)
        android.graphics.Color.rgb((c[0] * 255).roundToInt(), (c[1] * 255).roundToInt(), (c[2] * 255).roundToInt())
    }
    Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Palette : la teinte de gauche à droite, du plus pâle (incolore) en haut au plus foncé en bas. */
@Composable
private fun ColorPad(color: StoneColor, onPick: (StoneColor) -> Unit) {
    val pick by rememberUpdatedState(onPick)
    fun choose(at: Offset, size: IntSize) {
        val x = (at.x / size.width).coerceIn(0f, 1f).toDouble()
        val y = (at.y / size.height).coerceIn(0f, 1f).toDouble()
        val (saturation, lightness) = padTone(y)
        pick(StoneColor(x * 360, saturation, lightness))
    }
    Canvas(
        Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    var change = awaitFirstDown()
                    while (true) {
                        choose(change.position, size); change.consume()
                        change = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: break
                    }
                }
            }
    ) {
        // l'image de la palette est calculée une seule fois, puis étirée : rien à recalculer pendant le défilement
        drawImage(padImage, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()), filterQuality = FilterQuality.Medium)
        val at = Offset((color.hue / 360 * size.width).toFloat(), (padHeight(color) * size.height).toFloat())
        val room = 13.dp.toPx()
        val c = Offset(at.x.coerceIn(room, size.width - room), at.y.coerceIn(room, size.height - room))
        drawCircle(Color.Black.copy(alpha = 0.35f), 13.dp.toPx(), c)
        drawCircle(Color.White, 11.5.dp.toPx(), c)
        drawCircle(color.toColor(), 9.dp.toPx(), c)
    }
}

/** Saturation et clarté à la hauteur [y] de la palette (0 en haut, 1 en bas). */
internal fun padTone(y: Double): Pair<Double, Double> = when {
    y < 0.06 -> 0.0 to 1.0
    y < 0.5 -> { val t = (y - 0.06) / 0.44; 0.25 + 0.60 * t to 0.92 - 0.32 * t }
    else -> { val t = (y - 0.5) / 0.5; 0.85 to 0.60 - 0.38 * t }
}

/** Hauteur du repère pour une couleur : l'inverse de [padTone], d'après la clarté. */
internal fun padHeight(s: StoneColor): Double = when {
    s.saturation < 0.05 -> 0.0
    s.lightness >= 0.60 -> 0.06 + (0.92 - s.lightness).coerceAtLeast(0.0) / 0.32 * 0.44
    else -> (0.5 + (0.60 - s.lightness) / 0.38 * 0.5).coerceAtMost(1.0)
}
