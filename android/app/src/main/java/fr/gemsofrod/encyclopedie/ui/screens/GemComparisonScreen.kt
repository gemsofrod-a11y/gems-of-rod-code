package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemComparison
import fr.gemsofrod.encyclopedie.data.GemDiagnostics
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.ui.components.ComparisonDetailRow
import fr.gemsofrod.encyclopedie.ui.components.ComparisonRadarChart
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.RareteBadge
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.localizedLabel
import fr.gemsofrod.encyclopedie.ui.motion.rememberDeviceTilt
import fr.gemsofrod.encyclopedie.ui.theme.GorIvory

/**
 * Compare deux gemmes du catalogue sur un graphique radar (dureté, indice
 * de réfraction, densité, fluorescence, pléochroïsme), à partir des mêmes
 * données que la fiche gemmologique détaillée. Voir [GemComparison] pour
 * l'extraction des valeurs numériques depuis les champs texte.
 */
@Composable
fun GemComparisonScreen(
    onBackClick: () -> Unit,
    initialGemAId: String? = null,
    initialGemBId: String? = null
) {
    val allGems = remember { GemsRepository.gems }
    val localizedGems = allGems.map { it.localized() }.sortedBy { it.nom }

    var gemA by remember { mutableStateOf(initialGemAId?.let { id -> localizedGems.find { it.id == id } }) }
    var gemB by remember { mutableStateOf(initialGemBId?.let { id -> localizedGems.find { it.id == id } }) }

    val accentA = MaterialTheme.colorScheme.primary
    val accentB = MaterialTheme.colorScheme.tertiary

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.gemmologie_comparer_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GemPickerField(
                label = stringResource(R.string.comparer_gem_a_label),
                gems = localizedGems,
                excluding = gemB,
                selected = gemA,
                accentColor = accentA,
                onSelected = { gemA = it }
            )
            GemPickerField(
                label = stringResource(R.string.comparer_gem_b_label),
                gems = localizedGems,
                excluding = gemA,
                selected = gemB,
                accentColor = accentB,
                onSelected = { gemB = it }
            )

            val currentA = gemA
            val currentB = gemB
            if (currentA != null || currentB != null) {
                ComparisonStage(currentA, currentB, accentA, accentB)
            }
            if (currentA != null && currentB != null) {
                val profileA = remember(currentA.id) { GemComparison.profile(currentA) }
                val profileB = remember(currentB.id) { GemComparison.profile(currentB) }
                val axisLabels = listOf(
                    stringResource(R.string.comparer_axis_durete_short),
                    stringResource(R.string.comparer_axis_indice_short),
                    stringResource(R.string.comparer_axis_densite_short),
                    stringResource(R.string.comparer_axis_fluorescence_short),
                    stringResource(R.string.comparer_axis_pleochroisme_short)
                )
                ComparisonRadarChart(
                    axisLabels = axisLabels,
                    valuesA = listOf(profileA.dureteNorm, profileA.indiceNorm, profileA.densiteNorm, profileA.fluorescenceNorm, profileA.pleochroismeNorm),
                    valuesB = listOf(profileB.dureteNorm, profileB.indiceNorm, profileB.densiteNorm, profileB.fluorescenceNorm, profileB.pleochroismeNorm),
                    nameA = currentA.nom,
                    nameB = currentB.nom,
                    accentA = accentA,
                    accentB = accentB
                )
                ComparisonDetailsCard(gemA = currentA, gemB = currentB, accentA = accentA, accentB = accentB)
            } else {
                Text(
                    text = stringResource(R.string.comparer_select_prompt),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
    }
}

/** Les deux pierres taillées qui tournent côte à côte sur fond de nuit ; on les fait tourner au doigt. */
@Composable
private fun ComparisonStage(gemA: Gem?, gemB: Gem?, accentA: Color, accentB: Color) {
    val tilt = rememberDeviceTilt()
    val shape = RoundedCornerShape(24.dp)
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF2B4033), Color(0xFF18241C), Color(0xFF111A14))))
            .premiumCardBorder(shape)
            .padding(12.dp)
    ) {
        listOf(gemA to accentA, gemB to accentB).forEachIndexed { index, (gem, accent) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (gem != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(Brush.radialGradient(listOf(gem.couleur.swatch.copy(alpha = 0.5f), Color.Transparent)))
                    ) {
                        RotatingGem(
                            category = gem.couleur,
                            spinning = true,
                            draggable = true,
                            phase = index * 17f,
                            tilt = tilt,
                            modifier = Modifier.fillMaxSize(0.92f)
                        )
                    }
                    WholeWordText(
                        text = gem.nom,
                        style = MaterialTheme.typography.titleLarge,
                        color = GorIvory,
                        textAlign = TextAlign.Center
                    )
                    Box(Modifier.size(width = 36.dp, height = 3.dp).background(accent, CircleShape))
                    RareteBadge(gem.rarete)
                }
            }
        }
    }
}

@Composable
private fun GemPickerField(
    label: String,
    gems: List<Gem>,
    excluding: Gem?,
    selected: Gem?,
    accentColor: Color,
    onSelected: (Gem?) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results = if (query.isBlank()) {
        emptyList()
    } else {
        gems.filter { it.id != excluding?.id && it.nom.matchesSearch(query) }.take(6)
    }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (selected != null) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(accentColor, CircleShape)
                    )
                    WholeWordText(
                        text = selected.nom,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSelected(null); query = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear))
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_gems_placeholder)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            if (results.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    results.forEach { gem ->
                        Text(
                            text = gem.nom,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelected(gem)
                                    query = ""
                                }
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonDetailsCard(gemA: Gem, gemB: Gem, accentA: Color, accentB: Color) {
    val diagnosticA = GemDiagnostics.data[gemA.id]
    val diagnosticB = GemDiagnostics.data[gemB.id]
    val placeholder = "—"

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            WholeWordText(
                text = stringResource(R.string.comparer_details_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_durete),
                valueA = gemA.durete,
                valueB = gemB.durete,
                accentA = accentA,
                accentB = accentB
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_eclat),
                valueA = diagnosticA?.let { localizedLabel(it.eclat) } ?: placeholder,
                valueB = diagnosticB?.let { localizedLabel(it.eclat) } ?: placeholder,
                accentA = accentA,
                accentB = accentB
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_rarete),
                valueA = stringResource(gemA.rarete.labelRes),
                valueB = stringResource(gemB.rarete.labelRes),
                accentA = accentA,
                accentB = accentB
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_indice_refraction),
                valueA = gemA.indiceRefraction,
                valueB = gemB.indiceRefraction,
                accentA = accentA,
                accentB = accentB
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_densite),
                valueA = diagnosticA?.densite ?: placeholder,
                valueB = diagnosticB?.densite ?: placeholder,
                accentA = accentA,
                accentB = accentB
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_fluorescence),
                valueA = diagnosticA?.let { localizedLabel(it.fluorescence) } ?: placeholder,
                valueB = diagnosticB?.let { localizedLabel(it.fluorescence) } ?: placeholder,
                accentA = accentA,
                accentB = accentB
            )
            ComparisonDetailRow(
                label = stringResource(R.string.fiche_pleochroisme),
                valueA = diagnosticA?.let { localizedLabel(it.pleochroisme) } ?: placeholder,
                valueB = diagnosticB?.let { localizedLabel(it.pleochroisme) } ?: placeholder,
                accentA = accentA,
                accentB = accentB
            )
        }
    }
}
