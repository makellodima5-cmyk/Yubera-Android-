package com.yubera.app.data.news

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import com.yubera.app.features.news.isAllowedYoutubeEmbed
import org.junit.Test

class NewsVideoExtractionTest {
    @Test
    fun extractsWatchShortAndEmbedUrlsAndNormalizesHttps() {
        assertEquals("https://www.youtube.com/watch?v=abc123", extractNewsVideoUrl("https://www.youtube.com/watch?v=abc123"))
        assertEquals("https://www.youtube.com/watch?v=abc123", extractNewsVideoUrl("http://youtu.be/abc123"))
        assertEquals("https://www.youtube.com/watch?v=abc123", extractNewsVideoUrl("https://www.youtube.com/embed/abc123"))
    }

    @Test
    fun extractsMultipleVideosAndDeduplicatesByVideoId() {
        val raw = """
            https://www.youtube.com/watch?v=abc123
            https://youtu.be/def456
            https://www.youtube.com/embed/abc123
            https://youtube.com/shorts/ghi789
        """.trimIndent()
        assertEquals(
            listOf(
                "https://www.youtube.com/watch?v=abc123",
                "https://www.youtube.com/watch?v=def456",
                "https://www.youtube.com/watch?v=ghi789"
            ),
            extractNewsVideoUrls(raw)
        )
        assertEquals("https://www.youtube.com/watch?v=abc123", extractNewsVideoUrl(raw))
    }

    @Test
    fun embedNavigationAllowsOnlyTrustedHttpsHostPathAndPort() {
        assertTrue(isAllowedYoutubeEmbed("https://www.youtube-nocookie.com/embed/abc123"))
        assertTrue(isAllowedYoutubeEmbed("https://youtube-nocookie.com/embed/abc123"))
        assertFalse(isAllowedYoutubeEmbed("http://www.youtube-nocookie.com/embed/abc123"))
        assertFalse(isAllowedYoutubeEmbed("https://www.youtube-nocookie.com:8080/embed/abc123"))
        assertFalse(isAllowedYoutubeEmbed("https://user@www.youtube-nocookie.com/embed/abc123"))
        assertFalse(isAllowedYoutubeEmbed("https://www.youtube-nocookie.com/watch?v=abc123"))
        assertFalse(isAllowedYoutubeEmbed("https://evil-youtube-nocookie.com/embed/abc123"))
        assertFalse(isAllowedYoutubeEmbed("https://www.youtube-nocookie.com/embed/short"))
    }

    @Test
    fun ignoresNonYoutubeUrls() {
        assertNull(extractNewsVideoUrl("https://example.com/video"))
    }
}
