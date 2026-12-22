package fr.gemsofrod.encyclopedie.ui.components

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.ui.CaptureMode
import fr.gemsofrod.encyclopedie.ui.PhotoCache
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// Planche de 45 images d'un brillant rond qui tourne d'un huitième de tour
// (la pierre a huit symétries : la rotation se reboucle sans raccord). Images
// calculées par le moteur de lancer de rayons de l'atelier de facettage
// (FacetRenderer), en gris : la couleur est appliquée à l'affichage.
private const val SHEET_COLUMNS = 9
private const val SHEET_ROWS = 5
private const val FRAMES = SHEET_COLUMNS * SHEET_ROWS
private const val LOOP_DEGREES = 45f

private const val SPIN_DEGREES_PER_SECOND = 22f

/**
 * Pierre taillée en 3D, de la couleur [category]. Elle tourne d'elle-même si
 * [spinning], suit l'inclinaison du téléphone ([tilt]) et, si [draggable], se
 * fait tourner au doigt. [phase] décale l'angle de départ, pour que plusieurs
 * pierres côte à côte ne scintillent pas toutes au même rythme.
 */
@Composable
fun RotatingGem(
    category: GemColorCategory,
    modifier: Modifier = Modifier,
    spinning: Boolean = false,
    draggable: Boolean = false,
    phase: Float = 0f,
    tilt: State<Offset>? = null
) {
    val motion = LocalMotion3D.current
    val sheet = rememberGemSheet()
    val filter = remember(category) { gemColorFilter(category) }
    var angle by remember { mutableFloatStateOf(phase) }
    var held by remember { mutableStateOf(false) }

    if (motion && spinning && !CaptureMode.active) {
        LaunchedEffect(Unit) {
            var last = 0L
            var pending = 0f
            while (true) {
                withFrameNanos { now ->
                    // Un long arrêt (écran éteint) ne doit pas faire sauter la pierre.
                    val seconds = if (last == 0L) 0f else min((now - last) / 1e9f, 0.1f)
                    if (!held) pending += SPIN_DEGREES_PER_SECOND * seconds
                    // Une image de la planche par degré : inutile de redessiner entre deux.
                    if (pending >= 1f) {
                        angle += pending
                        pending = 0f
                    }
                    last = now
                }
            }
        }
    }
    val dragState = rememberDraggableState { delta -> angle += delta * 0.35f }
    val drag = if (draggable && motion) {
        Modifier.draggable(
            state = dragState,
            orientation = Orientation.Horizontal,
            onDragStarted = { held = true },
            onDragStopped = { velocity ->
                var previous = 0f
                AnimationState(0f, velocity * 0.35f).animateDecay(exponentialDecay(frictionMultiplier = 1.4f)) {
                    angle += value - previous
                    previous = value
                }
                held = false
            }
        )
    } else {
        Modifier
    }

    Canvas(
        modifier
            .then(drag)
            .graphicsLayer {
                val lean = tilt?.value ?: Offset.Zero
                rotationY = lean.x * 16f
                rotationX = -lean.y * 16f
                cameraDistance = 14f
            }
    ) {
        val image = sheet.value ?: return@Canvas
        val lean = tilt?.value ?: Offset.Zero
        drawGem(image, angle + (lean.x + lean.y) * 14f, filter, category)
    }
}

private fun DrawScope.drawGem(sheet: ImageBitmap, angle: Float, filter: ColorFilter, category: GemColorCategory) {
    val side = min(size.width, size.height)
    val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
    val turn = angle / LOOP_DEGREES
    val frame = ((turn - floor(turn)) * FRAMES).toInt().coerceIn(0, FRAMES - 1)
    val cell = IntSize(sheet.width / SHEET_COLUMNS, sheet.height / SHEET_ROWS)
    val area = Rect(origin, Size(side, side))
    fun stone() = drawImage(
        image = sheet,
        srcOffset = IntOffset(frame % SHEET_COLUMNS * cell.width, frame / SHEET_COLUMNS * cell.height),
        srcSize = cell,
        dstOffset = IntOffset(origin.x.roundToInt(), origin.y.roundToInt()),
        dstSize = IntSize(side.roundToInt(), side.roundToInt()),
        colorFilter = filter,
        filterQuality = FilterQuality.Medium
    )
    if (category == GemColorCategory.MULTICOLORE) {
        // Une tourmaline arc-en-ciel : les couleurs tournent avec la pierre, sans déborder de sa silhouette.
        drawIntoCanvas { canvas ->
            canvas.saveLayer(area, Paint())
            stone()
            drawRect(
                Brush.sweepGradient(RAINBOW, area.center),
                topLeft = area.topLeft,
                size = area.size,
                blendMode = BlendMode.Modulate
            )
            canvas.restore()
        }
    } else {
        stone()
    }
    SPARKLES.forEachIndexed { i, (x, y, reach) ->
        // chaque éclat s'allume brièvement, à un angle différent
        val pulse = sin((angle * 3f + i * 137f) * PI.toFloat() / 180f)
        val light = max(0f, (pulse - 0.82f) / 0.18f)
        if (light > 0f) {
            drawSparkle(origin + Offset(x * side, y * side), side * reach * (0.6f + 0.4f * light), light)
        }
    }
}

/** Éclat à quatre branches, comme une lampe reflétée par une arête. */
private fun DrawScope.drawSparkle(center: Offset, reach: Float, light: Float) {
    val waist = reach * 0.09f
    val star = Path().apply {
        moveTo(center.x, center.y - reach)
        lineTo(center.x + waist, center.y - waist)
        lineTo(center.x + reach, center.y)
        lineTo(center.x + waist, center.y + waist)
        lineTo(center.x, center.y + reach)
        lineTo(center.x - waist, center.y + waist)
        lineTo(center.x - reach, center.y)
        lineTo(center.x - waist, center.y - waist)
        close()
    }
    drawCircle(
        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.5f * light), Color.Transparent), center, reach * 0.7f),
        radius = reach * 0.7f,
        center = center
    )
    drawPath(star, Color.White.copy(alpha = light))
}

/** Position (fraction du côté) et taille des éclats. */
private val SPARKLES = listOf(Triple(0.3f, 0.28f, 0.1f), Triple(0.71f, 0.36f, 0.13f), Triple(0.42f, 0.68f, 0.08f))

private val RAINBOW = listOf(
    Color(0xFFFF7A8A), Color(0xFFFFC46B), Color(0xFFF3F07A), Color(0xFF7BE8A0),
    Color(0xFF74C8FF), Color(0xFFB79BFF), Color(0xFFFF8AD0), Color(0xFFFF7A8A)
)

/**
 * Passe de l'image grise à la couleur de la pierre : les parties sombres
 * prennent la couleur très foncée, les éclats une version claire et vive.
 */
internal fun gemColorFilter(category: GemColorCategory): ColorFilter {
    val (shade, light) = when (category) {
        GemColorCategory.INCOLORE -> Color(0xFF0D1217) to Triple(1.45f, 1.5f, 1.55f)
        GemColorCategory.MULTICOLORE -> Color(0xFF14101A) to Triple(1.4f, 1.4f, 1.4f)
        GemColorCategory.NOIR -> Color(0xFF08080A) to Triple(0.42f, 0.42f, 0.46f)
        else -> {
            val c = category.swatch
            val gain = 1.12f / maxOf(c.red, c.green, c.blue)
            fun lit(v: Float) = v * gain * 0.86f + 0.14f
            // un brun trop éclairci vire à l'orange : il garde sa profondeur
            val depth = if (category == GemColorCategory.BRUN) 0.72f else 1f
            Color(c.red * 0.12f, c.green * 0.12f, c.blue * 0.12f) to
                Triple(lit(c.red) * depth, lit(c.green) * depth, lit(c.blue) * depth)
        }
    }
    fun row(gain: Float, base: Float) = floatArrayOf(gain * 0.3f, gain * 0.59f, gain * 0.11f, 0f, base * 255f)
    return ColorFilter.colorMatrix(
        ColorMatrix(
            row(light.first, shade.red) + row(light.second, shade.green) + row(light.third, shade.blue) +
                floatArrayOf(0f, 0f, 0f, 1f, 0f)
        )
    )
}

/** Planche décodée une seule fois, partagée par toutes les pierres affichées. */
@Composable
private fun rememberGemSheet(): State<ImageBitmap?> {
    val context = LocalContext.current
    val state = remember {
        mutableStateOf(
            (if (CaptureMode.active) loadGemSheet(context) else PhotoCache.gemSheet)?.asImageBitmap()
        )
    }
    LaunchedEffect(Unit) {
        if (state.value == null) state.value = withContext(Dispatchers.IO) { loadGemSheet(context) }?.asImageBitmap()
    }
    return state
}

/** Première image de la planche : la pierre de face, en gris (à teinter par [gemColorFilter]). */
internal fun frontGem(context: Context): Bitmap? = loadGemSheet(context)?.let {
    Bitmap.createBitmap(it, 0, 0, it.width / SHEET_COLUMNS, it.height / SHEET_ROWS)
}

private fun loadGemSheet(context: Context) = PhotoCache.gemSheet ?: synchronized(PhotoCache) {
    PhotoCache.gemSheet ?: runCatching {
        val lowMemory = (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
        BitmapFactory.decodeResource(
            context.resources,
            R.drawable.gem3d_rotation,
            BitmapFactory.Options().apply { if (lowMemory) inSampleSize = 2 }
        )
    }.getOrNull()?.also { PhotoCache.gemSheet = it }
}
