package com.metalref.app.domain.calc

import kotlin.math.PI
import kotlin.math.sqrt

/**
 * Геометрический расчёт массы проката: площадь сечения (мм²) × длина (м) × плотность (г/см³).
 * Плотности — справочные номинальные значения для сталей и цветных металлов.
 */
object WeightCalculator {

    data class Shape(
        val key: String, val name: String,
        val labelA: String, val labelB: String?, val labelC: String? = null
    )

    data class Density(val name: String, val value: Double) // г/см³

    val SHAPES: List<Shape> = listOf(
        Shape("circle", "Круг", "Диаметр d, мм", null),
        Shape("square", "Квадрат", "Сторона a, мм", null),
        Shape("hex", "Шестигранник", "Размер под ключ a, мм", null),
        Shape("strip", "Полоса / лист", "Ширина a, мм", "Толщина b, мм"),
        Shape("pipe", "Труба круглая", "Наружный D, мм", "Стенка s, мм"),
        Shape("sqpipe", "Труба квадратная", "Сторона a, мм", "Стенка s, мм"),
        Shape("rectpipe", "Труба прямоуг.", "Высота a, мм", "Ширина b, мм", "Стенка s, мм"),
        Shape("angle", "Уголок", "Полка a, мм", "Толщина s, мм")
    )

    val DENSITIES: List<Density> = listOf(
        Density("Сталь", 7.85),
        Density("Нержавеющая сталь", 7.90),
        Density("Чугун", 7.20),
        Density("Алюминий", 2.70),
        Density("Латунь", 8.50),
        Density("Медь", 8.90),
        Density("Титан", 4.51)
    )

    /** Площадь сечения профиля, мм²; null при некорректных размерах */
    fun areaMm2(key: String, a: Double, b: Double, c: Double = 0.0): Double? = when (key) {
        "circle" -> if (a > 0) PI / 4.0 * a * a else null
        "square" -> if (a > 0) a * a else null
        "hex" -> if (a > 0) sqrt(3.0) / 2.0 * a * a else null
        "strip" -> if (a > 0 && b > 0) a * b else null
        "pipe" -> if (a > 2 * b && b > 0) PI / 4.0 * (a * a - (a - 2 * b) * (a - 2 * b)) else null
        "sqpipe" -> if (a > 2 * b && b > 0) a * a - (a - 2 * b) * (a - 2 * b) else null
        "rectpipe" -> if (a > 2 * c && b > 2 * c && c > 0)
            a * b - (a - 2 * c) * (b - 2 * c) else null
        "angle" -> if (a > b && b > 0) b * (2 * a - b) else null
        else -> null
    }

    /** Масса 1 м, кг */
    fun massPerMeterKg(areaMm2: Double, density: Double): Double = areaMm2 * density / 1000.0

    data class Result(
        val areaMm2: Double,
        val massPerMeterKg: Double,
        val massKg: Double,
        val weightN: Double,
        val totalKg: Double,
    )

    fun calculate(key: String, a: Double, b: Double, c: Double, density: Double, lengthM: Double, qty: Int): Result? {
        val area = areaMm2(key, a, b, c) ?: return null
        val m1 = massPerMeterKg(area, density)
        val mass = m1 * lengthM
        return Result(area, m1, mass, mass * 9.80665, mass * qty.coerceAtLeast(1))
    }

    /** Сортамент: двутавры ГОСТ 8239-89, масса 1 м (кг/м) */
    val IBEAMS: Map<String, Double> = linkedMapOf(
        "10" to 9.46, "12" to 11.5, "14" to 13.7, "16" to 15.9, "18" to 18.4,
        "20" to 21.0, "22" to 24.0, "24" to 27.3, "27" to 31.5, "30" to 36.5,
        "33" to 42.2, "36" to 48.6, "40" to 57.0, "45" to 66.5, "50" to 78.5,
        "55" to 92.6, "60" to 108.0
    )

    /** Сортамент: швеллеры ГОСТ 8240-97 (серия П), масса 1 м (кг/м) */
    val CHANNELS: Map<String, Double> = linkedMapOf(
        "5У" to 4.84, "8П" to 7.05, "10П" to 8.59, "12П" to 10.4, "14П" to 12.3,
        "16П" to 14.2, "18П" to 16.3, "20П" to 18.4, "22П" to 21.0, "24П" to 24.0,
        "27П" to 25.8, "30П" to 30.6, "36П" to 37.9, "40П" to 48.3
    )

    /** Сортамент: уголок равнополочный ГОСТ 8509-93, масса 1 м (кг/м). */
    val ANGLES: Map<String, Double> = linkedMapOf(
        "25×3" to 1.12, "30×3" to 1.36, "40×4" to 2.42, "50×5" to 3.77,
        "63×5" to 4.81, "75×6" to 6.89, "100×8" to 12.25
    )

    /** Сортамент: труба стальная водогазопроводная ГОСТ 3262-75, масса 1 м (кг/м). */
    val PIPES: Map<String, Double> = linkedMapOf(
        "DN15×2.5" to 1.16, "DN15×3.2" to 1.43,
        "DN20×2.5" to 1.50, "DN20×3.2" to 1.86,
        "DN25×3.2" to 2.39, "DN25×4.0" to 2.91,
        "DN32×3.2" to 3.09, "DN32×4.0" to 3.78,
        "DN40×3.5" to 3.84, "DN40×4.0" to 4.34,
        "DN50×3.5" to 4.88, "DN50×4.0" to 5.52,
        "DN65×4.0" to 7.05, "DN80×4.0" to 8.34,
        "DN100×4.0" to 10.85
    )
}
