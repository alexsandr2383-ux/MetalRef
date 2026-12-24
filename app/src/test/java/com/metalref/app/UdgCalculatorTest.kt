package com.metalref.app

import com.metalref.app.domain.udg.UdgCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UdgCalculatorTest {

    private val plates = UdgCalculator.DEFAULT_PLATES
    private val gears = UdgCalculator.DEFAULT_GEARS

    @Test
    fun simple_z30_N40() {
        val r = UdgCalculator.simpleResult(30, 40, plates)
        assertEquals(1, r.q)
        assertEquals(1, r.fractionNum)
        assertEquals(3, r.fractionDen)
        val best = r.best
        assertNotNull(best)
        assertEquals(1, best!!.q)
        assertTrue(r.options.any { it.H == 24 && it.k == 8 })
        assertTrue(r.options.all { it.k * 3 == it.H })
    }

    @Test
    fun simple_impossible_z63() {
        val r = UdgCalculator.simpleResult(63, 40, plates)
        assertTrue(r.options.isEmpty())
        assertEquals(63, r.requiredDenominator)
    }

    @Test
    fun angle_15deg_N40() {
        val r = UdgCalculator.angleResult(40, "15", plates)
        assertNotNull(r)
        assertTrue(r!!.exactExists)
        val best = r.options.first()
        assertEquals(1, best.q)
        assertEquals(10, best.k)
        assertEquals(15, best.H)
        assertEquals(15.0, best.actualDeg, 1e-9)
    }

    @Test
    fun diff_z63_finds_z0_and_gears() {
        val r = UdgCalculator.diffCandidates(63, 40, plates, gears)
        assertTrue(r.isNotEmpty())
        val c = r.first { it.z0 == 64 }
        assertEquals(0.625, c.ratio, 1e-9)
        assertTrue(c.combos.any { it.pairs == listOf(25 to 40) })
        assertEquals(10, c.simple.k)
        assertEquals(16, c.simple.H)
    }

    @Test
    fun parse_numbers() {
        assertEquals(listOf(15, 24, 54), UdgCalculator.parseInts("15, 24;54"))
        assertFalse(UdgCalculator.parseInts("").isNotEmpty())
    }
    @Test
    fun simple_N24_not40() {
        // N=24, z=10: 24/10 = 2 + 2/5 -> на диске 20 отверстий k=8
        val r = UdgCalculator.simpleResult(10, 24, plates)
        assertEquals(2, r.q)
        assertEquals(2, r.fractionNum)
        assertEquals(5, r.fractionDen)
        assertTrue(r.options.any { it.H == 20 && it.k == 8 })
    }

    @Test
    fun angle_15deg_N24_isExactOneTurn() {
        val r = UdgCalculator.angleResult(24, "15", plates)
        assertNotNull(r)
        val best = r!!.options.first()
        assertEquals(1, best.q)
        assertEquals(0, best.k)
        assertTrue(best.exact)
        assertEquals(15.0, best.actualDeg, 1e-9)
    }

    @Test
    fun parse_numbers_edgeCases() {
        assertTrue(UdgCalculator.parseInts("0, -5, abc").isEmpty())
        assertEquals(listOf(54, 54), UdgCalculator.parseInts("54,54"))
    }
}
