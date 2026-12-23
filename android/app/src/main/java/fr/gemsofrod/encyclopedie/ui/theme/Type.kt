package fr.gemsofrod.encyclopedie.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import fr.gemsofrod.encyclopedie.R

// « Cabinet du Soir » : Fraunces italique pour les titres (le sérieux du
// spécimen numéroté), Manrope pour le texte courant, IBM Plex Mono pour les
// références de catalogue (voir StockDetailScreen / StockListScreen).
val GorDisplayFont = FontFamily(
    Font(R.font.fraunces_italic_medium, FontWeight.Medium, FontStyle.Italic),
    Font(R.font.fraunces_italic_semibold, FontWeight.SemiBold, FontStyle.Italic)
)

val GorBodyFont = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold)
)

val GorMonoFont = FontFamily(
    Font(R.font.plexmono_regular, FontWeight.Normal),
    Font(R.font.plexmono_medium, FontWeight.Medium)
)

private fun display(weight: FontWeight, size: Int, line: Int) = TextStyle(
    fontFamily = GorDisplayFont, fontWeight = weight, fontStyle = FontStyle.Italic, fontSize = size.sp, lineHeight = line.sp
)

private fun body(weight: FontWeight, size: Int, line: Int) = TextStyle(
    fontFamily = GorBodyFont, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp
)

// Tous les styles Material sont définis : un style oublié s'afficherait en Roboto.
val GorTypography = Typography(
    displayLarge = display(FontWeight.Medium, 48, 54),
    displayMedium = display(FontWeight.Medium, 40, 46),
    displaySmall = display(FontWeight.SemiBold, 34, 40),
    headlineLarge = display(FontWeight.SemiBold, 30, 36),
    headlineMedium = display(FontWeight.SemiBold, 27, 33),
    headlineSmall = display(FontWeight.SemiBold, 23, 29),
    titleLarge = display(FontWeight.Medium, 22, 28),
    titleMedium = body(FontWeight.SemiBold, 18, 24),
    titleSmall = body(FontWeight.SemiBold, 15, 20),
    bodyLarge = body(FontWeight.Normal, 16, 24),
    bodyMedium = body(FontWeight.Normal, 14, 20),
    bodySmall = body(FontWeight.Normal, 12, 17),
    labelLarge = body(FontWeight.SemiBold, 14, 20),
    labelMedium = body(FontWeight.Medium, 12, 16),
    labelSmall = body(FontWeight.Medium, 11, 15)
)
