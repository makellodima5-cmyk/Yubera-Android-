package com.yubera.app.core.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemAnimationSettingsTest {
    @Test
    fun allowsMotionWhenAllSystemScalesAreEnabled() {
        assertTrue(systemAnimationsEnabled(1f, 1f, 1f))
    }

    @Test
    fun disablesMotionWhenAnySystemScaleIsZero() {
        assertFalse(systemAnimationsEnabled(0f, 1f, 1f))
        assertFalse(systemAnimationsEnabled(1f, 0f, 1f))
        assertFalse(systemAnimationsEnabled(1f, 1f, 0f))
    }

    @Test
    fun disablesMotionForInvalidScaleValues() {
        assertFalse(systemAnimationsEnabled(Float.NaN, 1f, 1f))
        assertFalse(systemAnimationsEnabled(1f, Float.POSITIVE_INFINITY, 1f))
    }
}
