package com.example.ui.screens

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ChronoApplication
import com.example.R
import com.example.alarm.AlarmAlertState
import com.example.alarm.AlarmReceiver
import com.example.alarm.AlarmScheduler
import com.example.model.ClockSettings
import com.example.ui.theme.ChronoTextStyles
import com.example.ui.theme.ChronoTheme
import com.example.utils.TimeFormatter
import kotlinx.coroutines.delay

class AlarmRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenFlags()

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val initialLabel = intent.getStringExtra(AlarmReceiver.EXTRA_ALARM_LABEL).orEmpty()
        val initialSnoozeMin = intent.getIntExtra(AlarmReceiver.EXTRA_ALARM_SNOOZE_MIN, 10)
        val app = application as ChronoApplication

        setContent {
            val settings by app.container.settingsRepository.settings.collectAsStateWithLifecycle(
                initialValue = ClockSettings()
            )
            val activeAlert by AlarmAlertState.activeAlert.collectAsStateWithLifecycle()

            LaunchedEffect(activeAlert) {
                if (activeAlert == null && !isFinishing) {
                    finish()
                }
            }

            ChronoTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.useDynamicColor
            ) {
                AlarmRingingScreen(
                    label = activeAlert?.label ?: initialLabel.ifBlank { "Alarm" },
                    snoozeMinutes = activeAlert?.snoozeMinutes ?: initialSnoozeMin,
                    is24HourFormat = settings.is24HourFormat,
                    onSnooze = {
                        sendBroadcast(
                            Intent(this, AlarmReceiver::class.java).apply {
                                action = AlarmReceiver.ACTION_SNOOZE_ALARM
                                putExtra(AlarmScheduler.EXTRA_ALARM_ID, activeAlert?.alarmId ?: alarmId)
                            }
                        )
                        finish()
                    },
                    onDismiss = {
                        sendBroadcast(
                            Intent(this, AlarmReceiver::class.java).apply {
                                action = AlarmReceiver.ACTION_DISMISS_ALARM
                                putExtra(AlarmScheduler.EXTRA_ALARM_ID, activeAlert?.alarmId ?: alarmId)
                            }
                        )
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KeyguardManager::class.java)
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

@Composable
private fun AlarmRingingScreen(
    label: String,
    snoozeMinutes: Int,
    is24HourFormat: Boolean,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val pulse = rememberInfiniteTransition(label = "ringing_pulse")
    val pulseRadius by pulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )

    val timeStr = TimeFormatter.formatTime(
        timeMillis = nowMillis,
        is24Hour = is24HourFormat,
        includeSeconds = false
    )
    val amPm = if (!is24HourFormat) TimeFormatter.formatAmPm(nowMillis) else null
    val dateStr = TimeFormatter.formatDateAndDay(nowMillis)
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceContainerLowest,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxR = size.minDimension / 2f
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.14f),
                        radius = maxR * pulseRadius
                    )
                    drawCircle(
                        color = tertiaryColor.copy(alpha = 0.22f),
                        radius = maxR * 0.65f * pulseRadius
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Alarm,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(68.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = ChronoTextStyles.StopwatchHero.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (amPm != null) {
                        Text(
                            text = amPm,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = primaryColor,
                            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FilledTonalButton(
                    onClick = onSnooze,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .testTag("alarm_ringing_snooze")
                ) {
                    Icon(Icons.Filled.Snooze, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.snooze)} ${snoozeMinutes}m",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .testTag("alarm_ringing_dismiss")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.dismiss),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
