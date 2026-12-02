package com.yubera.app.features.home

import com.yubera.app.core.catalog.AnimeCatalogItem
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeCategoryPolicyTest {
    private val today = LocalDate.parse("2026-11-29")

    @Test
    fun plannedAndFutureTitlesAreAnnouncements() {
        assertTrue(isHomeAnnouncement(anime(status = "Planned"), today))
        assertTrue(isHomeAnnouncement(anime(airedOn = "2026-12-05"), today))
        assertFalse(isHomeAnnouncement(anime(airedOn = "2026-11-29"), today))
        assertFalse(isHomeAnnouncement(anime(airedOn = "2025-11-28"), today))
    }

    @Test
    fun airingStatusesAndUpcomingEpisodeMetadataAreOngoing() {
        assertTrue(isHomeOngoing(anime(status = "Airing")))
        assertTrue(isHomeOngoing(anime(status = "Currently Airing")))
        assertTrue(isHomeOngoing(anime(status = "Онгоинг")))
        assertTrue(isHomeOngoing(anime(nextEpisodeAt = "2026-12-01", episodesAired = 5)))
        assertFalse(isHomeOngoing(anime(status = "Finished")))
        assertFalse(isHomeOngoing(anime(nextEpisodeAt = "2026-12-01", episodesAired = 12)))
    }

    private fun anime(
        status: String = "Finished",
        airedOn: String? = null,
        nextEpisodeAt: String? = null,
        episodesAired: Int? = null
    ) = AnimeCatalogItem(
        id = "test", title = "Test", englishTitle = null, originalTitle = "Test", year = 2026,
        episodes = 12, rating = 8.0, genres = emptyList(), status = status, description = "",
        posterUrl = null, bannerUrl = null, kind = "TV", ageRating = null, nextEpisodeAt = nextEpisodeAt,
        episodesAired = episodesAired, airedOn = airedOn, studios = emptyList(), youtubeTrailerId = null,
        kodikAvailable = true
    )
}
