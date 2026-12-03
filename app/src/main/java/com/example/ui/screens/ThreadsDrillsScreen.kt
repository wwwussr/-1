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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import com.example.data.catalog.ThreadsAndDrillsCatalog
import com.example.data.model.InchPipeThreadRow
import com.example.data.model.MetricThreadRow
import com.example.data.model.PipeLineSystem
import com.example.ui.components.FavoriteToggleButton
import com.example.ui.components.MetalDrillingTableContent
import com.example.ui.components.MonoBadge
import com.example.ui.components.SpecMetricTile
import com.example.ui.components.SubTabChipsRow
import com.example.ui.components.TechSearchField
import com.example.ui.components.ThreadProfileCanvas
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.WorkshopUiState
import com.example.ui.viewmodel.formatDim

@Composable
fun ThreadsDrillsScreen(
    uiState: WorkshopUiState,
    favoriteIds: Set<String>,
    onSubTabSelect: (Int) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFinePitches: () -> Unit,
    onInchLineFilterChange: (PipeLineSystem?) -> Unit,
    onSelectThread: (MetricThreadRow?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCalculateDrillRpm: (Double) -> Unit,
    onOpenTapDrillCalculator: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val subTabs = listOf("Метрическая (ГОСТ)", "Трубная G / Дюйм.", "Свёрла и КМ", "Дрель: металл / об")
    val q = uiState.threadQuery.trim().lowercase()

    val filteredMetric = remember(q) {
        if (q.isBlank()) ThreadsAndDrillsCatalog.metricThreads
        else ThreadsAndDrillsCatalog.metricThreads.filter { t ->
            t.designation.lowercase().contains(q) ||
                t.coarsePitchMm.toString().contains(q) ||
                t.coarseTapDrillMm.toString().contains(q) ||
                t.finePitches.any { it.pitchMm.toString().contains(q) || it.tapDrillMm.toString().contains(q) }
        }
    }

    val filteredInch = remember(q, uiState.inchLineFilter) {
        ThreadsAndDrillsCatalog.inchPipeThreads.filter { row ->
            val systemMatch = when (uiState.inchLineFilter) {
                null -> true
                PipeLineSystem.AIR -> row.lineSystem == PipeLineSystem.AIR || row.lineSystem == PipeLineSystem.BOTH
                PipeLineSystem.WATER -> row.lineSystem == PipeLineSystem.WATER || row.lineSystem == PipeLineSystem.BOTH
                PipeLineSystem.BOTH -> row.lineSystem == PipeLineSystem.BOTH
                PipeLineSystem.FASTENER -> row.lineSystem == PipeLineSystem.FASTENER
            }
            val queryMatch = q.isBlank() ||
                row.designation.lowercase().contains(q) ||
                row.standard.title.lowercase().contains(q) ||
                row.outerDiameterMm.toString().contains(q) ||
                row.innerDiameterMm.toString().contains(q) ||
                row.tapDrillMm.toString().contains(q) ||
                row.notes.lowercase().contains(q)
            systemMatch && queryMatch
        }
    }

    val filteredDrills = remember(q) {
        if (q.isBlank()) ThreadsAndDrillsCatalog.standardDrills
        else ThreadsAndDrillsCatalog.standardDrills.filter {
            it.diameterMm.toString().contains(q) ||
                it.commonUse.lowercase().contains(q) ||
                it.shankType.lowercase().contains(q)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SubTabChipsRow(
                titles = subTabs,
                selectedIndex = uiState.threadSubTab,
                onSelect = onSubTabSelect,
                tagPrefix = "thread_subtab",
            )
            if (uiState.threadSubTab != 3) {
                TechSearchField(
                    query = uiState.threadQuery,
                    onQueryChange = onQueryChange,
                    placeholder = when (uiState.threadSubTab) {
                        0 -> "Поиск: M10, 1.25, 8.5…"
                        1 -> "Поиск: G 1/2, 20.95, воздух, Ду 15…"
                        else -> "Диаметр сверла или назначение…"
                    },
                    testTag = "threads_search_input",
                )
            }
            if (uiState.threadSubTab == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ГОСТ 24705 • Сверло ГОСТ 19257",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilterChip(
                        selected = uiState.showFinePitches,
                        onClick = onToggleFinePitches,
                        label = { Text("Мелкий шаг") },
                        modifier = Modifier.testTag("toggle_fine_pitch_chip"),
                    )
                }
                OutlinedButton(
                    onClick = { onOpenTapDrillCalculator(null) },
                    modifier = Modifier.fillMaxWidth().testTag("threads_open_tap_calc_btn"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Калькулятор сверла по шагу резьбы")
                }
            } else if (uiState.threadSubTab == 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = uiState.inchLineFilter == null,
                        onClick = { onInchLineFilterChange(null) },
                        label = { Text("Все (${ThreadsAndDrillsCatalog.inchPipeThreads.size})") },
                        modifier = Modifier.testTag("inch_filter_all"),
                    )
                    FilterChip(
                        selected = uiState.inchLineFilter == PipeLineSystem.AIR,
                        onClick = {
                            onInchLineFilterChange(if (uiState.inchLineFilter == PipeLineSystem.AIR) null else PipeLineSystem.AIR)
                        },
                        leadingIcon = { Icon(Icons.Filled.Air, contentDescription = null) },
                        label = { Text("Воздух (пневмо)") },
                        modifier = Modifier.testTag("inch_filter_air"),
                    )
                    FilterChip(
                        selected = uiState.inchLineFilter == PipeLineSystem.WATER,
                        onClick = {
                            onInchLineFilterChange(if (uiState.inchLineFilter == PipeLineSystem.WATER) null else PipeLineSystem.WATER)
                        },
                        leadingIcon = { Icon(Icons.Filled.WaterDrop, contentDescription = null) },
                        label = { Text("Водопровод") },
                        modifier = Modifier.testTag("inch_filter_water"),
                    )
                    FilterChip(
                        selected = uiState.inchLineFilter == PipeLineSystem.FASTENER,
                        onClick = {
                            onInchLineFilterChange(if (uiState.inchLineFilter == PipeLineSystem.FASTENER) null else PipeLineSystem.FASTENER)
                        },
                        label = { Text("Крепёж UNC/UNF") },
                        modifier = Modifier.testTag("inch_filter_fastener"),
                    )
                }
            }
        }

        when (uiState.threadSubTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredMetric, key = { it.id }) { row ->
                        MetricThreadCard(
                            row = row,
                            showFinePitches = uiState.showFinePitches,
                            isFavorite = row.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(row.id) },
                            onClick = { onSelectThread(row) },
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        PipeLineSummaryCard()
                    }
                    items(filteredInch, key = { it.id }) { row ->
                        InchThreadCard(row = row, onCalculateDrillRpm = onCalculateDrillRpm)
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        OutlinedButton(
                            onClick = { onSubTabSelect(3) },
                            modifier = Modifier.fillMaxWidth().testTag("open_metal_drill_rpm_btn"),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.Speed, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Таблица: какое сверло и об/мин по металлам")
                        }
                    }
                    item {
                        Text(
                            text = "Конусы Морзе (ГОСТ 25557 / ISO 296)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(ThreadsAndDrillsCatalog.morseTapers, key = { it.id }) { km ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(km.code, style = MonoDataStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                    Text("Свёрла: ${km.drillDiameterRange}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("D=${km.bigEndMm} • d=${km.smallEndMm} мм", style = MonoDataStyle.copy(fontSize = 12.sp))
                                    Text("L=${km.coneLengthMm} мм (${km.taperRatio})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Свёрла спиральные (ГОСТ 10902 / 10903)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(filteredDrills, key = { it.diameterMm }) { drill ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCalculateDrillRpm(drill.diameterMm) },
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MonoBadge(
                                    text = "Ø ${formatDim(drill.diameterMm)}",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(drill.commonUse, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        "L=${drill.standardLengthMm} / l=${drill.fluteLengthMm} мм • ${drill.shankType}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.Speed,
                                    contentDescription = "Рассчитать обороты",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                MetalDrillingTableContent(
                    onCalculateDrillRpm = onCalculateDrillRpm,
                )
            }
        }
    }

    uiState.selectedThread?.let { thread ->
        MetricThreadDetailSheet(
            thread = thread,
            isFavorite = thread.id in favoriteIds,
            onToggleFavorite = { onToggleFavorite(thread.id) },
            onCalculateRpm = { drillMm ->
                onSelectThread(null)
                onCalculateDrillRpm(drillMm)
            },
            onOpenTapDrillCalc = { threadId ->
                onSelectThread(null)
                onOpenTapDrillCalculator(threadId)
            },
            onDismiss = { onSelectThread(null) },
        )
    }
}

@Composable
private fun PipeLineSummaryCard() {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.30f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Дюймы трубной резьбы (ГОСТ 6357-81 / ISO 228)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = "1/2\" — это условный проход трубы (Ду 15 мм), а наружный диаметр резьбы — 20.955 мм, внутренний d1 — 18.631 мм.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "• Воздух (пневматика): обычно G 1/8\" (инструмент), G 1/4\" (БРС/пистолеты), G 3/8\", магистраль G 1/2\" – G 1\".\n• Водопровод и отопление: подводки G 1/2\" – G 3/4\", стояки и коллекторы G 1\" – G 2\".",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetricThreadCard(
    row: MetricThreadRow,
    showFinePitches: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("metric_${row.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonoBadge(
                    text = row.designation,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Шаг ${formatDim(row.coarsePitchMm)} мм • ~${formatDim(row.torqueClass88Nm)} Н·м (8.8)",
                        style = MonoDataStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Проход Ø ${formatDim(row.clearanceHoleNormalMm)} • Ключ S${formatDim(row.wrenchSizeGostMm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MonoBadge(
                    text = "Ø ${formatDim(row.coarseTapDrillMm)}",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                FavoriteToggleButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    testTag = "fav_${row.id}",
                )
            }

            if (showFinePitches && row.finePitches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.finePitches.take(3).forEach { fine ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Text(
                                    text = "×${formatDim(fine.pitchMm)}",
                                    style = MonoDataStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Сверло ${formatDim(fine.tapDrillMm)}",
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

@Composable
private fun InchThreadCard(
    row: InchPipeThreadRow,
    onCalculateDrillRpm: (Double) -> Unit,
) {
    val lineBadgeColors = when (row.lineSystem) {
        PipeLineSystem.AIR -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        PipeLineSystem.WATER -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        PipeLineSystem.BOTH -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        PipeLineSystem.FASTENER -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val lineBadgeText = when (row.lineSystem) {
        PipeLineSystem.AIR -> "Воздух"
        PipeLineSystem.WATER -> "Водопровод"
        PipeLineSystem.BOTH -> "Воздух + вода"
        PipeLineSystem.FASTENER -> "Крепёж"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCalculateDrillRpm(row.tapDrillMm) }
            .testTag("inch_${row.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MonoBadge(
                        text = row.designation,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = "${row.threadsPerInch} TPI (${row.pitchMm} мм)",
                        style = MonoDataStyle.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MonoBadge(
                    text = lineBadgeText,
                    containerColor = lineBadgeColors.first,
                    contentColor = lineBadgeColors.second,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text("Снаружи d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${row.outerDiameterMm} мм",
                            style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text("Внутри d1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${row.innerDiameterMm} мм",
                            style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(0.95f),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text("Сверло", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "Ø ${formatDim(row.tapDrillMm)} мм",
                            style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Text(
                text = row.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetricThreadDetailSheet(
    thread: MetricThreadRow,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCalculateRpm: (Double) -> Unit,
    onOpenTapDrillCalc: (String) -> Unit,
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Резьба ${thread.designation} (ГОСТ 24705)",
                    style = MaterialTheme.typography.headlineSmall,
                )
                FavoriteToggleButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    testTag = "sheet_fav_${thread.id}",
                )
            }

            ThreadProfileCanvas(
                designation = thread.designation,
                pitchMm = thread.coarsePitchMm,
                tapDrillMm = thread.coarseTapDrillMm,
                nominalMm = thread.nominalDiameterMm,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Крупный шаг P", "${formatDim(thread.coarsePitchMm)} мм", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                SpecMetricTile("Сверло под резьбу", "Ø ${formatDim(thread.coarseTapDrillMm)} мм", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Внутр. диаметр d1", "${thread.coarseCoreDiameterMm} мм", modifier = Modifier.weight(1f))
                SpecMetricTile("Проход (норм./чист.)", "${formatDim(thread.clearanceHoleNormalMm)} / ${formatDim(thread.clearanceHoleCloseMm)} мм", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Ключ шестигр. S", "${formatDim(thread.wrenchSizeGostMm)} мм", modifier = Modifier.weight(1f))
                SpecMetricTile("Внутр. шестигр. (DIN 912)", thread.hexSocketMm?.let { "${formatDim(it)} мм" } ?: "—", modifier = Modifier.weight(1f))
            }

            Text("Момент затяжки болта (Н·м):", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile("Кл. 5.8", "${formatDim(thread.torqueClass58Nm)}", modifier = Modifier.weight(1f))
                SpecMetricTile("Кл. 8.8", "${formatDim(thread.torqueClass88Nm)}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                SpecMetricTile("Кл. 10.9", "${formatDim(thread.torqueClass109Nm)}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                SpecMetricTile("Кл. 12.9", "${formatDim(thread.torqueClass129Nm)}", modifier = Modifier.weight(1f))
            }

            if (thread.finePitches.isNotEmpty()) {
                Text("Варианты с мелким шагом:", style = MaterialTheme.typography.titleSmall)
                thread.finePitches.forEach { fine ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${thread.designation} × ${formatDim(fine.pitchMm)}", style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
                            Text("Сверло Ø ${formatDim(fine.tapDrillMm)} мм (d1=${fine.coreDiameterMm})", style = MonoDataStyle.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { onOpenTapDrillCalc(thread.id) },
                modifier = Modifier.fillMaxWidth().testTag("thread_open_tap_calc_btn"),
            ) {
                Icon(Icons.Filled.Calculate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Подобрать сверло в калькуляторе")
            }

            Button(
                onClick = { onCalculateRpm(thread.coarseTapDrillMm) },
                modifier = Modifier.fillMaxWidth().testTag("thread_calc_rpm_btn"),
            ) {
                Icon(Icons.Filled.Speed, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Обороты для сверла Ø ${formatDim(thread.coarseTapDrillMm)} мм")
            }
        }
    }
}
