package com.metalref.app.domain.thread

import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Конические (K, NPT, BSPT/Rc) и буровые/замковые (API, ГОСТ 27834) резьбы. */
object SpecialThreadData {

    data class ConicalSize(
        val label: String,
        val d: Double,
        val p: Double,
        val d2: Double,
        val d1: Double,
        val len: Double,
        val tpi: Double? = null,
    )

    data class ApiSize(
        val label: String,
        val d: Double,
        val p: Double,
        val d2: Double,
        val d1: Double,
        val len: Double,
    )

    data class ApiGroup(
        val key: String,
        val label: String,
        val std: String,
        val taper: String,
        val sizes: List<ApiSize>,
    )

    val CONICAL_K: List<ConicalSize> = listOf(
        ConicalSize("МК6", 6.0, 1.0, 5.350, 4.917, 8.0),
        ConicalSize("МК8", 8.0, 1.0, 7.350, 6.917, 8.0),
        ConicalSize("МК10", 10.0, 1.0, 9.350, 8.917, 8.0),
        ConicalSize("МК12", 12.0, 1.5, 11.026, 10.376, 11.0),
        ConicalSize("МК14", 14.0, 1.5, 13.026, 12.376, 11.0),
        ConicalSize("МК16", 16.0, 1.5, 15.026, 14.376, 11.0),
        ConicalSize("МК20", 20.0, 1.5, 19.026, 18.376, 11.0),
        ConicalSize("МК24", 24.0, 1.5, 23.026, 22.376, 16.0),
    )

    val NPT: List<ConicalSize> = listOf(
        ConicalSize("NPT1/8", 10.287, 0.9407, 9.489, 8.736, 10.2, 27.0),
        ConicalSize("NPT1/4", 13.716, 1.4111, 12.487, 11.358, 13.6, 18.0),
        ConicalSize("NPT3/8", 17.145, 1.4111, 15.926, 14.797, 17.1, 18.0),
        ConicalSize("NPT1/2", 21.336, 1.8143, 19.772, 18.321, 21.4, 14.0),
        ConicalSize("NPT3/4", 26.670, 1.8143, 25.117, 23.666, 26.7, 14.0),
        ConicalSize("NPT1", 33.401, 2.2087, 31.461, 29.694, 33.9, 11.5),
        ConicalSize("NPT1-1/4", 42.164, 2.2087, 40.218, 38.451, 42.5, 11.5),
        ConicalSize("NPT1-1/2", 48.260, 2.2087, 46.288, 44.521, 47.8, 11.5),
        ConicalSize("NPT2", 60.325, 2.2087, 58.325, 56.558, 60.1, 11.5),
    )

    val BSPT: List<ConicalSize> = listOf(
        ConicalSize("Rc1/8", 9.728, 0.907, 9.147, 8.566, 9.7, 28.0),
        ConicalSize("Rc1/4", 13.157, 1.337, 12.301, 11.445, 13.2, 19.0),
        ConicalSize("Rc3/8", 16.662, 1.337, 15.806, 14.950, 16.7, 19.0),
        ConicalSize("Rc1/2", 20.955, 1.814, 19.793, 18.631, 21.0, 14.0),
        ConicalSize("Rc3/4", 26.441, 1.814, 25.279, 24.117, 26.5, 14.0),
        ConicalSize("Rc1", 33.249, 2.309, 31.770, 30.291, 33.3, 11.0),
        ConicalSize("Rc1-1/4", 41.910, 2.309, 40.431, 38.952, 41.9, 11.0),
        ConicalSize("Rc1-1/2", 47.803, 2.309, 46.324, 44.845, 47.8, 11.0),
        ConicalSize("Rc2", 59.614, 2.309, 58.135, 56.656, 59.6, 11.0),
    )

    val API_GROUPS: List<ApiGroup> = listOf(
        ApiGroup("NC", "NC — Numbered Connection (API Spec 7)", "API Spec 7-2", "1:6", listOf(
            ApiSize("NC26", 33.34, 3.175, 30.16, 27.00, 76.2),
            ApiSize("NC31", 39.69, 3.175, 36.51, 33.34, 82.6),
            ApiSize("NC38", 48.26, 3.175, 45.08, 41.91, 95.25),
            ApiSize("NC44", 55.56, 3.175, 52.39, 49.21, 101.6),
            ApiSize("NC46", 58.74, 3.175, 55.56, 52.39, 107.95),
            ApiSize("NC50", 63.50, 3.175, 60.33, 57.15, 114.3),
            ApiSize("NC56", 71.44, 3.175, 68.26, 65.09, 120.65),
            ApiSize("NC61", 77.79, 3.175, 74.61, 71.44, 127.0),
            ApiSize("NC70", 88.90, 3.175, 85.73, 82.55, 133.35),
            ApiSize("NC77", 98.43, 3.175, 95.25, 92.08, 139.7),
        )),
        ApiGroup("ZN", "ЗН — Замок нормальный (ГОСТ 27834)", "ГОСТ 27834-95", "1:6", listOf(
            ApiSize("З-88", 88.90, 5.08, 84.16, 79.42, 101.6),
            ApiSize("З-102", 101.60, 5.08, 96.86, 92.12, 114.3),
            ApiSize("З-108", 107.95, 5.08, 103.21, 98.47, 120.65),
            ApiSize("З-121", 120.65, 5.08, 115.91, 111.17, 127.0),
            ApiSize("З-133", 133.35, 5.08, 128.61, 123.87, 133.35),
            ApiSize("З-147", 147.63, 5.08, 142.89, 138.15, 139.7),
        )),
        ApiGroup("ZS", "ЗС — Замок суженный (ГОСТ 27834)", "ГОСТ 27834-95", "1:6", listOf(
            ApiSize("ЗС-73", 73.03, 5.08, 68.29, 63.55, 88.9),
            ApiSize("ЗС-88", 88.90, 5.08, 84.16, 79.42, 101.6),
            ApiSize("ЗС-102", 101.60, 5.08, 96.86, 92.12, 114.3),
        )),
        ApiGroup("ZSH", "ЗШ — Замок широкий (ГОСТ 27834)", "ГОСТ 27834-95", "1:6", listOf(
            ApiSize("ЗШ-146", 146.05, 5.08, 141.31, 136.57, 139.7),
            ApiSize("ЗШ-172", 171.45, 5.08, 166.71, 161.97, 152.4),
        )),
        ApiGroup("REG", "REG — Regular API (API Spec 7)", "API Spec 7-2", "1:6", listOf(
            ApiSize("2-3/8 REG", 60.32, 3.175, 57.15, 53.97, 101.6),
            ApiSize("2-7/8 REG", 73.03, 3.175, 69.85, 66.68, 107.95),
            ApiSize("3-1/2 REG", 88.90, 3.175, 85.73, 82.55, 114.3),
            ApiSize("4-1/2 REG", 114.30, 4.233, 110.49, 106.68, 127.0),
            ApiSize("5-1/2 REG", 139.70, 4.233, 135.89, 132.08, 139.7),
            ApiSize("6-5/8 REG", 168.28, 4.233, 164.47, 160.66, 152.4),
        )),
        ApiGroup("FH", "FH — Full Hole API (API Spec 7)", "API Spec 7-2", "1:6", listOf(
            ApiSize("2-7/8 FH", 73.03, 3.175, 69.85, 66.68, 107.95),
            ApiSize("3-1/2 FH", 88.90, 3.175, 85.73, 82.55, 114.3),
            ApiSize("4 FH", 101.60, 3.175, 98.43, 95.25, 120.65),
            ApiSize("4-1/2 FH", 114.30, 4.233, 110.49, 106.68, 127.0),
            ApiSize("5-1/2 FH", 139.70, 4.233, 135.89, 132.08, 139.7),
        )),
        ApiGroup("PAC", "PAC — Proprietary API (API Spec 7)", "API Spec 7-2", "1:6", listOf(
            ApiSize("2-3/8 PAC", 60.32, 3.175, 57.15, 53.97, 95.25),
            ApiSize("2-7/8 PAC", 73.03, 3.175, 69.85, 66.68, 101.6),
            ApiSize("3-1/2 PAC", 88.90, 3.175, 85.73, 82.55, 107.95),
            ApiSize("4 PAC", 101.60, 3.175, 98.43, 95.25, 114.3),
        )),
    )
}

object SpecialThreadCalculator {

    private fun roundTo(v: Double, dec: Int): Double {
        val f = 10.0.pow(dec.toDouble())
        return (v * f).roundToInt() / f
    }

    private fun conical(size: SpecialThreadData.ConicalSize, standard: String, taper: String, angle: Int, isPipe55: Boolean): ThreadResult {
        val p = size.p
        val H = if (isPipe55) 0.960491 * p else p * sqrt(3.0) / 2.0
        val h = if (isPipe55) 0.640327 * p else 5.0 / 8.0 * H
        val note = buildString {
            append("Коническая резьба, конусность $taper, угол профиля $angle°.\n")
            append("Основные размеры — на базовой плоскости; длина рабочей части L = ${roundTo(size.len, 2)} мм.")
            size.tpi?.let { append("\nШаг ≈ ${roundTo(25.4 / it, 4)} мм (${fmtTpi(it)} TPI).") }
        }
        return ThreadResult(
            standard = standard,
            designation = size.label,
            nomDiam = size.d,
            pitch = p,
            isCoarse = true,
            profileH = roundTo(H, 4),
            profileh = roundTo(h, 4),
            d_nom = roundTo(size.d, 3),
            d2_bolt = roundTo(size.d2, 3),
            d3_bolt = roundTo(size.d1, 3),
            D_nut = roundTo(size.d, 3),
            D2_nut = roundTo(size.d2, 3),
            D1_nut = roundTo(size.d1, 3),
            drillHole = null,
            drillViscous = null,
            rodMin = null,
            rodMax = null,
            engagementMin = null,
            engagementMax = null,
            tpi = size.tpi?.toInt(),
            note = note,
        )
    }

    fun calcConicalK(s: SpecialThreadData.ConicalSize): ThreadResult =
        conical(s, "ГОСТ 25229-82 (метрическая коническая)", "1:16 (1°47′24″)", 60, false)

    fun calcNpt(s: SpecialThreadData.ConicalSize): ThreadResult =
        conical(s, "ANSI/ASME B1.20.1 (NPT)", "1:16 (1°47′24″)", 60, false)

    fun calcBspt(s: SpecialThreadData.ConicalSize): ThreadResult =
        conical(s, "ISO 7-1 / ГОСТ 6111 (BSPT / Rc)", "1:16 (1°47′24″)", 55, true)

    fun calcApi(group: SpecialThreadData.ApiGroup, s: SpecialThreadData.ApiSize): ThreadResult {
        val H = s.p * sqrt(3.0) / 2.0
        val h = 5.0 / 8.0 * H
        val note = "Буровая/замковая резьба, конусность ${group.taper}, угол профиля 60°.\n" +
            "Стандарт: ${group.std}. Длина рабочей части L = ${roundTo(s.len, 2)} мм."
        return ThreadResult(
            standard = group.std,
            designation = s.label,
            nomDiam = s.d,
            pitch = s.p,
            isCoarse = true,
            profileH = roundTo(H, 4),
            profileh = roundTo(h, 4),
            d_nom = roundTo(s.d, 3),
            d2_bolt = roundTo(s.d2, 3),
            d3_bolt = roundTo(s.d1, 3),
            D_nut = roundTo(s.d, 3),
            D2_nut = roundTo(s.d2, 3),
            D1_nut = roundTo(s.d1, 3),
            drillHole = null,
            drillViscous = null,
            rodMin = null,
            rodMax = null,
            engagementMin = null,
            engagementMax = null,
            tpi = Math.round(25.4 / s.p).toInt(),
            note = note,
        )
    }

    private fun fmtTpi(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
}
