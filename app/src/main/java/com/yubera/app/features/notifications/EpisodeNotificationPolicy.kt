package com.yubera.app.features.notifications

import com.yubera.app.core.player.KodikSource

object EpisodeNotificationPolicy {
    fun shouldDeliverNotification(
        notificationsEnabled: Boolean,
        newEpisodeNotificationsEnabled: Boolean,
        subscriptionNotificationsEnabled: Boolean,
        systemNotificationsEnabled: Boolean
    ): Boolean = notificationsEnabled &&
        newEpisodeNotificationsEnabled &&
        subscriptionNotificationsEnabled &&
        systemNotificationsEnabled

    fun releasedEpisodes(previousCount: Int?, currentCount: Int): List<Int> {
        if (previousCount == null || currentCount <= previousCount) return emptyList()
        return (previousCount + 1..currentCount).toList()
    }

    fun nextWatermark(previousCount: Int?, currentCount: Int): Int? =
        if (previousCount == null || currentCount >= previousCount) currentCount else null

    /** Returns the latest episode from the exact selected Kodik source; never picks a fallback voice. */
    fun selectedVoiceEpisodeCount(voiceId: String?, sources: List<KodikSource>): Int? {
        val selectedId = voiceId?.takeIf(String::isNotBlank) ?: return null
        val source = sources.firstOrNull { it.id == selectedId } ?: return null
        return source.episodes.asSequence().map { it.number }.filter { it > 0 }.maxOrNull()
    }
    /** Returns only real episode numbers from the selected voice released after the baseline. */
    fun selectedVoiceReleasedEpisodes(voiceId: String?, sources: List<KodikSource>, previousWatermark: Int?): List<Int> {
        val selectedId = voiceId?.takeIf(String::isNotBlank) ?: return emptyList()
        val previous = previousWatermark ?: return emptyList()
        val source = sources.firstOrNull { it.id == selectedId } ?: return emptyList()
        return source.episodes.asSequence()
            .map { it.number }
            .filter { it > 0 && it > previous }
            .distinct()
            .sorted()
            .toList()
    }

}
