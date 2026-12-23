package fr.gemsofrod.encyclopedie.data

/** Type de question posée dans le quiz de révision gemmologique. */
enum class QuizQuestionType { COULEUR, FAMILLE, RARETE, GLOSSAIRE, FOSSILE_FAMILLE, COQUILLAGE_FAMILLE, METEORITE_FAMILLE, ORGANIQUE_FAMILLE, RING_CUT, RING_SERTISSAGE }

/**
 * Une question du quiz. Les champs pertinents dépendent de [type] :
 * - [COULEUR], [RARETE] : [gemId] renseigné, [choiceKeys] contient les noms
 *   d'enum ([GemColorCategory.name] ou [GemRarete.name]) dont un correspond
 *   à [correctIndex].
 * - [FAMILLE] : [gemId] renseigné, [choiceKeys] contient des noms de famille
 *   en français (clé canonique de [LabelLocalization]).
 * - [GLOSSAIRE] : [glossaryChoiceIndices] contient des index dans
 *   `GemGlossary.page(langue).termes`, dont un correspond à [correctIndex] ;
 *   la définition à afficher est celle du terme à cet index.
 * - [FOSSILE_FAMILLE] : [fossileId] renseigné, [choiceKeys] contient les
 *   noms d'enum [FossileFamille.name] dont un correspond à [correctIndex].
 * - [COQUILLAGE_FAMILLE] : [coquillageId] renseigné, [choiceKeys] contient
 *   les noms d'enum [CoquillageFamille.name] dont un correspond à
 *   [correctIndex] — au plus 3 choix, [CoquillageFamille] n'en comptant que
 *   trois au total.
 * - [METEORITE_FAMILLE] : [meteoriteId] renseigné, [choiceKeys] contient les
 *   noms d'enum [MeteoriteFamille.name] dont un correspond à [correctIndex].
 * - [ORGANIQUE_FAMILLE] : [gemId] renseigné (une gemme organique de
 *   [GemsRepository.organiques]), [choiceKeys] contient des noms de famille
 *   en français (clé canonique de [LabelLocalization]), restreints aux
 *   gemmes organiques.
 * - [RING_CUT] : [choiceKeys] contient les noms d'enum [RingCutShape.name],
 *   dont un correspond à [correctIndex] — la taille à illustrer est celle à
 *   cet index (pas de champ dédié : la question porte sur la forme elle-même,
 *   pas sur une fiche produit).
 * - [RING_SERTISSAGE] : [choiceKeys] contient les noms d'enum
 *   [RingSertissage.name], dont un correspond à [correctIndex] — même
 *   principe que [RING_CUT], appliqué au sertissage à illustrer.
 */
data class QuizQuestion(
    val type: QuizQuestionType,
    val correctIndex: Int,
    val gemId: String? = null,
    val fossileId: String? = null,
    val coquillageId: String? = null,
    val meteoriteId: String? = null,
    val choiceKeys: List<String> = emptyList(),
    val glossaryChoiceIndices: List<Int> = emptyList()
) {
    /** Ce sur quoi porte la question (type et sujet), sans tenir compte des mauvaises réponses proposées. */
    val subjectKey: String
        get() = type.name + ":" + (
            gemId ?: fossileId ?: coquillageId ?: meteoriteId
                ?: choiceKeys.getOrNull(correctIndex)
                ?: glossaryChoiceIndices.getOrNull(correctIndex).toString()
            )
}

/**
 * Génère des quiz de révision à choix multiples à partir du catalogue de
 * gemmes (couleur, famille minérale, rareté), du lexique gemmologique
 * (association définition <-> terme) et des familles de fossiles,
 * coquillages et météorites, pour un usage pédagogique léger sans
 * dépendance externe. Les mauvaises réponses sont piochées aléatoirement
 * parmi les autres valeurs possibles, si bien qu'un nouveau quiz ne
 * ressemble presque jamais au précédent.
 */
object QuizEngine {
    const val QUESTION_COUNT = 10
    private const val MAX_REDRAWS = 40

    /**
     * [typePool] fournit les types possibles pour chaque tirage — chaque
     * occurrence a une chance égale d'être piochée, donc un type répété
     * plusieurs fois (voir [QuizStatsRepository.targetedTypePool]) revient
     * proportionnellement plus souvent. Par défaut, un type de chaque
     * équivaut au tirage uniforme d'origine.
     */
    fun generateQuiz(typePool: List<QuizQuestionType> = QuizQuestionType.entries): List<QuizQuestion> {
        val gems = GemsRepository.gems
        val allFamilies = GemsRepository.minerals().map { GemFamilies.baseName(it.famille) }.distinct()
        val allOrganiqueFamilies = GemsRepository.organiques().map { GemFamilies.baseName(it.famille) }.distinct()
        val glossaryTermCount = GemGlossary.page("fr").termes.size

        // Pas deux fois la même question dans un quiz : on retire au sort
        // tant que le sujet est déjà posé (nombre d'essais borné, un quiz
        // ciblé sur un seul type très court pouvant épuiser ses sujets).
        val asked = mutableSetOf<String>()
        return List(QUESTION_COUNT) {
            var question = generateQuestion(typePool.random(), gems, allFamilies, allOrganiqueFamilies, glossaryTermCount)
            var attempts = 0
            while (question.subjectKey in asked && attempts < MAX_REDRAWS) {
                question = generateQuestion(typePool.random(), gems, allFamilies, allOrganiqueFamilies, glossaryTermCount)
                attempts++
            }
            asked += question.subjectKey
            question
        }
    }

    private const val GENERIC_ORGANIC = "Gemme organique"

    /** Sertis tenus par des grains de métal : un pavé est aussi un serti à grains, on ne les oppose jamais. */
    internal val BEAD_SETTINGS = setOf(RingSertissage.PAVE, RingSertissage.GRAIN, RingSertissage.BRIGHT_CUT)

    /** Familles dont l'une contient l'autre, ou du même groupe : les proposer ensemble donnerait deux bonnes réponses. */
    private val RELATED_FAMILIES = listOf(
        setOf("Quartz", "Calcédoine"),
        setOf("Pyroxène", "Jadéite", "Spodumène"),
        setOf("Verre volcanique", "Tectite"),
        setOf("Calcite", "Calcaire"),
        setOf("Sodalite", "Haüyne", "Roche"),
        setOf("Épidote", "Zoïsite", "Unakite"),
        setOf("Corail", "Corail noir")
    )

    internal fun isWrongFamily(family: String, correct: String): Boolean =
        family != correct && RELATED_FAMILIES.none { family in it && correct in it }

    private val COLOR_WORDS = mapOf(
        GemColorCategory.ROUGE to listOf("roug"), GemColorCategory.ORANGE to listOf("orang"),
        GemColorCategory.JAUNE to listOf("jaun", "doré"), GemColorCategory.VERT to listOf("vert"),
        GemColorCategory.BLEU to listOf("bleu"), GemColorCategory.VIOLET to listOf("viol", "pourpr", "mauv", "lilas"),
        GemColorCategory.ROSE to listOf("rose", "rosé"), GemColorCategory.INCOLORE to listOf("incolor", "blanc"),
        GemColorCategory.BRUN to listOf("brun", "marron"), GemColorCategory.NOIR to listOf("noir"),
        GemColorCategory.MULTICOLORE to listOf("multicolor", "arc-en-ciel", "toutes les couleurs")
    )

    /** Couleurs que la fiche de la gemme ne lui donne nulle part : les seules mauvaises réponses honnêtes. */
    internal fun wrongColors(gem: Gem): List<GemColorCategory> {
        val text = listOf(gem.nom, gem.nomLatin, gem.descriptionCourte, gem.descriptionLongue, gem.particularites).joinToString(" ").lowercase()
        return GemColorCategory.entries.filter { c -> c != gem.couleur && COLOR_WORDS.getValue(c).none { it in text } }
    }

    private fun generateQuestion(
        type: QuizQuestionType,
        gems: List<Gem>,
        allFamilies: List<String>,
        allOrganiqueFamilies: List<String>,
        glossaryTermCount: Int
    ): QuizQuestion = when (type) {
        QuizQuestionType.FOSSILE_FAMILLE -> {
            val fossile = FossilesRepository.all().random()
            val choices = (FossileFamille.entries.filter { it != fossile.famille }.shuffled().take(3) + fossile.famille).shuffled()
            QuizQuestion(
                type = QuizQuestionType.FOSSILE_FAMILLE,
                fossileId = fossile.id,
                correctIndex = choices.indexOf(fossile.famille),
                choiceKeys = choices.map { it.name }
            )
        }
        QuizQuestionType.COQUILLAGE_FAMILLE -> {
            val coquillage = CoquillagesRepository.all().random()
            val choices = (CoquillageFamille.entries.filter { it != coquillage.famille }.shuffled().take(3) + coquillage.famille).shuffled()
            QuizQuestion(
                type = QuizQuestionType.COQUILLAGE_FAMILLE,
                coquillageId = coquillage.id,
                correctIndex = choices.indexOf(coquillage.famille),
                choiceKeys = choices.map { it.name }
            )
        }
        QuizQuestionType.METEORITE_FAMILLE -> {
            val meteorite = MeteoritesRepository.all().random()
            val choices = (MeteoriteFamille.entries.filter { it != meteorite.famille }.shuffled().take(3) + meteorite.famille).shuffled()
            QuizQuestion(
                type = QuizQuestionType.METEORITE_FAMILLE,
                meteoriteId = meteorite.id,
                correctIndex = choices.indexOf(meteorite.famille),
                choiceKeys = choices.map { it.name }
            )
        }
        QuizQuestionType.COULEUR -> {
            val gem = gems.random()
            val choices = (wrongColors(gem).shuffled().take(3) + gem.couleur).shuffled()
            QuizQuestion(
                type = QuizQuestionType.COULEUR,
                gemId = gem.id,
                correctIndex = choices.indexOf(gem.couleur),
                choiceKeys = choices.map { it.name }
            )
        }
        QuizQuestionType.FAMILLE -> {
            // les gemmes organiques n'ont pas de famille minérale : elles ont leur propre question
            val gem = GemsRepository.minerals().random()
            val correctFamille = GemFamilies.baseName(gem.famille)
            val choices = (allFamilies.filter { isWrongFamily(it, correctFamille) }.shuffled().take(3) + correctFamille).shuffled()
            QuizQuestion(
                type = QuizQuestionType.FAMILLE,
                gemId = gem.id,
                correctIndex = choices.indexOf(correctFamille),
                choiceKeys = choices
            )
        }
        QuizQuestionType.ORGANIQUE_FAMILLE -> {
            // « Gemme organique » serait vrai pour toutes : ni question, ni mauvaise réponse
            val organique = GemsRepository.organiques().filter { GemFamilies.baseName(it.famille) != GENERIC_ORGANIC }.random()
            val correctFamille = GemFamilies.baseName(organique.famille)
            val choices = (allOrganiqueFamilies.filter { it != GENERIC_ORGANIC && isWrongFamily(it, correctFamille) }.shuffled().take(3) + correctFamille).shuffled()
            QuizQuestion(
                type = QuizQuestionType.ORGANIQUE_FAMILLE,
                gemId = organique.id,
                correctIndex = choices.indexOf(correctFamille),
                choiceKeys = choices
            )
        }
        QuizQuestionType.RARETE -> {
            val gem = gems.random()
            val choices = (GemRarete.entries.filter { it != gem.rarete }.shuffled().take(3) + gem.rarete).shuffled()
            QuizQuestion(
                type = QuizQuestionType.RARETE,
                gemId = gem.id,
                correctIndex = choices.indexOf(gem.rarete),
                choiceKeys = choices.map { it.name }
            )
        }
        QuizQuestionType.GLOSSAIRE -> {
            val correctTermIndex = (0 until glossaryTermCount).random()
            val choices = ((0 until glossaryTermCount).filter { it != correctTermIndex }.shuffled().take(3) + correctTermIndex).shuffled()
            QuizQuestion(
                type = QuizQuestionType.GLOSSAIRE,
                correctIndex = choices.indexOf(correctTermIndex),
                glossaryChoiceIndices = choices
            )
        }
        QuizQuestionType.RING_CUT -> {
            val shape = RingCutShape.entries.random()
            val choices = (RingCutShape.entries.filter { it != shape }.shuffled().take(3) + shape).shuffled()
            QuizQuestion(
                type = QuizQuestionType.RING_CUT,
                correctIndex = choices.indexOf(shape),
                choiceKeys = choices.map { it.name }
            )
        }
        QuizQuestionType.RING_SERTISSAGE -> {
            val sertissage = RingSertissage.entries.random()
            val choices = (RingSertissage.entries.filter { it != sertissage && !(it in BEAD_SETTINGS && sertissage in BEAD_SETTINGS) }.shuffled().take(3) + sertissage).shuffled()
            QuizQuestion(
                type = QuizQuestionType.RING_SERTISSAGE,
                correctIndex = choices.indexOf(sertissage),
                choiceKeys = choices.map { it.name }
            )
        }
    }
}
