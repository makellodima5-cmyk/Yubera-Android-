package com.yubera.app.features.my

import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteCarouselLayoutTest {
    @Test
    fun carouselHandlesEmptyAndSingleFavorite() {
        assertEquals(emptyList<Int>(), favoriteCarouselOffsets(0))
        assertEquals(listOf(0), favoriteCarouselOffsets(1))
    }

    @Test
    fun twoFavoritesUseTwoDistinctCyclicPositions() {
        assertEquals(listOf(0, 1), favoriteCarouselOffsets(2))
    }

    @Test
    fun smallAndLargeCollectionsShowOnlyNearestNeighbors() {
        assertEquals(listOf(-1, 0, 1), favoriteCarouselOffsets(3))
        assertEquals(listOf(-1, 0, 1), favoriteCarouselOffsets(4))
        assertEquals(listOf(-2, -1, 0, 1, 2), favoriteCarouselOffsets(5))
        assertEquals(listOf(-2, -1, 0, 1, 2), favoriteCarouselOffsets(20))
    }
}
