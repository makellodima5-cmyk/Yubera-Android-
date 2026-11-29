package com.yubera.app.core.startup

import android.content.res.Configuration
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.boundsInRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.fetchSemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StartupScreenCompactHeightTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun initializingSplashFits320And360DpViewports() {
        listOf(320, 360).forEach { heightDp ->
            composeRule.setContent {
                val configuration = Configuration(LocalConfiguration.current).apply { screenHeightDp = heightDp }
                CompositionLocalProvider(LocalConfiguration provides configuration) {
                    Box(Modifier.fillMaxWidth().height(heightDp.dp).testTag("splash_viewport")) {
                        StartupScreen(
                            state = StartupUiState.Initializing,
                            onRetry = {},
                            minimumDisplayMillis = 0L,
                            onReady = {}
                        )
                    }
                }
            }

            composeRule.onNodeWithTag("splash_logo").assertIsDisplayed()
            composeRule.onNodeWithTag("splash_loading_indicator").assertIsDisplayed()

            val viewport = composeRule.onNodeWithTag("splash_viewport").fetchSemanticsNode().boundsInRoot
            val logo = composeRule.onNodeWithTag("splash_logo").fetchSemanticsNode().boundsInRoot
            val spinner = composeRule.onNodeWithTag("splash_loading_indicator").fetchSemanticsNode().boundsInRoot

            assertTrue("Splash viewport should be $heightDp dp high", viewport.height >= heightDp * composeRule.density - 1f)
            assertTrue("Logo is clipped on $heightDp dp viewport: $logo vs $viewport", logo.top >= viewport.top && logo.bottom <= viewport.bottom)
            assertTrue("Loading indicator is clipped on $heightDp dp viewport: $spinner vs $viewport", spinner.top >= viewport.top && spinner.bottom <= viewport.bottom)
        }
    }

    @Test
    fun retryableFailureControlsFit320DpViewport() {
        val heightDp = 320
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply { screenHeightDp = heightDp }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                Box(Modifier.fillMaxWidth().height(heightDp.dp).testTag("splash_viewport")) {
                    StartupScreen(
                        state = StartupUiState.Failed(retryable = true),
                        onRetry = {},
                        minimumDisplayMillis = 0L,
                        onReady = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("Не удалось подготовить приложение").assertIsDisplayed()
        composeRule.onNodeWithText("Повторить").assertIsDisplayed()

        val viewport = composeRule.onNodeWithTag("splash_viewport").fetchSemanticsNode().boundsInRoot
        val error = composeRule.onNodeWithText("Не удалось подготовить приложение").fetchSemanticsNode().boundsInRoot
        val retry = composeRule.onNodeWithText("Повторить").fetchSemanticsNode().boundsInRoot

        assertTrue("Failure text is clipped on compact viewport: $error vs $viewport", error.top >= viewport.top && error.bottom <= viewport.bottom)
        assertTrue("Retry button is clipped on compact viewport: $retry vs $viewport", retry.top >= viewport.top && retry.bottom <= viewport.bottom)
    }
}
