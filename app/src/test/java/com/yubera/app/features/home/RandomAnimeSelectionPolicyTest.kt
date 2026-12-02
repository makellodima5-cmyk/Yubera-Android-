package com.yubera.app.features.home

import com.yubera.app.core.catalog.AnimeCatalogItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RandomAnimeSelectionPolicyTest {
    @Test
    fun chooseAvoidsPreviousTitleWhenAnotherCandidateExists() {
        val first = anime("one")
        val second = anime("two")

        assertEquals(second.id, RandomAnimeSelectionPolicy.choose(listOf(first, second), first.id)?.id)
    }

    @Test
    fun chooseCanRepeatWhenOnlyPreviousTitleIsAvailable() {
        val only = anime("one")

        assertEquals(only.id, RandomAnimeSelectionPolicy.choose(listOf(only), only.id)?.id)
    }

    @Test
    fun chooseRejectsItemsWithoutRequiredCardData() {
        val noPoster = anime("no-poster").copy(posterUrl = null)
        val noTitle = anime("no-title").copy(title = " ")

        assertNull(RandomAnimeSelectionPolicy.choose(listOf(noPoster, noTitle), null))
    }

    private fun anime(id: String) = AnimeCatalogItem(
        id = id,
        title = "Title $id",
        englishTitle = null,
        originalTitle = "Original $id",
        year = 2025,
        episodes = 12,
        rating = 8.5,
        genres = listOf("Action"),
        status = "released",
        description = "Description",
        posterUrl = "https://example.test/$id.webp",
        bannerUrl = null,
        kind = "TV",
        ageRating = null,
        nextEpisodeAt = null,
        episodesAired = 12,
        airedOn = null,
        studios = emptyList(),
        youtubeTrailerId = null,
        kodikAvailable = true
    )
}
