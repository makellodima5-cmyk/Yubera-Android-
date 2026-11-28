package com.yubera.app.core.domain.library

import com.yubera.app.core.database.entity.AnimeProgressEntity

/**
 * Completion is only recorded when a saved progress snapshot contains a duration
 * and the playhead reaches the 90% threshold. Existing title-level markers are
 * retained when the current episode row is replaced by another episode.
 */
object EpisodeCompletionPolicy {
    fun merge(progress: AnimeProgressEntity, previous: AnimeProgressEntity?): AnimeProgressEntity {
        val completedNow = progress.episodeNumber?.takeIf { episode ->
            progress.durationMillis > 0L &&
                progress.positionMillis >= (progress.durationMillis * COMPLETION_RATIO).toLong()
        }
        val markerEpisode = maxOf(completedNow ?: 0, progress.completedEpisodeNumber ?: 0, previous?.completedEpisodeNumber ?: 0).takeIf { it > 0 }
        val markerTimestamp = when {
            completedNow != null && completedNow > (previous?.completedEpisodeNumber ?: 0) -> progress.updatedAtEpochMillis
            progress.completedEpisodeNumber != null && progress.completedEpisodeNumber > (previous?.completedEpisodeNumber ?: 0) -> progress.completedAtEpochMillis ?: previous?.completedAtEpochMillis
            markerEpisode != null -> previous?.completedAtEpochMillis
            else -> null
        }
        return progress.copy(
            completedEpisodeNumber = markerEpisode,
            completedAtEpochMillis = markerTimestamp,
            preferredSourceId = progress.preferredSourceId ?: previous?.preferredSourceId,
            preferredSourceName = progress.preferredSourceName ?: previous?.preferredSourceName
        )
    }

    fun markSequentialAdvance(
        nextProgress: AnimeProgressEntity,
        previousProgress: AnimeProgressEntity?,
        openedEpisodeNumber: Int,
        completedAtEpochMillis: Long
    ): AnimeProgressEntity {
        val previousCompletedEpisode = previousProgress?.episodeNumber?.takeIf {
            openedEpisodeNumber == it + 1
        }
        val marker = maxOf(previousProgress?.completedEpisodeNumber ?: 0, previousCompletedEpisode ?: 0).takeIf { it > 0 }
        val markerTime = when {
            previousCompletedEpisode != null && previousCompletedEpisode > (previousProgress?.completedEpisodeNumber ?: 0) -> completedAtEpochMillis
            previousProgress?.completedEpisodeNumber != null -> previousProgress.completedAtEpochMillis
            previousCompletedEpisode != null -> completedAtEpochMillis
            else -> null
        }
        return nextProgress.copy(completedEpisodeNumber = marker, completedAtEpochMillis = markerTime)
    }

    fun isEpisodeCompleted(progress: AnimeProgressEntity): Boolean =
        progress.episodeNumber != null && progress.durationMillis > 0L &&
            progress.positionMillis >= (progress.durationMillis * COMPLETION_RATIO).toLong()

    private const val COMPLETION_RATIO = 0.90
}
