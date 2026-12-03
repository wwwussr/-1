package com.example.data.catalog

import kotlin.math.PI
import kotlin.math.roundToInt

data class MetalDrillingGuide(
    val id: String,
    val metalName: String,
    val shortName: String,
    val drillType: String,
    val pointAngle: String,
    val coolant: String,
    val vcMinMMin: Double,
    val vcMaxMMin: Double,
    val drillTips: String,
) {
    fun rpmRangeFor(diameterMm: Double): Pair<Int, Int> {
        val minRpm = roundRpm((1000.0 * vcMinMMin) / (PI * diameterMm))
        val maxRpm = roundRpm((1000.0 * vcMaxMMin) / (PI * diameterMm))
        return minRpm to maxRpm
    }

    private fun roundRpm(raw: Double): Int {
        return when {
            raw >= 1000.0 -> ((raw / 50.0).roundToInt() * 50).coerceAtLeast(100)
            raw >= 300.0 -> ((raw / 25.0).roundToInt() * 25).coerceAtLeast(100)
            else -> ((raw / 10.0).roundToInt() * 10).coerceAtLeast(60)
        }
    }
}

object MetalDrillingCatalog {

    val standardDrillDiametersMm: List<Double> = listOf(2.0, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0, 12.0, 14.0, 16.0)
    val matrixColumnsMm: List<Double> = listOf(3.0, 4.0, 5.0, 6.0, 8.0, 10.0, 12.0, 16.0)

    val metalGuides: List<MetalDrillingGuide> = listOf(
        MetalDrillingGuide(
            id = "drill_st3",
            metalName = "Мягкая сталь (Ст3, Ст20, уголок, лист)",
            shortName = "Ст3 / Ст20",
            drillType = "Р6М5 / HSS-G (белое, шлифов.)",
            pointAngle = "118°",
            coolant = "Эмульсия / масло / WD-40",
            vcMinMMin = 18.0,
            vcMaxMMin = 26.0,
            drillTips = "Для тонкого листа до 3 мм лучше ступенчатое сверло (не рвёт край). Для отверстий > Ø10 мм в ручной дрели сначала пройдите Ø4–5 мм.",
        ),
        MetalDrillingGuide(
            id = "drill_st45",
            metalName = "Углеродистая и легир. сталь (Сталь 45, 40Х)",
            shortName = "Сталь 45 / 40Х",
            drillType = "HSS-TiN (золотистое) или HSS-Co 5% (Р6М5К5)",
            pointAngle = "118°–135°",
            coolant = "Масло / СОЖ / олеиновая к-та",
            vcMinMMin = 13.0,
            vcMaxMMin = 19.0,
            drillTips = "Не перегревайте кромку на 1-й скорости дрели. Чем больше диаметр, тем сильнее снижайте обороты и стабильнее давите.",
        ),
        MetalDrillingGuide(
            id = "drill_stainless",
            metalName = "Нержавейка (12Х18Н10Т, AISI 304)",
            shortName = "Нержавейка",
            drillType = "Только кобальт HSS-Co 5% / 8% (M35 / M42)",
            pointAngle = "135° (крест. подточка)",
            coolant = "Обязательно: масло / СОЖ / паста",
            vcMinMMin = 7.0,
            vcMaxMMin = 11.0,
            drillTips = "Самые низкие обороты! Нельзя «гладить» без подачи — металл мгновенно наклёпывается и сажает сверло. Сверлите короткими заходами с охлаждением.",
        ),
        MetalDrillingGuide(
            id = "drill_cast_iron",
            metalName = "Чугун серый и ВЧ (СЧ20, тормозные диски)",
            shortName = "Чугун СЧ20",
            drillType = "Р6М5 / HSS-G или тв. сплав ВК8",
            pointAngle = "118°",
            coolant = "НАСУХУЮ (без СОЖ!)",
            vcMinMMin = 14.0,
            vcMaxMMin = 20.0,
            drillTips = "СОЖ с графитовой пылью превращается в абразив — работайте насухую. На выходе уменьшите нажим, чтобы не выколоть кромку.",
        ),
        MetalDrillingGuide(
            id = "drill_aluminum",
            metalName = "Алюминий и дюраль (АД31, Д16Т, АМг)",
            shortName = "Алюминий / Д16Т",
            drillType = "HSS-G полированное (тип W, крутая спираль)",
            pointAngle = "118°–130°",
            coolant = "Керосин / спирт / WD-40 (от налипания)",
            vcMinMMin = 42.0,
            vcMaxMMin = 62.0,
            drillTips = "Высокие обороты и уверенный отвод стружки. Без смазки вязкий алюминий АД31 наваривается на ленточку сверла.",
        ),
        MetalDrillingGuide(
            id = "drill_brass_bronze",
            metalName = "Латунь и бронза (ЛС59-1, БрАЖ)",
            shortName = "Латунь / Бронза",
            drillType = "Р6М5 / HSS с притуплённой кромкой (угол 0°)",
            pointAngle = "118° (затыловка)",
            coolant = "Насухую или масло",
            vcMinMMin = 28.0,
            vcMaxMMin = 42.0,
            drillTips = "Стандартное острое сверло затягивает («вкручивает») в латунь при выходе. Слегка притупите переднюю грань кромки оселком.",
        ),
        MetalDrillingGuide(
            id = "drill_copper",
            metalName = "Медь (М1, шины, контакты)",
            shortName = "Медь М1",
            drillType = "HSS-G полированное (притупление кромки)",
            pointAngle = "100°–118°",
            coolant = "Мыльная эмульсия / масло",
            vcMinMMin = 22.0,
            vcMaxMMin = 32.0,
            drillTips = "Очень вязкая: сверлите на умеренных оборотах, часто выводите стружку и обязательно придерживайте деталь тисками (закусывает!).",
        ),
        MetalDrillingGuide(
            id = "drill_hardened_ti",
            metalName = "Закалённая сталь (45–55 HRC) / Титан / 65Г",
            shortName = "Закалка / Титан",
            drillType = "Твердосплав ВК6/ВК8 (HM) или HSS-Co 8%",
            pointAngle = "135°–140°",
            coolant = "Обильная СОЖ / масло (малые об.)",
            vcMinMMin = 5.0,
            vcMaxMMin = 9.0,
            drillTips = "Для ручной дрели используйте кобальт M42 только до 40 HRC (или перо по кафелю/ВК8 по калёной стали на 1-й скорости с жестким упором).",
        ),
    )
}
