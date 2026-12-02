package com.yubera.app.core.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YoutubeEmbedPolicyTest {
    @Test
    fun usesTheRealWebsiteOriginAsTheWebViewReferrer() {
        assertEquals(
            "https://yume-website.yumesupport833.workers.dev/android-player/",
            YoutubeEmbedPolicy.appReferrerBaseUrl("com.yubera.app")
        )
    }

    @Test
    fun buildsAnEmbedDocumentWithAValidWebsiteOriginAndReferrerPolicy() {
        val html = YoutubeEmbedPolicy.buildEmbedDocument("abc123DEF_9", "com.yubera.app")
        assertNotNull(html)
        assertTrue(html!!.contains("https://www.youtube-nocookie.com/embed/abc123DEF_9"))
        assertTrue(html.contains("origin=https%3A%2F%2Fyume-website.yumesupport833.workers.dev"))
        assertTrue(html.contains("referrerpolicy=\"origin\""))
        assertTrue(html.contains("<meta name=\"referrer\""))
    }

    @Test
    fun rejectsInvalidVideoIdsAndApplicationIdentifiers() {
        assertNull(YoutubeEmbedPolicy.buildEmbedDocument("not/a/video", "com.yubera.app"))
        assertNull(YoutubeEmbedPolicy.buildEmbedDocument("abc123DEF_9", "https://example.com"))
        assertFalse(YoutubeEmbedPolicy.isValidVideoId(null))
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
