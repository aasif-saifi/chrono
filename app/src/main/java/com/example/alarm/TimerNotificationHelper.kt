package com.example.alarm

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.ChronoApplication
import com.example.MainActivity
import com.example.R
import com.example.model.TimerItem
import com.example.model.TimerState
import com.example.utils.TimeFormatter

class TimerNotificationHelper(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun updateOngoingTimerNotification(runningTimers: List<TimerItem>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        if (runningTimers.isEmpty()) {
            notificationManager.cancel(ONGOING_NOTIFICATION_ID)
            return
        }

        val nowElapsed = SystemClock.elapsedRealtime()
        val soonest = runningTimers.minByOrNull { it.currentRemainingMillis(nowElapsed) } ?: return
        val remaining = soonest.currentRemainingMillis(nowElapsed)
        val wallClockEnd = System.currentTimeMillis() + remaining

        val openAppIntent = PendingIntent.getActivity(
            context,
            5001,
            Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(TimerRingingService.EXTRA_OPEN_TAB, "timer")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (runningTimers.size == 1) {
            soonest.label.ifBlank { context.getString(R.string.timer_title) }
        } else {
            "${runningTimers.size} timers running"
        }

        val builder = NotificationCompat.Builder(context, ChronoApplication.CHANNEL_TIMER_ONGOING)
            .setSmallIcon(R.drawable.ic_notification_clock)
            .setContentTitle(title)
            .setContentText("Remaining: ${TimeFormatter.formatTimer(remaining)}")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openAppIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && soonest.state == TimerState.RUNNING) {
            builder.setWhen(wallClockEnd)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        }

        notificationManager.notify(ONGOING_NOTIFICATION_ID, builder.build())
    }

    companion object {
        private const val ONGOING_NOTIFICATION_ID = 7003
    }
}
