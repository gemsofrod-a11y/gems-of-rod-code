package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import fr.gemsofrod.encyclopedie.ui.motion.cubePage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

// Écran couché ou clavier ouvert sur un petit téléphone : la liste passe avant l'en-tête.
private const val MIN_HEIGHT_FOR_HEADER = 480

/**
 * Rubriques voisines (signes, chakras, pays…) que l'on parcourt en glissant
 * d'une carte à la suivante. L'en-tête [header] suit le doigt ; ses flèches,
 * ou un glissement sur lui, font aussi passer à la rubrique voisine.
 */
@Composable
fun SectionPagerScreen(
    titles: List<String>,
    initialPage: Int,
    headerHeight: Dp,
    arrowColor: Color,
    onBackClick: () -> Unit,
    header: @Composable BoxScope.(PagerState) -> Unit,
    page: @Composable (Int) -> Unit
) {
    val state = rememberPagerState(initialPage.coerceIn(0, titles.lastIndex.coerceAtLeast(0))) { titles.size }
    val scope = rememberCoroutineScope()
    fun move(step: Int) {
        val target = state.currentPage + step
        if (target in titles.indices) scope.launch { state.animateScrollToPage(target) }
    }
    Scaffold(
        topBar = { GemTopBar(title = titles.getOrElse(state.currentPage) { "" }, onBackClick = onBackClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (titles.size > 1 && LocalConfiguration.current.screenHeightDp >= MIN_HEIGHT_FOR_HEADER) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(headerHeight)
                        .pointerInput(titles) {
                            var travelled = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { travelled = 0f },
                                onDragEnd = { if (abs(travelled) > 32.dp.toPx()) move(if (travelled < 0f) 1 else -1) }
                            ) { change, amount ->
                                change.consume()
                                travelled += amount
                            }
                        }
                ) {
                    header(state)
                    HeaderArrow(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.guided_previous_button),
                        arrowColor, state.currentPage > 0, Modifier.align(Alignment.CenterStart)
                    ) { move(-1) }
                    HeaderArrow(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.guided_next_button),
                        arrowColor, state.currentPage < titles.lastIndex, Modifier.align(Alignment.CenterEnd)
                    ) { move(1) }
                }
            }
            HorizontalPager(state = state, modifier = Modifier.fillMaxSize().clipToBounds()) { index ->
                Box(Modifier.fillMaxSize().cubePage(state, index)) { page(index) }
            }
        }
    }
}

@Composable
private fun HeaderArrow(
    icon: ImageVector,
    description: String,
    color: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    if (!enabled) return
    IconButton(onClick = onClick, modifier = modifier.zIndex(20f).padding(horizontal = 14.dp)) {
        Icon(icon, contentDescription = description, tint = color, modifier = Modifier.size(30.dp))
    }
}

/** Manège de médaillons : celui de la page affichée est devant, ses voisins tournent vers le fond. */
@Composable
fun MedallionCarousel(labels: List<String>, state: PagerState, modifier: Modifier = Modifier) {
    val motion = LocalMotion3D.current
    val scope = rememberCoroutineScope()
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val reach = maxWidth * 0.42f
        val current = state.currentPage
        for (i in (current - 3).coerceAtLeast(0)..(current + 3).coerceAtMost(labels.lastIndex)) {
            key(i) {
                SectionMedallion(
                    label = labels[i],
                    size = 88.dp,
                    modifier = Modifier
                        .zIndex(10f - abs(i - current))
                        .graphicsLayer {
                            val away = i - (state.currentPage + state.currentPageOffsetFraction)
                            val angle = (away * 40f).coerceIn(-90f, 90f)
                            val radians = angle * PI.toFloat() / 180f
                            translationX = sin(radians) * reach.toPx()
                            val near = cos(radians)
                            val shrink = 0.42f + 0.58f * near
                            scaleX = shrink
                            scaleY = shrink
                            alpha = (near * 1.5f).coerceIn(0f, 1f)
                            if (motion) {
                                rotationY = angle * 0.8f
                                cameraDistance = 12f
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = i != current
                        ) { scope.launch { state.animateScrollToPage(i) } }
                )
            }
        }
    }
}
