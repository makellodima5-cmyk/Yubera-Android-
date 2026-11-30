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
    fun coverIsStableForAllTimesWithinSameUtcHour() {
        val before = selectCollectionCoverId("collection-1", listOf("a", "b", "c"), 1_000L)
        val later = selectCollectionCoverId("collection-1", listOf("c", "a", "b"), 3_599_999L)
        assertEquals(before, later)
    }

    @Test
    fun coverChangesAtUtcHourAndDoesNotRepeatOnAdjacentHoursWhenAlternativesExist() {
        val hourOne = selectCollectionCoverId("collection-1", listOf("a", "b", "c"), 10_000L)
        val hourTwo = selectCollectionCoverId("collection-1", listOf("a", "b", "c"), 3_610_000L)
        assertNotNull(hourOne)
        assertNotNull(hourTwo)
        assertFalse(hourOne == hourTwo)
    }

    @Test
    fun sameCollectionAndMembershipProduceSameCoverOnDifferentDevices() {
        val ids = listOf("anime-a", "anime-b", "anime-c", "anime-d")
        val firstDevice = selectCollectionCoverId("public-collection-id", ids, 1_700_000_000_000L)
        val secondDevice = selectCollectionCoverId("public-collection-id", ids.reversed(), 1_700_000_000_000L)
        assertEquals(firstDevice, secondDevice)
    }

    @Test
    fun singleItemCollectionKeepsSameCoverEveryHour() {
        val firstHour = selectCollectionCoverId("only-one", listOf("a"), 1_000L)
        val nextHour = selectCollectionCoverId("only-one", listOf("a"), 3_601_000L)
        assertEquals("a", firstHour)
        assertEquals(firstHour, nextHour)
    }

    @Test
    fun collectionMembershipFiltersOutCatalogItemsWithoutPosters() {
        val selected = chooseCollectionCover(
            collectionId = "c",
            animeIds = listOf("one", "two"),
            catalog = listOf(anime("one", null), anime("two", "https://image.example/two.webp"), anime("three", "https://image.example/three.webp")),
            nowEpochMillis = 1_000L
        )
        assertEquals("two", selected)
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
    fun utcHourUsesUtcEpochBoundaries() {
        assertEquals(0L, collectionCoverUtcHour(3_599_999L))
        assertEquals(1L, collectionCoverUtcHour(3_600_000L))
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
