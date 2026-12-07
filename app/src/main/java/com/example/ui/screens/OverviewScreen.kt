package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.BearingsCatalog
import com.example.data.catalog.MetalsCatalog
import com.example.data.catalog.ThreadsAndDrillsCatalog
import com.example.data.catalog.TolerancesAndWorkshopCatalog
import com.example.data.model.GlobalSearchHit
import com.example.ui.components.MonoBadge
import com.example.ui.components.TechSearchField
import com.example.ui.components.WorkshopKnowledgeHub
import com.example.ui.theme.MonoDataStyle
import com.example.ui.viewmodel.WorkshopCalculatorType
import com.example.ui.viewmodel.WorkshopUiState
import com.example.ui.viewmodel.formatDim

@Composable
fun OverviewScreen(
    uiState: WorkshopUiState,
    favoriteIds: Set<String>,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onGlobalQueryChange: (String) -> Unit,
    searchResults: List<GlobalSearchHit>,
    onHitClick: (GlobalSearchHit) -> Unit,
    onNavigateTab: (Int) -> Unit,
    onOpenCalculator: (WorkshopCalculatorType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val favoriteHits = remember(favoriteIds) {
        buildList {
            ThreadsAndDrillsCatalog.metricThreads.filter { it.id in favoriteIds }.forEach {
                add(
                    GlobalSearchHit(
                        id = it.id,
                        title = "Резьба ${it.designation} × ${it.coarsePitchMm}",
                        subtitle = "Сверло Ø ${it.coarseTapDrillMm} мм • Ключ S${formatDim(it.wrenchSizeGostMm)}",
                        badge = "ГОСТ 24705",
                        sectionIndex = 1,
                    )
                )
            }
            BearingsCatalog.bearings.filter { it.id in favoriteIds }.forEach {
                add(
                    GlobalSearchHit(
                        id = it.id,
                        title = "Подшипник ${it.isoCode} (ГОСТ ${it.gostCode})",
                        subtitle = "${formatDim(it.innerDiameterMm)} × ${formatDim(it.outerDiameterMm)} × ${formatDim(it.widthMm)} мм",
                        badge = it.type.shortTitle,
                        sectionIndex = 2,
                    )
                )
            }
            MetalsCatalog.metals.filter { it.id in favoriteIds }.forEach {
                add(
                    GlobalSearchHit(
                        id = it.id,
                        title = it.gostGrade,
                        subtitle = "ρ=${it.densityGcm3} г/см³ • ${it.hardness}",
                        badge = "Металл",
                        sectionIndex = 3,
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            WorkshopHeroBanner(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
            )
        }

        item {
            TechSearchField(
                query = uiState.globalQuery,
                onQueryChange = onGlobalQueryChange,
                placeholder = stringResource(R.string.search_global_hint),
                testTag = "global_search_input",
            )
        }

        if (uiState.globalQuery.isNotBlank()) {
            item {
                Text(
                    text = if (searchResults.isEmpty()) "Ничего не найдено" else "Найдено совпадений: ${searchResults.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(searchResults, key = { it.id }) { hit ->
                SearchHitCard(hit = hit, onClick = { onHitClick(hit) })
            }
        } else {
            item {
                Text(
                    text = "Цеховые калькуляторы",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickToolButton(
                            icon = Icons.Filled.Calculate,
                            title = "Сверло под резьбу",
                            subtitle = "М6 / М8 / М10",
                            onClick = { onOpenCalculator(WorkshopCalculatorType.TAP_DRILL) },
                            testTag = "quick_calc_tap_drill",
                            modifier = Modifier.weight(1f),
                        )
                        QuickToolButton(
                            icon = Icons.Filled.Speed,
                            title = "Обороты n",
                            subtitle = "Vc / D",
                            onClick = { onOpenCalculator(WorkshopCalculatorType.RPM_CUTTING) },
                            testTag = "quick_calc_rpm",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickToolButton(
                            icon = Icons.Filled.Scale,
                            title = "Масса проката",
                            subtitle = "Круг / Лист / Труба",
                            onClick = { onOpenCalculator(WorkshopCalculatorType.METAL_WEIGHT) },
                            testTag = "quick_calc_weight",
                            modifier = Modifier.weight(1f),
                        )
                        QuickToolButton(
                            icon = Icons.Filled.SwapHoriz,
                            title = "Перевод единиц",
                            subtitle = "мм / дюймы / бар",
                            onClick = { onOpenCalculator(WorkshopCalculatorType.UNIT_CONVERTER) },
                            testTag = "quick_calc_conv",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Разделы справочника",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CategoryHubCard(
                            icon = Icons.Filled.Build,
                            title = "Резьбы и свёрла",
                            subtitle = "Метрич., G (возд/вода), КМ",
                            countLabel = "${ThreadsAndDrillsCatalog.metricThreads.size + ThreadsAndDrillsCatalog.inchPipeThreads.size} поз.",
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigateTab(1) },
                            testTag = "hub_card_threads",
                            modifier = Modifier.weight(1f),
                        )
                        CategoryHubCard(
                            icon = Icons.Filled.RadioButtonChecked,
                            title = "Подшипники и сальники",
                            subtitle = "Матрица вал / серии",
                            countLabel = "${BearingsCatalog.bearings.size + BearingsCatalog.oilSeals.size} шт.",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            onClick = { onNavigateTab(2) },
                            testTag = "hub_card_bearings",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CategoryHubCard(
                            icon = Icons.Filled.Layers,
                            title = "Металлы и сплавы",
                            subtitle = "Стали, чугун, цветмет",
                            countLabel = "${MetalsCatalog.metals.size} марок",
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            onClick = { onNavigateTab(3) },
                            testTag = "hub_card_metals",
                            modifier = Modifier.weight(1f),
                        )
                        CategoryHubCard(
                            icon = Icons.Filled.Straighten,
                            title = "Допуски, болты, Y/Δ",
                            subtitle = "ISO 286, ключи, моторы",
                            countLabel = "${TolerancesAndWorkshopCatalog.toleranceIntervals.size} разд.",
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigateTab(4) },
                            testTag = "hub_card_tolerances",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            item {
                WorkshopKnowledgeHub()
            }
            if (favoriteHits.isNotEmpty()) {
                item {
                    Text(
                        text = "Закладки мастера (${favoriteHits.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                items(favoriteHits, key = { "fav_${it.id}" }) { hit ->
                    SearchHitCard(hit = hit, onClick = { onHitClick(hit) })
                }
            }
        }
    }
}

@Composable
private fun WorkshopHeroBanner(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_workshop_banner_1796331752136),
            contentDescription = "Инструменты слесаря на чертеже",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xF00E1319),
                            Color(0xBD0E1319),
                            Color(0x380E1319),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonoBadge(
                    text = "ГОСТ • ISO • DIN",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0x88161E28),
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.size(40.dp).testTag("theme_toggle_btn"),
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = stringResource(R.string.theme_toggle_desc),
                            tint = Color(0xFFFDE68A),
                        )
                    }
                }
            }
            Column {
                Text(
                    text = "Справочник слесаря",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Text(
                    text = "Таблицы и расчёты для цеха и наладчика",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                )
            }
        }
    }
}

@Composable
private fun QuickToolButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CategoryHubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    countLabel: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.padding(8.dp).size(20.dp),
                    )
                }
                Text(
                    text = countLabel,
                    style = MonoDataStyle.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SearchHitCard(
    hit: GlobalSearchHit,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("hit_${hit.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hit.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hit.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            MonoBadge(text = hit.badge)
        }
    }
}
