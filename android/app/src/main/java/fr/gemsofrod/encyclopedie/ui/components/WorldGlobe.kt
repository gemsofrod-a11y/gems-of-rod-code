package fr.gemsofrod.encyclopedie.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import fr.gemsofrod.encyclopedie.data.CountryShape
import fr.gemsofrod.encyclopedie.data.GeoPoint
import fr.gemsofrod.encyclopedie.data.MiningSite
import fr.gemsofrod.encyclopedie.data.OriginPlace
import fr.gemsofrod.encyclopedie.data.OriginPlaces
import fr.gemsofrod.encyclopedie.data.PlaceKind
import fr.gemsofrod.encyclopedie.data.WorldOutlines
import fr.gemsofrod.encyclopedie.data.WorldPlace
import fr.gemsofrod.encyclopedie.ui.CaptureMode
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// Le globe garde ses couleurs de nuit dans les deux thèmes, comme les pierres
// sur leur fond sombre : l'or des pays s'y détache toujours.
private val NIGHT = Color(0xFF0E1A16)
private val SEA_LIT = Color(0xFF2B5A5C)
private val SEA_SHADE = Color(0xFF0C1F22)
private val LAND = Color(0xFF50705B)
private val LAND_EDGE = Color(0xFF1B2F27)
private val GOLD_DEEP = Color(0xFFA98238)
private val GOLD_LIT = Color(0xFFFFE3A0)

private const val SPIN_DEGREES_PER_SECOND = 7f
private const val RESTING_LATITUDE = 14f

/** Projection « vue de l'espace » : la Terre vue de face au-dessus de [view]. */
private class Projection(view: GeoPoint, val centre: Offset, val radius: Float) {
    private val up = view.vector()
    private val east: FloatArray
    private val north: FloatArray

    init {
        val a = view.lon * PI.toFloat() / 180f
        east = floatArrayOf(-sin(a), cos(a), 0f)
        north = floatArrayOf(
            up[1] * east[2] - up[2] * east[1],
            up[2] * east[0] - up[0] * east[2],
            up[0] * east[1] - up[1] * east[0]
        )
    }

    fun x(v: FloatArray, i: Int) = v[i] * east[0] + v[i + 1] * east[1] + v[i + 2] * east[2]
    fun y(v: FloatArray, i: Int) = v[i] * north[0] + v[i + 1] * north[1] + v[i + 2] * north[2]
    fun depth(v: FloatArray, i: Int) = v[i] * up[0] + v[i + 1] * up[1] + v[i + 2] * up[2]

    /** Ajoute une terre à [path] ; ce qui passe derrière l'horizon est ramené sur le bord du globe. */
    fun addRing(path: Path, ring: FloatArray) {
        if ((ring.indices step 3).none { depth(ring, it) > 0f }) return
        for (i in ring.indices step 3) {
            var px = x(ring, i)
            var py = y(ring, i)
            if (depth(ring, i) < 0f) {
                val length = hypot(px, py).coerceAtLeast(1e-4f)
                px /= length
                py /= length
            }
            val sx = centre.x + px * radius
            val sy = centre.y - py * radius
            if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
        }
        path.close()
    }

    fun point(p: GeoPoint): Offset? = point(p.vector())

    fun point(v: FloatArray): Offset? {
        return if (depth(v, 0) <= 0f) null else Offset(centre.x + x(v, 0) * radius, centre.y - y(v, 0) * radius)
    }

    /** Vecteur du point du globe affiché en [at], ou null à côté du globe. */
    fun vectorAt(at: Offset): FloatArray? {
        val px = (at.x - centre.x) / radius
        val py = (centre.y - at.y) / radius
        val rest = 1f - px * px - py * py
        if (rest <= 0f) return null
        val pz = sqrt(rest)
        return FloatArray(3) { px * east[it] + py * north[it] + pz * up[it] }
    }
}

/** Le pays (parmi [shapes]) qui contient le point touché, ou le plus proche à un doigt près. */
private fun Projection.countryAt(at: Offset, shapes: Collection<CountryShape>, reach: Float): CountryShape? {
    if (vectorAt(at) == null) return null
    fun inside(shape: CountryShape) = shape.rings.any { ring ->
        var odd = false
        var j = ring.size - 3
        for (i in ring.indices step 3) {
            if (depth(ring, i) > 0f && depth(ring, j) > 0f) {
                val xi = centre.x + x(ring, i) * radius
                val yi = centre.y - y(ring, i) * radius
                val xj = centre.x + x(ring, j) * radius
                val yj = centre.y - y(ring, j) * radius
                if ((yi > at.y) != (yj > at.y) && at.x < (xj - xi) * (at.y - yi) / (yj - yi) + xi) odd = !odd
            }
            j = i
        }
        odd
    }
    return shapes.firstOrNull(::inside) ?: shapes
        .mapNotNull { shape -> point(shape.centre)?.let { shape to (it - at).getDistance() } }
        .minByOrNull { it.second }
        ?.takeIf { it.second < reach }
        ?.first
}

/** Tracés réutilisés d'une image à l'autre, pour ne rien allouer pendant la rotation. */
private class GlobePaths {
    val land = Path()
    val gold = Path()
    val selected = Path()
    val wrong = Path()
}

private fun DrawScope.drawGlobe(
    projection: Projection,
    shapes: Map<String, CountryShape>,
    gold: Set<String>,
    selected: Set<String>,
    pins: List<GeoPoint>,
    paths: GlobePaths,
    wrong: Set<String> = emptySet()
) {
    val centre = projection.centre
    val radius = projection.radius
    val light = centre + Offset(-radius * 0.38f, -radius * 0.42f)
    // halo de l'atmosphère, puis la mer
    drawCircle(
        Brush.radialGradient(
            0.82f to GorGold.copy(alpha = 0.34f), 1f to Color.Transparent, center = centre, radius = radius * 1.18f
        ),
        radius * 1.18f, centre
    )
    drawCircle(Brush.radialGradient(listOf(SEA_LIT, SEA_SHADE), light, radius * 1.7f), radius, centre)

    paths.land.reset()
    paths.gold.reset()
    paths.selected.reset()
    paths.wrong.reset()
    for (shape in shapes.values) {
        val path = when (shape.key) {
            in selected -> paths.selected
            in wrong -> paths.wrong
            in gold -> paths.gold
            else -> paths.land
        }
        for (ring in shape.rings) projection.addRing(path, ring)
    }
    val edge = Stroke(max(0.6f, radius * 0.004f), join = StrokeJoin.Round)
    drawPath(paths.land, LAND)
    drawPath(paths.land, LAND_EDGE, style = edge)
    val dimmed = selected.isNotEmpty() || pins.isNotEmpty()
    drawPath(paths.gold, if (dimmed) GOLD_DEEP.copy(alpha = 0.55f) else GorGold)
    drawPath(paths.gold, LAND_EDGE, style = edge)
    if (wrong.isNotEmpty()) {
        drawPath(paths.wrong, Color(0xFFA8324C))
        drawPath(paths.wrong, Color.White.copy(alpha = 0.6f), style = edge)
    }
    if (selected.isNotEmpty()) {
        drawPath(paths.selected, GOLD_LIT.copy(alpha = 0.35f), style = Stroke(radius * 0.05f, join = StrokeJoin.Round))
        drawPath(paths.selected, Brush.linearGradient(listOf(GOLD_LIT, GorGold), light, centre + Offset(radius * 0.5f, radius * 0.5f)))
        drawPath(paths.selected, Color.White.copy(alpha = 0.8f), style = edge)
    }
    // ombre du côté nuit et reflet du soleil : c'est eux qui donnent le volume
    drawCircle(
        Brush.radialGradient(
            0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.62f), center = light, radius = radius * 1.75f
        ),
        radius, centre
    )
    drawCircle(
        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.2f), Color.Transparent), light, radius * 0.6f),
        radius * 0.6f, light
    )
    drawCircle(GorGold.copy(alpha = 0.55f), radius, centre, style = Stroke(1.dp.toPx()))
    for (pin in pins) projection.point(pin)?.let { drawPin(it, max(3.dp.toPx(), min(7.dp.toPx(), radius * 0.07f))) }
}

/** Repère d'une région sans contour : un point d'or cerclé. */
private fun DrawScope.drawPin(at: Offset, size: Float) {
    drawCircle(GOLD_LIT.copy(alpha = 0.28f), size * 2f, at)
    drawCircle(GOLD_LIT, size * 1.45f, at, style = Stroke(size * 0.28f))
    drawCircle(Color(0xFF7A2036), size * 0.85f, at)
    drawCircle(Color.White, size * 0.3f, at - Offset(size * 0.22f, size * 0.22f))
}

/** Ciel étoilé derrière le globe. */
private fun DrawScope.drawSky() {
    drawRect(Brush.verticalGradient(listOf(NIGHT, Color(0xFF16281F))))
    for (i in 1..46) {
        fun scatter(k: Float) = sin(i * k).let { v -> abs(v * 4357.13f).let { it - floor(it) } }
        drawCircle(
            Color.White.copy(alpha = 0.12f + 0.45f * scatter(3.7f)),
            (0.4f + 0.7f * scatter(9.1f)).dp.toPx(),
            Offset(scatter(12.9f) * size.width, scatter(78.2f) * size.height)
        )
    }
}

/**
 * Globe des pays d'origine : les pays qui donnent des gemmes sont en or. Il
 * tourne doucement, se fait tourner au doigt, et toucher un pays d'or l'ouvre.
 */
@Composable
fun SpinningGlobe(labels: List<String>, onLabelClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val shapes by rememberWorld()
    val motion = LocalMotion3D.current
    // Un pays et l'une de ses régions partagent un contour : c'est le pays qui s'ouvre.
    val byKey = remember(labels) {
        labels.mapNotNull { label -> OriginPlaces.of(label)?.takeIf { it.pin == null }?.key?.let { it to label } }.toMap()
    }
    val open by rememberUpdatedState(onLabelClick)
    val paths = remember { GlobePaths() }
    var longitude by remember { mutableFloatStateOf(20f) }
    var held by remember { mutableStateOf(false) }

    if (motion && !CaptureMode.active) {
        LaunchedEffect(Unit) {
            var last = 0L
            while (true) withFrameNanos { now ->
                // une image sur deux suffit à cette vitesse, et ménage la batterie
                if (last == 0L) last = now
                if (now - last >= 30_000_000L) {
                    if (!held) longitude -= SPIN_DEGREES_PER_SECOND * min((now - last) / 1e9f, 0.1f)
                    last = now
                }
            }
        }
    }
    fun projection(size: Size) =
        Projection(GeoPoint(longitude, RESTING_LATITUDE), Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.45f)

    val drag = rememberDraggableState { delta -> longitude -= delta * 0.22f }
    Canvas(
        modifier
            .clipToBounds()
            .draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                onDragStarted = { held = true },
                onDragStopped = { velocity ->
                    var previous = 0f
                    AnimationState(0f, velocity * 0.22f).animateDecay(exponentialDecay(frictionMultiplier = 1.6f)) {
                        longitude -= value - previous
                        previous = value
                    }
                    held = false
                }
            )
            .pointerInput(shapes, byKey) {
                detectTapGestures { at ->
                    projection(size.toSize())
                        .countryAt(at, shapes.values.filter { it.key in byKey }, 18.dp.toPx())
                        ?.let { open(byKey.getValue(it.key)) }
                }
            }
    ) {
        if (size.minDimension <= 0f) return@Canvas
        drawSky()
        drawGlobe(projection(size), shapes, byKey.keys, emptySet(), emptyList(), paths)
    }
}

/**
 * Globe d'en-tête : il pivote vers le pays affiché en suivant le doigt qui fait
 * défiler les pages. Les gisements du pays ([sitesOf]) y sont piqués ; toucher
 * un repère, ou choisir [site], rapproche la vue jusqu'à lui.
 */
@Composable
fun PagerGlobe(
    labels: List<String>,
    state: PagerState,
    modifier: Modifier = Modifier,
    site: MiningSite? = null,
    sitesOf: (Int) -> List<MiningSite> = { emptyList() },
    onSiteClick: (MiningSite) -> Unit = {}
) {
    val shapes by rememberWorld()
    val places = remember(labels) { labels.map { OriginPlaces.of(it) } }
    val gold = remember(places) { places.mapNotNull { it?.key }.toSet() }
    val paths = remember { GlobePaths() }
    val open by rememberUpdatedState(onSiteClick)
    val sites by rememberUpdatedState(sitesOf)
    // le dernier gisement choisi reste le point de départ du retour vers la vue du pays
    var lastSite by remember { mutableStateOf(site) }
    if (site != null) lastSite = site
    val focus = animateFloatAsState(
        if (site != null) 1f else 0f, if (LocalMotion3D.current) tween(700) else snap(), label = "gisement"
    )

    fun position() = (state.currentPage + state.currentPageOffsetFraction).coerceIn(0f, places.lastIndex.toFloat())
    fun projection(size: Size): Projection {
        val position = position()
        val from = floor(position).toInt()
        val to = min(from + 1, places.lastIndex)
        val t = position - from
        val (fromCentre, fromRadius) = places[from].framing(shapes)
        val (toCentre, toRadius) = places[to].framing(shapes)
        fun zoom(radius: Float) = (13f / radius).coerceIn(1f, 2.4f)
        // le globe recule un peu au milieu du trajet, puis se rapproche du pays suivant
        val zoom = (zoom(fromRadius) * (1 - t) + zoom(toRadius) * t) * (1f - 0.22f * sin(t * PI.toFloat()))
        val centre = fromCentre.towards(toCentre, t)
        val near = lastSite?.point?.let { centre.towards(it, focus.value) } ?: centre
        return Projection(near, Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.46f * zoom * (1f + 1.1f * focus.value))
    }

    Canvas(
        modifier.clipToBounds().pointerInput(shapes, places) {
            detectTapGestures { at ->
                if (places.isEmpty()) return@detectTapGestures
                val view = projection(size.toSize())
                sites(state.currentPage)
                    .mapNotNull { s -> view.point(s.point)?.let { s to (it - at).getDistance() } }
                    .minByOrNull { it.second }
                    ?.takeIf { it.second < 22.dp.toPx() }
                    ?.let { open(it.first) }
            }
        }
    ) {
        drawSky()
        if (places.isEmpty() || size.minDimension <= 0f) return@Canvas
        val shown = places[position().roundToInt()]
        val view = projection(size)
        drawGlobe(view, shapes, gold, setOfNotNull(shown?.key), listOfNotNull(shown?.pin), paths)
        // les gisements n'apparaissent qu'une fois le globe arrivé sur leur pays
        val settled = 1f - (abs(state.currentPageOffsetFraction) * 5f).coerceIn(0f, 1f)
        if (settled > 0f) {
            for (s in sites(state.currentPage)) view.point(s.point)?.let { drawSite(it, s === site, settled) }
        }
    }
}

/** Petit repère de gisement, plus grand s'il est choisi. */
private fun DrawScope.drawSite(at: Offset, chosen: Boolean, alpha: Float) {
    val r = (if (chosen) 5.5f else 3.2f).dp.toPx()
    if (chosen) drawCircle(GOLD_LIT, r * 2f, at, alpha * 0.35f)
    drawCircle(Color(0xFF7A2036), r, at, alpha)
    drawCircle(Color.White, r, at, alpha, Stroke(1.2.dp.toPx()))
}

/** Ce que montre un globe qu'on tient en main : point de face et grossissement. */
private class HeldGlobe(start: GeoPoint) {
    var view by mutableStateOf(start)
    var zoom by mutableFloatStateOf(1f)

    fun projection(size: Size) =
        Projection(view, Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.46f * zoom)

    suspend fun flyTo(to: GeoPoint, toZoom: Float, motion: Boolean) {
        val from = view
        val fromZoom = zoom
        fun place(t: Float) {
            view = from.towards(to, t)
            zoom = fromZoom + (toZoom - fromZoom) * t
        }
        if (motion) Animatable(0f).animateTo(1f, tween(900)) { place(value) } else place(1f)
    }
}

/** Le globe tourne dans tous les sens sous un doigt et grossit sous deux. */
private fun Modifier.turnAndZoom(globe: HeldGlobe, maxZoom: Float) = pointerInput(globe) {
    detectTransformGestures { _, pan, pinch, _ ->
        globe.zoom = (globe.zoom * pinch).coerceIn(1f, maxZoom)
        // le point sous le doigt suit le doigt
        val degrees = 180f / PI.toFloat() / (min(size.width, size.height) * 0.46f * globe.zoom)
        var lon = globe.view.lon - pan.x * degrees
        if (lon > 180f) lon -= 360f
        if (lon < -180f) lon += 360f
        globe.view = GeoPoint(lon, (globe.view.lat + pan.y * degrees).coerceIn(-80f, 80f))
    }
}

/**
 * Globe du jeu : on le tourne dans tous les sens, on zoome à deux doigts, et
 * toucher un pays répond. [candidates] en or (l'indice), [right] en or vif,
 * [wrong] en grenat ; [target] ramène le globe sur la bonne réponse.
 */
@Composable
fun GuessGlobe(
    candidates: Set<String>,
    right: Set<String>,
    wrong: Set<String>,
    target: String?,
    onCountryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes by rememberWorld()
    val motion = LocalMotion3D.current
    val answer by rememberUpdatedState(onCountryClick)
    val paths = remember { GlobePaths() }
    val globe = remember { HeldGlobe(GeoPoint(20f, RESTING_LATITUDE)) }

    LaunchedEffect(target, shapes) {
        if (shapes.isEmpty()) return@LaunchedEffect
        // entre deux questions, le globe reprend du recul sans changer de face
        val shape = target?.let { shapes[it] }
        globe.flyTo(shape?.centre ?: globe.view, shape?.let { (13f / it.radius).coerceIn(1f, 2.2f) } ?: 1f, motion)
    }

    Canvas(
        modifier
            .clipToBounds()
            .turnAndZoom(globe, 5f)
            .pointerInput(shapes) {
                detectTapGestures { at ->
                    globe.projection(size.toSize()).countryAt(at, shapes.values, 14.dp.toPx())?.let { answer(it.key) }
                }
            }
    ) {
        if (size.minDimension <= 0f) return@Canvas
        drawSky()
        drawGlobe(globe.projection(size), shapes, candidates - right, right, emptyList(), paths, wrong)
    }
}

/** En dessous, une recherche a assez trié les lieux pour que le globe aille les montrer. */
private const val FEW_PLACES = 60

private fun FloatArray.sumOfSquares() = fold(0f) { sum, v -> sum + v * v }

/** Couleur du repère de chaque genre de lieu, la même sur le globe et dans la liste. */
val PlaceKind.tint: Color
    get() = when (this) {
        PlaceKind.MINE -> Color(0xFFD9415F)
        PlaceKind.CUTTING -> Color(0xFFF2C14E)
        PlaceKind.LABORATORY -> Color(0xFF5BB8F0)
    }

/**
 * Globe des lieux : mines, centres de taille et laboratoires. Il se tourne au
 * doigt et grossit à deux doigts ; toucher un repère choisit le lieu, et le
 * globe vole jusqu'au lieu [chosen], ici ou dans la liste.
 */
@Composable
fun PlacesGlobe(places: List<WorldPlace>, chosen: WorldPlace?, onPlaceClick: (WorldPlace) -> Unit, modifier: Modifier = Modifier) {
    val shapes by rememberWorld()
    val motion = LocalMotion3D.current
    val open by rememberUpdatedState(onPlaceClick)
    val paths = remember { GlobePaths() }
    val globe = remember { HeldGlobe(GeoPoint(40f, 18f)) }
    val pins = remember(places) { places.map { it to it.point.vector() } }
    val gold = remember(places) { places.mapNotNull { OriginPlaces.of(it.country)?.key }.toSet() }
    val home = remember(chosen) { setOfNotNull(chosen?.let { OriginPlaces.of(it.country)?.key }) }

    LaunchedEffect(chosen, places) {
        if (chosen != null) {
            globe.flyTo(chosen.point, max(globe.zoom, 3f), motion)
        } else if (places.size in 1..FEW_PLACES) {
            // peu de résultats : le globe les cadre, ou montre la face qui en a le plus s'ils sont dispersés
            val centre = pins.map { it.second }.reduce { a, b -> FloatArray(3) { a[it] + b[it] } }
            val length = sqrt(centre.sumOfSquares())
            if (length < 1e-3f) return@LaunchedEffect
            val nearest = pins.minOf { (_, v) -> (0..2).sumOf { (v[it] * centre[it] / length).toDouble() } }.coerceIn(-1.0, 1.0)
            val spread = (acos(nearest) * 180 / PI).toFloat()
            val view = GeoPoint(
                (atan2(centre[1], centre[0]) * 180 / PI).toFloat(), (asin((centre[2] / length).coerceIn(-1f, 1f)) * 180 / PI).toFloat()
            )
            globe.flyTo(view, (45f / max(spread, 1f)).coerceIn(1f, 3f), motion)
        }
    }

    Canvas(
        modifier
            .clipToBounds()
            .turnAndZoom(globe, 9f)
            .pointerInput(pins) {
                detectTapGestures { at ->
                    val projection = globe.projection(size.toSize())
                    pins.mapNotNull { (place, vector) -> projection.point(vector)?.let { place to (it - at).getDistance() } }
                        .minByOrNull { it.second }
                        ?.takeIf { it.second < 24.dp.toPx() }
                        ?.let { open(it.first) }
                }
            }
    ) {
        if (size.minDimension <= 0f) return@Canvas
        drawSky()
        val projection = globe.projection(size)
        drawGlobe(projection, shapes, gold, home, emptyList(), paths)
        // vus de loin les repères sont fins ; ils grossissent un peu quand on s'approche
        val r = (2.1f + 0.35f * min(globe.zoom, 6f)).dp.toPx()
        for ((place, vector) in pins) if (place !== chosen) projection.point(vector)?.let { drawPlaceMark(place.kind, it, r) }
        if (chosen != null) projection.point(chosen.point)?.let {
            drawCircle(Color.White.copy(alpha = 0.35f), r * 3f, it)
            drawPlaceMark(chosen.kind, it, r * 1.8f)
        }
    }
}

/** Repère d'un lieu : rond pour une mine, losange pour la taille, carré pour un laboratoire (la forme double la couleur). */
fun DrawScope.drawPlaceMark(kind: PlaceKind, at: Offset, r: Float) {
    val rim = Color(0xFF14231D)
    when (kind) {
        PlaceKind.MINE -> {
            drawCircle(rim, r * 1.3f, at)
            drawCircle(kind.tint, r, at)
        }
        else -> rotate(if (kind == PlaceKind.CUTTING) 45f else 0f, at) {
            val outer = r * 1.2f
            val inner = r * 0.92f
            drawRect(rim, at - Offset(outer, outer), Size(outer * 2, outer * 2))
            drawRect(kind.tint, at - Offset(inner, inner), Size(inner * 2, inner * 2))
        }
    }
}

private fun OriginPlace?.framing(shapes: Map<String, CountryShape>): Pair<GeoPoint, Float> {
    if (this != null && pin != null) return pin to radius
    val shape = this?.key?.let { shapes[it] } ?: return GeoPoint(20f, RESTING_LATITUDE) to 60f
    return shape.centre to shape.radius
}

/** Médaillon d'un pays : sa silhouette en or, ou un petit globe avec un repère pour une région sans contour. */
@Composable
fun CountryMedallion(label: String, size: Dp, modifier: Modifier = Modifier) {
    val shapes by rememberWorld()
    val place = remember(label) { OriginPlaces.of(label) }
    val paths = remember { GlobePaths() }
    Canvas(modifier.size(size).clip(CircleShape)) {
        val side = this.size.minDimension
        val shape = place?.key?.let { shapes[it] }
        if (shape == null) {
            val (view, _) = place.framing(shapes)
            drawRect(NIGHT)
            drawGlobe(Projection(view, center, side * 0.5f), shapes, emptySet(), emptySet(), listOfNotNull(place?.pin), paths)
            return@Canvas
        }
        drawRect(Brush.radialGradient(listOf(Color(0xFF2F5145), NIGHT), center - Offset(side * 0.15f, side * 0.2f), side * 0.7f))
        val scale = side * 0.38f / sin(shape.radius.coerceIn(0.5f, 60f) * PI.toFloat() / 180f)
        val projection = Projection(shape.centre, center, scale)
        val path = paths.selected.apply { reset() }
        for (ring in shape.rings) projection.addRing(path, ring)
        drawPath(path, Brush.linearGradient(listOf(GOLD_LIT, GorGold, GOLD_DEEP), Offset.Zero, Offset(side, side)))
        drawPath(path, GOLD_LIT, style = Stroke(0.7.dp.toPx(), join = StrokeJoin.Round))
        place?.pin?.let { pin -> projection.point(pin)?.let { drawPin(it, side * 0.075f) } }
        drawCircle(GorGold, side / 2f - 0.6.dp.toPx(), style = Stroke(1.2.dp.toPx()))
    }
}

@Volatile
private var world: Map<String, CountryShape>? = null

private fun loadWorld(context: Context): Map<String, CountryShape> = world ?: runCatching {
    WorldOutlines.parse(context.assets.open("world/outlines.txt").bufferedReader().use { it.readText() })
}.getOrDefault(emptyMap()).also { world = it }

/** Contours lus une seule fois, hors du fil d'affichage. */
@Composable
private fun rememberWorld(): State<Map<String, CountryShape>> {
    val context = LocalContext.current
    val state = remember { mutableStateOf((if (CaptureMode.active) loadWorld(context) else world).orEmpty()) }
    LaunchedEffect(Unit) {
        if (state.value.isEmpty()) state.value = withContext(Dispatchers.IO) { loadWorld(context) }
    }
    return state
}
