package com.yubera.app.core.domain.library

import com.yubera.app.core.database.entity.AnimeProgressEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeCompletionPolicyTest {
    @Test
    fun marksEpisodeAtNinetyPercentOrMore() {
        val progress = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 900_000L, durationMillis = 1_000_000L,
            updatedAtEpochMillis = 123L
        )

        val result = EpisodeCompletionPolicy.merge(progress, null)

        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(123L, result.completedAtEpochMillis)
    }

    @Test
    fun doesNotMarkEpisodeBelowNinetyPercent() {
        val progress = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 899_999L, durationMillis = 1_000_000L,
            updatedAtEpochMillis = 123L
        )

        val result = EpisodeCompletionPolicy.merge(progress, null)

        assertNull(result.completedEpisodeNumber)
        assertNull(result.completedAtEpochMillis)
    }

    @Test
    fun doesNotInferCompletionWhenExternalPlayerProvidesNoDuration() {
        val openedEpisode = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 123L
        )

        val result = EpisodeCompletionPolicy.merge(openedEpisode, null)

        assertNull(result.completedEpisodeNumber)
        assertNull(result.completedAtEpochMillis)
    }

    @Test
    fun marksPreviousEpisodeWhenOpeningTheNextSequentialEpisode() {
        val previous = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 100L
        )
        val next = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 4,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 200L
        )

        val result = EpisodeCompletionPolicy.markSequentialAdvance(next, previous, 4, 200L)

        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(200L, result.completedAtEpochMillis)
    }

    @Test
    fun sequentialAdvanceMovesCompletionMarkerForward() {
        val previous = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 100L,
            completedEpisodeNumber = 2, completedAtEpochMillis = 100L
        )
        val next = previous.copy(episodeNumber = 4, updatedAtEpochMillis = 200L, completedEpisodeNumber = null, completedAtEpochMillis = null)
        val result = EpisodeCompletionPolicy.markSequentialAdvance(next, previous, 4, 200L)
        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(200L, result.completedAtEpochMillis)
    }

    @Test
    fun doesNotInferCompletionWhenSkippingAnEpisode() {
        val previous = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 100L
        )
        val next = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 5,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 200L
        )

        val result = EpisodeCompletionPolicy.markSequentialAdvance(next, previous, 5, 200L)

        assertNull(result.completedEpisodeNumber)
        assertNull(result.completedAtEpochMillis)
    }


    @Test
    fun mergeKeepsExplicitSequentialCompletionMarker() {
        val marked = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 4,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 200L,
            completedEpisodeNumber = 3, completedAtEpochMillis = 200L
        )
        val result = EpisodeCompletionPolicy.merge(marked, null)
        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(200L, result.completedAtEpochMillis)
    }

    @Test
    fun preservesTitleCompletionWhenCurrentEpisodeChanges() {
        val previous = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 900_000L, durationMillis = 1_000_000L,
            updatedAtEpochMillis = 123L, completedEpisodeNumber = 3,
            completedAtEpochMillis = 123L
        )
        val nextEpisode = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 4,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 124L
        )

        val result = EpisodeCompletionPolicy.merge(nextEpisode, previous)

        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(123L, result.completedAtEpochMillis)
    }

    @Test
    fun remoteProgressMergePreservesLocalPreferredVoice() {
        val local = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 100L, durationMillis = 1000L, updatedAtEpochMillis = 100L,
            preferredSourceId = "voice-local", preferredSourceName = "Local voice"
        )
        val remote = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 4,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 200L
        )
        val result = EpisodeCompletionPolicy.merge(remote, local)
        assertEquals("voice-local", result.preferredSourceId)
        assertEquals("Local voice", result.preferredSourceName)
    }

    @Test
    fun lowerEpisodeCompletionDoesNotRegressTitleCompletionMarker() {
        val previous = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 5,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 100L,
            completedEpisodeNumber = 5, completedAtEpochMillis = 100L
        )
        val resumedLowerEpisode = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 900L, durationMillis = 1000L, updatedAtEpochMillis = 200L
        )
        val result = EpisodeCompletionPolicy.merge(resumedLowerEpisode, previous)
        assertEquals(5, result.completedEpisodeNumber)
        assertEquals(100L, result.completedAtEpochMillis)
    }

    @Test
    fun incompleteEpisodeDoesNotErasePreviouslyCompletedEpisode() {
        val previous = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 3,
            positionMillis = 900_000L, durationMillis = 1_000_000L,
            updatedAtEpochMillis = 123L, completedEpisodeNumber = 3,
            completedAtEpochMillis = 123L
        )
        val resumed = previous.copy(positionMillis = 100_000L, updatedAtEpochMillis = 124L)

        val result = EpisodeCompletionPolicy.merge(resumed, previous)

        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(123L, result.completedAtEpochMillis)
    }

    @Test
    fun remoteProgressMergePreservesCompletionWatermarkAndPreferredSourceFields() {
        val local = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 4,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 100L,
            completedEpisodeNumber = 3, completedAtEpochMillis = 90L,
            preferredSourceId = "voice-local", preferredSourceName = "Local voice"
        )
        val remote = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 5,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 200L
        )

        val result = EpisodeCompletionPolicy.merge(remote, local)

        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(90L, result.completedAtEpochMillis)
        assertEquals("voice-local", result.preferredSourceId)
        assertEquals("Local voice", result.preferredSourceName)
    }


    @Test
    fun remoteProgressMergePreservesCompletionWatermarkAndPreferredSourceFields() {
        val local = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 4,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 100L,
            completedEpisodeNumber = 3, completedAtEpochMillis = 90L,
            preferredSourceId = "voice-local", preferredSourceName = "Local voice"
        )
        val remote = AnimeProgressEntity(
            animeId = "anime-1", seasonNumber = null, episodeNumber = 5,
            positionMillis = 0L, durationMillis = 0L, updatedAtEpochMillis = 200L
        )

        val result = EpisodeCompletionPolicy.merge(remote, local)

        assertEquals(3, result.completedEpisodeNumber)
        assertEquals(90L, result.completedAtEpochMillis)
        assertEquals("voice-local", result.preferredSourceId)
        assertEquals("Local voice", result.preferredSourceName)
    }

}
