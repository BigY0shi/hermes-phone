package io.launchworks.hermesphone.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.launchworks.hermesphone.ui.theme.CassetteColors

sealed class LedState(val color: Color) {
    data object Online : LedState(CassetteColors.Teal)
    data object Active : LedState(CassetteColors.Amber)
    data object Error : LedState(CassetteColors.Signal)
    data object Off : LedState(CassetteColors.Slate)
}

enum class LedMode {
    SOLID, PULSING
}

@Composable
fun StatusLed(
    state: LedState = LedState.Off,
    mode: LedMode = LedMode.SOLID,
    modifier: Modifier = Modifier
) {
    val targetColor = state.color
    val isOff = state is LedState.Off

    val scale: Float
    val alpha: Float

    if (mode == LedMode.PULSING && !isOff) {
        val infiniteTransition = rememberInfiniteTransition(label = "led_pulse")
        val animatedScale by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "led_scale"
        )
        val animatedAlpha by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 0.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "led_alpha"
        )
        scale = animatedScale
        alpha = animatedAlpha
    } else {
        scale = 1.0f
        alpha = if (isOff) 0.4f else 1.0f
    }

    Box(
        modifier = modifier
            .size(8.dp)
            .scale(scale)
            .alpha(alpha)
            .background(color = targetColor, shape = CircleShape)
            .border(width = 1.dp, color = Color.Black, shape = CircleShape)
    )
}
