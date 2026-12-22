package fr.gemsofrod.encyclopedie.data

import java.text.Normalizer

private val COMBINING_MARKS = Regex("\\p{Mn}+")

/** Texte sans accents ni majuscules, pour comparer une recherche tapée vite au clavier. */
fun String.searchable(): String =
    COMBINING_MARKS.replace(Normalizer.normalize(this, Normalizer.Form.NFD), "").lowercase()

/**
 * Vrai si le texte contient la recherche, sans tenir compte des accents
 * (« emeraude » trouve « Émeraude »), des majuscules, ni de l'espace que le
 * clavier ajoute après un mot suggéré.
 */
fun String.matchesSearch(query: String): Boolean = searchable().contains(query.trim().searchable())
