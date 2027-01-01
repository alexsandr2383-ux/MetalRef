package com.metalref.app.domain.grinding

import kotlin.math.PI
import kotlin.math.abs

/** Привод шпинделя шлифовального станка. */
enum class GrindingDriveMode(val title: String) {
    RATIO("Коэффициент i"),
    PULLEYS("Шкивы"),
    MULTI("Многоступенчатая"),
    MANUAL("Обороты вручную"),
}

data class GrindingProfile(
    val id: String,
    val name: String,
    val wheelNewMm: Double = 250.0,
    val wheelCurrentMm: Double = 250.0,
    val wheelMinMm: Double = 150.0,
    /** Допустимая скорость круга по маркировке, м/с. */
    val wheelMarkSpeedMs: Double = 35.0,
    /** Предел скорости круга для станка, м/с. */
    val maxWheelSpeedMs: Double = 35.0,
    /** Целевая скорость резания, м/с. */
    val targetSpeedMs: Double = 35.0,
    val driveMode: GrindingDriveMode = GrindingDriveMode.RATIO,
    val ratio: Double = 0.937,
    val pulleyMotorMm: Double = 150.0,
    val pulleySpindleMm: Double = 160.0,
    val stages: List<Double> = listOf(0.937),
    /** Число пар полюсов: 1 — 2-полюсный, 2 — 4-полюсный, 3 — 6-полюсный. */
    val polePairs: Int = 1,
    val motorRatedRpm: Double = 2860.0,
    val ratedFreqHz: Double = 50.0,
    val maxVfdFreqHz: Double = 50.0,
    val maxSpindleRpm: Double = 2680.0,
    /** Альтернативный расчёт частоты: простая пропорция вместо проскальзывания. */
    val simpleProportion: Boolean = false,
)

data class GrindingWarning(val message: String, val severe: Boolean)

data class GrindingOutcome(
    val errors: List<String> = emptyList(),
    val warnings: List<GrindingWarning> = emptyList(),
    val motorRpm: Double? = null,
    val spindleRpm: Double? = null,
    val speedMs: Double? = null,
    val frequencyHz: Double? = null,
    val percentNominal: Double? = null,
    val ratio: Double? = null,
    val frequencyDiffHz: Double? = null,
) {
    val invalid: Boolean get() = warnings.any { it.severe }
}

data class GrindingWearRow(
    val diameterMm: Double,
    val spindleRpm: Double,
    val frequencyHz: Double,
    val speedAt50HzMs: Double,
    val isCurrent: Boolean,
)

data class GrindingWearTable(
    val rows: List<GrindingWearRow> = emptyList(),
    val errors: List<String> = emptyList(),
    val warnings: List<GrindingWarning> = emptyList(),
)

object GrindingCalculator {

    fun presetProfiles(): List<GrindingProfile> = listOf(
        GrindingProfile(
            id = "preset_3g71",
            name = "3Г71",
            wheelNewMm = 250.0, wheelCurrentMm = 250.0, wheelMinMm = 150.0,
            wheelMarkSpeedMs = 35.0, maxWheelSpeedMs = 35.0, targetSpeedMs = 35.0,
            driveMode = GrindingDriveMode.RATIO, ratio = 0.937,
            polePairs = 1, motorRatedRpm = 2860.0, ratedFreqHz = 50.0,
            maxVfdFreqHz = 50.0, maxSpindleRpm = 2680.0,
        ),
        GrindingProfile(
            id = "preset_3g71m",
            name = "3Г71М",
            wheelNewMm = 250.0, wheelCurrentMm = 250.0, wheelMinMm = 150.0,
            wheelMarkSpeedMs = 35.0, maxWheelSpeedMs = 35.0, targetSpeedMs = 35.0,
            driveMode = GrindingDriveMode.RATIO, ratio = 0.937,
            polePairs = 1, motorRatedRpm = 2860.0, ratedFreqHz = 50.0,
            maxVfdFreqHz = 50.0, maxSpindleRpm = 2680.0,
        ),
        GrindingProfile(
            id = "preset_3l722",
            name = "3Л722",
            wheelNewMm = 450.0, wheelCurrentMm = 450.0, wheelMinMm = 300.0,
            wheelMarkSpeedMs = 35.0, maxWheelSpeedMs = 34.4, targetSpeedMs = 34.4,
            driveMode = GrindingDriveMode.RATIO, ratio = 1.0,
            polePairs = 2, motorRatedRpm = 1460.0, ratedFreqHz = 50.0,
            maxVfdFreqHz = 50.0, maxSpindleRpm = 1460.0,
        ),
        GrindingProfile(
            id = "preset_custom",
            name = "Произвольный станок",
            wheelNewMm = 250.0, wheelCurrentMm = 250.0, wheelMinMm = 150.0,
            wheelMarkSpeedMs = 35.0, maxWheelSpeedMs = 35.0, targetSpeedMs = 35.0,
            driveMode = GrindingDriveMode.RATIO, ratio = 1.0,
            polePairs = 1, motorRatedRpm = 2860.0, ratedFreqHz = 50.0,
            maxVfdFreqHz = 50.0, maxSpindleRpm = 2860.0,
        ),
    )

    /** Коэффициент i = n_шпинделя / n_двигателя; null для ручного режима/некорректной передачи. */
    fun ratioOf(p: GrindingProfile): Double? = when (p.driveMode) {
        GrindingDriveMode.RATIO -> p.ratio.takeIf { it > 0.0 && it.isFinite() }
        GrindingDriveMode.PULLEYS ->
            if (p.pulleyMotorMm > 0.0 && p.pulleySpindleMm > 0.0 && p.pulleyMotorMm.isFinite() && p.pulleySpindleMm.isFinite())
                p.pulleyMotorMm / p.pulleySpindleMm
            else null
        GrindingDriveMode.MULTI ->
            if (p.stages.isNotEmpty() && p.stages.all { it > 0.0 && it.isFinite() }) {
                var r = 1.0
                p.stages.forEach { r *= it }
                r.takeIf { it > 0.0 && it.isFinite() }
            } else null
        GrindingDriveMode.MANUAL -> null
    }

    fun ratioDescription(p: GrindingProfile, ratio: Double?): String = when {
        p.driveMode == GrindingDriveMode.MANUAL -> "Передача не задана: обороты шпинделя вводятся вручную (режим «По оборотам»)"
        ratio == null -> "Передача задана некорректно: i должен быть больше 0"
        abs(ratio - 1.0) < 1e-9 -> "Прямой привод: i = 1.000 (n_шп = n_дв)"
        ratio < 1.0 -> "i = ${fmt(ratio, 4)} < 1 — шпиндель медленнее двигателя (редуктор)"
        else -> "i = ${fmt(ratio, 4)} > 1 — ускоряющая передача (шпиндель быстрее двигателя)"
    }

    /** Синхронные обороты двигателя: n = 60·f/p. */
    fun synchronousRpm(frequencyHz: Double, polePairs: Int): Double? =
        if (frequencyHz > 0.0 && polePairs > 0) 60.0 * frequencyHz / polePairs else null

    /** Проскальзывание Δn = n_синх(f_ном) − n_ном, об/мин. */
    fun slipDelta(p: GrindingProfile): Double =
        60.0 * p.ratedFreqHz / p.polePairs.coerceAtLeast(1) - p.motorRatedRpm

    /** Обороты двигателя от частоты (основной режим — с проскальзыванием; или простая пропорция). */
    fun motorRpmAt(p: GrindingProfile, frequencyHz: Double): Double? {
        if (!frequencyHz.isFinite() || frequencyHz <= 0.0) return null
        if (p.polePairs <= 0 || p.motorRatedRpm <= 0.0 || p.ratedFreqHz <= 0.0) return null
        return if (p.simpleProportion) {
            p.motorRatedRpm * frequencyHz / p.ratedFreqHz
        } else {
            60.0 * frequencyHz / p.polePairs - slipDelta(p)
        }
    }

    /** Частота для заданных оборотов двигателя. */
    fun frequencyForMotorRpm(p: GrindingProfile, motorRpm: Double): Double? {
        if (!motorRpm.isFinite() || motorRpm <= 0.0) return null
        if (p.polePairs <= 0 || p.motorRatedRpm <= 0.0 || p.ratedFreqHz <= 0.0) return null
        return if (p.simpleProportion) {
            motorRpm * p.ratedFreqHz / p.motorRatedRpm
        } else {
            (motorRpm + slipDelta(p)) * p.polePairs / 60.0
        }
    }

    fun wheelSpeedMs(diameterMm: Double, spindleRpm: Double): Double? =
        if (diameterMm > 0.0 && spindleRpm > 0.0 && diameterMm.isFinite() && spindleRpm.isFinite())
            PI * diameterMm * spindleRpm / 60000.0
        else null

    fun spindleRpmForSpeed(diameterMm: Double, speedMs: Double): Double? =
        if (diameterMm > 0.0 && speedMs > 0.0 && diameterMm.isFinite() && speedMs.isFinite())
            60000.0 * speedMs / (PI * diameterMm)
        else null

    /** Износ круга в % от допустимого диапазона (D новый → D минимальный). */
    fun wearPercent(p: GrindingProfile, diameterMm: Double): Double? {
        if (!diameterMm.isFinite() || diameterMm <= 0.0 || !p.wheelNewMm.isFinite() || !p.wheelMinMm.isFinite()) return null
        val range = p.wheelNewMm - p.wheelMinMm
        if (range <= 0.0) return null
        return (p.wheelNewMm - diameterMm) / range * 100.0
    }

    /**
     * Предупреждение о предельном износе круга для фактического диаметра:
     * критичное — если D меньше минимального, некритичное — если износ ≥ 95 % допустимого.
     */
    fun diameterWearWarning(p: GrindingProfile, diameterMm: Double): GrindingWarning? {
        if (!diameterMm.isFinite() || diameterMm <= 0.0 || p.wheelMinMm <= 0.0) return null
        val wear = wearPercent(p, diameterMm)
        val wearText = wear?.let { " (износ ${fmt(it, 0)} % допустимого)" } ?: ""
        if (diameterMm < p.wheelMinMm - 1e-9) {
            return GrindingWarning(
                "Круг изношен: D = ${fmt(diameterMm, 1)} мм меньше минимального ${fmt(p.wheelMinMm, 1)} мм$wearText — заменить круг.",
                true
            )
        }
        if (wear != null && wear >= 95.0) {
            return GrindingWarning(
                "Круг на предельном износе: D = ${fmt(diameterMm, 1)} мм, минимум ${fmt(p.wheelMinMm, 1)} мм$wearText — замените круг.",
                false
            )
        }
        return null
    }

    private fun baseWarnings(
        p: GrindingProfile,
        diameterMm: Double?,
        speedMs: Double?,
        spindleRpm: Double?,
        frequencyHz: Double?,
    ): List<GrindingWarning> {
        val out = mutableListOf<GrindingWarning>()
        if (diameterMm != null) {
            diameterWearWarning(p, diameterMm)?.let { out.add(it) }
        }
        if (speedMs != null) {
            val mark = p.wheelMarkSpeedMs
            // Допуск 0,5 % на округление паспортных оборотов (например, 35,08 м/с у 3Г71 при маркировке 35 м/с)
            if (mark > 0.0 && speedMs > mark * 1.005) {
                out.add(GrindingWarning("v = ${fmt(speedMs, 2)} м/с выше допустимой скорости круга по маркировке (${fmt(mark, 1)} м/с) — недопустимо.", true))
            } else if (p.maxWheelSpeedMs > 0.0 && speedMs > p.maxWheelSpeedMs * 1.005) {
                out.add(GrindingWarning("v = ${fmt(speedMs, 2)} м/с выше предела станка (${fmt(p.maxWheelSpeedMs, 1)} м/с) — недопустимо.", true))
            }
        }
        if (frequencyHz != null && p.maxVfdFreqHz > 0.0 && frequencyHz > p.maxVfdFreqHz + 1e-9) {
            out.add(
                GrindingWarning(
                    "Частота ${fmt(frequencyHz, 2)} Гц выше максимальной ${fmt(p.maxVfdFreqHz, 1)} Гц: выше ${fmt(p.maxVfdFreqHz, 1)} Гц момент двигателя падает (ослабление поля).",
                    false
                )
            )
        }
        if (spindleRpm != null && p.maxSpindleRpm > 0.0 && spindleRpm > p.maxSpindleRpm + 1e-9) {
            out.add(
                GrindingWarning(
                    "n_шп = ${fmt(spindleRpm, 0)} об/мин выше предела ${fmt(p.maxSpindleRpm, 0)} об/мин — проверьте паспорт станка и маркировку круга.",
                    false
                )
            )
        }
        return out
    }

    private fun driveError(p: GrindingProfile): String? = when {
        p.driveMode == GrindingDriveMode.MANUAL ->
            "Режим «Обороты вручную» не задаёт передачу: для расчёта от частоты укажите привод (коэффициент/шкивы/ступени) или используйте вкладку «По оборотам»"
        ratioOf(p) == null ->
            "Коэффициент передачи i должен быть больше 0 (проверьте коэффициент/шкивы/ступени)"
        else -> null
    }

    /** Режим 1: частота ЧП -> обороты и скорость. */
    fun fromFrequency(p: GrindingProfile, frequencyHz: Double): GrindingOutcome {
        val errors = mutableListOf<String>()
        if (!frequencyHz.isFinite() || frequencyHz <= 0.0) errors.add("Частота должна быть больше 0 Гц")
        driveError(p)?.let { errors.add(it) }
        if (p.polePairs <= 0) errors.add("Число пар полюсов p должно быть больше 0")
        if (p.motorRatedRpm <= 0.0 || p.ratedFreqHz <= 0.0) errors.add("Проверьте номинальные обороты и частоту двигателя")
        if (errors.isNotEmpty()) return GrindingOutcome(errors = errors)

        val i = ratioOf(p)!!
        val nMotor = motorRpmAt(p, frequencyHz) ?: return GrindingOutcome(errors = listOf("Не удалось рассчитать обороты двигателя"))
        val nSpindle = nMotor * i
        val v = wheelSpeedMs(p.wheelCurrentMm, nSpindle) ?: return GrindingOutcome(errors = listOf("Проверьте текущий диаметр круга"))
        val percent = if (p.motorRatedRpm > 0.0) nMotor / p.motorRatedRpm * 100.0 else null
        val warnings = baseWarnings(p, p.wheelCurrentMm, v, nSpindle, frequencyHz)
        return GrindingOutcome(
            warnings = warnings,
            motorRpm = nMotor,
            spindleRpm = nSpindle,
            speedMs = v,
            frequencyHz = frequencyHz,
            percentNominal = percent,
            ratio = i,
        )
    }

    /** Режим 1 (альтернативный ввод): обороты двигателя -> частота, шпиндель и скорость. */
    fun fromMotorRpm(p: GrindingProfile, motorRpm: Double): GrindingOutcome {
        val errors = mutableListOf<String>()
        if (!motorRpm.isFinite() || motorRpm <= 0.0) errors.add("Обороты двигателя должны быть больше 0 об/мин")
        driveError(p)?.let { errors.add(it) }
        if (p.polePairs <= 0) errors.add("Число пар полюсов p должно быть больше 0")
        if (p.motorRatedRpm <= 0.0 || p.ratedFreqHz <= 0.0) errors.add("Проверьте номинальные обороты и частоту двигателя")
        if (errors.isNotEmpty()) return GrindingOutcome(errors = errors)

        val i = ratioOf(p)!!
        val f = frequencyForMotorRpm(p, motorRpm) ?: return GrindingOutcome(errors = listOf("Не удалось рассчитать частоту"))
        val nSpindle = motorRpm * i
        val v = wheelSpeedMs(p.wheelCurrentMm, nSpindle) ?: return GrindingOutcome(errors = listOf("Проверьте текущий диаметр круга"))
        val percent = if (p.motorRatedRpm > 0.0) motorRpm / p.motorRatedRpm * 100.0 else null
        return GrindingOutcome(
            warnings = baseWarnings(p, p.wheelCurrentMm, v, nSpindle, f),
            motorRpm = motorRpm,
            spindleRpm = nSpindle,
            speedMs = v,
            frequencyHz = f,
            percentNominal = percent,
            ratio = i,
        )
    }

    /** Режим 2: целевая скорость -> требуемые n_шп, n_дв и частота. */
    fun targetFrequency(p: GrindingProfile, diameterMm: Double, targetSpeedMs: Double, currentFrequencyHz: Double? = null): GrindingOutcome {
        val errors = mutableListOf<String>()
        if (!diameterMm.isFinite() || diameterMm <= 0.0) errors.add("Диаметр круга D должен быть больше 0 мм")
        if (!targetSpeedMs.isFinite() || targetSpeedMs <= 0.0) errors.add("Целевая скорость v должна быть больше 0 м/с")
        driveError(p)?.let { errors.add(it) }
        if (p.polePairs <= 0) errors.add("Число пар полюсов p должно быть больше 0")
        if (p.motorRatedRpm <= 0.0 || p.ratedFreqHz <= 0.0) errors.add("Проверьте номинальные обороты и частоту двигателя")
        if (errors.isNotEmpty()) return GrindingOutcome(errors = errors)

        val i = ratioOf(p)!!
        val nSpindle = spindleRpmForSpeed(diameterMm, targetSpeedMs) ?: return GrindingOutcome(errors = listOf("Проверьте D и целевую скорость"))
        val nMotor = nSpindle / i
        val f = frequencyForMotorRpm(p, nMotor) ?: return GrindingOutcome(errors = listOf("Не удалось рассчитать частоту"))
        val diff = if (currentFrequencyHz != null && currentFrequencyHz.isFinite()) f - currentFrequencyHz else null
        val percent = if (p.motorRatedRpm > 0.0) nMotor / p.motorRatedRpm * 100.0 else null
        return GrindingOutcome(
            warnings = baseWarnings(p, diameterMm, targetSpeedMs, nSpindle, f),
            motorRpm = nMotor,
            spindleRpm = nSpindle,
            speedMs = targetSpeedMs,
            frequencyHz = f,
            percentNominal = percent,
            ratio = i,
            frequencyDiffHz = diff,
        )
    }

    /** Режим 3: таблица износа круга от нового до минимального диаметра. */
    fun wearTable(p: GrindingProfile, stepMm: Double): GrindingWearTable {
        val errors = mutableListOf<String>()
        if (!stepMm.isFinite() || stepMm <= 0.0) errors.add("Шаг по диаметру должен быть больше 0 мм")
        if (p.wheelNewMm <= 0.0 || p.wheelMinMm <= 0.0) errors.add("Проверьте диаметры круга (новый и минимальный)")
        if (p.wheelNewMm < p.wheelMinMm) errors.add("Новый диаметр круга меньше минимального")
        driveError(p)?.let { errors.add(it) }
        if (p.polePairs <= 0) errors.add("Число пар полюсов p должно быть больше 0")
        if (p.motorRatedRpm <= 0.0 || p.ratedFreqHz <= 0.0) errors.add("Проверьте номинальные обороты и частоту двигателя")
        if (p.targetSpeedMs <= 0.0) errors.add("Целевая скорость должна быть больше 0 м/с")
        if (errors.isNotEmpty()) return GrindingWearTable(errors = errors)

        val i = ratioOf(p)!!
        val diameters = mutableListOf<Double>()
        var d = p.wheelNewMm
        var guard = 0
        while (d > p.wheelMinMm + 1e-6 && guard++ < 10000) {
            diameters.add(roundTo(d, 3))
            d -= stepMm
        }
        val minR = roundTo(p.wheelMinMm, 3)
        if (diameters.none { abs(it - minR) < 1e-6 }) diameters.add(minR)
        val cur = roundTo(p.wheelCurrentMm, 3)
        if (cur >= p.wheelMinMm - 1e-6 && cur <= p.wheelNewMm + 1e-6 && diameters.none { abs(it - cur) < 1e-6 }) {
            diameters.add(cur)
        }
        val sorted = diameters.distinct().sortedDescending()
        val rows = sorted.map { dm ->
            val nSp = spindleRpmForSpeed(dm, p.targetSpeedMs) ?: 0.0
            val nMotor = nSp / i
            val f = frequencyForMotorRpm(p, nMotor) ?: 0.0
            val motor50 = motorRpmAt(p, 50.0) ?: 0.0
            val v50 = wheelSpeedMs(dm, motor50 * i) ?: 0.0
            GrindingWearRow(
                diameterMm = dm,
                spindleRpm = nSp,
                frequencyHz = f,
                speedAt50HzMs = v50,
                isCurrent = abs(dm - cur) < 1e-6,
            )
        }
        val warnings = mutableListOf<GrindingWarning>()
        diameterWearWarning(p, p.wheelCurrentMm)?.let { warnings.add(it) }
        if (p.targetSpeedMs > p.wheelMarkSpeedMs + 1e-9 || p.targetSpeedMs > p.maxWheelSpeedMs + 1e-9) {
            warnings.add(GrindingWarning("Целевая скорость ${fmt(p.targetSpeedMs, 1)} м/с выше допустимой для круга/станка — расчёт недопустим.", true))
        }
        return GrindingWearTable(rows = rows, warnings = warnings)
    }

    /** Режим 4: измеренные обороты шпинделя -> скорость круга и требуемая частота (если i известен). */
    fun fromSpindleRpm(p: GrindingProfile, spindleRpm: Double, diameterMm: Double = p.wheelCurrentMm): GrindingOutcome {
        val errors = mutableListOf<String>()
        if (!spindleRpm.isFinite() || spindleRpm <= 0.0) errors.add("Обороты шпинделя должны быть больше 0 об/мин")
        if (!diameterMm.isFinite() || diameterMm <= 0.0) errors.add("Диаметр круга D должен быть больше 0 мм")
        if (p.driveMode != GrindingDriveMode.MANUAL && ratioOf(p) == null)
            errors.add("Коэффициент передачи i должен быть больше 0 (проверьте коэффициент/шкивы/ступени)")
        if (errors.isNotEmpty()) return GrindingOutcome(errors = errors)

        val v = wheelSpeedMs(diameterMm, spindleRpm) ?: return GrindingOutcome(errors = listOf("Проверьте D и обороты шпинделя"))
        val i = ratioOf(p)
        val hasDrive = i != null && p.driveMode != GrindingDriveMode.MANUAL
        val f: Double?
        val nMotor: Double?
        val percent: Double?
        if (hasDrive) {
            nMotor = spindleRpm / i!!
            f = frequencyForMotorRpm(p, nMotor) ?: return GrindingOutcome(errors = listOf("Проверьте параметры двигателя"))
            percent = if (p.motorRatedRpm > 0.0) nMotor / p.motorRatedRpm * 100.0 else null
        } else {
            nMotor = null
            f = null
            percent = null
        }
        return GrindingOutcome(
            warnings = baseWarnings(p, diameterMm, v, spindleRpm, f),
            motorRpm = nMotor,
            spindleRpm = spindleRpm,
            speedMs = v,
            frequencyHz = f,
            percentNominal = percent,
            ratio = if (hasDrive) i else null,
        )
    }

    /** Проверка чисел профиля перед сохранением. */
    fun validateProfile(p: GrindingProfile): List<String> {
        val errors = mutableListOf<String>()
        if (p.name.isBlank()) errors.add("Введите название станка")
        if (p.wheelNewMm <= 0.0) errors.add("Новый диаметр круга должен быть больше 0")
        if (p.wheelCurrentMm <= 0.0) errors.add("Текущий диаметр круга должен быть больше 0")
        if (p.wheelMinMm <= 0.0) errors.add("Минимальный диаметр круга должен быть больше 0")
        if (p.wheelNewMm > 0.0 && p.wheelMinMm > 0.0 && p.wheelNewMm < p.wheelMinMm) errors.add("Новый диаметр круга не может быть меньше минимального")
        if (p.wheelCurrentMm > p.wheelNewMm + 1e-6) errors.add("Текущий диаметр круга не может быть больше нового")
        if (p.wheelMarkSpeedMs <= 0.0) errors.add("Допустимая скорость круга по маркировке должна быть больше 0")
        if (p.maxWheelSpeedMs <= 0.0) errors.add("Максимальная скорость круга должна быть больше 0")
        if (p.targetSpeedMs <= 0.0) errors.add("Целевая скорость должна быть больше 0")
        if (p.polePairs <= 0) errors.add("Число пар полюсов p должно быть больше 0")
        if (p.motorRatedRpm <= 0.0) errors.add("Номинальные обороты двигателя должны быть больше 0")
        if (p.ratedFreqHz <= 0.0) errors.add("Номинальная частота двигателя должна быть больше 0")
        if (p.maxVfdFreqHz <= 0.0) errors.add("Максимальная частота ЧП должна быть больше 0")
        if (p.maxSpindleRpm <= 0.0) errors.add("Максимальные обороты шпинделя должны быть больше 0")
        when (p.driveMode) {
            GrindingDriveMode.RATIO -> if (p.ratio <= 0.0) errors.add("Коэффициент i должен быть больше 0")
            GrindingDriveMode.PULLEYS ->
                if (p.pulleyMotorMm <= 0.0 || p.pulleySpindleMm <= 0.0) errors.add("Диаметры шкивов должны быть больше 0")
            GrindingDriveMode.MULTI ->
                if (p.stages.isEmpty() || p.stages.any { it <= 0.0 }) errors.add("Все ступени i1, i2, … должны быть больше 0")
            GrindingDriveMode.MANUAL -> {}
        }
        return errors
    }

    private fun roundTo(v: Double, dec: Int): Double {
        val f = Math.pow(10.0, dec.toDouble())
        return Math.round(v * f) / f
    }

    private fun fmt(v: Double, dec: Int): String = String.format(java.util.Locale.US, "%.${dec}f", v)
}
