package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import kotlinx.coroutines.delay

private val VELVET_LIT = Color(0xFF7A2036)
private val VELVET = Color(0xFF571627)
private val VELVET_DEEP = Color(0xFF34101A)
private val BOX_SHAPE = RoundedCornerShape(26.dp)

/**
 * Écrin de velours grenat : à l'ouverture de l'écran, le couvercle frappé d'or
 * se soulève sur sa charnière, en haut, et découvre [content]. Il ne se rejoue
 * pas au retour d'une fiche, et reste ouvert si les animations sont coupées.
 */
@Composable
fun JewelBox(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val motion = LocalMotion3D.current
    var opened by rememberSaveable { mutableStateOf(false) }
    val lid = remember { Animatable(if (opened || !motion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (lid.value < 1f) {
            delay(260)
            lid.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        }
        opened = true
    }
    Box(modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(BOX_SHAPE)
                .background(Brush.verticalGradient(listOf(VELVET_DEEP, VELVET, VELVET_LIT.copy(alpha = 0.9f))))
                .border(2.dp, GorGold, BOX_SHAPE)
                .padding(5.dp)
                .border(1.dp, GorGold.copy(alpha = 0.35f), RoundedCornerShape(21.dp)),
            content = content
        )
        val closing by remember { derivedStateOf { lid.value < 1f } }
        if (closing) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        rotationX = 98f * lid.value
                        cameraDistance = 26f
                        // passé la verticale, le couvercle n'est plus qu'une tranche
                        alpha = ((1f - lid.value) * 8f).coerceIn(0f, 1f)
                    }
                    .clip(BOX_SHAPE)
                    .background(Brush.linearGradient(listOf(Color(0xFF24382C), Color(0xFF14211A), Color(0xFF0E1712))))
                    .border(2.dp, GorGold, BOX_SHAPE)
                    .padding(14.dp)
                    .border(1.dp, GorGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Text("Gems of Rod", style = MaterialTheme.typography.headlineLarge, color = GorGold)
            }
        }
    }
}

/** Creux de velours où repose une pierre : ombre en haut, lumière en bas. */
fun Modifier.velvetHollow(): Modifier = drawBehind {
    val r = size.minDimension / 2f
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFF1F080F), VELVET_LIT), center.y - r, center.y + r), r, center
    )
    drawCircle(
        Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent), center - Offset(0f, r * 0.12f), r * 0.95f),
        r * 0.95f, center
    )
}
