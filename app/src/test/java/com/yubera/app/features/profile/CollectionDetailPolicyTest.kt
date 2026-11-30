package com.yubera.app.features.profile

import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.data.auth.YuberaCollectionItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CollectionDetailPolicyTest {
    private fun anime(id: String) = AnimeCatalogItem(
        id = id, title = id, englishTitle = null, originalTitle = id,
        year = 2020, episodes = 12, rating = 8.0, genres = emptyList(),
        status = "Вышел", description = "", posterUrl = null, bannerUrl = null,
        screenshots = emptyList(), kind = "TV", ageRating = null, nextEpisodeAt = null,
        episodesAired = null, airedOn = null, studios = emptyList(),
        youtubeTrailerId = null, kodikAvailable = null
    )

    @Test
    fun mapsOnlyItemsPresentInCatalogAndPreservesServerPositionOrder() {
        val items = listOf(
            YuberaCollectionItem(anime_id = "second", position = 1),
            YuberaCollectionItem(anime_id = "first", position = 0),
            YuberaCollectionItem(anime_id = "missing", position = 2)
        )
        val resolved = resolveCollectionAnime(items, listOf(anime("second"), anime("first")))
        assertEquals(listOf("first", "second"), resolved.map { it.id })
    }

    @Test
    fun resolvesStableTiesByAddedAtString() {
        val items = listOf(
            YuberaCollectionItem(anime_id = "later", position = 0, added_at = "2026-11-02 00:00:00"),
            YuberaCollectionItem(anime_id = "earlier", position = 0, added_at = "2026-11-01 00:00:00")
        )
        val resolved = resolveCollectionAnime(items, listOf(anime("later"), anime("earlier")))
        assertEquals(listOf("earlier", "later"), resolved.map { it.id })
    }

    @Test
    fun keepsDistinctEntriesEvenWhenTheyResolveToTheSameAnime() {
        val items = listOf(
            YuberaCollectionItem(anime_id = "same", position = 0),
            YuberaCollectionItem(anime_id = "same", position = 1)
        )
        val resolved = resolveCollectionAnime(items, listOf(anime("same")))
        assertEquals(listOf("same", "same"), resolved.map { it.id })
    }
}
