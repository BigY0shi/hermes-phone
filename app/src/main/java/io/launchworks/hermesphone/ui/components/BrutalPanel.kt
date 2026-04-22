package io.launchworks.hermesphone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun BrutalPanel(
    modifier: Modifier = Modifier,
    shadowSize: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    borderColor: Color = Color.Black,
    backgroundColor: Color = Color(0xFFF0EAD6),
    shadowColor: Color = Color.Black,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .padding(bottom = shadowSize, end = shadowSize)
            .then(modifier)
            .drawBehind {
                drawBrutalShadow(
                    shadowSizePx = shadowSize.toPx(),
                    shadowColor = shadowColor
                )
            }
            .border(width = borderWidth, color = borderColor)
            .background(color = backgroundColor)
            .padding(8.dp),
        content = content
    )
}

private fun DrawScope.drawBrutalShadow(shadowSizePx: Float, shadowColor: Color) {
    val width = size.width
    val height = size.height

    // Right shadow
    drawRect(
        color = shadowColor,
        topLeft = Offset(width, 0f),
        size = androidx.compose.ui.geometry.Size(shadowSizePx, height)
    )
    // Bottom shadow
    drawRect(
        color = shadowColor,
        topLeft = Offset(0f, height),
        size = androidx.compose.ui.geometry.Size(width + shadowSizePx, shadowSizePx)
    )
    // Bottom-right corner
    drawRect(
        color = shadowColor,
        topLeft = Offset(width, height),
        size = androidx.compose.ui.geometry.Size(shadowSizePx, shadowSizePx)
    )
}
