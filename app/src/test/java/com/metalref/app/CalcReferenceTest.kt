package com.metalref.app

import com.metalref.app.domain.calc.UnitConverter
import com.metalref.app.domain.calc.WeightCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcReferenceTest {

    @Test fun weight_round_steel_d10() {
        // ГОСТ 2590: круг Ø10, сталь 7,85 г/см³ → 0,617 кг/м (расчёт 0,6165)
        val r = WeightCalculator.calculate("circle", 10.0, 0.0, 0.0, 7.85, 1.0, 1)!!
        assertEquals(78.5398, r.areaMm2, 0.001)
        assertEquals(0.6165, r.massPerMeterKg, 0.001)
        assertEquals(6.045, r.weightN, 0.01)
    }

    @Test fun weight_pipe_20x2_steel() {
        // Труба 20×2 (ГОСТ 3262): 0,888 кг/м
        val r = WeightCalculator.calculate("pipe", 20.0, 2.0, 0.0, 7.85, 1.0, 1)!!
        assertEquals(113.097, r.areaMm2, 0.01)
        assertEquals(0.888, r.massPerMeterKg, 0.002)
    }

    @Test fun weight_rect_pipe_40x20x2_steel() {
        val r = WeightCalculator.calculate("rectpipe", 40.0, 20.0, 2.0, 7.85, 1.0, 1)!!
        assertEquals(224.0, r.areaMm2, 0.001)
        assertEquals(1.7584, r.massPerMeterKg, 0.001)
        assertNull(WeightCalculator.areaMm2("rectpipe", 40.0, 20.0, 25.0))
    }

    @Test fun converter_exact_factors() {
        assertEquals(25.4, UnitConverter.convert("length", 1.0, "дюйм", "мм"), 1e-9)
        assertEquals(0.45359237, UnitConverter.convert("mass", 1.0, "фунт", "кг"), 1e-12)
        assertEquals(6894.757293168, UnitConverter.convert("pressure", 1.0, "psi", "Па"), 1e-6)
        assertEquals(212.0, UnitConverter.convert("temp", 100.0, "°C", "°F"), 1e-9)
        assertEquals(273.15, UnitConverter.convert("temp", 0.0, "°C", "K"), 1e-9)
        assertEquals(1.3596216, UnitConverter.convert("power", 1.0, "кВт", "л.с. (метрич.)"), 1e-5)
        assertEquals(9.80665, UnitConverter.convert("torque", 1.0, "кгс·м", "Н·м"), 1e-9)
        assertEquals(1000.0, UnitConverter.convert("volume", 1.0, "м³", "л"), 1e-9)
        assertEquals(1e6, UnitConverter.convert("area", 1.0, "м²", "мм²"), 1e-6)
        assertEquals(3.6, UnitConverter.convert("speed", 1.0, "м/с", "км/ч"), 1e-9)
    }

    @Test fun sortament_ibeam_channel() {
        assertEquals(21.0, WeightCalculator.IBEAMS["20"]!!, 1e-9)
        assertEquals(57.0, WeightCalculator.IBEAMS["40"]!!, 1e-9)
        assertEquals(8.59, WeightCalculator.CHANNELS["10П"]!!, 1e-9)
        assertEquals(48.3, WeightCalculator.CHANNELS["40П"]!!, 1e-9)
    }
    @Test fun converter_hardness_astmE140() {
        assertEquals(302.0, UnitConverter.convert("hardness", 30.0, "HRC", "HV"), 1e-6)
        assertEquals(286.0, UnitConverter.convert("hardness", 30.0, "HRC", "HB"), 1e-6)
        assertEquals(392.0, UnitConverter.convert("hardness", 40.0, "HRC", "HV"), 1e-6)
        assertEquals(371.0, UnitConverter.convert("hardness", 40.0, "HRC", "HB"), 1e-6)
        assertEquals(30.0, UnitConverter.convert("hardness", 302.0, "HV", "HRC"), 1e-6)
        assertEquals(20.0, UnitConverter.convert("hardness", 226.0, "HB", "HRC"), 1e-6)
        assertEquals(697.0, UnitConverter.convert("hardness", 60.0, "HRC", "HV"), 1e-6)
        assertTrue(UnitConverter.convert("hardness", 10.0, "HRC", "HV").isNaN())
    }

    @Test fun converter_roughness_approx() {
        assertEquals(6.4, UnitConverter.convert("roughness", 1.6, "Ra", "Rz"), 1e-9)
        assertEquals(1.575, UnitConverter.convert("roughness", 6.3, "Rz", "Ra"), 1e-9)
    }
    @Test fun sortament_angle_pipe() {
        assertEquals(3.77, WeightCalculator.ANGLES["50×5"]!!, 1e-9)
        assertEquals(12.25, WeightCalculator.ANGLES["100×8"]!!, 1e-9)
        assertEquals(4.88, WeightCalculator.PIPES["DN50×3.5"]!!, 1e-9)
        assertEquals(10.85, WeightCalculator.PIPES["DN100×4.0"]!!, 1e-9)
    }
}
