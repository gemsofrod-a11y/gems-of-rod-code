package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.GemImageCredit
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemRarete
import fr.gemsofrod.encyclopedie.ui.labelRes
import fr.gemsofrod.encyclopedie.ui.motion.carousel3D
import fr.gemsofrod.encyclopedie.ui.motion.press3D
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter

// Éléments communs aux fiches du catalogue (gemmes, météorites, fossiles,
// coquillages, lithothérapie) : un seul endroit à modifier pour les cinq.

/** Étiquette de rareté, de plus en plus dorée. */
@Composable
fun RareteBadge(rarete: GemRarete) {
    val scheme = MaterialTheme.colorScheme
    val (background, foreground) = when (rarete) {
        GemRarete.COURANTE, GemRarete.PEU_COMMUNE -> scheme.surfaceVariant to scheme.onSurfaceVariant
        GemRarete.RARE -> scheme.primaryContainer to scheme.onPrimaryContainer
        GemRarete.EXCEPTIONNELLE -> scheme.primary to scheme.onPrimary
    }
    Surface(shape = RoundedCornerShape(50), color = background) {
        Text(
            text = stringResource(rarete.labelRes),
            style = MaterialTheme.typography.labelLarge,
            color = foreground,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/** Ligne « caractéristique — valeur » d'une fiche. */
@Composable
fun FicheRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
fun FicheDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp),
        color = MaterialTheme.colorScheme.background
    )
}

/**
 * Photos d'une fiche, la pierre brute d'abord : elles pivotent comme sur un
 * présentoir en passant les bords, et s'ouvrent en plein écran au toucher.
 */
@Composable
fun CatalogPhotoGallery(images: List<GemImageCredit>, cutCaptionRes: Int = R.string.gem_photo_cut) {
    val ordered = remember(images) { images.sortedBy { if (it.type == GemImageType.BRUTE) 0 else 1 } }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(ordered) { credit -> CatalogPhotoCard(credit, cutCaptionRes) }
    }
}

@Composable
private fun CatalogPhotoCard(credit: GemImageCredit, cutCaptionRes: Int) {
    val painter = rememberSampledDrawablePainter(credit.drawableName, 220.dp) ?: return
    val caption = stringResource(
        when (credit.type) {
            GemImageType.BRUTE -> R.string.gem_photo_raw
            GemImageType.FACETTEE -> cutCaptionRes
            GemImageType.INCLUSION -> R.string.gem_photo_inclusion
        }
    )
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    if (fullscreen) FullscreenDrawablePhoto(credit.drawableName, caption) { fullscreen = false }

    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Column(modifier = Modifier.width(220.dp).carousel3D()) {
        Image(
            painter = painter,
            contentDescription = caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .press3D(interactionSource, shape)
                .premiumCardBorder(shape)
                .clip(shape)
                .clickable(interactionSource, LocalIndication.current) { fullscreen = true }
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = stringResource(
                if (credit.sourceUrl.contains("wikimedia.org", ignoreCase = true)) R.string.photo_credit_wikimedia else R.string.photo_credit,
                credit.author,
                credit.license
            ),
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
