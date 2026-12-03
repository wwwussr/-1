package com.example.data.catalog

import com.example.data.model.FinePitchOption
import com.example.data.model.InchPipeThreadRow
import com.example.data.model.InchThreadStandard
import com.example.data.model.MetricThreadRow
import com.example.data.model.MorseTaperRow
import com.example.data.model.PipeLineSystem
import com.example.data.model.StandardDrillRow

object ThreadsAndDrillsCatalog {

    val metricThreads: List<MetricThreadRow> = listOf(
        MetricThreadRow("thread_m2", "M2", 2.0, 0.4, 1.6, 1.567, listOf(FinePitchOption(0.25, 1.75, 1.729)), 2.4, 2.2, 4.0, 1.5, 0.16, 0.37, 0.52, 0.63),
        MetricThreadRow("thread_m2_5", "M2.5", 2.5, 0.45, 2.05, 2.013, listOf(FinePitchOption(0.35, 2.15, 2.121)), 2.9, 2.7, 5.0, 2.0, 0.35, 0.77, 1.1, 1.3),
        MetricThreadRow("thread_m3", "M3", 3.0, 0.5, 2.5, 2.459, listOf(FinePitchOption(0.35, 2.65, 2.621)), 3.4, 3.2, 5.5, 2.5, 0.6, 1.3, 1.9, 2.3),
        MetricThreadRow("thread_m4", "M4", 4.0, 0.7, 3.3, 3.242, listOf(FinePitchOption(0.5, 3.5, 3.459)), 4.5, 4.3, 7.0, 3.0, 1.4, 3.0, 4.4, 5.1),
        MetricThreadRow("thread_m5", "M5", 5.0, 0.8, 4.2, 4.134, listOf(FinePitchOption(0.5, 4.5, 4.459)), 5.5, 5.3, 8.0, 4.0, 2.8, 5.9, 8.7, 10.2),
        MetricThreadRow("thread_m6", "M6", 6.0, 1.0, 5.0, 4.917, listOf(FinePitchOption(0.75, 5.25, 5.188), FinePitchOption(0.5, 5.5, 5.459)), 6.6, 6.4, 10.0, 5.0, 4.8, 10.1, 14.9, 17.4),
        MetricThreadRow("thread_m7", "M7", 7.0, 1.0, 6.0, 5.917, listOf(FinePitchOption(0.75, 6.25, 6.188)), 7.6, 7.4, 11.0, null, 8.0, 16.5, 24.0, 29.0),
        MetricThreadRow("thread_m8", "M8", 8.0, 1.25, 6.75, 6.647, listOf(FinePitchOption(1.0, 7.0, 6.917), FinePitchOption(0.75, 7.25, 7.188)), 9.0, 8.4, 13.0, 6.0, 11.7, 24.6, 36.1, 42.2),
        MetricThreadRow("thread_m10", "M10", 10.0, 1.5, 8.5, 8.376, listOf(FinePitchOption(1.25, 8.75, 8.647), FinePitchOption(1.0, 9.0, 8.917), FinePitchOption(0.75, 9.25, 9.188)), 11.0, 10.5, 17.0, 8.0, 23.0, 48.0, 71.0, 83.0),
        MetricThreadRow("thread_m12", "M12", 12.0, 1.75, 10.2, 10.106, listOf(FinePitchOption(1.5, 10.5, 10.376), FinePitchOption(1.25, 10.8, 10.647), FinePitchOption(1.0, 11.0, 10.917)), 13.5, 13.0, 19.0, 10.0, 40.0, 84.0, 123.0, 144.0),
        MetricThreadRow("thread_m14", "M14", 14.0, 2.0, 12.0, 11.835, listOf(FinePitchOption(1.5, 12.5, 12.376), FinePitchOption(1.25, 12.8, 12.647), FinePitchOption(1.0, 13.0, 12.917)), 15.5, 15.0, 22.0, 12.0, 64.0, 133.0, 195.0, 229.0),
        MetricThreadRow("thread_m16", "M16", 16.0, 2.0, 14.0, 13.835, listOf(FinePitchOption(1.5, 14.5, 14.376), FinePitchOption(1.0, 15.0, 14.917)), 17.5, 17.0, 24.0, 14.0, 99.0, 206.0, 302.0, 354.0),
        MetricThreadRow("thread_m18", "M18", 18.0, 2.5, 15.5, 15.294, listOf(FinePitchOption(2.0, 16.0, 15.835), FinePitchOption(1.5, 16.5, 16.376)), 20.0, 19.0, 27.0, 14.0, 137.0, 295.0, 421.0, 492.0),
        MetricThreadRow("thread_m20", "M20", 20.0, 2.5, 17.5, 17.294, listOf(FinePitchOption(2.0, 18.0, 17.835), FinePitchOption(1.5, 18.5, 18.376), FinePitchOption(1.0, 19.0, 18.917)), 22.0, 21.0, 30.0, 17.0, 195.0, 415.0, 592.0, 692.0),
        MetricThreadRow("thread_m22", "M22", 22.0, 2.5, 19.5, 19.294, listOf(FinePitchOption(2.0, 20.0, 19.835), FinePitchOption(1.5, 20.5, 20.376)), 24.0, 23.0, 32.0, 17.0, 266.0, 567.0, 807.0, 945.0),
        MetricThreadRow("thread_m24", "M24", 24.0, 3.0, 21.0, 20.752, listOf(FinePitchOption(2.0, 22.0, 21.835), FinePitchOption(1.5, 22.5, 22.376)), 26.0, 25.0, 36.0, 19.0, 336.0, 714.0, 1017.0, 1190.0),
        MetricThreadRow("thread_m27", "M27", 27.0, 3.0, 24.0, 23.752, listOf(FinePitchOption(2.0, 25.0, 24.835), FinePitchOption(1.5, 25.5, 25.376)), 30.0, 28.0, 41.0, 19.0, 493.0, 1050.0, 1496.0, 1750.0),
        MetricThreadRow("thread_m30", "M30", 30.0, 3.5, 26.5, 26.211, listOf(FinePitchOption(2.0, 28.0, 27.835), FinePitchOption(1.5, 28.5, 28.376)), 33.0, 31.0, 46.0, 22.0, 669.0, 1428.0, 2033.0, 2380.0),
        MetricThreadRow("thread_m33", "M33", 33.0, 3.5, 29.5, 29.211, listOf(FinePitchOption(2.0, 31.0, 30.835)), 36.0, 34.0, 50.0, 24.0, 910.0, 1928.0, 2747.0, 3214.0),
        MetricThreadRow("thread_m36", "M36", 36.0, 4.0, 32.0, 31.670, listOf(FinePitchOption(3.0, 33.0, 32.752), FinePitchOption(2.0, 34.0, 33.835), FinePitchOption(1.5, 34.5, 34.376)), 39.0, 37.0, 55.0, 27.0, 1170.0, 2482.0, 3535.0, 4136.0),
        MetricThreadRow("thread_m42", "M42", 42.0, 4.5, 37.5, 37.129, listOf(FinePitchOption(3.0, 39.0, 38.752), FinePitchOption(2.0, 40.0, 39.835)), 45.0, 43.0, 65.0, 32.0, 1870.0, 3980.0, 5670.0, 6630.0),
        MetricThreadRow("thread_m48", "M48", 48.0, 5.0, 43.0, 42.587, listOf(FinePitchOption(3.0, 45.0, 44.752), FinePitchOption(2.0, 46.0, 45.835)), 52.0, 50.0, 75.0, 36.0, 2820.0, 6000.0, 8550.0, 10000.0),
    )

    val inchPipeThreads: List<InchPipeThreadRow> = listOf(
        InchPipeThreadRow("pipe_g1_8", InchThreadStandard.PIPE_G, "G 1/8\"", 28, 0.907, 9.728, 8.566, 8.8, PipeLineSystem.AIR, "Ду 6 • Воздух: манометры, пневмораспределители, смазка"),
        InchPipeThreadRow("pipe_g1_4", InchThreadStandard.PIPE_G, "G 1/4\"", 19, 1.337, 13.157, 11.445, 11.8, PipeLineSystem.AIR, "Ду 8 • Основной стандарт воздуха: БРС, пистолеты, редукторы"),
        InchPipeThreadRow("pipe_g3_8", InchThreadStandard.PIPE_G, "G 3/8\"", 19, 1.337, 16.662, 14.950, 15.25, PipeLineSystem.BOTH, "Ду 10 • Воздух (гайковёрты, станки) и малые подводки воды"),
        InchPipeThreadRow("pipe_g1_2", InchThreadStandard.PIPE_G, "G 1/2\"", 14, 1.814, 20.955, 18.631, 19.0, PipeLineSystem.BOTH, "Ду 15 • Главный водопровод (краны, смесители) и цеховой воздух"),
        InchPipeThreadRow("pipe_g3_4", InchThreadStandard.PIPE_G, "G 3/4\"", 14, 1.814, 26.441, 24.117, 24.5, PipeLineSystem.BOTH, "Ду 20 • Водопровод (стояки, фильтры, СОЖ) и возд. ветки"),
        InchPipeThreadRow("pipe_g1", InchThreadStandard.PIPE_G, "G 1\"", 11, 2.309, 33.249, 30.291, 30.75, PipeLineSystem.BOTH, "Ду 25 • Водопровод/отопление (насосы) и магистраль воздуха"),
        InchPipeThreadRow("pipe_g1_1_4", InchThreadStandard.PIPE_G, "G 1 1/4\"", 11, 2.309, 41.910, 38.952, 39.5, PipeLineSystem.WATER, "Ду 32 • Водоснабжение, отопление, насосные станции"),
        InchPipeThreadRow("pipe_g1_1_2", InchThreadStandard.PIPE_G, "G 1 1/2\"", 11, 2.309, 47.803, 44.845, 45.25, PipeLineSystem.WATER, "Ду 40 • Магистральный водопровод, тепловые узлы"),
        InchPipeThreadRow("pipe_g2", InchThreadStandard.PIPE_G, "G 2\"", 11, 2.309, 59.614, 56.656, 57.0, PipeLineSystem.WATER, "Ду 50 • Крупные водяные коллекторы и стояки"),

        InchPipeThreadRow("unc_10_24", InchThreadStandard.UNC, "#10-24 UNC", 24, 1.058, 4.826, 3.680, 3.8, PipeLineSystem.FASTENER, "Приборостроение / оснастка США"),
        InchPipeThreadRow("unc_1_4", InchThreadStandard.UNC, "1/4\"-20 UNC", 20, 1.270, 6.350, 4.976, 5.1, PipeLineSystem.FASTENER, "Штативы, импортные станки"),
        InchPipeThreadRow("unc_5_16", InchThreadStandard.UNC, "5/16\"-18 UNC", 18, 1.411, 7.938, 6.411, 6.6, PipeLineSystem.FASTENER, "Корпусной крепёж"),
        InchPipeThreadRow("unc_3_8", InchThreadStandard.UNC, "3/8\"-16 UNC", 16, 1.588, 9.525, 7.805, 8.0, PipeLineSystem.FASTENER, "Силовой крепёж"),
        InchPipeThreadRow("unc_1_2", InchThreadStandard.UNC, "1/2\"-13 UNC", 13, 1.954, 12.700, 10.584, 10.8, PipeLineSystem.FASTENER, "Станочные прижимы / оснастка"),
        InchPipeThreadRow("unc_5_8", InchThreadStandard.UNC, "5/8\"-11 UNC", 11, 2.309, 15.875, 13.376, 13.5, PipeLineSystem.FASTENER, "Тяжёлые узлы"),
        InchPipeThreadRow("unc_3_4", InchThreadStandard.UNC, "3/4\"-10 UNC", 10, 2.540, 19.050, 16.301, 16.5, PipeLineSystem.FASTENER, "Тяжёлые узлы"),

        InchPipeThreadRow("unf_10_32", InchThreadStandard.UNF, "#10-32 UNF", 32, 0.794, 4.826, 3.967, 4.1, PipeLineSystem.FASTENER, "Точные механизмы / пневматика"),
        InchPipeThreadRow("unf_1_4", InchThreadStandard.UNF, "1/4\"-28 UNF", 28, 0.907, 6.350, 5.368, 5.5, PipeLineSystem.FASTENER, "Гидравлика / крепёж"),
        InchPipeThreadRow("unf_5_16", InchThreadStandard.UNF, "5/16\"-24 UNF", 24, 1.058, 7.938, 6.792, 6.9, PipeLineSystem.FASTENER, "Виброустойчивые соединения"),
        InchPipeThreadRow("unf_3_8", InchThreadStandard.UNF, "3/8\"-24 UNF", 24, 1.058, 9.525, 8.379, 8.5, PipeLineSystem.FASTENER, "Авто/гидрооборудование"),
        InchPipeThreadRow("unf_1_2", InchThreadStandard.UNF, "1/2\"-20 UNF", 20, 1.270, 12.700, 11.325, 11.5, PipeLineSystem.FASTENER, "Мелкий шаг гидравлика"),
    )

    val morseTapers: List<MorseTaperRow> = listOf(
        MorseTaperRow("km0", "КМ 0", 9.045, 6.400, 50.0, "1 : 19.212", "до 6.0 мм (центровки)"),
        MorseTaperRow("km1", "КМ 1", 12.065, 9.370, 53.5, "1 : 20.047", "6.0 – 14.0 мм"),
        MorseTaperRow("km2", "КМ 2", 17.780, 14.530, 64.0, "1 : 20.020", "14.25 – 23.0 мм"),
        MorseTaperRow("km3", "КМ 3", 23.825, 19.760, 81.0, "1 : 19.922", "23.25 – 31.75 мм"),
        MorseTaperRow("km4", "КМ 4", 31.267, 25.930, 102.5, "1 : 19.254", "32.0 – 50.0 мм"),
        MorseTaperRow("km5", "КМ 5", 44.399, 37.550, 129.5, "1 : 19.002", "51.0 – 76.0 мм"),
        MorseTaperRow("km6", "КМ 6", 63.348, 53.950, 182.0, "1 : 19.180", "свыше 76.0 мм"),
    )

    val standardDrills: List<StandardDrillRow> = listOf(
        StandardDrillRow(1.6, 43, 20, "Ц/Х", "Под резьбу M2"),
        StandardDrillRow(2.0, 49, 24, "Ц/Х", "Под заклёпку Ø2 / штифт"),
        StandardDrillRow(2.5, 57, 30, "Ц/Х", "Под резьбу M3"),
        StandardDrillRow(3.0, 61, 33, "Ц/Х", "Под штифт Ø3 / винт M3 (проход)"),
        StandardDrillRow(3.3, 65, 36, "Ц/Х", "Под резьбу M4"),
        StandardDrillRow(4.0, 75, 43, "Ц/Х", "Под штифт Ø4"),
        StandardDrillRow(4.2, 75, 43, "Ц/Х", "Под резьбу M5"),
        StandardDrillRow(5.0, 86, 52, "Ц/Х", "Под резьбу M6"),
        StandardDrillRow(5.5, 93, 57, "Ц/Х", "Под развёртку Ø5.6 / M6×0.5"),
        StandardDrillRow(6.0, 93, 57, "Ц/Х", "Под развёртку Ø6H7 / штифт Ø6"),
        StandardDrillRow(6.7, 101, 63, "Ц/Х", "Под резьбу M8 (сталь)"),
        StandardDrillRow(6.8, 109, 69, "Ц/Х", "Под резьбу M8 (ГОСТ 19257)"),
        StandardDrillRow(7.0, 109, 69, "Ц/Х", "Под M8×1.0"),
        StandardDrillRow(8.0, 117, 75, "Ц/Х", "Под штифт Ø8 / болт M8 (чисто)"),
        StandardDrillRow(8.5, 117, 75, "Ц/Х", "Под резьбу M10 (основная)"),
        StandardDrillRow(8.8, 125, 81, "Ц/Х", "Под резьбу M10×1.25 / G 1/8\""),
        StandardDrillRow(9.0, 125, 81, "Ц/Х", "Под резьбу M10×1.0"),
        StandardDrillRow(10.0, 133, 87, "Ц/Х", "Под штифт Ø10 / развёртку"),
        StandardDrillRow(10.2, 133, 87, "Ц/Х", "Под резьбу M12 (основная)"),
        StandardDrillRow(10.5, 133, 87, "Ц/Х", "Под M12×1.5 / проход M10"),
        StandardDrillRow(11.8, 142, 94, "Ц/Х", "Под трубную G 1/4\""),
        StandardDrillRow(12.0, 151, 101, "Ц/Х", "Под резьбу M14 (основная)"),
        StandardDrillRow(12.5, 151, 101, "Ц/Х", "Под резьбу M14×1.5"),
        StandardDrillRow(13.0, 151, 101, "Ц/Х", "Проход под болт M12"),
        StandardDrillRow(14.0, 160, 108, "Ц/Х / КМ1", "Под резьбу M16 (основная)"),
        StandardDrillRow(14.5, 212, 114, "КМ 2", "Под резьбу M16×1.5"),
        StandardDrillRow(15.25, 218, 120, "КМ 2", "Под трубную G 3/8\""),
        StandardDrillRow(16.0, 218, 120, "КМ 2", "Под развёртку Ø16H7"),
        StandardDrillRow(17.5, 228, 130, "КМ 2", "Под резьбу M20 (основная)"),
        StandardDrillRow(18.5, 233, 135, "КМ 2", "Под резьбу M20×1.5"),
        StandardDrillRow(19.0, 233, 135, "КМ 2", "Под трубную G 1/2\""),
        StandardDrillRow(20.0, 238, 140, "КМ 2", "Базовое отверстие Ø20"),
        StandardDrillRow(21.0, 243, 145, "КМ 2", "Под резьбу M24 (основная)"),
        StandardDrillRow(24.5, 281, 160, "КМ 3", "Под трубную G 3/4\""),
        StandardDrillRow(26.5, 291, 170, "КМ 3", "Под резьбу M30 (основная)"),
    )
}
