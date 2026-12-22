package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.data.BirthMonths
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val GLYPH = Color(0xFFFBEBC4)

/** Symbole au trait sur une grille de 24 × 24, et la couleur de son médaillon. */
private class Glyph(val color: Color, val path: String)

// Les douze signes, dessinés plutôt qu'écrits (♏ devient selon les téléphones
// un carré violet) ; la couleur est celle de l'élément : feu, terre, air, eau.
private val ZODIAC: Map<String, Glyph> = mapOf(
    "Bélier" to Glyph(Color(0xFF8E2F24), "M4.6 9.8 C3.2 5.2 6.4 3 9 4.4 C11.2 5.6 12 9 12 13 V21 M12 13 C12 9 12.8 5.6 15 4.4 C17.6 3 20.8 5.2 19.4 9.8"),
    "Taureau" to Glyph(Color(0xFF4C6B34), "M5 3 C6 7.6 8.8 9.4 12 9.4 C15.2 9.4 18 7.6 19 3 M17.8 15.2 A5.8 5.8 0 1 1 6.2 15.2 A5.8 5.8 0 1 1 17.8 15.2 Z"),
    "Gémeaux" to Glyph(Color(0xFF8A6A1F), "M4.5 3.8 C9 6.2 15 6.2 19.5 3.8 M4.5 20.2 C9 17.8 15 17.8 19.5 20.2 M8.8 5.4 V18.6 M15.2 5.4 V18.6"),
    "Cancer" to Glyph(Color(0xFF235B7C), "M10 9.4 A2.8 2.8 0 1 1 4.4 9.4 A2.8 2.8 0 1 1 10 9.4 Z M19.6 14.6 A2.8 2.8 0 1 1 14 14.6 A2.8 2.8 0 1 1 19.6 14.6 Z M4.4 9.4 C4.8 4.6 13.6 3.4 20.4 7 M19.6 14.6 C19.2 19.4 10.4 20.6 3.6 17"),
    "Lion" to Glyph(Color(0xFF8E2F24), "M9.6 14.6 A2.9 2.9 0 1 1 3.8 14.6 A2.9 2.9 0 1 1 9.6 14.6 Z M8.9 12.6 C6.6 8.4 7.6 3.4 12.2 3.4 C16.6 3.4 17.4 8 15.6 11.8 C14 15.2 12.8 20.4 16.6 20.4 C18.6 20.4 19.8 19 20 17.4"),
    "Vierge" to Glyph(Color(0xFF4C6B34), "M3 4.6 C4.4 4.6 5 5.6 5 7.2 V17.6 M5 7.8 C5.4 4 9.4 4 9.4 7.8 V17.6 M9.4 7.8 C9.8 4 13.8 4 13.8 7.8 V16.6 C13.8 19 15.4 20.8 18.4 21.4 M13.8 10.6 C16 7.4 20 8.6 19.4 12.4 C18.8 16 15.6 18.8 11.8 20.6"),
    "Balance" to Glyph(Color(0xFF8A6A1F), "M3.6 20 H20.4 M3.6 16 H9.4 C5 12.4 6.6 5.6 12 5.6 C17.4 5.6 19 12.4 14.6 16 H20.4"),
    "Scorpion" to Glyph(Color(0xFF235B7C), "M3 4.6 C4.4 4.6 5 5.6 5 7.2 V17.6 M5 7.8 C5.4 4 9.4 4 9.4 7.8 V17.6 M9.4 7.8 C9.8 4 13.8 4 13.8 7.8 V16.4 C13.8 19.2 15.6 20.2 20.6 19.2 M18.2 16.4 L20.9 19.1 L18.8 22"),
    "Sagittaire" to Glyph(Color(0xFF8E2F24), "M4.6 19.4 L19.4 4.6 M11.4 4.6 H19.4 V12.6 M6.4 11.4 L12.6 17.6"),
    "Capricorne" to Glyph(Color(0xFF4C6B34), "M3.4 4.8 C5.8 4.8 7 6.8 7 9.8 V15.8 M7 9.4 C7.6 3.6 12.8 3.6 12.8 9.4 V15.6 C12.8 18.8 11.2 20.8 8.4 21 M12.8 15 A3.4 3.4 0 1 1 16.2 18.4 C14.2 18.4 12.8 17 12.8 15"),
    "Verseau" to Glyph(Color(0xFF8A6A1F), "M3 10.4 L6.8 7 L9.6 10.4 L13.4 7 L16.2 10.4 L21 7 M3 17 L6.8 13.6 L9.6 17 L13.4 13.6 L16.2 17 L21 13.6"),
    "Poissons" to Glyph(Color(0xFF235B7C), "M5.4 3.4 C10 8.4 10 15.6 5.4 20.6 M18.6 3.4 C14 8.4 14 15.6 18.6 20.6 M4.6 12 H19.4")
)

/** Tracé (grille de 24 × 24) et couleur d'un signe, pour l'image à partager. */
internal fun zodiacGlyph(sign: String): Pair<String, Color>? = ZODIAC[sign]?.let { it.path to it.color }

private class Symbol(val color: Color, val icon: ImageVector)

private val WELLBEING: Map<String, Symbol> = mapOf(
    "Stress & Apaisement" to Symbol(Color(0xFF3F7A62), Icons.Filled.Spa),
    "Confiance & Réussite" to Symbol(Color(0xFF9A6F16), Icons.Filled.EmojiEvents),
    "Amour & Relations" to Symbol(Color(0xFFA23A5E), Icons.Filled.Favorite),
    "Protection" to Symbol(Color(0xFF2F4F7A), Icons.Filled.Shield),
    "Sommeil" to Symbol(Color(0xFF3B3A75), Icons.Filled.Bedtime),
    "Énergie & Vitalité" to Symbol(Color(0xFFB0561B), Icons.Filled.Bolt),
    "Créativité & Communication" to Symbol(Color(0xFF1F7583), Icons.Filled.Palette),
    "Spiritualité & Intuition" to Symbol(Color(0xFF6B3F8F), Icons.Filled.AutoAwesome),
    "Équilibre & Harmonie" to Symbol(Color(0xFF5C7034), Icons.Filled.Balance),
    "Ancrage" to Symbol(Color(0xFF6B4A32), Icons.Filled.Anchor),
    "Protection contre le mauvais œil" to Symbol(Color(0xFF1D5FA0), Icons.Filled.Visibility),
    "Énergies négatives" to Symbol(Color(0xFF4C5560), Icons.Filled.Air),
    "Bouclier psychique" to Symbol(Color(0xFF54408A), Icons.Filled.Psychology),
    "Protection des voyages" to Symbol(Color(0xFF23706A), Icons.Filled.Explore),
    "Protection du foyer" to Symbol(Color(0xFF8A4030), Icons.Filled.Cottage)
)

/** Couleur traditionnelle et nombre de pétales du lotus de chaque chakra. */
private class Lotus(val color: Color, val petals: Int)

private val CHAKRAS: Map<String, Lotus> = mapOf(
    "Racine" to Lotus(Color(0xFFC0303A), 4),
    "Sacré" to Lotus(Color(0xFFDD6B20), 6),
    "Plexus solaire" to Lotus(Color(0xFFD9A514), 10),
    "Cœur" to Lotus(Color(0xFF2E9A5B), 12),
    "Gorge" to Lotus(Color(0xFF2A8FC4), 16),
    "Troisième œil" to Lotus(Color(0xFF4553B5), 2),
    "Couronne" to Lotus(Color(0xFF9150BE), 20)
)

/** Ce libellé (signe, chakra, bienfait ou mois) a-t-il un médaillon ? */
internal fun hasMedallion(label: String): Boolean =
    label in ZODIAC || label in CHAKRAS || label in WELLBEING || label in BirthMonths.labels

/**
 * Médaillon d'un libellé de la lithothérapie : le signe du zodiaque, le lotus
 * du chakra, l'icône du bienfait ou la pierre du mois. Purement décoratif, il
 * accompagne toujours le nom écrit.
 */
@Composable
fun SectionMedallion(label: String, size: Dp, modifier: Modifier = Modifier) {
    val round = modifier.size(size).clip(CircleShape)
    val glyph = ZODIAC[label]
    val lotus = CHAKRAS[label]
    val symbol = WELLBEING[label]
    when {
        glyph != null -> {
            val path = remember(label) { PathParser().parsePathString(glyph.path).toPath() }
            Canvas(round) {
                drawDisc(glyph.color)
                val unit = this.size.minDimension * 0.58f / 24f
                translate(center.x - 12f * unit, center.y - 12f * unit) {
                    scale(unit, Offset.Zero) {
                        drawPath(path, GLYPH, style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }
        lotus != null -> Canvas(round) {
            drawDisc(lerp(lotus.color, Color.Black, 0.45f))
            drawLotus(label, lotus)
        }
        symbol != null -> Box(contentAlignment = Alignment.Center, modifier = round) {
            Canvas(Modifier.size(size)) { drawDisc(symbol.color) }
            Icon(symbol.icon, contentDescription = null, tint = GLYPH, modifier = Modifier.size(size * 0.56f))
        }
        else -> BirthstoneMedallion(label, size, round)
    }
}

@Composable
private fun BirthstoneMedallion(month: String, size: Dp, modifier: Modifier) {
    val gem = remember(month) { BirthMonths.gemsFor(month).firstOrNull() } ?: return
    val credits = GemImages.creditsFor(gem.id)
    val photo = rememberSampledDrawablePainter(
        (credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull())?.drawableName, size
    )
    if (photo == null) {
        RotatingGem(category = gem.couleur, modifier = modifier)
    } else {
        Image(photo, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier.border(1.2.dp, GorGold, CircleShape))
    }
}

/** Disque bombé cerclé d'or. */
private fun DrawScope.drawDisc(color: Color) {
    val r = size.minDimension / 2f
    drawCircle(
        Brush.radialGradient(
            listOf(lerp(color, Color.White, 0.2f), color, lerp(color, Color.Black, 0.5f)),
            center = center - Offset(r * 0.35f, r * 0.45f),
            radius = r * 1.7f
        )
    )
    drawCircle(GorGold, r - 0.6.dp.toPx(), style = Stroke(1.2.dp.toPx()))
}

private fun DrawScope.drawLotus(name: String, lotus: Lotus) {
    val r = size.minDimension / 2f
    val inner = r * 0.44f
    val line = Stroke(r * 0.045f, join = StrokeJoin.Round)
    val bright = lerp(lotus.color, Color.White, 0.18f)
    // pétale pointé vers le haut, de la couronne centrale jusqu'au bord
    val half = when (lotus.petals) {
        2 -> r * 0.3f
        4 -> r * 0.36f
        else -> (sin(PI / lotus.petals) * r * 0.72f).toFloat()
    }
    val petal = Path().apply {
        moveTo(center.x, center.y - r * 0.86f)
        cubicTo(center.x + half * 0.5f, center.y - r * 0.74f, center.x + half * 1.25f, center.y - r * 0.6f, center.x + half * 0.75f, center.y - inner * 0.86f)
        lineTo(center.x - half * 0.75f, center.y - inner * 0.86f)
        cubicTo(center.x - half * 1.25f, center.y - r * 0.6f, center.x - half * 0.5f, center.y - r * 0.74f, center.x, center.y - r * 0.86f)
        close()
    }
    for (i in 0 until lotus.petals) {
        // les deux pétales du troisième œil s'ouvrent de part et d'autre
        rotate(360f * i / lotus.petals + if (lotus.petals == 2) 90f else 0f) {
            drawPath(petal, bright, style = Fill)
            drawPath(petal, GLYPH, style = line)
        }
    }
    drawCircle(lerp(lotus.color, Color.Black, 0.25f), inner)
    drawCircle(GLYPH, inner, style = line)

    fun polygon(sides: Int, reach: Float, from: Double) = Path().apply {
        for (i in 0 until sides) {
            val a = from + 2 * PI * i / sides
            val x = center.x + (cos(a) * reach).toFloat()
            val y = center.y + (sin(a) * reach).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    val figure = Stroke(r * 0.06f, join = StrokeJoin.Round)
    val down = polygon(3, inner * 0.78f, PI / 2)
    when (name) {
        "Racine" -> drawPath(polygon(4, inner * 0.82f, PI / 4), GLYPH, style = figure)
        "Sacré" -> {
            // croissant de lune couché
            val moon = Path().apply {
                moveTo(center.x - inner * 0.7f, center.y - inner * 0.15f)
                cubicTo(center.x - inner * 0.55f, center.y + inner * 0.95f, center.x + inner * 0.55f, center.y + inner * 0.95f, center.x + inner * 0.7f, center.y - inner * 0.15f)
                cubicTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - inner * 0.7f, center.y - inner * 0.15f)
                close()
            }
            drawPath(moon, GLYPH)
        }
        "Plexus solaire" -> drawPath(down, GLYPH)
        "Cœur" -> {
            drawPath(down, GLYPH, style = figure)
            drawPath(polygon(3, inner * 0.78f, -PI / 2), GLYPH, style = figure)
        }
        "Gorge" -> {
            drawPath(down, GLYPH, style = figure)
            drawCircle(GLYPH, inner * 0.2f)
        }
        "Troisième œil" -> {
            drawPath(down, GLYPH, style = figure)
            drawCircle(GLYPH, inner * 0.16f, center - Offset(0f, inner * 0.02f))
        }
        else -> {
            for (i in 0 until 8) rotate(45f * i) {
                drawOval(GLYPH, Offset(center.x - inner * 0.11f, center.y - inner * 0.8f), Size(inner * 0.22f, inner * 0.52f))
            }
            drawCircle(GLYPH, inner * 0.2f)
        }
    }
}
