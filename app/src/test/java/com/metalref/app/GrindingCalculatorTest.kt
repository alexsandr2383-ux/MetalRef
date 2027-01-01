package com.metalref.app

import com.metalref.app.domain.grinding.GrindingCalculator
import com.metalref.app.domain.grinding.GrindingDriveMode
import com.metalref.app.domain.grinding.GrindingProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrindingCalculatorTest {

    private val g371: GrindingProfile = GrindingCalculator.presetProfiles().first { it.name == "3Г71" }

    @Test fun g371_at50Hz_matchesNameplate() {
        val r = GrindingCalculator.fromFrequency(g371, 50.0)
        assertTrue(r.errors.isEmpty())
        assertEquals(2860.0, r.motorRpm!!, 1e-6)
        assertEquals(2679.82, r.spindleRpm!!, 0.1)
        assertEquals(35.08, r.speedMs!!, 0.05)
        assertEquals(50.0, r.frequencyHz!!, 1e-9)
        assertEquals(100.0, r.percentNominal!!, 0.01)
        assertFalse(r.invalid)
    }

    @Test fun g371_at40Hz_matchesFormula() {
        val r = GrindingCalculator.fromFrequency(g371, 40.0)
        assertEquals(2260.0, r.motorRpm!!, 1e-6)
        assertEquals(2117.62, r.spindleRpm!!, 0.1)
        assertEquals(27.7, r.speedMs!!, 0.1)
        assertFalse(r.invalid)
    }

    @Test fun targetSpeed35_D200_requires61_8Hz() {
        val r = GrindingCalculator.targetFrequency(g371, 200.0, 35.0, currentFrequencyHz = 50.0)
        assertTrue(r.errors.isEmpty())
        assertEquals(3342.25, r.spindleRpm!!, 1.0)
        assertEquals(61.8, r.frequencyHz!!, 0.1)
        assertEquals(11.8, r.frequencyDiffHz!!, 0.1)
        // 61.8 > 50 Гц — предупреждение (не критичное), но скорость допустима
        assertTrue(r.warnings.any { !it.severe && it.message.contains("ослабление поля") })
        assertFalse(r.invalid)
    }

    @Test fun fourPole1450_i2_D300_at50Hz() {
        val p = GrindingProfile(
            id = "other", name = "Тест",
            driveMode = GrindingDriveMode.RATIO, ratio = 2.0,
            polePairs = 2, motorRatedRpm = 1450.0, ratedFreqHz = 50.0,
            wheelNewMm = 300.0, wheelCurrentMm = 300.0, wheelMinMm = 150.0,
            wheelMarkSpeedMs = 50.0, maxWheelSpeedMs = 50.0, targetSpeedMs = 35.0,
            maxVfdFreqHz = 50.0, maxSpindleRpm = 3500.0,
        )
        val r = GrindingCalculator.fromFrequency(p, 50.0)
        assertEquals(1450.0, r.motorRpm!!, 1e-6)
        assertEquals(2900.0, r.spindleRpm!!, 1e-6)
        assertEquals(45.55, r.speedMs!!, 0.05)
        assertTrue(r.warnings.isEmpty())
    }

    @Test fun ratioVariants_pulleysAndMulti() {
        val pulleys = g371.copy(driveMode = GrindingDriveMode.PULLEYS, pulleyMotorMm = 150.0, pulleySpindleMm = 160.0)
        assertEquals(0.9375, GrindingCalculator.ratioOf(pulleys)!!, 1e-9)
        val multi = g371.copy(driveMode = GrindingDriveMode.MULTI, stages = listOf(0.5, 1.5, 1.25))
        assertEquals(0.9375, GrindingCalculator.ratioOf(multi)!!, 1e-9)
        val manual = g371.copy(driveMode = GrindingDriveMode.MANUAL)
        assertNull(GrindingCalculator.ratioOf(manual))
        val r = GrindingCalculator.fromSpindleRpm(manual, 2680.0)
        assertEquals(35.08, r.speedMs!!, 0.05)
        assertNull(r.frequencyHz)
        assertEquals(2680.0, r.spindleRpm!!, 1e-9)
    }

    @Test fun warnings_wheelWearAndSpeedLimits() {
        val worn = g371.copy(wheelCurrentMm = 140.0)
        val r1 = GrindingCalculator.fromFrequency(worn, 50.0)
        assertTrue(r1.warnings.any { it.severe && it.message.contains("изношен") })
        val tooFast = g371.copy(wheelCurrentMm = 300.0)
        val r2 = GrindingCalculator.fromFrequency(tooFast, 50.0)
        assertTrue(r2.invalid)
        assertTrue(r2.warnings.any { it.severe && it.message.contains("недопустимо") })
        val highFreq = g371.copy(maxVfdFreqHz = 50.0)
        val r3 = GrindingCalculator.fromFrequency(highFreq, 60.0)
        assertTrue(r3.warnings.any { !it.severe && it.message.contains("ослабление поля") })
    }

    @Test fun errors_iZero_DZero_fZero() {
        val zeroI = g371.copy(ratio = 0.0)
        assertTrue(GrindingCalculator.fromFrequency(zeroI, 50.0).errors.any { it.contains("i") })
        assertTrue(GrindingCalculator.targetFrequency(g371, 0.0, 35.0).errors.any { it.contains("Диаметр") })
        assertTrue(GrindingCalculator.fromFrequency(g371, 0.0).errors.any { it.contains("Частота") })
        val badPulleys = g371.copy(driveMode = GrindingDriveMode.PULLEYS, pulleySpindleMm = 0.0)
        assertNull(GrindingCalculator.ratioOf(badPulleys))
        assertTrue(GrindingCalculator.fromFrequency(badPulleys, 50.0).errors.isNotEmpty())
    }

    @Test fun wearTable_includesCurrentHighlightsAnd50Hz() {
        val p = g371.copy(wheelCurrentMm = 205.0)
        val t = GrindingCalculator.wearTable(p, 10.0)
        assertTrue(t.errors.isEmpty())
        assertTrue(t.rows.isNotEmpty())
        assertTrue(t.rows.first().diameterMm == 250.0)
        assertTrue(t.rows.last().diameterMm == 150.0)
        assertTrue(t.rows.any { it.diameterMm == 205.0 && it.isCurrent })
        val row250 = t.rows.first { it.diameterMm == 250.0 }
        assertEquals(35.08, row250.speedAt50HzMs, 0.05)
        assertEquals(49.89, row250.frequencyHz, 0.1) // v=35 при D=250 — примерно номинальные 50 Гц
    }

    @Test fun simpleProportionMode() {
        val p = g371.copy(simpleProportion = true)
        val r = GrindingCalculator.fromFrequency(p, 40.0)
        assertEquals(2860.0 * 40.0 / 50.0, r.motorRpm!!, 1e-6)
        val t = GrindingCalculator.targetFrequency(p, 250.0, 35.08)
        assertNotNull(t.frequencyHz)
    }

    @Test fun preset3l722_directDrive1460_wheel450() {
        val p = GrindingCalculator.presetProfiles().first { it.name == "3Л722" }
        assertTrue(GrindingCalculator.validateProfile(p).isEmpty())
        val r = GrindingCalculator.fromFrequency(p, 50.0)
        assertTrue(r.errors.isEmpty())
        assertEquals(1.0, r.ratio!!, 1e-9)
        assertEquals(1460.0, r.motorRpm!!, 1e-6)
        assertEquals(1460.0, r.spindleRpm!!, 1e-6)
        assertEquals(34.4, r.speedMs!!, 0.05)
        assertFalse(r.invalid)
        val t = GrindingCalculator.targetFrequency(p, 450.0, 34.4)
        assertEquals(50.0, t.frequencyHz!!, 0.05)
        assertTrue(t.warnings.none { it.severe })
        val wear300 = GrindingCalculator.fromFrequency(p.copy(wheelCurrentMm = 300.0), 50.0)
        assertEquals(22.93, wear300.speedMs!!, 0.05)
        assertFalse(wear300.invalid)
    }

    @Test fun wearPercentAndDiameterWarning() {
        val p = g371 // 250 → 150 мм, диапазон 100 мм
        assertEquals(0.0, GrindingCalculator.wearPercent(p, 250.0)!!, 1e-9)
        assertEquals(50.0, GrindingCalculator.wearPercent(p, 200.0)!!, 1e-9)
        assertEquals(110.0, GrindingCalculator.wearPercent(p, 140.0)!!, 1e-9)
        val worn = GrindingCalculator.diameterWearWarning(p, 140.0)!!
        assertTrue(worn.severe)
        assertTrue(worn.message.contains("изношен") && worn.message.contains("110"))
        val near = GrindingCalculator.diameterWearWarning(p, 155.0)!!
        assertFalse(near.severe)
        assertTrue(near.message.contains("95") && near.message.contains("предельном"))
        assertNull(GrindingCalculator.diameterWearWarning(p, 200.0))
        val t = GrindingCalculator.wearTable(p.copy(wheelCurrentMm = 140.0), 10.0)
        assertTrue(t.warnings.any { it.severe && it.message.contains("изношен") })
    }

    @Test fun presets_threeProfiles() {
        val list = GrindingCalculator.presetProfiles()
        assertEquals(3, list.size)
        assertEquals(listOf("3Г71", "3Л722", "Свой станок"), list.map { it.name })
    }

    @Test fun profileValidation() {
        assertTrue(GrindingCalculator.validateProfile(g371).isEmpty())
        assertTrue(GrindingCalculator.validateProfile(g371.copy(name = " ")).isNotEmpty())
        assertTrue(GrindingCalculator.validateProfile(g371.copy(ratio = 0.0)).isNotEmpty())
        assertTrue(GrindingCalculator.validateProfile(g371.copy(wheelMinMm = 300.0)).isNotEmpty())
    }
}
