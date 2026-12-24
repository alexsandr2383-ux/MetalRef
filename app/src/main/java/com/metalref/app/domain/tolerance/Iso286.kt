package com.metalref.app.domain.tolerance

import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Допуски и посадки гладких цилиндрических соединений по ISO 286-1 / ГОСТ 25346.
 * Допуск IT = k·i, i = 0,45·D^(1/3) + 0,001·D (мкм), D — средний геометрический
 * размер интервала.
 *
 * Поля валов: h, g, f, e, d (основное отклонение es), js, k, m, n, p (ei).
 * Поля отверстий: H, G, F, E, D (ei), JS, K, M, N, P (ES).
 * Для отверстий K, M, N (до IT8) и P (до IT7) учтено правило Δ = ITn − IT(n−1).
 * Значения округлены до 1 мкм (js/JS — до 0,5 мкм) и могут отличаться от табличных
 * ISO 286-2 / ГОСТ 25347 на 1–2 мкм.
 */
object Iso286 {

    data class FitResult(
        val holeItUm: Int,
        val shaftItUm: Int,
        val holeField: String,
        val shaftField: String,
        val holeMin: Double,
        val holeMax: Double,
        val shaftMin: Double,
        val shaftMax: Double,
        val minGap: Double,
        val maxGap: Double,
        val fitName: String,
    )

    val HOLE_FIELDS = listOf("H", "JS", "K", "M", "N", "P", "G", "F", "E", "D")
    val SHAFT_FIELDS = listOf("h", "js", "k", "m", "n", "p", "g", "f", "e", "d")

    /** Предпочтительные посадки ГОСТ 25347 / ISO 286-2: обозначение → поля и степени. */
    data class PreferredFit(val label: String, val hole: String, val holeGrade: Int, val shaft: String, val shaftGrade: Int)

    val PREFERRED_FITS = listOf(
        PreferredFit("H7/h6", "H", 7, "h", 6),
        PreferredFit("H7/g6", "H", 7, "g", 6),
        PreferredFit("H7/k6", "H", 7, "k", 6),
        PreferredFit("H7/n6", "H", 7, "n", 6),
        PreferredFit("H7/p6", "H", 7, "p", 6),
        PreferredFit("H8/f7", "H", 8, "f", 7),
        PreferredFit("H11/d11", "H", 11, "d", 11),
    )

    private fun sizeStepMean(d: Double): Double = when {
        d <= 3.0 -> sqrt(1.0 * 3.0)
        d <= 6.0 -> sqrt(3.0 * 6.0)
        d <= 10.0 -> sqrt(6.0 * 10.0)
        d <= 18.0 -> sqrt(10.0 * 18.0)
        d <= 30.0 -> sqrt(18.0 * 30.0)
        d <= 50.0 -> sqrt(30.0 * 50.0)
        d <= 80.0 -> sqrt(50.0 * 80.0)
        d <= 120.0 -> sqrt(80.0 * 120.0)
        d <= 180.0 -> sqrt(120.0 * 180.0)
        d <= 250.0 -> sqrt(180.0 * 250.0)
        d <= 315.0 -> sqrt(250.0 * 315.0)
        else -> sqrt(315.0 * 400.0)
    }

    fun itUm(d: Double, grade: Int): Int {
        val dm = sizeStepMean(d)
        val i = 0.45 * Math.cbrt(dm) + 0.001 * dm
        val k = when (grade) {
            4 -> 5.0
            5 -> 7.0; 6 -> 10.0; 7 -> 16.0; 8 -> 25.0; 9 -> 40.0
            10 -> 64.0; 11 -> 100.0; 12 -> 160.0; 13 -> 250.0
            else -> 10.0
        }
        return Math.round(i * k).toInt()
    }

    /** Основное отклонение es валов h, g, f, e, d (мкм). */
    fun shaftEsUm(d: Double, field: String): Int {
        val dm = sizeStepMean(d)
        return when (field) {
            "h" -> 0
            "g" -> -Math.round(2.5 * dm.pow(0.34)).toInt()
            "f" -> -Math.round(5.5 * dm.pow(0.41)).toInt()
            "e" -> -Math.round(11.0 * dm.pow(0.41)).toInt()
            "d" -> -Math.round(16.0 * dm.pow(0.44)).toInt()
            else -> 0
        }
    }

    /** Основное отклонение ei отверстий H, G, F, E, D (мкм). */
    fun holeEiUm(d: Double, field: String): Int {
        val dm = sizeStepMean(d)
        return when (field) {
            "H" -> 0
            "G" -> Math.round(2.5 * dm.pow(0.34)).toInt()
            "F" -> Math.round(5.5 * dm.pow(0.41)).toInt()
            "E" -> Math.round(11.0 * dm.pow(0.41)).toInt()
            "D" -> Math.round(16.0 * dm.pow(0.44)).toInt()
            else -> 0
        }
    }

    /** k: ei = +0,6·D^(1/3) для IT4–IT7; для остальных степеней ei = 0. */
    private fun kEiUm(d: Double, grade: Int): Int =
        if (grade in 4..7) Math.round(0.6 * sizeStepMean(d).pow(1.0 / 3.0)).toInt() else 0

    /** m: ei = +(IT7 − IT6). */
    private fun mEiUm(d: Double): Int = itUm(d, 7) - itUm(d, 6)

    /** n: ei = +5·D^0.34. */
    private fun nEiUm(d: Double): Int = Math.round(5.0 * sizeStepMean(d).pow(0.34)).toInt()

    /** p: ei = +IT7 + (0…5) мкм по интервалам размеров (значения ISO 286-2 / ГОСТ 25346). */
    private fun pEiUm(d: Double): Int = when {
        d <= 3.0 -> 6
        d <= 6.0 -> 12
        d <= 10.0 -> 15
        d <= 18.0 -> 18
        d <= 30.0 -> 22
        d <= 50.0 -> 26
        d <= 80.0 -> 32
        d <= 120.0 -> 37
        d <= 180.0 -> 43
        d <= 250.0 -> 50
        d <= 315.0 -> 56
        else -> 62
    }

    /** Верхнее отклонение ES отверстий K, M, N, P (мкм) с правилом Δ. */
    private fun holeEsUm(d: Double, field: String, grade: Int): Double {
        val delta = if (grade >= 2) itUm(d, grade) - itUm(d, grade - 1) else 0
        val special = d > 3.0 && when (field) {
            "K", "M", "N" -> grade <= 8
            "P" -> grade <= 7
            else -> false
        }
        val base = when (field) {
            "K" -> -kEiUm(d, grade)
            "M" -> -mEiUm(d)
            "N" -> -nEiUm(d)
            "P" -> -pEiUm(d)
            else -> 0
        }
        return (if (special) base + delta else base).toDouble()
    }

    fun calculate(
        d: Double, holeGrade: Int, shaftGrade: Int, holeField: String, shaftField: String
    ): FitResult {
        val holeItUm = itUm(d, holeGrade)
        val shaftItUm = itUm(d, shaftGrade)
        val holeMin: Double
        val holeMax: Double
        val shaftMin: Double
        val shaftMax: Double

        when (holeField) {
            "JS" -> {
                val half = holeItUm / 2000.0
                holeMin = d - half
                holeMax = d + half
            }
            "K", "M", "N", "P" -> {
                holeMax = d + holeEsUm(d, holeField, holeGrade) / 1000.0
                holeMin = holeMax - holeItUm / 1000.0
            }
            else -> {
                holeMin = d + holeEiUm(d, holeField) / 1000.0
                holeMax = holeMin + holeItUm / 1000.0
            }
        }

        when (shaftField) {
            "js" -> {
                val half = shaftItUm / 2000.0
                shaftMin = d - half
                shaftMax = d + half
            }
            "k" -> {
                shaftMin = d + kEiUm(d, shaftGrade) / 1000.0
                shaftMax = shaftMin + shaftItUm / 1000.0
            }
            "m" -> {
                shaftMin = d + mEiUm(d) / 1000.0
                shaftMax = shaftMin + shaftItUm / 1000.0
            }
            "n" -> {
                shaftMin = d + nEiUm(d) / 1000.0
                shaftMax = shaftMin + shaftItUm / 1000.0
            }
            "p" -> {
                shaftMin = d + pEiUm(d) / 1000.0
                shaftMax = shaftMin + shaftItUm / 1000.0
            }
            else -> {
                shaftMax = d + shaftEsUm(d, shaftField) / 1000.0
                shaftMin = shaftMax - shaftItUm / 1000.0
            }
        }

        val minGap = holeMin - shaftMax
        val maxGap = holeMax - shaftMin
        val fit = when {
            minGap >= 0 -> "Посадка с зазором"
            maxGap <= 0 -> "Посадка с натягом"
            else -> "Переходная посадка"
        }
        return FitResult(holeItUm, shaftItUm, holeField, shaftField, holeMin, holeMax, shaftMin, shaftMax, minGap, maxGap, fit)
    }
}
