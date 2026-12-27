// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.core.designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LineWidth = 2.dp
private val EndDotRadius = 4.dp
private val SurfaceRing = 2.dp

@Composable
fun Sparkline(
    values: List<Float>,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    domain: ClosedFloatingPointRange<Float>? = 0f..1f,
    color: Color = MaterialTheme.colorScheme.primary,
    surface: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    height: Dp = 40.dp,
) {
    Spacer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .semantics { contentDescription?.let { this.contentDescription = it } }
                .drawWithCache {
                    if (values.size < 2) return@drawWithCache onDrawBehind {}
                    val points = plot(values, domain, size, inset = EndDotRadius.toPx())
                    val line = linePath(points)
                    val fill = fillPath(line, points, size.height)
                    val fade =
                        Brush.verticalGradient(
                            listOf(color.copy(alpha = 0.14f), color.copy(alpha = 0.02f))
                        )
                    val stroke =
                        Stroke(LineWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    onDrawBehind {
                        drawPath(path = fill, brush = fade)
                        drawPath(path = line, color = color, style = stroke)
                        val end = points.last()
                        drawCircle(
                            surface,
                            radius = (EndDotRadius + SurfaceRing).toPx(),
                            center = end,
                        )
                        drawCircle(color, radius = EndDotRadius.toPx(), center = end)
                    }
                }
    )
}

/** [values] placed in [size], kept [inset] from the edges so the end dot is never cut off. */
private fun plot(
    values: List<Float>,
    domain: ClosedFloatingPointRange<Float>?,
    size: Size,
    inset: Float,
): List<Offset> {
    val low = domain?.start ?: values.min()
    val high = domain?.endInclusive ?: values.max()
    val span = (high - low).takeIf { it > 0f } ?: 1f
    val stepX = (size.width - inset) / (values.size - 1)
    return values.mapIndexed { index, value ->
        val fraction = ((value - low) / span).coerceIn(0f, 1f)
        Offset(x = index * stepX, y = inset + (size.height - 2 * inset) * (1f - fraction))
    }
}

private fun linePath(points: List<Offset>): Path =
    Path().apply {
        moveTo(points.first().x, points.first().y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
    }

private fun fillPath(line: Path, points: List<Offset>, bottom: Float): Path =
    Path().apply {
        addPath(line)
        lineTo(points.last().x, bottom)
        lineTo(points.first().x, bottom)
        close()
    }
