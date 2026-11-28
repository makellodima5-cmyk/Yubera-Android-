package com.yubera.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingAnimeRouteTest {
    @Test
    fun validEpisodeNotificationIntentParsesAnimeAndEpisode() {
        assertEquals(
            PendingAnimeRoute(animeId = "12345", episodeNumber = 7),
            parsePendingAnimeRoute(MainActivity.ACTION_OPEN_EPISODE, "12345", 7)
        )
    }

    @Test
    fun validAnimeRouteWithoutEpisodeIsAccepted() {
        assertEquals(
            PendingAnimeRoute(animeId = "12345", episodeNumber = null),
            parsePendingAnimeRoute(MainActivity.ACTION_OPEN_EPISODE, "12345", -1)
        )
    }

    @Test
    fun wrongActionIsRejected() {
        assertNull(parsePendingAnimeRoute("other-action", "12345", 7))
    }

    @Test
    fun missingOrBlankAnimeIdIsRejected() {
        assertNull(parsePendingAnimeRoute(MainActivity.ACTION_OPEN_EPISODE, null, 7))
        assertNull(parsePendingAnimeRoute(MainActivity.ACTION_OPEN_EPISODE, "  ", 7))
    }

    @Test
    fun invalidAnimeIdsAreRejected() {
        listOf("abc", "0", "-5", "1234567890123").forEach { id ->
            assertNull(parsePendingAnimeRoute(MainActivity.ACTION_OPEN_EPISODE, id, 7))
        }
    }

    @Test
    fun nonPositiveEpisodeNumberIsIgnored() {
        assertEquals(
            PendingAnimeRoute(animeId = "12345", episodeNumber = null),
            parsePendingAnimeRoute(MainActivity.ACTION_OPEN_EPISODE, "12345", 0)
        )
    }
}
