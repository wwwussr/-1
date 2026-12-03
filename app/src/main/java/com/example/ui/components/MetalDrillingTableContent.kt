package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.MetalDrillingCatalog
import com.example.data.catalog.MetalDrillingGuide
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.formatDim

@Composable
fun MetalDrillingTableContent(
    onCalculateDrillRpm: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0 = По металлам, 1 = Сводная матрица
    var selectedMetalId by remember { mutableStateOf(MetalDrillingCatalog.metalGuides.first().id) }
    var highlightedDiameterMm by remember { mutableStateOf(8.0) }

    val selectedMetal = remember(selectedMetalId) {
        MetalDrillingCatalog.metalGuides.find { it.id == selectedMetalId } ?: MetalDrillingCatalog.metalGuides.first()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = viewMode == 0,
                    onClick = { viewMode = 0 },
                    label = { Text("По металлам (подробно)") },
                    modifier = Modifier.testTag("drill_mode_by_metal"),
                )
                FilterChip(
                    selected = viewMode == 1,
                    onClick = { viewMode = 1 },
                    label = { Text("Сводная таблица (Ø × Металл)") },
                    modifier = Modifier.testTag("drill_mode_matrix"),
                )
            }
        }

        if (viewMode == 0) {
            item {
                Text(
                    text = "1. Выберите металл (какое сверло и СОЖ):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MetalDrillingCatalog.metalGuides.forEach { guide ->
                        FilterChip(
                            selected = guide.id == selectedMetal.id,
                            onClick = { selectedMetalId = guide.id },
                            label = { Text(guide.shortName) },
                            modifier = Modifier.testTag("drill_metal_${guide.id}"),
                        )
                    }
                }
            }

            item {
                MetalDrillSpecCard(guide = selectedMetal)
            }

            item {
                Text(
                    text = "2. Обороты дрели для «${selectedMetal.shortName}» по диаметру:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            items(MetalDrillingCatalog.standardDrillDiametersMm) { dMm ->
                val (minRpm, maxRpm) = selectedMetal.rpmRangeFor(dMm)
                val isHighlighted = dMm == highlightedDiameterMm
                Surface(
                    color = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            highlightedDiameterMm = dMm
                            onCalculateDrillRpm(dMm)
                        }
                        .testTag("drill_rpm_row_${formatDim(dMm)}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MonoBadge(
                                text = "Ø ${formatDim(dMm)} мм",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Column {
                                Text(
                                    text = "$minRpm – $maxRpm об/мин",
                                    style = MonoDataStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = if (maxRpm <= 600) "1-я скорость дрели (пониженная)"
                                    else if (minRpm >= 1400) "2-я скорость дрели (быстрая)"
                                    else "Средние обороты / плавный нажим",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = "Открыть точный расчёт",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "Быстрое сравнение: какие обороты (об/мин) и какое сверло для диаметра Ø ${formatDim(highlightedDiameterMm)} мм",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MetalDrillingCatalog.standardDrillDiametersMm.forEach { dMm ->
                        FilterChip(
                            selected = dMm == highlightedDiameterMm,
                            onClick = { highlightedDiameterMm = dMm },
                            label = {
                                Text(
                                    text = "Ø ${formatDim(dMm)}",
                                    style = MonoDataStyle.copy(fontSize = 13.sp),
                                )
                            },
                            modifier = Modifier.testTag("matrix_diam_${formatDim(dMm)}"),
                        )
                    }
                }
            }

            items(MetalDrillingCatalog.metalGuides, key = { "cmp_${it.id}" }) { guide ->
                val (minRpm, maxRpm) = guide.rpmRangeFor(highlightedDiameterMm)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            selectedMetalId = guide.id
                            viewMode = 0
                        },
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = guide.shortName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            MonoBadge(
                                text = "$minRpm–$maxRpm об/мин",
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Text(
                            text = "Сверло: ${guide.drillType} (${guide.pointAngle}) • ${guide.coolant}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Полная цеховая таблица (об/мин, сдвиг влево ↔)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FullRpmMatrixGrid(
                    guides = MetalDrillingCatalog.metalGuides,
                    diameters = MetalDrillingCatalog.matrixColumnsMm,
                )
            }
        }
    }
}

@Composable
private fun MetalDrillSpecCard(guide: MetalDrillingGuide) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = guide.metalName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile(
                    label = "Тип сверла",
                    value = guide.drillType,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1.35f),
                )
                SpecMetricTile(
                    label = "Угол заточки",
                    value = guide.pointAngle,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(0.65f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpecMetricTile(
                    label = "Охлаждение / СОЖ",
                    value = guide.coolant,
                    modifier = Modifier.weight(1.35f),
                )
                SpecMetricTile(
                    label = "Скорость Vc",
                    value = "${guide.vcMinMMin.toInt()}–${guide.vcMaxMMin.toInt()} м/мин",
                    modifier = Modifier.weight(0.65f),
                )
            }
            Text(
                text = guide.drillTips,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FullRpmMatrixGrid(
    guides: List<MetalDrillingGuide>,
    diameters: List<Double>,
) {
    val scrollState = rememberScrollState()
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.horizontalScroll(scrollState)) {
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Металл / Сверло", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(150.dp))
                diameters.forEach { d ->
                    Text(
                        text = "Ø${formatDim(d)}",
                        style = MonoDataStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(68.dp),
                    )
                }
            }
            guides.forEach { guide ->
                Row(
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.width(150.dp)) {
                        Text(guide.shortName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(
                            guide.drillType.substringBefore(" ("),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    diameters.forEach { d ->
                        val (minRpm, maxRpm) = guide.rpmRangeFor(d)
                        val mid = ((minRpm + maxRpm) / 2.0).toInt()
                        Text(
                            text = "$mid",
                            style = MonoDataStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(68.dp),
                        )
                    }
                }
            }
        }
    }
}
