package fr.gemsofrod.encyclopedie.data

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Point du globe, en degrés. */
data class GeoPoint(val lon: Float, val lat: Float) {
    /** Vecteur unitaire depuis le centre de la Terre. */
    fun vector(): FloatArray {
        val a = lon * PI / 180
        val b = lat * PI / 180
        return floatArrayOf((cos(b) * cos(a)).toFloat(), (cos(b) * sin(a)).toFloat(), sin(b).toFloat())
    }

    /** Point situé à la fraction [t] du trajet le plus court vers [other]. */
    fun towards(other: GeoPoint, t: Float): GeoPoint {
        val p = vector()
        val q = other.vector()
        val mix = FloatArray(3) { p[it] * (1 - t) + q[it] * t }
        val norm = sqrt(mix[0] * mix[0] + mix[1] * mix[1] + mix[2] * mix[2])
        if (norm < 1e-4f) return if (t < 0.5f) this else other
        return GeoPoint(
            (atan2(mix[1], mix[0]) * 180 / PI).toFloat(),
            (asin((mix[2] / norm).coerceIn(-1f, 1f)) * 180 / PI).toFloat()
        )
    }
}

/** Contour d'un pays : son centre, son étendue en degrés, et ses terres en vecteurs unitaires (x, y, z à la suite). */
class CountryShape(val key: String, val centre: GeoPoint, val radius: Float, val rings: List<FloatArray>)

/** Lecture de assets/world/outlines.txt, produit par scripts/world_outlines.py. */
object WorldOutlines {
    fun parse(text: String): Map<String, CountryShape> = text.lineSequence().filter { it.isNotBlank() }.associate { line ->
        val (key, lon, lat, radius, rings) = line.split(';')
        key to CountryShape(
            key = key,
            centre = GeoPoint(lon.toFloat(), lat.toFloat()),
            radius = radius.toFloat(),
            rings = rings.split('|').map { ring ->
                val points = ring.split(' ')
                FloatArray(points.size * 3).also { out ->
                    points.forEachIndexed { i, point ->
                        val (x, y) = point.split(',')
                        GeoPoint(x.toInt() / 100f, y.toInt() / 100f).vector().copyInto(out, i * 3)
                    }
                }
            }
        )
    }
}

/**
 * Où se trouve une origine du catalogue : un pays ([key] dans les contours),
 * et/ou un point ([pin]) pour les régions et les mers, qui n'ont pas de contour.
 */
data class OriginPlace(val key: String? = null, val pin: GeoPoint? = null, val radius: Float = 10f)

object OriginPlaces {
    private fun region(lon: Int, lat: Int, radius: Int, key: String? = null) =
        OriginPlace(key, GeoPoint(lon.toFloat(), lat.toFloat()), radius.toFloat())

    private val countries = mapOf(
        "Afghanistan" to "afghanistan", "Afrique du Sud" to "south_africa", "Allemagne" to "germany",
        "Argentine" to "argentina", "Arménie" to "armenia", "Australie" to "australia", "Autriche" to "austria",
        "Birmanie" to "myanmar", "Bolivie" to "bolivia", "Botswana" to "botswana", "Brésil" to "brazil",
        "Cambodge" to "cambodia", "Canada" to "canada", "Chili" to "chile", "Chine" to "china",
        "Colombie" to "colombia", "Corée du Sud" to "south_korea", "Espagne" to "spain", "Finlande" to "finland",
        "France" to "france", "Groenland" to "greenland", "Grèce" to "greece", "Guatemala" to "guatemala", "Hawaï" to "hawaii",
        "Hongrie" to "hungary", "Inde" to "india", "Indonésie" to "indonesia", "Iran" to "iran",
        "Islande" to "iceland", "Italie" to "italy", "Japon" to "japan", "Kazakhstan" to "kazakhstan",
        "Kenya" to "kenya", "Libye" to "libya", "Madagascar" to "madagascar", "Malawi" to "malawi",
        "Mali" to "mali", "Maroc" to "morocco", "Mauritanie" to "mauritania", "Mexique" to "mexico", "Mozambique" to "mozambique",
        "Namibie" to "namibia", "Nigeria" to "nigeria", "Norvège" to "norway", "Nouvelle-Zélande" to "new_zealand",
        "Népal" to "nepal", "Pakistan" to "pakistan", "Portugal" to "portugal", "Pérou" to "peru",
        "Royaume-Uni" to "united_kingdom", "Russie" to "russia", "République dominicaine" to "dominican_republic",
        "République démocratique du Congo" to "democratic_congo", "République tchèque" to "czechia",
        "Sardaigne" to "sardinia", "Slovaquie" to "slovakia", "Sri Lanka" to "sri_lanka", "Suisse" to "switzerland",
        "Suède" to "sweden", "Tadjikistan" to "tajikistan", "Tanzanie" to "tanzania", "Thaïlande" to "thailand",
        "Turquie" to "turkey", "Ukraine" to "ukraine", "Uruguay" to "uruguay", "Zambie" to "zambia",
        "Zimbabwe" to "zimbabwe", "Égypte" to "egypt", "États-Unis" to "usa", "Éthiopie" to "ethiopia",
        // pays de la carte des lieux, sans gemme au catalogue
        "Angola" to "angola", "Belgique" to "belgium", "Hong Kong" to "hong_kong", "Israël" to "israel",
        "Laos" to "laos", "Lesotho" to "lesotho", "Pologne" to "poland", "Sierra Leone" to "sierra_leone",
        "Viêt Nam" to "vietnam", "Émirats arabes unis" to "united_arab_emirates"
    ).mapValues { OriginPlace(it.value) }

    private val regions = mapOf(
        "Amérique du Nord" to region(-100, 45, 32),
        "Australie occidentale" to region(121, -26, 20, "australia"),
        "Cachemire" to region(76, 34, 9),
        "Caraïbes" to region(-70, 17, 14),
        "Europe" to region(14, 50, 22),
        "Mer Baltique" to region(19, 57, 9),
        "Mer Méditerranée" to region(17, 36, 18),
        "Mer des Caraïbes" to region(-75, 15, 14),
        "Méditerranée" to region(17, 36, 18),
        "Océan Atlantique" to region(-30, 15, 45),
        "Océan Indien" to region(75, -15, 40),
        "Océans tropicaux" to region(-150, 0, 50),
        "Polynésie française" to region(-149, -17, 20)
    )

    /** Emplacement d'une origine, d'après son libellé français ; null si elle n'est pas sur la carte. */
    fun of(label: String): OriginPlace? = countries[label] ?: regions[label]
}
