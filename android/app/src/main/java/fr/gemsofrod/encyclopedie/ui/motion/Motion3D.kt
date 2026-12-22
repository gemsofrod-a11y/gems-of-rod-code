package fr.gemsofrod.encyclopedie.ui.motion

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.data.ThemeRepository
import kotlin.math.max
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

/**
 * Animations 3D autorisées ? Faux si elles sont coupées dans l'écran Thème ou
 * si « Supprimer les animations » est activé dans l'accessibilité du
 * téléphone : les écrans s'affichent alors à plat, directement en place.
 */
val LocalMotion3D = staticCompositionLocalOf { false }

@Composable
fun rememberMotion3D(): Boolean = ThemeRepository.animations3D && ValueAnimator.areAnimatorsEnabled()

private const val PRESS_TILT_DEGREES = 9f
private const val ENTRANCE_DEGREES = 42f
private const val EDGE_DEGREES = 24f
private const val ENTRANCE_MS = 460
private const val ENTRANCE_CASCADE_MS = 260

// Recul de la caméra : assez loin pour qu'une carte large garde une perspective douce.
private const val CAMERA_DISTANCE = 16f

/**
 * La carte s'enfonce du côté où le doigt appuie, un reflet suit le point
 * touché, puis elle revient en place avec un léger rebond.
 */
@Composable
fun Modifier.press3D(interactionSource: InteractionSource, shape: Shape): Modifier {
    if (!LocalMotion3D.current) return this
    val amount = remember { Animatable(0f) }
    var point by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    point = interaction.pressPosition
                    amount.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    // Un appui bref arrive presque en même temps que son relâchement :
                    // on laisse quand même le temps de voir la carte s'incliner.
                    if (amount.value < 0.7f) amount.animateTo(0.8f, tween(70))
                    amount.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                }
            }
        }
    }
    return this
        .graphicsLayer {
            val a = amount.value
            if (a != 0f && size.minDimension > 0f) {
                val dx = (point.x / size.width * 2f - 1f).coerceIn(-1f, 1f)
                val dy = (point.y / size.height * 2f - 1f).coerceIn(-1f, 1f)
                rotationY = dx * PRESS_TILT_DEGREES * a
                rotationX = -dy * PRESS_TILT_DEGREES * a
                val shrink = 1f - 0.025f * a
                scaleX = shrink
                scaleY = shrink
                cameraDistance = CAMERA_DISTANCE
            }
        }
        .drawWithContent {
            drawContent()
            val a = amount.value.coerceIn(0f, 1f)
            if (a > 0.01f) {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        center = point,
                        radius = max(size.width, size.height) * 0.6f
                    ),
                    alpha = a
                )
            }
        }
}

/**
 * Entrée en scène d'une carte : à l'ouverture de l'écran, les cartes se
 * redressent en cascade, de haut en bas ; ensuite, au défilement, elles
 * basculent vers l'arrière en passant les bords haut et bas de l'écran, comme
 * sur un tambour. L'entrée n'est jouée qu'une fois : un retour en arrière
 * retrouve l'écran en place.
 */
@Composable
fun Modifier.scroll3D(): Modifier {
    if (!LocalMotion3D.current) return this
    var played by rememberSaveable { mutableStateOf(false) }
    val entrance = remember { Animatable(if (played) 1f else 0f) }
    var top by remember { mutableFloatStateOf(Float.NaN) }
    var height by remember { mutableFloatStateOf(0f) }
    var viewport by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val barBottom = WindowInsets.statusBars.getTop(density) + with(density) { 64.dp.toPx() }
    LaunchedEffect(Unit) {
        if (played) return@LaunchedEffect
        val firstTop = snapshotFlow { top }.first { !it.isNaN() }
        val arrivesByScrolling = firstTop >= viewport * 0.97f || firstTop + height <= 0f
        played = true
        if (arrivesByScrolling) {
            entrance.snapTo(1f)
        } else {
            val delay = (firstTop / viewport.coerceAtLeast(1f)).coerceIn(0f, 1f) * ENTRANCE_CASCADE_MS
            entrance.animateTo(1f, tween(ENTRANCE_MS, delay.toInt(), FastOutSlowInEasing))
        }
    }
    return this
        .onGloballyPositioned { coordinates ->
            top = coordinates.positionInRoot().y
            height = coordinates.size.height.toFloat()
            viewport = coordinates.findRootCoordinates().size.height.toFloat()
        }
        .graphicsLayer {
            val hidden = 1f - entrance.value
            var tilt = -ENTRANCE_DEGREES * hidden
            if (!top.isNaN() && viewport > 0f && height < viewport * 0.4f) {
                val center = top + height / 2f
                val edge = 90.dp.toPx()
                val low = 1f - ((viewport - center) / edge).coerceIn(0f, 1f)
                // En haut, seulement quand la carte passe sous la barre de titre :
                // au repos, la première d'une liste reste bien à plat.
                val high = 1f - ((center - barBottom + 30.dp.toPx()) / 50.dp.toPx()).coerceIn(0f, 1f)
                tilt += (high - low) * EDGE_DEGREES
                val shrink = 1f - 0.06f * max(low, high)
                scaleX = shrink
                scaleY = shrink
            }
            if (hidden > 0f) {
                translationY = 44.dp.toPx() * hidden
                alpha = entrance.value
            }
            if (tilt != 0f) {
                rotationX = tilt
                cameraDistance = CAMERA_DISTANCE
            }
        }
}

/**
 * Passage d'une fiche à l'autre comme sur les faces d'un cube : la fiche qui
 * part et celle qui arrive pivotent autour de leur arête commune.
 */
@Composable
fun Modifier.cubePage(state: PagerState, page: Int): Modifier {
    if (!LocalMotion3D.current) return this
    return graphicsLayer {
        val offset = ((state.currentPage - page) + state.currentPageOffsetFraction).coerceIn(-1f, 1f)
        if (offset != 0f) {
            transformOrigin = TransformOrigin(if (offset < 0f) 0f else 1f, 0.5f)
            rotationY = -offset * 50f
            cameraDistance = 22f
            alpha = 1f - 0.35f * kotlin.math.abs(offset)
        }
    }
}

/** Retourne le contenu comme une carte à jouer chaque fois que [key] change. */
@Composable
fun Modifier.flipIn(key: Any?): Modifier {
    if (!LocalMotion3D.current) return this
    var shownKey by rememberSaveable { mutableStateOf<String?>(null) }
    val angle = remember(key) { Animatable(if (shownKey == key.toString()) 0f else 88f) }
    LaunchedEffect(key) {
        shownKey = key.toString()
        angle.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 220f))
    }
    return graphicsLayer {
        rotationY = angle.value
        cameraDistance = CAMERA_DISTANCE
        alpha = (1f - angle.value / 88f).coerceIn(0f, 1f).let { if (it > 0f) 0.3f + 0.7f * it else 0f }
    }
}

/** Carrousel horizontal : les éléments pivotent vers le fond en approchant des bords gauche et droit. */
@Composable
fun Modifier.carousel3D(): Modifier {
    if (!LocalMotion3D.current) return this
    var position by remember { mutableFloatStateOf(0f) }
    return this
        .onGloballyPositioned { coordinates ->
            val half = coordinates.findRootCoordinates().size.width / 2f
            if (half > 0f) position = (coordinates.positionInRoot().x + coordinates.size.width / 2f - half) / half
        }
        .graphicsLayer {
            // à plat tant que l'élément est vers le centre
            val away = (kotlin.math.abs(position) - 0.35f).coerceIn(0f, 1f)
            if (away > 0f) {
                rotationY = (if (position < 0f) -1f else 1f) * away * 34f
                val shrink = 1f - 0.1f * away
                scaleX = shrink
                scaleY = shrink
                cameraDistance = CAMERA_DISTANCE
            }
        }
}
