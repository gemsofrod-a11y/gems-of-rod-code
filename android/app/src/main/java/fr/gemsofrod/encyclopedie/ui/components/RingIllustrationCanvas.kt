package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import fr.gemsofrod.encyclopedie.data.RingConfiguration
import fr.gemsofrod.encyclopedie.data.RingCutShape
import fr.gemsofrod.encyclopedie.data.RingSertissage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Portée en mm que représente le diamètre extérieur du jonc dessiné — sert
 * d'ancrage pour convertir les dimensions en mm des pierres vers des pixels
 * à la même échelle relative que le jonc, quelle que soit la taille réelle
 * du canevas. */
private const val RING_OUTER_DIAMETER_MM = 22f

/**
 * Aperçu de la bague composée, vu de trois quarts : jonc (épaisseur liée au
 * grammage de métal) avec reflet, pierre centrale et pierres annexes
 * facettées sur les épaules, avec des sertissages qui suivent la forme et
 * l'orientation de chaque pierre. Un schéma pour valider la composition,
 * pas un rendu photoréaliste.
 */
@Composable
fun RingIllustrationCanvas(config: RingConfiguration, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(1.15f)) {
        drawRingPerspective(config)
    }
}

/** Positions des pierres annexes le long du jonc (angle depuis le sommet, en radians). */
internal fun sideStoneAngles(config: RingConfiguration, centralAlongBandMm: Float, ringRadiusMm: Float): List<Float> {
    val n = config.cote.nombre
    if (n <= 0) return emptyList()
    val side = config.cote.stone
    val gap = (centralAlongBandMm * 0.42f + side.widthMm.toFloat() * 0.75f) / ringRadiusMm
    val step = (side.widthMm.toFloat() * 1.15f) / ringRadiusMm * (0.8f + config.cote.espacement)
    return List(n) { i -> (gap + i * step).coerceAtMost(1.15f) }
}

/** Vue de trois quarts (celle du compositeur et de la vue de dessus de la simulation). */
internal fun DrawScope.drawRingPerspective(config: RingConfiguration) {
    val outerRx = min(size.width, size.height) * 0.40f
    val outerRy = outerRx * 0.46f
    val center = Offset(size.width / 2f, size.height / 2f + outerRy * 0.18f)
    val pxPerMm = (outerRx * 2f) / RING_OUTER_DIAMETER_MM

    val gramsT = (((config.gramsMetal - 1.0) / 14.0).coerceIn(0.0, 1.0)).toFloat()
    val innerRx = outerRx * (0.85f - gramsT * 0.28f)
    val innerRy = outerRy * (0.70f - gramsT * 0.23f)
    val metalStart = config.metal.gradientStart
    val metalEnd = config.metal.gradientEnd

    drawBand(center, outerRx, outerRy, innerRx, innerRy, metalStart, metalEnd)

    val central = config.central
    val centralWidthPx = (central.widthMm * pxPerMm).toFloat()
    val centralHeightPx = (central.heightMm * pxPerMm).toFloat()
    val centralCenter = Offset(center.x, center.y - outerRy - centralHeightPx * 0.36f)

    if (config.cote.nombre > 0) {
        val cote = config.cote.stone
        val coteWidthPx = (cote.widthMm * pxPerMm).toFloat()
        val coteHeightPx = (cote.heightMm * pxPerMm).toFloat()
        val gapAngle = (centralWidthPx * 0.42f + coteWidthPx * 0.75f) / outerRx
        val stepAngle = (coteWidthPx * 1.15f) / outerRx * (0.8f + config.cote.espacement)
        for (sign in intArrayOf(-1, 1)) {
            for (i in 0 until config.cote.nombre) {
                val angle = (gapAngle + i * stepAngle).coerceAtMost(1.15f) * sign
                val stoneCenter = Offset(center.x + outerRx * sin(angle), center.y - outerRy * cos(angle))
                val rotation = angle * (180f / PI.toFloat()) + config.cote.orientationOffsetDeg
                val frame = StoneFrame(stoneCenter, coteWidthPx, coteHeightPx, rotation)
                drawFacetedStone(cote.cut, frame, cote.color)
                drawSettingOnStone(cote.sertissage, cote.cut, frame, metalStart, metalEnd)
            }
        }
    }

    val frame = StoneFrame(centralCenter, centralWidthPx, centralHeightPx, central.orientationDeg)
    drawFacetedStone(central.cut, frame, central.color)
    drawSettingOnStone(central.sertissage, central.cut, frame, metalStart, metalEnd)
}

/**
 * Aperçu isolé d'une seule taille de pierre, sans jonc ni sertissage —
 * utilisé par le quiz pour illustrer « Quelle est cette taille de
 * pierre ? ». Même rendu facetté que le configurateur, sur un fond neutre.
 */
@Composable
fun RingCutPreview(shape: RingCutShape, modifier: Modifier = Modifier) {
    val stoneColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(1.4f)) {
        // à ses vraies proportions : une ronde reste ronde, une marquise reste élancée
        val ratio = RingStoneGeometry.usualRatio(shape)
        val height = size.height * if (ratio > 1.3f) 0.86f else 0.72f
        val frame = StoneFrame(Offset(size.width / 2f, size.height / 2f), height / ratio, height, 0f)
        drawFacetedStone(shape, frame, stoneColor)
    }
}

/**
 * Aperçu isolé d'un type de sertissage, en pierres rondes, utilisé par le quiz
 * pour illustrer « Quel est ce type de sertissage ? ». Les sertis qui n'existent
 * qu'à plusieurs pierres (pavé, rail, barrette, grappe, bright-cut) sont montrés
 * à plusieurs, et ceux qui creusent le métal (ras, grain) dans une plaque :
 * dessinés autour d'une seule pierre, ils se confondaient avec un serti à griffes.
 */
@Composable
fun RingSertissagePreview(sertissage: RingSertissage, modifier: Modifier = Modifier) {
    val stoneColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(1.4f)) {
        val dark = Color(0xFF6E7378)
        val light = Color(0xFFD9DCDF)
        val c = Offset(size.width / 2f, size.height / 2f)
        val u = size.height

        fun stone(at: Offset, d: Float) = drawFacetedStone(RingCutShape.RONDE, StoneFrame(at, d, d, 0f), stoneColor)
        fun bead(at: Offset, r: Float) = drawMetalBead(at, r, dark, light)
        fun metal(w: Float, h: Float, corner: Float) {
            val brush = Brush.linearGradient(listOf(light, Color(0xFFA9AEB3), light), Offset(c.x - w / 2, c.y - h / 2), Offset(c.x + w / 2, c.y + h / 2))
            val topLeft = Offset(c.x - w / 2, c.y - h / 2)
            drawRoundRect(brush, topLeft, Size(w, h), CornerRadius(corner))
            drawRoundRect(dark, topLeft, Size(w, h), CornerRadius(corner), style = Stroke(u * 0.008f))
        }
        fun around(n: Int, radius: Float, startDeg: Float = -90f) = List(n) { i ->
            val a = (startDeg + 360f * i / n) * PI.toFloat() / 180f
            Offset(c.x + radius * cos(a), c.y + radius * sin(a))
        }

        when (sertissage) {
            RingSertissage.PAVE -> {
                // pierres serrées en quinconce, un grain partagé dans chaque creux
                val d = u * 0.25f
                metal(u * 0.98f, u * 0.92f, u * 0.12f)
                stone(c, d); around(6, d * 1.08f, 0f).forEach { stone(it, d) }
                around(6, d * 0.624f, 30f).forEach { bead(it, d * 0.10f) }
                around(6, d * 1.25f, 30f).forEach { bead(it, d * 0.10f) }
            }
            RingSertissage.RAIL -> {
                // file de pierres bord à bord, tenues entre deux rails continus
                val d = u * 0.42f
                for (i in -1..1) stone(Offset(c.x + i * d, c.y), d)
                for (sy in floatArrayOf(-1f, 1f)) {
                    val y = c.y + sy * d * 0.56f
                    drawLine(dark, Offset(c.x - d * 1.62f, y), Offset(c.x + d * 1.62f, y), u * 0.085f, StrokeCap.Round)
                    drawLine(light, Offset(c.x - d * 1.62f, y), Offset(c.x + d * 1.62f, y), u * 0.06f, StrokeCap.Round)
                }
            }
            RingSertissage.BARRETTE -> {
                // chaque pierre tenue entre deux barrettes, côtés ouverts
                val d = u * 0.38f
                for (i in -1..1) stone(Offset(c.x + i * d * 1.13f, c.y), d)
                for (i in 0..3) {
                    val x = c.x + (i - 1.5f) * d * 1.13f
                    drawLine(dark, Offset(x, c.y - d * 0.56f), Offset(x, c.y + d * 0.56f), u * 0.075f, StrokeCap.Round)
                    drawLine(light, Offset(x, c.y - d * 0.56f), Offset(x, c.y + d * 0.56f), u * 0.05f, StrokeCap.Round)
                }
            }
            RingSertissage.CLUSTER -> {
                // une pierre centrale entourée de petites : la grappe se lit comme une fleur
                val big = u * 0.36f
                val small = u * 0.215f
                val petals = around(8, (big + small) / 2f * 1.06f)
                petals.forEach { stone(it, small) }
                stone(c, big)
                around(8, big * 0.53f, -67.5f).forEach { bead(it, u * 0.018f) }
                around(8, (big + small) / 2f * 1.33f, -67.5f).forEach { bead(it, u * 0.018f) }
            }
            RingSertissage.RAS -> {
                // pierre noyée dans la plaque, au niveau du métal, sans rien qui dépasse
                val d = u * 0.52f
                metal(u * 1.15f, u * 0.86f, u * 0.14f)
                drawCircle(dark.copy(alpha = 0.55f), d * 0.54f, c)
                stone(c, d)
            }
            RingSertissage.GRAIN -> {
                // plaque, et quatre grains relevés du métal au bord de la pierre
                val d = u * 0.50f
                metal(u * 1.15f, u * 0.86f, u * 0.14f)
                drawCircle(dark.copy(alpha = 0.35f), d * 0.53f, c)
                stone(c, d)
                around(4, d * 0.52f, 45f).forEach { bead(it, u * 0.042f) }
            }
            RingSertissage.BRIGHT_CUT -> {
                // file de pierres dans un biseau poli miroir, taillé dans le métal
                val d = u * 0.32f
                metal(u * 1.3f, u * 0.72f, u * 0.05f)
                val w = d * 3.5f
                val h = d * 1.4f
                val iw = d * 3.12f
                val ih = d * 1.02f
                fun p(x: Float, y: Float) = Offset(c.x + x / 2, c.y + y / 2)
                fun bevel(color: Color, a: Offset, b: Offset, e: Offset, f: Offset) = drawPath(Path().apply {
                    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(e.x, e.y); lineTo(f.x, f.y); close()
                }, color)
                bevel(Color.White, p(-w, -h), p(w, -h), p(iw, -ih), p(-iw, -ih))
                bevel(Color(0xFF8B9197), p(-w, h), p(w, h), p(iw, ih), p(-iw, ih))
                bevel(Color(0xFFEDEFF1), p(-w, -h), p(-iw, -ih), p(-iw, ih), p(-w, h))
                bevel(Color(0xFFB4B9BE), p(w, -h), p(iw, -ih), p(iw, ih), p(w, h))
                bevel(Color(0xFF7B8187), p(-iw, -ih), p(iw, -ih), p(iw, ih), p(-iw, ih))
                for (i in -1..1) stone(Offset(c.x + i * d * 1.03f, c.y), d)
                for (i in 0..1) for (sy in floatArrayOf(-1f, 1f)) bead(Offset(c.x + (i - 0.5f) * d * 1.03f, c.y + sy * d * 0.38f), u * 0.024f)
            }
            RingSertissage.GRIFFES, RingSertissage.CLOS, RingSertissage.DEMI_CLOS -> {
                val d = u * 0.56f
                val frame = StoneFrame(c, d, d, 0f)
                drawFacetedStone(RingCutShape.RONDE, frame, stoneColor)
                drawSettingOnStone(sertissage, RingCutShape.RONDE, frame, dark, light)
            }
        }
    }
}

private fun DrawScope.drawBand(
    center: Offset,
    outerRx: Float,
    outerRy: Float,
    innerRx: Float,
    innerRy: Float,
    gradientStart: Color,
    gradientEnd: Color
) {
    val path = Path().apply {
        addOval(Rect(center.x - outerRx, center.y - outerRy, center.x + outerRx, center.y + outerRy))
        addOval(Rect(center.x - innerRx, center.y - innerRy, center.x + innerRx, center.y + innerRy))
        fillType = PathFillType.EvenOdd
    }
    val brush = Brush.linearGradient(
        colors = listOf(gradientStart, gradientEnd, gradientStart),
        start = Offset(center.x - outerRx, center.y - outerRy),
        end = Offset(center.x + outerRx, center.y + outerRy)
    )
    drawPath(path, brush)
    // reflet sur le dessus du jonc et ombre douce sur l'avant
    val midRx = (outerRx + innerRx) / 2f
    val midRy = (outerRy + innerRy) / 2f
    val bandW = outerRx - innerRx
    drawArc(
        color = Color.White.copy(alpha = 0.4f),
        startAngle = 194f, sweepAngle = 152f, useCenter = false,
        topLeft = Offset(center.x - midRx, center.y - midRy),
        size = Size(midRx * 2f, midRy * 2f),
        style = Stroke(width = bandW * 0.18f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color.Black.copy(alpha = 0.22f),
        startAngle = 6f, sweepAngle = 168f, useCenter = false,
        topLeft = Offset(center.x - outerRx, center.y - outerRy),
        size = Size(outerRx * 2f, outerRy * 2f),
        style = Stroke(width = bandW * 0.12f)
    )
}
