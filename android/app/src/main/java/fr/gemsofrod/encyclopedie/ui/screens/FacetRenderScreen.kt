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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.ui.components.FacetMaterialMenu
import fr.gemsofrod.encyclopedie.ui.components.FacetPro3DView
import fr.gemsofrod.encyclopedie.ui.components.Pro3DMode
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.pro3DJson
import fr.gemsofrod.encyclopedie.ui.components.facetMaterialName
import fr.gemsofrod.encyclopedie.ui.components.facetMaterialSwatch
import fr.gemsofrod.encyclopedie.data.FacetDesign
import fr.gemsofrod.encyclopedie.data.FacetGeometry
import fr.gemsofrod.encyclopedie.data.FacetLighting
import fr.gemsofrod.encyclopedie.data.FacetMaterial
import fr.gemsofrod.encyclopedie.data.FacetRenderResult
import fr.gemsofrod.encyclopedie.data.FacetRenderSettings
import fr.gemsofrod.encyclopedie.data.FacetRenderer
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
    synchronous: Boolean = false,
    // réglages de départ, taille de l'image et défilement imposés : vidéo de démonstration
    initial: FacetRenderSettings? = null,
    syncSize: Int = 320,
    syncSamples: Int = 1,
    initialScroll: Int = 0
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var settings by remember(design.material) { mutableStateOf(initial ?: FacetRenderSettings.forMaterial(design.material)) }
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
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState(initialScroll))) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141D17)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).aspectRatio(1f)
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
                            Box(Modifier.padding(end = 8.dp).size(14.dp).clip(CircleShape).background(facetMaterialSwatch(material)))
                            Text(facetMaterialName(material), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("▾", color = accentColor)
                        }
                        FacetMaterialMenu(pickMaterial, material, onDismiss = { pickMaterial = false }) { m ->
                            // la pierre choisie règle d'elle-même indice, dispersion et couleur
                            material = m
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
                    ColorPad(settings) { h, sat, l -> settings = settings.copy(hue = h, saturation = sat, lightness = l) }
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
            OutlinedButton(
                onClick = { settings = FacetRenderSettings.forMaterial(material) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            ) { Text(stringResource(R.string.facet_render_reset), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface) }
            Spacer(Modifier.height(16.dp))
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

/** Palette : la teinte de gauche à droite, du plus pâle (incolore) en haut au plus foncé en bas. */
@Composable
private fun ColorPad(settings: FacetRenderSettings, onPick: (hue: Double, saturation: Double, lightness: Double) -> Unit) {
    val pick by rememberUpdatedState(onPick)
    fun choose(at: Offset, size: IntSize) {
        val x = (at.x / size.width).coerceIn(0f, 1f).toDouble()
        val y = (at.y / size.height).coerceIn(0f, 1f).toDouble()
        val (saturation, lightness) = padTone(y)
        pick(x * 360, saturation, lightness)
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
        // une colonne fine par teinte, en dégradé continu du pâle au foncé
        val columns = 240
        val w = size.width / columns
        for (i in 0 until columns) {
            val tones = List(17) { j ->
                val (sat, l) = padTone(j / 16.0)
                val c = hslToRgb((i + 0.5) / columns * 360, sat, l)
                Color(c[0].toFloat(), c[1].toFloat(), c[2].toFloat())
            }
            drawRect(Brush.verticalGradient(tones, 0f, size.height), Offset(i * w, 0f), Size(w + 1, size.height))
        }
        val at = Offset((settings.hue / 360 * size.width).toFloat(), (padHeight(settings) * size.height).toFloat())
        val mark = hslToRgb(settings.hue, settings.saturation, settings.lightness)
        val room = 13.dp.toPx()
        val c = Offset(at.x.coerceIn(room, size.width - room), at.y.coerceIn(room, size.height - room))
        drawCircle(Color.Black.copy(alpha = 0.35f), 13.dp.toPx(), c)
        drawCircle(Color.White, 11.5.dp.toPx(), c)
        drawCircle(Color(mark[0].toFloat(), mark[1].toFloat(), mark[2].toFloat()), 9.dp.toPx(), c)
    }
}

/** Saturation et clarté à la hauteur [y] de la palette (0 en haut, 1 en bas). */
internal fun padTone(y: Double): Pair<Double, Double> = when {
    y < 0.06 -> 0.0 to 1.0
    y < 0.5 -> { val t = (y - 0.06) / 0.44; 0.25 + 0.60 * t to 0.92 - 0.32 * t }
    else -> { val t = (y - 0.5) / 0.5; 0.85 to 0.60 - 0.38 * t }
}

/** Hauteur du repère pour une couleur : l'inverse de [padTone], d'après la clarté. */
internal fun padHeight(s: FacetRenderSettings): Double = when {
    s.saturation < 0.05 -> 0.0
    s.lightness >= 0.60 -> 0.06 + (0.92 - s.lightness).coerceAtLeast(0.0) / 0.32 * 0.44
    else -> (0.5 + (0.60 - s.lightness) / 0.38 * 0.5).coerceAtMost(1.0)
}
