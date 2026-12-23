package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.data.ColorZones
import fr.gemsofrod.encyclopedie.data.FacetStone
import fr.gemsofrod.encyclopedie.data.StoneColor
import fr.gemsofrod.encyclopedie.data.Vec3
import fr.gemsofrod.encyclopedie.data.ZoneField
import fr.gemsofrod.encyclopedie.data.ZoneLayout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

/**
 * Plan des couleurs de la pierre, vu de dessus (ou de profil pour les couches), piloté au
 * doigt : on glisse une limite pour la déplacer, on tourne autour de la pierre pour changer
 * le sens des bandes, on touche une couleur pour la choisir ([onSelect]).
 */
@Composable
fun FacetZoneMap(
    stone: FacetStone, zones: ColorZones, colors: List<StoneColor>, selected: Int, accent: Color,
    onZones: (ColorZones) -> Unit, onSelect: (Int) -> Unit, modifier: Modifier = Modifier
) {
    val side = zones.layout == ZoneLayout.LAYERS
    val shape = remember(stone, side) { projected(stone, side) }
    val now by rememberUpdatedState(zones)
    val change by rememberUpdatedState(onZones)
    val select by rememberUpdatedState(onSelect)
    val slop = LocalViewConfiguration.current.touchSlop
    // étendue de la pierre dans le sens des couleurs, la même que ZoneField
    val extent = remember(shape, zones.layout, zones.angleDeg) { shape.extent(zones) }

    Spacer(
        modifier.fillMaxWidth().height(210.dp).pointerInput(stone, side) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val c = Offset(size.width / 2f, size.height / 2f)
                val scale = min(size.width, size.height) * FILL / shape.reach
                fun position(at: Offset): Double {
                    val z = now; val v = (at - c) / scale
                    val raw = if (z.layout == ZoneLayout.CORE) hypot(v.x, v.y).toDouble() else dirOf(z).let { v.x * it.x + v.y * it.y }.toDouble()
                    return raw / shape.extent(z)
                }
                val start = position(down.position)
                val near = now.cuts.indices.minBy { abs(now.cuts[it] - start) }
                val inside = (down.position - c).getDistance() < scale * shape.reach * 1.02f
                val grab = inside && abs(now.cuts[near] - start) * shape.extent(now) * scale < 26.dp.toPx()
                val turn = !grab && now.layout == ZoneLayout.BANDS
                val offset = now.cuts[near] - start
                fun angle(at: Offset) = atan2((at - c).y, (at - c).x) * 180 / PI
                val angle0 = now.angleDeg - angle(down.position)
                var moved = false
                var last = down
                last.consume()
                while (true) {
                    val e = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: break
                    last = e; e.consume()
                    if (!moved && (e.position - down.position).getDistance() < slop) continue
                    moved = true
                    if (grab) change(now.withCut(near, position(e.position) + offset))
                    else if (turn) change(now.copy(angleDeg = snapped(angle0 + angle(e.position))))
                }
                if (!moved && inside) select(now.cuts.count { position(last.position) > it })
            }
        }.drawWithCache {
            val c = size.center
            val scale = size.minDimension * FILL / shape.reach
            val dir = dirOf(zones)
            val reachPx = extent.toFloat() * scale
            fun at(v: Offset) = c + v * scale

            // dégradé des zones, avec la vraie largeur de passage
            val stops = Array(25) { k ->
                val t = k / 24f
                val u = if (zones.layout == ZoneLayout.CORE) t.toDouble() else t * 2.0 - 1
                var color = colors[0].toColor()
                zones.cuts.forEachIndexed { i, cut -> color = lerp(color, colors[i + 1].toColor(), ((u - cut) / zones.width + 0.5).coerceIn(0.0, 1.0).toFloat()) }
                t to color
            }
            val brush = if (zones.layout == ZoneLayout.CORE) Brush.radialGradient(*stops, center = c, radius = reachPx)
            else Brush.linearGradient(*stops, start = c - dir * reachPx, end = c + dir * reachPx)
            // La pierre est peinte par le processeur dans une image, refaite seulement quand les couleurs changent :
            // rien de lourd n'est laissé à la carte graphique, déjà occupée par la pierre en 3D.
            // Toutes les facettes dans un seul tracé : un dégradé, un trait
            val outline = Path().apply {
                shape.faces.forEach { f -> f.forEachIndexed { i, p -> val q = at(p); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) }; close() }
            }
            val picture = ImageBitmap(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
            CanvasDrawScope().draw(this, layoutDirection, Canvas(picture), size) {
                drawPath(outline, brush)
                drawPath(outline, brush, style = Stroke(1.5f))
                drawPath(outline, Color.Black.copy(alpha = 0.28f), style = Stroke(1.dp.toPx()))
            }

            onDrawBehind {
                drawImage(picture)
                // limites à glisser
                val thick = 2.dp.toPx()
                zones.cuts.forEach { cut ->
                    if (zones.layout == ZoneLayout.CORE) {
                        drawCircle(Color.Black.copy(alpha = 0.35f), cut.toFloat() * reachPx, c, style = Stroke(thick * 2))
                        drawCircle(Color.White, cut.toFloat() * reachPx, c, style = Stroke(thick))
                        knob(c + Offset(cut.toFloat() * reachPx, 0f), accent)
                    } else {
                        val m = c + dir * (cut.toFloat() * reachPx)
                        val across = Offset(-dir.y, dir.x) * (shape.reach * scale * 0.8f)
                        drawLine(Color.Black.copy(alpha = 0.35f), m - across, m + across, thick * 2, StrokeCap.Round)
                        drawLine(Color.White, m - across, m + across, thick, StrokeCap.Round)
                        knob(m, accent)
                    }
                }
                // couronne de rotation
                if (zones.layout == ZoneLayout.BANDS) {
                    val r = size.minDimension * 0.475f
                    drawCircle(accent.copy(alpha = 0.35f), r, c, style = Stroke(1.5.dp.toPx()))
                    knob(c + dir * r, accent)
                }
                // la couleur en cours de réglage
                val edges = listOf(if (zones.layout == ZoneLayout.CORE) 0.0 else -1.0) + zones.cuts + 1.0
                val mid = (((edges[selected] + edges[selected + 1]) / 2) * reachPx).toFloat()
                val spot = if (zones.layout == ZoneLayout.CORE) Offset(-mid, 0f).let { if (selected == 0) Offset.Zero else it } else dir * mid
                drawCircle(Color.Black.copy(alpha = 0.4f), 6.dp.toPx(), c + spot)
                drawCircle(Color.White, 4.dp.toPx(), c + spot)
            }
        }
    )
}

private const val FILL = 0.41f

private fun androidx.compose.ui.graphics.drawscope.DrawScope.knob(at: Offset, accent: Color) {
    drawCircle(Color.Black.copy(alpha = 0.35f), 10.dp.toPx(), at)
    drawCircle(accent, 9.dp.toPx(), at)
    drawCircle(Color.White, 9.dp.toPx(), at, style = Stroke(1.5.dp.toPx()))
}

/** Bandes d'aplomb quand on en est tout près : 0, 45, 90… */
private fun snapped(deg: Double): Double {
    val a = ((deg % 360) + 360) % 360
    val near = Math.round(a / 45) * 45.0
    return if (abs(a - near) < 4) near % 360 else a
}

private fun dirOf(z: ColorZones): Offset = ZoneField.axisOf(z).let { if (z.layout == ZoneLayout.LAYERS) Offset(0f, 1f) else Offset(it.x.toFloat(), it.z.toFloat()) }

private class Projected(val faces: List<List<Offset>>) {
    private val points = faces.flatten()
    val reach: Float = points.maxOfOrNull { it.getDistance() }?.coerceAtLeast(1e-3f) ?: 1f
    fun extent(z: ColorZones): Double =
        if (z.layout == ZoneLayout.CORE) reach.toDouble()
        else dirOf(z).let { d -> points.maxOfOrNull { abs(it.x * d.x + it.y * d.y) } ?: 1f }.toDouble().coerceAtLeast(1e-3)
}

/** Facettes visibles de dessus, ou de profil, centrées sur la pierre. */
private fun projected(stone: FacetStone, side: Boolean): Projected {
    val all = stone.faces.flatMap { it.points }
    if (all.isEmpty()) return Projected(emptyList())
    val c = Vec3((all.maxOf { it.x } + all.minOf { it.x }) / 2, (all.maxOf { it.y } + all.minOf { it.y }) / 2, (all.maxOf { it.z } + all.minOf { it.z }) / 2)
    return Projected(stone.faces.filter { f ->
        val g = f.points.fold(Vec3(0.0, 0.0, 0.0)) { a, p -> a + p } * (1.0 / f.points.size) - c
        val n = (f.points[1] - f.points[0]).cross(f.points[2] - f.points[0]).normalized().let { if (it dot g < 0) it * -1.0 else it }
        if (side) n.z > 1e-6 else n.y > 1e-6
    }.map { f -> f.points.map { p -> (p - c).let { if (side) Offset(it.x.toFloat(), -it.y.toFloat()) else Offset(it.x.toFloat(), it.z.toFloat()) } } })
}
