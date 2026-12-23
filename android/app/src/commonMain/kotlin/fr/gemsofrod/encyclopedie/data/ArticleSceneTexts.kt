package fr.gemsofrod.encyclopedie.data

/**
 * Légendes des animations d'articles, étape par étape, dans les 9 langues :
 * une ligne par scène, « identifiant|étape 1|étape 2… ». Toute nouvelle scène
 * doit avoir sa ligne dans chaque langue (contrôlé par ArticleScenesTest).
 */
object ArticleSceneTexts {
    /** Légendes de la scène [id] ; l'anglais, puis le français servent de secours. */
    fun steps(id: String, language: String): List<String> = table(language)[id] ?: table("fr")[id].orEmpty()

    /** Libellés du lecteur : animation, lire, mettre en pause, étape. */
    fun player(language: String): List<String> = steps("ui", language)

    val languages = listOf("fr", "en", "es", "it", "de", "pt", "ru", "nl", "zh")

    internal fun table(language: String): Map<String, List<String>> = tables.getOrPut(if (language in languages) language else "en") {
        source(language).trim().lines().associate { line -> line.split('|').let { it.first() to it.drop(1) } }
    }

    private val tables = HashMap<String, Map<String, List<String>>>()

    private fun source(language: String) = when (language) {
        "fr" -> FR
        "es" -> ES
        "it" -> IT
        "de" -> DE
        "pt" -> PT
        "ru" -> RU
        "nl" -> NL
        "zh" -> ZH
        else -> EN
    }
}
