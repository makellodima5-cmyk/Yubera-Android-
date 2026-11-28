package com.yubera.app.features.player

import com.yubera.app.core.player.KodikEpisode
import com.yubera.app.core.player.KodikSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerSourcePreferenceTest {
    private val sources = listOf(
        KodikSource("source-a", "Озвучка A", listOf(KodikEpisode(1, "1", "https://kodik.info/a"))),
        KodikSource("source-b", "Озвучка B", listOf(KodikEpisode(1, "1", "https://kodik.info/b"), KodikEpisode(2, "2", "https://kodik.info/b2"))),
        KodikSource("source-c", "Озвучка C", listOf(KodikEpisode(2, "2", "https://kodik.info/c2")))
    )

    private val fallbackSources = listOf(
        sources[0],
        KodikSource("source-b", "Озвучка B", listOf(KodikEpisode(1, "1", "https://kodik.info/b"))),
        sources[2]
    )

    @Test
    fun prefersSavedSourceWhenItHasRequestedEpisode() {
        assertEquals("source-b", choosePreferredKodikSource(sources, "source-b", 2)?.id)
    }

    @Test
    fun fallsBackToAnotherSourceContainingSavedEpisodeWhenPreferredSourceUnavailable() {
        assertEquals("source-c", choosePreferredKodikSource(fallbackSources, "missing", 2)?.id)
    }

    @Test
    fun fallsBackToFirstSourceWhenSavedEpisodeIsUnavailable() {
        assertEquals("source-a", choosePreferredKodikSource(sources, "missing", 99)?.id)
    }

    @Test
    fun voiceSwitchKeepsCurrentEpisodeWhenAvailable() {
        assertEquals(2, chooseEpisodeForSource(sources[1], 2)?.number)
    }

    @Test
    fun voiceSwitchFallsBackToFirstEpisodeWhenCurrentEpisodeUnavailable() {
        assertEquals(1, chooseEpisodeForSource(sources[0], 2)?.number)
    }

    @Test
    fun emptySourceListReturnsNull() {
        assertNull(choosePreferredKodikSource(emptyList(), "source-a", 1))
    }
}
