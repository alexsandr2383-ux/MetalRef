package com.metalref.app

import com.metalref.app.domain.tolerance.GdtReference
import org.junit.Assert.assertTrue
import org.junit.Test

class GdtReferenceTest {
    @Test fun searchByRussianNameAndLatin() {
        assertTrue(GdtReference.searchItems("плоскост").any { it.latin == "Flatness" })
        assertTrue(GdtReference.searchItems("concentric").any { it.name.contains("Соосность") })
        assertTrue(GdtReference.searchItems("биение").any { it.category == "Биение" })
    }
    @Test fun rulesSearch() {
        assertTrue(GdtReference.searchRules("база").isNotEmpty())
        assertTrue(GdtReference.searchRules("материала").any { it.title.contains("Ⓜ") })
        assertTrue(GdtReference.searchRules("несуществующий").isEmpty())
    }
    @Test fun itemsHaveExamplesAndCategories() {
        assertTrue(GdtReference.ITEMS.all { it.example.isNotBlank() && it.category in GdtReference.CATEGORIES })
        assertTrue(GdtReference.ITEMS.any { it.datumRequired })
        assertTrue(GdtReference.ITEMS.any { !it.datumRequired })
    }
}
