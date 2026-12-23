package fr.gemsofrod.encyclopedie.data

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pierres à plusieurs couleurs (amétrine, tourmalines bicolores, tricolores ou melon
 * d'eau, saphir bicolore…), demande de Sébastien du 22/12/2026. La couleur n'est pas
 * peinte sur l'image : chaque zone du cristal absorbe la lumière à sa façon, et un
 * rayon qui en traverse plusieurs mélange leurs teintes, comme dans la vraie pierre.
 */

data class StoneColor(val hue: Double, val saturation: Double, val lightness: Double) {
    /** Transmission (0..1) par unité de trajet, pour le rouge, le vert et le bleu. */
    fun transmission(): DoubleArray {
        if (saturation <= 1e-6) return doubleArrayOf(1.0, 1.0, 1.0)
        val c = hslToRgb(hue, saturation, lightness)
        // une couleur très sombre n'éteint pas tout : on garde un minimum de passage
        return DoubleArray(3) { (0.04 + 0.96 * c[it]).coerceIn(0.04, 1.0) }
    }
}

enum class ZoneLayout {
    /** Côte à côte, séparées par des plans verticaux (amétrine, tourmaline bicolore). */
    BANDS,
    /** Un cœur et son écorce (tourmaline melon d'eau). */
    CORE,
    /** L'une au-dessus de l'autre, de la table à la pointe. */
    LAYERS
}

/**
 * Zones de couleur, en plus de la couleur principale (la première).
 * [cuts] : limites entre couleurs, une par couleur ajoutée, croissantes. Pour les bandes
 * et les couches, de -1 (un bord) à 1 (l'autre) ; pour le cœur, de 0 (centre) à 1 (rondiste).
 * [angleDeg] : direction des bandes, vue de dessus. [width] : largeur du passage d'une
 * couleur à l'autre (petite : limite nette ; grande : fondu).
 */
data class ColorZones(
    val others: List<StoneColor>,
    val cuts: List<Double>,
    val layout: ZoneLayout = ZoneLayout.BANDS,
    val angleDeg: Double = 0.0,
    val width: Double = SHARP
) {
    init { require(others.size in 1..2 && cuts.size == others.size) }

    /** Limite [i] déplacée, sans jamais croiser l'autre ni sortir de la pierre. */
    fun withCut(i: Int, value: Double): ColorZones {
        val low = if (i > 0) cuts[i - 1] + GAP else if (layout == ZoneLayout.CORE) GAP else -0.9
        val high = if (i < cuts.lastIndex) cuts[i + 1] - GAP else 0.9
        return copy(cuts = cuts.mapIndexed { k, c -> if (k == i) value.coerceIn(low, high) else c })
    }

    fun withLayout(l: ZoneLayout): ColorZones = copy(layout = l, cuts = evenCuts(others.size + 1, l))

    companion object {
        const val SHARP = 0.06
        const val SOFT = 0.55
        const val GAP = 0.12

        fun evenCuts(colors: Int, layout: ZoneLayout): List<Double> = when {
            layout == ZoneLayout.CORE -> if (colors == 2) listOf(0.62) else listOf(0.45, 0.75)
            colors == 2 -> listOf(0.0)
            else -> listOf(-0.33, 0.33)
        }

        private val VERT = StoneColor(145.0, 0.70, 0.40)

        /** Zones de départ des pierres connues pour leurs couleurs multiples. */
        fun of(m: FacetMaterial): ColorZones? = when (m) {
            FacetMaterial.AMETRINE -> ColorZones(listOf(StoneColor(42.0, 0.92, 0.50)), listOf(0.0))
            FacetMaterial.TOURMALINE_BICOLORE -> ColorZones(listOf(VERT), listOf(0.0), width = 0.18)
            FacetMaterial.TOURMALINE_TRICOLORE -> ColorZones(listOf(StoneColor(50.0, 0.30, 0.90), VERT), listOf(-0.28, 0.28), width = 0.18)
            FacetMaterial.TOURMALINE_MELON -> ColorZones(listOf(VERT), listOf(0.66), ZoneLayout.CORE, width = 0.12)
            FacetMaterial.SAPHIR_BICOLORE -> ColorZones(listOf(StoneColor(50.0, 0.90, 0.55)), listOf(0.0), width = 0.18)
            else -> null
        }
    }
}

/**
 * Part de chaque couleur le long d'un trajet dans la pierre. [points] : sommets de la
 * pierre, centrés ; [axis] : sens dans lequel les zones se suivent ; [up] : axe de la
 * pierre (vers la table). Le moteur 3D (gem.js) fait le même calcul.
 */
class ZoneField(private val zones: ColorZones, points: List<Vec3>, private val axis: Vec3, private val up: Vec3) {
    private val extent: Double = points.maxOf { abs(raw(it)) }.coerceAtLeast(1e-9)
    private val steps = if (zones.layout == ZoneLayout.CORE) 6 else 1

    private fun raw(p: Vec3): Double = if (zones.layout == ZoneLayout.CORE) {
        val h = p dot up
        sqrt(((p dot p) - h * h).coerceAtLeast(0.0))
    } else p dot axis

    /** Position dans la suite des zones (voir [ColorZones.cuts]). */
    fun position(p: Vec3): Double = raw(p) / extent

    /** Moyenne, entre les positions [a] et [b], de la part située au-delà de la limite [cut]. */
    private fun beyond(cut: Double, a: Double, b: Double): Double {
        fun ramp(u: Double) = ((u - cut) / zones.width + 0.5).coerceIn(0.0, 1.0)
        if (abs(b - a) < 1e-6) return ramp((a + b) / 2)
        fun area(u: Double): Double { // primitive de ramp
            val t = (u - cut) / zones.width + 0.5
            return zones.width * (if (t <= 0) 0.0 else if (t >= 1) t - 0.5 else t * t / 2)
        }
        return (area(b) - area(a)) / (b - a)
    }

    /** Part moyenne au-delà de la limite [i] sur le segment de [p] à [q]. */
    fun share(i: Int, p: Vec3, q: Vec3): Double {
        val cut = zones.cuts[i]
        var sum = 0.0
        var a = position(p)
        for (k in 1..steps) {
            val b = position(p + (q - p) * (k.toDouble() / steps))
            sum += beyond(cut, a, b); a = b
        }
        return sum / steps
    }

    companion object {
        /** Sens des zones dans le repère de la pierre (y vers la table). */
        fun axisOf(z: ColorZones): Vec3 =
            if (z.layout == ZoneLayout.LAYERS) Vec3(0.0, -1.0, 0.0)
            else Vec3(cos(z.angleDeg * PI / 180), 0.0, sin(z.angleDeg * PI / 180))
    }
}

/** Rendu gardé avec une taille, sur une ligne : couleurs, zones, éclairage (l'inclinaison n'en fait pas partie). */
internal object FacetLookCodec {
    fun encode(s: FacetRenderSettings): String = buildString {
        append(listOf(s.ri, s.dispersion, s.hue, s.saturation, s.lightness, s.density).joinToString(" ")).append(' ').append(s.lighting.name)
        s.zones?.let { z ->
            append(' ').append(z.layout.name).append(' ').append(z.angleDeg).append(' ').append(z.width)
            z.others.forEachIndexed { i, c -> append(" ${z.cuts[i]} ${c.hue} ${c.saturation} ${c.lightness}") }
        }
    }

    fun decode(text: String): FacetRenderSettings? = runCatching {
        val p = text.trim().split(' ')
        fun d(i: Int) = p[i].toDouble().also { require(it.isFinite()) }
        val zones = if (p.size <= 7) null else {
            val n = (p.size - 10) / 4
            ColorZones(
                others = List(n) { StoneColor(d(11 + it * 4), d(12 + it * 4), d(13 + it * 4)) }, cuts = List(n) { d(10 + it * 4) },
                layout = ZoneLayout.valueOf(p[7]), angleDeg = d(8), width = d(9)
            )
        }
        FacetRenderSettings(d(0), d(1), d(2), d(3), d(4), d(5), lighting = FacetLighting.valueOf(p[6]), zones = zones)
    }.getOrNull()
}
