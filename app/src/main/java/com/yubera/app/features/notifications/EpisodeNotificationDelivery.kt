package com.yubera.app.features.notifications

/**
 * Result of one persisted episode-notification delivery attempt.
 *
 * Keeps notification submission and delivery bookkeeping ordered: the episode is
 * marked delivered only after Android accepts the notification.
 */
internal enum class EpisodeNotificationDeliveryResult {
    DELIVERED,
    SESSION_CHANGED,
    SYSTEM_UNAVAILABLE,
    RETRY
}

/**
 * Runs the critical notification delivery sequence independently of Android
 * framework objects so the worker's account/permission/retry behavior is testable.
 */
internal suspend fun deliverEpisodeNotification(
    sessionIsCurrent: suspend () -> Boolean,
    notificationsAllowed: suspend () -> Boolean,
    sendNotification: suspend () -> Boolean,
    markDelivered: suspend () -> Unit
): EpisodeNotificationDeliveryResult {
    if (!sessionIsCurrent()) return EpisodeNotificationDeliveryResult.SESSION_CHANGED
    if (!notificationsAllowed()) return EpisodeNotificationDeliveryResult.SYSTEM_UNAVAILABLE
    if (!sessionIsCurrent()) return EpisodeNotificationDeliveryResult.SESSION_CHANGED
    if (!sendNotification()) return EpisodeNotificationDeliveryResult.RETRY
    markDelivered()
    return EpisodeNotificationDeliveryResult.DELIVERED
}
