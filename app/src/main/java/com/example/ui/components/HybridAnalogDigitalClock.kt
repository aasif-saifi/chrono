package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.utils.TimeFormatter
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HybridAnalogDigitalClock(
    nowMillis: Long,
    is24HourFormat: Boolean,
    showSeconds: Boolean,
    modifier: Modifier = Modifier
) {
    val calendar = remember(nowMillis) {
        Calendar.getInstance(TimeZone.getDefault()).apply {
            timeInMillis = nowMillis
        }
    }

    val hour = calendar.get(Calendar.HOUR)
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val millis = calendar.get(Calendar.MILLISECOND)

    // Smooth continuous sweep angles
    val smoothSeconds = second + millis / 1000f
    val secondAngle = smoothSeconds * 6f
    val minuteAngle = (minute + smoothSeconds / 60f) * 6f
    val hourAngle = ((hour % 12) + minute / 60f + smoothSeconds / 3600f) * 30f

    val digitalTime = TimeFormatter.formatTime(
        timeMillis = nowMillis,
        is24Hour = is24HourFormat,
        includeSeconds = showSeconds
    )
    val amPm = if (!is24HourFormat) TimeFormatter.formatAmPm(nowMillis) else null

    val infiniteTransition = rememberInfiniteTransition(label = "clock_ambient_pulse")
    val ambientAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_alpha"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLow
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceHighest = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(
        modifier = modifier
            .semantics {
                contentDescription = "Analog and digital clock showing $digitalTime ${amPm.orEmpty()}"
            },
        contentAlignment = Alignment.Center
    ) {
        val dialSize = min(maxWidth.value, maxHeight.value).coerceIn(220f, 340f).dp

        Box(
            modifier = Modifier
                .size(dialSize)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                // Outer ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = ambientAlpha * 0.22f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )

                // Outer watch case bezel
                val dialRadius = radius * 0.92f
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(surfaceHighest, surfaceLow),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    radius = dialRadius,
                    center = center
                )

                // Inner precision dial plate
                val innerDialRadius = dialRadius * 0.94f
                drawCircle(
                    color = surfaceLow,
                    radius = innerDialRadius,
                    center = center
                )

                // Subtle bezel rim stroke
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.55f),
                            outlineVariant.copy(alpha = 0.35f),
                            secondaryColor.copy(alpha = 0.35f),
                            outlineVariant.copy(alpha = 0.35f),
                            primaryColor.copy(alpha = 0.55f)
                        ),
                        center = center
                    ),
                    radius = dialRadius,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // 60 minute and 12 hour markers
                for (tick in 0 until 60) {
                    val angleRad = Math.toRadians((tick * 6 - 90).toDouble())
                    val isHourTick = tick % 5 == 0
                    val isCardinal = tick % 15 == 0
                    val outerR = innerDialRadius * 0.94f
                    val innerR = when {
                        isCardinal -> innerDialRadius * 0.80f
                        isHourTick -> innerDialRadius * 0.84f
                        else -> innerDialRadius * 0.89f
                    }
                    val start = Offset(
                        x = center.x + (innerR * cos(angleRad)).toFloat(),
                        y = center.y + (innerR * sin(angleRad)).toFloat()
                    )
                    val end = Offset(
                        x = center.x + (outerR * cos(angleRad)).toFloat(),
                        y = center.y + (outerR * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = when {
                            isCardinal -> primaryColor
                            isHourTick -> onSurface.copy(alpha = 0.85f)
                            else -> onSurfaceVariant.copy(alpha = 0.32f)
                        },
                        start = start,
                        end = end,
                        strokeWidth = when {
                            isCardinal -> 3.dp.toPx()
                            isHourTick -> 2.dp.toPx()
                            else -> 1.dp.toPx()
                        },
                        cap = StrokeCap.Round
                    )
                }

                // Cardinal numerals 12, 3, 6, 9
                val numeralRadius = innerDialRadius * 0.69f
                val cardinals = listOf(12 to -90.0, 3 to 0.0, 6 to 90.0, 9 to 180.0)
                val numeralStyle = TextStyle(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (dialSize.value * 0.052f).sp,
                    color = onSurfaceVariant.copy(alpha = 0.8f)
                )
                cardinals.forEach { (num, deg) ->
                    val rad = Math.toRadians(deg)
                    val measured = textMeasurer.measure(num.toString(), numeralStyle)
                    val x = center.x + (numeralRadius * cos(rad)).toFloat() - measured.size.width / 2f
                    val y = center.y + (numeralRadius * sin(rad)).toFloat() - measured.size.height / 2f
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(x, y)
                    )
                }

                // Hour hand
                rotate(degrees = hourAngle, pivot = center) {
                    drawLine(
                        color = onSurface.copy(alpha = 0.20f),
                        start = Offset(center.x + 1.5.dp.toPx(), center.y + innerDialRadius * 0.14f + 2.dp.toPx()),
                        end = Offset(center.x + 1.5.dp.toPx(), center.y - innerDialRadius * 0.50f + 2.dp.toPx()),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = onSurface,
                        start = Offset(center.x, center.y + innerDialRadius * 0.14f),
                        end = Offset(center.x, center.y - innerDialRadius * 0.50f),
                        strokeWidth = 5.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Minute hand
                rotate(degrees = minuteAngle, pivot = center) {
                    drawLine(
                        color = onSurface.copy(alpha = 0.18f),
                        start = Offset(center.x + 1.5.dp.toPx(), center.y + innerDialRadius * 0.16f + 2.dp.toPx()),
                        end = Offset(center.x + 1.5.dp.toPx(), center.y - innerDialRadius * 0.74f + 2.dp.toPx()),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = primaryColor,
                        start = Offset(center.x, center.y + innerDialRadius * 0.16f),
                        end = Offset(center.x, center.y - innerDialRadius * 0.74f),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Smooth sweep second hand
                rotate(degrees = secondAngle, pivot = center) {
                    drawLine(
                        color = tertiaryColor,
                        start = Offset(center.x, center.y + innerDialRadius * 0.22f),
                        end = Offset(center.x, center.y - innerDialRadius * 0.84f),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Luminous second tip dot
                    drawCircle(
                        color = tertiaryColor,
                        radius = 3.dp.toPx(),
                        center = Offset(center.x, center.y - innerDialRadius * 0.84f)
                    )
                }

                // Center jewel pivot
                drawCircle(
                    color = tertiaryColor,
                    radius = 4.5.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = surfaceLow,
                    radius = 2.dp.toPx(),
                    center = center
                )
            }

            // Embedded Digital Clock Display inside the center of the analog watch
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = surfaceHigh.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, outlineVariant.copy(alpha = 0.65f)),
                tonalElevation = 6.dp,
                shadowElevation = 4.dp,
                modifier = Modifier.widthIn(min = 112.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = digitalTime,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (showSeconds) 20.sp else 24.sp,
                                letterSpacing = (-0.5).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = onSurface,
                            maxLines = 1
                        )
                        if (amPm != null) {
                            Text(
                                text = amPm,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                ),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
