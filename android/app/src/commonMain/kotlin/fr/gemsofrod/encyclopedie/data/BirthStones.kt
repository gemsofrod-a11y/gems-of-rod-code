package fr.gemsofrod.encyclopedie.data

/** Signe et pierres d'une date de naissance (jour et mois suffisent : l'année n'est jamais demandée). */
object BirthStones {
    /** Premier jour (mois, jour) de chaque signe, dans l'ordre de [ZodiacSigns.labels]. */
    private val STARTS = listOf(
        3 to 21, 4 to 20, 5 to 21, 6 to 21, 7 to 23, 8 to 23, 9 to 23, 10 to 23, 11 to 22, 12 to 22, 1 to 20, 2 to 19
    )
    private val MONTH_LENGTHS = listOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

    /** Pierres du mois que l'on ne facette pas : perle, ou cabochon. */
    private val ROUNDED = setOf("perle", "pierre-de-lune", "opale-noire", "turquoise")

    fun isRounded(gem: Gem): Boolean = gem.id in ROUNDED

    fun daysIn(month: Int): Int = MONTH_LENGTHS[month - 1]

    fun sign(month: Int, day: Int): String {
        val rank = STARTS.withIndex()
            .filter { (_, start) -> start.first < month || (start.first == month && start.second <= day) }
            .maxByOrNull { (_, start) -> start.first * 100 + start.second }
        // avant le 20 janvier : le Capricorne commencé en décembre
        return ZodiacSigns.labels[rank?.index ?: STARTS.indexOf(12 to 22)]
    }

    /** Premier et dernier jour du signe, en (mois, jour). */
    fun period(sign: String): Pair<Pair<Int, Int>, Pair<Int, Int>> {
        val index = ZodiacSigns.labels.indexOf(sign)
        val (month, day) = STARTS[(index + 1) % STARTS.size]
        return STARTS[index] to (month to day - 1)
    }

    /** Pierres traditionnelles du mois. */
    fun monthStones(month: Int): List<Gem> = BirthMonths.gemsFor(BirthMonths.labels[month - 1])

    /** Pierres propres au signe d'après leur fiche, d'autant de couleurs différentes que possible. */
    fun signStones(sign: String, count: Int): List<Gem> {
        val own = GemsRepository.gems.filter { sign in LithoGuideData.entries[it.id]?.signs.orEmpty() }
        val varied = own.distinctBy { it.couleur }
        return (varied + (own - varied.toSet())).take(count)
    }
}
