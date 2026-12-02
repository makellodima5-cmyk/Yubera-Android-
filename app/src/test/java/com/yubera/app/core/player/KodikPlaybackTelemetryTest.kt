package com.yubera.app.core.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KodikPlaybackTelemetryTest {
    @Test
    fun parsesJsonStringReturnedByWebViewEvaluateJavascript() {
        val snapshot = parseKodikPlaybackSnapshot("\"{\\\"time\\\":42,\\\"duration\\\":120,\\\"ended\\\":false}\"")

        assertEquals(42_000L, snapshot?.positionMillis)
        assertEquals(120_000L, snapshot?.durationMillis)
        assertFalse(snapshot?.ended ?: true)
        assertFalse(snapshot?.started ?: true)
    }

    @Test
    fun parsesPlainJsonAndEndedSignal() {
        val snapshot = parseKodikPlaybackSnapshot("{\"time\":120,\"duration\":120,\"ended\":true}")

        assertEquals(120_000L, snapshot?.positionMillis)
        assertEquals(120_000L, snapshot?.durationMillis)
        assertTrue(snapshot?.ended ?: false)
        assertTrue(snapshot?.started ?: false)
    }

    @Test
    fun rejectsInvalidAndNullJson() {
        assertNull(parseKodikPlaybackSnapshot(null))
        assertNull(parseKodikPlaybackSnapshot("null"))
        assertNull(parseKodikPlaybackSnapshot("not json"))
    }

    @Test
    fun clampsNegativeAndNonFiniteValuesToZero() {
        val snapshot = parseKodikPlaybackSnapshot("{\"time\":-1,\"duration\":\"NaN\",\"ended\":false}")

        assertEquals(0L, snapshot?.positionMillis)
        assertEquals(0L, snapshot?.durationMillis)
    }

    @Test
    fun parsesForceSaveFlagFromSeekOrPauseEvents() {
        val snapshot = parseKodikPlaybackSnapshot("{\"time\":50,\"duration\":100,\"ended\":false,\"forceSave\":true}")
        assertEquals(50_000L, snapshot?.positionMillis)
        assertTrue(snapshot?.forceSave ?: false)
        assertFalse(snapshot?.started ?: true)
    }

    @Test
    fun preservesPlaybackStartedSignalFromKodik() {
        val snapshot = parseKodikPlaybackSnapshot("{\"time\":2,\"duration\":100,\"ended\":false,\"started\":true}")
        assertTrue(snapshot?.started ?: false)
    }

    @Test
    fun acceptsTrustedKodikOriginsButRejectsUntrustedSuffixesAndHttp() {
        assertTrue(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com"))
        assertTrue(KodikLinkPolicy.isTrustedOrigin("https://sub.kodikplayer.com"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("http://kodikplayer.com"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com.attacker.test"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com:8443"))
    }
}
