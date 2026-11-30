package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.model.Alarm
import com.example.model.TimerItem
import com.example.utils.TimeFormatter

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleAlarm(alarm: Alarm): Long {
        val triggerAtMillis = TimeFormatter.computeNextAlarmTriggerMillis(alarm)
        scheduleAlarmAt(alarm, triggerAtMillis)
        return triggerAtMillis
    }

    fun scheduleSnooze(alarm: Alarm): Long {
        val snoozeTriggerMillis = System.currentTimeMillis() + alarm.snoozeMinutes * 60_000L
        scheduleAlarmAt(alarm, snoozeTriggerMillis)
        return snoozeTriggerMillis
    }

    private fun scheduleAlarmAt(alarm: Alarm, triggerAtMillis: Long) {
        val operation = buildAlarmPendingIntent(alarm)
        val showIntent = PendingIntent.getActivity(
            context,
            alarm.id.toInt(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            alarmManager.setAlarmClock(info, operation)
        } catch (_: SecurityException) {
            // Graceful fallback if exact alarm permission was revoked by user
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
        }
    }

    fun cancelAlarm(alarmId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmRequestCode(alarmId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun scheduleTimer(timer: TimerItem, triggerAtWallClockMillis: Long) {
        val intent = Intent(context, TimerReceiver::class.java).apply {
            action = TimerReceiver.ACTION_TIMER_FINISHED
            putExtra(EXTRA_TIMER_ID, timer.id)
            putExtra(EXTRA_TIMER_LABEL, timer.label)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            timerRequestCode(timer.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtWallClockMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtWallClockMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtWallClockMillis,
                pendingIntent
            )
        }
    }

    fun cancelTimer(timerId: Long) {
        val intent = Intent(context, TimerReceiver::class.java).apply {
            action = TimerReceiver.ACTION_TIMER_FINISHED
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            timerRequestCode(timerId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun buildAlarmPendingIntent(alarm: Alarm): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
            putExtra(EXTRA_ALARM_ID, alarm.id)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmRequestCode(alarm.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun alarmRequestCode(alarmId: Long): Int = (100_000L + alarmId).toInt()
    private fun timerRequestCode(timerId: Long): Int = (200_000L + timerId).toInt()

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_TIMER_ID = "extra_timer_id"
        const val EXTRA_TIMER_LABEL = "extra_timer_label"
    }
}
