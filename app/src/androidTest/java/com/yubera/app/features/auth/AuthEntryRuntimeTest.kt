package com.yubera.app.features.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class AuthEntryRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<AuthTestActivity>()

    @Test
    fun welcomeScreenKeepsRegistrationAvailableInTestBuild() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
    }

    @Test
    fun registrationLinkNavigatesToSignInAndBackToRegistration() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Регистрация").performClick()
        composeRule.onNodeWithText("Зарегистрироваться").assertIsDisplayed()
        composeRule.onNodeWithText("Или войти").performClick()
        composeRule.onNodeWithText("Вход").assertIsDisplayed()
        composeRule.onNodeWithText("Войти через Telegram").assertIsDisplayed()
        composeRule.onNodeWithText("Или зарегистрироваться").performClick()
        composeRule.onNodeWithText("Регистрация").assertIsDisplayed()
        composeRule.onNodeWithText("Зарегистрироваться").assertIsDisplayed()
    }
}
