package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.AchievementsRepository
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.GlobeGame
import fr.gemsofrod.encyclopedie.data.GlobeGuess
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.GuessGlobe
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.localizedLabel
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter
import fr.gemsofrod.encyclopedie.ui.theme.GorGold

/**
 * « Tour du monde des gemmes » : une pierre s'affiche, on touche sur le globe
 * un pays d'où elle vient. Règles et tirage dans [GlobeGame].
 */
@Composable
fun GlobeGameScreen(onBackClick: () -> Unit, newGame: () -> GlobeGame = { GlobeGame.create() }) {
    var game by remember { mutableStateOf(newGame()) }
    // GlobeGame n'est pas observable : ce compteur redessine l'écran après chaque coup
    var move by remember(game) { mutableIntStateOf(0) }
    var outcome by remember(game) { mutableStateOf<GlobeGuess?>(null) }
    var wrong by remember(game) { mutableStateOf(emptySet<String>()) }

    Scaffold(
        topBar = { GemTopBar(title = stringResource(R.string.globe_game_title), onBackClick = onBackClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val question = remember(game, move) { game.question }
        if (question == null) {
            GameResult(game.score, game.maxScore, Modifier.padding(padding)) { game = newGame() }
            return@Scaffold
        }
        val finished = outcome == GlobeGuess.RIGHT || outcome == GlobeGuess.WRONG
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(padding).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        ) {
            LinearProgressIndicator(
                progress = { (game.round + if (finished) 1 else 0) / game.questions.size.toFloat() },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            StoneQuestion(question.gem, game.score, game.maxScore)
            GuessGlobe(
                candidates = if (finished) emptySet() else game.candidates,
                right = if (finished) question.answers.keys else emptySet(),
                wrong = wrong,
                target = if (finished) question.answers.keys.first() else null,
                onCountryClick = { key ->
                    if (!finished) {
                        outcome = game.guess(key)
                        if (outcome != GlobeGuess.RIGHT) wrong = wrong + key
                        move++
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .premiumCardBorder(RoundedCornerShape(20.dp))
            )
            // hauteur réservée : le globe ne bouge pas quand le message change
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().heightIn(min = 108.dp)
            ) {
                val places = question.answers.values.map { localizedLabel(it) }.sorted().joinToString(", ")
                Text(
                    text = when (outcome) {
                        null -> stringResource(R.string.globe_game_help)
                        GlobeGuess.SECOND_CHANCE -> stringResource(R.string.globe_game_hint)
                        GlobeGuess.RIGHT -> stringResource(R.string.globe_game_right, places)
                        GlobeGuess.WRONG -> stringResource(R.string.globe_game_wrong, places)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                if (finished) {
                    Button(onClick = {
                        game.next()
                        outcome = null
                        wrong = emptySet()
                        move++
                        if (game.question == null) AchievementsRepository.recordGlobeGameCompleted(game.score, game.maxScore)
                    }) { Text(stringResource(R.string.guided_next_button)) }
                }
            }
        }
    }
}

@Composable
private fun StoneQuestion(gem: Gem, score: Int, maxScore: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        val credits = GemImages.creditsFor(gem.id)
        val photo = rememberSampledDrawablePainter(
            (credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull())?.drawableName, 76.dp
        )
        if (photo != null) {
            Image(
                painter = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(76.dp).clip(CircleShape).border(2.dp, GorGold, CircleShape)
            )
        } else {
            RotatingGem(category = gem.couleur, spinning = true, modifier = Modifier.size(76.dp))
        }
        Column(Modifier.weight(1f)) {
            WholeWordText(
                text = gem.localized().nom,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.globe_game_question),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.quiz_score_title, score, maxScore),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun GameResult(score: Int, maxScore: Int, modifier: Modifier, onReplay: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            RotatingGem(
                category = GemColorCategory.MULTICOLORE,
                spinning = true, draggable = true, modifier = Modifier.fillMaxSize()
            )
        }
        WholeWordText(
            text = stringResource(R.string.quiz_score_title, score, maxScore),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(
                when {
                    score >= maxScore * 0.85f -> R.string.quiz_result_excellent
                    score >= maxScore * 0.5f -> R.string.quiz_result_good
                    else -> R.string.quiz_result_encourage
                }
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Button(onClick = onReplay) { Text(stringResource(R.string.quiz_restart_button)) }
    }
}
