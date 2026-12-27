package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.LabelLocalization
import fr.gemsofrod.encyclopedie.data.PlaceKind
import fr.gemsofrod.encyclopedie.data.PlaceStone
import fr.gemsofrod.encyclopedie.data.PlaceVisit
import fr.gemsofrod.encyclopedie.data.WorldPlace
import fr.gemsofrod.encyclopedie.data.WorldPlaces
import fr.gemsofrod.encyclopedie.data.googleMapsSearchUrl
import fr.gemsofrod.encyclopedie.ui.components.CatalogSearchField
import fr.gemsofrod.encyclopedie.ui.components.CountryMedallion
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.PlacesGlobe
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.drawPlaceMark
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.openWebLink
import java.text.Collator

/** Pays de la liste : son libellé français (clé), son nom dans la langue de l'app et ses lieux. */
private class PlaceGroup(val label: String, val name: String, val places: List<WorldPlace>)

/** Hauteur du nom de pays, qui reste collé en haut de la liste pendant qu'on parcourt ses lieux. */
private val HEADER_HEIGHT = 58.dp

/**
 * Carte des lieux : mines, centres de taille et laboratoires du monde, sur un
 * globe et dans une liste par pays. Choisir un lieu, d'un côté ou de l'autre,
 * montre ses pierres et son adresse ou ses coordonnées, à ouvrir dans Google Maps.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun WorldPlacesScreen(
    onStoneClick: (PlaceStone) -> Unit,
    onBackClick: () -> Unit,
    initialKind: PlaceKind? = null,
    initialPlaceId: String? = null
) {
    val locale = LocalConfiguration.current.locales[0]
    val language = locale.language
    var query by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(initialKind) }
    var chosenId by rememberSaveable { mutableStateOf(initialPlaceId) }
    val found = remember(query, language) { WorldPlaces.all.filter { it.matches(query, language) } }
    val shown = remember(found, kind) { if (kind == null) found else found.filter { it.kind == kind } }
    // un lieu que le filtre ou la recherche écarte n'est plus choisi à l'écran, mais revient avec eux
    val chosen = shown.firstOrNull { it.id == chosenId }
    val groups = remember(shown, locale) {
        val collator = Collator.getInstance(locale)
        shown.groupBy { it.country }
            .map { (label, places) ->
                val byKindThenName = compareBy<WorldPlace> { it.kind.ordinal }.then(compareBy(collator) { it.name(language) })
                PlaceGroup(label, LabelLocalization.localize(label, language), places.sortedWith(byKindThenName))
            }
            .sortedWith(compareBy(collator) { it.name })
    }
    // rang de chaque lieu dans la liste, après le conseil et les noms de pays qui le précèdent
    val ranks = remember(groups) {
        var next = 1
        buildMap { for (group in groups) { next++; for (place in group.places) put(place.id, next++) } }
    }
    val header = with(LocalDensity.current) { HEADER_HEIGHT.roundToPx() }
    val list = rememberLazyListState(initialPlaceId?.let { ranks[it] } ?: 0, if (initialPlaceId != null) -header else 0)
    // le lieu touché sur le globe est amené en vue ; celui touché dans la liste y est déjà
    var bringIntoView by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(bringIntoView) {
        bringIntoView?.let { ranks[it] }?.let { list.animateScrollToItem(it, -header) }
        bringIntoView = null
    }
    // un nouveau tri se lit depuis le début ; un retour en arrière retrouve sa place
    var sorted by remember { mutableStateOf(query to kind) }
    LaunchedEffect(query, kind) {
        if (sorted != query to kind) list.scrollToItem(0)
        sorted = query to kind
    }

    Scaffold(
        topBar = { GemTopBar(title = stringResource(R.string.places_title), onBackClick = onBackClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            CatalogSearchField(query, { query = it }, stringResource(R.string.places_search))
            KindChips(found, kind, onChoose = { kind = it })
            // le clavier ouvert laisse la place aux résultats
            if (!WindowInsets.isImeVisible) {
                PlacesGlobe(
                    places = shown,
                    chosen = chosen,
                    onPlaceClick = {
                        chosenId = it.id
                        bringIntoView = it.id
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(232.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .premiumCardBorder(RoundedCornerShape(20.dp))
                )
            }
            LazyColumn(
                state = list,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "conseil") {
                    Text(
                        text = if (groups.isEmpty()) stringResource(R.string.catalog_search_no_results, query) else stringResource(R.string.places_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                for (group in groups) {
                    stickyHeader(key = group.label) { CountryHeader(group) }
                    items(group.places, key = { it.id }) { place ->
                        PlaceCard(
                            place = place,
                            open = place === chosen,
                            onClick = { chosenId = if (place === chosen) null else place.id },
                            onStoneClick = onStoneClick
                        )
                    }
                }
            }
        }
    }
}

/** Filtre par genre de lieu, avec le nombre de lieux trouvés ; il sert aussi de légende aux repères du globe. */
@Composable
private fun KindChips(found: List<WorldPlace>, chosen: PlaceKind?, onChoose: (PlaceKind?) -> Unit) {
    val counts = remember(found) { found.groupingBy { it.kind }.eachCount() }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(listOf<PlaceKind?>(null) + PlaceKind.entries) { kind ->
            FilterChip(
                selected = kind == chosen,
                onClick = { onChoose(kind) },
                label = { Text("${stringResource(kind.pluralLabel())} · ${if (kind == null) found.size else counts[kind] ?: 0}") },
                leadingIcon = kind?.let { { PlaceMark(it, 12.dp) } }
            )
        }
    }
}

private fun PlaceKind?.pluralLabel(): Int = when (this) {
    null -> R.string.places_all
    PlaceKind.MINE -> R.string.places_mines
    PlaceKind.CUTTING -> R.string.places_cutting
    PlaceKind.LABORATORY -> R.string.places_laboratories
}

@Composable
private fun PlaceMark(kind: PlaceKind, size: Dp) {
    Canvas(Modifier.size(size)) { drawPlaceMark(kind, center, this.size.minDimension * 0.36f) }
}

@Composable
private fun CountryHeader(group: PlaceGroup) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .heightIn(min = HEADER_HEIGHT - 8.dp)
            .semantics(mergeDescendants = true) { heading() }
    ) {
        CountryMedallion(label = group.label, size = 34.dp)
        WholeWordText(
            text = group.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Un lieu : son nom et ses pierres ; ouvert, il donne en plus de quoi s'y repérer. */
@Composable
private fun PlaceCard(place: WorldPlace, open: Boolean, onClick: () -> Unit, onStoneClick: (PlaceStone) -> Unit) {
    val language = LocalConfiguration.current.locales[0].language
    GemCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (open) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().animateContentSize().padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.padding(top = 3.dp)) { PlaceMark(place.kind, 18.dp) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    WholeWordText(
                        text = place.name(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!open) {
                        Text(
                            text = if (place.stones.isEmpty()) place.address(language)
                            else place.stones.joinToString(" · ") { it.name(language) },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (open) PlaceDetails(place, language, onStoneClick)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceDetails(place: WorldPlace, language: String, onStoneClick: (PlaceStone) -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember(place) { mutableStateOf(false) }
    if (place.stones.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (stone in place.stones) {
                // sans fiche au catalogue, la pierre est citée sans rien promettre au toucher
                val known = stone.gemId != null || stone.family != null
                AssistChip(onClick = { onStoneClick(stone) }, enabled = known, label = { Text(stone.name(language)) })
            }
        }
    }
    SelectionContainer {
        Text(
            text = place.address(language),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
    val note = when {
        place.visit == PlaceVisit.APPOINTMENT -> R.string.places_note_appointment
        place.visit == PlaceVisit.PROFESSIONALS -> R.string.places_note_professionals
        place.kind == PlaceKind.LABORATORY -> R.string.places_note_laboratory
        place.kind == PlaceKind.CUTTING -> R.string.places_note_cutting
        else -> R.string.places_note_mine
    }
    Text(
        text = stringResource(note),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(onClick = { context.openWebLink(googleMapsSearchUrl(place.mapQuery)) }) {
            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Google Maps", Modifier.padding(start = 8.dp))
        }
        OutlinedButton(onClick = {
            clipboard.setText(AnnotatedString(place.copyText(language)))
            copied = true
        }) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(if (copied) R.string.places_copied else R.string.places_copy), Modifier.padding(start = 8.dp))
        }
    }
}
