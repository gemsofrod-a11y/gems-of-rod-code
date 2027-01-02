package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.NewsRepository
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.MenuCard
import fr.gemsofrod.encyclopedie.ui.components.NewBadge
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.motion.rememberDeviceTilt

/**
 * Écran d'entrée de la Gemmologie : recherche globale, et choix du mode de
 * classement du catalogue (couleur ou pays d'origine).
 */
@Composable
fun GemmologieMenuScreen(
    onCouleurClick: () -> Unit,
    onPaysClick: () -> Unit,
    onComparerClick: () -> Unit,
    onGlobeGameClick: () -> Unit,
    onRochesMeresClick: () -> Unit,
    onCristauxClick: () -> Unit,
    onLieuxClick: () -> Unit,
    onGemClick: (Gem) -> Unit,
    onBackClick: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) { if (query.isBlank()) emptyList() else GemsRepository.search(query) }

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.home_gemmologie_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search_gems_placeholder)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear))
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            if (query.isBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MenuCard(
                        title = stringResource(R.string.gemmologie_couleur_title),
                        subtitle = stringResource(R.string.gemmologie_couleur_subtitle),
                        icon = Icons.Filled.Palette,
                        newsKey = "couleur_list",
                        onClick = onCouleurClick
                    )
                    MenuCard(
                        title = stringResource(R.string.gemmologie_pays_title),
                        subtitle = stringResource(R.string.gemmologie_pays_subtitle),
                        icon = Icons.Filled.Public,
                        onClick = onPaysClick
                    )
                    MenuCard(
                        title = stringResource(R.string.places_title),
                        subtitle = stringResource(R.string.places_subtitle),
                        icon = Icons.Filled.Place,
                        newsKey = "world_places",
                        onClick = onLieuxClick
                    )
                    MenuCard(
                        title = stringResource(R.string.gemmologie_comparer_title),
                        subtitle = stringResource(R.string.gemmologie_comparer_subtitle),
                        icon = Icons.AutoMirrored.Filled.CompareArrows,
                        onClick = onComparerClick
                    )
                    MenuCard(
                        title = stringResource(R.string.globe_game_title),
                        subtitle = stringResource(R.string.globe_game_subtitle),
                        icon = Icons.Filled.TravelExplore,
                        onClick = onGlobeGameClick
                    )
                    MenuCard(
                        title = stringResource(R.string.gemmologie_roches_meres_title),
                        subtitle = stringResource(R.string.gemmologie_roches_meres_subtitle),
                        icon = Icons.Filled.Landscape,
                        onClick = onRochesMeresClick
                    )
                    MenuCard(
                        title = stringResource(R.string.gemmologie_crystal_systems_title),
                        subtitle = stringResource(R.string.gemmologie_crystal_systems_subtitle),
                        icon = Icons.Filled.Hexagon,
                        newsKey = "crystal_systems",
                        onClick = onCristauxClick
                    )
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = stringResource(R.string.search_no_results, query),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results, key = { it.id }) { gem ->
                        SearchResultRow(gem = gem, onClick = { onGemClick(gem) })
                    }
                }
            }
        }
    }
}

/** Grille des catégories de couleur, atteinte depuis le bouton "Couleur" de la Gemmologie. */
@Composable
fun ColorListScreen(onCategoryClick: (GemColorCategory) -> Unit, onBackClick: () -> Unit) {
    val tilt = rememberDeviceTilt()
    val counts = remember { GemColorCategory.entries.associateWith { GemsRepository.countByColor(it) } }
    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.gemmologie_couleur_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(GemColorCategory.entries) { category ->
                CategoryCard(
                    category = category,
                    count = counts.getValue(category),
                    tilt = tilt,
                    onClick = { onCategoryClick(category) }
                )
            }
        }
    }
}

@Composable
private fun SearchResultRow(gem: Gem, onClick: () -> Unit) {
    val localizedGem = gem.localized()
    GemCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RotatingGem(category = gem.couleur, phase = gem.id.length * 5f, modifier = Modifier.size(42.dp))
            Column(modifier = Modifier.weight(1f)) {
                NewBadge(NewsRepository.gem(gem.id), Modifier.padding(bottom = 4.dp))
                WholeWordText(
                    text = localizedGem.nom,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(gem.couleur.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Une couleur du catalogue : une pierre taillée de cette couleur tourne au-dessus de son nom. */
@Composable
private fun CategoryCard(category: GemColorCategory, count: Int, tilt: State<Offset>, onClick: () -> Unit) {
    GemCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.18f)
                .background(Color(0xFF16211A))
                .background(
                    Brush.radialGradient(listOf(category.swatch.copy(alpha = 0.62f), category.swatch.copy(alpha = 0.08f)))
                )
        ) {
            RotatingGem(
                category = category,
                spinning = true,
                phase = category.ordinal * 17f,
                tilt = tilt,
                modifier = Modifier.fillMaxSize().padding(6.dp)
            )
            NewBadge(NewsRepository.color(category), Modifier.align(Alignment.TopStart).padding(8.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
            WholeWordText(
                text = stringResource(category.labelRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pluralStringResource(R.plurals.gem_count, count, count),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
