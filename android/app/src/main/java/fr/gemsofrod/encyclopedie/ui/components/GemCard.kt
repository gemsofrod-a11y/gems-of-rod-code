package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.ui.motion.press3D
import fr.gemsofrod.encyclopedie.ui.motion.scroll3D

/**
 * Carte touchable de l'app, en relief : elle s'incline sous le doigt avec un
 * reflet, se redresse à l'arrivée sur l'écran et bascule aux bords pendant le
 * défilement (voir [press3D] et [scroll3D]). À utiliser à la place de la
 * `Card` Material pour toute carte qui ouvre quelque chose.
 */
@Composable
fun GemCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border: BorderStroke? = bevel(),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = colors,
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp, pressedElevation = 9.dp),
        interactionSource = interactionSource,
        modifier = Modifier
            .scroll3D()
            .press3D(interactionSource, shape)
            .then(modifier),
        content = content
    )
}

/** Fine arête éclairée par le haut, qui donne son épaisseur à la carte. */
@Composable
private fun bevel(): BorderStroke {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val lit = if (dark) Color.White.copy(alpha = 0.16f) else Color.White
    val shaded = if (dark) Color.Black.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outlineVariant
    return BorderStroke(1.dp, Brush.verticalGradient(listOf(lit, shaded)))
}
