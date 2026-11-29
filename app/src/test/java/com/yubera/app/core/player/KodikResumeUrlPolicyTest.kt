package com.yubera.app.core.player

import org.junit.Assert.assertEquals
import org.junit.Test

class KodikResumeUrlPolicyTest {
    @Test
    fun addsResumeTimeAndPreservesOtherQueryParameters() {
        assertEquals(
            "https://kodikplayer.com/embed/series?token=abc&start_from=123",
            buildKodikResumeUrl("https://kodikplayer.com/embed/series?token=abc", 123_999L)
        )
    }

    @Test
    fun replacesExistingResumeTime() {
        assertEquals(
            "https://kodikplayer.com/embed/series?token=abc&start_from=45",
            buildKodikResumeUrl("https://kodikplayer.com/embed/series?token=abc&start_from=10", 45_000L)
        )
    }

    @Test
    fun removesOldResumeTimeWhenStartingAtBeginningAndKeepsFragment() {
        assertEquals(
            "https://kodikplayer.com/embed/series?token=abc#player",
            buildKodikResumeUrl("https://kodikplayer.com/embed/series?token=abc&start_from=10#player", 0L)
        )
    }

    @Test
    fun removesEmptyQueryDelimiterWhenStartingAtBeginning() {
        assertEquals(
            "https://kodikplayer.com/embed/series",
            buildKodikResumeUrl("https://kodikplayer.com/embed/series?", 0L)
        )
    }

    @Test
    fun leavesUrlWithoutQueryOrFragmentUnchangedAtStart() {
        assertEquals(
            "https://kodikplayer.com/embed/series",
            buildKodikResumeUrl("https://kodikplayer.com/embed/series", 0L)
        )
    }
}
