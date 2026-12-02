package com.yubera.app

import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.yubera.app.core.startup.StartupDestination
import com.yubera.app.core.startup.StartupScreen
import com.yubera.app.core.startup.StartupUiState
import com.yubera.app.core.startup.StartupViewModel
import com.yubera.app.core.ui.theme.YuberaTheme
import com.yubera.app.features.auth.AuthNavHost
import com.yubera.app.features.profile.SettingsViewModel
import com.yubera.app.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    // Notification permission is requested once at first launch on Android 13+.
    private val notificationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val startupViewModel: StartupViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private var pendingAnimeRoute by mutableStateOf<PendingAnimeRoute?>(null)
    private var pendingOpenNotifications by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        pendingAnimeRoute=intent.toPendingAnimeRoute()
        pendingOpenNotifications = intent.action == ACTION_OPEN_NOTIFICATIONS
        setContent {
            val settings by settingsViewModel.settings.collectAsState()
            YuberaTheme(themeMode=settings.themeMode) {
                val state by startupViewModel.uiState.collectAsState()
                var accountWarmupCompleted by remember { mutableStateOf(false) }
                LaunchedEffect(state) {
                    when (val current = state) {
                        is StartupUiState.Ready -> {
                            if (current.destination == StartupDestination.Home) {
                                settingsViewModel.awaitAccountProfileWarmup()
                            }
                            accountWarmupCompleted = true
                        }
                        StartupUiState.Initializing, is StartupUiState.Failed -> accountWarmupCompleted = false
                    }
                }
                var splashFinished by remember { mutableStateOf(startupViewModel.isSplashCompleted()) }
                Crossfade(targetState=splashFinished && accountWarmupCompleted && state is StartupUiState.Ready,animationSpec=tween(240),label="startupToApp") { showApp ->
                    if(!showApp) StartupScreen(state,startupViewModel::retry,3_000L) { startupViewModel.markSplashCompleted(); splashFinished=true }
                    else when(val ready=state) {
                        StartupUiState.Initializing, is StartupUiState.Failed -> StartupScreen(ready,startupViewModel::retry,3_000L) { splashFinished=false }
                        is StartupUiState.Ready -> when(ready.destination) {
                            StartupDestination.SignIn -> AuthNavHost()
                            StartupDestination.Home -> AppNavHost(
                                pendingAnimeRoute = pendingAnimeRoute,
                                onAnimeRouteHandled = { pendingAnimeRoute = null },
                                openNotificationsOnLaunch = pendingOpenNotifications,
                                onNotificationsRouteHandled = { pendingOpenNotifications = false }
                            )
                        }
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            val prefs = getSharedPreferences("yubera_permissions", MODE_PRIVATE)
            if (!prefs.getBoolean("notifications_requested", false)) {
                prefs.edit().putBoolean("notifications_requested", true).apply()
                window.decorView.post { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
        }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); pendingAnimeRoute=intent.toPendingAnimeRoute(); pendingOpenNotifications = intent.action == ACTION_OPEN_NOTIFICATIONS }
    companion object {
        const val ACTION_OPEN_EPISODE="com.yubera.app.action.OPEN_EPISODE"
        const val ACTION_OPEN_NOTIFICATIONS="com.yubera.app.action.OPEN_NOTIFICATIONS"
        const val EXTRA_ANIME_ID="com.yubera.app.extra.ANIME_ID"
        const val EXTRA_EPISODE_NUMBER="com.yubera.app.extra.EPISODE_NUMBER"
    }
}
data class PendingAnimeRoute(val animeId:String,val episodeNumber:Int?=null)
internal fun Intent.toPendingAnimeRoute(): PendingAnimeRoute? = parsePendingAnimeRoute(
    action = action,
    animeId = getStringExtra(MainActivity.EXTRA_ANIME_ID),
    episodeNumber = getIntExtra(MainActivity.EXTRA_EPISODE_NUMBER, -1)
)

internal fun parsePendingAnimeRoute(action: String?, animeId: String?, episodeNumber: Int): PendingAnimeRoute? {
    if (action != MainActivity.ACTION_OPEN_EPISODE) return null
    val id = animeId?.takeIf { it.isNotBlank() } ?: return null
    if (!id.matches(Regex("\\d{1,12}")) || id.toLongOrNull()?.let { it > 0 } != true) return null
    return PendingAnimeRoute(id, episodeNumber.takeIf { it > 0 })
}
