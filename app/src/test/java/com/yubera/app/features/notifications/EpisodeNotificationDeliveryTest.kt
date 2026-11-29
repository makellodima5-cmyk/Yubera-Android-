package com.yubera.app.features.notifications

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpisodeNotificationDeliveryTest {
    @Test
    fun successfulDeliveryMarksRecordOnlyAfterNotificationIsAccepted() = runTest {
        val events = mutableListOf<String>()
        val result = deliverEpisodeNotification(
            sessionIsCurrent = { events += "session"; true },
            notificationsAllowed = { events += "permission"; true },
            sendNotification = { events += "notify"; true },
            markDelivered = { events += "mark-delivered" }
        )

        assertEquals(EpisodeNotificationDeliveryResult.DELIVERED, result)
        assertEquals(
            listOf("session", "permission", "session", "notify", "mark-delivered"),
            events
        )
    }

    @Test
    fun unavailableSystemPermissionDoesNotSendOrMarkDelivered() = runTest {
        var sent = false
        var markedDelivered = false
        val result = deliverEpisodeNotification(
            sessionIsCurrent = { true },
            notificationsAllowed = { false },
            sendNotification = { sent = true; true },
            markDelivered = { markedDelivered = true }
        )

        assertEquals(EpisodeNotificationDeliveryResult.SYSTEM_UNAVAILABLE, result)
        assertFalse(sent)
        assertFalse(markedDelivered)
    }

    @Test
    fun accountChangeBeforeDeliveryAbortsWithoutSending() = runTest {
        var checks = 0
        var sent = false
        var markedDelivered = false
        val result = deliverEpisodeNotification(
            sessionIsCurrent = { ++checks == 1 },
            notificationsAllowed = { true },
            sendNotification = { sent = true; true },
            markDelivered = { markedDelivered = true }
        )

        assertEquals(EpisodeNotificationDeliveryResult.SESSION_CHANGED, result)
        assertFalse(sent)
        assertFalse(markedDelivered)
    }

    @Test
    fun accountChangeDuringPermissionCheckAbortsBeforeSending() = runTest {
        var checks = 0
        var sent = false
        var markedDelivered = false
        val result = deliverEpisodeNotification(
            sessionIsCurrent = { ++checks == 1 },
            notificationsAllowed = { true },
            sendNotification = { sent = true; true },
            markDelivered = { markedDelivered = true }
        )

        assertEquals(EpisodeNotificationDeliveryResult.SESSION_CHANGED, result)
        assertFalse(sent)
        assertFalse(markedDelivered)
    }

    @Test
    fun notificationFailureLeavesRecordUndeliveredForWorkerRetry() = runTest {
        var markedDelivered = false
        val result = deliverEpisodeNotification(
            sessionIsCurrent = { true },
            notificationsAllowed = { true },
            sendNotification = { false },
            markDelivered = { markedDelivered = true }
        )

        assertEquals(EpisodeNotificationDeliveryResult.RETRY, result)
        assertFalse(markedDelivered)
    }

    @Test
    fun deliveredStateIsNotWrittenWhenSessionWasAlreadyChanged() = runTest {
        var markedDelivered = false
        val result = deliverEpisodeNotification(
            sessionIsCurrent = { false },
            notificationsAllowed = { assertTrue(false); true },
            sendNotification = { assertTrue(false); true },
            markDelivered = { markedDelivered = true }
        )

        assertEquals(EpisodeNotificationDeliveryResult.SESSION_CHANGED, result)
        assertFalse(markedDelivered)
    }
}
