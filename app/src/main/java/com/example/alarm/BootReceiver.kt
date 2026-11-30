package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.example.ChronoApplication
import com.example.model.TimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val app = context.applicationContext as ChronoApplication
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Restore all enabled alarms
                val enabledAlarms = app.container.alarmRepository.getEnabledAlarms()
                enabledAlarms.forEach { alarm ->
                    app.container.alarmScheduler.scheduleAlarm(alarm)
                }

                // Restore running timers across reboot/time change
                val nowWall = System.currentTimeMillis()
                val nowElapsed = SystemClock.elapsedRealtime()
                val timers = app.container.timerRepository.getAllTimersOnce()
                timers.filter { it.state == TimerState.RUNNING }.forEach { timer ->
                    val targetWall = timer.targetEndWallClockMillis
                    if (targetWall != null) {
                        val remaining = targetWall - nowWall
                        if (remaining > 0L) {
                            app.container.timerRepository.updateTimer(
                                timer.copy(
                                    remainingMillis = remaining,
                                    targetEndElapsedMillis = nowElapsed + remaining
                                )
                            )
                            app.container.alarmScheduler.scheduleTimer(timer, targetWall)
                        } else {
                            app.container.timerRepository.updateTimer(
                                timer.copy(
                                    remainingMillis = 0L,
                                    targetEndElapsedMillis = null,
                                    targetEndWallClockMillis = null,
                                    state = TimerState.FINISHED
                                )
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
