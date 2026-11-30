package com.yubera.app.features.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CollectionFormPolicyTest {
    @Test fun trimsLeadingAndTrailingWhitespace() {
        assertEquals("Anime", CollectionFormPolicy.normalizeTitle("  Anime  "))
    }

    @Test fun rejectsBlankTitle() {
        assertEquals("Введите название подборки.", CollectionFormPolicy.validationError("   \n "))
    }

    @Test fun acceptsTitleAtServerLimit() {
        assertNull(CollectionFormPolicy.validationError("a".repeat(50)))
    }

    @Test fun rejectsTitleOverServerLimit() {
        assertEquals("Название не должно превышать 50 символов.", CollectionFormPolicy.validationError("a".repeat(51)))
    }
}
