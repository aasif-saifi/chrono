package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.ChronoApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as ChronoApplication
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)

        when (intent.action) {
            ACTION_TRIGGER_ALARM -> {
                if (alarmId == -1L) return
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val alarm = app.container.alarmRepository.getAlarmById(alarmId)
                        if (alarm != null) {
                            if (alarm.isRepeating) {
                                app.container.alarmScheduler.scheduleAlarm(alarm)
                            } else {
                                app.container.alarmRepository.setAlarmEnabled(alarm.id, false)
                            }
                            val serviceIntent = Intent(context, AlarmRingingService::class.java).apply {
                                action = AlarmRingingService.ACTION_START_RINGING
                                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
                                putExtra(EXTRA_ALARM_LABEL, alarm.label)
                                putExtra(EXTRA_ALARM_SOUND_URI, alarm.soundUri)
                                putExtra(EXTRA_ALARM_VIBRATE, alarm.vibrate)
                                putExtra(EXTRA_ALARM_SNOOZE_MIN, alarm.snoozeMinutes)
                            }
                            ContextCompat.startForegroundService(context, serviceIntent)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_SNOOZE_ALARM -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        if (alarmId != -1L) {
                            val alarm = app.container.alarmRepository.getAlarmById(alarmId)
                            if (alarm != null) {
                                app.container.alarmScheduler.scheduleSnooze(alarm)
                            }
                        }
                        context.stopService(Intent(context, AlarmRingingService::class.java))
                        AlarmAlertState.clear()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_DISMISS_ALARM -> {
                context.stopService(Intent(context, AlarmRingingService::class.java))
                AlarmAlertState.clear()
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_ALARM = "com.example.action.TRIGGER_ALARM"
        const val ACTION_SNOOZE_ALARM = "com.example.action.SNOOZE_ALARM"
        const val ACTION_DISMISS_ALARM = "com.example.action.DISMISS_ALARM"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_ALARM_SOUND_URI = "extra_alarm_sound_uri"
        const val EXTRA_ALARM_VIBRATE = "extra_alarm_vibrate"
        const val EXTRA_ALARM_SNOOZE_MIN = "extra_alarm_snooze_min"
    }
}
