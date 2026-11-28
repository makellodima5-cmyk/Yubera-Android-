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
    @Test
    fun catalogPosterFingerprintChangesWhenCatalogLoadsOrPosterBecomesAvailable() {
        val emptyCatalogKey = collectionCoverCatalogKey(emptyList())
        val catalogWithoutPosterKey = collectionCoverCatalogKey(listOf(anime("one", null)))
        val catalogWithPosterKey = collectionCoverCatalogKey(listOf(anime("one", "https://img.example/one.webp")))

        assertFalse(emptyCatalogKey == catalogWithoutPosterKey)
        assertFalse(catalogWithoutPosterKey == catalogWithPosterKey)
    }

    private fun anime(id: String, posterUrl: String?) = com.yubera.app.core.catalog.AnimeCatalogItem(
        id = id,
        title = id,
        englishTitle = null,
        originalTitle = "",
        year = 0,
        episodes = 0,
        rating = null,
        genres = emptyList(),
        status = "",
        description = "",
        posterUrl = posterUrl,
        bannerUrl = null,
        kind = null,
        ageRating = null,
        nextEpisodeAt = null,
        episodesAired = null,
        airedOn = null,
        studios = emptyList(),
        youtubeTrailerId = null,
        kodikAvailable = true
    )

}

}
