package com.yubera.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToLog
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainActivityStartupRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartResolvesToWelcomeAndRegistrationScreenOpens() {
        val welcomeReached = runCatching {
            composeRule.waitUntil(timeoutMillis = 30_000) {
                runCatching {
                    composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
        }.isSuccess
        if (!welcomeReached) composeRule.onRoot().printToLog("YUBERA_STARTUP_FAILURE")
        assertTrue("MainActivity did not reach welcome/registration within 30 seconds.", welcomeReached)

        composeRule.onNodeWithText("Регистрация").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            runCatching {
                composeRule.onNodeWithText("Зарегистрироваться").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Зарегистрироваться").assertIsDisplayed()
    }
}
