package com.metalref.app

import com.metalref.app.domain.calc.CuttingModesReference
import com.metalref.app.domain.calc.RoughnessCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CuttingAuxTest {
    @Test fun roughness_raAndFeed() {
        assertEquals(6.25, RoughnessCalculator.raUm(0.2, 0.8)!!, 1e-9)
        assertEquals(0.1011928851, RoughnessCalculator.maxFeedMm(1.6, 0.8)!!, 1e-9)
        assertEquals(25.0, RoughnessCalculator.rzUm(6.25), 1e-9)
        assertTrue(RoughnessCalculator.raUm(0.0, 0.8) == null)
        assertTrue(RoughnessCalculator.maxFeedMm(1.6, 0.0) == null)
    }

    @Test fun modes_rpmRanges() {
        val n = CuttingModesReference.rpm(10.0, 31.4159265)
        assertEquals(1000.0, n!!, 1e-3)
        val hss = CuttingModesReference.rpmRange(10.0, "20–35")!!
        assertEquals(636.62, hss.first, 0.05)
        assertEquals(1114.08, hss.second, 0.05)
        val op = CuttingModesReference.operation("ream")
        assertNotNull(op.rows.firstOrNull { it.material == "Алюминий" })
        assertTrue(op.allowance.contains("Припуск"))
        assertEquals(3, CuttingModesReference.OPERATIONS.size)
    }
}
