package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.MotorsCatalog
import com.example.data.model.MotorCompatibilityStatus
import com.example.data.model.MotorConnectionCase
import com.example.data.model.MotorConnectionMethod
import com.example.ui.theme.MonoDataStyle
import kotlin.math.roundToInt

private enum class InteractiveMotorPlate(val label: String) {
    PLATE_220_380("220/380 В (Δ/Y)"),
    PLATE_380_660("380/660 В (Δ/Y)"),
    PLATE_1PH_220("1~ 220 В (однофаз.)"),
    PLATE_DAHLANDER("Δ / YY (2 скорости)"),
}

private enum class InteractiveGridOption(val label: String, val lineV: Int) {
    GRID_3_380("3~ 380 В", 380),
    GRID_1_220("1~ 220 В (конд.)", 220),
    GRID_3_220("3~ 220 В (ПЧ)", 220),
    GRID_3_660("3~ 660 В", 660),
}

private enum class InteractiveBridgeOption(val label: String) {
    STAR("Звезда (Y)"),
    DELTA("Треугольник (Δ)"),
}

private data class MotorCheckResult(
    val windingVoltageV: Int,
    val lineVoltageV: Int,
    val ratedWindingV: Int,
    val status: MotorCompatibilityStatus,
    val method: MotorConnectionMethod,
    val headline: String,
    val detail: String,
)

@Composable
fun MotorsWiringTab(
    modifier: Modifier = Modifier,
) {
    var selectedPlate by remember { mutableStateOf(InteractiveMotorPlate.PLATE_220_380) }
    var selectedGrid by remember { mutableStateOf(InteractiveGridOption.GRID_3_380) }
    var selectedBridge by remember { mutableStateOf(InteractiveBridgeOption.STAR) }
    var powerKwInput by remember { mutableStateOf("1.5") }

    val checkResult = remember(selectedPlate, selectedGrid, selectedBridge) {
        evaluateMotorSetup(selectedPlate, selectedGrid, selectedBridge)
    }

    val powerKw = powerKwInput.toDoubleOrNull()?.coerceIn(0.1, 30.0) ?: 1.5
    val workingCapUf = (powerKw * 68.0).roundToInt()
    val startCapUf = (workingCapUf * 2.2).roundToInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Подбор схемы и напряжения на обмотках",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Text("1. Шильдик двигателя:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        InteractiveMotorPlate.entries.forEach { plate ->
                            FilterChip(
                                selected = selectedPlate == plate,
                                onClick = { selectedPlate = plate },
                                label = { Text(plate.label) },
                                modifier = Modifier.testTag("motor_plate_${plate.name}"),
                            )
                        }
                    }

                    Text("2. Питающая сеть:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        InteractiveGridOption.entries.forEach { grid ->
                            FilterChip(
                                selected = selectedGrid == grid,
                                onClick = { selectedGrid = grid },
                                label = { Text(grid.label) },
                                modifier = Modifier.testTag("motor_grid_${grid.name}"),
                            )
                        }
                    }

                    if (selectedPlate == InteractiveMotorPlate.PLATE_220_380 || selectedPlate == InteractiveMotorPlate.PLATE_380_660) {
                        Text("3. Схема перемычек в клеммной коробке (БРНО):", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InteractiveBridgeOption.entries.forEach { bridge ->
                                FilterChip(
                                    selected = selectedBridge == bridge,
                                    onClick = { selectedBridge = bridge },
                                    label = { Text(bridge.label) },
                                    modifier = Modifier.testTag("motor_bridge_${bridge.name}"),
                                )
                            }
                        }
                    }

                    MotorWiringCanvas(
                        method = checkResult.method,
                        windingVoltageV = checkResult.windingVoltageV,
                        lineVoltageV = checkResult.lineVoltageV,
                        status = checkResult.status,
                    )

                    val statusColors = when (checkResult.status) {
                        MotorCompatibilityStatus.OPTIMAL -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                        MotorCompatibilityStatus.DERATED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        MotorCompatibilityStatus.DANGER_OVERLOAD -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                    }
                    Surface(
                        color = statusColors.first,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = checkResult.headline,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = statusColors.second,
                            )
                            Text(
                                text = checkResult.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColors.second,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SpecMetricTile(
                            label = "На одной обмотке",
                            value = "${checkResult.windingVoltageV} В",
                            accentColor = if (checkResult.status == MotorCompatibilityStatus.DANGER_OVERLOAD) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        SpecMetricTile(
                            label = "Между фазами (Uл)",
                            value = "${checkResult.lineVoltageV} В",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (selectedGrid == InteractiveGridOption.GRID_1_220 && selectedPlate == InteractiveMotorPlate.PLATE_220_380) {
                        OutlinedTextField(
                            value = powerKwInput,
                            onValueChange = { powerKwInput = it.replace(',', '.') },
                            label = { Text("Мощность двигателя P, кВт (для расчёта конденсатора)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("motor_kw_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            SpecMetricTile("Рабочий Cр (450 В)", "$workingCapUf мкФ", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            SpecMetricTile("Пусковой Cп (2–3 с)", "$startCapUf мкФ", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Шпаргалка по подключениям и напряжениям",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        items(MotorsCatalog.quickReferenceRules) { (title, body) ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Text(
                text = "Таблица всех способов подключения двигателей",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        items(MotorsCatalog.connectionCases, key = { it.id }) { itemCase ->
            MotorConnectionCaseCard(itemCase = itemCase)
        }
    }
}

@Composable
private fun MotorConnectionCaseCard(itemCase: MotorConnectionCase) {
    val badgeColors = when (itemCase.status) {
        MotorCompatibilityStatus.OPTIMAL -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        MotorCompatibilityStatus.DERATED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        MotorCompatibilityStatus.DANGER_OVERLOAD -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("motor_case_${itemCase.id}"),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = itemCase.motorTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                MonoBadge(
                    text = itemCase.method.shortLabel,
                    containerColor = badgeColors.first,
                    contentColor = badgeColors.second,
                )
            }
            Text(
                text = "Шильдик: ${itemCase.nameplateVoltage}  •  Сеть: ${itemCase.gridTitle}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MonoBadge(text = "На обмотке: ${itemCase.windingVoltageV} В")
                MonoBadge(
                    text = "Между фазами: ${itemCase.lineVoltageV} В",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = itemCase.voltageExplanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Перемычки: ${itemCase.jumperPattern}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = itemCase.workshopNotes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MotorWiringCanvas(
    method: MotorConnectionMethod,
    windingVoltageV: Int,
    lineVoltageV: Int,
    status: MotorCompatibilityStatus,
    modifier: Modifier = Modifier,
) {
    val bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val steelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val copperColor = Color(0xFFD97706)
    val cyan = MaterialTheme.colorScheme.secondary
    val statusColor = when (status) {
        MotorCompatibilityStatus.OPTIMAL -> MaterialTheme.colorScheme.secondary
        MotorCompatibilityStatus.DERATED -> MaterialTheme.colorScheme.primary
        MotorCompatibilityStatus.DANGER_OVERLOAD -> MaterialTheme.colorScheme.error
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(10.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            val w = size.width
            val h = size.height

            // Left: 6-bolt terminal block (БРНО): top row W2, U2, V2; bottom row U1, V1, W1
            val boxLeft = w * 0.06f
            val boxW = w * 0.42f
            val boxTop = h * 0.14f
            val boxH = h * 0.72f
            drawRoundRect(
                color = steelColor.copy(alpha = 0.14f),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f),
            )
            drawRoundRect(
                color = steelColor.copy(alpha = 0.45f),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(2f),
            )

            val cols = listOf(boxLeft + boxW * 0.22f, boxLeft + boxW * 0.50f, boxLeft + boxW * 0.78f)
            val topY = boxTop + boxH * 0.30f
            val botY = boxTop + boxH * 0.72f

            // Copper bridges
            when (method) {
                MotorConnectionMethod.STAR -> {
                    drawLine(color = copperColor, start = Offset(cols[0], topY), end = Offset(cols[2], topY), strokeWidth = 10f)
                }
                MotorConnectionMethod.DELTA, MotorConnectionMethod.CAPACITOR_DELTA -> {
                    cols.forEach { x ->
                        drawLine(color = copperColor, start = Offset(x, topY), end = Offset(x, botY), strokeWidth = 10f)
                    }
                }
                MotorConnectionMethod.STAR_DELTA -> {
                    // 6 wires out, no fixed copper bridges
                    cols.forEach { x ->
                        drawLine(color = cyan, start = Offset(x, topY), end = Offset(x, boxTop - 6f), strokeWidth = 3f)
                        drawLine(color = cyan, start = Offset(x, botY), end = Offset(x, boxTop + boxH + 6f), strokeWidth = 3f)
                    }
                }
                MotorConnectionMethod.SINGLE_PHASE -> {
                    drawLine(color = copperColor, start = Offset(cols[0], botY), end = Offset(cols[1], botY), strokeWidth = 8f)
                }
                MotorConnectionMethod.DAHLANDER -> {
                    drawLine(color = copperColor, start = Offset(cols[0], topY), end = Offset(cols[2], topY), strokeWidth = 8f)
                }
            }

            // 6 terminal bolts
            cols.forEach { x ->
                drawCircle(color = statusColor, radius = 8f, center = Offset(x, topY))
                drawCircle(color = statusColor, radius = 8f, center = Offset(x, botY))
                drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 3f, center = Offset(x, topY))
                drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 3f, center = Offset(x, botY))
            }

            // Right: Winding topology diagram (Y or Delta or 1-phase)
            val cx = w * 0.75f
            val cy = h * 0.54f
            val r = minOf(w * 0.16f, h * 0.36f)
            if (method == MotorConnectionMethod.STAR || method == MotorConnectionMethod.DAHLANDER) {
                val p1 = Offset(cx, cy - r)
                val p2 = Offset(cx - r * 0.866f, cy + r * 0.5f)
                val p3 = Offset(cx + r * 0.866f, cy + r * 0.5f)
                val center = Offset(cx, cy)
                drawLine(color = statusColor, start = center, end = p1, strokeWidth = 4f)
                drawLine(color = statusColor, start = center, end = p2, strokeWidth = 4f)
                drawLine(color = statusColor, start = center, end = p3, strokeWidth = 4f)
                drawCircle(color = copperColor, radius = 6f, center = center)
                listOf(p1, p2, p3).forEach { drawCircle(color = cyan, radius = 5f, center = it) }
            } else {
                val p1 = Offset(cx, cy - r)
                val p2 = Offset(cx - r * 0.866f, cy + r * 0.65f)
                val p3 = Offset(cx + r * 0.866f, cy + r * 0.65f)
                val path = Path().apply {
                    moveTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    close()
                }
                drawPath(path = path, color = statusColor, style = Stroke(width = 4f))
                listOf(p1, p2, p3).forEach { drawCircle(color = cyan, radius = 5f, center = it) }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("БРНО: ${method.shortLabel}", style = MonoDataStyle.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Uобм = $windingVoltageV В • Uл = $lineVoltageV В", style = MonoDataStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = statusColor)
        }
    }
}

private fun evaluateMotorSetup(
    plate: InteractiveMotorPlate,
    grid: InteractiveGridOption,
    bridge: InteractiveBridgeOption,
): MotorCheckResult {
    if (plate == InteractiveMotorPlate.PLATE_1PH_220) {
        return when (grid) {
            InteractiveGridOption.GRID_1_220 -> MotorCheckResult(
                windingVoltageV = 220,
                lineVoltageV = 220,
                ratedWindingV = 220,
                status = MotorCompatibilityStatus.OPTIMAL,
                method = MotorConnectionMethod.SINGLE_PHASE,
                headline = "ШТАТНЫЙ РЕЖИМ (однофазный двигатель)",
                detail = "Рабочая обмотка напрямую на 220 В; пусковая включается через конденсатор (на пусковой обмотке пиково до 250–300 В за счёт сдвига фаз).",
            )
            else -> MotorCheckResult(
                windingVoltageV = grid.lineV,
                lineVoltageV = grid.lineV,
                ratedWindingV = 220,
                status = if (grid.lineV > 240) MotorCompatibilityStatus.DANGER_OVERLOAD else MotorCompatibilityStatus.DERATED,
                method = MotorConnectionMethod.SINGLE_PHASE,
                headline = if (grid.lineV > 240) "НЕЛЬЗЯ: линейное напряжение 380/660 В!" else "Подключайте к 1 фазе + ноль (220 В)",
                detail = if (grid.lineV > 240) "Однофазный мотор 220 В питают только от L + N (220 В), но не между фазами 380/660 В." else "ПЧ с выходом 3~ 220 В не нужен — используйте одну фазу и рабочий конденсатор.",
            )
        }
    }

    if (plate == InteractiveMotorPlate.PLATE_DAHLANDER) {
        return if (grid == InteractiveGridOption.GRID_3_380) {
            MotorCheckResult(
                windingVoltageV = 220,
                lineVoltageV = 380,
                ratedWindingV = 380,
                status = MotorCompatibilityStatus.OPTIMAL,
                method = MotorConnectionMethod.DAHLANDER,
                headline = "ДВУХСКОРОСТНОЙ ДАЛАНДЕР (Δ / YY) в сети 380 В",
                detail = "Малая скорость (Δ): на каждую секцию ~190 В (последовательно 380 В). Высокая скорость (YY): на параллельные ветви по ~220 В.",
            )
        } else {
            MotorCheckResult(
                windingVoltageV = grid.lineV,
                lineVoltageV = grid.lineV,
                ratedWindingV = 380,
                status = if (grid.lineV > 400) MotorCompatibilityStatus.DANGER_OVERLOAD else MotorCompatibilityStatus.DERATED,
                method = MotorConnectionMethod.DAHLANDER,
                headline = if (grid.lineV > 400) "ОПАСНО: превышение напряжения 660 В!" else "Недостаточное напряжение сети (${grid.lineV} В)",
                detail = "Обмотка Даландера 380 В рассчитана только на 3~ 380 В (переключение контакторами Δ / YY).",
            )
        }
    }

    if (grid == InteractiveGridOption.GRID_1_220) {
        return if (plate == InteractiveMotorPlate.PLATE_220_380) {
            if (bridge == InteractiveBridgeOption.DELTA) {
                MotorCheckResult(
                    windingVoltageV = 220,
                    lineVoltageV = 220,
                    ratedWindingV = 220,
                    status = MotorCompatibilityStatus.DERATED,
                    method = MotorConnectionMethod.CAPACITOR_DELTA,
                    headline = "РАБОЧИЙ ВАРИАНТ ДЛЯ 1~ 220 В (Δ + конденсатор, ~65–70% мощности)",
                    detail = "Соберите перемычки в Треугольник (Δ): L и N на U1 и V1, конденсатор 450 В между фазой и W1. На обмотках будет ~220 В.",
                )
            } else {
                MotorCheckResult(
                    windingVoltageV = 130,
                    lineVoltageV = 220,
                    ratedWindingV = 220,
                    status = MotorCompatibilityStatus.DERATED,
                    method = MotorConnectionMethod.STAR,
                    headline = "СЛАБЫЙ МОМЕНТ: в Звезде (Y) от 1~ 220 В (~45% мощности)",
                    detail = "В схеме Y при питании 1~ 220 В обмотки соединены попарно последовательно (~127–150 В на катушку). Переключите перемычки в Треугольник (Δ)!",
                )
            }
        } else {
            MotorCheckResult(
                windingVoltageV = if (bridge == InteractiveBridgeOption.DELTA) 220 else 127,
                lineVoltageV = 220,
                ratedWindingV = 380,
                status = MotorCompatibilityStatus.DERATED,
                method = if (bridge == InteractiveBridgeOption.DELTA) MotorConnectionMethod.CAPACITOR_DELTA else MotorConnectionMethod.STAR,
                headline = "НЕЭФФЕКТИВНО: мотор 380/660 В в сети 1~ 220 В",
                detail = "Обмотки рассчитаны на 380 В, а сеть даёт 220 В — останется менее 30% момента, мотор не запустится под нагрузкой.",
            )
        }
    }

    // 3-phase grids (380 V, 220 V VFD, 660 V)
    val lineV = grid.lineV
    val windingV = if (bridge == InteractiveBridgeOption.STAR) (lineV / 1.73205).roundToInt() else lineV
    val ratedCoilV = if (plate == InteractiveMotorPlate.PLATE_220_380) 220 else 380
    val method = if (bridge == InteractiveBridgeOption.STAR) MotorConnectionMethod.STAR else MotorConnectionMethod.DELTA

    val status: MotorCompatibilityStatus
    val headline: String
    val detail: String

    when {
        windingV > ratedCoilV + 25 -> {
            status = MotorCompatibilityStatus.DANGER_OVERLOAD
            headline = "ОПАСНО: перенапряжение на обмотке ($windingV В > $ratedCoilV В)!"
            detail = "На каждую обмотку пойдёт $windingV В вместо расчётных $ratedCoilV В. Ток вырастет в 3 раза, изоляция сгорит! Переключите перемычки в Звезду (Y)."
        }
        kotlin.math.abs(windingV - ratedCoilV) <= 25 -> {
            status = MotorCompatibilityStatus.OPTIMAL
            headline = "ШТАТНЫЙ РЕЖИМ (100% мощности, $windingV В на обмотке)"
            detail = if (bridge == InteractiveBridgeOption.STAR) {
                "Перемычки горизонтально (W2–U2–V2). Между фазами $lineV В, но за счёт Звезды (÷√3) на каждой обмотке ровно $windingV В."
            } else {
                "Перемычки вертикально (3 шт.). На каждую обмотку подаётся прямое линейное напряжение $lineV В = номиналу $ratedCoilV В."
            }
        }
        else -> {
            status = MotorCompatibilityStatus.DERATED
            headline = "СНИЖЕННАЯ МОЩНОСТЬ ($windingV В вместо $ratedCoilV В — момент в 3 раза ниже)"
            detail = "При подключении мотора 380/660 В в Звезду (Y) в сети 380 В на обмотке всего 220 В (режим плавного пуска Y→Δ). Для полной мощности переключите в Треугольник (Δ)."
        }
    }

    return MotorCheckResult(
        windingVoltageV = windingV,
        lineVoltageV = lineV,
        ratedWindingV = ratedCoilV,
        status = status,
        method = method,
        headline = headline,
        detail = detail,
    )
}
