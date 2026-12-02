package com.yubera.app.core.player

data class KodikEpisode(
    val number: Int,
    val title: String,
    val link: String
)

data class KodikSource(
    val id: String,
    val title: String,
    val episodes: List<KodikEpisode>
)

interface KodikRepository {
    suspend fun getSources(animeId: String): List<KodikSource>
}

/**
 * Restricts player URLs to HTTPS pages owned by known Kodik hostnames.
 * A dot boundary prevents accepting attacker-owned suffixes such as
 * kodikplayer.com.attacker.example.
 */
object KodikLinkPolicy {
    internal val trustedHostsForEmbed = setOf(
        "kodik.info",
        "kodik.biz",
        "kodik.cc",
        "kodik.online",
        "kodikplayer.com",
        "kodikres.com"
    )

    private val trustedHosts = trustedHostsForEmbed

    fun isTrustedOrigin(rawOrigin: String): Boolean {
        val uri = runCatching { java.net.URI(rawOrigin) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.rawUserInfo != null || (uri.port != -1 && uri.port != 443)) return false
        if (uri.path.isNullOrEmpty().not() && uri.path != "/") return false
        if (uri.rawQuery != null || uri.rawFragment != null) return false
        val host = uri.host?.lowercase(java.util.Locale.ROOT)?.removeSuffix(".") ?: return false
        return trustedHosts.any { host == it || host.endsWith(".$it") }
    }

    fun isTrustedHttpsUrl(raw: String): Boolean {
        val uri = runCatching { java.net.URI(raw) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.rawUserInfo != null || (uri.port != -1 && uri.port != 443)) return false
        val host = uri.host?.lowercase(java.util.Locale.ROOT)?.removeSuffix(".") ?: return false
        return trustedHosts.any { host == it || host.endsWith(".$it") }
    }

    /**
     * Nested player frames may be hosted by a separate HTTPS streaming/CDN provider.
     * Keep the wrapper's top-level navigation restricted to Kodik, but do not
     * mistakenly block a legitimate secure iframe just because its host is not Kodik.
     */
    fun isSafeEmbeddedFrameUrl(raw: String): Boolean {
        val uri = runCatching { java.net.URI(raw) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.rawUserInfo != null || (uri.port != -1 && uri.port != 443)) return false
        val host = uri.host?.lowercase(java.util.Locale.ROOT)?.removeSuffix(".") ?: return false
        return host.isNotBlank()
    }

    fun isAllowedNavigation(raw: String, isMainFrame: Boolean): Boolean =
        if (isMainFrame) isTrustedHttpsUrl(raw) else isSafeEmbeddedFrameUrl(raw)

    fun isSameTrustedHost(first: String?, second: String?): Boolean {
        val firstUri = first?.let { runCatching { java.net.URI(it) }.getOrNull() } ?: return false
        val secondUri = second?.let { runCatching { java.net.URI(it) }.getOrNull() } ?: return false
        val firstHost = firstUri.host?.lowercase(java.util.Locale.ROOT)?.removeSuffix(".") ?: return false
        val secondHost = secondUri.host?.lowercase(java.util.Locale.ROOT)?.removeSuffix(".") ?: return false
        return isTrustedHttpsUrl(first.orEmpty()) &&
            isTrustedHttpsUrl(second.orEmpty()) &&
            firstHost == secondHost
    }
}
