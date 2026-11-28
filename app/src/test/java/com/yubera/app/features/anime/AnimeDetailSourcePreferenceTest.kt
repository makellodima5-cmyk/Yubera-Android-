package com.yubera.app.features.anime

import com.yubera.app.core.player.KodikEpisode
import com.yubera.app.core.player.KodikSource
import org.junit.Assert.assertEquals
import org.junit.Test

class AnimeDetailSourcePreferenceTest {
    private val sources = listOf(
        KodikSource("a", "A", listOf(KodikEpisode(1, "1", "https://kodik.info/a1"))),
        KodikSource("b", "B", listOf(KodikEpisode(1, "1", "https://kodik.info/b1"), KodikEpisode(4, "4", "https://kodik.info/b4"))),
        KodikSource("c", "C", listOf(KodikEpisode(4, "4", "https://kodik.info/c4")))
    )

    private val sourcesWithoutSavedEpisode = listOf(
        sources[0],
        KodikSource("b", "B", listOf(KodikEpisode(1, "1", "https://kodik.info/b1"))),
        sources[2]
    )

    @Test
    fun savedVoiceIsRestoredWhenItContainsSavedEpisode() {
        assertEquals("b", chooseAnimeDetailSource(sources, null, "b", 4)?.id)
    }

    @Test
    fun fallbackVoiceContainsSavedEpisodeWhenSavedVoiceIsMissing() {
        assertEquals("c", chooseAnimeDetailSource(sourcesWithoutSavedEpisode, null, "missing", 4)?.id)
    }

    @Test
    fun currentManualVoiceSelectionTakesPrecedence() {
        assertEquals("a", chooseAnimeDetailSource(sources, "a", "b", 4)?.id)
    }

    @Test
    fun firstSourceIsFallbackWhenSavedEpisodeUnavailable() {
        assertEquals("a", chooseAnimeDetailSource(sources, null, "missing", 99)?.id)
    }
}
