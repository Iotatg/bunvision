package dev.bunvision.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The mark: a play button built from four colour arcs. Drawn, not imported —
 * it is the one piece of branding the app owns outright.
 */
@Composable
fun BunMark(
    size: Dp,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
) {
    val rotation by animateFloatAsState(
        targetValue = if (animate) 0f else -90f,
        animationSpec = BunMotion.Dough,
        label = "mark",
    )
    val arcs = listOf(
        BunRed,
        Color(0xFF3B82F6),
        Color(0xFF8B5CF6),
        Color(0xFFFBBF24),
    )
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation }
    ) {
        val stroke = this.size.minDimension * 0.2f
        val radius = (this.size.minDimension - stroke) / 2f
        val topLeft = Offset(stroke / 2f, stroke / 2f)
        val arcSize = Size(radius * 2f, radius * 2f)
        arcs.forEachIndexed { i, color ->
            drawArc(
                color = color,
                startAngle = -90f + i * 90f + 3f,
                sweepAngle = 84f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt),
            )
        }
        val w = this.size.width
        val h = this.size.height
        val play = Path().apply {
            moveTo(w * 0.41f, h * 0.33f)
            lineTo(w * 0.70f, h * 0.50f)
            lineTo(w * 0.41f, h * 0.67f)
            close()
        }
        drawPath(play, BunWhite)
    }
}

@Composable
fun BunWordmark(
    modifier: Modifier = Modifier,
    markSize: Dp = 26.dp,
    fontSize: Int = 24,
    animate: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        BunMark(size = markSize, animate = animate)
        Spacer(Modifier.width(markSize * 0.34f))
        Text(
            text = "BUNVISION",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = fontSize.sp,
                letterSpacing = (-0.6).sp,
            ),
            color = BunWhite,
        )
    }
}
