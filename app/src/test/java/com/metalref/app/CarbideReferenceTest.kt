package com.metalref.app

import com.metalref.app.domain.inserts.CarbideReference
import com.metalref.app.domain.inserts.InsertReference
import org.junit.Assert.assertTrue
import org.junit.Test

class CarbideReferenceTest {
    @Test fun searchIsoByMaterial() {
        val r = CarbideReference.searchIso("чугун")
        assertTrue(r.any { it.code == "K" })
    }
    @Test fun searchGostByMark() {
        val r = CarbideReference.searchGost("ВК8")
        assertTrue(r.size == 1 && r.first().mark == "ВК8")
        assertTrue(CarbideReference.searchGost("Т15К6").isNotEmpty())
    }
    @Test fun searchChipbreakerByTask() {
        val r = CarbideReference.searchChipbreakers("нержавеющ")
        assertTrue(r.isNotEmpty())
        assertTrue(CarbideReference.searchChipbreakers("черновая").isNotEmpty())
        assertTrue(CarbideReference.searchChipbreakers("алюмин").isNotEmpty())
    }
    @Test fun fixingAndDecode() {
        assertTrue(CarbideReference.searchFixings("G").any { it.code == 'G' })
        val decode = InsertReference.decode("CNMG 120408")
        assertTrue(decode != null && decode.any { it.contains("двух сторон") })
        val knux = InsertReference.decode("KNUX 160405")
        assertTrue(knux != null && knux.any { it.contains("Специальное") || it.contains("специальное") })
    }
}
