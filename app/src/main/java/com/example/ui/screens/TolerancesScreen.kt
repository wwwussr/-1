package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ThreadsAndDrillsCatalog
import com.example.data.catalog.TolerancesAndWorkshopCatalog
import com.example.ui.components.FitClearanceBarCanvas
import com.example.ui.components.MonoBadge
import com.example.ui.components.MotorsWiringTab
import com.example.ui.components.SpecMetricTile
import com.example.ui.components.SubTabChipsRow
import com.example.ui.components.TechSearchField
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.WorkshopUiState
import com.example.ui.viewmodel.formatDim

@Composable
fun TolerancesScreen(
    uiState: WorkshopUiState,
    onSubTabSelect: (Int) -> Unit,
    onNominalDiameterChange: (String) -> Unit,
    onHoleFieldSelect: (String) -> Unit,
    onShaftFieldSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val subTabs = listOf("Посадки ISO 286", "Ключи и болты", "Шпонки ГОСТ", "Твёрдость HRC/HB", "Двигатели Y/Δ")

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            SubTabChipsRow(
                titles = subTabs,
                selectedIndex = uiState.toleranceSubTab,
                onSelect = onSubTabSelect,
                tagPrefix = "tol_subtab",
            )
        }

        when (uiState.toleranceSubTab) {
            0 -> IsoFitsTab(
                nominalInput = uiState.nominalDiameterInput,
                selectedHole = uiState.selectedHoleField,
                selectedShaft = uiState.selectedShaftField,
                onNominalChange = onNominalDiameterChange,
                onHoleSelect = onHoleFieldSelect,
                onShaftSelect = onShaftFieldSelect,
            )

            1 -> WrenchesAndBoltsTab()
            2 -> KeywaysTab()
            3 -> HardnessConversionTab()
            else -> MotorsWiringTab()
        }
    }
}

@Composable
private fun IsoFitsTab(
    nominalInput: String,
    selectedHole: String,
    selectedShaft: String,
    onNominalChange: (String) -> Unit,
    onHoleSelect: (String) -> Unit,
    onShaftSelect: (String) -> Unit,
) {
    val nominal = nominalInput.toDoubleOrNull()?.coerceIn(1.01, 180.0) ?: 25.0
    val matchedInterval = remember(nominal) {
        TolerancesAndWorkshopCatalog.toleranceIntervals.find {
            nominal > it.minMm && nominal <= it.maxMm
        } ?: TolerancesAndWorkshopCatalog.toleranceIntervals[4]
    }
    val holeDev = matchedInterval.deviationsMicrons[selectedHole] ?: (21 to 0)
    val shaftDev = matchedInterval.deviationsMicrons[selectedShaft] ?: (-7 to -20)

    val holeMaxMm = nominal + holeDev.first / 1000.0
    val holeMinMm = nominal + holeDev.second / 1000.0
    val shaftMaxMm = nominal + shaftDev.first / 1000.0
    val shaftMinMm = nominal + shaftDev.second / 1000.0

    val sMaxMicrons = holeDev.first - shaftDev.second
    val sMinMicrons = holeDev.second - shaftDev.first
    val fitKind = when {
        sMinMicrons >= 0 -> "Посадка с зазором"
        sMaxMicrons <= 0 -> "Посадка с натягом"
        else -> "Переходная посадка"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = nominalInput,
                onValueChange = { onNominalChange(it.replace(',', '.')) },
                label = { Text("Номинальный диаметр Ø (1 – 180 мм)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("tol_nominal_input"),
            )
        }

        item {
            Text("Поле отверстия (система отверстия)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TolerancesAndWorkshopCatalog.availableHoleFields.forEach { field ->
                    FilterChip(
                        selected = field == selectedHole,
                        onClick = { onHoleSelect(field) },
                        label = { Text(field, style = MonoDataStyle.copy(fontSize = 13.sp)) },
                        modifier = Modifier.testTag("hole_chip_$field"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Поле вала", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TolerancesAndWorkshopCatalog.availableShaftFields.forEach { field ->
                    FilterChip(
                        selected = field == selectedShaft,
                        onClick = { onShaftSelect(field) },
                        label = { Text(field, style = MonoDataStyle.copy(fontSize = 13.sp)) },
                        modifier = Modifier.testTag("shaft_chip_$field"),
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Ø ${formatDim(nominal)} $selectedHole/$selectedShaft",
                            style = MonoDataStyle.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        MonoBadge(text = fitKind)
                    }

                    Text(
                        text = "Интервал: ${matchedInterval.labelMm} мм",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    FitClearanceBarCanvas(
                        holeUpperMicrons = holeDev.first,
                        holeLowerMicrons = holeDev.second,
                        shaftUpperMicrons = shaftDev.first,
                        shaftLowerMicrons = shaftDev.second,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SpecMetricTile(
                            label = "Отверстие $selectedHole (${formatMicrons(holeDev.first)} / ${formatMicrons(holeDev.second)})",
                            value = "${String.format("%.3f", holeMinMm)} .. ${String.format("%.3f", holeMaxMm)}",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f),
                        )
                        SpecMetricTile(
                            label = "Вал $selectedShaft (${formatMicrons(shaftDev.first)} / ${formatMicrons(shaftDev.second)})",
                            value = "${String.format("%.3f", shaftMinMm)} .. ${String.format("%.3f", shaftMaxMm)}",
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text(
                        text = "Зазор/натяг: от ${formatMicrons(sMinMicrons)} мкм до ${formatMicrons(sMaxMicrons)} мкм",
                        style = MonoDataStyle.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Text("Типовые посадки и применение", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        items(TolerancesAndWorkshopCatalog.fitRecommendations) { (fit, desc) ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MonoBadge(text = fit)
                    Text(text = desc, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private enum class BoltStrengthClass(val label: String) {
    CLASS_5_8("5.8"),
    CLASS_8_8("8.8"),
    CLASS_10_9("10.9"),
    CLASS_12_9("12.9"),
}

@Composable
private fun WrenchesAndBoltsTab() {
    var selectedStrength by remember { mutableStateOf(BoltStrengthClass.CLASS_8_8) }
    var boltQuery by remember { mutableStateOf("") }

    val q = boltQuery.trim().lowercase()
    val filteredBolts = remember(q) {
        if (q.isBlank()) ThreadsAndDrillsCatalog.metricThreads
        else ThreadsAndDrillsCatalog.metricThreads.filter { t ->
            t.designation.lowercase().contains(q) ||
                formatDim(t.coarsePitchMm).contains(q) ||
                formatDim(t.coarseTapDrillMm).contains(q) ||
                "s${formatDim(t.wrenchSizeGostMm)}".contains(q) ||
                formatDim(t.wrenchSizeGostMm).contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            TechSearchField(
                query = boltQuery,
                onQueryChange = { boltQuery = it },
                placeholder = "Болт (M10), ключ (17), сверло (8.5)…",
                testTag = "bolts_search_input",
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Класс прочности болта (момент затяжки, Н·м)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BoltStrengthClass.entries.forEach { strength ->
                        FilterChip(
                            selected = selectedStrength == strength,
                            onClick = { selectedStrength = strength },
                            label = {
                                Text(
                                    text = "Класс ${strength.label}",
                                    style = MonoDataStyle.copy(fontSize = 13.sp),
                                )
                            },
                            modifier = Modifier.testTag("bolt_strength_${strength.label}"),
                        )
                    }
                }
            }
        }
        items(filteredBolts, key = { "wrench_${it.id}" }) { t ->
            val torqueNm = when (selectedStrength) {
                BoltStrengthClass.CLASS_5_8 -> t.torqueClass58Nm
                BoltStrengthClass.CLASS_8_8 -> t.torqueClass88Nm
                BoltStrengthClass.CLASS_10_9 -> t.torqueClass109Nm
                BoltStrengthClass.CLASS_12_9 -> t.torqueClass129Nm
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().testTag("bolt_row_${t.designation}"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                                text = t.designation,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = "Шаг ${formatDim(t.coarsePitchMm)} мм",
                                style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        MonoBadge(
                            text = "${formatTorque(torqueNm)} Н·м",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Сверло (резьба)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Ø ${formatDim(t.coarseTapDrillMm)} мм",
                                style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ключ / HEX",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "S${formatDim(t.wrenchSizeGostMm)}" + (t.hexSocketMm?.let { " / ${formatDim(it)}" } ?: ""),
                                style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Column(modifier = Modifier.weight(0.9f), horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Проход отв.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Ø ${formatDim(t.clearanceHoleNormalMm)} мм",
                                style = MonoDataStyle.copy(fontSize = 13.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTorque(value: Double): String {
    return if (value >= 100.0) value.toInt().toString()
    else if (value % 1.0 == 0.0) value.toInt().toString()
    else value.toString()
}

@Composable
private fun KeywaysTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = "Шпонки призматические по ГОСТ 23360-78",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("Вал Ø мм", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.1f))
                    Text("b × h", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Text("Вал t1", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.9f))
                    Text("Втулка t2", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.9f))
                }
            }
        }
        items(TolerancesAndWorkshopCatalog.keyways, key = { it.id }) { kw ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(kw.shaftRangeMm, style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.1f))
                    Text("${formatDim(kw.widthB)} × ${formatDim(kw.heightH)}", style = MonoDataStyle.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
                    Text("${kw.shaftDepthT1} мм", style = MonoDataStyle.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(0.9f))
                    Text("${kw.hubDepthT2} мм", style = MonoDataStyle.copy(fontSize = 13.sp), modifier = Modifier.weight(0.9f))
                }
            }
        }
    }
}

@Composable
private fun HardnessConversionTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = "Перевод шкал твёрдости сталей (ГОСТ 9012 / 9013)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("HRC", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.9f))
                    Text("Бринель HB", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Text("Виккерс HV", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Text("σв, МПа", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                }
            }
        }
        items(TolerancesAndWorkshopCatalog.hardnessConversions, key = { it.hb }) { row ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(row.hrc, style = MonoDataStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.9f))
                    Text("${row.hb}", style = MonoDataStyle.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
                    Text("${row.hv}", style = MonoDataStyle.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
                    Text("${row.tensileMpa}", style = MonoDataStyle.copy(fontSize = 13.sp), modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun formatMicrons(value: Int): String = if (value > 0) "+$value" else value.toString()
