package fr.gemsofrod.encyclopedie.ui.screens

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.AnglePoint
import fr.gemsofrod.encyclopedie.data.FacetDesign
import fr.gemsofrod.encyclopedie.data.FacetGeometry
import fr.gemsofrod.encyclopedie.data.FacetOptics
import fr.gemsofrod.encyclopedie.data.FacetPro
import fr.gemsofrod.encyclopedie.data.FacetSheetPdf
import fr.gemsofrod.encyclopedie.data.FacetSide
import fr.gemsofrod.encyclopedie.data.FacetStone
import fr.gemsofrod.encyclopedie.data.FacetWheels
import fr.gemsofrod.encyclopedie.data.LightMap
import fr.gemsofrod.encyclopedie.data.LimitingSide
import fr.gemsofrod.encyclopedie.data.MachineSetup
import fr.gemsofrod.encyclopedie.data.RoughStone
import fr.gemsofrod.encyclopedie.data.enginePlanes
import fr.gemsofrod.encyclopedie.data.toDecimalOrNull
import fr.gemsofrod.encyclopedie.ui.components.FacetDiagram
import fr.gemsofrod.encyclopedie.ui.components.FacetMaterialMenu
import fr.gemsofrod.encyclopedie.ui.components.FacetPro3DView
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.Pro3DMode
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.facetMaterialName
import fr.gemsofrod.encyclopedie.ui.components.pro3DJson
import fr.gemsofrod.encyclopedie.ui.shareGeneratedFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

/** Onglets de l'analyse professionnelle d'une taille. */
enum class ProTab(val label: Int, val view: Pro3DMode) {
    MACHINE(R.string.pro_tab_machine, Pro3DMode.MACHINE),
    ANGLES(R.string.pro_tab_light, Pro3DMode.LIGHT),
    ASET(R.string.pro_tab_aset, Pro3DMode.ASET),
    ROUGH(R.string.pro_tab_rough, Pro3DMode.HAND)
}

private const val PREFS = "facet_machine"
private const val KEY_OFFSET = "angle_offset"

internal fun loadMachine(context: Context) =
    MachineSetup(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getFloat(KEY_OFFSET, 0f).toDouble().let { Math.round(it * 100) / 100.0 })

private fun saveMachine(context: Context, m: MachineSetup) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat(KEY_OFFSET, m.angleOffsetDeg.toFloat()).apply()

private fun fmt(v: Double, decimals: Int): String = String.format(Locale.getDefault(), "%.${decimals}f", v)
private fun percent(v: Double): String = fmt(v * 100, 0) + " %"

/** Couleurs de la carte ASET, lisibles sur les deux thèmes. */
private val ZONE_COLORS = intArrayOf(0x00000000, 0xFF101010.toInt(), 0xFF23B04A.toInt(), 0xFFE0262B.toInt(), 0xFF2A5BE0.toInt())

private fun toBitmap(map: LightMap): Bitmap =
    Bitmap.createBitmap(IntArray(map.zones.size) { ZONE_COLORS[map.zones[it].toInt()] }, map.size, map.size, Bitmap.Config.ARGB_8888)

/**
 * Atelier de facettage, analyse professionnelle d'une taille : réglages de la
 * machine passe par passe, angles et lumière, carte ASET, brut mesuré, fiche de
 * taille PDF. Tout part de la taille conçue librement dans l'Atelier ; [onApply]
 * lui renvoie les changements (null : simple consultation, depuis Lapidaire).
 */
@Composable
fun FacetProScreen(
    initial: FacetDesign,
    onBack: () -> Unit,
    onApply: ((FacetDesign) -> Unit)? = null,
    choices: List<FacetDesign> = emptyList(),
    startTab: ProTab = ProTab.MACHINE,
    startRough: RoughStone? = null,
    allow3d: Boolean = true,
    synchronous: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var base by remember { mutableStateOf(initial) }
    var design by remember { mutableStateOf(initial) }
    var tab by rememberSaveable { mutableStateOf(startTab) }
    var machine by remember { mutableStateOf(loadMachine(context)) }
    var tier by remember(base) { mutableIntStateOf(0) }
    var tilt by remember { mutableDoubleStateOf(0.0) }
    var no3d by remember { mutableStateOf(!allow3d) }
    var chooser by remember { mutableStateOf(false) }
    var sharing by remember { mutableStateOf(false) }
    BackHandler(onBack = onBack)

    val stone = remember(design) { FacetGeometry.build(design) }
    val step = tier.coerceIn(0, max(0, design.tiers.lastIndex))
    val shownStone = if (tab == ProTab.MACHINE) remember(design, step) { FacetGeometry.build(design, step + 1) } else stone

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.pro_title), onBackClick = onBack, actions = {
                val title = stringResource(R.string.pro_sheet_share)
                IconButton(enabled = !sharing && design.tiers.isNotEmpty(), onClick = {
                    scope.launch {
                        sharing = true
                        context.shareGeneratedFile("application/pdf", title) { FacetSheetPdf.generate(context, design, machine) }
                        sharing = false
                    }
                }) { Icon(Icons.Filled.PictureAsPdf, contentDescription = stringResource(R.string.pro_sheet)) }
            })
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProTab.entries.forEach { t ->
                    FilterChip(selected = tab == t, onClick = { tab = t }, label = { Text(stringResource(t.label)) }, colors = goldChip())
                }
            }
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).height(300.dp)
                    .clip(RoundedCornerShape(18.dp)).background(Color(0xFF0B1512))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            ) {
                val current = design.tiers.getOrNull(step)
                if (!no3d) {
                    val planes = remember(shownStone) { enginePlanes(shownStone) }
                    val turn = current?.indices?.firstOrNull()?.let { (it % design.wheel) * 96.0 / design.wheel } ?: 0.0
                    FacetPro3DView(
                        pro3DJson(
                            tab.view, planes, design.material, current?.side ?: FacetSide.PAVILION, current?.angleDeg ?: 0.0, turn,
                            cutting = tab == ProTab.MACHINE && current != null, tiltDeg = tilt.takeIf { tab == ProTab.ASET }, look = design.look
                        ),
                        sensors = tab == ProTab.ROUGH, onTilt = { tilt = it.coerceIn(-30.0, 30.0) }, onUnavailable = { no3d = true }
                    )
                } else FlatView(tab, design, shownStone, step, tilt)
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    if (choices.size > 1) Box {
                        AssistChip(onClick = { chooser = true }, label = { Text(design.name) }, trailingIcon = { Text("▾") })
                        DropdownMenu(expanded = chooser, onDismissRequest = { chooser = false }) {
                            choices.forEach { d -> DropdownMenuItem(text = { Text(d.name) }, onClick = { chooser = false; base = d; design = d }) }
                        }
                    }
                    MaterialChip(design) { design = design.withMaterial(it) }
                }
                if (design.tiers.isEmpty()) {
                    Note(stringResource(R.string.pro_empty))
                } else when (tab) {
                    ProTab.MACHINE -> MachinePanel(design, step, machine, onTier = { tier = it }, onMachine = { machine = it; saveMachine(context, it) })
                    ProTab.ANGLES -> AnglesPanel(base, design, stone, synchronous) { design = it }
                    ProTab.ASET -> AsetPanel(design, stone, tilt, synchronous) { tilt = it }
                    ProTab.ROUGH -> RoughPanel(design, startRough) { design = it }
                }
                if (onApply != null && design != base) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { design = base }, modifier = Modifier.weight(1f)) { WholeWordText(stringResource(R.string.pro_reset), style = button()) }
                    Button(onClick = { onApply(design); base = design }, modifier = Modifier.weight(1.4f)) { WholeWordText(stringResource(R.string.pro_apply), style = button()) }
                }
            }
        }
    }
}

@Composable
private fun goldChip() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary
)

@Composable
private fun MaterialChip(design: FacetDesign, onPick: (fr.gemsofrod.encyclopedie.data.FacetMaterial) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        AssistChip(onClick = { open = true }, label = { Text(facetMaterialName(design.material) + " · IR " + fmt(design.material.ri, 3)) }, trailingIcon = { Text("▾") })
        FacetMaterialMenu(open, design.material, onDismiss = { open = false }) { onPick(it); open = false }
    }
}

/** Sans 3D (téléphone ancien) : les mêmes informations en plan. */
@Composable
private fun FlatView(tab: ProTab, design: FacetDesign, stone: FacetStone, step: Int, tilt: Double) {
    if (tab == ProTab.ASET) {
        val map = remember(stone, design.material, tilt) { FacetOptics.analyse(stone, design.material.ri, tiltX = tilt, size = 200) }
        Box(Modifier.fillMaxSize().background(Color(0xFFF4F2EA)), contentAlignment = Alignment.Center) {
            Image(toBitmap(map).asImageBitmap(), contentDescription = stringResource(R.string.pro_tab_aset), modifier = Modifier.size(280.dp), filterQuality = FilterQuality.None)
        }
    } else Row(Modifier.fillMaxSize().padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        val highlight = step.takeIf { tab == ProTab.MACHINE }
        FacetDiagram(design, stone, FacetSide.PAVILION, Modifier.size(150.dp), highlightTier = highlight)
        FacetDiagram(design, stone, FacetSide.CROWN, Modifier.size(150.dp), highlightTier = highlight)
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), content = content
    )
}

@Composable
private fun button() = MaterialTheme.typography.labelLarge.copy(textAlign = TextAlign.Center)

@Composable
private fun Note(text: String) = Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun Heading(text: String) = WholeWordText(text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WholeWordText(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Valeur réglée au curseur ou tapée : toucher le nombre ouvre la saisie. */
@Composable
private fun ExactSlider(label: String, value: Double, min: Double, max: Double, step: Double, decimals: Int, unit: String, onChange: (Double) -> Unit) {
    var typing by remember { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(
                fmt(value, decimals) + unit, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { typing = true }
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Slider(
            value = value.toFloat().coerceIn(min.toFloat(), max.toFloat()), valueRange = min.toFloat()..max.toFloat(),
            onValueChange = { onChange(Math.round(it / step) * step) },
            colors = SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
        )
    }
    if (typing) NumberDialog(label, value, min, max, { typing = false }) { onChange(it) }
}

// ---------- Machine ----------

@Composable
private fun MachinePanel(design: FacetDesign, step: Int, machine: MachineSetup, onTier: (Int) -> Unit, onMachine: (MachineSetup) -> Unit) {
    val t = design.tiers[step]
    val check = remember(design) { FacetPro.checks(design) }.firstOrNull { it.tier == step }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        design.tiers.forEachIndexed { i, x ->
            FilterChip(selected = i == step, onClick = { onTier(i) }, label = { Text("${x.name} · ${fmt(x.angleDeg, 1)}°") }, colors = goldChip())
        }
    }
    Panel {
        Heading(stringResource(R.string.pro_step, step + 1, design.tiers.size, t.name))
        val side = stringResource(when (t.side) { FacetSide.PAVILION -> R.string.facet_tab_pavilion; FacetSide.GIRDLE -> R.string.facet_tab_girdle; FacetSide.CROWN -> R.string.facet_tab_crown })
        Text(listOfNotNull(side, roleLabel(t.role), instruction(t)).joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Fact(stringResource(R.string.pro_dial), fmt(machine.dial(t.angleDeg), 2) + "°", Modifier.weight(1f))
            Fact(stringResource(R.string.pro_true_angle), fmt(t.angleDeg, 2) + "°", Modifier.weight(1f))
            Fact(stringResource(R.string.pro_facets), t.indices.size.toString(), Modifier.weight(1f))
        }
        Text(stringResource(R.string.pro_indices, design.wheel), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(t.indices.joinToString("  ") { FacetWheels.display(it, design.wheel) }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (t.hidden) Note(stringResource(R.string.facet_hidden_tier))
        check?.let { c ->
            Text(stringResource(R.string.pro_after), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.pro_after_dims, fmt(c.lengthMm, 2), fmt(c.widthMm, 2), fmt(c.heightMm, 2)), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            c.acrossFlatsMm?.let { Text(stringResource(R.string.pro_across, fmt(it, 2)), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
            c.criticalMarginDeg?.let { m ->
                Text(
                    if (m >= 0) stringResource(R.string.pro_margin_ok, fmt(m, 1)) else stringResource(R.string.pro_margin_bad, fmt(-m, 1)),
                    style = MaterialTheme.typography.bodyMedium, color = if (m >= 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { onTier(step - 1) }, enabled = step > 0, modifier = Modifier.weight(1f)) { WholeWordText(stringResource(R.string.pro_previous), style = button()) }
            Button(onClick = { onTier(step + 1) }, enabled = step < design.tiers.lastIndex, modifier = Modifier.weight(1f)) { WholeWordText(stringResource(R.string.pro_next), style = button()) }
        }
    }
    Panel {
        ExactSlider(stringResource(R.string.pro_offset), machine.angleOffsetDeg, -2.0, 2.0, 0.05, 2, "°") { onMachine(MachineSetup(Math.round(it * 100) / 100.0)) }
        Note(stringResource(R.string.pro_offset_hint))
    }
}

// ---------- Angles et lumière ----------

@Composable
private fun AnglesPanel(base: FacetDesign, design: FacetDesign, stone: FacetStone, synchronous: Boolean, onDesign: (FacetDesign) -> Unit) {
    val pav = FacetPro.mainTier(design, FacetSide.PAVILION)
    val crown = FacetPro.mainTier(design, FacetSide.CROWN)
    if (pav == null || !stone.closed) { Note(stringResource(R.string.pro_need_closed)); return }
    val material = design.material
    // la courbe ne dépend pas de l'angle de pavillon en cours : on ne la recalcule pas pendant le geste
    val crownAngle = crown?.let { design.tiers[it].angleDeg }
    val reference = remember(base.tiers, material, crownAngle) { FacetPro.withMainAngles(base.copy(material = material), null, crownAngle) }
    var curve by remember { mutableStateOf(if (synchronous) FacetPro.pavilionCurve(reference) else null) }
    LaunchedEffect(reference) {
        if (synchronous) return@LaunchedEffect
        curve = null
        delay(250)
        curve = withContext(Dispatchers.Default) { FacetPro.pavilionCurve(reference) }
    }
    val angle = design.tiers[pav].angleDeg
    // on repart toujours de la taille d'origine : pas d'arrondis qui s'accumulent
    fun change(p: Double, c: Double?) = onDesign(FacetPro.withMainAngles(base.copy(material = material, cubeMm = design.cubeMm, look = design.look), p, c))
    Panel {
        ExactSlider(stringResource(R.string.pro_pavilion_angle, design.tiers[pav].name), angle, 30.0, 50.0, 0.1, 1, "°") { change(it, crownAngle) }
        if (crown != null && crownAngle != null) ExactSlider(stringResource(R.string.pro_crown_angle, design.tiers[crown].name), crownAngle, 15.0, 50.0, 0.1, 1, "°") { change(angle, it) }
        Note(stringResource(R.string.pro_tangent_hint))
        val map = remember(stone, material) { FacetOptics.analyse(stone, material.ri, size = 60) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Fact(stringResource(R.string.pro_light_back), percent(1 - map.leak), Modifier.weight(1f))
            Fact(stringResource(R.string.pro_light_lost), percent(map.leak), Modifier.weight(1f), if (map.leak > 0.15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            Fact(stringResource(R.string.pro_critical), fmt(material.criticalAngleDeg, 1) + "°", Modifier.weight(1f))
        }
        val margin = design.tiers.filter { it.side == FacetSide.PAVILION && !it.hidden }.minOf { it.angleDeg } - material.criticalAngleDeg
        Text(
            if (margin >= 0) stringResource(R.string.pro_margin_ok, fmt(margin, 1)) else stringResource(R.string.pro_margin_bad, fmt(-margin, 1)),
            style = MaterialTheme.typography.bodyMedium, color = if (margin >= 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
        )
    }
    Panel {
        Heading(stringResource(R.string.pro_curve_title))
        val points = curve
        if (points == null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(150.dp)) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp); Note(stringResource(R.string.facet_render_computing))
        } else if (points.size > 1) {
            val best = FacetPro.bestOf(points, material)
            AngleCurve(points, angle, best, material.criticalAngleDeg)
            Note(stringResource(R.string.pro_curve_hint))
            if (best != null) OutlinedButton(onClick = { change(best, crownAngle) }, enabled = abs(best - angle) > 0.05, modifier = Modifier.fillMaxWidth()) {
                WholeWordText(stringResource(R.string.pro_use_best, fmt(best, 1)), style = button())
            }
        }
    }
}

/** Lumière rendue (or) et perdue (rouge) selon l'angle de pavillon ; trait plein : angle actuel ; pointillé : angle critique. */
@Composable
private fun AngleCurve(points: List<AnglePoint>, angle: Double, best: Double?, critical: Double) {
    val gold = MaterialTheme.colorScheme.primary
    val red = MaterialTheme.colorScheme.error
    val line = MaterialTheme.colorScheme.onSurface
    val a0 = points.first().angleDeg
    val a1 = points.last().angleDeg
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        fun x(a: Double) = ((a - a0) / (a1 - a0) * size.width).toFloat()
        fun y(v: Double) = (size.height * (1 - v)).toFloat()
        for (k in 0..4) drawLine(line.copy(alpha = 0.10f), Offset(0f, y(k / 4.0)), Offset(size.width, y(k / 4.0)), 1.dp.toPx())
        if (critical > a0) {
            drawRect(red.copy(alpha = 0.10f), size = Size(x(critical.coerceAtMost(a1)), size.height))
            var s = 0f
            while (s < size.height) { drawLine(red, Offset(x(critical), s), Offset(x(critical), s + 5.dp.toPx()), 1.5.dp.toPx()); s += 10.dp.toPx() }
        }
        fun plot(color: Color, value: (AnglePoint) -> Double) {
            val p = Path()
            points.forEachIndexed { i, q -> if (i == 0) p.moveTo(x(q.angleDeg), y(value(q))) else p.lineTo(x(q.angleDeg), y(value(q))) }
            drawPath(p, color, style = Stroke(2.5.dp.toPx()))
        }
        plot(gold) { it.brightness }
        plot(red) { it.leak }
        if (angle in a0..a1) drawLine(line, Offset(x(angle), 0f), Offset(x(angle), size.height), 2.dp.toPx())
        best?.let { b -> points.minByOrNull { abs(it.angleDeg - b) }?.let { drawCircle(gold, 5.dp.toPx(), Offset(x(b), y(it.brightness))) } }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        for (k in 0..4) Text(fmt(a0 + (a1 - a0) * k / 4, 0) + "°", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------- ASET ----------

@Composable
private fun AsetPanel(design: FacetDesign, stone: FacetStone, tilt: Double, synchronous: Boolean, onTilt: (Double) -> Unit) {
    if (!stone.closed) { Note(stringResource(R.string.facet_warn_raw)); return }
    val ri = design.material.ri
    val map = remember(stone, ri, tilt) { FacetOptics.analyse(stone, ri, tiltX = tilt, size = 72) }
    // tenue de la pierre quand on la bouge : la fuite de 0 à 30°
    var sweep by remember { mutableStateOf(if (synchronous) sweepOf(stone, ri) else null) }
    LaunchedEffect(stone, ri) { if (!synchronous) { sweep = null; sweep = withContext(Dispatchers.Default) { sweepOf(stone, ri) } } }
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Zone(R.string.pro_zone_high, map.high, 3, Modifier.weight(1f))
            Zone(R.string.pro_zone_low, map.low, 2, Modifier.weight(1f))
            Zone(R.string.pro_zone_head, map.head, 4, Modifier.weight(1f))
            Zone(R.string.pro_zone_leak, map.leak, 1, Modifier.weight(1f))
        }
        ExactSlider(stringResource(R.string.pro_tilt), tilt, -30.0, 30.0, 1.0, 0, "°", onTilt)
        Note(stringResource(R.string.pro_aset_hint))
    }
    Panel {
        Heading(stringResource(R.string.pro_sweep_title))
        sweep?.let { s ->
            Row(Modifier.fillMaxWidth().height(96.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                s.forEach { (a, leak) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(percent(leak), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        Box(Modifier.fillMaxWidth().height((4 + 100 * leak.coerceAtMost(0.55)).dp).clip(RoundedCornerShape(4.dp)).background(if (leak > 0.25) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary))
                        Text("$a°", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } ?: CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        Note(stringResource(R.string.pro_sweep_hint))
    }
}

private fun sweepOf(stone: FacetStone, ri: Double) = listOf(0, 5, 10, 15, 20, 25, 30).map { it to FacetOptics.analyse(stone, ri, tiltX = it.toDouble(), size = 60).leak }

@Composable
private fun Zone(label: Int, value: Double, zone: Int, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(20.dp).clip(CircleShape).background(Color(ZONE_COLORS[zone])).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
        Text(percent(value), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        WholeWordText(stringResource(label), style = MaterialTheme.typography.labelSmall.copy(textAlign = TextAlign.Center), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------- Brut ----------

@Composable
private fun RoughPanel(design: FacetDesign, start: RoughStone?, onDesign: (FacetDesign) -> Unit) {
    var length by rememberSaveable { mutableStateOf(start?.lengthMm?.toString().orEmpty()) }
    var width by rememberSaveable { mutableStateOf(start?.widthMm?.toString().orEmpty()) }
    var height by rememberSaveable { mutableStateOf(start?.heightMm?.toString().orEmpty()) }
    var weight by rememberSaveable { mutableStateOf(start?.weightCt?.toString().orEmpty()) }
    var allowance by rememberSaveable { mutableDoubleStateOf(5.0) }
    val l = length.toDecimalOrNull(); val w = width.toDecimalOrNull(); val h = height.toDecimalOrNull()
    val plan = remember(design, l, w, h, weight, allowance) {
        if (l == null || w == null || h == null) null else FacetPro.planFor(design, RoughStone(l, w, h, weight.toDecimalOrNull(), allowance))
    }
    Panel {
        Heading(stringResource(R.string.pro_rough_title))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Mm(R.string.pro_rough_length, length, Modifier.weight(1f)) { length = it }
            Mm(R.string.pro_rough_width, width, Modifier.weight(1f)) { width = it }
            Mm(R.string.pro_rough_height, height, Modifier.weight(1f)) { height = it }
        }
        Mm(R.string.pro_rough_weight, weight, Modifier.fillMaxWidth()) { weight = it }
        ExactSlider(stringResource(R.string.pro_rough_allowance), allowance, 0.0, 30.0, 1.0, 0, " %") { allowance = it }
        Note(stringResource(R.string.pro_rough_hint))
    }
    if (plan == null) {
        if (l != null && w != null && h != null) Note(stringResource(R.string.pro_need_closed))
        return
    }
    Panel {
        Heading(stringResource(R.string.pro_rough_result))
        val f = plan.finished
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Fact(stringResource(R.string.pro_finished_size), "${fmt(f.lengthMm, 2)} × ${fmt(f.widthMm, 2)}", Modifier.weight(1.3f))
            Fact(stringResource(R.string.facet_sum_total), fmt(f.heightMm, 2), Modifier.weight(1f))
            Fact(stringResource(R.string.pro_finished_weight), fmt(f.carats, 2) + " ct", Modifier.weight(1f))
        }
        plan.yieldPercent?.let { y ->
            Text(
                if (y <= 100) stringResource(R.string.pro_yield, fmt(y, 0), fmt(plan.roughCt!! - f.carats, 2)) else stringResource(R.string.pro_yield_impossible),
                style = MaterialTheme.typography.bodyMedium, color = if (y <= 100) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
            )
        }
        Note(stringResource(when (plan.limiting) { LimitingSide.LENGTH -> R.string.pro_limit_length; LimitingSide.WIDTH -> R.string.pro_limit_width; LimitingSide.HEIGHT -> R.string.pro_limit_height }))
        Button(onClick = { onDesign(plan.design) }, enabled = abs(plan.design.cubeMm - design.cubeMm) > 1e-6, modifier = Modifier.fillMaxWidth()) { WholeWordText(stringResource(R.string.pro_rough_use), style = button()) }
    }
}

@Composable
private fun Mm(label: Int, value: String, modifier: Modifier, onChange: (String) -> Unit) = Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    WholeWordText(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.take(9)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        isError = value.isNotBlank() && value.toDecimalOrNull()?.takeIf { it > 0 } == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}
