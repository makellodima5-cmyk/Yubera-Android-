package com.yubera.app.features.updates

import java.net.URL

/**
 * Restricts APK update downloads and redirects to the same HTTPS host policy used by manifests.
 * Relative redirects are resolved before the shared manifest URL policy validates them.
 */
internal object ApkDownloadUrlPolicy {
    fun isAllowed(url: String): Boolean = AppUpdateManifestPolicy.isAllowedApkUrl(url)

    fun resolveRedirect(baseUrl: String, location: String): String? = runCatching {
        require(location.isNotBlank())
        URL(URL(baseUrl), location).toString().takeIf(::isAllowed)
    }.getOrNull()
}
