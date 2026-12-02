package com.yubera.app.features.profile

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileAccountScopePolicyTest {
    @Test
    fun avatarInputIsReadWithinTwoMegabyteLimit() {
        val accepted = ByteArray(MAX_AVATAR_INPUT_BYTES) { 1 }
        assertEquals(MAX_AVATAR_INPUT_BYTES, readAvatarInputBounded(ByteArrayInputStream(accepted))?.size)
        val rejected = ByteArray(MAX_AVATAR_INPUT_BYTES + 1) { 1 }
        assertNull(readAvatarInputBounded(ByteArrayInputStream(rejected)))
        assertNull(readAvatarInputBounded(ByteArrayInputStream(byteArrayOf())))
    }

    @Test
    fun cacheCanBeReusedOnlyWithinSameAccount() {
        assertFalse(profileCacheAccountChanged("account-a", "account-a"))
        assertTrue(profileCacheAccountChanged("account-a", "account-b"))
        assertTrue(profileCacheAccountChanged("account-a", null))
        assertTrue(profileCacheAccountChanged(null, "account-a"))
        assertFalse(profileCacheAccountChanged(null, null))
    }
}
