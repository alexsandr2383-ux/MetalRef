package com.metalref.app

import com.metalref.app.domain.inserts.InsertReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InsertReferenceTest {
    @Test fun searchByInsert() {
        val r = InsertReference.search("CNMG")
        assertTrue(r.isNotEmpty())
        assertTrue(r.all { it.code.contains("CNMG") })
    }
    @Test fun searchByHolder() {
        val r = InsertReference.search("PCLNR")
        assertTrue(r.any { it.code == "CNMG 120408" || it.code == "CNMG 120412" })
    }
    @Test fun searchMill() {
        val r = InsertReference.search("400R", "Фрезерование")
        assertTrue(r.any { it.code.startsWith("APMT 1604") })
    }
    @Test fun decodeCode() {
        assertNotNull(InsertReference.decode("CNMG 120408"))
    }
    @Test fun seriesGrouping() {
        assertEquals("CNMG", InsertReference.seriesOf("CNMG 120408"))
        assertEquals("KNUX", InsertReference.seriesOf("KNUX 160405"))
        assertEquals("16ER", InsertReference.seriesOf("16ER AG60"))
        assertEquals("MGMN", InsertReference.seriesOf("MGMN 300"))
        assertEquals("ZTFD", InsertReference.seriesOf("ZTFD 0303-MG"))
    }
    @Test fun commonSeriesPresent() {
        val codes = InsertReference.INSERTS.map { it.code }
        listOf("WNMG 080408", "DCMT 11T304", "KNUX 160405", "KNUX 160410",
            "MGMN 300", "MGGN 300", "MRMN 300", "ZTFD 0303-MG").forEach {
            assertTrue("Нет пластины $it", codes.contains(it))
        }
    }
    @Test fun groovingKind() {
        val r = InsertReference.search("", "Канавки")
        assertTrue(r.size >= 10)
        assertTrue(r.any { it.code.startsWith("MGMN") })
        assertTrue(r.any { it.code.startsWith("ZTFD") })
    }
    @Test fun decodeKnux() {
        assertNotNull(InsertReference.decode("KNUX 160405"))
    }
}
