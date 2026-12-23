package fr.gemsofrod.encyclopedie.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.ClientRepository
import fr.gemsofrod.encyclopedie.data.StockBackupPrefs
import fr.gemsofrod.encyclopedie.data.StockCsvExporter
import fr.gemsofrod.encyclopedie.data.StockItem
import fr.gemsofrod.encyclopedie.data.StockRepository
import fr.gemsofrod.encyclopedie.data.StockStatus
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Vue d'ensemble du stock : valeur totale, coût total d'achat, répartition
 * par statut, alertes simples (fiches sans prix ou sans photo) — calculées à
 * la volée depuis [StockRepository.allItems], sans état persisté propre —
 * et un rappel de sauvegarde ([StockBackupPrefs]). Le stock n'étant stocké
 * que localement, la « sauvegarde » ici passe par le sélecteur de fichiers
 * système ([ActivityResultContracts.CreateDocument]), qui permet de choisir
 * Google Drive comme destination si l'app Drive est installée — sans
 * intégration OAuth/API, l'OS gère l'authentification.
 */
@Composable
fun StockDashboardScreen(onBackClick: () -> Unit, onSalesHistoryClick: () -> Unit, onClientClick: (String) -> Unit) {
    val items = StockRepository.allItems()

    Scaffold(
        topBar = {
            GemTopBar(
                title = stringResource(R.string.stock_dashboard_title),
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onSalesHistoryClick) {
                        Icon(Icons.Filled.History, contentDescription = stringResource(R.string.stock_sales_history_title))
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.stock_dashboard_empty_state),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.FRANCE) }
            val totalValue = items.sumOf { it.prixVente ?: 0.0 }
            val totalCost = items.sumOf { it.coutAchat ?: 0.0 }
            val noPriceCount = items.count { it.prixVente == null }
            val noPhotoCount = items.count { it.photoFileName == null }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryCard(
                    totalValueText = currencyFormat.format(totalValue),
                    totalCostText = currencyFormat.format(totalCost),
                    itemCount = items.size
                )
                StatusBreakdownCard(items = items)
                AlertsCard(noPriceCount = noPriceCount, noPhotoCount = noPhotoCount)
                VipReminderCard(onClientClick = onClientClick)
                BackupCard(items = items)
            }
        }
    }
}

@Composable
private fun SummaryCard(totalValueText: String, totalCostText: String, itemCount: Int) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.stock_dashboard_item_count_format, itemCount),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SummaryRow(label = stringResource(R.string.stock_dashboard_total_value_label), valueText = totalValueText)
            SummaryRow(label = stringResource(R.string.stock_dashboard_total_cost_label), valueText = totalCostText)
        }
    }
}

@Composable
private fun SummaryRow(label: String, valueText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        WholeWordText(
            text = valueText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun statusColor(status: StockStatus): Color = when (status) {
    StockStatus.EN_STOCK -> Color(0xFF4C8C4A)
    StockStatus.RESERVE -> Color(0xFFC69B3A)
    StockStatus.VENDU -> Color(0xFF8A8A8A)
    StockStatus.CONSIGNATION -> Color(0xFF5C7CBE)
}

private fun statusLabelRes(status: StockStatus): Int = when (status) {
    StockStatus.EN_STOCK -> R.string.stock_status_en_stock
    StockStatus.RESERVE -> R.string.stock_status_reserve
    StockStatus.VENDU -> R.string.stock_status_vendu
    StockStatus.CONSIGNATION -> R.string.stock_status_consignation
}

@Composable
private fun StatusBreakdownCard(items: List<StockItem>) {
    val counts = StockStatus.entries.associateWith { status -> items.count { it.statut == status } }
    val maxCount = (counts.values.maxOrNull() ?: 0).coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WholeWordText(
                text = stringResource(R.string.stock_dashboard_status_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            StockStatus.entries.forEach { status ->
                val count = counts[status] ?: 0
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(statusLabelRes(status)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(count / maxCount.toFloat())
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor(status))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertsCard(noPriceCount: Int, noPhotoCount: Int) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WholeWordText(
                text = stringResource(R.string.stock_dashboard_alerts_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            if (noPriceCount == 0 && noPhotoCount == 0) {
                Text(
                    text = stringResource(R.string.stock_dashboard_no_alerts),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            } else {
                if (noPriceCount > 0) {
                    Text(
                        text = stringResource(R.string.stock_dashboard_alert_no_price_format, noPriceCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                if (noPhotoCount > 0) {
                    Text(
                        text = stringResource(R.string.stock_dashboard_alert_no_photo_format, noPhotoCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

/** Au-delà de ce nombre de jours sans contact enregistré, un client VIP est signalé. */
private const val VIP_REMINDER_DAYS = 60

/**
 * Rappelle les clients VIP ([Client.estVip]) sans contact enregistré depuis
 * plus de [VIP_REMINDER_DAYS] jours (ou jamais contactés) — cohérent avec la
 * segmentation clients de la base de connaissance (VIP : contact direct,
 * newsletter prioritaire). N'affiche rien si aucun client n'est marqué VIP.
 */
@Composable
private fun VipReminderCard(onClientClick: (String) -> Unit) {
    val vipClients = ClientRepository.allClients().filter { it.estVip }
    if (vipClients.isEmpty()) return

    val toRemind = vipClients.filter { client ->
        val contactMillis = client.dernierContactMillis
        contactMillis == null || TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - contactMillis) >= VIP_REMINDER_DAYS
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WholeWordText(
                text = stringResource(R.string.stock_dashboard_vip_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (toRemind.isEmpty()) {
                Text(
                    text = stringResource(R.string.stock_dashboard_vip_no_reminder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                toRemind.forEach { client ->
                    val contactMillis = client.dernierContactMillis
                    val subtitle = if (contactMillis != null) {
                        val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - contactMillis).toInt()
                        stringResource(R.string.stock_dashboard_vip_reminder_days_format, days)
                    } else {
                        stringResource(R.string.stock_dashboard_vip_reminder_never)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onClientClick(client.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = client.nom,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/** Au-delà de ce nombre de jours depuis la dernière sauvegarde, on relance le rappel. */
private const val BACKUP_REMINDER_DAYS = 14

@Composable
private fun BackupCard(items: List<StockItem>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    var lastBackupMillis by remember { mutableStateOf(StockBackupPrefs.lastBackupMillis(context)) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        isSaving = true
        scope.launch {
            withContext(Dispatchers.IO) {
                val file = StockCsvExporter.exportZip(context, items)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { it.copyTo(out) }
                }
            }
            StockBackupPrefs.recordBackupNow(context)
            lastBackupMillis = StockBackupPrefs.lastBackupMillis(context)
            isSaving = false
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WholeWordText(
                text = stringResource(R.string.stock_backup_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            val backupMillis = lastBackupMillis
            val message = if (backupMillis == null) {
                stringResource(R.string.stock_backup_never_done)
            } else {
                val daysSince = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - backupMillis)
                if (daysSince >= BACKUP_REMINDER_DAYS) {
                    stringResource(R.string.stock_backup_reminder_format, daysSince.toInt())
                } else {
                    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE) }
                    stringResource(R.string.stock_backup_last_done_format, dateFormat.format(Date(backupMillis)))
                }
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                enabled = !isSaving,
                onClick = {
                    val fileName = "stock_gems_of_rod_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.FRANCE).format(Date())}.zip"
                    saveLauncher.launch(fileName)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.stock_backup_now_button))
                }
            }
        }
    }
}
