package com.yubera.app.core.ui.components

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Observes Android's system animation scales so Reduce Motion changes take
 * effect without restarting the screen.
 */
@Composable
fun rememberSystemAnimationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    fun readEnabled(): Boolean = systemAnimationsEnabled(
        animatorDurationScale = readAnimationScale(resolver, Settings.Global.ANIMATOR_DURATION_SCALE),
        transitionAnimationScale = readAnimationScale(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE),
        windowAnimationScale = readAnimationScale(resolver, Settings.Global.WINDOW_ANIMATION_SCALE)
    )

    var enabled by remember(resolver) { mutableStateOf(readEnabled()) }

    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = readEnabled()
            }
        }
        val keys = listOf(
            Settings.Global.ANIMATOR_DURATION_SCALE,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            Settings.Global.WINDOW_ANIMATION_SCALE
        )
        keys.forEach { key ->
            runCatching {
                resolver.registerContentObserver(Settings.Global.getUriFor(key), false, observer)
            }
        }
        onDispose { resolver.unregisterContentObserver(observer) }
    }

    return enabled
}

private fun readAnimationScale(
    resolver: android.content.ContentResolver,
    key: String
): Float = runCatching { Settings.Global.getFloat(resolver, key, 1f) }.getOrDefault(1f)

internal fun systemAnimationsEnabled(
    animatorDurationScale: Float,
    transitionAnimationScale: Float,
    windowAnimationScale: Float
): Boolean =
    animatorDurationScale.isFinite() && animatorDurationScale > 0f &&
        transitionAnimationScale.isFinite() && transitionAnimationScale > 0f &&
        windowAnimationScale.isFinite() && windowAnimationScale > 0f
