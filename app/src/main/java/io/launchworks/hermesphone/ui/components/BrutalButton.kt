package io.launchworks.hermesphone.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.launchworks.hermesphone.ui.theme.CassetteColors

/**
 * Cassette-futurism physical button.
 *
 * - Separate shadow layer behind the button, offset by shadowSize
 * - Press: button translates (shadowSize, shadowSize), shadow fades to 0
 * - Release: audio click, haptic thud
 * - NO ripple indication
 * - 50ms FastOutSlowIn easing (mechanical, not springy)
 */
@Composable
fun BrutalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pressedIn: Boolean = false,
    baseColor: Color = CassetteColors.Paper,
    shadowSize: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    borderColor: Color = CassetteColors.Graphite,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    var isPressed by remember { mutableStateOf(false) }

    val pressState = isPressed || pressedIn
    val animSpec = remember { tween<Dp>(50, easing = FastOutSlowInEasing) }
    val offsetX by animateDpAsState(
        targetValue = if (pressState) shadowSize else 0.dp,
        animationSpec = animSpec,
        label = "btn_x"
    )
    val offsetY by animateDpAsState(
        targetValue = if (pressState) shadowSize else 0.dp,
        animationSpec = animSpec,
        label = "btn_y"
    )
    val shadowAlpha by animateFloatAsState(
        targetValue = if (pressState) 0f else 1f,
        animationSpec = tween(50),
        label = "btn_shadow"
    )

    val audioFeedback = rememberAudioFeedback(context)

    Box(modifier = modifier) {
        // ── SHADOW (always behind)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowSize, y = shadowSize)
                .background(CassetteColors.Graphite)
                .alpha(shadowAlpha)
        )

        // ── SURFACE (tap gestures, no ripple)
        Box(
            modifier = Modifier
                .offset(x = offsetX, y = offsetY)
                .then(
                    if (enabled) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPressed = true
                                    performBrutalClickHaptic(context)
                                    val released = tryAwaitRelease()
                                    isPressed = false
                                    if (released) {
                                        audioFeedback.playClick()
                                    }
                                },
                                onTap = { onClick() }
                            )
                        }
                    } else Modifier
                )
                .border(width = borderWidth, color = borderColor)
                .background(if (enabled) baseColor else baseColor.copy(alpha = 0.5f))
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
