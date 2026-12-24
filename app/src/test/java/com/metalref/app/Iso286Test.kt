package com.metalref.app

import com.metalref.app.domain.tolerance.Iso286
import org.junit.Assert.assertEquals
import org.junit.Test

class Iso286Test {
    @Test fun hole30H7_shaft30g6_matches_ISO286() {
        val r = Iso286.calculate(30.0, 7, 6, "H", "g")
        // ISO 286: IT7=21 мкм, IT6=13 мкм, es(g)=-7 мкм; H7 30.000..30.021, g6 29.980..29.993
        assertEquals(21, r.holeItUm)
        assertEquals(13, r.shaftItUm)
        assertEquals(30.000, r.holeMin, 1e-9)
        assertEquals(30.021, r.holeMax, 1e-9)
        assertEquals(29.980, r.shaftMin, 1e-9)
        assertEquals(29.993, r.shaftMax, 1e-9)
        assertEquals(0.007, r.minGap, 1e-9)
        assertEquals(0.041, r.maxGap, 1e-9)
        assertEquals("Посадка с зазором", r.fitName)
    }

    @Test fun hole25H7_shaft25h6_clearance() {
        // IT7=21 мкм, IT6=13 мкм; H7 25.000..25.021, h6 24.987..25.000
        val r = Iso286.calculate(25.0, 7, 6, "H", "h")
        assertEquals(21, r.holeItUm)
        assertEquals(13, r.shaftItUm)
        assertEquals(25.000, r.holeMin, 1e-9)
        assertEquals(25.021, r.holeMax, 1e-9)
        assertEquals(24.987, r.shaftMin, 1e-9)
        assertEquals(25.000, r.shaftMax, 1e-9)
    }
    @Test fun shaft30_js6_isSymmetric() {
        val r = Iso286.calculate(30.0, 7, 6, "H", "js")
        assertEquals(29.9935, r.shaftMin, 1e-9)
        assertEquals(30.0065, r.shaftMax, 1e-9)
    }

    @Test fun shaft30_k6_matchesISO286() {
        // 30 k6: ei=+2, IT6=13 -> +2..+15 мкм
        val r = Iso286.calculate(30.0, 7, 6, "H", "k")
        assertEquals(30.002, r.shaftMin, 1e-9)
        assertEquals(30.015, r.shaftMax, 1e-9)
        assertEquals("Переходная посадка", r.fitName)
    }

    @Test fun shaft30_m6_n6_p6_matchISO286() {
        val m = Iso286.calculate(30.0, 7, 6, "H", "m")
        assertEquals(30.008, m.shaftMin, 1e-9)
        assertEquals(30.021, m.shaftMax, 1e-9)
        val n = Iso286.calculate(30.0, 7, 6, "H", "n")
        assertEquals(30.015, n.shaftMin, 1e-9)
        assertEquals(30.028, n.shaftMax, 1e-9)
        val p = Iso286.calculate(30.0, 7, 6, "H", "p")
        assertEquals(30.022, p.shaftMin, 1e-9)
        assertEquals(30.035, p.shaftMax, 1e-9)
        assertEquals("Посадка с натягом", p.fitName)
    }

    @Test fun hole30_K7_M7_N7_P7_useDeltaRule() {
        // K7: ES=-ei(k)+Δ = -2+8=+6, EI=-15 мкм
        val k = Iso286.calculate(30.0, 7, 6, "K", "h")
        assertEquals(29.985, k.holeMin, 1e-9)
        assertEquals(30.006, k.holeMax, 1e-9)
        // M7: ES=-8+8=0, EI=-21 мкм
        val m = Iso286.calculate(30.0, 7, 6, "M", "h")
        assertEquals(29.979, m.holeMin, 1e-9)
        assertEquals(30.000, m.holeMax, 1e-9)
        // N7: ES=-15+8=-7, EI=-28 мкм
        val n = Iso286.calculate(30.0, 7, 6, "N", "h")
        assertEquals(29.972, n.holeMin, 1e-9)
        assertEquals(29.993, n.holeMax, 1e-9)
        // P7: ES=-22+8=-14, EI=-35 мкм
        val p = Iso286.calculate(30.0, 7, 6, "P", "h")
        assertEquals(29.965, p.holeMin, 1e-9)
        assertEquals(29.986, p.holeMax, 1e-9)
        assertEquals("Посадка с натягом", p.fitName)
    }

    @Test fun hole30_JS7_symmetric() {
        val r = Iso286.calculate(30.0, 7, 6, "JS", "h")
        assertEquals(29.9895, r.holeMin, 1e-9)
        assertEquals(30.0105, r.holeMax, 1e-9)
    }
}
