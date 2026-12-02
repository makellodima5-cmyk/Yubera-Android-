package com.yubera.app.core.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YoutubeEmbedPolicyTest {
    @Test
    fun acceptsValidYouTubeVideoIdsOnly() {
        assertTrue(YoutubeEmbedPolicy.isValidVideoId("abc123DEF_9"))
        assertFalse(YoutubeEmbedPolicy.isValidVideoId(null))
        assertFalse(YoutubeEmbedPolicy.isValidVideoId("not/a/video"))
        assertFalse(YoutubeEmbedPolicy.isValidVideoId("short"))
    }

    @Test
    fun acceptsOnlyTrustedSecureEmbedUrls() {
        assertTrue(YoutubeEmbedPolicy.isAllowedEmbedUrl("https://www.youtube-nocookie.com/embed/abc123DEF_9"))
        assertTrue(YoutubeEmbedPolicy.isAllowedEmbedUrl("https://youtube-nocookie.com/embed/abc123DEF_9?rel=0"))
        assertFalse(YoutubeEmbedPolicy.isAllowedEmbedUrl("http://www.youtube-nocookie.com/embed/abc123DEF_9"))
        assertFalse(YoutubeEmbedPolicy.isAllowedEmbedUrl("https://www.youtube-nocookie.com.attacker.test/embed/abc123DEF_9"))
        assertFalse(YoutubeEmbedPolicy.isAllowedEmbedUrl("https://user@www.youtube-nocookie.com/embed/abc123DEF_9"))
        assertFalse(YoutubeEmbedPolicy.isAllowedEmbedUrl("https://www.youtube-nocookie.com:8443/embed/abc123DEF_9"))
        assertFalse(YoutubeEmbedPolicy.isAllowedEmbedUrl("https://www.youtube-nocookie.com/watch?v=abc123DEF_9"))
    }

    @Test
    fun permitsYouTubeFrameNavigationButNotArbitraryOrInsecureHosts() {
        assertTrue(YoutubeEmbedPolicy.isAllowedNavigationUrl("https://www.youtube.com/embed/abc123DEF_9"))
        assertTrue(YoutubeEmbedPolicy.isAllowedNavigationUrl("https://consent.youtube.com/"))
        assertFalse(YoutubeEmbedPolicy.isAllowedNavigationUrl("https://youtube.com.attacker.test/"))
        assertFalse(YoutubeEmbedPolicy.isAllowedNavigationUrl("http://www.youtube.com/embed/abc123DEF_9"))
        assertFalse(YoutubeEmbedPolicy.isAllowedNavigationUrl("https://www.youtube.com:8443/embed/abc123DEF_9"))
    }
}
