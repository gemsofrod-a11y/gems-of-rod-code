package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import java.text.BreakIterator

// En dessous, le nom deviendrait illisible : mieux vaut alors une coupure.
private const val SMALLEST_SCALE = 0.45f

/**
 * Titre ou nom dont aucun mot n'est jamais coupé en deux : quand le plus long
 * ne tient pas dans la largeur disponible (petit écran, textes agrandis dans
 * les réglages du téléphone), le texte entier rétrécit juste ce qu'il faut.
 * À utiliser pour tout nom ou titre affiché dans une carte ou une fiche.
 */
@Composable
fun WholeWordText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val full = style.merge(TextStyle(fontWeight = fontWeight, fontSize = fontSize, lineHeight = lineHeight))
    BoxWithConstraints(modifier, propagateMinConstraints = true) {
        val available = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
        val fitted = remember(text, full, available, measurer) { wholeWordStyle(text, full, available, measurer) }
        Text(text = text, style = fitted, color = color, textAlign = textAlign, maxLines = maxLines, overflow = overflow)
    }
}

/** [style] réduit si besoin pour que chaque mot de [text] tienne dans [maxWidth] pixels. */
internal fun wholeWordStyle(text: String, style: TextStyle, maxWidth: Int, measurer: TextMeasurer): TextStyle {
    if (maxWidth == Int.MAX_VALUE || maxWidth <= 0 || !style.fontSize.isSpecified) return style
    val words = unbreakableParts(text)
    fun widest(candidate: TextStyle) =
        words.maxOfOrNull { measurer.measure(it, candidate, softWrap = false, maxLines = 1).size.width } ?: 0

    var scale = 1f
    var candidate = style
    // La largeur n'est pas exactement proportionnelle à la taille : on vérifie, et on resserre au besoin.
    repeat(6) {
        val width = widest(candidate)
        if (width <= maxWidth || scale <= SMALLEST_SCALE) return candidate
        scale = (scale * maxWidth / width * 0.985f).coerceAtLeast(SMALLEST_SCALE)
        candidate = style.copy(
            fontSize = style.fontSize * scale,
            lineHeight = if (style.lineHeight.isSpecified) style.lineHeight * scale else style.lineHeight
        )
    }
    return candidate
}

/** Morceaux entre lesquels un retour à la ligne est permis (espaces, traits d'union, idéogrammes chinois). */
internal fun unbreakableParts(text: String): List<String> {
    val breaks = BreakIterator.getLineInstance()
    breaks.setText(text)
    val parts = mutableListOf<String>()
    var start = breaks.first()
    var end = breaks.next()
    while (end != BreakIterator.DONE) {
        parts += text.substring(start, end).trim()
        start = end
        end = breaks.next()
    }
    return parts.filter { it.isNotEmpty() }
}
