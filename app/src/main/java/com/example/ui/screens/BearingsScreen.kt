package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.BearingsCatalog
import com.example.data.catalog.ShaftBearingMatrixRow
import com.example.data.model.BearingRow
import com.example.data.model.BearingType
import com.example.data.model.OilSealRow
import com.example.ui.components.BearingSchematicCanvas
import com.example.ui.components.FavoriteToggleButton
import com.example.ui.components.MonoBadge
import com.example.ui.components.OilSealSchematicCanvas
import com.example.ui.components.ProportionalRingBarCanvas
import com.example.ui.components.SpecMetricTile
import com.example.ui.components.SubTabChipsRow
import com.example.ui.components.TechSearchField
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.WorkshopUiState
import com.example.ui.viewmodel.formatDim

@Composable
fun BearingsScreen(
    uiState: WorkshopUiState,
    favoriteIds: Set<String>,
    onSubTabSelect: (Int) -> Unit,
    onShaftFilterChange: (Double?) -> Unit,
    onQueryChange: (String) -> Unit,
    onTypeFilterChange: (BearingType?) -> Unit,
    onSelectBearing: (BearingRow?) -> Unit,
    onSelectOilSeal: (OilSealRow?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val subTabs = listOf("Матрица: Вал / Серии", "Каталог и поиск")
    val q = uiState.bearingQuery.trim().lowercase()

    val filteredMatrix = remember(uiState.selectedShaftFilterMm) {
        val f = uiState.selectedShaftFilterMm
        if (f == null) BearingsCatalog.shaftMatrixRows
        else BearingsCatalog.shaftMatrixRows.filter { it.shaftMm == f }
    }

    val filteredBearings = remember(q, uiState.bearingTypeFilter) {
        BearingsCatalog.bearings.filter { b ->
            val typeOk = uiState.bearingTypeFilter == null || b.type == uiState.bearingTypeFilter
            val dims = "${formatDim(b.innerDiameterMm)}x${formatDim(b.outerDiameterMm)}x${formatDim(b.widthMm)}"
            val queryOk = q.isBlank() ||
                b.isoCode.lowercase().contains(q) ||
                b.gostCode.lowercase().contains(q) ||
                formatDim(b.innerDiameterMm) == q ||
                formatDim(b.outerDiameterMm) == q ||
                dims.contains(q) ||
                b.variantsNote.lowercase().contains(q)
            typeOk && queryOk
        }
    }

    val filteredSeals = remember(q, uiState.bearingTypeFilter) {
        if (uiState.bearingTypeFilter != null || q.isBlank()) emptyList()
        else BearingsCatalog.oilSeals.filter { s ->
            val dims = "${formatDim(s.shaftMm)}x${formatDim(s.housingMm)}x${formatDim(s.heightMm)}"
            dims.contains(q) ||
                s.dinDesignation.lowercase().contains(q) ||
                s.gostDesignation.lowercase().contains(q) ||
                s.matchingSeriesNote.lowercase().contains(q) ||
                "сальник".contains(q) ||
                "манжета".contains(q) ||
                formatDim(s.shaftMm) == q
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SubTabChipsRow(
                titles = subTabs,
                selectedIndex = uiState.bearingSubTab,
                onSelect = onSubTabSelect,
                tagPrefix = "bearing_subtab",
            )

            if (uiState.bearingSubTab == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = uiState.selectedShaftFilterMm == null,
                        onClick = { onShaftFilterChange(null) },
                        label = { Text("Все валы") },
                        modifier = Modifier.testTag("shaft_filter_all"),
                    )
                    BearingsCatalog.shaftDiametersMm.forEach { d ->
                        val selected = uiState.selectedShaftFilterMm == d
                        FilterChip(
                            selected = selected,
                            onClick = { onShaftFilterChange(if (selected) null else d) },
                            label = {
                                Text(
                                    text = "Ø ${formatDim(d)}",
                                    style = MonoDataStyle.copy(fontSize = 13.sp),
                                )
                            },
                            modifier = Modifier.testTag("shaft_filter_${formatDim(d)}"),
                        )
                    }
                }
            } else {
                TechSearchField(
                    query = uiState.bearingQuery,
                    onQueryChange = onQueryChange,
                    placeholder = "Код (6204, 204), размер (20x47) или сальник…",
                    testTag = "bearings_search_input",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = uiState.bearingTypeFilter == null,
                        onClick = { onTypeFilterChange(null) },
                        label = { Text("Все (${BearingsCatalog.bearings.size})") },
                        modifier = Modifier.testTag("bearing_filter_all"),
                    )
                    BearingType.entries.forEach { type ->
                        FilterChip(
                            selected = uiState.bearingTypeFilter == type,
                            onClick = { onTypeFilterChange(if (uiState.bearingTypeFilter == type) null else type) },
                            label = { Text(type.shortTitle) },
                            modifier = Modifier.testTag("bearing_filter_${type.name}"),
                        )
                    }
                }
            }
        }

        if (uiState.bearingSubTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    MatrixLegendCard()
                }
                items(filteredMatrix, key = { "shaft_${it.shaftMm}" }) { matrixRow ->
                    ShaftMatrixGroupCard(
                        row = matrixRow,
                        onSelectBearing = onSelectBearing,
                        onSelectOilSeal = onSelectOilSeal,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    BearingDecoderHintCard()
                }
                if (filteredSeals.isNotEmpty()) {
                    item {
                        Text(
                            text = "Подходящие сальники (${filteredSeals.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(filteredSeals, key = { it.id }) { seal ->
                        OilSealListCard(seal = seal, onClick = { onSelectOilSeal(seal) })
                    }
                }
                items(filteredBearings, key = { it.id }) { row ->
                    BearingRowCard(
                        row = row,
                        isFavorite = row.id in favoriteIds,
                        onToggleFavorite = { onToggleFavorite(row.id) },
                        onClick = { onSelectBearing(row) },
                    )
                }
            }
        }
    }

    uiState.selectedBearing?.let { bearing ->
        BearingDetailSheet(
            bearing = bearing,
            isFavorite = bearing.id in favoriteIds,
            onToggleFavorite = { onToggleFavorite(bearing.id) },
            onSelectOilSeal = { seal ->
                onSelectBearing(null)
                onSelectOilSeal(seal)
            },
            onDismiss = { onSelectBearing(null) },
        )
    }

    uiState.selectedOilSeal?.let { seal ->
        OilSealDetailSheet(
            seal = seal,
            onSelectBearing = { brg ->
                onSelectOilSeal(null)
                onSelectBearing(brg)
            },
            onDismiss = { onSelectOilSeal(null) },
        )
    }
}

@Composable
private fun MatrixLegendCard() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Графическая таблица: Вал → Серии подшипников → Сальник",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
                    Text("d (вал, мм)", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    Text("D (корпус, мм)", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(
                text = "Полоса показывает реальный масштаб диаметра корпуса D по сериям 100 / 200 / 300 / 400 / 7200. Нажмите на карточку для чертежа.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ShaftMatrixGroupCard(
    row: ShaftBearingMatrixRow,
    onSelectBearing: (BearingRow) -> Unit,
    onSelectOilSeal: (OilSealRow) -> Unit,
) {
    val seriesColumns = listOf(
        "Серия 100 (60xx)" to row.series100,
        "Серия 200 (62xx)" to row.series200,
        "Серия 300 (63xx)" to row.series300,
        "Серия 400 (64xx)" to row.series400,
        "Конич. 7200" to row.series7200,
    ).filter { it.second != null }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shaft_matrix_${formatDim(row.shaftMm)}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonoBadge(
                    text = "Вал Ø ${formatDim(row.shaftMm)} мм",
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                )
                Text(
                    text = "Подшипников: ${seriesColumns.size + row.otherBearings.size} • Сальников: ${row.oilSeals.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Series matrix cards horizontally aligned
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                seriesColumns.forEach { (seriesLabel, brg) ->
                    brg?.let { bearing ->
                        SeriesMatrixCell(
                            seriesTitle = seriesLabel,
                            bearing = bearing,
                            onClick = { onSelectBearing(bearing) },
                        )
                    }
                }
            }

            if (row.otherBearings.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    row.otherBearings.forEach { extra ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectBearing(extra) },
                        ) {
                            Text(
                                text = "${extra.isoCode} (${extra.type.shortTitle}) • D=${formatDim(extra.outerDiameterMm)}",
                                style = MonoDataStyle.copy(fontSize = 11.sp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            if (row.oilSeals.isNotEmpty()) {
                Text(
                    text = "Сальники (манжеты ГОСТ 8752 / DIN 3760) под вал Ø ${formatDim(row.shaftMm)}:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.oilSeals.forEach { seal ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .width(170.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectOilSeal(seal) }
                                .testTag("matrix_${seal.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "${formatDim(seal.shaftMm)}×${formatDim(seal.housingMm)}×${formatDim(seal.heightMm)}",
                                    style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = seal.dinDesignation,
                                    style = MonoDataStyle.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = seal.matchingSeriesNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesMatrixCell(
    seriesTitle: String,
    bearing: BearingRow,
    onClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("matrix_${bearing.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = seriesTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = bearing.isoCode,
                    style = MonoDataStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Г:${bearing.gostCode}",
                    style = MonoDataStyle.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProportionalRingBarCanvas(
                innerMm = bearing.innerDiameterMm,
                outerMm = bearing.outerDiameterMm,
            )
            Text(
                text = "d=${formatDim(bearing.innerDiameterMm)} • D=${formatDim(bearing.outerDiameterMm)}",
                style = MonoDataStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Ширина B=${formatDim(bearing.widthMm)} мм",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OilSealListCard(
    seal: OilSealRow,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MonoBadge(
                text = "${formatDim(seal.shaftMm)}×${formatDim(seal.housingMm)}×${formatDim(seal.heightMm)}",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Сальник ${seal.dinDesignation} • ГОСТ ${seal.gostDesignation}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = seal.matchingSeriesNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BearingDecoderHintCard() {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Шпаргалка по посадке (d = последние 2 цифры × 5)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "00 → 10 мм • 01 → 12 мм • 02 → 15 мм • 03 → 17 мм • 04+ → ×5 (напр. 04 = 20 мм). Суффиксы: 2RS (180...) — резина, ZZ (80...) — металл.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BearingRowCard(
    row: BearingRow,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("bearing_${row.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                MonoBadge(
                    text = row.isoCode,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ГОСТ ${row.gostCode}",
                    style = MonoDataStyle.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${formatDim(row.innerDiameterMm)} × ${formatDim(row.outerDiameterMm)} × ${formatDim(row.widthMm)} мм",
                    style = MonoDataStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${row.type.shortTitle} • Cr ${row.dynamicLoadKn} кН",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FavoriteToggleButton(
                isFavorite = isFavorite,
                onToggle = onToggleFavorite,
                testTag = "fav_${row.id}",
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BearingDetailSheet(
    bearing: BearingRow,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onSelectOilSeal: (OilSealRow) -> Unit,
    onDismiss: () -> Unit,
) {
    val matchingSeals = remember(bearing.id) {
        BearingsCatalog.matchingSealsForBearing(bearing)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                        text = "Подшипник ${bearing.isoCode} (ГОСТ ${bearing.gostCode})",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "${bearing.series.title} • ${bearing.type.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FavoriteToggleButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    testTag = "sheet_fav_${bearing.id}",
                )
            }

            BearingSchematicCanvas(
                innerMm = bearing.innerDiameterMm,
                outerMm = bearing.outerDiameterMm,
                widthMm = bearing.widthMm,
                isRoller = bearing.type == BearingType.ROLLER_CYLINDRICAL || bearing.type == BearingType.TAPERED_ROLLER,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Динам. нагрузка Cr", "${bearing.dynamicLoadKn} кН", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                SpecMetricTile("Статич. нагрузка C0r", "${bearing.staticLoadKn} кН", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Макс. обороты (смазка)", "${bearing.maxRpmGrease} об/мин", modifier = Modifier.weight(1f))
                SpecMetricTile("Масса", "${bearing.weightKg} кг", modifier = Modifier.weight(1f))
            }

            if (matchingSeals.isNotEmpty()) {
                Text(
                    text = "Подходящие сальники для вала Ø ${formatDim(bearing.innerDiameterMm)}:",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    matchingSeals.forEach { seal ->
                        val sameOuter = seal.housingMm == bearing.outerDiameterMm
                        Surface(
                            color = if (sameOuter) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (sameOuter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectOilSeal(seal) },
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = "${formatDim(seal.shaftMm)}×${formatDim(seal.housingMm)}×${formatDim(seal.heightMm)}",
                                    style = MonoDataStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = if (sameOuter) "В ту же расточку Ø ${formatDim(seal.housingMm)}" else seal.dinDesignation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Исполнения / примечания:", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(bearing.variantsNote, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OilSealDetailSheet(
    seal: OilSealRow,
    onSelectBearing: (BearingRow) -> Unit,
    onDismiss: () -> Unit,
) {
    val matchingBearings = remember(seal.id) {
        BearingsCatalog.bearings
            .filter { it.innerDiameterMm == seal.shaftMm }
            .sortedByDescending { it.outerDiameterMm == seal.housingMm }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Сальник ${formatDim(seal.shaftMm)}×${formatDim(seal.housingMm)}×${formatDim(seal.heightMm)}",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "${seal.dinDesignation} • ГОСТ 8752-79 (${seal.gostDesignation})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OilSealSchematicCanvas(
                shaftMm = seal.shaftMm,
                housingMm = seal.housingMm,
                heightMm = seal.heightMm,
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Назначение и посадка:", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(seal.matchingSeriesNote, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (matchingBearings.isNotEmpty()) {
                Text(
                    text = "Подшипники на вал Ø ${formatDim(seal.shaftMm)} мм:",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    matchingBearings.forEach { brg ->
                        val sameOuter = brg.outerDiameterMm == seal.housingMm
                        Surface(
                            color = if (sameOuter) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (sameOuter) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectBearing(brg) },
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = brg.isoCode,
                                    style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = "D=${formatDim(brg.outerDiameterMm)} • B=${formatDim(brg.widthMm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
