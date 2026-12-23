package fr.gemsofrod.encyclopedie.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Une question, une seule bonne réponse. */
class QuizEngineTest {
    private val questions = List(400) { QuizEngine.generateQuiz() }.flatten()

    @Test
    fun choicesAreDistinctAndHoldTheAnswer() {
        for (q in questions) {
            val choices: List<Any> = q.choiceKeys.ifEmpty { q.glossaryChoiceIndices }
            assertEquals(q.toString(), choices.size, choices.distinct().size)
            assertTrue(q.toString(), q.correctIndex in choices.indices && choices.size >= 2)
        }
    }

    @Test
    fun storedAnswerIsTheCatalogueOne() {
        for (q in questions) {
            val answer = q.choiceKeys.getOrNull(q.correctIndex) ?: continue
            val gem = q.gemId?.let { GemsRepository.byId(it)!! }
            when (q.type) {
                QuizQuestionType.COULEUR -> assertEquals(gem!!.couleur.name, answer)
                QuizQuestionType.RARETE -> assertEquals(gem!!.rarete.name, answer)
                QuizQuestionType.FAMILLE, QuizQuestionType.ORGANIQUE_FAMILLE -> assertEquals(GemFamilies.baseName(gem!!.famille), answer)
                else -> Unit
            }
        }
    }

    @Test
    fun noWrongAnswerIsAlsoTrue() {
        for (q in questions) {
            val answer = q.choiceKeys.getOrNull(q.correctIndex) ?: continue
            val wrong = q.choiceKeys - answer
            when (q.type) {
                QuizQuestionType.FAMILLE, QuizQuestionType.ORGANIQUE_FAMILLE -> {
                    assertTrue("$answer / $wrong", wrong.all { QuizEngine.isWrongFamily(it, answer) })
                    assertTrue("$answer / $wrong", "Gemme organique" !in q.choiceKeys)
                }
                QuizQuestionType.COULEUR -> {
                    val gem = GemsRepository.byId(q.gemId!!)!!
                    assertTrue("${gem.nom} : $wrong", wrong.all { GemColorCategory.valueOf(it) in QuizEngine.wrongColors(gem) })
                }
                QuizQuestionType.RING_SERTISSAGE ->
                    if (RingSertissage.valueOf(answer) in QuizEngine.BEAD_SETTINGS) {
                        assertTrue("$answer / $wrong", wrong.none { RingSertissage.valueOf(it) in QuizEngine.BEAD_SETTINGS })
                    }
                else -> Unit
            }
        }
    }

    /** Assez de mauvaises réponses pour chaque gemme : au moins deux couleurs absentes de sa fiche. */
    @Test
    fun everyGemKeepsWrongColors() {
        val poor = GemsRepository.gems.filter { QuizEngine.wrongColors(it).size < 2 }
        assertTrue("trop peu de mauvaises couleurs : ${poor.map { it.nom }}", poor.isEmpty())
    }
}
