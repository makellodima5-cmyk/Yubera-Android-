package com.yubera.app

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class MainActivityStartupRuntimeTest {
    companion object {
        @BeforeClass
        @JvmStatic
        fun grantNotificationPermissionBeforeMainActivityLaunch() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
                    "com.yubera.app",
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }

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
