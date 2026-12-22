package fr.gemsofrod.encyclopedie.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.MenuCard

/**
 * Hub du laboratoire gemmologique : point d'entrée unique vers les outils
 * d'identification (analyse rapide par formulaire, analyse guidée pas-à-pas)
 * et les ressources de référence (instruments, lexique) déjà existantes,
 * jusqu'ici accessibles uniquement depuis l'outil d'analyse rapide.
 */
@Composable
fun LabMenuScreen(
    onQuickAnalysisClick: () -> Unit,
    onGuidedAnalysisClick: () -> Unit,
    onNotebookClick: () -> Unit,
    onInstrumentsClick: () -> Unit,
    onReflectivityMeterClick: () -> Unit,
    onNuancierClick: () -> Unit,
    onDiamondGradingClick: () -> Unit,
    onTreatmentsClick: () -> Unit,
    onMineralFormationClick: () -> Unit,
    onStockClick: () -> Unit,
    onClientsClick: () -> Unit,
    onSuppliersClick: () -> Unit,
    onLegendaryClick: () -> Unit,
    onRingConfiguratorClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.lab_menu_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.lab_menu_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MenuCard(
                icon = Icons.Filled.Science,
                title = stringResource(R.string.lab_quick_analysis_title),
                subtitle = stringResource(R.string.lab_quick_analysis_subtitle),
                onClick = onQuickAnalysisClick
            )
            MenuCard(
                icon = Icons.Filled.Biotech,
                title = stringResource(R.string.lab_guided_analysis_title),
                subtitle = stringResource(R.string.lab_guided_analysis_subtitle),
                onClick = onGuidedAnalysisClick
            )
            MenuCard(
                icon = Icons.Filled.Edit,
                title = stringResource(R.string.lab_notebook_title),
                subtitle = stringResource(R.string.lab_notebook_subtitle),
                onClick = onNotebookClick
            )
            MenuCard(
                icon = Icons.Filled.Info,
                title = stringResource(R.string.instruments_title),
                subtitle = stringResource(R.string.analyse_instruments_card_subtitle),
                onClick = onInstrumentsClick
            )
            MenuCard(
                icon = Icons.Filled.CameraAlt,
                title = stringResource(R.string.lab_reflectivity_title),
                subtitle = stringResource(R.string.lab_reflectivity_subtitle),
                onClick = onReflectivityMeterClick
            )
            MenuCard(
                icon = Icons.Filled.Palette,
                title = stringResource(R.string.lab_nuancier_title),
                subtitle = stringResource(R.string.lab_nuancier_subtitle),
                onClick = onNuancierClick
            )
            MenuCard(
                icon = Icons.Filled.Diamond,
                title = stringResource(R.string.lab_diamond_grading_title),
                subtitle = stringResource(R.string.lab_diamond_grading_subtitle),
                onClick = onDiamondGradingClick
            )
            MenuCard(
                icon = Icons.Filled.Verified,
                title = stringResource(R.string.lab_treatments_title),
                subtitle = stringResource(R.string.lab_treatments_subtitle),
                onClick = onTreatmentsClick
            )
            MenuCard(
                icon = Icons.Filled.OndemandVideo,
                title = stringResource(R.string.lab_mineral_formation_title),
                subtitle = stringResource(R.string.lab_mineral_formation_subtitle),
                onClick = onMineralFormationClick
            )
            MenuCard(
                icon = Icons.Filled.Inventory2,
                title = stringResource(R.string.lab_stock_title),
                subtitle = stringResource(R.string.lab_stock_subtitle),
                onClick = onStockClick
            )
            MenuCard(
                icon = Icons.Filled.People,
                title = stringResource(R.string.lab_clients_title),
                subtitle = stringResource(R.string.lab_clients_subtitle),
                onClick = onClientsClick
            )
            MenuCard(
                icon = Icons.Filled.LocalShipping,
                title = stringResource(R.string.lab_suppliers_title),
                subtitle = stringResource(R.string.lab_suppliers_subtitle),
                onClick = onSuppliersClick
            )
            MenuCard(
                icon = Icons.Filled.DonutLarge,
                title = stringResource(R.string.lab_ring_configurator_title),
                subtitle = stringResource(R.string.lab_ring_configurator_subtitle),
                onClick = onRingConfiguratorClick
            )
            MenuCard(
                icon = Icons.Filled.Public,
                title = stringResource(R.string.legendary_menu_title),
                subtitle = stringResource(R.string.legendary_menu_subtitle),
                onClick = onLegendaryClick
            )
        }
    }
}
