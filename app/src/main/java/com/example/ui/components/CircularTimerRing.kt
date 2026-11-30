package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.TimerState
import com.example.ui.theme.ChronoTextStyles
import com.example.utils.TimeFormatter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CircularTimerRing(
    remainingMillis: Long,
    progressFraction: Float,
    state: TimerState,
    label: String,
    ringSize: Dp = 180.dp,
    isCompact: Boolean = true,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 120),
        label = "timer_ring_progress"
    )

    val activeColor = when (state) {
        TimerState.FINISHED -> MaterialTheme.colorScheme.tertiary
        TimerState.PAUSED -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    val secondaryAccent = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tickColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier
            .size(ringSize)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = if (isCompact) 10.dp.toPx() else 14.dp.toPx()
            val inset = strokeWidth / 2f + 8.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val center = Offset(size.width / 2f, size.height / 2f)
            val tickOuterR = (size.minDimension / 2f) - strokeWidth - 12.dp.toPx()
            val tickInnerR = tickOuterR - 5.dp.toPx()

            // Subtle inner tick dial
            for (i in 0 until 36) {
                val rad = Math.toRadians((i * 10 - 90).toDouble())
                drawLine(
                    color = tickColor.copy(alpha = if (i % 3 == 0) 0.55f else 0.25f),
                    start = Offset(
                        center.x + (tickInnerR * cos(rad)).toFloat(),
                        center.y + (tickInnerR * sin(rad)).toFloat()
                    ),
                    end = Offset(
                        center.x + (tickOuterR * cos(rad)).toFloat(),
                        center.y + (tickOuterR * sin(rad)).toFloat()
                    ),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Track ring
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress sweep arc
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(activeColor, secondaryAccent, activeColor),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            if (label.isNotBlank()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (state == TimerState.FINISHED) "00:00" else TimeFormatter.formatTimer(remainingMillis),
                style = if (isCompact) ChronoTextStyles.TabularDigitMedium else ChronoTextStyles.TimerHero,
                color = if (state == TimerState.FINISHED) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
            )
            if (state == TimerState.FINISHED) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}
