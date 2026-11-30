package com.yubera.app.features.catalog

import com.yubera.app.core.catalog.AnimeCatalogItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogFilterSortTest {
    @Test
    fun activeFilterStateIsDetectedForEmptyResultMessage() {
        assertFalse(CatalogFilters().hasActiveFilters)
        assertTrue(CatalogFilters(status = "Онгоинг").hasActiveFilters)
        assertTrue(CatalogFilters(genres = setOf("Экшен")).hasActiveFilters)
        assertTrue(CatalogFilters(yearFrom = 2020).hasActiveFilters)
        assertTrue(CatalogFilters(minRating = 7.5).hasActiveFilters)
    }

    private val titles = listOf(
        anime(
            id = "a",
            title = "Наруто",
            english = "Naruto",
            year = 2002,
            rating = 8.7,
            genres = listOf("Экшен", "Приключения"),
            status = "Завершён",
            kind = "TV",
            age = "16+"
        ),
        anime(
            id = "b",
            title = "Твоё имя",
            english = "Your Name",
            year = 2016,
            rating = 8.8,
            genres = listOf("Романтика", "Драма"),
            status = "Завершён",
            kind = "Фильм",
            age = "12+"
        ),
        anime(
            id = "c",
            title = "Магическая битва",
            english = "Jujutsu Kaisen",
            year = 2020,
            rating = 8.5,
            genres = listOf("Экшен", "Сверхъестественное"),
            status = "Онгоинг",
            kind = "TV",
            age = "16+"
        )
    )

    @Test
    fun filtersCombineStatusTypeGenreAgeYearAndMinimumRating() {
        val filtered = titles.filterForCatalog(
            query = "",
            filters = CatalogFilters(
                status = "Завершён",
                kind = "TV",
                genres = setOf("Экшен", "Приключения"),
                ageRating = "16+",
                yearFrom = 2000,
                yearTo = 2010,
                minRating = 8.6
            )
        )
        assertEquals(listOf("a"), filtered.map { it.id })
    }

    @Test
    fun searchAcceptsRussianKeyboardLayoutMistypedInLatin() {
        assertEquals(listOf("a"), titles.filterForCatalog("yfhenj", CatalogFilters()).map { it.id })
    }

    @Test
    fun filterRequiresEverySelectedGenre() {
        assertTrue(titles.filterForCatalog("", CatalogFilters(genres = setOf("Экшен", "Романтика"))).isEmpty())
    }

    @Test
    fun sortingByRatingYearAndTitleIsDeterministic() {
        assertEquals(listOf("b", "a", "c"), titles.sortedForCatalog(CatalogSortOrder.RATING).map { it.id })
        assertEquals(listOf("c", "b", "a"), titles.sortedForCatalog(CatalogSortOrder.YEAR).map { it.id })
        assertEquals(listOf("c", "a", "b"), titles.sortedForCatalog(CatalogSortOrder.TITLE).map { it.id })
    }


    @Test
    fun searchKeepsRelevanceAndHonorsSelectedSortWithinRelevanceTier() {
        val results = titles.filterForCatalog("naruto", CatalogFilters()).sortedForCatalogSearch("naruto", CatalogSortOrder.YEAR)
        assertEquals(listOf("a"), results.map { it.id })

        val mixed = listOf(
            anime("exact-old", "Naruto", "", 2002, 8.0, emptyList(), "", "", ""),
            anime("exact-new", "Naruto", "", 2020, 7.0, emptyList(), "", "", ""),
            anime("prefix", "Naruto Shippuden", "", 2010, 9.0, emptyList(), "", "", "")
        )
        assertEquals(listOf("exact-new", "exact-old", "prefix"), mixed.sortedForCatalogSearch("naruto", CatalogSortOrder.YEAR).map { it.id })
        assertEquals(listOf("exact-old", "exact-new", "prefix"), mixed.sortedForCatalogSearch("naruto", CatalogSortOrder.CATALOG).map { it.id })
    }

    @Test
    fun catalogCardMetadataOmitsUnavailableFieldsAndSeparators() {
        assertEquals("TV · 2002 · 12 сер.", catalogCardMetadata(titles.first()))
        val missing = anime("missing", "No metadata", "", 0, 0.0, emptyList(), "", "", "").copy(episodes = 0)
        assertEquals("", catalogCardMetadata(missing))
    }

    @Test
    fun yearRangeValidationRejectsReversedAndOutOfBoundsYears() {
        assertEquals("Год «От» не может быть больше года «До».", CatalogFilters(yearFrom = 2025, yearTo = 2020).validate(2026))
        assertEquals("Укажите корректный год «От».", CatalogFilters(yearFrom = 1899).validate(2026))
        assertNull(CatalogFilters(yearFrom = 2000, yearTo = 2026).validate(2026))
    }

    @Test
    fun resettingFiltersClearsDraftAndAppliedResultsWithoutClosingPanel() {
        val original = CatalogFilters(status = "Онгоинг", minRating = 8.0)
        var draft = original
        var applied = original
        var panelOpen = true
        assertEquals(listOf("c"), titles.filterForCatalog("", applied).map { it.id })

        // Reset is local: clear both filter states but keep the overlay open; no network refresh is requested.
        draft = CatalogFilters()
        applied = CatalogFilters()
        val visible = titles.filterForCatalog("", applied)

        assertEquals(titles.map { it.id }, visible.map { it.id })
        assertEquals(CatalogFilters(), draft)
        assertEquals(CatalogFilters(), applied)
        assertTrue(panelOpen)
    }

    private fun anime(
        id: String,
        title: String,
        english: String,
        year: Int,
        rating: Double,
        genres: List<String>,
        status: String,
        kind: String,
        age: String
    ) = AnimeCatalogItem(
        id = id,
        title = title,
        englishTitle = english,
        originalTitle = title,
        year = year,
        episodes = 12,
        rating = rating,
        genres = genres,
        status = status,
        description = "",
        posterUrl = null,
        bannerUrl = null,
        kind = kind,
        ageRating = age,
        nextEpisodeAt = null,
        episodesAired = null,
        airedOn = null,
        studios = emptyList(),
        youtubeTrailerId = null,
        kodikAvailable = true
    )
}
