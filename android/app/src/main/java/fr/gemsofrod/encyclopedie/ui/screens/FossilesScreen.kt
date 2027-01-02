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
import fr.gemsofrod.encyclopedie.data.Fossile
import fr.gemsofrod.encyclopedie.data.FossileClassificationInfo
import fr.gemsofrod.encyclopedie.data.FossileFamille
import fr.gemsofrod.encyclopedie.data.FossileFamilyExplainer
import fr.gemsofrod.encyclopedie.data.FossilesRepository
import fr.gemsofrod.encyclopedie.data.GemImages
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
 * Écran d'entrée de la section Fossiles, distincte du catalogue Gemmologie et
 * de la section Météorites : intro, accès à la page de classification, puis
 * la liste des fossiles regroupés par grande famille (ammonites & mollusques,
 * trilobites & arthropodes, vertébrés, végétaux, ambre & insectes, coraux &
 * échinodermes).
 */
@Composable
fun FossilesMenuScreen(
    onClassificationClick: () -> Unit,
    onComparerClick: () -> Unit,
    onFossileClick: (Fossile) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.home_fossiles_title), onBackClick = onBackClick)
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
                        text = stringResource(R.string.fossiles_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    MenuCard(stringResource(R.string.fossiles_classification_title), stringResource(R.string.fossiles_classification_subtitle), Icons.Filled.AccountTree, onClick = onClassificationClick)
                    MenuCard(stringResource(R.string.fossile_comparer_title), stringResource(R.string.fossile_comparer_subtitle), Icons.AutoMirrored.Filled.CompareArrows, onClick = onComparerClick)
                }

                FossileFamille.entries.forEach { famille ->
                    val fossiles = FossilesRepository.byFamille(famille)
                        .map { it to it.localized() }
                        .filter { (_, loc) -> query.isBlank() || loc.nom.matchesSearch(query) }
                    if (fossiles.isNotEmpty()) {
                        anyResults = true
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            WholeWordText(
                                text = stringResource(famille.labelRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            fossiles.forEach { (fossile, localizedFossile) ->
                                FossileRow(fossile = localizedFossile, onClick = { onFossileClick(fossile) })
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
private fun FossileRow(fossile: Fossile, onClick: () -> Unit) {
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
                    text = fossile.nom,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = fossile.descriptionCourte,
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

/** Page éditoriale de classification générale des fossiles (ammonites, trilobites, vertébrés...). */
@Composable
fun FossileClassificationScreen(onBackClick: () -> Unit) {
    val languageCode = LocalConfiguration.current.locales[0].language
    val page = FossileClassificationInfo.page(languageCode)

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.fossiles_classification_title), onBackClick = onBackClick)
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

            page.familles.forEachIndexed { i, famille -> FossileFamilyExplainerCard(famille, ClassificationScenes.fossiles[i]) }

            FossileClassificationDisclaimer(title = page.disclaimerTitle, body = page.disclaimerBody)
        }
    }
}

@Composable
private fun FossileFamilyExplainerCard(famille: FossileFamilyExplainer, scene: ArticleScene) {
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
private fun FossileClassificationDisclaimer(title: String, body: String) {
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

/** Fiche détaillée d'un fossile individuel. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FossileDetailScreen(fossileId: String, onBackClick: () -> Unit) {
    val fossileIds = remember { FossilesRepository.all().map { it.id } }
    val initialPage = remember(fossileId) { fossileIds.indexOf(fossileId).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialPage) { fossileIds.size }
    val currentFossileId = fossileIds.getOrNull(pagerState.currentPage) ?: fossileId
    val fossile = FossilesRepository.byId(currentFossileId)?.localized()
    LaunchedEffect(currentFossileId) { AchievementsRepository.recordFossileViewed(currentFossileId) }

    Scaffold(
        topBar = {
            GemTopBar(
                title = fossile?.nom ?: "",
                onBackClick = onBackClick,
                actions = {
                    FavoriteToggleButton(
                        gemId = currentFossileId,
                        category = FavoriteCategory.FOSSILE,
                        inactiveTint = MaterialTheme.colorScheme.onBackground
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (fossileIds.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) { page ->
            Box(Modifier.fillMaxSize().cubePage(pagerState, page)) {
                val pageFossile = FossilesRepository.byId(fossileIds[page])?.localized()
                if (pageFossile == null) {
                    Box(modifier = Modifier.fillMaxSize())
                } else {
                    FossileDetailBody(pageFossile)
                }
            }
        }
    }
}

@Composable
private fun FossileDetailBody(fossile: Fossile) {
    val images = GemImages.creditsFor(fossile.id)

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
                text = fossile.nom,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = fossile.origine,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RareteBadge(rarete = fossile.rarete)
            AssistChip(onClick = {}, label = { Text(stringResource(fossile.famille.labelRes)) })
        }

        Text(
            text = fossile.descriptionLongue,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                FicheRow(stringResource(R.string.fossile_fiche_origine), fossile.origine)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_periode), fossile.periodeGeologique)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_age), fossile.ageApprox)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_classification), fossile.classification)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_composition), fossile.compositionMinerale)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_durete), fossile.durete)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_densite), fossile.densite)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_couleur), fossile.couleur)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_taille), fossile.taillePossible)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_qualite_gemme), fossile.qualiteGemme)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_interet_joaillerie), fossile.interetJoaillerie)
                FicheDivider()
                FicheRow(stringResource(R.string.fossile_fiche_prix), fossile.prixApproxGramme)
            }
        }

        CollectionDetailsSections(fossile.id)
    }
}
