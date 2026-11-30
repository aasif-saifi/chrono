package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LapRecord
import com.example.model.StopwatchState
import com.example.ui.theme.ChronoTextStyles
import com.example.ui.theme.FastestGreenDark
import com.example.ui.theme.FastestGreenLight
import com.example.ui.theme.SlowestRedDark
import com.example.ui.theme.SlowestRedLight
import com.example.utils.HapticHelper
import com.example.utils.TimeFormatter

@Composable
fun StopwatchScreen(
    stopwatchState: StopwatchState,
    elapsedMillis: Long,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onLap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val (mainDigits, centiDigits) = TimeFormatter.formatStopwatch(elapsedMillis)
    val hasTime = elapsedMillis > 0L || stopwatchState.laps.isNotEmpty()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StopwatchDialAndControls(
                    mainDigits = mainDigits,
                    centiDigits = centiDigits,
                    elapsedMillis = elapsedMillis,
                    isRunning = stopwatchState.isRunning,
                    hasTime = hasTime,
                    onPrimaryClick = {
                        HapticHelper.performImportantHaptic(haptic)
                        if (stopwatchState.isRunning) onPause() else onStartOrResume()
                    },
                    onSecondaryClick = {
                        HapticHelper.performClickHaptic(haptic)
                        if (stopwatchState.isRunning) onLap() else onReset()
                    },
                    modifier = Modifier.weight(1f)
                )

                StopwatchLapsPanel(
                    laps = stopwatchState.laps,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StopwatchDialAndControls(
                    mainDigits = mainDigits,
                    centiDigits = centiDigits,
                    elapsedMillis = elapsedMillis,
                    isRunning = stopwatchState.isRunning,
                    hasTime = hasTime,
                    onPrimaryClick = {
                        HapticHelper.performImportantHaptic(haptic)
                        if (stopwatchState.isRunning) onPause() else onStartOrResume()
                    },
                    onSecondaryClick = {
                        HapticHelper.performClickHaptic(haptic)
                        if (stopwatchState.isRunning) onLap() else onReset()
                    },
                    modifier = Modifier.widthIn(max = 520.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                StopwatchLapsPanel(
                    laps = stopwatchState.laps,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                )
            }
        }
    }
}

@Composable
private fun StopwatchDialAndControls(
    mainDigits: String,
    centiDigits: String,
    elapsedMillis: Long,
    isRunning: Boolean,
    hasTime: Boolean,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val secondFraction = ((elapsedMillis % 60_000L) / 60_000f) * 360f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                val radius = size.minDimension / 2f - stroke
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    color = trackColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = stroke)
                )

                if (elapsedMillis > 0L) {
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = secondFraction,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    rotate(degrees = secondFraction, pivot = center) {
                        drawCircle(
                            color = tertiaryColor,
                            radius = 6.dp.toPx(),
                            center = Offset(center.x, center.y - radius)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = mainDigits,
                    style = ChronoTextStyles.StopwatchHero,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("stopwatch_main_digits")
                )
                Text(
                    text = centiDigits,
                    style = ChronoTextStyles.TabularDigitMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onSecondaryClick,
                enabled = isRunning || hasTime,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(56.dp)
                    .widthIn(min = 128.dp)
                    .testTag("stopwatch_secondary_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Flag else Icons.Filled.Refresh,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(if (isRunning) R.string.lap else R.string.reset),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Button(
                onClick = onPrimaryClick,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    contentColor = if (isRunning) {
                        MaterialTheme.colorScheme.onSecondary
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                ),
                modifier = Modifier
                    .height(56.dp)
                    .widthIn(min = 148.dp)
                    .testTag("stopwatch_primary_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isRunning -> stringResource(R.string.pause)
                        hasTime -> stringResource(R.string.resume)
                        else -> stringResource(R.string.start)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun StopwatchLapsPanel(
    laps: List<LapRecord>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        if (laps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tap Lap while running to record split durations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.lap_header_number),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.lap_header_split),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.lap_header_total),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    items(
                        items = laps,
                        key = { it.lapNumber }
                    ) { lap ->
                        LapRow(lap = lap)
                    }
                }
            }
        }
    }
}

@Composable
private fun LapRow(lap: LapRecord) {
    val isDark = isSystemInDarkTheme()
    val fastestColor = if (isDark) FastestGreenDark else FastestGreenLight
    val slowestColor = if (isDark) SlowestRedDark else SlowestRedLight

    val badgeText = when {
        lap.isFastest -> stringResource(R.string.fastest_lap)
        lap.isSlowest -> stringResource(R.string.slowest_lap)
        else -> null
    }
    val badgeColor = when {
        lap.isFastest -> fastestColor
        lap.isSlowest -> slowestColor
        else -> MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 11.dp)
            .testTag("stopwatch_lap_row_${lap.lapNumber}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "#${lap.lapNumber.toString().padStart(2, '0')}",
                style = ChronoTextStyles.TabularDigitSmall.copy(fontWeight = FontWeight.Bold),
                color = if (badgeText != null) badgeColor else MaterialTheme.colorScheme.onSurface
            )
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Text(
            text = TimeFormatter.formatStopwatchCompact(lap.lapDurationMillis),
            style = ChronoTextStyles.TabularDigitSmall,
            color = if (badgeText != null) badgeColor else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = TimeFormatter.formatStopwatchCompact(lap.totalElapsedMillis),
            style = ChronoTextStyles.TabularDigitSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
