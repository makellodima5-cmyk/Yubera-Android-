package com.yubera.app.features.auth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.yubera.app.core.ui.theme.YuberaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YuberaTheme {
                AuthNavHost()
            }
        }
    }
}
