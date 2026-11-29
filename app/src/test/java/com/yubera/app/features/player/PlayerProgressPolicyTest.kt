package com.yubera.app.features.player

import com.yubera.app.core.database.entity.AnimeProgressEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerProgressPolicyTest {
    @Test
    fun retainsKnownPositiveSeasonWhenEpisodeChangesWithinTheSameTitle() {
        assertEquals(2, retainKnownPlayerSeasonNumber(progress(seasonNumber = 2)))
    }

    @Test
    fun doesNotInventSeasonWhenNoSeasonWasProvided() {
        assertNull(retainKnownPlayerSeasonNumber(progress(seasonNumber = null)))
    }

    @Test
    fun rejectsNonPositiveStoredSeasonNumbers() {
        assertNull(retainKnownPlayerSeasonNumber(progress(seasonNumber = 0)))
        assertNull(retainKnownPlayerSeasonNumber(progress(seasonNumber = -1)))
    }

    private fun progress(seasonNumber: Int?) = AnimeProgressEntity(
        animeId = "anime-1",
        seasonNumber = seasonNumber,
        episodeNumber = 1,
        positionMillis = 0L,
        durationMillis = 0L,
        updatedAtEpochMillis = 1L
    )
}
