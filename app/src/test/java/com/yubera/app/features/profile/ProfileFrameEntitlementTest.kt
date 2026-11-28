package com.yubera.app.features.profile

import com.yubera.app.data.auth.YuberaCommunityProfile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileFrameEntitlementTest {
    @Test
    fun supportFramesRequireExplicitEntitlement() {
        val profile = YuberaCommunityProfile(availableSupportFrames = listOf("support-frame"))
        assertTrue(isProfileFrameAvailable("support-frame", profile))
        assertFalse(isProfileFrameAvailable("locked-support-frame", profile))
    }

    @Test
    fun plusFramesRequireActivePlus() {
        val frame = "YUBERA_Plus_Avatar_Frame_01_Sakura_Gold.webp"
        assertTrue(isProfileFrameAvailable(frame, YuberaCommunityProfile(isPlus = true)))
        assertFalse(isProfileFrameAvailable(frame, YuberaCommunityProfile(isPlus = false)))
    }

    @Test
    fun adminFramesRequireAdminAndExplicitEntitlement() {
        val frame = "Admin_Frame_03.webp"
        assertTrue(isProfileFrameAvailable(frame, YuberaCommunityProfile(isAdmin = true, availableAdminFrames = listOf(frame))))
        assertFalse(isProfileFrameAvailable(frame, YuberaCommunityProfile(isAdmin = true)))
        assertFalse(isProfileFrameAvailable(frame, YuberaCommunityProfile(isAdmin = false, availableAdminFrames = listOf(frame))))
    }

    @Test
    fun noFrameIsAllowedByScreenAndNullIsNotValidatedHere() {
        assertTrue(isProfileFrameAvailable("Ramka_Admin_01.webp", YuberaCommunityProfile(isAdmin = true, availableAdminFrames = listOf("Ramka_Admin_01.webp"))))
        assertFalse(isProfileFrameAvailable("Ramka_Admin_01.webp", YuberaCommunityProfile(isAdmin = false)))
    }
}
