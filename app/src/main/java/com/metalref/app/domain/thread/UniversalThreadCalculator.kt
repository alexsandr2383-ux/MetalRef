package com.metalref.app.domain.thread

import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.math.tan

/** Произвольная резьба: расчёт по формулам для любого диаметра и шага. */
enum class UniversalThreadType(val label: String, val angleDeg: Int) {
    METRIC60("Метрическая 60° (M)", 60),
    INCH60("Дюймовая UNC/UNF 60°", 60),
    PIPE55("Трубная Витворта 55° (G)", 55),
    TRAP30("Трапецеидальная 30° (Tr)", 30),
}

data class UniversalThreadResult(
    val type: UniversalThreadType,
    val designation: String,
    val standard: String,
    val d: Double,
    val pitch: Double,
    val angleDeg: Int,
    val profileH: Double,
    val profileh: Double,
    val d2: Double,
    val d3: Double,
    val D1: Double,
    val drillHole: Double,
    val rod: Double,
    val area1: Double,
    val area2: Double,
    val formulas: List<String>,
)

object UniversalThreadCalculator {

    private const val SQRT3 = 1.7320508075688772

    fun trapAc(p: Double): Double = when {
        p <= 1.5 -> 0.15
        p <= 5.0 -> 0.25
        p <= 12.0 -> 0.5
        else -> 1.0
    }

    fun calculate(type: UniversalThreadType, dMm: Double, pitchMm: Double): UniversalThreadResult? {
        if (!dMm.isFinite() || !pitchMm.isFinite() || dMm <= 0.0 || pitchMm <= 0.0) return null
        if (pitchMm >= dMm) return null
        val P = pitchMm
        val d = dMm
        val dInch = d / 25.4
        val tpi = 25.4 / P
        val H: Double
        val h: Double
        val d2: Double
        val d3: Double
        val D1: Double
        val drill: Double
        val standard: String
        val designation: String
        val formulas = mutableListOf<String>()

        when (type) {
            UniversalThreadType.METRIC60 -> {
                H = P * SQRT3 / 2.0
                h = 5.0 / 8.0 * H
                d2 = d - 0.6495190528 * P
                d3 = d - 1.2268693968 * P
                D1 = d - 1.0825317547 * P
                drill = D1
                standard = "ГОСТ 9150 / ISO 68-1 · ГОСТ 24705 / ISO 724"
                designation = "M${fmt(d)}×${fmt(P)}"
                formulas += "H = P·√3/2 = ${f4(H)} мм"
                formulas += "h = 5H/8 = ${f4(h)} мм"
                formulas += "d₂ = d − 0,649519·P = ${f4(d2)} мм"
                formulas += "d₃ = d − 1,226869·P = ${f4(d3)} мм"
                formulas += "D₁ = d₁ = d − 1,082532·P = ${f4(D1)} мм"
            }
            UniversalThreadType.INCH60 -> {
                H = P * SQRT3 / 2.0
                h = 5.0 / 8.0 * H
                d2 = d - 0.6495190528 * P
                d3 = d - 1.2268693968 * P
                D1 = d - 1.0825317547 * P
                drill = D1
                standard = "ASME B1.1 (профиль 60°)"
                designation = "${f4(dInch)}\" − ${f1(tpi)} TPI"
                formulas += "P = 25,4/TPI = ${f4(P)} мм (${f1(tpi)} TPI)"
                formulas += "H = P·√3/2 = ${f4(H)} мм"
                formulas += "h = 5H/8 = ${f4(h)} мм"
                formulas += "d₂ = d − 0,649519·P = ${f4(d2)} мм"
                formulas += "d₁ = d − 1,082532·P = ${f4(D1)} мм"
                formulas += "d₃ = d − 1,226869·P = ${f4(d3)} мм"
            }
            UniversalThreadType.PIPE55 -> {
                H = 0.960491 * P
                h = 0.640327 * P
                d2 = d - 0.640327 * P
                val d1 = d - 1.280654 * P
                d3 = d1
                D1 = d1
                drill = d1
                standard = "ГОСТ 6357-81 / ISO 228-1 (Витворт 55°)"
                designation = "G (d=${f2(d)} мм, ${f1(tpi)} TPI)"
                formulas += "H = 0,960491·P = ${f4(H)} мм"
                formulas += "h = 0,640327·P = ${f4(h)} мм"
                formulas += "d₂ = d − 0,640327·P = ${f4(d2)} мм"
                formulas += "d₁ = D₁ = d − 1,280654·P = ${f4(d1)} мм"
                formulas += "r = 0,137329·P = ${f4(0.137329 * P)} мм"
            }
            UniversalThreadType.TRAP30 -> {
                val ac = trapAc(P)
                H = P / (2.0 * tan(Math.PI / 12.0))
                h = 0.5 * P
                d2 = d - 0.5 * P
                d3 = d - P - 2.0 * ac
                D1 = d - P
                drill = D1
                standard = "ГОСТ 9484 / ISO 2901 (трапеция 30°)"
                designation = "Tr ${fmt(d)}×${fmt(P)}"
                formulas += "H = P/(2·tg15°) = ${f4(H)} мм"
                formulas += "h = H₁ = 0,5·P = ${f4(h)} мм"
                formulas += "d₂ = d − 0,5·P = ${f4(d2)} мм"
                formulas += "d₃ = d − P − 2·ac = ${f4(d3)} мм (ac = ${f3(ac)})"
                formulas += "D₁ = d − P = ${f4(D1)} мм"
            }
        }
        val area1 = PI * d3 * d3 / 4.0
        val area2 = PI * d2 * d2 / 4.0
        val rod = d - 0.05 * P
        return UniversalThreadResult(
            type = type,
            designation = designation,
            standard = standard,
            d = d,
            pitch = P,
            angleDeg = type.angleDeg,
            profileH = H,
            profileh = h,
            d2 = d2,
            d3 = d3,
            D1 = D1,
            drillHole = drill,
            rod = rod,
            area1 = area1,
            area2 = area2,
            formulas = formulas,
        )
    }

    private fun r(v: Double, dec: Int): Double {
        val f = Math.pow(10.0, dec.toDouble())
        return (v * f).roundToInt() / f
    }
    private fun f1(v: Double) = String.format(java.util.Locale.US, "%.1f", v)
    private fun f2(v: Double) = String.format(java.util.Locale.US, "%.2f", v)
    private fun f3(v: Double) = String.format(java.util.Locale.US, "%.3f", v)
    private fun f4(v: Double) = String.format(java.util.Locale.US, "%.4f", v)
    private fun fmt(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toBigDecimal().stripTrailingZeros().toPlainString()
}
