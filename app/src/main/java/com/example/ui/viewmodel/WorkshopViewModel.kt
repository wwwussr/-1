package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.BearingsCatalog
import com.example.data.catalog.MetalDrillingCatalog
import com.example.data.catalog.MetalsCatalog
import com.example.data.catalog.MotorsCatalog
import com.example.data.catalog.ThreadsAndDrillsCatalog
import com.example.data.catalog.TolerancesAndWorkshopCatalog
import com.example.data.local.WorkshopPreferencesRepository
import com.example.data.model.BearingRow
import com.example.data.model.BearingType
import com.example.data.model.GlobalSearchHit
import com.example.data.model.MetricThreadRow
import com.example.data.model.MetalCategory
import com.example.data.model.MetalRow
import com.example.data.model.OilSealRow
import com.example.data.model.PipeLineSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorkshopCalculatorType(val title: String) {
    TAP_DRILL("Сверло под резьбу"),
    RPM_CUTTING("Обороты и режимы резания"),
    METAL_WEIGHT("Калькулятор массы металла"),
    UNIT_CONVERTER("Конвертер цеховых величин"),
}

data class WorkshopUiState(
    val activeTab: Int = 0,
    val globalQuery: String = "",
    val threadSubTab: Int = 0,
    val threadQuery: String = "",
    val showFinePitches: Boolean = true,
    val inchLineFilter: PipeLineSystem? = null,
    val selectedThread: MetricThreadRow? = null,
    val bearingSubTab: Int = 0,
    val selectedShaftFilterMm: Double? = null,
    val bearingQuery: String = "",
    val bearingTypeFilter: BearingType? = null,
    val selectedBearing: BearingRow? = null,
    val selectedOilSeal: OilSealRow? = null,
    val metalQuery: String = "",
    val metalCategoryFilter: MetalCategory? = null,
    val selectedMetal: MetalRow? = null,
    val toleranceSubTab: Int = 0,
    val nominalDiameterInput: String = "25",
    val selectedHoleField: String = "H7",
    val selectedShaftField: String = "g6",
    val activeCalculator: WorkshopCalculatorType? = null,
    val prefilledMetalDensity: Double? = null,
    val prefilledMetalName: String? = null,
    val prefilledDrillDiameterMm: Double? = null,
    val prefilledThreadId: String? = null,
)

class WorkshopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = WorkshopPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(WorkshopUiState())
    val uiState: StateFlow<WorkshopUiState> = _uiState.asStateFlow()

    val favoriteIds: StateFlow<Set<String>> = prefsRepo.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val isDarkTheme: StateFlow<Boolean> = prefsRepo.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun selectTab(index: Int) {
        _uiState.update { it.copy(activeTab = index) }
    }

    fun updateGlobalQuery(query: String) {
        _uiState.update { it.copy(globalQuery = query) }
    }

    fun selectThreadSubTab(index: Int) {
        _uiState.update { it.copy(threadSubTab = index) }
    }

    fun updateThreadQuery(query: String) {
        _uiState.update { it.copy(threadQuery = query) }
    }

    fun toggleFinePitches() {
        _uiState.update { it.copy(showFinePitches = !it.showFinePitches) }
    }

    fun setInchLineFilter(system: PipeLineSystem?) {
        _uiState.update { it.copy(inchLineFilter = system) }
    }

    fun selectThread(row: MetricThreadRow?) {
        _uiState.update { it.copy(selectedThread = row) }
    }

    fun selectBearingSubTab(index: Int) {
        _uiState.update { it.copy(bearingSubTab = index) }
    }

    fun setShaftFilterMm(shaftMm: Double?) {
        _uiState.update { it.copy(selectedShaftFilterMm = shaftMm) }
    }

    fun updateBearingQuery(query: String) {
        _uiState.update { it.copy(bearingQuery = query) }
    }

    fun setBearingTypeFilter(type: BearingType?) {
        _uiState.update { it.copy(bearingTypeFilter = type) }
    }

    fun selectBearing(row: BearingRow?) {
        _uiState.update { it.copy(selectedBearing = row) }
    }

    fun selectOilSeal(seal: OilSealRow?) {
        _uiState.update { it.copy(selectedOilSeal = seal) }
    }

    fun updateMetalQuery(query: String) {
        _uiState.update { it.copy(metalQuery = query) }
    }

    fun setMetalCategoryFilter(category: MetalCategory?) {
        _uiState.update { it.copy(metalCategoryFilter = category) }
    }

    fun selectMetal(row: MetalRow?) {
        _uiState.update { it.copy(selectedMetal = row) }
    }

    fun selectToleranceSubTab(index: Int) {
        _uiState.update { it.copy(toleranceSubTab = index) }
    }

    fun updateNominalDiameter(value: String) {
        _uiState.update { it.copy(nominalDiameterInput = value) }
    }

    fun selectHoleField(field: String) {
        _uiState.update { it.copy(selectedHoleField = field) }
    }

    fun selectShaftField(field: String) {
        _uiState.update { it.copy(selectedShaftField = field) }
    }

    fun openCalculator(
        type: WorkshopCalculatorType?,
        metalDensity: Double? = null,
        metalName: String? = null,
        drillDiameterMm: Double? = null,
        threadId: String? = null,
    ) {
        _uiState.update {
            it.copy(
                activeCalculator = type,
                prefilledMetalDensity = metalDensity ?: it.prefilledMetalDensity,
                prefilledMetalName = metalName ?: it.prefilledMetalName,
                prefilledDrillDiameterMm = drillDiameterMm ?: it.prefilledDrillDiameterMm,
                prefilledThreadId = threadId ?: it.prefilledThreadId,
            )
        }
    }

    fun closeCalculator() {
        _uiState.update { it.copy(activeCalculator = null) }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavorite(id)
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(!isDarkTheme.value)
        }
    }

    fun searchAllTables(query: String): List<GlobalSearchHit> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        val hits = mutableListOf<GlobalSearchHit>()

        ThreadsAndDrillsCatalog.metricThreads.forEach { t ->
            val fineMatch = t.finePitches.any {
                it.pitchMm.toString().contains(q) || it.tapDrillMm.toString().contains(q)
            }
            if (t.designation.lowercase().contains(q) ||
                t.coarseTapDrillMm.toString().contains(q) ||
                t.coarsePitchMm.toString().contains(q) ||
                fineMatch
            ) {
                hits += GlobalSearchHit(
                    id = t.id,
                    title = "Резьба ${t.designation} × ${t.coarsePitchMm}",
                    subtitle = "Сверло Ø ${t.coarseTapDrillMm} мм • Ключ S${t.wrenchSizeGostMm.toInt()}",
                    badge = "Резьба",
                    sectionIndex = 1,
                )
            }
        }

        ThreadsAndDrillsCatalog.inchPipeThreads.forEach { p ->
            if (p.designation.lowercase().contains(q) || p.tapDrillMm.toString().contains(q)) {
                hits += GlobalSearchHit(
                    id = p.id,
                    title = p.designation,
                    subtitle = "${p.threadsPerInch} нит/дюйм • Сверло Ø ${p.tapDrillMm} мм",
                    badge = "Труб/Дюйм",
                    sectionIndex = 1,
                )
            }
        }

        BearingsCatalog.bearings.forEach { b ->
            val dims = "${b.innerDiameterMm.toInt()}x${b.outerDiameterMm.toInt()}x${b.widthMm}"
            if (b.isoCode.lowercase().contains(q) ||
                b.gostCode.lowercase().contains(q) ||
                b.innerDiameterMm.toInt().toString() == q ||
                dims.contains(q)
            ) {
                hits += GlobalSearchHit(
                    id = b.id,
                    title = "Подшипник ${b.isoCode} (ГОСТ ${b.gostCode})",
                    subtitle = "${formatDim(b.innerDiameterMm)} × ${formatDim(b.outerDiameterMm)} × ${formatDim(b.widthMm)} мм • ${b.type.shortTitle}",
                    badge = "Подшипник",
                    sectionIndex = 2,
                )
            }
        }

        BearingsCatalog.oilSeals.forEach { s ->
            val dims = "${formatDim(s.shaftMm)}x${formatDim(s.housingMm)}x${formatDim(s.heightMm)}"
            if (dims.contains(q) ||
                s.dinDesignation.lowercase().contains(q) ||
                s.gostDesignation.lowercase().contains(q) ||
                "сальник".contains(q) ||
                "манжета".contains(q) ||
                formatDim(s.shaftMm) == q
            ) {
                hits += GlobalSearchHit(
                    id = s.id,
                    title = "Сальник ${formatDim(s.shaftMm)}×${formatDim(s.housingMm)}×${formatDim(s.heightMm)}",
                    subtitle = "${s.gostDesignation} • ${s.matchingSeriesNote}",
                    badge = "Сальник",
                    sectionIndex = 2,
                )
            }
        }

        MetalsCatalog.metals.forEach { m ->
            if (m.gostGrade.lowercase().contains(q) ||
                m.foreignEquivalents.lowercase().contains(q) ||
                m.applications.lowercase().contains(q)
            ) {
                hits += GlobalSearchHit(
                    id = m.id,
                    title = m.gostGrade,
                    subtitle = "${m.foreignEquivalents} • ρ=${m.densityGcm3} г/см³",
                    badge = "Металл",
                    sectionIndex = 3,
                )
            }
        }

        TolerancesAndWorkshopCatalog.keyways.forEach { k ->
            if (k.shaftRangeMm.lowercase().contains(q) || "шпонка".contains(q)) {
                hits += GlobalSearchHit(
                    id = k.id,
                    title = "Шпонка ${formatDim(k.widthB)}×${formatDim(k.heightH)} (вал Ø ${k.shaftRangeMm})",
                    subtitle = "Глубина вал t1=${k.shaftDepthT1} / втулка t2=${k.hubDepthT2} мм",
                    badge = "Шпонка",
                    sectionIndex = 4,
                )
            }
        }

        MotorsCatalog.connectionCases.forEach { m ->
            if (m.motorTitle.lowercase().contains(q) ||
                m.nameplateVoltage.lowercase().contains(q) ||
                m.gridTitle.lowercase().contains(q) ||
                m.method.shortLabel.lowercase().contains(q) ||
                "двигатель".contains(q) ||
                "звезда".contains(q) ||
                "треугольник".contains(q) ||
                "обмотка".contains(q)
            ) {
                hits += GlobalSearchHit(
                    id = m.id,
                    title = "${m.motorTitle} — ${m.method.shortLabel}",
                    subtitle = "${m.gridTitle} • На обмотке ${m.windingVoltageV} В (между фазами ${m.lineVoltageV} В)",
                    badge = "Двигатель",
                    sectionIndex = 4,
                )
            }
        }

        MetalDrillingCatalog.metalGuides.forEach { dg ->
            if (dg.metalName.lowercase().contains(q) ||
                dg.drillType.lowercase().contains(q) ||
                "дрель".contains(q) ||
                "обороты".contains(q) ||
                "сверло".contains(q)
            ) {
                val rpm8 = dg.rpmRangeFor(8.0)
                hits += GlobalSearchHit(
                    id = dg.id,
                    title = "Сверление: ${dg.shortName}",
                    subtitle = "${dg.drillType} • Ø8 мм: ${rpm8.first}–${rpm8.second} об/мин",
                    badge = "Дрель",
                    sectionIndex = 1,
                )
            }
        }

        return hits.take(25)
    }

    fun openHit(hit: GlobalSearchHit) {
        when {
            hit.id.startsWith("thread_") -> {
                val found = ThreadsAndDrillsCatalog.metricThreads.find { it.id == hit.id }
                _uiState.update { it.copy(activeTab = 1, threadSubTab = 0, selectedThread = found) }
            }
            hit.id.startsWith("pipe_") || hit.id.startsWith("unc_") || hit.id.startsWith("unf_") -> {
                _uiState.update { it.copy(activeTab = 1, threadSubTab = 1) }
            }
            hit.id.startsWith("brg_") -> {
                val found = BearingsCatalog.bearings.find { it.id == hit.id }
                _uiState.update { it.copy(activeTab = 2, selectedBearing = found) }
            }
            hit.id.startsWith("seal_") -> {
                val found = BearingsCatalog.oilSeals.find { it.id == hit.id }
                _uiState.update { it.copy(activeTab = 2, bearingSubTab = 0, selectedOilSeal = found) }
            }
            hit.id.startsWith("metal_") -> {
                val found = MetalsCatalog.metals.find { it.id == hit.id }
                _uiState.update { it.copy(activeTab = 3, selectedMetal = found) }
            }
            hit.id.startsWith("kw_") -> {
                _uiState.update { it.copy(activeTab = 4, toleranceSubTab = 2) }
            }
            hit.id.startsWith("mot_") -> {
                _uiState.update { it.copy(activeTab = 4, toleranceSubTab = 4) }
            }
            hit.id.startsWith("drill_") -> {
                _uiState.update { it.copy(activeTab = 1, threadSubTab = 3) }
            }
            else -> {
                _uiState.update { it.copy(activeTab = hit.sectionIndex) }
            }
        }
    }
}

fun formatDim(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else {
        val s = value.toString()
        if (s.endsWith("0")) s.dropLast(1) else s
    }
}
