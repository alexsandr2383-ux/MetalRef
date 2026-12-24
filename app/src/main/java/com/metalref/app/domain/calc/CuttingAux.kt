package com.metalref.app.domain.calc

import kotlin.math.PI
import kotlin.math.sqrt

/** Шероховатость при точении: теоретическая Ra ≈ f² / (8·r). */
object RoughnessCalculator {
    /** Ra в мкм при подаче f и радиусе при вершине r (мм). */
    fun raUm(feedMm: Double, radiusMm: Double): Double? =
        if (feedMm <= 0.0 || radiusMm <= 0.0) null
        else feedMm * feedMm / (8.0 * radiusMm) * 1000.0

    /** Максимальная подача (мм/об) для заданной Ra (мкм) при радиусе r (мм). */
    fun maxFeedMm(raUm: Double, radiusMm: Double): Double? =
        if (raUm <= 0.0 || radiusMm <= 0.0) null
        else sqrt(raUm / 1000.0 * 8.0 * radiusMm)

    /** Ориентировочная связь Rz ≈ 4·Ra. */
    fun rzUm(raUm: Double): Double = raUm * 4.0
}

/** Справочные режимы сверления, зенкерования и развёртывания (ориентировочные). */
object CuttingModesReference {

    data class MaterialMode(
        val material: String,
        val vcHss: String,
        val vcCarbide: String,
        val feedMm: String,
    )

    data class Operation(
        val key: String,
        val name: String,
        val allowance: String,
        val note: String,
        val rows: List<MaterialMode>,
    )

    private val STEEL = MaterialMode("Сталь", "20–35", "60–100", "0.10–0.30")
    private val SS = MaterialMode("Нержавеющая", "10–18", "30–50", "0.05–0.15")
    private val CAST = MaterialMode("Чугун", "18–30", "50–80", "0.10–0.35")
    private val AL = MaterialMode("Алюминий", "50–80", "150–300", "0.15–0.40")

    val OPERATIONS: List<Operation> = listOf(
        Operation(
            key = "drill",
            name = "Сверление",
            allowance = "Припуск — на глубину отверстия; диаметр сверла выбирают под резьбу/допуск.",
            note = "Сверление спиральными свёрлами с СОЖ; при D > 25 мм и больших L/b уменьшайте Vc и подачу на 20–30%.",
            rows = listOf(
                STEEL,
                SS,
                CAST,
                AL
            )
        ),
        Operation(
            key = "countersink",
            name = "Зенкерование",
            allowance = "Припуск на диаметр: 0.5–3.0 мм (за один проход).",
            note = "Зенкерование исправляет диаметр после сверления; торцы под головку — зенковка 90°/120° с Vc ниже в 1.5–2 раза.",
            rows = listOf(
                MaterialMode("Сталь", "15–25", "40–70", "0.30–0.60"),
                MaterialMode("Нержавеющая", "8–15", "25–40", "0.15–0.35"),
                MaterialMode("Чугун", "15–25", "35–60", "0.30–0.60"),
                MaterialMode("Алюминий", "40–70", "120–250", "0.30–0.80")
            )
        ),
        Operation(
            key = "ream",
            name = "Развёртывание",
            allowance = "Припуск на диаметр: черновое 0.2–0.5 мм, чистовое 0.05–0.15 мм.",
            note = "Развёртывание — чистовое повышение точности и шероховатости; обязателен обильный СОЖ, малая подача, не останавливать вращение при выводе.",
            rows = listOf(
                MaterialMode("Сталь", "5–10", "15–25", "0.40–1.20"),
                MaterialMode("Нержавеющая", "3–6", "10–15", "0.20–0.60"),
                MaterialMode("Чугун", "5–10", "12–20", "0.50–1.50"),
                MaterialMode("Алюминий", "15–25", "40–80", "0.50–1.50")
            )
        )
    )

    fun operation(key: String): Operation = OPERATIONS.firstOrNull { it.key == key } ?: OPERATIONS.first()

    /** Частота вращения шпинделя, об/мин: n = 1000·Vc/(π·D). */
    fun rpm(d: Double, vc: Double): Double? =
        if (d <= 0.0 || vc <= 0.0) null else 1000.0 * vc / (PI * d)

    /** Диапазон частот для строки вида "20–35" и диаметра D. */
    fun rpmRange(d: Double, vcRange: String): Pair<Double, Double>? {
        val nums = Regex("\\d+(?:[.,]\\d+)?").findAll(vcRange)
            .mapNotNull { it.value.replace(',', '.').toDoubleOrNull() }.toList()
        if (nums.isEmpty()) return null
        val lo = rpm(d, nums.first()) ?: return null
        val hi = rpm(d, nums.last()) ?: return null
        return lo to hi
    }
}
