package com.yubera.app.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale

@Composable
fun rememberYuberaPressInteractionSource(): MutableInteractionSource = remember { MutableInteractionSource() }

@Composable
fun Modifier.yuberaPressScale(interactionSource: MutableInteractionSource, pressedScale: Float = 0.975f): Modifier {
    val motionAllowed = rememberSystemAnimationsEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val target = if (pressed && motionAllowed) pressedScale else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = if (motionAllowed) tween(durationMillis = if (pressed) 140 else 180) else snap(),
        label = "yuberaPressScale"
    )
    return this.scale(scale)
}
