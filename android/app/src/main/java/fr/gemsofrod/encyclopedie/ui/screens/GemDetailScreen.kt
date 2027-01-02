package fr.gemsofrod.encyclopedie.ui.screens

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.AchievementsRepository
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemColorCategory
import fr.gemsofrod.encyclopedie.data.GemDiagnostics
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.NewsRepository
import fr.gemsofrod.encyclopedie.data.googleMapsSearchUrl
import fr.gemsofrod.encyclopedie.data.priceRangePerCarat
import fr.gemsofrod.encyclopedie.data.toDecimalOrNull
import fr.gemsofrod.encyclopedie.ui.components.CatalogPhotoGallery
import fr.gemsofrod.encyclopedie.ui.components.FavoriteToggleButton
import fr.gemsofrod.encyclopedie.ui.components.FicheDivider
import fr.gemsofrod.encyclopedie.ui.components.FicheRow
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.RareteBadge
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.localizedGemDetails
import fr.gemsofrod.encyclopedie.ui.localizedInclusions
import fr.gemsofrod.encyclopedie.ui.localizedLabel
import fr.gemsofrod.encyclopedie.ui.motion.cubePage
import fr.gemsofrod.encyclopedie.ui.openWebLink
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GemDetailScreen(
    gemId: String,
    colorFilter: String? = null,
    onBackClick: () -> Unit,
    onCertificateClick: (String) -> Unit
) {
    // Balaie l'ensemble du catalogue par défaut. Seule l'entrée par couleur
    // (menu Gemmologie -> GEMS_LIST) transmet colorFilter, pour que le swipe
    // y reste cantonné à cette couleur ; tous les autres points d'entrée
    // (familles, pays, favoris, recherche, etc.) laissent colorFilter à null
    // et gardent le swipe sur tout le catalogue, comme avant.
    val gemIds = remember(colorFilter) {
        val category = colorFilter?.let { runCatching { GemColorCategory.valueOf(it) }.getOrNull() }
        val source = if (category != null) GemsRepository.byColor(category) else GemsRepository.gems
        source.map { it.id }
    }
    val initialPage = remember(gemId) { gemIds.indexOf(gemId).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialPage) { gemIds.size }

    val currentGemId = gemIds.getOrNull(pagerState.currentPage) ?: gemId
    val gem = GemsRepository.byId(currentGemId)?.localized()
    LaunchedEffect(currentGemId) {
        AchievementsRepository.recordGemViewed(currentGemId)
        NewsRepository.markSeen(NewsRepository.gem(currentGemId))
    }
    val context = LocalContext.current
    val shareChooserTitle = stringResource(R.string.share_chooser_title)
    val shareSubject = gem?.let { stringResource(R.string.share_subject, it.nom) }
    val familyLabel = stringResource(R.string.fiche_famille)
    val hardnessLabel = stringResource(R.string.fiche_durete)
    val refractiveIndexLabel = stringResource(R.string.fiche_indice_refraction)
    val priceLabel = stringResource(R.string.fiche_prix_indicatif)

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
                        IconButton(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    buildShareText(gem, familyLabel, hardnessLabel, refractiveIndexLabel, priceLabel)
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, shareChooserTitle))
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = shareChooserTitle)
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (gemIds.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) { page ->
            Box(Modifier.fillMaxSize().cubePage(pagerState, page)) {
                val pageGem = GemsRepository.byId(gemIds[page])?.localized()
                if (pageGem == null) {
                    Box(modifier = Modifier.fillMaxSize())
                } else {
                    GemDetailBody(
                        gem = pageGem,
                        onCertificateClick = { onCertificateClick(pageGem.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GemDetailBody(gem: Gem, onCertificateClick: () -> Unit) {
    val images = GemImages.creditsFor(gem.id)
    val wholeStoneImages = images.filter { it.type != GemImageType.INCLUSION }
    val inclusionImages = images.filter { it.type == GemImageType.INCLUSION }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (wholeStoneImages.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF16211A), RoundedCornerShape(16.dp))
            ) {
                RotatingGem(category = gem.couleur, spinning = true, modifier = Modifier.size(180.dp))
            }
        } else {
            CatalogPhotoGallery(wholeStoneImages)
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

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RareteBadge(rarete = gem.rarete)
            AssistChip(onClick = {}, label = { Text(gem.famille) })
        }

        Text(
            text = gem.descriptionLongue,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                FicheRow(stringResource(R.string.fiche_categorie), stringResource(gem.couleur.labelRes))
                FicheDivider()
                FicheRow(stringResource(R.string.fiche_famille), gem.famille)
                FicheDivider()
                FicheRow(stringResource(R.string.fiche_formule_chimique), gem.formuleChimique)
                FicheDivider()
                FicheRow(stringResource(R.string.fiche_systeme_cristallin), gem.systemeCristallin)
                FicheDivider()
                FicheRow(stringResource(R.string.fiche_durete), gem.durete)
                FicheDivider()
                FicheRow(stringResource(R.string.fiche_indice_refraction), gem.indiceRefraction)
                val diagnostic = GemDiagnostics.data[gem.id]
                if (diagnostic != null) {
                    FicheDivider()
                    FicheRow(stringResource(R.string.fiche_transparence), localizedLabel(diagnostic.transparence))
                    FicheDivider()
                    FicheRow(stringResource(R.string.fiche_eclat), localizedLabel(diagnostic.eclat))
                    FicheDivider()
                    FicheRow(stringResource(R.string.fiche_clivage), localizedLabel(diagnostic.clivage))
                    FicheDivider()
                    FicheRow(stringResource(R.string.fiche_densite), diagnostic.densite)
                    FicheDivider()
                    FicheRow(stringResource(R.string.fiche_pleochroisme), localizedLabel(diagnostic.pleochroisme))
                    FicheDivider()
                    FicheRow(stringResource(R.string.fiche_fluorescence), localizedLabel(diagnostic.fluorescence))
                }
                FicheDivider()
                FicheRow(stringResource(R.string.fiche_prix_indicatif), gem.prixCaratEur)
            }
        }

        PriceCalculatorCard(gem)

        OutlinedButton(
            onClick = onCertificateClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Filled.Description,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(stringResource(R.string.create_certificate_button))
        }

        Column {
            WholeWordText(
                text = stringResource(R.string.particularites_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = gem.particularites,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val details = localizedGemDetails(gem.id)
        if (details != null) {
            DetailTextSection(stringResource(R.string.gem_details_formation_title), details.formation)
            DetailTextSection(stringResource(R.string.gem_details_crystallography_title), details.cristallographie)
            if (details.varietes.isNotBlank()) {
                DetailTextSection(stringResource(R.string.gem_details_varieties_title), details.varietes)
            }
        }

        val inclusions = localizedInclusions(gem.id)
        if (!inclusions.isNullOrBlank()) {
            Column {
                WholeWordText(
                    text = stringResource(R.string.inclusions_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = inclusions,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (inclusionImages.isNotEmpty()) {
                    Box(modifier = Modifier.padding(top = 10.dp)) {
                        CatalogPhotoGallery(inclusionImages)
                    }
                }
            }
        }

        Column {
            WholeWordText(
                text = stringResource(R.string.origins_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.origins_hint),
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            val context = LocalContext.current
            gem.origines.forEach { origine ->
                OrigineRow(
                    origine = origine,
                    onClick = { context.openWebLink(googleMapsSearchUrl(origine)) }
                )
            }
        }

        if (details != null) {
            DetailTextSection(stringResource(R.string.gem_details_deposits_title), details.gisements)
        }
    }
}

@Composable
private fun DetailTextSection(title: String, text: String) {
    Column {
        WholeWordText(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PriceCalculatorCard(gem: Gem) {
    val range = gem.priceRangePerCarat() ?: return

    var caratsInput by remember(gem.id) { mutableStateOf("") }
    var prixInput by remember(gem.id) { mutableStateOf("") }

    val carats = caratsInput.toDecimalOrNull()
    val prixParCarat = prixInput.toDecimalOrNull()
    val depasseLeMaximum = prixParCarat != null && prixParCarat > range.maxEur
    val valeurs = carats != null && carats > 0 && prixParCarat != null && prixParCarat > 0 && !depasseLeMaximum
    val currency = remember { NumberFormat.getCurrencyInstance(Locale.FRANCE) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WholeWordText(
                text = stringResource(R.string.price_calc_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.price_calc_intro, formatEur(range.maxEur)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp, top = 2.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = caratsInput,
                    onValueChange = { caratsInput = it },
                    label = { Text(stringResource(R.string.price_calc_carats_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = prixInput,
                    onValueChange = { prixInput = it },
                    label = { Text(stringResource(R.string.price_calc_price_label)) },
                    singleLine = true,
                    isError = depasseLeMaximum,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            if (depasseLeMaximum) {
                Text(
                    text = stringResource(R.string.price_calc_exceeds_max, formatEur(range.maxEur)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (valeurs && carats != null && prixParCarat != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) {
                    WholeWordText(
                        text = stringResource(R.string.price_calc_result, currency.format(carats * prixParCarat)),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

private fun buildShareText(
    gem: Gem,
    familyLabel: String,
    hardnessLabel: String,
    refractiveIndexLabel: String,
    priceLabel: String
): String = buildString {
    appendLine(gem.nom)
    appendLine(gem.nomLatin)
    appendLine()
    appendLine(gem.descriptionCourte)
    appendLine()
    appendLine("$familyLabel : ${gem.famille}")
    appendLine("$hardnessLabel : ${gem.durete}")
    appendLine("$refractiveIndexLabel : ${gem.indiceRefraction}")
    appendLine("$priceLabel : ${gem.prixCaratEur}")
    appendLine()
    append("Gems of Rod — gemsofrod@gmail.com")
}

private fun formatEur(value: Double): String {
    val rounded = value.toInt()
    return "${rounded} €".replace(Regex("(\\d)(?=(\\d{3})+(?!\\d))"), "$1 ")
}

@Composable
private fun OrigineRow(origine: String, onClick: () -> Unit) {
    Text(
        text = "📍 $origine",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    )
}
