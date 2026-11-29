package com.yubera.app.core.ui.components

import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yubera.app.core.ui.theme.YuberaPressed
import com.yubera.app.core.ui.theme.YuberaTheme
import com.yubera.app.data.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeInteractiveColorsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun centralizedPressedColorIsProvidedToMaterialInteractiveControls() {
        val observed = mutableStateOf<Color?>(null)
        composeRule.setContent {
            YuberaTheme(themeMode = ThemeMode.DARK) {
                val rippleColor = LocalRippleConfiguration.current?.color
                SideEffect { observed.value = rippleColor }
            }
        }

        composeRule.runOnIdle {
            assertEquals(YuberaPressed, observed.value)
        }
    }
}
