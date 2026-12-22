package fr.gemsofrod.assistant.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Thème sombre de Saphir (demande de Sébastien du 13/12/2026 : « beaucoup
 * plus beau et sombre ») : nuit bleutée, reflets saphir, or champagne pour
 * la maison, titres à empattements comme le reste de Gems of Rod. */
object Saphir {
    val Night = Color(0xFF07080D)
    val Deep = Color(0xFF0D1020)
    val Surface = Color(0xFF151827)
    val SurfaceHigh = Color(0xFF1D2135)
    val Line = Color(0xFF2A2F48)
    val Sapphire = Color(0xFF4F7DF3)
    val SapphireDeep = Color(0xFF1B2F7A)
    val Gold = Color(0xFFD9B872)
    val GoldDeep = Color(0xFF8C6D2F)
    val Ivory = Color(0xFFEEE8DA)
    val Muted = Color(0xFF9AA0B8)
    val Ruby = Color(0xFFE0566B)
    val RubyDeep = Color(0xFF3A1520)

    /** Fond des écrans : dégradé de nuit vers bleu saphir très sombre. */
    val Background = Brush.verticalGradient(listOf(Deep, Night, Night))

    /** Bulle de Sébastien : or doux. */
    val UserBubble = Brush.linearGradient(listOf(Color(0xFF3B3020), Color(0xFF2A2218)))

    /** Bouton principal : saphir lumineux. */
    val SapphireGlow = Brush.linearGradient(listOf(Color(0xFF6E95FF), Sapphire, SapphireDeep))
}

private val Colors = darkColorScheme(
    primary = Saphir.Gold,
    onPrimary = Color(0xFF1C1408),
    secondary = Saphir.Sapphire,
    onSecondary = Color.White,
    background = Saphir.Night,
    onBackground = Saphir.Ivory,
    surface = Saphir.Surface,
    onSurface = Saphir.Ivory,
    surfaceVariant = Saphir.SurfaceHigh,
    onSurfaceVariant = Saphir.Muted,
    surfaceContainer = Saphir.Surface,
    surfaceContainerHigh = Saphir.SurfaceHigh,
    surfaceContainerHighest = Saphir.SurfaceHigh,
    outline = Saphir.Line,
    outlineVariant = Saphir.Line,
    error = Saphir.Ruby,
    errorContainer = Saphir.RubyDeep,
    onErrorContainer = Color(0xFFFFD9DE),
)

private val Serif = FontFamily.Serif

private val Type = Typography().let { base ->
    base.copy(
        headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 30.sp, letterSpacing = 0.5.sp),
        headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 24.sp),
        titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 22.sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.copy(lineHeight = 24.sp),
        labelSmall = base.labelSmall.copy(letterSpacing = 1.5.sp),
    )
}

@Composable
fun SaphirTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)
}
