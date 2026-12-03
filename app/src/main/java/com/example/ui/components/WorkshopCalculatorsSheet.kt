package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.foundation.layout.width
import com.example.data.catalog.ThreadsAndDrillsCatalog
import com.example.data.model.RolledProfileType
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.WorkshopCalculatorType
import com.example.ui.viewmodel.formatDim
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopCalculatorsSheet(
    calculatorType: WorkshopCalculatorType,
    prefilledMetalDensity: Double?,
    prefilledMetalName: String?,
    prefilledDrillDiameterMm: Double?,
    prefilledThreadId: String?,
    onOpenRpmForDrill: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = calculatorType.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_calculator_btn")) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть калькулятор")
                }
            }

            when (calculatorType) {
                WorkshopCalculatorType.TAP_DRILL -> TapDrillCalculatorContent(
                    prefilledThreadId = prefilledThreadId,
                    onOpenRpmForDrill = onOpenRpmForDrill,
                )
                WorkshopCalculatorType.RPM_CUTTING -> RpmCuttingCalculatorContent(prefilledDrillDiameterMm)
                WorkshopCalculatorType.METAL_WEIGHT -> MetalWeightCalculatorContent(prefilledMetalDensity, prefilledMetalName)
                WorkshopCalculatorType.UNIT_CONVERTER -> UnitConverterContent()
            }
        }
    }
}

@Composable
private fun TapDrillCalculatorContent(
    prefilledThreadId: String?,
    onOpenRpmForDrill: (Double) -> Unit,
) {
    val threads = ThreadsAndDrillsCatalog.metricThreads
    val initialThread = remember(prefilledThreadId) {
        threads.find { it.id == prefilledThreadId }
            ?: threads.find { it.designation == "M8" }
            ?: threads.first()
    }

    var isCustomMode by remember { mutableStateOf(false) }
    var isRollFormTap by remember { mutableStateOf(false) }
    var selectedThread by remember(initialThread) { mutableStateOf(initialThread) }
    var selectedPitchMm by remember(selectedThread) { mutableStateOf(selectedThread.coarsePitchMm) }

    var customDiameterStr by remember { mutableStateOf("10") }
    var customPitchStr by remember { mutableStateOf("1.25") }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !isCustomMode,
            onClick = { isCustomMode = false },
            label = { Text("Стандарт М (ГОСТ)") },
            modifier = Modifier.testTag("tap_mode_standard"),
        )
        FilterChip(
            selected = isCustomMode,
            onClick = { isCustomMode = true },
            label = { Text("Свой шаг D × P") },
            modifier = Modifier.testTag("tap_mode_custom"),
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !isRollFormTap,
            onClick = { isRollFormTap = false },
            label = { Text("Метчик (резание)") },
            modifier = Modifier.testTag("tap_type_cut"),
        )
        FilterChip(
            selected = isRollFormTap,
            onClick = { isRollFormTap = true },
            label = { Text("Раскатник (без стружки)") },
            modifier = Modifier.testTag("tap_type_roll"),
        )
    }

    val recommendedDrillMm: Double
    val nominalMm: Double
    val pitchMm: Double
    val coreDiameterMm: Double
    val clearanceNormalMm: Double?
    val wrenchMm: Double?
    val labelDesignation: String

    if (!isCustomMode) {
        Text(
            text = "Выберите размер резьбы",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            threads.forEach { t ->
                FilterChip(
                    selected = t.id == selectedThread.id,
                    onClick = {
                        selectedThread = t
                        selectedPitchMm = t.coarsePitchMm
                    },
                    label = {
                        Text(
                            text = t.designation,
                            style = MonoDataStyle.copy(fontSize = 13.sp),
                        )
                    },
                    modifier = Modifier.testTag("tap_size_${t.designation}"),
                )
            }
        }

        val pitchOptions = remember(selectedThread) {
            buildList {
                add(selectedThread.coarsePitchMm to true)
                selectedThread.finePitches.forEach { add(it.pitchMm to false) }
            }
        }

        Text(
            text = "Шаг резьбы P (мм)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pitchOptions.forEach { (pitch, isCoarse) ->
                val tag = if (isCoarse) "осн." else "мелк."
                FilterChip(
                    selected = selectedPitchMm == pitch,
                    onClick = { selectedPitchMm = pitch },
                    label = {
                        Text(
                            text = "${formatDim(pitch)} ($tag)",
                            style = MonoDataStyle.copy(fontSize = 13.sp),
                        )
                    },
                    modifier = Modifier.testTag("tap_pitch_${formatDim(pitch)}"),
                )
            }
        }

        nominalMm = selectedThread.nominalDiameterMm
        pitchMm = selectedPitchMm
        val fineOption = selectedThread.finePitches.find { it.pitchMm == pitchMm }
        val standardCutDrill = fineOption?.tapDrillMm ?: selectedThread.coarseTapDrillMm
        coreDiameterMm = fineOption?.coreDiameterMm ?: selectedThread.coarseCoreDiameterMm
        clearanceNormalMm = selectedThread.clearanceHoleNormalMm
        wrenchMm = selectedThread.wrenchSizeGostMm
        labelDesignation = if (pitchMm == selectedThread.coarsePitchMm) {
            "${selectedThread.designation} (шаг ${formatDim(pitchMm)})"
        } else {
            "${selectedThread.designation} × ${formatDim(pitchMm)}"
        }

        recommendedDrillMm = if (isRollFormTap) {
            roundToWorkshopDrill(nominalMm - 0.45 * pitchMm)
        } else {
            standardCutDrill
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = customDiameterStr,
                onValueChange = { customDiameterStr = it.replace(',', '.') },
                label = { Text("Диаметр резьбы D (мм)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("tap_custom_d_input"),
            )
            OutlinedTextField(
                value = customPitchStr,
                onValueChange = { customPitchStr = it.replace(',', '.') },
                label = { Text("Шаг P (мм)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("tap_custom_p_input"),
            )
        }

        nominalMm = customDiameterStr.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 0.0
        pitchMm = customPitchStr.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 0.0
        coreDiameterMm = (nominalMm - 1.0825 * pitchMm).coerceAtLeast(0.0)
        clearanceNormalMm = null
        wrenchMm = null
        labelDesignation = if (nominalMm > 0 && pitchMm > 0) "M${formatDim(nominalMm)} × ${formatDim(pitchMm)}" else "—"

        recommendedDrillMm = if (nominalMm > pitchMm) {
            val raw = if (isRollFormTap) nominalMm - 0.45 * pitchMm else nominalMm - pitchMm
            roundToWorkshopDrill(raw)
        } else {
            0.0
        }
    }

    val formulaApproxMm = (nominalMm - if (isRollFormTap) 0.45 * pitchMm else pitchMm).coerceAtLeast(0.0)

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Резьба $labelDesignation",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = if (isRollFormTap) "Сверло под раскатник" else "Рекомендуемое сверло",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (recommendedDrillMm > 0.0) "Ø ${formatDim(recommendedDrillMm)} мм" else "—",
                        style = MonoDataStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("tap_drill_result_text"),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isRollFormTap) "Расчёт (D − 0.45P)" else "Формула (D − P)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = String.format("Ø %.2f мм", formulaApproxMm),
                        style = MonoDataStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SpecMetricTile(
            label = "Внутр. диаметр d1",
            value = String.format("%.2f мм", coreDiameterMm),
            modifier = Modifier.weight(1f),
        )
        if (clearanceNormalMm != null && wrenchMm != null) {
            SpecMetricTile(
                label = "Проход / Ключ",
                value = "Ø ${formatDim(clearanceNormalMm)} / S${formatDim(wrenchMm)}",
                modifier = Modifier.weight(1f),
            )
            SpecMetricTile(
                label = "Момент (8.8)",
                value = "${formatDim(selectedThread.torqueClass88Nm)} Н·м",
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
        } else {
            SpecMetricTile(
                label = "Способ",
                value = if (isRollFormTap) "Накатка" else "Резание (~75%)",
                modifier = Modifier.weight(1f),
            )
        }
    }

    Text(
        text = if (isRollFormTap) {
            "Совет: при накатывании резьбы бесстружечным метчиком диаметр отверстия близок к среднему диаметру резьбы и требует обильной смазки."
        } else {
            "Совет: для вязких материалов (нержавейка, титан, алюминий) допустимо увеличить сверло на +0.05..0.1 мм во избежание заклинивания метчика."
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (recommendedDrillMm > 0.0) {
        Button(
            onClick = { onOpenRpmForDrill(recommendedDrillMm) },
            modifier = Modifier.fillMaxWidth().testTag("tap_calc_open_rpm_btn"),
        ) {
            Icon(Icons.Filled.Speed, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Обороты для сверла Ø ${formatDim(recommendedDrillMm)} мм")
        }
    }
}

private fun roundToWorkshopDrill(valueMm: Double): Double {
    val step = if (valueMm <= 12.0) 0.05 else 0.1
    val rounded = (valueMm / step).roundToInt() * step
    return (rounded * 100.0).roundToInt() / 100.0
}

private data class MaterialCuttingPreset(
    val name: String,
    val hssVc: Double,
    val carbideVc: Double,
    val recFeed: Double,
)

@Composable
private fun RpmCuttingCalculatorContent(prefilledDiameterMm: Double?) {
    val presets = remember {
        listOf(
            MaterialCuttingPreset("Сталь 45", 28.0, 115.0, 0.14),
            MaterialCuttingPreset("Ст3 / Ст20", 34.0, 130.0, 0.16),
            MaterialCuttingPreset("Нержавейка", 14.0, 70.0, 0.10),
            MaterialCuttingPreset("Чугун СЧ20", 22.0, 95.0, 0.18),
            MaterialCuttingPreset("Алюминий / Д16Т", 75.0, 320.0, 0.20),
            MaterialCuttingPreset("Латунь ЛС59", 55.0, 220.0, 0.18),
        )
    }
    var selectedPreset by remember { mutableStateOf(presets.first()) }
    var useCarbide by remember { mutableStateOf(false) }
    var diameterStr by remember(prefilledDiameterMm) {
        mutableStateOf(prefilledDiameterMm?.toString() ?: "10")
    }
    var speedVcStr by remember(selectedPreset, useCarbide) {
        mutableStateOf((if (useCarbide) selectedPreset.carbideVc else selectedPreset.hssVc).toInt().toString())
    }
    var teethStr by remember { mutableStateOf("2") }
    var feedPerToothStr by remember(selectedPreset) { mutableStateOf(selectedPreset.recFeed.toString()) }

    Text(
        text = "Инструмент и обрабатываемый материал",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !useCarbide,
            onClick = { useCarbide = false },
            label = { Text("Быстрорез (Р6М5)") },
            modifier = Modifier.testTag("tool_hss_chip"),
        )
        FilterChip(
            selected = useCarbide,
            onClick = { useCarbide = true },
            label = { Text("Твёрдый сплав (ТС)") },
            modifier = Modifier.testTag("tool_carbide_chip"),
        )
    }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.forEach { preset ->
            FilterChip(
                selected = preset == selectedPreset,
                onClick = { selectedPreset = preset },
                label = { Text(preset.name) },
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = diameterStr,
            onValueChange = { diameterStr = it.replace(',', '.') },
            label = { Text("Диаметр D (мм)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("rpm_diameter_input"),
        )
        OutlinedTextField(
            value = speedVcStr,
            onValueChange = { speedVcStr = it.replace(',', '.') },
            label = { Text("Скорость Vc (м/мин)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("rpm_vc_input"),
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = teethStr,
            onValueChange = { teethStr = it },
            label = { Text("Число зубьев Z") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = feedPerToothStr,
            onValueChange = { feedPerToothStr = it.replace(',', '.') },
            label = { Text("Подача fz (мм/зуб)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }

    val d = diameterStr.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
    val vc = speedVcStr.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
    val z = teethStr.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val fz = feedPerToothStr.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val rpm = if (d > 0.0) ((1000.0 * vc) / (PI * d)).roundToInt() else 0
    val tableFeed = (rpm * z * fz).roundToInt()

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Обороты шпинделя (n)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "$rpm об/мин",
                        style = MonoDataStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Минутная подача (Vf)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "$tableFeed мм/мин",
                        style = MonoDataStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Text(
                text = "Формула: n = (1000 × Vc) / (π × D) • Vf = n × Z × fz",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class DensityPreset(val label: String, val density: Double)

@Composable
private fun MetalWeightCalculatorContent(prefilledDensity: Double?, prefilledName: String?) {
    val densityPresets = remember {
        listOf(
            DensityPreset("Сталь 7.85", 7.85),
            DensityPreset("Нерж 7.92", 7.92),
            DensityPreset("Чугун 7.20", 7.20),
            DensityPreset("Д16Т 2.78", 2.78),
            DensityPreset("Алюм 2.70", 2.70),
            DensityPreset("Латунь 8.50", 8.50),
            DensityPreset("Бронза 7.50", 7.50),
            DensityPreset("Медь 8.93", 8.93),
            DensityPreset("Титан 4.51", 4.51),
        )
    }
    var selectedProfile by remember { mutableStateOf(RolledProfileType.ROUND_BAR) }
    var densityStr by remember(prefilledDensity) { mutableStateOf((prefilledDensity ?: 7.85).toString()) }
    var dimAStr by remember { mutableStateOf("40") } // диаметр / толщина / сторона
    var dimBStr by remember { mutableStateOf("100") } // ширина / стенка
    var dimCStr by remember { mutableStateOf("1000") } // длина в мм

    if (!prefilledName.isNullOrBlank()) {
        MonoBadge(
            text = "Материал: $prefilledName (ρ = ${prefilledDensity ?: 7.85} г/см³)",
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    Text("Вид проката", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RolledProfileType.entries.forEach { profile ->
            FilterChip(
                selected = profile == selectedProfile,
                onClick = { selectedProfile = profile },
                label = { Text(profile.title) },
                modifier = Modifier.testTag("profile_${profile.name}"),
            )
        }
    }

    Text("Плотность (г/см³)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        densityPresets.forEach { preset ->
            FilterChip(
                selected = densityStr.toDoubleOrNull() == preset.density,
                onClick = { densityStr = preset.density.toString() },
                label = { Text(preset.label) },
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        val dimALabel = when (selectedProfile) {
            RolledProfileType.ROUND_BAR -> "Диаметр D (мм)"
            RolledProfileType.SHEET -> "Толщина t (мм)"
            RolledProfileType.ROUND_PIPE -> "Нар. Ø D (мм)"
            RolledProfileType.HEX_BAR -> "Под ключ S (мм)"
            RolledProfileType.SQUARE_BAR -> "Сторона a (мм)"
            RolledProfileType.SQUARE_TUBE -> "Сторона A (мм)"
        }
        OutlinedTextField(
            value = dimAStr,
            onValueChange = { dimAStr = it.replace(',', '.') },
            label = { Text(dimALabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("weight_dim_a"),
        )
        if (selectedProfile == RolledProfileType.SHEET ||
            selectedProfile == RolledProfileType.ROUND_PIPE ||
            selectedProfile == RolledProfileType.SQUARE_TUBE
        ) {
            val dimBLabel = when (selectedProfile) {
                RolledProfileType.SHEET -> "Ширина B (мм)"
                RolledProfileType.ROUND_PIPE -> "Стенка s (мм)"
                else -> "Стенка s (мм)"
            }
            OutlinedTextField(
                value = dimBStr,
                onValueChange = { dimBStr = it.replace(',', '.') },
                label = { Text(dimBLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("weight_dim_b"),
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = dimCStr,
            onValueChange = { dimCStr = it.replace(',', '.') },
            label = { Text("Длина L (мм)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("weight_length_input"),
        )
        OutlinedTextField(
            value = densityStr,
            onValueChange = { densityStr = it.replace(',', '.') },
            label = { Text("Плотность ρ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }

    val a = dimAStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val b = dimBStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val lenMm = dimCStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val rho = densityStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val areaMm2: Double = when (selectedProfile) {
        RolledProfileType.ROUND_BAR -> PI * (a / 2.0) * (a / 2.0)
        RolledProfileType.SHEET -> a * b
        RolledProfileType.ROUND_PIPE -> {
            val innerD = (a - 2.0 * b).coerceAtLeast(0.0)
            PI * ((a / 2.0) * (a / 2.0) - (innerD / 2.0) * (innerD / 2.0))
        }
        RolledProfileType.HEX_BAR -> (sqrt(3.0) / 2.0) * a * a
        RolledProfileType.SQUARE_BAR -> a * a
        RolledProfileType.SQUARE_TUBE -> {
            val inner = (a - 2.0 * b).coerceAtLeast(0.0)
            a * a - inner * inner
        }
    }
    // Volume in cm3 = areaMm2 * lenMm / 1000.0; mass in kg = cm3 * rho / 1000.0
    val totalKg = (areaMm2 * lenMm * rho) / 1_000_000.0
    val perMeterKg = (areaMm2 * 1000.0 * rho) / 1_000_000.0

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Расчётная масса", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = String.format("%.3f кг", totalKg),
                    style = MonoDataStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("1 погонный метр", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = String.format("%.3f кг/м", perMeterKg),
                    style = MonoDataStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun UnitConverterContent() {
    var mmInput by remember { mutableStateOf("25.4") }
    var inchInput by remember { mutableStateOf("1.0") }
    var mpaInput by remember { mutableStateOf("10.0") }
    var nmInput by remember { mutableStateOf("100.0") }

    Text("Длина: Миллиметры ↔ Дюймы", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = mmInput,
            onValueChange = { raw ->
                val clean = raw.replace(',', '.')
                mmInput = clean
                clean.toDoubleOrNull()?.let { inchInput = String.format("%.4f", it / 25.4) }
            },
            label = { Text("Миллиметры (мм)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("conv_mm_input"),
        )
        OutlinedTextField(
            value = inchInput,
            onValueChange = { raw ->
                val clean = raw.replace(',', '.')
                inchInput = clean
                clean.toDoubleOrNull()?.let { mmInput = String.format("%.3f", it * 25.4) }
            },
            label = { Text("Дюймы (in)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("conv_inch_input"),
        )
    }

    val inchesVal = inchInput.toDoubleOrNull() ?: 0.0
    val sixtyFourths = (inchesVal * 64.0).roundToInt()
    MonoBadge(text = "Ближайшая дробь: $sixtyFourths/64\" ≈ ${String.format("%.3f", sixtyFourths / 64.0 * 25.4)} мм")

    Spacer(modifier = Modifier.height(4.dp))
    Text("Давление: МПа ↔ Бар ↔ PSI ↔ кгс/см²", style = MaterialTheme.typography.titleSmall)
    OutlinedTextField(
        value = mpaInput,
        onValueChange = { mpaInput = it.replace(',', '.') },
        label = { Text("Давление (МПа)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    val mpa = mpaInput.toDoubleOrNull() ?: 0.0
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SpecMetricTile("Бар", String.format("%.1f", mpa * 10.0), modifier = Modifier.weight(1f))
        SpecMetricTile("кгс/см²", String.format("%.1f", mpa * 10.197), modifier = Modifier.weight(1f))
        SpecMetricTile("PSI", String.format("%.0f", mpa * 145.038), modifier = Modifier.weight(1f))
    }

    Spacer(modifier = Modifier.height(4.dp))
    Text("Момент затяжки: Н·м ↔ кгс·м", style = MaterialTheme.typography.titleSmall)
    OutlinedTextField(
        value = nmInput,
        onValueChange = { nmInput = it.replace(',', '.') },
        label = { Text("Момент (Н·м)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    val nm = nmInput.toDoubleOrNull() ?: 0.0
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SpecMetricTile("кгс·м", String.format("%.2f", nm * 0.10197), modifier = Modifier.weight(1f))
        SpecMetricTile("lbf·ft", String.format("%.1f", nm * 0.73756), modifier = Modifier.weight(1f))
    }
}
