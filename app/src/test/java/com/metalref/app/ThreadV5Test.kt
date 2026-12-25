package com.metalref.app

import com.metalref.app.domain.thread.SpecialThreadCalculator
import com.metalref.app.domain.thread.SpecialThreadData
import com.metalref.app.domain.thread.ThreadCalculator
import com.metalref.app.domain.thread.ThreadCuttingCalculator
import com.metalref.app.domain.thread.ThreadStandardData
import com.metalref.app.domain.thread.UniversalThreadCalculator
import com.metalref.app.domain.thread.UniversalThreadType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreadV5Test {
    @Test fun universal_metric_m10x15() {
        val u = UniversalThreadCalculator.calculate(UniversalThreadType.METRIC60, 10.0, 1.5)!!
        assertEquals(1.299038, u.profileH, 1e-5)
        assertEquals(0.811899, u.profileh, 1e-5)
        assertEquals(9.026, u.d2, 1e-3)
        assertEquals(8.160, u.d3, 1e-3)
        assertEquals(8.376, u.D1, 1e-3)
        assertEquals("M10×1.5", u.designation)
        assertNotNull(ThreadCalculator.calcUniversal(u))
    }
    @Test fun universal_inch_pipe_trap() {
        val inch = UniversalThreadCalculator.calculate(UniversalThreadType.INCH60, 25.4, 25.4 / 13.0)!!
        assertEquals(24.131, inch.d2, 0.002)
        val pipe = UniversalThreadCalculator.calculate(UniversalThreadType.PIPE55, 20.955, 25.4 / 14.0)!!
        assertEquals(19.793, pipe.d2, 0.002)
        assertEquals(18.631, pipe.D1, 0.002)
        val trap = UniversalThreadCalculator.calculate(UniversalThreadType.TRAP30, 20.0, 4.0)!!
        assertEquals(18.0, trap.d2, 1e-9)
        assertEquals(15.5, trap.d3, 1e-9)
        assertEquals(16.0, trap.D1, 1e-9)
        assertNull(UniversalThreadCalculator.calculate(UniversalThreadType.METRIC60, 10.0, 12.0))
        assertNull(UniversalThreadCalculator.calculate(UniversalThreadType.METRIC60, 0.0, 1.0))
    }
    @Test fun special_conical_and_api() {
        val k = SpecialThreadCalculator.calcConicalK(SpecialThreadData.CONICAL_K.first { it.label == "МК20" })
        assertEquals(20.0, k.d_nom, 1e-9)
        assertEquals(19.026, k.d2_bolt, 1e-9)
        assertEquals(18.376, k.D1_nut, 1e-9)
        val npt = SpecialThreadCalculator.calcNpt(SpecialThreadData.NPT.first { it.label == "NPT1/2" })
        assertEquals(21.336, npt.d_nom, 1e-9)
        assertEquals(14, npt.tpi)
        val bspt = SpecialThreadCalculator.calcBspt(SpecialThreadData.BSPT.first { it.label == "Rc1/2" })
        assertEquals(20.955, bspt.d_nom, 1e-9)
        assertEquals(18.631, bspt.D1_nut, 1e-9)
        val nc = SpecialThreadData.API_GROUPS.first { it.key == "NC" }.sizes.first { it.label == "NC38" }
        val api = SpecialThreadCalculator.calcApi(SpecialThreadData.API_GROUPS.first(), nc)
        assertEquals(48.26, api.d_nom, 1e-9)
        assertEquals(45.08, api.d2_bolt, 1e-9)
        assertEquals(41.91, api.d3_bolt, 1e-9)
    }
    @Test fun cutting_passes_and_speeds() {
        val passes = ThreadCuttingCalculator.calcPasses(0.812)
        assertTrue(passes.size >= 4)
        assertEquals(0.0, passes.last(), 1e-9)
        assertEquals(0.812, passes.sum(), 1e-3)
        val r = ThreadCalculator.calcMetric(10.0, 1.5)
        val c = ThreadCuttingCalculator.calculate(r)
        assertNotNull(c.vcHssMin)
        assertNotNull(c.vcCarbideMin)
        assertTrue(c.passes.last().kind == "пружинный")
        val t = ThreadCuttingCalculator.calculate(ThreadCalculator.calcTrap(20.0, 4.0))
        assertEquals("30° (15°+15°)", t.angleText)
    }
}
