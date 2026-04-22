package io.launchworks.hermesphone.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.launchworks.hermesphone.ui.theme.HermesOnPrimary
import io.launchworks.hermesphone.ui.theme.HermesPrimary

@Composable
fun BrutalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    baseColor: Color = HermesPrimary,
    pressedColor: Color = Color(0xFF2A1A10),
    shadowSize: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    var isPressed by remember { mutableStateOf(false) }

    val currentShadowSize by animateDpAsState(
        targetValue = if (isPressed) 0.dp else shadowSize,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "shadow_spring"
    )

    val offsetX by animateDpAsState(
        targetValue = if (isPressed) shadowSize else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "offsetX_spring"
    )

    val offsetY by animateDpAsState(
        targetValue = if (isPressed) shadowSize else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "offsetY_spring"
    )

    val currentBackgroundColor by animateColorAsState(
        targetValue = if (isPressed) pressedColor else baseColor,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "color_spring"
    )

    val audioFeedback = rememberAudioFeedback(context)

    Box(
        modifier = Modifier
            .padding(bottom = currentShadowSize, end = currentShadowSize)
            .then(modifier)
            .offset(x = offsetX, y = offsetY)
            .drawBehind {
                if (currentShadowSize.toPx() > 0f) {
                    val shadowPx = currentShadowSize.toPx()
                    val width = size.width
                    val height = size.height
                    // Right shadow
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(width, 0f),
                        size = androidx.compose.ui.geometry.Size(shadowPx, height)
                    )
                    // Bottom shadow
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(0f, height),
                        size = androidx.compose.ui.geometry.Size(width + shadowPx, shadowPx)
                    )
                    // Bottom-right corner
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(width, height),
                        size = androidx.compose.ui.geometry.Size(shadowPx, shadowPx)
                    )
                }
            }
            .border(width = 2.dp, color = Color.Black)
            .background(color = if (enabled) currentBackgroundColor else currentBackgroundColor.copy(alpha = 0.5f))
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pointerInput(enabled) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        if (enabled) {
                            isPressed = true
                            performBrutalClickHaptic(context)
                        }
                        val up = waitForUpOrCancellation()
                        if (enabled && up != null && isPressed) {
                            isPressed = false
                            audioFeedback.playClick()
                            onClick()
                        } else {
                            isPressed = false
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
        content = {
            Box(content = content)
        }
    )
}
