package com.metalref.app

import com.metalref.app.domain.search.AppSearch
import com.metalref.app.domain.steel.SteelReference
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchTest {
    @Test fun searchSteelAndSections() {
        assertTrue(SteelReference.search("40Х").any { it.din.contains("41Cr4") })
        assertTrue(AppSearch.searchSections("шероховатость").any { it.route == "cutting" })
        assertTrue(AppSearch.searchAll("45").any { it.category == "Стали" })
    }
    @Test fun searchInsertsCarbidesAndThreads() {
        val ins = AppSearch.searchAll("CNMG")
        assertTrue(ins.any { it.category == "Пластины" && it.title == "CNMG" })
        val carb = AppSearch.searchAll("ВК8")
        assertTrue(carb.any { it.category.startsWith("Марки ГОСТ") })
        assertTrue(AppSearch.searchAll("KNUX").any { it.category == "Пластины" })
        assertTrue(AppSearch.searchAll("метрическая").any { it.category == "Резьбы" })
    }
    @Test fun emptyAndNoResults() {
        assertTrue(AppSearch.searchAll("").isEmpty())
        assertTrue(AppSearch.searchAll("zzzzzz").isEmpty())
    }
}
