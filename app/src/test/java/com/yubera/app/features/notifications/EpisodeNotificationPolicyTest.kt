package com.yubera.app.features.notifications

import com.yubera.app.core.player.KodikEpisode
import com.yubera.app.core.player.KodikSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EpisodeNotificationPolicyTest {
    @Test
    fun deliveryRequiresEveryAppSubscriptionAndSystemGate() {
        assertTrue(EpisodeNotificationPolicy.shouldDeliverNotification(true, true, true, true))
        assertFalse(EpisodeNotificationPolicy.shouldDeliverNotification(false, true, true, true))
        assertFalse(EpisodeNotificationPolicy.shouldDeliverNotification(true, false, true, true))
        assertFalse(EpisodeNotificationPolicy.shouldDeliverNotification(true, true, false, true))
        assertFalse(EpisodeNotificationPolicy.shouldDeliverNotification(true, true, true, false))
    }

    @Test
    fun firstCheckSetsBaselineWithoutSendingOldEpisodes() {
        assertEquals(emptyList<Int>(), EpisodeNotificationPolicy.releasedEpisodes(null, 12))
        assertEquals(12, EpisodeNotificationPolicy.nextWatermark(null, 12))
    }

    @Test
    fun newlyReleasedEpisodesAreReturnedExactlyOnceAsRange() {
        assertEquals(listOf(9, 10, 11), EpisodeNotificationPolicy.releasedEpisodes(8, 11))
    }

    @Test
    fun staleApiResponseDoesNotMoveWatermarkBackwards() {
        assertNull(EpisodeNotificationPolicy.nextWatermark(12, 10))
        assertEquals(emptyList<Int>(), EpisodeNotificationPolicy.releasedEpisodes(12, 10))
    }

    @Test
    fun sameEpisodeCountDoesNotCreateNotification() {
        assertEquals(emptyList<Int>(), EpisodeNotificationPolicy.releasedEpisodes(10, 10))
        assertEquals(10, EpisodeNotificationPolicy.nextWatermark(10, 10))
    }

    @Test
    fun sourceSpecificEpisodeCountDoesNotUseAnotherVoice() {
        val sources = listOf(
            KodikSource("voice-a", "Voice A", listOf(KodikEpisode(1, "", "https://kodik.info/a"), KodikEpisode(2, "", "https://kodik.info/b"))),
            KodikSource("voice-b", "Voice B", listOf(KodikEpisode(1, "", "https://kodik.info/c"), KodikEpisode(5, "", "https://kodik.info/d")))
        )
        assertEquals(2, EpisodeNotificationPolicy.selectedVoiceEpisodeCount("voice-a", sources))
        assertEquals(5, EpisodeNotificationPolicy.selectedVoiceEpisodeCount("voice-b", sources))
        assertNull(EpisodeNotificationPolicy.selectedVoiceEpisodeCount("missing", sources))
        assertNull(EpisodeNotificationPolicy.selectedVoiceEpisodeCount(null, sources))
    }
}
