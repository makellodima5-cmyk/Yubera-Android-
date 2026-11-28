package com.yubera.app.navigation

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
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
        AppDestination.all.forEach { destination ->
            val item = composeRule.onNodeWithContentDescription(
                destination.label,
                useUnmergedTree = true
            )
            item.performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText(destination.label).assertIsSelected()
        }
    }
}
