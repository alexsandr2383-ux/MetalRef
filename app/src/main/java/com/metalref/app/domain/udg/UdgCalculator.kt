package com.metalref.app.domain.udg

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Расчёт универсальной делительной головки (УДГ).
 *
 * N — передаточное число головки (обычно 40: 40 оборотов рукоятки = 1 оборот шпинделя).
 * Простое деление: i = N/z = q + r/z; на диске с H отверстиями нужно k = r·H/z отверстий.
 * Угловое: i = α·N/360.
 * Дифференциальное: выбирается z0, для которого простое деление выполнимо,
 * гитара настраивается на i = N·(z0 − z)/z0.
 */
object UdgCalculator {

    val DEFAULT_PLATES: List<Int> = listOf(
        15, 16, 17, 18, 19, 20, 21, 23, 24, 25, 27, 29, 30, 31,
        33, 37, 39, 41, 43, 47, 49, 53, 54, 57, 58, 59, 62, 66
    )

    val DEFAULT_GEARS: List<Int> = listOf(
        20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 95, 100, 110, 120
    )

    data class SimpleOption(val H: Int, val q: Int, val k: Int)

    data class SimpleResult(
        val z: Int,
        val N: Int,
        val q: Int,
        val fractionNum: Int,
        val fractionDen: Int,
        val options: List<SimpleOption>,
        val requiredDenominator: Int,
    ) {
        val best: SimpleOption? get() = options.firstOrNull()
    }

    data class AngleOption(
        val H: Int,
        val q: Int,
        val k: Int,
        val errDeg: Double,
        val exact: Boolean,
        val actualDeg: Double,
    )

    data class AngleResult(
        val angleDeg: Double,
        val q: Int,
        val rn: Int,
        val rd: Int,
        val exactExists: Boolean,
        val options: List<AngleOption>,
    )

    data class GearCombo(
        val pairs: List<Pair<Int, Int>>,
        val value: Double,
    )

    data class DiffCandidate(
        val z0: Int,
        val simple: SimpleOption,
        val ratio: Double,
        val combos: List<GearCombo>,
        val distance: Int,
    )

    fun gcd(a: Int, b: Int): Int {
        var x = abs(a); var y = abs(b)
        while (y != 0) { val t = x % y; x = y; y = t }
        return if (x == 0) 1 else x
    }

    fun parseInts(text: String): List<Int> =
        text.split(',', ' ', ';', '\n', '\t')
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it > 0 }

    /** Десятичная строка угла → несократимая дробь num/den */
    fun parseDecimalFraction(text: String): Pair<Int, Int>? {
        val s = text.trim().replace(',', '.')
        if (!Regex("^\\d+(\\.\\d+)?$").matches(s)) return null
        val parts = s.split('.')
        val frac = parts.getOrElse(1) { "" }
        val den = Math.pow(10.0, frac.length.toDouble()).roundToInt()
        val num = (parts[0].toIntOrNull() ?: 0) * den + (frac.toIntOrNull() ?: 0)
        val g = gcd(num, den)
        return (num / g) to (den / g)
    }

    /** Простое деление: все подходящие круги диска H */
    fun simpleResult(z: Int, N: Int, plates: List<Int>): SimpleResult {
        val q = N / z
        val r = N - q * z
        val g = gcd(N % z, z)
        val fn = (N % z) / g
        val fd = z / g
        val required = z / gcd(z, N)
        val options = mutableListOf<SimpleOption>()
        if (r == 0) {
            options.add(SimpleOption(plates.firstOrNull() ?: 1, q, 0))
        } else {
            for (H in plates.distinct().sorted()) {
                val prod = r * H
                if (prod % z == 0) options.add(SimpleOption(H, q, prod / z))
            }
            options.sortWith(compareBy<SimpleOption> { it.k }.thenByDescending { it.H })
        }
        return SimpleResult(z, N, q, fn, fd, options, required)
    }

    /** Угловое деление: α в градусах (строка для сохранения точности десятичной дроби) */
    fun angleResult(N: Int, angleText: String, plates: List<Int>): AngleResult? {
        val (fn, fden) = parseDecimalFraction(angleText) ?: return null
        val angleDeg = fn.toDouble() / fden
        val totalNum = fn * N
        val totalDen = fden * 360
        val q = totalNum / totalDen
        val remNum = totalNum - q * totalDen
        val uniquePlates = plates.distinct().sorted()
        if (remNum == 0) {
            val H = uniquePlates.firstOrNull() ?: 1
            val opt = AngleOption(H, q, 0, 0.0, true, q * 360.0 / N)
            return AngleResult(angleDeg, q, 0, 1, true, listOf(opt))
        }
        val g = gcd(remNum, totalDen)
        val rn = remNum / g
        val rd = totalDen / g
        val options = mutableListOf<AngleOption>()
        for (H in uniquePlates) {
            val k = (rn.toDouble() * H / rd).roundToInt()
            val errTurns = abs(k.toDouble() / H - rn.toDouble() / rd)
            options.add(
                AngleOption(
                    H = H, q = q, k = k,
                    errDeg = errTurns * 360.0 / N,
                    exact = errTurns < 1e-9,
                    actualDeg = (q + k.toDouble() / H) * 360.0 / N
                )
            )
        }
        val exact = options.filter { it.exact }.sortedWith(compareBy<AngleOption> { it.k }.thenByDescending { it.H })
        val result = if (exact.isNotEmpty()) {
            exact.take(8)
        } else {
            options.sortedWith(compareBy<AngleOption> { it.errDeg }.thenByDescending { it.H }).take(8)
        }
        return AngleResult(angleDeg, q, rn, rd, exact.isNotEmpty(), result)
    }

    /** Подбор шестерён гитары: одна пара a/b или две пары (a/b)·(c/d) */
    fun findGears(target: Double, gears: List<Int>): List<GearCombo> {
        if (gears.size < 2 || target <= 0.0) return emptyList()
        val tol = 1e-5 * maxOf(1.0, target)
        val res = mutableListOf<GearCombo>()
        for (i in gears.indices) for (j in gears.indices) {
            if (i == j) continue
            val v = gears[i].toDouble() / gears[j]
            if (abs(v - target) <= tol) res.add(GearCombo(listOf(gears[i] to gears[j]), v))
        }
        if (res.isEmpty()) {
            for (i in gears.indices) for (j in gears.indices) {
                if (i == j) continue
                val r1 = gears[i].toDouble() / gears[j]
                for (k in gears.indices) {
                    if (k == i || k == j) continue
                    for (l in gears.indices) {
                        if (l == k || l == i || l == j) continue
                        val v = r1 * gears[k] / gears[l]
                        if (abs(v - target) <= tol * 5) {
                            res.add(GearCombo(listOf(gears[i] to gears[j], gears[k] to gears[l]), v))
                        }
                    }
                }
            }
        }
        res.sortWith(compareBy<GearCombo> { abs(it.value - target) }
            .thenBy { it.pairs.size }
            .thenBy { it.value })
        val seen = mutableSetOf<String>()
        val out = mutableListOf<GearCombo>()
        for (r in res) {
            val key = r.pairs.map { "${it.first}/${it.second}" }.sorted().joinToString("*")
            if (seen.add(key)) {
                out.add(r)
                if (out.size >= 8) break
            }
        }
        return out
    }

    /** Дифференциальное деление: подбор z0 и гитары */
    fun diffCandidates(z: Int, N: Int, plates: List<Int>, gears: List<Int>): List<DiffCandidate> {
        if (plates.isEmpty() || gears.size < 2) return emptyList()
        val out = mutableListOf<DiffCandidate>()
        val span = maxOf(12, Math.ceil(z * 0.15).toInt())
        val lo = maxOf(2, z - span)
        val hi = z + span
        for (z0 in lo..hi) {
            if (z0 == z) continue
            val sr = simpleResult(z0, N, plates)
            val best = sr.best ?: continue
            val ratio = N.toDouble() * (z0 - z) / z0
            val combos = findGears(abs(ratio), gears)
            if (combos.isEmpty()) continue
            out.add(DiffCandidate(z0, best, ratio, combos.take(4), abs(z0 - z)))
        }
        out.sortWith(compareBy<DiffCandidate> { it.distance }.thenBy { it.simple.k })
        return out
    }

    fun formatTurns(o: SimpleOption): String =
        if (o.k == 0) "${o.q} об." else "${o.q} об. + ${o.k} отв. (круг ${o.H})"

    fun formatTurns(q: Int, k: Int, H: Int): String =
        if (k == 0) "$q об." else "$q об. + $k отв. (круг $H)"
}
