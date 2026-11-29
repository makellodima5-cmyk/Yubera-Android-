package com.yubera.app.features.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import kotlin.math.roundToInt

class AuthEntryRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<AuthTestActivity>()

    @Test
    fun welcomeScreenKeepsRegistrationAvailableInTestBuild() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
    }

    @Test
    fun authScreensScrollOnlyWhenCompactAndKeepActionsReachable() {
        resizeWindow(360, 700)
        composeRule.composeRule.onAllNodes(hasScrollAction()).assertCountEquals(0)
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()

        resizeWindow(360, 320)
        composeRule.composeRule.onAllNodes(hasScrollAction()).assertCountEquals(1)
        composeRule.onNodeWithText("Регистрация").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Регистрация").performClick()
        composeRule.composeRule.onAllNodes(hasScrollAction()).assertCountEquals(1)
        composeRule.onNodeWithText("Зарегистрироваться").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("войти").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("войти").performClick()
        composeRule.composeRule.onAllNodes(hasScrollAction()).assertCountEquals(1)
        composeRule.onNodeWithText("Войти через Telegram").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("зарегистрироваться").performScrollTo().assertIsDisplayed()
    }

    private fun resizeWindow(widthDp: Int, heightDp: Int) {
        val density = composeRule.activity.resources.displayMetrics.density
        composeRule.runOnUiThread {
            composeRule.activity.window.setLayout(
                (widthDp * density).roundToInt(),
                (heightDp * density).roundToInt()
            )
        }
        composeRule.waitForIdle()
    }

    @Test
    fun registrationLinkNavigatesToSignInAndBackToRegistration() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Регистрация").performClick()
        composeRule.onNodeWithText("Зарегистрироваться").assertIsDisplayed()
        composeRule.onNodeWithText("войти").performClick()
        composeRule.onNodeWithText("Вход").assertIsDisplayed()
        composeRule.onNodeWithText("Войти через Telegram").assertIsDisplayed()
        composeRule.onNodeWithText("зарегистрироваться").performClick()
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
        composeRule.onNodeWithText("Зарегистрироваться").assertIsDisplayed()
    }
}
