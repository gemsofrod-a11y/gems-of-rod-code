package fr.gemsofrod.encyclopedie.data

/**
 * Lit un nombre tel qu'on le tape ou qu'un tableur l'écrit : virgule ou point
 * décimal, espaces de milliers (y compris insécables), « € » ou « ct » en fin
 * de champ. Quand les deux séparateurs sont présents, le dernier est le
 * décimal (« 1.250,50 » comme « 1,250.50 » valent 1250,5) ; un même séparateur
 * répété ne peut être qu'un séparateur de milliers. Renvoie null si le texte
 * n'est pas un nombre fini.
 */
fun String.toDecimalOrNull(): Double? {
    val compact = filterNot { it.isWhitespace() || it == '\u00A0' || it == '\u202F' }
        .removeSuffix("€")
        .removeSuffix("ct")
    if (compact.isEmpty()) return null
    val comma = compact.lastIndexOf(',')
    val dot = compact.lastIndexOf('.')
    val normalized = when {
        comma >= 0 && dot >= 0 && comma > dot -> compact.replace(".", "").replace(',', '.')
        comma >= 0 && dot >= 0 -> compact.replace(",", "")
        compact.count { it == ',' } > 1 -> compact.replace(",", "")
        compact.count { it == '.' } > 1 -> compact.replace(".", "")
        else -> compact.replace(',', '.')
    }
    // toDoubleOrNull accepte aussi « NaN », « 1e5 » ou « 0x1p3 » : hors sujet ici
    if (normalized.any { it !in '0'..'9' && it != '.' && it != '-' && it != '+' }) return null
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}
