package com.metalref.app

import com.metalref.app.domain.thread.ThreadCalculator
import com.metalref.app.domain.thread.ThreadStandardData
import org.junit.Assert.assertEquals
import org.junit.Test

class ThreadCalculatorTest {

    @Test
    fun metric_M10x1_5_basic() {
        val r = ThreadCalculator.calcMetric(10.0, 1.5)
        assertEquals(1.2990, r.profileH, 0.001)
        assertEquals(0.8119, r.profileh, 0.001)
        assertEquals(9.026, r.d2_bolt, 0.001)
        assertEquals(8.160, r.d3_bolt, 0.001)
        assertEquals(8.376, r.D1_nut, 0.001)
        assertEquals(8.43, r.drillHole!!, 0.001)
        assertEquals(8.63, r.drillViscous!!, 0.01)
        assertEquals(5.3, r.engagementMin!!, 0.1)
        assertEquals(15.9, r.engagementMax!!, 0.1)
    }

    @Test
    fun metric_M10x1_5_tolerances_6g_6H() {
        val t = ThreadCalculator.metricTolerance(10.0, 1.5, "6g", "6H")
        assertEquals(-0.032, t.es, 1e-9)
        assertEquals(0.0, t.ei, 1e-9)
        assertEquals(0.132, t.Td2, 1e-9)
        assertEquals(0.180, t.TD2, 1e-9)
        assertEquals(0.236, t.Td, 1e-9)
        assertEquals(0.300, t.TD1, 1e-9)
        assertEquals(9.968, t.dMax, 0.001)
        assertEquals(9.732, t.dMin, 0.001)
        assertEquals(8.994, t.d2Max, 0.001)
        assertEquals(8.862, t.d2Min, 0.001)
        assertEquals(9.026, t.nutD2Min, 0.001)
        assertEquals(9.206, t.nutD2Max, 0.001)
        assertEquals(8.376, t.D1Min, 0.001)
        assertEquals(8.676, t.D1Max, 0.001)
    }

    @Test
    fun metric_M6x1_drill_and_coarse() {
        val r = ThreadCalculator.calcMetric(6.0, 1.0)
        assertEquals(true, r.isCoarse)
        assertEquals(4.95, r.drillHole!!, 0.001) // ГОСТ 19257-73, табл. 1
        assertEquals(4.917, r.D1_nut, 0.001)
    }

    @Test
    fun bsp_G1_2() {
        val t = ThreadStandardData.BSP.first { it.designation == "G 1/2" }
        val r = ThreadCalculator.calcBsp(t)
        assertEquals(1.814, r.pitch, 0.001)
        assertEquals(19.793, r.d2_bolt, 0.001)
        assertEquals(18.631, r.D1_nut, 0.002)
        assertEquals(1.743, r.profileH, 0.001)
    }

    @Test
    fun inch_1_4_20() {
        val t = ThreadStandardData.UNC.first { it.designation == "1/4-20 UNC" }
        val r = ThreadCalculator.calcInch(t)
        assertEquals(5.525, r.d2_bolt, 0.001)
        assertEquals(4.975, r.D1_nut, 0.001)
        assertEquals(5.1, r.drillHole!!, 0.001)
    }

    @Test
    fun trap_Tr20x4() {
        val r = ThreadCalculator.calcTrap(20.0, 4.0)
        assertEquals(18.0, r.d2_bolt, 0.001)
        assertEquals(15.5, r.d3_bolt, 0.001)
        assertEquals(16.0, r.D1_nut, 0.001)
        assertEquals(2.0, r.profileh, 0.001)
        assertEquals(16.0, r.drillHole!!, 0.001)
        assertEquals(true, r.note!!.contains("20.5"))
    }

    @Test
    fun metric_M6x1_tolerances_match_ISO965() {
        val t = ThreadCalculator.metricTolerance(6.0, 1.0, "6g", "6H")
        assertEquals(-0.026, t.es, 1e-9)
        assertEquals(0.112, t.Td2, 1e-9)
        assertEquals(0.150, t.TD2, 1e-9)
        assertEquals(0.180, t.Td, 1e-9)
        assertEquals(0.236, t.TD1, 1e-9)
        assertEquals(5.324, t.d2Max, 0.001)
        assertEquals(5.212, t.d2Min, 0.001)
        assertEquals(5.500, t.nutD2Max, 0.001)
        assertEquals(5.153, t.D1Max, 0.001)
    }

    @Test
    fun metric_M8x1_25_tolerances_match_ISO965() {
        val t = ThreadCalculator.metricTolerance(8.0, 1.25, "6g", "6H")
        assertEquals(0.118, t.Td2, 1e-9)
        assertEquals(0.160, t.TD2, 1e-9)
        assertEquals(0.212, t.Td, 1e-9)
        assertEquals(0.265, t.TD1, 1e-9)
    }

    @Test
    fun metric_M12_M16_tolerances_match_ISO965() {
        val t12 = ThreadCalculator.metricTolerance(12.0, 1.75, "6g", "6H")
        assertEquals(0.150, t12.Td2, 1e-9)
        assertEquals(0.200, t12.TD2, 1e-9)
        assertEquals(0.265, t12.Td, 1e-9)
        assertEquals(0.335, t12.TD1, 1e-9)
        val t16 = ThreadCalculator.metricTolerance(16.0, 2.0, "6g", "6H")
        assertEquals(0.160, t16.Td2, 1e-9)
        assertEquals(0.212, t16.TD2, 1e-9)
        assertEquals(0.280, t16.Td, 1e-9)
        assertEquals(0.375, t16.TD1, 1e-9)
    }
}
