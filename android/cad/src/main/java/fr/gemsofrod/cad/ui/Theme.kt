package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Palette de l'atelier : graphite, or champagne (mêmes valeurs que les maquettes validées). */
object C {
    val bg = Color(0xFF0F1114); val panel = Color(0xFF171A1F); val panel2 = Color(0xFF1E2228); val line = Color(0xFF2A2F37)
    val text = Color(0xFFECE8E0); val text2 = Color(0xFF8D9199); val gold = Color(0xFFC9A45C); val gold2 = Color(0xFFE2C389)
    val ok = Color(0xFF5FB88A); val warn = Color(0xFFE0A43C); val err = Color(0xFFFF7A6E); val sel = Color(0xFF8CC4FF)
    val axisX = Color(0xFFFF5A52); val axisY = Color(0xFF5FD17A); val axisZ = Color(0xFF4F9DFF)
}

val Serif = FontFamily.Serif
val TitleStyle = TextStyle(fontFamily = Serif, fontSize = 26.sp, color = C.text)

@Composable
fun CadTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = darkColorScheme(primary = C.gold, onPrimary = Color(0xFF1A1408), background = C.bg, surface = C.panel, onSurface = C.text, onBackground = C.text),
    content = content,
)

@Composable
fun Label(text: String, modifier: Modifier = Modifier) =
    Text(text.uppercase(), modifier = modifier.padding(top = 10.dp, bottom = 6.dp), color = C.text2, fontSize = 11.sp, letterSpacing = 1.2.sp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Chips(items: List<Pair<String, String>>, selected: String?, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        items.forEach { (id, label) -> Chip(label, id == selected) { onSelect(id) } }
    }
}

@Composable
fun Chip(label: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(50)).background(if (on) C.gold.copy(alpha = 0.14f) else Color.Transparent)
            .border(BorderStroke(1.dp, if (on) C.gold else C.line), RoundedCornerShape(50)).clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) { Text(label, color = if (on) C.gold2 else Color(0xFFCFCAC0), fontSize = 13.sp) }
}

@Composable
fun ValueSlider(label: String, value: Double, range: ClosedFloatingPointRange<Double>, unit: String, decimals: Int = 2, hint: String? = null,
                step: Double = 0.05, onChange: (Double) -> Unit) {
    val range0 = range; val step0 = step
    // plage calculée à l'envers ou vide (maximum de perles sous le minimum…), pas nul : coerceIn plantait l'app (audit du 19/12/2026)
    val lo = minOf(range0.start, range0.endInclusive).takeIf { it.isFinite() } ?: 0.0
    val hi = maxOf(range0.start, range0.endInclusive).takeIf { it.isFinite() && it > lo } ?: (lo + 1e-6)
    @Suppress("NAME_SHADOWING") val range = lo..hi
    @Suppress("NAME_SHADOWING") val step = if (step0 > 0 && step0.isFinite()) step0 else 0.05
    // la valeur se touche pour être tapée au clavier (virgule ou point), ramenée dans la plage du curseur
    var typing by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(label, color = Color(0xFFCFCAC0), fontSize = 13.sp, modifier = Modifier.weight(1f))
            Row(Modifier.clip(RoundedCornerShape(6.dp)).border(1.dp, C.line, RoundedCornerShape(6.dp)).clickable { typing = true }.padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.Bottom) {
                Text(fmt(value, decimals), color = C.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(" $unit", color = C.text2, fontSize = 12.sp)
            }
        }
        Slider(
            value = value.toFloat(), valueRange = range.start.toFloat()..range.endInclusive.toFloat(),
            onValueChange = { v -> onChange((Math.round(v / step) * step).coerceIn(range.start, range.endInclusive)) },
            colors = SliderDefaults.colors(thumbColor = C.gold2, activeTrackColor = C.gold, inactiveTrackColor = C.line),
            modifier = Modifier.height(34.dp),
        )
        if (hint != null) Text(hint, color = C.text2, fontSize = 11.sp)
    }
    if (typing) {
        var txt by remember { mutableStateOf(fmt(value, decimals).replace('\u00A0', ' ').replace(" ", "")) }
        val parsed = txt.replace(',', '.').replace(" ", "").toDoubleOrNull()
        val ok = { parsed?.let { onChange(it.coerceIn(range.start, range.endInclusive)) }; typing = false }
        AlertDialog(onDismissRequest = { typing = false }, containerColor = C.panel,
            title = { Text(label, color = C.text) },
            text = {
                Column {
                    OutlinedTextField(txt, { txt = it }, singleLine = true, suffix = { Text(unit) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { ok() }), modifier = Modifier.fillMaxWidth())
                    Text(tr("De {0} à {1} {2}", fmt(range.start, decimals), fmt(range.endInclusive, decimals), unit) +
                        (if (parsed != null && (parsed < range.start || parsed > range.endInclusive)) tr(" — sera ramené dans la plage") else ""), color = C.text2, fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(ok, enabled = parsed != null) { Text(tr("Valider"), color = C.gold2) } },
            dismissButton = { TextButton({ typing = false }) { Text(tr("Annuler"), color = C.text2) } })
    }
}

@Composable
fun Toggle(label: String, on: Boolean, sub: String? = null, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = C.text, fontSize = 14.sp)
            if (sub != null) Text(sub, color = C.text2, fontSize = 11.5.sp)
        }
        Switch(on, onChange, colors = SwitchDefaults.colors(checkedThumbColor = C.gold2, checkedTrackColor = C.gold.copy(alpha = 0.35f), uncheckedTrackColor = C.line, uncheckedThumbColor = C.text2, uncheckedBorderColor = C.line))
    }
}

@Composable
fun Dot(color: Color) = Box(Modifier.size(10.dp).clip(CircleShape).background(color))

@Composable
fun Gap(h: Int = 8) = Spacer(Modifier.height(h.dp))
@Composable
fun HGap(w: Int = 8) = Spacer(Modifier.width(w.dp))

fun fmt(v: Double, decimals: Int = 2): String = String.format(fr.gemsofrod.cad.I18n.locale, "%.${decimals}f", v)
