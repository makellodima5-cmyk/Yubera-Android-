package com.yubera.app.navigation

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNode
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
            val tabMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab) and
                hasText(destination.label, substring = false)
            val tab = composeRule.onNode(tabMatcher)
            tab.performClick()
            composeRule.waitForIdle()
            tab.assertIsSelected()
        }
    }
}
