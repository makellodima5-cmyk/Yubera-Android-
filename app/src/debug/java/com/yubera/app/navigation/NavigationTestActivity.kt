package com.yubera.app.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.yubera.app.core.ui.theme.YuberaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NavigationTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YuberaTheme {
                AppNavHost()
            }
        }
    }
}
