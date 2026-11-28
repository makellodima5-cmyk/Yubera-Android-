package com.yubera.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import org.junit.Rule
import org.junit.Test

class MainActivityStartupRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun welcomeAndTestRegistrationRemainAvailableAfterStartup() {
        waitForWelcome()
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
    }

    @Test
    fun warmResumeAndActivityRecreationDoNotRestartStartupSplash() {
        waitForWelcome()

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        waitForWelcome()

        composeRule.activityRule.scenario.recreate()
        waitForWelcome()
    }

    private fun waitForWelcome() {
        composeRule.waitUntil(timeoutMillis = 12_000) {
            try {
                composeRule.onNodeWithText("Войти").assertExists()
                true
            } catch (_: AssertionError) {
                false
            }
        }
        composeRule.onNodeWithText("Войти").assertExists()
    }
}
