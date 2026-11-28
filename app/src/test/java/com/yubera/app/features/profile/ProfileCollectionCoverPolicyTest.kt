package com.yubera.app.features.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileCollectionCoverPolicyTest {
    @Test
    fun emptyCollectionHasNoCover() {
        assertEquals(null, selectCollectionCoverId(emptyList(), null, 0L, 1_000L))
    }

    @Test
    fun coverRemainsStableForOneHour() {
        val result = selectCollectionCoverId(listOf("a", "b"), "a", 1_000L, 1_000L + 3_599_999L)
        assertEquals("a", result?.id)
        assertFalse(result!!.shouldPersist)
    }

    @Test
    fun coverRotatesAfterHourAndAvoidsImmediateRepeat() {
        val result = selectCollectionCoverId(listOf("a", "b", "c"), "a", 1_000L, 3_601_001L)
        assertNotNull(result)
        assertTrue(result!!.id in listOf("b", "c"))
        assertTrue(result.shouldPersist)
    }

    @Test
    fun unavailableOldCoverIsReplacedFromAvailablePosterIds() {
        val result = selectCollectionCoverId(listOf("new"), "removed", 1_000L, 1_001L)
        assertEquals("new", result?.id)
        assertTrue(result!!.shouldPersist)
    }

    @Test
    fun clockMovingBackDoesNotReuseInvalidTimedSelection() {
        val result = selectCollectionCoverId(listOf("a", "b"), "a", 10_000L, 9_000L)
        assertTrue(result!!.shouldPersist)
        assertTrue(result.id in listOf("a", "b"))
    }
}

    @Test
    fun coverSelectionCanBeRecomputedWhenCatalogPosterSetChanges() {
        val initialCatalogPosterIds = listOf("a" to "poster-a")
        val updatedCatalogPosterIds = initialCatalogPosterIds + ("b" to "poster-b")

        assertFalse(initialCatalogPosterIds == updatedCatalogPosterIds)
        val initial = selectCollectionCoverId(
            availableIds = initialCatalogPosterIds.map { it.first },
            oldId = null,
            oldTime = 0L,
            now = 1_000L
        )
        val afterCatalogLoad = selectCollectionCoverId(
            availableIds = updatedCatalogPosterIds.map { it.first },
            oldId = initial?.id,
            oldTime = 1_000L,
            now = 1_001L
        )

        assertNotNull(afterCatalogLoad)
        assertTrue(afterCatalogLoad!!.id in updatedCatalogPosterIds.map { it.first })
    }
}
