package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.WorkshopCalculatorsSheet
import com.example.ui.screens.BearingsScreen
import com.example.ui.screens.MetalsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ThreadsDrillsScreen
import com.example.ui.screens.TolerancesScreen
import com.example.ui.theme.SlesarRefTheme
import com.example.ui.viewmodel.WorkshopCalculatorType
import com.example.ui.viewmodel.WorkshopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: WorkshopViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            SlesarRefTheme(darkTheme = isDarkTheme) {
                WorkshopHandbookApp(viewModel = viewModel, isDarkTheme = isDarkTheme)
            }
        }
    }
}

private data class NavDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun WorkshopHandbookApp(
    viewModel: WorkshopViewModel,
    isDarkTheme: Boolean,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    val destinations = remember {
        listOf(
            NavDestination(R.string.nav_overview, Icons.Filled.Home, Icons.Outlined.Home, "nav_overview"),
            NavDestination(R.string.nav_threads, Icons.Filled.Build, Icons.Outlined.Build, "nav_threads"),
            NavDestination(R.string.nav_bearings, Icons.Filled.RadioButtonChecked, Icons.Outlined.RadioButtonChecked, "nav_bearings"),
            NavDestination(R.string.nav_metals, Icons.Filled.Layers, Icons.Outlined.Layers, "nav_metals"),
            NavDestination(R.string.nav_tolerances, Icons.Filled.Straighten, Icons.Outlined.Straighten, "nav_tolerances"),
        )
    }

    val searchResults = remember(uiState.globalQuery) {
        viewModel.searchAllTables(uiState.globalQuery)
    }

    // Back handling for modals and non-root tabs
    BackHandler(
        enabled = uiState.activeCalculator != null ||
            uiState.selectedThread != null ||
            uiState.selectedBearing != null ||
            uiState.selectedOilSeal != null ||
            uiState.selectedMetal != null ||
            uiState.activeTab != 0
    ) {
        when {
            uiState.activeCalculator != null -> viewModel.closeCalculator()
            uiState.selectedThread != null -> viewModel.selectThread(null)
            uiState.selectedBearing != null -> viewModel.selectBearing(null)
            uiState.selectedOilSeal != null -> viewModel.selectOilSeal(null)
            uiState.selectedMetal != null -> viewModel.selectMetal(null)
            uiState.activeTab != 0 -> viewModel.selectTab(0)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            val selected = uiState.activeTab == index
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(index) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            val selected = uiState.activeTab == index
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(index) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 880.dp),
                    ) {
                        when (uiState.activeTab) {
                            0 -> OverviewScreen(
                                uiState = uiState,
                                favoriteIds = favoriteIds,
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = viewModel::toggleTheme,
                                onGlobalQueryChange = viewModel::updateGlobalQuery,
                                searchResults = searchResults,
                                onHitClick = viewModel::openHit,
                                onNavigateTab = viewModel::selectTab,
                                onOpenCalculator = { viewModel.openCalculator(it) },
                            )

                            1 -> ThreadsDrillsScreen(
                                uiState = uiState,
                                favoriteIds = favoriteIds,
                                onSubTabSelect = viewModel::selectThreadSubTab,
                                onQueryChange = viewModel::updateThreadQuery,
                                onToggleFinePitches = viewModel::toggleFinePitches,
                                onInchLineFilterChange = viewModel::setInchLineFilter,
                                onSelectThread = viewModel::selectThread,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onCalculateDrillRpm = { drillMm ->
                                    viewModel.openCalculator(
                                        type = WorkshopCalculatorType.RPM_CUTTING,
                                        drillDiameterMm = drillMm,
                                    )
                                },
                                onOpenTapDrillCalculator = { threadId ->
                                    viewModel.openCalculator(
                                        type = WorkshopCalculatorType.TAP_DRILL,
                                        threadId = threadId,
                                    )
                                },
                            )

                            2 -> BearingsScreen(
                                uiState = uiState,
                                favoriteIds = favoriteIds,
                                onSubTabSelect = viewModel::selectBearingSubTab,
                                onShaftFilterChange = viewModel::setShaftFilterMm,
                                onQueryChange = viewModel::updateBearingQuery,
                                onTypeFilterChange = viewModel::setBearingTypeFilter,
                                onSelectBearing = viewModel::selectBearing,
                                onSelectOilSeal = viewModel::selectOilSeal,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )

                            3 -> MetalsScreen(
                                uiState = uiState,
                                favoriteIds = favoriteIds,
                                onQueryChange = viewModel::updateMetalQuery,
                                onCategoryFilterChange = viewModel::setMetalCategoryFilter,
                                onSelectMetal = viewModel::selectMetal,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onCalculateMetalWeight = { metal ->
                                    viewModel.openCalculator(
                                        type = WorkshopCalculatorType.METAL_WEIGHT,
                                        metalDensity = metal.densityGcm3,
                                        metalName = metal.gostGrade,
                                    )
                                },
                            )

                            else -> TolerancesScreen(
                                uiState = uiState,
                                onSubTabSelect = viewModel::selectToleranceSubTab,
                                onNominalDiameterChange = viewModel::updateNominalDiameter,
                                onHoleFieldSelect = viewModel::selectHoleField,
                                onShaftFieldSelect = viewModel::selectShaftField,
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.activeCalculator?.let { calcType ->
        WorkshopCalculatorsSheet(
            calculatorType = calcType,
            prefilledMetalDensity = uiState.prefilledMetalDensity,
            prefilledMetalName = uiState.prefilledMetalName,
            prefilledDrillDiameterMm = uiState.prefilledDrillDiameterMm,
            prefilledThreadId = uiState.prefilledThreadId,
            onOpenRpmForDrill = { drillMm ->
                viewModel.openCalculator(
                    type = WorkshopCalculatorType.RPM_CUTTING,
                    drillDiameterMm = drillMm,
                )
            },
            onDismiss = viewModel::closeCalculator,
        )
    }
}
