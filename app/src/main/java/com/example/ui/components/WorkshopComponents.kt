package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MonoDataStyle

@Composable
fun TechSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = placeholder,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("${testTag}_clear"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = "Очистить поиск",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
fun FavoriteToggleButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onToggle,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = stringResource(R.string.favorite_toggle_desc),
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun MonoBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = text,
            style = MonoDataStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SubTabChipsRow(
    titles: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        titles.forEachIndexed { index, title ->
            val selected = index == selectedIndex
            FilterChip(
                selected = selected,
                onClick = { onSelect(index) },
                label = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.testTag("${tagPrefix}_$index"),
            )
        }
    }
}

@Composable
fun SpecMetricTile(
    label: String,
    value: String,
    accentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MonoDataStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = accentColor,
            )
        }
    }
}

@Composable
fun BearingSchematicCanvas(
    innerMm: Double,
    outerMm: Double,
    widthMm: Double,
    isRoller: Boolean,
    modifier: Modifier = Modifier,
) {
    val steelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryAmber = MaterialTheme.colorScheme.primary
    val cyanColor = MaterialTheme.colorScheme.secondary
    val ringFill = MaterialTheme.colorScheme.surfaceVariant
    val bgColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            val w = size.width
            val h = size.height

            // Left: Front radial view
            val cx = w * 0.28f
            val cy = h * 0.52f
            val outerR = minOf(w * 0.2f, h * 0.4f)
            val ratio = (innerMm / outerMm).toFloat().coerceIn(0.22f, 0.72f)
            val innerR = outerR * ratio
            val midR = (outerR + innerR) / 2f
            val ballR = (outerR - innerR) * 0.27f

            // Outer ring
            drawCircle(color = ringFill, radius = outerR, center = Offset(cx, cy))
            drawCircle(color = steelColor, radius = outerR, center = Offset(cx, cy), style = Stroke(width = 3f))
            // Raceway
            drawCircle(color = bgColor, radius = midR + ballR * 1.15f, center = Offset(cx, cy))
            drawCircle(color = steelColor.copy(alpha = 0.5f), radius = midR + ballR * 1.15f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
            // Inner ring
            drawCircle(color = ringFill, radius = midR - ballR * 1.15f, center = Offset(cx, cy))
            drawCircle(color = steelColor, radius = midR - ballR * 1.15f, center = Offset(cx, cy), style = Stroke(width = 2f))
            // Bore hole
            drawCircle(color = bgColor, radius = innerR, center = Offset(cx, cy))
            drawCircle(color = cyanColor, radius = innerR, center = Offset(cx, cy), style = Stroke(width = 3f))

            // Rolling elements
            val count = 8
            for (i in 0 until count) {
                val angle = Math.toRadians((i * (360.0 / count)))
                val bx = cx + midR * kotlin.math.cos(angle).toFloat()
                val by = cy + midR * kotlin.math.sin(angle).toFloat()
                drawCircle(color = primaryAmber, radius = ballR * 0.85f, center = Offset(bx, by))
            }

            // Center crosshair
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            drawLine(
                color = steelColor.copy(alpha = 0.6f),
                start = Offset(cx - outerR - 12f, cy),
                end = Offset(cx + outerR + 12f, cy),
                strokeWidth = 1.5f,
                pathEffect = dashEffect,
            )
            drawLine(
                color = steelColor.copy(alpha = 0.6f),
                start = Offset(cx, cy - outerR - 10f),
                end = Offset(cx, cy + outerR + 10f),
                strokeWidth = 1.5f,
                pathEffect = dashEffect,
            )

            // Right: Cross-section profile showing B, d, D
            val sx = w * 0.62f
            val boxW = (w * 0.22f).coerceIn(44f, 88f)
            val topY = cy - outerR
            val botY = cy + outerR
            val innerTopY = cy - innerR
            val innerBotY = cy + innerR

            // Top section (outer + inner + roller)
            drawRect(color = ringFill, topLeft = Offset(sx, topY), size = Size(boxW, outerR - midR - ballR * 0.8f))
            drawRect(color = steelColor, topLeft = Offset(sx, topY), size = Size(boxW, outerR - midR - ballR * 0.8f), style = Stroke(2.5f))

            drawRect(color = ringFill, topLeft = Offset(sx, midR * 0f + cy - (midR - ballR * 0.8f)), size = Size(boxW, (midR - ballR * 0.8f) - innerR))
            drawRect(color = steelColor, topLeft = Offset(sx, cy - (midR - ballR * 0.8f)), size = Size(boxW, (midR - ballR * 0.8f) - innerR), style = Stroke(2.5f))

            // Bottom mirror
            drawRect(color = ringFill, topLeft = Offset(sx, cy + innerR), size = Size(boxW, (midR - ballR * 0.8f) - innerR))
            drawRect(color = steelColor, topLeft = Offset(sx, cy + innerR), size = Size(boxW, (midR - ballR * 0.8f) - innerR), style = Stroke(2.5f))

            drawRect(color = ringFill, topLeft = Offset(sx, cy + midR + ballR * 0.8f), size = Size(boxW, outerR - midR - ballR * 0.8f))
            drawRect(color = steelColor, topLeft = Offset(sx, cy + midR + ballR * 0.8f), size = Size(boxW, outerR - midR - ballR * 0.8f), style = Stroke(2.5f))

            // Center rolling elements in cross-section
            if (isRoller) {
                drawRoundRect(
                    color = primaryAmber,
                    topLeft = Offset(sx + boxW * 0.22f, cy - midR - ballR * 0.9f),
                    size = Size(boxW * 0.56f, ballR * 1.8f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawRoundRect(
                    color = primaryAmber,
                    topLeft = Offset(sx + boxW * 0.22f, cy + midR - ballR * 0.9f),
                    size = Size(boxW * 0.56f, ballR * 1.8f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            } else {
                drawCircle(color = primaryAmber, radius = ballR * 0.9f, center = Offset(sx + boxW * 0.5f, cy - midR))
                drawCircle(color = primaryAmber, radius = ballR * 0.9f, center = Offset(sx + boxW * 0.5f, cy + midR))
            }

            // Center axis
            drawLine(
                color = steelColor.copy(alpha = 0.6f),
                start = Offset(sx - 16f, cy),
                end = Offset(sx + boxW + 24f, cy),
                strokeWidth = 1.5f,
                pathEffect = dashEffect,
            )

            // Dimension lines: B (width) at top, D (outer) at right, d (inner) at left
            val dimY = topY - 12f
            drawLine(color = primaryAmber, start = Offset(sx, dimY), end = Offset(sx + boxW, dimY), strokeWidth = 2.5f)
            drawLine(color = cyanColor, start = Offset(sx + boxW + 14f, topY), end = Offset(sx + boxW + 14f, botY), strokeWidth = 2.5f)
            drawLine(color = cyanColor, start = Offset(sx - 12f, innerTopY), end = Offset(sx - 12f, innerBotY), strokeWidth = 2.5f)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text("d = $innerMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = cyanColor)
            Text("D = $outerMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = cyanColor)
            Text("B = $widthMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = primaryAmber)
        }
    }
}

@Composable
fun ThreadProfileCanvas(
    designation: String,
    pitchMm: Double,
    tapDrillMm: Double,
    nominalMm: Double,
    modifier: Modifier = Modifier,
) {
    val steelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val amber = MaterialTheme.colorScheme.primary
    val cyan = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
        ) {
            val w = size.width
            val h = size.height
            val baseY = h * 0.72f
            val peakY = h * 0.25f
            val teeth = 5
            val step = (w * 0.78f) / teeth
            val startX = w * 0.11f

            val path = Path().apply {
                moveTo(startX, baseY)
                for (i in 0 until teeth) {
                    val x0 = startX + i * step
                    lineTo(x0 + step * 0.42f, peakY)
                    lineTo(x0 + step * 0.58f, peakY)
                    lineTo(x0 + step, baseY)
                }
            }
            drawPath(path = path, color = steelColor, style = Stroke(width = 4f))

            // Pitch dimension P between two crests
            val p1 = startX + step * 0.5f
            val p2 = startX + step * 1.5f
            drawLine(color = amber, start = Offset(p1, peakY - 12f), end = Offset(p2, peakY - 12f), strokeWidth = 3f)
            drawCircle(color = amber, radius = 4f, center = Offset(p1, peakY - 12f))
            drawCircle(color = amber, radius = 4f, center = Offset(p2, peakY - 12f))

            // Core / drill line
            drawLine(
                color = cyan,
                start = Offset(startX, baseY + 14f),
                end = Offset(startX + step * teeth, baseY + 14f),
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("$designation (60°)", style = MonoDataStyle.copy(fontSize = 12.sp), color = MaterialTheme.colorScheme.onSurface)
            Text("Шаг P = $pitchMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = amber)
            Text("Сверло Ø $tapDrillMm", style = MonoDataStyle.copy(fontSize = 12.sp), color = cyan)
        }
    }
}

@Composable
fun FitClearanceBarCanvas(
    holeUpperMicrons: Int,
    holeLowerMicrons: Int,
    shaftUpperMicrons: Int,
    shaftLowerMicrons: Int,
    modifier: Modifier = Modifier,
) {
    val cyan = MaterialTheme.colorScheme.secondary
    val amber = MaterialTheme.colorScheme.primary
    val emerald = MaterialTheme.colorScheme.tertiary
    val red = MaterialTheme.colorScheme.error
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant

    val minVal = minOf(holeLowerMicrons, shaftLowerMicrons, -20).toFloat()
    val maxVal = maxOf(holeUpperMicrons, shaftUpperMicrons, 20).toFloat()
    val span = (maxVal - minVal).coerceAtLeast(10f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val w = size.width
        val h = size.height
        fun mapX(microns: Int): Float = ((microns - minVal) / span) * w

        val zeroX = mapX(0)
        // Zero nominal line
        drawLine(
            color = lineColor,
            start = Offset(zeroX, 0f),
            end = Offset(zeroX, h),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
        )

        // Hole bar (top)
        val hLeft = mapX(holeLowerMicrons)
        val hRight = mapX(holeUpperMicrons)
        drawRoundRect(
            color = cyan.copy(alpha = 0.85f),
            topLeft = Offset(hLeft, 4f),
            size = Size((hRight - hLeft).coerceAtLeast(8f), h * 0.34f),
            cornerRadius = CornerRadius(6f, 6f),
        )

        // Shaft bar (bottom)
        val sLeft = mapX(shaftLowerMicrons)
        val sRight = mapX(shaftUpperMicrons)
        val isInterference = shaftLowerMicrons >= holeUpperMicrons
        val shaftColor = if (isInterference) red else if (shaftUpperMicrons <= holeLowerMicrons) emerald else amber
        drawRoundRect(
            color = shaftColor.copy(alpha = 0.88f),
            topLeft = Offset(sLeft, h * 0.56f),
            size = Size((sRight - sLeft).coerceAtLeast(8f), h * 0.34f),
            cornerRadius = CornerRadius(6f, 6f),
        )
    }
}

@Composable
fun ProportionalRingBarCanvas(
    innerMm: Double,
    outerMm: Double,
    maxReferenceMm: Double = 130.0,
    modifier: Modifier = Modifier,
) {
    val cyan = MaterialTheme.colorScheme.secondary
    val amber = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val w = size.width
        val h = size.height
        val outerFrac = (outerMm / maxReferenceMm).toFloat().coerceIn(0.15f, 1f)
        val innerFrac = (innerMm / maxReferenceMm).toFloat().coerceIn(0.05f, outerFrac * 0.85f)

        drawRoundRect(
            color = track,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(h / 2f, h / 2f),
        )
        drawRoundRect(
            color = amber.copy(alpha = 0.85f),
            topLeft = Offset.Zero,
            size = Size(w * outerFrac, h),
            cornerRadius = CornerRadius(h / 2f, h / 2f),
        )
        drawRoundRect(
            color = cyan,
            topLeft = Offset.Zero,
            size = Size(w * innerFrac, h),
            cornerRadius = CornerRadius(h / 2f, h / 2f),
        )
    }
}

@Composable
fun OilSealSchematicCanvas(
    shaftMm: Double,
    housingMm: Double,
    heightMm: Double,
    modifier: Modifier = Modifier,
) {
    val steelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryAmber = MaterialTheme.colorScheme.primary
    val cyanColor = MaterialTheme.colorScheme.secondary
    val rubberFill = MaterialTheme.colorScheme.surfaceVariant
    val bgColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.52f
            val sealW = (w * 0.24f).coerceIn(52f, 96f)
            val outerH = h * 0.40f
            val innerH = h * 0.16f
            val leftX = cx - sealW / 2f
            val rightX = cx + sealW / 2f

            // Shaft bar passing through middle
            drawRect(
                color = cyanColor.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.12f, cy - innerH),
                size = Size(w * 0.76f, innerH * 2f),
            )
            drawLine(color = cyanColor, start = Offset(w * 0.12f, cy - innerH), end = Offset(w * 0.88f, cy - innerH), strokeWidth = 2.5f)
            drawLine(color = cyanColor, start = Offset(w * 0.12f, cy + innerH), end = Offset(w * 0.88f, cy + innerH), strokeWidth = 2.5f)

            // Top & bottom seal rubber body
            val wallH = outerH - innerH
            drawRoundRect(
                color = rubberFill,
                topLeft = Offset(leftX, cy - outerH),
                size = Size(sealW, wallH),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = steelColor,
                topLeft = Offset(leftX, cy - outerH),
                size = Size(sealW, wallH),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(2.5f),
            )

            drawRoundRect(
                color = rubberFill,
                topLeft = Offset(leftX, cy + innerH),
                size = Size(sealW, wallH),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = steelColor,
                topLeft = Offset(leftX, cy + innerH),
                size = Size(sealW, wallH),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(2.5f),
            )

            // Metal L-frame insert + garter spring circle
            drawCircle(color = primaryAmber, radius = wallH * 0.16f, center = Offset(cx - sealW * 0.18f, cy - innerH - wallH * 0.28f))
            drawCircle(color = primaryAmber, radius = wallH * 0.16f, center = Offset(cx - sealW * 0.18f, cy + innerH + wallH * 0.28f))

            // Dimension lines: h (top), D (right), d (left)
            drawLine(color = primaryAmber, start = Offset(leftX, cy - outerH - 12f), end = Offset(rightX, cy - outerH - 12f), strokeWidth = 2.5f)
            drawLine(color = cyanColor, start = Offset(rightX + 18f, cy - outerH), end = Offset(rightX + 18f, cy + outerH), strokeWidth = 2.5f)
            drawLine(color = cyanColor, start = Offset(leftX - 18f, cy - innerH), end = Offset(leftX - 18f, cy + innerH), strokeWidth = 2.5f)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text("Вал d = $shaftMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = cyanColor)
            Text("Корпус D = $housingMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = cyanColor)
            Text("h = $heightMm мм", style = MonoDataStyle.copy(fontSize = 12.sp), color = primaryAmber)
        }
    }
}

