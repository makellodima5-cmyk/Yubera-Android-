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
    fun notificationsUseOnlyActualEpisodeNumbersAndDoNotInventGaps() {
        val sources = listOf(
            KodikSource("voice-a", "Voice A", listOf(
                KodikEpisode(1, "One", "https://kodik.info/1"),
                KodikEpisode(2, "Two", "https://kodik.info/2"),
                KodikEpisode(5, "Five", "https://kodik.info/5"),
                KodikEpisode(7, "Seven", "https://kodik.info/7")
            )),
            KodikSource("voice-b", "Voice B", listOf(KodikEpisode(3, "Three", "https://kodik.info/3")))
        )

        assertEquals(listOf(5, 7), EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes("voice-a", sources, 2))
        assertEquals(emptyList<Int>(), EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes("voice-a", sources, null))
        assertEquals(listOf(3), EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes("voice-b", sources, 2))
        assertEquals(emptyList<Int>(), EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes("missing", sources, 2))
    }

    @Test
    fun releasedEpisodePolicyIgnoresNonPositiveNumbersAndDeduplicates() {
        val sources = listOf(
            KodikSource("voice", "Voice", listOf(
                KodikEpisode(-2, "Invalid", "https://kodik.info/negative"),
                KodikEpisode(0, "Invalid", "https://kodik.info/zero"),
                KodikEpisode(1, "One", "https://kodik.info/1"),
                KodikEpisode(1, "Duplicate", "https://kodik.info/1-duplicate"),
                KodikEpisode(3, "Three", "https://kodik.info/3")
            ))
        )
        assertEquals(listOf(1, 3), EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes("voice", sources, -1))
        assertEquals(3, EpisodeNotificationPolicy.selectedVoiceEpisodeCount("voice", sources))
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
