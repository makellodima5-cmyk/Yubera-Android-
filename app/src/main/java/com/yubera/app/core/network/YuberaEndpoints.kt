package com.yubera.app.core.network

/**
 * Public Yubera origin used by the website and the native Kodik iframe wrapper.
 * It must match the website's SITE_ORIGIN so Kodik receives the permitted
 * Yubera Referer rather than a direct top-level Kodik navigation.
 */
object YuberaEndpoints {
    const val SITE_ORIGIN = "https://yume-website.yumesupport833.workers.dev"
    const val API_BASE_URL = "$SITE_ORIGIN/"

    fun isTrustedAndroidPlayerUrl(raw: String): Boolean {
        val uri = runCatching { java.net.URI(raw) }.getOrNull() ?: return false
        val expectedHost = runCatching { java.net.URI(SITE_ORIGIN).host }.getOrNull() ?: return false
        val host = uri.host ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            host.equals(expectedHost, ignoreCase = true) &&
            uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443) &&
            uri.path == "/api/android-player"
    }
}
