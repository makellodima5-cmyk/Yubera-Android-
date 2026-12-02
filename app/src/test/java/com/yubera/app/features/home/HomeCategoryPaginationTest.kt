package com.yubera.app.features.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeCategoryPaginationTest {
    @Test
    fun pageSizeIsFiftyAndCountsAreStableAtBoundaries() {
        assertEquals(1, homeCategoryPageCount(0))
        assertEquals(1, homeCategoryPageCount(50))
        assertEquals(2, homeCategoryPageCount(51))
        assertEquals(2, homeCategoryPageCount(100))
        assertEquals(3, homeCategoryPageCount(101))
    }

    @Test
    fun pagesContainFiftyItemsExceptLastPage() {
        val values = (0 until 101).toList()
        assertEquals((0 until 50).toList(), homeCategoryPage(values, 0))
        assertEquals((50 until 100).toList(), homeCategoryPage(values, 1))
        assertEquals(listOf(100), homeCategoryPage(values, 2))
    }

    @Test
    fun pageIndexIsClamped() {
        val values = (0 until 60).toList()
        assertEquals((0 until 50).toList(), homeCategoryPage(values, -5))
        assertEquals((50 until 60).toList(), homeCategoryPage(values, 99))
    }
}
