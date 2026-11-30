package com.yubera.app.core.startup

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yubera.app.R
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaWavePrimary
import com.yubera.app.core.ui.theme.YuberaWaveGold
import com.yubera.app.core.ui.theme.YuberaWaveShadow
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.rememberSystemAnimationsEnabled
import kotlinx.coroutines.delay

@Composable
fun StartupScreen(state:StartupUiState,onRetry:()->Unit,minimumDisplayMillis:Long=3_000L,onReady:()->Unit) {
    val firstShownAtMillis = remember { android.os.SystemClock.elapsedRealtime() }
    LaunchedEffect(state) {
        if(state is StartupUiState.Ready) {
            val visibleFor = android.os.SystemClock.elapsedRealtime() - firstShownAtMillis
            val remaining = (minimumDisplayMillis - visibleFor).coerceAtLeast(0L)
            if(remaining>0L) delay(remaining)
            onReady()
        }
    }
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val compact = screenHeightDp <= 360
    val logoWidth = when {
        screenHeightDp <= 320 -> 125.dp
        screenHeightDp <= 360 -> 145.dp
        else -> 190.dp
    }
    val logoMaxHeight = when {
        screenHeightDp <= 320 -> 147.dp
        screenHeightDp <= 360 -> 172.dp
        else -> 270.dp
    }
    val topOffset = when {
        screenHeightDp <= 320 -> heightFraction(.18f)
        screenHeightDp <= 360 -> heightFraction(.22f)
        else -> heightFraction(.36f)
    }
    val logoSpacer = if (compact) 12.dp else 30.dp
    val indicatorSize = if (compact) 36.dp else 42.dp

    val reduceMotion = !rememberSystemAnimationsEnabled()
    val transition = if (reduceMotion) null else rememberInfiniteTransition(label = "splash")
    val wave = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7_000, easing = LinearEasing)),
        label = "wave"
    )?.value ?: 0f
    val spinner = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1_050, easing = LinearEasing)),
        label = "spinner"
    )?.value ?: 0f
    Box(Modifier.fillMaxSize().background(YuberaBackground).testTag("splash_content")) {
        Image(painterResource(R.drawable.yubera_splash_background),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color.Transparent,YuberaBackground.copy(.12f),YuberaBackground.copy(.28f),Color.Transparent))))
        if(!reduceMotion) SplashWaves(wave)
        Column(
            Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top=topOffset),
            horizontalAlignment=Alignment.CenterHorizontally
        ) {
            Image(
                painterResource(R.drawable.yubera_logo_vertical),
                "YUBERA",
                Modifier.width(logoWidth).heightIn(max=logoMaxHeight).testTag("splash_logo"),
                contentScale=ContentScale.Fit
            )
            Spacer(Modifier.height(logoSpacer))
            when(state) {
                StartupUiState.Initializing,is StartupUiState.Ready -> {
                    val spinnerTrackColor=YuberaMuted.copy(.34f)
                    val spinnerAccentColor=YuberaPrimary
                    Canvas(Modifier.size(indicatorSize).testTag("splash_loading_indicator")) {
                        drawCircle(spinnerTrackColor,style=Stroke(width=2.8.dp.toPx()))
                        drawArc(
                            spinnerAccentColor,
                            startAngle=if (reduceMotion) -90f else spinner,
                            sweepAngle=if (reduceMotion) 270f else 102f,
                            useCenter=false,
                            style=Stroke(width=2.8.dp.toPx(),cap=StrokeCap.Round)
                        )
                    }
                }
                is StartupUiState.Failed -> {
                    Text("Не удалось подготовить приложение",color=MaterialTheme.colorScheme.onBackground,fontSize=14.sp,fontWeight=FontWeight.Medium)
                    Spacer(Modifier.height(12.dp))
                    val retryInteraction = rememberYuberaPressInteractionSource()
                    Button(onClick=onRetry,enabled=state.retryable,modifier=Modifier.yuberaPressScale(retryInteraction),interactionSource=retryInteraction,colors=ButtonDefaults.buttonColors(containerColor=YuberaPrimary)){Text("Повторить")}
                }
            }
        }
    }
}

@Composable
private fun heightFraction(fraction:Float):androidx.compose.ui.unit.Dp {
    val density=LocalDensity.current
    val config=LocalConfiguration.current
    return with(density){(config.screenHeightDp.dp.toPx()*fraction).toDp()}
}

@Composable
private fun SplashWaves(phase:Float) {
    Canvas(Modifier.fillMaxSize()) {
        val w=size.width; val h=size.height
        val paths=listOf(
            Path().apply { moveTo(0f,h*.72f); cubicTo(w*.22f,h*.66f,w*.43f,h*.83f,w*.60f,h*.81f); cubicTo(w*.77f,h*.79f,w*.90f,h*.73f,w,h*.71f) },
            Path().apply { moveTo(0f,h*.84f); cubicTo(w*.22f,h*.86f,w*.42f,h*.90f,w*.62f,h*.91f); cubicTo(w*.82f,h*.94f,w*.93f,h*.96f,w,h*.96f) }
        )
        paths.forEachIndexed { index,path ->
            val measure = android.graphics.PathMeasure(path.asAndroidPath(), false)
            val length = measure.length
            val position = FloatArray(2)
            val tangent = FloatArray(2)
            val distance = ((phase + index * .34f) % 1f) * length
            val hasPosition = length > 0f && measure.getPosTan(distance, position, tangent)
            drawPath(path,YuberaWaveShadow.copy(.42f),style=Stroke(width=1.3.dp.toPx(),cap=StrokeCap.Round))
            if (hasPosition) {
                val segmentLength = (w * .18f).coerceAtMost(length * .32f)
                val start = (distance - segmentLength / 2f).coerceAtLeast(0f)
                val end = (distance + segmentLength / 2f).coerceAtMost(length)
                val androidSegment = android.graphics.Path()
                if (measure.getSegment(start, end, androidSegment, true)) {
                    val segment = androidSegment.asComposePath()
                    val center = Offset(position[0], position[1])
                    val tangentEnd = Offset(
                        position[0] + tangent[0] * segmentLength * .35f,
                        position[1] + tangent[1] * segmentLength * .35f
                    )
                    val tangentStart = Offset(
                        position[0] - tangent[0] * segmentLength * .35f,
                        position[1] - tangent[1] * segmentLength * .35f
                    )
                    val travelingHighlight = Brush.linearGradient(
                        colors = listOf(Color.Transparent, YuberaWavePrimary.copy(.62f), YuberaWaveGold.copy(.96f), YuberaWavePrimary.copy(.62f), Color.Transparent),
                        start = tangentStart,
                        end = tangentEnd
                    )
                    drawPath(segment, YuberaWaveShadow.copy(.70f), style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(segment, travelingHighlight, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(YuberaWaveGold.copy(.34f), Color.Transparent),
                            center = center,
                            radius = 22.dp.toPx()
                        ),
                        radius = 22.dp.toPx(),
                        center = center
                    )
                }
            }
        }
    }
}
