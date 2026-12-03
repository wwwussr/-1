package com.example.data.model

data class FinePitchOption(
    val pitchMm: Double,
    val tapDrillMm: Double,
    val coreDiameterMm: Double,
)

data class MetricThreadRow(
    val id: String,
    val designation: String,
    val nominalDiameterMm: Double,
    val coarsePitchMm: Double,
    val coarseTapDrillMm: Double,
    val coarseCoreDiameterMm: Double,
    val finePitches: List<FinePitchOption>,
    val clearanceHoleNormalMm: Double,
    val clearanceHoleCloseMm: Double,
    val wrenchSizeGostMm: Double,
    val hexSocketMm: Double?,
    val torqueClass58Nm: Double,
    val torqueClass88Nm: Double,
    val torqueClass109Nm: Double,
    val torqueClass129Nm: Double,
)

enum class PipeLineSystem(val title: String) {
    AIR("Воздух (пневматика)"),
    WATER("Водопровод / отопление"),
    BOTH("Воздух и вода"),
    FASTENER("Крепёж (UNC/UNF)"),
}

data class InchPipeThreadRow(
    val id: String,
    val standard: InchThreadStandard,
    val designation: String,
    val threadsPerInch: Int,
    val pitchMm: Double,
    val outerDiameterMm: Double,
    val innerDiameterMm: Double,
    val tapDrillMm: Double,
    val lineSystem: PipeLineSystem,
    val notes: String,
)

enum class InchThreadStandard(val title: String) {
    PIPE_G("Трубная G (BSP)"),
    UNC("Дюймовая UNC"),
    UNF("Дюймовая UNF"),
}

data class MorseTaperRow(
    val id: String,
    val code: String,
    val bigEndMm: Double,
    val smallEndMm: Double,
    val coneLengthMm: Double,
    val taperRatio: String,
    val drillDiameterRange: String,
)

data class StandardDrillRow(
    val diameterMm: Double,
    val standardLengthMm: Int,
    val fluteLengthMm: Int,
    val shankType: String,
    val commonUse: String,
)

enum class BearingType(val title: String, val shortTitle: String) {
    RADIAL_BALL("Шариковый радиальный", "Шарик. рад."),
    ROLLER_CYLINDRICAL("Роликовый цилиндрический", "Ролик. цил."),
    TAPERED_ROLLER("Роликовый конический", "Конический"),
    THRUST_BALL("Шариковый упорный", "Упорный"),
    SELF_ALIGNING("Сферический самоустанавливающийся", "Сферич."),
}

enum class BearingSeries(val title: String, val subtitle: String) {
    SERIES_100("Серия 100 (60xx)", "Особо лёгкая"),
    SERIES_200("Серия 200 (62xx)", "Лёгкая"),
    SERIES_300("Серия 300 (63xx)", "Средняя"),
    SERIES_400("Серия 400 (64xx)", "Тяжёлая"),
    SERIES_7200("Серия 7200 (302xx)", "Коническая"),
    OTHER("Прочие серии", "Специальные"),
}

data class BearingRow(
    val id: String,
    val gostCode: String,
    val isoCode: String,
    val type: BearingType,
    val innerDiameterMm: Double,
    val outerDiameterMm: Double,
    val widthMm: Double,
    val dynamicLoadKn: Double,
    val staticLoadKn: Double,
    val maxRpmGrease: Int,
    val weightKg: Double,
    val variantsNote: String,
) {
    val series: BearingSeries
        get() = when {
            isoCode.startsWith("60") -> BearingSeries.SERIES_100
            isoCode.startsWith("62") -> BearingSeries.SERIES_200
            isoCode.startsWith("63") -> BearingSeries.SERIES_300
            isoCode.startsWith("64") -> BearingSeries.SERIES_400
            isoCode.startsWith("302") || isoCode.startsWith("303") || isoCode.startsWith("322") -> BearingSeries.SERIES_7200
            else -> BearingSeries.OTHER
        }
}

data class OilSealRow(
    val id: String,
    val shaftMm: Double,
    val housingMm: Double,
    val heightMm: Double,
    val gostDesignation: String,
    val dinDesignation: String,
    val matchingSeriesNote: String,
)

enum class MetalCategory(val title: String) {
    CARBON_STEEL("Углеродистые стали"),
    ALLOY_TOOL_STEEL("Легированные и инструмент."),
    STAINLESS_STEEL("Нержавеющие стали"),
    CAST_IRON("Чугуны"),
    ALUMINUM("Алюминиевые сплавы"),
    COPPER_BRASS_BRONZE("Медь, латунь, бронза"),
    TITANIUM("Титановые сплавы"),
}

data class MetalRow(
    val id: String,
    val gostGrade: String,
    val foreignEquivalents: String,
    val category: MetalCategory,
    val densityGcm3: Double,
    val hardness: String,
    val tensileStrengthMpa: String,
    val machinabilityPct: Int,
    val weldability: String,
    val cuttingSpeedMMin: String,
    val applications: String,
    val shopTips: String,
)

data class ToleranceIntervalRow(
    val id: String,
    val labelMm: String,
    val minMm: Double,
    val maxMm: Double,
    val deviationsMicrons: Map<String, Pair<Int, Int>>,
)

data class KeywayRow(
    val id: String,
    val shaftRangeMm: String,
    val widthB: Double,
    val heightH: Double,
    val shaftDepthT1: Double,
    val hubDepthT2: Double,
)

data class HardnessConversionRow(
    val hrc: String,
    val hb: Int,
    val hv: Int,
    val tensileMpa: Int,
)

enum class RolledProfileType(val title: String) {
    ROUND_BAR("Круг / Пруток"),
    SHEET("Лист / Полоса"),
    ROUND_PIPE("Труба круглая"),
    HEX_BAR("Шестигранник"),
    SQUARE_BAR("Квадрат"),
    SQUARE_TUBE("Труба профильная"),
}

data class GlobalSearchHit(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val sectionIndex: Int,
)

enum class MotorCompatibilityStatus(val title: String) {
    OPTIMAL("Штатный режим (100% мощности)"),
    DERATED("Допустимо с потерей мощности"),
    DANGER_OVERLOAD("ЗАПРЕЩЕНО: перенапряжение, сгорит!"),
}

enum class MotorConnectionMethod(val shortLabel: String, val fullLabel: String) {
    STAR("Звезда (Y)", "Соединение «Звезда» (Y)"),
    DELTA("Треугольник (Δ)", "Соединение «Треугольник» (Δ)"),
    STAR_DELTA("Пуск Y → Δ", "Плавный пуск «Звезда → Треугольник»"),
    CAPACITOR_DELTA("Δ + конденсатор", "В сеть 1~ 220 В («Треугольник» + Cр/Cп)"),
    SINGLE_PHASE("1~ (раб. + пуск.)", "Однофазная сеть (рабочая + пусковая)"),
    DAHLANDER("Даландер Δ / YY", "Переключение полюсов 2:1 (Δ низк. / YY высок.)"),
}

data class MotorConnectionCase(
    val id: String,
    val motorTitle: String,
    val nameplateVoltage: String,
    val gridTitle: String,
    val method: MotorConnectionMethod,
    val lineVoltageV: Int,
    val windingVoltageV: Int,
    val ratedWindingVoltageV: Int,
    val status: MotorCompatibilityStatus,
    val jumperPattern: String,
    val voltageExplanation: String,
    val workshopNotes: String,
)

