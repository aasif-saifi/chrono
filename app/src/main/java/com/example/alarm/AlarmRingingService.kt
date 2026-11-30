package com.example.alarm

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.example.ChronoApplication
import com.example.R
import com.example.ui.screens.AlarmRingingActivity
import com.example.utils.HapticHelper
import com.example.utils.RingtoneHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveAlarmAlert(
    val alarmId: Long,
    val label: String,
    val snoozeMinutes: Int
)

object AlarmAlertState {
    private val _activeAlert = MutableStateFlow<ActiveAlarmAlert?>(null)
    val activeAlert: StateFlow<ActiveAlarmAlert?> = _activeAlert.asStateFlow()

    fun setActive(alert: ActiveAlarmAlert) {
        _activeAlert.value = alert
    }

    fun clear() {
        _activeAlert.value = null
    }
}

class AlarmRingingService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
        val label = intent?.getStringExtra(AlarmReceiver.EXTRA_ALARM_LABEL).orEmpty()
        val soundUri = intent?.getStringExtra(AlarmReceiver.EXTRA_ALARM_SOUND_URI)
        val vibrate = intent?.getBooleanExtra(AlarmReceiver.EXTRA_ALARM_VIBRATE, true) ?: true
        val snoozeMin = intent?.getIntExtra(AlarmReceiver.EXTRA_ALARM_SNOOZE_MIN, 10) ?: 10

        AlarmAlertState.setActive(
            ActiveAlarmAlert(
                alarmId = alarmId,
                label = label.ifBlank { "Alarm" },
                snoozeMinutes = snoozeMin
            )
        )

        val notification = buildAlarmNotification(alarmId, label, snoozeMin)
        startForeground(NOTIFICATION_ID, notification)

        stopAudioAndVibration()
        mediaPlayer = RingtoneHelper.createLoopingAlarmPlayer(this, soundUri)
        if (vibrate) {
            vibrator = HapticHelper.startRepeatingAlarmVibration(this)
        }

        // Launch full-screen ringing activity directly if allowed
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmReceiver.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmReceiver.EXTRA_ALARM_SNOOZE_MIN, snoozeMin)
        }
        try {
            startActivity(fullScreenIntent)
        } catch (_: Exception) {
            // FullScreenIntent in the notification will still handle lock-screen presentation
        }

        return START_NOT_STICKY
    }

    private fun buildAlarmNotification(
        alarmId: Long,
        label: String,
        snoozeMinutes: Int
    ): Notification {
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmReceiver.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmReceiver.EXTRA_ALARM_SNOOZE_MIN, snoozeMinutes)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            3001,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozePendingIntent = PendingIntent.getBroadcast(
            this,
            3002,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_SNOOZE_ALARM
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissPendingIntent = PendingIntent.getBroadcast(
            this,
            3003,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_DISMISS_ALARM
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = label.ifBlank { getString(R.string.alarm_ringing) }

        return NotificationCompat.Builder(this, ChronoApplication.CHANNEL_ALARMS)
            .setSmallIcon(R.drawable.ic_notification_clock)
            .setContentTitle(title)
            .setContentText(getString(R.string.alarm_ringing))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, "${getString(R.string.snooze)} (${snoozeMinutes}m)", snoozePendingIntent)
            .addAction(0, getString(R.string.dismiss), dismissPendingIntent)
            .build()
    }

    private fun stopAudioAndVibration() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        HapticHelper.stopVibration(vibrator)
        vibrator = null
    }

    override fun onDestroy() {
        stopAudioAndVibration()
        AlarmAlertState.clear()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_RINGING = "com.example.action.START_ALARM_RINGING"
        const val NOTIFICATION_ID = 7001
    }
}
