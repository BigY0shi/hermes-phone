package io.launchworks.hermesphone.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import io.launchworks.hermesphone.ui.theme.HermesTertiary

private const val SEGMENT_COUNT = 7

private val digitSegments = mapOf(
    '0' to listOf(true, true, true, false, true, true, true),
    '1' to listOf(false, false, true, false, false, true, false),
    '2' to listOf(true, false, true, true, true, false, true),
    '3' to listOf(true, false, true, true, false, true, true),
    '4' to listOf(false, true, true, true, false, true, false),
    '5' to listOf(true, true, false, true, false, true, true),
    '6' to listOf(true, true, false, true, true, true, true),
    '7' to listOf(true, false, true, false, false, true, false),
    '8' to listOf(true, true, true, true, true, true, true),
    '9' to listOf(true, true, true, true, false, true, true),
    'A' to listOf(true, true, true, true, true, true, false),
    'B' to listOf(false, true, false, true, true, true, true),
    'C' to listOf(true, true, false, false, true, false, true),
    'D' to listOf(false, false, true, true, true, true, true),
    'E' to listOf(true, true, false, true, true, false, true),
    'F' to listOf(true, true, false, true, true, false, false),
    '-' to listOf(false, false, false, true, false, false, false),
    ' ' to listOf(false, false, false, false, false, false, false),
)

@Composable
fun SevenSegment(
    value: String,
    modifier: Modifier = Modifier,
    digitCount: Int = 4,
    activeColor: Color = HermesTertiary,
    inactiveColor: Color = Color(0xFF221100),
    backgroundColor: Color = Color.Black,
    drawBorder: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.5f * digitCount),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val displayChars = value.padStart(digitCount, ' ').take(digitCount).toCharArray()
        displayChars.forEach { char ->
            val segments = digitSegments[char.uppercaseChar()] ?: digitSegments[' ']!!
            Canvas(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(40.dp)
                    .padding(2.dp)
            ) {
                // Background
                drawRect(
                    color = backgroundColor,
                    topLeft = androidx.compose.ui.geometry.Offset.Zero,
                    size = size
                )
                // Segments
                drawDigit(segments, activeColor, inactiveColor)
            }
        }
    }
}

private fun DrawScope.drawDigit(
    segments: List<Boolean>,
    activeColor: Color,
    inactiveColor: Color
) {
    val width = size.width
    val height = size.height
    val thickness = width * 0.15f
    val halfThick = thickness / 2f
    val gap = width * 0.08f

    fun hSeg(y: Float, on: Boolean) {
        val color = if (on) activeColor else inactiveColor
        val paint = Paint().apply { this.color = color }
        val path = Path().apply {
            moveTo(gap + halfThick, y - halfThick)
            lineTo(gap, y)
            lineTo(gap + halfThick, y + halfThick)
            lineTo(width - gap - halfThick, y + halfThick)
            lineTo(width - gap, y)
            lineTo(width - gap - halfThick, y - halfThick)
            close()
        }
        drawPath(path, color)
    }

    fun vSeg(x: Float, yTop: Float, yBot: Float, on: Boolean) {
        val color = if (on) activeColor else inactiveColor
        val path = Path().apply {
            moveTo(x - halfThick, yTop + gap + halfThick)
            lineTo(x, yTop + gap)
            lineTo(x + halfThick, yTop + gap + halfThick)
            lineTo(x + halfThick, yBot - gap - halfThick)
            lineTo(x, yBot - gap)
            lineTo(x - halfThick, yBot - gap - halfThick)
            close()
        }
        drawPath(path, color)
    }

    val midY = height / 2f
    val topY = gap + halfThick
    val botY = height - gap - halfThick

    // Top horizontal (seg 0)
    hSeg(y = topY, on = segments[0])
    // Top-left vertical (seg 1)
    vSeg(x = gap + halfThick, yTop = topY, yBot = midY, on = segments[1])
    // Top-right vertical (seg 2)
    vSeg(x = width - gap - halfThick, yTop = topY, yBot = midY, on = segments[2])
    // Middle horizontal (seg 3)
    hSeg(y = midY, on = segments[3])
    // Bottom-left vertical (seg 4)
    vSeg(x = gap + halfThick, yTop = midY, yBot = botY, on = segments[4])
    // Bottom-right vertical (seg 5)
    vSeg(x = width - gap - halfThick, yTop = midY, yBot = botY, on = segments[5])
    // Bottom horizontal (seg 6)
    hSeg(y = botY, on = segments[6])
}
