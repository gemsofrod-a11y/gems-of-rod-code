package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified

// Assez bas pour les plus longs noms composés (« Wassermelonenturmalin ») dans la
// carte la plus étroite avec les plus grands textes : encore environ 11 sp à l'écran.
private const val SMALLEST_SCALE = 0.25f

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

/**
 * [style] réduit si besoin pour que [text] se dispose dans [maxWidth] pixels
 * sans couper un mot. On s'appuie sur la mise en page réelle plutôt que sur
 * une estimation : le découpage des lignes d'Android a ses propres arrondis.
 */
internal fun wholeWordStyle(text: String, style: TextStyle, maxWidth: Int, measurer: TextMeasurer): TextStyle {
    if (maxWidth == Int.MAX_VALUE || maxWidth <= 0 || !style.fontSize.isSpecified) return style
    fun scaled(scale: Float) = if (scale == 1f) style else style.copy(
        fontSize = style.fontSize * scale,
        lineHeight = if (style.lineHeight.isSpecified) style.lineHeight * scale else style.lineHeight
    )
    fun fits(candidate: TextStyle) =
        !splitsWord(text, measurer.measure(text, candidate, constraints = Constraints(maxWidth = maxWidth)))

    if (fits(style)) return style
    // Premier saut direct à la taille du plus long mot, puis réglage fin.
    val longest = text.split(' ', '\n', '\u00A0').maxOf { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width }
    var scale = (maxWidth.toFloat() / longest.coerceAtLeast(1)).coerceIn(SMALLEST_SCALE, 1f)
    while (scale > SMALLEST_SCALE && !fits(scaled(scale))) scale = (scale * 0.96f).coerceAtLeast(SMALLEST_SCALE)
    return scaled(scale)
}

/** Vrai si une fin de ligne tombe au milieu d'un mot (les idéogrammes chinois peuvent, eux, se séparer). */
internal fun splitsWord(text: String, layout: TextLayoutResult): Boolean =
    (0 until layout.lineCount - 1).any { line ->
        val end = layout.getLineEnd(line)
        end in 1 until text.length && text[end - 1].joinsWord() && text[end].joinsWord()
    }

private fun Char.joinsWord() = isLetterOrDigit() && !Character.isIdeographic(code)
