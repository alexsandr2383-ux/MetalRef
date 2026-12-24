package com.metalref.app.domain.calc

/**
 * Конвертер единиц. Линейные величины — через точные коэффициенты СИ,
 * температура — через формулы °C/°F/K, твёрдость — по таблице ASTM E140
 * (углеродистые и легированные стали), шероховатость — условно Rz ≈ 4·Ra.
 */
object UnitConverter {

    data class Unit(val name: String, val factor: Double) // множитель к базовой единице
    data class Category(val key: String, val name: String, val units: List<Unit>)

    private data class HardnessRow(val hv: Double, val hb: Double?, val hrc: Double?)

    /** ASTM E140 / ISO 18265 (неаустенитные стали): HV, HB (10/3000), HRC. */
    private val HARDNESS: List<HardnessRow> = listOf(
        HardnessRow(150.0, 143.0, null),
        HardnessRow(180.0, 170.0, null),
        HardnessRow(210.0, 200.0, null),
        HardnessRow(238.0, 226.0, 20.0),
        HardnessRow(266.0, 253.0, 25.0),
        HardnessRow(302.0, 286.0, 30.0),
        HardnessRow(345.0, 327.0, 35.0),
        HardnessRow(392.0, 371.0, 40.0),
        HardnessRow(446.0, 421.0, 45.0),
        HardnessRow(513.0, 481.0, 50.0),
        HardnessRow(595.0, 560.0, 55.0),
        HardnessRow(697.0, 654.0, 60.0),
        HardnessRow(832.0, 682.0, 65.0),
    )

    val CATEGORIES: List<Category> = listOf(
        Category("length", "Длина", listOf(
            Unit("мм", 0.001), Unit("см", 0.01), Unit("м", 1.0), Unit("км", 1000.0),
            Unit("дюйм", 0.0254), Unit("фут", 0.3048)
        )),
        Category("mass", "Масса", listOf(
            Unit("г", 0.001), Unit("кг", 1.0), Unit("т", 1000.0),
            Unit("фунт", 0.45359237), Unit("унция", 0.028349523125)
        )),
        Category("pressure", "Давление", listOf(
            Unit("Па", 1.0), Unit("кПа", 1000.0), Unit("МПа", 1_000_000.0),
            Unit("бар", 100_000.0), Unit("атм", 101_325.0),
            Unit("psi", 6894.757293168), Unit("кгс/см²", 98_066.5)
        )),
        Category("area", "Площадь", listOf(
            Unit("мм²", 1e-6), Unit("см²", 1e-4), Unit("м²", 1.0),
            Unit("дюйм²", 0.00064516), Unit("фут²", 0.09290304)
        )),
        Category("volume", "Объём", listOf(
            Unit("мл", 0.001), Unit("см³", 0.001), Unit("л", 1.0),
            Unit("м³", 1000.0), Unit("дюйм³", 0.016387064),
            Unit("галлон США", 3.785411784)
        )),
        Category("speed", "Скорость", listOf(
            Unit("м/с", 1.0), Unit("м/мин", 1.0 / 60.0), Unit("км/ч", 1.0 / 3.6),
            Unit("фут/мин", 0.00508), Unit("миль/ч", 0.44704)
        )),
        Category("power", "Мощность", listOf(
            Unit("Вт", 1.0), Unit("кВт", 1000.0), Unit("МВт", 1_000_000.0),
            Unit("л.с. (метрич.)", 735.49875), Unit("hp (импер.)", 745.6998716)
        )),
        Category("torque", "Момент", listOf(
            Unit("Н·м", 1.0), Unit("кгс·м", 9.80665),
            Unit("lbf·фут", 1.3558179483), Unit("lbf·дюйм", 0.1129848290)
        )),
        Category("temp", "Температура", listOf(
            Unit("°C", 1.0), Unit("°F", 1.0), Unit("K", 1.0)
        )),
        Category("angle", "Угол", listOf(
            Unit("градус", 1.0), Unit("рад", 57.29577951308232),
            Unit("мин", 1.0 / 60.0), Unit("сек", 1.0 / 3600.0)
        )),
        Category("hardness", "Твёрдость", listOf(
            Unit("HRC", 1.0), Unit("HV", 1.0), Unit("HB", 1.0)
        )),
        Category("roughness", "Ra / Rz", listOf(
            Unit("Ra", 1.0), Unit("Rz", 0.25)
        )),
    )

    fun category(key: String): Category = CATEGORIES.first { it.key == key }

    private fun toHv(value: Double, unit: String): Double {
        if (unit == "HV") return value
        val pairs: List<Pair<Double, Double>> = when (unit) {
            "HB" -> HARDNESS.mapNotNull { r -> r.hb?.let { it to r.hv } }
            "HRC" -> HARDNESS.mapNotNull { r -> r.hrc?.let { it to r.hv } }
            else -> return Double.NaN
        }
        if (pairs.isEmpty()) return Double.NaN
        if (value < pairs.first().first || value > pairs.last().first) return Double.NaN
        for (i in 0 until pairs.size - 1) {
            val (x1, y1) = pairs[i]
            val (x2, y2) = pairs[i + 1]
            if (value <= x2) {
                if (x2 == x1) return y1
                return y1 + (value - x1) / (x2 - x1) * (y2 - y1)
            }
        }
        return pairs.last().second
    }

    private fun fromHv(hv: Double, unit: String): Double {
        if (unit == "HV") return hv
        val pairs: List<Pair<Double, Double>> = when (unit) {
            "HB" -> HARDNESS.mapNotNull { r -> r.hb?.let { r.hv to it } }
            "HRC" -> HARDNESS.mapNotNull { r -> r.hrc?.let { r.hv to it } }
            else -> return Double.NaN
        }
        if (pairs.isEmpty()) return Double.NaN
        if (hv < pairs.first().first || hv > pairs.last().first) return Double.NaN
        for (i in 0 until pairs.size - 1) {
            val (x1, y1) = pairs[i]
            val (x2, y2) = pairs[i + 1]
            if (hv <= x2) {
                if (x2 == x1) return y1
                return y1 + (hv - x1) / (x2 - x1) * (y2 - y1)
            }
        }
        return pairs.last().second
    }

    fun convert(catKey: String, value: Double, from: String, to: String): Double {
        if (catKey == "temp") {
            val c = when (from) {
                "°F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to) {
                "°F" -> c * 9.0 / 5.0 + 32.0
                "K" -> c + 273.15
                else -> c
            }
        }
        if (catKey == "hardness") {
            if (from == to) return value
            val hv = toHv(value, from)
            if (hv.isNaN()) return Double.NaN
            return fromHv(hv, to)
        }
        val cat = category(catKey)
        val uFrom = cat.units.first { it.name == from }
        val uTo = cat.units.first { it.name == to }
        return value * uFrom.factor / uTo.factor
    }
}
