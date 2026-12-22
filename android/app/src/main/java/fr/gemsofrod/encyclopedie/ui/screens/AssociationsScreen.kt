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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.Association
import fr.gemsofrod.encyclopedie.data.AssociationsRepository
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.LithotherapieInfo
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter

/**
 * Liste de toutes les associations de pierres traditionnellement reconnues
 * en lithothérapie ([AssociationsRepository]), chacune reliée aux fiches
 * réelles des gemmes concernées.
 */
@Composable
fun AssociationsListScreen(
    onAssociationClick: (Association) -> Unit,
    onBackClick: () -> Unit
) {
    val languageCode = LocalConfiguration.current.locales[0].language
    val page = LithotherapieInfo.page(LithotherapieInfo.ASSOCIATIONS, languageCode)
    val associations = AssociationsRepository.all().map { it.localized() }

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.litho_associations_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        var query by remember { mutableStateOf("") }
        val displayedAssociations = if (query.isBlank()) associations else associations.filter { it.titre.matchesSearch(query) }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CatalogSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.catalog_search_placeholder)
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (query.isBlank()) {
                    item {
                        Text(
                            text = page.intro,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
                if (query.isNotBlank() && displayedAssociations.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.catalog_search_no_results, query),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    items(displayedAssociations) { association ->
                        AssociationRow(association = association, onClick = { onAssociationClick(association) })
                    }
                }
                if (query.isBlank()) {
                    page.note?.let { note ->
                        item {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    item {
                        LithoInfoDisclaimer(title = page.disclaimerTitle, body = page.disclaimerBody)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssociationRow(association: Association, onClick: () -> Unit) {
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
            AssociationThumbnails(gemIds = association.gemIds)
            Column(modifier = Modifier.weight(1f)) {
                WholeWordText(
                    text = association.titre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = association.intention,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = association.descriptionCourte,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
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

@Composable
private fun AssociationThumbnails(gemIds: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
        gemIds.take(3).forEach { gemId ->
            GemThumbnail(gemId = gemId, size = 40.dp)
        }
    }
}

@Composable
private fun GemThumbnail(gemId: String, size: Dp) {
    val gem = GemsRepository.byId(gemId)
    val credit = GemImages.creditsFor(gemId).let { credits ->
        credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull()
    }
    val imagePainter = rememberSampledDrawablePainter(credit?.drawableName, size)
    if (imagePainter != null) {
        Image(
            painter = imagePainter,
            contentDescription = gem?.nom,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .background(gem?.couleur?.swatch ?: MaterialTheme.colorScheme.surfaceVariant, CircleShape)
        )
    }
}

/** Fiche détaillée d'une association de pierres : gemmes concernées, description et conseil d'utilisation. */
@Composable
fun AssociationDetailScreen(
    associationId: String,
    onGemClick: (Gem) -> Unit,
    onBackClick: () -> Unit
) {
    val association = AssociationsRepository.byId(associationId)?.localized()

    Scaffold(
        topBar = {
            GemTopBar(title = association?.titre ?: "", onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (association == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = association.intention,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WholeWordText(
                    text = stringResource(R.string.assoc_stones_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                association.gemIds.forEach { gemId ->
                    val gem = GemsRepository.byId(gemId)?.localized()
                    if (gem != null) {
                        AssociationGemRow(gem = gem, onClick = { onGemClick(gem) })
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = association.descriptionLongue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    WholeWordText(
                        text = stringResource(R.string.assoc_advice_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = association.conseilUtilisation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = stringResource(R.string.litho_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AssociationGemRow(gem: Gem, onClick: () -> Unit) {
    GemCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GemThumbnail(gemId = gem.id, size = 48.dp)
            WholeWordText(
                text = gem.nom,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
