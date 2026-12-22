package fr.gemsofrod.encyclopedie.data

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Atelier de facettage, partie professionnelle (demande de Sébastien du
 * 22/12/2026 : « pour les professionnels qui vont utiliser sur de vraies
 * pierres »). Calculs purs, sans affichage : du brut mesuré à la pierre finie,
 * changement de matière, contrôle passe par passe et analyse optique.
 * Tests : FacetProTest.
 */

private const val DEG = PI / 180.0

/** Réglages propres à la machine de l'utilisateur. */
data class MachineSetup(
    /** Écart du rapporteur : ce que la machine affiche moins l'angle réellement taillé. */
    val angleOffsetDeg: Double = 0.0
) {
    /** Angle à afficher sur la machine pour tailler [trueAngle]. */
    fun dial(trueAngle: Double): Double = trueAngle + angleOffsetDeg
}

/** Brut mesuré au pied à coulisse ; [heightMm] est la dimension choisie pour l'axe table-colette. */
data class RoughStone(
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    /** Poids du brut à la balance, en carats ; null : non pesé. */
    val weightCt: Double? = null,
    /** Matière gardée pour le sciage, le préformage et les défauts, en % de chaque dimension. */
    val allowancePercent: Double = 5.0
)

enum class LimitingSide { LENGTH, WIDTH, HEIGHT }

data class RoughPlan(
    /** Taille à l'échelle du brut (même dessin, [FacetDesign.cubeMm] ajusté). */
    val design: FacetDesign,
    val finished: FacetMetrics,
    val limiting: LimitingSide,
    /** Poids du brut pesé ; null s'il n'a pas été pesé (aucun rendement n'est alors annoncé). */
    val roughCt: Double?,
    val yieldPercent: Double?
)

/** Dimensions mesurables au pied à coulisse une fois la passe terminée. */
data class TierCheck(
    val tier: Int,
    val lengthMm: Double,
    val widthMm: Double,
    val heightMm: Double,
    /** Pavillon : angle de la facette moins angle critique ; négatif = la lumière traverse. Null ailleurs. */
    val criticalMarginDeg: Double?,
    /** Rondiste : largeur entre deux plats opposés de la passe, la cote à suivre au pied à coulisse. Null sans facettes opposées. */
    val acrossFlatsMm: Double? = null
)

object FacetPro {

    /** Plus grande pierre de ce dessin qui tient dans le brut ; null si la taille n'est pas fermée. */
    fun planFor(design: FacetDesign, rough: RoughStone): RoughPlan? {
        if (min(rough.lengthMm, min(rough.widthMm, rough.heightMm)) <= 0.0) return null
        val stone = FacetGeometry.build(design)
        if (!stone.closed) return null
        val all = stone.faces.flatMap { it.points }
        if (all.isEmpty()) return null
        val ex = all.maxOf { it.x } - all.minOf { it.x }
        val ez = all.maxOf { it.z } - all.minOf { it.z }
        val ey = all.maxOf { it.y } - all.minOf { it.y }
        val keep = 1 - rough.allowancePercent.coerceIn(0.0, 60.0) / 100
        // la grande dimension de la pierre va dans la grande dimension du brut
        val scales = listOf(
            LimitingSide.LENGTH to max(rough.lengthMm, rough.widthMm) * keep / max(ex, ez),
            LimitingSide.WIDTH to min(rough.lengthMm, rough.widthMm) * keep / min(ex, ez),
            LimitingSide.HEIGHT to rough.heightMm * keep / ey
        )
        val (side, scale) = scales.minByOrNull { it.second }!!
        val sized = design.copy(cubeMm = scale * 2 * CUBE_HALF)
        val finished = FacetGeometry.metrics(sized, stone) ?: return null
        val weighed = rough.weightCt?.takeIf { it > 0 }
        return RoughPlan(sized, finished, side, weighed, weighed?.let { finished.carats / it * 100 })
    }

    /** Dimensions de la pierre après chaque passe visible, dans l'ordre de coupe. */
    fun checks(design: FacetDesign): List<TierCheck> {
        val k = FacetGeometry.mmPerUnit(design)
        val critical = design.material.criticalAngleDeg
        return design.tiers.indices.filter { !design.tiers[it].hidden }.map { i ->
            val stone = FacetGeometry.build(design, i + 1)
            val pts = stone.faces.flatMap { it.points }
            val ex = pts.maxOf { it.x } - pts.minOf { it.x }
            val ez = pts.maxOf { it.z } - pts.minOf { it.z }
            val t = design.tiers[i]
            TierCheck(
                i, max(ex, ez) * k, min(ex, ez) * k, (pts.maxOf { it.y } - pts.minOf { it.y }) * k,
                if (t.side == FacetSide.PAVILION) t.angleDeg - critical else null,
                if (t.side == FacetSide.GIRDLE) acrossFlats(stone, i)?.times(k) else null
            )
        }
    }

    private fun acrossFlats(stone: FacetStone, tier: Int): Double? {
        val flats = stone.faces.mapNotNull { it.plane }.filter { it.tier == tier }
        return flats.firstNotNullOfOrNull { a -> flats.firstOrNull { b -> (a.n + b.n).length() < 1e-9 }?.let { a.d + it.d } }
    }

    /** Passe principale d'un côté : celle qui porte ce rôle, sinon la plus plate (hors table). */
    fun mainTier(design: FacetDesign, side: FacetSide): Int? {
        val role = if (side == FacetSide.PAVILION) FacetRole.PAVILION_MAIN else FacetRole.CROWN_MAIN
        val own = design.tiers.withIndex().filter { (_, t) -> t.side == side && !t.hidden && t.angleDeg in 1.0..89.0 }
        return (own.firstOrNull { it.value.role == role } ?: own.minByOrNull { it.value.angleDeg })?.index
    }

    /**
     * Même dessin avec d'autres angles principaux, par le rapport des tangentes :
     * la pierre est étirée ou tassée le long de son axe, donc tous les points de
     * rencontre restent en place et la vue de dessus ne change pas.
     */
    fun withMainAngles(design: FacetDesign, pavilionDeg: Double?, crownDeg: Double?): FacetDesign {
        fun ratio(side: FacetSide, target: Double?): Double {
            val i = mainTier(design, side) ?: return 1.0
            if (target == null || target !in 5.0..80.0) return 1.0
            return tan(target * DEG) / tan(design.tiers[i].angleDeg * DEG)
        }
        val kp = ratio(FacetSide.PAVILION, pavilionDeg)
        val kc = ratio(FacetSide.CROWN, crownDeg)
        if (abs(kp - 1) < 1e-12 && abs(kc - 1) < 1e-12) return design
        val before = FacetGeometry.build(design)
        fun girdle(s: FacetStone): Pair<Double, Double> {
            val pts = s.faces.filter { f -> f.plane?.let { abs(it.n.y) < 1e-6 } == true }.flatMap { it.points }
            val bottom = s.girdleBottom ?: pts.minOfOrNull { it.y } ?: 0.0
            return bottom to (s.girdleTop ?: pts.maxOfOrNull { it.y } ?: bottom)
        }
        val (bottom, top) = girdle(before)
        val newTop = bottom * kp + (top - bottom)
        return design.copy(tiers = design.tiers.map { t ->
            val k = when (t.side) { FacetSide.PAVILION -> kp; FacetSide.CROWN -> kc; FacetSide.GIRDLE -> return@map t }
            if (t.angleDeg !in 0.0..89.999) return@map t
            val angle = atan(tan(t.angleDeg * DEG) * k) / DEG
            // profondeur au curseur : le plan suit l'étirement (hauteur sur l'axe = d / cos)
            val value = if (t.rule != FacetRule.VALUE) t.value else {
                val axis = t.value / cos(t.angleDeg * DEG)
                if (t.side == FacetSide.PAVILION) axis * kp * cos(angle * DEG)
                else (newTop + kc * (axis - top)) * cos(angle * DEG)
            }
            t.copy(angleDeg = angle, value = value)
        })
    }

    /**
     * Lumière rendue et perdue selon l'angle principal du pavillon, de [from] à
     * [to] degrés. Chaque point est la moyenne de cinq positions (de face, puis
     * inclinée de 10° et 20° sur deux axes) : une pierre se regarde en mouvement.
     */
    fun pavilionCurve(design: FacetDesign, from: Double = 36.0, to: Double = 48.0, step: Double = 0.5): List<AnglePoint> {
        mainTier(design, FacetSide.PAVILION) ?: return emptyList()
        return (0..((to - from) / step).roundToInt()).mapNotNull { k ->
            val angle = from + k * step
            val stone = FacetGeometry.build(withMainAngles(design, angle, null))
            if (!stone.closed) return@mapNotNull null
            val views = TILTS.map { (x, y) -> FacetOptics.analyse(stone, design.material.ri, x, y, 40) }
            AnglePoint(angle, views.sumOf { it.brightness } / views.size, views.sumOf { it.leak } / views.size)
        }
    }

    /** Meilleur compromis d'une courbe : le plus de lumière rendue pour le moins de fuite, au-dessus de l'angle critique. */
    fun bestOf(curve: List<AnglePoint>, material: FacetMaterial): Double? =
        curve.filter { it.angleDeg > material.criticalAngleDeg }.maxByOrNull { it.brightness - it.leak }?.angleDeg

    private val TILTS = listOf(0.0 to 0.0, 10.0 to 0.0, 0.0 to 10.0, 20.0 to 0.0, 0.0 to 20.0)
}

/** Un angle de pavillon et ce qu'il donne : lumière rendue et fuite, de 0 à 1. */
data class AnglePoint(val angleDeg: Double, val brightness: Double, val leak: Double)

/** Où part la lumière vue par l'œil en un point de la pierre (code de l'ASET, le vert, le rouge et le bleu des laboratoires). */
enum class LightZone {
    /** Hors de la pierre. */
    NONE,
    /** Fuite : on voit à travers la pierre. */
    LEAK,
    /** Lumière rasante, 0 à 45° au-dessus de l'horizon (vert). */
    LOW,
    /** Lumière forte, 45 à 75° (rouge). */
    HIGH,
    /** Zone masquée par la tête de l'observateur, 75 à 90° (bleu) : le contraste. */
    HEAD
}

class LightMap(
    val size: Int,
    /** Zone dominante de chaque point, ligne par ligne ([LightZone.ordinal]). */
    val zones: ByteArray,
    val leak: Double,
    val low: Double,
    val high: Double,
    val head: Double,
    /** Part de la surface où l'on voit à travers la pierre (plus de la moitié de la lumière fuit). */
    val window: Double
) {
    /** Lumière utile : tout ce qui vient d'au-dessus de l'horizon sans être masqué. */
    val brightness: Double get() = low + high
}

/** Analyse optique : rayons exacts (Snell, Fresnel non polarisé, réflexion totale) à travers la pierre taillée. */
object FacetOptics {
    private const val BOUNCES = 14

    /** Coefficient de Fresnel exact, lumière non polarisée ; [c1], [c2] : cosinus des angles de part et d'autre. */
    fun fresnel(c1: Double, c2: Double, n1: Double, n2: Double): Double {
        val s = (n1 * c1 - n2 * c2) / (n1 * c1 + n2 * c2)
        val p = (n1 * c2 - n2 * c1) / (n1 * c2 + n2 * c1)
        return (s * s + p * p) / 2
    }

    /**
     * Pierre vue de dessus, inclinée de [tiltX] et [tiltY] degrés, [size] × [size]
     * rayons. Le reflet de surface n'est pas compté : on juge la taille, pas le poli.
     */
    fun analyse(stone: FacetStone, ri: Double, tiltX: Double = 0.0, tiltY: Double = 0.0, size: Int = 96): LightMap {
        val zones = ByteArray(size * size)
        val all = stone.faces.flatMap { it.points }
        if (all.isEmpty()) return LightMap(size, zones, 0.0, 0.0, 0.0, 0.0, 0.0)
        val c = Vec3((all.maxOf { it.x } + all.minOf { it.x }) / 2, (all.maxOf { it.y } + all.minOf { it.y }) / 2, (all.maxOf { it.z } + all.minOf { it.z }) / 2)
        val cx = cos(tiltX * DEG); val sx = sin(tiltX * DEG); val cy = cos(tiltY * DEG); val sy = sin(tiltY * DEG)
        // inclinaison autour des deux axes horizontaux : l'axe de la pierre s'écarte de la verticale
        fun rot(p: Vec3): Vec3 { val y = p.y * cx - p.z * sx; val z = p.y * sx + p.z * cx; return Vec3(p.x * cy - y * sy, p.x * sy + y * cy, z) }
        val n = stone.faces.size
        val nx = DoubleArray(n); val ny = DoubleArray(n); val nz = DoubleArray(n); val nd = DoubleArray(n)
        stone.faces.forEachIndexed { i, f ->
            val g = f.plane?.n ?: outward(f, c)
            val r = rot(g); val q = rot(f.points[0] - c)
            nx[i] = r.x; ny[i] = r.y; nz[i] = r.z; nd[i] = r dot q
        }
        val radius = all.maxOf { (it - c).length() } * 1.001
        var leak = 0.0; var low = 0.0; var high = 0.0; var head = 0.0; var hits = 0; var windows = 0
        for (py in 0 until size) for (px in 0 until size) {
            val x = ((px + 0.5) / size * 2 - 1) * radius; val z = ((py + 0.5) / size * 2 - 1) * radius
            var tIn = Double.NEGATIVE_INFINITY; var tOut = Double.POSITIVE_INFINITY; var hit = -1; var miss = false
            for (i in 0 until n) { // rayon vertical venant du haut, parti de y = 0
                val den = -ny[i]; val num = nd[i] - nx[i] * x - nz[i] * z
                if (abs(den) < 1e-12) { if (num < 0) { miss = true; break } } else {
                    val t = num / den
                    if (den < 0) { if (t > tIn) { tIn = t; hit = i } } else if (t < tOut) tOut = t
                }
            }
            if (miss || hit < 0 || tIn >= tOut) continue
            hits++
            val c1 = ny[hit]; val e = 1 / ri; val c2 = sqrt(max(0.0, 1 - e * e * (1 - c1 * c1)))
            var dx = nx[hit] * (e * c1 - c2); var dy = -e + ny[hit] * (e * c1 - c2); var dz = nz[hit] * (e * c1 - c2)
            var ox = x; var oy = -tIn; var oz = z; var last = hit; var w = 1.0
            val sum = DoubleArray(5)
            for (b in 0 until BOUNCES) {
                var t = Double.POSITIVE_INFINITY; var g = -1
                for (i in 0 until n) if (i != last) {
                    val den = nx[i] * dx + ny[i] * dy + nz[i] * dz
                    if (den > 1e-12) { val u = (nd[i] - nx[i] * ox - ny[i] * oy - nz[i] * oz) / den; if (u < t) { t = u; g = i } }
                }
                if (g < 0) break
                if (t > 0) { ox += dx * t; oy += dy * t; oz += dz * t }
                val a = nx[g] * dx + ny[g] * dy + nz[g] * dz
                val k = 1 - ri * ri * (1 - a * a)
                if (k > 0) {
                    val s = sqrt(k); val r = fresnel(a, s, ri, 1.0)
                    val up = ri * dy + ny[g] * (s - ri * a) // sinus de la hauteur au-dessus de l'horizon
                    val zone = when { up < 0 -> LightZone.LEAK; up < SIN45 -> LightZone.LOW; up < SIN75 -> LightZone.HIGH; else -> LightZone.HEAD }
                    sum[zone.ordinal] += w * (1 - r)
                    w *= r
                    if (w < 1e-3) break
                }
                dx -= 2 * a * nx[g]; dy -= 2 * a * ny[g]; dz -= 2 * a * nz[g]; last = g
            }
            val total = sum.sum()
            if (total <= 0) continue
            leak += sum[1] / total; low += sum[2] / total; high += sum[3] / total; head += sum[4] / total
            if (sum[1] > total / 2) windows++
            zones[py * size + px] = (1..4).maxByOrNull { sum[it] }!!.toByte()
        }
        val h = max(1, hits).toDouble()
        return LightMap(size, zones, leak / h, low / h, high / h, head / h, windows / h)
    }

    private val SIN45 = sin(45 * DEG)
    private val SIN75 = sin(75 * DEG)

    private fun outward(f: StoneFace, centre: Vec3): Vec3 {
        val n = (f.points[1] - f.points[0]).cross(f.points[2] - f.points[0]).normalized()
        return if (n dot (f.points[0] - centre) < 0) n * -1.0 else n
    }
}

/** Plans de la pierre pour le moteur 3D : [[nx, ny, nz, d, poli], …], rondiste à y = 0, largeur 2. */
fun enginePlanes(stone: FacetStone): String {
    val all = stone.faces.flatMap { it.points }
    if (all.isEmpty()) return "[]"
    val c = Vec3(0.0, stone.girdleBottom ?: ((all.maxOf { it.y } + all.minOf { it.y }) / 2), 0.0)
    val mid = Vec3(0.0, (all.maxOf { it.y } + all.minOf { it.y }) / 2, 0.0)
    fun r(v: Double) = ((v * 1e6).roundToInt() / 1e6).toString()
    return stone.faces.joinToString(",", "[", "]") { f ->
        val n = f.plane?.n ?: run {
            val q = (f.points[1] - f.points[0]).cross(f.points[2] - f.points[0]).normalized()
            if (q dot (f.points[0] - mid) < 0) q * -1.0 else q
        }
        "[${r(n.x)},${r(n.y)},${r(n.z)},${r(n dot (f.points[0] - c))},${if (f.plane == null) "0.04" else "1"}]"
    }
}
