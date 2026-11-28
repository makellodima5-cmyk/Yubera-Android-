package com.yubera.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
import org.junit.Rule
import org.junit.Test

class MainActivityStartupRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartResolvesToWelcomeAndKeepsRegistrationAvailable() {
        val registrationReached = runCatching {
            composeRule.waitUntil(timeoutMillis = 30_000) {
            try {
                composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
                true
            } catch (_: AssertionError) {
                false
            }
            }
        }.isSuccess
        if (!registrationReached) composeRule.onRoot().printToLog("YUBERA_STARTUP_FAILURE")
        assert(registrationReached) { "MainActivity did not reach welcome/registration within 30 seconds." }
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
    }
}
