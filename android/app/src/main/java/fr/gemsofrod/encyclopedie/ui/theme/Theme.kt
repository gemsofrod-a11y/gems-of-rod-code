package fr.gemsofrod.encyclopedie.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import fr.gemsofrod.encyclopedie.data.ThemeMode
import fr.gemsofrod.encyclopedie.data.ThemeRepository
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import fr.gemsofrod.encyclopedie.ui.motion.rememberMotion3D

// Les deux palettes définissent tous les rôles Material : un rôle oublié
// retombe sur le violet et le rose par défaut de Material 3.
private val GorDarkColors = darkColorScheme(
    primary = GorGold,
    onPrimary = GorInk,
    primaryContainer = Color(0xFF4A3D1E),
    onPrimaryContainer = Color(0xFFF3E3BB),
    inversePrimary = GorBronze,
    secondary = GorVerdigris,
    onSecondary = GorInk,
    secondaryContainer = Color(0xFF34503F),
    onSecondaryContainer = Color(0xFFD8E8DD),
    // Le grenat de la marque disparaît sur le vert nuit (textes, courbes) :
    // en thème sombre, l'accent est un grenat éclairci.
    tertiary = Color(0xFFDC8C9C),
    onTertiary = Color(0xFF3A0E1A),
    tertiaryContainer = Color(0xFF4A2430),
    onTertiaryContainer = Color(0xFFF4DDE0),
    background = GorBottleGreen,
    onBackground = GorIvory,
    surface = GorBottleGreenSurface,
    onSurface = GorIvory,
    surfaceVariant = GorBottleGreenSurfaceVariant,
    onSurfaceVariant = GorSage,
    surfaceTint = GorGold,
    inverseSurface = GorParchment,
    inverseOnSurface = GorInk,
    error = Color(0xFFF0A8A0),
    onError = Color(0xFF4A1210),
    errorContainer = Color(0xFF6B2A28),
    onErrorContainer = Color(0xFFFADCD8),
    outline = Color(0xFF7F9486),
    outlineVariant = Color(0xFF3F5747),
    scrim = Color.Black,
    surfaceBright = Color(0xFF35503F),
    surfaceDim = Color(0xFF18261D),
    surfaceContainerLowest = Color(0xFF18261D),
    surfaceContainerLow = Color(0xFF223329),
    surfaceContainer = Color(0xFF26392D),
    surfaceContainerHigh = Color(0xFF2B4033),
    surfaceContainerHighest = Color(0xFF31483A)
)

private val GorLightColors = lightColorScheme(
    // L'or clair de la marque est illisible en texte sur le parchemin
    // (contraste 1,5) : en thème clair, l'accent est un bronze doré (4,6).
    primary = GorBronze,
    onPrimary = Color(0xFFFFFBF2),
    primaryContainer = Color(0xFFF0DFB4),
    onPrimaryContainer = Color(0xFF3A2A06),
    inversePrimary = GorGold,
    secondary = GorBottleGreen,
    onSecondary = GorIvory,
    secondaryContainer = Color(0xFFD5E2D8),
    onSecondaryContainer = Color(0xFF16241B),
    tertiary = GorGarnet,
    onTertiary = GorIvory,
    tertiaryContainer = Color(0xFFEBD8CC),
    onTertiaryContainer = Color(0xFF4A1220),
    background = GorParchment,
    onBackground = GorInk,
    surface = Color(0xFFFFFBF2),
    onSurface = GorInk,
    surfaceVariant = GorParchmentVariant,
    onSurfaceVariant = Color(0xFF55493F),
    surfaceTint = GorBronze,
    inverseSurface = GorBottleGreen,
    inverseOnSurface = GorIvory,
    error = Color(0xFF9C2F2A),
    onError = Color(0xFFFFFBF2),
    errorContainer = Color(0xFFF6D9D2),
    onErrorContainer = Color(0xFF4A1210),
    outline = Color(0xFF8A7B66),
    outlineVariant = Color(0xFFD6CAB0),
    scrim = Color.Black,
    surfaceBright = Color(0xFFFFFBF2),
    surfaceDim = Color(0xFFDDD4BD),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF8EC),
    surfaceContainer = Color(0xFFF8F2E3),
    surfaceContainerHigh = Color(0xFFF3ECDA),
    surfaceContainerHighest = Color(0xFFEDE5D0)
)

@Composable
fun GemsEncyclopedieTheme(
    content: @Composable () -> Unit
) {
    val darkTheme = when (ThemeRepository.mode) {
        ThemeMode.SYSTEME -> isSystemInDarkTheme()
        ThemeMode.CLAIR -> false
        ThemeMode.SOMBRE -> true
    }
    val colors = if (darkTheme) GorDarkColors else GorLightColors
    CompositionLocalProvider(LocalMotion3D provides rememberMotion3D()) {
        MaterialTheme(
            colorScheme = colors,
            typography = GorTypography,
            content = content
        )
    }
}
