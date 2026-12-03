package com.example.data.catalog

import com.example.data.model.HardnessConversionRow
import com.example.data.model.KeywayRow
import com.example.data.model.ToleranceIntervalRow

object TolerancesAndWorkshopCatalog {

    val availableHoleFields: List<String> = listOf("H6", "H7", "H8", "H9", "H11", "JS7", "K7", "N7")
    val availableShaftFields: List<String> = listOf("f7", "g6", "h5", "h6", "h7", "h8", "h9", "js6", "k6", "m6", "n6", "p6")

    // Отклонения в микрометрах (мкм): Pair(Верхнее ES/es, Нижнее EI/ei) по ГОСТ 25347 / ISO 286
    val toleranceIntervals: List<ToleranceIntervalRow> = listOf(
        ToleranceIntervalRow(
            id = "tol_1_3", labelMm = "св. 1 до 3", minMm = 1.0, maxMm = 3.0,
            deviationsMicrons = mapOf(
                "H6" to (6 to 0), "H7" to (10 to 0), "H8" to (14 to 0), "H9" to (25 to 0), "H11" to (60 to 0),
                "JS7" to (5 to -5), "K7" to (0 to -10), "N7" to (-4 to -14),
                "f7" to (-6 to -16), "g6" to (-2 to -8), "h5" to (0 to -4), "h6" to (0 to -6), "h7" to (0 to -10), "h8" to (0 to -14), "h9" to (0 to -25),
                "js6" to (3 to -3), "k6" to (6 to 0), "m6" to (8 to 2), "n6" to (10 to 4), "p6" to (12 to 6)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_3_6", labelMm = "св. 3 до 6", minMm = 3.0, maxMm = 6.0,
            deviationsMicrons = mapOf(
                "H6" to (8 to 0), "H7" to (12 to 0), "H8" to (18 to 0), "H9" to (30 to 0), "H11" to (75 to 0),
                "JS7" to (6 to -6), "K7" to (3 to -9), "N7" to (-4 to -16),
                "f7" to (-10 to -22), "g6" to (-4 to -12), "h5" to (0 to -5), "h6" to (0 to -8), "h7" to (0 to -12), "h8" to (0 to -18), "h9" to (0 to -30),
                "js6" to (4 to -4), "k6" to (9 to 1), "m6" to (12 to 4), "n6" to (16 to 8), "p6" to (20 to 12)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_6_10", labelMm = "св. 6 до 10", minMm = 6.0, maxMm = 10.0,
            deviationsMicrons = mapOf(
                "H6" to (9 to 0), "H7" to (15 to 0), "H8" to (22 to 0), "H9" to (36 to 0), "H11" to (90 to 0),
                "JS7" to (7 to -7), "K7" to (5 to -10), "N7" to (-4 to -19),
                "f7" to (-13 to -28), "g6" to (-5 to -14), "h5" to (0 to -6), "h6" to (0 to -9), "h7" to (0 to -15), "h8" to (0 to -22), "h9" to (0 to -36),
                "js6" to (4 to -4), "k6" to (10 to 1), "m6" to (15 to 6), "n6" to (19 to 10), "p6" to (24 to 15)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_10_18", labelMm = "св. 10 до 18", minMm = 10.0, maxMm = 18.0,
            deviationsMicrons = mapOf(
                "H6" to (11 to 0), "H7" to (18 to 0), "H8" to (27 to 0), "H9" to (43 to 0), "H11" to (110 to 0),
                "JS7" to (9 to -9), "K7" to (6 to -12), "N7" to (-5 to -23),
                "f7" to (-16 to -34), "g6" to (-6 to -17), "h5" to (0 to -8), "h6" to (0 to -11), "h7" to (0 to -18), "h8" to (0 to -27), "h9" to (0 to -43),
                "js6" to (5 to -5), "k6" to (12 to 1), "m6" to (18 to 7), "n6" to (23 to 12), "p6" to (29 to 18)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_18_30", labelMm = "св. 18 до 30", minMm = 18.0, maxMm = 30.0,
            deviationsMicrons = mapOf(
                "H6" to (13 to 0), "H7" to (21 to 0), "H8" to (33 to 0), "H9" to (52 to 0), "H11" to (130 to 0),
                "JS7" to (10 to -10), "K7" to (6 to -15), "N7" to (-7 to -28),
                "f7" to (-20 to -41), "g6" to (-7 to -20), "h5" to (0 to -9), "h6" to (0 to -13), "h7" to (0 to -21), "h8" to (0 to -33), "h9" to (0 to -52),
                "js6" to (6 to -6), "k6" to (15 to 2), "m6" to (21 to 8), "n6" to (28 to 15), "p6" to (35 to 22)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_30_50", labelMm = "св. 30 до 50", minMm = 30.0, maxMm = 50.0,
            deviationsMicrons = mapOf(
                "H6" to (16 to 0), "H7" to (25 to 0), "H8" to (39 to 0), "H9" to (62 to 0), "H11" to (160 to 0),
                "JS7" to (12 to -12), "K7" to (7 to -18), "N7" to (-8 to -33),
                "f7" to (-25 to -50), "g6" to (-9 to -25), "h5" to (0 to -11), "h6" to (0 to -16), "h7" to (0 to -25), "h8" to (0 to -39), "h9" to (0 to -62),
                "js6" to (8 to -8), "k6" to (18 to 2), "m6" to (25 to 9), "n6" to (33 to 17), "p6" to (42 to 26)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_50_80", labelMm = "св. 50 до 80", minMm = 50.0, maxMm = 80.0,
            deviationsMicrons = mapOf(
                "H6" to (19 to 0), "H7" to (30 to 0), "H8" to (46 to 0), "H9" to (74 to 0), "H11" to (190 to 0),
                "JS7" to (15 to -15), "K7" to (9 to -21), "N7" to (-9 to -39),
                "f7" to (-30 to -60), "g6" to (-10 to -29), "h5" to (0 to -13), "h6" to (0 to -19), "h7" to (0 to -30), "h8" to (0 to -46), "h9" to (0 to -74),
                "js6" to (9 to -9), "k6" to (21 to 2), "m6" to (30 to 11), "n6" to (39 to 20), "p6" to (51 to 32)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_80_120", labelMm = "св. 80 до 120", minMm = 80.0, maxMm = 120.0,
            deviationsMicrons = mapOf(
                "H6" to (22 to 0), "H7" to (35 to 0), "H8" to (54 to 0), "H9" to (87 to 0), "H11" to (220 to 0),
                "JS7" to (17 to -17), "K7" to (10 to -25), "N7" to (-10 to -45),
                "f7" to (-36 to -71), "g6" to (-12 to -34), "h5" to (0 to -15), "h6" to (0 to -22), "h7" to (0 to -35), "h8" to (0 to -54), "h9" to (0 to -87),
                "js6" to (11 to -11), "k6" to (25 to 3), "m6" to (35 to 13), "n6" to (45 to 23), "p6" to (59 to 37)
            )
        ),
        ToleranceIntervalRow(
            id = "tol_120_180", labelMm = "св. 120 до 180", minMm = 120.0, maxMm = 180.0,
            deviationsMicrons = mapOf(
                "H6" to (25 to 0), "H7" to (40 to 0), "H8" to (63 to 0), "H9" to (100 to 0), "H11" to (250 to 0),
                "JS7" to (20 to -20), "K7" to (12 to -28), "N7" to (-12 to -52),
                "f7" to (-43 to -83), "g6" to (-14 to -39), "h5" to (0 to -18), "h6" to (0 to -25), "h7" to (0 to -40), "h8" to (0 to -63), "h9" to (0 to -100),
                "js6" to (12 to -12), "k6" to (28 to 3), "m6" to (40 to 15), "n6" to (52 to 27), "p6" to (68 to 43)
            )
        ),
    )

    val fitRecommendations: List<Pair<String, String>> = listOf(
        "H7 / f7" to "Ходовая посадка: направляющие втулки, вращение при лёгком нагреве",
        "H7 / g6" to "Посадка скольжения: точное центрирование без люфта, легко разбирается вручную",
        "H7 / h6" to "Плотное скольжение: сменные шестерни, фланцы, посадка со смазкой",
        "H7 / js6" to "Переходная малонатянутая: шкивы, муфты, посадка под лёгкий молоток",
        "H7 / k6" to "Переходная средняя: внутреннее кольцо подшипника при средней нагрузке",
        "H7 / m6" to "Переходная плотная: шестерни, муфты, фиксация от проворота шпонкой",
        "H7 / n6" to "Переходная с натягом: зубчатые венцы, сильная фиксация прессом",
        "H7 / p6" to "Легкопрессовая: неразъёмные втулки, запрессовка с нагревом или прессом",
        "H8 / h8" to "Широкая ходовая: крышки, проставки, обычные соединения",
    )

    // ГОСТ 23360-78 Шпонки призматические
    val keyways: List<KeywayRow> = listOf(
        KeywayRow("kw_6_8", "6 – 8", 2.0, 2.0, 1.2, 1.0),
        KeywayRow("kw_8_10", "8 – 10", 3.0, 3.0, 1.8, 1.4),
        KeywayRow("kw_10_12", "10 – 12", 4.0, 4.0, 2.5, 1.8),
        KeywayRow("kw_12_17", "12 – 17", 5.0, 5.0, 3.0, 2.3),
        KeywayRow("kw_17_22", "17 – 22", 6.0, 6.0, 3.5, 2.8),
        KeywayRow("kw_22_30", "22 – 30", 8.0, 7.0, 4.0, 3.3),
        KeywayRow("kw_30_38", "30 – 38", 10.0, 8.0, 5.0, 3.3),
        KeywayRow("kw_38_44", "38 – 44", 12.0, 8.0, 5.0, 3.3),
        KeywayRow("kw_44_50", "44 – 50", 14.0, 9.0, 5.5, 3.8),
        KeywayRow("kw_50_58", "50 – 58", 16.0, 10.0, 6.0, 4.3),
        KeywayRow("kw_58_65", "58 – 65", 18.0, 11.0, 7.0, 4.4),
        KeywayRow("kw_65_75", "65 – 75", 20.0, 12.0, 7.5, 4.9),
        KeywayRow("kw_75_85", "75 – 85", 22.0, 14.0, 9.0, 5.4),
        KeywayRow("kw_85_95", "85 – 95", 25.0, 14.0, 9.0, 5.4),
        KeywayRow("kw_95_110", "95 – 110", 28.0, 16.0, 10.0, 6.4),
    )

    val hardnessConversions: List<HardnessConversionRow> = listOf(
        HardnessConversionRow("— (15)", 200, 210, 675),
        HardnessConversionRow("20", 226, 238, 760),
        HardnessConversionRow("25", 253, 266, 850),
        HardnessConversionRow("30", 286, 302, 965),
        HardnessConversionRow("35", 327, 345, 1105),
        HardnessConversionRow("40", 371, 392, 1255),
        HardnessConversionRow("45", 421, 446, 1440),
        HardnessConversionRow("50", 481, 513, 1660),
        HardnessConversionRow("55", 560, 595, 1950),
        HardnessConversionRow("60", 654, 697, 2260),
        HardnessConversionRow("62", 688, 746, 2380),
        HardnessConversionRow("65", 739, 832, 2560),
    )
}
