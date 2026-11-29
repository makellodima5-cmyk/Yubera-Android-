package com.yubera.app.core.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KodikLinkPolicyTest {
    @Test
    fun acceptsTrustedPlayerOriginsAndRejectsUnsafeOriginVariants() {
        assertTrue(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com"))
        assertTrue(KodikLinkPolicy.isTrustedOrigin("https://sub.kodikplayer.com"))
        assertTrue(KodikLinkPolicy.isTrustedOrigin("https://kodik.info"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("http://kodikplayer.com"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com.attacker.test"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com:8443"))
        assertFalse(KodikLinkPolicy.isTrustedOrigin("https://kodikplayer.com/path"))
    }
}
