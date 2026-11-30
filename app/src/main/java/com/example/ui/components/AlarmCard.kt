package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Alarm
import com.example.model.Weekday
import com.example.ui.theme.ChronoTextStyles
import com.example.utils.HapticHelper
import com.example.utils.TimeFormatter

@Composable
fun AlarmCard(
    alarm: Alarm,
    is24HourFormat: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val (timeStr, amPm) = TimeFormatter.formatAlarmTime(alarm.hour, alarm.minute, is24HourFormat)
    val repeatSummary = TimeFormatter.formatRepeatDaysSummary(alarm.repeatDaysMask)
    val nextTriggerCountdown = if (alarm.isEnabled) {
        TimeFormatter.formatTimeUntil(TimeFormatter.computeNextAlarmTriggerMillis(alarm))
    } else {
        null
    }

    val containerColor = if (alarm.isEnabled) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f)
    }

    val timeColor = if (alarm.isEnabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable {
                HapticHelper.performClickHaptic(haptic)
                onClick()
            }
            .testTag("alarm_card_${alarm.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = 1.dp,
            color = if (alarm.isEnabled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 14.dp, top = 16.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (alarm.label.isNotBlank()) {
                        Text(
                            text = alarm.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (alarm.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = ChronoTextStyles.TabularDigitMedium.fontFamily
                            ),
                            color = timeColor
                        )
                        if (amPm != null) {
                            Text(
                                text = amPm,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (alarm.isEnabled) MaterialTheme.colorScheme.primary else timeColor,
                                modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                            )
                        }
                    }
                }

                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { checked ->
                        HapticHelper.performImportantHaptic(haptic)
                        onToggle(checked)
                    },
                    modifier = Modifier.testTag("alarm_switch_${alarm.id}")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Weekday chips + metadata + delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (alarm.isRepeating) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        val activeDays = alarm.repeatDays
                        Weekday.entries.forEach { day ->
                            val isActive = day in activeDays
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive && alarm.isEnabled -> MaterialTheme.colorScheme.primaryContainer
                                            isActive -> MaterialTheme.colorScheme.surfaceContainerHighest
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.singleChar,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when {
                                        isActive && alarm.isEnabled -> MaterialTheme.colorScheme.onPrimaryContainer
                                        isActive -> MaterialTheme.colorScheme.onSurfaceVariant
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (nextTriggerCountdown != null) "$repeatSummary • Rings $nextTriggerCountdown" else repeatSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (alarm.vibrate) {
                        Icon(
                            imageVector = Icons.Outlined.Vibration,
                            contentDescription = "Vibration enabled",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = "Sound: ${alarm.soundName}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    IconButton(
                        onClick = {
                            HapticHelper.performClickHaptic(haptic)
                            onDelete()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("alarm_delete_${alarm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete alarm",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
