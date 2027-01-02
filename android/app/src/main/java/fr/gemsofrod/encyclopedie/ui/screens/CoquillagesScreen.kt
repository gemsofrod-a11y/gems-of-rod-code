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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.AchievementsRepository
import fr.gemsofrod.encyclopedie.data.Coquillage
import fr.gemsofrod.encyclopedie.data.CoquillageClassificationInfo
import fr.gemsofrod.encyclopedie.data.CoquillageFamille
import fr.gemsofrod.encyclopedie.data.CoquillageFamilyExplainer
import fr.gemsofrod.encyclopedie.data.CoquillagesRepository
import fr.gemsofrod.encyclopedie.data.FavoriteCategory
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
 * Écran d'entrée de la section Coquillages, distincte du catalogue
 * Gemmologie et des sections Météorites et Fossiles : intro, accès à la page
 * de classification, puis la liste des coquillages regroupés par grande
 * famille (gastéropodes, bivalves, céphalopode à coquille).
 */
@Composable
fun CoquillagesMenuScreen(
    onClassificationClick: () -> Unit,
    onComparerClick: () -> Unit,
    onCoquillageClick: (Coquillage) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.home_coquillages_title), onBackClick = onBackClick)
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
                        text = stringResource(R.string.coquillages_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    MenuCard(stringResource(R.string.coquillages_classification_title), stringResource(R.string.coquillages_classification_subtitle), Icons.Filled.AccountTree, onClick = onClassificationClick)
                    MenuCard(stringResource(R.string.coquillage_comparer_title), stringResource(R.string.coquillage_comparer_subtitle), Icons.AutoMirrored.Filled.CompareArrows, onClick = onComparerClick)
                }

                CoquillageFamille.entries.forEach { famille ->
                    val coquillages = CoquillagesRepository.byFamille(famille)
                        .map { it to it.localized() }
                        .filter { (_, loc) -> query.isBlank() || loc.nom.matchesSearch(query) }
                    if (coquillages.isNotEmpty()) {
                        anyResults = true
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            WholeWordText(
                                text = stringResource(famille.labelRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            coquillages.forEach { (coquillage, localizedCoquillage) ->
                                CoquillageRow(coquillage = localizedCoquillage, onClick = { onCoquillageClick(coquillage) })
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
private fun CoquillageRow(coquillage: Coquillage, onClick: () -> Unit) {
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
                    text = coquillage.nom,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = coquillage.descriptionCourte,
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

/** Page éditoriale de classification générale des coquillages (gastéropodes, bivalves, nautile...). */
@Composable
fun CoquillageClassificationScreen(onBackClick: () -> Unit) {
    val languageCode = LocalConfiguration.current.locales[0].language
    val page = CoquillageClassificationInfo.page(languageCode)

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.coquillages_classification_title), onBackClick = onBackClick)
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

            page.familles.forEachIndexed { i, famille -> CoquillageFamilyExplainerCard(famille, ClassificationScenes.coquillages[i]) }

            CoquillageClassificationDisclaimer(title = page.disclaimerTitle, body = page.disclaimerBody)
        }
    }
}

@Composable
private fun CoquillageFamilyExplainerCard(famille: CoquillageFamilyExplainer, scene: ArticleScene) {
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
private fun CoquillageClassificationDisclaimer(title: String, body: String) {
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

/** Fiche détaillée d'un coquillage individuel. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CoquillageDetailScreen(coquillageId: String, onBackClick: () -> Unit) {
    val coquillageIds = remember { CoquillagesRepository.all().map { it.id } }
    val initialPage = remember(coquillageId) { coquillageIds.indexOf(coquillageId).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialPage) { coquillageIds.size }
    val currentCoquillageId = coquillageIds.getOrNull(pagerState.currentPage) ?: coquillageId
    val coquillage = CoquillagesRepository.byId(currentCoquillageId)?.localized()
    LaunchedEffect(currentCoquillageId) { AchievementsRepository.recordCoquillageViewed(currentCoquillageId) }

    Scaffold(
        topBar = {
            GemTopBar(
                title = coquillage?.nom ?: "",
                onBackClick = onBackClick,
                actions = {
                    FavoriteToggleButton(
                        gemId = currentCoquillageId,
                        category = FavoriteCategory.COQUILLAGE,
                        inactiveTint = MaterialTheme.colorScheme.onBackground
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (coquillageIds.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) { page ->
            Box(Modifier.fillMaxSize().cubePage(pagerState, page)) {
                val pageCoquillage = CoquillagesRepository.byId(coquillageIds[page])?.localized()
                if (pageCoquillage == null) {
                    Box(modifier = Modifier.fillMaxSize())
                } else {
                    CoquillageDetailBody(pageCoquillage)
                }
            }
        }
    }
}

@Composable
private fun CoquillageDetailBody(coquillage: Coquillage) {
    val images = GemImages.creditsFor(coquillage.id)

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
                text = coquillage.nom,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = coquillage.nomLatin,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RareteBadge(rarete = coquillage.rarete)
            AssistChip(onClick = {}, label = { Text(stringResource(coquillage.famille.labelRes)) })
        }

        Text(
            text = coquillage.descriptionLongue,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                FicheRow(stringResource(R.string.coquillage_fiche_origine), coquillage.origine)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_composition), coquillage.compositionMinerale)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_durete), coquillage.durete)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_densite), coquillage.densite)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_couleur), coquillage.couleur)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_taille), coquillage.taillePossible)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_qualite_gemme), coquillage.qualiteGemme)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_interet_joaillerie), coquillage.interetJoaillerie)
                FicheDivider()
                FicheRow(stringResource(R.string.coquillage_fiche_prix), coquillage.prixApprox)
            }
        }

        CollectionDetailsSections(coquillage.id)
    }
}
