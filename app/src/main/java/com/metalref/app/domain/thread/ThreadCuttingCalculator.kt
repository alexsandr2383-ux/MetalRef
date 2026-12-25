package com.metalref.app.domain.thread

import kotlin.math.sqrt

/** Режимы нарезания резьбы и распределение глубины по проходам. */
object ThreadCuttingCalculator {

    data class Pass(val depthMm: Double, val cumulativeMm: Double, val kind: String)

    data class Result(
        val angleText: String,
        val feedPerRevMm: Double,
        val vcHssMin: Int?,
        val vcCarbideMin: Int?,
        val passes: List<Pass>,
    )

    /** Распределение рабочей высоты h по проходам: черновые, чистовой и пружинный (0). */
    fun calcPasses(h: Double): List<Double> {
        if (!h.isFinite() || h <= 0.0) return listOf(0.0)
        fun r3(v: Double) = Math.round(v * 1000.0) / 1000.0
        val out = mutableListOf<Double>()
        val finish = minOf(0.1, h * 0.2)
        var remaining = h - finish
        if (remaining <= 0.005) return listOf(r3(h), 0.0)
        var step = minOf(0.4, maxOf(0.02, remaining * 0.35))
        val minStep = minOf(0.05, maxOf(0.005, h * 0.02))
        var guard = 0
        while (remaining > 0.001 && guard++ < 500) {
            val take = minOf(step, remaining)
            if (take < 0.001) break
            out.add(r3(take))
            remaining -= take
            step = maxOf(step * 0.7, minStep)
        }
        val acc = out.sum()
        val fin = r3(h - acc)
        if (fin > 0.001) out.add(fin)
        out.add(0.0) // пружинный проход без подачи
        return out
    }

    fun calculate(r: ThreadResult): Result {
        val angle = when {
            r.standard.contains("55") || r.standard.contains("6357") || r.standard.contains("Витворт") -> "55° (Витворт)"
            r.standard.contains("9484") || r.standard.contains("2901") || r.standard.contains("30°") -> "30° (15°+15°)"
            r.profileH / r.pitch > 0.85 -> "60°"
            else -> "60°"
        }
        val depths = calcPasses(r.profileh)
        var cum = 0.0
        val passes = depths.mapIndexed { i, d ->
            cum += d
            val kind = when {
                i == depths.size - 1 -> "пружинный"
                i == depths.size - 2 -> "чистовой"
                else -> "черновой"
            }
            Pass(d, cum, kind)
        }
        val metricLike = r.standard.contains("24705") || r.standard.contains("16093") || r.standard.contains("724") ||
            r.standard.contains("ASME B1.1") || r.standard.contains("ISO 68") || r.standard.contains("ISO 724")
        val vcHss: Int?
        val vcCarb: Int?
        if (metricLike && r.pitch > 0 && r.nomDiam > 0) {
            val denom = sqrt(r.pitch * r.nomDiam * 0.1)
            vcHss = Math.round(18.0 / denom).toInt()
            vcCarb = Math.round(60.0 / denom).toInt()
        } else {
            vcHss = null; vcCarb = null
        }
        return Result(angle, r.pitch, vcHss, vcCarb, passes)
    }
}
