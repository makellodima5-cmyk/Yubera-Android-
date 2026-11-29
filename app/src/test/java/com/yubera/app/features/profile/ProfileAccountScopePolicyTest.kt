package com.yubera.app.features.profile

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileAccountScopePolicyTest {
    @Test
    fun cacheCanBeReusedOnlyWithinSameAccount() {
        assertFalse(profileCacheAccountChanged("account-a", "account-a"))
        assertTrue(profileCacheAccountChanged("account-a", "account-b"))
        assertTrue(profileCacheAccountChanged("account-a", null))
        assertTrue(profileCacheAccountChanged(null, "account-a"))
        assertFalse(profileCacheAccountChanged(null, null))
    }
}
