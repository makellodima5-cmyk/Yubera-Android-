package com.yubera.app.features.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class AuthEntryRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<AuthTestActivity>()

    @Test
    fun welcomeScreenKeepsRegistrationAvailableInTestBuild() {
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
        composeRule.onNodeWithText("Твой мир аниме").assertExists()
    }
}
