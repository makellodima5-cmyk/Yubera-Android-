package com.yubera.app.features.anime

import com.yubera.app.core.database.entity.AnimeSubscriptionEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnimeSubscriptionStateTest {
    @Test
    fun unsubscribedTombstoneDoesNotAppearSubscribed() {
        val rows = listOf(AnimeSubscriptionEntity("anime", false, 2L, isSubscribed = false))
        assertFalse(isAnimeSubscribed(rows, "anime"))
    }

    @Test
    fun activeSubscriptionAppearsSubscribed() {
        val rows = listOf(AnimeSubscriptionEntity("anime", true, 2L, isSubscribed = true))
        assertTrue(isAnimeSubscribed(rows, "anime"))
    }

    @Test
    fun otherAnimeSubscriptionDoesNotMatch() {
        val rows = listOf(AnimeSubscriptionEntity("other", true, 2L, isSubscribed = true))
        assertFalse(isAnimeSubscribed(rows, "anime"))
    }
}
