package com.yubera.app.features.updates

import java.net.URL

/**
 * Restricts APK update downloads and redirects to HTTPS on approved distribution hosts.
 * Only default HTTPS port or explicit 443 is accepted; credentials are never allowed.
 */
internal object ApkDownloadUrlPolicy {
    private val allowedHosts = setOf(
        "yume-website.yumesupport833.workers.dev",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github.com"
    )

    fun isAllowed(url: String): Boolean = runCatching {
        val parsed = URL(url)
        parsed.protocol.equals("https", ignoreCase = true) &&
            parsed.host.lowercase() in allowedHosts &&
            (parsed.port == -1 || parsed.port == 443) &&
            parsed.userInfo == null
    }.getOrDefault(false)

    fun resolveRedirect(baseUrl: String, location: String): String? = runCatching {
        require(location.isNotBlank())
        URL(URL(baseUrl), location).toString().takeIf(::isAllowed)
    }.getOrNull()
}
