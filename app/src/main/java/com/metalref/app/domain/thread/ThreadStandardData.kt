package com.metalref.app.domain.thread

import kotlin.math.pow

/**
 * Справочные данные резьб:
 *  - метрическая: ГОСТ 8724-2002 (диаметры и шаги),
 *    ГОСТ 24705-2004 (основные размеры), ГОСТ 16093-2004 / ISO 965-1 (допуски),
 *    ГОСТ 19257-73 (отверстия под метрическую резьбу),
 *    ГОСТ 19258-73 (прутки под нарезание резьбы);
 *  - дюймовая UNC/UNF: ASME B1.1;
 *  - трубная цилиндрическая G: ГОСТ 6357-81 / ISO 228-1.
 *
 * Все размеры в мм.
 */
object ThreadStandardData {

    // ─── Метрическая резьба ГОСТ 8724-2002 ───────────────────────────────────
    data class MetricThread(
        val d: Double,
        val coarse: Double?,      // крупный шаг; null — только мелкие шаги
        val pitches: List<Double> // первый элемент — крупный, если он есть
    )

    val METRIC: Map<Double, MetricThread> = linkedMapOf(
        1.0   to MetricThread(1.0,   0.25, listOf(0.25, 0.2)),
        1.1   to MetricThread(1.1,   0.25, listOf(0.25, 0.2)),
        1.2   to MetricThread(1.2,   0.25, listOf(0.25, 0.2)),
        1.4   to MetricThread(1.4,   0.30, listOf(0.3, 0.2)),
        1.6   to MetricThread(1.6,   0.35, listOf(0.35, 0.2)),
        1.8   to MetricThread(1.8,   0.35, listOf(0.35, 0.2)),
        2.0   to MetricThread(2.0,   0.40, listOf(0.4, 0.25)),
        2.2   to MetricThread(2.2,   0.45, listOf(0.45, 0.25)),
        2.5   to MetricThread(2.5,   0.45, listOf(0.45, 0.35)),
        3.0   to MetricThread(3.0,   0.50, listOf(0.5, 0.35)),
        3.5   to MetricThread(3.5,   0.60, listOf(0.6, 0.35)),
        4.0   to MetricThread(4.0,   0.70, listOf(0.7, 0.5)),
        4.5   to MetricThread(4.5,   0.75, listOf(0.75, 0.5)),
        5.0   to MetricThread(5.0,   0.80, listOf(0.8, 0.5)),
        5.5   to MetricThread(5.5,   null, listOf(0.5)),
        6.0   to MetricThread(6.0,   1.00, listOf(1.0, 0.75, 0.5)),
        7.0   to MetricThread(7.0,   1.00, listOf(1.0, 0.75, 0.5)),
        8.0   to MetricThread(8.0,   1.25, listOf(1.25, 1.0, 0.75, 0.5)),
        9.0   to MetricThread(9.0,   1.25, listOf(1.25, 1.0, 0.75, 0.5)),
        10.0  to MetricThread(10.0,  1.50, listOf(1.5, 1.25, 1.0, 0.75, 0.5)),
        11.0  to MetricThread(11.0,  1.50, listOf(1.5, 1.0, 0.75, 0.5)),
        12.0  to MetricThread(12.0,  1.75, listOf(1.75, 1.5, 1.25, 1.0, 0.75, 0.5)),
        14.0  to MetricThread(14.0,  2.00, listOf(2.0, 1.5, 1.25, 1.0, 0.75, 0.5)),
        15.0  to MetricThread(15.0,  null, listOf(1.5, 1.0)),
        16.0  to MetricThread(16.0,  2.00, listOf(2.0, 1.5, 1.0, 0.75, 0.5)),
        17.0  to MetricThread(17.0,  null, listOf(1.5, 1.0)),
        18.0  to MetricThread(18.0,  2.50, listOf(2.5, 2.0, 1.5, 1.0, 0.75, 0.5)),
        20.0  to MetricThread(20.0,  2.50, listOf(2.5, 2.0, 1.5, 1.0, 0.75, 0.5)),
        22.0  to MetricThread(22.0,  2.50, listOf(2.5, 2.0, 1.5, 1.0, 0.75, 0.5)),
        24.0  to MetricThread(24.0,  3.00, listOf(3.0, 2.0, 1.5, 1.0, 0.75)),
        25.0  to MetricThread(25.0,  null, listOf(2.0, 1.5, 1.0)),
        27.0  to MetricThread(27.0,  3.00, listOf(3.0, 2.0, 1.5, 1.0, 0.75)),
        30.0  to MetricThread(30.0,  3.50, listOf(3.5, 3.0, 2.0, 1.5, 1.0, 0.75)),
        33.0  to MetricThread(33.0,  3.50, listOf(3.5, 3.0, 2.0, 1.5)),
        36.0  to MetricThread(36.0,  4.00, listOf(4.0, 3.0, 2.0, 1.5)),
        39.0  to MetricThread(39.0,  4.00, listOf(4.0, 3.0, 2.0, 1.5)),
        42.0  to MetricThread(42.0,  4.50, listOf(4.5, 4.0, 3.0, 2.0, 1.5)),
        45.0  to MetricThread(45.0,  4.50, listOf(4.5, 4.0, 3.0, 2.0, 1.5)),
        48.0  to MetricThread(48.0,  5.00, listOf(5.0, 4.0, 3.0, 2.0, 1.5)),
        50.0  to MetricThread(50.0,  5.00, listOf(5.0, 3.0, 2.0, 1.5)),
        52.0  to MetricThread(52.0,  5.00, listOf(5.0, 4.0, 3.0, 2.0, 1.5)),
        55.0  to MetricThread(55.0,  5.50, listOf(5.5, 4.0, 3.0, 2.0, 1.5)),
        56.0  to MetricThread(56.0,  5.50, listOf(5.5, 4.0, 3.0, 2.0, 1.5)),
        58.0  to MetricThread(58.0,  null, listOf(4.0, 3.0, 2.0, 1.5)),
        60.0  to MetricThread(60.0,  5.50, listOf(5.5, 4.0, 3.0, 2.0, 1.5)),
        62.0  to MetricThread(62.0,  null, listOf(4.0, 3.0, 2.0, 1.5)),
        64.0  to MetricThread(64.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0, 1.5)),
        65.0  to MetricThread(65.0,  null, listOf(4.0, 3.0, 2.0, 1.5)),
        68.0  to MetricThread(68.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0, 1.5)),
        70.0  to MetricThread(70.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0, 1.5)),
        72.0  to MetricThread(72.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0, 1.5)),
        75.0  to MetricThread(75.0,  null, listOf(4.0, 3.0, 2.0, 1.5)),
        76.0  to MetricThread(76.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0, 1.5)),
        78.0  to MetricThread(78.0,  null, listOf(4.0, 3.0, 2.0)),
        80.0  to MetricThread(80.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0, 1.5)),
        82.0  to MetricThread(82.0,  null, listOf(4.0, 3.0, 2.0)),
        85.0  to MetricThread(85.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0)),
        90.0  to MetricThread(90.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0)),
        95.0  to MetricThread(95.0,  6.00, listOf(6.0, 4.0, 3.0, 2.0)),
        100.0 to MetricThread(100.0, 6.00, listOf(6.0, 4.0, 3.0, 2.0)),
    )

    // ─── UNC (Unified National Coarse) ASME B1.1 ─────────────────────────────
    data class InchThread(
        val nomDiamInch: Double,
        val nomDiamMm: Double,
        val tpi: Int,
        val designation: String
    )

    val UNC: List<InchThread> = listOf(
        InchThread(0.073, 1.854, 64,  "#1-64 UNC"),
        InchThread(0.086, 2.184, 56,  "#2-56 UNC"),
        InchThread(0.099, 2.515, 48,  "#3-48 UNC"),
        InchThread(0.112, 2.845, 40,  "#4-40 UNC"),
        InchThread(0.125, 3.175, 40,  "#5-40 UNC"),
        InchThread(0.138, 3.505, 32,  "#6-32 UNC"),
        InchThread(0.164, 4.166, 32,  "#8-32 UNC"),
        InchThread(0.190, 4.826, 24,  "#10-24 UNC"),
        InchThread(0.216, 5.486, 24,  "#12-24 UNC"),
        InchThread(0.250, 6.350, 20,  "1/4-20 UNC"),
        InchThread(0.3125, 7.938, 18, "5/16-18 UNC"),
        InchThread(0.375, 9.525, 16,  "3/8-16 UNC"),
        InchThread(0.4375, 11.113, 14,"7/16-14 UNC"),
        InchThread(0.500, 12.700, 13, "1/2-13 UNC"),
        InchThread(0.5625, 14.288, 12,"9/16-12 UNC"),
        InchThread(0.625, 15.875, 11, "5/8-11 UNC"),
        InchThread(0.750, 19.050, 10, "3/4-10 UNC"),
        InchThread(0.875, 22.225, 9,  "7/8-9 UNC"),
        InchThread(1.000, 25.400, 8,  "1\"-8 UNC"),
        InchThread(1.125, 28.575, 7,  "1-1/8-7 UNC"),
        InchThread(1.250, 31.750, 7,  "1-1/4-7 UNC"),
        InchThread(1.500, 38.100, 6,  "1-1/2-6 UNC"),
    )

    val UNF: List<InchThread> = listOf(
        InchThread(0.060, 1.524, 80,  "#0-80 UNF"),
        InchThread(0.073, 1.854, 72,  "#1-72 UNF"),
        InchThread(0.086, 2.184, 64,  "#2-64 UNF"),
        InchThread(0.099, 2.515, 56,  "#3-56 UNF"),
        InchThread(0.112, 2.845, 48,  "#4-48 UNF"),
        InchThread(0.125, 3.175, 44,  "#5-44 UNF"),
        InchThread(0.138, 3.505, 40,  "#6-40 UNF"),
        InchThread(0.164, 4.166, 36,  "#8-36 UNF"),
        InchThread(0.190, 4.826, 32,  "#10-32 UNF"),
        InchThread(0.216, 5.486, 28,  "#12-28 UNF"),
        InchThread(0.250, 6.350, 28,  "1/4-28 UNF"),
        InchThread(0.3125, 7.938, 24, "5/16-24 UNF"),
        InchThread(0.375, 9.525, 24,  "3/8-24 UNF"),
        InchThread(0.4375, 11.113, 20,"7/16-20 UNF"),
        InchThread(0.500, 12.700, 20, "1/2-20 UNF"),
        InchThread(0.5625, 14.288, 18,"9/16-18 UNF"),
        InchThread(0.625, 15.875, 18, "5/8-18 UNF"),
        InchThread(0.750, 19.050, 16, "3/4-16 UNF"),
        InchThread(0.875, 22.225, 14, "7/8-14 UNF"),
        InchThread(1.000, 25.400, 12, "1\"-12 UNF"),
        InchThread(1.125, 28.575, 12, "1-1/8-12 UNF"),
        InchThread(1.250, 31.750, 12, "1-1/4-12 UNF"),
        InchThread(1.500, 38.100, 12, "1-1/2-12 UNF"),
    )

    // ─── Трубная цилиндрическая G (BSP) ГОСТ 6357-81 / ISO 228-1 ────────────
    data class PipeThread(
        val designation: String,
        val nomSizeInch: String,
        val outerDiamMm: Double,
        val tpi: Int
    )

    val BSP: List<PipeThread> = listOf(
        PipeThread("G 1/8",  "1/8",   9.728,  28),
        PipeThread("G 1/4",  "1/4",  13.157,  19),
        PipeThread("G 3/8",  "3/8",  16.662,  19),
        PipeThread("G 1/2",  "1/2",  20.955,  14),
        PipeThread("G 5/8",  "5/8",  22.911,  14),
        PipeThread("G 3/4",  "3/4",  26.441,  14),
        PipeThread("G 7/8",  "7/8",  30.201,  14),
        PipeThread("G 1",    "1",    33.249,  11),
        PipeThread("G 1-1/4","1-1/4",41.910,  11),
        PipeThread("G 1-1/2","1-1/2",47.803,  11),
        PipeThread("G 2",    "2",    59.614,  11),
        PipeThread("G 2-1/2","2-1/2",75.184,  11),
        PipeThread("G 3",    "3",    87.884,  11),
        PipeThread("G 4",    "4",   113.030,  11),
    )

    // ─── Отверстия под метрическую резьбу ГОСТ 19257-73 ─────────────────────
    // Номинальный диаметр отверстия для поля допуска 6H (табл. 1 — крупный шаг).
    // Для мелких шагов, отсутствующих в явной таблице, используется формула
    // D1 + 0.0325·P с округлением до 0.05 мм.
    private val HOLE_6H_COARSE: Map<Double, Double> = mapOf(
        1.0 to 0.75, 1.1 to 0.85, 1.2 to 0.95, 1.4 to 1.10,
        1.6 to 1.25, 1.8 to 1.45, 2.0 to 1.60, 2.2 to 1.75,
        2.5 to 2.05, 3.0 to 2.50, 3.5 to 2.90, 4.0 to 3.30,
        4.5 to 3.70, 5.0 to 4.20, 6.0 to 4.95, 7.0 to 5.95,
        8.0 to 6.70, 9.0 to 7.70, 10.0 to 8.43, 11.0 to 9.43,
        12.0 to 10.20, 14.0 to 11.90, 16.0 to 13.90, 18.0 to 15.35,
        20.0 to 17.35, 22.0 to 19.35, 24.0 to 20.85, 27.0 to 23.85,
        30.0 to 26.30, 33.0 to 29.30, 36.0 to 31.80, 39.0 to 34.80,
        42.0 to 37.25, 45.0 to 40.25, 48.0 to 42.70, 52.0 to 46.70,
        56.0 to 50.20, 60.0 to 54.20, 64.0 to 57.70, 68.0 to 61.70,
        72.0 to 65.70, 76.0 to 69.70, 80.0 to 73.70, 85.0 to 78.70,
        90.0 to 83.70, 95.0 to 88.70, 100.0 to 93.70
    )

    private val HOLE_6H_FINE: Map<Pair<Double, Double>, Double> = mapOf(
        (6.0 to 0.75) to 5.20,
        (8.0 to 1.0) to 6.95,
        (10.0 to 1.25) to 8.70,
        (10.0 to 1.0) to 8.95,
        (12.0 to 1.5) to 10.43,
        (14.0 to 1.5) to 12.43,
        (16.0 to 1.5) to 14.43,
        (18.0 to 2.0) to 15.90,
        (20.0 to 2.0) to 17.90,
        (24.0 to 2.0) to 21.90,
        (30.0 to 3.0) to 26.85,
        (30.0 to 2.0) to 27.90,
        (42.0 to 4.0) to 37.80,
        (48.0 to 4.0) to 43.80,
        (60.0 to 4.0) to 55.80,
        (70.0 to 6.0) to 63.70,
        (100.0 to 6.0) to 93.70
    )

    /** Подъём витка A по ГОСТ 19257-73 (Прил. 2): A = C·P */
    object ViscCoeff {
        const val ALUMINIUM = 0.080
        const val MAGNESIUM = 0.115
        const val BRASS = 0.073
        const val TITANIUM = 0.130
        const val HEAT_RESISTANT = 0.150
        const val STAINLESS = 0.170
    }

    /** Номинальный диаметр отверстия под метчик 6H по ГОСТ 19257-73 */
    fun hole6H(d: Double, p: Double): Double {
        val coarse = METRIC[d]?.coarse
        if (coarse != null && p == coarse) {
            HOLE_6H_COARSE[d]?.let { return it }
        }
        HOLE_6H_FINE[d to p]?.let { return it }
        val d1 = d - 1.0825317547 * p
        return roundTo(roundTo(d1 + 0.0325 * p, 2) / 0.05, 0) * 0.05
    }

    /** Диаметр отверстия для вязких материалов: D1 + A, A = C·P (ГОСТ 19257-73, Прил. 2) */
    fun holeViscous(d: Double, p: Double, c: Double): Double {
        val d1 = d - 1.0825317547 * p
        return roundTo(d1 + c * p, 2)
    }

    // ─── Прутки под нарезание метрической резьбы (ГОСТ 19258-73) ────────────
    data class RodData(val min: Double, val max: Double)

    val METRIC_ROD: Map<Double, RodData> = mapOf(
        1.0  to RodData(0.940, 0.970), 1.2  to RodData(1.140, 1.170),
        1.4  to RodData(1.330, 1.360), 1.6  to RodData(1.530, 1.560),
        1.8  to RodData(1.730, 1.760), 2.0  to RodData(1.920, 1.960),
        2.2  to RodData(2.120, 2.160), 2.5  to RodData(2.420, 2.460),
        3.0  to RodData(2.910, 2.955), 3.5  to RodData(3.400, 3.450),
        4.0  to RodData(3.880, 3.940), 4.5  to RodData(4.380, 4.440),
        5.0  to RodData(4.880, 4.940), 6.0  to RodData(5.820, 5.900),
        7.0  to RodData(6.820, 6.900), 8.0  to RodData(7.760, 7.870),
        9.0  to RodData(8.760, 8.870), 10.0 to RodData(9.732, 9.862),
        11.0 to RodData(10.732, 10.862), 12.0 to RodData(11.701, 11.843),
        14.0 to RodData(13.682, 13.840), 16.0 to RodData(15.682, 15.840),
        18.0 to RodData(17.623, 17.799), 20.0 to RodData(19.623, 19.799),
        22.0 to RodData(21.623, 21.799), 24.0 to RodData(23.577, 23.771),
        27.0 to RodData(26.577, 26.771), 30.0 to RodData(29.522, 29.738),
        33.0 to RodData(32.522, 32.738), 36.0 to RodData(35.459, 35.690),
        39.0 to RodData(38.459, 38.690), 42.0 to RodData(41.410, 41.655),
        45.0 to RodData(44.410, 44.655), 48.0 to RodData(47.355, 47.615),
        52.0 to RodData(51.355, 51.615), 56.0 to RodData(55.290, 55.565),
        60.0 to RodData(59.290, 59.565), 64.0 to RodData(63.230, 63.520),
        68.0 to RodData(67.230, 67.520), 72.0 to RodData(71.230, 71.520),
        76.0 to RodData(75.230, 75.520), 80.0 to RodData(79.230, 79.520)
    )

    // ─── Трапецеидальная резьба ГОСТ 9484-81 / ГОСТ 24737-81 / ISO 2901 ─────
    val TRAP: Map<Double, List<Double>> = linkedMapOf(
        10.0  to listOf(2.0, 1.5),
        12.0  to listOf(3.0, 2.0),
        14.0  to listOf(3.0, 2.0),
        16.0  to listOf(4.0, 2.0),
        18.0  to listOf(4.0, 2.0),
        20.0  to listOf(4.0, 2.0),
        22.0  to listOf(5.0, 3.0, 2.0),
        24.0  to listOf(5.0, 3.0, 2.0),
        26.0  to listOf(5.0, 3.0, 2.0),
        28.0  to listOf(5.0, 3.0, 2.0),
        30.0  to listOf(6.0, 3.0, 2.0),
        32.0  to listOf(6.0, 3.0, 2.0),
        36.0  to listOf(6.0, 3.0),
        40.0  to listOf(7.0, 3.0),
        44.0  to listOf(7.0, 3.0),
        48.0  to listOf(8.0, 3.0),
        52.0  to listOf(8.0, 3.0),
        55.0  to listOf(9.0, 3.0),
        60.0  to listOf(9.0, 3.0),
        65.0  to listOf(10.0, 4.0),
        70.0  to listOf(10.0, 4.0),
        75.0  to listOf(10.0, 4.0),
        80.0  to listOf(10.0, 4.0),
        90.0  to listOf(12.0, 4.0),
        100.0 to listOf(12.0, 4.0)
    )

    /** Зазор ac трапецеидальной резьбы, мм (ГОСТ 24737 / ISO 2901) */
    fun trapAc(p: Double): Double = when {
        p <= 1.5  -> 0.15
        p <= 5.0  -> 0.25
        p <= 12.0 -> 0.5
        else      -> 1.0
    }

    private fun roundTo(v: Double, dec: Int): Double {
        val f = 10.0.pow(dec)
        return Math.round(v * f) / f
    }
}
