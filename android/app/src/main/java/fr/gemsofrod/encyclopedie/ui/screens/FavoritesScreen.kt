package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.platform.LocalDensity
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.ui.components.JewelBox
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.velvetHollow
import fr.gemsofrod.encyclopedie.ui.motion.press3D
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import fr.gemsofrod.encyclopedie.ui.theme.GorIvory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.CoquillagesRepository
import fr.gemsofrod.encyclopedie.data.FavoriteCategory
import fr.gemsofrod.encyclopedie.data.FavoritesPdfGenerator
import fr.gemsofrod.encyclopedie.data.FavoritesRepository
import fr.gemsofrod.encyclopedie.data.FossilesRepository
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.MeteoritesRepository
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter
import fr.gemsofrod.encyclopedie.ui.shareGeneratedFile
import kotlinx.coroutines.launch

/** Une pièce de l'écrin, toutes catégories confondues. */
private data class FavoriteEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val gemColor: GemColorCategory? = null,
    val onClick: () -> Unit
)

@Composable
fun FavoritesScreen(
    onGemClick: (Gem) -> Unit,
    onFossileClick: (String) -> Unit,
    onCoquillageClick: (String) -> Unit,
    onMeteoriteClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val gems = FavoritesRepository.favoriteIds(FavoriteCategory.GEM).mapNotNull { GemsRepository.byId(it) }
    val localizedGems = gems.map { it.localized() }
    val fossileLabel = stringResource(R.string.home_fossiles_title)
    val coquillageLabel = stringResource(R.string.home_coquillages_title)
    val meteoriteLabel = stringResource(R.string.home_meteorites_title)
    val entries = localizedGems.map { gem ->
        FavoriteEntry(gem.id, gem.nom, stringResource(gem.couleur.labelRes), gem.couleur) { onGemClick(gem) }
    } + FavoritesRepository.favoriteIds(FavoriteCategory.FOSSILE).mapNotNull { FossilesRepository.byId(it) }.map { it.localized() }.map { fossile ->
        FavoriteEntry(fossile.id, fossile.nom, fossileLabel) { onFossileClick(fossile.id) }
    } + FavoritesRepository.favoriteIds(FavoriteCategory.COQUILLAGE).mapNotNull { CoquillagesRepository.byId(it) }.map { it.localized() }.map { coquillage ->
        FavoriteEntry(coquillage.id, coquillage.nom, coquillageLabel) { onCoquillageClick(coquillage.id) }
    } + FavoritesRepository.favoriteIds(FavoriteCategory.METEORITE).mapNotNull { MeteoritesRepository.byId(it) }.map { it.localized() }.map { meteorite ->
        FavoriteEntry(meteorite.id, meteorite.nom, meteoriteLabel) { onMeteoriteClick(meteorite.id) }
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isExporting by remember { mutableStateOf(false) }
    val exportChooserTitle = stringResource(R.string.favorites_export_chooser_title)

    Scaffold(
        topBar = {
            GemTopBar(
                title = stringResource(R.string.favorites_title),
                onBackClick = onBackClick,
                actions = {
                    IconButton(
                        onClick = {
                            if (isExporting || localizedGems.isEmpty()) return@IconButton
                            isExporting = true
                            scope.launch {
                                context.shareGeneratedFile("application/pdf", exportChooserTitle) {
                                    FavoritesPdfGenerator.generate(context, localizedGems)
                                }
                                isExporting = false
                            }
                        },
                        enabled = !isExporting && localizedGems.isNotEmpty()
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.IosShare, contentDescription = stringResource(R.string.favorites_export_button))
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                    WholeWordText(
                        text = stringResource(R.string.favorites_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.favorites_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            var query by remember { mutableStateOf("") }
            val displayedEntries = if (query.isBlank()) entries else entries.filter { it.title.matchesSearch(query) }

            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                CatalogSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = stringResource(R.string.catalog_search_placeholder)
                )
                if (query.isNotBlank() && displayedEntries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        Text(
                            text = stringResource(R.string.catalog_search_no_results, query),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    JewelBox(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)) {
                        // deux par rangée quand les textes sont agrandis, pour laisser la place aux noms
                        val cell = if (LocalDensity.current.fontScale > 1.1f) 128.dp else 98.dp
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(cell),
                            contentPadding = PaddingValues(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayedEntries, key = { it.id }) { entry -> FavoriteCushion(entry) }
                        }
                    }
                }
            }
        }
    }
}

/** Une pierre posée dans son creux de velours. */
@Composable
private fun FavoriteCushion(entry: FavoriteEntry) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .press3D(interaction, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(interaction, indication = null, onClick = entry.onClick)
    ) {
        val credit = GemImages.creditsFor(entry.id).let { credits ->
            credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull()
        }
        val photo = rememberSampledDrawablePainter(credit?.drawableName, 110.dp)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).velvetHollow()
        ) {
            val stone = Modifier.fillMaxSize(0.76f)
            when {
                photo != null -> Image(
                    painter = photo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = stone.clip(CircleShape).border(1.5.dp, GorGold, CircleShape)
                )
                entry.gemColor != null -> RotatingGem(category = entry.gemColor, modifier = stone)
                else -> Box(stone.background(GorGold, CircleShape))
            }
        }
        WholeWordText(
            text = entry.title,
            style = MaterialTheme.typography.titleSmall,
            color = GorIvory,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = entry.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = GorIvory.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
    }
}
