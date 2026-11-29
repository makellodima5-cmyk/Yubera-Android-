package com.yubera.app.features.updates

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkDownloadUrlPolicyTest {
    @Test
    fun allowsApprovedHttpsDistributionHosts() {
        assertTrue(ApkDownloadUrlPolicy.isAllowed("https://objects.githubusercontent.com/release.apk"))
        assertTrue(ApkDownloadUrlPolicy.isAllowed("https://release-assets.githubusercontent.com/release.apk"))
        assertTrue(ApkDownloadUrlPolicy.isAllowed("https://github.com/example/release.apk"))
        assertTrue(ApkDownloadUrlPolicy.isAllowed("https://github.com:443/example/release.apk"))
    }

    @Test
    fun rejectsUntrustedSchemesHostsPortsAndCredentials() {
        assertFalse(ApkDownloadUrlPolicy.isAllowed("http://github.com/release.apk"))
        assertFalse(ApkDownloadUrlPolicy.isAllowed("https://example.com/release.apk"))\n        assertFalse(ApkDownloadUrlPolicy.isAllowed("https://yume-website.yumesupport833.workers.dev/update.apk"))
        assertFalse(ApkDownloadUrlPolicy.isAllowed("https://github.com:8443/release.apk"))
        assertFalse(ApkDownloadUrlPolicy.isAllowed("https://user:pass@github.com/release.apk"))
    }

    @Test
    fun redirectsResolveRelativeLocationsAndRemainHostRestricted() {
        val base = "https://github.com/example/releases/download/v1/app.apk"
        assertNotNull(ApkDownloadUrlPolicy.resolveRedirect(base, "https://release-assets.githubusercontent.com/app.apk"))
        assertNotNull(ApkDownloadUrlPolicy.resolveRedirect(base, "../app.apk"))
        assertNull(ApkDownloadUrlPolicy.resolveRedirect(base, "https://example.com/app.apk"))
        assertNull(ApkDownloadUrlPolicy.resolveRedirect(base, "http://github.com/app.apk"))
    }
}
