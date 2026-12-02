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

    @Test
    fun onlyTrustedKodikPagesMayNavigateTheMainFrame() {
        assertTrue(KodikLinkPolicy.isAllowedNavigation("https://kodik.info/embed/123", isMainFrame = true))
        assertTrue(KodikLinkPolicy.isAllowedNavigation("https://sub.kodikplayer.com/player", isMainFrame = true))
        assertFalse(KodikLinkPolicy.isAllowedNavigation("https://stream-cdn.example/watch", isMainFrame = true))
    }

    @Test
    fun secureExternalProviderFramesAreAllowedButUnsafeSchemesAreRejected() {
        assertTrue(KodikLinkPolicy.isAllowedNavigation("https://stream-cdn.example/video/1", isMainFrame = false))
        assertTrue(KodikLinkPolicy.isAllowedNavigation("https://kodik.cc/serial/1", isMainFrame = false))
        assertFalse(KodikLinkPolicy.isAllowedNavigation("http://stream-cdn.example/video/1", isMainFrame = false))
        assertFalse(KodikLinkPolicy.isAllowedNavigation("file:///data/local/tmp/player.html", isMainFrame = false))
        assertFalse(KodikLinkPolicy.isAllowedNavigation("https://user@stream-cdn.example/video/1", isMainFrame = false))
        assertFalse(KodikLinkPolicy.isAllowedNavigation("https://stream-cdn.example:8443/video/1", isMainFrame = false))
    }
}
