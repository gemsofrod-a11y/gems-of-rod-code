package fr.gemsofrod.encyclopedie.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.NewsRepository
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import fr.gemsofrod.encyclopedie.ui.theme.GorInk

/** Étiquette « NOUVEAU », affichée jusqu'à la première ouverture de [newsKey] (voir [NewsRepository]). */
@Composable
fun NewBadge(newsKey: String?, modifier: Modifier = Modifier) {
    if (newsKey == null || !NewsRepository.isNew(newsKey)) return
    Text(
        text = stringResource(R.string.home_new_badge),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = GorInk,
        maxLines = 1,
        modifier = modifier
            .background(GorGold, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
