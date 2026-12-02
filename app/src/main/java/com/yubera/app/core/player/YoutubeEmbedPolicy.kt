package com.yubera.app.core.player

import java.net.URI
import java.util.Locale

/**
 * Video ID validation and navigation allowlist for the same-origin YouTube player wrapper.
 */
object YoutubeEmbedPolicy {
    private const val VIDEO_ID_PATTERN = "[A-Za-z0-9_-]{6,20}"
    private val embedHosts = setOf("youtube-nocookie.com", "www.youtube-nocookie.com")
    private val navigationHosts = setOf(
        "youtube-nocookie.com",
        "www.youtube-nocookie.com",
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "consent.youtube.com"
    )

    fun isValidVideoId(value: String?): Boolean =
        value != null && value.matches(Regex(VIDEO_ID_PATTERN))

    fun isAllowedEmbedUrl(raw: String): Boolean {
        val uri = runCatching { URI(raw.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            host in embedHosts &&
            uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443) &&
            uri.path?.matches(Regex("/embed/$VIDEO_ID_PATTERN")) == true &&
            uri.rawFragment == null
    }

    fun isAllowedNavigationUrl(raw: String): Boolean {
        val uri = runCatching { URI(raw.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            host in navigationHosts &&
            uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443)
    }
}
