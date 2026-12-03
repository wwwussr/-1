package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.MetalsCatalog
import com.example.data.model.MetalCategory
import com.example.data.model.MetalRow
import com.example.ui.components.FavoriteToggleButton
import com.example.ui.components.MonoBadge
import com.example.ui.components.SpecMetricTile
import com.example.ui.components.TechSearchField
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.WorkshopUiState

@Composable
fun MetalsScreen(
    uiState: WorkshopUiState,
    favoriteIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCategoryFilterChange: (MetalCategory?) -> Unit,
    onSelectMetal: (MetalRow?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCalculateMetalWeight: (MetalRow) -> Unit,
    modifier: Modifier = Modifier,
) {
    val q = uiState.metalQuery.trim().lowercase()
    val filtered = remember(q, uiState.metalCategoryFilter) {
        MetalsCatalog.metals.filter { m ->
            val catOk = uiState.metalCategoryFilter == null || m.category == uiState.metalCategoryFilter
            val queryOk = q.isBlank() ||
                m.gostGrade.lowercase().contains(q) ||
                m.foreignEquivalents.lowercase().contains(q) ||
                m.applications.lowercase().contains(q)
            catOk && queryOk
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TechSearchField(
                query = uiState.metalQuery,
                onQueryChange = onQueryChange,
                placeholder = "Марка ГОСТ, AISI (304, 1045) или деталь…",
                testTag = "metals_search_input",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = uiState.metalCategoryFilter == null,
                    onClick = { onCategoryFilterChange(null) },
                    label = { Text("Все (${MetalsCatalog.metals.size})") },
                    modifier = Modifier.testTag("metal_filter_all"),
                )
                MetalCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = uiState.metalCategoryFilter == cat,
                        onClick = {
                            onCategoryFilterChange(if (uiState.metalCategoryFilter == cat) null else cat)
                        },
                        label = { Text(cat.title) },
                        modifier = Modifier.testTag("metal_filter_${cat.name}"),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(filtered, key = { it.id }) { metal ->
                MetalRowCard(
                    metal = metal,
                    isFavorite = metal.id in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(metal.id) },
                    onClick = { onSelectMetal(metal) },
                )
            }
        }
    }

    uiState.selectedMetal?.let { metal ->
        MetalDetailSheet(
            metal = metal,
            isFavorite = metal.id in favoriteIds,
            onToggleFavorite = { onToggleFavorite(metal.id) },
            onCalculateWeight = {
                onSelectMetal(null)
                onCalculateMetalWeight(metal)
            },
            onDismiss = { onSelectMetal(null) },
        )
    }
}

@Composable
private fun MetalRowCard(
    metal: MetalRow,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("metal_${metal.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = metal.gostGrade,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        MonoBadge(
                            text = "ρ ${metal.densityGcm3}",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = metal.foreignEquivalents,
                        style = MonoDataStyle.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FavoriteToggleButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    testTag = "fav_${metal.id}",
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${metal.hardness} • ${metal.applications}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Резание:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { (metal.machinabilityPct / 220f).coerceIn(0.08f, 1f) },
                    modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = when {
                        metal.machinabilityPct >= 100 -> MaterialTheme.colorScheme.tertiary
                        metal.machinabilityPct >= 55 -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.error
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Text(
                    text = "${metal.machinabilityPct}%",
                    style = MonoDataStyle.copy(fontSize = 12.sp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetalDetailSheet(
    metal: MetalRow,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCalculateWeight: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = metal.gostGrade,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${metal.category.title} • ${metal.foreignEquivalents}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FavoriteToggleButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    testTag = "sheet_fav_${metal.id}",
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Плотность ρ", "${metal.densityGcm3} г/см³", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                SpecMetricTile("Обрабатываемость", "${metal.machinabilityPct}% (от А12)", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Твёрдость", metal.hardness, modifier = Modifier.weight(1f))
                SpecMetricTile("Прочность σв", metal.tensileStrengthMpa, modifier = Modifier.weight(1f))
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Скорость резания Vc (м/мин): ${metal.cuttingSpeedMMin}", style = MonoDataStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                    Text("Свариваемость: ${metal.weldability}", style = MaterialTheme.typography.bodyMedium)
                    Text("Применение: ${metal.applications}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Совет слесарю и наладчику", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(metal.shopTips, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Button(
                onClick = onCalculateWeight,
                modifier = Modifier.fillMaxWidth().testTag("metal_calc_weight_btn"),
            ) {
                Icon(Icons.Filled.Scale, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Рассчитать массу заготовки (ρ = ${metal.densityGcm3})")
            }
        }
    }
}
