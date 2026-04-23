package io.launchworks.hermesphone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.launchworks.hermesphone.ui.theme.CassetteColors

/**
 * Brutalist panel with hard-offset shadow.
 *
 * Shadow is a separate composited layer BEHIND the content,
 * so it never gets clipped by padding.
 */
@Composable
fun BrutalPanel(
    modifier: Modifier = Modifier,
    shadowSize: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    borderColor: Color = CassetteColors.Graphite,
    backgroundColor: Color = CassetteColors.Paper,
    shadowColor: Color = CassetteColors.Graphite,
    contentPadding: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        // Shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowSize, y = shadowSize)
                .background(shadowColor)
        )
        // Content surface
        Box(
            modifier = Modifier
                .border(width = borderWidth, color = borderColor)
                .background(backgroundColor)
                .padding(contentPadding),
            content = content
        )
    }
}
