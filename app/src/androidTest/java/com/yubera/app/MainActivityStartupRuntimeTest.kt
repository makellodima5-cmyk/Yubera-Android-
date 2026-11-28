package com.yubera.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class MainActivityStartupRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartResolvesToWelcomeAndKeepsRegistrationAvailable() {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            try {
                composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
                true
            } catch (_: AssertionError) {
                false
            }
        }
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
    }
}
