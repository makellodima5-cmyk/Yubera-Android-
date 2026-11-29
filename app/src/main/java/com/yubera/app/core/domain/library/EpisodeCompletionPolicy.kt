package com.yubera.app.core.domain.library

import com.yubera.app.core.database.entity.AnimeProgressEntity

/**
 * Completion is recorded from the player's explicit ended event or a saved
 * playhead at the 90% threshold. Existing title-level markers are retained
 * when the current episode row is replaced by another episode.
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

    fun isEpisodeCompleted(progress: AnimeProgressEntity): Boolean {
        val episodeNumber = progress.episodeNumber ?: return false
        return (progress.completedEpisodeNumber ?: 0) >= episodeNumber ||
            (progress.durationMillis > 0L &&
                progress.positionMillis >= (progress.durationMillis * COMPLETION_RATIO).toLong())
    }

    private const val COMPLETION_RATIO = 0.90
}
