package com.yubera.app.features.home

import com.yubera.app.core.catalog.AnimeCatalogItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorialCollectionsPolicyTest {
    private fun anime(id: String, genres: List<String>) = AnimeCatalogItem(
        id = id, title = id, englishTitle = null, originalTitle = id, year = 2024,
        episodes = 12, rating = null, genres = genres, status = "", description = "",
        posterUrl = "https://example.com/$id.jpg", bannerUrl = null, kind = null,
        ageRating = null, nextEpisodeAt = null, episodesAired = null, airedOn = null,
        studios = emptyList(), youtubeTrailerId = null, kodikAvailable = null
    )

    @Test fun battleCollectionMatchesActionGenres() {
        val source = listOf(anime("a", listOf("Action")), anime("b", listOf("Romance")), anime("c", listOf("Military")))
        val result = EditorialCollections.matching(EditorialCollections.themes.first { it.id == "battles" }, source)
        assertEquals(listOf("a", "c"), result.map { it.id })
    }

    @Test fun matchingIsCaseInsensitiveAndSupportsRussianGenreNames() {
        val source = listOf(anime("a", listOf("Фэнтези")), anime("b", listOf("fantasy")), anime("c", listOf("Comedy")) )
        val result = EditorialCollections.matching(EditorialCollections.themes.first { it.id == "fantasy" }, source)
        assertEquals(listOf("a", "b"), result.map { it.id })
    }

    @Test fun resolveKeepsPinnedPosterIdsAndOnlyFillsMissingSlotsWhenCatalogExpands() {
        val theme = EditorialCollections.themes.first { it.id == "battles" }
        val source = listOf(anime("a", listOf("Action")), anime("b", listOf("Action")), anime("c", listOf("Action")), anime("d", listOf("Action")))
        val result = EditorialCollections.resolve(theme, source, storedIds = listOf("b", "a"))
        assertEquals(listOf("b", "a"), result.posterAnime.take(2).map { it.id })
        assertEquals(3, result.posterAnime.size)
        assertEquals(3, result.posterAnime.map { it.id }.distinct().size)
    }

    @Test fun resolvePreservesThreePinnedPosterIdsWhenMoreCandidatesArrive() {
        val theme = EditorialCollections.themes.first { it.id == "battles" }
        val source = listOf(anime("a", listOf("Action")), anime("b", listOf("Action")), anime("c", listOf("Action")), anime("d", listOf("Action")))
        val result = EditorialCollections.resolve(theme, source, storedIds = listOf("c", "b", "a"))
        assertEquals(listOf("c", "b", "a"), result.posterAnime.map { it.id })
    }

    @Test fun titleCountUsesRussianPluralRules() {
        assertEquals("тайтл", RussianTitleCount.label(1))
        assertEquals("тайтла", RussianTitleCount.label(2))
        assertEquals("тайтлов", RussianTitleCount.label(5))
        assertEquals("тайтлов", RussianTitleCount.label(11))
        assertEquals("тайтла", RussianTitleCount.label(22))
    }

    @Test fun emptyGenreMatchDoesNotInventTitles() {
        val source = listOf(anime("a", listOf("Mystery")), anime("b", listOf("Thriller")))
        assertTrue(EditorialCollections.matching(EditorialCollections.themes.first { it.id == "cozy" }, source).isEmpty())
    }
}
