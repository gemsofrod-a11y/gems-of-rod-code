package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.AchievementsRepository
import fr.gemsofrod.encyclopedie.data.FavoriteCategory
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.Meteorite
import fr.gemsofrod.encyclopedie.data.MeteoriteClassificationInfo
import fr.gemsofrod.encyclopedie.data.MeteoriteFamille
import fr.gemsofrod.encyclopedie.data.MeteoriteFamilyExplainer
import fr.gemsofrod.encyclopedie.data.MeteoritesRepository
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.scene.ArticleScene
import fr.gemsofrod.encyclopedie.scene.ClassificationScenes
import fr.gemsofrod.encyclopedie.ui.components.ArticleAnimation
import fr.gemsofrod.encyclopedie.ui.components.CatalogPhotoGallery
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.FavoriteToggleButton
import fr.gemsofrod.encyclopedie.ui.components.FicheDivider
import fr.gemsofrod.encyclopedie.ui.components.FicheRow
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.MenuCard
import fr.gemsofrod.encyclopedie.ui.components.RareteBadge
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.motion.cubePage

/**
 * Écran d'entrée de la section Météorites, distincte du catalogue Gemmologie :
 * intro, accès à la page de classification, puis la liste des météorites
 * regroupées par grande famille (ferreuses, pallasites, chondrites, pièces de
 * prestige scientifique, martiennes/lunaires).
 */
@Composable
fun MeteoritesMenuScreen(
    onClassificationClick: () -> Unit,
    onComparerClick: () -> Unit,
    onMeteoriteClick: (Meteorite) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.home_meteorites_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        var query by remember { mutableStateOf("") }
        var anyResults = false

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CatalogSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.catalog_search_placeholder)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (query.isBlank()) {
                    Text(
                        text = stringResource(R.string.meteorites_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    MenuCard(stringResource(R.string.meteorites_classification_title), stringResource(R.string.meteorites_classification_subtitle), Icons.Filled.AccountTree, onClick = onClassificationClick)
                    MenuCard(stringResource(R.string.meteorite_comparer_title), stringResource(R.string.meteorite_comparer_subtitle), Icons.AutoMirrored.Filled.CompareArrows, onClick = onComparerClick)
                }

                MeteoriteFamille.entries.forEach { famille ->
                    val meteorites = MeteoritesRepository.byFamille(famille)
                        .map { it to it.localized() }
                        .filter { (_, loc) -> query.isBlank() || loc.nom.matchesSearch(query) }
                    if (meteorites.isNotEmpty()) {
                        anyResults = true
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            WholeWordText(
                                text = stringResource(famille.labelRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            meteorites.forEach { (meteorite, localizedMeteorite) ->
                                MeteoriteRow(meteorite = localizedMeteorite, onClick = { onMeteoriteClick(meteorite) })
                            }
                        }
                    }
                }

                if (query.isNotBlank() && !anyResults) {
                    Text(
                        text = stringResource(R.string.catalog_search_no_results, query),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MeteoriteRow(meteorite: Meteorite, onClick: () -> Unit) {
    GemCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .premiumCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                WholeWordText(
                    text = meteorite.nom,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = meteorite.descriptionCourte,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Page éditoriale de classification générale des météorites (sidérites, sidérolithes, aérolithes). */
@Composable
fun MeteoriteClassificationScreen(onBackClick: () -> Unit) {
    val languageCode = LocalConfiguration.current.locales[0].language
    val page = MeteoriteClassificationInfo.page(languageCode)

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.meteorites_classification_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = page.intro,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            page.familles.forEachIndexed { i, famille -> FamilyExplainerCard(famille, ClassificationScenes.meteorites[i]) }

            ClassificationDisclaimer(title = page.disclaimerTitle, body = page.disclaimerBody)
        }
    }
}

@Composable
private fun FamilyExplainerCard(famille: MeteoriteFamilyExplainer, scene: ArticleScene) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = famille.nom,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = famille.sousTypes,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            ArticleAnimation(scene)
            Text(
                text = famille.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ClassificationDisclaimer(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                WholeWordText(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

/** Fiche détaillée d'une météorite individuelle. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MeteoriteDetailScreen(meteoriteId: String, onBackClick: () -> Unit) {
    val meteoriteIds = remember { MeteoritesRepository.all().map { it.id } }
    val initialPage = remember(meteoriteId) { meteoriteIds.indexOf(meteoriteId).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialPage) { meteoriteIds.size }
    val currentMeteoriteId = meteoriteIds.getOrNull(pagerState.currentPage) ?: meteoriteId
    val meteorite = MeteoritesRepository.byId(currentMeteoriteId)?.localized()
    LaunchedEffect(currentMeteoriteId) { AchievementsRepository.recordMeteoriteViewed(currentMeteoriteId) }

    Scaffold(
        topBar = {
            GemTopBar(
                title = meteorite?.nom ?: "",
                onBackClick = onBackClick,
                actions = {
                    FavoriteToggleButton(
                        gemId = currentMeteoriteId,
                        category = FavoriteCategory.METEORITE,
                        inactiveTint = MaterialTheme.colorScheme.onBackground
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (meteoriteIds.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) { page ->
            Box(Modifier.fillMaxSize().cubePage(pagerState, page)) {
                val pageMeteorite = MeteoritesRepository.byId(meteoriteIds[page])?.localized()
                if (pageMeteorite == null) {
                    Box(modifier = Modifier.fillMaxSize())
                } else {
                    MeteoriteDetailBody(pageMeteorite)
                }
            }
        }
    }
}

@Composable
private fun MeteoriteDetailBody(meteorite: Meteorite) {
    val images = GemImages.creditsFor(meteorite.id)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (images.isNotEmpty()) {
            CatalogPhotoGallery(images)
        }

        Column {
            WholeWordText(
                text = meteorite.nom,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = meteorite.origine,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RareteBadge(rarete = meteorite.rarete)
            AssistChip(onClick = {}, label = { Text(stringResource(meteorite.famille.labelRes)) })
        }

        Text(
            text = meteorite.descriptionLongue,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                FicheRow(stringResource(R.string.meteorite_fiche_origine), meteorite.origine)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_classification), meteorite.classification)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_composition), meteorite.compositionMinerale)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_durete), meteorite.durete)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_densite), meteorite.densite)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_couleur), meteorite.couleur)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_taille), meteorite.taillePossible)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_qualite_gemme), meteorite.qualiteGemme)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_interet_joaillerie), meteorite.interetJoaillerie)
                FicheDivider()
                FicheRow(stringResource(R.string.meteorite_fiche_prix), meteorite.prixApproxGramme)
            }
        }

        CollectionDetailsSections(meteorite.id)
    }
}
