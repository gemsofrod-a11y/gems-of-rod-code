package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.FacetPresets
import fr.gemsofrod.encyclopedie.data.LapidaireAngles
import fr.gemsofrod.encyclopedie.data.LapidaireComponent
import fr.gemsofrod.encyclopedie.data.LapidaireConservationTip
import fr.gemsofrod.encyclopedie.data.LapidaireCutShape
import fr.gemsofrod.encyclopedie.data.LapidaireDefaut
import fr.gemsofrod.encyclopedie.data.LapidaireDiagram
import fr.gemsofrod.encyclopedie.data.LapidaireDiagrams
import fr.gemsofrod.encyclopedie.data.LapidaireDisc
import fr.gemsofrod.encyclopedie.data.LapidaireEspeceFiche
import fr.gemsofrod.encyclopedie.data.LapidaireIndexEntry
import fr.gemsofrod.encyclopedie.data.LapidaireInfo
import fr.gemsofrod.encyclopedie.data.LapidaireMachineCategorie
import fr.gemsofrod.encyclopedie.data.LapidaireMachineFiche
import fr.gemsofrod.encyclopedie.data.LapidaireOptiqueEntry
import fr.gemsofrod.encyclopedie.data.LapidairePoidsCalculator
import fr.gemsofrod.encyclopedie.data.LapidaireTip
import fr.gemsofrod.encyclopedie.data.LapidaireWeightEstimator
import fr.gemsofrod.encyclopedie.data.matchesSearch
import fr.gemsofrod.encyclopedie.data.toDecimalOrNull
import fr.gemsofrod.encyclopedie.scene.WorkshopScenes
import fr.gemsofrod.encyclopedie.ui.components.ArticleAnimation
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.DropdownField
import fr.gemsofrod.encyclopedie.ui.components.FullscreenDrawablePhoto
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.MenuCard
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Section éditoriale dédiée au métier de lapidaire (taille des facettes) :
 * composants d'une machine à facettes, progression des disques de mise en
 * forme et de polissage, angles de référence, diagrammes réels sourcés via
 * [LapidaireDiagrams], et conseils pratiques. Même patron que
 * [TreatmentsScreen] et [InstrumentsScreen] ; la recherche filtre les
 * sections nommées (machines, disques) et masque le contenu supplémentaire
 * (angles, diagrammes, conseils, avertissement) pendant une recherche active,
 * comme sur les autres pages de référence.
 */
@Composable
fun LapidaireScreen(onBackClick: () -> Unit) {
    val languageCode = LocalConfiguration.current.locales[0].language
    val page = LapidaireInfo.page(languageCode)
    var showMachine by remember { mutableStateOf(false) }
    if (showMachine) {
        val context = LocalContext.current
        val designs = remember { FacetPresets.all + loadDesigns(context).filter { it.tiers.isNotEmpty() } }
        FacetProScreen(designs.first(), onBack = { showMachine = false }, choices = designs)
        return
    }

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.lapidaire_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        var query by remember { mutableStateOf("") }
        val displayedMachines = if (query.isBlank()) page.machines else page.machines.filter { it.nom.matchesSearch(query) }
        val displayedDisques = if (query.isBlank()) page.disques else page.disques.filter { it.nom.matchesSearch(query) }
        val isSearching = query.isNotBlank()
        val noResults = isSearching && displayedMachines.isEmpty() && displayedDisques.isEmpty()

        val scrollState = rememberScrollState()
        val coroutineScope = rememberCoroutineScope()
        // Position de chaque en-tête de section dans la colonne défilante,
        // capturée à la composition via onGloballyPositioned sur SectionHeader ;
        // la table des matières s'en sert pour faire défiler jusqu'à la section
        // choisie plutôt que de dérouler tout l'écran manuellement.
        val sectionOffsets = remember { mutableStateMapOf<String, Int>() }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            CatalogSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.catalog_search_placeholder)
            )
            if (!isSearching) {
                LapidaireToc(
                    entries = buildList {
                        add("machines" to page.machinesTitle)
                        add("disques" to page.disquesTitle)
                        // Contenu français uniquement pour l'instant (voir LapidairePage) :
                        // l'entrée de la table des matières disparaît avec la section
                        // plutôt que de pointer vers un titre vide dans les autres langues.
                        if (page.machinesTypes.isNotEmpty()) {
                            add("machinesTypes" to page.machinesTypesTitle)
                        }
                        add("index" to page.indexTitle)
                        add("angles" to page.anglesTitle)
                        add("poids" to page.poidsCalculator.title)
                        add("optique" to page.optiqueTitle)
                        add("defauts" to page.defautsTitle)
                        add("especes" to page.especesTitle)
                        add("diagrammes" to page.diagrammesTitle)
                        add("conseils" to page.tipsTitle)
                        add("conservation" to page.conservationTitle)
                    },
                    onEntryClick = { key ->
                        val target = sectionOffsets[key] ?: return@LapidaireToc
                        coroutineScope.launch { scrollState.animateScrollTo(target) }
                    }
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isSearching) {
                    MenuCard(stringResource(R.string.pro_lapidaire_title), stringResource(R.string.pro_lapidaire_subtitle), Icons.Filled.PrecisionManufacturing) { showMachine = true }
                    Text(
                        text = page.intro,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (noResults) {
                    Text(
                        text = stringResource(R.string.catalog_search_no_results, query),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    if (displayedMachines.isNotEmpty()) {
                        SectionHeader(
                            title = page.machinesTitle,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets["machines"] = it.positionInParent().y.roundToInt()
                            }
                        )
                        if (!isSearching) {
                            Text(
                                text = page.machinesIntro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isSearching) ArticleAnimation(WorkshopScenes.machine)
                        displayedMachines.forEach { ComponentCard(it) }
                    }

                    if (displayedDisques.isNotEmpty()) {
                        SectionHeader(
                            title = page.disquesTitle,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets["disques"] = it.positionInParent().y.roundToInt()
                            }
                        )
                        if (!isSearching) {
                            Text(
                                text = page.disquesIntro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isSearching) ArticleAnimation(WorkshopScenes.disques)
                        displayedDisques.forEach { DiscCard(it) }
                    }
                }

                if (!isSearching && page.machinesTypes.isNotEmpty()) {
                    SectionHeader(
                        title = page.machinesTypesTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["machinesTypes"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.machinesTypesIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    page.machinesTypes.forEach {
                        MachineFicheCard(
                            machine = it,
                            categorieLabel = when (it.categorie) {
                                LapidaireMachineCategorie.FACETTAGE -> page.categorieFacettageLabel
                                LapidaireMachineCategorie.CABOCHON -> page.categorieCabochonLabel
                                LapidaireMachineCategorie.POLYVALENT -> page.categoriePolyvalentLabel
                            },
                            caracteristiquesLabel = page.caracteristiquesLabel,
                            techniqueLabel = page.techniqueLabel
                        )
                    }
                }

                if (!isSearching) {
                    SectionHeader(
                        title = page.indexTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["index"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.indexIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ArticleAnimation(WorkshopScenes.index)
                    page.indexTable.forEach { IndexCard(it) }

                    SectionHeader(
                        title = page.anglesTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["angles"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.anglesIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    page.angles.forEach { AnglesCard(it) }

                    SectionHeader(
                        title = page.poidsCalculator.title,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["poids"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.poidsCalculator.intro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PoidsCalculatorCard(page.poidsCalculator)

                    SectionHeader(
                        title = page.optiqueTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["optique"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.optiqueIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ArticleAnimation(WorkshopScenes.optique)
                    page.optiqueTable.forEach { OptiqueCard(it) }

                    SectionHeader(
                        title = page.defautsTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["defauts"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.defautsIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    page.defauts.forEach { DefautCard(it) }

                    SectionHeader(
                        title = page.especesTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["especes"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.especesIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    page.especes.forEach { EspeceCard(it) }

                    SectionHeader(
                        title = page.diagrammesTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["diagrammes"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    page.diagrammes.forEach { DiagramCard(it) }

                    SectionHeader(
                        title = page.tipsTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["conseils"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    page.tips.forEach { TipCard(it) }

                    SectionHeader(
                        title = page.conservationTitle,
                        modifier = Modifier.onGloballyPositioned {
                            sectionOffsets["conservation"] = it.positionInParent().y.roundToInt()
                        }
                    )
                    Text(
                        text = page.conservationIntro,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ArticleAnimation(WorkshopScenes.conservation)
                    page.conservation.forEach { ConservationCard(it) }

                    LapidaireDisclaimer(title = page.disclaimerTitle, body = page.disclaimerBody)
                }
            }
        }
    }
}

@Composable
private fun LapidaireToc(entries: List<Pair<String, String>>, onEntryClick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        entries.forEach { (key, label) ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onEntryClick(key) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    WholeWordText(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

@Composable
private fun ComponentCard(component: LapidaireComponent) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = component.nom,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = component.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DiscCard(disc: LapidaireDisc) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = disc.nom,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.lapidaire_disc_grain_label, disc.grain),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = disc.usage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnglesCard(angles: LapidaireAngles) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = angles.coupe,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            AnglesRow(stringResource(R.string.lapidaire_angle_crown_label), angles.couronne)
            AnglesRow(stringResource(R.string.lapidaire_angle_pavilion_label), angles.pavillon)
            AnglesRow(stringResource(R.string.lapidaire_angle_table_label), angles.table)
            AnglesRow(stringResource(R.string.lapidaire_angle_facets_label), angles.facettes)
            Text(
                text = stringResource(R.string.lapidaire_angle_source_label, angles.source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnglesRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IndexCard(entry: LapidaireIndexEntry) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = stringResource(R.string.lapidaire_index_title_format, entry.index),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            AnglesRow(stringResource(R.string.lapidaire_index_rotation_label), entry.rotationParCran)
            Text(
                text = entry.cotesTaillables,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PoidsCalculatorCard(calculator: LapidairePoidsCalculator) {
    var selectedShape by remember { mutableStateOf(LapidaireCutShape.ROND) }
    var dimension1Text by remember { mutableStateOf("") }
    var dimension2Text by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var sgText by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorShown by remember { mutableStateOf(false) }

    fun parse(text: String): Double? = text.toDecimalOrNull()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DropdownField(
                label = calculator.title,
                selectedLabel = calculator.shapeLabels[selectedShape],
                options = LapidaireCutShape.values().map { it to (calculator.shapeLabels[it] ?: it.name) },
                onSelect = { shape ->
                    if (shape != null) {
                        selectedShape = shape
                        resultText = null
                        errorShown = false
                    }
                }
            )
            OutlinedTextField(
                value = dimension1Text,
                onValueChange = { dimension1Text = it; resultText = null; errorShown = false },
                label = { Text(calculator.dimension1Label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            if (selectedShape.requiresTwoDimensions) {
                OutlinedTextField(
                    value = dimension2Text,
                    onValueChange = { dimension2Text = it; resultText = null; errorShown = false },
                    label = { Text(calculator.dimension2Label) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it; resultText = null; errorShown = false },
                label = { Text(calculator.heightLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sgText,
                onValueChange = { sgText = it; resultText = null; errorShown = false },
                label = { Text(calculator.sgLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val d1 = parse(dimension1Text)
                    val d2 = if (selectedShape.requiresTwoDimensions) parse(dimension2Text) else null
                    val h = parse(heightText)
                    val sg = parse(sgText)
                    val valid = d1 != null && d1 > 0.0 &&
                        (!selectedShape.requiresTwoDimensions || (d2 != null && d2 > 0.0)) &&
                        h != null && h > 0.0 && sg != null && sg > 0.0
                    if (valid) {
                        val weight = LapidaireWeightEstimator.estimateWeightCarats(
                            shape = selectedShape,
                            dimension1Mm = d1!!,
                            dimension2Mm = d2,
                            heightMm = h!!,
                            specificGravity = sg!!
                        )
                        resultText = calculator.resultLabel.format(
                            (kotlin.math.round(weight * 100) / 100).toString()
                        )
                        errorShown = false
                    } else {
                        resultText = null
                        errorShown = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(calculator.computeLabel)
            }
            resultText?.let {
                WholeWordText(
                    text = it,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (errorShown) {
                Text(
                    text = calculator.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = calculator.disclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OptiqueCard(entry: LapidaireOptiqueEntry) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = entry.pierre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            AnglesRow(stringResource(R.string.lapidaire_angle_critique_label), entry.angleCritique)
            AnglesRow(stringResource(R.string.lapidaire_angle_extinction_label), entry.angleExtinction)
        }
    }
}

@Composable
private fun DefautCard(defaut: LapidaireDefaut) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = defaut.probleme,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.lapidaire_defaut_cause_label, defaut.cause),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.lapidaire_defaut_remede_label, defaut.remede),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EspeceCard(espece: LapidaireEspeceFiche) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = espece.pierre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.lapidaire_espece_orientation_label, espece.orientation),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.lapidaire_espece_fragilite_label, espece.fragilite),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.lapidaire_espece_polissage_label, espece.polissage),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ConservationCard(tip: LapidaireConservationTip) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WholeWordText(
                text = tip.titre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = tip.conseil,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MachineFicheCard(
    machine: LapidaireMachineFiche,
    categorieLabel: String,
    caracteristiquesLabel: String,
    techniqueLabel: String
) {
    val credit = LapidaireDiagrams.creditFor(machine.photoId)
    val painter = rememberSampledDrawablePainter(credit?.drawableName, 220.dp)
    var showFullscreen by remember { mutableStateOf(false) }
    if (showFullscreen && credit != null) {
        FullscreenDrawablePhoto(credit.drawableName, machine.nom) { showFullscreen = false }
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = machine.nom,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .clickable { showFullscreen = true }
                )
            }
            WholeWordText(
                text = machine.nom,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = categorieLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = machine.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = caracteristiquesLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                machine.caracteristiques.forEach { caracteristique ->
                    Text(
                        text = "•  $caracteristique",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = techniqueLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = machine.technique,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (credit != null) {
                Text(
                    text = stringResource(R.string.lapidaire_diagram_credit_format, credit.author, credit.license),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DiagramCard(diagram: LapidaireDiagram) {
    val credit = LapidaireDiagrams.creditFor(diagram.id)
    val painter = rememberSampledDrawablePainter(credit?.drawableName, 220.dp)
    var showFullscreen by remember { mutableStateOf(false) }
    if (showFullscreen && credit != null) {
        FullscreenDrawablePhoto(credit.drawableName, diagram.legende) { showFullscreen = false }
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = diagram.legende,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .clickable { showFullscreen = true }
                )
            }
            Text(
                text = diagram.legende,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (credit != null) {
                Text(
                    text = stringResource(R.string.lapidaire_diagram_credit_format, credit.author, credit.license),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TipCard(tip: LapidaireTip) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = tip.texte,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LapidaireDisclaimer(title: String, body: String) {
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
