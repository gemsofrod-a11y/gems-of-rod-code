package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemOrigins
import fr.gemsofrod.encyclopedie.data.LabelLocalization
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.CountryMedallion
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.PagerGlobe
import fr.gemsofrod.encyclopedie.ui.components.SectionPagerScreen
import fr.gemsofrod.encyclopedie.ui.components.SpinningGlobe
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import java.text.Collator

/**
 * Liste des pays d'origine du catalogue, dérivés automatiquement du champ
 * `origines` de chaque [fr.gemsofrod.encyclopedie.data.Gem].
 */
@Composable
fun PaysListScreen(onPaysClick: (String) -> Unit, onBackClick: () -> Unit) {
    val groups = rememberOrigins()

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.gemmologie_pays_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        var query by remember { mutableStateOf("") }
        val labels = remember(groups) { groups.map { it.label } }
        val displayedGroups = if (query.isBlank()) groups else groups.filter { it.name.matchesSearch(query) }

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
                    if (query.isBlank()) {
                        item(key = "globe") { GlobeCard(labels, onPaysClick) }
                    }
                    items(displayedGroups, key = { it.label }) { origin ->
                        PaysRow(origin, onClick = { onPaysClick(origin.label) })
                    }
                }
            }
        }
    }
}

/** Origine du catalogue : son libellé français (clé), son nom dans la langue de l'app et ses gemmes. */
private class Origin(val label: String, val name: String, val gems: List<Gem>)

/** Origines dans l'ordre alphabétique de la langue de l'app (« Égypte » à sa place parmi les E). */
@Composable
private fun rememberOrigins(): List<Origin> {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        GemOrigins.groups()
            .map { (label, gems) -> Origin(label, LabelLocalization.localize(label, locale.language), gems) }
            .sortedWith(compareBy(Collator.getInstance(locale)) { it.name })
    }
}

/** Le globe des pays d'origine, sur son fond de nuit. */
@Composable
private fun GlobeCard(labels: List<String>, onPaysClick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        SpinningGlobe(
            labels = labels,
            onLabelClick = onPaysClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(20.dp))
                .premiumCardBorder(RoundedCornerShape(20.dp))
        )
        Text(
            text = stringResource(R.string.pays_globe_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Gemmes d'un pays. On glisse d'un pays au suivant, et le globe tourne jusqu'à lui. */
@Composable
fun PaysGemsScreen(country: String, onGemClick: (Gem) -> Unit, onBackClick: () -> Unit) {
    val origins = rememberOrigins()
    val labels = remember(origins) { origins.map { it.label } }
    SectionPagerScreen(
        titles = origins.map { it.name },
        initialPage = labels.indexOf(country),
        headerHeight = 184.dp,
        arrowColor = GorGold,
        onBackClick = onBackClick,
        header = { state ->
            PagerGlobe(
                labels = labels,
                state = state,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .premiumCardBorder(RoundedCornerShape(20.dp))
            )
        }
    ) { page ->
        GemsListBody(origins[page].gems, onGemClick)
    }
}

@Composable
private fun PaysRow(origin: Origin, onClick: () -> Unit) {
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
            CountryMedallion(label = origin.label, size = 48.dp)
            WholeWordText(
                text = origin.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = pluralStringResource(R.plurals.gem_count, origin.gems.size, origin.gems.size),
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
