package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.AchievementStats
import fr.gemsofrod.encyclopedie.data.Achievements
import fr.gemsofrod.encyclopedie.data.AchievementsRepository
import fr.gemsofrod.encyclopedie.data.Badge
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.localizedBadgeDescription
import fr.gemsofrod.encyclopedie.ui.localizedBadgeTitle
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D

/**
 * Liste des succès à débloquer en explorant le catalogue, en ajoutant des
 * favoris et en jouant au quiz gemmologique. Purement local (aucun compte,
 * aucun classement) : la progression sert à donner envie d'explorer
 * l'app, pas à comparer les utilisateurs entre eux.
 */
@Composable
fun AchievementsScreen(onBackClick: () -> Unit) {
    val stats = AchievementsRepository.stats()
    val unlockedCount = Achievements.BADGES.count { AchievementsRepository.isUnlocked(it) }

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.achievements_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WholeWordText(
                text = stringResource(R.string.achievements_progress_summary, unlockedCount, Achievements.BADGES.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            LinearProgressIndicator(
                progress = { unlockedCount.toFloat() / Achievements.BADGES.size },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
            )
            Achievements.BADGES.forEach { badge -> BadgeCard(badge, stats) }
        }
    }
}

@Composable
private fun BadgeCard(badge: Badge, stats: AchievementStats) {
    val unlocked = AchievementsRepository.isUnlocked(badge)
    val isMasked = badge.secret && !unlocked
    val progress = badge.progress(stats).coerceAtMost(badge.threshold)
    val containerColor = if (unlocked) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (unlocked) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    var turns by remember { mutableIntStateOf(0) }
    GemCard(
        // Toucher un succès obtenu fait tourner sa médaille.
        onClick = { turns++ },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Medal(emoji = if (isMasked) "❔" else badge.emoji, unlocked = unlocked, turns = turns)
            Column(modifier = Modifier.weight(1f)) {
                WholeWordText(
                    text = if (isMasked) stringResource(R.string.achievement_secret_title) else localizedBadgeTitle(badge),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
                Text(
                    text = if (isMasked) {
                        stringResource(R.string.achievement_secret_desc)
                    } else {
                        localizedBadgeDescription(badge)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unlocked) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!unlocked && !badge.secret) {
                    LinearProgressIndicator(
                        progress = { progress.toFloat() / badge.threshold.coerceAtLeast(1) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp).height(5.dp).clip(CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.achievement_progress_format, progress, badge.threshold),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (unlocked) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = contentColor)
            } else {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Médaille du succès : dorée une fois obtenue (elle fait un tour à chaque appui), éteinte avant. */
@Composable
private fun Medal(emoji: String, unlocked: Boolean, turns: Int) {
    val motion = LocalMotion3D.current
    val angle by animateFloatAsState(
        targetValue = if (motion && unlocked) turns * 360f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 60f),
        label = "medal"
    )
    val face = if (unlocked) {
        Brush.sweepGradient(MEDAL_GOLD)
    } else {
        SolidColor(MaterialTheme.colorScheme.surfaceVariant)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .graphicsLayer {
                rotationY = angle
                cameraDistance = 12f
            }
            .size(56.dp)
            .background(face, CircleShape)
            .padding(4.dp)
            .background(
                if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                CircleShape
            )
    ) {
        Text(text = emoji, fontSize = 25.sp, modifier = Modifier.alpha(if (unlocked) 1f else 0.35f))
    }
}

private val MEDAL_GOLD = listOf(
    Color(0xFFF6E3A8), Color(0xFFB08D3E), Color(0xFFFFF2C9), Color(0xFF9A7628), Color(0xFFEBD089), Color(0xFFB08D3E), Color(0xFFF6E3A8)
)
