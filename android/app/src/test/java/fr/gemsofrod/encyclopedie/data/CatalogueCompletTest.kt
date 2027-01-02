package fr.gemsofrod.encyclopedie.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Chaque pierre du catalogue a toutes ses rubriques, dans les 9 langues. */
class CatalogueCompletTest {
    private val langues = listOf("en", "es", "it", "de", "pt", "ru", "nl", "zh")
    private val gems = GemsRepository.gems

    private fun check(what: String, missing: List<String>) = assertTrue("$what : $missing", missing.isEmpty())

    @Test
    fun idsAreUnique() = assertEquals(gems.size, gems.map { it.id }.distinct().size)

    @Test
    fun everyGemIsTranslated() = check(
        "fiches non traduites",
        langues.flatMap { l ->
            gems.filter { GemLocalization.localize(it, l).descriptionLongue == it.descriptionLongue }.map { "${it.id}/$l" }
        }
    )

    @Test
    fun everyGemHasItsDeepSections() = check(
        "rubriques approfondies absentes",
        gems.flatMap { gem ->
            val texts = (langues + "fr").map { it to GemDetailsRepository.detailsFor(gem.id, it) }
            val french = texts.last().second
            texts.filter { (l, d) -> d == null || d.gisements.isBlank() || (l != "fr" && d.formation == french?.formation) }
                .map { "${gem.id}/${it.first}" }
        }
    )

    @Test
    fun inclusionsAreTranslated() = check(
        "inclusions non traduites",
        gems.flatMap { gem ->
            val french = GemLocalization.localizeInclusions(gem.id, "fr") ?: return@flatMap emptyList()
            langues.filter { GemLocalization.localizeInclusions(gem.id, it) == french }.map { "${gem.id}/$it" }
        }
    )

    @Test
    fun diagnosticsUseTheKnownWords() = check(
        "valeur hors liste",
        gems.flatMap { gem ->
            val d = GemDiagnostics.data[gem.id] ?: return@flatMap listOf("${gem.id} sans diagnostic")
            buildList {
                if (d.transparence !in AnalysisVocabulary.TRANSPARENCE) add("${gem.id} ${d.transparence}")
                if (d.pleochroisme !in AnalysisVocabulary.PLEOCHROISME) add("${gem.id} ${d.pleochroisme}")
                if (d.fluorescence !in AnalysisVocabulary.FLUORESCENCE) add("${gem.id} ${d.fluorescence}")
                if (d.typeInclusion.isNotBlank() && d.typeInclusion !in AnalysisVocabulary.TYPE_INCLUSION) add("${gem.id} ${d.typeInclusion}")
            }
        }
    )

    @Test
    fun everyGemHasItsLithoEntry() = check("sans conseils", gems.map { it.id } - LithoGuideData.entries.keys)

    @Test
    fun familiesAndCountriesAreTranslated() {
        val labels = gems.map { GemFamilies.baseName(it.famille) } + GemOrigins.groups().map { it.first }
        check("libellés sans traduction", labels.distinct().filter { LabelLocalization.localize(it, "ru") == it })
    }

    @Test
    fun everyCountryIsOnTheGlobe() = check("hors du globe", GemOrigins.groups().map { it.first }.filter { OriginPlaces.of(it) == null })
}
