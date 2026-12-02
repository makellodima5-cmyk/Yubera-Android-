package com.yubera.app.core.player

import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import com.yubera.app.core.network.YuberaEndpoints

/**
 * YouTube embed identity and navigation policy for Android WebViews.
 *
 * The HTML document is loaded with an HTTPS base URL whose host is the
 * application's package identifier. Android WebView then provides that
 * identity as the iframe's HTTP Referer.
 */
object YoutubeEmbedPolicy {
    private const val VIDEO_ID_PATTERN = "[A-Za-z0-9_-]{6,20}"
    private val applicationIdPattern = Regex("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+")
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

    fun appReferrerBaseUrl(applicationId: String): String? {
        if (!applicationIdPattern.matches(applicationId)) return null
        return YuberaEndpoints.SITE_ORIGIN + "/android-player/"
    }

    fun buildEmbedDocument(videoId: String, applicationId: String): String? {
        if (!isValidVideoId(videoId)) return null
        val baseUrl = appReferrerBaseUrl(applicationId) ?: return null
        val origin = YuberaEndpoints.SITE_ORIGIN
        val encodedOrigin = URLEncoder.encode(origin, StandardCharsets.UTF_8.name())
        return """<!doctype html>
<html lang="ru">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<meta name="referrer" content="origin">
<style>html,body{margin:0;width:100%;height:100%;background:#000;overflow:hidden}iframe{display:block;width:100%;height:100%;border:0}</style>
</head>
<body>
<iframe
  src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&amp;rel=0&amp;enablejsapi=1&amp;origin=$encodedOrigin"
  title="YouTube video"
  frameborder="0"
  allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
  allowfullscreen
  referrerpolicy="origin">
</iframe>
</body>
</html>"""
    }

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
