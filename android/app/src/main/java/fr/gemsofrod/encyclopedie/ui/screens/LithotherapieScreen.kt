package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.Bienfaits
import fr.gemsofrod.encyclopedie.data.BirthMonths
import fr.gemsofrod.encyclopedie.data.Chakras
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.LithoGuide
import fr.gemsofrod.encyclopedie.data.LithotherapieInfo
import fr.gemsofrod.encyclopedie.data.ZodiacSigns
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.ui.components.CatalogPhotoGallery
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.FavoriteToggleButton
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.MenuCard
import fr.gemsofrod.encyclopedie.ui.components.MedallionCarousel
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.SectionMedallion
import fr.gemsofrod.encyclopedie.ui.components.SectionPagerScreen
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.hasMedallion
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.localizedGemDetails
import fr.gemsofrod.encyclopedie.ui.localizedLabel
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter

/** Identifiants des sous-catégories de la section Lithothérapie. */
object LithotherapieSchemes {
    const val ZODIAC = "zodiac"
    const val CHAKRA = "chakra"
    const val BIENFAIT = "bienfait"
    const val MOIS = "mois"

    @Composable
    fun title(scheme: String): String = when (scheme) {
        ZODIAC -> stringResource(R.string.scheme_zodiac_title)
        CHAKRA -> stringResource(R.string.scheme_chakra_title)
        BIENFAIT -> stringResource(R.string.scheme_bienfait_title)
        MOIS -> stringResource(R.string.scheme_mois_title)
        else -> stringResource(R.string.home_lithotherapie_title)
    }

    fun groups(scheme: String): List<Pair<String, List<Gem>>> = when (scheme) {
        ZODIAC -> ZodiacSigns.groups()
        CHAKRA -> Chakras.groups()
        BIENFAIT -> Bienfaits.groups()
        MOIS -> BirthMonths.groups()
        else -> emptyList()
    }
}

/**
 * Menu d'entrée de la section Lithothérapie : choix de la sous-catégorie
 * (signe astrologique, chakra, bienfait recherché, mois de naissance).
 */
@Composable
fun LithotherapieMenuScreen(
    onSchemeClick: (String) -> Unit,
    onInfoClick: (String) -> Unit,
    onAssociationsClick: () -> Unit,
    onAllGemsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.home_lithotherapie_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                MenuCard(
                    icon = Icons.Filled.Diamond,
                    title = stringResource(R.string.litho_all_title),
                    subtitle = stringResource(R.string.litho_all_subtitle),
                    onClick = onAllGemsClick
                )
            }
            items(
                listOf(
                    LithotherapieSchemes.ZODIAC to R.string.litho_zodiac_subtitle,
                    LithotherapieSchemes.CHAKRA to R.string.litho_chakra_subtitle,
                    LithotherapieSchemes.BIENFAIT to R.string.litho_bienfait_subtitle,
                    LithotherapieSchemes.MOIS to R.string.litho_mois_subtitle
                )
            ) { (scheme, subtitleRes) ->
                MenuCard(
                    icon = when (scheme) {
                        LithotherapieSchemes.ZODIAC -> Icons.Filled.AutoAwesome
                        LithotherapieSchemes.CHAKRA -> Icons.Filled.SelfImprovement
                        LithotherapieSchemes.MOIS -> Icons.Filled.CalendarMonth
                        else -> Icons.Filled.Spa
                    },
                    title = LithotherapieSchemes.title(scheme),
                    subtitle = stringResource(subtitleRes),
                    onClick = { onSchemeClick(scheme) }
                )
            }
            item {
                MenuCard(
                    icon = Icons.Filled.WaterDrop,
                    title = stringResource(R.string.litho_nettoyage_title),
                    subtitle = stringResource(R.string.litho_nettoyage_subtitle),
                    onClick = { onInfoClick(LithotherapieInfo.NETTOYAGE_RECHARGEMENT) }
                )
            }
            item {
                MenuCard(
                    icon = Icons.Filled.Hub,
                    title = stringResource(R.string.litho_associations_title),
                    subtitle = stringResource(R.string.litho_associations_subtitle),
                    onClick = onAssociationsClick
                )
            }
        }
    }
}

/** Liste des libellés (signes, chakras, bienfaits ou mois) d'une sous-catégorie. */
@Composable
fun LithotherapieLabelListScreen(
    scheme: String,
    onLabelClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val groups = LithotherapieSchemes.groups(scheme)

    Scaffold(
        topBar = {
            GemTopBar(title = LithotherapieSchemes.title(scheme), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        var query by remember { mutableStateOf("") }
        val localizedGroups = groups.map { (label, gems) -> Triple(label, localizedLabel(label), gems.size) }
        val displayedGroups = if (query.isBlank()) {
            localizedGroups
        } else {
            localizedGroups.filter { (_, localizedName, _) -> localizedName.matchesSearch(query) }
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CatalogSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.catalog_search_placeholder)
            )
            if (query.isNotBlank() && displayedGroups.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Text(
                        text = stringResource(R.string.catalog_search_no_results, query),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayedGroups) { (label, localizedName, count) ->
                        LabelRow(label = label, name = localizedName, count = count, onClick = { onLabelClick(label) })
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelRow(label: String, name: String, count: Int, onClick: () -> Unit) {
    GemCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionMedallion(label = label, size = 46.dp)
            WholeWordText(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = pluralStringResource(R.plurals.gem_count, count, count),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Gemmes d'un libellé (ex. « Bélier », « Racine »). On glisse d'un libellé au
 * suivant ; le manège de médaillons, en haut, tourne avec les pages.
 */
@Composable
fun LithotherapieGemsScreen(
    scheme: String,
    label: String,
    onGemClick: (Gem) -> Unit,
    onBackClick: () -> Unit
) {
    val groups = remember(scheme) { LithotherapieSchemes.groups(scheme) }
    val labels = remember(groups) { groups.map { it.first } }

    SectionPagerScreen(
        titles = labels.map { localizedLabel(it) },
        initialPage = labels.indexOf(label),
        headerHeight = 112.dp,
        arrowColor = MaterialTheme.colorScheme.primary,
        onBackClick = onBackClick,
        header = { state -> MedallionCarousel(labels, state, Modifier.fillMaxSize()) }
    ) { page ->
        LithotherapieGemsBody(groups[page].second, onGemClick)
    }
}

@Composable
private fun LithotherapieGemsBody(gems: List<Gem>, onGemClick: (Gem) -> Unit) {
    if (gems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = stringResource(R.string.litho_no_gems),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(24.dp)
            )
        }
        return
    }
    var query by remember { mutableStateOf("") }
    val displayedGems = if (query.isBlank()) gems else gems.filter { it.localized().nom.matchesSearch(query) }

    Column(modifier = Modifier.fillMaxSize()) {
        CatalogSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = stringResource(R.string.catalog_search_placeholder)
        )
        if (query.isNotBlank() && displayedGems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Text(
                    text = stringResource(R.string.catalog_search_no_results, query),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedGems) { gem ->
                    LithotherapieRow(gem = gem, onClick = { onGemClick(gem) })
                }
            }
        }
    }
}

/** Toutes les gemmes du catalogue avec leurs vertus en lithothérapie, triées par nom localisé. */
@Composable
fun LithotherapieAllGemsScreen(
    onGemClick: (Gem) -> Unit,
    onBackClick: () -> Unit
) {
    val gems = GemsRepository.gems.map { it.localized() }.sortedBy { it.nom }

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.litho_all_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        var query by remember { mutableStateOf("") }
        val displayedGems = if (query.isBlank()) gems else gems.filter { it.nom.matchesSearch(query) }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CatalogSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.catalog_search_placeholder)
            )
            if (query.isNotBlank() && displayedGems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Text(
                        text = stringResource(R.string.catalog_search_no_results, query),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayedGems) { gem ->
                        LithotherapieRow(gem = gem, onClick = { onGemClick(gem) })
                    }
                }
            }
        }
    }
}

@Composable
private fun LithotherapieRow(gem: Gem, onClick: () -> Unit) {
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
            val thumbnailCredit = GemImages.creditsFor(gem.id).let { credits ->
                credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull()
            }
            val imagePainter = rememberSampledDrawablePainter(thumbnailCredit?.drawableName, 48.dp)
            if (imagePainter != null) {
                Image(
                    painter = imagePainter,
                    contentDescription = localizedGem.nom,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                RotatingGem(category = gem.couleur, modifier = Modifier.size(48.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                WholeWordText(
                    text = localizedGem.nom,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = localizedGem.lithotherapie,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FavoriteToggleButton(gemId = gem.id)
        }
    }
}

@Composable
fun LithotherapieDetailScreen(
    gemId: String,
    onBackClick: () -> Unit,
    onCategoryClick: (String) -> Unit = {}
) {
    val gem = GemsRepository.byId(gemId)?.localized()
    // Les catégories se déduisent du texte français canonique (voir Bienfaits),
    // pas du texte localisé : on filtre sur la fiche non traduite.
    val categories = remember(gemId) {
        Bienfaits.labels.filter { label -> Bienfaits.gemsFor(label).any { it.id == gemId } }
    }

    Scaffold(
        topBar = {
            GemTopBar(
                title = gem?.nom ?: "",
                onBackClick = onBackClick,
                actions = {
                    if (gem != null) {
                        FavoriteToggleButton(
                            gemId = gem.id,
                            inactiveTint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (gem == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        val images = GemImages.creditsFor(gem.id)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (images.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF16211A), RoundedCornerShape(16.dp))
                ) {
                    RotatingGem(category = gem.couleur, spinning = true, modifier = Modifier.size(180.dp))
                }
            } else {
                CatalogPhotoGallery(images, R.string.gem_photo_cut_or_cabochon)
            }

            Column {
                WholeWordText(
                    text = gem.nom,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = gem.nomLatin,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WholeWordText(
                        text = stringResource(R.string.litho_virtues_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = gem.lithotherapie,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            val details = localizedGemDetails(gem.id)
            if (details != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WholeWordText(
                            text = stringResource(R.string.litho_details_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = details.lithotherapie,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (details.varietes.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            WholeWordText(
                                text = stringResource(R.string.gem_details_varieties_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = details.varietes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            val languageCode = LocalConfiguration.current.locales[0].language
            val guideRows = LithoGuide.rows(gem.id, languageCode)
            if (guideRows.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        WholeWordText(
                            text = LithoGuide.title(languageCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val symbols = LithoGuide.entryFor(gem.id)?.let { it.chakras + it.signs }.orEmpty().filter(::hasMedallion)
                        if (symbols.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(symbols) { SectionMedallion(label = it, size = 40.dp) }
                            }
                        }
                        guideRows.forEach { (label, value) ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (categories.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WholeWordText(
                        text = stringResource(R.string.litho_categories_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { label ->
                            AssistChip(
                                onClick = { onCategoryClick(label) },
                                label = { Text(localizedLabel(label)) },
                                leadingIcon = { SectionMedallion(label = label, size = 24.dp) }
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.litho_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
