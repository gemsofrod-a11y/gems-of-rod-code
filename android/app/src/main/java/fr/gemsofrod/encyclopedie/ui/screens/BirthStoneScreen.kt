package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.BirthCardImage
import fr.gemsofrod.encyclopedie.data.BirthCardTexts
import fr.gemsofrod.encyclopedie.data.BirthStones
import fr.gemsofrod.encyclopedie.data.Gem
import fr.gemsofrod.encyclopedie.data.GemImageType
import fr.gemsofrod.encyclopedie.data.GemImages
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.RotatingGem
import fr.gemsofrod.encyclopedie.ui.components.SectionMedallion
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.components.premiumCardBorder
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.localizedLabel
import fr.gemsofrod.encyclopedie.ui.motion.flipIn
import fr.gemsofrod.encyclopedie.ui.motion.rememberDeviceTilt
import fr.gemsofrod.encyclopedie.ui.rememberSampledDrawablePainter
import fr.gemsofrod.encyclopedie.ui.shareGeneratedFile
import fr.gemsofrod.encyclopedie.ui.theme.GorGold
import fr.gemsofrod.encyclopedie.ui.theme.GorIvory
import fr.gemsofrod.encyclopedie.ui.theme.GorSage
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

/** « 23 octobre », « October 23 », « 10月23日 » : l'ordre et le mot du mois suivent la langue. */
private fun dayAndMonth(month: Int, day: Int, locale: Locale): String {
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMMM")
    // une année bissextile, pour accepter le 29 février
    return MonthDay.of(month, day).atYear(2024).format(DateTimeFormatter.ofPattern(pattern, locale))
}

/**
 * « Ma pierre de naissance » : le jour et le mois donnent le signe, la pierre
 * du mois et celles du signe, sur une carte à partager. La date n'est ni
 * enregistrée ni envoyée, et l'année n'est pas demandée.
 */
@Composable
fun BirthStoneScreen(
    onGemClick: (Gem) -> Unit,
    onBackClick: () -> Unit,
    initialMonth: Int = LocalDate.now().monthValue,
    initialDay: Int = LocalDate.now().dayOfMonth
) {
    var month by rememberSaveable { mutableIntStateOf(initialMonth) }
    var day by rememberSaveable { mutableIntStateOf(initialDay) }
    var sharing by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0]

    val sign = BirthStones.sign(month, day)
    val monthStones = remember(month) { BirthStones.monthStones(month) }
    val signStones = remember(sign) { BirthStones.signStones(sign, 4) }
    val (start, end) = BirthStones.period(sign)
    val texts = BirthCardTexts(
        date = dayAndMonth(month, day, locale),
        sign = localizedLabel(sign),
        period = dayAndMonth(start.first, start.second, locale) + " – " + dayAndMonth(end.first, end.second, locale),
        monthLabel = stringResource(R.string.birth_month_stone),
        monthStones = monthStones.map { it.localized().nom }.joinToString(" · "),
        signLabel = stringResource(R.string.birth_sign_stones),
        signStones = signStones.map { it.localized().nom }.joinToString(" · ")
    )
    val shareTitle = stringResource(R.string.birth_share)

    Scaffold(
        topBar = { GemTopBar(title = stringResource(R.string.birth_title), onBackClick = onBackClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.birth_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Picker(
                    value = day.toString(),
                    options = (1..BirthStones.daysIn(month)).map { it.toString() },
                    onChoose = { day = it + 1 },
                    modifier = Modifier.weight(0.7f)
                )
                val names = Month.entries.map { m ->
                    m.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.titlecase(locale) }
                }
                Picker(
                    value = names[month - 1],
                    options = names,
                    onChoose = {
                        month = it + 1
                        day = day.coerceAtMost(BirthStones.daysIn(month))
                    },
                    modifier = Modifier.weight(1.3f)
                )
            }
            BirthCard(sign, month, texts, monthStones, signStones, onGemClick)
            Button(
                onClick = {
                    sharing = true
                    scope.launch {
                        context.shareGeneratedFile("image/png", shareTitle) {
                            BirthCardImage.write(context, sign, monthStones, texts)
                        }
                        sharing = false
                    }
                },
                enabled = !sharing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.IosShare, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(shareTitle, modifier = Modifier.padding(start = 10.dp))
            }
            Text(
                text = stringResource(R.string.birth_privacy),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Picker(value: String, options: List<String>, onChoose: (Int) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            WholeWordText(value, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(text = { Text(option) }, onClick = {
                    open = false
                    onChoose(index)
                })
            }
        }
    }
}

@Composable
private fun BirthCard(
    sign: String,
    month: Int,
    texts: BirthCardTexts,
    monthStones: List<Gem>,
    signStones: List<Gem>,
    onGemClick: (Gem) -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    val tilt = rememberDeviceTilt()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .flipIn("$sign$month")
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF2F4838), Color(0xFF18241C), Color(0xFF0D1511))))
            .premiumCardBorder(shape)
            .padding(horizontal = 18.dp, vertical = 22.dp)
    ) {
        SectionMedallion(label = sign, size = 84.dp)
        WholeWordText(texts.sign, style = MaterialTheme.typography.headlineLarge, color = GorIvory, textAlign = TextAlign.Center)
        Text(texts.period, style = MaterialTheme.typography.bodyMedium, color = GorSage, textAlign = TextAlign.Center)
        CardLabel(texts.monthLabel)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
            monthStones.forEach { gem ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (monthStones.size > 1) 138.dp else 176.dp)
                            .background(Brush.radialGradient(listOf(gem.couleur.swatch.copy(alpha = 0.55f), Color.Transparent)))
                    ) {
                        // une perle ou une opale ne se taille pas à facettes : elle garde sa photo
                        if (BirthStones.isRounded(gem)) {
                            StonePhoto(gem, 100)
                        } else {
                            RotatingGem(
                                category = gem.couleur, spinning = true, draggable = true, tilt = tilt,
                                modifier = Modifier.fillMaxSize(0.92f)
                            )
                        }
                    }
                    WholeWordText(
                        gem.localized().nom, style = MaterialTheme.typography.headlineSmall, color = GorIvory, textAlign = TextAlign.Center
                    )
                }
            }
        }
        CardLabel(texts.signLabel)
        // deux par rangée quand les textes sont agrandis, pour laisser la place aux noms
        val perRow = if (LocalDensity.current.fontScale > 1.1f) 2 else 4
        signStones.chunked(perRow).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            row.forEach { gem ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onGemClick(gem) }
                ) {
                    StonePhoto(gem, 58)
                    WholeWordText(
                        gem.localized().nom, style = MaterialTheme.typography.titleSmall, color = GorIvory, textAlign = TextAlign.Center
                    )
                }
            }
        } }
        Text("Gems of Rod", style = MaterialTheme.typography.titleLarge, color = GorGold, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun CardLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = GorGold,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun StonePhoto(gem: Gem, size: Int) {
    val credits = GemImages.creditsFor(gem.id)
    val photo = rememberSampledDrawablePainter(
        (credits.firstOrNull { it.type == GemImageType.FACETTEE } ?: credits.firstOrNull())?.drawableName, size.dp
    )
    if (photo == null) {
        RotatingGem(category = gem.couleur, modifier = Modifier.size(size.dp))
    } else {
        Image(
            painter = photo, contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.dp).clip(CircleShape).border(1.5.dp, GorGold, CircleShape)
        )
    }
}
