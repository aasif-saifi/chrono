package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TimerItem
import com.example.model.TimerState
import com.example.ui.components.CircularTimerRing
import com.example.ui.theme.ChronoTextStyles
import com.example.utils.HapticHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(
    timers: List<TimerItem>,
    nowElapsedRealtime: Long,
    onCreateTimer: (durationMillis: Long, label: String, autoStart: Boolean) -> Unit,
    onStartOrResume: (TimerItem) -> Unit,
    onPause: (TimerItem) -> Unit,
    onReset: (TimerItem) -> Unit,
    onAddOneMinute: (TimerItem) -> Unit,
    onDelete: (TimerItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showCreateDialog by remember { mutableStateOf(false) }

    val presets = remember {
        listOf(
            "1 min" to 60_000L,
            "5 min" to 5 * 60_000L,
            "10 min" to 10 * 60_000L,
            "30 min" to 30 * 60_000L
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "timer_presets") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quick_presets),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { (label, millis) ->
                            AssistChip(
                                onClick = {
                                    HapticHelper.performImportantHaptic(haptic)
                                    onCreateTimer(millis, "$label Timer", true)
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.testTag("timer_preset_${label.replace(" ", "_")}")
                            )
                        }
                    }
                }
            }

            if (timers.isEmpty()) {
                item(key = "timers_empty") {
                    TimerEmptyState(
                        onCreateClick = { showCreateDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(top = 24.dp)
                    )
                }
            } else {
                items(
                    items = timers,
                    key = { it.id }
                ) { timer ->
                    TimerCard(
                        timer = timer,
                        nowElapsedRealtime = nowElapsedRealtime,
                        onStartOrResume = {
                            HapticHelper.performImportantHaptic(haptic)
                            onStartOrResume(timer)
                        },
                        onPause = {
                            HapticHelper.performClickHaptic(haptic)
                            onPause(timer)
                        },
                        onReset = {
                            HapticHelper.performClickHaptic(haptic)
                            onReset(timer)
                        },
                        onAddOneMinute = {
                            HapticHelper.performClickHaptic(haptic)
                            onAddOneMinute(timer)
                        },
                        onDelete = {
                            HapticHelper.performClickHaptic(haptic)
                            onDelete(timer)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .animateItem()
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                HapticHelper.performImportantHaptic(haptic)
                showCreateDialog = true
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.add_timer)) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_timer_fab")
        )
    }

    if (showCreateDialog) {
        CreateTimerDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { durationMillis, label ->
                onCreateTimer(durationMillis, label, true)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun TimerCard(
    timer: TimerItem,
    nowElapsedRealtime: Long,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onAddOneMinute: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remaining = timer.currentRemainingMillis(nowElapsedRealtime)
    val progress = timer.progressFraction(nowElapsedRealtime)

    Card(
        modifier = modifier.testTag("timer_card_${timer.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (timer.state == TimerState.FINISHED) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            1.dp,
            if (timer.state == TimerState.RUNNING) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else if (timer.state == TimerState.FINISHED) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timer.label.ifBlank { "Timer" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("timer_delete_${timer.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete timer",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            CircularTimerRing(
                remainingMillis = remaining,
                progressFraction = progress,
                state = timer.state,
                label = "",
                ringSize = 188.dp,
                isCompact = false
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("timer_reset_${timer.id}")
                ) {
                    Icon(
                        imageVector = if (timer.state == TimerState.FINISHED) Icons.Filled.Stop else Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        stringResource(if (timer.state == TimerState.FINISHED) R.string.stop_timer else R.string.reset)
                    )
                }

                Button(
                    onClick = {
                        when (timer.state) {
                            TimerState.RUNNING -> onPause()
                            TimerState.FINISHED -> onReset()
                            TimerState.IDLE, TimerState.PAUSED -> onStartOrResume()
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timer.state == TimerState.RUNNING) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (timer.state == TimerState.RUNNING) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("timer_primary_${timer.id}")
                ) {
                    Icon(
                        imageVector = when (timer.state) {
                            TimerState.RUNNING -> Icons.Filled.Pause
                            TimerState.FINISHED -> Icons.Filled.Stop
                            TimerState.IDLE, TimerState.PAUSED -> Icons.Filled.PlayArrow
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (timer.state) {
                            TimerState.RUNNING -> stringResource(R.string.pause)
                            TimerState.PAUSED -> stringResource(R.string.resume)
                            TimerState.IDLE -> stringResource(R.string.start)
                            TimerState.FINISHED -> stringResource(R.string.dismiss)
                        }
                    )
                }

                FilledTonalButton(
                    onClick = onAddOneMinute,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("timer_plus_1m_${timer.id}")
                ) {
                    Text(
                        text = stringResource(R.string.add_one_minute),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TimerEmptyState(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.HourglassEmpty,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.no_timers_title),
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.no_timers_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        FilledTonalButton(
            onClick = onCreateClick,
            modifier = Modifier.testTag("empty_create_timer_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.add_timer))
        }
    }
}

@Composable
private fun CreateTimerDialog(
    onDismiss: () -> Unit,
    onConfirm: (durationMillis: Long, label: String) -> Unit
) {
    var hours by remember { mutableIntStateOf(0) }
    var minutes by remember { mutableIntStateOf(5) }
    var seconds by remember { mutableIntStateOf(0) }
    var label by remember { mutableStateOf("") }

    val totalMillis = ((hours * 3600L) + (minutes * 60L) + seconds) * 1000L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_timer)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DurationStepper(
                        title = "Hours",
                        value = hours,
                        max = 99,
                        onValueChange = { hours = it },
                        testTagPrefix = "timer_hours"
                    )
                    Text(":", style = ChronoTextStyles.TabularDigitMedium)
                    DurationStepper(
                        title = "Min",
                        value = minutes,
                        max = 59,
                        onValueChange = { minutes = it },
                        testTagPrefix = "timer_minutes"
                    )
                    Text(":", style = ChronoTextStyles.TabularDigitMedium)
                    DurationStepper(
                        title = "Sec",
                        value = seconds,
                        max = 59,
                        onValueChange = { seconds = it },
                        testTagPrefix = "timer_seconds"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.timer_label_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timer_label_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(totalMillis, label) },
                enabled = totalMillis > 0L,
                modifier = Modifier.testTag("timer_dialog_start_button")
            ) {
                Text(stringResource(R.string.start))
            }
        }
    )
}

@Composable
private fun DurationStepper(
    title: String,
    value: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
    testTagPrefix: String
) {
    val haptic = LocalHapticFeedback.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        FilledTonalIconButton(
            onClick = {
                HapticHelper.performClickHaptic(haptic)
                onValueChange(if (value >= max) 0 else value + 1)
            },
            modifier = Modifier
                .size(48.dp)
                .testTag("${testTagPrefix}_up")
        ) {
            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Increase $title")
        }
        Text(
            text = value.toString().padStart(2, '0'),
            style = ChronoTextStyles.TabularDigitMedium,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        FilledTonalIconButton(
            onClick = {
                HapticHelper.performClickHaptic(haptic)
                onValueChange(if (value <= 0) max else value - 1)
            },
            modifier = Modifier
                .size(48.dp)
                .testTag("${testTagPrefix}_down")
        ) {
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Decrease $title")
        }
    }
}
