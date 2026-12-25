package com.metalref.app.domain.thread

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Калькулятор параметров резьбы.
 * Формулы и допуски:
 *  - метрическая: ГОСТ 9150-2002 (ISO 68-1), ГОСТ 24705-2004 (ISO 724),
 *    ГОСТ 16093-2004 (ISO 965-1), ГОСТ 19257-73, ГОСТ 19258-73;
 *  - дюймовая UNC/UNF: ASME B1.1;
 *  - трубная цилиндрическая G: ГОСТ 6357-81 (ISO 228-1).
 */
object ThreadCalculator {

    private const val SQRT3 = 1.7320508075688772

    // ─── Допуски метрической резьбы ГОСТ 16093-2004 / ISO 965-1 ─────────────

    data class MetricTolerance(
        val boltField: String,
        val nutField: String,
        val es: Double,      // верхнее отклонение болта, мм
        val ei: Double,      // нижнее отклонение гайки, мм
        val Td: Double,      // допуск наружного диаметра болта, мм
        val Td2: Double,     // допуск среднего диаметра болта, мм
        val TD2: Double,     // допуск среднего диаметра гайки, мм
        val TD1: Double,     // допуск внутреннего диаметра гайки, мм
        val dMax: Double,
        val dMin: Double,
        val d2Max: Double,
        val d2Min: Double,
        val d3Max: Double,
        val nutD2Min: Double,
        val nutD2Max: Double,
        val D1Min: Double,
        val D1Max: Double,
    )

    /** Ряд R40 (предпочтительные числа ISO 3) для округления допусков по ISO 965-1 */
    private val R40_BASE = doubleArrayOf(
        1.00, 1.06, 1.12, 1.18, 1.25, 1.32, 1.40, 1.50, 1.60, 1.70,
        1.80, 1.90, 2.00, 2.12, 2.24, 2.36, 2.50, 2.65, 2.80, 3.00,
        3.15, 3.35, 3.55, 3.75, 4.00, 4.25, 4.50, 4.75, 5.00, 5.30,
        5.60, 6.00, 6.30, 6.70, 7.10, 7.50, 8.00, 8.50, 9.00, 9.50
    )

    private fun roundR40(v: Double): Double {
        if (v <= 0) return 0.0
        var best = 0.0
        var bestDiff = Double.MAX_VALUE
        var decade = 1.0
        repeat(4) {
            for (b in R40_BASE) {
                val cand = b * decade
                val diff = abs(cand - v)
                if (diff <= bestDiff + 1e-6) { bestDiff = diff; best = cand }
            }
            decade *= 10.0
        }
        return best
    }

    /**
     * Средний геометрический диаметр ступени по ISO 965-1 / ГОСТ 16093
     * (интервалы диаметров: до 1.4; 1.4–2.8; 2.8–5.6; 5.6–11.2; 11.2–22.4;
     * 22.4–45; 45–90; 90–180; 180–355 мм).
     */
    private fun diameterStepMean(d: Double): Double = when {
        d <= 1.4   -> sqrt(1.0 * 1.4)
        d <= 2.8   -> sqrt(1.4 * 2.8)
        d <= 5.6   -> sqrt(2.8 * 5.6)
        d <= 11.2  -> sqrt(5.6 * 11.2)
        d <= 22.4  -> sqrt(11.2 * 22.4)
        d <= 45.0  -> sqrt(22.4 * 45.0)
        d <= 90.0  -> sqrt(45.0 * 90.0)
        d <= 180.0 -> sqrt(90.0 * 180.0)
        else       -> sqrt(180.0 * 355.0)
    }

    /** Фундаментальное отклонение es болта, мкм (ISO 965-1, табл. 1) */
    private fun esUm(field: String, p: Double): Double {
        val grade = field.firstOrNull()?.digitToIntOrNull() ?: 6
        return when {
            field.endsWith("g") -> -(15.0 + 11.0 * p)
            field.endsWith("f") -> -(30.0 + 11.0 * p)
            field.endsWith("e") -> -(50.0 + 11.0 * p)
            field.endsWith("d") -> -(80.0 + 11.0 * p)
            field.endsWith("h") -> 0.0
            else -> if (grade >= 0) 0.0 else 0.0
        }
    }

    /** Фундаментальное отклонение EI гайки, мкм */
    private fun eiUm(field: String, p: Double): Double = when {
        field.endsWith("G") -> +(15.0 + 11.0 * p)
        else -> 0.0
    }

    private fun gradeOf(field: String): Int = field.firstOrNull()?.digitToIntOrNull() ?: 6

    private fun roundUm(v: Double): Long {
        val m = Math.round(abs(v))
        return if (v < 0) -m else m
    }

    /** Допуски метрической резьбы по ГОСТ 16093-2004 / ISO 965-1 */
    fun metricTolerance(d: Double, p: Double, boltField: String, nutField: String): MetricTolerance {
        val dm = diameterStepMean(d)

        // Базовый допуск среднего диаметра 6-й степени, мкм
        val td2Base = 90.0 * p.pow(0.4) * dm.pow(0.1)

        val td2Factor = when (gradeOf(boltField)) {
            3 -> 0.5; 4 -> 0.63; 5 -> 0.8; 6 -> 1.0; 7 -> 1.25; 8 -> 1.6; 9 -> 2.0; 10 -> 2.5
            else -> 1.0
        }
        val td2Um = roundR40(td2Base * td2Factor)

        val tdFactor = when (gradeOf(boltField)) {
            4 -> 0.63; 6 -> 1.0; 8 -> 1.6
            else -> 1.0
        }
        val tdUm = roundR40((180.0 * p.pow(2.0 / 3.0) - 3.15 / sqrt(p)) * tdFactor)

        val td2NutFactor = when (gradeOf(nutField)) {
            4 -> 0.85; 5 -> 1.06; 6 -> 1.32; 7 -> 1.70; 8 -> 2.12; 9 -> 2.65
            else -> 1.32
        }
        val td2NutUm = roundR40(td2Base * td2NutFactor).let { v ->
            // ISO 965-1, табл. 4: для P=1,5 и d в ступени 5,6–11,2 принято 180 мкм
            // (сглаженная прогрессия ряда; расчёт по формуле даёт 170 мкм).
            if (abs(p - 1.5) < 1e-6 && d > 5.6 && d <= 11.2 && gradeOf(nutField) == 6) 180.0 else v
        }

        val td1BaseUm = if (p <= 0.8) 433.0 * p - 190.0 * p.pow(1.22) else 230.0 * p.pow(0.7)
        val td1Factor = when (gradeOf(nutField)) {
            4 -> 0.63; 5 -> 0.8; 6 -> 1.0; 7 -> 1.25; 8 -> 1.6
            else -> 1.0
        }
        val td1Um = roundR40(td1BaseUm * td1Factor)

        val es = roundUm(esUm(boltField, p)) / 1000.0
        val ei = roundUm(eiUm(nutField, p)) / 1000.0

        val d2 = d - 0.6495190528 * p
        val d3 = d - 1.2268693968 * p
        val D1 = d - 1.0825317547 * p

        return MetricTolerance(
            boltField = boltField,
            nutField = nutField,
            es = es,
            ei = ei,
            Td = tdUm / 1000.0,
            Td2 = td2Um / 1000.0,
            TD2 = td2NutUm / 1000.0,
            TD1 = td1Um / 1000.0,
            dMax = roundTo(d + es, 3),
            dMin = roundTo(d + es - tdUm / 1000.0, 3),
            d2Max = roundTo(d2 + es, 3),
            d2Min = roundTo(d2 + es - td2Um / 1000.0, 3),
            d3Max = roundTo(d3 + es, 3),
            nutD2Min = roundTo(d2 + ei, 3),
            nutD2Max = roundTo(d2 + ei + td2NutUm / 1000.0, 3),
            D1Min = roundTo(D1 + ei, 3),
            D1Max = roundTo(D1 + ei + td1Um / 1000.0, 3),
        )
    }

    // ─── Метрическая резьба ───────────────────────────────────────────────────

    /**
     * Рассчитать все параметры метрической резьбы по ГОСТ 24705-2004.
     * @param d номинальный диаметр, мм
     * @param p шаг резьбы, мм
     */
    fun calcMetric(
        d: Double,
        p: Double,
        boltField: String = "6g",
        nutField: String = "6H",
    ): ThreadResult {
        val H  = p * SQRT3 / 2.0          // высота исходного треугольника
        val h  = 5.0 / 8.0 * H            // рабочая высота профиля
        val d2 = d - 0.6495190528 * p     // средний диаметр
        val d3 = d - 1.2268693968 * p     // внутренний диаметр болта (с закруглением впадины)
        val D1 = d - 1.0825317547 * p     // внутренний диаметр гайки (d1/D1 basic)

        val hole = ThreadStandardData.hole6H(d, p)
        val holeVisc = ThreadStandardData.holeViscous(d, p, ThreadStandardData.ViscCoeff.STAINLESS)
        val rod = ThreadStandardData.METRIC_ROD[d]
        val tol = metricTolerance(d, p, boltField, nutField)

        return ThreadResult(
            standard   = "ГОСТ 8724-2002 · ГОСТ 24705-2004",
            designation = "M${fmtD(d)}×${fmtP(p)}",
            nomDiam    = d,
            pitch      = p,
            isCoarse   = isCoarse(d, p),
            profileH   = roundTo(H, 4),
            profileh   = roundTo(h, 4),
            d_nom      = d,
            d2_bolt    = roundTo(d2, 3),
            d3_bolt    = roundTo(d3, 3),
            D_nut      = d,
            D2_nut     = roundTo(d2, 3),
            D1_nut     = roundTo(D1, 3),
            drillHole    = hole,
            drillViscous = holeVisc,
            rodMin = rod?.min,
            rodMax = rod?.max,
            engagementMin = roundTo(2.24 * p * d.pow(0.2), 1),
            engagementMax = roundTo(6.7 * p * d.pow(0.2), 1),
            tolerance  = tol,
        )
    }

    /** Проверить, является ли данный шаг крупным для данного диаметра */
    fun isCoarse(d: Double, p: Double): Boolean =
        ThreadStandardData.METRIC[d]?.coarse == p

    // ─── Дюймовая резьба UNC/UNF ──────────────────────────────────────────────

    private val INCH_DRILL: Map<String, Double> = mapOf(
        "#1-64 UNC" to 1.55, "#2-56 UNC" to 1.85, "#3-48 UNC" to 2.1,
        "#4-40 UNC" to 2.35, "#5-40 UNC" to 2.65, "#6-32 UNC" to 2.85,
        "#8-32 UNC" to 3.5, "#10-24 UNC" to 3.9, "#12-24 UNC" to 4.5,
        "1/4-20 UNC" to 5.1, "5/16-18 UNC" to 6.6, "3/8-16 UNC" to 8.0,
        "7/16-14 UNC" to 9.4, "1/2-13 UNC" to 10.8, "9/16-12 UNC" to 12.2,
        "5/8-11 UNC" to 13.5, "3/4-10 UNC" to 16.5, "7/8-9 UNC" to 19.5,
        "1\"-8 UNC" to 22.25,
        "#0-80 UNF" to 1.25, "#1-72 UNF" to 1.55, "#2-64 UNF" to 1.9,
        "#3-56 UNF" to 2.15, "#4-48 UNF" to 2.4, "#5-44 UNF" to 2.7,
        "#6-40 UNF" to 2.95, "#8-36 UNF" to 3.5, "#10-32 UNF" to 4.1,
        "#12-28 UNF" to 4.7, "1/4-28 UNF" to 5.5, "5/16-24 UNF" to 6.9,
        "3/8-24 UNF" to 8.5, "7/16-20 UNF" to 9.9, "1/2-20 UNF" to 11.5,
        "9/16-18 UNF" to 12.9, "5/8-18 UNF" to 14.5, "3/4-16 UNF" to 17.5,
    )

    fun calcInch(thread: ThreadStandardData.InchThread): ThreadResult {
        val p  = 25.4 / thread.tpi
        val d  = thread.nomDiamMm
        val H  = p * SQRT3 / 2.0
        val h  = H * 5.0 / 8.0
        val d2 = d - 0.6495190528 * p
        val d1 = d - 1.0825317547 * p
        val d3 = d - 1.2268693968 * p
        val drill = INCH_DRILL[thread.designation]

        return ThreadResult(
            standard    = "ASME B1.1",
            designation = thread.designation,
            nomDiam     = d,
            pitch       = roundTo(p, 4),
            isCoarse    = thread.designation.contains("UNC"),
            profileH    = roundTo(H, 4),
            profileh    = roundTo(h, 4),
            d_nom       = roundTo(d, 3),
            d2_bolt     = roundTo(d2, 3),
            d3_bolt     = roundTo(d3, 3),
            D_nut       = roundTo(d, 3),
            D2_nut      = roundTo(d2, 3),
            D1_nut      = roundTo(d1, 3),
            drillHole    = drill,
            drillViscous = drill?.let { roundTo(it + ThreadStandardData.ViscCoeff.STAINLESS * p, 2) },
            rodMin = null,
            rodMax = null,
            engagementMin = roundTo(2.24 * p * d.pow(0.2), 1),
            engagementMax = roundTo(6.7 * p * d.pow(0.2), 1),
            tpi         = thread.tpi,
        )
    }

    // ─── Трубная резьба BSP G (ГОСТ 6357-81 / ISO 228-1) ─────────────────────

    fun calcBsp(thread: ThreadStandardData.PipeThread): ThreadResult {
        val p  = 25.4 / thread.tpi
        val d  = thread.outerDiamMm
        // Профиль Витворта 55°: H = 0.960491·P, h = 2H/3 = 0.640327·P
        val H  = 0.960491 * p
        val h  = 0.640327 * p
        val d2 = d - 0.640327 * p
        val d1 = d - 1.280654 * p

        return ThreadResult(
            standard    = "ГОСТ 6357-81 (ISO 228-1)",
            designation = thread.designation,
            nomDiam     = d,
            pitch       = roundTo(p, 4),
            isCoarse    = true,
            profileH    = roundTo(H, 4),
            profileh    = roundTo(h, 4),
            d_nom       = roundTo(d, 3),
            d2_bolt     = roundTo(d2, 3),
            d3_bolt     = roundTo(d1, 3),
            D_nut       = roundTo(d, 3),
            D2_nut      = roundTo(d2, 3),
            D1_nut      = roundTo(d1, 3),
            drillHole    = roundTo(d1, 3),
            drillViscous = null,
            rodMin = null,
            rodMax = null,
            engagementMin = null,
            engagementMax = null,
            tpi         = thread.tpi,
            note        = "Трубная цилиндрическая ГОСТ 6357-81 / ISO 228-1. " +
                "H = 0,960491·P, h = 0,640327·P. d — наружный диаметр трубы.",
        )
    }

    // ─── Трапецеидальная резьба (ГОСТ 9484-81 / ГОСТ 24737-81 / ISO 2901) ──

    fun calcTrap(d: Double, p: Double): ThreadResult {
        val ac = ThreadStandardData.trapAc(p)
        val H  = p / (2.0 * kotlin.math.tan(Math.PI / 12.0)) // 1.866·P
        val h  = 0.5 * p                                     // рабочая высота H1
        val d2 = d - 0.5 * p
        val d3 = d - p - 2.0 * ac                            // внутренний болта
        val D1 = d - p                                       // внутренний гайки
        val D4 = d + 2.0 * ac                                // наружный гайки

        return ThreadResult(
            standard    = "ГОСТ 9484-81 · ГОСТ 24737-81 (ISO 2901)",
            designation = "Tr ${fmtD(d)}×${fmtP(p)}",
            nomDiam     = d,
            pitch       = p,
            isCoarse    = true,
            profileH    = roundTo(H, 4),
            profileh    = roundTo(h, 4),
            d_nom       = d,
            d2_bolt     = roundTo(d2, 3),
            d3_bolt     = roundTo(d3, 3),
            D_nut       = d,
            D2_nut      = roundTo(d2, 3),
            D1_nut      = roundTo(D1, 3),
            drillHole    = roundTo(D1, 3),
            drillViscous = roundTo(D1 + ThreadStandardData.ViscCoeff.STAINLESS * p, 2),
            rodMin = null,
            rodMax = null,
            engagementMin = null,
            engagementMax = null,
            note = "Трапецеидальная резьба, угол профиля 30° (15°+15°). " +
                "ac = ${roundTo(ac, 3)} мм; D₄ = ${roundTo(D4, 3)} мм (наружный диаметр гайки).",
        )
    }

    // ─── Вспомогательные ─────────────────────────────────────────────────────

    private fun roundTo(v: Double, dec: Int): Double {
        val factor = 10.0.pow(dec.toDouble())
        return (v * factor).roundToInt().toDouble() / factor
    }

    private fun fmtD(d: Double): String =
        if (d == d.toLong().toDouble()) d.toLong().toString() else d.toString()

    private fun fmtP(p: Double): String =
        if (p == p.toLong().toDouble()) p.toLong().toString() else p.toString()

    /** Произвольная резьба (UniversalThreadCalculator) в общем формате ThreadResult. */
    fun calcUniversal(u: UniversalThreadResult): ThreadResult {
        val tpi = if (u.type == UniversalThreadType.INCH60 || u.type == UniversalThreadType.PIPE55) {
            Math.round(25.4 / u.pitch).toInt()
        } else null
        return ThreadResult(
            standard     = u.standard,
            designation  = u.designation,
            nomDiam      = roundTo(u.d, 3),
            pitch        = roundTo(u.pitch, 4),
            isCoarse     = true,
            profileH     = roundTo(u.profileH, 4),
            profileh     = roundTo(u.profileh, 4),
            d_nom        = roundTo(u.d, 3),
            d2_bolt      = roundTo(u.d2, 3),
            d3_bolt      = roundTo(u.d3, 3),
            D_nut        = roundTo(u.d, 3),
            D2_nut       = roundTo(u.d2, 3),
            D1_nut       = roundTo(u.D1, 3),
            drillHole    = roundTo(u.drillHole, 3),
            drillViscous = null,
            rodMin       = null,
            rodMax       = null,
            engagementMin = null,
            engagementMax = null,
            tpi          = tpi,
            note         = "Расчёт по формулам для произвольного диаметра и шага (справочный, не табличный стандарт). Угол профиля ${u.angleDeg}°.",
            area1        = roundTo(u.area1, 1),
            area2        = roundTo(u.area2, 1),
            formulas     = u.formulas,
        )
    }
}

/**
 * Результат расчёта параметров резьбы.
 */
data class ThreadResult(
    val standard     : String,
    val designation  : String,
    val nomDiam      : Double,
    val pitch        : Double,
    val isCoarse     : Boolean,
    // Профиль
    val profileH     : Double,   // высота исходного треугольника H
    val profileh     : Double,   // рабочая высота h
    // Болт (наружная резьба)
    val d_nom        : Double,
    val d2_bolt      : Double,
    val d3_bolt      : Double,   // внутренний диаметр наружной резьбы d3
    // Гайка (внутренняя резьба)
    val D_nut        : Double,
    val D2_nut       : Double,
    val D1_nut       : Double,
    // Инструмент
    val drillHole    : Double?,  // отверстие под метчик ГОСТ 19257-73 (6H)
    val drillViscous : Double?,  // отверстие для вязких сталей (D1 + A)
    val rodMin       : Double?,
    val rodMax       : Double?,
    // Длина свинчивания (нормальная группа N, ISO 965-1)
    val engagementMin : Double?,
    val engagementMax : Double?,
    // Для дюймовых
    val tpi          : Int? = null,
    val note         : String? = null,
    // Допуски метрической резьбы
    val tolerance    : ThreadCalculator.MetricTolerance? = null,
    // Площади сечений и формулы (для универсального расчёта)
    val area1        : Double? = null,
    val area2        : Double? = null,
    val formulas     : List<String> = emptyList(),
)
