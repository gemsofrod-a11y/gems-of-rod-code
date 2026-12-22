package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.data.LanguageRepository
import fr.gemsofrod.encyclopedie.ui.components.GemCard
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.motion.rememberDeviceTilt
import fr.gemsofrod.encyclopedie.ui.openWebLink
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import fr.gemsofrod.encyclopedie.ui.theme.GorInk
import fr.gemsofrod.encyclopedie.ui.theme.GorIvory
import fr.gemsofrod.encyclopedie.ui.theme.GorSage
import java.time.LocalDate

private const val SHOP_URL = "https://gemsofrod.com/"

@Composable
fun HomeScreen(
    onGemmologieClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onThemeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onMeteoritesClick: () -> Unit,
    onFossilesClick: () -> Unit,
    onCoquillagesClick: () -> Unit,
    onGemmesOrganiquesClick: () -> Unit,
    onLithotherapieClick: () -> Unit,
    onLearningPathClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onLabClick: () -> Unit,
    onLapidaireClick: () -> Unit,
    onFacetAtelierClick: () -> Unit,
    onSearchClick: () -> Unit,
    onGemOfDayClick: (String) -> Unit,
    onBirthStoneClick: () -> Unit = {}
) {
    val tilt = rememberDeviceTilt()

    Scaffold(
        topBar = {
            HomeTopBar(
                onLanguageClick = onLanguageClick,
                onThemeClick = onThemeClick,
                onAchievementsClick = onAchievementsClick,
                onFavoritesClick = onFavoritesClick,
                onSearchClick = onSearchClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GemOfDayCard(tilt = tilt, onClick = onGemOfDayClick)
            HomeSectionCard(
                title = stringResource(R.string.home_gemmologie_title),
                subtitle = stringResource(R.string.home_gemmologie_subtitle),
                onClick = onGemmologieClick,
                photo = "gem_saphir_bleu",
                tilt = tilt
            )
            HomeSectionCard(
                title = stringResource(R.string.birth_title),
                subtitle = stringResource(R.string.birth_subtitle),
                onClick = onBirthStoneClick,
                photo = "gem_amethyste_facette",
                tilt = tilt,
                badge = stringResource(R.string.home_new_badge)
            )
            HomeSectionCard(
                title = stringResource(R.string.home_lapidaire_title),
                subtitle = stringResource(R.string.home_lapidaire_subtitle),
                onClick = onLapidaireClick,
                photo = "lapidaire_machine_facettage_moderne",
                tilt = tilt
            )
            HomeSectionCard(
                title = stringResource(R.string.home_facet_title),
                subtitle = stringResource(R.string.home_facet_subtitle),
                onClick = onFacetAtelierClick,
                photo = "gem_diamant_facette",
                tilt = tilt
            )
            HomeSectionCard(
                title = stringResource(R.string.home_lab_title),
                subtitle = stringResource(R.string.home_lab_subtitle),
                onClick = onLabClick,
                photo = "gem_quartz_rutile_inclusion",
                tilt = tilt
            )
            TileRow {
                HomeTile(
                    title = stringResource(R.string.home_meteorites_title),
                    subtitle = stringResource(R.string.home_meteorites_subtitle),
                    onClick = onMeteoritesClick,
                    photo = "gem_meteorite_esquel_brute",
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
                HomeTile(
                    title = stringResource(R.string.home_fossiles_title),
                    subtitle = stringResource(R.string.home_fossiles_subtitle),
                    onClick = onFossilesClick,
                    photo = "gem_fossile_ammonite_madagascar_facette",
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
            }
            TileRow {
                HomeTile(
                    title = stringResource(R.string.home_coquillages_title),
                    subtitle = stringResource(R.string.home_coquillages_subtitle),
                    onClick = onCoquillagesClick,
                    photo = "gem_coquillage_ormeau_brute",
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
                HomeTile(
                    title = stringResource(R.string.home_gemmes_organiques_title),
                    subtitle = stringResource(R.string.home_gemmes_organiques_subtitle),
                    onClick = onGemmesOrganiquesClick,
                    photo = "gem_perle_facette",
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
            }
            HomeSectionCard(
                title = stringResource(R.string.home_lithotherapie_title),
                subtitle = stringResource(R.string.home_lithotherapie_subtitle),
                onClick = onLithotherapieClick,
                photo = "gem_amethyste_brute",
                tilt = tilt
            )
            HomeSectionCard(
                title = stringResource(R.string.home_learning_path_title),
                subtitle = stringResource(R.string.home_learning_path_subtitle),
                onClick = onLearningPathClick,
                photo = "gem_aigue_marine_facette",
                tilt = tilt
            )
        }
    }
}

/** Recherche, favoris et boutique à portée de main ; le reste (succès, langue, thème) dans le menu ⋮. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    onLanguageClick: () -> Unit,
    onThemeClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val context = LocalContext.current
    val language = remember { LanguageRepository.getLanguage(context) }
    var menuOpen by remember { mutableStateOf(false) }
    fun choose(action: () -> Unit): () -> Unit = {
        menuOpen = false
        action()
    }
    TopAppBar(
        title = { Text("Gems of Rod", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.global_search_title))
            }
            IconButton(onClick = onFavoritesClick) {
                Icon(Icons.Filled.Favorite, contentDescription = stringResource(R.string.favorites_title))
            }
            IconButton(onClick = { context.openWebLink(SHOP_URL) }) {
                Icon(Icons.Filled.Storefront, contentDescription = stringResource(R.string.home_shop_title))
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.facet_more))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.achievements_title)) },
                        leadingIcon = { Icon(Icons.Filled.EmojiEvents, contentDescription = null) },
                        onClick = choose(onAchievementsClick)
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_language_title)) },
                        leadingIcon = { Text(language.flagEmoji, fontSize = 20.sp) },
                        onClick = choose(onLanguageClick)
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.theme_title)) },
                        leadingIcon = { Icon(Icons.Filled.Brightness6, contentDescription = null) },
                        onClick = choose(onThemeClick)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

/**
 * Gemme du jour (la même que sur le widget de l'écran d'accueil) : une pierre
 * taillée de sa couleur tourne sur son écrin sombre ; on la fait tourner au
 * doigt, et la carte ouvre sa fiche.
 */
@Composable
private fun GemOfDayCard(tilt: State<Offset>, onClick: (String) -> Unit) {
    val today = LocalDate.now().dayOfYear
    val gem = remember(today) { GemsRepository.gemOfDay(today) }
    val shape = RoundedCornerShape(24.dp)
    // Textes agrandis : la pierre cède de la place au nom, qui reste le plus grand texte de la carte.
    val stone = if (LocalDensity.current.fontScale > 1.05f) 126.dp else 164.dp
    GemCard(
        onClick = { onClick(gem.id) },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF18241C)),
        border = null,
        modifier = Modifier.fillMaxWidth().premiumCardBorder(shape)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF2B4033), Color(0xFF18241C), Color(0xFF111A14)))
                )
                .padding(start = 20.dp, end = 10.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.widget_gem_of_day_label),
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.6.sp,
                    color = GorGold
                )
                WholeWordText(
                    text = gem.localized().nom,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GorIvory
                )
                Text(
                    // une information par ligne : pas de « · » orphelin quand les textes sont agrandis
                    text = stringResource(gem.couleur.labelRes) + "\n" + stringResource(gem.rarete.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GorSage
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(stone)
                    .background(
                        Brush.radialGradient(
                            listOf(gem.couleur.swatch.copy(alpha = 0.5f), Color.Transparent)
                        )
                    )
            ) {
                RotatingGem(
                    category = gem.couleur,
                    spinning = true,
                    draggable = true,
                    tilt = tilt,
                    modifier = Modifier.size(stone * 0.9f)
                )
            }
        }
    }
}

@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth(), content = content)
}

/** Grande carte de rubrique : photo pleine largeur, texte à gauche. */
@Composable
private fun HomeSectionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    photo: String,
    tilt: State<Offset>,
    badge: String? = null
) {
    PhotoCard(
        onClick = onClick,
        photo = photo,
        tilt = tilt,
        shade = Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Black.copy(alpha = 0.25f))),
        minHeight = 136.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center).padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GorInk,
                        modifier = Modifier
                            .background(GorGold, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                WholeWordText(text = title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }
    }
}

/** Demi-carte de rubrique : photo en hauteur, texte en bas. */
@Composable
private fun HomeTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    photo: String,
    tilt: State<Offset>,
    modifier: Modifier = Modifier
) {
    PhotoCard(
        onClick = onClick,
        photo = photo,
        tilt = tilt,
        shade = Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.08f),
            0.4f to Color.Black.copy(alpha = 0.3f),
            1f to Color.Black.copy(alpha = 0.86f)
        ),
        // Deux tuiles côte à côte gardent la même hauteur, plus grande si les textes sont agrandis.
        minHeight = 178.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.6f),
        fixedHeight = true,
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
        ) {
            WholeWordText(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontSize = 19.sp,
                lineHeight = 23.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Carte photo en profondeur : la photo, un peu plus grande que la carte,
 * glisse derrière le cadre quand on incline le téléphone ou qu'on fait défiler
 * la page, et le texte glisse légèrement en sens inverse, devant.
 */
@Composable
private fun PhotoCard(
    onClick: () -> Unit,
    photo: String,
    tilt: State<Offset>,
    shade: Brush,
    minHeight: Dp,
    modifier: Modifier = Modifier,
    fixedHeight: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    var height by remember { mutableFloatStateOf(0f) }
    GemCard(onClick = onClick, shape = RoundedCornerShape(20.dp), modifier = modifier) {
        // Place de la carte dans l'écran, de -1 (haut) à 1 (bas).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    val half = it.findRootCoordinates().size.height / 2f
                    if (half > 0f) height = ((it.positionInRoot().y + it.size.height / 2f - half) / half).coerceIn(-1f, 1f)
                }
        ) {
            val painter = rememberSampledDrawablePainter(photo, 400.dp)
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            scaleX = 1.2f
                            scaleY = 1.2f
                            translationX = tilt.value.x * size.width * 0.05f
                            translationY = (tilt.value.y * 0.04f - height * 0.05f) * size.height
                        }
                )
            }
            Box(modifier = Modifier.matchParentSize().background(shade))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fixedHeight) Modifier.height(minHeight) else Modifier.heightIn(min = minHeight))
                    .graphicsLayer {
                        translationX = -tilt.value.x * 5.dp.toPx()
                        translationY = -tilt.value.y * 4.dp.toPx()
                    },
                content = content
            )
        }
    }
}
