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
import com.example.MainActivity
import com.example.R
import com.example.utils.HapticHelper
import com.example.utils.RingtoneHelper

class TimerRingingService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val timerId = intent?.getLongExtra(AlarmScheduler.EXTRA_TIMER_ID, -1L) ?: -1L
        val label = intent?.getStringExtra(AlarmScheduler.EXTRA_TIMER_LABEL) ?: "Timer"

        startForeground(NOTIFICATION_ID, buildTimerFinishedNotification(timerId, label))

        stopAudioAndVibration()
        mediaPlayer = RingtoneHelper.createLoopingAlarmPlayer(this, null)
        vibrator = HapticHelper.startRepeatingAlarmVibration(this)

        return START_NOT_STICKY
    }

    private fun buildTimerFinishedNotification(timerId: Long, label: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            4001,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(EXTRA_OPEN_TAB, "timer")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopPendingIntent = PendingIntent.getBroadcast(
            this,
            4002,
            Intent(this, TimerReceiver::class.java).apply {
                action = TimerReceiver.ACTION_STOP_TIMER_RING
                putExtra(AlarmScheduler.EXTRA_TIMER_ID, timerId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val addMinutePendingIntent = PendingIntent.getBroadcast(
            this,
            4003,
            Intent(this, TimerReceiver::class.java).apply {
                action = TimerReceiver.ACTION_ADD_ONE_MINUTE
                putExtra(AlarmScheduler.EXTRA_TIMER_ID, timerId)
                putExtra(AlarmScheduler.EXTRA_TIMER_LABEL, label)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, ChronoApplication.CHANNEL_TIMERS)
            .setSmallIcon(R.drawable.ic_notification_clock)
            .setContentTitle(label.ifBlank { getString(R.string.timer_title) })
            .setContentText(getString(R.string.timer_finished))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.stop_timer), stopPendingIntent)
            .addAction(0, getString(R.string.add_one_minute), addMinutePendingIntent)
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
        super.onDestroy()
    }

    companion object {
        const val NOTIFICATION_ID = 7002
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }
}
