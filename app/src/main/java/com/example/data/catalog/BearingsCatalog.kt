package com.example.data.catalog

import com.example.data.model.BearingRow
import com.example.data.model.BearingSeries
import com.example.data.model.BearingType
import com.example.data.model.OilSealRow

data class ShaftBearingMatrixRow(
    val shaftMm: Double,
    val series100: BearingRow?,
    val series200: BearingRow?,
    val series300: BearingRow?,
    val series400: BearingRow?,
    val series7200: BearingRow?,
    val otherBearings: List<BearingRow>,
    val oilSeals: List<OilSealRow>,
)

object BearingsCatalog {

    val bearings: List<BearingRow> = listOf(
        // Серия 100 (ISO 6000) — лёгкая особо узкая
        BearingRow("brg_608", "18", "608", BearingType.RADIAL_BALL, 8.0, 22.0, 7.0, 3.45, 1.37, 34000, 0.012, "608-2RS (180018) / 608-ZZ (80018)"),
        BearingRow("brg_6000", "100", "6000", BearingType.RADIAL_BALL, 10.0, 26.0, 8.0, 4.75, 1.96, 28000, 0.019, "6000-2RS (180100) / 6000-ZZ (80100)"),
        BearingRow("brg_6001", "101", "6001", BearingType.RADIAL_BALL, 12.0, 28.0, 8.0, 5.40, 2.36, 26000, 0.022, "6001-2RS (180101) / 6001-ZZ (80101)"),
        BearingRow("brg_6002", "102", "6002", BearingType.RADIAL_BALL, 15.0, 32.0, 9.0, 5.85, 2.85, 22000, 0.030, "6002-2RS (180102) / 6002-ZZ (80102)"),
        BearingRow("brg_6003", "103", "6003", BearingType.RADIAL_BALL, 17.0, 35.0, 10.0, 6.37, 3.25, 20000, 0.039, "6003-2RS (180103) / 6003-ZZ (80103)"),
        BearingRow("brg_6004", "104", "6004", BearingType.RADIAL_BALL, 20.0, 42.0, 12.0, 9.95, 5.00, 17000, 0.069, "6004-2RS (180104) / 6004-ZZ (80104)"),
        BearingRow("brg_6005", "105", "6005", BearingType.RADIAL_BALL, 25.0, 47.0, 12.0, 11.9, 6.55, 15000, 0.080, "6005-2RS (180105) / 6005-ZZ (80105)"),
        BearingRow("brg_6006", "106", "6006", BearingType.RADIAL_BALL, 30.0, 55.0, 13.0, 13.8, 8.30, 13000, 0.116, "6006-2RS (180106) / 6006-ZZ (80106)"),
        BearingRow("brg_6007", "107", "6007", BearingType.RADIAL_BALL, 35.0, 62.0, 14.0, 16.8, 10.2, 11000, 0.155, "6007-2RS (180107) / 6007-ZZ (80107)"),
        BearingRow("brg_6008", "108", "6008", BearingType.RADIAL_BALL, 40.0, 68.0, 15.0, 17.8, 11.6, 10000, 0.190, "6008-2RS (180108) / 6008-ZZ (80108)"),
        BearingRow("brg_6009", "109", "6009", BearingType.RADIAL_BALL, 45.0, 75.0, 16.0, 22.1, 14.6, 9000, 0.245, "6009-2RS (180109) / 6009-ZZ (80109)"),
        BearingRow("brg_6010", "110", "6010", BearingType.RADIAL_BALL, 50.0, 80.0, 16.0, 22.9, 16.0, 8500, 0.260, "6010-2RS (180110) / 6010-ZZ (80110)"),
        BearingRow("brg_6012", "112", "6012", BearingType.RADIAL_BALL, 60.0, 95.0, 18.0, 30.7, 23.2, 7000, 0.415, "6012-2RS (180112) / 6012-ZZ (80112)"),

        // Серия 200 (ISO 6200) — лёгкая
        BearingRow("brg_6200", "200", "6200", BearingType.RADIAL_BALL, 10.0, 30.0, 9.0, 5.40, 2.36, 24000, 0.032, "6200-2RS (180200) / 6200-ZZ (80200)"),
        BearingRow("brg_6201", "201", "6201", BearingType.RADIAL_BALL, 12.0, 32.0, 10.0, 7.28, 3.10, 22000, 0.037, "6201-2RS (180201) / 6201-ZZ (80201)"),
        BearingRow("brg_6202", "202", "6202", BearingType.RADIAL_BALL, 15.0, 35.0, 11.0, 8.06, 3.75, 19000, 0.045, "6202-2RS (180202) / 6202-ZZ (80202)"),
        BearingRow("brg_6203", "203", "6203", BearingType.RADIAL_BALL, 17.0, 40.0, 12.0, 9.95, 4.75, 17000, 0.065, "6203-2RS (180203) / 6203-ZZ (80203)"),
        BearingRow("brg_6204", "204", "6204", BearingType.RADIAL_BALL, 20.0, 47.0, 14.0, 12.7, 6.55, 15000, 0.106, "6204-2RS (180204) / 6204-ZZ (80204)"),
        BearingRow("brg_6205", "205", "6205", BearingType.RADIAL_BALL, 25.0, 52.0, 15.0, 14.8, 7.80, 13000, 0.128, "6205-2RS (180205) / 6205-ZZ (80205)"),
        BearingRow("brg_6206", "206", "6206", BearingType.RADIAL_BALL, 30.0, 62.0, 16.0, 20.3, 11.2, 11000, 0.199, "6206-2RS (180206) / 6206-ZZ (80206)"),
        BearingRow("brg_6207", "207", "6207", BearingType.RADIAL_BALL, 35.0, 72.0, 17.0, 27.0, 15.3, 9500, 0.288, "6207-2RS (180207) / 6207-ZZ (80207)"),
        BearingRow("brg_6208", "208", "6208", BearingType.RADIAL_BALL, 40.0, 80.0, 18.0, 30.7, 19.0, 8500, 0.366, "6208-2RS (180208) / 6208-ZZ (80208)"),
        BearingRow("brg_6209", "209", "6209", BearingType.RADIAL_BALL, 45.0, 85.0, 19.0, 33.2, 21.6, 7500, 0.407, "6209-2RS (180209) / 6209-ZZ (80209)"),
        BearingRow("brg_6210", "210", "6210", BearingType.RADIAL_BALL, 50.0, 90.0, 20.0, 37.1, 23.2, 7000, 0.463, "6210-2RS (180210) / 6210-ZZ (80210)"),
        BearingRow("brg_6212", "212", "6212", BearingType.RADIAL_BALL, 60.0, 110.0, 22.0, 55.3, 36.0, 6000, 0.783, "6212-2RS (180212) / 6212-ZZ (80212)"),

        // Серия 300 (ISO 6300) — средняя
        BearingRow("brg_6300", "300", "6300", BearingType.RADIAL_BALL, 10.0, 35.0, 11.0, 8.52, 3.40, 20000, 0.053, "6300-2RS (180300) / 6300-ZZ (80300)"),
        BearingRow("brg_6301", "301", "6301", BearingType.RADIAL_BALL, 12.0, 37.0, 12.0, 10.1, 4.15, 19000, 0.060, "6301-2RS (180301) / 6301-ZZ (80301)"),
        BearingRow("brg_6302", "302", "6302", BearingType.RADIAL_BALL, 15.0, 42.0, 13.0, 11.9, 5.40, 17000, 0.082, "6302-2RS (180302) / 6302-ZZ (80302)"),
        BearingRow("brg_6303", "303", "6303", BearingType.RADIAL_BALL, 17.0, 47.0, 14.0, 14.3, 6.55, 15000, 0.115, "6303-2RS (180303) / 6303-ZZ (80303)"),
        BearingRow("brg_6304", "304", "6304", BearingType.RADIAL_BALL, 20.0, 52.0, 15.0, 16.8, 7.80, 13000, 0.144, "6304-2RS (180304) / 6304-ZZ (80304)"),
        BearingRow("brg_6305", "305", "6305", BearingType.RADIAL_BALL, 25.0, 62.0, 17.0, 23.4, 11.6, 11000, 0.232, "6305-2RS (180305) / 6305-ZZ (80305)"),
        BearingRow("brg_6306", "306", "6306", BearingType.RADIAL_BALL, 30.0, 72.0, 19.0, 29.6, 16.0, 9500, 0.346, "6306-2RS (180306) / 6306-ZZ (80306)"),
        BearingRow("brg_6307", "307", "6307", BearingType.RADIAL_BALL, 35.0, 80.0, 21.0, 35.1, 19.0, 8500, 0.457, "6307-2RS (180307) / 6307-ZZ (80307)"),
        BearingRow("brg_6308", "308", "6308", BearingType.RADIAL_BALL, 40.0, 90.0, 23.0, 42.3, 24.0, 7500, 0.633, "6308-2RS (180308) / 6308-ZZ (80308)"),
        BearingRow("brg_6309", "309", "6309", BearingType.RADIAL_BALL, 45.0, 100.0, 25.0, 55.3, 31.5, 6700, 0.833, "6309-2RS (180309) / 6309-ZZ (80309)"),
        BearingRow("brg_6310", "310", "6310", BearingType.RADIAL_BALL, 50.0, 110.0, 27.0, 65.0, 38.0, 6300, 1.070, "6310-2RS (180310) / 6310-ZZ (80310)"),
        BearingRow("brg_6312", "312", "6312", BearingType.RADIAL_BALL, 60.0, 130.0, 31.0, 85.2, 52.0, 5000, 1.700, "6312-2RS (180312) / 6312-ZZ (80312)"),

        // Серия 400 (ISO 6400) — тяжёлая
        BearingRow("brg_6404", "404", "6404", BearingType.RADIAL_BALL, 20.0, 72.0, 19.0, 30.7, 15.0, 10000, 0.400, "Тяжёлые редукторы и ударные нагрузки"),
        BearingRow("brg_6405", "405", "6405", BearingType.RADIAL_BALL, 25.0, 80.0, 21.0, 35.8, 19.3, 9000, 0.530, "Тяжёлая серия под вал Ø 25 мм"),
        BearingRow("brg_6406", "406", "6406", BearingType.RADIAL_BALL, 30.0, 90.0, 23.0, 43.6, 23.6, 8000, 0.735, "Тяжёлая серия под вал Ø 30 мм"),
        BearingRow("brg_6407", "407", "6407", BearingType.RADIAL_BALL, 35.0, 100.0, 25.0, 55.3, 31.0, 7000, 0.950, "Тяжёлая серия под вал Ø 35 мм"),
        BearingRow("brg_6408", "408", "6408", BearingType.RADIAL_BALL, 40.0, 110.0, 27.0, 63.7, 36.5, 6300, 1.230, "Тяжёлая серия под вал Ø 40 мм"),

        // Роликовые цилиндрические (NU / 32000)
        BearingRow("brg_nu204", "32204", "NU 204", BearingType.ROLLER_CYLINDRICAL, 20.0, 47.0, 14.0, 25.1, 22.0, 15000, 0.110, "Без борта на внутр. кольце (плавающая опора)"),
        BearingRow("brg_nu205", "32205", "NU 205", BearingType.ROLLER_CYLINDRICAL, 25.0, 52.0, 15.0, 28.6, 27.0, 13000, 0.130, "Высокая радиальная грузоподъёмность"),
        BearingRow("brg_nu206", "32206", "NU 206", BearingType.ROLLER_CYLINDRICAL, 30.0, 62.0, 16.0, 38.0, 36.5, 11000, 0.200, "Редукторы, шпиндельные узлы"),
        BearingRow("brg_nu305", "32305", "NU 305", BearingType.ROLLER_CYLINDRICAL, 25.0, 62.0, 17.0, 40.2, 36.5, 10000, 0.240, "Средняя серия, высокая жёсткость"),

        // Конические роликовые (7200 / 7300 / 7500)
        BearingRow("brg_30204", "7204", "30204", BearingType.TAPERED_ROLLER, 20.0, 47.0, 15.25, 27.5, 28.0, 11000, 0.120, "Комбинированная нагрузка (ступицы, конические пары)"),
        BearingRow("brg_30205", "7205", "30205", BearingType.TAPERED_ROLLER, 25.0, 52.0, 16.25, 30.8, 33.5, 9500, 0.150, "Монтажная высота T = 16.25 мм"),
        BearingRow("brg_30206", "7206", "30206", BearingType.TAPERED_ROLLER, 30.0, 62.0, 17.25, 40.2, 44.0, 8500, 0.230, "Монтажная высота T = 17.25 мм"),
        BearingRow("brg_30207", "7207", "30207", BearingType.TAPERED_ROLLER, 35.0, 72.0, 18.25, 51.2, 56.0, 7500, 0.330, "Монтажная высота T = 18.25 мм"),
        BearingRow("brg_30208", "7208", "30208", BearingType.TAPERED_ROLLER, 40.0, 80.0, 19.75, 61.6, 68.0, 6700, 0.420, "Монтажная высота T = 19.75 мм"),
        BearingRow("brg_30209", "7209", "30209", BearingType.TAPERED_ROLLER, 45.0, 85.0, 20.75, 68.2, 78.0, 6000, 0.480, "Монтажная высота T = 20.75 мм"),
        BearingRow("brg_30210", "7210", "30210", BearingType.TAPERED_ROLLER, 50.0, 90.0, 21.75, 76.5, 91.5, 5600, 0.540, "Монтажная высота T = 21.75 мм"),
        BearingRow("brg_30305", "7305", "30305", BearingType.TAPERED_ROLLER, 25.0, 62.0, 18.25, 45.7, 46.5, 8500, 0.260, "Усиленный угол контакта"),
        BearingRow("brg_32206", "7506", "32206", BearingType.TAPERED_ROLLER, 30.0, 62.0, 21.25, 50.1, 57.0, 8000, 0.290, "Широкая серия 7500"),

        // Упорные шариковые (8100 / 8200)
        BearingRow("brg_51104", "8104", "51104", BearingType.THRUST_BALL, 20.0, 35.0, 10.0, 15.1, 26.5, 6000, 0.040, "Только осевая нагрузка, разборный"),
        BearingRow("brg_51105", "8105", "51105", BearingType.THRUST_BALL, 25.0, 42.0, 11.0, 18.2, 35.5, 5300, 0.059, "Шпиндели сверлильных станков, винты"),
        BearingRow("brg_51106", "8106", "51106", BearingType.THRUST_BALL, 30.0, 47.0, 11.0, 19.0, 40.0, 4800, 0.068, "Только осевая нагрузка"),
        BearingRow("brg_51108", "8108", "51108", BearingType.THRUST_BALL, 40.0, 60.0, 13.0, 25.5, 60.0, 4000, 0.125, "Только осевая нагрузка"),

        // Сферические (1200 / 1500)
        BearingRow("brg_1204", "1204", "1204", BearingType.SELF_ALIGNING, 20.0, 47.0, 14.0, 12.7, 3.40, 15000, 0.120, "Допускает перекос вала до 2.5°"),
        BearingRow("brg_1205", "1205", "1205", BearingType.SELF_ALIGNING, 25.0, 52.0, 15.0, 14.3, 4.00, 13000, 0.140, "Длинные трансмиссионные валы"),
        BearingRow("brg_1206", "1206", "1206", BearingType.SELF_ALIGNING, 30.0, 62.0, 16.0, 15.6, 4.65, 11000, 0.220, "Самоустанавливающийся двухрядный"),
    )

    // Армированные манжеты (сальники) ГОСТ 8752-79 / DIN 3760 (TC с пыльником)
    val oilSeals: List<OilSealRow> = listOf(
        OilSealRow("seal_8_22_7", 8.0, 22.0, 7.0, "1.2-8×22-1", "TC 8×22×7", "В посадку подшипника 608 (Ø 22)"),
        OilSealRow("seal_10_22_7", 10.0, 22.0, 7.0, "1.2-10×22-1", "TC 10×22×7", "Компактный узел вала Ø 10"),
        OilSealRow("seal_10_26_7", 10.0, 26.0, 7.0, "1.2-10×26-1", "TC 10×26×7", "В посадку подшипника 6000 (Ø 26)"),
        OilSealRow("seal_10_30_7", 10.0, 30.0, 7.0, "1.2-10×30-1", "TC 10×30×7", "В посадку подшипника 6200 (Ø 30)"),

        OilSealRow("seal_12_22_7", 12.0, 22.0, 7.0, "1.2-12×22-1", "TC 12×22×7", "Компактный сальник вала Ø 12"),
        OilSealRow("seal_12_28_7", 12.0, 28.0, 7.0, "1.2-12×28-1", "TC 12×28×7", "В посадку подшипника 6001 (Ø 28)"),
        OilSealRow("seal_12_32_7", 12.0, 32.0, 7.0, "1.2-12×32-1", "TC 12×32×7", "В посадку подшипника 6201 (Ø 32)"),

        OilSealRow("seal_15_30_7", 15.0, 30.0, 7.0, "1.2-15×30-1", "TC 15×30×7", "Компактная крышка вала Ø 15"),
        OilSealRow("seal_15_32_7", 15.0, 32.0, 7.0, "1.2-15×32-1", "TC 15×32×7", "В посадку подшипника 6002 (Ø 32)"),
        OilSealRow("seal_15_35_7", 15.0, 35.0, 7.0, "1.2-15×35-1", "TC 15×35×7", "В посадку подшипника 6202 (Ø 35)"),
        OilSealRow("seal_15_42_7", 15.0, 42.0, 7.0, "1.2-15×42-1", "TC 15×42×7", "В посадку подшипника 6302 (Ø 42)"),

        OilSealRow("seal_17_35_7", 17.0, 35.0, 7.0, "1.2-17×35-1", "TC 17×35×7", "В посадку подшипника 6003 (Ø 35)"),
        OilSealRow("seal_17_40_7", 17.0, 40.0, 7.0, "1.2-17×40-1", "TC 17×40×7", "В посадку подшипника 6203 (Ø 40)"),
        OilSealRow("seal_17_47_7", 17.0, 47.0, 7.0, "1.2-17×47-1", "TC 17×47×7", "В посадку подшипника 6303 (Ø 47)"),

        OilSealRow("seal_20_35_7", 20.0, 35.0, 7.0, "1.2-20×35-1", "TC 20×35×7", "Компактный узел / помпа"),
        OilSealRow("seal_20_42_7", 20.0, 42.0, 7.0, "1.2-20×42-1", "TC 20×42×7", "В посадку подшипника 6004 (Ø 42)"),
        OilSealRow("seal_20_47_7", 20.0, 47.0, 7.0, "1.2-20×47-1", "TC 20×47×7", "В посадку 6204 / 30204 / NU 204 (Ø 47)"),
        OilSealRow("seal_20_52_7", 20.0, 52.0, 7.0, "1.2-20×52-1", "TC 20×52×7", "В посадку подшипника 6304 (Ø 52)"),

        OilSealRow("seal_25_42_7", 25.0, 42.0, 7.0, "1.2-25×42-1", "TC 25×42×7", "Компактный узел / втулка"),
        OilSealRow("seal_25_47_7", 25.0, 47.0, 7.0, "1.2-25×47-1", "TC 25×47×7", "В посадку подшипника 6005 (Ø 47)"),
        OilSealRow("seal_25_52_7", 25.0, 52.0, 7.0, "1.2-25×52-1", "TC 25×52×7", "В посадку 6205 / 30205 / NU 205 (Ø 52)"),
        OilSealRow("seal_25_62_8", 25.0, 62.0, 8.0, "1.2-25×62-1", "TC 25×62×8", "В посадку подшипника 6305 / 30305 (Ø 62)"),

        OilSealRow("seal_30_47_7", 30.0, 47.0, 7.0, "1.2-30×47-1", "TC 30×47×7", "Компактная крышка вала Ø 30"),
        OilSealRow("seal_30_55_7", 30.0, 55.0, 7.0, "1.2-30×55-1", "TC 30×55×7", "В посадку подшипника 6006 (Ø 55)"),
        OilSealRow("seal_30_62_7", 30.0, 62.0, 7.0, "1.2-30×62-1", "TC 30×62×7", "В посадку 6206 / 30206 / NU 206 (Ø 62)"),
        OilSealRow("seal_30_72_8", 30.0, 72.0, 8.0, "1.2-30×72-1", "TC 30×72×8", "В посадку подшипника 6306 (Ø 72)"),

        OilSealRow("seal_35_55_8", 35.0, 55.0, 8.0, "1.2-35×55-1", "TC 35×55×8", "Компактный узел вала Ø 35"),
        OilSealRow("seal_35_62_8", 35.0, 62.0, 8.0, "1.2-35×62-1", "TC 35×62×8", "В посадку подшипника 6007 (Ø 62)"),
        OilSealRow("seal_35_72_8", 35.0, 72.0, 8.0, "1.2-35×72-1", "TC 35×72×8", "В посадку 6207 / 30207 (Ø 72)"),
        OilSealRow("seal_35_80_10", 35.0, 80.0, 10.0, "1.2-35×80-1", "TC 35×80×10", "В посадку подшипника 6307 (Ø 80)"),

        OilSealRow("seal_40_62_8", 40.0, 62.0, 8.0, "1.2-40×62-1", "TC 40×62×8", "Компактный узел вала Ø 40"),
        OilSealRow("seal_40_68_8", 40.0, 68.0, 8.0, "1.2-40×68-1", "TC 40×68×8", "В посадку подшипника 6008 (Ø 68)"),
        OilSealRow("seal_40_80_10", 40.0, 80.0, 10.0, "1.2-40×80-1", "TC 40×80×10", "В посадку 6208 / 30208 (Ø 80)"),
        OilSealRow("seal_40_90_10", 40.0, 90.0, 10.0, "1.2-40×90-1", "TC 40×90×10", "В посадку подшипника 6308 (Ø 90)"),

        OilSealRow("seal_45_65_8", 45.0, 65.0, 8.0, "1.2-45×65-1", "TC 45×65×8", "Компактная крышка вала Ø 45"),
        OilSealRow("seal_45_75_8", 45.0, 75.0, 8.0, "1.2-45×75-1", "TC 45×75×8", "В посадку подшипника 6009 (Ø 75)"),
        OilSealRow("seal_45_85_10", 45.0, 85.0, 10.0, "1.2-45×85-1", "TC 45×85×10", "В посадку 6209 / 30209 (Ø 85)"),

        OilSealRow("seal_50_72_8", 50.0, 72.0, 8.0, "1.2-50×72-1", "TC 50×72×8", "Компактный узел вала Ø 50"),
        OilSealRow("seal_50_80_10", 50.0, 80.0, 10.0, "1.2-50×80-1", "TC 50×80×10", "В посадку подшипника 6010 (Ø 80)"),
        OilSealRow("seal_50_90_10", 50.0, 90.0, 10.0, "1.2-50×90-1", "TC 50×90×10", "В посадку 6210 / 30210 (Ø 90)"),
        OilSealRow("seal_50_110_12", 50.0, 110.0, 12.0, "1.2-50×110-1", "TC 50×110×12", "В посадку подшипника 6310 (Ø 110)"),

        OilSealRow("seal_60_85_10", 60.0, 85.0, 10.0, "1.2-60×85-1", "TC 60×85×10", "Компактный узел вала Ø 60"),
        OilSealRow("seal_60_95_10", 60.0, 95.0, 10.0, "1.2-60×95-1", "TC 60×95×10", "В посадку подшипника 6012 (Ø 95)"),
        OilSealRow("seal_60_110_12", 60.0, 110.0, 12.0, "1.2-60×110-1", "TC 60×110×12", "В посадку подшипника 6212 (Ø 110)"),
    )

    val shaftDiametersMm: List<Double> by lazy {
        bearings.map { it.innerDiameterMm }.distinct().sorted()
    }

    val shaftMatrixRows: List<ShaftBearingMatrixRow> by lazy {
        shaftDiametersMm.map { d ->
            val forShaft = bearings.filter { it.innerDiameterMm == d }
            val s100 = forShaft.find { it.series == BearingSeries.SERIES_100 }
            val s200 = forShaft.find { it.series == BearingSeries.SERIES_200 }
            val s300 = forShaft.find { it.series == BearingSeries.SERIES_300 }
            val s400 = forShaft.find { it.series == BearingSeries.SERIES_400 }
            val s7200 = forShaft.find { it.series == BearingSeries.SERIES_7200 && it.isoCode.startsWith("302") }
                ?: forShaft.find { it.series == BearingSeries.SERIES_7200 }
            val usedIds = setOfNotNull(s100?.id, s200?.id, s300?.id, s400?.id, s7200?.id)
            ShaftBearingMatrixRow(
                shaftMm = d,
                series100 = s100,
                series200 = s200,
                series300 = s300,
                series400 = s400,
                series7200 = s7200,
                otherBearings = forShaft.filter { it.id !in usedIds },
                oilSeals = oilSeals.filter { it.shaftMm == d }.sortedBy { it.housingMm },
            )
        }
    }

    fun matchingSealsForBearing(bearing: BearingRow): List<OilSealRow> {
        return oilSeals
            .filter { it.shaftMm == bearing.innerDiameterMm }
            .sortedByDescending { it.housingMm == bearing.outerDiameterMm }
    }
}
