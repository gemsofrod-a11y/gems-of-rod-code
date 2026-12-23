package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.data.ArticleSceneTexts
import fr.gemsofrod.encyclopedie.scene.ArticleScene
import fr.gemsofrod.encyclopedie.scene.Ink
import fr.gemsofrod.encyclopedie.scene.SCENE_H
import fr.gemsofrod.encyclopedie.scene.SCENE_W
import fr.gemsofrod.encyclopedie.scene.ScenePath
import fr.gemsofrod.encyclopedie.scene.ScenePen
import fr.gemsofrod.encyclopedie.ui.CaptureMode
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import kotlin.math.min

private const val SECONDS_PER_STEP = 4.6f
private const val HOLD_AT_END = 0.45f // en étapes : le temps de voir la dernière image avant de reprendre
private const val FRAME_SECONDS = 1f / 31f

/**
 * Animation explicative d'un article : une scène dessinée, ses étapes et leur légende.
 * Elle joue seule quand elle est à l'écran ; toucher la met en pause, glisser le doigt
 * l'avance ou la rembobine, toucher une étape y va. Si les animations sont coupées,
 * elle montre la fin de chaque étape, à parcourir une à une.
 */
@Composable
fun ArticleAnimation(scene: ArticleScene, modifier: Modifier = Modifier) {
    val language = LocalConfiguration.current.locales[0].language
    val captions = ArticleSceneTexts.steps(scene.id, language)
    val (animationLabel, playLabel, pauseLabel, stepLabel) = ArticleSceneTexts.player(language)
    val motion = LocalMotion3D.current && !CaptureMode.active

    val time = rememberSaveable(scene.id) { mutableFloatStateOf(if (motion) 0f else END_OF_STEP) }
    var paused by rememberSaveable(scene.id) { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    var seen by remember { mutableStateOf(false) }
    val step by remember(scene) { derivedStateOf { time.floatValue.toInt().coerceIn(0, scene.steps - 1) } }

    if (motion && seen && !paused && !held) {
        LaunchedEffect(scene) {
            var last = 0L
            var pending = 0f
            while (true) {
                withFrameNanos { now ->
                    if (last != 0L) pending += min((now - last) / 1e9f, 0.1f)
                    last = now
                    // une trentaine d'images par seconde suffit, et ménage la batterie
                    if (pending >= FRAME_SECONDS) {
                        val next = time.floatValue + pending / SECONDS_PER_STEP
                        time.floatValue = if (next >= scene.steps + HOLD_AT_END) 0f else next
                        pending = 0f
                    }
                }
            }
        }
    }

    val gold = MaterialTheme.colorScheme.primary
    val rail = MaterialTheme.colorScheme.outlineVariant
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(SCENE_W / SCENE_H)
                .clip(RoundedCornerShape(12.dp))
                .onGloballyPositioned { c -> seen = c.boundsInWindow().height > c.size.height * 0.55f }
                .semantics {
                    contentDescription = animationLabel
                    if (motion) onClick(if (paused) playLabel else pauseLabel) { paused = !paused; true }
                }
                .pointerInput(scene, motion) {
                    detectHorizontalDragGestures(
                        onDragStart = { held = true },
                        onDragEnd = { held = false },
                        onDragCancel = { held = false }
                    ) { change, dx ->
                        change.consume()
                        time.floatValue = (time.floatValue.coerceAtMost(LAST * scene.steps) + dx / size.width * scene.steps).coerceIn(0f, LAST * scene.steps)
                    }
                }
                .pointerInput(scene, motion) { detectTapGestures { if (motion) paused = !paused } }
        ) {
            val path = remember { Path() }
            Canvas(Modifier.fillMaxSize()) {
                val t = time.floatValue.coerceIn(0f, scene.steps * LAST)
                scale(size.width / SCENE_W, size.height / SCENE_H, Offset.Zero) { scene.draw(ComposePen(this, path), t) }
            }
            if (motion && paused) {
                Box(
                    Modifier.align(Alignment.Center).size(56.dp).background(Color.Black.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp)) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(scene.steps) { k ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Tab) {
                            time.floatValue = if (motion && !paused) k.toFloat() else k + END_OF_STEP
                        }
                        .semantics { contentDescription = "$stepLabel ${k + 1}"; selected = step == k }
                        .drawBehind {
                            val h = 4.dp.toPx(); val top = Offset(0f, (size.height - h) / 2)
                            drawRoundRect(rail, top, Size(size.width, h), CornerRadius(h / 2))
                            val done = (time.floatValue - k).coerceIn(0f, 1f)
                            if (done > 0f) drawRoundRect(gold, top, Size(size.width * done, h), CornerRadius(h / 2))
                        }
                )
            }
        }
        // toutes les légendes occupent la même place : la page ne saute pas d'une étape à l'autre
        Box(Modifier.fillMaxWidth()) {
            captions.forEachIndexed { k, text ->
                val shown = k == step
                Row(
                    Modifier.alpha(if (shown) 1f else 0f).then(if (shown) Modifier else Modifier.clearAndSetSemantics { }),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${k + 1}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = gold)
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
}

private const val LAST = 0.9995f
private const val END_OF_STEP = 0.97f

/** Peint une scène avec Compose ; le même tracé Android sert à toutes les formes. */
private class ComposePen(private val scope: DrawScope, private val path: Path) : ScenePen {
    private fun load(from: ScenePath): Path {
        path.rewind()
        val p = from.pts
        var i = 0
        for (k in 0 until from.opCount) when (from.ops[k]) {
            ScenePath.MOVE -> { path.moveTo(p[i], p[i + 1]); i += 2 }
            ScenePath.LINE -> { path.lineTo(p[i], p[i + 1]); i += 2 }
            ScenePath.QUAD -> { path.quadraticBezierTo(p[i], p[i + 1], p[i + 2], p[i + 3]); i += 4 }
            ScenePath.CUBIC -> { path.cubicTo(p[i], p[i + 1], p[i + 2], p[i + 3], p[i + 4], p[i + 5]); i += 6 }
            else -> path.close()
        }
        return path
    }

    override fun fill(path: ScenePath, ink: Ink) = when (ink) {
        is Ink.Flat -> scope.drawPath(load(path), Color(ink.color))
        is Ink.Linear -> scope.drawPath(load(path), Brush.linearGradient(ink.colors.map { Color(it) }, Offset(ink.x0, ink.y0), Offset(ink.x1, ink.y1)))
        is Ink.Radial -> scope.drawPath(load(path), Brush.radialGradient(ink.colors.map { Color(it) }, Offset(ink.x, ink.y), ink.r))
    }

    override fun stroke(path: ScenePath, color: Int, width: Float) =
        scope.drawPath(load(path), Color(color), style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

    override fun disc(x: Float, y: Float, r: Float, color: Int) {
        if (r > 0f) scope.drawCircle(Color(color), r, Offset(x, y))
    }

    override fun clip(path: ScenePath, draw: () -> Unit) = scope.clipPath(load(path)) { draw() }
}
