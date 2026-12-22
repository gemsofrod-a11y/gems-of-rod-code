package fr.gemsofrod.encyclopedie.data

import kotlin.random.Random

/** Une manche : une gemme et les pays (clés de contour) où le catalogue la situe. */
class GlobeQuestion(val gem: Gem, val answers: Map<String, String>)

enum class GlobeGuess { RIGHT, SECOND_CHANCE, WRONG }

/**
 * « Tour du monde des gemmes » : toucher sur le globe un pays d'où vient la
 * pierre. Une erreur donne un indice (quatre pays en or, dont un bon) et un
 * second essai ; deux points au premier, un au second.
 */
class GlobeGame(val questions: List<GlobeQuestion>, private val random: Random) {
    var round = 0
        private set
    var score = 0
        private set
    var candidates: Set<String> = emptySet()
        private set

    val question: GlobeQuestion? get() = questions.getOrNull(round)
    val maxScore: Int get() = questions.size * POINTS_FIRST

    fun guess(key: String): GlobeGuess {
        val current = question ?: return GlobeGuess.WRONG
        val second = candidates.isNotEmpty()
        if (key in current.answers) {
            score += if (second) POINTS_SECOND else POINTS_FIRST
            return GlobeGuess.RIGHT
        }
        if (second) return GlobeGuess.WRONG
        val others = countryKeys.filter { it !in current.answers && it != key }.shuffled(random).take(CANDIDATES - 1)
        candidates = (others + current.answers.keys.random(random)).toSet()
        return GlobeGuess.SECOND_CHANCE
    }

    fun next() {
        round++
        candidates = emptySet()
    }

    companion object {
        const val ROUNDS = 8
        const val POINTS_FIRST = 2
        const val POINTS_SECOND = 1
        private const val CANDIDATES = 4

        /** Clé de contour -> libellé français, pour les origines qui sont de vrais pays. */
        private fun countriesOf(gem: Gem): Map<String, String> = gem.origines
            .flatMap { GemOrigins.countriesOf(it) }
            .distinct()
            .mapNotNull { label -> OriginPlaces.of(label)?.takeIf { it.pin == null }?.key?.let { it to label } }
            .toMap()

        private val countryKeys: List<String> by lazy {
            GemsRepository.minerals().flatMap { countriesOf(it).keys }.distinct()
        }

        fun create(random: Random = Random.Default): GlobeGame {
            val questions = GemsRepository.minerals().shuffled(random).asSequence()
                // une origine sans contour (mer, Cachemire…) rendrait une bonne réponse impossible à toucher
                .filter { gem -> gem.origines.flatMap { GemOrigins.countriesOf(it) }.all { OriginPlaces.of(it)?.pin == null && OriginPlaces.of(it) != null } }
                .map { GlobeQuestion(it, countriesOf(it)) }
                .filter { it.answers.isNotEmpty() }
                .take(ROUNDS).toList()
            return GlobeGame(questions, random)
        }
    }
}
