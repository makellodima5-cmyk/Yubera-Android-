package com.yubera.app.features.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileCollectionCoverPolicyTest {
    @Test
    fun emptyCollectionHasNoCover() {
        assertEquals(null, selectCollectionCoverId("collection", emptyList(), 0L))
    }

    @Test
    fun coverIsStableForAllTimesWithinSameUtcDay() {
        val before = selectCollectionCoverId("collection-1", listOf("a", "b", "c"), 1_000L)
        val later = selectCollectionCoverId("collection-1", listOf("c", "a", "b"), 86_399_999L)
        assertEquals(before, later)
    }

    @Test
    fun coverChangesOnAdjacentUtcDaysWhenAlternativesExist() {
        val dayOne = selectCollectionCoverId("collection-1", listOf("a", "b", "c"), 1_000L)
        val dayTwo = selectCollectionCoverId("collection-1", listOf("a", "b", "c"), 86_401_000L)
        assertNotNull(dayOne)
        assertNotNull(dayTwo)
        assertFalse(dayOne == dayTwo)
    }

    @Test
    fun sameCollectionAndMembershipProduceSameCoverOnDifferentDevices() {
        val ids = listOf("anime-a", "anime-b", "anime-c", "anime-d")
        val firstDevice = selectCollectionCoverId("public-collection-id", ids, 1_700_000_000_000L)
        val secondDevice = selectCollectionCoverId("public-collection-id", ids.reversed(), 1_700_000_000_000L)
        assertEquals(firstDevice, secondDevice)
    }

    @Test
    fun singleItemCollectionKeepsSameCoverEveryDay() {
        val firstDay = selectCollectionCoverId("only-one", listOf("a"), 1_000L)
        val nextDay = selectCollectionCoverId("only-one", listOf("a"), 86_401_000L)
        assertEquals("a", firstDay)
        assertEquals(firstDay, nextDay)
    }

    @Test
    fun coverSelectionDoesNotDependOnDevicePosterCache() {
        val incompleteCatalog = resolveCollectionCoverSelection(
            collectionId = "c", animeIds = listOf("one", "two"), catalog = listOf(anime("one", null)),
            nowEpochMillis = 1_000L, savedSelection = null
        )
        val completeCatalog = resolveCollectionCoverSelection(
            collectionId = "c", animeIds = listOf("one", "two"), catalog = listOf(anime("one", "https://image.example/one.webp"), anime("two", "https://image.example/two.webp")),
            nowEpochMillis = 1_000L, savedSelection = null
        )
        assertEquals(incompleteCatalog.selection?.animeId, completeCatalog.selection?.animeId)
        assertTrue(incompleteCatalog.selection?.animeId?.let { it in listOf("one", "two") } == true)
    }

    @Test
    fun catalogPosterFingerprintChangesWhenCatalogLoadsOrPosterBecomesAvailable() {
        val emptyCatalogKey = collectionCoverCatalogKey(emptyList())
        val catalogWithoutPosterKey = collectionCoverCatalogKey(listOf(anime("one", null)))
        val catalogWithPosterKey = collectionCoverCatalogKey(listOf(anime("one", "https://img.example/one.webp")))

        assertFalse(emptyCatalogKey == catalogWithoutPosterKey)
        assertFalse(catalogWithoutPosterKey == catalogWithPosterKey)
    }

    @Test
    fun utcDayUsesUtcEpochBoundaries() {
        assertEquals(0L, collectionCoverUtcDay(86_399_999L))
        assertEquals(1L, collectionCoverUtcDay(86_400_000L))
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
