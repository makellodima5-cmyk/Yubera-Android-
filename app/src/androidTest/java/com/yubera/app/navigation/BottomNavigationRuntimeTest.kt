package com.yubera.app.navigation

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BottomNavigationRuntimeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<NavigationTestActivity>()

    @Test
    fun allFiveTopLevelDestinationsCanBeSelected() {
        composeRule.waitForIdle()
        AppDestination.all.forEach { destination ->
            val tab = composeRule.onNodeWithTag("bottom-nav-${destination.route}")
            tab.performClick()
            composeRule.waitForIdle()
            tab.assertIsSelected()
        }
    }
}
